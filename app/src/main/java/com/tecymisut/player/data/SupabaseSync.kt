package com.tecymisut.player.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.util.Base64

@Immutable
data class AuthSession(
    val userId: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String?,
    val accessToken: String,
    val refreshToken: String,
    val expiresAtSec: Long,
    val joinedAtMs: Long = 0L,
)

enum class SyncStatus { IDLE, SYNCING, SYNCED, ERROR }

@Immutable
data class CloudUiState(
    val session: AuthSession? = null,
    val guestMode: Boolean = false,
    val authBusy: Boolean = false,
    val authError: String? = null,
    val syncStatus: SyncStatus = SyncStatus.IDLE,
    val lastSyncedMs: Long = 0L,
)

/**
 * Đăng nhập Google qua Supabase GoTrue (PKCE) & tự động tải/sao lưu thư viện vào bảng public.library_backups.
 * Dùng trực tiếp OkHttp có sẵn — không kéo thêm SDK nặng để APK giữ mức ~3 MB.
 */
class SupabaseSync(
    private val context: Context,
    private val libraryStore: LibraryStore,
    private val securityManager: SecurityManager,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val authFile = File(context.filesDir, "tecymisut_auth.json")
    private val pkceFile = File(context.filesDir, "tecymisut_pkce.txt")
    private val http = InnerTubeClient.httpClient

    private val _state = MutableStateFlow(loadStoredState())
    val state: StateFlow<CloudUiState> = _state.asStateFlow()

    @Volatile
    private var serverRootCache: JSONObject = JSONObject()

    @Volatile
    private var cloudPulled: Boolean = false

    private var uploadJob: Job? = null

    init {
        libraryStore.setOnLocalChangeListener {
            if (_state.value.session != null && cloudPulled) {
                scheduleUpload(immediate = false)
            }
        }
        // Tách vùng lưu trữ theo đúng tài khoản đang đăng nhập rồi mới tự động đồng bộ Supabase
        val existing = _state.value.session
        if (existing != null) {
            libraryStore.switchAccount(existing.userId)
            scope.launch { autoSyncOnStart(existing) }
        } else {
            libraryStore.switchAccount("guest")
        }
    }

    fun continueAsGuest() {
        _state.update { it.copy(guestMode = true, authError = null) }
        saveStoredState(_state.value)
    }

    /** Mở trang đăng nhập Google trong trình duyệt, xong tự quay lại app qua zyx://auth-callback. */
    fun launchGoogleSignIn(activityContext: Context) {
        val verifier = generateCodeVerifier()
        runCatching { pkceFile.writeText(verifier) }
        val challenge = computeCodeChallenge(verifier)
        val url = buildGoogleAuthorizeUrl(challenge)
        _state.update { it.copy(authBusy = true, authError = null) }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activityContext.startActivity(intent)
        } catch (e: Exception) {
            _state.update { it.copy(authBusy = false, authError = "Không mở được trình duyệt đăng nhập Google") }
        }
    }

    fun cancelPendingAuthIfIdle() {
        if (_state.value.authBusy && _state.value.session == null) {
            _state.update { it.copy(authBusy = false) }
        }
    }

    fun handleAuthCallback(uri: Uri?): Boolean {
        if (uri == null || uri.scheme != OAUTH_SCHEME || uri.host != OAUTH_HOST) return false

        val errDesc = uri.getQueryParameter("error_description") ?: uri.getQueryParameter("error")
        if (!errDesc.isNullOrBlank()) {
            _state.update { it.copy(authBusy = false, authError = "Đăng nhập Google thất bại: $errDesc") }
            return true
        }

        val code = uri.getQueryParameter("code")
        val fragment = uri.fragment
        _state.update { it.copy(authBusy = true, authError = null) }

        scope.launch {
            try {
                val session = when {
                    !code.isNullOrBlank() -> exchangePkceCode(code)
                    !fragment.isNullOrBlank() -> parseImplicitFragment(fragment)
                    else -> error("Không nhận được mã đăng nhập từ Google")
                }
                completeSignIn(session)
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        authBusy = false,
                        authError = e.message ?: "Đăng nhập Google không thành công",
                    )
                }
            }
        }
        return true
    }

    fun signOut(globalAllDevices: Boolean = false) {
        val old = _state.value.session
        uploadJob?.cancel()
        cloudPulled = false
        serverRootCache = JSONObject()
        _state.value = CloudUiState(session = null, guestMode = true)
        saveStoredState(_state.value)
        // Chuyển ngay về vùng lưu trữ riêng của Khách để tài khoản sau không thấy dữ liệu cũ
        libraryStore.switchAccount("guest")
        if (old != null) {
            scope.launch {
                runCatching {
                    val scopeParam = if (globalAllDevices) "global" else "local"
                    val req = Request.Builder()
                        .url("$SUPABASE_URL/auth/v1/logout?scope=$scopeParam")
                        .post("{}".toRequestBody(JSON_MEDIA))
                        .header("apikey", SUPABASE_KEY)
                        .header("Authorization", "Bearer ${old.accessToken}")
                        .build()
                    http.newCall(req).execute().close()
                }
            }
        }
    }

    fun syncNow() {
        val s = _state.value.session ?: return
        scope.launch {
            if (!cloudPulled) autoSyncOnStart(s) else uploadNow()
        }
    }

    fun flushOnBackground() {
        if (_state.value.session != null && cloudPulled) {
            scheduleUpload(immediate = true)
        }
    }

    private suspend fun completeSignIn(session: AuthSession) {
        libraryStore.switchAccount(session.userId)
        _state.update {
            it.copy(
                session = session,
                guestMode = false,
                authBusy = false,
                authError = null,
            )
        }
        saveStoredState(_state.value)
        libraryStore.applyGoogleAccountDefaults(session.displayName, session.avatarUrl, session.joinedAtMs)
        autoSyncOnStart(session)
    }

    private suspend fun autoSyncOnStart(initial: AuthSession) {
        _state.update { it.copy(syncStatus = SyncStatus.SYNCING) }
        try {
            val valid = ensureValidSession(initial) ?: return
            pullFromCloud(valid)
            cloudPulled = true
            // Gửi lại bản đã gộp lên Supabase để luôn khớp mới nhất
            uploadInternal(valid)
            _state.update {
                it.copy(
                    syncStatus = SyncStatus.SYNCED,
                    lastSyncedMs = System.currentTimeMillis(),
                )
            }
        } catch (_: Exception) {
            _state.update { it.copy(syncStatus = SyncStatus.ERROR) }
        }
    }

    private fun scheduleUpload(immediate: Boolean) {
        uploadJob?.cancel()
        uploadJob = scope.launch {
            if (!immediate) delay(12_000L)
            uploadNow()
        }
    }

    private suspend fun uploadNow() {
        val current = _state.value.session ?: return
        if (!cloudPulled) return
        _state.update { it.copy(syncStatus = SyncStatus.SYNCING) }
        try {
            val valid = ensureValidSession(current) ?: return
            uploadInternal(valid)
            _state.update {
                it.copy(
                    syncStatus = SyncStatus.SYNCED,
                    lastSyncedMs = System.currentTimeMillis(),
                )
            }
        } catch (_: Exception) {
            _state.update { it.copy(syncStatus = SyncStatus.ERROR) }
        }
    }

    private fun pullFromCloud(session: AuthSession) {
        val req = Request.Builder()
            .url("$SUPABASE_URL/rest/v1/library_backups?select=data,updated_at&user_id=eq.${session.userId}")
            .get()
            .header("apikey", SUPABASE_KEY)
            .header("Authorization", "Bearer ${session.accessToken}")
            .build()
        http.newCall(req).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) error("Đồng bộ tải về lỗi (HTTP ${resp.code})")
            val arr = JSONArray(text)
            if (arr.length() == 0) {
                serverRootCache = JSONObject()
                return
            }
            val dataObj = arr.optJSONObject(0)?.optJSONObject("data") ?: JSONObject()
            serverRootCache = JSONObject(dataObj.toString())
            val parsed = LibraryStore.parseCloudBackup(dataObj)
            libraryStore.mergeFromCloud(parsed)
        }
    }

    private fun uploadInternal(session: AuthSession) {
        // Giữ nguyên các khóa của bản zyx cũ (nếu có) và chỉ cập nhật nhánh "native"
        val mergedData = JSONObject(serverRootCache.toString())
        val nativeJson = libraryStore.exportSnapshotJson()
        // Không đẩy đường dẫn file nội bộ máy (/data/user/...) lên cloud; chỉ giữ URL ảnh công khai nếu có
        nativeJson.optJSONObject("profile")?.let { prof ->
            val av = prof.optString("avatarPath")
            if (av.isNotBlank() && !av.startsWith("http", ignoreCase = true)) {
                prof.put("avatarPath", session.avatarUrl ?: JSONObject.NULL)
            }
        }
        mergedData.put("native", nativeJson)

        // Không gửi cột user_id vì RLS bảng library_backups chỉ cấp quyền insert/update(data, updated_at) và tự điền default auth.uid()
        val payload = JSONObject()
            .put("data", mergedData)
            .put("updated_at", Instant.now().toString())

        val req = Request.Builder()
            .url("$SUPABASE_URL/rest/v1/library_backups?on_conflict=user_id")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .header("apikey", SUPABASE_KEY)
            .header("Authorization", "Bearer ${session.accessToken}")
            .header("Prefer", "resolution=merge-duplicates,return=minimal")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("Sao lưu đám mây lỗi (HTTP ${resp.code})")
            serverRootCache = mergedData
        }
    }

    private fun exchangePkceCode(code: String): AuthSession {
        val verifier = runCatching { pkceFile.readText().trim() }.getOrDefault("")
        if (verifier.isBlank()) error("Phiên đăng nhập đã hết hạn, vui lòng bấm lại Đăng nhập Google")
        runCatching { pkceFile.delete() }

        val body = JSONObject()
            .put("auth_code", code)
            .put("code_verifier", verifier)
            .toString()

        val req = Request.Builder()
            .url("$SUPABASE_URL/auth/v1/token?grant_type=pkce")
            .post(body.toRequestBody(JSON_MEDIA))
            .header("apikey", SUPABASE_KEY)
            .build()

        http.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                val msg = runCatching { JSONObject(raw).optString("error_description").ifBlank { JSONObject(raw).optString("msg") } }.getOrDefault("")
                error(msg.ifBlank { "Lỗi xác thực Google (${resp.code})" })
            }
            return parseTokenResponse(JSONObject(raw))
        }
    }

    private fun parseImplicitFragment(fragment: String): AuthSession {
        val params = fragment.split("&").mapNotNull { part ->
            val idx = part.indexOf('=')
            if (idx <= 0) null else part.substring(0, idx) to Uri.decode(part.substring(idx + 1))
        }.toMap()
        val access = params["access_token"].orEmpty()
        val refresh = params["refresh_token"].orEmpty()
        val expiresIn = params["expires_in"]?.toLongOrNull() ?: 3600L
        if (access.isBlank()) error("Thiếu token đăng nhập Google")

        val req = Request.Builder()
            .url("$SUPABASE_URL/auth/v1/user")
            .get()
            .header("apikey", SUPABASE_KEY)
            .header("Authorization", "Bearer $access")
            .build()
        http.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) error("Không đọc được tài khoản Google (${resp.code})")
            val user = JSONObject(raw)
            return buildSessionFromUser(user, access, refresh, (System.currentTimeMillis() / 1000L) + expiresIn)
        }
    }

    private fun ensureValidSession(session: AuthSession): AuthSession? {
        val nowSec = System.currentTimeMillis() / 1000L
        if (nowSec < session.expiresAtSec - 120L) return session
        if (session.refreshToken.isBlank()) return session

        val body = JSONObject().put("refresh_token", session.refreshToken).toString()
        val req = Request.Builder()
            .url("$SUPABASE_URL/auth/v1/token?grant_type=refresh_token")
            .post(body.toRequestBody(JSON_MEDIA))
            .header("apikey", SUPABASE_KEY)
            .build()
        http.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (resp.code == 400 || resp.code == 401 || resp.code == 403) {
                // Token đã hết hiệu lực hoàn toàn
                _state.update { it.copy(session = null, guestMode = true, syncStatus = SyncStatus.IDLE) }
                saveStoredState(_state.value)
                return null
            }
            if (!resp.isSuccessful) error("Refresh token HTTP ${resp.code}")
            val refreshed = parseTokenResponse(JSONObject(raw))
            _state.update { it.copy(session = refreshed) }
            saveStoredState(_state.value)
            return refreshed
        }
    }

    private fun parseTokenResponse(json: JSONObject): AuthSession {
        val access = json.optString("access_token")
        val refresh = json.optString("refresh_token")
        val expiresAt = json.optLong("expires_at", 0L).takeIf { it > 0L }
            ?: ((System.currentTimeMillis() / 1000L) + json.optLong("expires_in", 3600L))
        val user = json.optJSONObject("user") ?: error("Thiếu thông tin người dùng")
        return buildSessionFromUser(user, access, refresh, expiresAt)
    }

    private fun buildSessionFromUser(user: JSONObject, access: String, refresh: String, expiresAtSec: Long): AuthSession {
        val meta = user.optJSONObject("user_metadata")
        val email = user.optString("email")
        val name = meta?.optString("full_name").orEmpty()
            .ifBlank { meta?.optString("name").orEmpty() }
            .ifBlank { email.substringBefore('@') }
            .ifBlank { "Cal" }
        val avatar = meta?.optString("avatar_url").orEmpty()
            .ifBlank { meta?.optString("picture").orEmpty() }
            .takeIf { it.isNotBlank() && it != "null" }
        val joinedMs = runCatching {
            Instant.parse(user.optString("created_at")).toEpochMilli()
        }.getOrDefault(System.currentTimeMillis())

        return AuthSession(
            userId = user.optString("id"),
            email = email,
            displayName = name,
            avatarUrl = avatar,
            accessToken = access,
            refreshToken = refresh,
            expiresAtSec = expiresAtSec,
            joinedAtMs = joinedMs,
        )
    }

    private fun loadStoredState(): CloudUiState {
        if (!authFile.exists()) return CloudUiState()
        return try {
            val raw = authFile.readText()
            val decrypted = securityManager.decryptAtRest(raw)
            if (decrypted.isBlank()) return CloudUiState()
            val root = JSONObject(decrypted)
            val guest = root.optBoolean("guestMode", false)
            val s = root.optJSONObject("session")
            val session = if (s != null && s.optString("userId").isNotBlank()) {
                AuthSession(
                    userId = s.optString("userId"),
                    email = s.optString("email"),
                    displayName = s.optString("displayName").ifBlank { "Cal" },
                    avatarUrl = s.optString("avatarUrl").takeIf { it.isNotBlank() && it != "null" },
                    accessToken = s.optString("accessToken"),
                    refreshToken = s.optString("refreshToken"),
                    expiresAtSec = s.optLong("expiresAtSec", 0L),
                    joinedAtMs = s.optLong("joinedAtMs", 0L),
                )
            } else null
            CloudUiState(session = session, guestMode = guest)
        } catch (_: Exception) {
            CloudUiState()
        }
    }

    @Synchronized
    private fun saveStoredState(st: CloudUiState) {
        runCatching {
            val root = JSONObject().put("guestMode", st.guestMode)
            st.session?.let { s ->
                root.put(
                    "session",
                    JSONObject()
                        .put("userId", s.userId)
                        .put("email", s.email)
                        .put("displayName", s.displayName)
                        .put("avatarUrl", s.avatarUrl)
                        .put("accessToken", s.accessToken)
                        .put("refreshToken", s.refreshToken)
                        .put("expiresAtSec", s.expiresAtSec)
                        .put("joinedAtMs", s.joinedAtMs)
                )
            }
            val encrypted = securityManager.encryptAtRest(root.toString())
            val tmp = File(authFile.parentFile, "${authFile.name}.tmp")
            tmp.writeText(encrypted)
            if (!tmp.renameTo(authFile)) {
                tmp.copyTo(authFile, overwrite = true)
                tmp.delete()
            }
        }
    }

    companion object {
        const val SUPABASE_URL = "https://ykekybcmliysyvqfyytx.supabase.co"
        const val SUPABASE_KEY = "sb_publishable_WsvPSq1B93IpX_wMdnXKyA_ZiQ2vkqT"
        const val OAUTH_SCHEME = "zyx"
        const val OAUTH_HOST = "auth-callback"
        const val OAUTH_REDIRECT = "$OAUTH_SCHEME://$OAUTH_HOST"

        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
        private const val PKCE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~"

        fun generateCodeVerifier(length: Int = 64): String {
            val rng = SecureRandom()
            val sb = StringBuilder(length)
            repeat(length) { sb.append(PKCE_CHARS[rng.nextInt(PKCE_CHARS.length)]) }
            return sb.toString()
        }

        fun computeCodeChallenge(verifier: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
        }

        fun buildGoogleAuthorizeUrl(codeChallenge: String): String {
            val encRedirect = URLEncoder.encode(OAUTH_REDIRECT, "UTF-8")
            return "$SUPABASE_URL/auth/v1/authorize?provider=google&redirect_to=$encRedirect&code_challenge=$codeChallenge&code_challenge_method=S256"
        }
    }
}

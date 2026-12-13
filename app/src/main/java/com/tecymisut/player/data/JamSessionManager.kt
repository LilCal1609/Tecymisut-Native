package com.tecymisut.player.data

import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.player.PlayerController
import com.tecymisut.player.player.QueueOrigin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.security.SecureRandom
import kotlin.math.abs

enum class JamRole { NONE, HOST, LISTENER }

data class JamRemoteState(
    val roomCode: String,
    val hostId: String,
    val hostName: String,
    val track: Track?,
    val isPlaying: Boolean,
    val positionMs: Long,
    val updatedAtMs: Long,
    val active: Boolean = true,
)

data class JamUiState(
    val role: JamRole = JamRole.NONE,
    val roomCode: String = "",
    val hostName: String = "",
    val currentTrackTitle: String? = null,
    val busy: Boolean = false,
    val statusMessage: String? = null,
    val error: String? = null,
)

/**
 * Phòng nghe chung (Jam / Listen Together) đồng bộ bài hát + giây phát theo thời gian thực
 * qua bảng `shared_music` của `tecymisut-social` (tương thích 1:1 giữa Android, Windows và Web/iOS).
 */
class JamSessionManager(
    private val playerController: PlayerController,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(JamUiState())
    val state: StateFlow<JamUiState> = _state.asStateFlow()

    private var sessionJob: Job? = null
    private var lastHostId: String = "guest"
    private var lastHostName: String = "Host"

    fun hostRoom(hostId: String, hostName: String) {
        leaveRoom(silent = true)
        val code = generateRoomCode()
        lastHostId = hostId.ifBlank { "guest_${code.lowercase()}" }
        lastHostName = hostName.ifBlank { "Host" }.take(32)
        _state.value = JamUiState(
            role = JamRole.HOST,
            roomCode = code,
            hostName = lastHostName,
            currentTrackTitle = playerController.uiState.value.currentTrack?.title,
            statusMessage = "Đang mở phòng $code — gửi mã cho bạn bè để nghe cùng!",
        )
        sessionJob = scope.launch {
            var lastPublishedTrackId: String? = null
            var lastPublishedPlaying: Boolean? = null
            var lastPublishedPosMs = -1L
            var lastPublishedAtMs = 0L
            while (isActive && _state.value.role == JamRole.HOST) {
                val st = playerController.uiState.value
                val prog = playerController.progress.value
                val track = st.currentTrack
                val now = System.currentTimeMillis()
                val expectedPos = if (lastPublishedPlaying == true && lastPublishedAtMs > 0L) {
                    lastPublishedPosMs + (now - lastPublishedAtMs)
                } else lastPublishedPosMs
                val jumped = lastPublishedPosMs >= 0L && abs(prog.positionMs - expectedPos) > 3_500L
                val changed = track?.id != lastPublishedTrackId ||
                    st.isPlaying != lastPublishedPlaying ||
                    jumped ||
                    (now - lastPublishedAtMs >= 10_000L)

                if (changed) {
                    val payload = JamRemoteState(
                        roomCode = code,
                        hostId = lastHostId,
                        hostName = lastHostName,
                        track = track,
                        isPlaying = st.isPlaying,
                        positionMs = prog.positionMs.coerceAtLeast(0L),
                        updatedAtMs = now,
                        active = true,
                    )
                    val ok = publishJamState(payload)
                    if (ok) {
                        lastPublishedTrackId = track?.id
                        lastPublishedPlaying = st.isPlaying
                        lastPublishedPosMs = prog.positionMs.coerceAtLeast(0L)
                        lastPublishedAtMs = now
                        _state.update {
                            it.copy(
                                currentTrackTitle = track?.title,
                                statusMessage = if (track != null) "Đang phát đồng bộ: ${track.title}" else "Phòng $code đang chờ bạn chọn nhạc",
                                error = null,
                            )
                        }
                    }
                }
                delay(2_000L)
            }
        }
    }

    fun joinRoom(rawCode: String) {
        val code = normalizeRoomCode(rawCode)
        if (code.length < 4) {
            _state.update { it.copy(error = "Mã phòng phải gồm 6 ký tự") }
            return
        }
        leaveRoom(silent = true)
        _state.value = JamUiState(
            role = JamRole.LISTENER,
            roomCode = code,
            busy = true,
            statusMessage = "Đang kết nối phòng $code...",
        )
        sessionJob = scope.launch {
            var syncedTrackId: String? = null
            var missCount = 0
            while (isActive && _state.value.role == JamRole.LISTENER) {
                val remote = fetchLatestJamState(code)
                if (remote == null) {
                    missCount += 1
                    if (missCount >= 3 && syncedTrackId == null) {
                        _state.value = JamUiState(error = "Không tìm thấy phòng $code hoặc phòng đã đóng")
                        return@launch
                    }
                    delay(2_500L)
                    continue
                }
                missCount = 0
                if (!remote.active) {
                    _state.value = JamUiState(statusMessage = "${remote.hostName} đã kết thúc phòng nghe chung")
                    return@launch
                }
                _state.update {
                    it.copy(
                        busy = false,
                        hostName = remote.hostName,
                        currentTrackTitle = remote.track?.title,
                        statusMessage = if (remote.track != null) "Đang nghe cùng ${remote.hostName}" else "Đã vào phòng của ${remote.hostName}",
                        error = null,
                    )
                }
                val targetTrack = remote.track
                if (targetTrack != null) {
                    val durMs = (targetTrack.durationSec * 1000L).coerceAtLeast(0L)
                    val targetPos = computeSyncedPositionMs(
                        hostPosMs = remote.positionMs,
                        updatedAtMs = remote.updatedAtMs,
                        isPlaying = remote.isPlaying,
                        durationMs = durMs,
                    )
                    val curTrack = playerController.uiState.value.currentTrack
                    if (curTrack?.id != targetTrack.id) {
                        syncedTrackId = targetTrack.id
                        playerController.playTrack(targetTrack, listOf(targetTrack), QueueOrigin.AUTO_RADIO, "Jam · $code")
                        if (targetPos > 2_000L) {
                            delay(1_200L)
                            if (_state.value.role == JamRole.LISTENER && playerController.uiState.value.currentTrack?.id == targetTrack.id) {
                                playerController.seekTo(targetPos)
                            }
                        }
                        if (!remote.isPlaying) {
                            playerController.setPlayingState(false)
                        }
                    } else {
                        val localPos = playerController.progress.value.positionMs
                        if (shouldSeekToSync(localPos, targetPos)) {
                            playerController.seekTo(targetPos)
                        }
                        if (playerController.uiState.value.isPlaying != remote.isPlaying && !playerController.uiState.value.isBuffering) {
                            playerController.setPlayingState(remote.isPlaying)
                        }
                    }
                }
                delay(3_000L)
            }
        }
    }

    fun leaveRoom(silent: Boolean = false) {
        val prev = _state.value
        sessionJob?.cancel()
        sessionJob = null
        if (prev.role == JamRole.HOST && prev.roomCode.isNotBlank()) {
            val code = prev.roomCode
            scope.launch {
                publishJamState(
                    JamRemoteState(
                        roomCode = code,
                        hostId = lastHostId,
                        hostName = lastHostName,
                        track = null,
                        isPlaying = false,
                        positionMs = 0L,
                        updatedAtMs = System.currentTimeMillis(),
                        active = false,
                    )
                )
            }
        }
        _state.value = if (silent) JamUiState() else JamUiState(statusMessage = "Đã rời phòng nghe chung")
    }

    private suspend fun publishJamState(state: JamRemoteState): Boolean = withContext(Dispatchers.IO) {
        val token = SocialClient.ensureSocialToken() ?: return@withContext false
        runCatching {
            val body = JSONObject()
                .put("sender_id", state.hostId)
                .put("sender_name", state.hostName.take(40))
                .put("receiver_id", receiverIdForRoom(state.roomCode))
                .put("item_kind", JAM_STATE_KIND)
                .put("title", (state.track?.title ?: "Jam ${state.roomCode}").take(120))
                .put("subtitle", state.track?.artist?.take(80) ?: state.hostName)
                .put("note", if (state.active) "active" else "closed")
                .put("payload", encodeJamState(state))
            val req = Request.Builder()
                .url("${SocialClient.SOCIAL_URL}/rest/v1/shared_music")
                .post(body.toString().toRequestBody(JSON_MEDIA))
                .header("apikey", SocialClient.SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("Prefer", "return=minimal")
                .build()
            InnerTubeClient.httpClient.newCall(req).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    private suspend fun fetchLatestJamState(roomCode: String): JamRemoteState? = withContext(Dispatchers.IO) {
        val token = SocialClient.ensureSocialToken() ?: return@withContext null
        runCatching {
            val encRecv = URLEncoder.encode(receiverIdForRoom(roomCode), "UTF-8")
            val req = Request.Builder()
                .url("${SocialClient.SOCIAL_URL}/rest/v1/shared_music?select=payload,created_at&receiver_id=eq.$encRecv&item_kind=eq.$JAM_STATE_KIND&order=created_at.desc&limit=1")
                .get()
                .header("apikey", SocialClient.SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .build()
            InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val row = JSONArray(resp.body?.string().orEmpty()).optJSONObject(0) ?: return@runCatching null
                val parsed = decodeJamState(row.optJSONObject("payload")) ?: return@runCatching null
                // Phòng không hoạt động quá 20 phút tự coi là đã hết hạn
                if (parsed.active && System.currentTimeMillis() - parsed.updatedAtMs > 20 * 60_000L) {
                    parsed.copy(active = false)
                } else parsed
            }
        }.getOrNull()
    }

    companion object {
        const val JAM_STATE_KIND = "jam_state"
        private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

        fun receiverIdForRoom(roomCode: String): String = "__jam_${normalizeRoomCode(roomCode)}__"

        fun normalizeRoomCode(raw: String): String =
            raw.uppercase().filter { it.isLetterOrDigit() }.take(6)

        fun generateRoomCode(rng: java.util.Random = SecureRandom()): String = buildString(6) {
            repeat(6) { append(CODE_ALPHABET[rng.nextInt(CODE_ALPHABET.length)]) }
        }

        /** Tính mốc thời gian phát mục tiêu của phòng Jam có bù độ trễ mạng. */
        fun computeSyncedPositionMs(
            hostPosMs: Long,
            updatedAtMs: Long,
            isPlaying: Boolean,
            durationMs: Long = 0L,
            nowMs: Long = System.currentTimeMillis(),
        ): Long {
            val base = hostPosMs.coerceAtLeast(0L)
            val elapsed = if (isPlaying && updatedAtMs > 0L) (nowMs - updatedAtMs).coerceIn(0L, 120_000L) else 0L
            val target = base + elapsed
            return if (durationMs > 0L) target.coerceIn(0L, durationMs) else target
        }

        fun shouldSeekToSync(localPosMs: Long, targetPosMs: Long, thresholdMs: Long = 3_500L): Boolean =
            abs(localPosMs - targetPosMs) > thresholdMs

        internal fun encodeJamState(state: JamRemoteState): JSONObject = JSONObject()
            .put("roomCode", normalizeRoomCode(state.roomCode))
            .put("hostId", state.hostId)
            .put("hostName", state.hostName)
            .put("isPlaying", state.isPlaying)
            .put("positionMs", state.positionMs.coerceAtLeast(0L))
            .put("updatedAtMs", state.updatedAtMs)
            .put("active", state.active)
            .apply {
                state.track?.let { t ->
                    put(
                        "track",
                        JSONObject()
                            .put("id", t.id)
                            .put("title", t.title)
                            .put("artist", t.artist)
                            .put("durationSec", t.durationSec)
                            .put("thumbUrl", t.thumbUrl ?: JSONObject.NULL)
                            .put("source", t.source.name)
                            .put("localUri", t.localUri ?: JSONObject.NULL)
                    )
                }
            }

        internal fun decodeJamState(obj: JSONObject?): JamRemoteState? {
            if (obj == null) return null
            val code = normalizeRoomCode(obj.optString("roomCode"))
            if (code.isBlank()) return null
            val trObj = obj.optJSONObject("track")
            val track = trObj?.let { o ->
                val id = o.optString("id")
                if (id.isBlank()) null
                else Track(
                    id = id,
                    title = o.optString("title").ifBlank { "Không rõ tên bài" },
                    artist = o.optString("artist").ifBlank { "Không rõ nghệ sĩ" },
                    durationSec = o.optInt("durationSec", 0).coerceAtLeast(0),
                    thumbUrl = o.optString("thumbUrl").takeIf { it.isNotBlank() && it != "null" },
                    source = runCatching { TrackSource.valueOf(o.optString("source")) }.getOrDefault(TrackSource.YOUTUBE),
                    localUri = o.optString("localUri").takeIf { it.isNotBlank() && it != "null" },
                )
            }
            return JamRemoteState(
                roomCode = code,
                hostId = obj.optString("hostId"),
                hostName = obj.optString("hostName").ifBlank { "Host" },
                track = track,
                isPlaying = obj.optBoolean("isPlaying", false),
                positionMs = obj.optLong("positionMs", 0L).coerceAtLeast(0L),
                updatedAtMs = obj.optLong("updatedAtMs", 0L).coerceAtLeast(0L),
                active = obj.optBoolean("active", true),
            )
        }
    }
}

package com.tecymisut.player.data

import android.content.Context
import android.net.Uri
import com.tecymisut.player.model.ArtistStat
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.CommunityKind
import com.tecymisut.player.model.CommunityUpload
import com.tecymisut.player.model.DirectorySearchResult
import com.tecymisut.player.model.FriendEntry
import com.tecymisut.player.model.LeaderboardEntry
import com.tecymisut.player.model.LeaderboardTab
import com.tecymisut.player.model.MusicChatMessage
import com.tecymisut.player.model.NameEffect
import com.tecymisut.player.model.NameFont
import com.tecymisut.player.model.NowPlayingStatus
import com.tecymisut.player.model.ProfileCardEffect
import com.tecymisut.player.model.PublicProfileShowcase
import com.tecymisut.player.model.SharedMusicItem
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackReview
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.TrackStat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.time.Instant
import java.util.Calendar
import java.util.Locale

/**
 * Kết nối trực tiếp tới dự án Supabase cộng đồng riêng `tecymisut-social` (Singapore):
 * - Đăng nhập Google & sao lưu cá nhân giữ nguyên trên `SupabaseSync` (không mất nhạc cũ)
 * - Các tính năng cộng đồng tự động lấy phiên Anonymous Auth (im lặng, không cần đăng nhập lại):
 *   + Đăng nhạc cộng đồng & Kho Beat riêng (Storage bucket `community_audio` + bảng `community_tracks`)
 *   + Đánh giá sao (1..5 bước 0.5) bắt buộc trước khi bình luận (`track_reviews`)
 *   + Kết bạn qua lại theo mã USR# / tên & chia sẻ bài hát / danh sách phát / tuyển tập (`friendships`, `shared_music`)
 */
object SocialClient {
    const val SOCIAL_URL = "https://jccwgmnqvkxaxflhoihs.supabase.co"
    const val SOCIAL_KEY = "sb_publishable_7ukpwel0zi0QIkTuhj9CRQ_nUwZelWr"
    const val PROFILE_SHOWCASE_RECEIVER = "__profile__"
    const val PROFILE_SHOWCASE_KIND = "profile_showcase"
    const val PROFILE_LIKE_KIND = "profile_like"

    private val http = InnerTubeClient.httpClient
    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    private val authMutex = Mutex()

    @Volatile private var cachedToken: String? = null
    @Volatile private var cachedTokenExpSec: Long = 0L
    @Volatile private var lastShowcaseSig: String? = null

    fun friendCodeOf(userId: String): String =
        "USR#" + userId.replace("-", "").take(10).uppercase()

    /** Tự lấy JWT ẩn danh (Anonymous Auth) của dự án `tecymisut-social` để ghi dữ liệu an toàn qua RLS. */
    internal suspend fun ensureSocialToken(): String? {
        val nowSec = System.currentTimeMillis() / 1000L
        val current = cachedToken
        if (!current.isNullOrBlank() && nowSec < cachedTokenExpSec - 60L) return current
        return authMutex.withLock {
            val again = cachedToken
            if (!again.isNullOrBlank() && (System.currentTimeMillis() / 1000L) < cachedTokenExpSec - 60L) {
                return@withLock again
            }
            runCatching {
                val req = Request.Builder()
                    .url("$SOCIAL_URL/auth/v1/signup")
                    .post("{}".toRequestBody(JSON_MEDIA))
                    .header("apikey", SOCIAL_KEY)
                    .build()
                http.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@runCatching null
                    val o = JSONObject(resp.body?.string().orEmpty())
                    val tok = o.optString("access_token")
                    val exp = o.optLong("expires_at", (System.currentTimeMillis() / 1000L) + 3300L)
                    if (tok.isNotBlank()) {
                        cachedToken = tok
                        cachedTokenExpSec = exp
                        tok
                    } else null
                }
            }.getOrNull()
        }
    }

    private fun encodeQueryValue(raw: String): String =
        URLEncoder.encode(raw, "UTF-8").replace("+", "%20")

    fun normalizeFriendSearchQuery(raw: String): String {
        val cleaned = raw.trim()
            .removePrefix("@")
            .replace(Regex("[(),*\"']"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return cleaned.take(48)
    }

    fun currentMonthKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    /**
     * Đồng bộ danh bạ người dùng bằng POST rồi fallback PATCH (chỉ cập nhật cột được cấp GRANT UPDATE)
     * để tránh lỗi HTTP 403 (42501) khi dùng resolution=merge-duplicates trên bảng giới hạn cột.
     */
    suspend fun syncDirectoryEntry(session: AuthSession, displayName: String, avatarUrl: String?): Boolean =
        withContext(Dispatchers.IO) {
            val token = ensureSocialToken() ?: return@withContext false
            val safeName = displayName.trim().ifBlank { session.displayName.ifBlank { "Member" } }.take(40)
            val safeAvatar = avatarUrl?.takeIf { it.startsWith("http", ignoreCase = true) }
            val code = friendCodeOf(session.userId)
            val nowIso = Instant.now().toString()
            runCatching {
                val insertPayload = JSONObject()
                    .put("user_id", session.userId)
                    .put("friend_code", code)
                    .put("display_name", safeName)
                    .put("avatar_url", safeAvatar ?: JSONObject.NULL)
                    .put("updated_at", nowIso)
                val postReq = Request.Builder()
                    .url("$SOCIAL_URL/rest/v1/user_directory")
                    .post(insertPayload.toString().toRequestBody(JSON_MEDIA))
                    .header("apikey", SOCIAL_KEY)
                    .header("Authorization", "Bearer $token")
                    .header("Prefer", "return=minimal")
                    .build()
                val postCode = http.newCall(postReq).execute().use { it.code }
                if (postCode in 200..299) return@runCatching true
                if (postCode == 409) {
                    val patchPayload = JSONObject()
                        .put("friend_code", code)
                        .put("display_name", safeName)
                        .put("avatar_url", safeAvatar ?: JSONObject.NULL)
                        .put("updated_at", nowIso)
                    val encId = encodeQueryValue(session.userId)
                    val patchReq = Request.Builder()
                        .url("$SOCIAL_URL/rest/v1/user_directory?user_id=eq.$encId")
                        .patch(patchPayload.toString().toRequestBody(JSON_MEDIA))
                        .header("apikey", SOCIAL_KEY)
                        .header("Authorization", "Bearer $token")
                        .header("Prefer", "return=minimal")
                        .build()
                    return@runCatching http.newCall(patchReq).execute().use { it.isSuccessful }
                }
                false
            }.getOrDefault(false)
        }

    /** Tải ảnh đại diện (JPEG đã nén nhẹ) lên kho công khai để giữ nguyên avatar sau mỗi lần cập nhật / đổi máy. */
    suspend fun uploadProfileAvatar(userId: String, jpegBytes: ByteArray): String? = withContext(Dispatchers.IO) {
        if (jpegBytes.isEmpty() || jpegBytes.size > 4 * 1024 * 1024) return@withContext null
        val token = ensureSocialToken() ?: return@withContext null
        val safeUid = userId.replace(Regex("[^a-zA-Z0-9_-]"), "").ifBlank { "user" }
        val storagePath = "avatars/${safeUid}_${System.currentTimeMillis()}.jpg"
        runCatching {
            val req = Request.Builder()
                .url("$SOCIAL_URL/storage/v1/object/community_audio/$storagePath")
                .post(jpegBytes.toRequestBody("image/jpeg".toMediaType()))
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("x-upsert", "true")
                .build()
            http.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) "$SOCIAL_URL/storage/v1/object/public/community_audio/$storagePath" else null
            }
        }.getOrNull()
    }

    // ---- 1. Nhạc cộng đồng & Kho Beat ----
    suspend fun fetchCommunityTracks(kind: CommunityKind? = null, limit: Int = 30): List<CommunityUpload> =
        withContext(Dispatchers.IO) {
            try {
                val filter = if (kind != null) "&kind=eq.${kind.key}" else ""
                val req = Request.Builder()
                    .url("$SOCIAL_URL/rest/v1/community_tracks?select=*${filter}&order=play_count.desc,created_at.desc&limit=$limit")
                    .get()
                    .header("apikey", SOCIAL_KEY)
                    .build()
                http.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext emptyList()
                    val arr = JSONArray(resp.body?.string().orEmpty())
                    buildList {
                        for (i in 0 until arr.length()) {
                            val o = arr.optJSONObject(i) ?: continue
                            add(
                                CommunityUpload(
                                    id = o.optString("id"),
                                    kind = if (o.optString("kind") == "beat") CommunityKind.BEAT else CommunityKind.SONG,
                                    title = o.optString("title"),
                                    artist = o.optString("artist"),
                                    genre = o.optString("genre").ifBlank { "New Wave" },
                                    bpm = if (o.isNull("bpm")) null else o.optInt("bpm"),
                                    audioUrl = o.optString("audio_url"),
                                    coverUrl = o.optString("cover_url").takeIf { it.isNotBlank() && it != "null" },
                                    playCount = o.optInt("play_count", 0),
                                    uploaderName = o.optString("uploader_name").ifBlank { "Member" },
                                )
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

    suspend fun uploadCommunityAudio(
        context: Context,
        session: AuthSession,
        audioUri: Uri,
        kind: CommunityKind,
        title: String,
        artist: String,
        genre: String,
        bpm: Int?,
        uploaderName: String,
    ): Result<CommunityUpload> = withContext(Dispatchers.IO) {
        runCatching {
            val token = ensureSocialToken() ?: error("Không kết nối được máy chủ cộng đồng")
            val bytes = context.contentResolver.openInputStream(audioUri)?.use { it.readBytes() }
                ?: error("Không đọc được tệp âm thanh")
            if (bytes.size > 24 * 1024 * 1024) error("Tệp tối đa 24 MB")
            val mime = context.contentResolver.getType(audioUri)?.takeIf { it.startsWith("audio/") } ?: "audio/mpeg"
            val ext = when {
                mime.contains("wav") -> "wav"
                mime.contains("mp4") || mime.contains("m4a") -> "m4a"
                mime.contains("flac") -> "flac"
                else -> "mp3"
            }
            val safeUid = session.userId.replace(Regex("[^a-zA-Z0-9_-]"), "")
            val storagePath = "$safeUid/${kind.key}_${System.currentTimeMillis()}.$ext"
            val uploadReq = Request.Builder()
                .url("$SOCIAL_URL/storage/v1/object/community_audio/$storagePath")
                .post(bytes.toRequestBody(mime.toMediaType()))
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("x-upsert", "true")
                .build()
            http.newCall(uploadReq).execute().use { resp ->
                if (!resp.isSuccessful) error("Tải file âm thanh lên lỗi (${resp.code})")
            }

            val publicUrl = "$SOCIAL_URL/storage/v1/object/public/community_audio/$storagePath"
            val row = JSONObject()
                .put("owner_uid", session.userId)
                .put("uploader_name", uploaderName.ifBlank { session.displayName })
                .put("kind", kind.key)
                .put("title", title.trim().take(120))
                .put("artist", artist.trim().take(80))
                .put("genre", genre.ifBlank { "New Wave" })
                .put("bpm", bpm ?: JSONObject.NULL)
                .put("audio_url", publicUrl)
                .put("cover_url", session.avatarUrl ?: JSONObject.NULL)

            val insertReq = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/community_tracks")
                .post(row.toString().toRequestBody(JSON_MEDIA))
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("Prefer", "return=representation")
                .build()
            http.newCall(insertReq).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error("Lưu thông tin bài lỗi (${resp.code})")
                val o = JSONArray(raw).getJSONObject(0)
                CommunityUpload(
                    id = o.optString("id"),
                    kind = kind,
                    title = o.optString("title"),
                    artist = o.optString("artist"),
                    genre = o.optString("genre"),
                    bpm = if (o.isNull("bpm")) null else o.optInt("bpm"),
                    audioUrl = o.optString("audio_url"),
                    coverUrl = o.optString("cover_url").takeIf { it.isNotBlank() && it != "null" },
                    playCount = 0,
                    uploaderName = o.optString("uploader_name"),
                )
            }
        }
    }

    suspend fun incrementCommunityPlay(communityTrackId: String) = withContext(Dispatchers.IO) {
        val rawUuid = communityTrackId.removePrefix("comm:")
        if (rawUuid.length < 20) return@withContext
        runCatching {
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/rpc/increment_community_play")
                .post(JSONObject().put("p_id", rawUuid).toString().toRequestBody(JSON_MEDIA))
                .header("apikey", SOCIAL_KEY)
                .build()
            http.newCall(req).execute().close()
        }
    }

    // ---- 2. Đánh giá sao (1.0..5.0 bước 0.5) & Bình luận ----
    fun isValidHalfStarRating(rating: Float): Boolean {
        val doubled = rating * 2f
        return rating in 1.0f..5.0f && kotlin.math.abs(doubled - kotlin.math.round(doubled)) < 0.01f
    }

    suspend fun fetchReviews(trackId: String): List<TrackReview> = withContext(Dispatchers.IO) {
        try {
            val enc = URLEncoder.encode(trackId, "UTF-8")
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/track_reviews?select=*&track_id=eq.$enc&order=created_at.desc&limit=40")
                .get()
                .header("apikey", SOCIAL_KEY)
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val arr = JSONArray(resp.body?.string().orEmpty())
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val ms = runCatching { Instant.parse(o.optString("created_at")).toEpochMilli() }.getOrDefault(0L)
                        add(
                            TrackReview(
                                id = o.optString("id"),
                                trackId = o.optString("track_id"),
                                userId = o.optString("user_id"),
                                userName = o.optString("user_name").ifBlank { "User" },
                                rating = o.optDouble("rating", 5.0).toFloat(),
                                comment = o.optString("comment"),
                                createdAtMs = ms,
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun submitReview(
        session: AuthSession,
        trackId: String,
        userName: String,
        rating: Float,
        comment: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (!isValidHalfStarRating(rating)) error("Vui lòng chọn số sao từ 1 đến 5 (bước 0.5)")
            val clean = comment.trim()
            if (clean.isEmpty()) error("Hãy viết nhận xét ngắn cho bài hát")
            val token = ensureSocialToken() ?: error("Không kết nối được máy chủ đánh giá")
            val body = JSONObject()
                .put("track_id", trackId)
                .put("user_id", session.userId)
                .put("user_name", userName.ifBlank { session.displayName })
                .put("rating", rating.toDouble())
                .put("comment", clean.take(500))
            val postReq = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/track_reviews")
                .post(body.toString().toRequestBody(JSON_MEDIA))
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("Prefer", "return=minimal")
                .build()
            val postCode = http.newCall(postReq).execute().use { it.code }
            if (postCode == 409) {
                val patchBody = JSONObject()
                    .put("user_name", userName.ifBlank { session.displayName })
                    .put("rating", rating.toDouble())
                    .put("comment", clean.take(500))
                val encTrack = encodeQueryValue(trackId)
                val encUser = encodeQueryValue(session.userId)
                val patchReq = Request.Builder()
                    .url("$SOCIAL_URL/rest/v1/track_reviews?track_id=eq.$encTrack&user_id=eq.$encUser")
                    .patch(patchBody.toString().toRequestBody(JSON_MEDIA))
                    .header("apikey", SOCIAL_KEY)
                    .header("Authorization", "Bearer $token")
                    .header("Prefer", "return=minimal")
                    .build()
                http.newCall(patchReq).execute().use { resp ->
                    if (!resp.isSuccessful) error("Cập nhật đánh giá lỗi (${resp.code})")
                }
            } else if (postCode !in 200..299) {
                error("Gửi đánh giá lỗi ($postCode)")
            }
        }
    }

    // ---- 3. Kết bạn & Chia sẻ âm nhạc ----
    suspend fun searchDirectory(session: AuthSession, query: String): DirectorySearchResult = withContext(Dispatchers.IO) {
        val q = normalizeFriendSearchQuery(query)
        if (q.isEmpty()) return@withContext DirectorySearchResult(emptyList())
        try {
            val enc = encodeQueryValue("*$q*")
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/user_directory?select=*&or=(friend_code.ilike.$enc,display_name.ilike.$enc)&limit=25")
                .get()
                .header("apikey", SOCIAL_KEY)
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext DirectorySearchResult(emptyList(), error = "Lỗi tìm kiếm máy chủ (${resp.code})")
                }
                val arr = JSONArray(resp.body?.string().orEmpty())
                var matchedSelf = false
                val users = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val uid = o.optString("user_id")
                        if (uid.isBlank()) continue
                        if (uid == session.userId) {
                            matchedSelf = true
                            continue
                        }
                        add(
                            FriendEntry(
                                userId = uid,
                                friendCode = o.optString("friend_code"),
                                displayName = o.optString("display_name"),
                                avatarUrl = o.optString("avatar_url").takeIf { it.isNotBlank() && it != "null" },
                                status = "none",
                                incoming = false,
                            )
                        )
                    }
                }
                DirectorySearchResult(users = users, matchedSelf = matchedSelf)
            }
        } catch (e: Exception) {
            DirectorySearchResult(emptyList(), error = "Không kết nối được máy chủ: ${e.message ?: "kiểm tra mạng"}")
        }
    }

    /** Lấy danh sách người dùng gần đây trên Tecymisut để gợi ý kết bạn nhanh 1 chạm. */
    suspend fun fetchSuggestedUsers(session: AuthSession, limit: Int = 15): List<FriendEntry> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/user_directory?select=*&order=updated_at.desc&limit=${limit + 2}")
                .get()
                .header("apikey", SOCIAL_KEY)
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val arr = JSONArray(resp.body?.string().orEmpty())
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val uid = o.optString("user_id")
                        if (uid.isBlank() || uid == session.userId) continue
                        add(
                            FriendEntry(
                                userId = uid,
                                friendCode = o.optString("friend_code"),
                                displayName = o.optString("display_name").ifBlank { "Member" },
                                avatarUrl = o.optString("avatar_url").takeIf { it.isNotBlank() && it != "null" },
                                status = "none",
                                incoming = false,
                            )
                        )
                        if (size >= limit) break
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchFriends(session: AuthSession): List<FriendEntry> = withContext(Dispatchers.IO) {
        val token = ensureSocialToken() ?: return@withContext emptyList()
        try {
            val encMe = URLEncoder.encode(session.userId, "UTF-8")
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/friendships?select=*&or=(requester_id.eq.$encMe,addressee_id.eq.$encMe)")
                .get()
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .build()
            val pairs = http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val arr = JSONArray(resp.body?.string().orEmpty())
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val reqId = o.optString("requester_id")
                        val addId = o.optString("addressee_id")
                        val otherId = if (reqId == session.userId) addId else reqId
                        add(Triple(otherId, o.optString("status"), addId == session.userId))
                    }
                }
            }
            if (pairs.isEmpty()) return@withContext emptyList()
            val idsParam = pairs.joinToString(",") { URLEncoder.encode(it.first, "UTF-8") }
            val dirReq = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/user_directory?select=*&user_id=in.($idsParam)")
                .get()
                .header("apikey", SOCIAL_KEY)
                .build()
            val dirMap = HashMap<String, JSONObject>()
            http.newCall(dirReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    val arr = JSONArray(resp.body?.string().orEmpty())
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        dirMap[o.optString("user_id")] = o
                    }
                }
            }
            pairs.map { (otherId, status, incoming) ->
                val d = dirMap[otherId]
                FriendEntry(
                    userId = otherId,
                    friendCode = d?.optString("friend_code") ?: friendCodeOf(otherId),
                    displayName = d?.optString("display_name")?.ifBlank { "Bạn bè" } ?: "Bạn bè",
                    avatarUrl = d?.optString("avatar_url")?.takeIf { it.isNotBlank() && it != "null" },
                    status = status,
                    incoming = incoming,
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun sendFriendRequest(session: AuthSession, addresseeId: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (addresseeId == session.userId) error("Không thể tự kết bạn với chính mình")
            val token = ensureSocialToken() ?: error("Không kết nối được máy chủ bạn bè")
            // Nếu đối phương đã gửi lời mời trước đó → tự chấp nhận thành bạn bè luôn
            val encMe = encodeQueryValue(session.userId)
            val encOther = encodeQueryValue(addresseeId)
            val checkReq = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/friendships?select=status&requester_id=eq.$encOther&addressee_id=eq.$encMe&limit=1")
                .get()
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .build()
            val reverseStatus = http.newCall(checkReq).execute().use { resp ->
                if (!resp.isSuccessful) null
                else JSONArray(resp.body?.string().orEmpty()).optJSONObject(0)?.optString("status")
            }
            if (reverseStatus == "accepted") return@runCatching "Hai bạn đã là bạn bè"
            if (reverseStatus == "pending") {
                acceptFriend(session, addresseeId).getOrThrow()
                return@runCatching "Đã chấp nhận lời mời và trở thành bạn bè!"
            }

            val body = JSONObject()
                .put("requester_id", session.userId)
                .put("addressee_id", addresseeId)
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/friendships")
                .post(body.toString().toRequestBody(JSON_MEDIA))
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("Prefer", "return=minimal")
                .build()
            http.newCall(req).execute().use { resp ->
                if (resp.code == 409) return@runCatching "Bạn đã gửi lời mời trước đó"
                if (!resp.isSuccessful) error("Gửi lời mời lỗi (${resp.code})")
            }
            "Đã gửi lời mời kết bạn"
        }
    }

    suspend fun acceptFriend(session: AuthSession, requesterId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val token = ensureSocialToken() ?: error("Không kết nối được máy chủ bạn bè")
            val encReq = URLEncoder.encode(requesterId, "UTF-8")
            val encMe = URLEncoder.encode(session.userId, "UTF-8")
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/friendships?requester_id=eq.$encReq&addressee_id=eq.$encMe")
                .patch(JSONObject().put("status", "accepted").toString().toRequestBody(JSON_MEDIA))
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("Prefer", "return=minimal")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Chấp nhận kết bạn lỗi (${resp.code})")
            }
        }
    }

    suspend fun shareMusicToFriend(
        session: AuthSession,
        receiverId: String,
        senderName: String,
        itemKind: String,
        title: String,
        subtitle: String,
        note: String,
        tracks: List<Track>,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val token = ensureSocialToken() ?: error("Không kết nối được máy chủ chia sẻ")
            val arr = JSONArray()
            tracks.take(30).forEach { t ->
                arr.put(
                    JSONObject()
                        .put("id", t.id)
                        .put("title", t.title)
                        .put("artist", t.artist)
                        .put("durationSec", t.durationSec)
                        .put("thumbUrl", t.thumbUrl)
                        .put("source", t.source.name)
                        .put("localUri", t.localUri)
                )
            }
            val body = JSONObject()
                .put("sender_id", session.userId)
                .put("sender_name", senderName.ifBlank { session.displayName })
                .put("receiver_id", receiverId)
                .put("item_kind", itemKind)
                .put("title", title.take(120))
                .put("subtitle", subtitle.take(120))
                .put("note", note.take(240))
                .put("payload", JSONObject().put("tracks", arr))
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/shared_music")
                .post(body.toString().toRequestBody(JSON_MEDIA))
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("Prefer", "return=minimal")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Chia sẻ lỗi (${resp.code})")
            }
        }
    }

    suspend fun fetchSharedInbox(session: AuthSession): List<SharedMusicItem> = withContext(Dispatchers.IO) {
        val token = ensureSocialToken() ?: return@withContext emptyList()
        try {
            val encMe = URLEncoder.encode(session.userId, "UTF-8")
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/shared_music?select=*&receiver_id=eq.$encMe&item_kind=not.in.($PROFILE_SHOWCASE_KIND,$PROFILE_LIKE_KIND)&order=created_at.desc&limit=25")
                .get()
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val arr = JSONArray(resp.body?.string().orEmpty())
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val tArr = o.optJSONObject("payload")?.optJSONArray("tracks")
                        val tracks = mutableListOf<Track>()
                        if (tArr != null) {
                            for (j in 0 until tArr.length()) {
                                val t = tArr.optJSONObject(j) ?: continue
                                val src = runCatching { TrackSource.valueOf(t.optString("source")) }.getOrDefault(TrackSource.YOUTUBE)
                                tracks.add(
                                    Track(
                                        id = t.optString("id"),
                                        title = t.optString("title"),
                                        artist = t.optString("artist"),
                                        durationSec = t.optInt("durationSec", 0),
                                        thumbUrl = t.optString("thumbUrl").takeIf { it.isNotBlank() && it != "null" },
                                        source = src,
                                        localUri = t.optString("localUri").takeIf { it.isNotBlank() && it != "null" },
                                    )
                                )
                            }
                        }
                        if (tracks.isEmpty()) continue
                        add(
                            SharedMusicItem(
                                id = o.optString("id"),
                                senderName = o.optString("sender_name"),
                                itemKind = o.optString("item_kind"),
                                title = o.optString("title"),
                                subtitle = o.optString("subtitle"),
                                note = o.optString("note"),
                                tracks = tracks,
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    // ---- 4. Bảng xếp hạng thời lượng nghe nhạc ----
    suspend fun syncListeningStats(
        session: AuthSession,
        displayName: String,
        avatarUrl: String?,
        totalSeconds: Long,
        monthSeconds: Long,
        totalPlays: Int,
        topArtist: String?,
    ): Boolean = withContext(Dispatchers.IO) {
        val token = ensureSocialToken() ?: return@withContext false
        val safeName = displayName.trim().ifBlank { session.displayName.ifBlank { "Member" } }.take(40)
        val safeAvatar = avatarUrl?.takeIf { it.startsWith("http", ignoreCase = true) }
        val code = friendCodeOf(session.userId)
        val mKey = currentMonthKey()
        val nowIso = Instant.now().toString()
        runCatching {
            val postPayload = JSONObject()
                .put("user_id", session.userId)
                .put("friend_code", code)
                .put("display_name", safeName)
                .put("avatar_url", safeAvatar ?: JSONObject.NULL)
                .put("total_seconds", totalSeconds.coerceAtLeast(0L))
                .put("month_seconds", monthSeconds.coerceAtLeast(0L))
                .put("month_key", mKey)
                .put("total_plays", totalPlays.coerceAtLeast(0))
                .put("top_artist", topArtist?.take(60) ?: JSONObject.NULL)
                .put("updated_at", nowIso)
            val postReq = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/listening_leaderboard")
                .post(postPayload.toString().toRequestBody(JSON_MEDIA))
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("Prefer", "return=minimal")
                .build()
            val postCode = http.newCall(postReq).execute().use { it.code }
            if (postCode in 200..299) return@runCatching true
            if (postCode == 409) {
                val patchPayload = JSONObject()
                    .put("friend_code", code)
                    .put("display_name", safeName)
                    .put("avatar_url", safeAvatar ?: JSONObject.NULL)
                    .put("total_seconds", totalSeconds.coerceAtLeast(0L))
                    .put("month_seconds", monthSeconds.coerceAtLeast(0L))
                    .put("month_key", mKey)
                    .put("total_plays", totalPlays.coerceAtLeast(0))
                    .put("top_artist", topArtist?.take(60) ?: JSONObject.NULL)
                    .put("updated_at", nowIso)
                val encId = encodeQueryValue(session.userId)
                val patchReq = Request.Builder()
                    .url("$SOCIAL_URL/rest/v1/listening_leaderboard?user_id=eq.$encId")
                    .patch(patchPayload.toString().toRequestBody(JSON_MEDIA))
                    .header("apikey", SOCIAL_KEY)
                    .header("Authorization", "Bearer $token")
                    .header("Prefer", "return=minimal")
                    .build()
                return@runCatching http.newCall(patchReq).execute().use { it.isSuccessful }
            }
            false
        }.getOrDefault(false)
    }

    suspend fun fetchListeningLeaderboard(tab: LeaderboardTab, limit: Int = 50): List<LeaderboardEntry> =
        withContext(Dispatchers.IO) {
            try {
                val mKey = currentMonthKey()
                val query = when (tab) {
                    LeaderboardTab.MONTH -> "select=*&month_key=eq.$mKey&order=month_seconds.desc,total_plays.desc&limit=$limit"
                    LeaderboardTab.ALL, LeaderboardTab.FRIENDS -> "select=*&order=total_seconds.desc,total_plays.desc&limit=$limit"
                }
                val byId = LinkedHashMap<String, LeaderboardEntry>()
                val req = Request.Builder()
                    .url("$SOCIAL_URL/rest/v1/listening_leaderboard?$query")
                    .get()
                    .header("apikey", SOCIAL_KEY)
                    .build()
                http.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val arr = JSONArray(resp.body?.string().orEmpty())
                        for (i in 0 until arr.length()) {
                            val o = arr.optJSONObject(i) ?: continue
                            val uid = o.optString("user_id")
                            if (uid.isBlank()) continue
                            byId[uid] = LeaderboardEntry(
                                userId = uid,
                                friendCode = o.optString("friend_code").ifBlank { friendCodeOf(uid) },
                                displayName = o.optString("display_name").ifBlank { "Member" },
                                avatarUrl = o.optString("avatar_url").takeIf { it.isNotBlank() && it != "null" },
                                totalSeconds = o.optLong("total_seconds", 0L).coerceAtLeast(0L),
                                monthSeconds = o.optLong("month_seconds", 0L).coerceAtLeast(0L),
                                monthKey = o.optString("month_key").ifBlank { mKey },
                                totalPlays = o.optInt("total_plays", 0).coerceAtLeast(0),
                                topArtist = o.optString("top_artist").takeIf { it.isNotBlank() && it != "null" },
                            )
                        }
                    }
                }
                // Gộp thêm toàn bộ thành viên đã có trong user_directory (người dùng chưa kịp mở bản mới vẫn hiện trên BXH)
                runCatching {
                    val dirReq = Request.Builder()
                        .url("$SOCIAL_URL/rest/v1/user_directory?select=*&order=updated_at.desc&limit=$limit")
                        .get()
                        .header("apikey", SOCIAL_KEY)
                        .build()
                    http.newCall(dirReq).execute().use { resp ->
                        if (resp.isSuccessful) {
                            val arr = JSONArray(resp.body?.string().orEmpty())
                            for (i in 0 until arr.length()) {
                                val o = arr.optJSONObject(i) ?: continue
                                val uid = o.optString("user_id")
                                if (uid.isBlank() || uid in byId) continue
                                byId[uid] = LeaderboardEntry(
                                    userId = uid,
                                    friendCode = o.optString("friend_code").ifBlank { friendCodeOf(uid) },
                                    displayName = o.optString("display_name").ifBlank { "Member" },
                                    avatarUrl = o.optString("avatar_url").takeIf { it.isNotBlank() && it != "null" },
                                    totalSeconds = 0L,
                                    monthSeconds = 0L,
                                    monthKey = mKey,
                                    totalPlays = 0,
                                    topArtist = null,
                                )
                            }
                        }
                    }
                }
                byId.values.toList()
            } catch (_: Exception) {
                emptyList()
            }
        }

    /** Gộp dữ liệu máy chủ với số liệu nghe trực tiếp của bản thân, lọc theo tab và xếp hạng giảm dần. */
    fun mergeAndRankLeaderboard(
        remote: List<LeaderboardEntry>,
        selfEntry: LeaderboardEntry?,
        tab: LeaderboardTab,
        acceptedFriendIds: Set<String> = emptySet(),
        currentMonth: String = currentMonthKey(),
    ): List<LeaderboardEntry> {
        val byId = LinkedHashMap<String, LeaderboardEntry>()
        remote.forEach { e ->
            val sameMonth = e.monthKey == currentMonth
            val normalizedMonthSec = if (sameMonth) e.monthSeconds else 0L
            val normalizedMonthPlays = if (sameMonth && normalizedMonthSec > 0L) e.monthPlays.coerceAtLeast(0) else 0
            byId[e.userId] = e.copy(
                monthSeconds = normalizedMonthSec,
                monthPlays = normalizedMonthPlays,
                monthKey = currentMonth,
            )
        }
        if (selfEntry != null) {
            val prev = byId[selfEntry.userId]
            val merged = if (prev != null) {
                val mergedMonthSec = maxOf(prev.monthSeconds, selfEntry.monthSeconds)
                selfEntry.copy(
                    totalSeconds = maxOf(prev.totalSeconds, selfEntry.totalSeconds),
                    monthSeconds = mergedMonthSec,
                    totalPlays = maxOf(prev.totalPlays, selfEntry.totalPlays),
                    monthPlays = if (mergedMonthSec > 0L) maxOf(prev.monthPlays, selfEntry.monthPlays) else 0,
                    topArtist = selfEntry.topArtist ?: prev.topArtist,
                )
            } else {
                selfEntry.copy(monthPlays = if (selfEntry.monthSeconds > 0L) selfEntry.monthPlays else 0)
            }
            byId[selfEntry.userId] = merged
        }
        val filtered = when (tab) {
            LeaderboardTab.FRIENDS -> {
                val allowed = acceptedFriendIds + listOfNotNull(selfEntry?.userId)
                byId.values.filter { it.userId in allowed }
            }
            LeaderboardTab.MONTH, LeaderboardTab.ALL -> byId.values.toList()
        }
        return filtered.sortedWith(
            compareByDescending<LeaderboardEntry> {
                if (tab == LeaderboardTab.MONTH) it.monthSeconds else it.totalSeconds
            }.thenByDescending {
                if (tab == LeaderboardTab.MONTH) it.monthPlays else it.totalPlays
            }.thenBy { it.displayName.lowercase(Locale.ROOT) }
        )
    }

    // ---- 5. Hồ sơ công khai (Khung AVT · Hiệu ứng tên · Danh hiệu · Top 3 bài & nghệ sĩ) ----
    fun encodePublicProfileShowcase(showcase: PublicProfileShowcase): JSONObject {
        val tracksArr = JSONArray().apply {
            showcase.topTracks.take(3).forEach { t ->
                put(
                    JSONObject()
                        .put("trackId", t.trackId)
                        .put("title", t.title.take(100))
                        .put("artist", t.artist.take(80))
                        .put("thumbUrl", t.thumbUrl ?: JSONObject.NULL)
                        .put("playCount", t.playCount)
                        .put("totalSec", t.totalSec)
                )
            }
        }
        val artistsArr = JSONArray().apply {
            showcase.topArtists.take(3).forEach { a ->
                put(
                    JSONObject()
                        .put("artist", a.artist.take(80))
                        .put("playCount", a.playCount)
                        .put("totalSec", a.totalSec)
                        .put("thumbUrl", a.thumbUrl ?: JSONObject.NULL)
                )
            }
        }
        val rankedArr = JSONArray().apply {
            showcase.rankedTracks.filter { it.totalSec >= 600 }.take(80).forEach { t ->
                put(
                    JSONObject()
                        .put("trackId", t.trackId)
                        .put("title", t.title.take(100))
                        .put("artist", t.artist.take(80))
                        .put("thumbUrl", t.thumbUrl ?: JSONObject.NULL)
                        .put("playCount", t.playCount)
                        .put("totalSec", t.totalSec)
                )
            }
        }
        return JSONObject()
            .put("displayName", showcase.displayName.take(40))
            .put("avatarUrl", showcase.avatarUrl ?: JSONObject.NULL)
            .put("cardColorHex", showcase.cardColorHex)
            .put("avatarFrame", showcase.avatarFrame.name)
            .put("nameEffect", showcase.nameEffect.name)
            .put("nameFont", showcase.nameFont.name)
            .put("profileCardEffect", showcase.profileCardEffect.name)
            .put("profileBanner", showcase.profileBanner)
            .put("titleId", showcase.titleId ?: JSONObject.NULL)
            .put("totalSeconds", showcase.totalSeconds.coerceAtLeast(0L))
            .put("monthSeconds", showcase.monthSeconds.coerceAtLeast(0L))
            .put("totalPlays", showcase.totalPlays.coerceAtLeast(0))
            .put("monthPlays", showcase.monthPlays.coerceAtLeast(0))
            .put("monthKey", showcase.monthKey.ifBlank { currentMonthKey() })
            .put("topTracks", tracksArr)
            .put("rankedTracks", rankedArr)
            .put("topArtists", artistsArr)
            .put("profileUpdatedAtMs", showcase.profileUpdatedAtMs)
            .put("nameUpdatedAtMs", showcase.nameUpdatedAtMs)
            .apply {
                if (showcase.economy != null) {
                    put("economy", LibraryStore.encodeEconomyJson(showcase.economy))
                }
                showcase.nowPlaying?.let { np ->
                    put(
                        "nowPlaying",
                        JSONObject()
                            .put("trackId", np.trackId.take(64))
                            .put("title", np.title.take(100))
                            .put("artist", np.artist.take(80))
                            .put("thumbUrl", np.thumbUrl ?: JSONObject.NULL)
                            .put("isPlaying", np.isPlaying)
                            .put("updatedAtMs", np.updatedAtMs)
                    )
                }
            }
    }

    fun decodePublicProfileShowcase(
        userId: String,
        friendCode: String,
        displayName: String,
        avatarUrl: String?,
        payload: JSONObject?,
        fallbackTotalSec: Long = 0L,
        fallbackMonthSec: Long = 0L,
        fallbackPlays: Int = 0,
    ): PublicProfileShowcase {
        if (payload == null) {
            return PublicProfileShowcase(
                userId = userId,
                friendCode = friendCode.ifBlank { friendCodeOf(userId) },
                displayName = displayName.ifBlank { "Member" },
                avatarUrl = avatarUrl,
                totalSeconds = fallbackTotalSec,
                monthSeconds = fallbackMonthSec,
                totalPlays = fallbackPlays,
            )
        }
        val frame = runCatching { AvatarFrame.valueOf(payload.optString("avatarFrame")) }.getOrDefault(AvatarFrame.NONE).let { if (it.isExperimental) AvatarFrame.NONE else it }
        val effect = runCatching { NameEffect.valueOf(payload.optString("nameEffect")) }.getOrDefault(NameEffect.DEFAULT)
        val font = runCatching { NameFont.valueOf(payload.optString("nameFont")) }.getOrDefault(NameFont.DEFAULT)
        val cardEffect = runCatching { ProfileCardEffect.valueOf(payload.optString("profileCardEffect")) }.getOrDefault(ProfileCardEffect.NONE)
        val bannerId = payload.optString("profileBanner").takeIf { it.isNotBlank() && it != "null" } ?: "BANNER_DEFAULT"
        val titleId = payload.optString("titleId").takeIf { it.isNotBlank() && it != "null" }
        val topTracks = buildList {
            val arr = payload.optJSONArray("topTracks")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("trackId")
                    val title = o.optString("title")
                    if (id.isBlank() || title.isBlank()) continue
                    add(
                        TrackStat(
                            trackId = id,
                            title = title,
                            artist = o.optString("artist"),
                            thumbUrl = o.optString("thumbUrl").takeIf { it.isNotBlank() && it != "null" },
                            playCount = o.optInt("playCount", 0).coerceAtLeast(0),
                            totalSec = o.optInt("totalSec", 0).coerceAtLeast(0),
                        )
                    )
                }
            }
        }.take(3)
        val rankedTracks = buildList {
            val arr = payload.optJSONArray("rankedTracks")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("trackId")
                    val title = o.optString("title")
                    val sec = o.optInt("totalSec", 0).coerceAtLeast(0)
                    if (id.isBlank() || title.isBlank() || sec < 600) continue
                    add(
                        TrackStat(
                            trackId = id,
                            title = title,
                            artist = o.optString("artist"),
                            thumbUrl = o.optString("thumbUrl").takeIf { it.isNotBlank() && it != "null" },
                            playCount = o.optInt("playCount", 0).coerceAtLeast(0),
                            totalSec = sec,
                        )
                    )
                }
            }
        }.take(80)
        val topArtists = buildList {
            val arr = payload.optJSONArray("topArtists")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val artist = o.optString("artist")
                    if (artist.isBlank()) continue
                    add(
                        ArtistStat(
                            artist = artist,
                            playCount = o.optInt("playCount", 0).coerceAtLeast(0),
                            totalSec = o.optInt("totalSec", 0).coerceAtLeast(0),
                            thumbUrl = o.optString("thumbUrl").takeIf { it.isNotBlank() && it != "null" },
                        )
                    )
                }
            }
        }.take(3)
        val eco = payload.optJSONObject("economy")?.let { LibraryStore.decodeEconomyJson(it) }
        val nowPlaying = payload.optJSONObject("nowPlaying")?.let { np ->
            val npTitle = np.optString("title")
            if (npTitle.isBlank()) null
            else NowPlayingStatus(
                trackId = np.optString("trackId"),
                title = npTitle,
                artist = np.optString("artist"),
                thumbUrl = np.optString("thumbUrl").takeIf { it.isNotBlank() && it != "null" },
                isPlaying = np.optBoolean("isPlaying", false),
                updatedAtMs = np.optLong("updatedAtMs", 0L).coerceAtLeast(0L),
            )
        }
        val curMonth = currentMonthKey()
        val payloadMonthKey = payload.optString("monthKey")
        val isSameMonth = payloadMonthKey == curMonth
        val resolvedMonthSec = if (isSameMonth) maxOf(payload.optLong("monthSeconds", 0L), fallbackMonthSec) else fallbackMonthSec
        val resolvedMonthPlays = if (isSameMonth && resolvedMonthSec > 0L) payload.optInt("monthPlays", 0).coerceAtLeast(0) else 0
        return PublicProfileShowcase(
            userId = userId,
            friendCode = friendCode.ifBlank { friendCodeOf(userId) },
            displayName = payload.optString("displayName").takeIf { it.isNotBlank() && it != "null" } ?: displayName.ifBlank { "Member" },
            avatarUrl = payload.optString("avatarUrl").takeIf { it.isNotBlank() && it != "null" } ?: avatarUrl,
            cardColorHex = payload.optLong("cardColorHex", 0xFF142E27),
            avatarFrame = frame,
            nameEffect = effect,
            nameFont = font,
            profileCardEffect = cardEffect,
            profileBanner = bannerId,
            titleId = titleId,
            totalSeconds = maxOf(payload.optLong("totalSeconds", 0L), fallbackTotalSec),
            monthSeconds = resolvedMonthSec,
            totalPlays = maxOf(payload.optInt("totalPlays", 0), fallbackPlays),
            monthPlays = resolvedMonthPlays,
            monthKey = curMonth,
            topTracks = topTracks,
            rankedTracks = rankedTracks,
            topArtists = topArtists,
            profileUpdatedAtMs = payload.optLong("profileUpdatedAtMs", 0L).coerceAtLeast(0L),
            nameUpdatedAtMs = payload.optLong("nameUpdatedAtMs", 0L).coerceAtLeast(0L),
            economy = eco,
            nowPlaying = nowPlaying,
        )
    }

    fun showcaseFingerprint(showcase: PublicProfileShowcase): String {
        val raw = buildString {
            append(showcase.displayName.trim()).append('|')
            append(showcase.nameUpdatedAtMs).append('|')
            append(showcase.avatarUrl.orEmpty()).append('|')
            append(showcase.cardColorHex).append('|')
            append(showcase.avatarFrame.name).append('|')
            append(showcase.nameEffect.name).append('|')
            append(showcase.nameFont.name).append('|')
            append(showcase.profileCardEffect.name).append('|')
            append(showcase.profileBanner).append('|')
            append(showcase.titleId.orEmpty()).append('|')
            append(showcase.totalSeconds / 60L).append('|')
            append(showcase.monthSeconds / 60L).append('|')
            append(showcase.totalPlays).append('|')
            append(showcase.monthPlays).append('|')
            append(showcase.monthKey.ifBlank { currentMonthKey() }).append('|')
            append(showcase.rankedTracks.size).append('|')
            append(showcase.rankedTracks.sumOf { it.totalSec / 600 }).append('|')
            showcase.topTracks.take(3).forEach { append(it.trackId).append(':').append(it.playCount).append(',') }
            append('|')
            showcase.topArtists.take(3).forEach { append(it.artist).append(':').append(it.playCount).append(',') }
            showcase.economy?.let { e ->
                append("|g=").append(e.gems)
                append("|f=").append(e.ownedFrames.sorted().joinToString(","))
                append("|ne=").append(e.ownedNameEffects.sorted().joinToString(","))
                append("|nf=").append(e.ownedNameFonts.sorted().joinToString(","))
                append("|ce=").append(e.ownedCardEffects.sorted().joinToString(","))
                append("|t=").append(e.claimedTitleIds.sorted().joinToString(","))
                append("|q=").append(e.claimedQuestKeys.size)
                append("|u=").append(e.communityUploadCount)
            }
            showcase.nowPlaying?.let { np ->
                append("|np=").append(np.trackId).append(':').append(np.isPlaying).append(':').append(np.updatedAtMs / 240_000L)
            }
        }
        return "fp_" + Integer.toHexString(raw.hashCode())
    }

    /** Đọc bản sao hồ sơ & ví Gem mới nhất của chính tài khoản từ `tecymisut-social` (kênh dự phòng siêu nhanh khi đổi máy). */
    suspend fun fetchLatestOwnShowcase(userId: String): PublicProfileShowcase? = withContext(Dispatchers.IO) {
        if (userId.isBlank()) return@withContext null
        val token = ensureSocialToken() ?: return@withContext null
        runCatching {
            val encUid = encodeQueryValue(userId)
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/shared_music?select=payload,sender_name&sender_id=eq.$encUid&receiver_id=eq.$PROFILE_SHOWCASE_RECEIVER&item_kind=eq.$PROFILE_SHOWCASE_KIND&order=created_at.desc&limit=1")
                .get()
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val row = JSONArray(resp.body?.string().orEmpty()).optJSONObject(0) ?: return@runCatching null
                val payload = row.optJSONObject("payload") ?: return@runCatching null
                decodePublicProfileShowcase(
                    userId = userId,
                    friendCode = friendCodeOf(userId),
                    displayName = row.optString("sender_name"),
                    avatarUrl = null,
                    payload = payload,
                )
            }
        }.getOrNull()
    }

    // shortcut: shared_music is append-only (no UPDATE RLS); deduplicate by fingerprint in note so a row is added only on real changes
    suspend fun syncPublicProfileShowcase(
        session: AuthSession,
        showcase: PublicProfileShowcase,
    ): Boolean = withContext(Dispatchers.IO) {
        val sig = "${session.userId}:${showcaseFingerprint(showcase)}"
        if (lastShowcaseSig == sig) return@withContext true
        val token = ensureSocialToken() ?: return@withContext false
        runCatching {
            val encMe = encodeQueryValue(session.userId)
            val checkReq = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/shared_music?select=note,payload&sender_id=eq.$encMe&receiver_id=eq.$PROFILE_SHOWCASE_RECEIVER&item_kind=eq.$PROFILE_SHOWCASE_KIND&order=created_at.desc&limit=1")
                .get()
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .build()
            val remoteRow = http.newCall(checkReq).execute().use { resp ->
                if (!resp.isSuccessful) null
                else JSONArray(resp.body?.string().orEmpty()).optJSONObject(0)
            }
            val remoteSig = remoteRow?.optString("note")
            if (remoteSig == sig) {
                lastShowcaseSig = sig
                return@runCatching true
            }
            // Không ghi đè nếu máy chủ đang giữ bản hồ sơ / ví Gem mới hơn (chống máy cũ ghi đè máy mới)
            // Luôn gộp rankedTracks giữa máy cục bộ và máy chủ để không màn hình/thiết bị nào làm mất Rank đã đồng bộ
            val remotePayload = remoteRow?.optJSONObject("payload")
            var effectiveShowcase = showcase
            if (remotePayload != null) {
                val remoteDecoded = decodePublicProfileShowcase(
                    userId = session.userId,
                    friendCode = showcase.friendCode,
                    displayName = showcase.displayName,
                    avatarUrl = showcase.avatarUrl,
                    payload = remotePayload,
                )
                val mergedRanked = LibraryStore.mergeRankedTrackStats(
                    showcase.rankedTracks,
                    remoteDecoded.rankedTracks,
                    showcase.topTracks,
                    remoteDecoded.topTracks,
                )
                effectiveShowcase = showcase.copy(rankedTracks = mergedRanked)
                val remoteProfTs = remotePayload.optLong("profileUpdatedAtMs", 0L)
                val remoteNameTs = remotePayload.optLong("nameUpdatedAtMs", 0L)
                val remoteEcoTs = remotePayload.optJSONObject("economy")?.optLong("updatedAtMs", 0L) ?: 0L
                val localEcoTs = showcase.economy?.updatedAtMs ?: 0L
                val remoteNpTs = remotePayload.optJSONObject("nowPlaying")?.optLong("updatedAtMs", 0L) ?: 0L
                val remoteRankedCount = remoteDecoded.rankedTracks.size
                val remoteRankedBucket = remoteDecoded.rankedTracks.sumOf { it.totalSec / 600 }
                val mergedRankedBucket = mergedRanked.sumOf { it.totalSec / 600 }
                val localHasMoreRanked = mergedRanked.size > remoteRankedCount || mergedRankedBucket > remoteRankedBucket
                val localHasNewerName = showcase.nameUpdatedAtMs > remoteNameTs
                val localHasNewerNowPlaying = (showcase.nowPlaying?.updatedAtMs ?: 0L) > remoteNpTs
                if (!localHasNewerName && !localHasNewerNowPlaying && !localHasMoreRanked && remoteProfTs > showcase.profileUpdatedAtMs && remoteEcoTs >= localEcoTs) {
                    return@runCatching false
                }
                if (!localHasNewerName && !localHasNewerNowPlaying && !localHasMoreRanked && remoteEcoTs > localEcoTs && remoteProfTs >= showcase.profileUpdatedAtMs) {
                    return@runCatching false
                }
            }
            val effectiveSig = "${session.userId}:${showcaseFingerprint(effectiveShowcase)}"
            if (remoteSig == effectiveSig) {
                lastShowcaseSig = sig
                return@runCatching true
            }
            val body = JSONObject()
                .put("sender_id", session.userId)
                .put("sender_name", effectiveShowcase.displayName.take(40))
                .put("receiver_id", PROFILE_SHOWCASE_RECEIVER)
                .put("item_kind", PROFILE_SHOWCASE_KIND)
                .put("title", effectiveShowcase.displayName.take(120))
                .put("subtitle", "${effectiveShowcase.avatarFrame.name}|${effectiveShowcase.nameEffect.name}|${effectiveShowcase.titleId.orEmpty()}")
                .put("note", effectiveSig.take(240))
                .put("payload", encodePublicProfileShowcase(effectiveShowcase))
            val postReq = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/shared_music")
                .post(body.toString().toRequestBody(JSON_MEDIA))
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("Prefer", "return=minimal")
                .build()
            val ok = http.newCall(postReq).execute().use { it.isSuccessful }
            if (ok) lastShowcaseSig = sig
            ok
        }.getOrDefault(false)
    }

    suspend fun fetchPublicProfileMap(limit: Int = 150): Map<String, PublicProfileShowcase> = withContext(Dispatchers.IO) {
        val token = ensureSocialToken() ?: return@withContext emptyMap()
        try {
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/shared_music?select=sender_id,sender_name,payload,created_at&receiver_id=eq.$PROFILE_SHOWCASE_RECEIVER&item_kind=eq.$PROFILE_SHOWCASE_KIND&order=created_at.desc&limit=$limit")
                .get()
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyMap()
                val arr = JSONArray(resp.body?.string().orEmpty())
                val map = LinkedHashMap<String, PublicProfileShowcase>()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val uid = o.optString("sender_id")
                    if (uid.isBlank()) continue
                    val decoded = decodePublicProfileShowcase(
                        userId = uid,
                        friendCode = friendCodeOf(uid),
                        displayName = o.optString("sender_name"),
                        avatarUrl = null,
                        payload = o.optJSONObject("payload"),
                    )
                    val existing = map[uid]
                    if (existing == null) {
                        map[uid] = decoded.copy(
                            rankedTracks = LibraryStore.mergeRankedTrackStats(decoded.rankedTracks, decoded.topTracks),
                        )
                    } else if (decoded.rankedTracks.isNotEmpty() || decoded.topTracks.isNotEmpty()) {
                        map[uid] = existing.copy(
                            rankedTracks = LibraryStore.mergeRankedTrackStats(
                                existing.rankedTracks,
                                decoded.rankedTracks,
                                decoded.topTracks,
                            ),
                        )
                    }
                }
                map
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    /**
     * Tính thứ hạng người nghe thực tế của người dùng đối với một nghệ sĩ trong cộng đồng Tecymisut
     * (thuần hàm để unit-test Shift-Left).
     */
    fun computeArtistListenerStanding(
        artistName: String,
        mySeconds: Int,
        myUserId: String?,
        showcases: Map<String, PublicProfileShowcase>,
        leaderboard: List<LeaderboardEntry> = emptyList(),
    ): com.tecymisut.player.model.ArtistListenerStanding {
        val normTarget = artistName.trim().lowercase()
        val mySec = mySeconds.coerceAtLeast(0)
        val selfKey = myUserId?.takeIf { it.isNotBlank() } ?: "__self__"
        if (normTarget.isBlank()) {
            return com.tecymisut.player.model.ArtistListenerStanding(
                artistName = artistName,
                rank = 1,
                totalListeners = 1,
                topPercent = 1,
                mySeconds = mySec,
                isCommunityVerified = false,
            )
        }
        fun matchesArtist(raw: String?): Boolean {
            val s = raw?.trim()?.lowercase().orEmpty()
            if (s.isBlank()) return false
            return s == normTarget || s.contains(normTarget) || normTarget.contains(s)
        }

        val totalsByUser = LinkedHashMap<String, Int>()
        showcases.forEach { (uid, sc) ->
            val fromTopArtists = sc.topArtists
                .filter { matchesArtist(it.artist) }
                .sumOf { it.totalSec.coerceAtLeast(0) }
            val fromRanked = sc.rankedTracks
                .filter { matchesArtist(it.artist) }
                .sumOf { it.totalSec.coerceAtLeast(0) }
            val sec = maxOf(fromTopArtists, fromRanked)
            if (sec > 0) totalsByUser[uid] = maxOf(totalsByUser[uid] ?: 0, sec)
        }
        leaderboard.forEach { lb ->
            if (matchesArtist(lb.topArtist) && lb.userId !in totalsByUser) {
                val est = (lb.totalSeconds / 4L).coerceAtLeast(60L).toInt()
                totalsByUser[lb.userId] = est
            }
        }
        totalsByUser[selfKey] = maxOf(mySec, totalsByUser[selfKey] ?: 0)

        val sorted = totalsByUser.entries.sortedByDescending { it.value }
        val rank = (sorted.indexOfFirst { it.key == selfKey }.takeIf { it >= 0 } ?: 0) + 1
        val total = sorted.size.coerceAtLeast(1)
        val pct = kotlin.math.ceil((rank * 100.0) / total.toDouble()).toInt().coerceIn(1, 99)
        return com.tecymisut.player.model.ArtistListenerStanding(
            artistName = artistName,
            rank = rank,
            totalListeners = total,
            topPercent = if (rank == 1) 1 else pct,
            mySeconds = mySec,
            isCommunityVerified = total > 1,
        )
    }

    suspend fun fetchArtistListenerStanding(
        artistName: String,
        mySeconds: Int,
        myUserId: String?,
    ): com.tecymisut.player.model.ArtistListenerStanding = withContext(Dispatchers.IO) {
        if (artistName.isBlank()) {
            return@withContext computeArtistListenerStanding(artistName, mySeconds, myUserId, emptyMap(), emptyList())
        }
        val showcases = runCatching { fetchPublicProfileMap(limit = 200) }.getOrDefault(emptyMap())
        val lb = runCatching { fetchListeningLeaderboard(LeaderboardTab.ALL, limit = 100) }.getOrDefault(emptyList())
        computeArtistListenerStanding(artistName, mySeconds, myUserId, showcases, lb)
    }

    suspend fun fetchPublicProfile(
        userId: String,
        fallback: LeaderboardEntry? = null,
        fallbackName: String? = null,
        fallbackAvatar: String? = null,
    ): PublicProfileShowcase = withContext(Dispatchers.IO) {
        val token = ensureSocialToken()
        var lbTotal = fallback?.totalSeconds ?: 0L
        var lbMonth = fallback?.monthSeconds ?: 0L
        var lbPlays = fallback?.totalPlays ?: 0
        var lbName = fallback?.displayName ?: fallbackName ?: "Member"
        var lbAvatar = fallback?.avatarUrl ?: fallbackAvatar
        var lbTopArtist = fallback?.topArtist
        val encUid = encodeQueryValue(userId)

        if (fallback == null) {
            runCatching {
                val lbReq = Request.Builder()
                    .url("$SOCIAL_URL/rest/v1/listening_leaderboard?select=*&user_id=eq.$encUid&limit=1")
                    .get()
                    .header("apikey", SOCIAL_KEY)
                    .build()
                http.newCall(lbReq).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val o = JSONArray(resp.body?.string().orEmpty()).optJSONObject(0)
                        if (o != null) {
                            lbTotal = o.optLong("total_seconds", 0L).coerceAtLeast(0L)
                            lbMonth = if (o.optString("month_key") == currentMonthKey()) o.optLong("month_seconds", 0L).coerceAtLeast(0L) else 0L
                            lbPlays = o.optInt("total_plays", 0).coerceAtLeast(0)
                            lbName = o.optString("display_name").ifBlank { lbName }
                            lbAvatar = o.optString("avatar_url").takeIf { it.isNotBlank() && it != "null" } ?: lbAvatar
                            lbTopArtist = o.optString("top_artist").takeIf { it.isNotBlank() && it != "null" }
                        }
                    }
                }
            }
        }

        val payloads = if (token != null) {
            runCatching {
                // Đọc 8 bản ghi mới nhất (shared_music là append-only) để khôi phục đầy đủ rankedTracks nếu bản ghi mới nhất bị ghi thiếu từ bản cũ
                val req = Request.Builder()
                    .url("$SOCIAL_URL/rest/v1/shared_music?select=payload,sender_name&sender_id=eq.$encUid&receiver_id=eq.$PROFILE_SHOWCASE_RECEIVER&item_kind=eq.$PROFILE_SHOWCASE_KIND&order=created_at.desc&limit=8")
                    .get()
                    .header("apikey", SOCIAL_KEY)
                    .header("Authorization", "Bearer $token")
                    .build()
                http.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) emptyList()
                    else {
                        val arr = JSONArray(resp.body?.string().orEmpty())
                        buildList {
                            for (i in 0 until arr.length()) {
                                arr.optJSONObject(i)?.optJSONObject("payload")?.let { add(it) }
                            }
                        }
                    }
                }
            }.getOrDefault(emptyList())
        } else emptyList()

        val decoded = decodePublicProfileShowcase(
            userId = userId,
            friendCode = fallback?.friendCode ?: friendCodeOf(userId),
            displayName = lbName,
            avatarUrl = lbAvatar,
            payload = payloads.firstOrNull(),
            fallbackTotalSec = lbTotal,
            fallbackMonthSec = lbMonth,
            fallbackPlays = lbPlays,
        )
        val mergedRanked = if (payloads.isNotEmpty()) {
            val allLists = payloads.flatMap { p ->
                val d = decodePublicProfileShowcase(userId, decoded.friendCode, decoded.displayName, decoded.avatarUrl, p)
                listOf(d.rankedTracks, d.topTracks)
            }
            LibraryStore.mergeRankedTrackStats(*allLists.toTypedArray())
        } else {
            LibraryStore.mergeRankedTrackStats(decoded.rankedTracks, decoded.topTracks)
        }
        val withRanked = decoded.copy(rankedTracks = mergedRanked)
        if (withRanked.topArtists.isEmpty() && !lbTopArtist.isNullOrBlank()) {
            withRanked.copy(topArtists = listOf(ArtistStat(artist = lbTopArtist!!, playCount = lbPlays.coerceAtLeast(1), totalSec = lbTotal.toInt())))
        } else withRanked
    }

    // ---- 6. Chat chỉ chia sẻ nhạc giữa bạn bè ----
    fun parseMusicChatRows(arr: JSONArray): List<MusicChatMessage> = buildList {
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val kind = o.optString("item_kind")
            if (kind == PROFILE_SHOWCASE_KIND || kind == PROFILE_LIKE_KIND) continue
            val tArr = o.optJSONObject("payload")?.optJSONArray("tracks")
            val tracks = mutableListOf<Track>()
            if (tArr != null) {
                for (j in 0 until tArr.length()) {
                    val t = tArr.optJSONObject(j) ?: continue
                    val id = t.optString("id")
                    val title = t.optString("title")
                    if (id.isBlank() || title.isBlank()) continue
                    val src = runCatching { TrackSource.valueOf(t.optString("source")) }.getOrDefault(TrackSource.YOUTUBE)
                    tracks.add(
                        Track(
                            id = id,
                            title = title,
                            artist = t.optString("artist"),
                            durationSec = t.optInt("durationSec", 0),
                            thumbUrl = t.optString("thumbUrl").takeIf { it.isNotBlank() && it != "null" },
                            source = src,
                            localUri = t.optString("localUri").takeIf { it.isNotBlank() && it != "null" },
                        )
                    )
                }
            }
            if (tracks.isEmpty()) continue
            val createdMs = runCatching { Instant.parse(o.optString("created_at")).toEpochMilli() }.getOrDefault(0L)
            add(
                MusicChatMessage(
                    id = o.optString("id").ifBlank { "${o.optString("sender_id")}:$createdMs:$i" },
                    senderId = o.optString("sender_id"),
                    receiverId = o.optString("receiver_id"),
                    senderName = o.optString("sender_name"),
                    itemKind = kind.ifBlank { "bài hát" },
                    title = o.optString("title"),
                    subtitle = o.optString("subtitle"),
                    note = o.optString("note"),
                    tracks = tracks,
                    createdAtMs = createdMs,
                )
            )
        }
    }

    suspend fun fetchMusicChat(
        session: AuthSession,
        friendUserId: String,
        limit: Int = 60,
    ): List<MusicChatMessage> = withContext(Dispatchers.IO) {
        val token = ensureSocialToken() ?: return@withContext emptyList()
        try {
            val encMe = encodeQueryValue(session.userId)
            val encFriend = encodeQueryValue(friendUserId)
            val filter = "or=(and(sender_id.eq.$encMe,receiver_id.eq.$encFriend),and(sender_id.eq.$encFriend,receiver_id.eq.$encMe))"
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/shared_music?select=*&$filter&item_kind=not.in.($PROFILE_SHOWCASE_KIND,$PROFILE_LIKE_KIND)&order=created_at.asc&limit=$limit")
                .get()
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                parseMusicChatRows(JSONArray(resp.body?.string().orEmpty()))
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    // ---- 7. Thích hồ sơ cộng đồng & Đếm số bài đã đăng lên Nhạc cộng đồng ----
    suspend fun likeUserProfile(
        session: AuthSession,
        targetUserId: String,
        senderName: String,
    ): Boolean = withContext(Dispatchers.IO) {
        if (targetUserId.isBlank() || targetUserId == session.userId) return@withContext false
        val token = ensureSocialToken() ?: return@withContext false
        runCatching {
            val encMe = encodeQueryValue(session.userId)
            val encTarget = encodeQueryValue(targetUserId)
            val checkReq = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/shared_music?select=id&sender_id=eq.$encMe&receiver_id=eq.$encTarget&item_kind=eq.$PROFILE_LIKE_KIND&limit=1")
                .get()
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .build()
            val alreadyLiked = http.newCall(checkReq).execute().use { resp ->
                resp.isSuccessful && JSONArray(resp.body?.string().orEmpty()).length() > 0
            }
            if (alreadyLiked) return@runCatching true
            val body = JSONObject()
                .put("sender_id", session.userId)
                .put("sender_name", senderName.ifBlank { session.displayName }.take(40))
                .put("receiver_id", targetUserId)
                .put("item_kind", PROFILE_LIKE_KIND)
                .put("title", "like")
                .put("subtitle", "")
                .put("note", "")
                .put("payload", JSONObject().put("like", true))
            val postReq = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/shared_music")
                .post(body.toString().toRequestBody(JSON_MEDIA))
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("Prefer", "return=minimal")
                .build()
            http.newCall(postReq).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    suspend fun fetchProfileLikes(targetUserId: String, myUserId: String?): Pair<Int, Boolean> = withContext(Dispatchers.IO) {
        if (targetUserId.isBlank()) return@withContext (0 to false)
        val token = ensureSocialToken() ?: return@withContext (0 to false)
        try {
            val encTarget = encodeQueryValue(targetUserId)
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/shared_music?select=sender_id&receiver_id=eq.$encTarget&item_kind=eq.$PROFILE_LIKE_KIND&limit=500")
                .get()
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext (0 to false)
                val arr = JSONArray(resp.body?.string().orEmpty())
                val likers = HashSet<String>()
                for (i in 0 until arr.length()) {
                    val sid = arr.optJSONObject(i)?.optString("sender_id").orEmpty()
                    if (sid.isNotBlank()) likers.add(sid)
                }
                likers.size to (myUserId != null && myUserId in likers)
            }
        } catch (_: Exception) {
            0 to false
        }
    }

    suspend fun fetchUserCommunityUploadCount(userId: String): Int = withContext(Dispatchers.IO) {
        if (userId.isBlank()) return@withContext 0
        try {
            val encUid = encodeQueryValue(userId)
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/community_tracks?select=id&uploader_id=eq.$encUid&limit=200")
                .get()
                .header("apikey", SOCIAL_KEY)
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext 0
                JSONArray(resp.body?.string().orEmpty()).length()
            }
        } catch (_: Exception) {
            0
        }
    }
}

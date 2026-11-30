package com.tecymisut.player.data

import android.content.Context
import android.net.Uri
import com.tecymisut.player.model.CommunityKind
import com.tecymisut.player.model.CommunityUpload
import com.tecymisut.player.model.FriendEntry
import com.tecymisut.player.model.SharedMusicItem
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackReview
import com.tecymisut.player.model.TrackSource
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

    private val http = InnerTubeClient.httpClient
    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    private val authMutex = Mutex()

    @Volatile private var cachedToken: String? = null
    @Volatile private var cachedTokenExpSec: Long = 0L

    fun friendCodeOf(userId: String): String =
        "USR#" + userId.replace("-", "").take(10).uppercase()

    /** Tự lấy JWT ẩn danh (Anonymous Auth) của dự án `tecymisut-social` để ghi dữ liệu an toàn qua RLS. */
    private suspend fun ensureSocialToken(): String? {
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

    suspend fun syncDirectoryEntry(session: AuthSession, displayName: String, avatarUrl: String?) =
        withContext(Dispatchers.IO) {
            val token = ensureSocialToken() ?: return@withContext
            runCatching {
                val payload = JSONObject()
                    .put("user_id", session.userId)
                    .put("friend_code", friendCodeOf(session.userId))
                    .put("display_name", displayName.take(40))
                    .put("avatar_url", avatarUrl?.takeIf { it.startsWith("http") })
                    .put("updated_at", Instant.now().toString())
                val req = Request.Builder()
                    .url("$SOCIAL_URL/rest/v1/user_directory?on_conflict=user_id")
                    .post(payload.toString().toRequestBody(JSON_MEDIA))
                    .header("apikey", SOCIAL_KEY)
                    .header("Authorization", "Bearer $token")
                    .header("Prefer", "resolution=merge-duplicates,return=minimal")
                    .build()
                http.newCall(req).execute().close()
            }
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
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/track_reviews?on_conflict=track_id,user_id")
                .post(body.toString().toRequestBody(JSON_MEDIA))
                .header("apikey", SOCIAL_KEY)
                .header("Authorization", "Bearer $token")
                .header("Prefer", "resolution=merge-duplicates,return=minimal")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Gửi đánh giá lỗi (${resp.code})")
            }
        }
    }

    // ---- 3. Kết bạn & Chia sẻ âm nhạc ----
    suspend fun searchDirectory(session: AuthSession, query: String): List<FriendEntry> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.isEmpty()) return@withContext emptyList()
        try {
            val enc = URLEncoder.encode("*$q*", "UTF-8")
            val req = Request.Builder()
                .url("$SOCIAL_URL/rest/v1/user_directory?select=*&or=(friend_code.ilike.$enc,display_name.ilike.$enc)&limit=20")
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
                        if (uid == session.userId || uid.isBlank()) continue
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

    suspend fun sendFriendRequest(session: AuthSession, addresseeId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val token = ensureSocialToken() ?: error("Không kết nối được máy chủ bạn bè")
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
                if (!resp.isSuccessful && resp.code != 409) error("Gửi lời mời lỗi (${resp.code})")
            }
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
                .url("$SOCIAL_URL/rest/v1/shared_music?select=*&receiver_id=eq.$encMe&order=created_at.desc&limit=25")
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
}

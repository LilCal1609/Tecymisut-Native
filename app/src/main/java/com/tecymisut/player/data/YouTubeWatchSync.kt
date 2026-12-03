package com.tecymisut.player.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

data class YouTubeSyncState(
    val connected: Boolean = false,
    val enabled: Boolean = true,
    val syncedPlays: Int = 0,
    val lastSyncedTitle: String? = null,
    val lastError: String? = null,
)

/**
 * Đồng bộ lịch sử phát & thời gian nghe (Watch History + Watchtime) trực tiếp lên tài khoản YouTube / YouTube Music
 * bằng cơ chế InnerTube playbackTracking (videostatsPlaybackUrl + videostatsWatchtimeUrl) với cookie đăng nhập của người dùng.
 * Cookie chỉ lưu cục bộ trên máy, KHÔNG bao giờ tải lên máy chủ Supabase.
 */
class YouTubeWatchSync(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<YouTubeSyncState> = _state.asStateFlow()

    @Volatile
    private var activeSession: ActiveTrackingSession? = null

    private data class ActiveTrackingSession(
        val videoId: String,
        val title: String,
        val durationSec: Int,
        val cpn: String,
        @Volatile var watchtimeBaseUrl: String? = null,
        @Volatile var playbackPinged: Boolean = false,
        @Volatile var segmentStartSec: Float = -1f,
        @Volatile var lastPositionSec: Float = 0f,
        @Volatile var lastReportedEndSec: Float = 0f,
        @Volatile var lastPingWallMs: Long = 0L,
        @Volatile var countCredited: Boolean = false,
    )

    private fun loadInitialState(): YouTubeSyncState {
        val cookie = prefs.getString(KEY_COOKIE, "").orEmpty()
        val hasSapisid = extractSapisid(cookie) != null
        return YouTubeSyncState(
            connected = hasSapisid,
            enabled = prefs.getBoolean(KEY_ENABLED, true),
            syncedPlays = prefs.getInt(KEY_SYNCED_PLAYS, 0),
            lastSyncedTitle = prefs.getString(KEY_LAST_TITLE, null),
        )
    }

    fun saveCookie(rawCookie: String): Boolean {
        val sapisid = extractSapisid(rawCookie) ?: return false
        if (sapisid.isBlank()) return false
        prefs.edit()
            .putString(KEY_COOKIE, rawCookie.trim())
            .putBoolean(KEY_ENABLED, true)
            .apply()
        _state.update { it.copy(connected = true, enabled = true, lastError = null) }
        return true
    }

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        _state.update { it.copy(enabled = enabled) }
        if (!enabled) {
            activeSession = null
        }
    }

    fun disconnect() {
        activeSession = null
        prefs.edit()
            .remove(KEY_COOKIE)
            .remove(KEY_LAST_TITLE)
            .apply()
        _state.update { it.copy(connected = false, lastSyncedTitle = null, lastError = null) }
    }

    /** Bắt đầu phiên theo dõi mới khi phát một bài từ YouTube (bỏ qua nhạc máy / nhạc cộng đồng). */
    fun onTrackStarted(videoId: String, title: String, durationSec: Int) {
        flushCurrentSession(final = true)
        if (!isSyncActive() || !isYouTubeVideoId(videoId)) return

        val cookie = prefs.getString(KEY_COOKIE, "").orEmpty()
        val sapisid = extractSapisid(cookie) ?: return
        val cpn = generateCpn()
        val session = ActiveTrackingSession(
            videoId = videoId,
            title = title,
            durationSec = durationSec.coerceAtLeast(1),
            cpn = cpn,
            segmentStartSec = 0f,
            lastPositionSec = 0f,
            lastPingWallMs = System.currentTimeMillis(),
        )
        activeSession = session

        scope.launch {
            try {
                val urls = fetchTrackingUrls(videoId, cookie, sapisid)
                if (activeSession !== session) return@launch
                if (urls == null) {
                    _state.update { it.copy(lastError = "Phiên YouTube hết hạn, vui lòng kết nối lại") }
                    return@launch
                }
                session.watchtimeBaseUrl = urls.watchtimeUrl
                // 1. Ping videostatsPlaybackUrl để ghi ngay vào Lịch sử xem YouTube / YT Music
                val playbackReqUrl = buildPlaybackUrl(urls.playbackUrl, cpn, session.durationSec)
                val ok = sendAuthenticatedGet(playbackReqUrl, cookie, sapisid)
                if (ok) {
                    session.playbackPinged = true
                    if (!session.countCredited) {
                        session.countCredited = true
                        val nextCount = prefs.getInt(KEY_SYNCED_PLAYS, 0) + 1
                        prefs.edit()
                            .putInt(KEY_SYNCED_PLAYS, nextCount)
                            .putString(KEY_LAST_TITLE, title)
                            .apply()
                        _state.update {
                            it.copy(
                                syncedPlays = nextCount,
                                lastSyncedTitle = title,
                                lastError = null,
                            )
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    /** Gọi định kỳ từ vòng lặp tiến độ của PlayerController (~500ms) để gửi phân đoạn thời gian nghe lên YouTube. */
    fun onProgressTick(videoId: String, positionMs: Long, isPlaying: Boolean, durationSec: Int) {
        val session = activeSession ?: return
        if (session.videoId != videoId || !isSyncActive()) return

        val posSec = (positionMs / 1000f).coerceAtLeast(0f)
        if (!isPlaying) {
            // Khi tạm dừng: đẩy nốt đoạn vừa nghe xong (nếu >= 3 giây)
            if (session.segmentStartSec >= 0f && session.lastPositionSec - session.segmentStartSec >= 3f) {
                dispatchWatchtimeSegment(session, session.segmentStartSec, session.lastPositionSec, playing = false)
            }
            session.segmentStartSec = -1f
            return
        }

        // Nếu người dùng tua nhảy > 6 giây, đẩy đoạn cũ rồi mở đoạn mới
        if (session.segmentStartSec >= 0f && kotlin.math.abs(posSec - session.lastPositionSec) > 6f) {
            if (session.lastPositionSec - session.segmentStartSec >= 3f) {
                dispatchWatchtimeSegment(session, session.segmentStartSec, session.lastPositionSec, playing = true)
            }
            session.segmentStartSec = posSec
        } else if (session.segmentStartSec < 0f) {
            session.segmentStartSec = posSec
        }

        session.lastPositionSec = posSec
        val now = System.currentTimeMillis()
        val playedDelta = posSec - session.segmentStartSec
        if (playedDelta >= 25f && now - session.lastPingWallMs >= 15_000L) {
            val st = session.segmentStartSec
            val et = posSec
            session.segmentStartSec = et
            session.lastPingWallMs = now
            dispatchWatchtimeSegment(session, st, et, playing = true, overrideDuration = durationSec)
        }
    }

    fun flushCurrentSession(final: Boolean = false) {
        val session = activeSession ?: return
        if (final) activeSession = null
        if (!isSyncActive()) return
        val st = session.segmentStartSec
        val et = session.lastPositionSec
        if (st >= 0f && et - st >= 2f) {
            session.segmentStartSec = -1f
            dispatchWatchtimeSegment(session, st, et, playing = false, isFinal = final)
        }
    }

    private fun dispatchWatchtimeSegment(
        session: ActiveTrackingSession,
        startSec: Float,
        endSec: Float,
        playing: Boolean,
        overrideDuration: Int = session.durationSec,
        isFinal: Boolean = false,
    ) {
        val baseUrl = session.watchtimeBaseUrl ?: return
        val cookie = prefs.getString(KEY_COOKIE, "").orEmpty()
        val sapisid = extractSapisid(cookie) ?: return
        val dur = overrideDuration.coerceAtLeast(session.durationSec).coerceAtLeast(1)
        val url = buildWatchtimeUrl(
            baseUrl = baseUrl,
            cpn = session.cpn,
            startSec = startSec,
            endSec = endSec,
            durationSec = dur,
            playing = playing,
            isFinal = isFinal,
        )
        session.lastReportedEndSec = endSec
        scope.launch {
            sendAuthenticatedGet(url, cookie, sapisid)
        }
    }

    private fun isSyncActive(): Boolean {
        val s = _state.value
        return s.connected && s.enabled
    }

    private data class TrackingUrls(
        val playbackUrl: String,
        val watchtimeUrl: String,
    )

    private fun fetchTrackingUrls(videoId: String, cookie: String, sapisid: String): TrackingUrls? {
        val body = JSONObject()
            .put("videoId", videoId)
            .put(
                "context",
                JSONObject().put(
                    "client",
                    JSONObject()
                        .put("clientName", "WEB_REMIX")
                        .put("clientVersion", WEB_REMIX_VERSION)
                        .put("hl", "vi")
                        .put("gl", "VN"),
                ),
            )
            .toString()

        val auth = buildSapisidHash(sapisid, YT_MUSIC_ORIGIN)
        val req = Request.Builder()
            .url("$YT_MUSIC_ORIGIN/youtubei/v1/player?prettyPrint=false")
            .post(body.toRequestBody(JSON_MEDIA))
            .header("Cookie", cookie)
            .header("Authorization", auth)
            .header("Origin", YT_MUSIC_ORIGIN)
            .header("X-Origin", YT_MUSIC_ORIGIN)
            .header("X-Goog-AuthUser", "0")
            .header("Referer", "$YT_MUSIC_ORIGIN/watch?v=$videoId")
            .header("User-Agent", WEB_UA)
            .build()

        return try {
            InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val root = JSONObject(resp.body?.string().orEmpty())
                val tracking = root.optJSONObject("playbackTracking") ?: return null
                val pb = tracking.optJSONObject("videostatsPlaybackUrl")?.optString("baseUrl").orEmpty()
                val wt = tracking.optJSONObject("videostatsWatchtimeUrl")?.optString("baseUrl").orEmpty()
                if (pb.isBlank() || wt.isBlank()) return null
                TrackingUrls(
                    playbackUrl = normalizeStatsHost(pb),
                    watchtimeUrl = normalizeStatsHost(wt),
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun sendAuthenticatedGet(url: String, cookie: String, sapisid: String): Boolean {
        val auth = buildSapisidHash(sapisid, YT_MUSIC_ORIGIN)
        val req = Request.Builder()
            .url(url)
            .get()
            .header("Cookie", cookie)
            .header("Authorization", auth)
            .header("Origin", YT_MUSIC_ORIGIN)
            .header("X-Origin", YT_MUSIC_ORIGIN)
            .header("X-Goog-AuthUser", "0")
            .header("Referer", "$YT_MUSIC_ORIGIN/")
            .header("User-Agent", WEB_UA)
            .build()
        return try {
            InnerTubeClient.httpClient.newCall(req).execute().use { it.isSuccessful || it.code == 204 }
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        private const val PREFS_NAME = "tecymisut_yt_watch_sync"
        private const val KEY_COOKIE = "yt_cookie"
        private const val KEY_ENABLED = "yt_sync_enabled"
        private const val KEY_SYNCED_PLAYS = "yt_synced_plays"
        private const val KEY_LAST_TITLE = "yt_last_title"

        const val YT_MUSIC_ORIGIN = "https://music.youtube.com"
        private const val WEB_REMIX_VERSION = "1.20250101.01.00"
        private const val WEB_UA = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
        private val CPN_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"
        private val YT_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")
        private val rng = SecureRandom()

        internal fun isYouTubeVideoId(id: String): Boolean =
            !id.startsWith("local_") && !id.startsWith("comm_") && YT_ID_REGEX.matches(id)

        internal fun extractSapisid(cookieHeader: String): String? {
            if (cookieHeader.isBlank()) return null
            var fallback: String? = null
            cookieHeader.split(';').forEach { part ->
                val idx = part.indexOf('=')
                if (idx <= 0) return@forEach
                val key = part.substring(0, idx).trim()
                val value = part.substring(idx + 1).trim()
                if (value.isBlank()) return@forEach
                if (key == "SAPISID") return value
                if (key == "__Secure-3PAPISID" && fallback == null) fallback = value
            }
            return fallback
        }

        internal fun buildSapisidHash(
            sapisid: String,
            origin: String = YT_MUSIC_ORIGIN,
            epochSec: Long = System.currentTimeMillis() / 1000L,
        ): String {
            val raw = "$epochSec $sapisid $origin"
            val digest = MessageDigest.getInstance("SHA-1").digest(raw.toByteArray(Charsets.UTF_8))
            val hex = digest.joinToString("") { "%02x".format(it) }
            return "SAPISIDHASH ${epochSec}_$hex"
        }

        internal fun generateCpn(): String = buildString(16) {
            repeat(16) { append(CPN_CHARS[rng.nextInt(CPN_CHARS.length)]) }
        }

        internal fun normalizeStatsHost(url: String): String =
            url.replace("https://s.youtube.com/", "$YT_MUSIC_ORIGIN/")

        internal fun buildPlaybackUrl(baseUrl: String, cpn: String, durationSec: Int): String {
            val sep = if (baseUrl.contains("?")) "&" else "?"
            return "${baseUrl}${sep}cpn=$cpn&ver=2&c=WEB_REMIX&cver=$WEB_REMIX_VERSION&len=$durationSec"
        }

        internal fun buildWatchtimeUrl(
            baseUrl: String,
            cpn: String,
            startSec: Float,
            endSec: Float,
            durationSec: Int,
            playing: Boolean,
            isFinal: Boolean = false,
        ): String {
            val st = String.format(Locale.US, "%.3f", startSec.coerceAtLeast(0f))
            val et = String.format(Locale.US, "%.3f", endSec.coerceAtLeast(startSec))
            val stateStr = if (playing) "playing" else "paused"
            val finalParam = if (isFinal) "&final=1" else ""
            val sep = if (baseUrl.contains("?")) "&" else "?"
            return "${baseUrl}${sep}cpn=$cpn&ver=2&c=WEB_REMIX&cver=$WEB_REMIX_VERSION&st=$st&et=$et&cmt=$et&len=$durationSec&state=$stateStr$finalParam"
        }
    }
}

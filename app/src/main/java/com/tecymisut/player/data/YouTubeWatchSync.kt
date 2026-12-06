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
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

data class YouTubeSyncState(
    val connected: Boolean = false,
    val enabled: Boolean = true,
    val syncedPlays: Int = 0,
    val lastSyncedTitle: String? = null,
    val accountName: String? = null,
    val lastError: String? = null,
    val spotifyConnected: Boolean = false,
    val checkingHistory: Boolean = false,
    val recentHistoryTitles: List<String> = emptyList(),
)

/**
 * Đồng bộ Lịch sử phát & Thời gian nghe (Watch History + Watchtime) trực tiếp lên tài khoản YouTube:
 * - Tải trang https://www.youtube.com/watch?v=<id> kèm Cookie thật của người dùng để lấy playbackTracking
 *   (ptrackingUrl + videostatsPlaybackUrl + videostatsWatchtimeUrl) gắn ĐÚNG phiên tài khoản (không cần poToken).
 * - Kiểm tra cờ LOGGED_IN từ chính máy chủ YouTube để phát hiện ngay khi phiên hết hạn.
 * - Gửi đúng chuỗi trình phát Chrome Web: ptracking → /api/stats/playback → /api/stats/watchtime (ngay mốc 5s, 15s, mỗi 25s, tạm dừng, hết bài).
 * - Hỗ trợ đọc trực tiếp Lịch sử xem YouTube (FEhistory) để người dùng tự đối chiếu ngay trong app.
 */
class YouTubeWatchSync(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<YouTubeSyncState> = _state.asStateFlow()

    @Volatile
    private var activeSession: ActiveTrackingSession? = null

    data class YouTubeAuthCapture(
        val cookie: String,
        val visitorData: String? = null,
        val dataSyncId: String? = null,
        val clientVersion: String? = null,
        val authUser: String = "0",
    )

    private data class StoredYouTubeAuth(
        val cookie: String,
        val visitorData: String?,
        val dataSyncId: String?,
        val clientVersion: String,
        val authUser: String,
    )

    internal data class WatchPageTracking(
        val loggedIn: Boolean?,
        val playbackUrl: String,
        val watchtimeUrl: String,
        val ptrackingUrl: String?,
        val clientVersion: String,
        val visitorData: String?,
    )

    private data class TrackingInfo(
        val playbackUrl: String,
        val watchtimeUrl: String,
        val ptrackingUrl: String?,
        val origin: String,
        val referer: String,
        val clientName: String,
        val clientId: String,
        val clientVersion: String,
        val visitorData: String?,
    )

    private data class ActiveTrackingSession(
        val videoId: String,
        val title: String,
        val durationSec: Int,
        val cpn: String,
        val startedWallMs: Long,
        @Volatile var tracking: TrackingInfo? = null,
        @Volatile var playbackPinged: Boolean = false,
        @Volatile var watchtimePingCount: Int = 0,
        @Volatile var segmentStartSec: Float = -1f,
        @Volatile var lastPositionSec: Float = 0f,
        @Volatile var lastReportedEndSec: Float = 0f,
        @Volatile var lastPingWallMs: Long = 0L,
        @Volatile var countCredited: Boolean = false,
    )

    private fun loadInitialState(): YouTubeSyncState {
        val cookie = prefs.getString(KEY_COOKIE, "").orEmpty()
        val hasSapisid = extractSapisid(cookie) != null
        val spCookie = prefs.getString(KEY_SPOTIFY_COOKIE, "").orEmpty()
        return YouTubeSyncState(
            connected = hasSapisid,
            enabled = prefs.getBoolean(KEY_ENABLED, true),
            syncedPlays = prefs.getInt(KEY_SYNCED_PLAYS, 0),
            lastSyncedTitle = prefs.getString(KEY_LAST_TITLE, null),
            accountName = prefs.getString(KEY_ACCOUNT_NAME, null),
            spotifyConnected = isValidSpotifyCookie(spCookie),
        )
    }

    private fun readStoredAuth(): StoredYouTubeAuth? {
        val cookie = prefs.getString(KEY_COOKIE, "").orEmpty()
        if (extractSapisid(cookie) == null) return null
        val rawVersion = prefs.getString(KEY_CLIENT_VERSION, "").orEmpty().trim()
        val safeVersion = if (rawVersion.startsWith("2.20") || rawVersion.startsWith("1.20")) {
            rawVersion
        } else DEFAULT_WEB_VERSION
        return StoredYouTubeAuth(
            cookie = cookie,
            visitorData = prefs.getString(KEY_VISITOR_DATA, null)?.takeIf { it.isNotBlank() },
            dataSyncId = normalizeDataSyncId(prefs.getString(KEY_DATASYNC_ID, null)),
            clientVersion = safeVersion,
            authUser = prefs.getString(KEY_AUTH_USER, "0").orEmpty().ifBlank { "0" },
        )
    }

    fun saveCookie(rawCookie: String): Boolean = saveSession(YouTubeAuthCapture(cookie = rawCookie))

    fun saveSession(capture: YouTubeAuthCapture): Boolean {
        val sapisid = extractSapisid(capture.cookie) ?: return false
        if (sapisid.isBlank()) return false
        val editor = prefs.edit()
            .putString(KEY_COOKIE, capture.cookie.trim())
            .putBoolean(KEY_ENABLED, true)
            .putString(KEY_AUTH_USER, capture.authUser.ifBlank { "0" })
        if (!capture.visitorData.isNullOrBlank()) {
            editor.putString(KEY_VISITOR_DATA, capture.visitorData.trim())
        }
        val cleanSyncId = normalizeDataSyncId(capture.dataSyncId)
        if (!cleanSyncId.isNullOrBlank()) {
            editor.putString(KEY_DATASYNC_ID, cleanSyncId)
        }
        if (!capture.clientVersion.isNullOrBlank() &&
            (capture.clientVersion.startsWith("2.20") || capture.clientVersion.startsWith("1.20"))
        ) {
            editor.putString(KEY_CLIENT_VERSION, capture.clientVersion.trim())
        }
        editor.apply()
        _state.update { it.copy(connected = true, enabled = true, lastError = null) }
        verifyAccountAsync()
        return true
    }

    /** Xác minh phiên YouTube thật qua account_menu để lấy tên kênh YouTube & kiểm tra cookie còn hiệu lực. */
    fun verifyAccountAsync() {
        scope.launch {
            val auth = readStoredAuth() ?: return@launch
            val name = fetchAccountName(auth)
            if (!name.isNullOrBlank()) {
                prefs.edit().putString(KEY_ACCOUNT_NAME, name).apply()
                _state.update { it.copy(accountName = name, lastError = null) }
            }
        }
    }

    /** Đọc trực tiếp 5 bài gần nhất trong Lịch sử xem YouTube (FEhistory) của tài khoản đã liên kết để kiểm chứng. */
    fun refreshYouTubeHistoryAsync() {
        val auth = readStoredAuth() ?: return
        _state.update { it.copy(checkingHistory = true, lastError = null) }
        scope.launch {
            val result = runCatching { fetchRecentHistory(auth) }
            result.onSuccess { titles ->
                _state.update {
                    it.copy(
                        checkingHistory = false,
                        recentHistoryTitles = titles,
                        lastError = if (titles.isEmpty()) "Chưa đọc được lịch sử YouTube (kiểm tra bật Lịch sử xem trên Google hoặc đăng nhập lại)" else null,
                    )
                }
            }.onFailure { e ->
                _state.update {
                    it.copy(
                        checkingHistory = false,
                        lastError = e.message ?: "Không kiểm tra được lịch sử YouTube",
                    )
                }
            }
        }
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
            .remove(KEY_VISITOR_DATA)
            .remove(KEY_DATASYNC_ID)
            .remove(KEY_CLIENT_VERSION)
            .remove(KEY_AUTH_USER)
            .remove(KEY_ACCOUNT_NAME)
            .remove(KEY_LAST_TITLE)
            .apply()
        _state.update {
            it.copy(
                connected = false,
                accountName = null,
                lastSyncedTitle = null,
                lastError = null,
                recentHistoryTitles = emptyList(),
            )
        }
    }

    fun saveSpotifyCookie(rawCookie: String): Boolean {
        if (!isValidSpotifyCookie(rawCookie)) return false
        prefs.edit().putString(KEY_SPOTIFY_COOKIE, rawCookie.trim()).apply()
        _state.update { it.copy(spotifyConnected = true) }
        return true
    }

    fun getSpotifyCookie(): String? =
        prefs.getString(KEY_SPOTIFY_COOKIE, null)?.takeIf { isValidSpotifyCookie(it) }

    fun disconnectSpotify() {
        prefs.edit().remove(KEY_SPOTIFY_COOKIE).apply()
        _state.update { it.copy(spotifyConnected = false) }
    }

    /** Bắt đầu phiên theo dõi mới khi phát một bài từ YouTube (bỏ qua nhạc máy / nhạc cộng đồng). */
    fun onTrackStarted(videoId: String, title: String, durationSec: Int) {
        flushCurrentSession(final = true)
        if (!isSyncActive() || !isYouTubeVideoId(videoId)) return

        val auth = readStoredAuth() ?: return
        val now = System.currentTimeMillis()
        val cpn = generateCpn()
        val session = ActiveTrackingSession(
            videoId = videoId,
            title = title,
            durationSec = durationSec.coerceAtLeast(1),
            cpn = cpn,
            startedWallMs = now,
            segmentStartSec = 0f,
            lastPositionSec = 0f,
            lastPingWallMs = now,
        )
        activeSession = session

        scope.launch {
            try {
                val outcome = fetchTrackingInfo(videoId, auth)
                if (activeSession !== session) return@launch
                if (outcome.sessionExpired) {
                    _state.update { it.copy(lastError = "Phiên YouTube đã hết hạn — bấm Đăng nhập lại để ghi lịch sử") }
                    return@launch
                }
                val tracking = outcome.tracking ?: return@launch
                session.tracking = tracking

                // 1. Ping ptrackingUrl trước (đúng trình tự trình duyệt Chrome trên youtube.com)
                tracking.ptrackingUrl?.takeIf { it.isNotBlank() }?.let { ptUrl ->
                    val fullPt = buildPtrackingUrl(ptUrl, videoId, cpn, tracking.clientName, tracking.clientVersion)
                    executeStatsGet(fullPt, tracking, auth)
                }

                // 2. Ping /api/stats/playback để mở phiên phát trên tài khoản YouTube
                val rtSec = ((System.currentTimeMillis() - session.startedWallMs) / 1000f).coerceAtLeast(0.5f)
                val playbackReqUrl = buildPlaybackUrl(
                    baseUrl = tracking.playbackUrl,
                    cpn = cpn,
                    durationSec = session.durationSec,
                    clientName = tracking.clientName,
                    clientVersion = tracking.clientVersion,
                    rtSec = rtSec,
                )
                val statusCode = executeStatsGet(playbackReqUrl, tracking, auth)
                if (statusCode in 200..299) {
                    session.playbackPinged = true
                    // 3. Gửi luôn 1 ping watchtime khởi tạo ngắn (st=0 → et=1.5s) để YouTube đưa bài vào History ngay
                    val initWtUrl = buildWatchtimeUrl(
                        baseUrl = tracking.watchtimeUrl,
                        cpn = cpn,
                        startSec = 0f,
                        endSec = 1.5f.coerceAtMost(session.durationSec.toFloat()),
                        durationSec = session.durationSec,
                        playing = true,
                        isFinal = false,
                        clientName = tracking.clientName,
                        clientVersion = tracking.clientVersion,
                        rtSec = (rtSec + 1.0f),
                    )
                    executeStatsGet(initWtUrl, tracking, auth)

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
                } else if (statusCode == 401 || statusCode == 403) {
                    _state.update { it.copy(lastError = "Phiên YouTube hết hạn (HTTP $statusCode), bấm Đăng nhập lại YT") }
                }
            } catch (_: Exception) {
            }
        }
    }

    /** Gọi định kỳ từ vòng lặp tiến độ của PlayerController để gửi phân đoạn thời gian nghe lên YouTube. */
    fun onProgressTick(videoId: String, positionMs: Long, isPlaying: Boolean, durationSec: Int) {
        val session = activeSession ?: return
        if (session.videoId != videoId || !isSyncActive()) return

        val posSec = (positionMs / 1000f).coerceAtLeast(0f)
        if (!isPlaying) {
            if (session.segmentStartSec >= 0f && session.lastPositionSec - session.segmentStartSec >= 2f) {
                dispatchWatchtimeSegment(session, session.segmentStartSec, session.lastPositionSec, playing = false)
            }
            session.segmentStartSec = -1f
            return
        }

        if (session.segmentStartSec >= 0f && kotlin.math.abs(posSec - session.lastPositionSec) > 6f) {
            if (session.lastPositionSec - session.segmentStartSec >= 2f) {
                dispatchWatchtimeSegment(session, session.segmentStartSec, session.lastPositionSec, playing = true)
            }
            session.segmentStartSec = posSec
        } else if (session.segmentStartSec < 0f) {
            session.segmentStartSec = posSec
        }

        session.lastPositionSec = posSec
        val now = System.currentTimeMillis()
        val playedDelta = posSec - session.segmentStartSec
        // Gửi mốc 5s → 15s → mỗi 25s để YouTube ghi nhận chắc chắn vào Lịch sử xem & Thời gian nghe
        val thresholdSec = when (session.watchtimePingCount) {
            0 -> 5f
            1 -> 10f
            else -> 25f
        }
        val minWallGapMs = when (session.watchtimePingCount) {
            0 -> 4_000L
            1 -> 8_000L
            else -> 15_000L
        }
        if (playedDelta >= thresholdSec && now - session.lastPingWallMs >= minWallGapMs) {
            val st = session.segmentStartSec
            val et = posSec
            session.segmentStartSec = et
            session.lastPingWallMs = now
            session.watchtimePingCount += 1
            dispatchWatchtimeSegment(session, st, et, playing = true, overrideDuration = durationSec)
        }
    }

    fun flushCurrentSession(final: Boolean = false) {
        val session = activeSession ?: return
        if (final) activeSession = null
        if (!isSyncActive()) return
        val st = session.segmentStartSec
        val et = session.lastPositionSec
        if (st >= 0f && et - st >= 1.5f) {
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
        val tracking = session.tracking ?: return
        val auth = readStoredAuth() ?: return
        val dur = overrideDuration.coerceAtLeast(session.durationSec).coerceAtLeast(1)
        val rtSec = ((System.currentTimeMillis() - session.startedWallMs) / 1000f)
            .coerceAtLeast(endSec - startSec)
            .coerceAtLeast(1f)
        val url = buildWatchtimeUrl(
            baseUrl = tracking.watchtimeUrl,
            cpn = session.cpn,
            startSec = startSec,
            endSec = endSec,
            durationSec = dur,
            playing = playing,
            isFinal = isFinal,
            clientName = tracking.clientName,
            clientVersion = tracking.clientVersion,
            rtSec = rtSec,
        )
        session.lastReportedEndSec = endSec
        scope.launch {
            executeStatsGet(url, tracking, auth)
        }
    }

    private fun isSyncActive(): Boolean {
        val s = _state.value
        return s.connected && s.enabled
    }

    private data class TrackingOutcome(
        val tracking: TrackingInfo? = null,
        val sessionExpired: Boolean = false,
    )

    /**
     * Lấy URL playbackTracking có gắn ĐÚNG phiên tài khoản Google của người dùng:
     * 1. Chính: tải trang https://www.youtube.com/watch?v=<id> kèm Cookie thật (YouTube trả về ytInitialPlayerResponse
     *    đã xác thực tài khoản kèm ptrackingUrl + videostatsPlaybackUrl + videostatsWatchtimeUrl + LOGGED_IN=true, không cần poToken!).
     * 2. Dự phòng: gọi WEB_REMIX /youtubei/v1/player có xác thực.
     */
    private fun fetchTrackingInfo(videoId: String, auth: StoredYouTubeAuth): TrackingOutcome {
        val watchUrl = "$YT_WWW_ORIGIN/watch?v=$videoId"
        val watchPage = runCatching {
            val req = Request.Builder()
                .url(watchUrl)
                .get()
                .header("Cookie", auth.cookie)
                .header("User-Agent", DESKTOP_CHROME_UA)
                .header("Accept-Language", "vi-VN,vi;q=0.9,en;q=0.8")
                .build()
            InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                parseWatchPageTracking(resp.body?.string().orEmpty())
            }
        }.getOrNull()

        if (watchPage != null) {
            if (watchPage.loggedIn == false) {
                return TrackingOutcome(tracking = null, sessionExpired = true)
            }
            val liveCver = watchPage.clientVersion.ifBlank { DEFAULT_WEB_VERSION }
            val liveVis = watchPage.visitorData?.takeIf { it.isNotBlank() } ?: auth.visitorData
            return TrackingOutcome(
                tracking = TrackingInfo(
                    playbackUrl = normalizeStatsHost(watchPage.playbackUrl, YT_WWW_ORIGIN),
                    watchtimeUrl = normalizeStatsHost(watchPage.watchtimeUrl, YT_WWW_ORIGIN),
                    ptrackingUrl = watchPage.ptrackingUrl?.let { normalizeStatsHost(it, YT_WWW_ORIGIN) },
                    origin = YT_WWW_ORIGIN,
                    referer = watchUrl,
                    clientName = "WEB",
                    clientId = "1",
                    clientVersion = liveCver,
                    visitorData = liveVis,
                )
            )
        }

        // Dự phòng: WEB_REMIX /player có xác thực
        val webRemixVer = if (auth.clientVersion.startsWith("1.20")) auth.clientVersion else DEFAULT_WEB_REMIX_VERSION
        val remix = fetchWebPlayerTracking(
            videoId = videoId,
            origin = YT_MUSIC_ORIGIN,
            clientName = "WEB_REMIX",
            clientId = "67",
            clientVersion = webRemixVer,
            auth = auth,
        )
        return TrackingOutcome(tracking = remix)
    }

    private fun fetchWebPlayerTracking(
        videoId: String,
        origin: String,
        clientName: String,
        clientId: String,
        clientVersion: String,
        auth: StoredYouTubeAuth,
    ): TrackingInfo? = runCatching {
        val ctxClient = JSONObject()
            .put("clientName", clientName)
            .put("clientVersion", clientVersion)
            .put("hl", "vi")
            .put("gl", "VN")
            .apply { if (!auth.visitorData.isNullOrBlank()) put("visitorData", auth.visitorData) }
        val ctxObj = JSONObject().put("client", ctxClient)
        if (!auth.dataSyncId.isNullOrBlank()) {
            ctxObj.put("user", JSONObject().put("onBehalfOfUser", auth.dataSyncId))
        }
        val body = JSONObject()
            .put("videoId", videoId)
            .put("context", ctxObj)
            .put("contentCheckOk", true)
            .put("racyCheckOk", true)
            .toString()
        val reqBuilder = Request.Builder()
            .url("$origin/youtubei/v1/player?prettyPrint=false")
            .post(body.toRequestBody(JSON_MEDIA))
            .header("Cookie", auth.cookie)
            .header("Authorization", buildMultiSapisidAuth(auth.cookie, origin))
            .header("Origin", origin)
            .header("X-Origin", origin)
            .header("Referer", "$origin/watch?v=$videoId")
            .header("X-Goog-AuthUser", auth.authUser)
            .header("X-Goog-Api-Format-Version", "1")
            .header("X-YouTube-Client-Name", clientId)
            .header("X-YouTube-Client-Version", clientVersion)
            .header("User-Agent", DESKTOP_CHROME_UA)
        if (!auth.visitorData.isNullOrBlank()) {
            reqBuilder.header("X-Goog-Visitor-Id", auth.visitorData)
        }
        InnerTubeClient.httpClient.newCall(reqBuilder.build()).execute().use { resp ->
            if (!resp.isSuccessful) return@use null
            val root = JSONObject(resp.body?.string().orEmpty())
            val tracking = root.optJSONObject("playbackTracking") ?: return@use null
            val pb = tracking.optJSONObject("videostatsPlaybackUrl")?.optString("baseUrl").orEmpty()
            val wt = tracking.optJSONObject("videostatsWatchtimeUrl")?.optString("baseUrl").orEmpty()
            val pt = tracking.optJSONObject("ptrackingUrl")?.optString("baseUrl")?.takeIf { it.isNotBlank() }
            if (pb.isBlank() || wt.isBlank()) null
            else TrackingInfo(
                playbackUrl = normalizeStatsHost(pb, origin),
                watchtimeUrl = normalizeStatsHost(wt, origin),
                ptrackingUrl = pt?.let { normalizeStatsHost(it, origin) },
                origin = origin,
                referer = "$origin/watch?v=$videoId",
                clientName = clientName,
                clientId = clientId,
                clientVersion = clientVersion,
                visitorData = auth.visitorData,
            )
        }
    }.getOrNull()

    private fun fetchAccountName(auth: StoredYouTubeAuth): String? {
        val attempts = listOf(
            Triple(YT_WWW_ORIGIN, "WEB", "1" to DEFAULT_WEB_VERSION),
            Triple(YT_MUSIC_ORIGIN, "WEB_REMIX", "67" to DEFAULT_WEB_REMIX_VERSION),
        )
        for ((origin, cname, cidVer) in attempts) {
            val (cid, cver) = cidVer
            val found = runCatching {
                val ctxClient = JSONObject()
                    .put("clientName", cname)
                    .put("clientVersion", cver)
                    .put("hl", "vi")
                    .put("gl", "VN")
                    .apply { if (!auth.visitorData.isNullOrBlank()) put("visitorData", auth.visitorData) }
                val ctxObj = JSONObject().put("client", ctxClient)
                if (!auth.dataSyncId.isNullOrBlank()) {
                    ctxObj.put("user", JSONObject().put("onBehalfOfUser", auth.dataSyncId))
                }
                val body = JSONObject().put("context", ctxObj).toString()
                val reqBuilder = Request.Builder()
                    .url("$origin/youtubei/v1/account/account_menu?prettyPrint=false")
                    .post(body.toRequestBody(JSON_MEDIA))
                    .header("Cookie", auth.cookie)
                    .header("Authorization", buildMultiSapisidAuth(auth.cookie, origin))
                    .header("Origin", origin)
                    .header("X-Origin", origin)
                    .header("Referer", "$origin/")
                    .header("X-Goog-AuthUser", auth.authUser)
                    .header("X-Goog-Api-Format-Version", "1")
                    .header("X-YouTube-Client-Name", cid)
                    .header("X-YouTube-Client-Version", cver)
                    .header("User-Agent", DESKTOP_CHROME_UA)
                if (!auth.visitorData.isNullOrBlank()) {
                    reqBuilder.header("X-Goog-Visitor-Id", auth.visitorData)
                }
                InnerTubeClient.httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    extractAccountNameFromJson(JSONObject(resp.body?.string().orEmpty()))
                }
            }.getOrNull()
            if (!found.isNullOrBlank()) return found
        }
        return null
    }

    private fun fetchRecentHistory(auth: StoredYouTubeAuth): List<String> {
        val ctxClient = JSONObject()
            .put("clientName", "WEB")
            .put("clientVersion", DEFAULT_WEB_VERSION)
            .put("hl", "vi")
            .put("gl", "VN")
            .apply { if (!auth.visitorData.isNullOrBlank()) put("visitorData", auth.visitorData) }
        val ctxObj = JSONObject().put("client", ctxClient)
        if (!auth.dataSyncId.isNullOrBlank()) {
            ctxObj.put("user", JSONObject().put("onBehalfOfUser", auth.dataSyncId))
        }
        val body = JSONObject()
            .put("context", ctxObj)
            .put("browseId", "FEhistory")
            .toString()
        val reqBuilder = Request.Builder()
            .url("$YT_WWW_ORIGIN/youtubei/v1/browse?prettyPrint=false")
            .post(body.toRequestBody(JSON_MEDIA))
            .header("Cookie", auth.cookie)
            .header("Authorization", buildMultiSapisidAuth(auth.cookie, YT_WWW_ORIGIN))
            .header("Origin", YT_WWW_ORIGIN)
            .header("X-Origin", YT_WWW_ORIGIN)
            .header("Referer", "$YT_WWW_ORIGIN/feed/history")
            .header("X-Goog-AuthUser", auth.authUser)
            .header("X-Goog-Api-Format-Version", "1")
            .header("X-YouTube-Client-Name", "1")
            .header("X-YouTube-Client-Version", DEFAULT_WEB_VERSION)
            .header("User-Agent", DESKTOP_CHROME_UA)
        if (!auth.visitorData.isNullOrBlank()) {
            reqBuilder.header("X-Goog-Visitor-Id", auth.visitorData)
        }
        InnerTubeClient.httpClient.newCall(reqBuilder.build()).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            val root = JSONObject(resp.body?.string().orEmpty())
            return InnerTubeClient.parseYouTubeVideoRenderers(root)
                .take(5)
                .map { it.title }
        }
    }

    private fun executeStatsGet(url: String, tracking: TrackingInfo, auth: StoredYouTubeAuth): Int {
        val reqBuilder = Request.Builder()
            .url(url)
            .get()
            .header("Cookie", auth.cookie)
            .header("Authorization", buildMultiSapisidAuth(auth.cookie, tracking.origin))
            .header("Origin", tracking.origin)
            .header("X-Origin", tracking.origin)
            .header("Referer", tracking.referer)
            .header("X-Goog-AuthUser", auth.authUser)
            .header("X-Goog-Api-Format-Version", "1")
            .header("X-YouTube-Client-Name", tracking.clientId)
            .header("X-YouTube-Client-Version", tracking.clientVersion)
            .header("User-Agent", DESKTOP_CHROME_UA)
        if (!tracking.visitorData.isNullOrBlank()) {
            reqBuilder.header("X-Goog-Visitor-Id", tracking.visitorData)
        }
        return try {
            InnerTubeClient.httpClient.newCall(reqBuilder.build()).execute().use { it.code }
        } catch (_: Exception) {
            -1
        }
    }

    companion object {
        private const val PREFS_NAME = "tecymisut_yt_watch_sync"
        private const val KEY_COOKIE = "yt_cookie"
        private const val KEY_VISITOR_DATA = "yt_visitor_data"
        private const val KEY_DATASYNC_ID = "yt_datasync_id"
        private const val KEY_CLIENT_VERSION = "yt_client_version"
        private const val KEY_AUTH_USER = "yt_auth_user"
        private const val KEY_ACCOUNT_NAME = "yt_account_name"
        private const val KEY_ENABLED = "yt_sync_enabled"
        private const val KEY_SYNCED_PLAYS = "yt_synced_plays"
        private const val KEY_LAST_TITLE = "yt_last_title"
        private const val KEY_SPOTIFY_COOKIE = "spotify_cookie"

        const val YT_MUSIC_ORIGIN = "https://music.youtube.com"
        const val YT_WWW_ORIGIN = "https://www.youtube.com"
        const val DEFAULT_WEB_REMIX_VERSION = "1.20250210.01.00"
        const val DEFAULT_WEB_VERSION = "2.20250210.01.00"
        private const val DESKTOP_CHROME_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
        private val CPN_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"
        private val YT_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")
        private val PB_URL_REGEX = Regex(""""videostatsPlaybackUrl"\s*:\s*\{\s*"baseUrl"\s*:\s*"([^"]+)"""")
        private val WT_URL_REGEX = Regex(""""videostatsWatchtimeUrl"\s*:\s*\{\s*"baseUrl"\s*:\s*"([^"]+)"""")
        private val PT_URL_REGEX = Regex(""""ptrackingUrl"\s*:\s*\{\s*"baseUrl"\s*:\s*"([^"]+)"""")
        private val CVER_REGEX = Regex(""""INNERTUBE_CLIENT_VERSION"\s*:\s*"([^"]+)"""")
        private val VISITOR_REGEX = Regex(""""VISITOR_DATA"\s*:\s*"([^"]+)"""")
        private val LOGGED_IN_REGEX = Regex(""""LOGGED_IN"\s*:\s*(true|false)""")
        private val rng = SecureRandom()

        private fun unescapeJsonUrl(raw: String): String = raw
            .replace("\\u0026", "&")
            .replace("\\/", "/")

        /** Trích URL tracking + trạng thái LOGGED_IN trực tiếp từ HTML https://www.youtube.com/watch?v=... */
        internal fun parseWatchPageTracking(html: String): WatchPageTracking? {
            if (html.isBlank()) return null
            val loggedIn = LOGGED_IN_REGEX.find(html)?.groupValues?.getOrNull(1)?.let { it == "true" }
            val pb = PB_URL_REGEX.find(html)?.groupValues?.getOrNull(1)?.let(::unescapeJsonUrl).orEmpty()
            val wt = WT_URL_REGEX.find(html)?.groupValues?.getOrNull(1)?.let(::unescapeJsonUrl).orEmpty()
            if (pb.isBlank() || wt.isBlank()) {
                return if (loggedIn == false) WatchPageTracking(false, "", "", null, DEFAULT_WEB_VERSION, null) else null
            }
            val pt = PT_URL_REGEX.find(html)?.groupValues?.getOrNull(1)?.let(::unescapeJsonUrl)?.takeIf { it.isNotBlank() }
            val cver = CVER_REGEX.find(html)?.groupValues?.getOrNull(1)?.takeIf { it.startsWith("2.20") } ?: DEFAULT_WEB_VERSION
            val vis = VISITOR_REGEX.find(html)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }
            return WatchPageTracking(
                loggedIn = loggedIn,
                playbackUrl = pb,
                watchtimeUrl = wt,
                ptrackingUrl = pt,
                clientVersion = cver,
                visitorData = vis,
            )
        }

        private fun extractAccountNameFromJson(node: Any?): String? {
            when (node) {
                is JSONObject -> {
                    val acc = node.optJSONObject("accountName")
                    if (acc != null) {
                        val runs = acc.optJSONArray("runs")
                        if (runs != null && runs.length() > 0) {
                            val txt = (0 until runs.length()).joinToString("") { runs.optJSONObject(it)?.optString("text").orEmpty() }.trim()
                            if (txt.isNotBlank()) return txt
                        }
                        val simple = acc.optString("simpleText").trim()
                        if (simple.isNotBlank()) return simple
                    }
                    val keys = node.keys()
                    while (keys.hasNext()) {
                        extractAccountNameFromJson(node.opt(keys.next()))?.let { return it }
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        extractAccountNameFromJson(node.opt(i))?.let { return it }
                    }
                }
            }
            return null
        }

        internal fun isYouTubeVideoId(id: String): Boolean =
            !id.startsWith("local_") && !id.startsWith("comm_") && YT_ID_REGEX.matches(id)

        internal fun isValidSpotifyCookie(cookieHeader: String): Boolean {
            if (cookieHeader.isBlank()) return false
            return cookieHeader.contains("sp_dc=", ignoreCase = true) ||
                cookieHeader.contains("sp_t=", ignoreCase = true)
        }

        internal fun normalizeDataSyncId(raw: String?): String? =
            raw?.substringBefore("||")?.trim()?.takeIf { it.isNotBlank() }

        internal fun mergeCookies(vararg cookieStrings: String): String {
            val map = LinkedHashMap<String, String>()
            cookieStrings.forEach { raw ->
                raw.split(';').forEach { part ->
                    val idx = part.indexOf('=')
                    if (idx <= 0) return@forEach
                    val k = part.substring(0, idx).trim()
                    val v = part.substring(idx + 1).trim()
                    if (k.isNotEmpty() && v.isNotEmpty()) map[k] = v
                }
            }
            return map.entries.joinToString("; ") { "${it.key}=${it.value}" }
        }

        internal fun parseCookieMap(cookieHeader: String): Map<String, String> {
            val map = LinkedHashMap<String, String>()
            cookieHeader.split(';').forEach { part ->
                val idx = part.indexOf('=')
                if (idx <= 0) return@forEach
                val k = part.substring(0, idx).trim()
                val v = part.substring(idx + 1).trim()
                if (k.isNotEmpty() && v.isNotEmpty()) map[k] = v
            }
            return map
        }

        internal fun extractSapisid(cookieHeader: String): String? {
            if (cookieHeader.isBlank()) return null
            val map = parseCookieMap(cookieHeader)
            return map["SAPISID"] ?: map["__Secure-3PAPISID"] ?: map["__Secure-1PAPISID"]
        }

        private fun sha1Hex(input: String): String {
            val digest = MessageDigest.getInstance("SHA-1").digest(input.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }

        internal fun buildSapisidHash(
            sapisid: String,
            origin: String = YT_MUSIC_ORIGIN,
            epochSec: Long = System.currentTimeMillis() / 1000L,
        ): String {
            val hex = sha1Hex("$epochSec $sapisid $origin")
            return "SAPISIDHASH ${epochSec}_$hex"
        }

        /** Tạo đủ 3 mã SAPISIDHASH + SAPISID1PHASH + SAPISID3PHASH giống hệt Chrome / YouTube chính chủ. */
        internal fun buildMultiSapisidAuth(
            cookieHeader: String,
            origin: String = YT_WWW_ORIGIN,
            epochSec: Long = System.currentTimeMillis() / 1000L,
        ): String {
            val map = parseCookieMap(cookieHeader)
            val base = map["SAPISID"] ?: map["__Secure-3PAPISID"] ?: map["__Secure-1PAPISID"] ?: return ""
            val p1 = map["__Secure-1PAPISID"] ?: base
            val p3 = map["__Secure-3PAPISID"] ?: base
            val h0 = sha1Hex("$epochSec $base $origin")
            val h1 = sha1Hex("$epochSec $p1 $origin")
            val h3 = sha1Hex("$epochSec $p3 $origin")
            return "SAPISIDHASH ${epochSec}_$h0 SAPISID1PHASH ${epochSec}_$h1 SAPISID3PHASH ${epochSec}_$h3"
        }

        internal fun generateCpn(): String = buildString(16) {
            repeat(16) { append(CPN_CHARS[rng.nextInt(CPN_CHARS.length)]) }
        }

        internal fun normalizeStatsHost(url: String, targetOrigin: String = YT_WWW_ORIGIN): String =
            url.replace("https://s.youtube.com/", "$targetOrigin/")

        internal fun buildPtrackingUrl(
            baseUrl: String,
            videoId: String,
            cpn: String,
            clientName: String = "WEB",
            clientVersion: String = DEFAULT_WEB_VERSION,
        ): String {
            val sep = if (baseUrl.contains("?")) "&" else "?"
            return "${baseUrl}${sep}html5=1&video_id=$videoId&cpn=$cpn&c=$clientName&cver=$clientVersion"
        }

        internal fun buildPlaybackUrl(
            baseUrl: String,
            cpn: String,
            durationSec: Int,
            clientName: String = "WEB",
            clientVersion: String = DEFAULT_WEB_VERSION,
            rtSec: Float = 0.5f,
        ): String {
            val sep = if (baseUrl.contains("?")) "&" else "?"
            val hasLen = baseUrl.contains("len=")
            val lenPart = if (hasLen) "" else "&len=$durationSec"
            val rt = String.format(Locale.US, "%.3f", rtSec.coerceAtLeast(0.1f))
            return "${baseUrl}${sep}cpn=$cpn&ver=2&c=$clientName&cver=$clientVersion&fmt=140&afmt=140&cmt=0.000&rt=$rt&volume=100&muted=0&fs=0$lenPart"
        }

        internal fun buildWatchtimeUrl(
            baseUrl: String,
            cpn: String,
            startSec: Float,
            endSec: Float,
            durationSec: Int,
            playing: Boolean,
            isFinal: Boolean = false,
            clientName: String = "WEB",
            clientVersion: String = DEFAULT_WEB_VERSION,
            rtSec: Float = (endSec - startSec).coerceAtLeast(1f),
        ): String {
            val st = String.format(Locale.US, "%.3f", startSec.coerceAtLeast(0f))
            val et = String.format(Locale.US, "%.3f", endSec.coerceAtLeast(startSec))
            val rt = String.format(Locale.US, "%.3f", rtSec.coerceAtLeast(0.5f))
            val stateStr = if (playing) "playing" else "paused"
            val finalParam = if (isFinal) "&final=1" else ""
            val hasLen = baseUrl.contains("len=")
            val lenPart = if (hasLen) "" else "&len=$durationSec"
            val sep = if (baseUrl.contains("?")) "&" else "?"
            return "${baseUrl}${sep}cpn=$cpn&ver=2&c=$clientName&cver=$clientVersion&fmt=140&afmt=140&st=$st&et=$et&cmt=$et&rt=$rt$lenPart&state=$stateStr&volume=100&muted=0$finalParam"
        }
    }
}

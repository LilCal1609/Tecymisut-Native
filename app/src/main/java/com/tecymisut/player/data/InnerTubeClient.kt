package com.tecymisut.player.data

import com.tecymisut.player.model.AlbumItem
import com.tecymisut.player.model.HomeSection
import com.tecymisut.player.model.SearchScope
import com.tecymisut.player.model.StreamSourceMode
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.Dns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request as NpRequest
import org.schabi.newpipe.extractor.downloader.Response as NpResponse
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException
import org.schabi.newpipe.extractor.stream.DeliveryMethod
import org.schabi.newpipe.extractor.stream.StreamInfo
import java.io.IOException
import java.net.Inet4Address
import java.net.InetAddress
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class ResolvedStream(
    val url: String,
    val userAgent: String,
    val mimeType: String,
    val isHls: Boolean = false,
    val bitrateKbps: Int = 0,
    val routeMode: StreamSourceMode = StreamSourceMode.ANDROID_DIRECT,
    val pingMs: Int? = null,
    val loudnessDb: Float? = null,
)

data class StreamRouteProbe(
    val mode: StreamSourceMode,
    val codec: String,
    val bitrateKbps: Int,
    val pingMs: Int?,
    val reachable: Boolean,
    val detail: String = "",
)

/**
 * YouTube Music data client:
 * - Home & Search: gọi thẳng InnerTube WEB_REMIX bằng OkHttp (siêu nhanh, không cần JS engine).
 * - Lấy link phát nhạc: dùng NewPipeExtractor v0.27.1 (giải mã signature + tham số n, chống lỗi HTTP 403 giữa bài).
 */
object InnerTubeClient {
    const val DEFAULT_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; rv:128.0) Gecko/20100101 Firefox/128.0"
    private const val CHROME_SEARCH_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36"
    private const val WEB_REMIX_CLIENT_VERSION = "1.20260401.01.00"
    private const val WEB_CLIENT_VERSION = "2.20260401.01.00"
    private const val VISITOR_DATA_TTL_MS = 6L * 60L * 60L * 1000L
    private val VISITOR_DATA_REGEX = Regex("\"(Cg[a-zA-Z0-9_%-]{10,})\"")

    @Volatile private var cachedVisitorData: String? = null
    @Volatile private var cachedVisitorDataAtMs: Long = 0L

    internal fun extractVisitorDataFromSwJs(raw: String): String? =
        VISITOR_DATA_REGEX.find(raw)?.groupValues?.getOrNull(1)?.takeIf { it.length >= 12 }

    internal fun extractYtInitialDataJson(html: String): JSONObject? {
        val marker = "var ytInitialData = "
        val startIdx = html.indexOf(marker).let { if (it >= 0) it + marker.length else html.indexOf("ytInitialData = ").takeIf { idx -> idx >= 0 }?.plus("ytInitialData = ".length) ?: -1 }
        if (startIdx < 0) return null
        val jsonStart = html.indexOf('{', startIdx)
        if (jsonStart < 0) return null
        var depth = 0
        var inString = false
        var escaped = false
        for (i in jsonStart until html.length) {
            val ch = html[i]
            if (inString) {
                if (escaped) escaped = false
                else if (ch == '\\') escaped = true
                else if (ch == '"') inString = false
            } else {
                when (ch) {
                    '"' -> inString = true
                    '{' -> depth++
                    '}' -> {
                        depth--
                        if (depth == 0) {
                            return runCatching { JSONObject(html.substring(jsonStart, i + 1)) }.getOrNull()
                        }
                    }
                }
            }
        }
        return null
    }

    private fun ensureVisitorData(forceRefresh: Boolean = false): String? {
        val now = System.currentTimeMillis()
        val existing = cachedVisitorData
        if (!forceRefresh && !existing.isNullOrBlank() && now - cachedVisitorDataAtMs < VISITOR_DATA_TTL_MS) {
            return existing
        }
        return synchronized(this) {
            val again = cachedVisitorData
            if (!forceRefresh && !again.isNullOrBlank() && System.currentTimeMillis() - cachedVisitorDataAtMs < VISITOR_DATA_TTL_MS) {
                return@synchronized again
            }
            val fetched = runCatching {
                val req = Request.Builder()
                    .url("https://www.youtube.com/sw.js_data")
                    .header("User-Agent", CHROME_SEARCH_UA)
                    .header("Cookie", "SOCS=CAI")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) null
                    else extractVisitorDataFromSwJs(resp.body?.string().orEmpty())
                }
            }.getOrNull()
            if (!fetched.isNullOrBlank()) {
                cachedVisitorData = fetched
                cachedVisitorDataAtMs = System.currentTimeMillis()
                fetched
            } else {
                cachedVisitorData
            }
        }
    }

    private fun ytmSearchHeaders(visitorData: String? = ensureVisitorData()): Map<String, String> = buildMap {
        put("User-Agent", CHROME_SEARCH_UA)
        put("Origin", "https://music.youtube.com")
        put("Referer", "https://music.youtube.com/")
        put("X-YouTube-Client-Name", "67")
        put("X-YouTube-Client-Version", WEB_REMIX_CLIENT_VERSION)
        put("Cookie", "SOCS=CAI")
        if (!visitorData.isNullOrBlank()) put("X-Goog-Visitor-Id", visitorData)
    }

    private fun ytWebSearchHeaders(visitorData: String? = ensureVisitorData()): Map<String, String> = buildMap {
        put("User-Agent", CHROME_SEARCH_UA)
        put("Origin", "https://www.youtube.com")
        put("Referer", "https://www.youtube.com/")
        put("X-YouTube-Client-Name", "1")
        put("X-YouTube-Client-Version", WEB_CLIENT_VERSION)
        put("Cookie", "SOCS=CAI")
        if (!visitorData.isNullOrBlank()) put("X-Goog-Visitor-Id", visitorData)
    }

    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    internal const val STREAM_TTL_MS = 25L * 60L * 1000L

    private data class CachedStream(val stream: ResolvedStream, val atMs: Long)

    /**
     * Ưu tiên IPv4 trước IPv6 (vẫn giữ IPv6 làm dự phòng cho mạng thuần IPv6) để tránh lỗi
     * nhiều node CDN *.googlevideo.com tại VN treo 10–15s khi kết nối IPv6 trước khi fallback sang IPv4 (~30ms).
     */
    internal fun sortAddressesIpv4First(addresses: List<InetAddress>): List<InetAddress> =
        addresses.sortedBy { if (it is Inet4Address) 0 else 1 }

    private val ipv4FirstDns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> =
            sortAddressesIpv4First(Dns.SYSTEM.lookup(hostname))
    }

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .dns(ipv4FirstDns)
        .dispatcher(Dispatcher().apply {
            maxRequests = 64
            maxRequestsPerHost = 16
        })
        .connectionPool(ConnectionPool(12, 5, TimeUnit.MINUTES))
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .followRedirects(true)
        .build()

    /** Client tách riêng cho ExoPlayer & pre-warm nhạc để lyrics / ảnh bìa / sync nền không bao giờ giành slot kết nối. */
    val playbackHttpClient: OkHttpClient = OkHttpClient.Builder()
        .dns(ipv4FirstDns)
        .dispatcher(Dispatcher().apply {
            maxRequests = 32
            maxRequestsPerHost = 12
        })
        .connectionPool(ConnectionPool(10, 5, TimeUnit.MINUTES))
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .followRedirects(true)
        .build()

    private val streamCache = ConcurrentHashMap<String, CachedStream>()
    private val inFlightResolves = ConcurrentHashMap<String, CompletableDeferred<ResolvedStream>>()
    private const val MAX_STREAM_CACHE_ENTRIES = 100

    @Volatile var preferredStreamMode: StreamSourceMode = StreamSourceMode.AUTO_FASTEST
    @Volatile var autoFastestMeasuredMode: StreamSourceMode? = null
    @Volatile var lastProbeResults: List<StreamRouteProbe> = emptyList()

    fun clearStreamCache() {
        streamCache.clear()
    }

    private fun putStreamCache(videoId: String, stream: ResolvedStream, nowMs: Long = System.currentTimeMillis()) {
        if (streamCache.size >= MAX_STREAM_CACHE_ENTRIES) {
            // Dọn các link hết hạn trước, nếu vẫn đầy thì đẩy bớt các mục cũ nhất để RAM luôn ổn định
            streamCache.entries.removeIf { nowMs - it.value.atMs >= STREAM_TTL_MS }
            if (streamCache.size >= MAX_STREAM_CACHE_ENTRIES) {
                streamCache.entries.sortedBy { it.value.atMs }.take(20).forEach { streamCache.remove(it.key) }
            }
        }
        streamCache[videoId] = CachedStream(stream, nowMs)
    }

    @Volatile
    private var newPipeInitialized = false

    private object OkHttpDownloader : Downloader() {
        override fun execute(request: NpRequest): NpResponse {
            val method = request.httpMethod()
            val url = request.url()
            val data = request.dataToSend()

            val body = when {
                data != null -> data.toRequestBody(null)
                method.equals("POST", ignoreCase = true) || method.equals("PUT", ignoreCase = true) ->
                    ByteArray(0).toRequestBody(null)
                else -> null
            }

            val reqBuilder = Request.Builder().url(url).method(method, body)
            var hasUa = false
            request.headers().forEach { (key, values) ->
                if (key.equals("User-Agent", ignoreCase = true)) hasUa = true
                reqBuilder.removeHeader(key)
                values.forEach { v -> reqBuilder.addHeader(key, v) }
            }
            if (!hasUa) {
                reqBuilder.header("User-Agent", DEFAULT_USER_AGENT)
            }

            httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                if (resp.code == 429) {
                    throw ReCaptchaException("reCaptcha Challenge requested", url)
                }
                return NpResponse(
                    resp.code,
                    resp.message,
                    resp.headers.toMultimap(),
                    resp.body?.string(),
                    resp.request.url.toString(),
                )
            }
        }
    }

    @Synchronized
    private fun ensureNewPipe() {
        if (newPipeInitialized) return
        NewPipe.init(OkHttpDownloader)
        newPipeInitialized = true
    }

    private fun webRemixContext(visitorData: String? = ensureVisitorData()): JSONObject {
        val locale = Locale.getDefault()
        val hl = locale.language.ifBlank { "vi" }
        val gl = locale.country.ifBlank { "VN" }
        val client = JSONObject()
            .put("clientName", "WEB_REMIX")
            .put("clientVersion", WEB_REMIX_CLIENT_VERSION)
            .put("hl", hl)
            .put("gl", gl)
        if (!visitorData.isNullOrBlank()) client.put("visitorData", visitorData)
        return JSONObject().put("client", client)
    }

    /** Cụm đề xuất mặc định cho người dùng mới mở app lần đầu (nhạc trẻ & Rap Việt: MCK, B Ray, Lil Liem, Kiddi, tlinh, Obito...). */
    val DEFAULT_YOUTH_SECTIONS: List<Pair<String, List<String>>> = listOf(
        "Thịnh hành · Rap & Nhạc trẻ Việt" to listOf(
            "MCK B Ray Obito Wxrdie",
            "tlinh Low G HIEUTHUHAI Wren Evans",
        ),
        "New Wave · Underground Việt" to listOf(
            "Lil Liem Kiddi Dangrangto",
            "Hoo Eren BIG WIND Lil Liem",
        ),
        "V-Pop & R&B nghe mãi không chán" to listOf(
            "Sơn Tùng SOOBIN V-Pop hit mới nhất",
            "R&B Việt chill VSTRA Grey D Vũ",
        ),
    )

    suspend fun loadHomeFeed(scope: SearchScope = SearchScope.ALL): List<HomeSection> = withContext(Dispatchers.IO) {
        val youthSections = coroutineScope {
            DEFAULT_YOUTH_SECTIONS.map { (title, queries) ->
                async {
                    val batches = queries.map { q ->
                        async { runCatching { searchSongs(q, extended = false, scope = scope) }.getOrDefault(emptyList()) }
                    }.awaitAll()
                    val merged = buildList {
                        val maxLen = batches.maxOfOrNull { it.size } ?: 0
                        for (i in 0 until maxLen) {
                            for (b in batches) {
                                if (i < b.size) add(b[i])
                            }
                        }
                    }.distinctBy { it.id }.take(18)
                    if (merged.isNotEmpty()) HomeSection(title = title, tracks = merged) else null
                }
            }.awaitAll().filterNotNull()
        }
        if (youthSections.isNotEmpty()) return@withContext youthSections
        if (scope == SearchScope.YOUTUBE) return@withContext emptyList()

        val body = JSONObject()
            .put("context", webRemixContext())
            .put("browseId", "FEmusic_home")
        val json = postJson(
            url = "https://music.youtube.com/youtubei/v1/browse?prettyPrint=false",
            body = body,
            headers = ytmSearchHeaders(),
        )
        parseHomeSections(json)
    }

    private fun webContext(visitorData: String? = ensureVisitorData()): JSONObject {
        val locale = Locale.getDefault()
        val hl = locale.language.ifBlank { "vi" }
        val gl = locale.country.ifBlank { "VN" }
        val client = JSONObject()
            .put("clientName", "WEB")
            .put("clientVersion", WEB_CLIENT_VERSION)
            .put("hl", hl)
            .put("gl", gl)
        if (!visitorData.isNullOrBlank()) client.put("visitorData", visitorData)
        return JSONObject().put("client", client)
    }

    suspend fun searchSongs(
        query: String,
        extended: Boolean = false,
        scope: SearchScope = SearchScope.ALL,
    ): List<Track> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        val vd = ensureVisitorData()
        val ytmHeaders = ytmSearchHeaders(vd)

        if (!extended) {
            return@withContext when (scope) {
                SearchScope.YOUTUBE -> searchYouTubeVideos(trimmed).take(25)
                SearchScope.YT_MUSIC -> {
                    val body = JSONObject()
                        .put("context", webRemixContext(vd))
                        .put("query", trimmed)
                        .put("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV")
                    val ytm = runCatching {
                        parseTracksFromNode(
                            postJson("https://music.youtube.com/youtubei/v1/search?prettyPrint=false", body, ytmHeaders)
                        )
                    }.getOrDefault(emptyList())
                    ytm.ifEmpty { runCatching { searchYouTubeVideos(trimmed).take(25) }.getOrDefault(emptyList()) }
                }
                SearchScope.ALL -> coroutineScope {
                    val ytmJob = async {
                        val body = JSONObject()
                            .put("context", webRemixContext(vd))
                            .put("query", trimmed)
                            .put("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV")
                        runCatching {
                            parseTracksFromNode(
                                postJson("https://music.youtube.com/youtubei/v1/search?prettyPrint=false", body, ytmHeaders)
                            )
                        }.getOrDefault(emptyList())
                    }
                    val ytJob = async {
                        runCatching { searchYouTubeVideos(trimmed) }.getOrDefault(emptyList())
                    }
                    mergeSearchResults(
                        ytmAll = emptyList(),
                        ytmSongs = ytmJob.await(),
                        ytVideos = ytJob.await(),
                        limit = 25,
                    )
                }
            }
        }

        // Chế độ tìm kiếm đầy đủ: chạy SONG SONG YouTube Music (Top + Songs + Videos) & YouTube thường (videoRenderer)
        // để tìm ra hầu hết mọi bài hát: bản chính thức, MV, remix, slowed+reverb, lofi, cover, beat, underground!
        coroutineScope {
            when (scope) {
                SearchScope.YOUTUBE -> {
                    searchYouTubeVideos(trimmed).take(60)
                }
                SearchScope.YT_MUSIC -> {
                    val allJob = async {
                        runCatching {
                            val b = JSONObject().put("context", webRemixContext(vd)).put("query", trimmed)
                            parseTracksFromNode(postJson("https://music.youtube.com/youtubei/v1/search?prettyPrint=false", b, ytmHeaders))
                        }.getOrDefault(emptyList())
                    }
                    val songsJob = async {
                        runCatching {
                            val b = JSONObject().put("context", webRemixContext(vd)).put("query", trimmed).put("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV")
                            parseTracksFromNode(postJson("https://music.youtube.com/youtubei/v1/search?prettyPrint=false", b, ytmHeaders))
                        }.getOrDefault(emptyList())
                    }
                    val vidsJob = async {
                        runCatching {
                            val b = JSONObject().put("context", webRemixContext(vd)).put("query", trimmed).put("params", "EgWKAQIQAWoMEAMQBBAJEAoQBRAV")
                            parseTracksFromNode(postJson("https://music.youtube.com/youtubei/v1/search?prettyPrint=false", b, ytmHeaders))
                        }.getOrDefault(emptyList())
                    }
                    mergeSearchResults(
                        ytmAll = allJob.await(),
                        ytmSongs = songsJob.await(),
                        ytVideos = vidsJob.await(),
                        limit = 60,
                    ).ifEmpty { runCatching { searchYouTubeVideos(trimmed).take(40) }.getOrDefault(emptyList()) }
                }
                SearchScope.ALL -> {
                    val allJob = async {
                        runCatching {
                            val b = JSONObject().put("context", webRemixContext(vd)).put("query", trimmed)
                            parseTracksFromNode(postJson("https://music.youtube.com/youtubei/v1/search?prettyPrint=false", b, ytmHeaders))
                        }.getOrDefault(emptyList())
                    }
                    val songsJob = async {
                        runCatching {
                            val b = JSONObject().put("context", webRemixContext(vd)).put("query", trimmed).put("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV")
                            parseTracksFromNode(postJson("https://music.youtube.com/youtubei/v1/search?prettyPrint=false", b, ytmHeaders))
                        }.getOrDefault(emptyList())
                    }
                    val ytWebJob = async {
                        runCatching { searchYouTubeVideos(trimmed) }.getOrDefault(emptyList())
                    }
                    mergeSearchResults(
                        ytmAll = allJob.await(),
                        ytmSongs = songsJob.await(),
                        ytVideos = ytWebJob.await(),
                        limit = 60,
                    )
                }
            }
        }
    }

    /** Tìm trực tiếp trên YouTube thường (www.youtube.com/youtubei/v1/search) kèm fallback HTML /results (ytInitialData) chống lỗi HTTP 403. */
    suspend fun searchYouTubeVideos(query: String): List<Track> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        val vd = ensureVisitorData()
        val headers = ytWebSearchHeaders(vd)
        val body = JSONObject()
            .put("context", webContext(vd))
            .put("query", trimmed)
        val json = runCatching {
            postJson("https://www.youtube.com/youtubei/v1/search?prettyPrint=false", body, headers)
        }.getOrNull() ?: searchYouTubeHtmlFallback(trimmed) ?: throw IOException("Không thể kết nối tìm kiếm YouTube")

        val out = LinkedHashMap<String, Track>()
        parseYouTubeVideoRenderers(json).forEach { out.putIfAbsent(it.id, it) }

        if (out.size < 28) {
            val token = extractContinuationToken(json)
            if (!token.isNullOrBlank()) {
                val contBody = JSONObject()
                    .put("context", webContext(ensureVisitorData()))
                    .put("continuation", token)
                runCatching {
                    postJson("https://www.youtube.com/youtubei/v1/search?prettyPrint=false", contBody, ytWebSearchHeaders())
                }.getOrNull()?.let { contJson ->
                    parseYouTubeVideoRenderers(contJson).forEach { out.putIfAbsent(it.id, it) }
                }
            }
        }
        out.values.toList()
    }

    private fun searchYouTubeHtmlFallback(query: String): JSONObject? = runCatching {
        val enc = java.net.URLEncoder.encode(query, "UTF-8")
        val req = Request.Builder()
            .url("https://www.youtube.com/results?search_query=$enc&hl=vi&gl=VN")
            .header("User-Agent", CHROME_SEARCH_UA)
            .header("Accept-Language", "vi-VN,vi;q=0.9,en;q=0.8")
            .header("Cookie", "CONSENT=YES+cb.20230531-07-p0.en+FX+417; SOCS=CAI")
            .build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use null
            val html = resp.body?.string().orEmpty()
            extractVisitorDataFromSwJs(html)?.let { freshVd ->
                cachedVisitorData = freshVd
                cachedVisitorDataAtMs = System.currentTimeMillis()
            }
            extractYtInitialDataJson(html)
        }
    }.getOrNull()

    /**
     * Gộp thông minh kết quả tìm kiếm: đặt Top Result lên đầu, sau đó xen kẽ YT Music Songs & YouTube thường
     * để cả bản chính thức lẫn MV/remix/slowed/lofi/underground đều hiện ngay trên đầu, không đẩy nhau mất.
     */
    internal fun mergeSearchResults(
        ytmAll: List<Track>,
        ytmSongs: List<Track>,
        ytVideos: List<Track>,
        limit: Int = 60,
    ): List<Track> {
        val out = LinkedHashMap<String, Track>()
        // 1. Giữ nguyên 2 kết quả khớp chính xác nhất ở trang tổng hợp YT Music (gồm musicCardShelfRenderer Top Result)
        ytmAll.take(2).forEach { out.putIfAbsent(it.id, it) }
        // 2. Xen kẽ từng cặp YT Music Songs ↔ YouTube thường để không bên nào chiếm hết danh sách
        val maxLen = maxOf(ytmSongs.size, ytVideos.size)
        for (i in 0 until maxLen) {
            if (out.size >= limit) break
            if (i < ytmSongs.size) out.putIfAbsent(ytmSongs[i].id, ytmSongs[i])
            if (out.size >= limit) break
            if (i < ytVideos.size) out.putIfAbsent(ytVideos[i].id, ytVideos[i])
        }
        // 3. Bổ sung phần còn lại của ytmAll
        for (t in ytmAll) {
            if (out.size >= limit) break
            out.putIfAbsent(t.id, t)
        }
        return out.values.toList()
    }

    /** Gợi ý tìm kiếm tức thì theo từ đang gõ (vd: "dang" -> "dangrangto", "dáng em", "đáng ra anh không nên"...). */
    suspend fun fetchSearchSuggestions(query: String): List<String> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        // 1. Gọi thẳng InnerTube YouTube Music (chính xác tên bài hát, nghệ sĩ & tiếng Việt có dấu)
        val ytMusic = runCatching {
            val body = JSONObject()
                .put("context", webRemixContext())
                .put("input", trimmed)
            val json = postJson(
                url = "https://music.youtube.com/youtubei/v1/music/get_search_suggestions?prettyPrint=false",
                body = body,
                headers = ytmSearchHeaders(),
            )
            parseYtMusicSuggestions(json)
        }.getOrDefault(emptyList())

        // 2. Bổ sung thêm gợi ý mở rộng tiếng Việt từ suggestqueries.google.com
        val googleYt = runCatching {
            val enc = java.net.URLEncoder.encode(trimmed, "UTF-8")
            val req = Request.Builder()
                .url("https://suggestqueries.google.com/complete/search?client=firefox&ds=yt&hl=vi&gl=VN&q=$enc")
                .header("User-Agent", DEFAULT_USER_AGENT)
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) emptyList()
                else parseSearchSuggestions(resp.body?.string().orEmpty())
            }
        }.getOrDefault(emptyList())

        val seen = HashSet<String>()
        buildList {
            for (s in ytMusic + googleYt) {
                val clean = s.trim()
                if (clean.isNotBlank() && seen.add(clean.lowercase(Locale.ROOT))) {
                    add(clean)
                    if (size >= 10) break
                }
            }
        }
    }

    fun parseYtMusicSuggestions(json: JSONObject): List<String> {
        val out = mutableListOf<String>()
        val contents = json.optJSONArray("contents") ?: return emptyList()
        for (i in 0 until contents.length()) {
            val section = contents.optJSONObject(i)?.optJSONObject("searchSuggestionsSectionRenderer") ?: continue
            val items = section.optJSONArray("contents") ?: continue
            for (j in 0 until items.length()) {
                val row = items.optJSONObject(j) ?: continue
                val sugRuns = row.optJSONObject("searchSuggestionRenderer")
                    ?.optJSONObject("suggestion")
                    ?.optJSONArray("runs")
                if (sugRuns != null) {
                    val text = (0 until sugRuns.length()).joinToString("") {
                        sugRuns.optJSONObject(it)?.optString("text").orEmpty()
                    }.trim()
                    if (text.isNotBlank()) out.add(text)
                    continue
                }
                val itemRuns = row.optJSONObject("musicResponsiveListItemRenderer")
                    ?.optJSONArray("flexColumns")
                    ?.optJSONObject(0)
                    ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                    ?.optJSONObject("text")
                    ?.optJSONArray("runs")
                if (itemRuns != null) {
                    val text = (0 until itemRuns.length()).joinToString("") {
                        itemRuns.optJSONObject(it)?.optString("text").orEmpty()
                    }.trim()
                    if (text.isNotBlank()) out.add(text)
                }
            }
        }
        return out.distinct().take(10)
    }

    fun parseSearchSuggestions(raw: String): List<String> {
        val start = raw.indexOf('[')
        val end = raw.lastIndexOf(']')
        if (start < 0 || end <= start) return emptyList()
        return runCatching {
            val root = JSONArray(raw.substring(start, end + 1))
            val arr = root.optJSONArray(1) ?: return emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.opt(i)
                    val text = when (item) {
                        is JSONArray -> item.optString(0)
                        is String -> item
                        else -> ""
                    }.trim()
                    if (text.isNotBlank()) add(text)
                }
            }.distinct().take(10)
        }.getOrDefault(emptyList())
    }

    /** Tải danh sách bài hát thật từ một Playlist YouTube Music (tự phân trang continuation tối đa 200 bài). */
    suspend fun fetchPlaylistTracks(playlistId: String, maxTracks: Int = 200): Pair<String, List<Track>> = withContext(Dispatchers.IO) {
        val cleanId = playlistId.removePrefix("VL").trim()
        if (cleanId.isEmpty()) return@withContext "" to emptyList()
        val limit = maxTracks.coerceIn(1, 200)
        val headers = ytmSearchHeaders()
        val body = JSONObject()
            .put("context", webRemixContext())
            .put("browseId", "VL$cleanId")
        val json = postJson(
            url = "https://music.youtube.com/youtubei/v1/browse?prettyPrint=false",
            body = body,
            headers = headers,
        )
        val header = json.optJSONObject("header")
        val title = header?.optJSONObject("musicDetailHeaderRenderer")
            ?.optJSONObject("title")?.optJSONArray("runs")
            ?.let { r -> (0 until r.length()).joinToString("") { r.optJSONObject(it)?.optString("text").orEmpty() } }
            ?.takeIf { it.isNotBlank() }
            ?: header?.optJSONObject("musicResponsiveHeaderRenderer")
                ?.optJSONObject("title")?.optJSONArray("runs")
                ?.let { r -> (0 until r.length()).joinToString("") { r.optJSONObject(it)?.optString("text").orEmpty() } }
            ?: "Playlist YouTube Music"

        val collected = LinkedHashMap<String, Track>()
        parseTracksFromNode(json).forEach { t ->
            if (collected.size < limit) collected.putIfAbsent(t.id, t)
        }

        // Theo dõi continuation token nếu playlist có hơn 100 bài (tối đa 3 trang tiếp theo để chạm mốc 200 bài)
        var nextToken = extractContinuationToken(json)
        var pages = 0
        while (!nextToken.isNullOrBlank() && collected.size < limit && pages < 3) {
            pages++
            val encToken = java.net.URLEncoder.encode(nextToken, "UTF-8")
            val contBody = JSONObject()
                .put("context", webRemixContext())
                .put("continuation", nextToken)
            val contJson = runCatching {
                postJson(
                    url = "https://music.youtube.com/youtubei/v1/browse?prettyPrint=false&ctoken=$encToken&continuation=$encToken&type=next",
                    body = contBody,
                    headers = headers,
                )
            }.getOrNull() ?: break
            val before = collected.size
            parseTracksFromNode(contJson).forEach { t ->
                if (collected.size < limit) collected.putIfAbsent(t.id, t)
            }
            if (collected.size == before) break
            val tokenAfter = extractContinuationToken(contJson)
            if (tokenAfter == nextToken) break
            nextToken = tokenAfter
        }

        title to collected.values.toList()
    }

    /** Trích continuation token từ phản hồi InnerTube browse (hỗ trợ cả nextContinuationData lẫn continuationCommand). */
    internal fun extractContinuationToken(node: Any?): String? {
        when (node) {
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    val found = extractContinuationToken(node.opt(i))
                    if (!found.isNullOrBlank()) return found
                }
            }
            is JSONObject -> {
                val directNext = node.optJSONObject("nextContinuationData")?.optString("continuation").orEmpty()
                if (directNext.length >= 16) return directNext
                val directCmd = node.optJSONObject("continuationCommand")?.optString("token").orEmpty()
                if (directCmd.length >= 16) return directCmd
                val keys = node.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    if (k == "responseContext" || k == "header") continue
                    val found = extractContinuationToken(node.opt(k))
                    if (!found.isNullOrBlank()) return found
                }
            }
        }
        return null
    }

    /** Tìm kiếm album của nghệ sĩ / từ khoá trên YouTube Music để tín đồ nghe trọn album. */
    suspend fun searchAlbums(query: String): List<AlbumItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        try {
            val body = JSONObject()
                .put("context", webRemixContext())
                .put("query", "$trimmed album")
                .put("params", "EgWKAQIYAWoMEAMQBBAJEAoQBRAV")
            val json = postJson(
                url = "https://music.youtube.com/youtubei/v1/search?prettyPrint=false",
                body = body,
                headers = ytmSearchHeaders(),
            )
            val out = mutableListOf<AlbumItem>()
            collectAlbums(json, out, HashSet())
            if (out.isNotEmpty()) return@withContext out.take(18)
        } catch (_: Exception) {
        }
        // Fallback: gom theo nghệ sĩ từ kết quả bài hát
        searchSongs("$trimmed full album").take(12).map { t ->
            AlbumItem(
                id = "alb:${t.id}",
                title = t.title,
                artist = t.artist,
                thumbUrl = t.highResThumb(400),
                query = "${t.title} ${t.artist}",
            )
        }
    }

    private fun collectAlbums(node: Any?, out: MutableList<AlbumItem>, seen: MutableSet<String>) {
        when (node) {
            is JSONArray -> for (i in 0 until node.length()) collectAlbums(node.opt(i), out, seen)
            is JSONObject -> {
                val item = node.optJSONObject("musicResponsiveListItemRenderer")
                if (item != null) {
                    val browseId = item.optJSONObject("navigationEndpoint")
                        ?.optJSONObject("browseEndpoint")
                        ?.optString("browseId")
                        .orEmpty()
                    val cols = item.optJSONArray("flexColumns")
                    val title = cols?.optJSONObject(0)
                        ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                        ?.optJSONObject("text")
                        ?.optJSONArray("runs")
                        ?.let { runs -> (0 until runs.length()).joinToString("") { runs.optJSONObject(it)?.optString("text").orEmpty() } }
                        ?.trim().orEmpty()
                    val sub = cols?.optJSONObject(1)
                        ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                        ?.optJSONObject("text")
                        ?.optJSONArray("runs")
                        ?.let { runs -> (0 until runs.length()).joinToString("") { runs.optJSONObject(it)?.optString("text").orEmpty() } }
                        ?.trim().orEmpty()
                    val thumb = item.optJSONObject("thumbnail")
                        ?.optJSONObject("musicThumbnailRenderer")
                        ?.optJSONObject("thumbnail")
                        ?.optJSONArray("thumbnails")
                        ?.let { arr -> if (arr.length() > 0) arr.optJSONObject(arr.length() - 1)?.optString("url") else null }
                    val key = browseId.ifBlank { title }
                    if (title.isNotBlank() && key.isNotBlank() && seen.add(key)) {
                        val artistClean = sub.split("•", "·").map { it.trim() }
                            .firstOrNull { it.isNotBlank() && !it.equals("Album", true) && !it.equals("EP", true) && !it.equals("Đĩa đơn", true) }
                            ?: sub.ifBlank { "Album" }
                        out.add(
                            AlbumItem(
                                id = key,
                                title = title,
                                artist = artistClean,
                                thumbUrl = thumb,
                                query = "$title $artistClean",
                            )
                        )
                    }
                }
                val keys = node.keys()
                while (keys.hasNext()) collectAlbums(node.opt(keys.next()), out, seen)
            }
        }
    }

    /** Nhận diện bài hát Việt Nam (có dấu tiếng Việt hoặc thuộc nghệ sĩ Việt/underground). */
    fun isVietnameseTrack(title: String, artist: String): Boolean {
        val text = "$title $artist"
        if (VN_DIACRITICS_REGEX.containsMatchIn(text)) return true
        val lower = text.lowercase(Locale.ROOT)
        return VN_ARTIST_HINTS.any { lower.contains(it) }
    }

    /** Gợi ý tự động phát bài kế tiếp: bài Việt luôn ưu tiên nối tiếp sang nhạc Việt cùng gu! */
    suspend fun findAutoplayNext(
        current: Track,
        recentIds: Set<String>,
        dislikedIds: Set<String>,
        scope: SearchScope = SearchScope.ALL,
    ): List<Track> = withContext(Dispatchers.IO) {
        val primaryArtist = current.artist.split(",", "•", "·").firstOrNull()?.trim().orEmpty()
        val isVn = isVietnameseTrack(current.title, current.artist)
        val queries = if (isVn) {
            listOf(
                if (primaryArtist.isNotBlank()) "$primaryArtist nhạc Việt" else "${current.title} nhạc Việt",
                "Lil Liem Kiddi Hoo Eren nhạc Việt",
            )
        } else {
            listOf(
                if (primaryArtist.isNotBlank()) "$primaryArtist top songs" else "${current.title} songs",
            )
        }
        val pool = mutableListOf<Track>()
        for (q in queries) {
            val found = runCatching { searchSongs(q, extended = false, scope = scope) }.getOrDefault(emptyList())
            pool.addAll(found)
            if (pool.size >= 14) break
        }
        val filtered = pool
            .distinctBy { it.id }
            .filter { it.id != current.id && it.id !in dislikedIds && it.id !in recentIds }
        if (isVn) {
            val vnFirst = filtered.filter { isVietnameseTrack(it.title, it.artist) }
            if (vnFirst.isNotEmpty()) vnFirst.take(12) else filtered.take(12)
        } else {
            filtered.take(12)
        }
    }

    private val VN_DIACRITICS_REGEX = Regex("[àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]")
    private val VN_ARTIST_HINTS = listOf(
        "kiddi", "lil liem", "lilliem", "hoo", "eren", "big wind", "dangrangto",
        "mck", "obito", "wxrdie", "tlinh", "low g", "wren evans", "hieuthuhai",
        "son tung", "quan a.p", "vstra", "grey d", "amee", "b ray", "andree",
        "touliver", "binz", "soobin", "den vau", "vu.", "ngot", "chillies",
        "nhac viet", "v-pop", "rap viet",
    )

    /** Gọi nhanh InnerTube ANDROID (~250ms) để lấy luồng MP4 progressive (itag 18, AAC 44.1kHz stereo, không dính 403 poToken). */
    private fun fetchAndroidProgressiveMp4(videoId: String): ResolvedStream? {
        val ver = FirebaseTelemetry.ytAndroidClientVersion()
        val androidUa = "com.google.android.youtube/$ver (Linux; U; Android 14) gzip"
        // Đôi lúc phản hồi đầu của ANDROID thiếu streamingData.formats; thử lại nhanh 1 lần (~250ms) trước khi rơi xuống NewPipe (5–12s)
        repeat(2) {
            val found = runCatching {
                val androidBody = JSONObject()
                    .put("videoId", videoId)
                    .put(
                        "context",
                        JSONObject().put(
                            "client",
                            JSONObject()
                                .put("clientName", "ANDROID")
                                .put("clientVersion", ver)
                                .put("androidSdkVersion", 34)
                                .put("hl", "vi")
                                .put("gl", "VN")
                        )
                    )
                    .put("contentCheckOk", true)
                    .put("racyCheckOk", true)
                val root = postJson(
                    url = "https://www.youtube.com/youtubei/v1/player?prettyPrint=false",
                    body = androidBody,
                    headers = mapOf(
                        "User-Agent" to androidUa,
                        "X-YouTube-Client-Name" to "3",
                        "X-YouTube-Client-Version" to ver,
                    ),
                )
                val loudnessDb = parseLoudnessDb(root)
                parseProgressiveMp4Url(root)?.let { url ->
                    ResolvedStream(
                        url = url,
                        userAgent = androidUa,
                        mimeType = "audio/mp4",
                        isHls = false,
                        bitrateKbps = 96,
                        routeMode = StreamSourceMode.ANDROID_DIRECT,
                        loudnessDb = loudnessDb,
                    )
                }
            }.getOrNull()
            if (found != null) return found
        }
        return null
    }

    /** Đọc chỉ số độ lớn âm thanh chuẩn LUFS (`playerConfig.audioConfig.loudnessDb`) do YouTube đo sẵn cho từng bài. */
    internal fun parseLoudnessDb(root: JSONObject): Float? {
        val cfg = root.optJSONObject("playerConfig")?.optJSONObject("audioConfig") ?: return null
        if (!cfg.has("loudnessDb")) return null
        val v = cfg.optDouble("loudnessDb", Double.NaN)
        return if (v.isFinite()) v.toFloat() else null
    }

    internal data class ParsedAudioCandidate(
        val url: String,
        val mimeType: String,
        val bitrateKbps: Int,
        val isOpus: Boolean,
    )

    /** Trích luồng âm thanh thuần (Opus 160k itag 251 hoặc AAC 128–256k itag 140/141) từ streamingData.adaptiveFormats. */
    internal fun parseAdaptiveAudioStream(root: JSONObject, preferOpus: Boolean): ParsedAudioCandidate? {
        val fmts = root.optJSONObject("streamingData")?.optJSONArray("adaptiveFormats") ?: return null
        var best: ParsedAudioCandidate? = null
        var bestScore = Int.MIN_VALUE
        for (i in 0 until fmts.length()) {
            val f = fmts.optJSONObject(i) ?: continue
            val u = f.optString("url")
            val mime = f.optString("mimeType")
            if (u.isBlank() || !mime.startsWith("audio/", ignoreCase = true)) continue
            val isOpus = mime.contains("webm", true) || mime.contains("opus", true)
            val isAac = mime.contains("mp4", true) || mime.contains("mp4a", true) || mime.contains("m4a", true)
            val kbps = (f.optInt("averageBitrate", 0).takeIf { it > 0 } ?: f.optInt("bitrate", 0)) / 1000
            val codecBonus = when {
                preferOpus && isOpus -> 100_000
                !preferOpus && isAac -> 100_000
                else -> 0
            }
            val score = codecBonus + kbps
            if (score > bestScore) {
                bestScore = score
                best = ParsedAudioCandidate(url = u, mimeType = mime, bitrateKbps = kbps.coerceAtLeast(64), isOpus = isOpus)
            }
        }
        return best
    }

    /** Gọi nhanh InnerTube ANDROID / IOS (~200ms) và KIỂM CHỨNG HTTP HEAD 200 trước khi trả về (chặn triệt để link 403 poToken). */
    private fun fetchVerifiedInnerTubeAdaptiveAudio(videoId: String, preferOpus: Boolean): ResolvedStream? {
        val ver = FirebaseTelemetry.ytAndroidClientVersion()
        val clients = listOf(
            Triple("ANDROID", ver, "3"),
            Triple("IOS", "20.10.4", "5"),
        )
        for ((clientName, clientVer, clientId) in clients) {
            val ua = if (clientName == "IOS") {
                "com.google.ios.youtube/$clientVer (iPhone16,2; U; CPU iOS 18_2 like Mac OS X)"
            } else {
                "com.google.android.youtube/$clientVer (Linux; U; Android 14) gzip"
            }
            val found = runCatching {
                val clientObj = JSONObject()
                    .put("clientName", clientName)
                    .put("clientVersion", clientVer)
                    .put("hl", "vi")
                    .put("gl", "VN")
                if (clientName == "IOS") {
                    clientObj.put("deviceMake", "Apple").put("deviceModel", "iPhone16,2").put("osName", "iPhone").put("osVersion", "18.2.0.22C152")
                } else {
                    clientObj.put("androidSdkVersion", 34)
                }
                val body = JSONObject()
                    .put("videoId", videoId)
                    .put("context", JSONObject().put("client", clientObj))
                    .put("contentCheckOk", true)
                    .put("racyCheckOk", true)
                val root = postJson(
                    url = "https://www.youtube.com/youtubei/v1/player?prettyPrint=false",
                    body = body,
                    headers = mapOf(
                        "User-Agent" to ua,
                        "X-YouTube-Client-Name" to clientId,
                        "X-YouTube-Client-Version" to clientVer,
                    ),
                )
                val loudnessDb = parseLoudnessDb(root)
                val cand = parseAdaptiveAudioStream(root, preferOpus = preferOpus) ?: return@runCatching null
                if (preferOpus && !cand.isOpus) return@runCatching null
                // Bắt buộc kiểm chứng bằng HTTP HEAD (KHÔNG dùng Range: bytes=0-0 vì YouTube trả 206 giả cho link bị 403!)
                val ping = measureStreamPingMs(cand.url, ua) ?: return@runCatching null
                ResolvedStream(
                    url = cand.url,
                    userAgent = ua,
                    mimeType = cand.mimeType,
                    isHls = false,
                    bitrateKbps = cand.bitrateKbps,
                    routeMode = if (cand.isOpus) StreamSourceMode.OPUS_HQ else StreamSourceMode.AAC_STUDIO,
                    pingMs = ping,
                    loudnessDb = loudnessDb,
                )
            }.getOrNull()
            if (found != null) return found
        }
        return null
    }

    /** Lấy luồng HLS phân mảnh thích ứng qua InnerTube IOS và xác thực HTTP 200. */
    private fun fetchInnerTubeHls(videoId: String): ResolvedStream? {
        val ver = "20.10.4"
        val iosUa = "com.google.ios.youtube/$ver (iPhone16,2; U; CPU iOS 18_2 like Mac OS X)"
        return runCatching {
            val body = JSONObject()
                .put("videoId", videoId)
                .put(
                    "context",
                    JSONObject().put(
                        "client",
                        JSONObject()
                            .put("clientName", "IOS")
                            .put("clientVersion", ver)
                            .put("deviceMake", "Apple")
                            .put("deviceModel", "iPhone16,2")
                            .put("osName", "iPhone")
                            .put("osVersion", "18.2.0.22C152")
                            .put("hl", "vi")
                            .put("gl", "VN")
                    )
                )
                .put("contentCheckOk", true)
                .put("racyCheckOk", true)
            val root = postJson(
                url = "https://www.youtube.com/youtubei/v1/player?prettyPrint=false",
                body = body,
                headers = mapOf(
                    "User-Agent" to iosUa,
                    "X-YouTube-Client-Name" to "5",
                    "X-YouTube-Client-Version" to ver,
                ),
            )
            val loudnessDb = parseLoudnessDb(root)
            val hls = root.optJSONObject("streamingData")?.optString("hlsManifestUrl").orEmpty()
            if (hls.isBlank()) return@runCatching null
            val ping = measureStreamPingMs(hls, iosUa) ?: return@runCatching null
            ResolvedStream(
                url = hls,
                userAgent = iosUa,
                mimeType = "application/x-mpegURL",
                isHls = true,
                bitrateKbps = 128,
                routeMode = StreamSourceMode.HLS_ADAPTIVE,
                pingMs = ping,
                loudnessDb = loudnessDb,
            )
        }.getOrNull()
    }

    internal fun isPlayableHttpStatus(code: Int): Boolean = code in 200..299

    /**
     * Đo ping thực tế (RTT ms) bằng HTTP HEAD (không tải body, không gửi Range: bytes=0-0 giả).
     * Vừa đo đúng độ trễ CDN vừa phát hiện ngay link bị YouTube chặn HTTP 403 poToken!
     */
    private fun measureStreamPingMs(url: String, userAgent: String): Int? = runCatching {
        val probeClient = playbackHttpClient.newBuilder()
            .connectTimeout(2_500, TimeUnit.MILLISECONDS)
            .readTimeout(2_500, TimeUnit.MILLISECONDS)
            .build()
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .head()
            .build()
        val t0 = System.nanoTime()
        probeClient.newCall(req).execute().use { resp ->
            val rtt = ((System.nanoTime() - t0) / 1_000_000L).toInt().coerceAtLeast(1)
            if (isPlayableHttpStatus(resp.code)) rtt else null
        }
    }.getOrNull()

    /**
     * Điểm xếp hạng luồng: ưu tiên PING THẤP NHẤT kết hợp CHẤT LƯỢNG CAO (điểm càng thấp càng ngon).
     */
    internal fun scoreStreamProbe(probe: StreamRouteProbe): Double {
        if (!probe.reachable || probe.pingMs == null) return Double.MAX_VALUE
        val qualityBonus = probe.bitrateKbps.coerceIn(0, 256) * 0.28
        return probe.pingMs.toDouble() - qualityBonus
    }

    internal fun pickBestLowPingRoute(probes: List<StreamRouteProbe>): StreamSourceMode =
        probes.filter { it.reachable && it.pingMs != null }
            .minByOrNull { scoreStreamProbe(it) }
            ?.mode ?: StreamSourceMode.ANDROID_DIRECT

    /** Đo ping thực tế song song tất cả 4 luồng nhạc thật từ NewPipe + InnerTube (xác thực HTTP 200 bằng HEAD). */
    suspend fun probeAllStreamRoutes(sampleVideoId: String? = null): List<StreamRouteProbe> = coroutineScope {
        val vid = sampleVideoId?.takeIf { it.length == 11 } ?: "dQw4w9WgXcQ"
        val directStream = async(Dispatchers.IO) {
            withTimeoutOrNull(3_000L) { fetchAndroidProgressiveMp4(vid) }
        }
        val npInfo = async(Dispatchers.IO) {
            withTimeoutOrNull(6_000L) {
                runCatching {
                    ensureNewPipe()
                    StreamInfo.getInfo(ServiceList.YouTube, "https://www.youtube.com/watch?v=$vid")
                }.getOrNull()
            }
        }
        val prog = directStream.await()
        val info = npInfo.await()

        val npOpus = info?.audioStreams
            ?.filter { it.isUrl && it.content.isNotBlank() && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
            ?.filter { val m = it.format?.mimeType.orEmpty(); m.contains("opus", true) || m.contains("webm", true) }
            ?.maxByOrNull { it.averageBitrate }
        val npAac = info?.audioStreams
            ?.filter { it.isUrl && it.content.isNotBlank() && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
            ?.filter { val m = it.format?.mimeType.orEmpty(); m.contains("mp4", true) || m.contains("m4a", true) }
            ?.maxByOrNull { it.averageBitrate }
        val npHls = info?.hlsUrl?.takeIf { it.isNotBlank() }

        val candidates: List<Triple<StreamSourceMode, Pair<String, Int>?, String>> = listOf(
            Triple(
                StreamSourceMode.OPUS_HQ,
                npOpus?.let { it.content to it.averageBitrate.coerceAtLeast(128) },
                DEFAULT_USER_AGENT,
            ),
            Triple(
                StreamSourceMode.AAC_STUDIO,
                npAac?.let { it.content to it.averageBitrate.coerceAtLeast(128) },
                DEFAULT_USER_AGENT,
            ),
            Triple(
                StreamSourceMode.ANDROID_DIRECT,
                prog?.let { it.url to 96 } ?: info?.videoStreams
                    ?.filter { it.isUrl && it.content.isNotBlank() && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
                    ?.minByOrNull { it.height.takeIf { h -> h > 0 } ?: 720 }
                    ?.let { it.content to 96 },
                prog?.userAgent ?: DEFAULT_USER_AGENT,
            ),
            Triple(
                StreamSourceMode.HLS_ADAPTIVE,
                npHls?.let { it to 128 },
                DEFAULT_USER_AGENT,
            ),
        )

        val raw = candidates.map { (mode, urlAndKbps, ua) ->
            async(Dispatchers.IO) {
                val codecLabel = when (mode) {
                    StreamSourceMode.OPUS_HQ -> "OPUS"
                    StreamSourceMode.HLS_ADAPTIVE -> "HLS"
                    else -> "AAC"
                }
                if (urlAndKbps == null) {
                    StreamRouteProbe(mode = mode, codec = codecLabel, bitrateKbps = 0, pingMs = null, reachable = false, detail = "Không khả dụng")
                } else {
                    val (url, kbps) = urlAndKbps
                    val ping = withTimeoutOrNull(3_000L) { measureStreamPingMs(url, ua) }
                    StreamRouteProbe(
                        mode = mode,
                        codec = codecLabel,
                        bitrateKbps = kbps,
                        pingMs = ping,
                        reachable = ping != null,
                        detail = if (ping != null) "$codecLabel ${kbps}k" else "Chặn 403",
                    )
                }
            }
        }.awaitAll()

        val sorted = raw.sortedWith(compareBy<StreamRouteProbe> { !it.reachable }.thenBy { scoreStreamProbe(it) })
        lastProbeResults = sorted
        if (sorted.any { it.reachable }) {
            autoFastestMeasuredMode = pickBestLowPingRoute(sorted)
        }
        sorted
    }

    private val streamResolveScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + Dispatchers.IO,
    )

    suspend fun resolveStream(videoId: String, forceExtractor: Boolean = false): ResolvedStream {
        val now = System.currentTimeMillis()
        if (!forceExtractor) {
            streamCache[videoId]?.let { cached ->
                if (now - cached.atMs < STREAM_TTL_MS) return cached.stream
            }
        }

        // Gộp các yêu cầu trùng lặp trên scope độc lập để việc huỷ prefetch/crossfade KHÔNG bao giờ làm lỗi người chờ đang phát!
        val flightKey = if (forceExtractor) "$videoId#np" else videoId
        val newDeferred = CompletableDeferred<ResolvedStream>()
        val existing = inFlightResolves.putIfAbsent(flightKey, newDeferred)
        if (existing != null) {
            return existing.await()
        }

        streamResolveScope.launch {
            try {
                val resolved = resolveStreamUncached(videoId, forceExtractor)
                putStreamCache(videoId, resolved)
                newDeferred.complete(resolved)
            } catch (t: Throwable) {
                newDeferred.completeExceptionally(t)
            } finally {
                inFlightResolves.remove(flightKey, newDeferred)
            }
        }
        return newDeferred.await()
    }

    private fun resolveStreamUncached(videoId: String, forceExtractor: Boolean = false): ResolvedStream {
        val activeMode = when (val req = preferredStreamMode) {
            // Mặc định an toàn tuyệt đối: dùng tuyến đã đo được ping thấp nhất, nếu chưa đo thì ưu tiên tuyến ổn định nhất
            StreamSourceMode.AUTO_FASTEST -> autoFastestMeasuredMode ?: StreamSourceMode.ANDROID_DIRECT
            else -> req
        }
        val cachedPing = lastProbeResults.firstOrNull { it.mode == activeMode && it.reachable }?.pingMs

        // 1. Tuyến nhanh InnerTube (chỉ chấp nhận khi đã xác thực HTTP HEAD 200 thật — không bao giờ trả link 403!)
        if (!forceExtractor) {
            val fastStream = when (activeMode) {
                StreamSourceMode.ANDROID_DIRECT, StreamSourceMode.AUTO_FASTEST ->
                    fetchAndroidProgressiveMp4(videoId)
                StreamSourceMode.OPUS_HQ ->
                    fetchVerifiedInnerTubeAdaptiveAudio(videoId, preferOpus = true)
                StreamSourceMode.AAC_STUDIO ->
                    fetchVerifiedInnerTubeAdaptiveAudio(videoId, preferOpus = false)
                StreamSourceMode.HLS_ADAPTIVE ->
                    fetchInnerTubeHls(videoId)
            }
            if (fastStream != null) {
                return if (fastStream.pingMs == null && cachedPing != null) fastStream.copy(pingMs = cachedPing) else fastStream
            }
        }

        // 2. Bộ giải mã chính NewPipe Extractor (giải mã chữ ký + n-param chuẩn → luôn lấy được Opus 160k / AAC 128k / MP4 / HLS HTTP 200!)
        ensureNewPipe()
        val info = StreamInfo.getInfo(ServiceList.YouTube, "https://www.youtube.com/watch?v=$videoId")

        if (activeMode == StreamSourceMode.HLS_ADAPTIVE && !info.hlsUrl.isNullOrBlank()) {
            return ResolvedStream(
                url = info.hlsUrl,
                userAgent = DEFAULT_USER_AGENT,
                mimeType = "application/x-mpegURL",
                isHls = true,
                bitrateKbps = 128,
                routeMode = StreamSourceMode.HLS_ADAPTIVE,
                pingMs = cachedPing,
            )
        }

        // Ưu tiên luồng chỉ âm thanh HTTP trực tiếp khớp codec mong muốn (Opus hoặc AAC) với bitrate cao nhất
        val preferOpus = activeMode == StreamSourceMode.OPUS_HQ
        val bestAudio = info.audioStreams
            .filter { it.isUrl && it.content.isNotBlank() && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
            .maxByOrNull { s ->
                val mime = s.format?.mimeType.orEmpty()
                val isOpus = mime.contains("webm", true) || mime.contains("opus", true)
                val isAac = mime.contains("mp4", true) || mime.contains("m4a", true)
                val bonus = when {
                    preferOpus && isOpus -> 50_000
                    !preferOpus && isAac -> 50_000
                    else -> 0
                }
                s.averageBitrate * 1000 + bonus
            }

        return when {
            bestAudio != null -> {
                val mime = bestAudio.format?.mimeType ?: "audio/mp4"
                val isOpus = mime.contains("webm", true) || mime.contains("opus", true)
                ResolvedStream(
                    url = bestAudio.content,
                    userAgent = DEFAULT_USER_AGENT,
                    mimeType = mime,
                    isHls = false,
                    bitrateKbps = bestAudio.averageBitrate.coerceAtLeast(96),
                    routeMode = if (isOpus) StreamSourceMode.OPUS_HQ else StreamSourceMode.AAC_STUDIO,
                    pingMs = cachedPing,
                )
            }
            // Dự phòng: luồng MP4 gộp (vd itag=18)
            info.videoStreams.any { it.isUrl && it.content.isNotBlank() && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP } -> {
                val bestMuxed = info.videoStreams
                    .filter { it.isUrl && it.content.isNotBlank() && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
                    .minByOrNull { it.height.takeIf { h -> h > 0 } ?: 720 }!!
                ResolvedStream(
                    url = bestMuxed.content,
                    userAgent = DEFAULT_USER_AGENT,
                    mimeType = bestMuxed.format?.mimeType ?: "video/mp4",
                    isHls = false,
                    bitrateKbps = 96,
                    routeMode = StreamSourceMode.ANDROID_DIRECT,
                    pingMs = cachedPing,
                )
            }
            // Dự phòng HLS (ExoPlayer phát bằng media3-exoplayer-hls)
            !info.hlsUrl.isNullOrBlank() -> ResolvedStream(
                url = info.hlsUrl,
                userAgent = DEFAULT_USER_AGENT,
                mimeType = "application/x-mpegURL",
                isHls = true,
                bitrateKbps = 128,
                routeMode = StreamSourceMode.HLS_ADAPTIVE,
                pingMs = cachedPing,
            )
            else -> throw IOException("Không tìm thấy luồng phát khả dụng cho bài này")
        }
    }

    /** Trích URL MP4 progressive có sẵn luồng âm thanh AAC (ưu tiên itag 18 nhẹ nhất) từ phản hồi InnerTube player. */
    internal fun parseProgressiveMp4Url(root: JSONObject): String? {
        val fmts = root.optJSONObject("streamingData")?.optJSONArray("formats") ?: return null
        var bestUrl: String? = null
        var bestScore = Int.MAX_VALUE
        for (i in 0 until fmts.length()) {
            val f = fmts.optJSONObject(i) ?: continue
            val u = f.optString("url")
            val mime = f.optString("mimeType")
            if (u.isBlank() || !mime.contains("mp4", true)) continue
            val itag = f.optInt("itag", 0)
            val height = f.optInt("height", 720).takeIf { it > 0 } ?: 720
            val score = if (itag == 18) 0 else height
            if (score < bestScore) {
                bestScore = score
                bestUrl = u
            }
        }
        return bestUrl
    }

    /** Lấy danh sách ứng viên luồng MP4/AAC tải trọn tệp ổn định (không bị HTTP 403 poToken) để ghép tiếng vào video xuất. */
    suspend fun resolveMp4AudioCandidates(videoId: String): List<ResolvedStream> = withContext(Dispatchers.IO) {
        val candidates = mutableListOf<ResolvedStream>()
        val now = System.currentTimeMillis()

        // 1. Tái sử dụng ngay luồng MP4/AAC đang cache (0ms, không phải gọi lại YouTube API)
        streamCache[videoId]?.let { cached ->
            if (now - cached.atMs < STREAM_TTL_MS && !cached.stream.isHls &&
                (cached.stream.mimeType.contains("mp4", true) || cached.stream.mimeType.contains("m4a", true))
            ) {
                candidates += cached.stream
            }
        }

        // 2. InnerTube ANDROID (itag 18 MP4 progressive: AAC 44.1kHz stereo, tải trọn tệp HTTP 200 ~0.3s)
        if (candidates.isEmpty()) {
            fetchAndroidProgressiveMp4(videoId)?.let {
                putStreamCache(videoId, it, now)
                candidates += it
            }
        }

        // 3. Dự phòng cuối: NewPipe Extractor (ưu tiên muxed MP4 nhỏ nhất rồi audio/mp4)
        if (candidates.isEmpty()) {
            runCatching {
                ensureNewPipe()
                val info = StreamInfo.getInfo(ServiceList.YouTube, "https://www.youtube.com/watch?v=$videoId")
                val muxed = info.videoStreams
                    .filter { it.isUrl && it.content.isNotBlank() && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
                    .filter { it.format?.mimeType.orEmpty().contains("mp4", true) }
                    .minByOrNull { it.height.takeIf { h -> h > 0 } ?: 720 }
                muxed?.let { candidates += ResolvedStream(url = it.content, userAgent = DEFAULT_USER_AGENT, mimeType = "video/mp4", isHls = false) }
                val mp4Audio = info.audioStreams
                    .filter { it.isUrl && it.content.isNotBlank() && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
                    .filter { s -> val m = s.format?.mimeType.orEmpty(); m.contains("mp4", true) || m.contains("m4a", true) }
                    .maxByOrNull { it.averageBitrate }
                mp4Audio?.let { candidates += ResolvedStream(url = it.content, userAgent = DEFAULT_USER_AGENT, mimeType = "audio/mp4", isHls = false) }
            }
        }

        candidates.distinctBy { it.url }
    }

    fun invalidateCachedStream(videoId: String) {
        streamCache.remove(videoId)
    }

    private fun postJson(url: String, body: JSONObject, headers: Map<String, String>, retryOn403: Boolean = true): JSONObject {
        val reqBuilder = Request.Builder()
            .url(url)
            .post(body.toString().toRequestBody(JSON_MEDIA))
        headers.forEach { (k, v) -> reqBuilder.header(k, v) }
        httpClient.newCall(reqBuilder.build()).execute().use { resp ->
            if (resp.code == 403 && retryOn403 && url.contains("/youtubei/v1/")) {
                val freshVd = ensureVisitorData(forceRefresh = true)
                if (!freshVd.isNullOrBlank()) {
                    val patchedBody = JSONObject(body.toString())
                    patchedBody.optJSONObject("context")?.optJSONObject("client")?.put("visitorData", freshVd)
                    val patchedHeaders = headers.toMutableMap().apply {
                        put("X-Goog-Visitor-Id", freshVd)
                        put("Cookie", "SOCS=CAI")
                    }
                    return postJson(url, patchedBody, patchedHeaders, retryOn403 = false)
                }
            }
            if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
            val text = resp.body?.string().orEmpty()
            return JSONObject(text)
        }
    }

    // ---------- Pure JSON parsers (được test trực tiếp ở InnerTubeParserTest) ----------

    internal fun parseHomeSections(root: JSONObject): List<HomeSection> {
        val sections = mutableListOf<HomeSection>()
        collectShelves(root, sections)
        return sections.filter { it.tracks.isNotEmpty() }.take(8)
    }

    private fun collectShelves(node: Any?, out: MutableList<HomeSection>) {
        when (node) {
            is JSONObject -> {
                val shelf = node.optJSONObject("musicCarouselShelfRenderer")
                    ?: node.optJSONObject("musicShelfRenderer")
                if (shelf != null) {
                    val title = extractShelfTitle(shelf)
                    val tracks = parseTracksFromNode(shelf.opt("contents"))
                    if (tracks.isNotEmpty()) {
                        out.add(HomeSection(title = title.ifBlank { "Gợi ý cho bạn" }, tracks = tracks))
                    }
                    return
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    collectShelves(node.opt(keys.next()), out)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    collectShelves(node.opt(i), out)
                }
            }
        }
    }

    private fun extractShelfTitle(shelf: JSONObject): String {
        val header = shelf.optJSONObject("header")
            ?.optJSONObject("musicCarouselShelfBasicHeaderRenderer")
            ?: shelf
        return joinRuns(header.optJSONObject("title"))
    }

    internal fun parseTracksFromNode(node: Any?): List<Track> {
        val out = LinkedHashMap<String, Track>()
        collectTracks(node, out)
        return out.values.toList()
    }

    private fun collectTracks(node: Any?, out: LinkedHashMap<String, Track>) {
        when (node) {
            is JSONObject -> {
                // Đọc thẻ "Kết quả hàng đầu" (Top Result) trên YouTube Music — trước đây bị bỏ qua nên mất đúng bài #1!
                node.optJSONObject("musicCardShelfRenderer")?.let { card ->
                    parseCardShelfItem(card)?.let { out.putIfAbsent(it.id, it) }
                    // Duyệt thêm contents bên trong card nếu có bài liên quan
                    card.optJSONArray("contents")?.let { collectTracks(it, out) }
                    return
                }
                node.optJSONObject("musicResponsiveListItemRenderer")?.let { item ->
                    parseResponsiveItem(item)?.let { out.putIfAbsent(it.id, it) }
                    return
                }
                node.optJSONObject("musicTwoRowItemRenderer")?.let { item ->
                    parseTwoRowItem(item)?.let { out.putIfAbsent(it.id, it) }
                    return
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    collectTracks(node.opt(keys.next()), out)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    collectTracks(node.opt(i), out)
                }
            }
        }
    }

    private fun parseCardShelfItem(card: JSONObject): Track? {
        val videoId = card.optJSONObject("onTap")
            ?.optJSONObject("watchEndpoint")
            ?.optString("videoId")
            ?.takeIf { it.length == 11 }
            ?: card.optJSONObject("title")
                ?.optJSONArray("runs")
                ?.optJSONObject(0)
                ?.optJSONObject("navigationEndpoint")
                ?.optJSONObject("watchEndpoint")
                ?.optString("videoId")
                ?.takeIf { it.length == 11 }
            ?: return null

        val title = joinRuns(card.optJSONObject("title")).trim()
        if (title.isBlank()) return null

        val parts = extractMetaParts(card.optJSONObject("subtitle")?.optJSONArray("runs"))
        val duration = parts.lastOrNull()?.let(::parseDurationText) ?: 0
        val artist = parts
            .filterNot {
                parseDurationText(it) != null ||
                    it.contains("lượt phát", true) ||
                    it.contains("lượt xem", true) ||
                    it.contains("plays", true) ||
                    it.contains("views", true) ||
                    it.equals("Bài hát", true) ||
                    it.equals("Song", true) ||
                    it.equals("Video", true)
            }
            .take(2)
            .joinToString(", ")
            .ifBlank { "YouTube Music" }

        val thumb = extractBestThumb(card.optJSONObject("thumbnail"))
        return Track(
            id = videoId,
            title = title,
            artist = artist,
            durationSec = duration,
            thumbUrl = thumb,
            source = TrackSource.YOUTUBE,
        )
    }

    /** Trích danh sách bài hát/video từ phản hồi tìm kiếm YouTube thường (www.youtube.com/youtubei/v1/search). */
    internal fun parseYouTubeVideoRenderers(node: Any?): List<Track> {
        val out = LinkedHashMap<String, Track>()
        collectYouTubeVideos(node, out)
        return out.values.toList()
    }

    private fun collectYouTubeVideos(node: Any?, out: LinkedHashMap<String, Track>) {
        when (node) {
            is JSONObject -> {
                node.optJSONObject("videoRenderer")?.let { vr ->
                    parseYouTubeVideoItem(vr)?.let { out.putIfAbsent(it.id, it) }
                    return
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    collectYouTubeVideos(node.opt(keys.next()), out)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    collectYouTubeVideos(node.opt(i), out)
                }
            }
        }
    }

    private fun parseYouTubeVideoItem(vr: JSONObject): Track? {
        val videoId = vr.optString("videoId").trim()
        if (videoId.length != 11) return null

        val titleObj = vr.optJSONObject("title")
        val title = joinRuns(titleObj).ifBlank { titleObj?.optString("simpleText").orEmpty() }.trim()
        if (title.isBlank()) return null

        // Bỏ qua livestream (không có lengthText) hoặc video quá dài (> 45 phút) để danh sách tìm kiếm gọn sạch
        val lengthObj = vr.optJSONObject("lengthText")
        val lenText = lengthObj?.optString("simpleText").orEmpty().ifBlank { joinRuns(lengthObj) }.trim()
        val duration = parseDurationText(lenText) ?: return null
        if (duration <= 0 || duration > 2700) return null

        val owner = joinRuns(vr.optJSONObject("ownerText"))
            .ifBlank { joinRuns(vr.optJSONObject("longBylineText")) }
            .ifBlank { joinRuns(vr.optJSONObject("shortBylineText")) }
            .trim()
            .ifBlank { "YouTube" }

        val thumb = extractBestThumb(vr.optJSONObject("thumbnail"))
            ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

        return Track(
            id = videoId,
            title = title,
            artist = owner,
            durationSec = duration,
            thumbUrl = thumb,
            source = TrackSource.YOUTUBE,
        )
    }

    private fun parseResponsiveItem(item: JSONObject): Track? {
        val directVid = item.optJSONObject("playlistItemData")?.optString("videoId")
            ?.takeIf { it.length == 11 }
        // Bỏ qua thẻ Nghệ sĩ / Album / Playlist (chỉ có browseEndpoint, không có videoId trực tiếp)
        if (directVid == null && item.optJSONObject("navigationEndpoint")?.has("browseEndpoint") == true) {
            return null
        }
        val videoId = directVid ?: findVideoId(item) ?: return null

        val cols = item.optJSONArray("flexColumns") ?: return null
        val title = cols.optJSONObject(0)
            ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            ?.optJSONObject("text")
            ?.let(::joinRuns)
            ?.trim()
            .orEmpty()
        if (title.isBlank()) return null

        val metaRuns = cols.optJSONObject(1)
            ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            ?.optJSONObject("text")
            ?.optJSONArray("runs")

        val parts = extractMetaParts(metaRuns)
        val duration = parts.lastOrNull()?.let(::parseDurationText) ?: 0
        val artist = parts
            .filterNot {
                parseDurationText(it) != null ||
                    it.contains("lượt phát", true) ||
                    it.contains("lượt xem", true) ||
                    it.contains("plays", true) ||
                    it.contains("views", true) ||
                    it.equals("Bài hát", true) ||
                    it.equals("Song", true) ||
                    it.equals("Video", true)
            }
            .take(2)
            .joinToString(", ")
            .ifBlank { "YouTube Music" }

        val thumb = extractBestThumb(item.optJSONObject("thumbnail"))
        return Track(
            id = videoId,
            title = title,
            artist = artist,
            durationSec = duration,
            thumbUrl = thumb,
            source = TrackSource.YOUTUBE,
        )
    }

    private fun parseTwoRowItem(item: JSONObject): Track? {
        val videoId = item.optJSONObject("navigationEndpoint")
            ?.optJSONObject("watchEndpoint")
            ?.optString("videoId")
            ?.takeIf { it.length == 11 }
            ?: return null
        val title = joinRuns(item.optJSONObject("title")).trim()
        if (title.isBlank()) return null

        val subtitleParts = extractMetaParts(item.optJSONObject("subtitle")?.optJSONArray("runs"))
        val artist = subtitleParts
            .filterNot { it.equals("Bài hát", true) || it.equals("Song", true) || it.equals("Video", true) }
            .take(2)
            .joinToString(", ")
            .ifBlank { "YouTube Music" }
        val thumb = extractBestThumb(item.optJSONObject("thumbnailRenderer"))
        return Track(
            id = videoId,
            title = title,
            artist = artist,
            durationSec = 0,
            thumbUrl = thumb,
            source = TrackSource.YOUTUBE,
        )
    }

    private fun findVideoId(node: Any?): String? {
        when (node) {
            is JSONObject -> {
                val vid = node.optString("videoId")
                if (vid.length == 11) return vid
                val keys = node.keys()
                while (keys.hasNext()) {
                    findVideoId(node.opt(keys.next()))?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findVideoId(node.opt(i))?.let { return it }
                }
            }
        }
        return null
    }

    private fun extractMetaParts(runs: JSONArray?): List<String> {
        if (runs == null) return emptyList()
        val out = mutableListOf<String>()
        for (i in 0 until runs.length()) {
            val t = runs.optJSONObject(i)?.optString("text")?.trim().orEmpty()
            if (t.isNotBlank() && t != "•" && t != "·" && t != "&" && t != "," &&
                !t.equals("và", ignoreCase = true) && !t.equals("and", ignoreCase = true)
            ) {
                out.add(t)
            }
        }
        return out
    }

    private fun extractBestThumb(node: JSONObject?): String? {
        if (node == null) return null
        val thumbs = node.optJSONObject("musicThumbnailRenderer")
            ?.optJSONObject("thumbnail")
            ?.optJSONArray("thumbnails")
            ?: node.optJSONArray("thumbnails")
            ?: return null
        if (thumbs.length() == 0) return null
        return thumbs.optJSONObject(thumbs.length() - 1)?.optString("url")?.takeIf { it.isNotBlank() }
    }

    private fun joinRuns(obj: JSONObject?): String {
        val runs = obj?.optJSONArray("runs") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until runs.length()) {
            sb.append(runs.optJSONObject(i)?.optString("text").orEmpty())
        }
        return sb.toString()
    }

    internal fun parseDurationText(raw: String): Int? {
        val parts = raw.trim().split(":")
        if (parts.size !in 2..3) return null
        val nums = parts.map { it.toIntOrNull() ?: return null }
        return if (nums.size == 2) nums[0] * 60 + nums[1] else nums[0] * 3600 + nums[1] * 60 + nums[2]
    }
}

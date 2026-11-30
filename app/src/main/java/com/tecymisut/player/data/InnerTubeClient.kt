package com.tecymisut.player.data

import com.tecymisut.player.model.HomeSection
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class ResolvedStream(
    val url: String,
    val userAgent: String,
    val mimeType: String,
    val isHls: Boolean = false,
)

/**
 * YouTube Music data client:
 * - Home & Search: gọi thẳng InnerTube WEB_REMIX bằng OkHttp (siêu nhanh, không cần JS engine).
 * - Lấy link phát nhạc: dùng NewPipeExtractor v0.27.1 (giải mã signature + tham số n, chống lỗi HTTP 403 giữa bài).
 */
object InnerTubeClient {
    const val DEFAULT_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; rv:128.0) Gecko/20100101 Firefox/128.0"

    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    private const val STREAM_TTL_MS = 2L * 60L * 60L * 1000L

    private data class CachedStream(val stream: ResolvedStream, val atMs: Long)

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val streamCache = ConcurrentHashMap<String, CachedStream>()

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

    private fun webRemixContext(): JSONObject {
        val locale = Locale.getDefault()
        val hl = locale.language.ifBlank { "vi" }
        val gl = locale.country.ifBlank { "VN" }
        return JSONObject().put(
            "client",
            JSONObject()
                .put("clientName", "WEB_REMIX")
                .put("clientVersion", "1.20250210.01.00")
                .put("hl", hl)
                .put("gl", gl)
        )
    }

    suspend fun loadHomeFeed(): List<HomeSection> = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("context", webRemixContext())
            .put("browseId", "FEmusic_home")
        val json = postJson(
            url = "https://music.youtube.com/youtubei/v1/browse?prettyPrint=false",
            body = body,
            headers = mapOf(
                "User-Agent" to DEFAULT_USER_AGENT,
                "Origin" to "https://music.youtube.com",
                "Referer" to "https://music.youtube.com/",
            )
        )
        parseHomeSections(json)
    }

    suspend fun searchSongs(query: String): List<Track> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        val body = JSONObject()
            .put("context", webRemixContext())
            .put("query", trimmed)
            // Lọc ưu tiên bài hát (Songs) trên YouTube Music
            .put("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV")
        val json = postJson(
            url = "https://music.youtube.com/youtubei/v1/search?prettyPrint=false",
            body = body,
            headers = mapOf(
                "User-Agent" to DEFAULT_USER_AGENT,
                "Origin" to "https://music.youtube.com",
                "Referer" to "https://music.youtube.com/",
            )
        )
        val songs = parseTracksFromNode(json)
        if (songs.isNotEmpty()) return@withContext songs

        // Dự phòng: nếu bộ lọc bài hát rỗng thì tìm tổng hợp không params
        val fallbackBody = JSONObject()
            .put("context", webRemixContext())
            .put("query", trimmed)
        val fallbackJson = postJson(
            url = "https://music.youtube.com/youtubei/v1/search?prettyPrint=false",
            body = fallbackBody,
            headers = mapOf(
                "User-Agent" to DEFAULT_USER_AGENT,
                "Origin" to "https://music.youtube.com",
            )
        )
        parseTracksFromNode(fallbackJson)
    }

    suspend fun resolveStream(videoId: String): ResolvedStream = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        streamCache[videoId]?.let { cached ->
            if (now - cached.atMs < STREAM_TTL_MS) return@withContext cached.stream
        }

        ensureNewPipe()
        val info = StreamInfo.getInfo(ServiceList.YouTube, "https://www.youtube.com/watch?v=$videoId")

        // 1. Ưu tiên luồng chỉ âm thanh HTTP trực tiếp (nhẹ nhất, bitrate cao nhất)
        val bestAudio = info.audioStreams
            .filter { it.isUrl && it.content.isNotBlank() && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
            .maxByOrNull { s ->
                val mime = s.format?.mimeType.orEmpty()
                val bonus = if (mime.contains("mp4", true) || mime.contains("m4a", true)) 25_000 else 0
                s.averageBitrate * 1000 + bonus
            }

        val resolved = when {
            bestAudio != null -> ResolvedStream(
                url = bestAudio.content,
                userAgent = DEFAULT_USER_AGENT,
                mimeType = bestAudio.format?.mimeType ?: "audio/mp4",
                isHls = false,
            )
            // 2. Dự phòng: luồng MP4 gộp (vd itag=18)
            info.videoStreams.any { it.isUrl && it.content.isNotBlank() && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP } -> {
                val bestMuxed = info.videoStreams
                    .filter { it.isUrl && it.content.isNotBlank() && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
                    .minByOrNull { it.height.takeIf { h -> h > 0 } ?: 720 }!!
                ResolvedStream(
                    url = bestMuxed.content,
                    userAgent = DEFAULT_USER_AGENT,
                    mimeType = bestMuxed.format?.mimeType ?: "video/mp4",
                    isHls = false,
                )
            }
            // 3. Dự phòng HLS (ExoPlayer phát bằng media3-exoplayer-hls)
            !info.hlsUrl.isNullOrBlank() -> ResolvedStream(
                url = info.hlsUrl,
                userAgent = DEFAULT_USER_AGENT,
                mimeType = "application/x-mpegURL",
                isHls = true,
            )
            else -> throw IOException("Không tìm thấy luồng phát khả dụng cho bài này")
        }

        streamCache[videoId] = CachedStream(resolved, now)
        resolved
    }

    fun invalidateCachedStream(videoId: String) {
        streamCache.remove(videoId)
    }

    private fun postJson(url: String, body: JSONObject, headers: Map<String, String>): JSONObject {
        val reqBuilder = Request.Builder()
            .url(url)
            .post(body.toString().toRequestBody(JSON_MEDIA))
        headers.forEach { (k, v) -> reqBuilder.header(k, v) }
        httpClient.newCall(reqBuilder.build()).execute().use { resp ->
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

    private fun parseResponsiveItem(item: JSONObject): Track? {
        val videoId = item.optJSONObject("playlistItemData")?.optString("videoId")
            ?.takeIf { it.length == 11 }
            ?: findVideoId(item)
            ?: return null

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
                    it.contains("plays", true) ||
                    it.equals("Bài hát", true) ||
                    it.equals("Song", true)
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
            if (t.isNotBlank() && t != "•" && t != "·" && t != "&" && t != ",") {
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

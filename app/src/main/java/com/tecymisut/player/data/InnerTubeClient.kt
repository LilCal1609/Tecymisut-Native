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
import java.io.IOException
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class ResolvedStream(
    val url: String,
    val userAgent: String,
    val mimeType: String,
    val clientName: String,
)

/**
 * Pure OkHttp + org.json YouTube Music InnerTube client:
 * - Không cần JS engine hay WebView.
 * - Dùng WEB_REMIX cho Home/Search và chuỗi fallback IOS/ANDROID_VR + kiểm tra HTTP Range cho link nhạc.
 */
object InnerTubeClient {
    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    private const val STREAM_TTL_MS = 2L * 60L * 60L * 1000L

    private data class CachedStream(val stream: ResolvedStream, val atMs: Long)

    private data class PlayerClientSpec(
        val id: String,
        val clientName: String,
        val clientVersion: String,
        val userAgent: String,
        val extra: Map<String, Any>,
    )

    // IOS 20.10.4 đứng đầu vì trả trực tiếp link audio HTTP 206 không cần giải mã chữ ký JS
    private val PLAYER_CLIENTS = listOf(
        PlayerClientSpec(
            id = "IOS_20",
            clientName = "IOS",
            clientVersion = "20.10.4",
            userAgent = "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)",
            extra = mapOf(
                "deviceMake" to "Apple",
                "deviceModel" to "iPhone16,2",
                "osName" to "iPhone",
                "osVersion" to "18.3.2.22D82",
            ),
        ),
        PlayerClientSpec(
            id = "IOS_19",
            clientName = "IOS",
            clientVersion = "19.45.4",
            userAgent = "com.google.ios.youtube/19.45.4 (iPhone16,2; U; CPU iOS 18_1_0 like Mac OS X;)",
            extra = mapOf(
                "deviceMake" to "Apple",
                "deviceModel" to "iPhone16,2",
                "osName" to "iPhone",
                "osVersion" to "18.1.0.22B83",
            ),
        ),
        PlayerClientSpec(
            id = "ANDROID_VR",
            clientName = "ANDROID_VR",
            clientVersion = "1.65.10",
            userAgent = "com.google.android.apps.youtube.vr.oculus/1.65.10 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
            extra = mapOf(
                "deviceMake" to "Oculus",
                "deviceModel" to "Quest 3",
                "osName" to "Android",
                "osVersion" to "12L",
                "androidSdkVersion" to 32,
            ),
        ),
        PlayerClientSpec(
            id = "ANDROID",
            clientName = "ANDROID",
            clientVersion = "20.10.38",
            userAgent = "com.google.android.youtube/20.10.38 (Linux; U; Android 14) gzip",
            extra = mapOf(
                "osName" to "Android",
                "osVersion" to "14",
                "androidSdkVersion" to 34,
            ),
        ),
    )

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val streamCache = ConcurrentHashMap<String, CachedStream>()

    @Volatile
    private var preferredClientId: String? = null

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
                "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/133.0.0.0 Safari/537.36",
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
                "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/133.0.0.0 Safari/537.36",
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
                "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/133.0.0.0 Safari/537.36",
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

        val ordered = preferredClientId?.let { pref ->
            PLAYER_CLIENTS.sortedByDescending { it.id == pref }
        } ?: PLAYER_CLIENTS

        var lastError: String = "Không lấy được luồng phát"
        for (spec in ordered) {
            try {
                val stream = fetchStreamWithClient(videoId, spec) ?: continue
                if (probeStream(stream.url, stream.userAgent)) {
                    preferredClientId = spec.id
                    streamCache[videoId] = CachedStream(stream, now)
                    return@withContext stream
                }
                lastError = "${spec.id}: bị từ chối phát (HTTP 403/404)"
            } catch (e: Exception) {
                lastError = "${spec.id}: ${e.message ?: "lỗi mạng"}"
            }
        }
        throw IOException(lastError)
    }

    private fun fetchStreamWithClient(videoId: String, spec: PlayerClientSpec): ResolvedStream? {
        val clientJson = JSONObject()
            .put("clientName", spec.clientName)
            .put("clientVersion", spec.clientVersion)
            .put("hl", Locale.getDefault().language.ifBlank { "vi" })
            .put("gl", Locale.getDefault().country.ifBlank { "VN" })
        spec.extra.forEach { (k, v) -> clientJson.put(k, v) }

        val body = JSONObject()
            .put("context", JSONObject().put("client", clientJson))
            .put("videoId", videoId)
            .put("contentCheckOk", true)
            .put("racyCheckOk", true)

        val json = postJson(
            url = "https://youtubei.googleapis.com/youtubei/v1/player?prettyPrint=false",
            body = body,
            headers = mapOf("User-Agent" to spec.userAgent)
        )
        val status = json.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        if (status != "OK") return null

        val streamingData = json.optJSONObject("streamingData") ?: return null
        val best = pickBestAudioFormat(streamingData.optJSONArray("adaptiveFormats"))
            ?: pickBestAudioFormat(streamingData.optJSONArray("formats"), allowMuxed = true)
            ?: return null

        return ResolvedStream(
            url = best.first,
            userAgent = spec.userAgent,
            mimeType = best.second,
            clientName = spec.id,
        )
    }

    private fun pickBestAudioFormat(arr: JSONArray?, allowMuxed: Boolean = false): Pair<String, String>? {
        if (arr == null) return null
        var bestUrl: String? = null
        var bestMime = ""
        var bestScore = -1

        for (i in 0 until arr.length()) {
            val f = arr.optJSONObject(i) ?: continue
            val url = f.optString("url")
            if (url.isBlank()) continue
            val mime = f.optString("mimeType")
            val isAudio = mime.startsWith("audio/")
            if (!isAudio && !allowMuxed) continue

            val bitrate = f.optInt("bitrate", 0)
            // Ưu tiên audio/mp4 (m4a) hoặc audio/webm (opus) bitrate cao
            val codecBonus = when {
                mime.contains("opus", ignoreCase = true) -> 30_000
                mime.contains("mp4a", ignoreCase = true) -> 20_000
                else -> 0
            }
            val score = (if (isAudio) 1_000_000 else 0) + bitrate + codecBonus
            if (score > bestScore) {
                bestScore = score
                bestUrl = url
                bestMime = mime
            }
        }
        return bestUrl?.let { it to bestMime }
    }

    private fun probeStream(url: String, userAgent: String): Boolean {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .header("Range", "bytes=0-1023")
            .get()
            .build()
        return httpClient.newCall(req).execute().use { resp ->
            resp.code == 200 || resp.code == 206
        }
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
            .filterNot { parseDurationText(it) != null || it.contains("lượt phát", true) || it.contains("plays", true) || it.equals("Bài hát", true) || it.equals("Song", true) }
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

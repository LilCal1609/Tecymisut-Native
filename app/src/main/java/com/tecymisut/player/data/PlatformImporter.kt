package com.tecymisut.player.data

import com.tecymisut.player.model.LinkedCollection
import com.tecymisut.player.model.MusicPlatform
import com.tecymisut.player.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject

/**
 * Liên kết nền tảng nhạc THẬT bằng link Playlist / Album / Profile từ YouTube Music, Spotify, SoundCloud, Tidal:
 * - Tự đọc tiêu đề & danh sách bài hát thật từ đường link công khai.
 * - Khớp sang nguồn phát âm thanh chất lượng cao để phát ngay trong mục Tuyển tập.
 */
object PlatformImporter {
    const val MAX_IMPORT_TRACKS = 200
    private val http = InnerTubeClient.httpClient

    fun platformHomeUrl(platform: MusicPlatform): String = when (platform) {
        MusicPlatform.YOUTUBE_MUSIC -> "https://music.youtube.com/"
        MusicPlatform.SPOTIFY -> "https://open.spotify.com/"
        MusicPlatform.SOUNDCLOUD -> "https://soundcloud.com/"
        MusicPlatform.TIDAL -> "https://listen.tidal.com/"
    }

    fun isValidPlatformUrl(platform: MusicPlatform, rawUrl: String): Boolean {
        val u = rawUrl.trim().lowercase()
        if (!u.startsWith("http://") && !u.startsWith("https://")) return false
        return when (platform) {
            MusicPlatform.YOUTUBE_MUSIC -> u.contains("youtube.com") || u.contains("youtu.be")
            MusicPlatform.SPOTIFY -> u.contains("spotify.com") || u.contains("spotify.link")
            MusicPlatform.SOUNDCLOUD -> u.contains("soundcloud.com") || u.contains("on.soundcloud.com")
            MusicPlatform.TIDAL -> u.contains("tidal.com")
        }
    }

    fun extractYouTubePlaylistId(url: String): String? =
        Regex("[?&]list=([a-zA-Z0-9_-]{10,})").find(url)?.groupValues?.getOrNull(1)

    fun extractSpotifyPath(url: String): String? =
        Regex("open\\.spotify\\.com/(?:intl-[a-z-]+/)?(playlist|album|track)/([a-zA-Z0-9]+)")
            .find(url)
            ?.let { "${it.groupValues[1]}/${it.groupValues[2]}" }

    suspend fun importFromUrl(
        platform: MusicPlatform,
        rawUrl: String,
        spotifyCookie: String? = null,
        onProgress: ((done: Int, total: Int) -> Unit)? = null,
    ): Result<LinkedCollection> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = rawUrl.trim()
                if (!isValidPlatformUrl(platform, url)) {
                    error("Đường link chưa đúng định dạng ${platform.label}")
                }
                when (platform) {
                    MusicPlatform.YOUTUBE_MUSIC -> importYouTube(url)
                    MusicPlatform.SPOTIFY -> importSpotify(url, spotifyCookie, onProgress)
                    MusicPlatform.SOUNDCLOUD -> importWebMeta(platform, url)
                    MusicPlatform.TIDAL -> importWebMeta(platform, url)
                }
            }
        }

    private suspend fun importYouTube(url: String): LinkedCollection {
        val listId = extractYouTubePlaylistId(url)
        if (!listId.isNullOrBlank()) {
            val (title, tracks) = InnerTubeClient.fetchPlaylistTracks(listId, maxTracks = MAX_IMPORT_TRACKS)
            if (tracks.isNotEmpty()) {
                return LinkedCollection(
                    platform = MusicPlatform.YOUTUBE_MUSIC.name,
                    title = title.ifBlank { "Playlist YouTube Music" },
                    sourceUrl = url,
                    tracks = tracks.take(MAX_IMPORT_TRACKS),
                )
            }
        }
        // Fallback: lấy tiêu đề trang (kênh / bài / mix) rồi tìm bài tương ứng
        val pageTitle = fetchOgTitle(url)?.replace(" - YouTube Music", "")?.replace(" - YouTube", "")?.trim()
            ?.takeIf { it.isNotBlank() } ?: "YouTube Music"
        val tracks = InnerTubeClient.searchSongs(pageTitle, extended = true).take(40)
        if (tracks.isEmpty()) error("Không tìm thấy bài hát công khai từ link YouTube Music này")
        return LinkedCollection(
            platform = MusicPlatform.YOUTUBE_MUSIC.name,
            title = pageTitle,
            sourceUrl = url,
            tracks = tracks,
        )
    }

    private suspend fun importSpotify(
        url: String,
        spotifyCookie: String?,
        onProgress: ((done: Int, total: Int) -> Unit)?,
    ): LinkedCollection {
        val embedPath = extractSpotifyPath(url)
        val pairs = mutableListOf<Pair<String, String>>()
        var title = ""

        // 1. Nếu đã đăng nhập Spotify (có sp_dc): thử lấy tối đa 200 bài trực tiếp từ Spotify Web API (hỗ trợ cả playlist riêng tư)
        if (embedPath != null && !spotifyCookie.isNullOrBlank() && spotifyCookie.contains("sp_dc=", ignoreCase = true)) {
            runCatching {
                val (apiTitle, apiPairs) = fetchSpotifyViaCookieApi(embedPath, spotifyCookie)
                if (apiTitle.isNotBlank()) title = apiTitle
                if (apiPairs.isNotEmpty()) pairs.addAll(apiPairs.take(MAX_IMPORT_TRACKS))
            }
        }

        // 2. Dự phòng (luôn hoạt động với link công khai): đọc toàn bộ trackList từ __NEXT_DATA__ của trang embed Spotify (tới 200 bài)
        if (pairs.isEmpty()) {
            val fetchUrl = if (embedPath != null) "https://open.spotify.com/embed/$embedPath" else url
            val html = fetchHtml(fetchUrl)
            if (title.isBlank()) {
                title = extractMeta(html, "og:title")
                    ?.replace("| Spotify", "")
                    ?.trim()
                    ?.takeIf { it.isNotBlank() } ?: "Spotify Collection"
            }
            val nextData = Regex("""<script id="__NEXT_DATA__"[^>]*>(.*?)</script>""", RegexOption.DOT_MATCHES_ALL)
                .find(html)?.groupValues?.getOrNull(1)
            if (!nextData.isNullOrBlank()) {
                runCatching {
                    val root = JSONObject(nextData)
                    val entity = root.optJSONObject("props")
                        ?.optJSONObject("pageProps")
                        ?.optJSONObject("state")
                        ?.optJSONObject("data")
                        ?.optJSONObject("entity")
                    val entityTitle = entity?.optString("name").orEmpty().trim()
                    if (entityTitle.isNotBlank() && (title.isBlank() || title == "Spotify Collection")) {
                        title = entityTitle
                    }
                    val trackList = entity?.optJSONArray("trackList")
                    if (trackList != null) {
                        for (i in 0 until minOf(trackList.length(), MAX_IMPORT_TRACKS)) {
                            val item = trackList.optJSONObject(i) ?: continue
                            val t = item.optString("title").trim()
                            val sub = item.optString("subtitle").trim()
                            if (t.isNotBlank()) pairs.add(t to sub)
                        }
                    } else {
                        val singleName = entity?.optString("name").orEmpty().trim()
                        val artists = entity?.optJSONArray("artists")
                        val art = (0 until (artists?.length() ?: 0))
                            .mapNotNull { artists?.optJSONObject(it)?.optString("name") }
                            .joinToString(", ")
                        if (singleName.isNotBlank()) pairs.add(singleName to art)
                    }
                }
            }
        }
        if (title.isBlank()) title = "Spotify Collection"

        // Khớp từng bài theo từng đợt 8 luồng để nhanh, không bị giới hạn tốc độ & báo tiến độ trực tiếp
        val resolved: List<Track> = if (pairs.isNotEmpty()) {
            val out = LinkedHashMap<String, Track>()
            var done = 0
            val total = pairs.size
            onProgress?.invoke(0, total)
            for (batch in pairs.chunked(8)) {
                val matched = coroutineScope {
                    batch.map { (song, artist) ->
                        async {
                            runCatching {
                                InnerTubeClient.searchSongs("$song $artist", extended = false).firstOrNull()
                            }.getOrNull()
                        }
                    }.awaitAll()
                }
                matched.forEach { t ->
                    if (t != null && out.size < MAX_IMPORT_TRACKS) out.putIfAbsent(t.id, t)
                }
                done += batch.size
                onProgress?.invoke(done.coerceAtMost(total), total)
            }
            out.values.toList()
        } else {
            InnerTubeClient.searchSongs(title, extended = true).take(40)
        }

        if (resolved.isEmpty()) error("Không đọc được bài hát từ link Spotify (hãy kiểm tra link công khai hoặc đăng nhập Spotify)")
        return LinkedCollection(
            platform = MusicPlatform.SPOTIFY.name,
            title = title,
            sourceUrl = url,
            tracks = resolved.take(MAX_IMPORT_TRACKS),
        )
    }

    private fun fetchSpotifyViaCookieApi(embedPath: String, cookie: String): Pair<String, List<Pair<String, String>>> {
        val parts = embedPath.split("/")
        if (parts.size != 2) return "" to emptyList()
        val kind = parts[0]
        val id = parts[1]
        if (kind != "playlist" && kind != "album") return "" to emptyList()

        val tokenReq = Request.Builder()
            .url("https://open.spotify.com/get_access_token?reason=transport&productType=web_player")
            .header("Cookie", cookie)
            .header("User-Agent", InnerTubeClient.DEFAULT_USER_AGENT)
            .build()
        val accessToken = http.newCall(tokenReq).execute().use { resp ->
            if (!resp.isSuccessful) return "" to emptyList()
            JSONObject(resp.body?.string().orEmpty()).optString("accessToken")
        }
        if (accessToken.isBlank()) return "" to emptyList()

        fun apiGet(apiUrl: String): JSONObject? {
            val req = Request.Builder()
                .url(apiUrl)
                .header("Authorization", "Bearer $accessToken")
                .header("User-Agent", InnerTubeClient.DEFAULT_USER_AGENT)
                .build()
            return http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) null else JSONObject(resp.body?.string().orEmpty())
            }
        }

        val out = mutableListOf<Pair<String, String>>()
        val meta = apiGet("https://api.spotify.com/v1/${kind}s/$id?fields=name")
        val colTitle = meta?.optString("name").orEmpty().trim()
        val pageSize = if (kind == "playlist") 100 else 50
        var offset = 0
        while (out.size < MAX_IMPORT_TRACKS) {
            val page = apiGet("https://api.spotify.com/v1/${kind}s/$id/tracks?limit=$pageSize&offset=$offset") ?: break
            val items = page.optJSONArray("items") ?: break
            if (items.length() == 0) break
            for (i in 0 until items.length()) {
                if (out.size >= MAX_IMPORT_TRACKS) break
                val row = items.optJSONObject(i) ?: continue
                val trObj = if (kind == "playlist") row.optJSONObject("track") else row
                val name = trObj?.optString("name").orEmpty().trim()
                if (name.isBlank()) continue
                val arts = trObj?.optJSONArray("artists")
                val artistStr = (0 until (arts?.length() ?: 0))
                    .mapNotNull { arts?.optJSONObject(it)?.optString("name") }
                    .joinToString(", ")
                out.add(name to artistStr)
            }
            if (items.length() < pageSize) break
            offset += pageSize
        }
        return colTitle to out
    }

    private suspend fun importWebMeta(platform: MusicPlatform, url: String): LinkedCollection {
        val html = fetchHtml(url)
        val rawTitle = extractMeta(html, "og:title")
            ?.replace("| SoundCloud", "")
            ?.replace("on TIDAL", "")
            ?.replace("by ", " ")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: url.substringAfterLast('/').replace('-', ' ').ifBlank { platform.label }
        val tracks = InnerTubeClient.searchSongs(rawTitle, extended = true).take(40)
        if (tracks.isEmpty()) error("Không tìm thấy bài hát công khai từ link ${platform.label} này")
        return LinkedCollection(
            platform = platform.name,
            title = rawTitle.take(64),
            sourceUrl = url,
            tracks = tracks,
        )
    }

    private fun fetchHtml(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", InnerTubeClient.DEFAULT_USER_AGENT)
            .header("Accept-Language", "vi-VN,vi;q=0.9,en;q=0.8")
            .build()
        return http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("Không truy cập được đường link (HTTP ${resp.code})")
            resp.body?.string().orEmpty()
        }
    }

    private fun fetchOgTitle(url: String): String? = runCatching {
        extractMeta(fetchHtml(url), "og:title")
    }.getOrNull()

    private fun extractMeta(html: String, property: String): String? {
        val p1 = Regex("""<meta[^>]+property=["']$property["'][^>]+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
            .find(html)?.groupValues?.getOrNull(1)
        if (!p1.isNullOrBlank()) return decodeHtmlEntities(p1)
        val p2 = Regex("""<meta[^>]+content=["']([^"']+)["'][^>]+property=["']$property["']""", RegexOption.IGNORE_CASE)
            .find(html)?.groupValues?.getOrNull(1)
        if (!p2.isNullOrBlank()) return decodeHtmlEntities(p2)
        val t = Regex("""<title[^>]*>([^<]+)</title>""", RegexOption.IGNORE_CASE)
            .find(html)?.groupValues?.getOrNull(1)
        return t?.let(::decodeHtmlEntities)
    }

    private fun decodeHtmlEntities(s: String): String = s
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
}

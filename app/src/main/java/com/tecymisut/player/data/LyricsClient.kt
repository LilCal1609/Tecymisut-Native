package com.tecymisut.player.data

import com.tecymisut.player.model.LyricLine
import com.tecymisut.player.model.LyricsData
import com.tecymisut.player.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

/**
 * Lấy lời bài hát đồng bộ (LRC) từ LRCLIB (miễn phí, không cần API key).
 * Chuẩn hoá tên bài/nghệ sĩ kiểu YouTube Việt Nam (bỏ | Official MV, ft., Prod., Lofi Ver...)
 * và chấm điểm ứng viên theo độ khớp tên + nghệ sĩ + thời lượng để lời chạy đúng nhịp nhất.
 */
object LyricsClient {
    private val cache = ConcurrentHashMap<String, LyricsData?>()
    private val LRC_TAG = Regex("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?]")
    private val BRACKET_NOISE = Regex(
        "\\s*[(\\[【][^)\\]】]*(official|m/v|mv|music video|lyric|audio|live|visualizer|feat\\.?|ft\\.?|prod\\.?|ver\\.?|version|remix|lofi|lo-fi|4k|hd|vietsub|karaoke|speed up|slowed|color coded|full|teaser|video|acoustic|cover)[^)\\]】]*[)\\]】]",
        RegexOption.IGNORE_CASE,
    )
    private val TRAILING_FEAT = Regex("\\s+(?:ft\\.?|feat\\.?|featuring|prod\\.?\\s*by|with)\\s+.*$", RegexOption.IGNORE_CASE)
    private val NON_ALNUM = Regex("[^a-z0-9\\s]+")
    private val MULTI_SPACE = Regex("\\s+")

    private val GENERIC_ARTISTS = setOf(
        "", "youtube music", "various artists", "unknown", "unknown artist",
        "music", "official", "lyrics", "lyric", "audio", "video", "nhac", "topic",
    )

    internal data class CleanQuery(
        val title: String,
        val artist: String,
        val allArtists: List<String> = emptyList(),
    )

    internal fun normalizeTitleAndArtist(rawTitle: String, rawArtist: String): CleanQuery {
        // Bỏ các hậu tố sau dấu '|' hoặc '||' hay gặp trên MV YouTube Việt
        var title = rawTitle.substringBefore("|").substringBefore("｜").trim()
        var artist = rawArtist
            .replace(" - Topic", "", ignoreCase = true)
            .replace("Official", "", ignoreCase = true)
            .replace("VEVO", "", ignoreCase = true)
            .trim()

        val extractedArtists = LinkedHashSet<String>()
        // Tách thêm các nghệ sĩ xuất hiện sau ft. / feat. trong tiêu đề (VD: "tlinh - nếu lúc đó (ft. 2pillz)")
        Regex("(?:ft\\.?|feat\\.?|featuring)\\s+([^)\\]】|]+)", RegexOption.IGNORE_CASE)
            .findAll(title)
            .forEach { m ->
                m.groupValues[1].split(",", "&", " x ", " X ", ";").forEach { part ->
                    val clean = part.trim()
                    if (clean.isNotEmpty()) extractedArtists.add(clean)
                }
            }

        // Nếu tiêu đề có dạng "Nghệ sĩ - Tên bài hát" thì tách ra cho sạch
        val dashParts = title.split(" - ", " – ", " — ").map { it.trim() }.filter { it.isNotEmpty() }
        if (dashParts.size >= 2) {
            val leftNorm = foldAscii(dashParts[0])
            val artNorm = foldAscii(artist)
            if (artNorm.isBlank() || artNorm == "youtube music" || leftNorm.contains(artNorm) || artNorm.contains(leftNorm)) {
                if (artNorm.isBlank() || artNorm == "youtube music") artist = dashParts[0]
                extractedArtists.add(dashParts[0])
                title = dashParts.drop(1).joinToString(" - ")
            } else {
                val rightNorm = foldAscii(dashParts.last())
                if (rightNorm.contains(artNorm) || artNorm.contains(rightNorm)) {
                    extractedArtists.add(dashParts.last())
                    title = dashParts.dropLast(1).joinToString(" - ")
                }
            }
        }

        title = BRACKET_NOISE.replace(title, " ")
        title = TRAILING_FEAT.replace(title, "")
        title = MULTI_SPACE.replace(title, " ").trim(' ', '-', '–', '—', '"', '\'')
        if (title.isBlank()) title = rawTitle.trim()

        val artistParts = artist
            .split(",", "&", ";", " x ", " X ", " ft.", " feat.", "·", "•", "|")
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals("YouTube Music", ignoreCase = true) }
        val primaryArtist = artistParts.firstOrNull().orEmpty()
        val allArtists = (artistParts + extractedArtists)
            .flatMap { it.split(",", "&", ";", " x ", " X ", "·", "•") }
            .map { it.trim() }
            .filter { foldAscii(it) !in GENERIC_ARTISTS }
            .distinctBy { foldAscii(it) }

        return CleanQuery(title = title, artist = primaryArtist, allArtists = allArtists)
    }

    internal fun foldAscii(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        val noMarks = buildString(decomposed.length) {
            for (ch in decomposed) {
                when (ch) {
                    'đ' -> append('d')
                    'Đ' -> append('d')
                    else -> if (Character.getType(ch) != Character.NON_SPACING_MARK.toInt()) append(ch.lowercaseChar())
                }
            }
        }
        return MULTI_SPACE.replace(NON_ALNUM.replace(noMarks, " "), " ").trim()
    }

    suspend fun fetchLyrics(track: Track): LyricsData? = withContext(Dispatchers.IO) {
        if (cache.containsKey(track.id)) return@withContext cache[track.id]

        val q = normalizeTitleAndArtist(track.title, track.artist)

        // 1. Khớp chính xác nhất qua /api/get (vẫn kiểm chứng lại tên bài + nghệ sĩ + thời lượng trả về)
        val exact = queryGet(q.title, q.artist, track.durationSec, q.allArtists)
        if (exact != null && exact.synced) {
            cache[track.id] = exact
            return@withContext exact
        }

        // 2. Tìm có cấu trúc (track_name + artist_name) và chấm điểm chặt theo tên + nghệ sĩ + thời lượng
        val structured = if (q.artist.isNotBlank()) {
            querySearchStructured(q.title, q.artist, track.durationSec, q.allArtists)
        } else null
        if (structured != null && structured.synced) {
            cache[track.id] = structured
            return@withContext structured
        }

        // 3. Tìm tự do: "<title> <artist>", rồi "<title>", rồi bản không dấu (MỌI kết quả vẫn bị lọc chặt theo nghệ sĩ & tên bài)
        val asciiTitle = foldAscii(q.title)
        val asciiArtist = foldAscii(q.artist)
        val freeQueries = buildList {
            if (q.artist.isNotBlank()) add("${q.title} ${q.artist}")
            add(q.title)
            if (asciiTitle.isNotBlank() && asciiTitle != q.title.lowercase()) {
                if (asciiArtist.isNotBlank()) add("$asciiTitle $asciiArtist")
                add(asciiTitle)
            }
        }.distinct()

        var bestPlain: LyricsData? = exact ?: structured
        for (queryStr in freeQueries) {
            val found = querySearchFree(queryStr, q.title, q.artist, track.durationSec, q.allArtists)
            if (found != null) {
                if (found.synced) {
                    cache[track.id] = found
                    return@withContext found
                }
                if (bestPlain == null) bestPlain = found
            }
        }

        if (bestPlain != null) {
            cache[track.id] = bestPlain
        }
        bestPlain
    }

    private fun queryGet(title: String, artist: String, durationSec: Int, extraArtists: List<String>): LyricsData? {
        return try {
            val url = "https://lrclib.net/api/get".toHttpUrl().newBuilder()
                .addQueryParameter("track_name", title)
                .apply {
                    if (artist.isNotBlank()) addQueryParameter("artist_name", artist)
                    if (durationSec > 0) addQueryParameter("duration", durationSec.toString())
                }
                .build()
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Tecymisut/1.2 (Android)")
                .get()
                .build()
            InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val item = JSONObject(resp.body?.string().orEmpty())
                pickBestCandidate(JSONArray().put(item), title, artist, durationSec, extraArtists)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun querySearchStructured(title: String, artist: String, durationSec: Int, extraArtists: List<String>): LyricsData? {
        return try {
            val url = "https://lrclib.net/api/search".toHttpUrl().newBuilder()
                .addQueryParameter("track_name", title)
                .addQueryParameter("artist_name", artist)
                .build()
            executeAndPickBest(url.toString(), title, artist, durationSec, extraArtists)
        } catch (_: Exception) {
            null
        }
    }

    private fun querySearchFree(
        q: String,
        targetTitle: String,
        targetArtist: String,
        durationSec: Int,
        extraArtists: List<String>,
    ): LyricsData? {
        if (q.isBlank()) return null
        return try {
            val url = "https://lrclib.net/api/search".toHttpUrl().newBuilder()
                .addQueryParameter("q", q)
                .build()
            executeAndPickBest(url.toString(), targetTitle, targetArtist, durationSec, extraArtists)
        } catch (_: Exception) {
            null
        }
    }

    private fun executeAndPickBest(
        url: String,
        targetTitle: String,
        targetArtist: String,
        durationSec: Int,
        extraArtists: List<String>,
    ): LyricsData? {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Tecymisut/1.2 (Android)")
            .get()
            .build()
        return InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val arr = JSONArray(resp.body?.string().orEmpty())
            pickBestCandidate(arr, targetTitle, targetArtist, durationSec, extraArtists)
        }
    }

    private fun artistMatchScore(wantArtists: List<String>, candArtists: List<String>): Int {
        if (wantArtists.isEmpty()) return 0
        if (candArtists.isEmpty()) return -1
        var best = -1
        for (wa in wantArtists) {
            val waCompact = wa.replace(" ", "")
            val waTokens = wa.split(' ').filter { it.length >= 2 }.toSet()
            for (ca in candArtists) {
                val caCompact = ca.replace(" ", "")
                if (ca == wa || (waCompact.length >= 3 && caCompact == waCompact)) {
                    return 55
                }
                if (waCompact.length >= 3 && caCompact.length >= 3 &&
                    (caCompact.contains(waCompact) || waCompact.contains(caCompact))
                ) {
                    val ratio = minOf(waCompact.length, caCompact.length).toFloat() / maxOf(waCompact.length, caCompact.length).toFloat()
                    if (ratio >= 0.55f) {
                        best = maxOf(best, 38)
                        continue
                    }
                }
                if (waTokens.isNotEmpty()) {
                    val caTokens = ca.split(' ').filter { it.length >= 2 }.toSet()
                    if (caTokens.isNotEmpty()) {
                        val overlap = waTokens.intersect(caTokens).size
                        if (overlap * 100 / maxOf(waTokens.size, caTokens.size) >= 60) {
                            best = maxOf(best, 35)
                        }
                    }
                }
            }
        }
        return best
    }

    internal fun pickBestCandidate(
        arr: JSONArray,
        targetTitle: String,
        targetArtist: String,
        durationSec: Int,
        extraArtists: List<String> = emptyList(),
    ): LyricsData? {
        val wantTitle = foldAscii(targetTitle)
        if (wantTitle.isBlank()) return null
        val wantTitleTokens = wantTitle.split(' ').filter { it.isNotBlank() }.toSet()
        val wantArtists = (listOf(targetArtist) + extraArtists)
            .flatMap { it.split(",", "&", ";", " x ", " X ", "·", "•") }
            .map { foldAscii(it) }
            .filter { it !in GENERIC_ARTISTS }
            .distinct()

        var bestSynced: LyricsData? = null
        var bestSyncedScore = Int.MIN_VALUE
        var bestPlain: LyricsData? = null
        var bestPlainScore = Int.MIN_VALUE

        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val parsed = parseLrclibItem(item) ?: continue

            val rawCandTitle = item.optString("trackName")
            val rawCandArtist = item.optString("artistName")
            val candClean = normalizeTitleAndArtist(rawCandTitle, rawCandArtist)
            val candTitle = foldAscii(candClean.title)
            if (candTitle.isBlank()) continue
            val candArtists = (listOf(rawCandArtist, candClean.artist) + candClean.allArtists)
                .flatMap { it.split(",", "&", ";", " x ", " X ", "·", "•") }
                .map { foldAscii(it) }
                .filter { it !in GENERIC_ARTISTS }
                .distinct()

            // 1. Kiểm chứng tên bài chặt (chống trùng chuỗi ngắn kiểu "em" lọt vào "em beihold numb little bug")
            val titleScore = when {
                candTitle == wantTitle -> 100
                (candTitle.contains(wantTitle) || wantTitle.contains(candTitle)) &&
                    minOf(candTitle.length, wantTitle.length).toFloat() / maxOf(candTitle.length, wantTitle.length).toFloat() >= 0.65f -> 78
                else -> {
                    val candTokens = candTitle.split(' ').filter { it.isNotBlank() }.toSet()
                    val overlap = wantTitleTokens.intersect(candTokens).size
                    val recall = if (wantTitleTokens.isEmpty()) 0f else overlap.toFloat() / wantTitleTokens.size.toFloat()
                    val precision = if (candTokens.isEmpty()) 0f else overlap.toFloat() / candTokens.size.toFloat()
                    if (overlap > 0 && recall >= 0.75f && precision >= 0.65f) {
                        ((recall + precision) * 35f).toInt()
                    } else {
                        continue // Tên bài không khớp đủ chặt -> loại bỏ ngay, thà không hiện còn hơn lộn sang bài khác!
                    }
                }
            }

            // 2. Kiểm chứng nghệ sĩ bắt buộc khi đã biết nghệ sĩ (chặn tuyệt đối lấy lời bài cùng tên của ca sĩ khác!)
            val artistScore = artistMatchScore(wantArtists, candArtists)
            if (wantArtists.isNotEmpty() && artistScore < 0) {
                continue
            }

            // 3. Kiểm chứng thời lượng (lệch quá 35 giây -> loại bỏ, tránh interlude 39s hoặc bản remix lệch hẳn)
            var score = titleScore + artistScore
            val dur = item.optDouble("duration", 0.0).toInt()
            if (durationSec > 0 && dur > 0) {
                val diff = abs(dur - durationSec)
                if (diff > 35) continue
                score += when {
                    diff <= 2 -> 55
                    diff <= 5 -> 40
                    diff <= 10 -> 22
                    diff <= 20 -> 5
                    else -> -15
                }
            }

            if (score < 60) continue

            if (parsed.synced) {
                if (score > bestSyncedScore) {
                    bestSyncedScore = score
                    bestSynced = parsed
                }
            } else if (score > bestPlainScore) {
                bestPlainScore = score
                bestPlain = parsed
            }
        }
        // Không để 1 bản synced điểm thấp hơn hẳn đè lên bản plain khớp chính xác hơn
        return when {
            bestSynced != null && (bestPlain == null || bestSyncedScore >= bestPlainScore - 15) -> bestSynced
            else -> bestPlain
        }
    }

    private fun parseLrclibItem(obj: JSONObject): LyricsData? {
        val syncedRaw = obj.optString("syncedLyrics")
        if (syncedRaw.isNotBlank() && syncedRaw != "null") {
            val lines = parseLrc(syncedRaw)
            if (lines.isNotEmpty()) return LyricsData(synced = true, lines = lines)
        }
        val plainRaw = obj.optString("plainLyrics")
        if (plainRaw.isNotBlank() && plainRaw != "null") {
            val lines = plainRaw.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { LyricLine(timeMs = -1L, text = it) }
            if (lines.isNotEmpty()) return LyricsData(synced = false, lines = lines)
        }
        return null
    }

    internal fun parseLrc(raw: String): List<LyricLine> {
        val out = mutableListOf<LyricLine>()
        raw.lines().forEach { line ->
            val matches = LRC_TAG.findAll(line).toList()
            if (matches.isEmpty()) return@forEach
            val text = LRC_TAG.replace(line, "").trim()
            if (text.isEmpty()) return@forEach
            matches.forEach { m ->
                val min = m.groupValues[1].toLongOrNull() ?: return@forEach
                val sec = m.groupValues[2].toLongOrNull() ?: return@forEach
                val fracRaw = m.groupValues[3]
                val ms = when (fracRaw.length) {
                    1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                    2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                    3 -> fracRaw.toLongOrNull() ?: 0L
                    else -> 0L
                }
                out.add(LyricLine(timeMs = (min * 60L + sec) * 1000L + ms, text = text))
            }
        }
        return out.sortedBy { it.timeMs }
    }

    internal fun activeLineIndex(lines: List<LyricLine>, positionMs: Long): Int {
        if (lines.isEmpty()) return -1
        // 120ms lookahead vừa đủ bù độ trễ khung hình mà không bị nhảy câu sớm ở nhạc nhanh/rap
        val target = positionMs + 120L
        var active = -1
        for (i in lines.indices) {
            val t = lines[i].timeMs
            if (t >= 0L && t <= target) active = i else if (t > target) break
        }
        return active
    }
}

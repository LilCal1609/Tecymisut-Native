package com.tecymisut.player.data

import com.tecymisut.player.model.LyricLine
import com.tecymisut.player.model.LyricsData
import com.tecymisut.player.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.Collections
import kotlin.math.abs

/**
 * Lấy lời bài hát đồng bộ (LRC) từ đa nguồn (LRCLIB + Apple TTML + NetEase + YouTube Music + New Wave).
 */
object LyricsClient {
    internal const val MAX_CACHE_ENTRIES = 120
    private val cache: MutableMap<String, LyricsData?> = Collections.synchronizedMap(
        object : LinkedHashMap<String, LyricsData?>(64, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, LyricsData?>?): Boolean =
                size > MAX_CACHE_ENTRIES
        }
    )

    internal fun putCache(key: String, data: LyricsData?) {
        cache[key] = data
    }

    internal fun cacheSize(): Int = cache.size
    private val LRC_TAG = Regex("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?]")
    private val LRC_OFFSET_TAG = Regex("\\[offset:\\s*([+-]?\\d+)\\s*]", RegexOption.IGNORE_CASE)
    private val BRACKET_NOISE = Regex(
        "\\s*[(\\[【][^)\\]】]*(official|m/v|mv|music video|lyric|audio|live|visualizer|feat\\.?|ft\\.?|cùng với|cung voi|kết hợp|ket hop|hợp tác|hop tac|prod\\.?|ver\\.?|version|remix|lofi|lo-fi|4k|hd|vietsub|karaoke|speed up|sped up|slowed|nightcore|color coded|full|teaser|video|acoustic|cover|beat|instrumental)[^)\\]】]*[)\\]】]",
        RegexOption.IGNORE_CASE,
    )
    private val TRAILING_FEAT = Regex("\\s+(?:ft\\.?|feat\\.?|featuring|cùng với|cung voi|kết hợp|ket hop|prod\\.?\\s*by|with)\\s+.*$", RegexOption.IGNORE_CASE)
    private val ARTIST_SPLIT_RE = Regex("(?:,|&|;|\\s+[xX]\\s+|\\s+ft\\.?\\s+|\\s+feat\\.?\\s+|\\s+featuring\\s+|\\s+cùng với\\s+|\\s+cung voi\\s+|\\s+và\\s+|\\s+and\\s+|·|•|\\|)", RegexOption.IGNORE_CASE)
    private val ARTIST_CREDIT_HINT_RE = Regex("(?:\\bft\\.?\\b|\\bfeat\\.?\\b|\\bfeaturing\\b|cùng với|cung voi|\\s+[xX]\\s+|@\\w|\\bprod\\.?\\b)", RegexOption.IGNORE_CASE)
    private val BROKEN_VI_ACCENT_RE = Regex("[\\u0300-\\u036f]'|\\b(?:la|va|co|ma|vi|thi|nha|cho|do|nho|se)'(?:\\s|$|[.,!?])", RegexOption.IGNORE_CASE)
    private val NON_ALNUM = Regex("[^a-z0-9\\s]+")
    private val MULTI_SPACE = Regex("\\s+")

    private val GENERIC_ARTISTS = setOf(
        "", "youtube music", "various artists", "unknown", "unknown artist",
        "music", "official", "lyrics", "lyric", "audio", "video", "nhac", "topic",
        "va", "and",
    )

    internal data class CleanQuery(
        val title: String,
        val artist: String,
        val allArtists: List<String> = emptyList(),
        val variant: String? = null,
    )

    /** Nhận diện biến thể nhịp/phối khí khác bản gốc (remix, slowed, speed up, lofi, live, acoustic, cover, karaoke...). */
    internal fun detectVariantTag(rawTitle: String): String? {
        val f = foldAscii(rawTitle)
        if (f.isBlank()) return null
        return when {
            Regex("\\b(speed up|sped up|nightcore)\\b").containsMatchIn(f) -> "speed_up"
            Regex("\\b(slowed|reverb)\\b").containsMatchIn(f) -> "slowed"
            Regex("\\b(remix|vinahouse|mashup|bootleg|club mix)\\b").containsMatchIn(f) -> "remix"
            Regex("\\b(lofi|lo fi)\\b").containsMatchIn(f) -> "lofi"
            Regex("\\b(karaoke|instrumental|beat)\\b").containsMatchIn(f) -> "karaoke"
            Regex("\\b(acoustic|unplugged|piano ver|guitar ver)\\b").containsMatchIn(f) -> "acoustic"
            Regex("\\b(live|concert|stage)\\b").containsMatchIn(f) -> "live"
            Regex("\\bcover\\b").containsMatchIn(f) -> "cover"
            else -> null
        }
    }

    private fun cleanArtistToken(raw: String): String {
        var s = raw.trim()
        if (s.startsWith("@")) {
            s = s.removePrefix("@")
                .replace(Regex("(?i)[_.-]?official$"), "")
                .replace("_", " ")
                .trim()
        }
        return s.replace(" - Topic", "", ignoreCase = true)
            .replace(Regex("(?i)\\bofficial\\b"), "")
            .replace("VEVO", "", ignoreCase = true)
            .replace(MULTI_SPACE, " ")
            .trim(' ', '-', '_', ',', '&')
    }

    internal fun normalizeTitleAndArtist(rawTitle: String, rawArtist: String): CleanQuery {
        val variant = detectVariantTag(rawTitle)
        // Bỏ các hậu tố sau dấu '|' hoặc '||' hay gặp trên MV YouTube Việt
        var title = rawTitle.substringBefore("|").substringBefore("｜").trim()
        var artist = rawArtist
            .replace(" - Topic", "", ignoreCase = true)
            .replace("Official", "", ignoreCase = true)
            .replace("VEVO", "", ignoreCase = true)
            .trim()

        val extractedArtists = LinkedHashSet<String>()
        // Tách thêm các nghệ sĩ xuất hiện sau ft. / feat. / cùng với trong tiêu đề (VD: "Có Hay Từ Bao Giờ? (cùng với KEI)")
        Regex("(?:ft\\.?|feat\\.?|featuring|cùng với|cung voi|kết hợp|ket hop)\\s+([^)\\]】|]+)", RegexOption.IGNORE_CASE)
            .findAll(title)
            .forEach { m ->
                m.groupValues[1].split(ARTIST_SPLIT_RE).forEach { part ->
                    val clean = cleanArtistToken(part)
                    if (clean.isNotEmpty()) extractedArtists.add(clean)
                }
            }

        // Nếu tiêu đề có dạng "Nghệ sĩ - Tên bài hát" hoặc "Tên bài hát - Nghệ sĩ ft. ..." thì tách ra cho sạch
        val dashParts = title.split(" - ", " – ", " — ").map { it.trim() }.filter { it.isNotEmpty() }
        if (dashParts.size >= 2) {
            val leftNorm = foldAscii(dashParts[0])
            val artNorm = foldAscii(artist)
            val rightNorm = foldAscii(dashParts.last())
            if (artNorm.isBlank() || artNorm == "youtube music" || leftNorm.contains(artNorm) || artNorm.contains(leftNorm)) {
                if (artNorm.isBlank() || artNorm == "youtube music") artist = dashParts[0]
                dashParts[0].split(ARTIST_SPLIT_RE).map(::cleanArtistToken).filter { it.isNotEmpty() }.forEach { extractedArtists.add(it) }
                title = dashParts.drop(1).joinToString(" - ")
            } else if (rightNorm.contains(artNorm) || artNorm.contains(rightNorm)) {
                dashParts.last().split(ARTIST_SPLIT_RE).map(::cleanArtistToken).filter { it.isNotEmpty() }.forEach { extractedArtists.add(it) }
                title = dashParts.dropLast(1).joinToString(" - ")
            } else if (ARTIST_CREDIT_HINT_RE.containsMatchIn(dashParts.last())) {
                // Kênh lyric/reup (vd: "Có Hay Từ Bao Giờ? - NIEE ft. HAST, KEI" trên kênh "Chang")
                val rightArts = dashParts.last().split(ARTIST_SPLIT_RE).map(::cleanArtistToken).filter { foldAscii(it) !in GENERIC_ARTISTS }
                if (rightArts.isNotEmpty()) {
                    rightArts.forEach { extractedArtists.add(it) }
                    artist = (rightArts + listOf(artist)).joinToString(", ")
                    title = dashParts.dropLast(1).joinToString(" - ")
                }
            }
        }

        title = BRACKET_NOISE.replace(title, " ")
        title = TRAILING_FEAT.replace(title, "")
        title = MULTI_SPACE.replace(title, " ").trim(' ', '-', '–', '—', '"', '\'')
        if (title.isBlank()) title = rawTitle.trim()

        val artistParts = artist
            .split(ARTIST_SPLIT_RE)
            .map(::cleanArtistToken)
            .filter { foldAscii(it) !in GENERIC_ARTISTS }
        val primaryArtist = artistParts.firstOrNull().orEmpty()
        val allArtists = (artistParts + extractedArtists)
            .flatMap { it.split(ARTIST_SPLIT_RE) }
            .map(::cleanArtistToken)
            .filter { foldAscii(it) !in GENERIC_ARTISTS }
            .distinctBy { foldAscii(it) }

        return CleanQuery(title = title, artist = primaryArtist, allArtists = allArtists, variant = variant)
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
        val cacheKey = "${track.id}:${track.durationSec}"
        if (cache.containsKey(cacheKey)) return@withContext cache[cacheKey]

        val q = normalizeTitleAndArtist(track.title, track.artist)
        val pooled = JSONArray()
        val seenIds = HashSet<String>()

        fun mergeArr(arr: JSONArray?) {
            if (arr == null) return
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val key = obj.optString("id").ifBlank {
                    "${obj.optString("trackName")}|${obj.optString("artistName")}|${obj.optDouble("duration", 0.0)}|${obj.optString("syncedLyrics").take(32)}"
                }
                if (seenIds.add(key)) pooled.put(obj)
            }
        }

        // 1. Khớp nhanh qua /api/get (có duration thật càng chuẩn xác)
        val exactObj = fetchGetItem(q.title, q.artist, track.durationSec)
        if (exactObj != null) mergeArr(JSONArray().put(exactObj))

        // 2. Tìm có cấu trúc (track_name + artist_name) để thu thập đủ các bản Studio/MV
        if (q.artist.isNotBlank()) mergeArr(fetchSearchStructuredItems(q.title, q.artist))

        // 3. Nếu chưa có bản synced khớp sát thời lượng & chất lượng cao (điểm >= 235) -> mở rộng tìm tự do
        val earlyPick = pickBestCandidateWithScore(pooled, q.title, q.artist, track.durationSec, q.allArtists, q.variant)
        val hasStrongSynced = earlyPick != null && earlyPick.first.synced && earlyPick.second >= 235
        if (!hasStrongSynced) {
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

            for (queryStr in freeQueries) {
                mergeArr(fetchSearchFreeItems(queryStr))
                val check = pickBestCandidateWithScore(pooled, q.title, q.artist, track.durationSec, q.allArtists, q.variant)
                if (check != null && check.first.synced && check.second >= 235) break
            }
        }

        // Chạy song song 3 nguồn lời đồng bộ chuẩn (LRCLIB Spotify/Tidal + Apple Music TTML + NetEase LRC) rồi chấm điểm chọn bản khớp nhất!
        val (appleCand, netEaseCands) = coroutineScope {
            val appleDef = async {
                if (q.variant != null) null
                else MultiSourceLyricsClient.fetchAppleTtmlCandidate(q.title, q.artist, track.durationSec)
            }
            val netEaseDef = async {
                MultiSourceLyricsClient.fetchNetEaseCandidates(q.title, q.artist, track.durationSec, q.allArtists, q.variant)
            }
            appleDef.await() to netEaseDef.await()
        }

        val lrcPair = pickBestCandidateWithScore(pooled, q.title, q.artist, track.durationSec, q.allArtists, q.variant)
        val syncedPool = mutableListOf<Pair<List<LyricLine>, Int>>()
        if (lrcPair != null && lrcPair.first.synced && isUsableSyncedLrc(lrcPair.first.lines, track.durationSec)) {
            syncedPool += (lrcPair.first.lines to lrcPair.second)
            lrcPair.first.alternates.drop(1).forEachIndexed { idx, alt ->
                if (isUsableSyncedLrc(alt, track.durationSec)) {
                    syncedPool += (alt to (lrcPair.second - 6 - idx * 3))
                }
            }
        }
        if (appleCand != null) {
            syncedPool += (appleCand.lines to appleCand.score)
        }
        for (ne in netEaseCands) {
            syncedPool += (ne.lines to ne.score)
        }

        val resolved: LyricsData? = if (syncedPool.isNotEmpty()) {
            val sorted = syncedPool.sortedByDescending { it.second }
            val distinctAlts = mutableListOf<List<LyricLine>>()
            val seenTiming = HashSet<String>()
            for ((candLines, _) in sorted) {
                val fBucket = (candLines.firstOrNull()?.timeMs ?: 0L) / 2000L
                val lBucket = (candLines.lastOrNull()?.timeMs ?: 0L) / 2000L
                val key = "$fBucket:$lBucket:${candLines.size / 4}"
                if (seenTiming.add(key)) {
                    distinctAlts += candLines
                    if (distinctAlts.size >= 6) break
                }
            }
            LyricsData(synced = true, lines = distinctAlts.first(), alternates = distinctAlts)
        } else {
            NewWaveLyricsEngine.lookupCurated(track)
                ?: MultiSourceLyricsClient.fetchYouTubeMusicLyrics(track)
                ?: NewWaveLyricsEngine.fetchFromYouTube(track)
                ?: lrcPair?.first?.let { fallback ->
                    val rawText = fallback.lines.joinToString("\n") { it.text }
                    NewWaveLyricsEngine.buildTimedLyricsFromRawText(rawText, track.durationSec) ?: fallback
                }
        }
        if (resolved != null) cache[cacheKey] = resolved
        resolved
    }

    /** Kiểm tra bản LRC đồng bộ có mốc thời gian thật sự chạy đều hay không (chặn LRC lỗi toàn [00:00] gây đứng im lời). */
    internal fun isUsableSyncedLrc(lines: List<LyricLine>, durationSec: Int): Boolean {
        if (lines.size < 3) return false
        val valid = lines.filter { it.timeMs >= 0L }
        if (valid.size < 3) return false
        val distinctBuckets = valid.map { it.timeMs / 500L }.distinct().size
        if (distinctBuckets < 3) return false
        val firstMs = valid.first().timeMs
        val lastMs = valid.last().timeMs
        val spanMs = lastMs - firstMs
        if (spanMs < 8_000L) return false
        if (durationSec >= 45) {
            val durMs = durationSec * 1000L
            if (firstMs > durMs - 5_000L) return false
            if (spanMs < (durMs * 0.14).toLong()) return false
        }
        return true
    }

    private fun fetchGetItem(title: String, artist: String, durationSec: Int): JSONObject? {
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
                JSONObject(resp.body?.string().orEmpty())
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchSearchStructuredItems(title: String, artist: String): JSONArray? {
        return try {
            val url = "https://lrclib.net/api/search".toHttpUrl().newBuilder()
                .addQueryParameter("track_name", title)
                .addQueryParameter("artist_name", artist)
                .build()
            executeSearchArray(url.toString())
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchSearchFreeItems(q: String): JSONArray? {
        if (q.isBlank()) return null
        return try {
            val url = "https://lrclib.net/api/search".toHttpUrl().newBuilder()
                .addQueryParameter("q", q)
                .build()
            executeSearchArray(url.toString())
        } catch (_: Exception) {
            null
        }
    }

    private fun executeSearchArray(url: String): JSONArray? {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Tecymisut/1.2 (Android)")
            .get()
            .build()
        return InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) null else JSONArray(resp.body?.string().orEmpty())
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

    /** Phát hiện LRC bị dồn nhịp phi lý (<650ms cho câu dài) hoặc lỗi dấu tiếng Việt (vd: A'nh, bâ'u). */
    internal fun lrcQualityPenalty(lines: List<LyricLine>): Int {
        if (lines.size < 4) return 0
        var burstCount = 0
        var garbledCount = 0
        for (i in lines.indices) {
            val cur = lines[i]
            if (BROKEN_VI_ACCENT_RE.containsMatchIn(cur.text)) garbledCount++
            if (i > 0) {
                val prev = lines[i - 1]
                val dt = cur.timeMs - prev.timeMs
                if (prev.text.length >= 18 && dt in 1L..650L) burstCount++
            }
        }
        var penalty = (burstCount * 8).coerceAtMost(48)
        if (garbledCount >= 3 && garbledCount * 100 / lines.size >= 15) {
            penalty += 45
        }
        return penalty
    }

    internal fun pickBestCandidate(
        arr: JSONArray,
        targetTitle: String,
        targetArtist: String,
        durationSec: Int,
        extraArtists: List<String> = emptyList(),
        targetVariant: String? = null,
    ): LyricsData? = pickBestCandidateWithScore(arr, targetTitle, targetArtist, durationSec, extraArtists, targetVariant)?.first

    private fun pickBestCandidateWithScore(
        arr: JSONArray,
        targetTitle: String,
        targetArtist: String,
        durationSec: Int,
        extraArtists: List<String> = emptyList(),
        targetVariant: String? = null,
    ): Pair<LyricsData, Int>? {
        val wantTitle = foldAscii(targetTitle)
        if (wantTitle.isBlank()) return null
        val wantVariant = targetVariant ?: detectVariantTag(targetTitle)
        val wantTitleTokens = wantTitle.split(' ').filter { it.isNotBlank() }.toSet()
        val wantArtists = (listOf(targetArtist) + extraArtists)
            .flatMap { it.split(ARTIST_SPLIT_RE) }
            .map { foldAscii(cleanArtistToken(it)) }
            .filter { it !in GENERIC_ARTISTS }
            .distinct()

        val syncedScored = mutableListOf<Pair<LyricsData, Int>>()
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
                .flatMap { it.split(ARTIST_SPLIT_RE) }
                .map { foldAscii(cleanArtistToken(it)) }
                .filter { it !in GENERIC_ARTISTS }
                .distinct()

            // 1. Kiểm chứng tên bài chặt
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
                        continue
                    }
                }
            }

            // 2. Kiểm chứng nghệ sĩ bắt buộc khi đã biết nghệ sĩ
            val artistScore = artistMatchScore(wantArtists, candArtists)
            if (wantArtists.isNotEmpty() && artistScore < 0) {
                continue
            }

            // 3. Kiểm chứng biến thể (Remix/Slowed/Speed Up/Lofi...) & thời lượng thực tế
            var score = titleScore + artistScore
            val variantMismatch = wantVariant != candClean.variant
            if (!variantMismatch && wantVariant != null) {
                score += 25
            } else if (variantMismatch) {
                score -= if (parsed.synced) 90 else 10
            }

            val dur = item.optDouble("duration", 0.0).toInt()
            if (durationSec > 0 && dur > 0) {
                val diff = abs(dur - durationSec)
                val maxAllowedDiff = if (parsed.synced && variantMismatch) 8 else 35
                if (diff > maxAllowedDiff) continue
                score += when {
                    diff <= 2 -> 70
                    diff <= 5 -> 50
                    diff <= 10 -> 20
                    diff <= 18 -> -10
                    else -> -45
                }
            } else if (durationSec > 0 && dur <= 0) {
                score -= 10
            }

            if (parsed.synced) {
                if (parsed.lines.size < 4) score -= 50
                val refDur = if (durationSec > 0) durationSec else dur
                if (refDur >= 30 && parsed.lines.isNotEmpty()) {
                    val lastSec = (parsed.lines.last().timeMs / 1000L).toInt()
                    val firstSec = (parsed.lines.first().timeMs / 1000L).toInt()
                    val outroGap = refDur - lastSec
                    score += when {
                        // Dấu thời gian vượt quá độ dài bài hát -> file LRC lỗi/sai phiên bản
                        lastSec > refDur + 8 -> -75
                        // Khớp tự nhiên tới gần cuối bài -> ưu tiên cao nhất
                        outroGap in 0..20 -> 34
                        outroGap in 21..35 -> 16
                        // Outro nhạc dạo cuối bài kéo dài bình thường (ballad / acoustic)
                        outroGap in 36..48 -> 0
                        // Kết thúc sớm quá nhiều (>48s) -> nghi ngờ đứt điệp khúc cuối hoặc sai bản
                        outroGap in 49..65 -> -30
                        else -> -55
                    }
                    // Nếu thời lượng bài hát > 60s mà toàn bộ lời co cụm trong dưới 25% thời lượng -> phạt mạnh
                    if (refDur >= 60 && (lastSec - firstSec) < (refDur * 0.25f).toInt()) {
                        score -= 40
                    }
                }
                score -= lrcQualityPenalty(parsed.lines)
            }

            if (score < 60) continue

            if (parsed.synced) {
                syncedScored.add(parsed to score)
            } else if (score > bestPlainScore) {
                bestPlainScore = score
                bestPlain = parsed
            }
        }

        val sortedSynced = syncedScored.sortedByDescending { it.second }
        val bestSyncedPair = sortedSynced.firstOrNull()
        if (bestSyncedPair != null && (bestPlain == null || bestSyncedPair.second >= bestPlainScore - 15)) {
            // Giữ tối đa 4 bản lời đồng bộ khác nhau về mốc thời gian (chênh > 2s) để người dùng bấm "Đổi bản lời" nếu cần
            val distinctAlts = mutableListOf<List<LyricLine>>()
            val seenTiming = HashSet<String>()
            for ((cand, _) in sortedSynced) {
                val fBucket = (cand.lines.firstOrNull()?.timeMs ?: 0L) / 2000L
                val lBucket = (cand.lines.lastOrNull()?.timeMs ?: 0L) / 2000L
                val key = "$fBucket:$lBucket"
                if (seenTiming.add(key)) {
                    distinctAlts.add(cand.lines)
                    if (distinctAlts.size >= 4) break
                }
            }
            val enriched = bestSyncedPair.first.copy(alternates = distinctAlts)
            return enriched to bestSyncedPair.second
        }
        return bestPlain?.let { it to bestPlainScore }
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
        // Đọc thẻ chuẩn [offset:+N] / [offset:-N] trong file LRC (dương = lời hiện sớm hơn N ms)
        val offsetMs = LRC_OFFSET_TAG.find(raw)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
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
                val rawTimeMs = (min * 60L + sec) * 1000L + ms
                out.add(LyricLine(timeMs = (rawTimeMs - offsetMs).coerceAtLeast(0L), text = text))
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

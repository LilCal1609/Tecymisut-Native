package com.tecymisut.player.data

import com.tecymisut.player.model.LyricLine
import com.tecymisut.player.model.LyricsData
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/**
 * Kho lời New Wave tuyển chọn (lấy từ bình luận & mô tả YouTube gốc) + bộ tự động trích xuất
 * và canh nhịp lời từ bình luận/mô tả YouTube khi LRCLIB chưa có bản synced.
 */
object NewWaveLyricsEngine {
    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    private val LYRIC_HEADER_RE = Regex(
        "^\\s*(?:[▶►•*\\-—~]+\\s*)?(?:lyrics?|lời(?:\\s+bài\\s+hát)?)\\s*[:：\\-]?\\s*$",
        RegexOption.IGNORE_CASE,
    )
    private val INLINE_TIMESTAMP_RE = Regex("^\\s*(?:\\[)?(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?(?:])?\\s*[-–|:]?\\s*(.+)$")
    private val SECTION_TAG_RE = Regex(
        "^\\s*[\\[(\\{]?\\s*(?:intro|outro|verse|chorus|pre-?chorus|hook|bridge|ver|điệp khúc|melody|rap|x\\d+)[^\\])\\}]*[\\])\\}]?\\s*:?\\s*$",
        RegexOption.IGNORE_CASE,
    )
    private val CREDIT_NOISE_RE = Regex(
        "(?i)(?:https?://|www\\.|@\\w+|©|\\(c\\)|copyright|do not reup|theo dõi|contact|booking|facebook|instagram|tiktok|spotify|soundcloud|stream\\s*:|prod\\.?\\s*by|produce\\s*by|producer\\s*:|mix(?:ing)?\\s*(?:&|and)?\\s*master|mastering\\s*by|director\\s*:|camera|editor|colorist|artwork|compose\\s*by|video\\s*by|writer\\s*:|vocal\\s*artist|===)"
    )
    private val MULTI_HASHTAG_RE = Regex("(?:^|\\s)#\\S+\\s+#\\S+")

    private data class CuratedSong(
        val videoIds: Set<String>,
        val titleKeys: List<String>,
        val artistKeys: List<String>,
        val defaultDurSec: Int,
        val introSec: Int,
        val outroSec: Int,
        val rawLyrics: String,
    )

    private val curatedSongs: List<CuratedSong> by lazy {
        runCatching {
            val stream = NewWaveLyricsEngine::class.java.classLoader?.getResourceAsStream("curated_newwave_lyrics.json")
                ?: return@runCatching emptyList()
            val rawJson = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val arr = JSONArray(rawJson)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val ids = buildSet { o.optJSONArray("ids")?.let { a -> for (j in 0 until a.length()) add(a.optString(j)) } }
                    val titles = buildList { o.optJSONArray("titles")?.let { a -> for (j in 0 until a.length()) add(a.optString(j)) } }
                    val artists = buildList { o.optJSONArray("artists")?.let { a -> for (j in 0 until a.length()) add(a.optString(j)) } }
                    val raw = o.optString("raw")
                    if (raw.isNotBlank()) {
                        add(CuratedSong(ids, titles, artists, o.optInt("dur", 180), o.optInt("intro", 12), o.optInt("outro", 10), raw))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun lookupCurated(track: Track): LyricsData? {
        val idHit = curatedSongs.firstOrNull { track.id in it.videoIds }
        val match = idHit ?: run {
            val foldedTitle = LyricsClient.foldAscii(track.title)
            val foldedArtist = LyricsClient.foldAscii(track.artist)
            curatedSongs.firstOrNull { song ->
                val titleOk = song.titleKeys.any { k -> foldedTitle == k || foldedTitle.contains(k) }
                val artistOk = song.artistKeys.any { a -> foldedArtist.contains(a) || foldedTitle.contains(a) }
                titleOk && artistOk
            }
        } ?: return null

        val durSec = if (track.durationSec >= 45) track.durationSec else match.defaultDurSec
        return buildTimedLyricsFromRawText(
            rawText = match.rawLyrics,
            durationSec = durSec,
            introHintSec = match.introSec,
            outroHintSec = match.outroSec,
        )
    }

    /** Chuẩn hoá ký tự giả chữ cái hay gặp trong bình luận YouTube (vd: Ɲ, Ϲ, Ɓ, Ɗ, у). */
    internal fun normalizeLookalikes(text: String): String = text
        .replace('Ɲ', 'N').replace('ɲ', 'n')
        .replace('Ϲ', 'C').replace('ϲ', 'c')
        .replace('Ɓ', 'B').replace('ɓ', 'b')
        .replace('Ɗ', 'D').replace('ɗ', 'd')
        .replace('у', 'y').replace('У', 'Y')
        .replace('а', 'a').replace('е', 'e').replace('о', 'o')
        .replace('\u00A0', ' ')

    internal fun extractLyricsFromDescription(desc: String): String? {
        if (desc.isBlank()) return null
        val rawLines = normalizeLookalikes(desc).replace("\r\n", "\n").split("\n")
        val startIdx = rawLines.indexOfFirst { LYRIC_HEADER_RE.matches(it) }
        if (startIdx < 0) return null

        val collected = mutableListOf<String>()
        var nonEmptyCount = 0
        for (i in (startIdx + 1) until rawLines.size) {
            val line = rawLines[i].trim()
            if (line.isEmpty()) {
                if (collected.isNotEmpty() && collected.last().isNotEmpty()) collected += ""
                continue
            }
            if (nonEmptyCount >= 5 && (CREDIT_NOISE_RE.containsMatchIn(line) || MULTI_HASHTAG_RE.containsMatchIn(line))) {
                break
            }
            if (CREDIT_NOISE_RE.containsMatchIn(line) || MULTI_HASHTAG_RE.containsMatchIn(line)) continue
            collected += line
            nonEmptyCount++
        }
        return if (nonEmptyCount >= 6) collected.joinToString("\n").trim() else null
    }

    internal fun extractLyricsFromComments(comments: List<Pair<Boolean, String>>): String? {
        var bestText: String? = null
        var bestScore = 0
        for ((isCreatorOrPinned, rawComment) in comments) {
            if (rawComment.length < 120 || rawComment.length > 9_000) continue
            if (rawComment.contains("http://", ignoreCase = true) || rawComment.contains("https://", ignoreCase = true)) continue
            val lines = normalizeLookalikes(rawComment).replace("\r\n", "\n").split("\n").map { it.trim() }
            val hasExplicitHeader = lines.take(2).any { LYRIC_HEADER_RE.matches(it) }
            val cleaned = mutableListOf<String>()
            var nonEmpty = 0
            var blankCount = 0
            var totalChars = 0
            for ((idx, ln) in lines.withIndex()) {
                if (idx <= 1 && LYRIC_HEADER_RE.matches(ln)) continue
                if (ln.isEmpty()) {
                    if (cleaned.isNotEmpty() && cleaned.last().isNotEmpty()) {
                        cleaned += ""
                        blankCount++
                    }
                    continue
                }
                if (CREDIT_NOISE_RE.containsMatchIn(ln) || MULTI_HASHTAG_RE.containsMatchIn(ln)) continue
                cleaned += ln
                nonEmpty++
                totalChars += ln.length
            }
            if (nonEmpty < 6) continue
            val avgLen = totalChars.toFloat() / nonEmpty
            if (avgLen > 92f || avgLen < 6f) continue

            var score = nonEmpty.coerceAtMost(64) * 3
            if (hasExplicitHeader) score += 28
            if (isCreatorOrPinned) score += 12
            if (avgLen in 14f..58f) score += 16
            if (blankCount in 1..16) score += 10
            if (score > bestScore) {
                bestScore = score
                bestText = cleaned.joinToString("\n").trim()
            }
        }
        return if (bestScore >= 32) bestText else null
    }

    internal fun buildTimedLyricsFromRawText(
        rawText: String,
        durationSec: Int,
        introHintSec: Int = -1,
        outroHintSec: Int = -1,
    ): LyricsData? {
        val rawLines = normalizeLookalikes(rawText).replace("\r\n", "\n").split("\n")

        // 1. Nếu bình luận/mô tả đã có sẵn mốc thời gian (0:15, [00:45]...) -> dùng trực tiếp!
        val stamped = mutableListOf<LyricLine>()
        for (ln in rawLines) {
            val m = INLINE_TIMESTAMP_RE.find(ln.trim()) ?: continue
            val min = m.groupValues[1].toLongOrNull() ?: continue
            val sec = m.groupValues[2].toLongOrNull() ?: continue
            val frac = m.groupValues[3]
            val ms = when (frac.length) {
                1 -> (frac.toLongOrNull() ?: 0L) * 100L
                2 -> (frac.toLongOrNull() ?: 0L) * 10L
                3 -> frac.toLongOrNull() ?: 0L
                else -> 0L
            }
            val body = m.groupValues[4].trim()
            if (body.isNotEmpty() && !SECTION_TAG_RE.matches(body)) {
                stamped += LyricLine(timeMs = (min * 60L + sec) * 1000L + ms, text = body)
            }
        }
        if (stamped.size >= 4) {
            return LyricsData(synced = true, lines = stamped.sortedBy { it.timeMs })
        }

        // 2. Không có mốc sẵn -> canh nhịp thông minh theo độ dài câu + khoảng nghỉ giữa các đoạn (stanza)
        data class Entry(val text: String, var breakAfter: Boolean = false)
        val entries = mutableListOf<Entry>()
        for (raw in rawLines) {
            val t = raw.trim()
            if (t.isEmpty() || SECTION_TAG_RE.matches(t)) {
                if (entries.isNotEmpty()) entries.last().breakAfter = true
                continue
            }
            if (LYRIC_HEADER_RE.matches(t)) continue
            entries += Entry(t)
        }
        if (entries.size < 4) return null

        val estDurSec = if (durationSec >= 45) durationSec else (entries.size * 3.4).toInt().coerceAtLeast(60)
        val totalMs = estDurSec * 1000L
        val introMs = if (introHintSec >= 0) {
            (introHintSec * 1000L).coerceIn(3_000L, (totalMs * 0.24).toLong())
        } else {
            (totalMs * 0.095).toLong().coerceIn(8_000L, 22_000L).coerceAtMost((totalMs * 0.20).toLong())
        }
        val outroMs = if (outroHintSec >= 0) {
            (outroHintSec * 1000L).coerceIn(3_000L, (totalMs * 0.20).toLong())
        } else {
            (totalMs * 0.085).toLong().coerceIn(6_000L, 18_000L).coerceAtMost((totalMs * 0.18).toLong())
        }
        val vocalSpanMs = (totalMs - introMs - outroMs).coerceAtLeast(entries.size * 1_400L)

        val weights = entries.map { e ->
            val words = e.text.split(Regex("\\s+")).size.coerceIn(1, 20)
            0.60 + words * 0.26 + if (e.breakAfter) 1.35 else 0.0
        }
        val totalWeight = weights.sum().coerceAtLeast(1.0)
        var cursorMs = introMs.toDouble()
        val out = ArrayList<LyricLine>(entries.size)
        entries.forEachIndexed { idx, entry ->
            out += LyricLine(timeMs = cursorMs.toLong(), text = entry.text)
            cursorMs += vocalSpanMs * (weights[idx] / totalWeight)
        }
        return LyricsData(synced = true, lines = out)
    }

    /** Tự gọi YouTube InnerTube `/next` lấy mô tả + top 20 bình luận để tìm lời cho bài chưa có trên LRCLIB. */
    fun fetchFromYouTube(track: Track): LyricsData? {
        if (track.source != TrackSource.YOUTUBE || track.id.length != 11) return null
        return try {
            val j1 = postYtNext(JSONObject().put("videoId", track.id)) ?: return null
            val desc = findDescription(j1)
            val fromDesc = desc?.let { extractLyricsFromDescription(it) }
            if (fromDesc != null) {
                buildTimedLyricsFromRawText(fromDesc, track.durationSec)?.let { return it }
            }

            val commentTok = findCommentSectionToken(j1) ?: return null
            val j2 = postYtNext(JSONObject().put("continuation", commentTok)) ?: return null
            val comments = mutableListOf<Pair<Boolean, String>>()
            collectComments(j2, comments)
            val fromComments = extractLyricsFromComments(comments) ?: return null
            buildTimedLyricsFromRawText(fromComments, track.durationSec)
        } catch (_: Exception) {
            null
        }
    }

    private fun postYtNext(extra: JSONObject): JSONObject? {
        val payload = JSONObject()
            .put(
                "context",
                JSONObject().put(
                    "client",
                    JSONObject()
                        .put("clientName", "WEB")
                        .put("clientVersion", "2.20250101.00.00")
                        .put("hl", "vi")
                        .put("gl", "VN"),
                ),
            )
        val keys = extra.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            payload.put(k, extra.get(k))
        }
        val req = Request.Builder()
            .url("https://www.youtube.com/youtubei/v1/next?prettyPrint=false")
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .build()
        return InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            JSONObject(resp.body?.string().orEmpty())
        }
    }

    private fun findDescription(node: Any?): String? {
        when (node) {
            is JSONObject -> {
                node.optJSONObject("attributedDescription")?.optString("content")?.takeIf { it.isNotBlank() }?.let { return it }
                node.optJSONObject("description")?.optJSONArray("runs")?.let { runs ->
                    val s = joinRuns(runs)
                    if (s.isNotBlank()) return s
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    findDescription(node.opt(keys.next()))?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findDescription(node.opt(i))?.let { return it }
                }
            }
        }
        return null
    }

    private fun findCommentSectionToken(node: Any?): String? {
        when (node) {
            is JSONObject -> {
                val sec = node.optJSONObject("itemSectionRenderer")
                if (sec != null && sec.optString("sectionIdentifier") == "comment-item-section") {
                    findFirstContinuationToken(sec)?.let { return it }
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    findCommentSectionToken(node.opt(keys.next()))?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findCommentSectionToken(node.opt(i))?.let { return it }
                }
            }
        }
        return null
    }

    private fun findFirstContinuationToken(node: Any?): String? {
        when (node) {
            is JSONObject -> {
                node.optJSONObject("continuationCommand")?.optString("token")?.takeIf { it.isNotBlank() }?.let { return it }
                val keys = node.keys()
                while (keys.hasNext()) {
                    findFirstContinuationToken(node.opt(keys.next()))?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findFirstContinuationToken(node.opt(i))?.let { return it }
                }
            }
        }
        return null
    }

    private fun collectComments(node: Any?, out: MutableList<Pair<Boolean, String>>) {
        if (out.size >= 24) return
        when (node) {
            is JSONObject -> {
                val payload = node.optJSONObject("commentEntityPayload")
                if (payload != null) {
                    val content = payload.optJSONObject("properties")?.optJSONObject("content")?.optString("content").orEmpty()
                    val isCreator = payload.optJSONObject("author")?.optBoolean("isCreator", false) == true
                    if (content.isNotBlank()) out += (isCreator to content)
                }
                val renderer = node.optJSONObject("commentRenderer")
                if (renderer != null) {
                    val runs = renderer.optJSONObject("contentText")?.optJSONArray("runs")
                    val content = if (runs != null) joinRuns(runs) else ""
                    val isPinned = renderer.has("pinnedCommentBadge")
                    if (content.isNotBlank()) out += (isPinned to content)
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    collectComments(node.opt(keys.next()), out)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    collectComments(node.opt(i), out)
                }
            }
        }
    }

    private fun joinRuns(runs: JSONArray): String = buildString {
        for (i in 0 until runs.length()) {
            append(runs.optJSONObject(i)?.optString("text").orEmpty())
        }
    }
}

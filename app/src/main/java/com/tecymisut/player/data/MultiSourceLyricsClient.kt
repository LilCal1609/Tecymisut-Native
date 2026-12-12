package com.tecymisut.player.data

import com.tecymisut.player.model.LyricLine
import com.tecymisut.player.model.LyricsData
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

data class SourcedLyricsCandidate(
    val source: String,
    val lines: List<LyricLine>,
    val synced: Boolean,
    val durationSec: Int,
    val score: Int,
)

/**
 * Bộ tổng hợp lời bài hát đa nguồn (không cần API key):
 * 1. Apple Music / BetterLyrics TTML (độ chính xác mili-giây cao cho US-UK, Jazz, Pop, K-Pop)
 * 2. NetEase Cloud Music LRC (kho LRC đồng bộ khổng lồ cho V-Pop, Ballad, Indie, nhạc châu Á)
 * 3. YouTube Music chính chủ (khớp tuyệt đối theo videoId qua MPLYt_ browse)
 */
object MultiSourceLyricsClient {
    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    private val TTML_P_RE = Regex("<p\\b[^>]*\\bbegin=\"([^\"]+)\"[^>]*>([\\s\\S]*?)</p>", RegexOption.IGNORE_CASE)
    private val XML_TAG_RE = Regex("<[^>]+>")
    private val MULTI_WS_RE = Regex("\\s+")
    private val NETEASE_CREDIT_RE = Regex("^(?:作词|作曲|编曲|制作人|混音|母带|Lyricist|Composer|Arranger|Producer)\\s*[:：]", RegexOption.IGNORE_CASE)

    /** Parse Apple Music / BetterLyrics TTML sang danh sách LyricLine có mốc mili-giây chính xác. */
    internal fun parseTtml(ttml: String): List<LyricLine> {
        if (ttml.isBlank()) return emptyList()
        val out = mutableListOf<LyricLine>()
        for (m in TTML_P_RE.findAll(ttml)) {
            val beginMs = parseTtmlTimestampMs(m.groupValues[1]) ?: continue
            val rawInner = m.groupValues[2]
            val plain = decodeXmlEntities(XML_TAG_RE.replace(rawInner, " "))
                .replace(MULTI_WS_RE, " ")
                .trim()
            if (plain.isNotEmpty()) {
                out += LyricLine(timeMs = beginMs, text = plain)
            }
        }
        return out.sortedBy { it.timeMs }
    }

    internal fun parseTtmlTimestampMs(raw: String): Long? {
        val s = raw.trim().removeSuffix("s")
        if (s.isEmpty()) return null
        val parts = s.split(":")
        return try {
            when (parts.size) {
                1 -> (parts[0].toDouble() * 1000.0).toLong().coerceAtLeast(0L)
                2 -> ((parts[0].toLong() * 60.0 + parts[1].toDouble()) * 1000.0).toLong().coerceAtLeast(0L)
                3 -> ((parts[0].toLong() * 3600.0 + parts[1].toLong() * 60.0 + parts[2].toDouble()) * 1000.0).toLong().coerceAtLeast(0L)
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeXmlEntities(s: String): String = s
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&#39;", "'")
        .replace("&#x27;", "'")

    /** Nguồn Apple Music / BetterLyrics TTML (miễn phí, độ khớp cực cao cho nhạc Quốc tế / Jazz / Pop). */
    fun fetchAppleTtmlCandidate(title: String, artist: String, durationSec: Int): SourcedLyricsCandidate? {
        if (title.isBlank()) return null
        return try {
            val url = "https://lyrics-api.boidu.dev/getLyrics".toHttpUrl().newBuilder()
                .addQueryParameter("s", title)
                .apply {
                    if (artist.isNotBlank()) addQueryParameter("a", artist)
                    if (durationSec > 0) addQueryParameter("d", durationSec.toString())
                }
                .build()
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Tecymisut/1.2 (Android)")
                .get()
                .build()
            val json = InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                JSONObject(resp.body?.string().orEmpty())
            }
            val ttml = json.optString("ttml")
            val lines = parseTtml(ttml)
            if (!LyricsClient.isUsableSyncedLrc(lines, durationSec)) return null
            // Nếu API có trả kèm tên bài, xác minh không bị fuzzy-match nhầm bài khác
            val retTitle = json.optString("trackName").ifBlank { json.optString("title") }
            if (retTitle.isNotBlank()) {
                val wantF = LyricsClient.foldAscii(title)
                val gotF = LyricsClient.foldAscii(LyricsClient.normalizeTitleAndArtist(retTitle, "").title)
                if (gotF.isNotBlank() && wantF.isNotBlank() && !gotF.contains(wantF) && !wantF.contains(gotF)) return null
            }
            val score = scoreExternalSynced("Apple", lines, durationSec, candDurSec = durationSec, baseBonus = 195)
            SourcedLyricsCandidate(source = "Apple", lines = lines, synced = true, durationSec = durationSec, score = score)
        } catch (_: Exception) {
            null
        }
    }

    /** Nguồn NetEase Cloud Music LRC đồng bộ (rất mạnh cho V-Pop, Ballad, Indie, nhạc châu Á). */
    fun fetchNetEaseCandidates(
        title: String,
        artist: String,
        durationSec: Int,
        extraArtists: List<String> = emptyList(),
        targetVariant: String? = null,
    ): List<SourcedLyricsCandidate> {
        if (title.isBlank()) return emptyList()
        return try {
            val query = if (artist.isNotBlank()) "$title $artist" else title
            val searchUrl = "https://music.163.com/api/search/get".toHttpUrl().newBuilder()
                .addQueryParameter("s", query)
                .addQueryParameter("type", "1")
                .addQueryParameter("limit", "6")
                .build()
            val searchReq = Request.Builder()
                .url(searchUrl)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .header("Referer", "https://music.163.com/")
                .get()
                .build()
            val songs = InnerTubeClient.httpClient.newCall(searchReq).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                JSONObject(resp.body?.string().orEmpty())
                    .optJSONObject("result")
                    ?.optJSONArray("songs")
                    ?: return emptyList()
            }

            val wantTitle = LyricsClient.foldAscii(title)
            val wantVariant = targetVariant ?: LyricsClient.detectVariantTag(title)
            val wantArtists = (listOf(artist) + extraArtists)
                .map { LyricsClient.foldAscii(it) }
                .filter { it.isNotBlank() }
                .distinct()

            data class MatchSong(val id: Long, val durSec: Int, val matchScore: Int)
            val matched = mutableListOf<MatchSong>()
            for (i in 0 until songs.length()) {
                val obj = songs.optJSONObject(i) ?: continue
                val id = obj.optLong("id", 0L)
                if (id <= 0L) continue
                val rawName = obj.optString("name")
                val candVariant = LyricsClient.detectVariantTag(rawName)
                if (wantVariant != candVariant) continue
                val candClean = LyricsClient.normalizeTitleAndArtist(rawName, "")
                val candName = LyricsClient.foldAscii(candClean.title)
                if (candName.isBlank()) continue
                val titleOk = candName == wantTitle ||
                    ((candName.contains(wantTitle) || wantTitle.contains(candName)) &&
                        minOf(candName.length, wantTitle.length).toFloat() / maxOf(candName.length, wantTitle.length).toFloat() >= 0.62f)
                if (!titleOk) continue

                val artistsArr = obj.optJSONArray("artists")
                val candArtists = mutableListOf<String>()
                if (artistsArr != null) {
                    for (j in 0 until artistsArr.length()) {
                        artistsArr.optJSONObject(j)?.optString("name")?.let { candArtists += LyricsClient.foldAscii(it) }
                    }
                }
                candClean.allArtists.forEach { candArtists += LyricsClient.foldAscii(it) }
                val artistMatch = wantArtists.isEmpty() || wantArtists.any { wa ->
                    candArtists.any { ca -> ca == wa || (wa.length >= 3 && ca.length >= 3 && (ca.contains(wa) || wa.contains(ca))) }
                }
                if (!artistMatch) continue

                val candDur = (obj.optLong("duration", 0L) / 1000L).toInt()
                if (durationSec > 0 && candDur > 0 && abs(candDur - durationSec) > 32) continue

                var ms = if (candName == wantTitle) 110 else 80
                if (durationSec > 0 && candDur > 0) {
                    val diff = abs(candDur - durationSec)
                    ms += when {
                        diff <= 2 -> 75
                        diff <= 5 -> 55
                        diff <= 12 -> 25
                        else -> -15
                    }
                }
                matched += MatchSong(id, candDur, ms)
            }

            val out = mutableListOf<SourcedLyricsCandidate>()
            for (song in matched.sortedByDescending { it.matchScore }.take(2)) {
                val lrcUrl = "https://music.163.com/api/song/lyric?os=pc&id=${song.id}&lv=-1&tv=-1"
                val lrcReq = Request.Builder()
                    .url(lrcUrl)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .header("Referer", "https://music.163.com/")
                    .get()
                    .build()
                val rawLrc = InnerTubeClient.httpClient.newCall(lrcReq).execute().use { resp ->
                    if (!resp.isSuccessful) "" else JSONObject(resp.body?.string().orEmpty()).optJSONObject("lrc")?.optString("lyric").orEmpty()
                }
                if (rawLrc.isBlank()) continue
                val parsed = LyricsClient.parseLrc(rawLrc).filterNot { NETEASE_CREDIT_RE.containsMatchIn(it.text) }
                if (!LyricsClient.isUsableSyncedLrc(parsed, durationSec)) continue
                val finalScore = scoreExternalSynced("NetEase", parsed, durationSec, song.durSec, baseBonus = song.matchScore + 48)
                out += SourcedLyricsCandidate(source = "NetEase", lines = parsed, synced = true, durationSec = song.durSec, score = finalScore)
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    /** Nguồn YouTube Music chính chủ (khớp tuyệt đối theo videoId qua endpoint MPLYt_). */
    fun fetchYouTubeMusicLyrics(track: Track): LyricsData? {
        if (track.source != TrackSource.YOUTUBE || track.id.length != 11) return null
        return try {
            val ctx = JSONObject().put(
                "client",
                JSONObject()
                    .put("clientName", "WEB_REMIX")
                    .put("clientVersion", "1.20250101.01.00")
                    .put("hl", "vi")
                    .put("gl", "VN"),
            )
            val nextReq = Request.Builder()
                .url("https://music.youtube.com/youtubei/v1/next?prettyPrint=false")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .post(JSONObject().put("context", ctx).put("videoId", track.id).toString().toRequestBody(JSON_MEDIA))
                .build()
            val j1 = InnerTubeClient.httpClient.newCall(nextReq).execute().use { resp ->
                if (!resp.isSuccessful) return null
                JSONObject(resp.body?.string().orEmpty())
            }
            val browseId = findLyricsBrowseId(j1) ?: return null
            val browseReq = Request.Builder()
                .url("https://music.youtube.com/youtubei/v1/browse?prettyPrint=false")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .post(JSONObject().put("context", ctx).put("browseId", browseId).toString().toRequestBody(JSON_MEDIA))
                .build()
            val j2 = InnerTubeClient.httpClient.newCall(browseReq).execute().use { resp ->
                if (!resp.isSuccessful) return null
                JSONObject(resp.body?.string().orEmpty())
            }
            val rawText = findMusicDescriptionText(j2) ?: return null
            NewWaveLyricsEngine.buildTimedLyricsFromRawText(rawText, track.durationSec)
        } catch (_: Exception) {
            null
        }
    }

    internal fun scoreExternalSynced(
        source: String,
        lines: List<LyricLine>,
        targetDurSec: Int,
        candDurSec: Int,
        baseBonus: Int,
    ): Int {
        var score = baseBonus
        val refDur = if (targetDurSec > 0) targetDurSec else candDurSec
        if (refDur >= 30 && lines.isNotEmpty()) {
            val firstSec = (lines.first().timeMs / 1000L).toInt()
            val lastSec = (lines.last().timeMs / 1000L).toInt()
            score += when {
                lastSec > refDur + 8 -> -80
                (refDur - lastSec) in 0..20 -> 34
                (refDur - lastSec) in 21..35 -> 16
                (refDur - lastSec) in 36..48 -> 0
                (refDur - lastSec) in 49..65 -> -30
                else -> -55
            }
            if (refDur >= 60 && (lastSec - firstSec) < (refDur * 0.25f).toInt()) {
                score -= 40
            }
            score -= LyricsClient.lrcQualityPenalty(lines)
        }
        if (source == "Apple" && lines.size >= 8) score += 10
        return score
    }

    private fun findLyricsBrowseId(node: Any?): String? {
        when (node) {
            is JSONObject -> {
                val bid = node.optString("browseId")
                if (bid.startsWith("MPLYt_")) return bid
                val keys = node.keys()
                while (keys.hasNext()) {
                    findLyricsBrowseId(node.opt(keys.next()))?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findLyricsBrowseId(node.opt(i))?.let { return it }
                }
            }
        }
        return null
    }

    private fun findMusicDescriptionText(node: Any?): String? {
        when (node) {
            is JSONObject -> {
                val shelf = node.optJSONObject("musicDescriptionShelfRenderer")
                val runs = shelf?.optJSONObject("description")?.optJSONArray("runs")
                if (runs != null && runs.length() > 0) {
                    val sb = StringBuilder()
                    for (i in 0 until runs.length()) {
                        sb.append(runs.optJSONObject(i)?.optString("text").orEmpty())
                    }
                    val txt = sb.toString().trim()
                    if (txt.lines().count { it.isNotBlank() } >= 5) return txt
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    findMusicDescriptionText(node.opt(keys.next()))?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findMusicDescriptionText(node.opt(i))?.let { return it }
                }
            }
        }
        return null
    }
}

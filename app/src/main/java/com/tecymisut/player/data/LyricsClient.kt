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
import java.util.concurrent.ConcurrentHashMap

/**
 * Lấy lời bài hát đồng bộ (LRC) từ LRCLIB (miễn phí, không cần API key).
 */
object LyricsClient {
    private val cache = ConcurrentHashMap<String, LyricsData?>()
    private val LRC_TAG = Regex("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?]")
    private val CLEAN_TITLE = Regex("\\s*[(\\[](official|mv|music video|lyric|audio|live|visualizer|feat\\.?|ft\\.?)[^)\\]]*[)\\]]", RegexOption.IGNORE_CASE)

    suspend fun fetchLyrics(track: Track): LyricsData? = withContext(Dispatchers.IO) {
        if (cache.containsKey(track.id)) return@withContext cache[track.id]

        val cleanTitle = CLEAN_TITLE.replace(track.title, "").trim().ifBlank { track.title }
        val primaryArtist = track.artist.split(",", "&", "x", "ft.", "feat.")
            .firstOrNull()?.trim().orEmpty()

        // 1. Thử khớp chính xác qua /api/get
        val exact = queryGet(cleanTitle, primaryArtist, track.durationSec)
        if (exact != null) {
            cache[track.id] = exact
            return@withContext exact
        }

        // 2. Dự phòng: tìm gần đúng qua /api/search
        val searched = querySearch("$cleanTitle $primaryArtist".trim(), track.durationSec)
            ?: querySearch(cleanTitle, track.durationSec)
        if (searched != null) {
            cache[track.id] = searched
        }
        searched
    }

    private fun queryGet(title: String, artist: String, durationSec: Int): LyricsData? {
        return try {
            val url = "https://lrclib.net/api/get".toHttpUrl().newBuilder()
                .addQueryParameter("track_name", title)
                .apply {
                    if (artist.isNotBlank() && artist != "YouTube Music") addQueryParameter("artist_name", artist)
                    if (durationSec > 0) addQueryParameter("duration", durationSec.toString())
                }
                .build()
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Tecymisut/1.0 (Android)")
                .get()
                .build()
            InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                parseLrclibItem(JSONObject(resp.body?.string().orEmpty()))
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun querySearch(q: String, durationSec: Int): LyricsData? {
        if (q.isBlank()) return null
        return try {
            val url = "https://lrclib.net/api/search".toHttpUrl().newBuilder()
                .addQueryParameter("q", q)
                .build()
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Tecymisut/1.0 (Android)")
                .get()
                .build()
            InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val arr = JSONArray(resp.body?.string().orEmpty())
                var bestSynced: LyricsData? = null
                var bestSyncedDiff = Int.MAX_VALUE
                var bestPlain: LyricsData? = null

                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val parsed = parseLrclibItem(item) ?: continue
                    val dur = item.optDouble("duration", 0.0).toInt()
                    val diff = if (durationSec > 0 && dur > 0) kotlin.math.abs(dur - durationSec) else 0
                    if (parsed.synced) {
                        if (diff < bestSyncedDiff) {
                            bestSyncedDiff = diff
                            bestSynced = parsed
                        }
                    } else if (bestPlain == null) {
                        bestPlain = parsed
                    }
                }
                bestSynced ?: bestPlain
            }
        } catch (_: Exception) {
            null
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
        val target = positionMs + 250L
        var active = -1
        for (i in lines.indices) {
            val t = lines[i].timeMs
            if (t >= 0L && t <= target) active = i else if (t > target) break
        }
        return active
    }
}

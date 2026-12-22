package com.tecymisut.player.data

import android.content.Context
import android.net.Uri
import com.tecymisut.player.model.LyricLine
import com.tecymisut.player.model.LyricsData
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class OfflineTrackEntry(
    val track: Track,
    val bytesSize: Long,
    val downloadedAtMs: Long,
    val hasCover: Boolean = false,
    val hasLyrics: Boolean = false,
)

data class OfflineLibraryState(
    val entries: List<OfflineTrackEntry> = emptyList(),
    val downloadingProgress: Map<String, Int> = emptyMap(), // trackId -> 0..100
    val lastError: String? = null,
) {
    val downloadedIds: Set<String> = entries.mapTo(HashSet()) { it.track.id }
    val totalBytes: Long = entries.sumOf { it.bytesSize }
}

/**
 * Trình tải & lưu trữ nhạc nghe Offline thật (âm thanh + ảnh bìa + lời bài hát đồng bộ).
 * Ghi nguyên tử (.part → .audio) để rớt mạng giữa chừng không bao giờ để lại tệp hỏng.
 */
class OfflineDownloadManager(private val context: Context) {
    private val dir = File(context.filesDir, "offline_music").apply { mkdirs() }
    private val indexFile = File(dir, "index.json")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    // Giới hạn tối đa 2 luồng tải song song để không nghẽn băng thông khi nghe nhạc đồng thời
    private val downloadSemaphore = Semaphore(2)
    private val indexLock = Any()

    private val _state = MutableStateFlow(OfflineLibraryState(entries = loadIndex()))
    val state: StateFlow<OfflineLibraryState> = _state.asStateFlow()

    private fun safeId(trackId: String): String =
        trackId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(64)

    private fun audioFile(trackId: String): File = File(dir, "${safeId(trackId)}.audio")
    private fun coverFile(trackId: String): File = File(dir, "${safeId(trackId)}.jpg")
    private fun lyricsFile(trackId: String): File = File(dir, "${safeId(trackId)}.lrc.json")

    fun isDownloaded(trackId: String): Boolean =
        trackId in _state.value.downloadedIds && audioFile(trackId).let { it.exists() && it.length() > 4096L }

    fun getLocalAudioUri(trackId: String): Uri? {
        val f = audioFile(trackId)
        return if (f.exists() && f.length() > 4096L) Uri.fromFile(f) else null
    }

    fun getLocalCoverUriString(trackId: String): String? {
        val f = coverFile(trackId)
        return if (f.exists() && f.length() > 512L) Uri.fromFile(f).toString() else null
    }

    fun loadOfflineLyrics(trackId: String): LyricsData? {
        val f = lyricsFile(trackId)
        if (!f.exists() || f.length() < 8L) return null
        return runCatching { decodeLyricsJson(f.readText()) }.getOrNull()
    }

    fun downloadTrack(track: Track) {
        if (track.source == TrackSource.LOCAL) return
        if (isDownloaded(track.id) || track.id in _state.value.downloadingProgress) return
        _state.update { it.copy(downloadingProgress = it.downloadingProgress + (track.id to 0), lastError = null) }
        scope.launch {
            downloadSemaphore.withPermit {
                performDownload(track)
            }
        }
    }

    fun downloadTracks(tracks: List<Track>) {
        tracks.distinctBy { it.id }
            .filter { it.source != TrackSource.LOCAL && !isDownloaded(it.id) }
            .forEach { downloadTrack(it) }
    }

    fun deleteDownload(trackId: String) {
        scope.launch {
            runCatching { audioFile(trackId).delete() }
            runCatching { coverFile(trackId).delete() }
            runCatching { lyricsFile(trackId).delete() }
            synchronized(indexLock) {
                val updated = _state.value.entries.filterNot { it.track.id == trackId }
                persistIndex(updated)
                _state.update {
                    it.copy(
                        entries = updated,
                        downloadingProgress = it.downloadingProgress - trackId,
                    )
                }
            }
        }
    }

    private suspend fun performDownload(track: Track) {
        val partFile = File(dir, "${safeId(track.id)}.part")
        try {
            val (audioUrl, ua) = when (track.source) {
                TrackSource.COMMUNITY -> {
                    val u = track.localUri?.takeIf { it.isNotBlank() } ?: error("Thiếu liên kết nhạc cộng đồng")
                    u to InnerTubeClient.DEFAULT_USER_AGENT
                }
                TrackSource.YOUTUBE -> {
                    val first = runCatching { InnerTubeClient.resolveStream(track.id, forceExtractor = false) }.getOrNull()
                    val stream = if (first != null && !first.isHls) {
                        first
                    } else {
                        InnerTubeClient.resolveStream(track.id, forceExtractor = true)
                    }
                    if (stream.isHls) error("Luồng HLS chưa hỗ trợ tải Offline trực tiếp")
                    stream.url to stream.userAgent
                }
                TrackSource.LOCAL -> return
            }

            val req = Request.Builder().url(audioUrl).header("User-Agent", ua).build()
            var writtenBytes = 0L
            InnerTubeClient.playbackHttpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                val body = resp.body ?: error("Luồng rỗng")
                val total = body.contentLength().coerceAtLeast(0L)
                var lastPct = 0
                FileOutputStream(partFile).use { fos ->
                    body.byteStream().use { ins ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val n = ins.read(buf)
                            if (n <= 0) break
                            fos.write(buf, 0, n)
                            writtenBytes += n
                            val pct = if (total > 0L) ((writtenBytes * 92L) / total).toInt().coerceIn(1, 92) else 50
                            if (pct - lastPct >= 5) {
                                lastPct = pct
                                _state.update { it.copy(downloadingProgress = it.downloadingProgress + (track.id to pct)) }
                            }
                        }
                    }
                }
            }
            if (writtenBytes < 4096L) error("Tệp tải về không hợp lệ")
            val dest = audioFile(track.id)
            if (dest.exists()) dest.delete()
            if (!partFile.renameTo(dest)) {
                partFile.copyTo(dest, overwrite = true)
                partFile.delete()
            }

            // Tải kèm ảnh bìa & lời đồng bộ để nghe Offline đầy đủ như lúc có mạng
            _state.update { it.copy(downloadingProgress = it.downloadingProgress + (track.id to 95)) }
            val hasCover = downloadCover(track)
            val hasLyrics = downloadLyrics(track)

            val savedTrack = if (hasCover) {
                track.copy(thumbUrl = getLocalCoverUriString(track.id) ?: track.thumbUrl)
            } else track
            val entry = OfflineTrackEntry(
                track = savedTrack,
                bytesSize = writtenBytes,
                downloadedAtMs = System.currentTimeMillis(),
                hasCover = hasCover,
                hasLyrics = hasLyrics,
            )
            synchronized(indexLock) {
                val updated = listOf(entry) + _state.value.entries.filterNot { it.track.id == track.id }
                persistIndex(updated)
                _state.update {
                    it.copy(
                        entries = updated,
                        downloadingProgress = it.downloadingProgress - track.id,
                        lastError = null,
                    )
                }
            }
        } catch (e: Exception) {
            runCatching { partFile.delete() }
            _state.update {
                it.copy(
                    downloadingProgress = it.downloadingProgress - track.id,
                    lastError = "Không tải được \"${track.title}\": ${e.message ?: "Lỗi mạng"}",
                )
            }
        }
    }

    private fun downloadCover(track: Track): Boolean {
        val url = track.highResThumb(544)?.takeIf { it.startsWith("http", ignoreCase = true) } ?: return false
        return runCatching {
            val req = Request.Builder().url(url).build()
            InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching false
                val bytes = resp.body?.bytes() ?: return@runCatching false
                if (bytes.size < 512 || bytes.size > 4 * 1024 * 1024) return@runCatching false
                coverFile(track.id).writeBytes(bytes)
                true
            }
        }.getOrDefault(false)
    }

    private suspend fun downloadLyrics(track: Track): Boolean = runCatching {
        val data = LyricsClient.fetchLyrics(track) ?: return@runCatching false
        if (data.lines.isEmpty()) return@runCatching false
        lyricsFile(track.id).writeText(encodeLyricsJson(data))
        true
    }.getOrDefault(false)

    private fun loadIndex(): List<OfflineTrackEntry> {
        if (!indexFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(indexFile.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    if (id.isBlank()) continue
                    val f = audioFile(id)
                    if (!f.exists() || f.length() < 4096L) continue
                    val src = runCatching { TrackSource.valueOf(o.optString("source")) }.getOrDefault(TrackSource.YOUTUBE)
                    val track = Track(
                        id = id,
                        title = o.optString("title").ifBlank { "Không rõ tên bài" },
                        artist = o.optString("artist").ifBlank { "Không rõ nghệ sĩ" },
                        durationSec = o.optInt("durationSec", 0).coerceAtLeast(0),
                        thumbUrl = getLocalCoverUriString(id) ?: o.optString("thumbUrl").takeIf { it.isNotBlank() && it != "null" },
                        source = src,
                        localUri = o.optString("localUri").takeIf { it.isNotBlank() && it != "null" },
                    )
                    add(
                        OfflineTrackEntry(
                            track = track,
                            bytesSize = f.length(),
                            downloadedAtMs = o.optLong("downloadedAtMs", 0L),
                            hasCover = coverFile(id).exists(),
                            hasLyrics = lyricsFile(id).exists(),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    @Synchronized
    private fun persistIndex(entries: List<OfflineTrackEntry>) {
        runCatching {
            val arr = JSONArray()
            entries.forEach { e ->
                arr.put(
                    JSONObject()
                        .put("id", e.track.id)
                        .put("title", e.track.title)
                        .put("artist", e.track.artist)
                        .put("durationSec", e.track.durationSec)
                        .put("thumbUrl", e.track.thumbUrl ?: JSONObject.NULL)
                        .put("source", e.track.source.name)
                        .put("localUri", e.track.localUri ?: JSONObject.NULL)
                        .put("bytesSize", e.bytesSize)
                        .put("downloadedAtMs", e.downloadedAtMs)
                )
            }
            val tmp = File(dir, "index.json.tmp")
            tmp.writeText(arr.toString())
            if (!tmp.renameTo(indexFile)) {
                tmp.copyTo(indexFile, overwrite = true)
                tmp.delete()
            }
        }
    }

    companion object {
        internal fun encodeLyricsJson(data: LyricsData): String {
            val arr = JSONArray()
            data.lines.forEach { l ->
                arr.put(JSONObject().put("t", l.timeMs).put("s", l.text))
            }
            return JSONObject().put("synced", data.synced).put("lines", arr).toString()
        }

        internal fun decodeLyricsJson(raw: String): LyricsData? = runCatching {
            val obj = JSONObject(raw)
            val synced = obj.optBoolean("synced", false)
            val arr = obj.optJSONArray("lines") ?: return@runCatching null
            val lines = buildList {
                for (i in 0 until arr.length()) {
                    val lo = arr.optJSONObject(i) ?: continue
                    val txt = lo.optString("s")
                    if (txt.isNotBlank()) add(LyricLine(lo.optLong("t", 0L), txt))
                }
            }
            if (lines.isEmpty()) null else LyricsData(synced = synced, lines = lines)
        }.getOrNull()

        fun formatBytes(bytes: Long): String = when {
            bytes >= 1024L * 1024L * 1024L -> String.format(java.util.Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
            bytes >= 1024L * 1024L -> String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
            bytes >= 1024L -> "${bytes / 1024L} KB"
            else -> "$bytes B"
        }
    }
}

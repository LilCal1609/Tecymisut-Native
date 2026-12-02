package com.tecymisut.player.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.tecymisut.player.model.LyricLine
import com.tecymisut.player.model.LyricsData
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.text.Normalizer
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

enum class ExportAspect(val label: String, val width: Int, val height: Int, val tag: String) {
    PORTRAIT_9_16("Dọc 9:16 · TikTok / Reels (1080×1920)", 1080, 1920, "9x16"),
    LANDSCAPE_16_9("Ngang 16:9 · Full HD (1920×1080)", 1920, 1080, "16x9"),
}

data class VideoExportResult(val path: String, val hasAudio: Boolean)

/**
 * Xuất trực tiếp Đĩa nhạc Vinyl xoay + Lời bài hát đồng bộ ở chuẩn Full HD 1080p (PNG & MP4 H.264 60fps)
 * vào Album (Pictures/Tecymisut & Movies/Tecymisut) mà KHÔNG cần quay màn hình.
 */
object VinylLyricsExporter {

    private const val TAG = "VinylLyricsExporter"

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    fun activeLyricIndex(lines: List<LyricLine>, posMs: Long): Int {
        if (lines.isEmpty()) return -1
        var active = -1
        for (i in lines.indices) {
            if (lines[i].timeMs <= posMs) active = i else break
        }
        return if (active < 0) 0 else active
    }

    /** Chuẩn hoá đoạn cắt (độ dài 3..30 giây, không vượt quá độ dài bài hát). */
    fun clampExportSegment(startSec: Int, durationSec: Int, totalSec: Int): Pair<Int, Int> {
        val safeTotal = totalSec.coerceAtLeast(3)
        val clampedDur = durationSec.coerceIn(3, min(30, safeTotal))
        val maxStart = (safeTotal - clampedDur).coerceAtLeast(0)
        val clampedStart = startSec.coerceIn(0, maxStart)
        return clampedStart to clampedDur
    }

    fun safeExportFileName(title: String, ratioTag: String, ext: String): String {
        val norm = Normalizer.normalize(title.ifBlank { "Tecymisut" }, Normalizer.Form.NFD)
            .replace(Regex("[\\p{InCombiningDiacriticalMarks}]"), "")
        val slug = norm.replace(Regex("[^a-zA-Z0-9]+"), "_").trim('_').take(28).ifBlank { "Tecymisut" }
        val stamp = (System.currentTimeMillis() % 100_000L).toString().padStart(5, '0')
        return "Tecymisut_${slug}_${ratioTag}_$stamp.$ext"
    }

    /** Đường cong CubicBezier(0.22, 1.0, 0.36, 1.0) giống 100% animation cuộn & nổi chữ trong SyncedLyricsPanel. */
    fun appleEase(x: Float): Float {
        val target = x.coerceIn(0f, 1f)
        if (target <= 0f || target >= 1f) return target
        var t = target
        for (step in 0 until 5) {
            val inv = 1f - t
            val bx = 3f * inv * inv * t * 0.22f + 3f * inv * t * t * 0.36f + t * t * t
            val dbx = 3f * inv * inv * 0.22f + 6f * inv * t * (0.36f - 0.22f) + 3f * t * t * (1f - 0.36f)
            if (abs(dbx) < 1e-5f) break
            t = (t - (bx - target) / dbx).coerceIn(0f, 1f)
        }
        val inv = 1f - t
        return (3f * inv * inv * t * 1.0f + 3f * inv * t * t * 1.0f + t * t * t).coerceIn(0f, 1f)
    }

    suspend fun exportSnapshotPng(
        context: Context,
        track: Track,
        lyrics: LyricsData?,
        positionMs: Long,
        offsetMs: Long,
        aspect: ExportAspect,
        lyricsOnLeft: Boolean,
        accentColor: Int = Color.rgb(29, 53, 43),
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cover = loadCoverBitmap(track.thumbUrl)
            val bmp = Bitmap.createBitmap(aspect.width, aspect.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val lines = lyrics?.lines.orEmpty()
            val synced = lyrics?.synced == true
            val act = if (synced) activeLyricIndex(lines, positionMs + offsetMs).coerceAtLeast(0) else 0
            drawFrame(
                canvas = canvas,
                w = aspect.width,
                h = aspect.height,
                track = track,
                cover = cover,
                lines = lines,
                synced = synced,
                posMs = positionMs + offsetMs,
                smoothIdx = act.toFloat(),
                activeIdx = act,
                prevActiveIdx = act,
                transProgress = 1f,
                angleDeg = ((positionMs % 14_000L) / 14_000f) * 360f,
                lyricsOnLeft = lyricsOnLeft,
                accentColor = accentColor,
            )
            val name = safeExportFileName(track.title, aspect.tag, "png")
            val saved = savePngToGallery(context, bmp, name)
            bmp.recycle()
            cover?.recycle()
            saved
        }
    }

    suspend fun exportVideoMp4(
        context: Context,
        track: Track,
        lyrics: LyricsData?,
        startPosMs: Long,
        offsetMs: Long,
        durationSec: Int,
        aspect: ExportAspect,
        lyricsOnLeft: Boolean,
        accentColor: Int = Color.rgb(29, 53, 43),
        onProgress: (Float, String) -> Unit,
    ): Result<VideoExportResult> = withContext(Dispatchers.Default) {
        runCatching {
            val fps = 60
            val w = aspect.width
            val h = aspect.height
            val safeDurSec = durationSec.coerceIn(3, 30)
            val totalFrames = safeDurSec * fps
            val durationUs = safeDurSec * 1_000_000L
            val tempFile = File(context.cacheDir, "export_tmp_${System.currentTimeMillis()}.mp4")
            val lines = lyrics?.lines.orEmpty()
            val synced = lyrics?.synced == true

            // 1. Tải SONG SONG ảnh bìa + âm thanh gốc (có cache 3 bài gần nhất & tiến độ tải trực tiếp, không đứng ở 4%)
            withContext(Dispatchers.Main) { onProgress(0.03f, "Đang chuẩn bị âm thanh gốc...") }
            var cover: Bitmap? = null
            var audioExtractor: MediaExtractor? = null
            var audioFormat: MediaFormat? = null
            var audioSourceIndex = -1
            coroutineScope {
                val coverDeferred = async(Dispatchers.IO) { loadCoverBitmap(track.thumbUrl) }
                val audioDeferred = async(Dispatchers.IO) {
                    prepareAudioExtractor(context, track) { frac ->
                        val p = 0.03f + frac.coerceIn(0f, 1f) * 0.15f
                        val pct = (frac.coerceIn(0f, 1f) * 100f).toInt()
                        onProgress(p, "Đang tải âm thanh gốc... $pct%")
                    }
                }
                cover = coverDeferred.await()
                val prepared = audioDeferred.await()
                if (prepared != null) {
                    audioExtractor = prepared.first
                    audioSourceIndex = prepared.second
                    audioFormat = prepared.third
                }
            }
            withContext(Dispatchers.Main) { onProgress(0.18f, "Đang xuất MP4 1080p 60fps... 18%") }

            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, w, h).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, 10_000_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            var muxer: MediaMuxer? = null
            var muxerStarted = false
            var videoTrackIndex = -1
            var audioMuxTrackIndex = -1
            var encodedFrames = 0L
            var audioSamplesWritten = 0
            val frameUs = 1_000_000L / fps
            val info = MediaCodec.BufferInfo()

            fun drain(endOfStream: Boolean) {
                if (endOfStream) codec.signalEndOfInputStream()
                while (true) {
                    val outIdx = codec.dequeueOutputBuffer(info, if (endOfStream) 10_000L else 0L)
                    when {
                        outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                        }
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            val m = MediaMuxer(tempFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                            videoTrackIndex = m.addTrack(codec.outputFormat)
                            if (audioFormat != null) {
                                audioMuxTrackIndex = runCatching { m.addTrack(audioFormat!!) }
                                    .onFailure { Log.w(TAG, "addTrack(audio) failed: ${it.message}") }
                                    .getOrDefault(-1)
                            }
                            m.start()
                            muxer = m
                            muxerStarted = true
                        }
                        outIdx >= 0 -> {
                            val buf = codec.getOutputBuffer(outIdx)
                            if (buf != null && info.size > 0 && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && muxerStarted) {
                                buf.position(info.offset)
                                buf.limit(info.offset + info.size)
                                val ptsInfo = MediaCodec.BufferInfo().apply {
                                    set(info.offset, info.size, encodedFrames * frameUs, info.flags)
                                }
                                muxer?.writeSampleData(videoTrackIndex, buf, ptsInfo)
                                encodedFrames++
                            }
                            codec.releaseOutputBuffer(outIdx, false)
                            if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                        }
                    }
                }
            }

            try {
                codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                val inputSurface = codec.createInputSurface()
                codec.start()

                val initialAct = if (synced) activeLyricIndex(lines, startPosMs + offsetMs).coerceAtLeast(0) else 0
                var currentAct = initialAct
                var prevAct = initialAct
                var scrollFromIdx = initialAct.toFloat()
                var scrollToIdx = initialAct.toFloat()
                var transStartPosMs = startPosMs

                for (f in 0 until totalFrames) {
                    coroutineContext.ensureActive()
                    val posMs = startPosMs + (f * 1000L) / fps
                    val adjustedMs = posMs + offsetMs
                    val act = if (synced) activeLyricIndex(lines, adjustedMs).coerceAtLeast(0) else 0
                    if (act != currentAct) {
                        val elapsedScroll = ((posMs - transStartPosMs).toFloat() / 720f).coerceIn(0f, 1f)
                        val curSmooth = scrollFromIdx + (scrollToIdx - scrollFromIdx) * appleEase(elapsedScroll)
                        prevAct = currentAct
                        currentAct = act
                        scrollFromIdx = curSmooth
                        scrollToIdx = act.toFloat()
                        transStartPosMs = posMs
                    }
                    val scrollT = appleEase(((posMs - transStartPosMs).toFloat() / 720f).coerceIn(0f, 1f))
                    val styleT = appleEase(((posMs - transStartPosMs).toFloat() / 480f).coerceIn(0f, 1f))
                    val smoothIdx = scrollFromIdx + (scrollToIdx - scrollFromIdx) * scrollT
                    val angleDeg = ((posMs % 14_000L) / 14_000f) * 360f

                    val canvas = inputSurface.lockCanvas(null)
                    try {
                        drawFrame(
                            canvas = canvas,
                            w = w,
                            h = h,
                            track = track,
                            cover = cover,
                            lines = lines,
                            synced = synced,
                            posMs = adjustedMs,
                            smoothIdx = smoothIdx,
                            activeIdx = currentAct,
                            prevActiveIdx = prevAct,
                            transProgress = styleT,
                            angleDeg = angleDeg,
                            lyricsOnLeft = lyricsOnLeft,
                            accentColor = accentColor,
                        )
                    } finally {
                        inputSurface.unlockCanvasAndPost(canvas)
                    }
                    drain(endOfStream = false)
                    if (f % 12 == 0 || f == totalFrames - 1) {
                        val prog = 0.18f + ((f + 1).toFloat() / totalFrames.toFloat()) * 0.76f
                        val pct = (prog * 100f).toInt()
                        withContext(Dispatchers.Main) { onProgress(prog, "Đang xuất MP4 1080p 60fps... $pct%") }
                    }
                }
                drain(endOfStream = true)
                inputSurface.release()

                // 2. Ghép đoạn âm thanh gốc (startPosMs .. startPosMs + durationSec) khớp 100% thời lượng vào MP4
                withContext(Dispatchers.Main) { onProgress(0.95f, "Đang ghép nhạc gốc vào MP4...") }
                val ext = audioExtractor
                val m = muxer
                if (ext != null && m != null && muxerStarted && audioMuxTrackIndex >= 0 && audioSourceIndex >= 0) {
                    ext.selectTrack(audioSourceIndex)
                    val startUs = startPosMs.coerceAtLeast(0L) * 1000L
                    ext.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
                    val audioBuf = ByteBuffer.allocate(256 * 1024)
                    val audioInfo = MediaCodec.BufferInfo()
                    var basePtsUs = -1L
                    var lastAudioPtsUs = -1L
                    while (true) {
                        audioBuf.clear()
                        val sampleSize = ext.readSampleData(audioBuf, 0)
                        if (sampleSize < 0) break
                        val sampleTime = ext.sampleTime
                        if (sampleTime < startUs - 50_000L) {
                            ext.advance()
                            continue
                        }
                        if (basePtsUs < 0L) basePtsUs = sampleTime
                        val relPts = (sampleTime - basePtsUs).coerceAtLeast(0L)
                        if (relPts > durationUs) break
                        val safePts = if (lastAudioPtsUs >= 0L && relPts <= lastAudioPtsUs) lastAudioPtsUs + 1L else relPts
                        lastAudioPtsUs = safePts
                        audioBuf.position(0)
                        audioBuf.limit(sampleSize)
                        audioInfo.offset = 0
                        audioInfo.size = sampleSize
                        audioInfo.presentationTimeUs = safePts
                        audioInfo.flags = if ((ext.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) MediaCodec.BUFFER_FLAG_KEY_FRAME else 0
                        m.writeSampleData(audioMuxTrackIndex, audioBuf, audioInfo)
                        audioSamplesWritten++
                        ext.advance()
                    }
                }
                Log.i(TAG, "Export finished: frames=$encodedFrames audioSamples=$audioSamplesWritten audioTrackIdx=$audioMuxTrackIndex")
                withContext(Dispatchers.Main) { onProgress(0.98f, "Đang lưu vào Album...") }
            } finally {
                runCatching { codec.stop() }
                runCatching { codec.release() }
                if (muxerStarted) runCatching { muxer?.stop() }
                runCatching { muxer?.release() }
                runCatching { audioExtractor?.release() }
                cover?.recycle()
            }

            val name = safeExportFileName(track.title, aspect.tag, "mp4")
            val saved = withContext(Dispatchers.IO) { saveMp4ToGallery(context, tempFile, name) }
            tempFile.delete()
            VideoExportResult(path = saved, hasAudio = audioSamplesWritten > 0)
        }
    }

    private fun extractSupportedAudioTrack(extractor: MediaExtractor): Pair<Int, MediaFormat>? {
        for (i in 0 until extractor.trackCount) {
            val fmt = extractor.getTrackFormat(i)
            val mime = fmt.getString(MediaFormat.KEY_MIME).orEmpty()
            // MediaMuxer MP4 hỗ trợ trực tiếp AAC (audio/mp4a-latm) và MP3 (audio/mpeg)
            if (mime.equals(MediaFormat.MIMETYPE_AUDIO_AAC, true) || mime.equals("audio/mpeg", true)) {
                return i to fmt
            }
        }
        return null
    }

    private fun pruneAudioCache(cacheDir: File, keepFile: File) {
        val files = cacheDir.listFiles()?.sortedByDescending { it.lastModified() }.orEmpty()
        files.drop(3).forEach { f -> if (f != keepFile) runCatching { f.delete() } }
    }

    private suspend fun prepareAudioExtractor(
        context: Context,
        track: Track,
        onDownloadProgress: suspend (Float) -> Unit,
    ): Triple<MediaExtractor, Int, MediaFormat>? {
        if (track.source == TrackSource.LOCAL && !track.localUri.isNullOrBlank()) {
            withContext(Dispatchers.Main) { onDownloadProgress(1f) }
            return runCatching {
                val extractor = MediaExtractor()
                extractor.setDataSource(context, Uri.parse(track.localUri), null)
                val found = extractSupportedAudioTrack(extractor)
                if (found != null) {
                    Triple(extractor, found.first, found.second)
                } else {
                    extractor.release()
                    null
                }
            }.onFailure { Log.w(TAG, "Local audio extractor failed: ${it.message}") }.getOrNull()
        }

        // Tận dụng cache ổ đĩa cho bài vừa tải (xuất lại hoặc chỉnh đoạn cắt chỉ mất ~0.01s)
        val cacheDir = File(context.cacheDir, "export_audio_cache").apply { mkdirs() }
        val safeKey = track.id.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(48).ifBlank { "track" }
        val cachedFile = File(cacheDir, "$safeKey.mp4")
        if (cachedFile.exists() && cachedFile.length() > 8_192L) {
            val reused = runCatching {
                val extractor = MediaExtractor()
                extractor.setDataSource(cachedFile.absolutePath)
                val found = extractSupportedAudioTrack(extractor)
                if (found != null) {
                    cachedFile.setLastModified(System.currentTimeMillis())
                    Log.i(TAG, "Reused cached audio (${cachedFile.length()} bytes)")
                    Triple(extractor, found.first, found.second)
                } else {
                    extractor.release()
                    null
                }
            }.getOrNull()
            if (reused != null) {
                withContext(Dispatchers.Main) { onDownloadProgress(1f) }
                return reused
            }
        }

        val candidates: List<Pair<String, String>> = when {
            track.source == TrackSource.COMMUNITY && !track.localUri.isNullOrBlank() ->
                listOf(track.localUri to "Mozilla/5.0")
            else -> InnerTubeClient.resolveMp4AudioCandidates(track.id).map { it.url to it.userAgent }
        }
        if (candidates.isEmpty()) {
            Log.w(TAG, "No audio candidates resolved for track ${track.id}")
            return null
        }

        val tmpDownload = File(cacheDir, "$safeKey.part")
        for ((idx, pair) in candidates.withIndex()) {
            val (url, ua) = pair
            val ok = runCatching {
                val req = Request.Builder().url(url).header("User-Agent", ua).build()
                http.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        Log.w(TAG, "Audio candidate #$idx HTTP ${resp.code}")
                        return@runCatching false
                    }
                    val body = resp.body ?: return@runCatching false
                    val total = body.contentLength()
                    val buf = ByteArray(16 * 1024)
                    var readTotal = 0L
                    var lastReportMs = 0L
                    body.byteStream().use { input ->
                        FileOutputStream(tmpDownload).use { out ->
                            while (true) {
                                val n = input.read(buf)
                                if (n < 0) break
                                out.write(buf, 0, n)
                                readTotal += n
                                val nowMs = System.currentTimeMillis()
                                if (nowMs - lastReportMs >= 120L) {
                                    lastReportMs = nowMs
                                    val frac = if (total > 0L) (readTotal.toFloat() / total.toFloat()).coerceIn(0f, 0.98f)
                                    else (readTotal.toFloat() / (readTotal + 2_000_000f)).coerceIn(0f, 0.92f)
                                    withContext(Dispatchers.Main) { onDownloadProgress(frac) }
                                }
                            }
                        }
                    }
                    tmpDownload.length() > 1024L
                }
            }.onFailure { Log.w(TAG, "Audio candidate #$idx download error: ${it.message}") }.getOrDefault(false)

            if (!ok) continue

            if (cachedFile.exists()) cachedFile.delete()
            val readyFile = if (tmpDownload.renameTo(cachedFile)) cachedFile else tmpDownload
            pruneAudioCache(cacheDir, readyFile)

            val extracted = runCatching {
                val extractor = MediaExtractor()
                extractor.setDataSource(readyFile.absolutePath)
                val found = extractSupportedAudioTrack(extractor)
                if (found != null) {
                    Log.i(TAG, "Audio candidate #$idx ready (${readyFile.length()} bytes, mime=${found.second.getString(MediaFormat.KEY_MIME)})")
                    withContext(Dispatchers.Main) { onDownloadProgress(1f) }
                    Triple(extractor, found.first, found.second)
                } else {
                    extractor.release()
                    null
                }
            }.onFailure { Log.w(TAG, "Audio candidate #$idx MediaExtractor error: ${it.message}") }.getOrNull()

            if (extracted != null) return extracted
        }

        runCatching { tmpDownload.delete() }
        Log.w(TAG, "All ${candidates.size} audio candidates failed for track ${track.id}")
        return null
    }

    private fun loadCoverBitmap(url: String?): Bitmap? {
        if (url.isNullOrBlank() || !url.startsWith("http")) return null
        return runCatching {
            val req = Request.Builder().url(url).header("User-Agent", "Mozilla/5.0").build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val bytes = resp.body?.bytes() ?: return@use null
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        }.getOrNull()
    }

    private fun blendColor(a: Int, b: Int, fraction: Float): Int {
        val f = fraction.coerceIn(0f, 1f)
        val r = (Color.red(a) + (Color.red(b) - Color.red(a)) * f).toInt().coerceIn(0, 255)
        val g = (Color.green(a) + (Color.green(b) - Color.green(a)) * f).toInt().coerceIn(0, 255)
        val bl = (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, bl)
    }

    private fun lyricTargetAlpha(synced: Boolean, idx: Int, activeIdx: Int): Float {
        if (!synced) return 0.90f
        if (idx == activeIdx) return 1f
        val isPast = idx < activeIdx
        val dist = abs(idx - activeIdx)
        return when {
            isPast && dist == 1 -> 0.16f
            isPast -> 0.09f
            dist == 1 -> 0.34f
            dist == 2 -> 0.22f
            dist == 3 -> 0.16f
            else -> 0.11f
        }
    }

    private fun lyricTargetBlur(synced: Boolean, idx: Int, activeIdx: Int): Float {
        if (!synced || idx == activeIdx) return 0f
        val isPast = idx < activeIdx
        val dist = abs(idx - activeIdx)
        return when {
            isPast && dist == 1 -> 5.0f
            isPast -> 8.5f
            dist == 1 -> 4.0f
            dist == 2 -> 6.8f
            dist == 3 -> 9.2f
            else -> 11.2f
        }
    }

    private fun drawFrame(
        canvas: Canvas,
        w: Int,
        h: Int,
        track: Track,
        cover: Bitmap?,
        lines: List<LyricLine>,
        synced: Boolean,
        posMs: Long,
        smoothIdx: Float,
        activeIdx: Int,
        prevActiveIdx: Int,
        transProgress: Float,
        angleDeg: Float,
        lyricsOnLeft: Boolean,
        accentColor: Int,
    ) {
        val isPort = h > w
        val wf = w.toFloat()
        val hf = h.toFloat()

        // 1. Nền Liquid Glass đồng nhất 100% theo màu chủ đạo ảnh bìa như trong app
        val topBg = blendColor(Color.rgb(10, 22, 19), accentColor, 0.56f)
        val midBg = blendColor(Color.rgb(11, 16, 23), accentColor, 0.30f)
        val botBg = Color.rgb(5, 8, 13)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, hf,
                intArrayOf(topBg, midBg, botBg),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, wf, hf, bgPaint)

        // 2. Vị trí Đĩa nhạc (giữ nguyên kích thước vừa vặn) & Vùng Lyrics chuẩn theo SyncedLyricsPanel
        val vx: Float
        val vy: Float
        val vr: Float
        val lx: Float
        val lyTop: Float
        val lyBot: Float
        val lMaxW: Float
        if (isPort) {
            vx = wf * 0.50f; vy = hf * 0.31f; vr = 268f
            lx = wf * 0.50f; lyTop = hf * 0.54f; lyBot = hf * 0.92f; lMaxW = wf - 124f
        } else {
            vx = if (lyricsOnLeft) wf * 0.72f else wf * 0.28f
            vy = hf * 0.46f
            vr = 290f
            lx = if (lyricsOnLeft) wf * 0.28f else wf * 0.72f
            lyTop = hf * 0.08f; lyBot = hf * 0.92f; lMaxW = wf * 0.44f
        }

        // 3. Đĩa Vinyl xoay sắc nét
        canvas.save()
        canvas.translate(vx, vy)
        canvas.rotate(angleDeg)

        val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                0f, 0f, vr,
                intArrayOf(
                    Color.rgb(21, 23, 29),
                    Color.rgb(10, 11, 15),
                    Color.rgb(26, 30, 38),
                    Color.argb(140, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)),
                ),
                floatArrayOf(0f, 0.70f, 0.96f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(0f, 0f, vr, discPaint)

        val groovePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
            color = Color.argb(20, 255, 255, 255)
        }
        listOf(0.88f, 0.78f, 0.68f).forEach { frac ->
            canvas.drawCircle(0f, 0f, vr * frac, groovePaint)
        }

        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -vr, -vr, vr, vr,
                intArrayOf(Color.argb(24, 255, 255, 255), Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(20, 255, 255, 255)),
                floatArrayOf(0f, 0.44f, 0.56f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(0f, 0f, vr, sheenPaint)

        val cr = vr * 0.58f
        canvas.save()
        val clipPath = Path().apply { addCircle(0f, 0f, cr, Path.Direction.CW) }
        canvas.clipPath(clipPath)
        if (cover != null) {
            val scale = max((cr * 2f) / cover.width, (cr * 2f) / cover.height)
            val dw = cover.width * scale
            val dh = cover.height * scale
            canvas.drawBitmap(cover, null, RectF(-dw / 2f, -dh / 2f, dw / 2f, dh / 2f), Paint(Paint.FILTER_BITMAP_FLAG))
        } else {
            canvas.drawCircle(0f, 0f, cr, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(27, 32, 41) })
        }
        canvas.restore()

        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = Color.argb(68, 255, 255, 255)
        }
        canvas.drawCircle(0f, 0f, cr, rimPaint)
        canvas.drawCircle(0f, 0f, vr - 1.5f, Paint(rimPaint).apply { strokeWidth = 3f; color = Color.argb(46, 255, 255, 255) })
        canvas.drawCircle(0f, 0f, vr * 0.10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(8, 9, 12) })
        canvas.drawCircle(0f, 0f, vr * 0.10f, Paint(rimPaint).apply { strokeWidth = 3f; color = Color.argb(90, 255, 255, 255) })
        canvas.restore()

        // Tên bài hát + Nghệ sĩ tinh gọn dưới đĩa
        val metaY = vy + vr + if (isPort) 74f else 66f
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(242, 244, 246, 250)
            textSize = if (isPort) 38f else 31f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val artistPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(210, 154, 162, 180)
            textSize = if (isPort) 25f else 21f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val titleShow = if (track.title.length > 34) track.title.take(33) + "…" else track.title
        val artistShow = if (track.artist.length > 40) track.artist.take(39) + "…" else track.artist
        canvas.drawText(titleShow, vx, metaY, titlePaint)
        canvas.drawText(artistShow, vx, metaY + if (isPort) 42f else 34f, artistPaint)

        // 4. Lời bài hát đồng bộ giống 100% SyncedLyricsPanel:
        //    - Neo dòng đang hát ở ~34% từ trên xuống, cuộn Apple-ease (720ms)
        //    - Dòng đang hát phóng 1.04x ExtraBold + ánh sáng lướt ngang mượt từng ký tự (alpha 0.36 → 1.0)
        //    - Dòng trước/sau mờ dần theo khoảng cách + hiệu ứng độ sâu BlurMaskFilter
        val anchorY = lyTop + (lyBot - lyTop) * if (isPort) 0.38f else 0.34f
        val lineGap = if (isPort) 128f else 124f
        val activeBaseSize = if (isPort) 52f else 54f
        val inactiveBaseSize = if (isPort) 46f else 48f
        val extraBoldFace = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Typeface.create(Typeface.SANS_SERIF, 800, false)
        } else {
            Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val boldFace = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)

        canvas.save()
        canvas.clipRect(lx - lMaxW / 2f - 48f, lyTop, lx + lMaxW / 2f + 48f, lyBot)

        if (lines.isEmpty()) {
            val emptyP = Paint(artistPaint).apply { textSize = 32f; alpha = 150 }
            canvas.drawText("Chưa có lời bài hát", lx, (lyTop + lyBot) / 2f, emptyP)
        } else {
            val startIdx = max(0, activeIdx - 3)
            val endIdx = min(lines.lastIndex, activeIdx + 5)
            for (i in startIdx..endIdx) {
                val distF = i - smoothIdx
                val y = anchorY + distF * lineGap
                if (y < lyTop - 110f || y > lyBot + 110f) continue

                val isAct = !synced || i == activeIdx
                val fromAlpha = lyricTargetAlpha(synced, i, prevActiveIdx)
                val toAlpha = lyricTargetAlpha(synced, i, activeIdx)
                val curAlpha = fromAlpha + (toAlpha - fromAlpha) * transProgress

                val fromBlur = lyricTargetBlur(synced, i, prevActiveIdx)
                val toBlur = lyricTargetBlur(synced, i, activeIdx)
                val curBlur = fromBlur + (toBlur - fromBlur) * transProgress

                val fromScale = if (synced && i == prevActiveIdx) 1.04f else 0.97f
                val toScale = if (synced && isAct) 1.04f else 0.97f
                val curScale = fromScale + (toScale - fromScale) * transProgress

                val baseSize = if (isAct) activeBaseSize else inactiveBaseSize
                val fSize = baseSize * curScale
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = fSize
                    typeface = if (isAct) extraBoldFace else boldFace
                    textAlign = Paint.Align.CENTER
                }

                val text = lines[i].text
                val wrapped = wrapText(text, p, lMaxW).take(2)
                val lh = fSize * 1.34f
                val y0 = y - ((wrapped.size - 1) * lh) / 2f + fSize * 0.34f

                if (synced && isAct) {
                    // Ánh sáng lướt ngang liên tục từng ký tự (dải mềm ~5.5 ký tự) giống buildContinuousSweepLine
                    val nextStart = lines.getOrNull(i + 1)?.timeMs ?: (lines[i].timeMs + 4200L)
                    val lineDurMs = (nextStart - lines[i].timeMs).coerceIn(1400L, 7500L)
                    val sweepProg = ((posMs - lines[i].timeMs).toFloat() / (lineDurMs * 0.90f)).coerceIn(0f, 1f)
                    val totalChars = wrapped.sumOf { it.length }.coerceAtLeast(1)
                    var charCursor = 0
                    wrapped.forEachIndexed { wi, wl ->
                        val subStart = charCursor.toFloat() / totalChars.toFloat()
                        val subEnd = (charCursor + wl.length).toFloat() / totalChars.toFloat()
                        charCursor += wl.length
                        val subSpan = (subEnd - subStart).coerceAtLeast(0.01f)
                        val subProg = ((sweepProg - subStart) / subSpan).coerceIn(0f, 1f)
                        val tw = p.measureText(wl).coerceAtLeast(1f)
                        val leftX = lx - tw / 2f
                        val rightX = lx + tw / 2f
                        val featherPx = (tw * (5.5f / wl.length.coerceAtLeast(6).toFloat())).coerceAtLeast(24f)
                        val headX = leftX + subProg * (tw + featherPx)
                        val brightStop = ((headX - featherPx - leftX) / tw).coerceIn(0f, 1f)
                        val dimStop = ((headX - leftX) / tw).coerceIn(brightStop, 1f)
                        val brightCol = Color.argb(255, 255, 255, 255)
                        val dimCol = Color.argb(92, 255, 255, 255)
                        p.shader = LinearGradient(
                            leftX, 0f, rightX, 0f,
                            intArrayOf(brightCol, brightCol, dimCol, dimCol),
                            floatArrayOf(0f, brightStop, dimStop, 1f),
                            Shader.TileMode.CLAMP,
                        )
                        canvas.drawText(wl, lx, y0 + wi * lh, p)
                    }
                    p.shader = null
                } else {
                    p.color = Color.argb((curAlpha.coerceIn(0f, 1f) * 255f).toInt(), 255, 255, 255)
                    if (curBlur > 0.6f) {
                        p.maskFilter = BlurMaskFilter(curBlur, BlurMaskFilter.Blur.NORMAL)
                    }
                    wrapped.forEachIndexed { wi, wl ->
                        canvas.drawText(wl, lx, y0 + wi * lh, p)
                    }
                    p.maskFilter = null
                }
            }
        }
        canvas.restore()

        // Lớp mờ dịu ở mép trên & dưới vùng lyrics (giống lyricsTopBg / lyricsBotBg trong app)
        val fadeH = (lyBot - lyTop) * 0.14f
        val topMaskCol = blendColor(topBg, midBg, (lyTop / hf).coerceIn(0f, 1f))
        val botMaskCol = blendColor(midBg, botBg, ((lyBot / hf - 0.52f) / 0.48f).coerceIn(0f, 1f))
        val maskLeft = lx - lMaxW / 2f - 48f
        val maskRight = lx + lMaxW / 2f + 48f
        canvas.drawRect(
            maskLeft, lyTop, maskRight, lyTop + fadeH,
            Paint().apply {
                shader = LinearGradient(0f, lyTop, 0f, lyTop + fadeH, topMaskCol, Color.TRANSPARENT, Shader.TileMode.CLAMP)
            },
        )
        canvas.drawRect(
            maskLeft, lyBot - fadeH, maskRight, lyBot,
            Paint().apply {
                shader = LinearGradient(0f, lyBot - fadeH, 0f, lyBot, Color.TRANSPARENT, botMaskCol, Shader.TileMode.CLAMP)
            },
        )
    }

    private fun wrapText(text: String, paint: Paint, maxW: Float): List<String> {
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return listOf("")
        val out = mutableListOf<String>()
        var cur = ""
        for (w in words) {
            val cand = if (cur.isEmpty()) w else "$cur $w"
            if (paint.measureText(cand) > maxW && cur.isNotEmpty()) {
                out.add(cur)
                cur = w
            } else {
                cur = cand
            }
        }
        if (cur.isNotEmpty()) out.add(cur)
        return out
    }

    private fun savePngToGallery(context: Context, bmp: Bitmap, filename: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Tecymisut")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Không tạo được mục lưu ảnh trong Album")
            resolver.openOutputStream(uri)?.use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: error("Không mở được luồng ghi ảnh")
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return "Pictures/Tecymisut/$filename"
        }
        @Suppress("DEPRECATION")
        val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Tecymisut").apply { mkdirs() }
        val file = File(dir, filename)
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file.absolutePath
    }

    private fun saveMp4ToGallery(context: Context, srcFile: File, filename: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, filename)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/Tecymisut")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Không tạo được mục lưu video trong Album")
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(srcFile).use { it.copyTo(out) }
            } ?: error("Không mở được luồng ghi video")
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return "Movies/Tecymisut/$filename"
        }
        @Suppress("DEPRECATION")
        val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "Tecymisut").apply { mkdirs() }
        val dst = File(dir, filename)
        srcFile.copyTo(dst, overwrite = true)
        return dst.absolutePath
    }
}

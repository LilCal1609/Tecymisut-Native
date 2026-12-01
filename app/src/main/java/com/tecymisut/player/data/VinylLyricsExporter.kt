package com.tecymisut.player.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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

    suspend fun exportSnapshotPng(
        context: Context,
        track: Track,
        lyrics: LyricsData?,
        positionMs: Long,
        offsetMs: Long,
        aspect: ExportAspect,
        lyricsOnLeft: Boolean,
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
                angleDeg = ((positionMs % 14_000L) / 14_000f) * 360f,
                lyricsOnLeft = lyricsOnLeft,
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
        onProgress: (Float) -> Unit,
    ): Result<VideoExportResult> = withContext(Dispatchers.Default) {
        runCatching {
            val fps = 60
            val w = aspect.width
            val h = aspect.height
            val safeDurSec = durationSec.coerceIn(3, 30)
            val totalFrames = safeDurSec * fps
            val durationUs = safeDurSec * 1_000_000L
            val cover = withContext(Dispatchers.IO) { loadCoverBitmap(track.thumbUrl) }
            val tempFile = File(context.cacheDir, "export_tmp_${System.currentTimeMillis()}.mp4")
            val tempAudioFile = File(context.cacheDir, "export_aud_${System.currentTimeMillis()}.mp4")
            val lines = lyrics?.lines.orEmpty()
            val synced = lyrics?.synced == true

            // 1. Chuẩn bị nguồn âm thanh gốc (AAC/MP4 hoặc nhạc trên máy) để ghép trực tiếp vào MP4
            withContext(Dispatchers.Main) { onProgress(0.04f) }
            var audioExtractor: MediaExtractor? = null
            var audioFormat: MediaFormat? = null
            var audioSourceIndex = -1
            withContext(Dispatchers.IO) {
                val prepared = prepareAudioExtractor(context, track, tempAudioFile)
                if (prepared != null) {
                    audioExtractor = prepared.first
                    audioSourceIndex = prepared.second
                    audioFormat = prepared.third
                }
            }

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

                var smoothIdx = if (synced) activeLyricIndex(lines, startPosMs + offsetMs).coerceAtLeast(0).toFloat() else 0f
                val dt = 1f / fps

                for (f in 0 until totalFrames) {
                    coroutineContext.ensureActive()
                    val posMs = startPosMs + (f * 1000L) / fps
                    val act = if (synced) activeLyricIndex(lines, posMs + offsetMs).coerceAtLeast(0) else 0
                    smoothIdx += (act - smoothIdx) * min(1f, dt * 8.5f)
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
                            posMs = posMs + offsetMs,
                            smoothIdx = smoothIdx,
                            angleDeg = angleDeg,
                            lyricsOnLeft = lyricsOnLeft,
                        )
                    } finally {
                        inputSurface.unlockCanvasAndPost(canvas)
                    }
                    drain(endOfStream = false)
                    if (f % 12 == 0 || f == totalFrames - 1) {
                        val prog = 0.08f + ((f + 1).toFloat() / totalFrames.toFloat()) * 0.84f
                        withContext(Dispatchers.Main) { onProgress(prog) }
                    }
                }
                drain(endOfStream = true)
                inputSurface.release()

                // 2. Ghép đoạn âm thanh gốc (startPosMs .. startPosMs + durationSec) khớp 100% thời lượng vào MP4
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
                withContext(Dispatchers.Main) { onProgress(0.98f) }
            } finally {
                runCatching { codec.stop() }
                runCatching { codec.release() }
                if (muxerStarted) runCatching { muxer?.stop() }
                runCatching { muxer?.release() }
                runCatching { audioExtractor?.release() }
                cover?.recycle()
                runCatching { tempAudioFile.delete() }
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

    private suspend fun prepareAudioExtractor(
        context: Context,
        track: Track,
        tempAudioFile: File,
    ): Triple<MediaExtractor, Int, MediaFormat>? {
        if (track.source == TrackSource.LOCAL && !track.localUri.isNullOrBlank()) {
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

        val candidates: List<Pair<String, String>> = when {
            track.source == TrackSource.COMMUNITY && !track.localUri.isNullOrBlank() ->
                listOf(track.localUri to "Mozilla/5.0")
            else -> InnerTubeClient.resolveMp4AudioCandidates(track.id).map { it.url to it.userAgent }
        }
        if (candidates.isEmpty()) {
            Log.w(TAG, "No audio candidates resolved for track ${track.id}")
            return null
        }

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
                    FileOutputStream(tempAudioFile).use { out -> body.byteStream().copyTo(out) }
                    tempAudioFile.length() > 1024L
                }
            }.onFailure { Log.w(TAG, "Audio candidate #$idx download error: ${it.message}") }.getOrDefault(false)

            if (!ok) continue

            val extracted = runCatching {
                val extractor = MediaExtractor()
                extractor.setDataSource(tempAudioFile.absolutePath)
                val found = extractSupportedAudioTrack(extractor)
                if (found != null) {
                    Log.i(TAG, "Audio candidate #$idx ready (${tempAudioFile.length()} bytes, mime=${found.second.getString(MediaFormat.KEY_MIME)})")
                    Triple(extractor, found.first, found.second)
                } else {
                    extractor.release()
                    null
                }
            }.onFailure { Log.w(TAG, "Audio candidate #$idx MediaExtractor error: ${it.message}") }.getOrNull()

            if (extracted != null) return extracted
        }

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
        angleDeg: Float,
        lyricsOnLeft: Boolean,
    ) {
        val isPort = h > w
        val wf = w.toFloat()
        val hf = h.toFloat()

        // 1. Nền Liquid Glass xám đen mịn (không vệt cắt, không thanh trạng thái)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                wf * 0.35f, hf * 0.30f, max(wf, hf) * 0.85f,
                intArrayOf(Color.rgb(28, 36, 48), Color.rgb(13, 16, 22), Color.rgb(7, 8, 11)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, wf, hf, bgPaint)

        // 2. Vị trí Đĩa nhạc & Lyrics
        val vx: Float
        val vy: Float
        val vr: Float
        val lx: Float
        val lyTop: Float
        val lyBot: Float
        val lMaxW: Float
        if (isPort) {
            vx = wf * 0.50f; vy = hf * 0.31f; vr = 268f
            lx = wf * 0.50f; lyTop = hf * 0.56f; lyBot = hf * 0.90f; lMaxW = wf - 128f
        } else {
            vx = if (lyricsOnLeft) wf * 0.72f else wf * 0.28f
            vy = hf * 0.46f
            vr = 290f
            lx = if (lyricsOnLeft) wf * 0.28f else wf * 0.72f
            lyTop = hf * 0.10f; lyBot = hf * 0.90f; lMaxW = wf * 0.43f
        }

        // 3. Đĩa Vinyl xoay sắc nét
        canvas.save()
        canvas.translate(vx, vy)
        canvas.rotate(angleDeg)

        val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(17, 20, 26) }
        canvas.drawCircle(0f, 0f, vr, discPaint)

        val groovePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            color = Color.argb(14, 255, 255, 255)
        }
        var rr = vr * 0.62f
        while (rr < vr - 4f) {
            canvas.drawCircle(0f, 0f, rr, groovePaint)
            rr += 8f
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

        val cr = vr * 0.56f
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
        canvas.drawCircle(0f, 0f, vr * 0.10f, Paint(rimPaint).apply { strokeWidth = 3f; color = Color.argb(75, 255, 255, 255) })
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

        // 4. Lời bài hát đồng bộ phát sáng
        val act = if (synced) activeLyricIndex(lines, posMs).coerceAtLeast(0) else 0
        val centerY = (lyTop + lyBot) / 2f
        val lineGap = if (isPort) 114f else 108f

        canvas.save()
        canvas.clipRect(lx - lMaxW / 2f - 40f, lyTop, lx + lMaxW / 2f + 40f, lyBot)

        if (lines.isEmpty()) {
            val emptyP = Paint(artistPaint).apply { textSize = 32f; alpha = 150 }
            canvas.drawText("Chưa có lời bài hát", lx, centerY, emptyP)
        } else {
            val startIdx = max(0, act - 4)
            val endIdx = min(lines.lastIndex, act + 4)
            for (i in startIdx..endIdx) {
                val dist = i - smoothIdx
                val y = centerY + dist * lineGap
                if (y < lyTop - 90f || y > lyBot + 90f) continue
                val isAct = i == act
                val alpha = if (isAct) 255 else (max(0.14f, 0.42f - abs(dist) * 0.10f) * 255f).toInt()
                val fSize = if (isAct) (if (isPort) 48f else 50f) else (if (isPort) 34f else 35f)
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(alpha, 255, 255, 255)
                    textSize = fSize
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                    if (isAct) setShadowLayer(22f, 0f, 0f, Color.argb(110, 255, 255, 255))
                }
                val wrapped = wrapText(lines[i].text, p, lMaxW).take(2)
                val lh = fSize * 1.24f
                val y0 = y - ((wrapped.size - 1) * lh) / 2f + fSize * 0.34f
                wrapped.forEachIndexed { wi, wl ->
                    canvas.drawText(wl, lx, y0 + wi * lh, p)
                }
            }
        }
        canvas.restore()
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

package com.tecymisut.player.player

import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.SystemClock
import androidx.compose.ui.graphics.Color
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.palette.graphics.Palette
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.LyricsClient
import com.tecymisut.player.data.SocialClient
import com.tecymisut.player.model.LyricsData
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

enum class RepeatMode { OFF, ALL, ONE }
enum class QueueOrigin { AUTO_RADIO, PLAYLIST, LIKED, ALBUM }

data class PlaybackUiState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val shuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val accentTint: Color = Color(0xFF1D352B),
    val audioBadge: String? = null,
    val sleepTimerEndMs: Long? = null,
    val error: String? = null,
)

data class PlaybackProgress(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
)

data class LyricsUiState(
    val trackId: String? = null,
    val loading: Boolean = false,
    val data: LyricsData? = null,
)

class PlayerController(
    private val context: Context,
    private val libraryStore: LibraryStore,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val imageLoader = ImageLoader(context)

    private val _uiState = MutableStateFlow(PlaybackUiState())
    val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

    // Tách riêng progress Flow để thanh tiến trình không làm vẽ lại Home/Search/Library/Profile
    private val _progress = MutableStateFlow(PlaybackProgress())
    val progress: StateFlow<PlaybackProgress> = _progress.asStateFlow()

    private val _lyrics = MutableStateFlow(LyricsUiState())
    val lyrics: StateFlow<LyricsUiState> = _lyrics.asStateFlow()

    private var controller: MediaController? = null
    private var loadJob: Job? = null
    private var tintJob: Job? = null
    private var lyricsJob: Job? = null
    private var prefetchJob: Job? = null
    private var progressJob: Job? = null
    private var sleepJob: Job? = null
    private var autoplayJob: Job? = null
    private var queueOrigin: QueueOrigin = QueueOrigin.AUTO_RADIO

    // Theo dõi thời gian nghe thật của bài đang phát để ghi vào thống kê / Recap
    private var trackedSong: Track? = null
    private var trackedDurationMs: Long = 0L
    private var accumulatedListenMs: Long = 0L
    private var playingSinceMs: Long = 0L
    private var completedCurrentRun: Boolean = false

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) {
                playingSinceMs = SystemClock.elapsedRealtime()
                startProgressLoop()
            } else {
                accumulateElapsed()
                stopProgressLoop()
            }
            _uiState.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(state: Int) {
            when (state) {
                Player.STATE_BUFFERING -> _uiState.update { it.copy(isBuffering = true) }
                Player.STATE_READY -> {
                    _uiState.update { it.copy(isBuffering = false, error = null) }
                    syncProgressOnce()
                    prefetchNextTrack()
                }
                Player.STATE_ENDED -> {
                    flushListenSession(endedNaturally = true)
                    _uiState.update { it.copy(isBuffering = false) }
                    handleTrackEnded()
                }
                Player.STATE_IDLE -> _uiState.update { it.copy(isBuffering = false) }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _uiState.value.currentTrack?.let { t ->
                if (t.source == TrackSource.YOUTUBE) InnerTubeClient.invalidateCachedStream(t.id)
            }
            _uiState.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    error = "Không phát được bài này (${error.errorCodeName})",
                )
            }
        }
    }

    init {
        scope.launch { ensureController() }
        NotificationActionBridge.onToggleLike = {
            scope.launch {
                _uiState.value.currentTrack?.let { t ->
                    libraryStore.toggleLike(t)
                    syncNotificationButtons()
                }
            }
        }
        NotificationActionBridge.onCycleRepeat = {
            scope.launch { cycleRepeatMode() }
        }
    }

    fun syncNotificationButtons() {
        val cur = _uiState.value.currentTrack
        val liked = cur != null && cur.id in libraryStore.state.value.likedIds
        NotificationActionBridge.onUpdateCustomLayout?.invoke(liked, _uiState.value.repeatMode)
    }

    private suspend fun ensureController(): MediaController? {
        controller?.let { return it }
        return try {
            val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
            val c = MediaController.Builder(context, token).buildAsync().await()
            c.addListener(listener)
            controller = c
            c
        } catch (_: Exception) {
            null
        }
    }

    fun playTrack(track: Track, list: List<Track> = listOf(track), origin: QueueOrigin = QueueOrigin.AUTO_RADIO) {
        flushListenSession()
        queueOrigin = origin
        val disliked = libraryStore.state.value.dislikedIds
        val filtered = list.filter { it.id == track.id || it.id !in disliked }
        val queue = if (filtered.any { it.id == track.id }) filtered else listOf(track) + filtered
        val idx = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        activateTrack(track, queue, idx)
    }

    fun playAtIndex(index: Int) {
        val q = _uiState.value.queue
        if (index !in q.indices) return
        flushListenSession()
        activateTrack(q[index], q, index)
    }

    private fun activateTrack(track: Track, queue: List<Track>, index: Int) {
        trackedSong = track
        trackedDurationMs = track.durationSec * 1000L
        accumulatedListenMs = 0L
        playingSinceMs = 0L
        completedCurrentRun = false

        _uiState.update {
            it.copy(
                queue = queue,
                currentIndex = index,
                currentTrack = track,
                isBuffering = true,
                error = null,
            )
        }
        _progress.value = PlaybackProgress(0L, track.durationSec * 1000L)
        extractCoverTint(track.highResThumb(256))
        loadLyricsFor(track)
        libraryStore.recordPlay(track)
        syncNotificationButtons()
        startLoading(track)
    }

    fun togglePlayPause() {
        val c = controller
        val cur = _uiState.value.currentTrack ?: return
        if (c == null || c.mediaItemCount == 0 || _uiState.value.error != null) {
            _uiState.update { it.copy(isBuffering = true, error = null) }
            startLoading(cur)
            return
        }
        if (c.isPlaying) c.pause() else c.play()
    }

    fun dislikeTrack(track: Track) {
        val nowDisliked = libraryStore.toggleDislike(track)
        if (!nowDisliked) return

        val st = _uiState.value
        val newQueue = st.queue.filterNot { it.id == track.id }
        if (st.currentTrack?.id == track.id) {
            flushListenSession()
            if (newQueue.isEmpty()) {
                controller?.stop()
                _uiState.update {
                    it.copy(
                        currentTrack = null,
                        queue = emptyList(),
                        currentIndex = -1,
                        isPlaying = false,
                        isBuffering = false,
                    )
                }
            } else {
                val nextIdx = st.currentIndex.coerceIn(0, newQueue.lastIndex)
                activateTrack(newQueue[nextIdx], newQueue, nextIdx)
            }
        } else {
            val newIdx = st.currentTrack?.let { cur -> newQueue.indexOfFirst { it.id == cur.id } } ?: -1
            _uiState.update { it.copy(queue = newQueue, currentIndex = newIdx) }
        }
    }

    fun next() {
        val st = _uiState.value
        val disliked = libraryStore.state.value.dislikedIds
        val candidates = st.queue.indices.filter { st.queue[it].id !in disliked }
        if (candidates.isEmpty()) return
        val nextIdx = if (st.shuffle && candidates.size > 1) {
            val others = candidates.filter { it != st.currentIndex }
            others[Random.nextInt(others.size)]
        } else {
            candidates.firstOrNull { it > st.currentIndex } ?: candidates.first()
        }
        playAtIndex(nextIdx)
    }

    fun previous() {
        val c = controller
        if (c != null && c.currentPosition > 3_500L) {
            c.seekTo(0L)
            syncProgressOnce()
            return
        }
        val st = _uiState.value
        val disliked = libraryStore.state.value.dislikedIds
        val candidates = st.queue.indices.filter { st.queue[it].id !in disliked }
        if (candidates.isEmpty()) return
        val prevIdx = candidates.lastOrNull { it < st.currentIndex } ?: candidates.last()
        playAtIndex(prevIdx)
    }

    fun seekTo(positionMs: Long) {
        val c = controller ?: return
        val clamped = positionMs.coerceAtLeast(0L)
        c.seekTo(clamped)
        _progress.update { it.copy(positionMs = clamped) }
    }

    fun toggleShuffle() {
        _uiState.update { it.copy(shuffle = !it.shuffle) }
    }

    fun cycleRepeatMode() {
        _uiState.update { st ->
            val next = when (st.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            st.copy(repeatMode = next)
        }
        syncNotificationButtons()
    }

    /** Hẹn giờ tắt nhạc kiểu gọn nhẹ (null = huỷ hẹn giờ). */
    fun setSleepTimerMinutes(minutes: Int?) {
        sleepJob?.cancel()
        sleepJob = null
        if (minutes == null || minutes <= 0) {
            _uiState.update { it.copy(sleepTimerEndMs = null) }
            return
        }
        val durationMs = minutes * 60_000L
        val endAt = System.currentTimeMillis() + durationMs
        _uiState.update { it.copy(sleepTimerEndMs = endAt) }
        sleepJob = scope.launch {
            delay(durationMs)
            controller?.pause()
            _uiState.update { it.copy(sleepTimerEndMs = null) }
        }
    }

    private fun handleTrackEnded() {
        val st = _uiState.value
        val cur = st.currentTrack ?: return
        when (st.repeatMode) {
            RepeatMode.ONE -> {
                trackedSong = cur
                accumulatedListenMs = 0L
                completedCurrentRun = false
                controller?.seekTo(0L)
                controller?.play()
            }
            RepeatMode.ALL -> next()
            RepeatMode.OFF -> {
                val disliked = libraryStore.state.value.dislikedIds
                val remaining = st.queue.indices.filter { it > st.currentIndex && st.queue[it].id !in disliked }
                // Nếu đang phát trong Playlist / Yêu thích / Album → nối tiếp đúng thứ tự danh sách
                if (queueOrigin != QueueOrigin.AUTO_RADIO && remaining.isNotEmpty()) {
                    playAtIndex(if (st.shuffle) remaining.random() else remaining.first())
                    return
                }
                // Nếu đang phát nhạc lẻ/trang chủ: ưu tiên bài kế tiếp cùng hệ nhạc Việt (nếu bài vừa xong là nhạc Việt)
                val curIsVn = InnerTubeClient.isVietnameseTrack(cur.title, cur.artist)
                val matchingNext = if (curIsVn) {
                    remaining.firstOrNull { InnerTubeClient.isVietnameseTrack(st.queue[it].title, st.queue[it].artist) }
                } else remaining.firstOrNull()

                if (matchingNext != null) {
                    playAtIndex(matchingNext)
                } else {
                    // Tự động tìm & phát bài tiếp theo cùng gu (nhạc Việt → nhạc Việt) thay vì đứng im tạm dừng!
                    autoplayJob?.cancel()
                    autoplayJob = scope.launch {
                        val recentIds = libraryStore.state.value.recent.take(15).mapTo(HashSet()) { it.id }
                        val more = InnerTubeClient.findAutoplayNext(cur, recentIds, disliked)
                        if (more.isNotEmpty()) {
                            val mergedQueue = (st.queue + more).distinctBy { it.id }
                            val firstNew = more.first()
                            val idx = mergedQueue.indexOfFirst { it.id == firstNew.id }.coerceAtLeast(0)
                            activateTrack(firstNew, mergedQueue, idx)
                        } else if (remaining.isNotEmpty()) {
                            playAtIndex(remaining.first())
                        }
                    }
                }
            }
        }
    }

    private fun accumulateElapsed() {
        if (playingSinceMs > 0L) {
            val delta = (SystemClock.elapsedRealtime() - playingSinceMs).coerceIn(0L, 60_000L)
            accumulatedListenMs += delta
            playingSinceMs = 0L
        }
    }

    private fun flushListenSession(endedNaturally: Boolean = false) {
        accumulateElapsed()
        val song = trackedSong
        val secs = (accumulatedListenMs / 1000L).toInt()
        accumulatedListenMs = 0L
        if (song == null) return
        val durSec = (trackedDurationMs / 1000L).toInt().takeIf { it > 0 } ?: song.durationSec
        val completed = !completedCurrentRun && (
            (endedNaturally && (durSec < 15 || secs >= (durSec * 0.5).toInt())) ||
                (durSec >= 15 && secs >= (durSec * 0.85).toInt())
            )
        if (completed) {
            completedCurrentRun = true
            if (song.source == TrackSource.COMMUNITY) {
                scope.launch { SocialClient.incrementCommunityPlay(song.id) }
            }
        }
        if (completed || secs >= 5) {
            libraryStore.recordListen(song, secs, completed)
        }
    }

    private fun startLoading(track: Track) {
        loadJob?.cancel()
        loadJob = scope.launch {
            val c = ensureController() ?: run {
                _uiState.update { it.copy(isBuffering = false, error = "Không kết nối được trình phát nền") }
                return@launch
            }
            try {
                var isHls = false
                var badge = "LOCAL"
                val mediaUri = when (track.source) {
                    TrackSource.LOCAL -> Uri.parse(track.localUri ?: error("Thiếu đường dẫn tệp nhạc"))
                    TrackSource.COMMUNITY -> {
                        badge = if (track.artist.contains("Beat", ignoreCase = true)) "BEAT" else "COMM"
                        Uri.parse(track.localUri ?: error("Thiếu liên kết phát nhạc cộng đồng"))
                    }
                    TrackSource.YOUTUBE -> {
                        val stream = InnerTubeClient.resolveStream(track.id)
                        isHls = stream.isHls
                        badge = when {
                            stream.isHls -> "HLS"
                            stream.mimeType.contains("webm", ignoreCase = true) ||
                                stream.mimeType.contains("opus", ignoreCase = true) -> "OPUS"
                            stream.mimeType.contains("mp4", ignoreCase = true) ||
                                stream.mimeType.contains("m4a", ignoreCase = true) -> "AAC"
                            else -> "HQ"
                        }
                        StreamHeaderRegistry.register(stream.url, stream.userAgent)
                        Uri.parse(stream.url)
                    }
                }
                _uiState.update { it.copy(audioBadge = badge) }
                val metadata = MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .apply {
                        track.highResThumb(544)?.let { setArtworkUri(Uri.parse(it)) }
                    }
                    .build()
                val itemBuilder = MediaItem.Builder()
                    .setMediaId(track.id)
                    .setUri(mediaUri)
                    .setMediaMetadata(metadata)
                if (isHls) {
                    itemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
                }

                c.setMediaItem(itemBuilder.build())
                c.prepare()
                c.play()
            } catch (e: Exception) {
                if (track.source == TrackSource.YOUTUBE) {
                    InnerTubeClient.invalidateCachedStream(track.id)
                }
                _uiState.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = false,
                        error = e.message ?: "Lỗi tải bài hát",
                    )
                }
            }
        }
    }

    private fun loadLyricsFor(track: Track) {
        lyricsJob?.cancel()
        _lyrics.value = LyricsUiState(trackId = track.id, loading = true, data = null)
        lyricsJob = scope.launch {
            val result = LyricsClient.fetchLyrics(track)
            if (_uiState.value.currentTrack?.id == track.id) {
                _lyrics.value = LyricsUiState(trackId = track.id, loading = false, data = result)
            }
        }
    }

    private fun prefetchNextTrack() {
        val st = _uiState.value
        val disliked = libraryStore.state.value.dislikedIds
        val nextTrack = st.queue.drop(st.currentIndex + 1).firstOrNull { it.id !in disliked } ?: return
        if (nextTrack.source != TrackSource.YOUTUBE) return
        prefetchJob?.cancel()
        prefetchJob = scope.launch(Dispatchers.IO) {
            runCatching { InnerTubeClient.resolveStream(nextTrack.id) }
        }
    }

    private fun extractCoverTint(url: String?) {
        tintJob?.cancel()
        if (url.isNullOrBlank()) {
            _uiState.update { it.copy(accentTint = Color(0xFF1D352B)) }
            return
        }
        tintJob = scope.launch(Dispatchers.IO) {
            try {
                val req = ImageRequest.Builder(context)
                    .data(url)
                    .size(96, 96)
                    .allowHardware(false)
                    .build()
                val res = imageLoader.execute(req) as? SuccessResult ?: return@launch
                val bmp = (res.drawable as? BitmapDrawable)?.bitmap ?: return@launch
                val palette = Palette.from(bmp).maximumColorCount(8).generate()
                val rgb = palette.getDarkVibrantColor(
                    palette.getVibrantColor(
                        palette.getDominantColor(0xFF1D352B.toInt())
                    )
                )
                withContext(Dispatchers.Main.immediate) {
                    _uiState.update { it.copy(accentTint = Color(rgb)) }
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun startProgressLoop() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (isActive) {
                syncProgressOnce()
                // Cộng dồn thời gian nghe liên tục để dù app bị tắt đột ngột vẫn không mất thống kê
                val now = SystemClock.elapsedRealtime()
                if (playingSinceMs > 0L) {
                    accumulatedListenMs += (now - playingSinceMs).coerceIn(0L, 2_000L)
                    playingSinceMs = now
                }
                delay(400L)
            }
        }
    }

    private fun stopProgressLoop() {
        progressJob?.cancel()
        progressJob = null
        syncProgressOnce()
    }

    private fun syncProgressOnce() {
        val c = controller ?: return
        val pos = c.currentPosition.coerceAtLeast(0L)
        val dur = c.duration.takeIf { it > 0L } ?: ((_uiState.value.currentTrack?.durationSec ?: 0) * 1000L)
        if (dur > 0L) trackedDurationMs = dur
        _progress.value = PlaybackProgress(positionMs = pos, durationMs = dur)
    }

    fun release() {
        flushListenSession()
        progressJob?.cancel()
        sleepJob?.cancel()
        autoplayJob?.cancel()
        loadJob?.cancel()
        NotificationActionBridge.onToggleLike = null
        NotificationActionBridge.onCycleRepeat = null
        tintJob?.cancel()
        lyricsJob?.cancel()
        prefetchJob?.cancel()
        controller?.removeListener(listener)
        controller?.release()
        controller = null
        scope.cancel()
    }
}

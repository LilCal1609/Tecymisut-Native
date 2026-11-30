package com.tecymisut.player.player

import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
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

data class PlaybackUiState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val shuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val accentTint: Color = Color(0xFF1D352B),
    val error: String? = null,
)

data class PlaybackProgress(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
)

class PlayerController(
    private val context: Context,
    private val libraryStore: LibraryStore,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val imageLoader = ImageLoader(context)

    private val _uiState = MutableStateFlow(PlaybackUiState())
    val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

    // Tách riêng progress Flow để thanh tiến trình không làm vẽ lại danh sách Home/Search/Library
    private val _progress = MutableStateFlow(PlaybackProgress())
    val progress: StateFlow<PlaybackProgress> = _progress.asStateFlow()

    private var controller: MediaController? = null
    private var loadJob: Job? = null
    private var tintJob: Job? = null
    private var prefetchJob: Job? = null
    private var progressJob: Job? = null

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) startProgressLoop() else stopProgressLoop()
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

    fun playTrack(track: Track, list: List<Track> = listOf(track)) {
        val queue = if (list.any { it.id == track.id }) list else listOf(track) + list
        val idx = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        _uiState.update {
            it.copy(
                queue = queue,
                currentIndex = idx,
                currentTrack = track,
                isBuffering = true,
                error = null,
            )
        }
        _progress.value = PlaybackProgress(0L, track.durationSec * 1000L)
        extractCoverTint(track.highResThumb(256))
        libraryStore.recordPlay(track)
        startLoading(track)
    }

    fun playAtIndex(index: Int) {
        val q = _uiState.value.queue
        if (index !in q.indices) return
        val track = q[index]
        _uiState.update {
            it.copy(
                currentIndex = index,
                currentTrack = track,
                isBuffering = true,
                error = null,
            )
        }
        _progress.value = PlaybackProgress(0L, track.durationSec * 1000L)
        extractCoverTint(track.highResThumb(256))
        libraryStore.recordPlay(track)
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

    fun next() {
        val st = _uiState.value
        val q = st.queue
        if (q.isEmpty()) return
        val nextIdx = if (st.shuffle && q.size > 1) {
            var pick = st.currentIndex
            while (pick == st.currentIndex) pick = Random.nextInt(q.size)
            pick
        } else {
            (st.currentIndex + 1) % q.size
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
        val q = st.queue
        if (q.isEmpty()) return
        val prevIdx = if (st.currentIndex > 0) st.currentIndex - 1 else q.lastIndex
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
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun handleTrackEnded() {
        val st = _uiState.value
        if (st.queue.isEmpty()) return
        when (st.repeatMode) {
            RepeatMode.ONE -> {
                controller?.seekTo(0L)
                controller?.play()
            }
            RepeatMode.ALL -> next()
            RepeatMode.OFF -> {
                if (st.shuffle || st.currentIndex < st.queue.lastIndex) next()
            }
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
                val mediaUri = when (track.source) {
                    TrackSource.LOCAL -> Uri.parse(track.localUri ?: error("Thiếu đường dẫn tệp nhạc"))
                    TrackSource.YOUTUBE -> {
                        val stream = InnerTubeClient.resolveStream(track.id)
                        isHls = stream.isHls
                        StreamHeaderRegistry.register(stream.url, stream.userAgent)
                        Uri.parse(stream.url)
                    }
                }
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

    private fun prefetchNextTrack() {
        val st = _uiState.value
        val nextTrack = st.queue.getOrNull(st.currentIndex + 1) ?: return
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
                delay(500L)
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
        _progress.value = PlaybackProgress(positionMs = pos, durationMs = dur)
    }

    fun release() {
        progressJob?.cancel()
        loadJob?.cancel()
        tintJob?.cancel()
        prefetchJob?.cancel()
        controller?.removeListener(listener)
        controller?.release()
        controller = null
        scope.cancel()
    }
}

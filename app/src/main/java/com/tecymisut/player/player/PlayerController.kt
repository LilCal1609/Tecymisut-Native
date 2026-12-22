package com.tecymisut.player.player

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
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
import coil.Coil
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.LyricsClient
import com.tecymisut.player.data.OfflineDownloadManager
import com.tecymisut.player.data.SocialClient
import com.tecymisut.player.data.StreamRouteProbe
import com.tecymisut.player.data.YouTubeWatchSync
import com.tecymisut.player.model.AudioLabSettings
import com.tecymisut.player.model.LyricsData
import com.tecymisut.player.model.NotifArtStyle
import com.tecymisut.player.model.StreamSourceMode
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import java.io.ByteArrayOutputStream
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.CancellationException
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
    val queueOrigin: QueueOrigin = QueueOrigin.AUTO_RADIO,
    val queueLabel: String? = null,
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
    val versionIndex: Int = 0,
    val offsetMs: Long = 0L,
)

class PlayerController(
    private val context: Context,
    private val libraryStore: LibraryStore,
    private val youTubeWatchSync: YouTubeWatchSync? = null,
    private val offlineDownloadManager: OfflineDownloadManager? = null,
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

    private val _streamProbes = MutableStateFlow<List<StreamRouteProbe>>(emptyList())
    val streamProbes: StateFlow<List<StreamRouteProbe>> = _streamProbes.asStateFlow()

    private val _probingStreams = MutableStateFlow(false)
    val probingStreams: StateFlow<Boolean> = _probingStreams.asStateFlow()

    private var probeJob: Job? = null

    private var controller: MediaController? = null
    private var loadJob: Job? = null
    private var tintJob: Job? = null
    private var lyricsJob: Job? = null
    private var prefetchJob: Job? = null
    private var progressJob: Job? = null
    private var sleepJob: Job? = null
    private var autoplayJob: Job? = null
    private var fadeInJob: Job? = null
    private var bufferingWatchdogJob: Job? = null
    private var crossfadePrepJob: Job? = null
    private var queueOrigin: QueueOrigin = QueueOrigin.AUTO_RADIO
    private var endFadeTriggered: Boolean = false
    private var pendingFadeIn: Boolean = false
    private var loadingTrackId: String? = null
    private var handledEndForTrackId: String? = null
    private var plannedNextIndex: Int? = null
    private var standbyPreparedTrackId: String? = null
    private var standbyPreparedIndex: Int? = null
    private var retriedErrorTrackId: String? = null
    private var retriedErrorCount: Int = 0
    private var lastGoodTrackId: String? = null
    private var lastGoodPositionMs: Long = 0L
    private var lastStatePersistMs: Long = 0L
    @Volatile
    private var userPaused: Boolean = false
    private var consecutiveAutoSkips: Int = 0
    private var lastNetworkRecoveryMs: Long = 0L
    // Bộ bài trộn Fisher-Yates (mỗi bài phát đủ 1 lượt mới quay vòng, tuyệt đối không lặp quanh quẩn vài bài)
    private val shuffleBag = ArrayDeque<String>()
    private val shuffleHistory = ArrayDeque<String>()

    // Theo dõi thời gian nghe thật của bài đang phát để ghi vào thống kê / Recap
    private var trackedSong: Track? = null
    private var trackedDurationMs: Long = 0L
    private var lyricsLoadedTrackId: String? = null
    private var lyricsLoadedDurationSec: Int = -1
    private var currentTrackLoudnessDb: Float? = null
    private var standbyLoudnessDb: Float? = null
    private var accumulatedListenMs: Long = 0L
    private var playingSinceMs: Long = 0L
    private var completedCurrentRun: Boolean = false

    private val listener = object : Player.Listener {
        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            if (playWhenReady) {
                userPaused = false
                NotificationActionBridge.isSessionActive = true
            } else if (shouldMarkUserPaused(playWhenReady, reason, NotificationActionBridge.isTransientFocusLoss)) {
                userPaused = true
                NotificationActionBridge.isSessionActive = false
                NotificationActionBridge.isTransitioningTrack = false
                NotificationActionBridge.onKeepAliveRequested?.invoke(false)
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) {
                userPaused = false
                playingSinceMs = SystemClock.elapsedRealtime()
                startProgressLoop()
            } else {
                accumulateElapsed()
                stopProgressLoop()
                _uiState.value.currentTrack?.let { cur ->
                    youTubeWatchSync?.onProgressTick(cur.id, _progress.value.positionMs, isPlaying = false, durationSec = cur.durationSec)
                }
                persistPlaybackStateNow()
            }
            _uiState.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(state: Int) {
            when (state) {
                Player.STATE_BUFFERING -> {
                    _uiState.update { it.copy(isBuffering = true) }
                    startBufferingStallWatchdog()
                }
                Player.STATE_READY -> {
                    bufferingWatchdogJob?.cancel()
                    bufferingWatchdogJob = null
                    _uiState.update { it.copy(isBuffering = false, error = null) }
                    val curId = _uiState.value.currentTrack?.id
                    if (curId != null && controller?.currentMediaItem?.mediaId == curId) {
                        loadingTrackId = null
                        retriedErrorCount = 0
                        consecutiveAutoSkips = 0
                        NotificationActionBridge.isTransitioningTrack = false
                        if (controller?.playWhenReady == true) {
                            NotificationActionBridge.onKeepAliveRequested?.invoke(true)
                        }
                        val c = controller
                        val dur = c?.duration ?: 0L
                        val pos = c?.currentPosition ?: 0L
                        val cfMs = (libraryStore.state.value.profile.crossfadeSec.coerceIn(0, 12) * 1000L).coerceAtLeast(END_FADE_WINDOW_MS)
                        if (dur <= 0L || dur - pos > cfMs) {
                            endFadeTriggered = false
                        }
                        val curTrack = _uiState.value.currentTrack
                        val realDurSec = (dur / 1000L).toInt()
                        if (curTrack != null && realDurSec >= 20 &&
                            (lyricsLoadedTrackId != curTrack.id || kotlin.math.abs(realDurSec - lyricsLoadedDurationSec) >= 3)
                        ) {
                            loadLyricsFor(curTrack.copy(durationSec = realDurSec), silentRefresh = true)
                        }
                    }
                    if (pendingFadeIn) {
                        pendingFadeIn = false
                        startGentleFadeIn()
                    } else if (CrossfadeBridge.onIsCrossfading?.invoke() != true) {
                        controller?.volume = CrossfadeBridge.targetTrackVolume
                    }
                    syncProgressOnce()
                    if (controller?.isPlaying == true) startProgressLoop()
                    prefetchNextTrack()
                }
                Player.STATE_ENDED -> {
                    bufferingWatchdogJob?.cancel()
                    val curId = _uiState.value.currentTrack?.id
                    val playerMediaId = controller?.currentMediaItem?.mediaId
                    if (!shouldHandleTrackEnd(loadingTrackId, playerMediaId, curId, handledEndForTrackId)) {
                        return
                    }
                    handledEndForTrackId = curId
                    endFadeTriggered = true
                    if (CrossfadeBridge.onIsCrossfading?.invoke() != true) {
                        controller?.volume = CrossfadeBridge.targetTrackVolume
                    }
                    NotificationActionBridge.isSessionActive = true
                    NotificationActionBridge.isTransitioningTrack = true
                    NotificationActionBridge.onKeepAliveRequested?.invoke(true)
                    flushListenSession(endedNaturally = true)
                    _uiState.update { it.copy(isBuffering = false) }
                    handleTrackEnded()
                }
                Player.STATE_IDLE -> {
                    bufferingWatchdogJob?.cancel()
                    _uiState.update { it.copy(isBuffering = false) }
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            bufferingWatchdogJob?.cancel()
            val cur = _uiState.value.currentTrack
            val bestSavedPos = if (cur != null && lastGoodTrackId == cur.id) lastGoodPositionMs else 0L
            val resumePosMs = maxOf(
                controller?.currentPosition?.coerceAtLeast(0L) ?: 0L,
                _progress.value.positionMs.coerceAtLeast(0L),
                bestSavedPos,
            )
            if (cur != null && cur.source == TrackSource.YOUTUBE && !userPaused) {
                InnerTubeClient.invalidateCachedStream(cur.id)
                PlaybackAudioCache.evict(context, cur.id)
                // Phục hồi tối đa 4 lần với backoff thông minh tại ĐÚNG giây đang nghe, không reset về 0:00!
                val nextAttempt = if (retriedErrorTrackId == cur.id) retriedErrorCount + 1 else 1
                val retryDelay = computeRetryBackoffMs(nextAttempt)
                if (retryDelay != null) {
                    retriedErrorTrackId = cur.id
                    retriedErrorCount = nextAttempt
                    _uiState.update { it.copy(isBuffering = true, error = null) }
                    // Khi ExoPlayer gặp lỗi nguồn (vd HTTP 403), bỏ qua tuyến nhanh và ép giải mã chuẩn qua NewPipe!
                    startLoading(cur, startPositionMs = resumePosMs, delayBeforeMs = retryDelay, forceExtractor = true)
                    return
                }
            }
            if (shouldAutoSkipAfterExhaustedError(userPaused, _uiState.value.queue.size, consecutiveAutoSkips)) {
                consecutiveAutoSkips += 1
                next()
                return
            }
            NotificationActionBridge.isSessionActive = false
            NotificationActionBridge.isTransitioningTrack = false
            NotificationActionBridge.onKeepAliveRequested?.invoke(false)
            persistPlaybackStateNow()
            _uiState.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    error = "Không phát được bài này (${error.errorCodeName})",
                )
            }
        }
    }

    /** Canh chừng kẹt STATE_BUFFERING im lặng > 10s (hay gặp khi YouTube bóp socket nền hoặc đổi Wi-Fi ↔ 4G). */
    private fun startBufferingStallWatchdog() {
        bufferingWatchdogJob?.cancel()
        val cur = _uiState.value.currentTrack ?: return
        if (cur.source != TrackSource.YOUTUBE) return
        val startPosSnapshot = maxOf(
            if (lastGoodTrackId == cur.id) lastGoodPositionMs else 0L,
            _progress.value.positionMs,
        )
        bufferingWatchdogJob = scope.launch {
            delay(10_500L)
            val c = controller ?: return@launch
            val nowTrack = _uiState.value.currentTrack ?: return@launch
            if (nowTrack.id != cur.id || loadingTrackId != null) return@launch
            if (c.playWhenReady && c.playbackState == Player.STATE_BUFFERING && !c.isPlaying) {
                val curPos = c.currentPosition.coerceAtLeast(0L)
                if (kotlin.math.abs(curPos - startPosSnapshot) < 400L) {
                    val nextAttempt = if (retriedErrorTrackId == cur.id) retriedErrorCount + 1 else 1
                    if (nextAttempt <= 4) {
                        retriedErrorTrackId = cur.id
                        retriedErrorCount = nextAttempt
                        InnerTubeClient.invalidateCachedStream(cur.id)
                        PlaybackAudioCache.evict(context, cur.id)
                        val resumePos = maxOf(startPosSnapshot, curPos, _progress.value.positionMs)
                        startLoading(cur, startPositionMs = resumePos, delayBeforeMs = 300L)
                    }
                }
            }
        }
    }

    init {
        NotificationActionBridge.systemDynamicIslandEnabled = libraryStore.state.value.profile.dynamicIslandEnabled
        InnerTubeClient.preferredStreamMode = libraryStore.state.value.profile.streamMode
        restoreSavedPlaybackState()
        scope.launch {
            val c = ensureController()
            if (c != null) {
                val cur = _uiState.value.currentTrack
                if (cur != null && c.currentMediaItem?.mediaId == cur.id) {
                    _uiState.update { it.copy(isPlaying = c.isPlaying, isBuffering = c.playbackState == Player.STATE_BUFFERING) }
                    syncProgressOnce()
                    if (c.isPlaying) startProgressLoop()
                }
            }
        }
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
        NotificationActionBridge.onNext = {
            scope.launch { next() }
        }
        NotificationActionBridge.onPrev = {
            scope.launch { previous() }
        }
        NotificationActionBridge.onNetworkAvailable = {
            scope.launch { tryRecoverPlaybackOnNetworkAvailable() }
        }
        NotificationActionBridge.onNetworkChanged = {
            InnerTubeClient.clearStreamCache()
            standbyPreparedTrackId = null
            standbyPreparedIndex = null
        }
        CrossfadeBridge.onStandbyError = { failedTrackId ->
            InnerTubeClient.invalidateCachedStream(failedTrackId)
            PlaybackAudioCache.evict(context, failedTrackId)
            if (standbyPreparedTrackId == failedTrackId) {
                standbyPreparedTrackId = null
                standbyPreparedIndex = null
            }
        }
    }

    private fun startPlaybackServiceIfNeeded() {
        runCatching {
            context.startService(Intent(context, PlaybackService::class.java))
        }
    }

    /** Đo ping thực tế song song tất cả các luồng nghe (Opus 160k, AAC Studio, Direct, HLS). */
    fun probeStreamRoutes(autoApplyFastest: Boolean = false) {
        if (probeJob?.isActive == true) return
        _probingStreams.value = true
        val sampleVid = _uiState.value.currentTrack?.takeIf { it.source == TrackSource.YOUTUBE }?.id
        probeJob = scope.launch {
            try {
                val results = InnerTubeClient.probeAllStreamRoutes(sampleVid)
                _streamProbes.value = results
                if (autoApplyFastest && results.any { it.reachable }) {
                    val best = InnerTubeClient.pickBestLowPingRoute(results)
                    libraryStore.updateStreamMode(best)
                    applyStreamSourceMode(best)
                }
            } finally {
                _probingStreams.value = false
            }
        }
    }

    /** Đổi luồng nghe ngay lập tức tại đúng giây đang phát (không reset bài về 0:00). */
    fun applyStreamSourceMode(mode: StreamSourceMode) {
        val changed = InnerTubeClient.preferredStreamMode != mode
        InnerTubeClient.preferredStreamMode = mode
        if (!changed) return
        InnerTubeClient.clearStreamCache()
        standbyPreparedTrackId = null
        standbyPreparedIndex = null
        CrossfadeBridge.onCancelCrossfade?.invoke()
        val cur = _uiState.value.currentTrack
        if (cur != null && cur.source == TrackSource.YOUTUBE && (!userPaused || _uiState.value.isPlaying)) {
            PlaybackAudioCache.evict(context, cur.id)
            val bestSaved = if (lastGoodTrackId == cur.id) lastGoodPositionMs else 0L
            val resumePosMs = maxOf(
                controller?.currentPosition?.coerceAtLeast(0L) ?: 0L,
                _progress.value.positionMs.coerceAtLeast(0L),
                bestSaved,
            )
            _uiState.update { it.copy(isBuffering = true, error = null) }
            startLoading(cur, startPositionMs = resumePosMs)
        }
    }

    /** Tự phục hồi nhạc tại đúng mốc giây cũ nếu mạng vừa hồi lại / đổi Wi-Fi ↔ 4G lúc tối màn hình. */
    private fun tryRecoverPlaybackOnNetworkAvailable() {
        val now = SystemClock.elapsedRealtime()
        if (now - lastNetworkRecoveryMs < 2_000L) return
        val st = _uiState.value
        val cur = st.currentTrack ?: return
        if (cur.source != TrackSource.YOUTUBE || loadJob?.isActive == true) return
        val c = controller
        val state = c?.playbackState ?: Player.STATE_IDLE
        if (!shouldAutoRecoverOnNetworkBack(
                userPaused = userPaused,
                hasTrack = true,
                isPlaying = c?.isPlaying == true,
                hasError = st.error != null,
                playbackState = state,
            )
        ) return
        lastNetworkRecoveryMs = now
        retriedErrorTrackId = cur.id
        retriedErrorCount = 0
        InnerTubeClient.invalidateCachedStream(cur.id)
        val bestSaved = if (lastGoodTrackId == cur.id) lastGoodPositionMs else 0L
        val resumePosMs = maxOf(
            c?.currentPosition?.coerceAtLeast(0L) ?: 0L,
            _progress.value.positionMs.coerceAtLeast(0L),
            bestSaved,
        )
        _uiState.update { it.copy(isBuffering = true, error = null) }
        startLoading(cur, startPositionMs = resumePosMs, delayBeforeMs = 350L)
    }

    fun syncNotificationButtons() {
        val cur = _uiState.value.currentTrack
        val liked = cur != null && cur.id in libraryStore.state.value.likedIds
        NotificationActionBridge.onUpdateCustomLayout?.invoke(liked, _uiState.value.repeatMode)
    }

    fun applyAudioLab(lab: AudioLabSettings) {
        AudioLabEngine.apply(lab)
        val speed = if (lab.enabled) lab.playbackSpeed.coerceIn(0.5f, 2.0f) else 1.0f
        controller?.setPlaybackSpeed(speed)
    }

    /** Áp dụng cân bằng âm lượng chuẩn EBU R128 (-14 LUFS) cho bài hiện tại. */
    private fun applyTrackNormalization(loudnessDb: Float?) {
        currentTrackLoudnessDb = loudnessDb
        val enabled = libraryStore.state.value.profile.normalizeVolume
        val (scale, makeupMb) = AudioLabEngine.computeNormalization(loudnessDb, enabled)
        CrossfadeBridge.targetTrackVolume = scale
        AudioLabEngine.setNormalizationMakeupGain(enabled, makeupMb)
        if (CrossfadeBridge.onIsCrossfading?.invoke() != true && fadeInJob?.isActive != true && !pendingFadeIn) {
            controller?.volume = scale
        }
    }

    fun updateNormalizeVolume(enabled: Boolean) {
        libraryStore.updateNormalizeVolume(enabled)
        applyTrackNormalization(currentTrackLoudnessDb)
    }

    fun updateSystemDynamicIsland(enabled: Boolean) {
        NotificationActionBridge.systemDynamicIslandEnabled = enabled
        refreshNotificationArtwork()
    }

    /**
     * Cập nhật ảnh bìa PNG cho thanh thông báo / Atomic Island qua ForwardingPlayer
     * mà TUYỆT ĐỐI KHÔNG gọi replaceMediaItem() lên ExoPlayer (chặn triệt để lỗi khựng/reset bài về 0:00!).
     */
    fun refreshNotificationArtwork() {
        val track = _uiState.value.currentTrack ?: return
        scope.launch {
            val artStyle = libraryStore.state.value.profile.notifArtStyle
            val artUrl = track.highResThumb(544)
            val artBytes = if (artStyle == NotifArtStyle.VINYL_DISC) {
                renderVinylNotificationPng(artUrl)
            } else {
                renderNormalNotificationPng(artUrl)
            }
            if (_uiState.value.currentTrack?.id == track.id && artBytes != null) {
                NotificationActionBridge.setLiveArtwork(track.id, artBytes)
            }
        }
    }

    private suspend fun ensureController(): MediaController? {
        controller?.let { return it }
        return try {
            val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
            val c = MediaController.Builder(context, token).buildAsync().await()
            c.addListener(listener)
            controller = c
            applyAudioLab(libraryStore.state.value.profile.audioLab)
            c
        } catch (_: Exception) {
            null
        }
    }

    fun playTrack(
        track: Track,
        list: List<Track> = listOf(track),
        origin: QueueOrigin = QueueOrigin.AUTO_RADIO,
        queueLabel: String? = null,
    ) {
        flushListenSession()
        autoplayJob?.cancel()
        autoplayJob = null
        queueOrigin = origin
        val disliked = libraryStore.state.value.dislikedIds
        val deduped = list.distinctBy { it.id }
        val filtered = deduped.filter { it.id == track.id || it.id !in disliked }
        val queue = if (filtered.any { it.id == track.id }) filtered else listOf(track) + filtered
        val idx = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        val label = when {
            !queueLabel.isNullOrBlank() -> queueLabel
            origin == QueueOrigin.PLAYLIST -> "Danh sách phát"
            origin == QueueOrigin.LIKED -> "Bài hát yêu thích"
            origin == QueueOrigin.ALBUM -> "Tuyển tập / Album"
            else -> null
        }
        _uiState.update { it.copy(queueOrigin = origin, queueLabel = label) }
        shuffleHistory.clear()
        resetShuffleBag(queue, track.id)
        activateTrack(track, queue, idx, pushHistory = false)
    }

    /** Chèn bài vào ngay sau bài đang phát (hoạt động chuẩn cả khi bật Trộn bài). */
    fun playNext(track: Track) {
        val st = _uiState.value
        if (st.queue.isEmpty() || st.currentTrack == null) {
            playTrack(track)
            return
        }
        val (nextQueue, nextIdx) = insertPlayNext(st.queue, st.currentIndex, track)
        standbyPreparedTrackId = null
        standbyPreparedIndex = null
        CrossfadeBridge.onCancelCrossfade?.invoke()
        if (st.shuffle && track.id != st.currentTrack.id) {
            shuffleBag.remove(track.id)
            shuffleBag.addFirst(track.id)
        }
        plannedNextIndex = null
        _uiState.update { it.copy(queue = nextQueue, currentIndex = nextIdx) }
        persistPlaybackStateNow()
        prefetchNextTrack()
    }

    /** Thêm bài vào cuối hàng đợi đang phát. */
    fun addToQueue(track: Track) {
        val st = _uiState.value
        if (st.queue.isEmpty() || st.currentTrack == null) {
            playTrack(track)
            return
        }
        val (nextQueue, nextIdx) = appendToQueue(st.queue, st.currentIndex, track)
        if (st.shuffle && track.id != st.currentTrack.id && track.id !in shuffleBag) {
            shuffleBag.addLast(track.id)
        }
        _uiState.update { it.copy(queue = nextQueue, currentIndex = nextIdx) }
        persistPlaybackStateNow()
    }

    /** Di chuyển thứ tự 1 bài trong hàng đợi (lên/xuống) mà vẫn giữ nguyên bài đang phát. */
    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val st = _uiState.value
        val (nextQueue, nextIdx) = moveQueueTrack(st.queue, st.currentIndex, fromIndex, toIndex)
        if (nextQueue === st.queue && nextIdx == st.currentIndex) return
        plannedNextIndex = null
        standbyPreparedTrackId = null
        standbyPreparedIndex = null
        CrossfadeBridge.onCancelCrossfade?.invoke()
        _uiState.update { it.copy(queue = nextQueue, currentIndex = nextIdx) }
        persistPlaybackStateNow()
        prefetchNextTrack()
    }

    /** Gỡ bài tại vị trí chỉ định khỏi hàng đợi đang phát. */
    fun removeQueueIndex(index: Int) {
        val track = _uiState.value.queue.getOrNull(index) ?: return
        removeTrackFromActiveQueue(track.id)
        persistPlaybackStateNow()
    }

    /** Gỡ bài khỏi hàng đợi đang phát ngay khi người dùng bấm bỏ bài khỏi playlist / tuyển tập. */
    fun removeTrackFromActiveQueue(trackId: String) {
        val st = _uiState.value
        if (st.queue.none { it.id == trackId }) return
        val newQueue = st.queue.filterNot { it.id == trackId }
        if (st.currentTrack?.id == trackId) {
            flushListenSession()
            if (newQueue.isEmpty()) {
                userPaused = true
                NotificationActionBridge.isSessionActive = false
                NotificationActionBridge.isTransitioningTrack = false
                NotificationActionBridge.onKeepAliveRequested?.invoke(false)
                controller?.stop()
                loadingTrackId = null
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
            plannedNextIndex = null
            if (standbyPreparedTrackId == trackId || standbyPreparedIndex != null) {
                CrossfadeBridge.onCancelCrossfade?.invoke()
                standbyPreparedTrackId = null
                standbyPreparedIndex = null
            }
            _uiState.update { it.copy(queue = newQueue, currentIndex = newIdx) }
            prefetchNextTrack()
        }
    }

    fun playAtIndex(index: Int, pushHistory: Boolean = true) {
        val q = _uiState.value.queue
        if (index !in q.indices) return
        flushListenSession()
        activateTrack(q[index], q, index, pushHistory = pushHistory)
    }

    private fun activateTrack(track: Track, queue: List<Track>, index: Int, pushHistory: Boolean = true) {
        val prevId = _uiState.value.currentTrack?.id
        if (pushHistory && _uiState.value.shuffle && prevId != null && prevId != track.id) {
            if (shuffleHistory.lastOrNull() != prevId) {
                shuffleHistory.addLast(prevId)
                while (shuffleHistory.size > 200) shuffleHistory.removeFirst()
            }
        }
        shuffleBag.remove(track.id)
        autoplayJob?.cancel()
        autoplayJob = null
        crossfadePrepJob?.cancel()
        crossfadePrepJob = null
        bufferingWatchdogJob?.cancel()
        bufferingWatchdogJob = null
        CrossfadeBridge.onCancelCrossfade?.invoke()
        standbyPreparedTrackId = null
        standbyPreparedIndex = null
        userPaused = false
        loadingTrackId = track.id
        handledEndForTrackId = null
        plannedNextIndex = null
        retriedErrorTrackId = null
        retriedErrorCount = 0
        lastGoodTrackId = track.id
        lastGoodPositionMs = 0L
        // Khoá fade cuối bài cho đến khi bài mới thực sự nạp vào ExoPlayer (tránh bài cũ kích chuyển bài 2-3 lần)
        endFadeTriggered = true
        trackedSong = track
        trackedDurationMs = track.durationSec * 1000L
        accumulatedListenMs = 0L
        playingSinceMs = 0L
        completedCurrentRun = false
        fadeInJob?.cancel()
        applyTrackNormalization(null)
        if (!pendingFadeIn) controller?.volume = CrossfadeBridge.targetTrackVolume

        _uiState.update {
            it.copy(
                queue = queue,
                currentIndex = index,
                currentTrack = track,
                queueOrigin = queueOrigin,
                isBuffering = true,
                error = null,
            )
        }
        _progress.value = PlaybackProgress(0L, track.durationSec * 1000L)
        extractCoverTint(track.highResThumb(256))
        loadLyricsFor(track)
        libraryStore.recordPlay(track)
        youTubeWatchSync?.onTrackStarted(track.id, track.title, track.durationSec)
        syncNotificationButtons()
        persistPlaybackStateNow()
        startLoading(track)
    }

    fun togglePlayPause() {
        val c = controller
        val cur = _uiState.value.currentTrack ?: return
        val bestSaved = if (lastGoodTrackId == cur.id) lastGoodPositionMs else 0L
        val resumePosMs = maxOf(_progress.value.positionMs.coerceAtLeast(0L), bestSaved)
        if (c == null || c.mediaItemCount == 0 || c.currentMediaItem?.mediaId != cur.id ||
            c.playbackState == Player.STATE_IDLE || _uiState.value.error != null
        ) {
            userPaused = false
            _uiState.update { it.copy(isBuffering = true, error = null) }
            startLoading(cur, startPositionMs = resumePosMs)
            return
        }
        if (c.isPlaying) {
            userPaused = true
            CrossfadeBridge.onCancelCrossfade?.invoke()
            NotificationActionBridge.isSessionActive = false
            NotificationActionBridge.isTransitioningTrack = false
            NotificationActionBridge.onKeepAliveRequested?.invoke(false)
            c.pause()
        } else {
            userPaused = false
            NotificationActionBridge.isSessionActive = true
            startPlaybackServiceIfNeeded()
            NotificationActionBridge.onKeepAliveRequested?.invoke(true)
            c.play()
        }
    }

    /** Đặt rõ trạng thái phát / tạm dừng (dùng cho Phòng nghe chung Jam). */
    fun setPlayingState(play: Boolean) {
        val c = controller ?: return
        if (play && !c.isPlaying) {
            userPaused = false
            NotificationActionBridge.isSessionActive = true
            startPlaybackServiceIfNeeded()
            NotificationActionBridge.onKeepAliveRequested?.invoke(true)
            c.play()
        } else if (!play && c.isPlaying) {
            userPaused = true
            CrossfadeBridge.onCancelCrossfade?.invoke()
            NotificationActionBridge.isSessionActive = false
            NotificationActionBridge.isTransitioningTrack = false
            NotificationActionBridge.onKeepAliveRequested?.invoke(false)
            c.pause()
        }
    }

    fun dislikeTrack(track: Track) {
        val nowDisliked = libraryStore.toggleDislike(track)
        if (!nowDisliked) return

        val st = _uiState.value
        val newQueue = st.queue.filterNot { it.id == track.id }
        if (st.currentTrack?.id == track.id) {
            flushListenSession()
            if (newQueue.isEmpty()) {
                userPaused = true
                NotificationActionBridge.isSessionActive = false
                NotificationActionBridge.isTransitioningTrack = false
                NotificationActionBridge.onKeepAliveRequested?.invoke(false)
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
            plannedNextIndex = null
            if (standbyPreparedTrackId == track.id || standbyPreparedIndex != null) {
                CrossfadeBridge.onCancelCrossfade?.invoke()
                standbyPreparedTrackId = null
                standbyPreparedIndex = null
            }
            _uiState.update { it.copy(queue = newQueue, currentIndex = newIdx) }
            prefetchNextTrack()
        }
    }

    private fun resetShuffleBag(queue: List<Track>, excludeTrackId: String?) {
        shuffleBag.clear()
        val disliked = libraryStore.state.value.dislikedIds
        val ids = queue.asSequence()
            .map { it.id }
            .filter { it !in disliked && it != excludeTrackId }
            .distinct()
            .toMutableList()
        ids.shuffle(Random)
        shuffleBag.addAll(ids)
    }

    private fun drawNextShuffleIndex(queue: List<Track>, currentIndex: Int, eligible: List<Int>): Int? {
        val currentId = queue.getOrNull(currentIndex)?.id
        return drawFromShuffleDeck(
            queueIds = queue.map { it.id },
            currentIndex = currentIndex,
            eligibleIndices = eligible,
            deck = shuffleBag,
            currentId = currentId,
            consume = true,
        )
    }

    fun next() {
        val st = _uiState.value
        val disliked = libraryStore.state.value.dislikedIds
        val candidates = st.queue.indices.filter { st.queue[it].id !in disliked }
        if (candidates.isEmpty()) return
        val nextIdx = if (st.shuffle && candidates.size > 1) {
            drawNextShuffleIndex(st.queue, st.currentIndex, candidates)
                ?: candidates.firstOrNull { it != st.currentIndex }
                ?: candidates.first()
        } else {
            plannedNextIndex?.takeIf { it in candidates && (candidates.size == 1 || it != st.currentIndex) }
                ?: candidates.firstOrNull { it > st.currentIndex }
                ?: candidates.first()
        }
        plannedNextIndex = null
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
        if (st.shuffle) {
            val candidateSet = candidates.toHashSet()
            while (shuffleHistory.isNotEmpty()) {
                val prevId = shuffleHistory.removeLast()
                val idx = st.queue.indexOfFirst { it.id == prevId }
                if (idx in candidateSet && idx != st.currentIndex) {
                    val curId = st.currentTrack?.id
                    if (curId != null && curId != prevId && curId !in shuffleBag) {
                        shuffleBag.addFirst(curId)
                    }
                    playAtIndex(idx, pushHistory = false)
                    return
                }
            }
        }
        val prevIdx = candidates.lastOrNull { it < st.currentIndex } ?: candidates.last()
        playAtIndex(prevIdx, pushHistory = false)
    }

    fun seekTo(positionMs: Long) {
        val c = controller ?: return
        val clamped = positionMs.coerceAtLeast(0L)
        CrossfadeBridge.onCancelCrossfade?.invoke()
        standbyPreparedTrackId = null
        standbyPreparedIndex = null
        endFadeTriggered = false
        c.volume = CrossfadeBridge.targetTrackVolume
        c.seekTo(clamped)
        _uiState.value.currentTrack?.let { cur ->
            lastGoodTrackId = cur.id
            lastGoodPositionMs = clamped
        }
        _progress.update { it.copy(positionMs = clamped) }
    }

    fun toggleShuffle() {
        plannedNextIndex = null
        val enabling = !_uiState.value.shuffle
        _uiState.update { it.copy(shuffle = enabling) }
        if (enabling) {
            val st = _uiState.value
            resetShuffleBag(st.queue, st.currentTrack?.id)
        } else {
            shuffleBag.clear()
            shuffleHistory.clear()
        }
        persistPlaybackStateNow()
        prefetchNextTrack()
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
        persistPlaybackStateNow()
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
            userPaused = true
            NotificationActionBridge.isSessionActive = false
            NotificationActionBridge.isTransitioningTrack = false
            NotificationActionBridge.onKeepAliveRequested?.invoke(false)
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
                handledEndForTrackId = null
                endFadeTriggered = false
                NotificationActionBridge.isTransitioningTrack = false
                controller?.volume = CrossfadeBridge.targetTrackVolume
                controller?.seekTo(0L)
                controller?.play()
            }
            RepeatMode.ALL -> next()
            RepeatMode.OFF -> {
                val disliked = libraryStore.state.value.dislikedIds
                val eligible = st.queue.indices.filter { st.queue[it].id !in disliked }
                // Khi đang phát Playlist / Yêu thích / Album: TUYỆT ĐỐI giữ nguyên trong danh sách, không bao giờ nhảy bài ngoài!
                if (queueOrigin != QueueOrigin.AUTO_RADIO) {
                    val lockedNext = if (st.shuffle && eligible.size > 1) {
                        drawNextShuffleIndex(st.queue, st.currentIndex, eligible)
                            ?: pickNextIndexInLockedList(st.currentIndex, eligible, shuffle = true)
                    } else {
                        plannedNextIndex?.takeIf { it in eligible && (eligible.size == 1 || it != st.currentIndex) }
                            ?: pickNextIndexInLockedList(
                                currentIndex = st.currentIndex,
                                eligibleIndices = eligible,
                                shuffle = false,
                            )
                    }
                    plannedNextIndex = null
                    if (lockedNext != null) {
                        playAtIndex(lockedNext)
                    } else {
                        NotificationActionBridge.isSessionActive = false
                        NotificationActionBridge.isTransitioningTrack = false
                        NotificationActionBridge.onKeepAliveRequested?.invoke(false)
                    }
                    return
                }
                val shuffledNext = if (st.shuffle && eligible.size > 1) {
                    drawNextShuffleIndex(st.queue, st.currentIndex, eligible)
                } else null
                if (shuffledNext != null) {
                    plannedNextIndex = null
                    playAtIndex(shuffledNext)
                    return
                }
                val remaining = eligible.filter { it > st.currentIndex }
                // Nếu đang phát nhạc lẻ/trang chủ: ưu tiên bài kế tiếp cùng hệ nhạc Việt (nếu bài vừa xong là nhạc Việt)
                val curIsVn = InnerTubeClient.isVietnameseTrack(cur.title, cur.artist)
                val matchingNext = if (curIsVn) {
                    remaining.firstOrNull { InnerTubeClient.isVietnameseTrack(st.queue[it].title, st.queue[it].artist) }
                } else remaining.firstOrNull()

                if (matchingNext != null) {
                    playAtIndex(matchingNext)
                } else {
                    // Tự động tìm & phát bài tiếp theo cùng gu (nhạc Việt → nhạc Việt) thay vì đứng im tạm dừng!
                    NotificationActionBridge.isTransitioningTrack = true
                    NotificationActionBridge.onKeepAliveRequested?.invoke(true)
                    autoplayJob?.cancel()
                    autoplayJob = scope.launch {
                        val recentIds = libraryStore.state.value.recent.take(15).mapTo(HashSet()) { it.id }
                        val more = runCatching {
                            InnerTubeClient.findAutoplayNext(cur, recentIds, disliked, libraryStore.state.value.profile.searchScope)
                        }.getOrDefault(emptyList())
                        // Nếu người dùng đã chuyển sang Playlist / Tuyển tập trong lúc đang tải gợi ý thì huỷ bỏ ngay
                        if (queueOrigin != QueueOrigin.AUTO_RADIO || _uiState.value.currentTrack?.id != cur.id) {
                            NotificationActionBridge.isTransitioningTrack = false
                            return@launch
                        }
                        if (more.isNotEmpty()) {
                            val mergedQueue = (_uiState.value.queue + more).distinctBy { it.id }
                            val firstNew = more.first()
                            val idx = mergedQueue.indexOfFirst { it.id == firstNew.id }.coerceAtLeast(0)
                            activateTrack(firstNew, mergedQueue, idx)
                        } else if (remaining.isNotEmpty()) {
                            playAtIndex(remaining.first())
                        } else {
                            NotificationActionBridge.isSessionActive = false
                            NotificationActionBridge.isTransitioningTrack = false
                            NotificationActionBridge.onKeepAliveRequested?.invoke(false)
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

    private fun startLoading(
        track: Track,
        startPositionMs: Long = 0L,
        delayBeforeMs: Long = 0L,
        forceExtractor: Boolean = false,
    ) {
        loadJob?.cancel()
        NotificationActionBridge.isSessionActive = true
        NotificationActionBridge.isTransitioningTrack = true
        startPlaybackServiceIfNeeded()
        NotificationActionBridge.onKeepAliveRequested?.invoke(true)
        loadJob = scope.launch {
            if (delayBeforeMs > 0L) delay(delayBeforeMs)
            val c = ensureController() ?: run {
                NotificationActionBridge.isSessionActive = false
                NotificationActionBridge.isTransitioningTrack = false
                NotificationActionBridge.onKeepAliveRequested?.invoke(false)
                _uiState.update { it.copy(isBuffering = false, error = "Không kết nối được trình phát nền") }
                return@launch
            }
            try {
                var isHls = false
                var badge = "LOCAL"
                var cacheKey: String? = null
                var loudnessDb: Float? = null
                val offlineUri = offlineDownloadManager?.getLocalAudioUri(track.id)
                val mediaUri = if (offlineUri != null) {
                    badge = "OFFLINE"
                    offlineUri
                } else when (track.source) {
                    TrackSource.LOCAL -> Uri.parse(track.localUri ?: error("Thiếu đường dẫn tệp nhạc"))
                    TrackSource.COMMUNITY -> {
                        badge = if (track.artist.contains("Beat", ignoreCase = true)) "BEAT" else "COMM"
                        Uri.parse(track.localUri ?: error("Thiếu liên kết phát nhạc cộng đồng"))
                    }
                    TrackSource.YOUTUBE -> {
                        val stream = InnerTubeClient.resolveStream(track.id, forceExtractor = forceExtractor)
                        isHls = stream.isHls
                        loudnessDb = stream.loudnessDb
                        if (!isHls) {
                            cacheKey = PlaybackAudioCache.cacheKeyFor(track.id, stream.routeMode, stream.bitrateKbps)
                        }
                        val codecTag = when {
                            stream.isHls -> "HLS"
                            stream.mimeType.contains("webm", ignoreCase = true) ||
                                stream.mimeType.contains("opus", ignoreCase = true) -> "OPUS"
                            stream.mimeType.contains("mp4", ignoreCase = true) ||
                                stream.mimeType.contains("m4a", ignoreCase = true) -> "AAC"
                            else -> "HQ"
                        }
                        val kbpsPart = if (stream.bitrateKbps > 0 && !stream.isHls) " ${stream.bitrateKbps}k" else ""
                        val pingPart = stream.pingMs?.let { " · ${it}ms" } ?: ""
                        badge = "$codecTag$kbpsPart$pingPart"
                        StreamHeaderRegistry.register(stream.url, stream.userAgent)
                        Uri.parse(stream.url)
                    }
                }
                applyTrackNormalization(loudnessDb)
                _uiState.update { it.copy(audioBadge = badge) }
                // Phát NGAY lập tức với metadata nhẹ (không chặn tải ảnh PNG thông báo) để bấm bài lên tiếng tức thì
                val artUrl = track.highResThumb(544)
                val quickMeta = MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setDisplayTitle(track.title)
                    .setArtist(track.artist)
                    .setSubtitle(track.artist)
                    .setAlbumTitle("Tecymisut")
                    .setIsPlayable(true)
                    .apply { if (!artUrl.isNullOrBlank()) setArtworkUri(Uri.parse(artUrl)) }
                    .build()
                val itemBuilder = MediaItem.Builder()
                    .setMediaId(track.id)
                    .setUri(mediaUri)
                    .setMediaMetadata(quickMeta)
                if (isHls) {
                    itemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
                } else if (cacheKey != null) {
                    itemBuilder.setCustomCacheKey(cacheKey)
                }

                val safeStartMs = startPositionMs.coerceAtLeast(0L)
                if (safeStartMs > 0L) {
                    c.setMediaItem(itemBuilder.build(), safeStartMs)
                } else {
                    c.setMediaItem(itemBuilder.build())
                }
                c.volume = if (pendingFadeIn) (0.12f * CrossfadeBridge.targetTrackVolume) else CrossfadeBridge.targetTrackVolume
                applyAudioLab(libraryStore.state.value.profile.audioLab)
                c.prepare()
                c.play()
                if (_uiState.value.currentTrack?.id == track.id) {
                    loadingTrackId = null
                    endFadeTriggered = false
                }
                // Giữ isTransitioningTrack = true cho tới khi ExoPlayer thực sự STATE_READY để Android/OriginOS không hạ foreground lúc đang đệm!
                // Nâng cấp ảnh nhúng PNG cho thanh thông báo / Atomic Island chạy nền song song
                refreshNotificationArtwork()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                if (loadingTrackId == track.id) loadingTrackId = null
                if (track.source == TrackSource.YOUTUBE) {
                    InnerTubeClient.invalidateCachedStream(track.id)
                    PlaybackAudioCache.evict(context, track.id)
                }
                // Tự thử lại tối đa 4 lần khi mạng rớt/chập chờn lúc tối màn hình thay vì dừng nhạc im lặng!
                val nextAttempt = if (retriedErrorTrackId == track.id) retriedErrorCount + 1 else 1
                val retryDelay = computeRetryBackoffMs(nextAttempt)
                if (track.source == TrackSource.YOUTUBE && !userPaused && retryDelay != null &&
                    _uiState.value.currentTrack?.id == track.id
                ) {
                    retriedErrorTrackId = track.id
                    retriedErrorCount = nextAttempt
                    _uiState.update { it.copy(isBuffering = true, error = null) }
                    startLoading(track, startPositionMs = startPositionMs, delayBeforeMs = retryDelay)
                    return@launch
                }
                if (shouldAutoSkipAfterExhaustedError(userPaused, _uiState.value.queue.size, consecutiveAutoSkips)) {
                    consecutiveAutoSkips += 1
                    next()
                    return@launch
                }
                NotificationActionBridge.isTransitioningTrack = false
                NotificationActionBridge.onKeepAliveRequested?.invoke(false)
                persistPlaybackStateNow()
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

    private suspend fun renderNormalNotificationPng(url: String?): ByteArray? = withContext(Dispatchers.IO) {
        if (url.isNullOrBlank()) return@withContext null
        runCatching {
            val req = ImageRequest.Builder(context).data(url).size(288, 288).allowHardware(false).build()
            val bmp = ((imageLoader.execute(req) as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap ?: return@runCatching null
            val stream = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.PNG, 90, stream)
            stream.toByteArray()
        }.getOrNull()
    }

    private suspend fun renderVinylNotificationPng(url: String?): ByteArray? = withContext(Dispatchers.IO) {
        runCatching {
            val size = 320
            val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val cx = size / 2f
            val cy = size / 2f
            val radius = size / 2f - 4f

            // Nền đĩa than đen + các vòng rãnh bóng nhẹ
            val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF101218.toInt() }
            canvas.drawCircle(cx, cy, radius, discPaint)
            val groovePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = 0x22FFFFFF
            }
            listOf(0.92f, 0.83f, 0.74f).forEach { f -> canvas.drawCircle(cx, cy, radius * f, groovePaint) }

            // Ảnh bìa cắt tròn nằm giữa đĩa nhạc
            val srcBmp = if (!url.isNullOrBlank()) {
                val req = ImageRequest.Builder(context).data(url).size(256, 256).allowHardware(false).build()
                ((imageLoader.execute(req) as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
            } else null

            val coverR = radius * 0.62f
            if (srcBmp != null) {
                val shader = BitmapShader(srcBmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                val scale = (coverR * 2f) / minOf(srcBmp.width, srcBmp.height).coerceAtLeast(1)
                val matrix = Matrix().apply {
                    setScale(scale, scale)
                    postTranslate(cx - srcBmp.width * scale / 2f, cy - srcBmp.height * scale / 2f)
                }
                shader.setLocalMatrix(matrix)
                val coverPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader }
                canvas.drawCircle(cx, cy, coverR, coverPaint)
            } else {
                val fallbackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2EE6A6.toInt() }
                canvas.drawCircle(cx, cy, coverR, fallbackPaint)
            }

            // Viền sáng & lỗ trục giữa đĩa
            val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = 0x55FFFFFF
            }
            canvas.drawCircle(cx, cy, coverR, rimPaint)
            canvas.drawCircle(cx, cy, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0A0B0E.toInt() })
            canvas.drawCircle(cx, cy, 18f, rimPaint)

            val stream = ByteArrayOutputStream()
            out.compress(Bitmap.CompressFormat.PNG, 92, stream)
            out.recycle()
            stream.toByteArray()
        }.getOrNull()
    }

    private fun loadLyricsFor(track: Track, silentRefresh: Boolean = false) {
        lyricsJob?.cancel()
        lyricsLoadedTrackId = track.id
        lyricsLoadedDurationSec = track.durationSec
        val savedOffset = libraryStore.state.value.lyricsOffsets[track.id] ?: 0L
        val cachedOffline = offlineDownloadManager?.loadOfflineLyrics(track.id)
        if (cachedOffline != null && cachedOffline.lines.isNotEmpty()) {
            _lyrics.value = LyricsUiState(
                trackId = track.id,
                loading = false,
                data = cachedOffline,
                versionIndex = 0,
                offsetMs = savedOffset,
            )
            return
        }
        if (!silentRefresh || _lyrics.value.trackId != track.id) {
            _lyrics.value = LyricsUiState(trackId = track.id, loading = true, data = null, versionIndex = 0, offsetMs = savedOffset)
        }
        lyricsJob = scope.launch {
            val result = LyricsClient.fetchLyrics(track)
            if (_uiState.value.currentTrack?.id == track.id) {
                val curOff = libraryStore.state.value.lyricsOffsets[track.id] ?: 0L
                _lyrics.value = LyricsUiState(
                    trackId = track.id,
                    loading = false,
                    data = result,
                    versionIndex = 0,
                    offsetMs = curOff,
                )
            }
        }
    }

    /** Chuyển sang bản lời đồng bộ khác (vd: bản Studio ↔ bản MV) nếu LRCLIB có nhiều phiên bản. */
    fun cycleLyricsVersion() {
        val cur = _lyrics.value
        val data = cur.data ?: return
        if (data.alternates.size < 2) return
        val nextIdx = (cur.versionIndex + 1) % data.alternates.size
        val nextLines = data.alternates[nextIdx]
        _lyrics.value = cur.copy(
            data = data.copy(lines = nextLines),
            versionIndex = nextIdx,
        )
    }

    /** Lưu độ lệch nhịp lời bền vững theo từng bài (tự đồng bộ Cloud, mở lại app vẫn nhớ chuẩn). */
    fun setTrackLyricsOffsetMs(offsetMs: Long) {
        val id = _uiState.value.currentTrack?.id ?: return
        val clamped = offsetMs.coerceIn(-15_000L, 15_000L)
        libraryStore.setTrackLyricsOffset(id, clamped)
        if (_lyrics.value.trackId == id) {
            _lyrics.value = _lyrics.value.copy(offsetMs = clamped)
        }
    }

    private fun prefetchNextTrack() {
        val st = _uiState.value
        val disliked = libraryStore.state.value.dislikedIds
        val eligible = st.queue.indices.filter { st.queue[it].id !in disliked }
        if (eligible.isEmpty()) return

        // Nếu đang bật trộn bài: xem trước 2 bài kế tiếp từ bộ bài trộn Fisher-Yates để prefetch chuẩn 100% (không làm xáo trộn deck!)
        val upcomingIndices = if (st.shuffle && eligible.size > 1) {
            val peeked = peekShuffleIndices(
                queueIds = st.queue.map { it.id },
                currentIndex = st.currentIndex,
                eligibleIndices = eligible,
                deck = shuffleBag,
                currentId = st.currentTrack?.id,
                maxCount = 2,
            )
            plannedNextIndex = peeked.firstOrNull()
            peeked
        } else {
            plannedNextIndex = null
            planUpcomingIndices(
                currentIndex = st.currentIndex,
                eligibleIndices = eligible,
                shuffle = false,
                lockedList = queueOrigin != QueueOrigin.AUTO_RADIO || st.repeatMode == RepeatMode.ALL,
                plannedShuffleIndex = null,
                maxCount = 2,
            )
        }
        val upcomingTracks = upcomingIndices
            .mapNotNull { st.queue.getOrNull(it) }
            .filter { it.source == TrackSource.YOUTUBE && offlineDownloadManager?.isDownloaded(it.id) != true }
        if (upcomingTracks.isEmpty()) return

        prefetchJob?.cancel()
        prefetchJob = scope.launch(Dispatchers.IO) {
            // Nhường toàn bộ băng thông 3.5s đầu cho bài đang phát nạp đầy đệm trước, tránh tranh mạng gây khựng đầu bài
            delay(3_500L)
            // Bài kế tiếp #1: làm ấm ảnh bìa 600px + giải mã sẵn URL (KHÔNG tải mảnh 384KB gây reconnect giữa bài!)
            val first = upcomingTracks.first()
            first.highResThumb(600)?.let { artUrl ->
                runCatching {
                    Coil.imageLoader(context).enqueue(ImageRequest.Builder(context).data(artUrl).build())
                }
            }
            runCatching { InnerTubeClient.resolveStream(first.id) }
            // Bài kế tiếp #2: giải mã sẵn URL vào streamCache để bấm Next liên tục không bị khựng
            upcomingTracks.getOrNull(1)?.let { second ->
                runCatching { InnerTubeClient.resolveStream(second.id) }
            }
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

    private fun startGentleFadeIn() {
        fadeInJob?.cancel()
        fadeInJob = scope.launch {
            val target = CrossfadeBridge.targetTrackVolume.coerceIn(0.15f, 1f)
            val steps = 10
            for (i in 1..steps) {
                val frac = i.toFloat() / steps.toFloat()
                controller?.volume = ((0.12f + 0.88f * frac) * target).coerceIn(0.05f, target)
                delay(55L)
            }
            controller?.volume = target
        }
    }

    private fun resolveUpcomingCrossfadeTarget(): Pair<Int, Track>? {
        val st = _uiState.value
        val cur = st.currentTrack ?: return null
        if (st.repeatMode == RepeatMode.ONE) return null
        val disliked = libraryStore.state.value.dislikedIds
        val eligible = st.queue.indices.filter { st.queue[it].id !in disliked }
        if (eligible.isEmpty()) return null
        val nextIdx: Int = (if (st.shuffle && eligible.size > 1) {
            plannedNextIndex?.takeIf { it in eligible && it != st.currentIndex }
                ?: peekShuffleIndices(
                    queueIds = st.queue.map { it.id },
                    currentIndex = st.currentIndex,
                    eligibleIndices = eligible,
                    deck = shuffleBag,
                    currentId = cur.id,
                    maxCount = 1,
                ).firstOrNull()?.also { plannedNextIndex = it }
        } else if (queueOrigin != QueueOrigin.AUTO_RADIO || st.repeatMode == RepeatMode.ALL) {
            pickNextIndexInLockedList(st.currentIndex, eligible, shuffle = false)
        } else {
            val remaining = eligible.filter { it > st.currentIndex }
            val curIsVn = InnerTubeClient.isVietnameseTrack(cur.title, cur.artist)
            if (curIsVn) {
                remaining.firstOrNull { InnerTubeClient.isVietnameseTrack(st.queue[it].title, st.queue[it].artist) }
                    ?: remaining.firstOrNull()
            } else remaining.firstOrNull()
        }) ?: return null
        val track = st.queue.getOrNull(nextIdx) ?: return null
        if (track.id == cur.id) return null
        return nextIdx to track
    }

    /** Nạp sẵn bài kế tiếp vào Standby Deck trước 12 giây để lúc crossfade âm thanh chồng lên nhau trong 0ms. */
    private fun ensureStandbyPreparedForCrossfade() {
        val target = resolveUpcomingCrossfadeTarget() ?: return
        val (nextIdx, nextTrack) = target
        if (standbyPreparedTrackId == nextTrack.id || crossfadePrepJob?.isActive == true) return
        val curId = _uiState.value.currentTrack?.id ?: return
        standbyPreparedTrackId = nextTrack.id
        standbyPreparedIndex = nextIdx
        crossfadePrepJob = scope.launch {
            try {
                var isHls = false
                var standbyCacheKey: String? = null
                var nextLoudnessDb: Float? = null
                val offlineUri = offlineDownloadManager?.getLocalAudioUri(nextTrack.id)
                val mediaUri = if (offlineUri != null) {
                    offlineUri
                } else when (nextTrack.source) {
                    TrackSource.LOCAL -> Uri.parse(nextTrack.localUri ?: return@launch)
                    TrackSource.COMMUNITY -> Uri.parse(nextTrack.localUri ?: return@launch)
                    TrackSource.YOUTUBE -> {
                        val stream = withContext(Dispatchers.IO) { InnerTubeClient.resolveStream(nextTrack.id) }
                        isHls = stream.isHls
                        nextLoudnessDb = stream.loudnessDb
                        if (!isHls) {
                            standbyCacheKey = PlaybackAudioCache.cacheKeyFor(nextTrack.id, stream.routeMode, stream.bitrateKbps)
                        }
                        StreamHeaderRegistry.register(stream.url, stream.userAgent)
                        Uri.parse(stream.url)
                    }
                }
                standbyLoudnessDb = nextLoudnessDb
                if (_uiState.value.currentTrack?.id != curId) return@launch
                val artUrl = nextTrack.highResThumb(544)
                val meta = MediaMetadata.Builder()
                    .setTitle(nextTrack.title)
                    .setDisplayTitle(nextTrack.title)
                    .setArtist(nextTrack.artist)
                    .setSubtitle(nextTrack.artist)
                    .setAlbumTitle("Tecymisut")
                    .setIsPlayable(true)
                    .apply { if (!artUrl.isNullOrBlank()) setArtworkUri(Uri.parse(artUrl)) }
                    .build()
                val itemBuilder = MediaItem.Builder()
                    .setMediaId(nextTrack.id)
                    .setUri(mediaUri)
                    .setMediaMetadata(meta)
                if (isHls) {
                    itemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
                } else if (standbyCacheKey != null) {
                    itemBuilder.setCustomCacheKey(standbyCacheKey)
                }
                val lab = libraryStore.state.value.profile.audioLab
                val speed = if (lab.enabled) lab.playbackSpeed.coerceIn(0.5f, 2.0f) else 1.0f
                CrossfadeBridge.onPrepareStandby?.invoke(nextTrack.id, itemBuilder.build(), speed)
            } catch (_: Exception) {
                if (standbyPreparedTrackId == nextTrack.id) {
                    standbyPreparedTrackId = null
                    standbyPreparedIndex = null
                }
            }
        }
    }

    /** Chuyển bài chồng âm (Crossfade Equal-Power): bài cũ mờ dần trong khi bài mới đã vào tiếng cùng lúc! */
    private fun triggerOverlappingCrossfade(nextIdx: Int, nextTrack: Track, durationMs: Long): Boolean {
        val nextLoud = standbyLoudnessDb
        val normEnabled = libraryStore.state.value.profile.normalizeVolume
        val (normScale, normMb) = AudioLabEngine.computeNormalization(nextLoud, normEnabled)
        CrossfadeBridge.targetTrackVolume = normScale
        val ok = CrossfadeBridge.onExecuteCrossfade?.invoke(nextTrack.id, durationMs) == true
        if (!ok) {
            applyTrackNormalization(currentTrackLoudnessDb)
            return false
        }
        currentTrackLoudnessDb = nextLoud
        standbyLoudnessDb = null
        AudioLabEngine.setNormalizationMakeupGain(normEnabled, normMb)
        val isOff = offlineDownloadManager?.isDownloaded(nextTrack.id) == true
        val st = _uiState.value
        val prevTrack = st.currentTrack
        flushListenSession(endedNaturally = true)

        if (st.shuffle && prevTrack != null && prevTrack.id != nextTrack.id) {
            if (shuffleHistory.lastOrNull() != prevTrack.id) {
                shuffleHistory.addLast(prevTrack.id)
                while (shuffleHistory.size > 200) shuffleHistory.removeFirst()
            }
            shuffleBag.remove(nextTrack.id)
        }
        loadingTrackId = null
        handledEndForTrackId = null
        plannedNextIndex = null
        standbyPreparedTrackId = null
        standbyPreparedIndex = null
        retriedErrorTrackId = null
        retriedErrorCount = 0
        endFadeTriggered = false
        trackedSong = nextTrack
        trackedDurationMs = nextTrack.durationSec * 1000L
        accumulatedListenMs = 0L
        playingSinceMs = SystemClock.elapsedRealtime()
        completedCurrentRun = false
        lastGoodTrackId = nextTrack.id
        lastGoodPositionMs = 0L
        NotificationActionBridge.isSessionActive = true
        val incomingBuffering = controller?.playbackState == Player.STATE_BUFFERING

        _uiState.update {
            it.copy(
                currentIndex = nextIdx,
                currentTrack = nextTrack,
                isPlaying = true,
                isBuffering = incomingBuffering,
                audioBadge = if (isOff) "OFFLINE" else it.audioBadge,
                error = null,
            )
        }
        if (incomingBuffering) startBufferingStallWatchdog()
        _progress.value = PlaybackProgress(0L, nextTrack.durationSec * 1000L)
        extractCoverTint(nextTrack.highResThumb(256))
        loadLyricsFor(nextTrack)
        libraryStore.recordPlay(nextTrack)
        youTubeWatchSync?.onTrackStarted(nextTrack.id, nextTrack.title, nextTrack.durationSec)
        syncNotificationButtons()
        refreshNotificationArtwork()
        persistPlaybackStateNow()
        prefetchNextTrack()
        return true
    }

    private fun startProgressLoop() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (isActive) {
                syncProgressOnce()
                val now = SystemClock.elapsedRealtime()
                if (playingSinceMs > 0L) {
                    accumulatedListenMs += (now - playingSinceMs).coerceIn(0L, 2_000L)
                    playingSinceMs = now
                }
                val c = controller
                val prog = _progress.value
                val curId = _uiState.value.currentTrack?.id
                val mediaMatches = c != null && curId != null && loadingTrackId == null && c.currentMediaItem?.mediaId == curId
                val profile = libraryStore.state.value.profile
                val crossfadeSec = profile.crossfadeSec.coerceIn(0, 12)
                val crossfadeMs = crossfadeSec * 1000L
                val remaining = if (prog.durationMs > 0L) prog.durationMs - prog.positionMs else Long.MAX_VALUE
                val isCrossfading = CrossfadeBridge.onIsCrossfading?.invoke() == true

                // 1. Nạp sẵn bài kế tiếp vào Deck phụ khi còn <= (crossfade + 12) giây
                if (mediaMatches && crossfadeSec > 0 && _uiState.value.repeatMode != RepeatMode.ONE &&
                    prog.durationMs >= (crossfadeMs * 2L + 10_000L) &&
                    prog.positionMs > 4_000L &&
                    remaining in 1L..(crossfadeMs + 12_000L) &&
                    !endFadeTriggered && !isCrossfading
                ) {
                    ensureStandbyPreparedForCrossfade()
                }

                // 2. Khi chạm ngưỡng crossfadeSec giây cuối: kích hoạt chuyển bài chồng âm (Mochy style!)
                if (mediaMatches && crossfadeSec > 0 && _uiState.value.repeatMode != RepeatMode.ONE &&
                    prog.durationMs >= (crossfadeMs * 2L + 10_000L) &&
                    prog.positionMs > 5_000L &&
                    remaining in 1L..crossfadeMs &&
                    !endFadeTriggered && !isCrossfading
                ) {
                    val preparedId = standbyPreparedTrackId
                    val preparedIdx = standbyPreparedIndex
                    val preparedTrack = preparedIdx?.let { _uiState.value.queue.getOrNull(it) }
                    if (preparedId != null && preparedTrack != null && preparedTrack.id == preparedId &&
                        CrossfadeBridge.onIsStandbyReady?.invoke(preparedId) == true
                    ) {
                        endFadeTriggered = true
                        handledEndForTrackId = curId
                        val actualCrossfadeMs = remaining.coerceIn(1_200L, crossfadeMs)
                        if (triggerOverlappingCrossfade(preparedIdx, preparedTrack, actualCrossfadeMs)) {
                            delay(250L)
                            continue
                        }
                    }
                    // Fallback dự phòng nếu bài tiếp theo chưa kịp đệm (vd: mạng chậm / autoplay mới)
                    c!!.volume = (computeEndFadeVolume(remaining) * CrossfadeBridge.targetTrackVolume).coerceIn(0.02f, 1f)
                    if (remaining <= 550L && handledEndForTrackId != curId) {
                        endFadeTriggered = true
                        handledEndForTrackId = curId
                        pendingFadeIn = true
                        flushListenSession(endedNaturally = true)
                        handleTrackEnded()
                    }
                    delay(160L)
                } else {
                    val targetVol = CrossfadeBridge.targetTrackVolume
                    if (c != null && fadeInJob?.isActive != true && !isCrossfading && kotlin.math.abs(c.volume - targetVol) > 0.02f) {
                        c.volume = targetVol
                    }
                    delay(if (remaining in 1L..16_000L) 200L else 400L)
                }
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
        val cur = _uiState.value.currentTrack ?: return
        // Chỉ đọc tiến độ khi ExoPlayer thực sự đang nạp đúng bài hiện tại và không ở trạng thái lỗi/IDLE
        if (loadingTrackId != null || c.currentMediaItem?.mediaId != cur.id) return
        if (c.playbackState == Player.STATE_IDLE || c.playerError != null) return
        val rawPos = c.currentPosition.coerceAtLeast(0L)
        // Chặn tuyệt đối lỗi ExoPlayer chớp về 0ms khi rớt mạng rồi ghi đè mất mốc giây đang nghe!
        if (rawPos == 0L && lastGoodTrackId == cur.id && lastGoodPositionMs > 3_000L && !c.isPlaying) {
            return
        }
        val dur = c.duration.takeIf { it > 0L } ?: (cur.durationSec * 1000L)
        if (dur > 0L) trackedDurationMs = dur
        if (rawPos > 0L) {
            lastGoodTrackId = cur.id
            lastGoodPositionMs = rawPos
        }
        _progress.value = PlaybackProgress(positionMs = rawPos, durationMs = dur)
        youTubeWatchSync?.onProgressTick(
            videoId = cur.id,
            positionMs = rawPos,
            isPlaying = c.isPlaying,
            durationSec = (dur / 1000L).toInt().coerceAtLeast(cur.durationSec),
        )
        val nowMs = SystemClock.elapsedRealtime()
        if (nowMs - lastStatePersistMs >= 8_000L) {
            lastStatePersistMs = nowMs
            persistPlaybackStateNow()
        }
    }

    /** Lưu nhanh hàng đợi, bài đang nghe và đúng vị trí giây hiện tại để mở lại app không bị mất/reset về 0. */
    fun persistPlaybackStateNow() {
        val st = _uiState.value
        val cur = st.currentTrack ?: return
        val posMs = maxOf(
            if (loadingTrackId == null && controller?.currentMediaItem?.mediaId == cur.id) {
                controller?.currentPosition?.coerceAtLeast(0L) ?: 0L
            } else 0L,
            _progress.value.positionMs.coerceAtLeast(0L),
            if (lastGoodTrackId == cur.id) lastGoodPositionMs else 0L,
        )
        val durMs = _progress.value.durationMs.takeIf { it > 0L } ?: (cur.durationSec * 1000L)
        val raw = encodePlaybackStateJson(
            currentTrack = cur,
            queue = st.queue,
            currentIndex = st.currentIndex,
            positionMs = posMs,
            durationMs = durMs,
            shuffle = st.shuffle,
            repeatMode = st.repeatMode,
            queueOrigin = queueOrigin,
            queueLabel = st.queueLabel,
        )
        runCatching {
            context.getSharedPreferences(PLAYBACK_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SAVED_STATE, raw)
                .apply()
        }
    }

    private fun restoreSavedPlaybackState() {
        val raw = runCatching {
            context.getSharedPreferences(PLAYBACK_PREFS, Context.MODE_PRIVATE)
                .getString(KEY_SAVED_STATE, null)
        }.getOrNull() ?: return
        val saved = decodePlaybackStateJson(raw) ?: return
        userPaused = true
        queueOrigin = saved.queueOrigin
        _uiState.update {
            it.copy(
                queue = saved.queue,
                currentIndex = saved.currentIndex,
                currentTrack = saved.currentTrack,
                shuffle = saved.shuffle,
                repeatMode = saved.repeatMode,
                queueOrigin = saved.queueOrigin,
                queueLabel = saved.queueLabel,
                isPlaying = false,
                isBuffering = false,
                error = null,
            )
        }
        _progress.value = PlaybackProgress(
            positionMs = saved.positionMs,
            durationMs = saved.durationMs.takeIf { it > 0L } ?: (saved.currentTrack.durationSec * 1000L),
        )
        trackedSong = saved.currentTrack
        trackedDurationMs = _progress.value.durationMs
        lastGoodTrackId = saved.currentTrack.id
        lastGoodPositionMs = saved.positionMs
        if (saved.shuffle) {
            resetShuffleBag(saved.queue, saved.currentTrack.id)
        }
        extractCoverTint(saved.currentTrack.highResThumb(256))
        loadLyricsFor(saved.currentTrack)
    }

    fun release() {
        flushListenSession()
        youTubeWatchSync?.flushCurrentSession(final = true)
        progressJob?.cancel()
        fadeInJob?.cancel()
        bufferingWatchdogJob?.cancel()
        crossfadePrepJob?.cancel()
        CrossfadeBridge.onCancelCrossfade?.invoke()
        sleepJob?.cancel()
        autoplayJob?.cancel()
        loadJob?.cancel()
        probeJob?.cancel()
        NotificationActionBridge.onToggleLike = null
        NotificationActionBridge.onCycleRepeat = null
        NotificationActionBridge.onNext = null
        NotificationActionBridge.onPrev = null
        NotificationActionBridge.onNetworkAvailable = null
        NotificationActionBridge.onNetworkChanged = null
        CrossfadeBridge.onStandbyError = null
        NotificationActionBridge.isSessionActive = false
        NotificationActionBridge.isTransientFocusLoss = false
        NotificationActionBridge.isTransitioningTrack = false
        NotificationActionBridge.onKeepAliveRequested?.invoke(false)
        tintJob?.cancel()
        lyricsJob?.cancel()
        prefetchJob?.cancel()
        controller?.removeListener(listener)
        controller?.release()
        controller = null
        scope.cancel()
    }

    companion object {
        const val END_FADE_WINDOW_MS: Long = 5_000L
        private const val PLAYBACK_PREFS = "tecymisut_playback_v1"
        private const val KEY_SAVED_STATE = "last_playback_state"
        private const val MAX_PERSISTED_QUEUE = 100

        internal data class SavedPlaybackState(
            val currentTrack: Track,
            val queue: List<Track>,
            val currentIndex: Int,
            val positionMs: Long,
            val durationMs: Long,
            val shuffle: Boolean,
            val repeatMode: RepeatMode,
            val queueOrigin: QueueOrigin,
            val queueLabel: String?,
        )

        internal fun encodePlaybackStateJson(
            currentTrack: Track,
            queue: List<Track>,
            currentIndex: Int,
            positionMs: Long,
            durationMs: Long,
            shuffle: Boolean,
            repeatMode: RepeatMode,
            queueOrigin: QueueOrigin,
            queueLabel: String?,
        ): String {
            // Cắt cửa sổ tối đa 100 bài quanh bài đang nghe để SharedPreferences gọn nhẹ & giữ nguyên vị trí
            val safeQueue = if (queue.isEmpty()) listOf(currentTrack) else queue
            val safeIdx = currentIndex.takeIf { it in safeQueue.indices }
                ?: safeQueue.indexOfFirst { it.id == currentTrack.id }.coerceAtLeast(0)
            val start = if (safeQueue.size > MAX_PERSISTED_QUEUE) {
                (safeIdx - MAX_PERSISTED_QUEUE / 2).coerceIn(0, safeQueue.size - MAX_PERSISTED_QUEUE)
            } else 0
            val sliced = safeQueue.subList(start, (start + MAX_PERSISTED_QUEUE).coerceAtMost(safeQueue.size))
            val adjustedIdx = (safeIdx - start).coerceIn(0, sliced.lastIndex)
            val qArr = JSONArray()
            sliced.forEach { qArr.put(trackToJson(it)) }
            return JSONObject()
                .put("currentTrack", trackToJson(currentTrack))
                .put("queue", qArr)
                .put("currentIndex", adjustedIdx)
                .put("positionMs", positionMs.coerceAtLeast(0L))
                .put("durationMs", durationMs.coerceAtLeast(0L))
                .put("shuffle", shuffle)
                .put("repeatMode", repeatMode.name)
                .put("queueOrigin", queueOrigin.name)
                .put("queueLabel", queueLabel ?: JSONObject.NULL)
                .toString()
        }

        internal fun decodePlaybackStateJson(raw: String?): SavedPlaybackState? {
            if (raw.isNullOrBlank()) return null
            return runCatching {
                val root = JSONObject(raw)
                val cur = jsonToTrack(root.optJSONObject("currentTrack") ?: return@runCatching null) ?: return@runCatching null
                val qArr = root.optJSONArray("queue")
                val q = mutableListOf<Track>()
                if (qArr != null) {
                    for (i in 0 until qArr.length()) {
                        jsonToTrack(qArr.optJSONObject(i) ?: continue)?.let { q.add(it) }
                    }
                }
                val finalQueue = if (q.isEmpty()) listOf(cur) else q
                val idx = root.optInt("currentIndex", -1).takeIf { it in finalQueue.indices }
                    ?: finalQueue.indexOfFirst { it.id == cur.id }.coerceAtLeast(0)
                val rep = runCatching { RepeatMode.valueOf(root.optString("repeatMode")) }.getOrDefault(RepeatMode.OFF)
                val org = runCatching { QueueOrigin.valueOf(root.optString("queueOrigin")) }.getOrDefault(QueueOrigin.AUTO_RADIO)
                val lbl = root.optString("queueLabel").takeIf { it.isNotBlank() && it != "null" }
                SavedPlaybackState(
                    currentTrack = cur,
                    queue = finalQueue,
                    currentIndex = idx,
                    positionMs = root.optLong("positionMs", 0L).coerceAtLeast(0L),
                    durationMs = root.optLong("durationMs", cur.durationSec * 1000L).coerceAtLeast(0L),
                    shuffle = root.optBoolean("shuffle", false),
                    repeatMode = rep,
                    queueOrigin = org,
                    queueLabel = lbl,
                )
            }.getOrNull()
        }

        private fun trackToJson(t: Track): JSONObject = JSONObject()
            .put("id", t.id)
            .put("title", t.title)
            .put("artist", t.artist)
            .put("durationSec", t.durationSec)
            .put("thumbUrl", t.thumbUrl ?: JSONObject.NULL)
            .put("source", t.source.name)
            .put("localUri", t.localUri ?: JSONObject.NULL)

        private fun jsonToTrack(o: JSONObject): Track? {
            val id = o.optString("id")
            if (id.isBlank()) return null
            val src = runCatching { TrackSource.valueOf(o.optString("source")) }.getOrDefault(TrackSource.YOUTUBE)
            return Track(
                id = id,
                title = o.optString("title").ifBlank { "Không rõ tên bài" },
                artist = o.optString("artist").ifBlank { "Không rõ nghệ sĩ" },
                durationSec = o.optInt("durationSec", 0).coerceAtLeast(0),
                thumbUrl = o.optString("thumbUrl").takeIf { it.isNotBlank() && it != "null" },
                source = src,
                localUri = o.optString("localUri").takeIf { it.isNotBlank() && it != "null" },
            )
        }

        /** Chỉ cho phép xử lý kết thúc bài khi đúng bài đang phát đã nạp xong và chưa được xử lý trước đó. */
        internal fun shouldHandleTrackEnd(
            loadingTrackId: String?,
            playerMediaId: String?,
            currentTrackId: String?,
            handledEndForTrackId: String?,
        ): Boolean {
            if (currentTrackId.isNullOrBlank()) return false
            if (loadingTrackId != null) return false
            if (playerMediaId != currentTrackId) return false
            if (handledEndForTrackId == currentTrackId) return false
            return true
        }

        /** Lên danh sách tối đa 2 chỉ mục bài kế tiếp để prefetch & làm ấm cache (hỗ trợ cả trộn bài & quay vòng cuối playlist). */
        internal fun planUpcomingIndices(
            currentIndex: Int,
            eligibleIndices: List<Int>,
            shuffle: Boolean,
            lockedList: Boolean,
            plannedShuffleIndex: Int?,
            maxCount: Int = 2,
        ): List<Int> {
            if (eligibleIndices.isEmpty() || maxCount <= 0) return emptyList()
            val out = LinkedHashSet<Int>()
            if (shuffle && plannedShuffleIndex != null && plannedShuffleIndex in eligibleIndices && plannedShuffleIndex != currentIndex) {
                out.add(plannedShuffleIndex)
            }
            val after = eligibleIndices.filter { it > currentIndex }
            for (idx in after) {
                if (out.size >= maxCount) break
                out.add(idx)
            }
            if (lockedList && out.size < maxCount) {
                for (idx in eligibleIndices) {
                    if (out.size >= maxCount) break
                    if (idx != currentIndex) out.add(idx)
                }
            }
            return out.toList()
        }

        /**
         * Rút (hoặc xem trước) chỉ mục bài kế tiếp từ bộ bài trộn Fisher-Yates không lặp:
         * phát trọn vẹn 100% bài trong danh sách mới xáo lại vòng mới, và cấm trùng liền kề khi sang vòng mới.
         */
        internal fun drawFromShuffleDeck(
            queueIds: List<String>,
            currentIndex: Int,
            eligibleIndices: List<Int>,
            deck: ArrayDeque<String>,
            currentId: String? = queueIds.getOrNull(currentIndex),
            consume: Boolean = true,
            rng: Random = Random,
        ): Int? {
            if (eligibleIndices.isEmpty()) return null
            if (eligibleIndices.size == 1) return eligibleIndices.first()
            val idToIdx = HashMap<String, Int>(eligibleIndices.size * 2)
            for (i in eligibleIndices) {
                queueIds.getOrNull(i)?.let { idToIdx.putIfAbsent(it, i) }
            }
            // Dọn các bài không còn hợp lệ hoặc trùng bài đang phát ở đầu bộ bài
            while (deck.isNotEmpty()) {
                val head = deck.first()
                val idx = idToIdx[head]
                if (idx != null && idx != currentIndex && head != currentId) {
                    if (consume) deck.removeFirst()
                    return idx
                }
                deck.removeFirst()
            }
            // Đã phát hết trọn vẹn 1 vòng -> xáo toàn bộ danh sách bằng Fisher-Yates cho vòng mới
            val fresh = idToIdx.keys.toMutableList()
            fresh.shuffle(rng)
            if (fresh.size > 1 && fresh.first() == currentId) {
                val swapIdx = 1 + rng.nextInt(fresh.size - 1)
                val tmp = fresh[0]
                fresh[0] = fresh[swapIdx]
                fresh[swapIdx] = tmp
            }
            deck.addAll(fresh)
            val pickedId = if (consume) deck.removeFirstOrNull() else deck.firstOrNull()
            return pickedId?.let { idToIdx[it] } ?: eligibleIndices.firstOrNull { it != currentIndex }
        }

        /** Xem trước tối đa [maxCount] bài sắp phát trong bộ bài trộn để prefetch 0ms mà không tiêu thụ bộ bài. */
        internal fun peekShuffleIndices(
            queueIds: List<String>,
            currentIndex: Int,
            eligibleIndices: List<Int>,
            deck: ArrayDeque<String>,
            currentId: String? = queueIds.getOrNull(currentIndex),
            maxCount: Int = 2,
            rng: Random = Random,
        ): List<Int> {
            if (eligibleIndices.isEmpty() || maxCount <= 0) return emptyList()
            val first = drawFromShuffleDeck(queueIds, currentIndex, eligibleIndices, deck, currentId, consume = false, rng = rng)
                ?: return emptyList()
            val out = LinkedHashSet<Int>()
            out.add(first)
            if (out.size < maxCount) {
                val idToIdx = HashMap<String, Int>(eligibleIndices.size * 2)
                for (i in eligibleIndices) queueIds.getOrNull(i)?.let { idToIdx.putIfAbsent(it, i) }
                for (id in deck) {
                    if (out.size >= maxCount) break
                    val idx = idToIdx[id]
                    if (idx != null && idx != currentIndex) out.add(idx)
                }
            }
            return out.toList()
        }

        /** Chọn chỉ mục bài kế tiếp khi đang phát trong Playlist / Yêu thích / Album (luôn ở trong danh sách, không nhảy ra ngoài). */
        internal fun pickNextIndexInLockedList(
            currentIndex: Int,
            eligibleIndices: List<Int>,
            shuffle: Boolean,
        ): Int? {
            if (eligibleIndices.isEmpty()) return null
            if (eligibleIndices.size == 1) return eligibleIndices.first()
            if (shuffle) {
                val others = eligibleIndices.filter { it != currentIndex }
                return others[Random.nextInt(others.size)]
            }
            return eligibleIndices.firstOrNull { it > currentIndex } ?: eligibleIndices.first()
        }

        /** Tính âm lượng giảm dần êm mượt ở 5 giây cuối bài hát trước khi chuyển bài tiếp theo. */
        internal fun computeEndFadeVolume(remainingMs: Long, fadeWindowMs: Long = END_FADE_WINDOW_MS): Float {
            if (remainingMs >= fadeWindowMs) return 1f
            if (remainingMs <= 450L) return 0.04f
            val t = ((remainingMs - 450L).toFloat() / (fadeWindowMs - 450L).toFloat()).coerceIn(0f, 1f)
            return (0.04f + 0.96f * t * kotlin.math.sqrt(t)).coerceIn(0.04f, 1f)
        }

        private const val MAX_RECOVERY_ATTEMPTS = 4
        private const val MAX_CONSECUTIVE_AUTO_SKIPS = 3

        /** Backoff tự phục hồi (ms) khi rớt mạng / lỗi giải mã stream ở nền; trả null khi hết lượt thử. */
        internal fun computeRetryBackoffMs(attempt: Int): Long? = when (attempt) {
            1 -> 500L
            2 -> 1_400L
            3 -> 2_800L
            MAX_RECOVERY_ATTEMPTS -> 4_800L
            else -> null
        }

        /** Chỉ đánh dấu userPaused khi thực sự do người dùng bấm dừng, rút tai nghe hoặc mất AudioFocus vĩnh viễn (bỏ qua lúc tạm dừng ngắn hạn do âm khóa màn hình / thông báo / cuộc gọi). */
        internal fun shouldMarkUserPaused(
            playWhenReady: Boolean,
            reason: Int,
            isTransientFocusLoss: Boolean,
        ): Boolean {
            if (playWhenReady || isTransientFocusLoss) return false
            return reason == Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST ||
                reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY ||
                reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS
        }

        /** Chỉ tự nạp lại bài khi mạng hồi lại nếu trình phát đã thực sự lỗi/dừng (IDLE), TUYỆT ĐỐI không ngắt ngang khi đang đệm bình thường! */
        internal fun shouldAutoRecoverOnNetworkBack(
            userPaused: Boolean,
            hasTrack: Boolean,
            isPlaying: Boolean,
            hasError: Boolean,
            playbackState: Int,
        ): Boolean {
            if (userPaused || !hasTrack || isPlaying) return false
            return hasError || playbackState == Player.STATE_IDLE
        }

        /** Tự chuyển bài kế tiếp khi một bài hỏng hoàn toàn ở nền (tối đa 3 lần liên tiếp để tránh vòng lặp vô tận khi mất mạng hẳn). */
        internal fun shouldAutoSkipAfterExhaustedError(
            userPaused: Boolean,
            queueSize: Int,
            consecutiveAutoSkips: Int,
        ): Boolean = !userPaused && queueSize > 1 && consecutiveAutoSkips < MAX_CONSECUTIVE_AUTO_SKIPS

        /** Chèn bài vào ngay sau bài đang phát (gỡ bản trùng nếu đã nằm đâu đó trong hàng đợi, giữ vững currentIndex). */
        internal fun insertPlayNext(queue: List<Track>, currentIndex: Int, track: Track): Pair<List<Track>, Int> {
            if (queue.isEmpty()) return listOf(track) to 0
            val safeCur = currentIndex.coerceIn(0, queue.lastIndex)
            if (queue[safeCur].id == track.id) return queue to safeCur
            var adjCur = safeCur
            val list = ArrayList<Track>(queue.size + 1)
            queue.forEachIndexed { idx, t ->
                if (t.id == track.id) {
                    if (idx < safeCur) adjCur -= 1
                } else {
                    list.add(t)
                }
            }
            val insertAt = (adjCur + 1).coerceIn(0, list.size)
            list.add(insertAt, track)
            return list to adjCur.coerceIn(0, list.lastIndex)
        }

        /** Thêm bài vào cuối hàng đợi (gỡ bản trùng ở vị trí khác nếu có, giữ nguyên bài đang phát). */
        internal fun appendToQueue(queue: List<Track>, currentIndex: Int, track: Track): Pair<List<Track>, Int> {
            if (queue.isEmpty()) return listOf(track) to 0
            val safeCur = currentIndex.coerceIn(0, queue.lastIndex)
            if (queue[safeCur].id == track.id) return queue to safeCur
            var adjCur = safeCur
            val list = ArrayList<Track>(queue.size + 1)
            queue.forEachIndexed { idx, t ->
                if (t.id == track.id) {
                    if (idx < safeCur) adjCur -= 1
                } else {
                    list.add(t)
                }
            }
            list.add(track)
            return list to adjCur.coerceIn(0, list.lastIndex)
        }

        /** Đổi vị trí 1 bài trong hàng đợi và tự cập nhật currentIndex bám đúng bài đang phát. */
        internal fun moveQueueTrack(
            queue: List<Track>,
            currentIndex: Int,
            fromIndex: Int,
            toIndex: Int,
        ): Pair<List<Track>, Int> {
            if (fromIndex !in queue.indices || toIndex !in queue.indices || fromIndex == toIndex) {
                return queue to currentIndex
            }
            val list = queue.toMutableList()
            val moved = list.removeAt(fromIndex)
            list.add(toIndex, moved)
            val newCur = when {
                currentIndex == fromIndex -> toIndex
                fromIndex < currentIndex && toIndex >= currentIndex -> currentIndex - 1
                fromIndex > currentIndex && toIndex <= currentIndex -> currentIndex + 1
                else -> currentIndex
            }
            return list to newCur
        }
    }
}

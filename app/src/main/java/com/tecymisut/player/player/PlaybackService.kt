package com.tecymisut.player.player

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes as AndroidAudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheWriter
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaNotification
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.tecymisut.player.MainActivity
import com.tecymisut.player.R
import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.data.ResolvedStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Request
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Lưu User-Agent khớp với client YouTube vừa giải mã link, để ExoPlayer gửi đúng header tránh 403.
 */
object StreamHeaderRegistry {
    private val map = ConcurrentHashMap<String, String>()

    fun register(url: String, userAgent: String) {
        if (map.size > 64) map.clear()
        map[url] = userAgent
    }

    fun userAgentFor(url: String): String = map[url] ?: InnerTubeClient.DEFAULT_USER_AGENT
}

/**
 * Bộ nhớ đệm âm thanh 50 MB (LRU) dùng chung giữa ExoPlayer và tiến trình làm ấm bài kế tiếp:
 * - Tải sẵn 384 KB đầu (~5 giây nhạc + header MP4) của bài kế tiếp trong danh sách ngay lúc bài hiện tại đang phát.
 * - Khi chuyển bài / bấm Next, ExoPlayer đọc thẳng từ bộ nhớ máy (< 50ms) thay vì đợi mạng.
 */
@OptIn(UnstableApi::class)
object PlaybackAudioCache {
    private const val MAX_CACHE_BYTES = 50L * 1024L * 1024L
    private const val PREWARM_BYTES = 384L * 1024L

    @Volatile
    private var simpleCache: SimpleCache? = null

    fun cacheKeyFor(videoId: String): String = "yt_v1_$videoId"

    @Synchronized
    private fun getCache(context: Context): SimpleCache {
        simpleCache?.let { return it }
        val appCtx = context.applicationContext
        val dir = File(appCtx.cacheDir, "audio_stream_cache")
        return SimpleCache(
            dir,
            LeastRecentlyUsedCacheEvictor(MAX_CACHE_BYTES),
            StandaloneDatabaseProvider(appCtx),
        ).also { simpleCache = it }
    }

    fun buildOkHttpUpstream(context: Context): DataSource.Factory {
        val dynamicCallFactory = Call.Factory { request: Request ->
            val ua = StreamHeaderRegistry.userAgentFor(request.url.toString())
            val req = request.newBuilder().header("User-Agent", ua).build()
            InnerTubeClient.playbackHttpClient.newCall(req)
        }
        val httpFactory = OkHttpDataSource.Factory(dynamicCallFactory)
        return DefaultDataSource.Factory(context.applicationContext, httpFactory)
    }

    fun buildCacheDataSourceFactory(context: Context, upstreamFactory: DataSource.Factory): CacheDataSource.Factory =
        CacheDataSource.Factory()
            .setCache(getCache(context))
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

    fun evict(context: Context, videoId: String) {
        runCatching {
            getCache(context).removeResource(cacheKeyFor(videoId))
        }
    }

    /** Tải sẵn 384 KB đầu của bài kế tiếp vào SimpleCache (bỏ qua ngay nếu đã nằm sẵn trong cache). */
    suspend fun prewarmTrack(context: Context, videoId: String, stream: ResolvedStream) {
        if (stream.isHls) return
        withContext(Dispatchers.IO) {
            runCatching {
                StreamHeaderRegistry.register(stream.url, stream.userAgent)
                val cache = getCache(context)
                val key = cacheKeyFor(videoId)
                if (cache.getCachedBytes(key, 0L, PREWARM_BYTES) >= PREWARM_BYTES) return@runCatching
                val dataSource = buildCacheDataSourceFactory(context, buildOkHttpUpstream(context))
                    .createDataSourceForDownloading()
                val spec = DataSpec.Builder()
                    .setUri(stream.url)
                    .setKey(key)
                    .setPosition(0L)
                    .setLength(PREWARM_BYTES)
                    .build()
                CacheWriter(dataSource, spec, ByteArray(16 * 1024), null).cache()
            }
        }
    }
}

/**
 * Cầu nối gọn nhẹ giữa thanh thông báo hệ thống / OriginOS Atomic Island và PlayerController.
 */
object NotificationActionBridge {
    const val ACTION_TOGGLE_LIKE = "com.tecymisut.ACTION_TOGGLE_LIKE"
    const val ACTION_CYCLE_REPEAT = "com.tecymisut.ACTION_CYCLE_REPEAT"
    const val VIVO_SUPPORT_ACTION = "com.vivo.musicwidgetmix.support.service"

    @Volatile var systemDynamicIslandEnabled: Boolean = true
    @Volatile var isTransitioningTrack: Boolean = false
    @Volatile var onToggleLike: (() -> Unit)? = null
    @Volatile var onCycleRepeat: (() -> Unit)? = null
    @Volatile var onNext: (() -> Unit)? = null
    @Volatile var onPrev: (() -> Unit)? = null
    @Volatile var onUpdateCustomLayout: ((isLiked: Boolean, repeatMode: RepeatMode) -> Unit)? = null
    @Volatile var liveArtworkTrackId: String? = null
    @Volatile var liveArtworkBytes: ByteArray? = null
    @Volatile var onRefreshNotification: (() -> Unit)? = null
    @Volatile var onKeepAliveRequested: ((Boolean) -> Unit)? = null
    @Volatile var onNetworkAvailable: (() -> Unit)? = null

    fun setLiveArtwork(trackId: String, bytes: ByteArray?) {
        liveArtworkTrackId = trackId
        liveArtworkBytes = bytes
        onRefreshNotification?.invoke()
    }
}

/**
 * Bộ trộn chuyển bài chồng âm (Crossfade Equal-Power kiểu Mochy/Spotify) chạy trực tiếp trên 2 ExoPlayer deck trong PlaybackService.
 */
object CrossfadeBridge {
    @Volatile var onPrepareStandby: ((trackId: String, item: MediaItem, speed: Float) -> Unit)? = null
    @Volatile var onIsStandbyReady: ((trackId: String) -> Boolean)? = null
    @Volatile var onExecuteCrossfade: ((trackId: String, durationMs: Long) -> Boolean)? = null
    @Volatile var onCancelCrossfade: (() -> Unit)? = null
    @Volatile var onIsCrossfading: (() -> Boolean)? = null

    /** Đường cong Equal-Power giữ âm lượng tổng không bị hụt ở giữa lúc 2 bài chồng lên nhau. */
    fun computeEqualPowerGains(progress: Float): Pair<Float, Float> {
        val t = progress.coerceIn(0f, 1f).toDouble()
        val outGain = kotlin.math.cos(t * Math.PI * 0.5).toFloat().coerceIn(0f, 1f)
        val inGain = kotlin.math.sin(t * Math.PI * 0.5).toFloat().coerceIn(0f, 1f)
        return outGain to inGain
    }
}

@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var deckA: ExoPlayer? = null
    private var deckB: ExoPlayer? = null
    private var activeDeck: ExoPlayer? = null
    private var standbyDeck: ExoPlayer? = null
    private var standbyTrackId: String? = null
    private var crossfadeRunnable: Runnable? = null
    private var crossfadeActive: Boolean = false

    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var hasAudioFocus: Boolean = false
    private var resumeOnFocusGain: Boolean = false
    private var duckMultiplier: Float = 1f

    // Giữ CPU & Wi-Fi tỉnh táo xuyên suốt lúc phát nhạc và lúc chuyển bài / giải mã link ở nền (chống Doze ngủ giữa chừng)
    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private val releaseLocksRunnable = Runnable { releaseSessionLocksNow() }

    @Suppress("DEPRECATION")
    private fun syncSessionLocks(active: Boolean) {
        mainHandler.removeCallbacks(releaseLocksRunnable)
        if (active) {
            runCatching {
                val wl = wakeLock ?: (getSystemService(Context.POWER_SERVICE) as? PowerManager)
                    ?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Tecymisut::PlaybackWakeLock")
                    ?.apply { setReferenceCounted(false) }
                    ?.also { wakeLock = it }
                // Gia hạn mỗi lần chuyển bài/phát để chống rò rỉ vĩnh viễn nhưng đủ dài cho bài dài + đệm nền
                wl?.acquire(15L * 60L * 1000L)
            }
            runCatching {
                val wfl = wifiLock ?: (applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager)?.let { wm ->
                    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                    } else {
                        WifiManager.WIFI_MODE_FULL_HIGH_PERF
                    }
                    wm.createWifiLock(mode, "Tecymisut::PlaybackWifiLock").apply { setReferenceCounted(false) }
                }?.also { wifiLock = it }
                if (wfl != null && !wfl.isHeld) wfl.acquire()
            }
        } else {
            // Đợi 30s rồi mới thả lock để nếu người dùng bấm phát lại ngay hoặc chuyển bài tự động thì không bị Doze cắt ngang
            mainHandler.postDelayed(releaseLocksRunnable, 30_000L)
        }
    }

    private fun releaseSessionLocksNow() {
        mainHandler.removeCallbacks(releaseLocksRunnable)
        runCatching { if (wakeLock?.isHeld == true) wakeLock?.release() }
        runCatching { if (wifiLock?.isHeld == true) wifiLock?.release() }
    }

    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                hasAudioFocus = true
                duckMultiplier = 1f
                if (!crossfadeActive) activeDeck?.volume = 1f
                if (resumeOnFocusGain) {
                    resumeOnFocusGain = false
                    activeDeck?.play()
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                duckMultiplier = 0.25f
                if (!crossfadeActive) activeDeck?.volume = 0.25f
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                val wasPlaying = activeDeck?.isPlaying == true || activeDeck?.playWhenReady == true
                resumeOnFocusGain = wasPlaying
                cancelCrossfadeInternal(keepActiveVolume = false)
                activeDeck?.pause()
            }
            AudioManager.AUDIOFOCUS_LOSS -> {
                hasAudioFocus = false
                resumeOnFocusGain = false
                cancelCrossfadeInternal(keepActiveVolume = false)
                activeDeck?.pause()
                syncSessionLocks(false)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun requestAudioFocusIfNeeded(): Boolean {
        if (hasAudioFocus) return true
        val am = audioManager ?: return true
        val res = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attrs = AndroidAudioAttributes.Builder()
                .setUsage(AndroidAudioAttributes.USAGE_MEDIA)
                .setContentType(AndroidAudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attrs)
                .setWillPauseWhenDucked(false)
                .setOnAudioFocusChangeListener(audioFocusListener, mainHandler)
                .build()
            focusRequest = req
            am.requestAudioFocus(req)
        } else {
            am.requestAudioFocus(audioFocusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        }
        hasAudioFocus = (res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED)
        return hasAudioFocus
    }

    @Suppress("DEPRECATION")
    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { am.abandonAudioFocusRequest(it) }
            focusRequest = null
        } else {
            am.abandonAudioFocus(audioFocusListener)
        }
        hasAudioFocus = false
    }

    private fun buildExoDeck(cacheDataSourceFactory: CacheDataSource.Factory): ExoPlayer {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        // Đệm sâu 25s..90s để vượt qua sóng yếu/chuyển 4G-WiFi không bị dừng giữa bài, vẫn khởi phát cực nhanh 450ms
        val resilientLoadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(25_000, 90_000, 450, 1_200)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
        val exo = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(cacheDataSourceFactory))
            .setLoadControl(resilientLoadControl)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ false)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
        exo.trackSelectionParameters = exo.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)
            .build()
        exo.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                AudioLabEngine.attachToSession(audioSessionId)
            }
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (exo === activeDeck) {
                    if (playWhenReady) {
                        requestAudioFocusIfNeeded()
                        syncSessionLocks(true)
                    } else if (!NotificationActionBridge.isTransitioningTrack && !crossfadeActive) {
                        syncSessionLocks(false)
                    }
                }
            }
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (exo !== activeDeck) return
                val needAlive = exo.playWhenReady ||
                    playbackState == Player.STATE_BUFFERING ||
                    NotificationActionBridge.isTransitioningTrack ||
                    crossfadeActive
                if (needAlive) {
                    if (playbackState == Player.STATE_READY && exo.playWhenReady) {
                        requestAudioFocusIfNeeded()
                    }
                    syncSessionLocks(true)
                } else if (playbackState == Player.STATE_IDLE || playbackState == Player.STATE_ENDED) {
                    syncSessionLocks(false)
                }
            }
        })
        return exo
    }

    private fun wrapSessionPlayer(exo: ExoPlayer): ForwardingPlayer = object : ForwardingPlayer(exo) {
        override fun play() {
            requestAudioFocusIfNeeded()
            syncSessionLocks(true)
            super.play()
        }

        override fun getMediaMetadata(): MediaMetadata {
            val base = super.getMediaMetadata()
            val curId = currentMediaItem?.mediaId
            val artBytes = NotificationActionBridge.liveArtworkBytes
            if (curId != null && curId == NotificationActionBridge.liveArtworkTrackId && artBytes != null) {
                return base.buildUpon()
                    .setArtworkData(artBytes, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
                    .build()
            }
            return base
        }

        override fun getAvailableCommands(): Player.Commands {
            return super.getAvailableCommands().buildUpon()
                .add(Player.COMMAND_SEEK_TO_NEXT)
                .add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
                .add(Player.COMMAND_SEEK_TO_PREVIOUS)
                .add(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
                .build()
        }

        override fun isCommandAvailable(command: Int): Boolean = when (command) {
            Player.COMMAND_SEEK_TO_NEXT,
            Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
            Player.COMMAND_SEEK_TO_PREVIOUS,
            Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM -> true
            else -> super.isCommandAvailable(command)
        }

        override fun hasNextMediaItem(): Boolean = true
        override fun hasPreviousMediaItem(): Boolean = true
        override fun seekToNext() { NotificationActionBridge.onNext?.invoke() }
        override fun seekToNextMediaItem() { NotificationActionBridge.onNext?.invoke() }
        override fun seekToPrevious() { NotificationActionBridge.onPrev?.invoke() }
        override fun seekToPreviousMediaItem() { NotificationActionBridge.onPrev?.invoke() }
    }

    private fun cancelCrossfadeInternal(keepActiveVolume: Boolean = true) {
        crossfadeRunnable?.let { mainHandler.removeCallbacks(it) }
        crossfadeRunnable = null
        crossfadeActive = false
        standbyTrackId = null
        runCatching {
            standbyDeck?.volume = 0f
            standbyDeck?.stop()
            standbyDeck?.clearMediaItems()
        }
        if (keepActiveVolume) {
            activeDeck?.volume = duckMultiplier
        }
    }

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager

        // Kênh thông báo riêng tương thích OriginOS Atomic Island / HyperOS / ColorOS / Android 16 Live Updates
        val delegateProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId("music_channel_01")
            .build()
            .apply {
                setSmallIcon(R.drawable.ic_notif_music)
            }

        val islandAwareProvider = object : MediaNotification.Provider {
            override fun createNotification(
                mediaSession: MediaSession,
                customLayout: ImmutableList<CommandButton>,
                actionFactory: MediaNotification.ActionFactory,
                onNotificationChangedCallback: MediaNotification.Provider.Callback,
            ): MediaNotification {
                val base = delegateProvider.createNotification(
                    mediaSession,
                    customLayout,
                    actionFactory,
                    onNotificationChangedCallback,
                )
                val notif = base.notification
                notif.visibility = Notification.VISIBILITY_PUBLIC
                notif.category = Notification.CATEGORY_TRANSPORT
                val extras = notif.extras ?: Bundle().also { notif.extras = it }
                if (NotificationActionBridge.systemDynamicIslandEnabled) {
                    val title = mediaSession.player.mediaMetadata.title?.toString()?.trim().orEmpty()
                    extras.putBoolean("android.requestPromotedOngoing", true)
                    if (title.isNotEmpty()) {
                        extras.putString("android.shortCriticalText", title.take(18))
                    }
                    if (mediaSession.player.isPlaying) {
                        notif.flags = notif.flags or Notification.FLAG_ONGOING_EVENT
                    }
                } else {
                    extras.putBoolean("android.requestPromotedOngoing", false)
                    extras.remove("android.shortCriticalText")
                }
                return base
            }

            override fun handleCustomCommand(
                session: MediaSession,
                action: String,
                extras: Bundle,
            ): Boolean = delegateProvider.handleCustomCommand(session, action, extras)
        }
        setMediaNotificationProvider(islandAwareProvider)

        val upstreamFactory = PlaybackAudioCache.buildOkHttpUpstream(this)
        val cacheDataSourceFactory = PlaybackAudioCache.buildCacheDataSourceFactory(this, upstreamFactory)

        val a = buildExoDeck(cacheDataSourceFactory)
        val b = buildExoDeck(cacheDataSourceFactory)
        deckA = a
        deckB = b
        activeDeck = a
        standbyDeck = b
        AudioLabEngine.attachToSession(a.audioSessionId)
        AudioLabEngine.attachToSession(b.audioSessionId)

        val sessionPlayer = wrapSessionPlayer(a)

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val sessionActivity = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val likeCmd = SessionCommand(NotificationActionBridge.ACTION_TOGGLE_LIKE, Bundle.EMPTY)
        val repeatCmd = SessionCommand(NotificationActionBridge.ACTION_CYCLE_REPEAT, Bundle.EMPTY)

        val callback = object : MediaSession.Callback {
            override fun onConnect(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
            ): MediaSession.ConnectionResult {
                val base = super.onConnect(session, controller)
                val sessionCommands = base.availableSessionCommands.buildUpon()
                    .add(likeCmd)
                    .add(repeatCmd)
                    .build()
                val playerCommands = base.availablePlayerCommands.buildUpon()
                    .add(Player.COMMAND_SEEK_TO_NEXT)
                    .add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
                    .add(Player.COMMAND_SEEK_TO_PREVIOUS)
                    .add(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
                    .build()
                return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                    .setAvailableSessionCommands(sessionCommands)
                    .setAvailablePlayerCommands(playerCommands)
                    .build()
            }

            override fun onCustomCommand(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                customCommand: SessionCommand,
                args: Bundle,
            ): ListenableFuture<SessionResult> {
                when (customCommand.customAction) {
                    NotificationActionBridge.ACTION_TOGGLE_LIKE -> NotificationActionBridge.onToggleLike?.invoke()
                    NotificationActionBridge.ACTION_CYCLE_REPEAT -> NotificationActionBridge.onCycleRepeat?.invoke()
                }
                return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
            }
        }

        mediaSession = MediaSession.Builder(this, sessionPlayer)
            .setSessionActivity(sessionActivity)
            .setCallback(callback)
            .build()
            .also { s ->
                s.setCustomLayout(buildCustomButtons(isLiked = false, repeatMode = RepeatMode.OFF))
            }

        NotificationActionBridge.onUpdateCustomLayout = { liked, repeat ->
            mediaSession?.setCustomLayout(buildCustomButtons(liked, repeat))
        }
        NotificationActionBridge.onRefreshNotification = {
            mainHandler.post {
                mediaSession?.let { s ->
                    runCatching { onUpdateNotification(s, false) }
                }
            }
        }
        NotificationActionBridge.onKeepAliveRequested = { alive ->
            mainHandler.post {
                syncSessionLocks(alive)
                if (alive) {
                    mediaSession?.let { s -> runCatching { onUpdateNotification(s, true) } }
                }
            }
        }
        // Tự động báo PlayerController khi mạng hồi lại hoặc đổi Wi-Fi ↔ 4G lúc tối màn hình
        runCatching {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            connectivityManager = cm
            if (cm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val cb = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        val caps = cm.getNetworkCapabilities(network)
                        if (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true) {
                            mainHandler.post { NotificationActionBridge.onNetworkAvailable?.invoke() }
                        }
                    }
                }
                networkCallback = cb
                cm.registerDefaultNetworkCallback(cb)
            }
        }

        CrossfadeBridge.onPrepareStandby = { trackId, item, speed ->
            mainHandler.post {
                val sd = standbyDeck ?: return@post
                if (crossfadeActive || standbyTrackId == trackId) return@post
                standbyTrackId = trackId
                sd.stop()
                sd.setMediaItem(item)
                sd.volume = 0f
                sd.setPlaybackSpeed(speed.coerceIn(0.5f, 2.0f))
                sd.playWhenReady = false
                sd.prepare()
            }
        }
        CrossfadeBridge.onIsStandbyReady = { trackId ->
            val sd = standbyDeck
            // Chỉ cho phép hoán đổi crossfade khi deck phụ đã thực sự STATE_READY (tránh nhảy sang bài đang kẹt mạng ở nền)
            standbyTrackId == trackId && sd != null &&
                sd.currentMediaItem?.mediaId == trackId &&
                sd.playbackState == Player.STATE_READY
        }
        CrossfadeBridge.onIsCrossfading = { crossfadeActive }
        CrossfadeBridge.onCancelCrossfade = {
            mainHandler.post { cancelCrossfadeInternal(keepActiveVolume = true) }
        }
        CrossfadeBridge.onExecuteCrossfade = { expectedTrackId, durationMs ->
            val outgoing = activeDeck
            val incoming = standbyDeck
            val session = mediaSession
            if (outgoing == null || incoming == null || session == null || standbyTrackId != expectedTrackId) {
                false
            } else {
                crossfadeRunnable?.let { mainHandler.removeCallbacks(it) }
                crossfadeActive = true
                standbyTrackId = null
                requestAudioFocusIfNeeded()
                syncSessionLocks(true)

                // Gắn Audio Lab cho bài mới TRƯỚC khi phát (không gỡ khỏi bài cũ!) để tránh vọt âm lượng DSP
                AudioLabEngine.attachToSession(incoming.audioSessionId)
                // Khởi phát ngay bài mới trên deck B với âm lượng ~0 trong khi deck A vẫn đang hát!
                incoming.volume = 0.01f
                incoming.play()

                // Hoán đổi Active Deck & gắn MediaSession sang bài mới không hề ngắt luồng âm thanh
                activeDeck = incoming
                standbyDeck = outgoing
                session.setPlayer(wrapSessionPlayer(incoming))

                val safeDur = durationMs.coerceIn(1_200L, 12_500L)
                val startAt = SystemClock.elapsedRealtime()
                val stepRunnable = object : Runnable {
                    override fun run() {
                        val elapsed = SystemClock.elapsedRealtime() - startAt
                        val t = (elapsed.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)
                        val (outGain, inGain) = CrossfadeBridge.computeEqualPowerGains(t)
                        // Bù nhẹ headroom ở giữa đoạn chồng âm khi bật Audio Lab để tránh cộng hưởng EQ/BassBoost bị to lên
                        val labHeadroom = if (AudioLabEngine.isEnabled()) {
                            1f - 0.18f * kotlin.math.sin(t.toDouble() * kotlin.math.PI).toFloat()
                        } else 1f
                        val scale = duckMultiplier * labHeadroom
                        outgoing.volume = (outGain * scale).coerceIn(0f, 1f)
                        incoming.volume = (inGain * scale).coerceIn(0f, 1f)
                        if (t < 1f && crossfadeActive) {
                            mainHandler.postDelayed(this, 33L)
                        } else {
                            crossfadeActive = false
                            crossfadeRunnable = null
                            incoming.volume = duckMultiplier
                            runCatching {
                                outgoing.volume = 0f
                                outgoing.stop()
                                outgoing.clearMediaItems()
                            }
                        }
                    }
                }
                crossfadeRunnable = stepRunnable
                mainHandler.post(stepRunnable)
                true
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        if (intent?.action == NotificationActionBridge.VIVO_SUPPORT_ACTION) {
            return super.onBind(Intent(SERVICE_INTERFACE))
        }
        return super.onBind(intent)
    }

    private fun buildCustomButtons(isLiked: Boolean, repeatMode: RepeatMode): List<CommandButton> {
        val likeBtn = CommandButton.Builder(
            if (isLiked) CommandButton.ICON_HEART_FILLED else CommandButton.ICON_HEART_UNFILLED
        )
            .setDisplayName(if (isLiked) "Bỏ thích" else "Yêu thích")
            .setCustomIconResId(if (isLiked) R.drawable.ic_notif_heart_filled else R.drawable.ic_notif_heart_outline)
            .setSessionCommand(SessionCommand(NotificationActionBridge.ACTION_TOGGLE_LIKE, Bundle.EMPTY))
            .build()
        val repeatBtn = CommandButton.Builder(
            if (repeatMode == RepeatMode.ONE) CommandButton.ICON_REPEAT_ONE else CommandButton.ICON_REPEAT_ALL
        )
            .setDisplayName("Lặp lại")
            .setCustomIconResId(if (repeatMode == RepeatMode.ONE) R.drawable.ic_notif_repeat_one else R.drawable.ic_notif_repeat)
            .setSessionCommand(SessionCommand(NotificationActionBridge.ACTION_CYCLE_REPEAT, Bundle.EMPTY))
            .build()
        return listOf(likeBtn, repeatBtn)
    }

    override fun onUpdateNotification(session: MediaSession, startInForegroundRequired: Boolean) {
        // Giữ foreground liên tục suốt lúc đang phát, đang đệm, đang crossfade hoặc chuyển bài ở nền
        // để Android 14–16 / OriginOS / HyperOS không bao giờ hạ ưu tiên tiến trình rồi giết nhạc giữa chừng.
        val deck = activeDeck
        val keepForeground = startInForegroundRequired ||
            NotificationActionBridge.isTransitioningTrack ||
            crossfadeActive ||
            deck?.isPlaying == true ||
            deck?.playWhenReady == true ||
            deck?.playbackState == Player.STATE_BUFFERING
        try {
            super.onUpdateNotification(session, keepForeground)
        } catch (_: Exception) {
            runCatching { super.onUpdateNotification(session, false) }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        val keepAlive = NotificationActionBridge.isTransitioningTrack ||
            crossfadeActive ||
            (player != null && (player.playWhenReady || player.isPlaying || player.playbackState == Player.STATE_BUFFERING) && player.mediaItemCount > 0)
        if (!keepAlive) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        NotificationActionBridge.onUpdateCustomLayout = null
        NotificationActionBridge.onRefreshNotification = null
        NotificationActionBridge.onKeepAliveRequested = null
        CrossfadeBridge.onPrepareStandby = null
        CrossfadeBridge.onIsStandbyReady = null
        CrossfadeBridge.onExecuteCrossfade = null
        CrossfadeBridge.onCancelCrossfade = null
        CrossfadeBridge.onIsCrossfading = null
        runCatching {
            networkCallback?.let { connectivityManager?.unregisterNetworkCallback(it) }
        }
        networkCallback = null
        connectivityManager = null
        releaseSessionLocksNow()
        cancelCrossfadeInternal(keepActiveVolume = false)
        abandonAudioFocus()
        AudioLabEngine.release()
        mediaSession?.release()
        mediaSession = null
        deckA?.release()
        deckB?.release()
        deckA = null
        deckB = null
        activeDeck = null
        standbyDeck = null
        super.onDestroy()
    }
}

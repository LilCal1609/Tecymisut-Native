package com.tecymisut.player.player

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.IBinder
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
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
}

@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()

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

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        // Giảm ngưỡng đệm khởi phát (450ms thay vì 2500ms mặc định) + đọc qua SimpleCache 50MB + tắt giải mã video để chuyển bài tức thì
        val fastLoadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(15_000, 50_000, 450, 1_000)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val exoPlayer = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(cacheDataSourceFactory))
            .setLoadControl(fastLoadControl)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)
            .build()

        AudioLabEngine.attachToSession(exoPlayer.audioSessionId)
        exoPlayer.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                AudioLabEngine.attachToSession(audioSessionId)
            }
        })

        // Bọc ForwardingPlayer để thanh thông báo, màn hình khoá, tai nghe & OriginOS Atomic Island
        // LUÔN hiện đủ cả 5 nút: Lùi | Phát/Tạm dừng | Kế tiếp | Tim | Lặp lại!
        val sessionPlayer = object : ForwardingPlayer(exoPlayer) {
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

            override fun seekToNext() {
                NotificationActionBridge.onNext?.invoke()
            }

            override fun seekToNextMediaItem() {
                NotificationActionBridge.onNext?.invoke()
            }

            override fun seekToPrevious() {
                NotificationActionBridge.onPrev?.invoke()
            }

            override fun seekToPreviousMediaItem() {
                NotificationActionBridge.onPrev?.invoke()
            }
        }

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
        // Giữ foreground liên tục lúc chuyển bài ở nền để Android 14–16 không báo ForegroundServiceStartNotAllowedException
        val keepForeground = startInForegroundRequired || NotificationActionBridge.isTransitioningTrack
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
            (player != null && (player.playWhenReady || player.isPlaying) && player.mediaItemCount > 0)
        if (!keepAlive) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        NotificationActionBridge.onUpdateCustomLayout = null
        AudioLabEngine.release()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }
}

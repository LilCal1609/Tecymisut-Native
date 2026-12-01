package com.tecymisut.player.player

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.tecymisut.player.MainActivity
import com.tecymisut.player.R
import com.tecymisut.player.data.InnerTubeClient
import okhttp3.Call
import okhttp3.Request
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
 * Cầu nối gọn nhẹ giữa thanh thông báo hệ thống (Heart + Repeat) và PlayerController.
 */
object NotificationActionBridge {
    const val ACTION_TOGGLE_LIKE = "com.tecymisut.ACTION_TOGGLE_LIKE"
    const val ACTION_CYCLE_REPEAT = "com.tecymisut.ACTION_CYCLE_REPEAT"

    @Volatile var onToggleLike: (() -> Unit)? = null
    @Volatile var onCycleRepeat: (() -> Unit)? = null
    @Volatile var onUpdateCustomLayout: ((isLiked: Boolean, repeatMode: RepeatMode) -> Unit)? = null
}

@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()

        // Đăng ký MediaNotificationProvider với icon sắc nét để thanh thông báo luôn hiển thị khi thu nhỏ/thoát app
        val notifProvider = DefaultMediaNotificationProvider.Builder(this)
            .build()
            .apply {
                setSmallIcon(R.drawable.ic_notif_music)
            }
        setMediaNotificationProvider(notifProvider)

        val dynamicCallFactory = Call.Factory { request: Request ->
            val ua = StreamHeaderRegistry.userAgentFor(request.url.toString())
            val req = request.newBuilder().header("User-Agent", ua).build()
            InnerTubeClient.httpClient.newCall(req)
        }
        val httpFactory = OkHttpDataSource.Factory(dynamicCallFactory)
        val dataSourceFactory = DefaultDataSource.Factory(this, httpFactory)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        // Gắn bộ xử lý Audio Lab (Equalizer + Bass Boost + 3D) trực tiếp vào audioSessionId của ExoPlayer
        AudioLabEngine.attachToSession(player.audioSessionId)
        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                AudioLabEngine.attachToSession(audioSessionId)
            }
        })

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
                return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                    .setAvailableSessionCommands(sessionCommands)
                    .setAvailablePlayerCommands(base.availablePlayerCommands)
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

        mediaSession = MediaSession.Builder(this, player)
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

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || (!player.playWhenReady && !player.isPlaying) || player.mediaItemCount == 0) {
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

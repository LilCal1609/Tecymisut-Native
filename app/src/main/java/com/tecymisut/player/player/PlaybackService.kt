package com.tecymisut.player.player

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.tecymisut.player.MainActivity
import com.tecymisut.player.data.InnerTubeClient
import okhttp3.Call
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap

/**
 * Lưu User-Agent khớp với client YouTube vừa giải mã link, để ExoPlayer gửi đúng header tránh 403.
 */
object StreamHeaderRegistry {
    private val map = ConcurrentHashMap<String, String>()
    private const val DEFAULT_UA =
        "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)"

    fun register(url: String, userAgent: String) {
        if (map.size > 64) map.clear()
        map[url] = userAgent
    }

    fun userAgentFor(url: String): String = map[url] ?: DEFAULT_UA
}

@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()

        // Bọc Call.Factory để tự gắn đúng User-Agent cho từng URL luồng nhạc YouTube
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

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val sessionActivity = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivity)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }
}

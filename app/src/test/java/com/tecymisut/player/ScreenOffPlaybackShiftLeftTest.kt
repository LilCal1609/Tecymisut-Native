package com.tecymisut.player

import androidx.media3.common.Player
import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.player.NotificationActionBridge
import com.tecymisut.player.player.PlaybackService
import com.tecymisut.player.player.PlayerController
import com.tecymisut.player.player.StreamHeaderRegistry
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Bộ kiểm thử Shift-Left chuyên biệt chống lỗi tắt nhạc khi khóa màn hình / chạy nền (Android + Windows Tauri).
 * Bắt trực tiếp các lỗi vòng đời ForegroundService, AudioFocus, WakeLock, StreamHeader LRU, TTL IP-cache, Manifest và WebView2
 * ngay ở bước unit test cục bộ trước khi đóng gói APK/EXE.
 */
class ScreenOffPlaybackShiftLeftTest {

    private fun resolveProjectFile(relPath: String): File {
        val candidates = listOf(
            File(relPath),
            File("..", relPath),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Không tìm thấy tệp dự án để kiểm tra Shift-Left: $relPath (cwd=${File(".").absolutePath})")
    }

    @Test
    fun foregroundPinPolicy_staysAliveAcrossTrackEndStreamResolveRetryAndTransientFocus() {
        // 1. Hết bài 1 (STATE_ENDED) và đang giải mã link YouTube bài 2 lúc tắt màn hình -> BẮT BUỘC giữ Foreground!
        assertTrue(
            PlaybackService.shouldKeepServiceInForeground(
                startInForegroundRequired = false,
                isSessionActive = true,
                isTransitioningTrack = true,
                isTransientFocusLoss = false,
                crossfadeActive = false,
                isPlaying = false,
                playWhenReady = false,
                playbackState = Player.STATE_ENDED,
            )
        )
        // 2. Gặp lỗi CDN 403 tạm thời (STATE_IDLE) đang chờ backoff retry ở nền -> BẮT BUỘC giữ Foreground!
        assertTrue(
            PlaybackService.shouldKeepServiceInForeground(
                startInForegroundRequired = false,
                isSessionActive = true,
                isTransitioningTrack = false,
                isTransientFocusLoss = false,
                crossfadeActive = false,
                isPlaying = false,
                playWhenReady = false,
                playbackState = Player.STATE_IDLE,
            )
        )
        // 3. Mất AudioFocus ngắn hạn (tiếng khóa màn hình / chuông thông báo / cuộc gọi) -> BẮT BUỘC giữ Foreground để hồi lại không vướng Android 12+ FGS block!
        assertTrue(
            PlaybackService.shouldKeepServiceInForeground(
                startInForegroundRequired = false,
                isSessionActive = false,
                isTransitioningTrack = false,
                isTransientFocusLoss = true,
                crossfadeActive = false,
                isPlaying = false,
                playWhenReady = false,
                playbackState = Player.STATE_READY,
            )
        )
        // 4. Người dùng đã chủ động bấm Tạm dừng hoàn toàn -> Cho phép hạ Foreground sau thời gian chờ
        assertFalse(
            PlaybackService.shouldKeepServiceInForeground(
                startInForegroundRequired = false,
                isSessionActive = false,
                isTransitioningTrack = false,
                isTransientFocusLoss = false,
                crossfadeActive = false,
                isPlaying = false,
                playWhenReady = false,
                playbackState = Player.STATE_READY,
            )
        )
    }

    @Test
    fun transientAudioFocusPause_neverCorruptsUserPausedFlag() {
        // Khi PlaybackService gọi activeDeck.pause() do AUDIOFOCUS_LOSS_TRANSIENT, ExoPlayer phát reason USER_REQUEST
        // nhưng tuyệt đối KHÔNG được đánh dấu userPaused = true!
        assertFalse(
            PlayerController.shouldMarkUserPaused(
                playWhenReady = false,
                reason = Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST,
                isTransientFocusLoss = true,
            )
        )
        // Khi người dùng thực sự bấm Pause hoặc rút tai nghe hoặc app khác chiếm nhạc vĩnh viễn -> phải đánh dấu userPaused = true
        assertTrue(
            PlayerController.shouldMarkUserPaused(
                playWhenReady = false,
                reason = Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST,
                isTransientFocusLoss = false,
            )
        )
        assertTrue(
            PlayerController.shouldMarkUserPaused(
                playWhenReady = false,
                reason = Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY,
                isTransientFocusLoss = false,
            )
        )
        assertTrue(
            PlayerController.shouldMarkUserPaused(
                playWhenReady = false,
                reason = Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS,
                isTransientFocusLoss = false,
            )
        )
    }

    @Test
    fun wakeLockLease_streamTtl_networkSwitch_andVivoBinderContract_areResilient() {
        // 1. WakeLock lease >= 60 phút (đủ phủ trọn bài dài tối đa 45 phút) và gia hạn định kỳ <= 1/4 lease
        assertTrue(PlaybackService.WAKE_LOCK_LEASE_MS >= 60L * 60L * 1000L)
        assertTrue(PlaybackService.WAKE_LOCK_RENEW_INTERVAL_MS in 60_000L..(PlaybackService.WAKE_LOCK_LEASE_MS / 4))

        // 2. TTL cache luồng YouTube <= 30 phút để tránh link googlevideo hết hạn khi nghe playlist dài tắt màn hình
        assertTrue(InnerTubeClient.STREAM_TTL_MS <= 30L * 60L * 1000L)

        // 3. Chuyển mạng Wi-Fi <-> 4G/5G lúc tắt màn hình phải xóa cache URL gắn IP cũ (mạng đầu tiên kết nối thì không xóa)
        assertFalse(PlaybackService.shouldInvalidateStreamsOnNetworkChange(null, 100L))
        assertFalse(PlaybackService.shouldInvalidateStreamsOnNetworkChange(100L, 100L))
        assertTrue(PlaybackService.shouldInvalidateStreamsOnNetworkChange(100L, 205L))

        // 4. OriginOS Atomic Island / Màn hình khóa Vivo dùng MediaBrowserCompat AIDL truyền thống
        assertEquals(
            "android.media.browse.MediaBrowserService",
            PlaybackService.normalizeBindAction(NotificationActionBridge.VIVO_SUPPORT_ACTION),
        )
        assertEquals(
            "androidx.media3.session.MediaSessionService",
            PlaybackService.normalizeBindAction("androidx.media3.session.MediaSessionService"),
        )
    }

    @Test
    fun streamHeaderRegistry_preservesActiveTrackUserAgentPast64Songs() {
        val customActiveUa = "CustomActiveUA/1.0"
        val customStandbyUa = "CustomStandbyUA/1.0"
        for (i in 1..127) {
            StreamHeaderRegistry.register("https://cdn.example/track_$i", "OldUA/$i")
        }
        val activeUrl = "https://cdn.example/track_128_active"
        val standbyUrl = "https://cdn.example/track_129_standby"
        StreamHeaderRegistry.register(activeUrl, customActiveUa)
        StreamHeaderRegistry.register(standbyUrl, customStandbyUa)
        StreamHeaderRegistry.register("https://cdn.example/track_130_prefetch", "PrefetchUA/130")

        assertEquals(
            "StreamHeaderRegistry không được xóa trắng User-Agent của bài đang phát khi vượt giới hạn LRU",
            customActiveUa,
            StreamHeaderRegistry.userAgentFor(activeUrl),
        )
        assertEquals(
            "StreamHeaderRegistry không được xóa trắng User-Agent của bài standby crossfade",
            customStandbyUa,
            StreamHeaderRegistry.userAgentFor(standbyUrl),
        )
    }

    @Test
    fun androidManifest_declaresScreenOffPermissionsAndValidMediaSessionIntents() {
        val manifestFile = resolveProjectFile("app/src/main/AndroidManifest.xml")
        val xml = manifestFile.readText()

        assertTrue("Thiếu quyền WAKE_LOCK", xml.contains("android.permission.WAKE_LOCK"))
        assertTrue("Thiếu quyền ACCESS_WIFI_STATE cho WifiLock ổn định", xml.contains("android.permission.ACCESS_WIFI_STATE"))
        assertTrue("Thiếu quyền FOREGROUND_SERVICE", xml.contains("android.permission.FOREGROUND_SERVICE"))
        assertTrue(
            "Thiếu quyền FOREGROUND_SERVICE_MEDIA_PLAYBACK",
            xml.contains("android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"),
        )
        assertTrue(
            "Thiếu quyền REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
            xml.contains("android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"),
        )
        assertTrue("PlaybackService phải đặt foregroundServiceType=\"mediaPlayback\"", xml.contains("android:foregroundServiceType=\"mediaPlayback\""))
        assertTrue("PlaybackService phải đặt stopWithTask=\"false\"", xml.contains("android:stopWithTask=\"false\""))
        assertFalse(
            "PlaybackService kế thừa MediaSessionService (không phải MediaLibraryService) nên không được khai báo action MediaLibraryService gây onBind trả null",
            xml.contains("androidx.media3.session.MediaLibraryService"),
        )
    }

    @Test
    fun tauriDesktopConfig_disablesWebView2BackgroundAndOcclusionThrottling() {
        val tauriConf = resolveProjectFile("desktop/src-tauri/tauri.conf.json")
        val root = JSONObject(tauriConf.readText())
        val win = root.getJSONObject("app").getJSONArray("windows").getJSONObject(0)
        val args = win.optString("additionalBrowserArgs", "")

        assertTrue("WebView2 phải tắt background-timer-throttling", args.contains("--disable-background-timer-throttling"))
        assertTrue("WebView2 phải tắt backgrounding-occluded-windows", args.contains("--disable-backgrounding-occluded-windows"))
        assertTrue("WebView2 phải tắt renderer-backgrounding", args.contains("--disable-renderer-backgrounding"))
        assertTrue("WebView2 phải cho phép tự chuyển bài không cần gesture khi khóa máy", args.contains("--autoplay-policy=no-user-gesture-required"))
    }

    @Test
    fun foregroundServiceContract_neverCallsStartForegroundServiceWithoutImmediateStartForeground() {
        val controllerSrc = resolveProjectFile("app/src/main/java/com/tecymisut/player/player/PlayerController.kt").readText()
        assertFalse(
            "PlayerController không được gọi startForegroundService từ ngoài Service (dễ gây ForegroundServiceDidNotStartInTimeException sau 5s khi isPlaybackOngoing == true)",
            controllerSrc.contains("startForegroundService("),
        )
        val serviceSrc = resolveProjectFile("app/src/main/java/com/tecymisut/player/player/PlaybackService.kt").readText()
        assertTrue(
            "PlaybackService phải đăng ký addSession(s) ngay khi khởi tạo để MediaNotificationManager quản lý vòng đời chuẩn",
            serviceSrc.contains("addSession(s)"),
        )
    }
}

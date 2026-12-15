package com.tecymisut.player

import android.Manifest
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.tecymisut.player.data.AppUpdater
import com.tecymisut.player.data.FirebaseTelemetry
import com.tecymisut.player.data.JamSessionManager
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.LocalMusicScanner
import com.tecymisut.player.data.OfflineDownloadManager
import com.tecymisut.player.data.SecurityManager
import com.tecymisut.player.data.SupabaseSync
import com.tecymisut.player.data.YouTubeWatchSync
import com.tecymisut.player.model.Track
import com.tecymisut.player.player.PlayerController
import com.tecymisut.player.ui.AppRoot
import com.tecymisut.player.ui.AvatarCropDialog
import com.tecymisut.player.ui.TecyTestSandboxApp
import com.tecymisut.player.ui.TecymisutTheme
import java.io.File
import kotlinx.coroutines.launch

/**
 * Giữ các controller cốt lõi sống xuyên suốt vòng đời tiến trình (không bị huỷ khi Android recreate/dọn Activity ở nền),
 * giúp nhạc phát liên tục không bị tắt giữa chừng hay reset về 0 khi quay lại app.
 */
private object AppRuntimeHolder {
    @Volatile
    private var instance: Holder? = null

    class Holder(appCtx: Context) {
        val libraryStore = LibraryStore(appCtx)
        val securityManager = SecurityManager(appCtx)
        val supabaseSync = SupabaseSync(appCtx, libraryStore, securityManager)
        val appUpdater = AppUpdater(appCtx)
        val youTubeWatchSync = YouTubeWatchSync(appCtx)
        val offlineDownloadManager = OfflineDownloadManager(appCtx)
        val playerController = PlayerController(appCtx, libraryStore, youTubeWatchSync, offlineDownloadManager)
        val jamSessionManager = JamSessionManager(playerController)
    }

    fun get(context: Context): Holder =
        instance ?: synchronized(this) {
            instance ?: Holder(context.applicationContext).also { instance = it }
        }
}

class MainActivity : ComponentActivity() {
    private lateinit var libraryStore: LibraryStore
    private lateinit var securityManager: SecurityManager
    private lateinit var supabaseSync: SupabaseSync
    private lateinit var appUpdater: AppUpdater
    private lateinit var youTubeWatchSync: YouTubeWatchSync
    private lateinit var offlineDownloadManager: OfflineDownloadManager
    private lateinit var playerController: PlayerController
    private lateinit var jamSessionManager: JamSessionManager

    private var localTracks by mutableStateOf<List<Track>>(emptyList())
    private var hasAudioPermission by mutableStateOf(false)
    private var hasNotifPermission by mutableStateOf(true)
    private var biometricUnlockSignal by mutableIntStateOf(0)
    private var pickedCommunityAudioUri by mutableStateOf<Uri?>(null)
    private var pendingAvatarCropUri by mutableStateOf<Uri?>(null)
    private var sandboxAvatarPath by mutableStateOf<String?>(null)

    private val audioPermission: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) scanLocalAudio()
    }

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    private val avatarPicker = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            if (BuildConfig.IS_TECY_TEST) {
                runCatching {
                    val outFile = File(cacheDir, "tecytest_avatar_${System.currentTimeMillis()}.jpg")
                    contentResolver.openInputStream(uri)?.use { inp ->
                        outFile.outputStream().use { out -> inp.copyTo(out) }
                    }
                    sandboxAvatarPath = outFile.absolutePath
                }
            } else {
                pendingAvatarCropUri = uri
            }
        }
    }

    private val communityAudioPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) pickedCommunityAudioUri = uri
    }

    private val deviceCredentialLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            biometricUnlockSignal += 1
        }
    }

    @Suppress("DEPRECATION")
    private fun launchDeviceCredentialUnlock() {
        val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return
        if (!km.isDeviceSecure) return
        val intent = km.createConfirmDeviceCredentialIntent(
            "Mở khoá Tecymisut",
            "Xác nhận bằng vân tay, khuôn mặt hoặc mật khẩu máy",
        )
        if (intent != null) {
            runCatching { deviceCredentialLauncher.launch(intent) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }

        // Chế độ TecyTest Sandbox độc lập: KHÔNG đăng nhập, KHÔNG Supabase, KHÔNG đụng dữ liệu Tecymisut!
        if (BuildConfig.IS_TECY_TEST) {
            sandboxAvatarPath = cacheDir.listFiles()
                ?.filter { it.name.startsWith("tecytest_avatar_") }
                ?.maxByOrNull { it.lastModified() }
                ?.absolutePath
            setContent {
                TecymisutTheme {
                    TecyTestSandboxApp(
                        avatarFilePath = sandboxAvatarPath,
                        onPickLocalAvatar = {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    )
                }
            }
            return
        }

        FirebaseTelemetry.init(applicationContext)
        val runtime = AppRuntimeHolder.get(applicationContext)
        libraryStore = runtime.libraryStore
        securityManager = runtime.securityManager
        supabaseSync = runtime.supabaseSync
        appUpdater = runtime.appUpdater
        youTubeWatchSync = runtime.youTubeWatchSync
        offlineDownloadManager = runtime.offlineDownloadManager
        playerController = runtime.playerController
        jamSessionManager = runtime.jamSessionManager

        // Xử lý callback nếu app được mở lại từ trình duyệt đăng nhập Google
        supabaseSync.handleAuthCallback(intent?.data)

        hasAudioPermission = ContextCompat.checkSelfPermission(this, audioPermission) == PackageManager.PERMISSION_GRANTED
        if (hasAudioPermission) scanLocalAudio()

        // Android 13+ bắt buộc xin quyền POST_NOTIFICATIONS thì thanh thông báo phát nhạc mới hiện khi thoát app!
        hasNotifPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            TecymisutTheme {
                AppRoot(
                    playerController = playerController,
                    libraryStore = libraryStore,
                    supabaseSync = supabaseSync,
                    securityManager = securityManager,
                    appUpdater = appUpdater,
                    youTubeWatchSync = youTubeWatchSync,
                    offlineDownloadManager = offlineDownloadManager,
                    jamSessionManager = jamSessionManager,
                    localTracks = localTracks,
                    hasLocalPermission = hasAudioPermission,
                    hasNotifPermission = hasNotifPermission,
                    biometricUnlockSignal = biometricUnlockSignal,
                    pickedCommunityAudioUri = pickedCommunityAudioUri,
                    onRequestLocalPermission = { permissionLauncher.launch(audioPermission) },
                    onRequestNotifPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onRefreshLocal = ::scanLocalAudio,
                    onPickAvatar = {
                        avatarPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onPickCommunityAudio = { communityAudioPicker.launch("audio/*") },
                    onClearPickedCommunityAudio = { pickedCommunityAudioUri = null },
                    onSignInGoogle = { supabaseSync.launchGoogleSignIn(this) },
                    onRequestBiometricUnlock = ::launchDeviceCredentialUnlock,
                    onInstallUpdate = {
                        supabaseSync.flushOnBackground()
                        appUpdater.downloadAndInstall(this)
                    },
                )
                pendingAvatarCropUri?.let { cropUri ->
                    AvatarCropDialog(
                        imageUri = cropUri,
                        onDismiss = { pendingAvatarCropUri = null },
                        onConfirmCroppedBytes = { jpegBytes ->
                            pendingAvatarCropUri = null
                            libraryStore.saveCroppedAvatarBytes(
                                jpegBytes = jpegBytes,
                                cloudUserId = supabaseSync.state.value.session?.userId,
                            )
                        },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (BuildConfig.IS_TECY_TEST) return
        supabaseSync.handleAuthCallback(intent.data)
    }

    override fun onResume() {
        super.onResume()
        if (BuildConfig.IS_TECY_TEST) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasNotifPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        }
        appUpdater.checkOnResumeIfStale()
        supabaseSync.refreshOnResumeIfStale()
        if (intent?.data?.scheme != SupabaseSync.OAUTH_SCHEME) {
            supabaseSync.cancelPendingAuthIfIdle()
        }
    }

    override fun onStop() {
        if (BuildConfig.IS_TECY_TEST) {
            super.onStop()
            return
        }
        playerController.persistPlaybackStateNow()
        supabaseSync.flushOnBackground()
        youTubeWatchSync.flushCurrentSession(final = false)
        super.onStop()
    }

    private fun scanLocalAudio() {
        lifecycleScope.launch {
            localTracks = LocalMusicScanner.scan(applicationContext)
        }
    }

    override fun onDestroy() {
        if (!BuildConfig.IS_TECY_TEST) {
            // Không release playerController khi Activity bị đóng/recreate — giữ phát nhạc nền & tự chuyển bài liên tục
            playerController.persistPlaybackStateNow()
        }
        super.onDestroy()
    }
}

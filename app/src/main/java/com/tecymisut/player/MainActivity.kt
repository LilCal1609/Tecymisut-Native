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
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.LocalMusicScanner
import com.tecymisut.player.data.SecurityManager
import com.tecymisut.player.data.SupabaseSync
import com.tecymisut.player.model.Track
import com.tecymisut.player.player.PlayerController
import com.tecymisut.player.ui.AppRoot
import com.tecymisut.player.ui.TecymisutTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var libraryStore: LibraryStore
    private lateinit var securityManager: SecurityManager
    private lateinit var supabaseSync: SupabaseSync
    private lateinit var appUpdater: AppUpdater
    private lateinit var playerController: PlayerController

    private var localTracks by mutableStateOf<List<Track>>(emptyList())
    private var hasAudioPermission by mutableStateOf(false)
    private var biometricUnlockSignal by mutableIntStateOf(0)
    private var pickedCommunityAudioUri by mutableStateOf<Uri?>(null)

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

    private val avatarPicker = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) libraryStore.saveAvatarFromUri(uri)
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

        libraryStore = LibraryStore(applicationContext)
        securityManager = SecurityManager(applicationContext)
        supabaseSync = SupabaseSync(applicationContext, libraryStore, securityManager)
        appUpdater = AppUpdater(applicationContext)
        playerController = PlayerController(applicationContext, libraryStore)

        // Xử lý callback nếu app được mở lại từ trình duyệt đăng nhập Google
        supabaseSync.handleAuthCallback(intent?.data)

        hasAudioPermission = ContextCompat.checkSelfPermission(this, audioPermission) == PackageManager.PERMISSION_GRANTED
        if (hasAudioPermission) scanLocalAudio()

        setContent {
            TecymisutTheme {
                AppRoot(
                    playerController = playerController,
                    libraryStore = libraryStore,
                    supabaseSync = supabaseSync,
                    securityManager = securityManager,
                    appUpdater = appUpdater,
                    localTracks = localTracks,
                    hasLocalPermission = hasAudioPermission,
                    biometricUnlockSignal = biometricUnlockSignal,
                    pickedCommunityAudioUri = pickedCommunityAudioUri,
                    onRequestLocalPermission = { permissionLauncher.launch(audioPermission) },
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
                    onInstallUpdate = { appUpdater.downloadAndInstall(this) },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        supabaseSync.handleAuthCallback(intent.data)
    }

    override fun onResume() {
        super.onResume()
        // Nếu người dùng bấm quay lại từ Chrome mà chưa hoàn tất đăng nhập Google, tắt vòng xoay chờ
        if (intent?.data?.scheme != SupabaseSync.OAUTH_SCHEME) {
            supabaseSync.cancelPendingAuthIfIdle()
        }
    }

    override fun onStop() {
        supabaseSync.flushOnBackground()
        super.onStop()
    }

    private fun scanLocalAudio() {
        lifecycleScope.launch {
            localTracks = LocalMusicScanner.scan(applicationContext)
        }
    }

    override fun onDestroy() {
        playerController.release()
        super.onDestroy()
    }
}

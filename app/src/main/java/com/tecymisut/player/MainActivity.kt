package com.tecymisut.player

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.tecymisut.player.data.AppUpdater
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.LocalMusicScanner
import com.tecymisut.player.data.SupabaseSync
import com.tecymisut.player.model.Track
import com.tecymisut.player.player.PlayerController
import com.tecymisut.player.ui.AppRoot
import com.tecymisut.player.ui.TecymisutTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var libraryStore: LibraryStore
    private lateinit var supabaseSync: SupabaseSync
    private lateinit var appUpdater: AppUpdater
    private lateinit var playerController: PlayerController

    private var localTracks by mutableStateOf<List<Track>>(emptyList())
    private var hasAudioPermission by mutableStateOf(false)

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        libraryStore = LibraryStore(applicationContext)
        supabaseSync = SupabaseSync(applicationContext, libraryStore)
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
                    appUpdater = appUpdater,
                    localTracks = localTracks,
                    hasLocalPermission = hasAudioPermission,
                    onRequestLocalPermission = { permissionLauncher.launch(audioPermission) },
                    onRefreshLocal = ::scanLocalAudio,
                    onPickAvatar = {
                        avatarPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onSignInGoogle = { supabaseSync.launchGoogleSignIn(this) },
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

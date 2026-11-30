package com.tecymisut.player.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tecymisut.player.data.AppUpdater
import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.SecurityManager
import com.tecymisut.player.data.SupabaseSync
import com.tecymisut.player.model.GENRE_QUERIES
import com.tecymisut.player.model.HomeSection
import com.tecymisut.player.model.MOOD_CARDS
import com.tecymisut.player.model.MoodCard
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.TrackStat
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.player.PlaybackUiState
import com.tecymisut.player.player.PlayerController
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.util.Calendar

private enum class NavTab(val label: String, val icon: ImageVector) {
    HOME("Trang chủ", Icons.Rounded.Home),
    SEARCH("Tìm kiếm", Icons.Rounded.Search),
    LIBRARY("Thư viện", Icons.Rounded.LibraryMusic),
    PROFILE("Hồ sơ", Icons.Rounded.Person),
}

private enum class LibraryFilter(val label: String) {
    ALL("Tất cả"),
    LIKED("Đã thích"),
    LOCAL("Trên máy"),
    RECENT("Gần đây"),
}

@Composable
fun AppRoot(
    playerController: PlayerController,
    libraryStore: LibraryStore,
    supabaseSync: SupabaseSync,
    securityManager: SecurityManager,
    appUpdater: AppUpdater,
    localTracks: List<Track>,
    hasLocalPermission: Boolean,
    biometricUnlockSignal: Int,
    onRequestLocalPermission: () -> Unit,
    onRefreshLocal: () -> Unit,
    onPickAvatar: () -> Unit,
    onSignInGoogle: () -> Unit,
    onRequestBiometricUnlock: () -> Unit,
    onInstallUpdate: () -> Unit,
) {
    val playback by playerController.uiState.collectAsStateWithLifecycle()
    val progress by playerController.progress.collectAsStateWithLifecycle()
    val lyricsState by playerController.lyrics.collectAsStateWithLifecycle()
    val library by libraryStore.state.collectAsStateWithLifecycle()
    val cloud by supabaseSync.state.collectAsStateWithLifecycle()
    val updateState by appUpdater.state.collectAsStateWithLifecycle()

    val accountKey = cloud.session?.userId ?: "guest"
    var pinEnabled by remember(accountKey) { mutableStateOf(securityManager.isPinEnabled(accountKey)) }
    var biometricEnabled by remember(accountKey) { mutableStateOf(securityManager.isBiometricEnabled(accountKey)) }
    var appUnlocked by remember(accountKey) { mutableStateOf(!securityManager.isPinEnabled(accountKey)) }

    LaunchedEffect(biometricUnlockSignal) {
        if (biometricUnlockSignal > 0) appUnlocked = true
    }

    var currentTab by rememberSaveable { mutableStateOf(NavTab.HOME) }
    var playerExpanded by rememberSaveable { mutableStateOf(false) }
    var recapOpen by rememberSaveable { mutableStateOf(false) }
    var editingGenres by rememberSaveable { mutableStateOf(false) }

    var homeSections by remember { mutableStateOf<List<HomeSection>>(emptyList()) }
    var genreSections by remember { mutableStateOf<List<HomeSection>>(emptyList()) }
    var homeLoading by remember { mutableStateOf(true) }
    var homeError by remember { mutableStateOf<String?>(null) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<Track>>(emptyList()) }
    var searchLoading by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun loadHome() {
        scope.launch {
            homeLoading = true
            homeError = null
            try {
                homeSections = InnerTubeClient.loadHomeFeed()
            } catch (e: Exception) {
                homeError = e.message ?: "Không tải được trang chủ YouTube Music"
            } finally {
                homeLoading = false
            }
        }
    }

    fun loadGenreMix(genres: List<String>) {
        if (genres.isEmpty()) {
            genreSections = emptyList()
            return
        }
        scope.launch {
            val built = coroutineScope {
                genres.take(2).map { pick ->
                    async {
                        val queries = (GENRE_QUERIES[pick] ?: listOf("$pick nhạc Việt")).take(2)
                        val batches = queries.map { q ->
                            async { runCatching { InnerTubeClient.searchSongs(q) }.getOrDefault(emptyList()) }
                        }.awaitAll()
                        // Trộn xen kẽ từng đợt tìm kiếm để lên đều các nghệ sĩ (Kiddi, Lil Liem, Hoo, Eren...)
                        val merged = buildList {
                            val maxLen = batches.maxOfOrNull { it.size } ?: 0
                            for (i in 0 until maxLen) {
                                for (b in batches) {
                                    if (i < b.size) add(b[i])
                                }
                            }
                        }.distinctBy { it.id }.take(10)
                        if (merged.isNotEmpty()) HomeSection(title = "Dành cho gu $pick", tracks = merged) else null
                    }
                }.awaitAll().filterNotNull()
            }
            genreSections = built
        }
    }

    fun runSearch(raw: String) {
        val q = raw.trim()
        searchQuery = q
        if (q.isEmpty()) {
            searchResults = emptyList()
            searchError = null
            return
        }
        libraryStore.addSearchHistory(q)
        scope.launch {
            searchLoading = true
            searchError = null
            try {
                searchResults = InnerTubeClient.searchSongs(q)
            } catch (e: Exception) {
                searchError = e.message ?: "Tìm kiếm thất bại"
            } finally {
                searchLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadHome() }
    LaunchedEffect(library.profile.selectedGenres) {
        loadGenreMix(library.profile.selectedGenres)
    }

    // Màn đăng nhập Google (chỉ Google) + tự động tải thư viện Supabase ngay khi đăng nhập
    if (cloud.session == null && !cloud.guestMode) {
        GoogleLoginScreen(
            cloud = cloud,
            onSignInGoogle = onSignInGoogle,
            onContinueGuest = { supabaseSync.continueAsGuest() },
        )
        return
    }

    // Màn khoá PIN + Vân tay bảo vệ tài khoản khi người dùng bật khoá ứng dụng
    if (pinEnabled && !appUnlocked) {
        PinLockScreen(
            profileName = library.profile.name,
            avatarPath = library.profile.avatarPath,
            biometricEnabled = biometricEnabled,
            onVerifyPin = { securityManager.verifyPin(accountKey, it) },
            onRequestBiometric = onRequestBiometricUnlock,
            onUnlocked = { appUnlocked = true },
            onSignOut = {
                supabaseSync.signOut(globalAllDevices = false)
                appUnlocked = true
            },
        )
        return
    }

    // Màn chọn thể loại lần đầu mới mở app (nếu Supabase đã khôi phục sẵn gu nhạc thì tự bỏ qua)
    if (!library.profile.onboardingDone) {
        GenreOnboardingScreen(
            initialSelected = library.profile.selectedGenres,
            isEditMode = false,
            onSave = { picked -> libraryStore.saveGenres(picked, markOnboarded = true) },
            onCancel = { libraryStore.saveGenres(emptyList(), markOnboarded = true) },
        )
        return
    }

    BackHandler(enabled = editingGenres || recapOpen || playerExpanded) {
        when {
            editingGenres -> editingGenres = false
            recapOpen -> recapOpen = false
            playerExpanded -> playerExpanded = false
        }
    }

    val uiStyle = library.profile.uiStyle
    val isGlass = uiStyle == UiStyle.LIQUID_GLASS
    val activeAccent = if (playback.currentTrack != null) playback.accentTint else Color(0xFF173D32)

    val topGlow by animateColorAsState(
        targetValue = when {
            isGlass -> activeAccent.copy(alpha = 0.52f)
            playback.currentTrack != null -> playback.accentTint.copy(alpha = 0.28f)
            else -> Color.Transparent
        },
        animationSpec = tween(520),
        label = "homeGlow",
    )
    val glassMid by animateColorAsState(
        targetValue = lerp(Color(0xFF0A111A), activeAccent, 0.22f),
        animationSpec = tween(520),
        label = "glassMid",
    )

    // Lọc bỏ các bài người dùng đã đánh dấu Không thích khỏi gợi ý Trang chủ & Tìm kiếm
    val visibleSections = remember(genreSections, homeSections, library.dislikedIds) {
        val merged = genreSections + homeSections
        merged.mapNotNull { sec ->
            val kept = sec.tracks.filterNot { it.id in library.dislikedIds }
            if (kept.isEmpty()) null else sec.copy(tracks = kept)
        }
    }
    val visibleLocal = remember(localTracks, library.dislikedIds) {
        localTracks.filterNot { it.id in library.dislikedIds }
    }
    val visibleSearch = remember(searchResults, library.dislikedIds) {
        searchResults.filterNot { it.id in library.dislikedIds }
    }

    val contentBottomInset = if (playback.currentTrack != null) 168.dp else 104.dp

    // Hộp thoại thông báo cập nhật mỗi khi vào app nếu có bản mới (có nút "Không hiện lại trong hôm nay")
    val startupUpdate = updateState.available
    if (startupUpdate != null && updateState.showStartupDialog) {
        val sizeMb = if (startupUpdate.sizeBytes > 0L) {
            " · %.1f MB".format(startupUpdate.sizeBytes / (1024f * 1024f))
        } else ""
        AlertDialog(
            onDismissRequest = { if (!updateState.downloading) appUpdater.dismissForSession() },
            containerColor = OledColors.SurfaceElevated,
            title = {
                Text(
                    text = "Có bản cập nhật mới v1.0.${startupUpdate.buildNumber}",
                    color = OledColors.TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Phiên bản hiện tại: ${updateState.currentVersion} → mới: v1.0.${startupUpdate.buildNumber}$sizeMb.\nCập nhật đè trực tiếp, không cần gỡ app và giữ nguyên toàn bộ dữ liệu.",
                        color = OledColors.TextSecondary,
                        fontSize = 14.sp,
                    )
                    if (updateState.downloading) {
                        LinearProgressIndicator(
                            progress = { updateState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = OledColors.Accent,
                            trackColor = Color.White.copy(alpha = 0.14f),
                        )
                        Text(
                            text = "Đang tải ${(updateState.progress * 100).toInt()}%...",
                            color = OledColors.Accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    val note = updateState.error ?: updateState.statusMessage
                    if (!note.isNullOrBlank()) {
                        Text(
                            text = note,
                            color = if (updateState.error != null) Color(0xFFFF7A7A) else OledColors.Accent,
                            fontSize = 12.sp,
                        )
                    }
                    if (!updateState.downloading) {
                        TextButton(
                            onClick = { appUpdater.dismissForToday() },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Text(
                                text = "Không hiện lại trong hôm nay",
                                color = OledColors.TextSecondary,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onInstallUpdate,
                    enabled = !updateState.downloading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OledColors.Accent,
                        contentColor = Color.Black,
                    ),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = if (updateState.downloading) "${(updateState.progress * 100).toInt()}%" else "Cập nhật ngay",
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            },
            dismissButton = {
                if (!updateState.downloading) {
                    TextButton(onClick = { appUpdater.dismissForSession() }) {
                        Text("Để sau", color = OledColors.TextSecondary)
                    }
                }
            },
        )
    }

    CompositionLocalProvider(LocalUiStyle provides uiStyle) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OledColors.Bg)
                .let { m ->
                    if (isGlass) {
                        m.background(
                            Brush.verticalGradient(
                                0f to topGlow,
                                0.48f to glassMid,
                                1f to Color(0xFF04070B),
                            )
                        )
                    } else m
                }
        ) {
            if (isGlass) {
                // Quầng màu lỏng phát sáng phía sau để các thẻ Liquid Glass xuyên thấu nhìn rõ màu nền
                val orbMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Modifier.blur(64.dp, BlurredEdgeTreatment.Unbounded)
                } else Modifier
                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .align(Alignment.TopStart)
                        .then(orbMod)
                        .background(
                            Brush.radialGradient(listOf(activeAccent.copy(alpha = 0.60f), Color.Transparent))
                        )
                )
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .align(Alignment.BottomEnd)
                        .then(orbMod)
                        .background(
                            Brush.radialGradient(listOf(OledColors.Accent.copy(alpha = 0.34f), Color.Transparent))
                        )
                )
            } else {
                // Quầng sáng nhẹ theo màu ảnh bìa trên cùng cho chế độ OLED mặc định
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .background(Brush.verticalGradient(listOf(topGlow, Color.Transparent)))
                )
            }

            // Nội dung tràn toàn màn hình (cuộn XUYÊN NGAY PHÍA SAU MiniPlayer & thanh Tab kính trong suốt!)
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val enterSlide = slideInHorizontally(tween(210)) { if (forward) it / 8 else -it / 8 }
                    val exitSlide = slideOutHorizontally(tween(170)) { if (forward) -it / 10 else it / 10 }
                    (enterSlide + fadeIn(tween(200))) togetherWith (exitSlide + fadeOut(tween(150)))
                },
                label = "tabTransition",
                modifier = Modifier.fillMaxSize(),
            ) { tab ->
                when (tab) {
                    NavTab.HOME -> {
                        val topTracks = remember(library.listenEvents) {
                            LibraryStore.buildRecap(library.listenEvents, RecapPeriod.ALL).topTracks.take(5)
                        }
                        HomeScreen(
                            profileName = library.profile.name,
                            avatarPath = library.profile.avatarPath,
                            playback = playback,
                            sections = visibleSections,
                            loading = homeLoading,
                            error = homeError,
                            likedTracks = library.liked,
                            recent = library.recent.filterNot { it.id in library.dislikedIds },
                            topTracks = topTracks,
                            localTracks = visibleLocal,
                            activeTrackId = playback.currentTrack?.id,
                            likedIds = library.likedIds,
                            playCountOf = library::playCountOf,
                            bottomInset = contentBottomInset,
                            onOpenProfile = { currentTab = NavTab.PROFILE },
                            onOpenPlayer = { if (playback.currentTrack != null) playerExpanded = true },
                            onTogglePlay = { playerController.togglePlayPause() },
                            onRefresh = {
                                loadHome()
                                loadGenreMix(library.profile.selectedGenres)
                            },
                            onPlay = { t, list ->
                                val resolved = localTracks.firstOrNull { it.id == t.id } ?: t
                                playerController.playTrack(resolved, list)
                            },
                            onToggleLike = { libraryStore.toggleLike(it) },
                            onDislike = { playerController.dislikeTrack(it) },
                        )
                    }

                    NavTab.SEARCH -> SearchScreen(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        onSubmit = { runSearch(searchQuery) },
                        onPickHistory = { runSearch(it) },
                        onRemoveHistory = { libraryStore.removeSearchHistory(it) },
                        history = library.searchHistory,
                        onlineResults = visibleSearch,
                        localTracks = visibleLocal,
                        loading = searchLoading,
                        error = searchError,
                        activeTrackId = playback.currentTrack?.id,
                        likedIds = library.likedIds,
                        playCountOf = library::playCountOf,
                        bottomInset = contentBottomInset,
                        onPlay = { t, list -> playerController.playTrack(t, list) },
                        onToggleLike = { libraryStore.toggleLike(it) },
                        onDislike = { playerController.dislikeTrack(it) },
                    )

                    NavTab.LIBRARY -> LibraryScreen(
                        library = library,
                        localTracks = visibleLocal,
                        hasLocalPermission = hasLocalPermission,
                        activeTrackId = playback.currentTrack?.id,
                        bottomInset = contentBottomInset,
                        onRequestPermission = onRequestLocalPermission,
                        onRefreshLocal = onRefreshLocal,
                        onPlay = { t, list -> playerController.playTrack(t, list) },
                        onToggleLike = { libraryStore.toggleLike(it) },
                        onDislike = { playerController.dislikeTrack(it) },
                    )

                    NavTab.PROFILE -> ProfileScreen(
                        library = library,
                        cloud = cloud,
                        updateState = updateState,
                        pinEnabled = pinEnabled,
                        biometricEnabled = biometricEnabled,
                        onPickAvatar = onPickAvatar,
                        onRename = { libraryStore.updateProfileName(it) },
                        onChangeUiStyle = { libraryStore.updateUiStyle(it) },
                        onEditGenres = { editingGenres = true },
                        onOpenRecap = { recapOpen = true },
                        onRestoreDisliked = { libraryStore.toggleDislike(it) },
                        onSignInGoogle = onSignInGoogle,
                        onSyncNow = { supabaseSync.syncNow() },
                        onSignOut = { supabaseSync.signOut(globalAllDevices = false) },
                        onSignOutAllDevices = { supabaseSync.signOut(globalAllDevices = true) },
                        onSetPin = { pin ->
                            val ok = securityManager.setPin(accountKey, pin, enableBiometric = true)
                            if (ok) {
                                pinEnabled = true
                                biometricEnabled = true
                                appUnlocked = true
                            }
                            ok
                        },
                        onClearPin = { pin ->
                            val res = securityManager.verifyPin(accountKey, pin)
                            if (res is com.tecymisut.player.data.PinVerifyResult.Success) {
                                securityManager.clearPin(accountKey)
                                pinEnabled = false
                                appUnlocked = true
                            }
                            res
                        },
                        onToggleBiometric = { enabled ->
                            securityManager.setBiometricEnabled(accountKey, enabled)
                            biometricEnabled = enabled
                        },
                        onCheckUpdate = { appUpdater.checkForUpdate(manual = true) },
                        onInstallUpdate = onInstallUpdate,
                        bottomInset = contentBottomInset,
                    )
                }
            }

            // Thanh nổi phía dưới (MiniPlayer + BottomNav nổi trực tiếp lên trên danh sách nhạc để Liquid Glass xuyên thấu!)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
            ) {
                MiniPlayerBar(
                    playback = playback,
                    progress = progress,
                    onOpenFull = { playerExpanded = true },
                    onTogglePlay = { playerController.togglePlayPause() },
                    onNext = { playerController.next() },
                )
                BottomNavBar(
                    current = currentTab,
                    accentTint = activeAccent,
                    onSelect = { currentTab = it },
                )
            }

            // Màn Recap theo tháng / năm (trượt ngang mượt)
            AnimatedVisibility(
                visible = recapOpen,
                enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(240)) + fadeIn(tween(180)),
                exit = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(200)) + fadeOut(tween(150)),
            ) {
                RecapScreen(
                    library = library,
                    onBack = { recapOpen = false },
                    onPlayTrack = { t ->
                        val resolved = localTracks.firstOrNull { it.id == t.id } ?: t
                        playerController.playTrack(resolved, listOf(resolved))
                        recapOpen = false
                    },
                )
            }

            // Màn sửa thể loại từ Hồ sơ
            AnimatedVisibility(
                visible = editingGenres,
                enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(240)) + fadeIn(tween(180)),
                exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200)) + fadeOut(tween(150)),
            ) {
                GenreOnboardingScreen(
                    initialSelected = library.profile.selectedGenres,
                    isEditMode = true,
                    onSave = { picked ->
                        libraryStore.saveGenres(picked, markOnboarded = true)
                        editingGenres = false
                    },
                    onCancel = { editingGenres = false },
                )
            }

            // Màn hình Player toàn màn (kèm Lời bài hát đồng bộ toàn màn)
            AnimatedVisibility(
                visible = playerExpanded && playback.currentTrack != null,
                enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(250)) + fadeIn(tween(180)),
                exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200)) + fadeOut(tween(150)),
            ) {
                FullPlayerSheet(
                    playback = playback,
                    progress = progress,
                    lyricsState = lyricsState,
                    likedIds = library.likedIds,
                    playCountOf = library::playCountOf,
                    onDismiss = { playerExpanded = false },
                    onTogglePlay = { playerController.togglePlayPause() },
                    onNext = { playerController.next() },
                    onPrev = { playerController.previous() },
                    onSeek = { playerController.seekTo(it) },
                    onToggleShuffle = { playerController.toggleShuffle() },
                    onCycleRepeat = { playerController.cycleRepeatMode() },
                    onToggleLike = { libraryStore.toggleLike(it) },
                    onDislike = { playerController.dislikeTrack(it) },
                    onSelectQueueIndex = { playerController.playAtIndex(it) },
                    onSetSleepTimer = { playerController.setSleepTimerMinutes(it) },
                )
            }
        }
    }
}

@Composable
private fun BottomNavBar(
    current: NavTab,
    accentTint: Color,
    onSelect: (NavTab) -> Unit,
) {
    val isGlass = LocalUiStyle.current == UiStyle.LIQUID_GLASS
    if (isGlass) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .glassSurface(cornerRadius = 26.dp, elevated = true, tint = accentTint),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NavTab.entries.forEach { tab ->
                    val selected = tab == current
                    val tint = if (selected) Color.White else Color.White.copy(alpha = 0.62f)
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (selected) Color.White.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable { onSelect(tab) }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = tint,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }
        }
    } else {
        Surface(
            color = Color(0xF209090C),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NavTab.entries.forEach { tab ->
                    val selected = tab == current
                    val tint = if (selected) OledColors.TextPrimary else OledColors.TextSecondary
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(tab) }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(23.dp))
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = tint,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    profileName: String,
    avatarPath: String?,
    playback: PlaybackUiState,
    sections: List<HomeSection>,
    loading: Boolean,
    error: String?,
    likedTracks: List<Track>,
    recent: List<Track>,
    topTracks: List<TrackStat>,
    localTracks: List<Track>,
    activeTrackId: String?,
    likedIds: Set<String>,
    playCountOf: (String) -> Int,
    bottomInset: Dp,
    onOpenProfile: () -> Unit,
    onOpenPlayer: () -> Unit,
    onTogglePlay: () -> Unit,
    onRefresh: () -> Unit,
    onPlay: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onDislike: (Track) -> Unit,
) {
    val ctx = LocalContext.current
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..10 -> "Chào buổi sáng"
            in 11..13 -> "Chào buổi trưa"
            in 14..17 -> "Chào buổi chiều"
            else -> "Chào buổi tối"
        }
    }
    val heroTrack = playback.currentTrack ?: sections.firstOrNull()?.tracks?.firstOrNull() ?: recent.firstOrNull()
    val heroIsCurrent = playback.currentTrack != null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomInset),
    ) {
        // Banner Hero tràn lên tận đỉnh màn hình (sau thanh trạng thái) + phai mờ 2 đầu hoà tan hoàn toàn vào nền
        item(key = "hero_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (heroTrack != null) 288.dp else 116.dp)
                    .clickable(enabled = heroTrack != null) {
                        if (heroIsCurrent) onOpenPlayer()
                        else if (heroTrack != null) onPlay(heroTrack, sections.firstOrNull()?.tracks ?: listOf(heroTrack))
                    },
            ) {
                val heroArt = heroTrack?.highResThumb(600)
                if (!heroArt.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(ctx).data(heroArt).crossfade(220).build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            // Mặt nạ alpha hòa tan mượt cả mép trên lẫn mép dưới (không còn vạch cắt cứng ở đỉnh hay đáy)
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        0.0f to Color(0x99000000),
                                        0.16f to Color.Black,
                                        0.56f to Color.Black,
                                        0.84f to Color(0x55000000),
                                        1.0f to Color.Transparent,
                                    ),
                                    blendMode = BlendMode.DstIn,
                                )
                            },
                    )
                    // Lớp tối dịu giúp đồng hồ thanh trạng thái & chữ nổi bật rõ nét
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color(0x78000000),
                                    0.35f to Color(0x45000000),
                                    0.80f to Color(0x88000000),
                                    1f to Color.Transparent,
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(greeting, color = OledColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Xin chào, $profileName", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                        }
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Tải lại", tint = OledColors.TextPrimary)
                        }
                        Spacer(Modifier.width(4.dp))
                        AvatarCircle(
                            avatarPath = avatarPath,
                            name = profileName,
                            size = 36.dp,
                            onClick = onOpenProfile,
                        )
                    }

                    if (heroTrack != null) {
                        Column {
                            Text(
                                text = if (heroIsCurrent) "Đang phát" else "Đề xuất cho bạn",
                                color = OledColors.Accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${heroTrack.title} - ${heroTrack.artist}",
                                color = Color.White,
                                fontSize = 20.sp,
                                lineHeight = 25.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                                    .clickable {
                                        if (heroIsCurrent) onTogglePlay()
                                        else onPlay(heroTrack, sections.firstOrNull()?.tracks ?: listOf(heroTrack))
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (heroIsCurrent && playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        heroIsCurrent && playback.isPlaying -> "Tạm dừng"
                                        heroIsCurrent -> "Tiếp tục"
                                        else -> "Phát ngay"
                                    },
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hàng "Phát gần đây" với thẻ "Đã thích" nổi bật đầu tiên giống Mochy
        if (likedTracks.isNotEmpty() || recent.isNotEmpty()) {
            item(key = "recent_head") { SectionHeader("Phát gần đây") }
            item(key = "recent_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (likedTracks.isNotEmpty()) {
                        item(key = "liked_hero_card") {
                            Column(
                                modifier = Modifier
                                    .width(126.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onPlay(likedTracks.first(), likedTracks) },
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(126.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFF4D6B8A), Color(0xFF1A3A3A), Color(0xFF141824))
                                            )
                                        )
                                        .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Favorite,
                                        contentDescription = "Đã thích",
                                        tint = Color.White,
                                        modifier = Modifier.size(44.dp),
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Đã thích",
                                    color = OledColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "${likedTracks.size} bài hát",
                                    color = OledColors.TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    items(recent.take(12), key = { "rec:${it.id}" }) { track ->
                        QuickCard(
                            track = track,
                            isActive = track.id == activeTrackId,
                            playCount = playCountOf(track.id),
                            onClick = { onPlay(track, recent) },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        // Bảng "Nghe nhiều nhất" xếp hạng 1..5 kiểu Mochy
        if (topTracks.isNotEmpty()) {
            item(key = "top_head") { SectionHeader("Nghe nhiều nhất") }
            itemsIndexed(topTracks, key = { _, s -> "home_top:${s.trackId}" }) { idx, stat ->
                val asTrack = Track(
                    id = stat.trackId,
                    title = stat.title,
                    artist = stat.artist,
                    thumbUrl = stat.thumbUrl,
                    source = if (stat.trackId.startsWith("local:")) TrackSource.LOCAL else TrackSource.YOUTUBE,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlay(asTrack, listOf(asTrack)) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${idx + 1}",
                        color = if (idx < 3) OledColors.Accent else OledColors.TextSecondary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.width(26.dp),
                    )
                    CoverArt(url = stat.thumbUrl, size = 48.dp, cornerRadius = 9.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stat.title,
                            color = if (stat.trackId == activeTrackId) OledColors.Accent else OledColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${stat.artist} · ${stat.playCount} lượt",
                            color = OledColors.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        if (localTracks.isNotEmpty()) {
            item(key = "local_head") { SectionHeader("Trên máy (${localTracks.size} bài)") }
            item(key = "local_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(localTracks.take(10), key = { "loc:${it.id}" }) { track ->
                        QuickCard(
                            track = track,
                            isActive = track.id == activeTrackId,
                            playCount = playCountOf(track.id),
                            onClick = { onPlay(track, localTracks) },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        if (loading && sections.isEmpty()) {
            item(key = "loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.5.dp)
                }
            }
        } else if (error != null && sections.isEmpty()) {
            item(key = "error") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(error, color = OledColors.TextSecondary, fontSize = 14.sp)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onRefresh,
                        colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                    ) {
                        Text("Thử lại", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            sections.forEachIndexed { sIdx, section ->
                item(key = "sec_h_$sIdx") { SectionHeader(section.title) }
                items(section.tracks.take(8), key = { "sec_${sIdx}_${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isActive = track.id == activeTrackId,
                        isLiked = track.id in likedIds,
                        playCount = playCountOf(track.id),
                        onClick = { onPlay(track, section.tracks) },
                        onToggleLike = { onToggleLike(track) },
                        onDislike = { onDislike(track) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickCard(
    track: Track,
    isActive: Boolean,
    playCount: Int,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(126.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        CoverArt(url = track.highResThumb(260), size = 126.dp, cornerRadius = 14.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            text = track.title,
            color = if (isActive) OledColors.Accent else OledColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val sub = if (playCount > 0) "${track.artist} · $playCount lượt" else track.artist
        Text(
            text = sub,
            color = OledColors.TextSecondary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onPickHistory: (String) -> Unit,
    onRemoveHistory: (String) -> Unit,
    history: List<String>,
    onlineResults: List<Track>,
    localTracks: List<Track>,
    loading: Boolean,
    error: String?,
    activeTrackId: String?,
    likedIds: Set<String>,
    playCountOf: (String) -> Int,
    bottomInset: Dp,
    onPlay: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onDislike: (Track) -> Unit,
) {
    val kb = LocalSoftwareKeyboardController.current
    val isGlass = LocalUiStyle.current == UiStyle.LIQUID_GLASS
    val localMatches = remember(query, localTracks) {
        val q = query.trim()
        if (q.isEmpty()) emptyList()
        else localTracks.filter { it.title.contains(q, true) || it.artist.contains(q, true) }.take(10)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Text(
            text = "Tìm kiếm",
            color = OledColors.TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
        )

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Tìm bài hát, nghệ sĩ (Online + Máy)...", color = OledColors.TextSecondary, fontSize = 14.sp) },
            singleLine = true,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = OledColors.TextSecondary) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Xoá", tint = OledColors.TextSecondary)
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                kb?.hide()
                onSubmit()
            }),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = if (isGlass) Color.White.copy(alpha = 0.14f) else OledColors.SurfaceElevated,
                unfocusedContainerColor = if (isGlass) Color.White.copy(alpha = 0.08f) else OledColors.Surface,
                focusedBorderColor = OledColors.Accent,
                unfocusedBorderColor = if (isGlass) Color.White.copy(alpha = 0.24f) else OledColors.Divider,
                focusedTextColor = OledColors.TextPrimary,
                unfocusedTextColor = OledColors.TextPrimary,
                cursorColor = OledColors.Accent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = bottomInset),
        ) {
            if (query.isBlank() && onlineResults.isEmpty()) {
                if (history.isNotEmpty()) {
                    item(key = "hist_head") { SectionHeader("Tìm gần đây") }
                    items(history.take(5), key = { "h:$it" }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    kb?.hide()
                                    onPickHistory(item)
                                }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = OledColors.TextSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(item, color = OledColors.TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onRemoveHistory(item) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Xoá lịch sử", tint = OledColors.TextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Khám phá "Tâm trạng & khoảnh khắc" 2 cột kiểu Mochy
                item(key = "moods_head") { SectionHeader("Tâm trạng và khoảnh khắc") }
                item(key = "moods_grid") {
                    MoodCardGrid(
                        cards = MOOD_CARDS,
                        onPick = { card ->
                            kb?.hide()
                            onPickHistory(card.query)
                        },
                    )
                }

                // Khám phá "Dòng nhạc" 2 cột (nhắm đúng scene Việt cho New Wave & Cloud Rap)
                item(key = "genres_head") { SectionHeader("Dòng nhạc") }
                item(key = "genres_grid") {
                    val genreCards = remember {
                        listOf(
                            MoodCard("New Wave", GENRE_QUERIES["New Wave"]?.firstOrNull() ?: "Kiddi Lil Liem", 0xFF1F3B36),
                            MoodCard("Cloud Rap", GENRE_QUERIES["Cloud Rap"]?.firstOrNull() ?: "Lil Liem Kiddi", 0xFF2B2848),
                            MoodCard("V-Pop", GENRE_QUERIES["V-Pop"]?.firstOrNull() ?: "V-Pop hit", 0xFF422638),
                            MoodCard("Hip-Hop", GENRE_QUERIES["Hip-Hop"]?.firstOrNull() ?: "Rap Việt", 0xFF3E311E),
                            MoodCard("K-Pop", GENRE_QUERIES["K-Pop"]?.firstOrNull() ?: "K-Pop top", 0xFF1F334B),
                            MoodCard("Indie", GENRE_QUERIES["Indie"]?.firstOrNull() ?: "Indie Việt", 0xFF2A3B28),
                        )
                    }
                    MoodCardGrid(
                        cards = genreCards,
                        onPick = { card ->
                            kb?.hide()
                            onPickHistory(card.query)
                        },
                    )
                }
            }

            if (localMatches.isNotEmpty()) {
                item(key = "loc_res_head") { SectionHeader("Có sẵn trong máy") }
                items(localMatches, key = { "sl:${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isActive = track.id == activeTrackId,
                        isLiked = track.id in likedIds,
                        playCount = playCountOf(track.id),
                        onClick = { onPlay(track, localMatches) },
                        onToggleLike = { onToggleLike(track) },
                        onDislike = { onDislike(track) },
                    )
                }
            }

            if (loading) {
                item(key = "search_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.5.dp)
                    }
                }
            } else if (error != null) {
                item(key = "search_err") {
                    Text(error, color = Color(0xFFFF7A7A), fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                }
            } else if (onlineResults.isNotEmpty()) {
                item(key = "yt_res_head") { SectionHeader("YouTube Music") }
                items(onlineResults, key = { "sy:${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isActive = track.id == activeTrackId,
                        isLiked = track.id in likedIds,
                        playCount = playCountOf(track.id),
                        onClick = { onPlay(track, onlineResults) },
                        onToggleLike = { onToggleLike(track) },
                        onDislike = { onDislike(track) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryScreen(
    library: LibrarySnapshot,
    localTracks: List<Track>,
    hasLocalPermission: Boolean,
    activeTrackId: String?,
    bottomInset: Dp,
    onRequestPermission: () -> Unit,
    onRefreshLocal: () -> Unit,
    onPlay: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onDislike: (Track) -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf(LibraryFilter.ALL) }
    val tracks = remember(filter, library, localTracks) {
        when (filter) {
            LibraryFilter.ALL -> (library.liked + localTracks).distinctBy { it.id }
            LibraryFilter.LIKED -> library.liked
            LibraryFilter.LOCAL -> localTracks
            LibraryFilter.RECENT -> library.recent.filterNot { it.id in library.dislikedIds }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Thư viện", color = OledColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Row {
                if (tracks.isNotEmpty()) {
                    IconButton(onClick = { onPlay(tracks.random(), tracks) }) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = "Phát ngẫu nhiên", tint = OledColors.Accent)
                    }
                }
                if (hasLocalPermission) {
                    IconButton(onClick = onRefreshLocal) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Quét lại nhạc máy", tint = OledColors.TextPrimary)
                    }
                }
            }
        }

        // Lưới Bento 2x2 kiểu Mochy (bấm vào từng ô để lọc ngay)
        val artistCount = remember(library, localTracks) {
            (library.liked + localTracks + library.recent).map { it.artist }.distinct().size
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LibraryBentoCard(
                label = "Đã thích",
                count = library.liked.size,
                active = filter == LibraryFilter.LIKED,
                onClick = { filter = LibraryFilter.LIKED },
                modifier = Modifier.weight(1f),
            )
            LibraryBentoCard(
                label = "Trên máy",
                count = localTracks.size,
                active = filter == LibraryFilter.LOCAL,
                onClick = { filter = LibraryFilter.LOCAL },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LibraryBentoCard(
                label = "Gần đây",
                count = library.recent.size,
                active = filter == LibraryFilter.RECENT,
                onClick = { filter = LibraryFilter.RECENT },
                modifier = Modifier.weight(1f),
            )
            LibraryBentoCard(
                label = "Nghệ sĩ",
                count = artistCount,
                active = filter == LibraryFilter.ALL,
                onClick = { filter = LibraryFilter.ALL },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(LibraryFilter.entries) { f ->
                val selected = f == filter
                FilterChip(
                    selected = selected,
                    onClick = { filter = f },
                    label = { Text(f.label, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OledColors.Accent,
                        selectedLabelColor = Color.Black,
                        containerColor = OledColors.SurfaceElevated,
                        labelColor = OledColors.TextPrimary,
                    ),
                    border = null,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (!hasLocalPermission && (filter == LibraryFilter.ALL || filter == LibraryFilter.LOCAL)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .glassSurface(cornerRadius = 16.dp, elevated = true, showBorderInDefault = false),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Quét nhạc có sẵn trong máy", color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Cấp quyền đọc âm thanh để phát MP3/FLAC offline.", color = OledColors.TextSecondary, fontSize = 12.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text("Cho phép", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        if (tracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text("Chưa có bài hát nào trong mục này", color = OledColors.TextSecondary, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = bottomInset),
            ) {
                items(tracks, key = { "lib:${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isActive = track.id == activeTrackId,
                        isLiked = track.id in library.likedIds,
                        playCount = library.playCountOf(track.id),
                        onClick = { onPlay(track, tracks) },
                        onToggleLike = { onToggleLike(track) },
                        onDislike = { onDislike(track) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MoodCardGrid(
    cards: List<MoodCard>,
    onPick: (MoodCard) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        cards.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { card ->
                    val base = Color(card.colorHex)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(74.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(base, lerp(base, Color.Black, 0.35f))))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                            .clickable { onPick(card) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        // Khối trang trí nghiêng góc phải giống thẻ Mood của Mochy
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(38.dp)
                                .rotate(16f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                        )
                        Text(
                            text = card.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.align(Alignment.CenterStart),
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LibraryBentoCard(
    label: String,
    count: Int,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .glassSurface(cornerRadius = 16.dp, elevated = active, tint = if (active) OledColors.Accent else Color.Transparent)
            .let { m ->
                if (active) m.border(1.2.dp, OledColors.Accent.copy(alpha = 0.7f), RoundedCornerShape(16.dp)) else m
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(label, color = OledColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(
            text = "$count",
            color = if (active) OledColors.Accent else OledColors.TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = OledColors.TextPrimary,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
    )
}

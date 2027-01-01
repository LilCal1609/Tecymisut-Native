package com.tecymisut.player.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader as AndroidShader
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.webkit.CookieManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.layout
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tecymisut.player.data.AppUpdater
import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.data.JamRole
import com.tecymisut.player.data.JamSessionManager
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.OfflineDownloadManager
import com.tecymisut.player.data.OfflineLibraryState
import com.tecymisut.player.data.PinVerifyResult
import com.tecymisut.player.data.YouTubeWatchSync
import com.tecymisut.player.data.SecurityManager
import com.tecymisut.player.data.SocialClient
import com.tecymisut.player.data.SupabaseSync
import com.tecymisut.player.data.TecymisutMessagingService
import com.tecymisut.player.model.AlbumItem
import com.tecymisut.player.model.ClockStyle
import com.tecymisut.player.model.NavBarStyle
import com.tecymisut.player.model.CommunityUpload
import com.tecymisut.player.model.FriendEntry
import com.tecymisut.player.model.GENRE_QUERIES
import com.tecymisut.player.model.GenreFeedFilter
import com.tecymisut.player.model.AutoMixEntry
import com.tecymisut.player.model.HomeSection
import com.tecymisut.player.model.LinkedCollection
import com.tecymisut.player.model.MOOD_CARDS
import com.tecymisut.player.model.MoodCard
import com.tecymisut.player.model.MusicPlatform
import com.tecymisut.player.model.NowPlayingStatus
import com.tecymisut.player.model.ProfileCosmetics
import com.tecymisut.player.model.ProfileTitle
import com.tecymisut.player.model.PublicProfileShowcase
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.SPOTIFY_RADIO_PASTELS
import com.tecymisut.player.model.SearchScope
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.TrackStat
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.player.PlaybackUiState
import com.tecymisut.player.player.PlayerController
import com.tecymisut.player.player.QueueOrigin
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private enum class NavTab(val icon: ImageVector) {
    HOME(Icons.Rounded.Home),
    SEARCH(Icons.Rounded.Search),
    RANK(Icons.Rounded.EmojiEvents),
    LIBRARY(Icons.Rounded.LibraryMusic),
    PROFILE(Icons.Rounded.Person),
}

private enum class LibraryFilter {
    SHOWCASE,
    LIKED,
    OFFLINE,
    HISTORY,
    COLLECTIONS,
    ARTISTS,
    ALBUMS,
    PLAYLISTS,
    LOCAL,
}

private data class SharePayload(
    val kind: String,
    val title: String,
    val subtitle: String,
    val tracks: List<Track>,
)

@Composable
fun AppRoot(
    playerController: PlayerController,
    libraryStore: LibraryStore,
    supabaseSync: SupabaseSync,
    securityManager: SecurityManager,
    appUpdater: AppUpdater,
    youTubeWatchSync: YouTubeWatchSync,
    offlineDownloadManager: OfflineDownloadManager,
    jamSessionManager: JamSessionManager,
    localTracks: List<Track>,
    hasLocalPermission: Boolean,
    hasNotifPermission: Boolean,
    biometricUnlockSignal: Int,
    pickedCommunityAudioUri: Uri?,
    onRequestLocalPermission: () -> Unit,
    onRequestNotifPermission: () -> Unit,
    onRefreshLocal: () -> Unit,
    onPickAvatar: () -> Unit,
    onPickCommunityAudio: () -> Unit,
    onClearPickedCommunityAudio: () -> Unit,
    onSignInGoogle: () -> Unit,
    onRequestBiometricUnlock: () -> Unit,
    onInstallUpdate: () -> Unit,
) {
    val playback by playerController.uiState.collectAsStateWithLifecycle()
    val progress by playerController.progress.collectAsStateWithLifecycle()
    val lyricsState by playerController.lyrics.collectAsStateWithLifecycle()
    val streamProbes by playerController.streamProbes.collectAsStateWithLifecycle()
    val probingStreams by playerController.probingStreams.collectAsStateWithLifecycle()
    val library by libraryStore.state.collectAsStateWithLifecycle()
    val cloud by supabaseSync.state.collectAsStateWithLifecycle()
    val updateState by appUpdater.state.collectAsStateWithLifecycle()
    val ytSyncState by youTubeWatchSync.state.collectAsStateWithLifecycle()
    val offlineState by offlineDownloadManager.state.collectAsStateWithLifecycle()
    val jamState by jamSessionManager.state.collectAsStateWithLifecycle()
    var jamDialogOpen by remember { mutableStateOf(false) }
    var showYouTubeLogin by remember { mutableStateOf(false) }
    var showSpotifyLogin by remember { mutableStateOf(false) }
    var streamSelectorOpen by remember { mutableStateOf(false) }

    val accountKey = cloud.session?.userId ?: "guest"
    var pinEnabled by remember(accountKey) { mutableStateOf(securityManager.isPinEnabled(accountKey)) }
    var biometricEnabled by remember(accountKey) { mutableStateOf(securityManager.isBiometricEnabled(accountKey)) }
    var appUnlocked by remember(accountKey) { mutableStateOf(!securityManager.isPinEnabled(accountKey)) }

    LaunchedEffect(biometricUnlockSignal) {
        if (biometricUnlockSignal > 0) appUnlocked = true
    }

    // Nhịp tim 4 phút khi đang phát nhạc để trạng thái "Đang nghe nhạc" trên Hồ sơ luôn tươi mới
    var presenceHeartbeat by remember { mutableIntStateOf(0) }
    LaunchedEffect(cloud.session?.userId, playback.isPlaying, playback.currentTrack?.id) {
        if (cloud.session == null || !playback.isPlaying || playback.currentTrack == null) return@LaunchedEffect
        while (true) {
            delay(240_000L)
            presenceHeartbeat += 1
        }
    }

    // Cập nhật danh bạ bạn bè, bảng xếp hạng & hồ sơ công khai (kèm trạng thái Đang nghe nhạc trực tiếp) lên Supabase
    // CHỈ đẩy sau khi cloudSyncedOnce == true để máy mới đăng nhập KHÔNG BAO GIỜ ghi đè dữ liệu rỗng lên tài khoản!
    LaunchedEffect(
        cloud.session?.userId,
        cloud.cloudSyncedOnce,
        library.profile.name,
        library.profile.avatarPath,
        library.profile.profileCardColorHex,
        library.profile.avatarFrame,
        library.profile.nameEffect,
        library.profile.nameFont,
        library.profile.profileCardEffect,
        library.profile.profileBanner,
        library.profile.selectedTitleId,
        library.profile.profileUpdatedAtMs,
        library.profile.nameUpdatedAtMs,
        library.profile.economy,
        library.listenEvents.size,
        library.totalListenSec,
        playback.currentTrack?.id,
        playback.isPlaying,
        presenceHeartbeat,
    ) {
        val s = cloud.session ?: return@LaunchedEffect
        if (!cloud.cloudSyncedOnce) return@LaunchedEffect
        delay(900L) // Tránh gửi liên tiếp khi người dùng bấm chuyển bài nhanh
        val avatar = library.profile.avatarPath?.takeIf { it.startsWith("http", ignoreCase = true) } ?: s.avatarUrl
        SocialClient.syncDirectoryEntry(s, library.profile.name, avatar)
        val allRecap = LibraryStore.buildRecap(library.listenEvents, RecapPeriod.ALL)
        val monthRecap = LibraryStore.buildRecap(library.listenEvents, RecapPeriod.MONTH)
        val unlockedTitles = ProfileCosmetics.unlockedTitlesFor(
            recap = allRecap,
            likedCount = library.liked.size,
            collectionCount = library.playlists.size + library.linkedCollections.size,
            events = library.listenEvents,
            economy = library.profile.economy,
        )
        val validTitleId = ProfileTitle.byId(library.profile.selectedTitleId)?.takeIf {
            it.id in library.profile.economy.claimedTitleIds || (it == ProfileTitle.NEWBIE && it in unlockedTitles)
        }?.id
        val curTrack = playback.currentTrack
        val liveNowPlaying = curTrack?.let { t ->
            NowPlayingStatus(
                trackId = t.id,
                title = t.title,
                artist = t.artist,
                thumbUrl = t.thumbUrl?.takeIf { it.startsWith("http", ignoreCase = true) },
                isPlaying = playback.isPlaying,
                updatedAtMs = System.currentTimeMillis(),
            )
        }
        SocialClient.syncListeningStats(
            session = s,
            displayName = library.profile.name,
            avatarUrl = avatar,
            totalSeconds = allRecap.totalSeconds.toLong(),
            monthSeconds = monthRecap.totalSeconds.toLong(),
            totalPlays = allRecap.totalPlays,
            topArtist = allRecap.topArtists.firstOrNull()?.artist,
        )
        SocialClient.syncPublicProfileShowcase(
            session = s,
            showcase = PublicProfileShowcase(
                userId = s.userId,
                friendCode = SocialClient.friendCodeOf(s.userId),
                displayName = library.profile.name.ifBlank { s.displayName.ifBlank { "Member" } },
                avatarUrl = avatar,
                cardColorHex = library.profile.profileCardColorHex,
                avatarFrame = library.profile.avatarFrame,
                nameEffect = library.profile.nameEffect,
                nameFont = library.profile.nameFont,
                profileCardEffect = library.profile.profileCardEffect,
                profileBanner = library.profile.profileBanner,
                titleId = validTitleId,
                totalSeconds = allRecap.totalSeconds.toLong(),
                monthSeconds = monthRecap.totalSeconds.toLong(),
                totalPlays = allRecap.totalPlays,
                monthPlays = monthRecap.totalPlays,
                monthKey = SocialClient.currentMonthKey(),
                topTracks = allRecap.topTracks.take(3),
                rankedTracks = LibraryStore.buildRankedTrackStats(library),
                topArtists = allRecap.topArtists.take(3),
                profileUpdatedAtMs = library.profile.profileUpdatedAtMs,
                nameUpdatedAtMs = library.profile.nameUpdatedAtMs,
                economy = library.profile.economy,
                nowPlaying = liveNowPlaying,
            ),
        )
        val remoteUploads = SocialClient.fetchUserCommunityUploadCount(s.userId)
        if (remoteUploads > library.profile.economy.communityUploadCount) {
            libraryStore.recordCommunityUpload(minServerCount = remoteUploads)
        }
    }

    // Tự động gửi thông báo về máy khi đạt điều kiện mở danh hiệu mới (chờ đồng bộ cloud xong để không báo trùng khi đổi máy)
    val titleNotifCtx = LocalContext.current.applicationContext
    LaunchedEffect(
        cloud.session?.userId,
        cloud.cloudSyncedOnce,
        library.listenEvents.size,
        library.liked.size,
        library.playlists.size,
        library.linkedCollections.size,
        library.profile.economy.likedProfileIds.size,
        library.profile.economy.totalMusicChatsSent,
        library.profile.economy.communityUploadCount,
    ) {
        if (cloud.session != null && !cloud.cloudSyncedOnce) return@LaunchedEffect
        val allRecap = LibraryStore.buildRecap(library.listenEvents, RecapPeriod.ALL)
        val eligible = ProfileCosmetics.unlockedTitlesFor(
            recap = allRecap,
            likedCount = library.liked.size,
            collectionCount = library.playlists.size + library.linkedCollections.size,
            events = library.listenEvents,
            economy = library.profile.economy,
        )
        val eco = library.profile.economy
        val newlyUnlocked = eligible.filter { it.id !in eco.claimedTitleIds && it.id !in eco.notifiedTitleIds && it != ProfileTitle.NEWBIE }
        if (newlyUnlocked.isNotEmpty()) {
            TecymisutMessagingService.notifyNewTitles(titleNotifCtx, newlyUnlocked, library.profile.language)
            libraryStore.markTitlesNotified(newlyUnlocked.mapTo(HashSet()) { it.id })
        }
    }

    val scope = rememberCoroutineScope()
    var currentTab by rememberSaveable { mutableStateOf(NavTab.HOME) }
    val tabPagerState = rememberPagerState(
        initialPage = currentTab.ordinal,
        pageCount = { NavTab.entries.size },
    )
    var navScrubSlot by remember { mutableStateOf<Float?>(null) }
    val pagerCaptureLayer = rememberGraphicsLayer()
    var captureJumpSnapshot by remember { mutableStateOf(false) }
    val pendingJumpCaptureRef = remember { arrayOfNulls<kotlinx.coroutines.CompletableDeferred<Unit>>(1) }
    var jumpSlideActive by remember { mutableStateOf(false) }
    var jumpForward by remember { mutableStateOf(true) }
    val jumpSlideProgress = remember { Animatable(1f) }
    var jumpSlideJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val selectTab: (NavTab) -> Unit = { target ->
        navScrubSlot = null
        val fromIdx = tabPagerState.currentPage
        currentTab = target
        pendingJumpCaptureRef[0]?.cancel()
        pendingJumpCaptureRef[0] = null
        captureJumpSnapshot = false
        jumpSlideJob?.cancel()
        if (library.profile.lowSpecMode) {
            jumpSlideActive = false
            jumpSlideJob = scope.launch { tabPagerState.scrollToPage(target.ordinal) }
        } else if (LiquidDropPhysics.shouldUseAdjacentSkipJump(fromIdx, target.ordinal, lowSpec = false)) {
            // Nhảy xa (>= 2 trang): chờ chắc chắn drawWithContent ghi xong khung hình cũ rồi mới mở lớp trượt (tránh race Choreographer ra khung đen!)
            jumpForward = target.ordinal > fromIdx
            jumpSlideJob = scope.launch {
                val captured = kotlinx.coroutines.CompletableDeferred<Unit>()
                pendingJumpCaptureRef[0] = captured
                captureJumpSnapshot = true
                kotlinx.coroutines.withTimeoutOrNull(48L) { captured.await() }
                pendingJumpCaptureRef[0] = null
                captureJumpSnapshot = false
                jumpSlideActive = true
                jumpSlideProgress.snapTo(0f)
                tabPagerState.scrollToPage(target.ordinal)
                androidx.compose.runtime.withFrameNanos { }
                jumpSlideProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.90f, stiffness = 380f),
                )
                jumpSlideActive = false
            }
        } else {
            jumpSlideActive = false
            jumpSlideJob = scope.launch {
                tabPagerState.animateScrollToPage(
                    page = target.ordinal,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f),
                )
            }
        }
    }
    LaunchedEffect(tabPagerState) {
        snapshotFlow { tabPagerState.settledPage }.collectLatest { page ->
            if (navScrubSlot == null && !jumpSlideActive) {
                val settled = NavTab.entries.getOrNull(page) ?: NavTab.HOME
                if (currentTab != settled) currentTab = settled
            }
        }
    }
    LaunchedEffect(tabPagerState) {
        snapshotFlow { navScrubSlot }.collectLatest { s ->
            if (s == null) return@collectLatest
            if (jumpSlideActive) {
                jumpSlideJob?.cancel()
                jumpSlideActive = false
            }
            val (page, frac) = LiquidDropPhysics.continuousSlotToPager(s, NavTab.entries.size)
            tabPagerState.scrollToPage(page, frac)
        }
    }
    var libraryFilter by rememberSaveable { mutableStateOf(LibraryFilter.LIKED) }
    var playerExpanded by rememberSaveable { mutableStateOf(false) }
    val playerSheetProgress = remember { Animatable(if (playerExpanded) 1f else 0f) }
    var playerSheetDragging by remember { mutableStateOf(false) }
    var playerSheetJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var miniBarTopPx by remember { mutableFloatStateOf(0f) }
    var rootHeightPx by remember { mutableFloatStateOf(0f) }
    var recapOpen by rememberSaveable { mutableStateOf(false) }
    var leaderboardOpen by rememberSaveable { mutableStateOf(false) }
    var editingGenres by rememberSaveable { mutableStateOf(false) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var communityOpen by rememberSaveable { mutableStateOf(false) }
    var friendsOpen by rememberSaveable { mutableStateOf(false) }
    var customizeOpen by rememberSaveable { mutableStateOf(false) }
    var customizeInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var questsOpen by rememberSaveable { mutableStateOf(false) }
    var xmasEventOpen by rememberSaveable { mutableStateOf(false) }
    var nameGachaOpen by rememberSaveable { mutableStateOf(false) }
    var bannerPickerOpen by rememberSaveable { mutableStateOf(false) }
    var storeOpen by rememberSaveable { mutableStateOf(false) }
    var adminPanelOpen by rememberSaveable { mutableStateOf(false) }
    var pendingChatFriend by remember { mutableStateOf<FriendEntry?>(null) }
    var audioLabOpen by rememberSaveable { mutableStateOf(false) }
    var artistPageName by rememberSaveable { mutableStateOf<String?>(null) }

    var reviewTrack by remember { mutableStateOf<Track?>(null) }
    var shareTarget by remember { mutableStateOf<SharePayload?>(null) }
    var addToPlaylistTrack by remember { mutableStateOf<Track?>(null) }
    var quickPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }
    var showQuickPlaylistPicker by remember { mutableStateOf(false) }
    var quickPendingTrack by remember { mutableStateOf<Track?>(null) }
    var linkingPlatform by remember { mutableStateOf<MusicPlatform?>(null) }

    var homeSections by remember { mutableStateOf<List<HomeSection>>(emptyList()) }
    var genreSections by remember { mutableStateOf<List<HomeSection>>(emptyList()) }
    var communityTrending by remember { mutableStateOf<List<CommunityUpload>>(emptyList()) }
    var homeLoading by remember { mutableStateOf(true) }
    var homeError by remember { mutableStateOf<String?>(null) }
    var genreLoading by remember { mutableStateOf(false) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchScope by rememberSaveable { mutableStateOf(library.profile.searchScope) }
    LaunchedEffect(library.profile.searchScope) {
        searchScope = library.profile.searchScope
    }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    var showSuggestions by remember { mutableStateOf(false) }
    var searchSuggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var searchResults by remember { mutableStateOf<List<Track>>(emptyList()) }
    var searchLoading by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    // Gợi ý tìm kiếm tức thì mỗi khi người dùng đang gõ (vd: gõ "dang" -> hiện "dangrangto", "dáng em", "đáng ra anh không nên"...)
    LaunchedEffect(searchQuery, showSuggestions) {
        val q = searchQuery.trim()
        if (!showSuggestions || q.isEmpty()) {
            searchSuggestions = emptyList()
            return@LaunchedEffect
        }
        delay(150L)
        searchSuggestions = InnerTubeClient.fetchSearchSuggestions(q)
    }

    // Mỗi lần vào app ở chế độ khách sẽ tự tạo mã tên khách ngẫu nhiên user********
    LaunchedEffect(cloud.session == null && cloud.guestMode) {
        if (cloud.session == null && cloud.guestMode) {
            libraryStore.assignRandomGuestName()
        }
    }

    fun toggleLikeSynced(t: Track) {
        libraryStore.toggleLike(t)
        playerController.syncNotificationButtons()
    }

    fun loadHome(feedScope: SearchScope = library.profile.searchScope) {
        scope.launch {
            homeLoading = true
            homeError = null
            try {
                coroutineScope {
                    val feedJob = async { InnerTubeClient.loadHomeFeed(feedScope) }
                    val commJob = async { SocialClient.fetchCommunityTracks(limit = 10) }
                    homeSections = feedJob.await()
                    communityTrending = commJob.await()
                }
            } catch (e: Exception) {
                homeError = e.message ?: "Không tải được trang chủ YouTube Music"
            } finally {
                homeLoading = false
            }
        }
    }

    fun loadGenreMix(
        genres: List<String>,
        feedScope: SearchScope = library.profile.searchScope,
        rotateQueries: Boolean = false,
    ) {
        if (genres.isEmpty()) {
            genreSections = emptyList()
            genreLoading = false
            return
        }
        val dislikedSnapshot = library.dislikedIds
        scope.launch {
            genreLoading = true
            try {
                // Tải đầy đủ TẤT CẢ thể loại người dùng đã chọn, lọc sạch nhạc xưa/liên khúc/bài đã dislike
                val built = coroutineScope {
                    genres.map { pick ->
                        async {
                            val baseQueries = GenreFeedFilter.queriesFor(pick)
                            val queries = (if (rotateQueries && baseQueries.size > 1) baseQueries.drop(1) + baseQueries.first() else baseQueries).take(3)
                            val batches = queries.mapIndexed { idx, q ->
                                async {
                                    runCatching { InnerTubeClient.searchSongs(q, extended = idx == 0, scope = feedScope) }
                                        .getOrDefault(emptyList())
                                }
                            }.awaitAll()
                            val merged = buildList {
                                val maxLen = batches.maxOfOrNull { it.size } ?: 0
                                for (i in 0 until maxLen) {
                                    for (b in batches) {
                                        if (i < b.size) add(b[i])
                                    }
                                }
                            }.distinctBy { it.id }
                            val filtered = GenreFeedFilter.filterForGenre(pick, merged, dislikedSnapshot).take(32)
                            if (filtered.isNotEmpty()) HomeSection(title = "Đề xuất · $pick", tracks = filtered) else null
                        }
                    }.awaitAll().filterNotNull()
                }
                if (built.isNotEmpty() || genreSections.isEmpty()) {
                    genreSections = built
                }
            } finally {
                genreLoading = false
            }
        }
    }

    fun runSearch(raw: String, targetScope: SearchScope = searchScope) {
        val q = raw.trim()
        searchJob?.cancel()
        showSuggestions = false
        searchQuery = q
        searchScope = targetScope
        searchSuggestions = emptyList()
        if (q.isEmpty()) {
            searchResults = emptyList()
            searchError = null
            searchLoading = false
            return
        }
        libraryStore.addSearchHistory(q)
        searchJob = scope.launch {
            searchLoading = true
            searchError = null
            try {
                // Tìm song song YouTube Music (Top + Songs + Videos) & YouTube thường (tối đa 60 bài) để không sót bài nào
                val fetched = InnerTubeClient.searchSongs(q, extended = true, scope = targetScope)
                if (searchQuery == q && searchScope == targetScope) {
                    searchResults = fetched
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                if (searchQuery == q) {
                    searchError = e.message ?: "Tìm kiếm thất bại"
                }
            } finally {
                if (searchQuery == q && searchScope == targetScope) {
                    searchLoading = false
                }
            }
        }
    }

    LaunchedEffect(library.profile.searchScope) { loadHome(library.profile.searchScope) }
    LaunchedEffect(library.profile.selectedGenres, library.profile.searchScope) {
        loadGenreMix(library.profile.selectedGenres, library.profile.searchScope)
    }

    // Luôn hiển thị hộp thoại thông báo cập nhật mới ở mọi màn hình khi bản hiện tại cũ hơn (kèm nút ẩn trong hôm nay)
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
                    text = "Có bản cập nhật mới v${startupUpdate.versionName}",
                    color = OledColors.TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Phiên bản hiện tại: ${updateState.currentVersion} → mới: v${startupUpdate.versionName}$sizeMb.\nCập nhật đè trực tiếp, giữ nguyên dữ liệu.",
                        color = OledColors.TextSecondary,
                        fontSize = 13.5.sp,
                    )
                    val latestNotes = remember(startupUpdate.releaseNotes) {
                        AppUpdater.extractLatestSection(startupUpdate.releaseNotes)
                    }
                    if (latestNotes.plainBody.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 190.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .verticalScroll(rememberScrollState())
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                TecyIcon(TecyGlyph.SPARKLES, size = 14.dp)
                                Text("Có gì mới:", color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Text(
                                text = latestNotes.plainBody,
                                color = OledColors.TextPrimary.copy(alpha = 0.9f),
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                            )
                        }
                    }
                    if (updateState.downloading) {
                        LinearProgressIndicator(
                            progress = { updateState.progress },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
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
                            Text("Không hiện lại trong hôm nay", color = OledColors.TextSecondary, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onInstallUpdate,
                    enabled = !updateState.downloading,
                    colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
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

    if (cloud.session == null && !cloud.guestMode) {
        GoogleLoginScreen(
            cloud = cloud,
            onSignInGoogle = onSignInGoogle,
            onContinueGuest = {
                libraryStore.assignRandomGuestName()
                supabaseSync.continueAsGuest()
            },
        )
        return
    }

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

    if (!library.profile.onboardingDone) {
        GenreOnboardingScreen(
            initialSelected = library.profile.selectedGenres,
            isEditMode = false,
            onSave = { picked -> libraryStore.saveGenres(picked, markOnboarded = true) },
            onCancel = { libraryStore.saveGenres(emptyList(), markOnboarded = true) },
        )
        return
    }

    // Hộp thoại "Có gì mới" hiện 1 lần khi bản vừa cài có nội dung RELEASE_NOTES.md mới thật sự
    if (updateState.showWhatsNewDialog && updateState.whatsNew.items.isNotEmpty() && !(startupUpdate != null && updateState.showStartupDialog)) {
        WhatsNewDialog(
            versionName = updateState.currentVersion,
            notes = updateState.whatsNew,
            onDismiss = { appUpdater.dismissWhatsNew() },
        )
    }

    val uiStyle = library.profile.uiStyle
    val lowSpec = library.profile.lowSpecMode
    val isGlass = uiStyle.isAnyGlass()
    val strings = remember(library.profile.language) { stringsFor(library.profile.language) }
    val activeAccent = if (playback.currentTrack != null) playback.accentTint else Color(0xFF173D32)

    // Đồng bộ 1:1 tiến độ morph Mini-Player ↔ Full-Player (tap hoặc Back chạy spring mượt, lowSpec snap tức thì)
    val dragSpanPx = (rootHeightPx * 0.66f).coerceAtLeast(360f)
    val openPlayerSmooth: () -> Unit = {
        if (playback.currentTrack != null) {
            playerExpanded = true
            playerSheetJob?.cancel()
            playerSheetJob = scope.launch {
                if (lowSpec) playerSheetProgress.snapTo(1f)
                else playerSheetProgress.animateTo(1f, spring(dampingRatio = 0.80f, stiffness = 310f))
            }
        }
    }
    val closePlayerSmooth: () -> Unit = {
        playerExpanded = false
        playerSheetJob?.cancel()
        playerSheetJob = scope.launch {
            if (lowSpec) playerSheetProgress.snapTo(0f)
            else playerSheetProgress.animateTo(0f, spring(dampingRatio = 0.84f, stiffness = 340f))
        }
    }

    BackHandler(
        enabled = xmasEventOpen || nameGachaOpen || bannerPickerOpen || storeOpen || questsOpen || customizeOpen || artistPageName != null || audioLabOpen || editingGenres || recapOpen || leaderboardOpen || settingsOpen || communityOpen || friendsOpen || playerExpanded
    ) {
        when {
            xmasEventOpen -> xmasEventOpen = false
            nameGachaOpen -> nameGachaOpen = false
            bannerPickerOpen -> bannerPickerOpen = false
            storeOpen -> storeOpen = false
            questsOpen -> questsOpen = false
            customizeOpen -> customizeOpen = false
            artistPageName != null -> artistPageName = null
            audioLabOpen -> audioLabOpen = false
            editingGenres -> editingGenres = false
            recapOpen -> recapOpen = false
            leaderboardOpen -> leaderboardOpen = false
            settingsOpen -> settingsOpen = false
            communityOpen -> communityOpen = false
            friendsOpen -> friendsOpen = false
            playerExpanded -> closePlayerSmooth()
        }
    }
    val dragPlayerSheetDelta: (Float) -> Unit = { deltaY ->
        if (playback.currentTrack != null && !lowSpec) {
            playerSheetDragging = true
            playerSheetJob?.cancel()
            val cur = playerSheetProgress.value
            val step = -deltaY / dragSpanPx
            val raw = cur + step
            val rubber = when {
                raw < 0f -> raw * 0.22f
                raw > 1f -> 1f + (raw - 1f) * 0.16f
                else -> raw
            }.coerceIn(-0.04f, 1.04f)
            scope.launch { playerSheetProgress.snapTo(rubber) }
        }
    }
    val releasePlayerSheetDrag: (Float) -> Unit = { velYPxPerSec ->
        playerSheetDragging = false
        val p = playerSheetProgress.value
        val expand = when {
            velYPxPerSec < -420f -> true
            velYPxPerSec > 420f -> false
            else -> p > 0.34f
        }
        playerExpanded = expand
        val target = if (expand) 1f else 0f
        val initVel = (-velYPxPerSec / dragSpanPx).coerceIn(-5f, 5f)
        playerSheetJob?.cancel()
        playerSheetJob = scope.launch {
            if (lowSpec) playerSheetProgress.snapTo(target)
            else playerSheetProgress.animateTo(
                targetValue = target,
                animationSpec = spring(dampingRatio = if (expand) 0.80f else 0.84f, stiffness = 320f),
                initialVelocity = initVel,
            )
        }
    }
    LaunchedEffect(playback.currentTrack == null) {
        if (playback.currentTrack == null) {
            playerExpanded = false
            playerSheetProgress.snapTo(0f)
        }
    }
    val sheetP = playerSheetProgress.value.coerceIn(0f, 1f)

    val topGlow by animateColorAsState(
        targetValue = when {
            isGlass -> activeAccent.copy(alpha = 0.44f)
            playback.currentTrack != null -> playback.accentTint.copy(alpha = 0.28f)
            else -> Color.Transparent
        },
        animationSpec = tween(if (lowSpec) 140 else 420),
        label = "homeGlow",
    )
    val glassMid by animateColorAsState(
        targetValue = lerp(Color(0xFF0A111A), activeAccent, 0.20f),
        animationSpec = tween(if (lowSpec) 140 else 420),
        label = "glassMid",
    )

    // Khi người dùng đã chọn thể loại gu nhạc: ưu tiên đúng các thể loại đã chọn; nếu bấm dislike làm cạn sạch thì tự dự phòng feed trẻ (không bao giờ mất trắng mục đề xuất)
    val visibleSections = remember(genreSections, homeSections, library.profile.selectedGenres, library.dislikedIds) {
        val primary = (if (library.profile.selectedGenres.isNotEmpty()) genreSections else homeSections).mapNotNull { sec ->
            val kept = sec.tracks.filterNot { it.id in library.dislikedIds }
            if (kept.isEmpty()) null else sec.copy(tracks = kept)
        }
        if (primary.isNotEmpty() || library.profile.selectedGenres.isEmpty()) {
            primary
        } else {
            homeSections.mapNotNull { sec ->
                val kept = sec.tracks.filterNot { it.id in library.dislikedIds }
                if (kept.isEmpty()) null else sec.copy(tracks = kept)
            }
        }
    }
    LaunchedEffect(library.dislikedIds.size) {
        if (library.dislikedIds.isEmpty() || genreLoading || library.profile.selectedGenres.isEmpty()) return@LaunchedEffect
        val needsRefill = genreSections.isEmpty() || genreSections.any { sec ->
            sec.tracks.count { it.id !in library.dislikedIds } <= 3
        }
        if (needsRefill) {
            loadGenreMix(library.profile.selectedGenres, library.profile.searchScope, rotateQueries = true)
        }
    }
    val visibleLocal = remember(localTracks, library.dislikedIds) {
        localTracks.filterNot { it.id in library.dislikedIds }
    }
    val visibleSearch = remember(searchResults, library.dislikedIds) {
        searchResults.filterNot { it.id in library.dislikedIds }
    }

    val appCtx = LocalContext.current.applicationContext
    val quickTargetPlaylist = remember(library.playlists, quickPlaylistId) {
        library.playlists.firstOrNull { it.id == quickPlaylistId }
    }
    val quickTargetIds = remember(quickTargetPlaylist) {
        quickTargetPlaylist?.tracks?.mapTo(HashSet()) { it.id }.orEmpty()
    }
    val quickPlaylistController = remember(quickTargetPlaylist, quickTargetIds) {
        QuickPlaylistController(
            targetPlaylist = quickTargetPlaylist,
            targetTrackIds = quickTargetIds,
            onQuickToggleTrack = { tr ->
                val pl = quickTargetPlaylist ?: return@QuickPlaylistController
                val existed = pl.tracks.any { it.id == tr.id }
                val added = libraryStore.toggleTrackInPlaylist(pl.id, tr)
                val msg = when {
                    added -> "Đã thêm \"${tr.title}\" vào ${pl.name}"
                    existed -> "Đã bỏ \"${tr.title}\" khỏi ${pl.name}"
                    else -> "${pl.name} đã đạt tối đa ${LibraryStore.MAX_PLAYLIST_TRACKS} bài"
                }
                Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show()
            },
            onOpenPicker = { pending ->
                quickPendingTrack = pending
                showQuickPlaylistPicker = true
            },
            onClearTarget = { quickPlaylistId = null },
        )
    }

    val trackQuickActions = remember(offlineState.downloadedIds, offlineState.downloadingProgress) {
        TrackQuickActions(
            downloadedIds = offlineState.downloadedIds,
            activeDownloads = offlineState.downloadingProgress,
            onPlayNext = { tr ->
                playerController.playNext(tr)
                Toast.makeText(appCtx, "Sẽ phát tiếp theo: \"${tr.title}\"", Toast.LENGTH_SHORT).show()
            },
            onAddToQueue = { tr ->
                playerController.addToQueue(tr)
                Toast.makeText(appCtx, "Đã thêm \"${tr.title}\" vào hàng đợi", Toast.LENGTH_SHORT).show()
            },
            onDownloadOffline = { tr ->
                offlineDownloadManager.downloadTrack(tr)
                Toast.makeText(appCtx, "Đang tải \"${tr.title}\" để nghe Offline...", Toast.LENGTH_SHORT).show()
            },
            onDeleteOffline = { tr ->
                offlineDownloadManager.deleteDownload(tr.id)
                Toast.makeText(appCtx, "Đã xóa bản Offline của \"${tr.title}\"", Toast.LENGTH_SHORT).show()
            },
        )
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentBottomInset = (if (playback.currentTrack != null) 144.dp else 82.dp) + navBarBottom + (if (quickTargetPlaylist != null) 56.dp else 0.dp)

    CompositionLocalProvider(
        LocalUiStyle provides uiStyle,
        LocalLowSpecMode provides lowSpec,
        LocalStrings provides strings,
        LocalAppLanguage provides library.profile.language,
        LocalQuickPlaylist provides quickPlaylistController,
        LocalTrackQuickActions provides trackQuickActions,
        LocalTrackListenSec provides library::listenSecOf,
    ) {
        if (adminPanelOpen && AdminAccess.isAdminEmail(cloud.session?.email)) {
            val adminEmail = cloud.session?.email
            AdminPanelDialog(
                library = library,
                onUnlockAll = {
                    if (libraryStore.adminUnlockAll(adminEmail)) {
                        supabaseSync.syncNow()
                        Toast.makeText(appCtx, "Admin: Đã mở khóa TẤT CẢ (52 khung · 32 thẻ · 87 DH + 999K Gem)!", Toast.LENGTH_LONG).show()
                    }
                },
                onUnlockCategory = { cat ->
                    if (libraryStore.adminUnlockCategory(adminEmail, cat)) {
                        supabaseSync.syncNow()
                        Toast.makeText(appCtx, "Admin: Đã mở khóa mục $cat & đồng bộ Cloud!", Toast.LENGTH_SHORT).show()
                    }
                },
                onAddGems = { amount ->
                    if (libraryStore.adminAddGems(adminEmail, amount)) {
                        supabaseSync.syncNow()
                        Toast.makeText(appCtx, "Admin: +$amount Gem!", Toast.LENGTH_SHORT).show()
                    }
                },
                onQuickEquip = { fr, ce, ne, tid ->
                    if (libraryStore.adminQuickEquip(adminEmail, fr, ce, ne, tid)) {
                        supabaseSync.syncNow()
                        adminPanelOpen = false
                        Toast.makeText(appCtx, "Admin: Đã trang bị ngay bộ VIP!", Toast.LENGTH_SHORT).show()
                    }
                },
                onSyncNow = {
                    supabaseSync.syncNow()
                    Toast.makeText(appCtx, "Đang đồng bộ lên Cloud...", Toast.LENGTH_SHORT).show()
                },
                onDismiss = { adminPanelOpen = false },
            )
        }

        // Hộp thoại đăng nhập YouTube Music để ghi Lịch sử & Thời gian nghe vào tài khoản YouTube
        if (showYouTubeLogin) {
            YouTubeLoginDialog(
                onDismiss = { showYouTubeLogin = false },
                onSessionCaptured = { capture ->
                    showYouTubeLogin = false
                    val ok = youTubeWatchSync.saveSession(capture)
                    Toast.makeText(
                        appCtx,
                        if (ok) "Đã kết nối YouTube Music — lịch sử & thời gian nghe sẽ tự đồng bộ lên YT!"
                        else "Chưa lấy được phiên đăng nhập YouTube, thử lại nhé",
                        Toast.LENGTH_LONG,
                    ).show()
                },
            )
        }

        // Hộp thoại đăng nhập Spotify để kết nối tài khoản & nhập Playlist/Album Spotify (tới 200 bài)
        if (showSpotifyLogin) {
            SpotifyLoginDialog(
                onDismiss = { showSpotifyLogin = false },
                onCookieCaptured = { cookie ->
                    showSpotifyLogin = false
                    val ok = youTubeWatchSync.saveSpotifyCookie(cookie)
                    Toast.makeText(
                        appCtx,
                        if (ok) "Đã kết nối tài khoản Spotify!"
                        else "Chưa lấy được phiên đăng nhập Spotify, thử lại nhé",
                        Toast.LENGTH_SHORT,
                    ).show()
                },
            )
        }

        // Hộp thoại Liên kết nền tảng nhạc thật (nhập tối đa 200 bài + lọc bỏ bài không thích trước khi lưu)
        linkingPlatform?.let { plat ->
            LinkPlatformDialog(
                platform = plat,
                existingList = library.linkedCollections.filter { it.platform == plat.name },
                spotifyCookie = youTubeWatchSync.getSpotifyCookie(),
                onLinked = { col -> libraryStore.saveLinkedCollection(col) },
                onRemove = { url -> libraryStore.removeLinkedCollection(url) },
                onDismiss = { linkingPlatform = null },
            )
        }
        // Hộp thoại Đánh giá bài hát (chấm sao 1..5 bước 0.5 rồi mới mở bình luận)
        reviewTrack?.let { target ->
            TrackReviewDialog(
                track = target,
                session = cloud.session,
                userName = library.profile.name,
                onDismiss = { reviewTrack = null },
            )
        }

        // Hộp thoại Chia sẻ bài hát / danh sách phát / tuyển tập cho bạn bè
        shareTarget?.let { sh ->
            ShareToFriendDialog(
                session = cloud.session,
                userName = library.profile.name,
                itemKind = sh.kind,
                title = sh.title,
                subtitle = sh.subtitle,
                tracks = sh.tracks,
                onDismiss = { shareTarget = null },
            )
        }

        // Hộp thoại thêm bài vào danh sách phát
        addToPlaylistTrack?.let { tr ->
            AddToPlaylistDialog(
                track = tr,
                playlists = library.playlists,
                onAdd = { plId, t ->
                    val target = library.playlists.firstOrNull { it.id == plId }
                    val ok = libraryStore.addTrackToPlaylist(plId, t)
                    if (!ok && target != null && target.tracks.size >= LibraryStore.MAX_PLAYLIST_TRACKS) {
                        Toast.makeText(appCtx, "${target.name} đã đạt tối đa ${LibraryStore.MAX_PLAYLIST_TRACKS} bài", Toast.LENGTH_SHORT).show()
                    }
                },
                onCreate = { name, t -> libraryStore.createPlaylist(name, t) },
                onDismiss = { addToPlaylistTrack = null },
            )
        }

        // Hộp thoại chọn hoặc tạo mới playlist cho chế độ Thêm nhanh 1 chạm
        if (showQuickPlaylistPicker) {
            QuickPlaylistPickerDialog(
                playlists = library.playlists,
                activePlaylistId = quickTargetPlaylist?.id,
                pendingTrack = quickPendingTrack,
                onSelect = { pl ->
                    quickPlaylistId = pl.id
                    quickPendingTrack?.let { tr ->
                        val ok = libraryStore.addTrackToPlaylist(pl.id, tr)
                        val msg = if (ok) "Đã thêm \"${tr.title}\" vào ${pl.name}"
                        else if (pl.tracks.size >= LibraryStore.MAX_PLAYLIST_TRACKS) "${pl.name} đã đạt tối đa ${LibraryStore.MAX_PLAYLIST_TRACKS} bài"
                        else "\"${tr.title}\" đã có trong ${pl.name}"
                        Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show()
                    }
                    quickPendingTrack = null
                },
                onCreateAndSelect = { name ->
                    val pending = quickPendingTrack
                    val created = libraryStore.createPlaylist(name, pending)
                    if (created != null) {
                        quickPlaylistId = created.id
                        val msg = if (pending != null) {
                            "Đã tạo \"${created.name}\" & thêm \"${pending.title}\""
                        } else {
                            "Đã tạo \"${created.name}\" — chạm vào bài để thêm nhanh!"
                        }
                        Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show()
                    }
                    quickPendingTrack = null
                },
                onDismiss = {
                    quickPendingTrack = null
                    showQuickPlaylistPicker = false
                },
            )
        }

        val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        val effectiveBottomInset = if (isLandscape) {
            if (playback.currentTrack != null) 92.dp else 20.dp
        } else {
            contentBottomInset
        }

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
            // Nền Fluid Mesh chuyển động riêng cho Motion Pro; Liquid 26 giữ đơn sắc obsidian thuần khiết
            // Lớp ánh sáng nền trượt parallax nhẹ theo vị trí trang để 4 tab hoà thành 1 không gian liền mạch
            if (uiStyle.isMotionPro() && !lowSpec) {
                MotionProFluidMeshBackground(
                    accentTint = activeAccent,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (isGlass && !uiStyle.isLiquid26() && !lowSpec) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val p = (tabPagerState.currentPage + tabPagerState.currentPageOffsetFraction).coerceIn(0f, 3f)
                            translationX = -(p - 1.5f) * 28.dp.toPx()
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(300.dp)
                            .align(Alignment.TopStart)
                            .background(
                                Brush.radialGradient(listOf(activeAccent.copy(alpha = 0.42f), Color.Transparent))
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(320.dp)
                            .align(Alignment.BottomEnd)
                            .background(
                                Brush.radialGradient(listOf(OledColors.Accent.copy(alpha = 0.24f), Color.Transparent))
                            )
                    )
                }
            } else if (!lowSpec && !uiStyle.isLiquid26()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .graphicsLayer {
                            val p = (tabPagerState.currentPage + tabPagerState.currentPageOffsetFraction).coerceIn(0f, NavTab.entries.lastIndex.toFloat())
                            translationX = -(p - NavTab.entries.lastIndex * 0.5f) * 18.dp.toPx()
                        }
                        .background(Brush.verticalGradient(listOf(topGlow, Color.Transparent)))
                )
            }

            Row(modifier = Modifier.fillMaxSize()) {
                if (isLandscape) {
                    LandscapeNavRail(
                        current = currentTab,
                        accentTint = activeAccent,
                        onSelect = selectTab,
                    )
                }

                val dockBackdropState = rememberLiquidGlassBackdropState()
                // Hoist tính toán O(N) của Trang chủ ra ngoài HorizontalPager để bấm ô tròn Trang chủ không phải tính lại từ đầu
                val homeTopTracks = remember(library.listenEvents) {
                    LibraryStore.buildRecap(library.listenEvents, RecapPeriod.ALL).topTracks.take(5)
                }
                val homeFullHistory = remember(library.recent, library.listenEvents, library.dislikedIds) {
                    LibraryStore.buildFullHistory(library)
                }
                val homeAutoTopMix = remember(library.listenEvents, library.recent, library.liked, library.dislikedIds) {
                    LibraryStore.buildAutoTopMix(library)
                }
                // Hoist danh sách Rank & giữ ấm cả 5 trang sau khung hình đầu (0 lag khi đi từ Trang chủ / Hồ sơ vào giữa!)
                val rankEntries = remember(library.recent, library.liked, visibleLocal, library.listenSecondsByTrack) {
                    (library.recent + library.liked + visibleLocal)
                        .distinctBy { it.id }
                        .mapNotNull { t ->
                            val sec = library.listenSecOf(t.id)
                            val tier = com.tecymisut.player.model.TrackMasteryTier.fromListenSeconds(sec) ?: return@mapNotNull null
                            TrackShowcaseEntry(track = t, listenSec = sec, tier = tier)
                        }
                        .sortedByDescending { it.listenSec }
                }
                var pagerKeepAlive by remember(lowSpec) { mutableIntStateOf(1) }
                LaunchedEffect(lowSpec) {
                    if (!lowSpec) {
                        kotlinx.coroutines.delay(450L)
                        pagerKeepAlive = NavTab.entries.lastIndex
                    }
                }
                val dockHasMini = playback.currentTrack != null
                val dockScrimHeight = when {
                    isLandscape && dockHasMini -> 118.dp
                    isLandscape -> 0.dp
                    dockHasMini -> 196.dp
                    else -> 124.dp
                }
                CompositionLocalProvider(LocalLiquidGlassBackdrop provides dockBackdropState) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clipToBounds()
                        .onGloballyPositioned { coords ->
                            rootHeightPx = coords.size.height.toFloat().coerceAtLeast(1f)
                        },
                ) {
                    // Vùng nội dung cuộn được ghi vào GPU GraphicsLayer 1 lần để cung cấp backdrop blur 120fps + Bottom Scrim cho thanh nổi
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                if (!lowSpec && sheetP > 0.002f) {
                                    if (uiStyle.isTranslucentGlass()) {
                                        val bgScale = 1f - 0.03f * sheetP
                                        scaleX = bgScale
                                        scaleY = bgScale
                                        alpha = 1f - 0.12f * sheetP
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                            val r = (sheetP * 20.dp.toPx()).coerceAtLeast(0.5f)
                                            renderEffect = AndroidRenderEffect
                                                .createBlurEffect(r, r, AndroidShader.TileMode.CLAMP)
                                                .asComposeRenderEffect()
                                        }
                                    } else {
                                        val bgScale = 1f - 0.06f * sheetP
                                        scaleX = bgScale
                                        scaleY = bgScale
                                        alpha = 1f - 0.50f * sheetP
                                        renderEffect = null
                                    }
                                } else {
                                    renderEffect = null
                                }
                            }
                            .liquidGlassBackdropHost(
                                state = dockBackdropState,
                                blurEnabled = uiStyle.isAnyGlass() && !lowSpec && (library.profile.navBarStyle != NavBarStyle.CLASSIC || dockHasMini),
                                scrimEnabled = dockScrimHeight > 0.dp && (library.profile.navBarStyle != NavBarStyle.CLASSIC || dockHasMini),
                                scrimHeightDp = dockScrimHeight,
                            ),
                    ) {
                    // Trượt liền kề mượt: khi bấm nhảy xa (>= 2 trang), ghép thẳng trang cũ (GPU layer) cạnh trang đích & bỏ qua trang giữa!
                    HorizontalPager(
                        state = tabPagerState,
                        pageSpacing = if (lowSpec) 0.dp else 12.dp,
                        beyondViewportPageCount = pagerKeepAlive,
                        userScrollEnabled = !lowSpec && !jumpSlideActive,
                        key = { NavTab.entries[it].name },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                if (jumpSlideActive) {
                                    val p = jumpSlideProgress.value.coerceIn(0f, 1f)
                                    val offsets = LiquidDropPhysics.computeAdjacentJumpOffsets(p, jumpForward, size.width, 12.dp.toPx())
                                    val vis = LiquidDropPhysics.computePagerPageVisuals(1f - p, lowSpec = false)
                                    translationX = offsets.incomingTx
                                    scaleX = vis.scale
                                    scaleY = vis.scale
                                    alpha = vis.alpha
                                }
                            }
                            .drawWithContent {
                                if (captureJumpSnapshot) {
                                    pagerCaptureLayer.record { this@drawWithContent.drawContent() }
                                    drawLayer(pagerCaptureLayer)
                                    pendingJumpCaptureRef[0]?.complete(Unit)
                                } else {
                                    drawContent()
                                }
                            },
                    ) { pageIndex ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    if (!lowSpec) {
                                        val offset = (tabPagerState.currentPage - pageIndex) + tabPagerState.currentPageOffsetFraction
                                        val vis = LiquidDropPhysics.computePagerPageVisuals(offset, lowSpec = false)
                                        scaleX = vis.scale
                                        scaleY = vis.scale
                                        alpha = vis.alpha
                                        translationX = size.width * vis.parallaxFraction
                                    }
                                },
                        ) {
                        when (NavTab.entries[pageIndex]) {
                    NavTab.HOME -> {
                        HomeScreen(
                            profileName = library.profile.name,
                            avatarPath = library.profile.avatarPath,
                            linkedCollections = library.linkedCollections,
                            autoTopMix = homeAutoTopMix,
                            playback = playback,
                            sections = visibleSections,
                            selectedGenres = library.profile.selectedGenres,
                            communityTrending = communityTrending,
                            loading = if (library.profile.selectedGenres.isNotEmpty()) genreLoading else homeLoading,
                            error = homeError,
                            likedTracks = library.liked,
                            recent = homeFullHistory,
                            topTracks = homeTopTracks,
                            localTracks = visibleLocal,
                            activeTrackId = playback.currentTrack?.id,
                            likedIds = library.likedIds,
                            playCountOf = library::playCountOf,
                            bottomInset = effectiveBottomInset,
                            onOpenProfile = { selectTab(NavTab.PROFILE) },
                            onOpenHistory = {
                                libraryFilter = LibraryFilter.HISTORY
                                selectTab(NavTab.LIBRARY)
                            },
                            onOpenAutoTopMix = {
                                libraryFilter = LibraryFilter.COLLECTIONS
                                selectTab(NavTab.LIBRARY)
                            },
                            onEditGenres = { editingGenres = true },
                            onOpenPlayer = { openPlayerSmooth() },
                            onOpenCommunity = { communityOpen = true },
                            snowballs = library.profile.economy.snowballs,
                            onOpenXmasEvent = { xmasEventOpen = true },
                            onTogglePlay = { playerController.togglePlayPause() },
                            onRefresh = {
                                loadHome()
                                loadGenreMix(library.profile.selectedGenres, rotateQueries = true)
                            },
                            onPlay = { t, list, origin ->
                                val resolved = localTracks.firstOrNull { it.id == t.id } ?: t
                                playerController.playTrack(resolved, list, origin)
                            },
                            onToggleLike = ::toggleLikeSynced,
                            onDislike = { playerController.dislikeTrack(it) },
                        )
                    }

                    NavTab.SEARCH -> SearchScreen(
                        query = searchQuery,
                        searchScope = searchScope,
                        showSuggestions = showSuggestions,
                        suggestions = searchSuggestions,
                        onQueryChange = { newText ->
                            searchQuery = newText
                            showSuggestions = newText.isNotBlank()
                            if (newText.isBlank()) {
                                searchJob?.cancel()
                                searchResults = emptyList()
                                searchSuggestions = emptyList()
                                searchError = null
                                searchLoading = false
                            }
                        },
                        onChangeScope = { nextScope ->
                            searchScope = nextScope
                            libraryStore.updateSearchScope(nextScope)
                            if (searchQuery.isNotBlank()) runSearch(searchQuery, nextScope)
                        },
                        onSubmit = { runSearch(searchQuery) },
                        onPickHistory = { runSearch(it) },
                        onRemoveHistory = { libraryStore.removeSearchHistory(it) },
                        history = library.searchHistory,
                        onlineResults = visibleSearch,
                        hiddenDislikedCount = (searchResults.size - visibleSearch.size).coerceAtLeast(0),
                        localTracks = visibleLocal,
                        loading = searchLoading,
                        error = searchError,
                        activeTrackId = playback.currentTrack?.id,
                        likedIds = library.likedIds,
                        playCountOf = library::playCountOf,
                        bottomInset = effectiveBottomInset,
                        onPlay = { t, list -> playerController.playTrack(t, list, QueueOrigin.AUTO_RADIO) },
                        onToggleLike = ::toggleLikeSynced,
                        onDislike = { playerController.dislikeTrack(it) },
                        onOpenDislikedSettings = { settingsOpen = true },
                    )

                    NavTab.RANK -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(top = 6.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = tr("Rank đĩa nhạc", "Vinyl Rank"),
                                    color = OledColors.TextPrimary,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "${rankEntries.size} ${tr("đĩa", "discs")}",
                                    color = OledColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            VinylShowcaseGallery(
                                entries = rankEntries,
                                activeTrackId = playback.currentTrack?.id,
                                bottomInset = effectiveBottomInset,
                                onPlay = { t, list -> playerController.playTrack(t, list, QueueOrigin.PLAYLIST, "Phòng trưng bày đĩa nhạc") },
                            )
                        }
                    }

                    NavTab.LIBRARY -> LibraryScreen(
                        library = library,
                        offlineState = offlineState,
                        filter = libraryFilter,
                        onChangeFilter = { libraryFilter = it },
                        localTracks = visibleLocal,
                        hasLocalPermission = hasLocalPermission,
                        activeTrackId = playback.currentTrack?.id,
                        bottomInset = effectiveBottomInset,
                        onRequestPermission = onRequestLocalPermission,
                        onRefreshLocal = onRefreshLocal,
                        onToggleClockStyle = {
                            val next = if (library.profile.clockStyle == ClockStyle.ANALOG) ClockStyle.DIGITAL else ClockStyle.ANALOG
                            libraryStore.updateClockStyle(next)
                        },
                        onCreatePlaylist = { name -> libraryStore.createPlaylist(name) },
                        onDeletePlaylist = { id -> libraryStore.deletePlaylist(id) },
                        onRemoveTrackFromPlaylist = { plId, tr ->
                            libraryStore.removeTrackFromPlaylist(plId, tr.id)
                            playerController.removeTrackFromActiveQueue(tr.id)
                        },
                        onMoveTrackInPlaylist = { plId, from, to ->
                            libraryStore.moveTrackInPlaylist(plId, from, to)
                        },
                        onRemoveTrackFromCollection = { srcUrl, tr ->
                            libraryStore.removeTrackFromCollection(srcUrl, tr.id)
                            playerController.removeTrackFromActiveQueue(tr.id)
                        },
                        onDeleteCollection = { srcUrl ->
                            libraryStore.removeLinkedCollection(srcUrl)
                        },
                        onDownloadTracks = { tracks ->
                            val targets = tracks.filter { it.source == TrackSource.YOUTUBE && it.id !in offlineState.downloadedIds }
                            if (targets.isEmpty()) {
                                Toast.makeText(appCtx, "Tất cả bài hát đã có sẵn Offline!", Toast.LENGTH_SHORT).show()
                            } else {
                                offlineDownloadManager.downloadTracks(targets)
                                Toast.makeText(appCtx, "Đang tải ${targets.size} bài về nghe Offline...", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onDeleteOfflineTrack = { id ->
                            offlineDownloadManager.deleteDownload(id)
                        },
                        onSharePlaylist = { kind, title, sub, tracks ->
                            shareTarget = SharePayload(kind, title, sub, tracks)
                        },
                        onPlay = { t, list, origin, label -> playerController.playTrack(t, list, origin, label) },
                        onToggleLike = ::toggleLikeSynced,
                        onDislike = { playerController.dislikeTrack(it) },
                    )

                    NavTab.PROFILE -> ProfileScreen(
                        library = library,
                        cloud = cloud,
                        ytSyncState = ytSyncState,
                        currentTrack = playback.currentTrack,
                        isPlaying = playback.isPlaying,
                        onOpenNowPlaying = { openPlayerSmooth() },
                        onConnectYouTube = { showYouTubeLogin = true },
                        onOpenCustomize = { tabIdx ->
                            customizeInitialTab = tabIdx
                            customizeOpen = true
                        },
                        onOpenQuests = { questsOpen = true },
                        onOpenStore = { storeOpen = true },
                        onPlayTrack = { t, list ->
                            val resolvedList = list.map { item -> localTracks.firstOrNull { it.id == item.id } ?: item }
                            val resolved = resolvedList.firstOrNull { it.id == t.id } ?: (localTracks.firstOrNull { it.id == t.id } ?: t)
                            playerController.playTrack(resolved, resolvedList, QueueOrigin.PLAYLIST, "Top 3 Hồ sơ")
                        },
                        onEditGenres = { editingGenres = true },
                        onOpenRecap = { recapOpen = true },
                        onOpenLeaderboard = { leaderboardOpen = true },
                        onOpenSettings = { settingsOpen = true },
                        onOpenCommunity = { communityOpen = true },
                        onOpenFriends = { friendsOpen = true },
                        onOpenAudioLab = { audioLabOpen = true },
                        onOpenShowcase = {
                            selectTab(NavTab.RANK)
                        },
                        onOpenXmasEvent = { xmasEventOpen = true },
                        onOpenNameGacha = { nameGachaOpen = true },
                        onOpenBannerPicker = { bannerPickerOpen = true },
                        onEquipFrame = { frame -> libraryStore.updateAvatarFrame(frame) },
                        onEquipTitle = { tid -> libraryStore.updateSelectedTitle(tid) },
                        onSignInGoogle = onSignInGoogle,
                        onSyncNow = { supabaseSync.syncNow() },
                        onSignOut = { supabaseSync.signOut(globalAllDevices = false) },
                        onOpenAdmin = { if (AdminAccess.isAdminEmail(cloud.session?.email)) adminPanelOpen = true },
                        bottomInset = effectiveBottomInset,
                    )
                }
                        }
            }
                    // Trang cũ đóng băng trên GPU RenderNode trượt sát cạnh trang đích khi bấm nhảy xa (>= 2 trang)
                    if (jumpSlideActive) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val p = jumpSlideProgress.value.coerceIn(0f, 1f)
                                    val offsets = LiquidDropPhysics.computeAdjacentJumpOffsets(p, jumpForward, size.width, 12.dp.toPx())
                                    val vis = LiquidDropPhysics.computePagerPageVisuals(p, lowSpec = false)
                                    translationX = offsets.outgoingTx
                                    scaleX = vis.scale
                                    scaleY = vis.scale
                                    alpha = vis.alpha
                                }
                                .drawWithContent {
                                    drawLayer(pagerCaptureLayer)
                                },
                        )
                    }
                    }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .let { m -> if (isLandscape) m.widthIn(max = 560.dp).fillMaxWidth() else m.fillMaxWidth() },
            ) {
                quickTargetPlaylist?.let { targetPl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xE6101B26))
                            .border(1.dp, OledColors.Accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PlaylistAddCheck, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Thêm nhanh → ${targetPl.name} (${targetPl.tracks.size})",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Chạm vào bài bất kỳ để tự thêm vào playlist",
                                color = Color.White.copy(alpha = 0.68f),
                                fontSize = 10.sp,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = "Đổi",
                            color = OledColors.Accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    quickPendingTrack = null
                                    showQuickPlaylistPicker = true
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                        Text(
                            text = "Xong",
                            color = Color.Black,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(OledColors.Accent)
                                .clickable { quickPlaylistId = null }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                JamActiveBanner(
                    jam = jamState,
                    onOpenDialog = { jamDialogOpen = true },
                    onLeave = { jamSessionManager.leaveRoom() },
                )
                ScreenOffBatteryGuardBanner(isPlaying = playback.isPlaying)
                MiniPlayerBar(
                    playback = playback,
                    progress = progress,
                    expandProgress = sheetP,
                    onOpenFull = openPlayerSmooth,
                    onDragExpandDelta = dragPlayerSheetDelta,
                    onDragExpandRelease = releasePlayerSheetDrag,
                    onMiniTopChanged = { topPx -> miniBarTopPx = topPx },
                    onTogglePlay = { playerController.togglePlayPause() },
                    onNext = { playerController.next() },
                )
                if (!isLandscape) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                if (!lowSpec && sheetP > 0.002f) {
                                    translationY = sheetP * 92.dp.toPx()
                                    alpha = (1f - sheetP * 1.85f).coerceIn(0f, 1f)
                                }
                            },
                    ) {
                        BottomNavBar(
                            current = currentTab,
                            pagerPositionProvider = {
                                (tabPagerState.currentPage + tabPagerState.currentPageOffsetFraction)
                                    .coerceIn(0f, NavTab.entries.lastIndex.toFloat())
                            },
                            isPagerScrollingProvider = { tabPagerState.isScrollInProgress },
                            accentTint = activeAccent,
                            navBarStyle = library.profile.navBarStyle,
                            profileAvatarPath = library.profile.avatarPath,
                            profileName = library.profile.name,
                            onScrubPage = { continuous -> navScrubSlot = continuous },
                            onSelect = selectTab,
                        )
                    }
                } else {
                    Spacer(Modifier.height(6.dp))
                }
            }
                }
                }
            }

            // Màn Cài đặt (Ngôn ngữ, Máy yếu, Đồng hồ, Thông báo & Dynamic Island, Liên kết nhạc thật, Sao lưu, PIN, Nhạc ẩn)
            AnimatedVisibility(
                visible = settingsOpen,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(spring(dampingRatio = 0.86f, stiffness = 420f)) { it / 3 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(190, easing = FastOutSlowInEasing)) { it / 3 } + fadeOut(tween(140)),
            ) {
                SettingsScreen(
                    library = library,
                    cloud = cloud,
                    updateState = updateState,
                    ytSyncState = ytSyncState,
                    pinEnabled = pinEnabled,
                    biometricEnabled = biometricEnabled,
                    hasNotifPermission = hasNotifPermission,
                    onBack = { settingsOpen = false },
                    onConnectYouTube = { showYouTubeLogin = true },
                    onToggleYouTubeSync = { youTubeWatchSync.setEnabled(it) },
                    onCheckYouTubeHistory = { youTubeWatchSync.refreshYouTubeHistoryAsync() },
                    onDisconnectYouTube = {
                        youTubeWatchSync.disconnect()
                        runCatching { CookieManager.getInstance().removeAllCookies(null) }
                        Toast.makeText(appCtx, "Đã ngắt đồng bộ thời gian nghe YouTube", Toast.LENGTH_SHORT).show()
                    },
                    onConnectSpotify = { showSpotifyLogin = true },
                    onDisconnectSpotify = {
                        youTubeWatchSync.disconnectSpotify()
                        Toast.makeText(appCtx, "Đã ngắt kết nối Spotify", Toast.LENGTH_SHORT).show()
                    },
                    onRequestNotifPermission = onRequestNotifPermission,
                    onChangeLanguage = { libraryStore.updateLanguage(it) },
                    onChangeUiStyle = { libraryStore.updateUiStyle(it) },
                    onChangeNavBarStyle = { libraryStore.updateNavBarStyle(it) },
                    onToggleLowSpec = { libraryStore.updateLowSpecMode(it) },
                    onChangeClockStyle = { libraryStore.updateClockStyle(it) },
                    onChangeNotifArtStyle = { style ->
                        libraryStore.updateNotifArtStyle(style)
                        playerController.refreshNotificationArtwork()
                    },
                    onToggleDynamicIsland = { enabled ->
                        libraryStore.updateDynamicIslandEnabled(enabled)
                        playerController.updateSystemDynamicIsland(enabled)
                    },
                    onChangeLandscapeStyle = { libraryStore.updateLandscapeStyle(it) },
                    onChangeLandscapeLyricsOnLeft = { libraryStore.updateLandscapeLyricsOnLeft(it) },
                    onChangeLyricsStyle = { libraryStore.updateLyricsStyle(it) },
                    onChangeLyricsColor = { libraryStore.updateLyricsColor(it) },
                    onToggleSmoothEndFade = { libraryStore.updateSmoothEndFade(it) },
                    onChangeCrossfadeSec = { libraryStore.updateCrossfadeSec(it) },
                    onToggleNormalizeVolume = { playerController.updateNormalizeVolume(it) },
                    onOpenLinkPlatform = { plat -> linkingPlatform = plat },
                    onOpenAudioLab = { audioLabOpen = true },
                    onOpenStreamSelector = { streamSelectorOpen = true },
                    onChangeSearchScope = { nextScope ->
                        libraryStore.updateSearchScope(nextScope)
                        searchScope = nextScope
                        if (searchQuery.isNotBlank()) runSearch(searchQuery, nextScope)
                    },
                    onRestoreDisliked = { libraryStore.toggleDislike(it) },
                    onSyncNow = { supabaseSync.syncNow() },
                    onSignInGoogle = onSignInGoogle,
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
                    onVerifyPin = { pin -> securityManager.verifyPin(accountKey, pin) },
                    onClearPin = { pin ->
                        val res = securityManager.verifyPin(accountKey, pin)
                        if (res is PinVerifyResult.Success) {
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
                )
            }

            // Màn Nhạc cộng đồng & Kho Beat riêng
            AnimatedVisibility(
                visible = communityOpen,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
            ) {
                CommunityHubScreen(
                    session = cloud.session,
                    userName = library.profile.name,
                    activeTrackId = playback.currentTrack?.id,
                    likedIds = library.likedIds,
                    pickedAudioUri = pickedCommunityAudioUri,
                    onPickAudio = onPickCommunityAudio,
                    onClearPickedAudio = onClearPickedCommunityAudio,
                    onPlay = { t, list -> playerController.playTrack(t, list, QueueOrigin.PLAYLIST) },
                    onToggleLike = ::toggleLikeSynced,
                    onCommunityUploaded = { libraryStore.recordCommunityUpload() },
                    onBack = { communityOpen = false },
                )
            }

            // Màn Bạn bè & Chia sẻ nhạc
            AnimatedVisibility(
                visible = friendsOpen,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
            ) {
                FriendsAndShareScreen(
                    library = library,
                    session = cloud.session,
                    userName = library.profile.name,
                    avatarUrl = library.profile.avatarPath,
                    currentTrack = playback.currentTrack,
                    initialChatFriend = pendingChatFriend,
                    onConsumeInitialChat = { pendingChatFriend = null },
                    onLikeProfile = { targetUid -> libraryStore.recordProfileLiked(targetUid) },
                    onMusicChatSent = { libraryStore.recordMusicChatSent() },
                    onPlayTracks = { t, list ->
                        playerController.playTrack(t, list, QueueOrigin.PLAYLIST)
                        friendsOpen = false
                    },
                    onOpenJam = { jamDialogOpen = true },
                    onBack = { friendsOpen = false },
                )
            }

            // Màn Bảng xếp hạng thời lượng nghe nhạc
            AnimatedVisibility(
                visible = leaderboardOpen,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
            ) {
                ListeningLeaderboardScreen(
                    library = library,
                    session = cloud.session,
                    cloudSyncedOnce = cloud.cloudSyncedOnce,
                    onOpenFriends = {
                        leaderboardOpen = false
                        friendsOpen = true
                    },
                    onLikeProfile = { targetUid -> libraryStore.recordProfileLiked(targetUid) },
                    onPlayTracks = { t, list ->
                        playerController.playTrack(t, list, QueueOrigin.PLAYLIST, "Hồ sơ cộng đồng")
                        leaderboardOpen = false
                    },
                    onOpenChatWith = { friend ->
                        leaderboardOpen = false
                        pendingChatFriend = friend
                        friendsOpen = true
                    },
                    onBack = { leaderboardOpen = false },
                )
            }

            // Màn Tùy chỉnh giao diện hợp nhất (Khung AVT · Hiệu ứng tên · Danh hiệu · Màu thẻ · Ảnh & Tên)
            AnimatedVisibility(
                visible = customizeOpen,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
            ) {
                ProfileCustomizeScreen(
                    library = library,
                    initialTab = customizeInitialTab,
                    onPickAvatar = onPickAvatar,
                    onRename = { libraryStore.updateProfileName(it) },
                    onChangeCardColor = { libraryStore.updateProfileCardColor(it) },
                    onChangeFrame = { libraryStore.updateAvatarFrame(it) },
                    onChangeCardEffect = { libraryStore.updateProfileCardEffect(it) },
                    onChangeNameEffect = { libraryStore.updateNameEffect(it) },
                    onChangeNameFont = { libraryStore.updateNameFont(it) },
                    onChangeTitle = { libraryStore.updateSelectedTitle(it) },
                    onClaimTitle = { title -> libraryStore.claimTitle(title) },
                    onOpenStore = { storeOpen = true },
                    onOpenQuests = { questsOpen = true },
                    onBack = { customizeOpen = false },
                )
            }

            // Màn Nhiệm vụ Ngày & Tuần kiếm Gem
            AnimatedVisibility(
                visible = questsOpen,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
            ) {
                QuestsScreen(
                    library = library,
                    onClaimQuest = { key, reward -> libraryStore.claimQuest(key, reward) },
                    onOpenStore = { storeOpen = true },
                    onBack = { questsOpen = false },
                )
            }

            // Màn Cửa hàng Gem (Combo 3-in-1 · Khung AVT · Hiệu ứng thẻ Discord · Hiệu ứng tên VFX · 10 Khung Độc Quyền)
            AnimatedVisibility(
                visible = storeOpen,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
            ) {
                StoreScreen(
                    library = library,
                    onBuyCombo = { combo -> libraryStore.purchaseCombo(combo) },
                    onEquipCombo = { combo -> libraryStore.equipCombo(combo) },
                    onBuyFrame = { frame -> libraryStore.purchaseFrame(frame) },
                    onBuyCardEffect = { ce -> libraryStore.purchaseCardEffect(ce) },
                    onBuyNameEffect = { eff -> libraryStore.purchaseNameEffect(eff) },
                    onBuyNameFont = { font -> libraryStore.purchaseNameFont(font) },
                    onEquipFrame = { frame -> libraryStore.updateAvatarFrame(frame) },
                    onEquipCardEffect = { ce -> libraryStore.updateProfileCardEffect(ce) },
                    onEquipNameEffect = { eff -> libraryStore.updateNameEffect(eff) },
                    onEquipNameFont = { font -> libraryStore.updateNameFont(font) },
                    onOpenQuests = {
                        storeOpen = false
                        questsOpen = true
                    },
                    onBack = { storeOpen = false },
                )
            }

            if (xmasEventOpen || nameGachaOpen) {
                ChristmasEventDialog(
                    library = library,
                    initialTab = if (nameGachaOpen && !xmasEventOpen) 1 else 0,
                    onDismiss = {
                        xmasEventOpen = false
                        nameGachaOpen = false
                    },
                    onClaimQuest = { key, tix -> libraryStore.claimXmasQuest(key, tix) },
                    onSpendTicket = { libraryStore.spendEventTicketForGame() },
                    onFinishGame = { earned, sc -> libraryStore.awardSnowballs(earned, sc) },
                    onRedeemItem = { item -> libraryStore.redeemXmasShopItem(item) },
                    onEquipReward = { kind, tid ->
                        when (kind) {
                            com.tecymisut.player.model.XmasRewardKind.FRAME -> {
                                runCatching { com.tecymisut.player.model.AvatarFrame.valueOf(tid) }.getOrNull()?.let { libraryStore.updateAvatarFrame(it) }
                            }
                            com.tecymisut.player.model.XmasRewardKind.BANNER -> {
                                libraryStore.updateProfileBanner(com.tecymisut.player.model.ProfileBanner.byId(tid))
                            }
                            com.tecymisut.player.model.XmasRewardKind.NAME_EFFECT -> {
                                runCatching { com.tecymisut.player.model.NameEffect.valueOf(tid) }.getOrNull()?.let { libraryStore.updateNameEffect(it) }
                            }
                            com.tecymisut.player.model.XmasRewardKind.NAME_FONT -> {
                                runCatching { com.tecymisut.player.model.NameFont.valueOf(tid) }.getOrNull()?.let { libraryStore.updateNameFont(it) }
                            }
                            com.tecymisut.player.model.XmasRewardKind.TITLE -> {
                                libraryStore.updateSelectedTitle(tid)
                            }
                            com.tecymisut.player.model.XmasRewardKind.GACHA_TICKET -> Unit
                        }
                    },
                    onPullGacha = { cnt, mode, useTix -> libraryStore.pullNameStyleGacha(cnt, mode, useTix) },
                    onEquipFx = { fx -> libraryStore.updateNameEffect(fx) },
                    onEquipFont = { fn -> libraryStore.updateNameFont(fn) },
                )
            }

            if (bannerPickerOpen) {
                AnimatedBannerPickerDialog(
                    library = library,
                    onDismiss = { bannerPickerOpen = false },
                    onSelectBanner = { b -> libraryStore.updateProfileBanner(b) },
                    onBuyBanner = { b -> libraryStore.purchaseProfileBanner(b) },
                    onOpenXmasEvent = { xmasEventOpen = true },
                )
            }

            // Màn Recap theo tháng / năm
            AnimatedVisibility(
                visible = recapOpen,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
            ) {
                RecapScreen(
                    library = library,
                    currentUserId = cloud.session?.userId,
                    onBack = { recapOpen = false },
                    onPlayTrack = { t, list ->
                        val resolvedList = list.map { item -> localTracks.firstOrNull { it.id == item.id } ?: item }
                        val resolved = resolvedList.firstOrNull { it.id == t.id } ?: (localTracks.firstOrNull { it.id == t.id } ?: t)
                        playerController.playTrack(resolved, resolvedList, QueueOrigin.PLAYLIST, "Recap Top")
                        recapOpen = false
                    },
                    onSaveRecapTicket = { ticket -> libraryStore.saveRecapTicket(ticket) },
                    onRemoveRecapTicket = { id -> libraryStore.removeRecapTicket(id) },
                )
            }

            // Màn sửa thể loại từ Hồ sơ
            AnimatedVisibility(
                visible = editingGenres,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInVertically(tween(230, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(170)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutVertically(tween(190, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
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

            // Màn hình Player toàn màn morph liên mạch 1:1 từ Mini-Player (Container Transform + lò xo bám tay)
            if ((playerSheetProgress.value > 0.002f || playerExpanded || playerSheetDragging) && playback.currentTrack != null) {
                FullPlayerSheet(
                    playback = playback,
                    progress = progress,
                    lyricsState = lyricsState,
                    likedIds = library.likedIds,
                    vinylMode = library.profile.vinylMode,
                    lyricsOffsetMs = lyricsState.offsetMs,
                    playbackSpeed = library.profile.audioLab.playbackSpeed,
                    landscapeStyle = library.profile.landscapeStyle,
                    landscapeLyricsOnLeft = library.profile.landscapeLyricsOnLeft,
                    lyricsStyle = library.profile.lyricsStyle,
                    lyricsColorHex = library.profile.lyricsColorHex,
                    playCountOf = library::playCountOf,
                    expandProgress = playerSheetProgress.value,
                    miniStartTopPx = miniBarTopPx,
                    onDragSheetDelta = dragPlayerSheetDelta,
                    onDragSheetRelease = releasePlayerSheetDrag,
                    onDismiss = closePlayerSmooth,
                    onTogglePlay = { playerController.togglePlayPause() },
                    onNext = { playerController.next() },
                    onPrev = { playerController.previous() },
                    onSeek = { playerController.seekTo(it) },
                    onToggleShuffle = { playerController.toggleShuffle() },
                    onCycleRepeat = { playerController.cycleRepeatMode() },
                    onToggleLike = ::toggleLikeSynced,
                    onDislike = { playerController.dislikeTrack(it) },
                    onSelectQueueIndex = { playerController.playAtIndex(it) },
                    onMoveQueueItem = { from, to -> playerController.moveQueueItem(from, to) },
                    onRemoveQueueIndex = { idx -> playerController.removeQueueIndex(idx) },
                    onSetSleepTimer = { playerController.setSleepTimerMinutes(it) },
                    onToggleVinylMode = { libraryStore.toggleVinylMode() },
                    onToggleLyricsStyle = { libraryStore.toggleLyricsStyle() },
                    onChangeLyricsColor = { libraryStore.updateLyricsColor(it) },
                    onChangeLyricsOffset = { playerController.setTrackLyricsOffsetMs(it) },
                    onCycleLyricsVersion = { playerController.cycleLyricsVersion() },
                    onOpenReview = { reviewTrack = it },
                    onOpenShare = { t -> shareTarget = SharePayload("bài hát", t.title, t.artist, listOf(t)) },
                    onAddToPlaylist = { addToPlaylistTrack = it },
                    onOpenArtist = { artist ->
                        closePlayerSmooth()
                        artistPageName = artist
                    },
                    onOpenAudioLab = { audioLabOpen = true },
                    onOpenStreamSelector = { streamSelectorOpen = true },
                    onOpenJam = { jamDialogOpen = true },
                    jamActive = jamState.role != JamRole.NONE,
                )
            }

            if (jamDialogOpen) {
                JamSessionDialog(
                    jam = jamState,
                    onHost = {
                        jamSessionManager.hostRoom(
                            hostId = cloud.session?.userId ?: accountKey,
                            hostName = library.profile.name,
                        )
                    },
                    onJoin = { code -> jamSessionManager.joinRoom(code) },
                    onLeave = { jamSessionManager.leaveRoom() },
                    onDismiss = { jamDialogOpen = false },
                )
            }

            if (streamSelectorOpen) {
                StreamSelectorDialog(
                    currentMode = library.profile.streamMode,
                    probes = streamProbes,
                    isProbing = probingStreams,
                    onSelectMode = { mode ->
                        libraryStore.updateStreamMode(mode)
                        playerController.applyStreamSourceMode(mode)
                        Toast.makeText(appCtx, "Đã chọn luồng: ${mode.label(library.profile.language)}", Toast.LENGTH_SHORT).show()
                    },
                    onRunProbe = { autoApply ->
                        playerController.probeStreamRoutes(autoApplyFastest = autoApply)
                    },
                    onDismiss = { streamSelectorOpen = false },
                )
            }

            // Phòng thí nghiệm âm thanh (Audio Lab: EQ 5 dải tần, Bass Boost, 3D & tốc độ)
            AnimatedVisibility(
                visible = audioLabOpen,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
            ) {
                AudioLabScreen(
                    settings = library.profile.audioLab,
                    onUpdate = { next ->
                        libraryStore.updateAudioLab(next)
                        playerController.applyAudioLab(next)
                    },
                    onBack = { audioLabOpen = false },
                )
            }

            // Trang Nghệ sĩ (mở khi bấm vào tên tác giả lúc đang nghe nhạc)
            AnimatedVisibility(
                visible = artistPageName != null,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
            ) {
                artistPageName?.let { artist ->
                    ArtistDetailScreen(
                        artistName = artist,
                        activeTrackId = playback.currentTrack?.id,
                        likedIds = library.likedIds,
                        playCountOf = library::playCountOf,
                        onBack = { artistPageName = null },
                        onPlay = { t, list, origin -> playerController.playTrack(t, list, origin) },
                        onToggleLike = ::toggleLikeSynced,
                        onDislike = { playerController.dislikeTrack(it) },
                    )
                }
            }
        }
    }
}

/**
 * Thanh công cụ Liquid Glass 3 + 1:
 * - Trái: Ô tròn Trang chủ tách riêng trên cùng hàng (nẩy jelly khi chạm/đáp)
 * - Giữa: Thanh 3 tab (Tìm kiếm · Rank · Thư viện) với giọt nước SDF trong suốt liền khối, chạm đâu nẩy đó,
 *   đập biên nẩy đàn hồi & dấu mũi tên › không viền ở mép phải
 * - Phải: Kéo quá mép phải hoặc chạm › sẽ búng ra ô tròn Hồ sơ tách riêng (kéo trái hoặc chạm Trang chủ sẽ hút gọn lại).
 */
@Composable
private fun BottomNavBar(
    current: NavTab,
    pagerPositionProvider: () -> Float,
    isPagerScrollingProvider: () -> Boolean,
    accentTint: Color,
    navBarStyle: NavBarStyle = NavBarStyle.LIQUID_3_1,
    profileAvatarPath: String? = null,
    profileName: String = "Bạn",
    onScrubPage: (Float) -> Unit,
    onSelect: (NavTab) -> Unit,
) {
    val uiStyle = LocalUiStyle.current
    val isGlass = uiStyle.isAnyGlass()
    val isLiquid26 = uiStyle.isLiquid26()
    val isClassic = uiStyle == UiStyle.CLASSIC
    val lowSpec = LocalLowSpecMode.current
    val str = LocalStrings.current
    val scope = rememberCoroutineScope()
    val pillTabs = remember { listOf(NavTab.SEARCH, NavTab.RANK, NavTab.LIBRARY) }
    fun tabLabel(tab: NavTab): String = when (tab) {
        NavTab.HOME -> str.tabHome
        NavTab.SEARCH -> str.tabSearch
        NavTab.RANK -> "Rank"
        NavTab.LIBRARY -> str.tabLibrary
        NavTab.PROFILE -> str.tabProfile
    }

    // Thanh công cụ cũ 5 mục nguyên bản (không dùng GPU backdrop blur nặng, nhẹ hơn & quen thuộc cho người dùng cũ)
    if (navBarStyle == NavBarStyle.CLASSIC) {
        val tabs = NavTab.entries
        val containerMod = if (isGlass) {
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = if (isLiquid26) 14.dp else 12.dp, vertical = if (isLiquid26) 8.dp else 6.dp)
                .glassSurface(cornerRadius = if (isLiquid26) 999.dp else 28.dp, elevated = true, tint = accentTint)
        } else {
            Modifier
                .fillMaxWidth()
                .background(if (isClassic) Color(0xF209090C) else Color(0xFA09090B))
                .navigationBarsPadding()
        }

        val iconImpulse = remember { Animatable(0f) }
        val wobbleAnim = remember { Animatable(0f) }
        var prevTab by remember { mutableStateOf(current) }
        LaunchedEffect(current, lowSpec) {
            val jump = kotlin.math.abs(current.ordinal - prevTab.ordinal)
            if (jump > 0 && !lowSpec) {
                iconImpulse.snapTo(1f)
                wobbleAnim.snapTo(1f)
                launch { iconImpulse.animateTo(0f, animationSpec = LiquidMotionSpecs.navStretchSpring) }
                launch { wobbleAnim.animateTo(0f, animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)) }
            } else {
                iconImpulse.snapTo(0f)
                wobbleAnim.snapTo(0f)
            }
            prevTab = current
        }

        var dragSlot by remember { mutableStateOf<Float?>(null) }
        val currentOnSelect by androidx.compose.runtime.rememberUpdatedState(onSelect)
        val currentOnScrub by androidx.compose.runtime.rememberUpdatedState(onScrubPage)
        val currentTabState by androidx.compose.runtime.rememberUpdatedState(current)

        Column(modifier = containerMod) {
            if (!isGlass && !isClassic) {
                Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(OledColors.Divider))
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 5.dp)
                    .let { m ->
                        if (lowSpec) m
                        else m.pointerInput(tabs) {
                            var lastContinuous = currentTabState.ordinal.toFloat()
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val continuous = ((offset.x / w) * tabs.size - 0.5f).coerceIn(0f, tabs.lastIndex.toFloat())
                                    lastContinuous = continuous
                                    dragSlot = continuous
                                    currentOnScrub(continuous)
                                },
                                onDragEnd = {
                                    val targetIdx = lastContinuous.roundToInt().coerceIn(0, tabs.lastIndex)
                                    dragSlot = null
                                    currentOnSelect(tabs[targetIdx])
                                },
                                onDragCancel = {
                                    val targetIdx = lastContinuous.roundToInt().coerceIn(0, tabs.lastIndex)
                                    dragSlot = null
                                    currentOnSelect(tabs[targetIdx])
                                },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val continuous = ((change.position.x / w) * tabs.size - 0.5f).coerceIn(0f, tabs.lastIndex.toFloat())
                                    lastContinuous = continuous
                                    dragSlot = continuous
                                    currentOnScrub(continuous)
                                },
                            )
                        }
                    },
            ) {
                val density = LocalDensity.current
                val slotWidth = maxWidth / tabs.size
                val slotWidthPx = with(density) { slotWidth.toPx().coerceAtLeast(1f) }
                val pillHeightPx = with(density) { 48.dp.toPx() }
                val padPx = with(density) { 5.dp.toPx() }
                val isPagerScrolling = isPagerScrollingProvider()
                val pagerPosition = if (isPagerScrolling) pagerPositionProvider() else current.ordinal.toFloat()
                val isDirectScrub = dragSlot != null || isPagerScrolling
                val targetSlot = dragSlot ?: if (isPagerScrolling) pagerPosition else current.ordinal.toFloat()

                val animatedMainSlot by animateFloatAsState(
                    targetValue = targetSlot,
                    animationSpec = if (lowSpec) LiquidMotionSpecs.lowSpecFastTween else LiquidMotionSpecs.waterDropSpring,
                    label = "classicNavDropMain",
                )
                val mainSlot = if (!lowSpec && isDirectScrub) targetSlot else animatedMainSlot
                val trail1Slot by animateFloatAsState(
                    targetValue = mainSlot,
                    animationSpec = if (lowSpec) LiquidMotionSpecs.lowSpecFastTween else LiquidMotionSpecs.waterDropTrailSpring,
                    label = "classicNavDropTrail1",
                )
                val trail2Slot by animateFloatAsState(
                    targetValue = mainSlot,
                    animationSpec = if (lowSpec) LiquidMotionSpecs.lowSpecFastTween else LiquidMotionSpecs.waterDropMicroTrailSpring,
                    label = "classicNavDropTrail2",
                )
                val visualActiveIdx = mainSlot.roundToInt().coerceIn(0, tabs.lastIndex)

                val mainCx = (mainSlot + 0.5f) * slotWidthPx
                val drop1Cx = (trail1Slot + 0.5f) * slotWidthPx
                val drop2Cx = (trail2Slot + 0.5f) * slotWidthPx
                val centerY = pillHeightPx * 0.5f

                val velocityProxy = (mainSlot - trail1Slot) * slotWidthPx * 5.0f
                val deform = LiquidDropPhysics.computeDeform(
                    velocityPxPerSec = velocityProxy,
                    maxVelocityRef = slotWidthPx * 3.4f,
                    horizontal = true,
                    lowSpec = lowSpec,
                )
                val baseHalfW = ((slotWidthPx - padPx * 2f) * 0.5f).coerceAtLeast(10f)
                val baseHalfH = (pillHeightPx * 0.5f).coerceAtLeast(10f)
                val radii = LiquidDropPhysics.computeMetaballRadii(
                    sep1Px = kotlin.math.abs(mainCx - drop1Cx),
                    sep2Px = kotlin.math.abs(mainCx - drop2Cx),
                    minHalfExtentPx = minOf(baseHalfW, baseHalfH),
                    lowSpec = lowSpec,
                )

                val pillRadius = 999.dp
                val pillShape = RoundedCornerShape(pillRadius)
                val wobblePx = if (lowSpec) 0f else wobbleAnim.value * with(density) { 2.8.dp.toPx() }
                val phaseRad = (1f - wobbleAnim.value) * 14f

                val fieldModifier = if (lowSpec) {
                    Modifier
                } else if (isClassic) {
                    Modifier.liquidWaterMetaballField(
                        mainCenterX = mainCx,
                        mainCenterY = centerY,
                        mainHalfW = baseHalfW * deform.scaleX,
                        mainHalfH = baseHalfH * deform.scaleY,
                        cornerRadiusDp = pillRadius,
                        drop1X = drop1Cx,
                        drop1Y = centerY,
                        drop1RadiusPx = radii.drop1RadiusPx,
                        drop2X = drop2Cx,
                        drop2Y = centerY,
                        drop2RadiusPx = radii.drop2RadiusPx,
                        mergeKDp = 15.dp,
                        wobblePx = wobblePx,
                        phaseRad = phaseRad,
                        solid = true,
                        strength = 0.9f,
                        solidTint = OledColors.Accent.copy(alpha = 0.18f),
                    )
                } else {
                    Modifier.liquidWaterMetaballField(
                        mainCenterX = mainCx,
                        mainCenterY = centerY,
                        mainHalfW = baseHalfW * deform.scaleX,
                        mainHalfH = baseHalfH * deform.scaleY,
                        cornerRadiusDp = pillRadius,
                        drop1X = drop1Cx,
                        drop1Y = centerY,
                        drop1RadiusPx = radii.drop1RadiusPx,
                        drop2X = drop2Cx,
                        drop2Y = centerY,
                        drop2RadiusPx = radii.drop2RadiusPx,
                        mergeKDp = 20.dp,
                        wobblePx = wobblePx,
                        phaseRad = phaseRad,
                        solid = false,
                        strength = if (isLiquid26) 1.0f else if (isGlass) 0.85f else 0.65f,
                    )
                }

                Box(modifier = Modifier.fillMaxWidth().height(48.dp).then(fieldModifier)) {
                    if (lowSpec) {
                        Box(
                            modifier = Modifier
                                .offset { IntOffset((mainSlot * slotWidthPx).roundToInt(), 0) }
                                .width(slotWidth)
                                .height(48.dp)
                                .padding(horizontal = 5.dp)
                                .clip(pillShape)
                                .background(if (isClassic) OledColors.Accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.10f)),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        tabs.forEach { tab ->
                            val selected = tab.ordinal == visualActiveIdx
                            val label = tabLabel(tab)
                            val tint = when {
                                selected && isClassic -> OledColors.Accent
                                selected -> OledColors.TextPrimary
                                else -> OledColors.TextSecondary
                            }
                            val fx = LiquidDropPhysics.computeTabIconFx(
                                tabOrdinal = tab.ordinal,
                                selected = selected,
                                impulse = if (selected) iconImpulse.value else 0f,
                                lowSpec = lowSpec,
                            )
                            val iconScale by animateFloatAsState(
                                targetValue = fx.scale,
                                animationSpec = if (lowSpec) LiquidMotionSpecs.lowSpecFastTween else LiquidMotionSpecs.pressSpring,
                                label = "classicNavIconPop",
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(pillShape)
                                    .liquidPress(scaleDown = 0.92f) { onSelect(tab) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    tab.icon,
                                    contentDescription = label,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(21.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                            translationY = fx.translationY
                                            rotationZ = fx.rotationZ
                                        },
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = label,
                                    color = tint,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val dockRadius = LiquidGlassDockTokens.dockCornerRadius(
        isLiquid26 = isLiquid26,
        isGlass = isGlass,
        isClassic = isClassic,
    )
    val orbSize = 54.dp
    val orbGap = 9.dp
    val bouncySpring = remember { spring<Float>(dampingRatio = 0.46f, stiffness = 340f) }
    val popSpring = remember { spring<Float>(dampingRatio = 0.56f, stiffness = 280f) }

    var profilePopped by remember { mutableStateOf(current == NavTab.PROFILE) }
    val popProgress = remember { Animatable(if (profilePopped) 1f else 0f) }
    LaunchedEffect(current) {
        if (current == NavTab.PROFILE) profilePopped = true
        else if (current == NavTab.HOME) profilePopped = false
    }
    LaunchedEffect(profilePopped, lowSpec) {
        val target = if (profilePopped) 1f else 0f
        if (lowSpec) popProgress.snapTo(target)
        else popProgress.animateTo(target, animationSpec = popSpring)
    }

    // Lò xo nẩy jelly riêng cho từng ô tròn (Trang chủ & Hồ sơ), từng tab và giọt nước đập biên
    val homeScale = remember { Animatable(1f) }
    val homeSquish = remember { Animatable(0f) }
    val profileScale = remember { Animatable(1f) }
    val profileSquish = remember { Animatable(0f) }
    val tabScales = remember { List(3) { Animatable(1f) } }
    val tabLiftY = remember { List(3) { Animatable(0f) } }
    val dropSquish = remember { Animatable(0f) }
    val pillBumpX = remember { Animatable(0f) }
    val pillBumpY = remember { Animatable(0f) }
    val wobbleAnim = remember { Animatable(0f) }

    fun triggerHomeBounce() {
        if (lowSpec) return
        scope.launch {
            homeScale.snapTo(0.87f)
            homeScale.animateTo(1f, animationSpec = bouncySpring)
        }
        scope.launch {
            homeSquish.snapTo(-0.14f)
            homeSquish.animateTo(0f, animationSpec = bouncySpring)
        }
    }

    fun triggerProfileBounce() {
        if (lowSpec) return
        scope.launch {
            profileScale.snapTo(0.86f)
            profileScale.animateTo(1f, animationSpec = bouncySpring)
        }
        scope.launch {
            profileSquish.snapTo(-0.15f)
            profileSquish.animateTo(0f, animationSpec = bouncySpring)
        }
    }

    fun triggerPillTabBounce(idx: Int) {
        if (lowSpec || idx !in 0..2) return
        scope.launch {
            tabScales[idx].snapTo(0.86f)
            tabScales[idx].animateTo(1f, animationSpec = bouncySpring)
        }
        scope.launch {
            tabLiftY[idx].snapTo(-4.5f)
            tabLiftY[idx].animateTo(0f, animationSpec = bouncySpring)
        }
        scope.launch {
            dropSquish.snapTo(-0.14f)
            dropSquish.animateTo(0f, animationSpec = bouncySpring)
        }
        scope.launch {
            wobbleAnim.snapTo(1f)
            wobbleAnim.animateTo(0f, animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing))
        }
        val normDir = when (idx) {
            0 -> -1f
            2 -> 1f
            else -> 0f
        }
        if (normDir != 0f) {
            scope.launch {
                pillBumpX.snapTo(normDir * 5.5f)
                pillBumpX.animateTo(0f, animationSpec = bouncySpring)
            }
        } else {
            scope.launch {
                pillBumpY.snapTo(3.2f)
                pillBumpY.animateTo(0f, animationSpec = bouncySpring)
            }
        }
    }

    var prevTab by remember { mutableStateOf(current) }
    LaunchedEffect(current, lowSpec) {
        if (current != prevTab && !lowSpec) {
            when (current) {
                NavTab.HOME -> triggerHomeBounce()
                NavTab.PROFILE -> triggerProfileBounce()
                else -> {
                    val idx = pillTabs.indexOf(current)
                    if (idx >= 0) triggerPillTabBounce(idx)
                }
            }
        }
        prevTab = current
    }

    var dragContinuousSlot by remember { mutableStateOf<Float?>(null) }
    val currentOnSelect by androidx.compose.runtime.rememberUpdatedState(onSelect)
    val currentOnScrub by androidx.compose.runtime.rememberUpdatedState(onScrubPage)
    val currentTabState by androidx.compose.runtime.rememberUpdatedState(current)

    @Composable
    fun orbSurfaceModifier(
        slotId: String,
        slotVisibilityProvider: (() -> Float)? = null,
    ): Modifier = if (isGlass) {
        Modifier.liquidGlassDockSurface(
            slotId = slotId,
            cornerRadius = 999.dp,
            tint = accentTint,
            slotActive = true,
            slotVisibilityProvider = slotVisibilityProvider,
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(if (isClassic) Color(0xF2121318) else Color(0xFA141418))
            .border(1.dp, OledColors.Divider, CircleShape)
    }

    @Composable
    fun CrystalOrbActiveRing(active: Boolean) {
        // Luôn giữ Box trong cây & đọc Animatable ở graphicsLayer -> 0 recompose khi rời Trang chủ / Hồ sơ!
        val ringAlpha = remember { Animatable(if (active) 1f else 0f) }
        val ringScale = remember { Animatable(if (active) 1f else 0.78f) }
        LaunchedEffect(active, lowSpec) {
            if (lowSpec) {
                ringAlpha.snapTo(if (active) 1f else 0f)
                ringScale.snapTo(if (active) 1f else 0.78f)
            } else {
                launch { ringAlpha.animateTo(if (active) 1f else 0f, animationSpec = tween(180)) }
                launch { ringScale.animateTo(if (active) 1f else 0.78f, animationSpec = bouncySpring) }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.5.dp)
                .graphicsLayer {
                    val a = ringAlpha.value
                    alpha = a
                    val s = ringScale.value
                    scaleX = s
                    scaleY = s
                }
                .clip(CircleShape)
                .border(
                    width = 1.15.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isClassic) OledColors.Accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.78f),
                            if (isClassic) OledColors.Accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.14f),
                            if (isClassic) OledColors.Accent.copy(alpha = 0.52f) else Color.White.copy(alpha = 0.36f),
                        ),
                    ),
                    shape = CircleShape,
                ),
        )
    }

    // Highlight trực quan theo tab gần nhất khi đang kéo (chỉ đổi tối đa 4 lần suốt cú kéo, 0 recompose 120Hz!)
    val dragRoundedTabIdx by remember { derivedStateOf { dragContinuousSlot?.roundToInt()?.coerceIn(0, NavTab.entries.lastIndex) } }
    val visualTab = dragRoundedTabIdx?.let { NavTab.entries[it] } ?: current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = if (isGlass) LiquidGlassDockTokens.HorizontalPadding else 12.dp,
                end = if (isGlass) LiquidGlassDockTokens.HorizontalPadding else 12.dp,
                top = 0.dp,
                bottom = LiquidGlassDockTokens.NavBottomPadding,
            )
            // Kéo liên tục thống nhất trên TOÀN HÀNG 3+1 (từ ô Trang chủ -> giữa, từ giữa -> 2 bên, VÀ từ ô Hồ sơ -> giữa!)
            .let { m ->
                if (lowSpec) m
                else m.pointerInput(pillTabs) {
                    val orbPx = orbSize.toPx()
                    val gapPx = orbGap.toPx()
                    val slop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startPos = down.position
                        var dragging = false
                        val dragStartOpenFrac = popProgress.value.coerceIn(0f, 1f)
                        var lastContinuous = currentTabState.ordinal.toFloat()
                        try {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Main)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (dragging) {
                                        change.consume()
                                        val targetIdx = lastContinuous.roundToInt().coerceIn(0, NavTab.entries.lastIndex)
                                        val targetTab = NavTab.entries[targetIdx]
                                        dragContinuousSlot = null
                                        if (targetTab == NavTab.PROFILE) {
                                            profilePopped = true
                                            triggerProfileBounce()
                                        } else {
                                            if (targetTab == NavTab.HOME || targetTab == NavTab.SEARCH || lastContinuous < 3.45f) {
                                                profilePopped = false
                                            }
                                            if (targetTab == NavTab.HOME) triggerHomeBounce()
                                            else {
                                                val pIdx = pillTabs.indexOf(targetTab)
                                                if (pIdx >= 0) triggerPillTabBounce(pIdx)
                                            }
                                        }
                                        currentOnSelect(targetTab)
                                    }
                                    break
                                }
                                val dx = change.position.x - startPos.x
                                val dy = change.position.y - startPos.y
                                if (!dragging) {
                                    if (kotlin.math.abs(dx) > slop && kotlin.math.abs(dx) > kotlin.math.abs(dy) * 1.1f) {
                                        dragging = true
                                    } else if (kotlin.math.abs(dy) > slop * 1.4f) {
                                        break
                                    }
                                }
                                if (dragging) {
                                    change.consume()
                                    val rowW = size.width.toFloat().coerceAtLeast(1f)
                                    val pillStart = orbPx + gapPx
                                    val pillEnd = (rowW - (orbPx + gapPx) * dragStartOpenFrac).coerceAtLeast(pillStart + 12f)
                                    val profileStart = (rowW - orbPx).coerceAtLeast(pillStart + 12f)
                                    val continuous = LiquidDropPhysics.computeDockRowContinuousSlot(
                                        xPx = change.position.x,
                                        rowWidthPx = rowW,
                                        homeEndPx = orbPx,
                                        pillStartPx = pillStart,
                                        pillEndPx = pillEnd,
                                        profileStartPx = profileStart,
                                        profileOpenFrac = dragStartOpenFrac,
                                    )
                                    lastContinuous = continuous
                                    dragContinuousSlot = continuous
                                    currentOnScrub(continuous)
                                    val targetPop = if (continuous >= 3f) (continuous - 3f).coerceIn(0f, 1f) else 0f
                                    scope.launch { popProgress.snapTo(targetPop) }
                                }
                            }
                        } finally {
                            if (dragging && dragContinuousSlot != null) {
                                dragContinuousSlot = null
                                scope.launch { popProgress.animateTo(if (profilePopped) 1f else 0f, animationSpec = popSpring) }
                            }
                        }
                    }
                }
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 1. Ô tròn Trang chủ tách riêng bên trái (đọc scale/squish trực tiếp trong graphicsLayer để 0 recompose)
        val homeSelected = visualTab == NavTab.HOME
        Box(
            modifier = Modifier
                .size(orbSize)
                .graphicsLayer {
                    val hs = homeScale.value
                    val hq = homeSquish.value
                    scaleX = (hs * (1f + hq)).coerceIn(0.78f, 1.24f)
                    scaleY = (hs / kotlin.math.sqrt((1f + hq).coerceAtLeast(0.7f).toDouble()).toFloat()).coerceIn(0.78f, 1.24f)
                }
                .then(orbSurfaceModifier("home_orb"))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    profilePopped = false
                    triggerHomeBounce()
                    currentOnSelect(NavTab.HOME)
                },
            contentAlignment = Alignment.Center,
        ) {
            CrystalOrbActiveRing(active = homeSelected)
            Icon(
                imageVector = NavTab.HOME.icon,
                contentDescription = tabLabel(NavTab.HOME),
                tint = when {
                    homeSelected && isClassic -> OledColors.Accent
                    homeSelected -> OledColors.TextPrimary
                    else -> OledColors.TextSecondary
                },
                modifier = Modifier.size(22.dp),
            )
        }

        Spacer(Modifier.width(orbGap))

        // 2. Thanh viên thuốc chính chứa 3 tab (Tìm kiếm · Rank · Thư viện) + mũi tên › không viền
        val pillContainerMod = if (isGlass) {
            Modifier
                .weight(1f)
                .height(orbSize)
                .graphicsLayer {
                    translationX = pillBumpX.value
                    translationY = pillBumpY.value
                }
                .liquidGlassDockSurface(
                    slotId = "bottom_nav",
                    cornerRadius = dockRadius,
                    tint = accentTint,
                )
        } else {
            Modifier
                .weight(1f)
                .height(orbSize)
                .graphicsLayer {
                    translationX = pillBumpX.value
                    translationY = pillBumpY.value
                }
                .clip(RoundedCornerShape(dockRadius))
                .background(if (isClassic) Color(0xF2121318) else Color(0xFA141418))
                .border(1.dp, OledColors.Divider, RoundedCornerShape(dockRadius))
        }

        Row(
            modifier = pillContainerMod
                .padding(start = 6.dp, end = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Dùng Box thường + draw-phase deferred shader (TUYỆT ĐỐI KHÔNG dùng BoxWithConstraints/SubcomposeLayout!)
            val pillCurrentIdx = pillTabs.indexOf(current)
            val dropTargetAlpha = if (pillCurrentIdx >= 0) 1f else 0f
            val dropAlphaAnim = remember { Animatable(dropTargetAlpha) }
            val mainSlotAnim = remember { Animatable(pillCurrentIdx.coerceAtLeast(0).toFloat()) }
            val trailSlotAnim = remember { Animatable(pillCurrentIdx.coerceAtLeast(0).toFloat()) }
            LaunchedEffect(dropTargetAlpha, lowSpec) {
                if (lowSpec) dropAlphaAnim.snapTo(dropTargetAlpha)
                else dropAlphaAnim.animateTo(dropTargetAlpha, animationSpec = tween(150))
            }
            val discretePillTarget = if (pillCurrentIdx >= 0) pillCurrentIdx.toFloat() else if (current == NavTab.HOME) 0f else pillTabs.lastIndex.toFloat()
            LaunchedEffect(discretePillTarget, lowSpec) {
                if (lowSpec) {
                    mainSlotAnim.snapTo(discretePillTarget)
                    trailSlotAnim.snapTo(discretePillTarget)
                } else {
                    launch { mainSlotAnim.animateTo(discretePillTarget, animationSpec = spring(dampingRatio = 0.54f, stiffness = 340f)) }
                    launch { trailSlotAnim.animateTo(discretePillTarget, animationSpec = spring(dampingRatio = 0.68f, stiffness = 220f)) }
                }
            }
            val pillShape = RoundedCornerShape(999.dp)
            val baseStrength = if (isClassic) 0.9f else if (isLiquid26) 1.0f else if (isGlass) 0.88f else 0.68f
            val latestDragContinuous = androidx.compose.runtime.rememberUpdatedState(dragContinuousSlot)
            val latestPagerPos = androidx.compose.runtime.rememberUpdatedState(pagerPositionProvider)
            val latestPagerScrolling = androidx.compose.runtime.rememberUpdatedState(isPagerScrollingProvider)

            val fieldModifier = if (lowSpec) {
                Modifier
            } else {
                Modifier.liquidWaterMetaballFieldDeferred(
                    cornerRadiusDp = 999.dp,
                    mergeKDp = if (isClassic) 18.dp else 20.dp,
                    solid = isClassic,
                    solidTint = OledColors.Accent.copy(alpha = 0.18f),
                ) { out ->
                    val slotW = (size.width / pillTabs.size.toFloat()).coerceAtLeast(1f)
                    val pillH = size.height.coerceAtLeast(1f)
                    val padPx = 4.dp.toPx()
                    val dragCont = latestDragContinuous.value
                    val scrolling = latestPagerScrolling.value()
                    val pPos = if (scrolling) latestPagerPos.value() else -1f
                    // Đối xứng 100% ở cả 2 chiều: từ 2 bên (Trang chủ/Hồ sơ) vào giữa & từ giữa ra 2 bên đều bám pPos/dragCont mượt!
                    val liveSlot: Float
                    val liveAlpha: Float
                    when {
                        dragCont != null -> {
                            liveSlot = (dragCont - 1f).coerceIn(-0.08f, pillTabs.lastIndex + 0.08f)
                            liveAlpha = LiquidDropPhysics.computePillDropVisibility(dragCont)
                        }
                        scrolling && pPos >= 0f -> {
                            liveSlot = (pPos - 1f).coerceIn(-0.08f, pillTabs.lastIndex + 0.08f)
                            liveAlpha = LiquidDropPhysics.computePillDropVisibility(pPos)
                        }
                        else -> {
                            liveSlot = mainSlotAnim.value
                            liveAlpha = dropAlphaAnim.value
                        }
                    }
                    val trailS = if (dragCont != null || scrolling) liveSlot else trailSlotAnim.value
                    val clampedTrail = liveSlot + (trailS - liveSlot).coerceIn(-0.46f, 0.46f) * 0.62f
                    val mainCx = (liveSlot.coerceIn(-0.10f, pillTabs.lastIndex + 0.10f) + 0.5f) * slotW
                    val drop1Cx = (clampedTrail + 0.5f) * slotW
                    val velProxy = (liveSlot - trailS) * slotW * 4.5f
                    val deform = LiquidDropPhysics.computeDeform(
                        velocityPxPerSec = velProxy,
                        maxVelocityRef = slotW * 3.4f,
                        horizontal = true,
                        lowSpec = false,
                    )
                    val sx = (deform.scaleX + dropSquish.value).coerceIn(0.78f, 1.24f)
                    val sy = (1f / kotlin.math.sqrt(sx.toDouble()).toFloat()).coerceIn(0.84f, 1.15f)
                    val baseHalfW = ((slotW - padPx * 2f) * 0.5f).coerceAtLeast(10f)
                    val baseHalfH = (pillH * 0.5f).coerceAtLeast(10f)
                    val sepPx = kotlin.math.abs(mainCx - drop1Cx)
                    out.mainCenterX = mainCx
                    out.mainCenterY = pillH * 0.5f
                    out.mainHalfW = baseHalfW * sx
                    out.mainHalfH = baseHalfH * sy
                    out.drop1X = drop1Cx
                    out.drop1Y = pillH * 0.5f
                    out.drop1RadiusPx = if (sepPx < 3f) 0f else minOf(baseHalfH * 0.72f, sepPx * 0.36f)
                    out.wobblePx = wobbleAnim.value * 2.4.dp.toPx()
                    out.phaseRad = (1f - wobbleAnim.value) * 14f
                    out.strength = baseStrength * liveAlpha
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .then(fieldModifier),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val visualPillIdx = pillTabs.indexOf(visualTab)
                    pillTabs.forEachIndexed { idx, tab ->
                        val selected = idx == visualPillIdx
                        val label = tabLabel(tab)
                        val tint = when {
                            selected && isClassic -> OledColors.Accent
                            selected -> OledColors.TextPrimary
                            else -> OledColors.TextSecondary
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .graphicsLayer {
                                    val s = tabScales[idx].value.coerceIn(0.82f, 1.22f)
                                    scaleX = s
                                    scaleY = s
                                    translationY = tabLiftY[idx].value
                                }
                                .clip(pillShape)
                                .then(
                                    if (lowSpec && selected) Modifier.padding(horizontal = 4.dp).background(if (isClassic) OledColors.Accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.10f), pillShape)
                                    else Modifier
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) {
                                    if (profilePopped && idx == 0) profilePopped = false
                                    triggerPillTabBounce(idx)
                                    currentOnSelect(tab)
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                tab.icon,
                                contentDescription = label,
                                tint = tint,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer {
                                        translationY = popProgress.value.coerceIn(0f, 1f) * 5.dp.toPx()
                                    },
                            )
                            Spacer(Modifier.height(1.dp))
                            // Luôn giữ Text trong cây, chỉ mờ dần ở graphicsLayer (0 recompose khi ô Hồ sơ bung/thu!)
                            Text(
                                text = label,
                                color = tint,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.graphicsLayer {
                                    alpha = ((0.65f - popProgress.value) / 0.45f).coerceIn(0f, 1f)
                                },
                            )
                        }
                    }
                }
            }

            // Mũi tên › không viền ở mép phải — tính width trong layout phase (0 recompose)
            Box(
                modifier = Modifier
                    .layout { measurable, constraints ->
                        val p = popProgress.value.coerceIn(0f, 1.18f)
                        val frac = (1f - p * 1.4f).coerceIn(0f, 1f)
                        val wPx = (22.dp.roundToPx() * frac).roundToInt().coerceAtLeast(0)
                        val hPx = 36.dp.roundToPx()
                        val placeable = measurable.measure(constraints.copy(minWidth = wPx, maxWidth = wPx, minHeight = hPx, maxHeight = hPx))
                        layout(wPx, hPx) {
                            if (wPx > 1) placeable.placeRelative(0, 0)
                        }
                    }
                    .graphicsLayer {
                        alpha = (1f - popProgress.value.coerceIn(0f, 1.18f) * 1.4f).coerceIn(0f, 1f)
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        profilePopped = true
                        triggerProfileBounce()
                        currentOnSelect(NavTab.PROFILE)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = tabLabel(NavTab.PROFILE),
                    tint = Color(0xC8F0F2F8),
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // 3. Ô tròn Hồ sơ búng đàn hồi bên phải — LUÔN giữ trong composition & slotVisibilityProvider đọc ở draw phase (0 recompose / 0 DisposableEffect churn!)
        val profSelected = visualTab == NavTab.PROFILE
        Box(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val slotFrac = popProgress.value.coerceIn(0f, 1f)
                    val orbPx = orbSize.roundToPx()
                    val gapPx = orbGap.roundToPx()
                    val totalW = ((orbPx + gapPx) * slotFrac).roundToInt().coerceAtLeast(0)
                    val placeable = measurable.measure(constraints.copy(minWidth = orbPx, maxWidth = orbPx, minHeight = orbPx, maxHeight = orbPx))
                    layout(totalW, orbPx) {
                        if (slotFrac > 0.02f) {
                            placeable.placeRelative(totalW - orbPx, 0)
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(orbSize)
                    .graphicsLayer {
                        val pv = popProgress.value.coerceIn(0f, 1.18f)
                        val slotFrac = pv.coerceIn(0f, 1.12f)
                        val baseOrbScale = (0.28f + slotFrac * 0.72f).coerceIn(0.05f, 1.12f)
                        val ps = profileScale.value
                        val pq = profileSquish.value
                        scaleX = (baseOrbScale * ps * (1f + pq)).coerceIn(0.05f, 1.24f)
                        scaleY = (baseOrbScale * ps / kotlin.math.sqrt((1f + pq).coerceAtLeast(0.7f).toDouble()).toFloat()).coerceIn(0.05f, 1.24f)
                        alpha = ((pv - 0.06f) * 1.5f).coerceIn(0f, 1f)
                    }
                    .then(orbSurfaceModifier("profile_orb", slotVisibilityProvider = { popProgress.value }))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        if (popProgress.value > 0.25f) {
                            triggerProfileBounce()
                            currentOnSelect(NavTab.PROFILE)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                CrystalOrbActiveRing(active = profSelected)
                if (!profileAvatarPath.isNullOrBlank()) {
                    AvatarCircle(
                        avatarPath = profileAvatarPath,
                        name = profileName,
                        size = 26.dp,
                        frame = com.tecymisut.player.model.AvatarFrame.NONE,
                    )
                } else {
                    Icon(
                        imageVector = NavTab.PROFILE.icon,
                        contentDescription = tabLabel(NavTab.PROFILE),
                        tint = if (profSelected) OledColors.TextPrimary else OledColors.TextSecondary,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }
    }
}

/**
 * Thanh điều hướng dọc gọn gàng bên trái khi xoay ngang màn hình với trường giọt nước SDF trượt dọc.
 */
@Composable
private fun LandscapeNavRail(
    current: NavTab,
    accentTint: Color,
    onSelect: (NavTab) -> Unit,
) {
    val uiStyle = LocalUiStyle.current
    val isGlass = uiStyle.isAnyGlass()
    val isLiquid26 = uiStyle.isLiquid26()
    val lowSpec = LocalLowSpecMode.current
    val str = LocalStrings.current
    val tabs = NavTab.entries
    fun tabLabel(tab: NavTab): String = when (tab) {
        NavTab.HOME -> str.tabHome
        NavTab.SEARCH -> str.tabSearch
        NavTab.RANK -> "Rank"
        NavTab.LIBRARY -> str.tabLibrary
        NavTab.PROFILE -> str.tabProfile
    }
    val density = LocalDensity.current
    val slotHeight = 56.dp
    val slotGap = 8.dp
    val slotHeightPx = with(density) { slotHeight.toPx() }
    val stepPx = with(density) { (slotHeight + slotGap).toPx().coerceAtLeast(1f) }
    val mainSlot by animateFloatAsState(
        targetValue = current.ordinal.toFloat(),
        animationSpec = if (lowSpec) LiquidMotionSpecs.lowSpecFastTween else LiquidMotionSpecs.waterDropSpring,
        label = "railDropMain",
    )
    val trail1Slot by animateFloatAsState(
        targetValue = current.ordinal.toFloat(),
        animationSpec = if (lowSpec) LiquidMotionSpecs.lowSpecFastTween else LiquidMotionSpecs.waterDropTrailSpring,
        label = "railDropTrail1",
    )
    val trail2Slot by animateFloatAsState(
        targetValue = current.ordinal.toFloat(),
        animationSpec = if (lowSpec) LiquidMotionSpecs.lowSpecFastTween else LiquidMotionSpecs.waterDropMicroTrailSpring,
        label = "railDropTrail2",
    )
    val deform = LiquidDropPhysics.computeDeform(
        velocityPxPerSec = (mainSlot - trail1Slot) * stepPx * 5.0f,
        maxVelocityRef = stepPx * 3.4f,
        horizontal = false,
        lowSpec = lowSpec,
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp)
            .width(74.dp)
            .let { m ->
                if (isGlass) m.glassSurface(cornerRadius = 36.dp, elevated = true, tint = accentTint)
                else m.clip(RoundedCornerShape(36.dp)).background(Color(0xF209090C)).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(36.dp))
            }
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val railW = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
            val cx = railW * 0.5f
            val mainCy = mainSlot * stepPx + slotHeightPx * 0.5f
            val drop1Cy = trail1Slot * stepPx + slotHeightPx * 0.5f
            val drop2Cy = trail2Slot * stepPx + slotHeightPx * 0.5f
            val radii = LiquidDropPhysics.computeMetaballRadii(
                sep1Px = kotlin.math.abs(mainCy - drop1Cy),
                sep2Px = kotlin.math.abs(mainCy - drop2Cy),
                minHalfExtentPx = minOf(railW * 0.5f, slotHeightPx * 0.5f),
                lowSpec = lowSpec,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .let { m ->
                        if (lowSpec) m
                        else m.liquidWaterMetaballField(
                            mainCenterX = cx,
                            mainCenterY = mainCy,
                            mainHalfW = (railW * 0.5f) * deform.scaleX,
                            mainHalfH = (slotHeightPx * 0.5f) * deform.scaleY,
                            cornerRadiusDp = 999.dp,
                            drop1X = cx,
                            drop1Y = drop1Cy,
                            drop1RadiusPx = radii.drop1RadiusPx,
                            drop2X = cx,
                            drop2Y = drop2Cy,
                            drop2RadiusPx = radii.drop2RadiusPx,
                            mergeKDp = 18.dp,
                            solid = false,
                            strength = if (isLiquid26) 1.0f else if (isGlass) 0.85f else 0.65f,
                        )
                    },
            ) {
                if (lowSpec) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(0, (mainSlot * stepPx).roundToInt()) }
                            .fillMaxWidth()
                            .height(slotHeight)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color.White.copy(alpha = 0.10f)),
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(slotGap),
                ) {
                    tabs.forEach { tab ->
                        val selected = tab == current
                        val label = tabLabel(tab)
                        val tint = if (selected) OledColors.TextPrimary else OledColors.TextSecondary
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(slotHeight)
                                .clip(RoundedCornerShape(15.dp))
                                .liquidPress(scaleDown = 0.93f) { onSelect(tab) }
                                .padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(tab.icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = label,
                                color = tint,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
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
    linkedCollections: List<LinkedCollection>,
    autoTopMix: List<AutoMixEntry>,
    playback: PlaybackUiState,
    sections: List<HomeSection>,
    selectedGenres: List<String>,
    communityTrending: List<CommunityUpload>,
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
    onOpenHistory: () -> Unit,
    onOpenAutoTopMix: () -> Unit,
    onEditGenres: () -> Unit,
    onOpenPlayer: () -> Unit,
    onOpenCommunity: () -> Unit,
    snowballs: Int = 0,
    onOpenXmasEvent: () -> Unit = {},
    onTogglePlay: () -> Unit,
    onRefresh: () -> Unit,
    onPlay: (Track, List<Track>, QueueOrigin) -> Unit,
    onToggleLike: (Track) -> Unit,
    onDislike: (Track) -> Unit,
) {
    val ctx = LocalContext.current
    val str = LocalStrings.current
    val greeting = remember(str) {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..10 -> str.greetingMorning
            in 11..13 -> str.greetingNoon
            in 14..17 -> str.greetingAfternoon
            else -> str.greetingEvening
        }
    }
    val heroTrack = playback.currentTrack ?: sections.firstOrNull()?.tracks?.firstOrNull() ?: recent.firstOrNull()
    val heroIsCurrent = playback.currentTrack != null
    val linkedTracks = remember(linkedCollections) { linkedCollections.flatMap { it.tracks }.distinctBy { it.id }.take(16) }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val radioMixes = remember(recent, likedTracks, autoTopMix, sections) {
        LibraryStore.buildRadioMixes(
            pool = autoTopMix.map { it.track } + recent + likedTracks + sections.flatMap { it.tracks },
            autoTopMix = autoTopMix,
            limit = 7,
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomInset),
    ) {
        item(key = "hero_header") {
            val isCompactHome = LocalCompactPhone.current
            val isClassicHome = LocalUiStyle.current == UiStyle.CLASSIC
            if (isClassicHome) {
                // Giao diện cũ (Classic): Banner Hero ảnh bìa mờ full-bleed
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (heroTrack != null) (if (isCompactHome) 246.dp else 276.dp) else 108.dp)
                        .clickable(enabled = heroTrack != null) {
                            if (heroIsCurrent) onOpenPlayer()
                            else if (heroTrack != null) onPlay(heroTrack, sections.firstOrNull()?.tracks ?: listOf(heroTrack), QueueOrigin.AUTO_RADIO)
                        },
                ) {
                    val heroArt = heroTrack?.highResThumb(600)
                    if (!heroArt.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(ctx).data(heroArt).crossfade(180).build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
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
                            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                Text(greeting, color = OledColors.TextPrimary, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${str.helloUser} $profileName", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            val homeQuick = LocalQuickPlaylist.current
                            val topBtnSize = if (isCompactHome) 36.dp else 42.dp
                            IconButton(onClick = { homeQuick?.onOpenPicker?.invoke(null) }, modifier = Modifier.size(topBtnSize)) {
                                Icon(
                                    imageVector = if (homeQuick?.targetPlaylist != null) Icons.Rounded.PlaylistAddCheck else Icons.Rounded.PlaylistAdd,
                                    contentDescription = "Thêm playlist nhanh",
                                    tint = if (homeQuick?.targetPlaylist != null) OledColors.Accent else OledColors.TextPrimary,
                                )
                            }
                            IconButton(onClick = onOpenCommunity, modifier = Modifier.size(topBtnSize)) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = str.communityMusic, tint = OledColors.Accent)
                            }
                            IconButton(onClick = onRefresh, modifier = Modifier.size(topBtnSize)) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = OledColors.TextPrimary)
                            }
                            Spacer(Modifier.width(4.dp))
                            AvatarCircle(avatarPath = avatarPath, name = profileName, size = 35.dp, onClick = onOpenProfile)
                        }
                        if (heroTrack != null) {
                            Column {
                                Text(if (heroIsCurrent) str.nowPlaying else str.recommendedForYou, color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                Text("${heroTrack.title} - ${heroTrack.artist}", color = Color.White, fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(Color.White.copy(alpha = 0.22f))
                                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                                        .clickable {
                                            if (heroIsCurrent) onTogglePlay()
                                            else onPlay(heroTrack, sections.firstOrNull()?.tracks ?: listOf(heroTrack), QueueOrigin.AUTO_RADIO)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(if (heroIsCurrent && playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            heroIsCurrent && playback.isPlaying -> str.pause
                                            heroIsCurrent -> str.resume
                                            else -> str.playNow
                                        },
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header tối giản 1 hàng: Lời chào + Làm mới + Avatar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = greeting,
                            color = OledColors.TextPrimary,
                            fontSize = if (isCompactHome) 20.sp else 22.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = profileName,
                            color = OledColors.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    val homeQuick = LocalQuickPlaylist.current
                    if (homeQuick?.targetPlaylist != null) {
                        IconButton(onClick = { homeQuick.onOpenPicker.invoke(null) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.PlaylistAddCheck, contentDescription = "Thêm playlist nhanh", tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(onClick = onRefresh, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = OledColors.TextSecondary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    AvatarCircle(
                        avatarPath = avatarPath,
                        name = profileName,
                        size = 34.dp,
                        onClick = onOpenProfile,
                    )
                }

                // Thanh Tiếp tục nghe / Đề xuất gọn gàng thay cho banner khổng lồ
                if (heroTrack != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSurface(cornerRadius = 14.dp, elevated = false)
                            .clickable {
                                if (heroIsCurrent) onOpenPlayer()
                                else onPlay(heroTrack, sections.firstOrNull()?.tracks ?: listOf(heroTrack), QueueOrigin.AUTO_RADIO)
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CoverArt(url = heroTrack.highResThumb(200), size = 50.dp, cornerRadius = 8.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (heroIsCurrent) str.nowPlaying else str.recommendedForYou,
                                color = OledColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                            )
                            Text(
                                text = heroTrack.title,
                                color = OledColors.TextPrimary,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = heroTrack.artist,
                                color = OledColors.TextSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(OledColors.TextPrimary)
                                .clickable {
                                    if (heroIsCurrent) onTogglePlay()
                                    else onPlay(heroTrack, sections.firstOrNull()?.tracks ?: listOf(heroTrack), QueueOrigin.AUTO_RADIO)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (heroIsCurrent && playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = str.playNow,
                                tint = Color.Black,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
            }
            }
        }

        // Hàng Nghe nhanh & Sự kiện Tết 2027: đặt chung hàng vuông 120dp cùng Đã thích · Top 50 · Phát gần đây
        item(key = "recent_head") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionHeader(str.recentlyPlayed)
                if (recent.isNotEmpty()) {
                    TextButton(onClick = onOpenHistory) {
                        Text("Lịch sử (${recent.size})", color = OledColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        item(key = "recent_row") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "home_xmas_tile") {
                    HomeSnowEventTile(
                        snowballs = snowballs,
                        onClick = onOpenXmasEvent,
                    )
                }
                if (likedTracks.isNotEmpty()) {
                    item(key = "liked_hero_card") {
                        Column(
                            modifier = Modifier
                                .width(120.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onPlay(likedTracks.first(), likedTracks, QueueOrigin.LIKED) },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .glassSurface(cornerRadius = 12.dp, elevated = true),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Favorite, contentDescription = str.likedSongs, tint = OledColors.Accent, modifier = Modifier.size(34.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(str.likedSongs, color = OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${likedTracks.size} bài", color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
                if (autoTopMix.isNotEmpty()) {
                    item(key = "auto_top_50_card") {
                        val topCover = autoTopMix.firstOrNull()?.track?.highResThumb(260)
                        Column(
                            modifier = Modifier
                                .width(120.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenAutoTopMix() },
                        ) {
                            CoverArt(url = topCover, size = 120.dp, cornerRadius = 12.dp)
                            Spacer(Modifier.height(6.dp))
                            Text("Top 50 của bạn", color = OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Tự động · ${autoTopMix.size} bài", color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
                items(recent.take(18), key = { "rec:${it.id}" }) { track ->
                    QuickCard(
                        track = track,
                        isActive = track.id == activeTrackId,
                        playCount = playCountOf(track.id),
                        onClick = { onPlay(track, recent, QueueOrigin.PLAYLIST) },
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // Hàng Radio phổ biến / Mix kiểu Spotify (nền pastel + 3 chân dung tròn lồng nhau)
        if (radioMixes.isNotEmpty()) {
            item(key = "spotify_radio_head") {
                Text(
                    text = tr("Radio phổ biến", "Popular Radio"),
                    color = OledColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
                )
            }
            item(key = "spotify_radio_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(radioMixes, key = { it.id }) { mix ->
                        SpotifyRadioCard(
                            title = mix.title,
                            badge = mix.badge,
                            subtitle = mix.subtitle,
                            pastelColor = Color(mix.pastelHex),
                            centerThumb = mix.centerThumb,
                            leftThumb = mix.leftThumb,
                            rightThumb = mix.rightThumb,
                            cardWidth = if (LocalCompactPhone.current) 144.dp else 158.dp,
                            onClick = {
                                if (mix.id == "radio_auto_top50") {
                                    onOpenAutoTopMix()
                                } else if (mix.tracks.isNotEmpty()) {
                                    onPlay(mix.tracks.first(), mix.tracks, QueueOrigin.PLAYLIST)
                                }
                            },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        // Tuyển tập đã liên kết (chỉ hiện khi người dùng có liên kết ngoài)
        if (linkedCollections.isNotEmpty()) {
            item(key = "linked_collections_head") {
                SectionHeader("${str.collections} (${linkedCollections.size})")
            }
            item(key = "linked_collections_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(linkedCollections, key = { "col_card:${it.sourceUrl}" }) { col ->
                        val cover = col.tracks.firstOrNull()?.highResThumb(260)
                        Column(
                            modifier = Modifier
                                .width(120.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = col.tracks.isNotEmpty()) {
                                    onPlay(col.tracks.first(), col.tracks, QueueOrigin.ALBUM)
                                },
                        ) {
                            CoverArt(url = cover, size = 120.dp, cornerRadius = 12.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(col.title, color = OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${col.tracks.size} bài", color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }

        // Nổi bật cộng đồng
        if (communityTrending.isNotEmpty()) {
            item(key = "comm_head") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionHeader("Cộng đồng")
                    TextButton(onClick = onOpenCommunity) {
                        Text("Xem thêm", color = OledColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            item(key = "comm_row") {
                val commTracks = remember(communityTrending) { communityTrending.map { it.toTrack() } }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(communityTrending, key = { "ct:${it.id}" }) { item ->
                        val t = item.toTrack()
                        QuickCard(
                            track = t,
                            isActive = t.id == activeTrackId,
                            playCount = item.playCount,
                            onClick = { onPlay(t, commTracks, QueueOrigin.PLAYLIST) },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }

        if (localTracks.isNotEmpty()) {
            item(key = "local_head") { SectionHeader("${str.onDevice} (${localTracks.size})") }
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
                            onClick = { onPlay(track, localTracks, QueueOrigin.PLAYLIST) },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        if (loading && sections.isEmpty()) {
            item(key = "loading") {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.5.dp)
                }
            }
        } else if (error != null && sections.isEmpty()) {
            item(key = "error") {
                Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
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
        } else if (sections.isEmpty()) {
            item(key = "empty_recs") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                        .glassSurface(cornerRadius = 16.dp, elevated = false)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = if (selectedGenres.isNotEmpty()) "Đề xuất theo gu nhạc đang trống" else "Chưa có đề xuất phù hợp",
                        color = OledColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Bấm tải bài mới để đổi danh sách khác hoặc chọn lại thể loại bạn thích.",
                        color = OledColors.TextSecondary,
                        fontSize = 12.5.sp,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(containerColor = OledColors.TextPrimary, contentColor = Color.Black),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text("Tải bài mới", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onEditGenres,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.10f), contentColor = OledColors.TextPrimary),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text("Đổi thể loại", color = OledColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        } else {
            sections.forEachIndexed { sIdx, section ->
                item(key = "sec_h_$sIdx") {
                    if (sIdx == 0 && selectedGenres.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionHeader(section.title)
                            TextButton(onClick = onEditGenres) {
                                Text("Đổi thể loại", color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        SectionHeader(section.title)
                    }
                }
                items(section.tracks.take(24), key = { "sec_${sIdx}_${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isActive = track.id == activeTrackId,
                        isLiked = track.id in likedIds,
                        playCount = playCountOf(track.id),
                        onClick = { onPlay(track, section.tracks, QueueOrigin.AUTO_RADIO) },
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
    val str = LocalStrings.current
    val quickPl = LocalQuickPlaylist.current
    val quickActive = quickPl?.targetPlaylist != null
    val inQuickTarget = quickActive && track.id in quickPl!!.targetTrackIds
    Column(
        modifier = Modifier
            .width(120.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                if (quickActive) quickPl!!.onQuickToggleTrack(track) else onClick()
            },
    ) {
        Box {
            CoverArt(url = track.highResThumb(260), size = 120.dp, cornerRadius = 12.dp)
            if (quickActive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (inQuickTarget) OledColors.Accent else Color(0xB80A0D12)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (inQuickTarget) Icons.Rounded.PlaylistAddCheck else Icons.Rounded.PlaylistAdd,
                        contentDescription = "Thêm nhanh",
                        tint = if (inQuickTarget) Color.Black else Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = track.title,
            color = if (isActive) OledColors.Accent else OledColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val sub = if (playCount > 0) "${track.artist} · $playCount ${str.playsUnit}" else track.artist
        Text(sub, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SearchScreen(
    query: String,
    searchScope: SearchScope,
    showSuggestions: Boolean,
    suggestions: List<String>,
    onQueryChange: (String) -> Unit,
    onChangeScope: (SearchScope) -> Unit,
    onSubmit: () -> Unit,
    onPickHistory: (String) -> Unit,
    onRemoveHistory: (String) -> Unit,
    history: List<String>,
    onlineResults: List<Track>,
    hiddenDislikedCount: Int,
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
    onOpenDislikedSettings: () -> Unit,
) {
    val kb = LocalSoftwareKeyboardController.current
    val isGlass = LocalUiStyle.current.isAnyGlass()
    val str = LocalStrings.current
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
            text = str.tabSearch,
            color = OledColors.TextPrimary,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
        )

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text(str.searchPlaceholder, color = OledColors.TextSecondary, fontSize = 14.sp) },
            singleLine = true,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = OledColors.TextSecondary) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = OledColors.TextSecondary)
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
                focusedContainerColor = if (isGlass) Color(0xB80E141D) else OledColors.SurfaceElevated,
                unfocusedContainerColor = if (isGlass) Color(0x9C0E141D) else OledColors.Surface,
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

        Spacer(Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(SearchScope.entries, key = { "scope:${it.name}" }) { sc ->
                val sel = sc == searchScope
                FilterChip(
                    selected = sel,
                    onClick = { onChangeScope(sc) },
                    label = {
                        Text(
                            text = sc.label(LocalAppLanguage.current),
                            fontSize = 12.sp,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OledColors.TextPrimary,
                        selectedLabelColor = Color.Black,
                        containerColor = OledColors.SurfaceElevated,
                        labelColor = OledColors.TextSecondary,
                    ),
                    border = null,
                )
            }
        }
        Spacer(Modifier.height(4.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = bottomInset),
        ) {
            // Gợi ý tìm kiếm tức thì theo từ đang gõ (gộp lịch sử khớp ngay lập tức + gợi ý YouTube Music & tiếng Việt)
            val combinedSuggestions = if (showSuggestions && query.isNotBlank() && !loading) {
                val qTrim = query.trim()
                val histMatches = history.filter { it.contains(qTrim, ignoreCase = true) }.take(3)
                (histMatches + suggestions).distinctBy { it.lowercase() }.take(10)
            } else emptyList()

            if (combinedSuggestions.isNotEmpty()) {
                items(combinedSuggestions, key = { "sug:$it" }) { sug ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                kb?.hide()
                                onPickHistory(sug)
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(sug, color = OledColors.TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        IconButton(onClick = { onQueryChange(sug) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.NorthWest, contentDescription = "Điền", tint = OledColors.TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            if (query.isBlank() && onlineResults.isEmpty()) {
                if (history.isNotEmpty()) {
                    item(key = "hist_head") { SectionHeader(str.recentSearches) }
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
                                Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = OledColors.TextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                item(key = "moods_head") { SectionHeader(str.moodsMoments) }
                item(key = "moods_grid") {
                    MoodCardGrid(
                        cards = MOOD_CARDS,
                        onPick = { card ->
                            kb?.hide()
                            onPickHistory(card.query)
                        },
                    )
                }

                item(key = "genres_head") { SectionHeader(str.genres) }
                item(key = "genres_grid") {
                    val genreCards = remember {
                        listOf(
                            MoodCard("V-Pop", GENRE_QUERIES["V-Pop"]?.firstOrNull() ?: "V-Pop hit mới nhất", 0xFF422638, "vpop"),
                            MoodCard("R&B Việt", GENRE_QUERIES["R&B Việt"]?.firstOrNull() ?: "R&B Việt chill", 0xFF28344B, "night"),
                            MoodCard("Rap Việt", GENRE_QUERIES["Rap Việt"]?.firstOrNull() ?: "Rap Việt underground", 0xFF3E311E, "hiphop"),
                            MoodCard("Indie Việt", GENRE_QUERIES["Indie Việt"]?.firstOrNull() ?: "Indie Việt chill", 0xFF2A3B28, "indie"),
                            MoodCard("Ballad Việt", GENRE_QUERIES["Ballad Việt"]?.firstOrNull() ?: "Ballad Việt buồn", 0xFF382744, "love"),
                            MoodCard("Bolero & Trữ Tình", GENRE_QUERIES["Bolero & Trữ Tình"]?.firstOrNull() ?: "Bolero trữ tình hay nhất", 0xFF473022, "rain"),
                            MoodCard("Remix / Vinahouse", GENRE_QUERIES["Remix / Vinahouse"]?.firstOrNull() ?: "nhạc remix TikTok hot nhất", 0xFF1F3C44, "party"),
                            MoodCard("New Wave", GENRE_QUERIES["New Wave"]?.firstOrNull() ?: "Kiddi Lil Liem", 0xFF1F3B36, "wave"),
                            MoodCard("Cloud Rap", GENRE_QUERIES["Cloud Rap"]?.firstOrNull() ?: "Lil Liem Kiddi", 0xFF2B2848, "cloud"),
                            MoodCard("Lo-Fi / Tập Trung", GENRE_QUERIES["Lo-Fi / Tập Trung"]?.firstOrNull() ?: "Lo-Fi Việt chill", 0xFF243934, "focus"),
                            MoodCard("Jazz", GENRE_QUERIES["Jazz"]?.firstOrNull() ?: "Laufey Norah Jones smooth jazz vocal", 0xFF3A2D1F, "night"),
                            MoodCard("K-Pop", GENRE_QUERIES["K-Pop"]?.firstOrNull() ?: "K-Pop top songs", 0xFF1F334B, "kpop"),
                            MoodCard("US-UK Pop", GENRE_QUERIES["US-UK Pop"]?.firstOrNull() ?: "US UK Pop hits", 0xFF3D2434, "vpop"),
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
                item(key = "loc_res_head") { SectionHeader(str.onDevice) }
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
                    Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.5.dp)
                    }
                }
            } else if (error != null) {
                item(key = "search_err") {
                    Text(error, color = Color(0xFFFF7A7A), fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                }
            } else if (onlineResults.isNotEmpty()) {
                val resTitle = when (searchScope) {
                    SearchScope.ALL -> "YouTube & YT Music (${onlineResults.size})"
                    SearchScope.YT_MUSIC -> "YouTube Music (${onlineResults.size})"
                    SearchScope.YOUTUBE -> "YouTube Video (${onlineResults.size})"
                }
                item(key = "yt_res_head") { SectionHeader(resTitle) }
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
                if (hiddenDislikedCount > 0) {
                    item(key = "hidden_disliked_note") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .clickable(onClick = onOpenDislikedSettings)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Đã ẩn $hiddenDislikedCount bài trong danh sách Nhạc ẩn",
                                color = OledColors.TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "Xem lại",
                                color = OledColors.Accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            } else if (query.isNotBlank() && !showSuggestions && hiddenDislikedCount > 0) {
                item(key = "only_hidden_disliked") {
                    TextButton(
                        onClick = onOpenDislikedSettings,
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = "Có $hiddenDislikedCount bài khớp nhưng đang nằm trong Nhạc ẩn — bấm để khôi phục",
                            color = OledColors.Accent,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Thư viện thống nhất: Yêu thích · Nghệ sĩ · Album · Danh sách phát · Trên máy (+ Tuyển tập khi đã liên kết nhạc) + Đồng hồ nhỏ góc trên.
 */
@Composable
private fun LibraryScreen(
    library: LibrarySnapshot,
    offlineState: OfflineLibraryState,
    filter: LibraryFilter,
    onChangeFilter: (LibraryFilter) -> Unit,
    localTracks: List<Track>,
    hasLocalPermission: Boolean,
    activeTrackId: String?,
    bottomInset: Dp,
    onRequestPermission: () -> Unit,
    onRefreshLocal: () -> Unit,
    onToggleClockStyle: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveTrackFromPlaylist: (String, Track) -> Unit,
    onMoveTrackInPlaylist: (String, Int, Int) -> Unit = { _, _, _ -> },
    onRemoveTrackFromCollection: (String?, Track) -> Unit,
    onDeleteCollection: (String) -> Unit,
    onDownloadTracks: (List<Track>) -> Unit,
    onDeleteOfflineTrack: (String) -> Unit,
    onSharePlaylist: (String, String, String, List<Track>) -> Unit,
    onPlay: (Track, List<Track>, QueueOrigin, String?) -> Unit,
    onToggleLike: (Track) -> Unit,
    onDislike: (Track) -> Unit,
) {
    val str = LocalStrings.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val fullHistory = remember(library.recent, library.listenEvents, library.dislikedIds) {
        LibraryStore.buildFullHistory(library)
    }
    val autoTopMix = remember(library.listenEvents, library.recent, library.liked, library.dislikedIds) {
        LibraryStore.buildAutoTopMix(library)
    }
    val availableFilters = remember {
        listOf(
            LibraryFilter.SHOWCASE,
            LibraryFilter.LIKED,
            LibraryFilter.OFFLINE,
            LibraryFilter.HISTORY,
            LibraryFilter.COLLECTIONS,
            LibraryFilter.PLAYLISTS,
            LibraryFilter.ARTISTS,
            LibraryFilter.ALBUMS,
            LibraryFilter.LOCAL,
        )
    }
    val showcaseEntries = remember(fullHistory, library.liked, localTracks, library.listenSecondsByTrack) {
        (fullHistory + library.liked + localTracks)
            .distinctBy { it.id }
            .mapNotNull { t ->
                val sec = library.listenSecOf(t.id)
                val tier = com.tecymisut.player.model.TrackMasteryTier.fromListenSeconds(sec) ?: return@mapNotNull null
                TrackShowcaseEntry(track = t, listenSec = sec, tier = tier)
            }
            .sortedByDescending { it.listenSec }
    }
    val rankedShowcaseCount = showcaseEntries.size

    var selectedArtist by remember { mutableStateOf<String?>(null) }
    var selectedPlaylistId by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = selectedPlaylistId != null || selectedArtist != null) {
        if (selectedPlaylistId != null) selectedPlaylistId = null
        else if (selectedArtist != null) selectedArtist = null
    }
    var albumQuery by rememberSaveable { mutableStateOf("Sơn Tùng M-TP") }
    var albums by remember { mutableStateOf<List<AlbumItem>>(emptyList()) }
    var albumsLoading by remember { mutableStateOf(false) }
    var showNewPlaylistDialog by remember { mutableStateOf(false) }
    var newPlName by remember { mutableStateOf("") }

    val allKnownTracks = remember(library, localTracks) {
        (library.liked + localTracks + library.recent).distinctBy { it.id }
    }
    val artistGroups = remember(allKnownTracks) {
        allKnownTracks.groupBy { it.artist.ifBlank { "Unknown" } }
            .entries
            .sortedByDescending { it.value.size }
    }

    LaunchedEffect(filter) {
        if (filter == LibraryFilter.ALBUMS && albums.isEmpty()) {
            albumsLoading = true
            albums = InnerTubeClient.searchAlbums(albumQuery)
            albumsLoading = false
        }
    }

    if (showNewPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showNewPlaylistDialog = false },
            containerColor = OledColors.SurfaceElevated,
            title = { Text("Tạo danh sách phát", color = OledColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newPlName,
                    onValueChange = { newPlName = it },
                    singleLine = true,
                    placeholder = { Text("Tên danh sách phát...") },
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newPlName.isNotBlank(),
                    onClick = {
                        onCreatePlaylist(newPlName)
                        newPlName = ""
                        showNewPlaylistDialog = false
                    },
                ) {
                    Text("Tạo", color = OledColors.Accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewPlaylistDialog = false }) { Text("Huỷ", color = OledColors.TextSecondary) }
            },
        )
    }

    fun filterLabel(f: LibraryFilter): String = when (f) {
        LibraryFilter.SHOWCASE -> "Phòng đĩa ($rankedShowcaseCount)"
        LibraryFilter.LIKED -> "${str.likedSongs} (${library.liked.size})"
        LibraryFilter.OFFLINE -> "Đã tải (${offlineState.entries.size})"
        LibraryFilter.HISTORY -> "Lịch sử (${fullHistory.size})"
        LibraryFilter.COLLECTIONS -> "Top 50 (${autoTopMix.size})"
        LibraryFilter.PLAYLISTS -> "${str.playlists} (${library.playlists.size})"
        LibraryFilter.ARTISTS -> str.artists
        LibraryFilter.ALBUMS -> str.albums
        LibraryFilter.LOCAL -> str.onDevice
    }

    val isClassicLib = LocalUiStyle.current == UiStyle.CLASSIC
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        // Header Thư viện đồng bộ chiều cao & cỡ chữ với Trang chủ · Tìm kiếm · Hồ sơ
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = str.libraryTitle,
                color = OledColors.TextPrimary,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                val libQuick = LocalQuickPlaylist.current
                IconButton(onClick = { libQuick?.onOpenPicker?.invoke(null) }, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = if (libQuick?.targetPlaylist != null) Icons.Rounded.PlaylistAddCheck else Icons.Rounded.PlaylistAdd,
                        contentDescription = "Thêm playlist nhanh",
                        tint = if (libQuick?.targetPlaylist != null) OledColors.Accent else OledColors.TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                if (library.liked.isNotEmpty()) {
                    IconButton(
                        onClick = { val shuf = library.liked.shuffled(); onPlay(shuf.first(), shuf, QueueOrigin.LIKED, "Bài hát yêu thích") },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (isClassicLib) OledColors.Accent else OledColors.TextPrimary, modifier = Modifier.size(20.dp))
                    }
                }
                if (isClassicLib) {
                    Spacer(Modifier.width(4.dp))
                    MiniClockWidget(style = library.profile.clockStyle, onToggleStyle = onToggleClockStyle)
                }
            }
        }

        if (isClassicLib) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClassicLibBento(str.likedSongs, library.liked.size, filter == LibraryFilter.LIKED, { onChangeFilter(LibraryFilter.LIKED); selectedArtist = null }, Modifier.weight(1f))
                ClassicLibBento("Lịch sử nghe", fullHistory.size, filter == LibraryFilter.HISTORY, { onChangeFilter(LibraryFilter.HISTORY); selectedArtist = null }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClassicLibBento("Top 50 tự động", autoTopMix.size, filter == LibraryFilter.COLLECTIONS, { onChangeFilter(LibraryFilter.COLLECTIONS); selectedPlaylistId = null }, Modifier.weight(1f))
                ClassicLibBento(str.playlists, library.playlists.size, filter == LibraryFilter.PLAYLISTS, { onChangeFilter(LibraryFilter.PLAYLISTS); selectedPlaylistId = null }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(availableFilters) { f ->
                val selected = f == filter
                FilterChip(
                    selected = selected,
                    onClick = { onChangeFilter(f); selectedArtist = null; selectedPlaylistId = null },
                    label = {
                        Text(
                            text = filterLabel(f),
                            fontSize = 12.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (isClassicLib) OledColors.Accent else OledColors.TextPrimary,
                        selectedLabelColor = Color.Black,
                        containerColor = OledColors.SurfaceElevated,
                        labelColor = OledColors.TextSecondary,
                    ),
                    border = null,
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        when (filter) {
            LibraryFilter.LIKED -> {
                if (library.liked.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Chưa có bài yêu thích nào", color = OledColors.TextSecondary, fontSize = 14.sp)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("${library.liked.size} bài yêu thích", color = OledColors.TextSecondary, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onDownloadTracks(library.liked) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.Download, contentDescription = "Tải tất cả Offline", tint = OledColors.Accent, modifier = Modifier.size(19.dp))
                            }
                            IconButton(onClick = { onPlay(library.liked.first(), library.liked, QueueOrigin.LIKED, "Bài hát yêu thích") }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Phát tất cả", tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = bottomInset)) {
                        items(library.liked, key = { "lib_like:${it.id}" }) { track ->
                            TrackRow(
                                track = track,
                                isActive = track.id == activeTrackId,
                                isLiked = true,
                                playCount = library.playCountOf(track.id),
                                onClick = { onPlay(track, library.liked, QueueOrigin.LIKED, "Bài hát yêu thích") },
                                onToggleLike = { onToggleLike(track) },
                                onDislike = { onDislike(track) },
                            )
                        }
                    }
                }
            }

            LibraryFilter.OFFLINE -> {
                val offlineTracks = remember(offlineState.entries) { offlineState.entries.map { it.track } }
                if (offlineTracks.isEmpty() && offlineState.downloadingProgress.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = OledColors.TextSecondary, modifier = Modifier.size(32.dp))
                            Text("Chưa có bài nhạc Offline nào", color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("Bấm nút ⋮ cạnh bất kỳ bài hát nào hoặc nút Tải trong Playlist để nghe không cần mạng.", color = OledColors.TextSecondary, fontSize = 12.5.sp)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Nhạc Offline (${offlineTracks.size} bài · ${OfflineDownloadManager.formatBytes(offlineState.totalBytes)})",
                                color = OledColors.Accent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (offlineState.downloadingProgress.isNotEmpty()) {
                                    "Đang tải ${offlineState.downloadingProgress.size} bài..."
                                } else {
                                    "Nghe mượt kể cả khi bật chế độ máy bay (kèm lời bài hát)"
                                },
                                color = OledColors.TextSecondary,
                                fontSize = 10.5.sp,
                            )
                        }
                        if (offlineTracks.isNotEmpty()) {
                            IconButton(onClick = { onPlay(offlineTracks.first(), offlineTracks, QueueOrigin.PLAYLIST, "Nhạc Offline") }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Phát tất cả", tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { val shuf = offlineTracks.shuffled(); onPlay(shuf.first(), shuf, QueueOrigin.PLAYLIST, "Nhạc Offline") }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.Shuffle, contentDescription = "Trộn bài", tint = OledColors.TextPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    offlineState.lastError?.let { err ->
                        Text(err, color = Color(0xFFFF8A80), fontSize = 11.5.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp))
                    }
                    LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = bottomInset)) {
                        items(offlineState.entries, key = { "lib_off:${it.track.id}" }) { entry ->
                            TrackRow(
                                track = entry.track,
                                isActive = entry.track.id == activeTrackId,
                                isLiked = entry.track.id in library.likedIds,
                                playCount = library.playCountOf(entry.track.id),
                                onClick = { onPlay(entry.track, offlineTracks, QueueOrigin.PLAYLIST, "Nhạc Offline") },
                                onToggleLike = { onToggleLike(entry.track) },
                                onDislike = null,
                                onRemoveFromPlaylist = {
                                    onDeleteOfflineTrack(entry.track.id)
                                    Toast.makeText(ctx, "Đã xóa bản Offline \"${entry.track.title}\"", Toast.LENGTH_SHORT).show()
                                },
                            )
                        }
                    }
                }
            }

            LibraryFilter.HISTORY -> {
                if (fullHistory.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Chưa có lịch sử nghe nhạc nào", color = OledColors.TextSecondary, fontSize = 14.sp)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Lịch sử nghe (${fullHistory.size}/${LibraryStore.MAX_RECENT_TRACKS})", color = OledColors.Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Lưu đầy đủ các bài đã phát gần đây", color = OledColors.TextSecondary, fontSize = 10.5.sp)
                        }
                        IconButton(onClick = { onPlay(fullHistory.first(), fullHistory, QueueOrigin.PLAYLIST, "Lịch sử nghe") }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Phát tất cả", tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { val shuf = fullHistory.shuffled(); onPlay(shuf.first(), shuf, QueueOrigin.PLAYLIST, "Lịch sử nghe") }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = "Trộn bài", tint = OledColors.TextPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                    LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = bottomInset)) {
                        items(fullHistory, key = { "lib_hist:${it.id}" }) { track ->
                            TrackRow(
                                track = track,
                                isActive = track.id == activeTrackId,
                                isLiked = track.id in library.likedIds,
                                playCount = library.playCountOf(track.id),
                                onClick = { onPlay(track, fullHistory, QueueOrigin.PLAYLIST, "Lịch sử nghe") },
                                onToggleLike = { onToggleLike(track) },
                                onDislike = { onDislike(track) },
                            )
                        }
                    }
                }
            }

            LibraryFilter.ARTISTS -> {
                val activeArtistTracks = selectedArtist?.let { name -> artistGroups.firstOrNull { it.key == name }?.value }
                if (activeArtistTracks != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(selectedArtist!!, color = OledColors.Accent, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        TextButton(onClick = { selectedArtist = null }) {
                            Text("Tất cả nghệ sĩ", color = OledColors.TextSecondary, fontSize = 12.sp)
                        }
                    }
                    LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = bottomInset)) {
                        items(activeArtistTracks, key = { "art_t:${it.id}" }) { track ->
                            TrackRow(
                                track = track,
                                isActive = track.id == activeTrackId,
                                isLiked = track.id in library.likedIds,
                                playCount = library.playCountOf(track.id),
                                onClick = { onPlay(track, activeArtistTracks, QueueOrigin.PLAYLIST, selectedArtist) },
                                onToggleLike = { onToggleLike(track) },
                                onDislike = { onDislike(track) },
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = bottomInset),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(artistGroups, key = { "art:${it.key}" }) { (artist, list) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 14.dp)
                                    .clickable { selectedArtist = artist }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CoverArt(url = list.firstOrNull()?.highResThumb(120), size = 46.dp, cornerRadius = 23.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(artist, color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${list.size} bài hát", color = OledColors.TextSecondary, fontSize = 12.sp)
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = OledColors.Accent)
                            }
                        }
                    }
                }
            }

            LibraryFilter.ALBUMS -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = albumQuery,
                        onValueChange = { albumQuery = it },
                        singleLine = true,
                        placeholder = { Text("Tìm album theo tên nghệ sĩ...", fontSize = 13.sp) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            scope.launch {
                                albumsLoading = true
                                albums = InnerTubeClient.searchAlbums(albumQuery)
                                albumsLoading = false
                            }
                        },
                        modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(OledColors.Accent),
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Tìm album", tint = Color.Black)
                    }
                }
                if (albumsLoading) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.5.dp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottomInset),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(albums, key = { "alb:${it.id}" }) { alb ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 16.dp)
                                    .clickable {
                                        scope.launch {
                                            val tracks = InnerTubeClient.searchSongs(alb.query, extended = false)
                                            if (tracks.isNotEmpty()) onPlay(tracks.first(), tracks, QueueOrigin.ALBUM, alb.title)
                                        }
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CoverArt(url = alb.thumbUrl, size = 56.dp, cornerRadius = 10.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(alb.title, color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(alb.artist, color = OledColors.TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(Icons.Rounded.Album, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }

            LibraryFilter.PLAYLISTS -> {
                val openPl = selectedPlaylistId?.let { id -> library.playlists.firstOrNull { it.id == id } }
                if (openPl != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(openPl.name, color = OledColors.Accent, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${openPl.tracks.size}/${LibraryStore.MAX_PLAYLIST_TRACKS} bài · bấm ✕ để bỏ chọn khỏi playlist", color = OledColors.TextSecondary, fontSize = 11.sp)
                        }
                        if (openPl.tracks.isNotEmpty()) {
                            IconButton(onClick = { onDownloadTracks(openPl.tracks) }) {
                                Icon(Icons.Rounded.Download, contentDescription = "Tải playlist Offline", tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { onPlay(openPl.tracks.first(), openPl.tracks, QueueOrigin.PLAYLIST, openPl.name) }) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Phát tất cả", tint = OledColors.Accent)
                            }
                            IconButton(onClick = { val shuf = openPl.tracks.shuffled(); onPlay(shuf.first(), shuf, QueueOrigin.PLAYLIST, openPl.name) }) {
                                Icon(Icons.Rounded.Shuffle, contentDescription = "Trộn bài", tint = OledColors.TextPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                        TextButton(onClick = { selectedPlaylistId = null }) {
                            Text("Danh sách", color = OledColors.TextSecondary, fontSize = 12.sp)
                        }
                    }
                    if (openPl.tracks.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("Playlist đang trống — dùng nút Thêm nhanh ở góc trên để thêm bài!", color = OledColors.TextSecondary, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = bottomInset)) {
                            itemsIndexed(openPl.tracks, key = { _, t -> "pl_${openPl.id}_${t.id}" }) { index, track ->
                                TrackRow(
                                    track = track,
                                    isActive = track.id == activeTrackId,
                                    isLiked = track.id in library.likedIds,
                                    playCount = library.playCountOf(track.id),
                                    onClick = { onPlay(track, openPl.tracks, QueueOrigin.PLAYLIST, openPl.name) },
                                    onToggleLike = { onToggleLike(track) },
                                    onDislike = null,
                                    onMoveUp = if (index > 0) ({ onMoveTrackInPlaylist(openPl.id, index, index - 1) }) else null,
                                    onMoveDown = if (index < openPl.tracks.lastIndex) ({ onMoveTrackInPlaylist(openPl.id, index, index + 1) }) else null,
                                    onRemoveFromPlaylist = {
                                        onRemoveTrackFromPlaylist(openPl.id, track)
                                        Toast.makeText(ctx, "Đã bỏ \"${track.title}\" khỏi ${openPl.name}", Toast.LENGTH_SHORT).show()
                                    },
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("${str.playlists} (${library.playlists.size})", color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showNewPlaylistDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tạo mới", color = OledColors.Accent, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (library.playlists.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("Bấm 'Tạo mới' hoặc thêm từ trình phát để tạo danh sách phát!", color = OledColors.TextSecondary, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = bottomInset),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            itemsIndexed(library.playlists, key = { _, pl -> "pl:${pl.id}" }) { idx, pl ->
                                val thumbs = pl.tracks.mapNotNull { it.highResThumb(200) }.distinct()
                                val pastel = Color(SPOTIFY_RADIO_PASTELS[idx % SPOTIFY_RADIO_PASTELS.size])
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .glassSurface(cornerRadius = 14.dp)
                                        .clickable { selectedPlaylistId = pl.id }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    SpotifyRadioCover(
                                        title = pl.name,
                                        badge = "MIX",
                                        pastelColor = pastel,
                                        centerThumb = thumbs.getOrNull(0),
                                        leftThumb = thumbs.getOrNull(1) ?: thumbs.getOrNull(0),
                                        rightThumb = thumbs.getOrNull(2) ?: thumbs.getOrNull(0),
                                        size = 58.dp,
                                        cornerRadius = 8.dp,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pl.name, color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${pl.tracks.size}/${LibraryStore.MAX_PLAYLIST_TRACKS} bài hát", color = OledColors.TextSecondary, fontSize = 12.sp, maxLines = 1)
                                    }
                                    if (pl.tracks.isNotEmpty()) {
                                        IconButton(onClick = { onPlay(pl.tracks.first(), pl.tracks, QueueOrigin.PLAYLIST, pl.name) }) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Phát", tint = OledColors.Accent, modifier = Modifier.size(22.dp))
                                        }
                                        IconButton(onClick = { onSharePlaylist("danh sách phát", pl.name, "${pl.tracks.size} bài", pl.tracks) }) {
                                            Icon(Icons.Rounded.Share, contentDescription = "Chia sẻ", tint = OledColors.TextSecondary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xoá", tint = OledColors.TextSecondary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            LibraryFilter.LOCAL -> {
                if (!hasLocalPermission) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .glassSurface(cornerRadius = 16.dp, elevated = true, showBorderInDefault = false),
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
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
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = onRefreshLocal) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Quét lại", color = OledColors.Accent, fontSize = 12.sp)
                        }
                    }
                }
                LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = bottomInset)) {
                    items(localTracks, key = { "lib_loc:${it.id}" }) { track ->
                        TrackRow(
                            track = track,
                            isActive = track.id == activeTrackId,
                            isLiked = track.id in library.likedIds,
                            playCount = library.playCountOf(track.id),
                            onClick = { onPlay(track, localTracks, QueueOrigin.PLAYLIST, str.onDevice) },
                            onToggleLike = { onToggleLike(track) },
                            onDislike = { onDislike(track) },
                        )
                    }
                }
            }

            LibraryFilter.SHOWCASE -> {
                VinylShowcaseGallery(
                    entries = showcaseEntries,
                    activeTrackId = activeTrackId,
                    bottomInset = bottomInset,
                    onPlay = { t, list -> onPlay(t, list, QueueOrigin.PLAYLIST, "Phòng trưng bày đĩa nhạc") },
                )
            }

            LibraryFilter.COLLECTIONS -> {
                val autoMixKey = "__auto_top_50__"
                var selectedColUrl by rememberSaveable { mutableStateOf<String?>(autoMixKey) }
                var confirmDeleteCol by remember { mutableStateOf<LinkedCollection?>(null) }
                var showDeleteColPicker by remember { mutableStateOf(false) }
                if (selectedColUrl != null && selectedColUrl != autoMixKey && library.linkedCollections.none { it.sourceUrl == selectedColUrl }) {
                    selectedColUrl = autoMixKey
                }
                val isAutoTopSelected = selectedColUrl == autoMixKey
                val activeCol = if (isAutoTopSelected) null else library.linkedCollections.firstOrNull { it.sourceUrl == selectedColUrl }
                val autoMixTracks = remember(autoTopMix) { autoTopMix.map { it.track } }
                val colTracks = remember(isAutoTopSelected, autoMixTracks, library.linkedCollections, activeCol, library.dislikedIds) {
                    if (isAutoTopSelected) autoMixTracks
                    else {
                        val base = activeCol?.tracks ?: library.linkedCollections.flatMap { it.tracks }.distinctBy { it.id }
                        base.filterNot { it.id in library.dislikedIds }
                    }
                }
                val colQueueLabel = when {
                    isAutoTopSelected -> "Top 50 Nghe Nhiều"
                    activeCol != null -> activeCol.title
                    else -> "Tuyển tập"
                }

                confirmDeleteCol?.let { target ->
                    AlertDialog(
                        onDismissRequest = { confirmDeleteCol = null },
                        containerColor = OledColors.SurfaceElevated,
                        title = { Text("Xoá tuyển tập?", color = OledColors.TextPrimary, fontWeight = FontWeight.Bold) },
                        text = {
                            Text(
                                "Xoá tuyển tập \"${target.title}\" (${target.tracks.size} bài) khỏi Thư viện? Bạn có thể liên kết nhập lại bất cứ lúc nào.",
                                color = OledColors.TextSecondary,
                                fontSize = 13.sp,
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                onDeleteCollection(target.sourceUrl)
                                if (selectedColUrl == target.sourceUrl) selectedColUrl = null
                                Toast.makeText(ctx, "Đã xoá tuyển tập \"${target.title}\"", Toast.LENGTH_SHORT).show()
                                confirmDeleteCol = null
                            }) {
                                Text("Xoá", color = Color(0xFFFF6B6B), fontWeight = FontWeight.ExtraBold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { confirmDeleteCol = null }) {
                                Text("Huỷ", color = OledColors.TextSecondary)
                            }
                        },
                    )
                }

                if (showDeleteColPicker) {
                    AlertDialog(
                        onDismissRequest = { showDeleteColPicker = false },
                        containerColor = OledColors.SurfaceElevated,
                        title = { Text("Chọn tuyển tập muốn xoá", color = OledColors.TextPrimary, fontWeight = FontWeight.Bold) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                library.linkedCollections.forEach { col ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.06f))
                                            .clickable {
                                                showDeleteColPicker = false
                                                confirmDeleteCol = col
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(col.title, color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${col.platform} · ${col.tracks.size} bài", color = OledColors.TextSecondary, fontSize = 11.sp)
                                        }
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xoá", tint = Color(0xFFFF6B6B), modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showDeleteColPicker = false }) {
                                Text("Đóng", color = OledColors.Accent, fontWeight = FontWeight.Bold)
                            }
                        },
                    )
                }
                if (library.linkedCollections.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item(key = "col_auto_50") {
                            FilterChip(
                                selected = isAutoTopSelected,
                                onClick = { selectedColUrl = autoMixKey },
                                label = { Text("Top 50 (${autoTopMix.size})", fontSize = 12.sp, fontWeight = if (isAutoTopSelected) FontWeight.SemiBold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OledColors.TextPrimary,
                                    selectedLabelColor = Color.Black,
                                    containerColor = OledColors.SurfaceElevated,
                                    labelColor = OledColors.TextSecondary,
                                ),
                                border = null,
                            )
                        }
                        item(key = "col_all") {
                            FilterChip(
                                selected = !isAutoTopSelected && activeCol == null,
                                onClick = { selectedColUrl = null },
                                label = { Text("Tất cả liên kết (${library.linkedCollections.size})", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OledColors.TextPrimary,
                                    selectedLabelColor = Color.Black,
                                    containerColor = OledColors.SurfaceElevated,
                                    labelColor = OledColors.TextSecondary,
                                ),
                                border = null,
                            )
                        }
                        items(library.linkedCollections, key = { "col_chip:${it.sourceUrl}" }) { col ->
                            val sel = col.sourceUrl == selectedColUrl
                            FilterChip(
                                selected = sel,
                                onClick = { selectedColUrl = col.sourceUrl },
                                label = { Text("${col.title} (${col.tracks.size})", fontSize = 12.sp, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OledColors.TextPrimary,
                                    selectedLabelColor = Color.Black,
                                    containerColor = OledColors.SurfaceElevated,
                                    labelColor = OledColors.TextSecondary,
                                ),
                                border = null,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val heading = when {
                        isAutoTopSelected -> "Top 50 Nghe Nhiều (${autoTopMix.size}/${LibraryStore.AUTO_TOP_MIX_LIMIT})"
                        activeCol != null -> "${activeCol.title} (${colTracks.size}/${LibraryStore.MAX_COLLECTION_TRACKS})"
                        else -> "Tất cả tuyển tập (${colTracks.size} bài)"
                    }
                    val subHeading = if (isAutoTopSelected) {
                        "Tự động xếp hạng theo tần suất & thời lượng nghe của bạn"
                    } else {
                        "Bấm ✕ trên bài để bỏ nhạc · Thùng rác để xoá tuyển tập"
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(heading, color = OledColors.Accent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(subHeading, color = OledColors.TextSecondary, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (colTracks.isNotEmpty()) {
                        IconButton(onClick = { onPlay(colTracks.first(), colTracks, QueueOrigin.ALBUM, colQueueLabel) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Phát tất cả", tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { val shuf = colTracks.shuffled(); onPlay(shuf.first(), shuf, QueueOrigin.ALBUM, colQueueLabel) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = "Trộn bài", tint = OledColors.TextPrimary, modifier = Modifier.size(18.dp))
                        }
                        TextButton(
                            onClick = { onSharePlaylist("tuyển tập", colQueueLabel, "${colTracks.size} bài", colTracks) },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        ) {
                            Text("Chia sẻ", color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                    if (!isAutoTopSelected && library.linkedCollections.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                when {
                                    activeCol != null -> confirmDeleteCol = activeCol
                                    library.linkedCollections.size == 1 -> confirmDeleteCol = library.linkedCollections.first()
                                    else -> showDeleteColPicker = true
                                }
                            },
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xoá tuyển tập", tint = Color(0xFFFF6B6B), modifier = Modifier.size(19.dp))
                        }
                    }
                }
                if (isAutoTopSelected) {
                    if (autoTopMix.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("Nghe vài bài hát để hệ thống tự xếp Tuyển tập Top 50 của bạn!", color = OledColors.TextSecondary, fontSize = 13.5.sp)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = bottomInset)) {
                            items(autoTopMix, key = { "auto_top:${it.track.id}" }) { entry ->
                                val rankColor = when (entry.rank) {
                                    1 -> Color(0xFFFFD54F)
                                    2 -> Color(0xFFD0D7E2)
                                    3 -> Color(0xFFE09F67)
                                    else -> OledColors.TextSecondary
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(start = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "#${entry.rank}",
                                        color = rankColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.width(30.dp),
                                    )
                                    Box(modifier = Modifier.weight(1f)) {
                                        TrackRow(
                                            track = entry.track,
                                            isActive = entry.track.id == activeTrackId,
                                            isLiked = entry.track.id in library.likedIds,
                                            playCount = entry.playCount,
                                            onClick = { onPlay(entry.track, autoMixTracks, QueueOrigin.ALBUM, colQueueLabel) },
                                            onToggleLike = { onToggleLike(entry.track) },
                                            onDislike = { onDislike(entry.track) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = bottomInset)) {
                        items(colTracks, key = { "lib_col:${activeCol?.sourceUrl ?: "all"}:${it.id}" }) { track ->
                            TrackRow(
                                track = track,
                                isActive = track.id == activeTrackId,
                                isLiked = track.id in library.likedIds,
                                playCount = library.playCountOf(track.id),
                                onClick = { onPlay(track, colTracks, QueueOrigin.ALBUM, colQueueLabel) },
                                onToggleLike = { onToggleLike(track) },
                                onDislike = null,
                                onRemoveFromPlaylist = {
                                    onRemoveTrackFromCollection(activeCol?.sourceUrl, track)
                                    Toast.makeText(ctx, "Đã bỏ \"${track.title}\" khỏi tuyển tập", Toast.LENGTH_SHORT).show()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun moodIconFor(key: String): ImageVector = when (key) {
    "night" -> Icons.Rounded.NightsStay
    "rain" -> Icons.Rounded.WaterDrop
    "game" -> Icons.Rounded.SportsEsports
    "love" -> Icons.Rounded.Favorite
    "focus" -> Icons.Rounded.Headphones
    "party" -> Icons.Rounded.Celebration
    "wave" -> Icons.Rounded.Waves
    "cloud" -> Icons.Rounded.Cloud
    "vpop" -> Icons.Rounded.Star
    "hiphop" -> Icons.Rounded.GraphicEq
    "kpop" -> Icons.Rounded.Album
    "indie" -> Icons.Rounded.MusicNote
    else -> Icons.Rounded.MusicNote
}

@Composable
private fun MoodCardGrid(
    cards: List<MoodCard>,
    onPick: (MoodCard) -> Unit,
) {
    val cols = if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) 4 else 2
    val isClassicMood = LocalUiStyle.current == UiStyle.CLASSIC
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        cards.chunked(cols).forEach { rowCards ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowCards.forEach { card ->
                    if (isClassicMood) {
                        val base = Color(card.colorHex)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Brush.linearGradient(listOf(base, lerp(base, Color.Black, 0.35f))))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(15.dp))
                                .clickable { onPick(card) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(34.dp)
                                    .rotate(14f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(moodIconFor(card.iconKey), contentDescription = null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(18.dp))
                            }
                            Text(card.title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.align(Alignment.CenterStart).padding(end = 36.dp))
                        }
                    } else {
                        val accentBar = lerp(Color(card.colorHex), Color.White, 0.35f)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .glassSurface(cornerRadius = 12.dp, elevated = false)
                                .clickable { onPick(card) }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(accentBar),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = card.title,
                                color = OledColors.TextPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                repeat(cols - rowCards.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ClassicLibBento(
    label: String,
    count: Int,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) OledColors.SurfaceElevated else OledColors.Surface)
            .border(if (active) 1.2.dp else 1.dp, if (active) OledColors.Accent.copy(alpha = 0.7f) else OledColors.Divider, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 9.dp),
    ) {
        Text(label, color = OledColors.TextSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(count.toString(), color = if (active) OledColors.Accent else OledColors.TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = OledColors.TextPrimary,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
    )
}

internal fun isIgnoringBatteryOpt(ctx: Context): Boolean = runCatching {
    val pm = ctx.getSystemService(Context.POWER_SERVICE) as? PowerManager
    pm?.isIgnoringBatteryOptimizations(ctx.packageName) == true
}.getOrDefault(false)

internal fun requestBatteryExemptionOneTap(ctx: Context) {
    val pkgUri = Uri.parse("package:${ctx.packageName}")
    val intents = listOf(
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkgUri),
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri),
    )
    for (intent in intents) {
        if (runCatching { ctx.startActivity(intent); true }.getOrDefault(false)) break
    }
}

internal fun launchOemBackgroundSettings(ctx: Context) {
    val pkgUri = Uri.parse("package:${ctx.packageName}")
    val oemComponents = listOf(
        ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
        ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"),
        ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
        ComponentName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity"),
        ComponentName("com.oplus.safecenter", "com.oplus.safecenter.startupapp.StartupAppListActivity"),
        ComponentName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity"),
    )
    for (comp in oemComponents) {
        val intent = Intent().setComponent(comp).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { ctx.startActivity(intent); true }.getOrDefault(false)) return
    }
    requestBatteryExemptionOneTap(ctx)
    runCatching { ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri)) }
}

@Composable
private fun ScreenOffBatteryGuardBanner(isPlaying: Boolean) {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val prefs = remember(ctx) { ctx.getSharedPreferences("tecymisut_bg_guard_v1", Context.MODE_PRIVATE) }
    var dismissed by remember { mutableStateOf(prefs.getBoolean("banner_dismissed", false)) }
    var exempt by remember { mutableStateOf(isIgnoringBatteryOpt(ctx)) }

    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                exempt = isIgnoringBatteryOpt(ctx)
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    if (!isPlaying || exempt || dismissed) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF151922))
            .border(1.dp, Color(0x44F59E0B), RoundedCornerShape(12.dp))
            .clickable { requestBatteryExemptionOneTap(ctx) }
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Chống tắt nhạc khi khóa màn hình",
            color = OledColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Bật 1 chạm",
            color = Color.Black,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .background(Color(0xFFF59E0B))
                .padding(horizontal = 9.dp, vertical = 3.dp),
        )
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Ẩn",
            tint = OledColors.TextSecondary,
            modifier = Modifier
                .size(18.dp)
                .clickable {
                    dismissed = true
                    prefs.edit().putBoolean("banner_dismissed", true).apply()
                },
        )
    }
}

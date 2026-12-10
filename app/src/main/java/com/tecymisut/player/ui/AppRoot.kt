package com.tecymisut.player.ui

import android.content.res.Configuration
import android.net.Uri
import android.webkit.CookieManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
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
import androidx.compose.ui.platform.LocalConfiguration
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
import com.tecymisut.player.data.PinVerifyResult
import com.tecymisut.player.data.YouTubeWatchSync
import com.tecymisut.player.data.SecurityManager
import com.tecymisut.player.data.SocialClient
import com.tecymisut.player.data.SupabaseSync
import com.tecymisut.player.data.TecymisutMessagingService
import com.tecymisut.player.model.AlbumItem
import com.tecymisut.player.model.ClockStyle
import com.tecymisut.player.model.CommunityUpload
import com.tecymisut.player.model.FriendEntry
import com.tecymisut.player.model.GENRE_QUERIES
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
    LIBRARY(Icons.Rounded.LibraryMusic),
    PROFILE(Icons.Rounded.Person),
}

private enum class LibraryFilter {
    LIKED,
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
    val library by libraryStore.state.collectAsStateWithLifecycle()
    val cloud by supabaseSync.state.collectAsStateWithLifecycle()
    val updateState by appUpdater.state.collectAsStateWithLifecycle()
    val ytSyncState by youTubeWatchSync.state.collectAsStateWithLifecycle()
    var showYouTubeLogin by remember { mutableStateOf(false) }
    var showSpotifyLogin by remember { mutableStateOf(false) }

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
        library.profile.selectedTitleId,
        library.profile.profileUpdatedAtMs,
        library.profile.nameUpdatedAtMs,
        library.profile.economy,
        library.listenEvents.size,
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
                titleId = validTitleId,
                totalSeconds = allRecap.totalSeconds.toLong(),
                monthSeconds = monthRecap.totalSeconds.toLong(),
                totalPlays = allRecap.totalPlays,
                topTracks = allRecap.topTracks.take(3),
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

    var currentTab by rememberSaveable { mutableStateOf(NavTab.HOME) }
    var libraryFilter by rememberSaveable { mutableStateOf(LibraryFilter.LIKED) }
    var playerExpanded by rememberSaveable { mutableStateOf(false) }
    var recapOpen by rememberSaveable { mutableStateOf(false) }
    var leaderboardOpen by rememberSaveable { mutableStateOf(false) }
    var editingGenres by rememberSaveable { mutableStateOf(false) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var communityOpen by rememberSaveable { mutableStateOf(false) }
    var friendsOpen by rememberSaveable { mutableStateOf(false) }
    var customizeOpen by rememberSaveable { mutableStateOf(false) }
    var customizeInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var questsOpen by rememberSaveable { mutableStateOf(false) }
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
    var searchScope by rememberSaveable { mutableStateOf(SearchScope.ALL) }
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

    val scope = rememberCoroutineScope()

    fun toggleLikeSynced(t: Track) {
        libraryStore.toggleLike(t)
        playerController.syncNotificationButtons()
    }

    fun loadHome() {
        scope.launch {
            homeLoading = true
            homeError = null
            try {
                coroutineScope {
                    val feedJob = async { InnerTubeClient.loadHomeFeed() }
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

    fun loadGenreMix(genres: List<String>) {
        if (genres.isEmpty()) {
            genreSections = emptyList()
            genreLoading = false
            return
        }
        scope.launch {
            genreLoading = true
            try {
                // Tải đầy đủ TẤT CẢ thể loại người dùng đã chọn, mỗi thể loại gộp tối đa 3 cụm tìm kiếm (mở rộng tới 28 bài)
                val built = coroutineScope {
                    genres.map { pick ->
                        async {
                            val queries = (GENRE_QUERIES[pick] ?: listOf("$pick nhạc Việt", "$pick top songs", "$pick hits")).take(3)
                            val batches = queries.mapIndexed { idx, q ->
                                async {
                                    runCatching { InnerTubeClient.searchSongs(q, extended = idx == 0) }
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
                            }.distinctBy { it.id }.take(28)
                            if (merged.isNotEmpty()) HomeSection(title = "Đề xuất · $pick", tracks = merged) else null
                        }
                    }.awaitAll().filterNotNull()
                }
                genreSections = built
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

    LaunchedEffect(Unit) { loadHome() }
    LaunchedEffect(library.profile.selectedGenres) {
        loadGenreMix(library.profile.selectedGenres)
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
                    if (startupUpdate.releaseNotes.isNotBlank()) {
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
                                text = startupUpdate.releaseNotes
                                    .replace(Regex("(?m)^#+\\s*"), "")
                                    .replace("**", ""),
                                color = OledColors.TextPrimary.copy(alpha = 0.9f),
                                fontSize = 11.5.sp,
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

    // Hộp thoại "Có gì mới" hiện 1 lần ngay sau khi mở phiên bản mới cài đặt
    if (updateState.showWhatsNewDialog && !(startupUpdate != null && updateState.showStartupDialog)) {
        WhatsNewDialog(
            versionName = updateState.currentVersion,
            onDismiss = { appUpdater.dismissWhatsNew() },
            onExploreNow = {
                appUpdater.dismissWhatsNew()
                currentTab = NavTab.PROFILE
                storeOpen = true
            },
        )
    }

    BackHandler(
        enabled = storeOpen || questsOpen || customizeOpen || artistPageName != null || audioLabOpen || editingGenres || recapOpen || leaderboardOpen || settingsOpen || communityOpen || friendsOpen || playerExpanded
    ) {
        when {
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
            playerExpanded -> playerExpanded = false
        }
    }

    val uiStyle = library.profile.uiStyle
    val lowSpec = library.profile.lowSpecMode
    val isGlass = uiStyle == UiStyle.LIQUID_GLASS
    val strings = remember(library.profile.language) { stringsFor(library.profile.language) }
    val activeAccent = if (playback.currentTrack != null) playback.accentTint else Color(0xFF173D32)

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

    // Khi người dùng đã chọn thể loại gu nhạc: CHỈ đề xuất đúng các thể loại đã chọn (không trộn feed linh tinh)
    val visibleSections = remember(genreSections, homeSections, library.profile.selectedGenres, library.dislikedIds) {
        val source = if (library.profile.selectedGenres.isNotEmpty()) genreSections else homeSections
        source.mapNotNull { sec ->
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

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentBottomInset = (if (playback.currentTrack != null) 144.dp else 82.dp) + navBarBottom + (if (quickTargetPlaylist != null) 56.dp else 0.dp)

    CompositionLocalProvider(
        LocalUiStyle provides uiStyle,
        LocalLowSpecMode provides lowSpec,
        LocalStrings provides strings,
        LocalAppLanguage provides library.profile.language,
        LocalQuickPlaylist provides quickPlaylistController,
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
            // Quầng màu nền bằng pure radialGradient (bỏ hẳn GPU blur 64dp để máy yếu cuộn 60fps không giật!)
            if (isGlass && !lowSpec) {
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
            } else if (!lowSpec) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(Brush.verticalGradient(listOf(topGlow, Color.Transparent)))
                )
            }

            Row(modifier = Modifier.fillMaxSize()) {
                if (isLandscape) {
                    LandscapeNavRail(
                        current = currentTab,
                        accentTint = activeAccent,
                        onSelect = { currentTab = it },
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    if (lowSpec) {
                        fadeIn(tween(90)) togetherWith fadeOut(tween(70))
                    } else {
                        val forward = targetState.ordinal >= initialState.ordinal
                        val enterSlide = slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { if (forward) it / 12 else -it / 12 }
                        val exitSlide = slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { if (forward) -it / 14 else it / 14 }
                        (enterSlide + fadeIn(tween(190))) togetherWith (exitSlide + fadeOut(tween(140)))
                    }
                },
                label = "tabTransition",
                modifier = Modifier.fillMaxSize(),
            ) { tab ->
                when (tab) {
                    NavTab.HOME -> {
                        val topTracks = remember(library.listenEvents) {
                            LibraryStore.buildRecap(library.listenEvents, RecapPeriod.ALL).topTracks.take(5)
                        }
                        val fullHistory = remember(library.recent, library.listenEvents, library.dislikedIds) {
                            LibraryStore.buildFullHistory(library)
                        }
                        val autoTopMix = remember(library.listenEvents, library.recent, library.liked, library.dislikedIds) {
                            LibraryStore.buildAutoTopMix(library)
                        }
                        HomeScreen(
                            profileName = library.profile.name,
                            avatarPath = library.profile.avatarPath,
                            linkedCollections = library.linkedCollections,
                            autoTopMix = autoTopMix,
                            playback = playback,
                            sections = visibleSections,
                            selectedGenres = library.profile.selectedGenres,
                            communityTrending = communityTrending,
                            loading = if (library.profile.selectedGenres.isNotEmpty()) genreLoading else homeLoading,
                            error = homeError,
                            likedTracks = library.liked,
                            recent = fullHistory,
                            topTracks = topTracks,
                            localTracks = visibleLocal,
                            activeTrackId = playback.currentTrack?.id,
                            likedIds = library.likedIds,
                            playCountOf = library::playCountOf,
                            bottomInset = effectiveBottomInset,
                            onOpenProfile = { currentTab = NavTab.PROFILE },
                            onOpenHistory = {
                                libraryFilter = LibraryFilter.HISTORY
                                currentTab = NavTab.LIBRARY
                            },
                            onOpenAutoTopMix = {
                                libraryFilter = LibraryFilter.COLLECTIONS
                                currentTab = NavTab.LIBRARY
                            },
                            onEditGenres = { editingGenres = true },
                            onOpenPlayer = { if (playback.currentTrack != null) playerExpanded = true },
                            onOpenCommunity = { communityOpen = true },
                            onTogglePlay = { playerController.togglePlayPause() },
                            onRefresh = {
                                loadHome()
                                loadGenreMix(library.profile.selectedGenres)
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

                    NavTab.LIBRARY -> LibraryScreen(
                        library = library,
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
                        onRemoveTrackFromCollection = { srcUrl, tr ->
                            libraryStore.removeTrackFromCollection(srcUrl, tr.id)
                            playerController.removeTrackFromActiveQueue(tr.id)
                        },
                        onDeleteCollection = { srcUrl ->
                            libraryStore.removeLinkedCollection(srcUrl)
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
                        onOpenNowPlaying = { playerExpanded = true },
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
                        onSignInGoogle = onSignInGoogle,
                        onSyncNow = { supabaseSync.syncNow() },
                        onSignOut = { supabaseSync.signOut(globalAllDevices = false) },
                        onOpenAdmin = { if (AdminAccess.isAdminEmail(cloud.session?.email)) adminPanelOpen = true },
                        bottomInset = effectiveBottomInset,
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
                MiniPlayerBar(
                    playback = playback,
                    progress = progress,
                    onOpenFull = { playerExpanded = true },
                    onTogglePlay = { playerController.togglePlayPause() },
                    onNext = { playerController.next() },
                )
                if (!isLandscape) {
                    BottomNavBar(
                        current = currentTab,
                        accentTint = activeAccent,
                        onSelect = { currentTab = it },
                    )
                } else {
                    Spacer(Modifier.height(6.dp))
                }
            }
                }
            }

            // Màn Cài đặt (Ngôn ngữ, Máy yếu, Đồng hồ, Thông báo & Dynamic Island, Liên kết nhạc thật, Sao lưu, PIN, Nhạc ẩn)
            AnimatedVisibility(
                visible = settingsOpen,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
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
                    onToggleSmoothEndFade = { libraryStore.updateSmoothEndFade(it) },
                    onOpenLinkPlatform = { plat -> linkingPlatform = plat },
                    onOpenAudioLab = { audioLabOpen = true },
                    onRestoreDisliked = { libraryStore.toggleDislike(it) },
                    onSyncNow = { supabaseSync.syncNow() },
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

            // Màn Recap theo tháng / năm
            AnimatedVisibility(
                visible = recapOpen,
                enter = if (lowSpec) fadeIn(tween(110)) else slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(180)),
                exit = if (lowSpec) fadeOut(tween(90)) else slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(140)),
            ) {
                RecapScreen(
                    library = library,
                    onBack = { recapOpen = false },
                    onPlayTrack = { t, list ->
                        val resolvedList = list.map { item -> localTracks.firstOrNull { it.id == item.id } ?: item }
                        val resolved = resolvedList.firstOrNull { it.id == t.id } ?: (localTracks.firstOrNull { it.id == t.id } ?: t)
                        playerController.playTrack(resolved, resolvedList, QueueOrigin.PLAYLIST, "Recap Top")
                        recapOpen = false
                    },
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

            // Màn hình Player toàn màn (đĩa nhạc xoay + công cụ gom 1 nút Liquid + lyrics canh giữa quét sáng ngang + chỉnh ms)
            AnimatedVisibility(
                visible = playerExpanded && playback.currentTrack != null,
                enter = if (lowSpec) fadeIn(tween(120)) else slideInVertically(tween(250, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(190)),
                exit = if (lowSpec) fadeOut(tween(100)) else slideOutVertically(tween(200, easing = FastOutSlowInEasing)) { it / 2 } + fadeOut(tween(150)),
            ) {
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
                    playCountOf = library::playCountOf,
                    onDismiss = { playerExpanded = false },
                    onTogglePlay = { playerController.togglePlayPause() },
                    onNext = { playerController.next() },
                    onPrev = { playerController.previous() },
                    onSeek = { playerController.seekTo(it) },
                    onToggleShuffle = { playerController.toggleShuffle() },
                    onCycleRepeat = { playerController.cycleRepeatMode() },
                    onToggleLike = ::toggleLikeSynced,
                    onDislike = { playerController.dislikeTrack(it) },
                    onSelectQueueIndex = { playerController.playAtIndex(it) },
                    onSetSleepTimer = { playerController.setSleepTimerMinutes(it) },
                    onToggleVinylMode = { libraryStore.toggleVinylMode() },
                    onChangeLyricsOffset = { playerController.setTrackLyricsOffsetMs(it) },
                    onCycleLyricsVersion = { playerController.cycleLyricsVersion() },
                    onOpenReview = { reviewTrack = it },
                    onOpenShare = { t -> shareTarget = SharePayload("bài hát", t.title, t.artist, listOf(t)) },
                    onAddToPlaylist = { addToPlaylistTrack = it },
                    onOpenArtist = { artist ->
                        playerExpanded = false
                        artistPageName = artist
                    },
                    onOpenAudioLab = { audioLabOpen = true },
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
 * Thanh công cụ dưới cùng với chỉ báo trượt ngang mượt (spring slide) khi chuyển qua lại giữa các tab!
 */
@Composable
private fun BottomNavBar(
    current: NavTab,
    accentTint: Color,
    onSelect: (NavTab) -> Unit,
) {
    val isGlass = LocalUiStyle.current == UiStyle.LIQUID_GLASS
    val lowSpec = LocalLowSpecMode.current
    val str = LocalStrings.current
    val tabs = NavTab.entries
    fun tabLabel(tab: NavTab): String = when (tab) {
        NavTab.HOME -> str.tabHome
        NavTab.SEARCH -> str.tabSearch
        NavTab.LIBRARY -> str.tabLibrary
        NavTab.PROFILE -> str.tabProfile
    }

    val containerMod = if (isGlass) {
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .glassSurface(cornerRadius = 26.dp, elevated = true, tint = accentTint)
    } else {
        Modifier
            .fillMaxWidth()
            .background(Color(0xF209090C))
            .navigationBarsPadding()
    }

    Box(modifier = containerMod) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
        ) {
            val slotWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * current.ordinal,
                animationSpec = if (lowSpec) tween(160) else spring(dampingRatio = 0.78f, stiffness = 420f),
                label = "navSlide",
            )
            // Viên thuốc chỉ báo trượt ngang mượt qua từng mục khi đổi tab
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .height(52.dp)
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (isGlass) Color.White.copy(alpha = 0.18f)
                        else OledColors.Accent.copy(alpha = 0.16f)
                    )
                    .border(
                        width = 0.8.dp,
                        color = if (isGlass) Color.White.copy(alpha = 0.30f) else OledColors.Accent.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(18.dp),
                    )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val selected = tab == current
                    val label = tabLabel(tab)
                    val tint = when {
                        selected && isGlass -> Color.White
                        selected -> OledColors.Accent
                        isGlass -> Color.White.copy(alpha = 0.65f)
                        else -> OledColors.TextSecondary
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelect(tab) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(tab.icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            color = tint,
                            fontSize = 10.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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

/**
 * Thanh điều hướng dọc gọn gàng bên trái khi xoay ngang màn hình,
 * nhường toàn bộ chiều cao cho nội dung Trang chủ / Thư viện / Tìm kiếm / Hồ sơ.
 */
@Composable
private fun LandscapeNavRail(
    current: NavTab,
    accentTint: Color,
    onSelect: (NavTab) -> Unit,
) {
    val isGlass = LocalUiStyle.current == UiStyle.LIQUID_GLASS
    val str = LocalStrings.current
    val tabs = NavTab.entries
    fun tabLabel(tab: NavTab): String = when (tab) {
        NavTab.HOME -> str.tabHome
        NavTab.SEARCH -> str.tabSearch
        NavTab.LIBRARY -> str.tabLibrary
        NavTab.PROFILE -> str.tabProfile
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp)
            .width(74.dp)
            .let { m ->
                if (isGlass) m.glassSurface(cornerRadius = 24.dp, elevated = true, tint = accentTint)
                else m.clip(RoundedCornerShape(24.dp)).background(Color(0xF209090C)).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            }
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        tabs.forEach { tab ->
            val selected = tab == current
            val label = tabLabel(tab)
            val tint = when {
                selected && isGlass -> Color.White
                selected -> OledColors.Accent
                isGlass -> Color.White.copy(alpha = 0.65f)
                else -> OledColors.TextSecondary
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .let { m ->
                        if (selected) {
                            m.background(if (isGlass) Color.White.copy(alpha = 0.18f) else OledColors.Accent.copy(alpha = 0.16f))
                                .border(0.8.dp, if (isGlass) Color.White.copy(alpha = 0.28f) else OledColors.Accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        } else m
                    }
                    .clickable { onSelect(tab) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(tab.icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
                Spacer(Modifier.height(3.dp))
                Text(
                    text = label,
                    color = tint,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomInset),
    ) {
        item(key = "hero_header") {
            if (isLandscape) {
                // Giao diện Trang chủ nằm ngang gọn đẹp: thẻ Hero ngang 2 cột (Ảnh vuông bên trái · Chào hỏi + Phát nhạc bên phải)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp)
                        .height(if (heroTrack != null) 168.dp else 72.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0x66121A24))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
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
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0f to Color(0xCC090E15),
                                        0.45f to Color(0xD90A1018),
                                        1f to Color(0xB3090E15),
                                    )
                                )
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        if (heroTrack != null) {
                            CoverArt(
                                url = heroTrack.highResThumb(360),
                                size = 132.dp,
                                cornerRadius = 16.dp,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = greeting,
                                        color = OledColors.TextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${str.helloUser} $profileName",
                                        color = Color.White.copy(alpha = 0.72f),
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                val homeQuick = LocalQuickPlaylist.current
                                IconButton(onClick = { homeQuick?.onOpenPicker?.invoke(null) }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        imageVector = if (homeQuick?.targetPlaylist != null) Icons.Rounded.PlaylistAddCheck else Icons.Rounded.PlaylistAdd,
                                        contentDescription = "Thêm playlist nhanh",
                                        tint = if (homeQuick?.targetPlaylist != null) OledColors.Accent else OledColors.TextPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                IconButton(onClick = onOpenCommunity, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Rounded.CloudUpload, contentDescription = str.communityMusic, tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = onRefresh, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = OledColors.TextPrimary, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(4.dp))
                                AvatarCircle(
                                    avatarPath = avatarPath,
                                    name = profileName,
                                    size = 34.dp,
                                    onClick = onOpenProfile,
                                )
                            }

                            if (heroTrack != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                        Text(
                                            text = if (heroIsCurrent) str.nowPlaying else str.recommendedForYou,
                                            color = OledColors.Accent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = "${heroTrack.title} · ${heroTrack.artist}",
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(OledColors.Accent)
                                            .clickable {
                                                if (heroIsCurrent) onTogglePlay()
                                                else onPlay(heroTrack, sections.firstOrNull()?.tracks ?: listOf(heroTrack), QueueOrigin.AUTO_RADIO)
                                            }
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = if (heroIsCurrent && playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = when {
                                                heroIsCurrent && playback.isPlaying -> str.pause
                                                heroIsCurrent -> str.resume
                                                else -> str.playNow
                                            },
                                            color = Color.Black,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
            val isCompactHome = LocalCompactPhone.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (heroTrack != null) (if (isCompactHome) 252.dp else 284.dp) else 112.dp)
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
                            Text(
                                text = greeting,
                                color = OledColors.TextPrimary,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${str.helloUser} $profileName",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        val homeQuick = LocalQuickPlaylist.current
                        val topBtnSize = if (isCompactHome) 36.dp else 44.dp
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
                        AvatarCircle(
                            avatarPath = avatarPath,
                            name = profileName,
                            size = if (isCompactHome) 34.dp else 36.dp,
                            onClick = onOpenProfile,
                        )
                    }

                    if (heroTrack != null) {
                        Column {
                            Text(
                                text = if (heroIsCurrent) str.nowPlaying else str.recommendedForYou,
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
                                        else onPlay(heroTrack, sections.firstOrNull()?.tracks ?: listOf(heroTrack), QueueOrigin.AUTO_RADIO)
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
            }
        }

        // Phát gần đây + thẻ Đã thích
        if (likedTracks.isNotEmpty() || recent.isNotEmpty()) {
            item(key = "recent_head") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionHeader(str.recentlyPlayed)
                    if (recent.isNotEmpty()) {
                        TextButton(onClick = onOpenHistory) {
                            Text("Lịch sử (${recent.size})", color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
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
                                    .clickable { onPlay(likedTracks.first(), likedTracks, QueueOrigin.LIKED) },
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(126.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(Color(0xFF4D6B8A), Color(0xFF1A3A3A), Color(0xFF141824))))
                                        .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Favorite, contentDescription = str.likedSongs, tint = Color.White, modifier = Modifier.size(44.dp))
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(str.likedSongs, color = OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text("${likedTracks.size}", color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                    items(recent.take(20), key = { "rec:${it.id}" }) { track ->
                        QuickCard(
                            track = track,
                            isActive = track.id == activeTrackId,
                            playCount = playCountOf(track.id),
                            onClick = { onPlay(track, recent, QueueOrigin.PLAYLIST) },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        // Tuyển tập tự động Top 50 (kiểu YouTube Music Replay Mix) + các Tuyển tập đã liên kết
        if (autoTopMix.isNotEmpty() || linkedCollections.isNotEmpty()) {
            val totalCols = linkedCollections.size + if (autoTopMix.isNotEmpty()) 1 else 0
            item(key = "linked_collections_head") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionHeader("${str.collections} ($totalCols)")
                    TextButton(onClick = onOpenAutoTopMix) {
                        Text("Mở tuyển tập", color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            item(key = "linked_collections_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (autoTopMix.isNotEmpty()) {
                        item(key = "auto_top_50_card") {
                            val topCover = autoTopMix.firstOrNull()?.track?.highResThumb(260)
                            Column(
                                modifier = Modifier
                                    .width(142.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenAutoTopMix() },
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(142.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(Color(0xFF0E3B2E), Color(0xFF17253B), Color(0xFF121520))))
                                        .border(1.3.dp, OledColors.Accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                                ) {
                                    if (!topCover.isNullOrBlank()) {
                                        CoverArt(url = topCover, size = 142.dp, cornerRadius = 14.dp)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color.Black.copy(alpha = 0.15f), Color(0xCC06140F))
                                                    )
                                                )
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(OledColors.Accent)
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text("AUTO 50", color = Color.Black, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                                    }
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp),
                                    ) {
                                        Text("Top 50 của bạn", color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                        Text("Nghe nhiều nhất", color = OledColors.Accent, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text("Top 50 Nghe Nhiều", color = OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Tự động · ${autoTopMix.size} bài hát", color = OledColors.Accent, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                    items(linkedCollections, key = { "col_card:${it.sourceUrl}" }) { col ->
                        val cover = col.tracks.firstOrNull()?.highResThumb(260)
                        Column(
                            modifier = Modifier
                                .width(132.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = col.tracks.isNotEmpty()) {
                                    onPlay(col.tracks.first(), col.tracks, QueueOrigin.ALBUM)
                                },
                        ) {
                            CoverArt(url = cover, size = 132.dp, cornerRadius = 14.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(col.title, color = OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${col.tracks.size} bài hát", color = OledColors.Accent, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        // Đề xuất Nhạc cộng đồng & Beat nhiều lượt nghe nhất
        if (communityTrending.isNotEmpty()) {
            item(key = "comm_head") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionHeader("Nổi bật cộng đồng & Beat")
                    TextButton(onClick = onOpenCommunity) {
                        Text("Xem thêm", color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                Spacer(Modifier.height(10.dp))
            }
        }

        // Nghe nhiều nhất (Top 5 — phát khoá trong danh sách Top nghe nhiều, không nhảy bài lạ ngoài)
        if (topTracks.isNotEmpty()) {
            val topQueue = if (autoTopMix.isNotEmpty()) {
                autoTopMix.map { it.track }
            } else {
                topTracks.map { s ->
                    Track(
                        id = s.trackId,
                        title = s.title,
                        artist = s.artist,
                        thumbUrl = s.thumbUrl,
                        source = if (s.trackId.startsWith("local:")) TrackSource.LOCAL else TrackSource.YOUTUBE,
                    )
                }
            }
            item(key = "top_head") { SectionHeader(str.mostPlayed) }
            itemsIndexed(topTracks, key = { _, s -> "home_top:${s.trackId}" }) { idx, stat ->
                val asTrack = topQueue.firstOrNull { it.id == stat.trackId } ?: Track(
                    id = stat.trackId,
                    title = stat.title,
                    artist = stat.artist,
                    thumbUrl = stat.thumbUrl,
                    source = if (stat.trackId.startsWith("local:")) TrackSource.LOCAL else TrackSource.YOUTUBE,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlay(asTrack, topQueue, QueueOrigin.PLAYLIST) }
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
                            text = "${stat.artist} · ${stat.playCount} ${str.playsUnit}",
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
            .width(126.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                if (quickActive) quickPl!!.onQuickToggleTrack(track) else onClick()
            },
    ) {
        Box {
            CoverArt(url = track.highResThumb(260), size = 126.dp, cornerRadius = 14.dp)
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
    val isGlass = LocalUiStyle.current == UiStyle.LIQUID_GLASS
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
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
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

        if (query.isNotBlank() || onlineResults.isNotEmpty()) {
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
                                text = sc.label,
                                fontSize = 12.sp,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                            )
                        },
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
            Spacer(Modifier.height(4.dp))
        }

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
    onRemoveTrackFromCollection: (String?, Track) -> Unit,
    onDeleteCollection: (String) -> Unit,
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
            LibraryFilter.LIKED,
            LibraryFilter.HISTORY,
            LibraryFilter.COLLECTIONS,
            LibraryFilter.ARTISTS,
            LibraryFilter.ALBUMS,
            LibraryFilter.PLAYLISTS,
            LibraryFilter.LOCAL,
        )
    }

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
        LibraryFilter.LIKED -> str.likedSongs
        LibraryFilter.HISTORY -> "Lịch sử (${fullHistory.size})"
        LibraryFilter.COLLECTIONS -> str.collections
        LibraryFilter.ARTISTS -> str.artists
        LibraryFilter.ALBUMS -> str.albums
        LibraryFilter.PLAYLISTS -> str.playlists
        LibraryFilter.LOCAL -> str.onDevice
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        // Header Thư viện + Đồng hồ nhỏ có thể đổi Tròn ↔ Số
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(str.libraryTitle, color = OledColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "${library.liked.size} ${str.likedSongs.lowercase()} · ${artistGroups.size} ${str.artists.lowercase()} · ${library.playlists.size} ${str.playlists.lowercase()}",
                    color = OledColors.TextSecondary,
                    fontSize = 11.sp,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val libQuick = LocalQuickPlaylist.current
                IconButton(onClick = { libQuick?.onOpenPicker?.invoke(null) }) {
                    Icon(
                        imageVector = if (libQuick?.targetPlaylist != null) Icons.Rounded.PlaylistAddCheck else Icons.Rounded.PlaylistAdd,
                        contentDescription = "Thêm playlist nhanh",
                        tint = if (libQuick?.targetPlaylist != null) OledColors.Accent else OledColors.TextPrimary,
                    )
                }
                if (library.liked.isNotEmpty()) {
                    IconButton(onClick = { val shuf = library.liked.shuffled(); onPlay(shuf.first(), shuf, QueueOrigin.LIKED, "Bài hát yêu thích") }) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = OledColors.Accent)
                    }
                }
                MiniClockWidget(
                    style = library.profile.clockStyle,
                    onToggleStyle = onToggleClockStyle,
                )
            }
        }

        // Lưới Bento 2x2 gom gọn 4 mục chính: Yêu thích · Lịch sử nghe · Tuyển tập Top 50 · Danh sách phát
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LibraryBentoCard(str.likedSongs, library.liked.size, filter == LibraryFilter.LIKED, { onChangeFilter(LibraryFilter.LIKED); selectedArtist = null }, Modifier.weight(1f))
            LibraryBentoCard("Lịch sử nghe", fullHistory.size, filter == LibraryFilter.HISTORY, { onChangeFilter(LibraryFilter.HISTORY); selectedArtist = null }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LibraryBentoCard("Top 50 tự động", autoTopMix.size, filter == LibraryFilter.COLLECTIONS, { onChangeFilter(LibraryFilter.COLLECTIONS); selectedPlaylistId = null }, Modifier.weight(1f))
            LibraryBentoCard(str.playlists, library.playlists.size, filter == LibraryFilter.PLAYLISTS, { onChangeFilter(LibraryFilter.PLAYLISTS); selectedPlaylistId = null }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(availableFilters) { f ->
                val selected = f == filter
                FilterChip(
                    selected = selected,
                    onClick = { onChangeFilter(f); selectedArtist = null; selectedPlaylistId = null },
                    label = { Text(filterLabel(f), fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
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

        Spacer(Modifier.height(6.dp))

        when (filter) {
            LibraryFilter.LIKED -> {
                if (library.liked.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Chưa có bài yêu thích nào", color = OledColors.TextSecondary, fontSize = 14.sp)
                    }
                } else {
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
                            items(openPl.tracks, key = { "pl_${openPl.id}_${it.id}" }) { track ->
                                TrackRow(
                                    track = track,
                                    isActive = track.id == activeTrackId,
                                    isLiked = track.id in library.likedIds,
                                    playCount = library.playCountOf(track.id),
                                    onClick = { onPlay(track, openPl.tracks, QueueOrigin.PLAYLIST, openPl.name) },
                                    onToggleLike = { onToggleLike(track) },
                                    onDislike = null,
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
                            items(library.playlists, key = { "pl:${it.id}" }) { pl ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .glassSurface(cornerRadius = 16.dp)
                                        .clickable { selectedPlaylistId = pl.id }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(OledColors.Accent.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = OledColors.Accent)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pl.name, color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${pl.tracks.size}/${LibraryStore.MAX_PLAYLIST_TRACKS} bài hát · chạm để xem & bỏ chọn", color = OledColors.TextSecondary, fontSize = 12.sp, maxLines = 1)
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
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "col_auto_50") {
                        FilterChip(
                            selected = isAutoTopSelected,
                            onClick = { selectedColUrl = autoMixKey },
                            label = { Text("Top 50 Tự Động (${autoTopMix.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OledColors.Accent,
                                selectedLabelColor = Color.Black,
                                containerColor = OledColors.SurfaceElevated,
                                labelColor = OledColors.TextPrimary,
                            ),
                            border = null,
                        )
                    }
                    if (library.linkedCollections.isNotEmpty()) {
                        item(key = "col_all") {
                            FilterChip(
                                selected = !isAutoTopSelected && activeCol == null,
                                onClick = { selectedColUrl = null },
                                label = { Text("Tất cả liên kết (${library.linkedCollections.size})", fontSize = 12.sp) },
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
                    items(library.linkedCollections, key = { "col_chip:${it.sourceUrl}" }) { col ->
                        val sel = col.sourceUrl == selectedColUrl
                        FilterChip(
                            selected = sel,
                            onClick = { selectedColUrl = col.sourceUrl },
                            label = { Text("${col.title} (${col.tracks.size})", fontSize = 12.sp, maxLines = 1) },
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        cards.chunked(cols).forEach { rowCards ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowCards.forEach { card ->
                    val base = Color(card.colorHex)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(74.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(base, lerp(base, Color.Black, 0.35f))))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                            .clickable { onPick(card) }
                            .padding(horizontal = 13.dp, vertical = 10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(38.dp)
                                .rotate(14f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = moodIconFor(card.iconKey),
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.88f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = card.title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(end = 40.dp),
                        )
                    }
                }
                repeat(cols - rowCards.size) { Spacer(Modifier.weight(1f)) }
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
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(label, color = OledColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(
            text = count.toString(),
            color = if (active) OledColors.Accent else OledColors.TextPrimary,
            fontSize = 20.sp,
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

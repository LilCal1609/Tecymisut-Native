package com.tecymisut.player.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.model.HomeSection
import com.tecymisut.player.model.Track
import com.tecymisut.player.player.PlayerController
import kotlinx.coroutines.launch
import java.util.Calendar

private enum class NavTab(val label: String, val icon: ImageVector) {
    HOME("Trang chủ", Icons.Rounded.Home),
    SEARCH("Tìm kiếm", Icons.Rounded.Search),
    LIBRARY("Thư viện", Icons.Rounded.LibraryMusic),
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
    localTracks: List<Track>,
    hasLocalPermission: Boolean,
    onRequestLocalPermission: () -> Unit,
    onRefreshLocal: () -> Unit,
) {
    val playback by playerController.uiState.collectAsStateWithLifecycle()
    val progress by playerController.progress.collectAsStateWithLifecycle()
    val library by libraryStore.state.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(NavTab.HOME) }
    var playerExpanded by rememberSaveable { mutableStateOf(false) }

    var homeSections by remember { mutableStateOf<List<HomeSection>>(emptyList()) }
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

    BackHandler(enabled = playerExpanded) {
        playerExpanded = false
    }

    val topGlow by animateColorAsState(
        targetValue = if (playback.currentTrack != null) playback.accentTint.copy(alpha = 0.28f) else Color.Transparent,
        animationSpec = tween(520),
        label = "homeGlow",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
    ) {
        // Quầng sáng nhẹ theo màu ảnh bìa trên cùng (kiểu Mochy, chi phí GPU gần bằng 0)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(Brush.verticalGradient(listOf(topGlow, Color.Transparent)))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                when (currentTab) {
                    NavTab.HOME -> HomeScreen(
                        sections = homeSections,
                        loading = homeLoading,
                        error = homeError,
                        recent = library.recent,
                        localTracks = localTracks,
                        activeTrackId = playback.currentTrack?.id,
                        likedIds = library.likedIds,
                        onRefresh = ::loadHome,
                        onPlay = { t, list -> playerController.playTrack(t, list) },
                        onToggleLike = { libraryStore.toggleLike(it) },
                    )
                    NavTab.SEARCH -> SearchScreen(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        onSubmit = { runSearch(searchQuery) },
                        onPickHistory = { runSearch(it) },
                        onRemoveHistory = { libraryStore.removeSearchHistory(it) },
                        history = library.searchHistory,
                        onlineResults = searchResults,
                        localTracks = localTracks,
                        loading = searchLoading,
                        error = searchError,
                        activeTrackId = playback.currentTrack?.id,
                        likedIds = library.likedIds,
                        onPlay = { t, list -> playerController.playTrack(t, list) },
                        onToggleLike = { libraryStore.toggleLike(it) },
                    )
                    NavTab.LIBRARY -> LibraryScreen(
                        library = library,
                        localTracks = localTracks,
                        hasLocalPermission = hasLocalPermission,
                        activeTrackId = playback.currentTrack?.id,
                        onRequestPermission = onRequestLocalPermission,
                        onRefreshLocal = onRefreshLocal,
                        onPlay = { t, list -> playerController.playTrack(t, list) },
                        onToggleLike = { libraryStore.toggleLike(it) },
                    )
                }
            }

            // Mini Player nổi ngay trên thanh tab
            MiniPlayerBar(
                playback = playback,
                progress = progress,
                onOpenFull = { playerExpanded = true },
                onTogglePlay = { playerController.togglePlayPause() },
                onNext = { playerController.next() },
            )

            // Thanh điều hướng đáy OLED tối giản
            BottomNavBar(
                current = currentTab,
                onSelect = { currentTab = it },
            )
        }

        // Màn hình Player toàn màn trượt lên mượt 120fps
        AnimatedVisibility(
            visible = playerExpanded && playback.currentTrack != null,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(240)) + fadeIn(tween(180)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200)) + fadeOut(tween(150)),
        ) {
            FullPlayerSheet(
                playback = playback,
                progress = progress,
                likedIds = library.likedIds,
                onDismiss = { playerExpanded = false },
                onTogglePlay = { playerController.togglePlayPause() },
                onNext = { playerController.next() },
                onPrev = { playerController.previous() },
                onSeek = { playerController.seekTo(it) },
                onToggleShuffle = { playerController.toggleShuffle() },
                onCycleRepeat = { playerController.cycleRepeatMode() },
                onToggleLike = { libraryStore.toggleLike(it) },
                onSelectQueueIndex = { playerController.playAtIndex(it) },
            )
        }
    }
}

@Composable
private fun BottomNavBar(
    current: NavTab,
    onSelect: (NavTab) -> Unit,
) {
    Surface(
        color = Color(0xF009090C),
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
                        .padding(horizontal = 22.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(24.dp))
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

@Composable
private fun HomeScreen(
    sections: List<HomeSection>,
    loading: Boolean,
    error: String?,
    recent: List<Track>,
    localTracks: List<Track>,
    activeTrackId: String?,
    likedIds: Set<String>,
    onRefresh: () -> Unit,
    onPlay: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
) {
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..10 -> "Chào buổi sáng"
            in 11..13 -> "Chào buổi trưa"
            in 14..17 -> "Chào buổi chiều"
            else -> "Chào buổi tối"
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(greeting, color = OledColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Tecymisut · Android thuần", color = OledColors.TextSecondary, fontSize = 12.sp)
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Tải lại", tint = OledColors.TextPrimary)
                }
            }
        }

        if (recent.isNotEmpty()) {
            item(key = "recent_head") {
                SectionHeader("Phát gần đây")
            }
            item(key = "recent_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(recent.take(12), key = { "rec:${it.id}" }) { track ->
                        QuickCard(
                            track = track,
                            isActive = track.id == activeTrackId,
                            onClick = { onPlay(track, recent) },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        if (localTracks.isNotEmpty()) {
            item(key = "local_head") {
                SectionHeader("Trên máy (${localTracks.size} bài)")
            }
            item(key = "local_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(localTracks.take(10), key = { "loc:${it.id}" }) { track ->
                        QuickCard(
                            track = track,
                            isActive = track.id == activeTrackId,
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
                item(key = "sec_h_$sIdx") {
                    SectionHeader(section.title)
                }
                items(section.tracks.take(8), key = { "sec_${sIdx}_${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isActive = track.id == activeTrackId,
                        isLiked = track.id in likedIds,
                        onClick = { onPlay(track, section.tracks) },
                        onToggleLike = { onToggleLike(track) },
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
        Text(
            text = track.artist,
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
    onPlay: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
) {
    val kb = LocalSoftwareKeyboardController.current
    val localMatches = remember(query, localTracks) {
        val q = query.trim()
        if (q.isEmpty()) emptyList()
        else localTracks.filter { it.title.contains(q, true) || it.artist.contains(q, true) }.take(10)
    }

    Column(modifier = Modifier.fillMaxSize()) {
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
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = OledColors.SurfaceElevated,
                unfocusedContainerColor = OledColors.Surface,
                focusedBorderColor = OledColors.Accent,
                unfocusedBorderColor = OledColors.Divider,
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
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            if (query.isBlank() && onlineResults.isEmpty()) {
                if (history.isNotEmpty()) {
                    item(key = "hist_head") { SectionHeader("Tìm gần đây") }
                    items(history, key = { "h:$it" }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    kb?.hide()
                                    onPickHistory(item)
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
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
                } else {
                    item(key = "search_hint") {
                        Text(
                            text = "Nhập tên bài hát rồi bấm Tìm trên bàn phím để nghe ngay từ YouTube Music hoặc nhạc trong máy.",
                            color = OledColors.TextSecondary,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                        )
                    }
                }
            }

            if (localMatches.isNotEmpty()) {
                item(key = "loc_res_head") { SectionHeader("Có sẵn trong máy") }
                items(localMatches, key = { "sl:${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isActive = track.id == activeTrackId,
                        isLiked = track.id in likedIds,
                        onClick = { onPlay(track, localMatches) },
                        onToggleLike = { onToggleLike(track) },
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
                        onClick = { onPlay(track, onlineResults) },
                        onToggleLike = { onToggleLike(track) },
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
    onRequestPermission: () -> Unit,
    onRefreshLocal: () -> Unit,
    onPlay: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf(LibraryFilter.ALL) }
    val tracks = remember(filter, library, localTracks) {
        when (filter) {
            LibraryFilter.ALL -> (library.liked + localTracks).distinctBy { it.id }
            LibraryFilter.LIKED -> library.liked
            LibraryFilter.LOCAL -> localTracks
            LibraryFilter.RECENT -> library.recent
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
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
            Surface(
                color = OledColors.SurfaceElevated,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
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
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(tracks, key = { "lib:${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isActive = track.id == activeTrackId,
                        isLiked = track.id in library.likedIds,
                        onClick = { onPlay(track, tracks) },
                        onToggleLike = { onToggleLike(track) },
                    )
                }
            }
        }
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

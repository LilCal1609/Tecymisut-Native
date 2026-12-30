package com.tecymisut.player.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbDownOffAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tecymisut.player.data.CodeToken
import com.tecymisut.player.data.CodeTokenKind
import com.tecymisut.player.data.CodingLyricsFormatter
import com.tecymisut.player.data.LyricsClient
import com.tecymisut.player.data.ExportAspect
import com.tecymisut.player.data.VinylLyricsExporter
import com.tecymisut.player.model.AppLanguage
import com.tecymisut.player.model.LandscapePlayerStyle
import com.tecymisut.player.model.LyricsStyle
import com.tecymisut.player.model.TrackMasteryTier
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.model.UserPlaylist
import com.tecymisut.player.model.formatDuration
import com.tecymisut.player.player.LyricsUiState
import com.tecymisut.player.player.PlaybackProgress
import com.tecymisut.player.player.PlaybackUiState
import com.tecymisut.player.player.RepeatMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun CoverArt(
    url: String?,
    size: Dp,
    cornerRadius: Dp = 10.dp,
    modifier: Modifier = Modifier,
) {
    val ctx = LocalContext.current
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(OledColors.SurfaceElevated),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = OledColors.TextSecondary.copy(alpha = 0.6f),
            modifier = Modifier.size(size * 0.42f),
        )
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = remember(url) {
                    ImageRequest.Builder(ctx)
                        .data(url)
                        .crossfade(120)
                        .build()
                },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

data class QuickPlaylistController(
    val targetPlaylist: UserPlaylist?,
    val targetTrackIds: Set<String>,
    val onQuickToggleTrack: (Track) -> Unit,
    val onOpenPicker: (Track?) -> Unit,
    val onClearTarget: () -> Unit,
)

val LocalQuickPlaylist = compositionLocalOf<QuickPlaylistController?> { null }

data class TrackQuickActions(
    val downloadedIds: Set<String>,
    val activeDownloads: Map<String, Int>,
    val onPlayNext: (Track) -> Unit,
    val onAddToQueue: (Track) -> Unit,
    val onDownloadOffline: (Track) -> Unit,
    val onDeleteOffline: (Track) -> Unit,
)

val LocalTrackQuickActions = compositionLocalOf<TrackQuickActions?> { null }
val LocalTrackListenSec = compositionLocalOf<(String) -> Int> { { 0 } }

@Composable
fun TrackRow(
    track: Track,
    isActive: Boolean,
    isLiked: Boolean,
    playCount: Int = 0,
    onClick: () -> Unit,
    onToggleLike: () -> Unit,
    onDislike: (() -> Unit)? = null,
    onRemoveFromPlaylist: (() -> Unit)? = null,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val str = LocalStrings.current
    val lang = LocalAppLanguage.current
    val quickPl = LocalQuickPlaylist.current
    val trackActions = LocalTrackQuickActions.current
    val listenSec = LocalTrackListenSec.current(track.id)
    val quickActive = quickPl?.targetPlaylist != null
    val inQuickTarget = quickActive && track.id in quickPl!!.targetTrackIds
    val isOfflineSaved = trackActions != null && track.id in trackActions.downloadedIds
    val downloadPct = trackActions?.activeDownloads?.get(track.id)
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (quickActive) quickPl!!.onQuickToggleTrack(track) else onClick()
            }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoverArt(url = track.highResThumb(160), size = 48.dp, cornerRadius = 8.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = if (isActive) OledColors.Accent else OledColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                // 1 ô nhỏ gọn bên dưới tên bài: khiên rỗng (< 10p) hoặc huy hiệu Rank kiểu Valorant
                ValorantRankEmblem(
                    tier = TrackMasteryTier.fromListenSeconds(listenSec),
                    size = 17.dp,
                    progressToIron = listenSec.toFloat() / TrackMasteryTier.FIRST_TIER_SEC.toFloat(),
                )
                Spacer(Modifier.width(6.dp))
                if (downloadPct != null) {
                    Text(
                        text = "$downloadPct%",
                        color = OledColors.Accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(OledColors.Accent.copy(alpha = 0.16f))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                } else if (isOfflineSaved) {
                    Text(
                        text = "OFFLINE",
                        color = OledColors.Accent,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(OledColors.Accent.copy(alpha = 0.16f))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                } else if (track.source == TrackSource.LOCAL || track.source == TrackSource.COMMUNITY) {
                    Text(
                        text = if (track.source == TrackSource.LOCAL) "MÁY" else "COMM",
                        color = OledColors.Accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(OledColors.Accent.copy(alpha = 0.16f))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                }
                val durText = if (track.durationSec > 0) " · ${formatDuration(track.durationSec)}" else ""
                val countText = if (playCount > 0) " · $playCount ${str.playsUnit}" else ""
                Text(
                    text = "${track.artist}$durText$countText",
                    color = OledColors.TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (quickPl != null) {
            IconButton(
                onClick = {
                    if (quickActive) quickPl.onQuickToggleTrack(track) else quickPl.onOpenPicker(track)
                },
                modifier = Modifier.size(34.dp),
            ) {
                Icon(
                    imageVector = if (inQuickTarget) Icons.Rounded.PlaylistAddCheck else Icons.Rounded.PlaylistAdd,
                    contentDescription = "Thêm nhanh vào playlist",
                    tint = when {
                        inQuickTarget -> OledColors.Accent
                        quickActive -> Color.White.copy(alpha = 0.92f)
                        else -> OledColors.TextSecondary.copy(alpha = 0.65f)
                    },
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        if (onMoveUp != null || onMoveDown != null) {
            IconButton(onClick = { onMoveUp?.invoke() }, enabled = onMoveUp != null, modifier = Modifier.size(26.dp)) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Đưa lên",
                    tint = if (onMoveUp != null) OledColors.TextPrimary else OledColors.TextSecondary.copy(alpha = 0.25f),
                    modifier = Modifier.size(16.dp),
                )
            }
            IconButton(onClick = { onMoveDown?.invoke() }, enabled = onMoveDown != null, modifier = Modifier.size(26.dp)) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Đưa xuống",
                    tint = if (onMoveDown != null) OledColors.TextPrimary else OledColors.TextSecondary.copy(alpha = 0.25f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        if (onRemoveFromPlaylist != null) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0x28FF6B6B))
                    .clickable(onClick = onRemoveFromPlaylist),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Bỏ khỏi playlist",
                    tint = Color(0xFFFF8A80),
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(Modifier.width(4.dp))
        }
        if (onDislike != null && !quickActive && onRemoveFromPlaylist == null) {
            IconButton(onClick = onDislike, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Rounded.ThumbDownOffAlt,
                    contentDescription = "Không thích",
                    tint = OledColors.TextSecondary.copy(alpha = 0.55f),
                    modifier = Modifier.size(17.dp),
                )
            }
        }
        IconButton(onClick = onToggleLike, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Thích",
                tint = if (isLiked) OledColors.Accent else OledColors.TextSecondary.copy(alpha = 0.7f),
                modifier = Modifier.size(19.dp),
            )
        }
        if (trackActions != null && !quickActive) {
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Tùy chọn bài hát",
                        tint = OledColors.TextSecondary.copy(alpha = 0.72f),
                        modifier = Modifier.size(18.dp),
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    modifier = Modifier.background(OledColors.SurfaceElevated),
                ) {
                    DropdownMenuItem(
                        text = { Text("Phát tiếp theo", color = OledColors.TextPrimary, fontSize = 13.5.sp) },
                        leadingIcon = { Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            menuOpen = false
                            trackActions.onPlayNext(track)
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Thêm vào hàng đợi", color = OledColors.TextPrimary, fontSize = 13.5.sp) },
                        leadingIcon = { Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = OledColors.TextPrimary, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            menuOpen = false
                            trackActions.onAddToQueue(track)
                        },
                    )
                    if (track.source == TrackSource.YOUTUBE) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = when {
                                        downloadPct != null -> "Đang tải $downloadPct%..."
                                        isOfflineSaved -> "Xóa bản Offline"
                                        else -> "Tải về nghe Offline"
                                    },
                                    color = if (isOfflineSaved) Color(0xFFFF8A80) else OledColors.TextPrimary,
                                    fontSize = 13.5.sp,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isOfflineSaved) Icons.Rounded.DeleteOutline else Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = if (isOfflineSaved) Color(0xFFFF8A80) else OledColors.Accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            enabled = downloadPct == null,
                            onClick = {
                                menuOpen = false
                                if (isOfflineSaved) trackActions.onDeleteOffline(track)
                                else trackActions.onDownloadOffline(track)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    playback: PlaybackUiState,
    progress: PlaybackProgress,
    onOpenFull: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    expandProgress: Float = 0f,
    onDragExpandDelta: ((Float) -> Unit)? = null,
    onDragExpandRelease: ((Float) -> Unit)? = null,
    onMiniTopChanged: ((Float) -> Unit)? = null,
) {
    val track = playback.currentTrack ?: return
    val uiStyle = LocalUiStyle.current
    val isGlass = uiStyle.isAnyGlass()
    val isLiquid26 = uiStyle.isLiquid26()
    val isClassic = uiStyle == UiStyle.CLASSIC
    val lowSpec = LocalLowSpecMode.current
    val bgTint by animateColorAsState(
        targetValue = playback.accentTint.copy(alpha = if (isClassic) 0.34f else 0f),
        animationSpec = tween(360),
        label = "miniTint",
    )
    val frac = if (progress.durationMs > 0L) {
        (progress.positionMs.toFloat() / progress.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    var pullUpY by remember { mutableFloatStateOf(0f) }
    val smoothPullY by animateFloatAsState(
        targetValue = if (lowSpec || onDragExpandDelta != null) 0f else pullUpY,
        animationSpec = LiquidMotionSpecs.pressSpring,
        label = "miniPullY",
    )

    val dockRadius = LiquidGlassDockTokens.dockCornerRadius(
        isLiquid26 = isLiquid26,
        isGlass = isGlass,
        isClassic = isClassic,
    )
    val clampedPullY = smoothPullY.coerceIn(-26f, 0f)
    val latestDragDelta = rememberUpdatedState(onDragExpandDelta)
    val latestDragRelease = rememberUpdatedState(onDragExpandRelease)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                onMiniTopChanged?.invoke(coords.positionInRoot().y)
            }
            .padding(
                start = if (isGlass) LiquidGlassDockTokens.HorizontalPadding else 12.dp,
                end = if (isGlass) LiquidGlassDockTokens.HorizontalPadding else 12.dp,
                top = 4.dp,
                bottom = if (isGlass) LiquidGlassDockTokens.VerticalGap else 6.dp,
            )
            .graphicsLayer {
                translationY = clampedPullY
                if (!lowSpec && expandProgress > 0.002f) {
                    alpha = (1f - expandProgress * 2.5f).coerceIn(0f, 1f)
                }
            }
            .liquidPress(scaleDown = 0.97f, onClick = onOpenFull)
            .let { m ->
                if (isGlass) {
                    m.liquidGlassDockSurface(
                        slotId = "mini_player",
                        cornerRadius = dockRadius,
                        tint = playback.accentTint,
                        offsetY = clampedPullY,
                    )
                } else {
                    m.glassSurface(
                        cornerRadius = dockRadius,
                        elevated = true,
                        tint = Color.Transparent,
                        showBorderInDefault = !isClassic,
                    )
                }
            }
            .let { m -> if (isClassic) m.background(bgTint) else m }
            .let { m ->
                if (lowSpec) m
                else m.pointerInput(track.id) {
                    val thresholdPx = 28.dp.toPx()
                    var totalUp = 0f
                    var lastMs = 0L
                    var velYPxPerSec = 0f
                    try {
                        detectVerticalDragGestures(
                            onDragStart = {
                                totalUp = 0f
                                velYPxPerSec = 0f
                                lastMs = android.os.SystemClock.uptimeMillis()
                            },
                            onDragEnd = {
                                val rel = latestDragRelease.value
                                if (rel != null) {
                                    rel(velYPxPerSec)
                                } else if (totalUp < -thresholdPx) {
                                    onOpenFull()
                                }
                                totalUp = 0f
                                pullUpY = 0f
                            },
                            onDragCancel = {
                                latestDragRelease.value?.invoke(0f)
                                totalUp = 0f
                                pullUpY = 0f
                            },
                            onVerticalDrag = { change, dragAmount ->
                                val now = android.os.SystemClock.uptimeMillis()
                                val dt = ((now - lastMs).coerceAtLeast(8L)) / 1000f
                                lastMs = now
                                velYPxPerSec = velYPxPerSec * 0.45f + (dragAmount / dt) * 0.55f
                                val deltaCb = latestDragDelta.value
                                if (deltaCb != null) {
                                    if (dragAmount < 0f || totalUp < 0f) {
                                        change.consume()
                                        totalUp += dragAmount
                                        deltaCb(dragAmount)
                                    }
                                } else {
                                    if (dragAmount < 0f || totalUp < 0f) change.consume()
                                    totalUp = (totalUp + dragAmount).coerceAtMost(0f)
                                    pullUpY = (totalUp * 0.28f).coerceIn(-26f, 0f)
                                }
                            },
                        )
                    } finally {
                        pullUpY = 0f
                    }
                }
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (isLiquid26) 11.dp else 10.dp,
                    end = if (isLiquid26) 10.dp else 10.dp,
                    top = 7.dp,
                    bottom = if (isGlass) 5.dp else 7.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CoverArt(url = track.highResThumb(160), size = 42.dp, cornerRadius = if (isLiquid26) 21.dp else 10.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = if (isGlass) LiquidGlassDockTokens.MiniTitleColor else OledColors.TextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist,
                    color = if (isGlass) LiquidGlassDockTokens.MiniArtistColor else OledColors.TextSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (playback.isBuffering) {
                CircularProgressIndicator(
                    color = LiquidGlassDockTokens.MiniTitleColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .size(18.dp),
                )
            } else {
                IconButton(onClick = onTogglePlay, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = LiquidGlassDockTokens.MiniTitleColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = LiquidGlassDockTokens.MiniTitleColor,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        LinearProgressIndicator(
            progress = { frac },
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isLiquid26) 24.dp else if (isGlass) 16.dp else 0.dp,
                    vertical = if (isGlass) 2.5.dp else 0.dp,
                )
                .height(2.5.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = LiquidGlassDockTokens.MiniTitleColor.copy(alpha = 0.92f),
            trackColor = Color.White.copy(alpha = 0.14f),
        )
    }
}

private enum class PlayerMode { COVER, LYRICS, QUEUE }

@Composable
fun FullPlayerSheet(
    playback: PlaybackUiState,
    progress: PlaybackProgress,
    lyricsState: LyricsUiState,
    likedIds: Set<String>,
    vinylMode: Boolean,
    lyricsOffsetMs: Long,
    playbackSpeed: Float = 1.0f,
    landscapeStyle: LandscapePlayerStyle = LandscapePlayerStyle.STANDARD,
    landscapeLyricsOnLeft: Boolean = false,
    lyricsStyle: LyricsStyle = LyricsStyle.CLASSIC,
    lyricsColorHex: Long = 0xFFFFFFFFL,
    playCountOf: (String) -> Int,
    onDismiss: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: (Track) -> Unit,
    onDislike: (Track) -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit = { _, _ -> },
    onRemoveQueueIndex: (Int) -> Unit = {},
    onSetSleepTimer: (Int?) -> Unit,
    onToggleVinylMode: () -> Unit,
    onToggleLyricsStyle: () -> Unit = {},
    onChangeLyricsColor: (Long) -> Unit = {},
    onChangeLyricsOffset: (Long) -> Unit,
    onCycleLyricsVersion: () -> Unit = {},
    onOpenReview: (Track) -> Unit,
    onOpenShare: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenAudioLab: () -> Unit,
    onOpenStreamSelector: () -> Unit = {},
    onOpenJam: () -> Unit = {},
    jamActive: Boolean = false,
    expandProgress: Float = 1f,
    miniStartTopPx: Float = 0f,
    onDragSheetDelta: ((Float) -> Unit)? = null,
    onDragSheetRelease: ((Float) -> Unit)? = null,
) {
    val track = playback.currentTrack ?: return
    val uiStyle = LocalUiStyle.current
    val isGlass = uiStyle.isAnyGlass()
    val isMotionPro = uiStyle.isMotionPro()
    val isTranslucentGlass = uiStyle.isTranslucentGlass()
    val lowSpec = LocalLowSpecMode.current
    val str = LocalStrings.current
    val isLiked = track.id in likedIds
    val playCount = playCountOf(track.id)
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val hostActivity = LocalContext.current as? Activity
    var forcedLandscape by remember { mutableStateOf(false) }
    var zenControlsVisible by remember(landscapeStyle, isLandscape) {
        mutableStateOf(landscapeStyle != LandscapePlayerStyle.MINIMAL_ZEN)
    }
    var zenTouchTick by remember { mutableIntStateOf(0) }
    // Theo dõi hướng chuyển bài (+1 tới / -1 lùi) để ảnh bìa & tiêu đề lướt đúng chiều mượt như Apple Music / Mochy
    var lastIndexForAnim by remember { mutableIntStateOf(playback.currentIndex) }
    var trackAnimDir by remember { mutableIntStateOf(1) }
    if (playback.currentIndex != lastIndexForAnim) {
        trackAnimDir = if (playback.currentIndex < lastIndexForAnim) -1 else 1
        lastIndexForAnim = playback.currentIndex
    }
    val smoothCoverEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    DisposableEffect(hostActivity) {
        onDispose {
            if (forcedLandscape) {
                hostActivity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    val toggleLandscape: () -> Unit = {
        val act = hostActivity
        if (act != null) {
            if (isLandscape) {
                forcedLandscape = false
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            } else {
                forcedLandscape = true
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
        }
    }

    var mode by remember { mutableStateOf(PlayerMode.COVER) }
    var toolsOpen by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showOffsetDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    // Khi xoay ngang: ẩn toàn bộ thanh trạng thái phía trên & thanh vuốt chạm phía dưới (immersive toàn màn hình)
    DisposableEffect(hostActivity, isLandscape, showExportDialog, showSleepDialog, showOffsetDialog) {
        val window = hostActivity?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            if (isLandscape) {
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            val w = hostActivity?.window ?: return@onDispose
            WindowCompat.getInsetsController(w, w.decorView).show(WindowInsetsCompat.Type.systemBars())
        }
    }
    var exportAspect by remember { mutableStateOf(ExportAspect.PORTRAIT_9_16) }
    var exportStartSec by remember { mutableIntStateOf(0) }
    var exportDurationSec by remember { mutableIntStateOf(15) }
    var exportPreviewPlaying by remember { mutableStateOf(false) }
    var exportPreviewPosMs by remember { mutableLongStateOf(0L) }
    var exporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableFloatStateOf(0f) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    val exportScope = rememberCoroutineScope()
    val appCtx = LocalContext.current.applicationContext
    var rawDragY by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val smoothDragY by animateFloatAsState(
        targetValue = if (isDragging) rawDragY else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
        label = "dragSnap",
    )

    if (showExportDialog) {
        val totalSec = ((progress.durationMs / 1000L).toInt()).coerceAtLeast(track.durationSec.coerceAtLeast(30))
        val (safeStartSec, safeDurSec) = VinylLyricsExporter.clampExportSegment(exportStartSec, exportDurationSec, totalSec)
        val maxStartSec = (totalSec - safeDurSec).coerceAtLeast(0)
        val endSec = safeStartSec + safeDurSec
        val startMs = safeStartSec * 1000L
        val endMs = endSec * 1000L
        val lyrLines = lyricsState.data?.lines.orEmpty()
        val lyrSynced = lyricsState.data?.synced == true

        // Vòng lặp xem trước trực tiếp 60fps cho đúng đoạn cắt đã chọn (tự lặp lại khi hết đoạn)
        LaunchedEffect(showExportDialog, exportPreviewPlaying, safeStartSec, safeDurSec) {
            if (!exportPreviewPlaying) {
                exportPreviewPosMs = startMs
                return@LaunchedEffect
            }
            exportPreviewPosMs = startMs
            var lastNanos = 0L
            while (exportPreviewPlaying) {
                withFrameNanos { now ->
                    if (lastNanos != 0L) {
                        val dtMs = ((now - lastNanos) / 1_000_000L).coerceIn(0L, 100L)
                        exportPreviewPosMs += dtMs
                        if (exportPreviewPosMs >= endMs) {
                            exportPreviewPosMs = startMs
                            onSeek(startMs)
                        }
                    }
                    lastNanos = now
                }
            }
        }

        val activePrevIdx = if (lyrSynced) {
            VinylLyricsExporter.activeLyricIndex(lyrLines, exportPreviewPosMs + lyricsOffsetMs).coerceAtLeast(0)
        } else 0
        val cueStartText = if (lyrLines.isNotEmpty()) {
            val idx = if (lyrSynced) VinylLyricsExporter.activeLyricIndex(lyrLines, startMs + lyricsOffsetMs).coerceAtLeast(0) else 0
            lyrLines.getOrNull(idx)?.text.orEmpty()
        } else ""

        AlertDialog(
            onDismissRequest = {
                if (!exporting) {
                    exportPreviewPlaying = false
                    showExportDialog = false
                }
            },
            containerColor = OledColors.SurfaceElevated,
            title = {
                Text(
                    "Lưu Đĩa & Lyrics (Cắt đoạn 1080p)",
                    color = OledColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Khung xem trước trực tiếp (đĩa xoay + lời đồng bộ đúng tỷ lệ 9:16 hoặc 16:9)
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        val previewMod = if (exportAspect == ExportAspect.PORTRAIT_9_16) {
                            Modifier.height(210.dp).aspectRatio(9f / 16f)
                        } else {
                            Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                        }
                        Box(
                            modifier = previewMod
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF1C2430), Color(0xFF0A0C10))))
                                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                                .padding(10.dp),
                        ) {
                            val angleDeg = ((exportPreviewPosMs % 14_000L) / 14_000f) * 360f
                            val previewDisc: @Composable (Modifier) -> Unit = { dMod ->
                                Box(
                                    modifier = dMod
                                        .aspectRatio(1f)
                                        .graphicsLayer { rotationZ = angleDeg }
                                        .clip(CircleShape)
                                        .background(Color(0xFF11141A))
                                        .border(1.5.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AsyncImage(
                                        model = track.thumbUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize(0.56f)
                                            .clip(CircleShape)
                                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF08090C))
                                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                                    )
                                }
                            }
                            val previewLyrics: @Composable (Modifier) -> Unit = { lMod ->
                                Column(
                                    modifier = lMod,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    if (lyrLines.isEmpty()) {
                                        Text("Chưa có lời bài hát", color = Color.White.copy(alpha = 0.45f), fontSize = 10.sp)
                                    } else {
                                        (-1..1).forEach { off ->
                                            val line = lyrLines.getOrNull(activePrevIdx + off)?.text
                                            if (line != null) {
                                                Text(
                                                    text = line,
                                                    color = Color.White.copy(alpha = if (off == 0) 1f else 0.36f),
                                                    fontSize = if (off == 0) 12.sp else 9.sp,
                                                    fontWeight = if (off == 0) FontWeight.ExtraBold else FontWeight.Medium,
                                                    maxLines = 2,
                                                    textAlign = TextAlign.Center,
                                                    lineHeight = if (off == 0) 15.sp else 12.sp,
                                                    modifier = Modifier.padding(vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (exportAspect == ExportAspect.PORTRAIT_9_16) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    previewDisc(Modifier.size(72.dp))
                                    Text(track.title, color = Color.White.copy(alpha = 0.9f), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    previewLyrics(Modifier.fillMaxWidth().weight(1f))
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (landscapeLyricsOnLeft) {
                                        previewLyrics(Modifier.weight(1.1f).fillMaxHeight())
                                        previewDisc(Modifier.size(86.dp))
                                    } else {
                                        previewDisc(Modifier.size(86.dp))
                                        previewLyrics(Modifier.weight(1.1f).fillMaxHeight())
                                    }
                                }
                            }
                        }
                    }

                    // Nút Xem trước đoạn đã cắt (nghe nhạc + xem đĩa xoay khớp lời trực tiếp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (exportPreviewPlaying) OledColors.Accent else Color.White.copy(alpha = 0.12f))
                                .clickable(enabled = !exporting) {
                                    exportPreviewPlaying = !exportPreviewPlaying
                                    if (exportPreviewPlaying) {
                                        exportPreviewPosMs = startMs
                                        onSeek(startMs)
                                        if (!playback.isPlaying) onTogglePlay()
                                    } else {
                                        if (playback.isPlaying) onTogglePlay()
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                if (exportPreviewPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = if (exportPreviewPlaying) Color.Black else Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                if (exportPreviewPlaying) "Dừng xem trước" else "Xem trước đoạn",
                                color = if (exportPreviewPlaying) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            "${formatDuration((exportPreviewPosMs / 1000L).toInt())} / ${formatDuration(endSec)}",
                            color = OledColors.Accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    // Chọn tỷ lệ khung hình
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExportAspect.entries.forEach { asp ->
                            val picked = exportAspect == asp
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (picked) OledColors.Accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                    .border(1.dp, if (picked) OledColors.Accent else Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                    .clickable(enabled = !exporting) { exportAspect = asp }
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    if (asp == ExportAspect.PORTRAIT_9_16) "Dọc 9:16 (TikTok)" else "Ngang 16:9 (HD)",
                                    color = if (picked) OledColors.Accent else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    // Thanh cắt đoạn: Điểm bắt đầu + Độ dài tự do (3–30 giây)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Bắt đầu: ${formatDuration(safeStartSec)}", color = OledColors.TextSecondary, fontSize = 12.sp)
                            Text("${formatDuration(safeStartSec)} → ${formatDuration(endSec)} (${safeDurSec}s)", color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = safeStartSec.toFloat(),
                            onValueChange = {
                                exportStartSec = it.toInt()
                                exportPreviewPosMs = exportStartSec * 1000L
                            },
                            onValueChangeFinished = {
                                if (exportPreviewPlaying) onSeek(exportStartSec * 1000L)
                            },
                            enabled = !exporting && maxStartSec > 0,
                            valueRange = 0f..maxStartSec.coerceAtLeast(1).toFloat(),
                            colors = SliderDefaults.colors(thumbColor = OledColors.Accent, activeTrackColor = OledColors.Accent),
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Độ dài đoạn (3–30s)", color = OledColors.TextSecondary, fontSize = 12.sp)
                            Text("$safeDurSec giây", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = safeDurSec.toFloat(),
                            onValueChange = { exportDurationSec = it.toInt().coerceIn(3, 30) },
                            enabled = !exporting,
                            valueRange = 3f..30f,
                            colors = SliderDefaults.colors(thumbColor = OledColors.Accent, activeTrackColor = OledColors.Accent),
                        )
                        if (cueStartText.isNotBlank()) {
                            Text(
                                "♪ $cueStartText",
                                color = OledColors.Accent,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (exporting) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(
                                progress = { exportProgress.coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)),
                                color = OledColors.Accent,
                                trackColor = Color.White.copy(alpha = 0.14f),
                            )
                            Text(
                                exportStatus ?: "Đang xuất Full HD... ${(exportProgress * 100).toInt()}%",
                                color = OledColors.Accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    } else if (exportStatus != null) {
                        Text(exportStatus!!, color = OledColors.Accent, fontSize = 12.sp)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (exporting) OledColors.Accent.copy(alpha = 0.4f) else OledColors.Accent)
                                .clickable(enabled = !exporting) {
                                    exportPreviewPlaying = false
                                    exporting = true
                                    exportProgress = 0f
                                    exportStatus = "Đang xuất đoạn ${safeDurSec}s (1080p 60fps)..."
                                    exportScope.launch {
                                        val res = VinylLyricsExporter.exportVideoMp4(
                                            context = appCtx,
                                            track = track,
                                            lyrics = lyricsState.data,
                                            startPosMs = startMs,
                                            offsetMs = lyricsOffsetMs,
                                            durationSec = safeDurSec,
                                            aspect = exportAspect,
                                            lyricsOnLeft = landscapeLyricsOnLeft,
                                            accentColor = playback.accentTint.toArgb(),
                                            onProgress = { p, label ->
                                                exportProgress = p
                                                exportStatus = label
                                            },
                                        )
                                        exporting = false
                                        res.onSuccess { out ->
                                            val audioNote = if (out.hasAudio) "có nhạc" else "chưa ghép được tiếng"
                                            exportStatus = "Đã lưu vào Album ($audioNote): ${out.path}"
                                            Toast.makeText(appCtx, "Đã lưu đoạn ${safeDurSec}s 1080p ($audioNote) vào Album!", Toast.LENGTH_LONG).show()
                                        }.onFailure { err ->
                                            exportStatus = "Lỗi xuất video: ${err.message}"
                                        }
                                    }
                                }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("Xuất MP4 (${safeDurSec}s)", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(99.dp))
                                .clickable(enabled = !exporting) {
                                    exportPreviewPlaying = false
                                    exporting = true
                                    exportProgress = 0.5f
                                    exportStatus = "Đang lưu ảnh PNG 1080p..."
                                    exportScope.launch {
                                        val res = VinylLyricsExporter.exportSnapshotPng(
                                            context = appCtx,
                                            track = track,
                                            lyrics = lyricsState.data,
                                            positionMs = startMs,
                                            offsetMs = lyricsOffsetMs,
                                            aspect = exportAspect,
                                            lyricsOnLeft = landscapeLyricsOnLeft,
                                            accentColor = playback.accentTint.toArgb(),
                                        )
                                        exporting = false
                                        res.onSuccess { path ->
                                            exportStatus = "Đã lưu ảnh vào Album: $path"
                                            Toast.makeText(appCtx, "Đã lưu ảnh 1080p vào Album!", Toast.LENGTH_LONG).show()
                                        }.onFailure { err ->
                                            exportStatus = "Lỗi lưu ảnh: ${err.message}"
                                        }
                                    }
                                }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("Lưu Ảnh PNG", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !exporting,
                    onClick = {
                        exportPreviewPlaying = false
                        showExportDialog = false
                    },
                ) {
                    Text("Đóng", color = OledColors.TextSecondary)
                }
            },
        )
    }

    if (showSleepDialog) {
        AlertDialog(
            onDismissRequest = { showSleepDialog = false },
            containerColor = OledColors.SurfaceElevated,
            title = { Text(str.sleepTimer, color = OledColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(15, 30, 45, 60).forEach { mins ->
                        TextButton(
                            onClick = {
                                onSetSleepTimer(mins)
                                showSleepDialog = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Tắt sau $mins phút", color = OledColors.TextPrimary, fontSize = 15.sp, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    if (playback.sleepTimerEndMs != null) {
                        TextButton(
                            onClick = {
                                onSetSleepTimer(null)
                                showSleepDialog = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Huỷ hẹn giờ hiện tại", color = Color(0xFFFF7A7A), fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepDialog = false }) { Text("Đóng", color = OledColors.TextSecondary) }
            },
        )
    }

    if (showOffsetDialog) {
        AlertDialog(
            onDismissRequest = { showOffsetDialog = false },
            containerColor = OledColors.SurfaceElevated,
            title = { Text("${str.lyricsDelay} (${if (lyricsOffsetMs >= 0) "+" else ""}${lyricsOffsetMs}ms)", color = OledColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Tăng (+) nếu lời chạy chậm hơn nhạc, giảm (-) nếu lời chạy sớm hơn.", color = OledColors.TextSecondary, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(-500L, -100L, 0L, 100L, 500L).forEach { delta ->
                            val label = if (delta == 0L) "0" else if (delta > 0) "+$delta" else "$delta"
                            Text(
                                text = label,
                                color = if (delta == 0L) OledColors.Accent else OledColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .clickable {
                                        onChangeLyricsOffset(if (delta == 0L) 0L else lyricsOffsetMs + delta)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showOffsetDialog = false }) { Text("Xong", color = OledColors.Accent, fontWeight = FontWeight.Bold) }
            },
        )
    }

    BackHandler(enabled = toolsOpen || mode != PlayerMode.COVER) {
        if (toolsOpen) toolsOpen = false else mode = PlayerMode.COVER
    }

    val tint by animateColorAsState(
        targetValue = playback.accentTint,
        animationSpec = tween(if (lowSpec) 180 else 440),
        label = "playerTint",
    )
    val coverScale by animateFloatAsState(
        targetValue = if (playback.isPlaying) 1f else 0.93f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
        label = "coverScale",
    )

    val isCodingLyrics = lyricsStyle == LyricsStyle.CODING
    val lyricsTopBg = remember(tint, isCodingLyrics) { if (isCodingLyrics) Color(0xFF0A0C12) else lerp(Color(0xFF0A1613), tint, 0.72f) }
    val lyricsMidBg = remember(tint, isCodingLyrics) { if (isCodingLyrics) Color(0xFF090B10) else lerp(Color(0xFF091411), tint, 0.54f) }
    val lyricsBotBg = remember(tint, isCodingLyrics) { if (isCodingLyrics) Color(0xFF07090E) else lerp(Color(0xFF060E0C), tint, 0.34f) }

    val translucentActive = isTranslucentGlass && !lowSpec
    val translucentHasLiveBlur = translucentActive && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val bgBrush = when {
        translucentActive && mode == PlayerMode.LYRICS -> Brush.verticalGradient(
            0f to Color(if (translucentHasLiveBlur) 0x8A0D1018 else 0xC60D1018),
            0.55f to Color(if (translucentHasLiveBlur) 0x98090C12 else 0xD2090C12),
            1f to Color(if (translucentHasLiveBlur) 0xA806080D else 0xDC06080D),
        )
        translucentActive -> Brush.verticalGradient(
            0f to Color(if (translucentHasLiveBlur) 0x5C121620 else 0xA8121620),
            0.48f to Color(if (translucentHasLiveBlur) 0x700A0D14 else 0xBC0A0D14),
            1f to Color(if (translucentHasLiveBlur) 0x8606080D else 0xCC06080D),
        )
        mode == PlayerMode.LYRICS -> Brush.verticalGradient(0f to lyricsTopBg, 0.52f to lyricsMidBg, 1f to lyricsBotBg)
        isGlass -> Brush.verticalGradient(0f to tint.copy(alpha = 0.82f), 0.55f to lerp(Color(0xFF0B1017), tint, 0.28f), 1f to Color(0xFF05080D))
        else -> Brush.verticalGradient(0f to tint.copy(alpha = 0.68f), 0.50f to Color(0xFF0A0A0D), 1f to OledColors.Bg)
    }

    var scrubbing by remember { mutableStateOf(false) }
    var scrubMs by remember { mutableFloatStateOf(0f) }
    val durationMs = progress.durationMs.coerceAtLeast(1L)
    val displayPosMs = if (scrubbing) scrubMs.toLong() else progress.positionMs

    val pc = expandProgress.coerceIn(0f, 1f)
    val latestSheetDragDelta = rememberUpdatedState(onDragSheetDelta)
    val latestSheetDragRelease = rememberUpdatedState(onDragSheetRelease)
    val morphCornerDp = if (lowSpec) 0.dp else ((1f - pc) * 26f).dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                if (onDragSheetDelta != null && !lowSpec) {
                    val startY = if (miniStartTopPx > 0f) miniStartTopPx else size.height * 0.78f
                    val baseTy = startY * (1f - pc)
                    val rubberTy = when {
                        expandProgress > 1f -> -(expandProgress - 1f) * 40.dp.toPx()
                        expandProgress < 0f -> -expandProgress * 60.dp.toPx()
                        else -> 0f
                    }
                    translationY = baseTy + rubberTy
                    val sx = 1f - 0.06f * (1f - pc)
                    scaleX = sx
                    scaleY = 1f - 0.02f * (1f - pc)
                    alpha = (pc * 4.5f + 0.14f).coerceIn(0f, 1f)
                } else {
                    translationY = smoothDragY.coerceAtLeast(0f)
                    val dragProgress = (smoothDragY / 720f).coerceIn(0f, 0.35f)
                    alpha = 1f - dragProgress
                    if (!lowSpec && smoothDragY > 1f) {
                        val s = (1f - dragProgress * 0.16f).coerceIn(0.92f, 1f)
                        scaleX = s
                        scaleY = s
                    }
                }
            }
            .let { m -> if (morphCornerDp > 0.5.dp) m.clip(RoundedCornerShape(morphCornerDp)) else m }
            .let { m -> if (translucentActive) m else m.background(OledColors.Bg) }
            .background(bgBrush)
            .pointerInput(mode) {
                if (mode != PlayerMode.COVER) return@pointerInput
                val dismissThresholdPx = 72.dp.toPx()
                var lastMs = 0L
                var velYPxPerSec = 0f
                try {
                    detectVerticalDragGestures(
                        onDragStart = {
                            isDragging = true
                            velYPxPerSec = 0f
                            lastMs = android.os.SystemClock.uptimeMillis()
                        },
                        onDragEnd = {
                            isDragging = false
                            val rel = latestSheetDragRelease.value
                            if (rel != null) {
                                rel(velYPxPerSec)
                            } else if (rawDragY > dismissThresholdPx) {
                                onDismiss()
                            }
                            rawDragY = 0f
                        },
                        onDragCancel = {
                            isDragging = false
                            latestSheetDragRelease.value?.invoke(0f)
                            rawDragY = 0f
                        },
                        onVerticalDrag = { _, dragAmount ->
                            val now = android.os.SystemClock.uptimeMillis()
                            val dt = ((now - lastMs).coerceAtLeast(8L)) / 1000f
                            lastMs = now
                            velYPxPerSec = velYPxPerSec * 0.45f + (dragAmount / dt) * 0.55f
                            val deltaCb = latestSheetDragDelta.value
                            if (deltaCb != null) {
                                deltaCb(dragAmount)
                            } else {
                                rawDragY = (rawDragY + dragAmount).coerceAtLeast(0f)
                            }
                        },
                    )
                } finally {
                    isDragging = false
                    rawDragY = 0f
                }
            }
            .then(
                if (isLandscape) Modifier
                else Modifier.statusBarsPadding().navigationBarsPadding()
            ),
    ) {
        if (isMotionPro && !lowSpec && !(mode == PlayerMode.LYRICS && isCodingLyrics)) {
            MotionProFluidMeshBackground(
                accentTint = tint,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (isLandscape) {
            // Ở kiểu Chỉ Đĩa & Lyrics: tự ẩn toàn bộ nút sau 3.2 giây không chạm màn hình (chạm vào đĩa để hiện lại)
            LaunchedEffect(isLandscape, landscapeStyle, zenControlsVisible, zenTouchTick, toolsOpen, scrubbing) {
                if (isLandscape && landscapeStyle == LandscapePlayerStyle.MINIMAL_ZEN && zenControlsVisible && !toolsOpen && !scrubbing) {
                    delay(3_200L)
                    zenControlsVisible = false
                }
            }
            val showChrome = landscapeStyle == LandscapePlayerStyle.STANDARD || zenControlsVisible
            val bumpZen: () -> Unit = {
                if (landscapeStyle == LandscapePlayerStyle.MINIMAL_ZEN) {
                    zenControlsVisible = true
                    zenTouchTick += 1
                }
            }

            val vinylSide: @Composable (Modifier) -> Unit = { mod ->
                Column(
                    modifier = mod.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AnimatedVisibility(
                        visible = showChrome,
                        enter = fadeIn(tween(180)) + expandVertically(expandFrom = Alignment.Top),
                        exit = fadeOut(tween(220)) + shrinkVertically(shrinkTowards = Alignment.Top),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Thu nhỏ", tint = OledColors.TextPrimary, modifier = Modifier.size(26.dp))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x99121A26))
                                        .border(1.dp, OledColors.Accent.copy(alpha = 0.65f), CircleShape)
                                        .clickable(onClick = toggleLandscape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.ScreenRotation, contentDescription = "Xoay dọc", tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x99121A26))
                                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                        .clickable {
                                            bumpZen()
                                            toolsOpen = !toolsOpen
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = str.tools, tint = if (toolsOpen) OledColors.Accent else Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clickable(
                                indication = null,
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            ) {
                                if (landscapeStyle == LandscapePlayerStyle.MINIMAL_ZEN) {
                                    zenControlsVisible = !zenControlsVisible
                                    if (zenControlsVisible) zenTouchTick += 1
                                }
                            }
                            .padding(vertical = if (showChrome) 4.dp else 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val discSize = minOf(maxWidth, maxHeight) * if (showChrome) 0.92f else 0.94f
                        AnimatedContent(
                            targetState = track,
                            contentKey = { it.id },
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize().clipToBounds(),
                            transitionSpec = {
                                if (lowSpec) {
                                    fadeIn(tween(180)) togetherWith fadeOut(tween(150))
                                } else {
                                    (slideInHorizontally(tween(540, easing = smoothCoverEase)) { (it * 1.05f * trackAnimDir).toInt() } +
                                        scaleIn(initialScale = 0.86f, animationSpec = tween(540, easing = smoothCoverEase)) +
                                        fadeIn(tween(340))) togetherWith
                                        (slideOutHorizontally(tween(480, easing = smoothCoverEase)) { (-it * 1.05f * trackAnimDir).toInt() } +
                                            scaleOut(targetScale = 0.86f, animationSpec = tween(480, easing = smoothCoverEase)) +
                                            fadeOut(tween(340)))
                                }.using(SizeTransform(clip = true))
                            },
                            label = "landscapeCoverMorph",
                        ) { animTrack ->
                            VinylDiscStage(
                                artUrl = animTrack.highResThumb(600),
                                isPlaying = playback.isPlaying,
                                accent = tint,
                                onSingleTap = if (landscapeStyle == LandscapePlayerStyle.MINIMAL_ZEN) {
                                    {
                                        zenControlsVisible = !zenControlsVisible
                                        if (zenControlsVisible) zenTouchTick += 1
                                    }
                                } else null,
                                modifier = Modifier.size(discSize),
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = showChrome,
                        enter = fadeIn(tween(180)) + expandVertically(expandFrom = Alignment.Bottom),
                        exit = fadeOut(tween(220)) + shrinkVertically(shrinkTowards = Alignment.Bottom),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        color = OledColors.TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = track.artist,
                                        color = OledColors.Accent.copy(alpha = 0.92f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.clickable {
                                            bumpZen()
                                            onOpenArtist(track.artist)
                                        },
                                    )
                                }
                                IconButton(onClick = { bumpZen(); onToggleLike(track) }, modifier = Modifier.size(34.dp)) {
                                    Icon(
                                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Yêu thích",
                                        tint = if (isLiked) OledColors.Accent else OledColors.TextPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }

                            if (!lowSpec) {
                                MotionProWavySeekbar(
                                    positionMs = displayPosMs,
                                    durationMs = durationMs,
                                    isPlaying = playback.isPlaying,
                                    accentColor = Color.White,
                                    onScrub = {
                                        bumpZen()
                                        scrubbing = true
                                        scrubMs = it.toFloat()
                                    },
                                    onSeekFinished = {
                                        onSeek(it)
                                        scrubbing = false
                                        bumpZen()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp),
                                )
                            } else {
                                Slider(
                                    value = displayPosMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                                    onValueChange = {
                                        bumpZen()
                                        scrubbing = true
                                        scrubMs = it
                                    },
                                    onValueChangeFinished = {
                                        onSeek(scrubMs.toLong())
                                        scrubbing = false
                                        bumpZen()
                                    },
                                    valueRange = 0f..durationMs.toFloat(),
                                    colors = SliderDefaults.colors(
                                        thumbColor = OledColors.TextPrimary,
                                        activeTrackColor = OledColors.TextPrimary,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.22f),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(formatDuration((displayPosMs / 1000L).toInt()), color = OledColors.TextSecondary, fontSize = 10.sp)
                                Text(formatDuration((durationMs / 1000L).toInt()), color = OledColors.TextSecondary, fontSize = 10.sp)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                IconButton(onClick = { bumpZen(); onToggleShuffle() }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (playback.shuffle) OledColors.Accent else OledColors.TextSecondary, modifier = Modifier.size(19.dp))
                                }
                                IconButton(onClick = { bumpZen(); onPrev() }, modifier = Modifier.size(40.dp)) {
                                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = OledColors.TextPrimary, modifier = Modifier.size(28.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(if (isGlass) Color.White.copy(alpha = 0.92f) else OledColors.TextPrimary)
                                        .clickable { bumpZen(); onTogglePlay() },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (playback.isBuffering) {
                                        CircularProgressIndicator(color = Color.Black, strokeWidth = 2.4.dp, modifier = Modifier.size(20.dp))
                                    } else {
                                        Icon(
                                            imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play/Pause",
                                            tint = Color.Black,
                                            modifier = Modifier.size(26.dp),
                                        )
                                    }
                                }
                                IconButton(onClick = { bumpZen(); onNext() }, modifier = Modifier.size(40.dp)) {
                                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = OledColors.TextPrimary, modifier = Modifier.size(28.dp))
                                }
                                IconButton(onClick = { bumpZen(); onCycleRepeat() }, modifier = Modifier.size(34.dp)) {
                                    Icon(
                                        imageVector = if (playback.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                        contentDescription = "Repeat",
                                        tint = if (playback.repeatMode != RepeatMode.OFF) OledColors.Accent else OledColors.TextSecondary,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val lyricsSide: @Composable (Modifier) -> Unit = { mod ->
                Box(
                    modifier = mod
                        .fillMaxHeight()
                        .let { m ->
                            if (showChrome || isCodingLyrics) {
                                m.clip(RoundedCornerShape(if (isCodingLyrics) 16.dp else 24.dp))
                                    .background(if (isCodingLyrics) Color(0xFF0A0C12) else Color.Black.copy(alpha = 0.22f))
                                    .border(1.dp, if (isCodingLyrics) Color(0xFF1E2436) else Color.White.copy(alpha = 0.12f), RoundedCornerShape(if (isCodingLyrics) 16.dp else 24.dp))
                            } else m
                        },
                ) {
                    SyncedLyricsPanel(
                        trackTitle = track.title,
                        trackArtist = track.artist,
                        lyricsState = if (lyricsState.trackId == track.id) lyricsState else LyricsUiState(trackId = track.id, loading = true, data = null),
                        positionMs = progress.positionMs,
                        lyricsOffsetMs = lyricsOffsetMs,
                        playbackSpeed = playbackSpeed,
                        isPlaying = playback.isPlaying,
                        lyricsStyle = lyricsStyle,
                        lyricsColorHex = lyricsColorHex,
                        onToggleLyricsStyle = onToggleLyricsStyle,
                        onChangeLyricsColor = onChangeLyricsColor,
                        onSeek = onSeek,
                        onChangeLyricsOffset = onChangeLyricsOffset,
                        onCycleLyricsVersion = onCycleLyricsVersion,
                        showOffsetBar = false,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (landscapeLyricsOnLeft) {
                    lyricsSide(Modifier.weight(0.55f))
                    vinylSide(Modifier.weight(0.45f))
                } else {
                    vinylSide(Modifier.weight(0.45f))
                    lyricsSide(Modifier.weight(0.55f))
                }
            }
        } else AnimatedContent(
            targetState = mode == PlayerMode.LYRICS,
            transitionSpec = {
                if (lowSpec) fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                else (fadeIn(tween(240)) + scaleIn(initialScale = 0.97f, animationSpec = tween(240))) togetherWith
                    (fadeOut(tween(180)) + scaleOut(targetScale = 0.97f, animationSpec = tween(180)))
            },
            label = "lyricsFullscreenSwap",
            modifier = Modifier.fillMaxSize(),
        ) { isLyricsFull ->
            if (isLyricsFull) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                var pulled = 0f
                                detectVerticalDragGestures(
                                    onDragEnd = {
                                        if (pulled > 90f) mode = PlayerMode.COVER
                                        pulled = 0f
                                    },
                                    onDragCancel = { pulled = 0f },
                                    onVerticalDrag = { _, dragAmount -> if (dragAmount > 0f) pulled += dragAmount },
                                )
                            }
                            .clickable { mode = PlayerMode.COVER }
                            .padding(horizontal = 22.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.30f))
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CoverArt(url = track.highResThumb(200), size = 50.dp, cornerRadius = 11.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(2.dp))
                                Text(track.artist, color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = onToggleLyricsStyle, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = if (lyricsStyle == LyricsStyle.CODING) Icons.Rounded.Code else Icons.Rounded.Lyrics,
                                    contentDescription = "Đổi kiểu lời bài hát",
                                    tint = when (lyricsStyle) {
                                        LyricsStyle.CODING -> Color(0xFF61AFEF)
                                        LyricsStyle.FULL_LINE -> OledColors.Accent
                                        LyricsStyle.CLASSIC -> Color.White.copy(alpha = 0.72f)
                                    },
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                            IconButton(onClick = onTogglePlay, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = Color.White.copy(alpha = 0.88f),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            IconButton(onClick = { toolsOpen = !toolsOpen }, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.Tune, contentDescription = str.tools, tint = Color.White, modifier = Modifier.size(21.dp))
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        SyncedLyricsPanel(
                            trackTitle = track.title,
                            trackArtist = track.artist,
                            lyricsState = if (lyricsState.trackId == track.id) lyricsState else LyricsUiState(trackId = track.id, loading = true, data = null),
                            positionMs = progress.positionMs,
                            lyricsOffsetMs = lyricsOffsetMs,
                            playbackSpeed = playbackSpeed,
                            isPlaying = playback.isPlaying,
                            lyricsStyle = lyricsStyle,
                            lyricsColorHex = lyricsColorHex,
                            onToggleLyricsStyle = onToggleLyricsStyle,
                            onChangeLyricsColor = onChangeLyricsColor,
                            onSeek = onSeek,
                            onChangeLyricsOffset = onChangeLyricsOffset,
                            onCycleLyricsVersion = onCycleLyricsVersion,
                        )
                        if (!isCodingLyrics) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp)
                                    .align(Alignment.TopCenter)
                                    .background(Brush.verticalGradient(listOf(lyricsTopBg, Color.Transparent)))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isCodingLyrics) 44.dp else 72.dp)
                                .align(Alignment.BottomCenter)
                                .background(Brush.verticalGradient(listOf(Color.Transparent, lyricsBotBg)))
                        )
                    }
                }
            } else {
                val isCompactPlayer = LocalCompactPhone.current
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = if (isCompactPlayer) 18.dp else 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Thanh trên cùng: Thu xuống | Lời bài hát | 1 ổ Công cụ Liquid Glass duy nhất
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Thu nhỏ", tint = OledColors.TextPrimary, modifier = Modifier.size(30.dp))
                        }

                        val lyricsPillMod = if (isGlass) {
                            Modifier.glassSurface(cornerRadius = 20.dp, elevated = true, tint = tint)
                        } else {
                            Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                        }
                        Row(
                            modifier = lyricsPillMod
                                .clickable {
                                    toolsOpen = false
                                    mode = PlayerMode.LYRICS
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Lyrics, contentDescription = str.lyrics, tint = OledColors.TextPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(str.lyrics, color = OledColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Nhóm nút góc trên bên phải: Xoay ngang · Ổ Công cụ Liquid Glass (nút Tải gom gọn 1 chỗ bên trong)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .liquidPress(scaleDown = 0.90f, onClick = toggleLandscape)
                                    .clip(CircleShape)
                                    .background(Color(0xA6121216))
                                    .border(
                                        1.dp,
                                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.09f))),
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.ScreenRotation,
                                    contentDescription = "Xoay ngang",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .liquidPress(scaleDown = 0.90f) { toolsOpen = !toolsOpen }
                                    .clip(CircleShape)
                                    .background(Color(0xA6121216))
                                    .border(
                                        1.dp,
                                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.11f))),
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Tune,
                                    contentDescription = str.tools,
                                    tint = if (toolsOpen || vinylMode || playback.sleepTimerEndMs != null || mode == PlayerMode.QUEUE) OledColors.Accent else Color.White,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                    }

                    // Vùng sân khấu giữa: Ảnh bìa vuông / Đĩa nhạc xoay ↔ Hàng đợi
                    AnimatedContent(
                        targetState = mode,
                        transitionSpec = {
                            if (lowSpec) fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                            else (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220))) togetherWith
                                (fadeOut(tween(160)) + scaleOut(targetScale = 0.96f, animationSpec = tween(160)))
                        },
                        label = "playerStage",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) { stage ->
                        if (stage == PlayerMode.QUEUE) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(
                                        text = "${str.queue} (${playback.queue.size})",
                                        color = OledColors.TextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    val sourceBadge = playback.queueLabel?.takeIf { it.isNotBlank() }
                                    if (sourceBadge != null) {
                                        Text(
                                            text = "Đang khóa phát trong: $sourceBadge",
                                            color = OledColors.Accent,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(bottom = 12.dp),
                                ) {
                                    itemsIndexed(playback.queue, key = { i, t -> "${t.id}:$i" }) { index, item ->
                                        val isCur = index == playback.currentIndex
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    onSelectQueueIndex(index)
                                                    mode = PlayerMode.COVER
                                                }
                                                .padding(horizontal = 4.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            CoverArt(url = item.highResThumb(120), size = 44.dp, cornerRadius = 8.dp)
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.title,
                                                    color = if (isCur) OledColors.Accent else OledColors.TextPrimary,
                                                    fontSize = 14.sp,
                                                    fontWeight = if (isCur) FontWeight.Bold else FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = item.artist,
                                                    color = OledColors.TextSecondary,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            IconButton(
                                                onClick = { onMoveQueueItem(index, index - 1) },
                                                enabled = index > 0,
                                                modifier = Modifier.size(30.dp),
                                            ) {
                                                Icon(
                                                    Icons.Rounded.KeyboardArrowUp,
                                                    contentDescription = "Đưa lên",
                                                    tint = if (index > 0) OledColors.TextPrimary else OledColors.TextSecondary.copy(alpha = 0.25f),
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                            IconButton(
                                                onClick = { onMoveQueueItem(index, index + 1) },
                                                enabled = index < playback.queue.lastIndex,
                                                modifier = Modifier.size(30.dp),
                                            ) {
                                                Icon(
                                                    Icons.Rounded.KeyboardArrowDown,
                                                    contentDescription = "Đưa xuống",
                                                    tint = if (index < playback.queue.lastIndex) OledColors.TextPrimary else OledColors.TextSecondary.copy(alpha = 0.25f),
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                            IconButton(
                                                onClick = { onRemoveQueueIndex(index) },
                                                modifier = Modifier.size(30.dp),
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Close,
                                                    contentDescription = "Gỡ khỏi hàng đợi",
                                                    tint = Color(0xFFFF8A80),
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            val coverSwipeRaw = remember { mutableFloatStateOf(0f) }
                            val coverSwipeSmooth by animateFloatAsState(
                                targetValue = if (lowSpec) 0f else coverSwipeRaw.floatValue,
                                animationSpec = LiquidMotionSpecs.coverSnapSpring,
                                label = "coverSwipeX",
                            )
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 4.dp)
                                    .let { m ->
                                        if (lowSpec) m
                                        else m.pointerInput(track.id) {
                                            val swipeThresholdPx = 72.dp.toPx()
                                            val maxDragPx = 120.dp.toPx()
                                            try {
                                                detectHorizontalDragGestures(
                                                    onDragEnd = {
                                                        val dx = coverSwipeRaw.floatValue
                                                        coverSwipeRaw.floatValue = 0f
                                                        if (dx < -swipeThresholdPx) onNext()
                                                        else if (dx > swipeThresholdPx) onPrev()
                                                    },
                                                    onDragCancel = { coverSwipeRaw.floatValue = 0f },
                                                    onHorizontalDrag = { change, dragAmount ->
                                                        change.consume()
                                                        coverSwipeRaw.floatValue = (coverSwipeRaw.floatValue + dragAmount * 0.85f).coerceIn(-maxDragPx, maxDragPx)
                                                    },
                                                )
                                            } finally {
                                                coverSwipeRaw.floatValue = 0f
                                            }
                                        }
                                    }
                                    .graphicsLayer {
                                        if (!lowSpec) {
                                            translationX = coverSwipeSmooth
                                            rotationZ = (coverSwipeSmooth / 34f).coerceIn(-6.5f, 6.5f)
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                val stageSide = minOf(maxWidth * 0.86f, maxHeight * 0.94f).coerceAtLeast(140.dp)
                                AnimatedContent(
                                    targetState = track,
                                    contentKey = { it.id },
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize().clipToBounds(),
                                    transitionSpec = {
                                        if (lowSpec) {
                                            fadeIn(tween(180)) togetherWith fadeOut(tween(150))
                                        } else {
                                            (slideInHorizontally(tween(540, easing = smoothCoverEase)) { (it * 1.05f * trackAnimDir).toInt() } +
                                                scaleIn(initialScale = 0.86f, animationSpec = tween(540, easing = smoothCoverEase)) +
                                                fadeIn(tween(340))) togetherWith
                                                (slideOutHorizontally(tween(480, easing = smoothCoverEase)) { (-it * 1.05f * trackAnimDir).toInt() } +
                                                    scaleOut(targetScale = 0.86f, animationSpec = tween(480, easing = smoothCoverEase)) +
                                                    fadeOut(tween(340)))
                                        }.using(SizeTransform(clip = true))
                                    },
                                    label = "portraitCoverMorph",
                                ) { animTrack ->
                                    if (vinylMode) {
                                        Box(modifier = Modifier.size(stageSide), contentAlignment = Alignment.Center) {
                                            VinylDiscStage(
                                                artUrl = animTrack.highResThumb(600),
                                                isPlaying = playback.isPlaying,
                                                accent = tint,
                                            )
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(stageSide)
                                                .graphicsLayer {
                                                    scaleX = coverScale
                                                    scaleY = coverScale
                                                }
                                                .clip(RoundedCornerShape(22.dp))
                                                .background(OledColors.SurfaceElevated)
                                                .let { m ->
                                                    if (isGlass) m.border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(22.dp)) else m
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            val artUrl = animTrack.highResThumb(600)
                                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = OledColors.TextSecondary.copy(alpha = 0.5f), modifier = Modifier.size(72.dp))
                                            if (!artUrl.isNullOrBlank()) {
                                                AsyncImage(
                                                    model = ImageRequest.Builder(LocalContext.current).data(artUrl).crossfade(false).build(),
                                                    contentDescription = animTrack.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tên bài + huy hiệu chất lượng + nghệ sĩ + số lần nghe (lướt đồng bộ cùng ảnh bìa)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AnimatedContent(
                            targetState = track,
                            contentKey = { it.id },
                            transitionSpec = {
                                if (lowSpec) {
                                    fadeIn(tween(140)) togetherWith fadeOut(tween(110))
                                } else {
                                    (fadeIn(tween(340, easing = smoothCoverEase)) +
                                        slideInVertically(tween(340, easing = smoothCoverEase)) { (it * 0.22f * trackAnimDir).toInt() }) togetherWith
                                        (fadeOut(tween(200, easing = smoothCoverEase)) +
                                            slideOutVertically(tween(200, easing = smoothCoverEase)) { (-it * 0.16f * trackAnimDir).toInt() })
                                }
                            },
                            label = "trackMetaMorph",
                            modifier = Modifier.weight(1f),
                        ) { animTrack ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = animTrack.title,
                                        color = OledColors.TextPrimary,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    playback.audioBadge?.let { badge ->
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = badge,
                                            color = Color.White.copy(alpha = 0.88f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.White.copy(alpha = 0.14f))
                                                .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(6.dp))
                                                .clickable(onClick = onOpenStreamSelector)
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                val animCount = playCountOf(animTrack.id)
                                val countPart = if (animCount > 0) " · $animCount ${str.playsUnit}" else ""
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenArtist(animTrack.artist) }
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${animTrack.artist}$countPart",
                                        color = OledColors.Accent.copy(alpha = 0.92f),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    Icon(
                                        Icons.Rounded.ChevronRight,
                                        contentDescription = "Xem nghệ sĩ",
                                        tint = OledColors.Accent.copy(alpha = 0.8f),
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onDislike(track) }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Rounded.ThumbDownOffAlt, contentDescription = "Không thích", tint = OledColors.TextSecondary, modifier = Modifier.size(21.dp))
                        }
                        IconButton(onClick = { onToggleLike(track) }, modifier = Modifier.size(40.dp)) {
                            Icon(
                                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Yêu thích",
                                tint = if (isLiked) OledColors.Accent else OledColors.TextPrimary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }

                    // Hàng thao tác nhanh: Đánh giá ★ · Chia sẻ bạn bè · + Playlist · Offline
                    val playerActions = LocalTrackQuickActions.current
                    val isCurOffline = playerActions != null && track.id in playerActions.downloadedIds
                    val curDlPct = playerActions?.activeDownloads?.get(track.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SmallPlayerPill(icon = Icons.Rounded.Star, label = str.reviews, tint = OledColors.TextPrimary) {
                            onOpenReview(track)
                        }
                        SmallPlayerPill(icon = Icons.Rounded.Share, label = "Chia sẻ", tint = OledColors.Accent) {
                            onOpenShare(track)
                        }
                        SmallPlayerPill(icon = Icons.Rounded.PlaylistAdd, label = "Playlist", tint = Color.White) {
                            onAddToPlaylist(track)
                        }
                        SmallPlayerPill(
                            icon = Icons.Rounded.Groups,
                            label = if (jamActive) "Jam ●" else "Jam",
                            tint = if (jamActive) OledColors.Accent else Color.White,
                        ) {
                            onOpenJam()
                        }
                        if (playerActions != null && track.source == TrackSource.YOUTUBE) {
                            SmallPlayerPill(
                                icon = if (isCurOffline) Icons.Rounded.CloudDone else Icons.Rounded.Download,
                                label = when {
                                    curDlPct != null -> "$curDlPct%"
                                    isCurOffline -> "Offline"
                                    else -> "Tải"
                                },
                                tint = if (isCurOffline || curDlPct != null) OledColors.Accent else Color.White,
                            ) {
                                if (curDlPct == null) {
                                    if (isCurOffline) playerActions.onDeleteOffline(track)
                                    else playerActions.onDownloadOffline(track)
                                }
                            }
                        }
                    }

                    if (playback.error != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(playback.error, color = Color(0xFFFF7A7A), fontSize = 12.sp, maxLines = 2)
                    }

                    Spacer(Modifier.height(4.dp))

                    if (!lowSpec) {
                        MotionProWavySeekbar(
                            positionMs = displayPosMs,
                            durationMs = durationMs,
                            isPlaying = playback.isPlaying,
                            accentColor = Color.White,
                            onScrub = {
                                scrubbing = true
                                scrubMs = it.toFloat()
                            },
                            onSeekFinished = {
                                onSeek(it)
                                scrubbing = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        Slider(
                            value = displayPosMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                            onValueChange = {
                                scrubbing = true
                                scrubMs = it
                            },
                            onValueChangeFinished = {
                                onSeek(scrubMs.toLong())
                                scrubbing = false
                            },
                            valueRange = 0f..durationMs.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = OledColors.TextPrimary,
                                activeTrackColor = OledColors.TextPrimary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.22f),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(formatDuration((displayPosMs / 1000L).toInt()), color = OledColors.TextSecondary, fontSize = 12.sp)
                        Text(formatDuration((durationMs / 1000L).toInt()), color = OledColors.TextSecondary, fontSize = 12.sp)
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .liquidPress(scaleDown = 0.88f, onClick = onToggleShuffle),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (playback.shuffle) OledColors.Accent else OledColors.TextSecondary, modifier = Modifier.size(24.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .liquidPress(scaleDown = 0.86f, onClick = onPrev),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = OledColors.TextPrimary, modifier = Modifier.size(36.dp))
                        }
                        val playCorner by animateDpAsState(
                            targetValue = if (!lowSpec && playback.isPlaying) 21.dp else 32.dp,
                            animationSpec = if (lowSpec) LiquidMotionSpecs.lowSpecDpTween else LiquidMotionSpecs.playMorphSpring,
                            label = "playSquircleMorph",
                        )
                        val playShape = RoundedCornerShape(playCorner)
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .liquidPress(scaleDown = 0.90f, onClick = onTogglePlay)
                                .clip(playShape)
                                .background(if (isGlass) Color.White.copy(alpha = 0.94f) else OledColors.TextPrimary),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (playback.isBuffering) {
                                CircularProgressIndicator(color = Color.Black, strokeWidth = 2.8.dp, modifier = Modifier.size(26.dp))
                            } else {
                                AnimatedContent(
                                    targetState = playback.isPlaying,
                                    transitionSpec = {
                                        if (lowSpec) fadeIn(tween(80)) togetherWith fadeOut(tween(60))
                                        else (scaleIn(LiquidMotionSpecs.pressSpring, initialScale = 0.72f) + fadeIn(tween(120))) togetherWith
                                            (fadeOut(tween(90)))
                                    },
                                    label = "playIconMorph",
                                ) { playing ->
                                    Icon(
                                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = Color.Black,
                                        modifier = Modifier.size(35.dp),
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .liquidPress(scaleDown = 0.86f, onClick = onNext),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = OledColors.TextPrimary, modifier = Modifier.size(36.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .liquidPress(scaleDown = 0.88f, onClick = onCycleRepeat),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (playback.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                contentDescription = "Repeat",
                                tint = if (playback.repeatMode != RepeatMode.OFF) OledColors.Accent else OledColors.TextSecondary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }
        }

        // Thanh công cụ nổi dạng Liquid Glass gom Đĩa nhạc xoay · Hẹn giờ · Hàng đợi · Chỉnh ±ms
        AnimatedVisibility(
            visible = toolsOpen,
            enter = fadeIn(tween(160)) + expandVertically(expandFrom = Alignment.Top),
            exit = fadeOut(tween(120)) + shrinkVertically(shrinkTowards = Alignment.Top),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .then(
                    if (isLandscape) Modifier.windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    else Modifier
                )
                .padding(top = if (isLandscape) 48.dp else 60.dp, end = 20.dp),
        ) {
            Column(
                modifier = Modifier
                    .width(214.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xCC0D0D10))
                    .background(
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.04f), Color.White.copy(alpha = 0.01f))
                        )
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.09f), Color.White.copy(alpha = 0.20f))),
                        RoundedCornerShape(22.dp),
                    )
                    .padding(vertical = 8.dp, horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                LiquidToolItem(
                    icon = Icons.Rounded.Album,
                    label = if (vinylMode) "${str.vinylMode}: Bật" else str.vinylMode,
                    active = vinylMode,
                ) {
                    onToggleVinylMode()
                    mode = PlayerMode.COVER
                    toolsOpen = false
                }
                LiquidToolItem(
                    icon = if (isCodingLyrics) Icons.Rounded.Code else Icons.Rounded.Lyrics,
                    label = when (lyricsStyle) {
                        LyricsStyle.CLASSIC -> "Lyrics: Từng chữ"
                        LyricsStyle.FULL_LINE -> "Lyrics: Hiện cả dòng"
                        LyricsStyle.CODING -> "Lyrics: Coding IDE"
                    },
                    active = lyricsStyle != LyricsStyle.CLASSIC,
                ) {
                    onToggleLyricsStyle()
                    if (!isLandscape) mode = PlayerMode.LYRICS
                    toolsOpen = false
                }
                LiquidToolItem(
                    icon = Icons.Rounded.Bedtime,
                    label = if (playback.sleepTimerEndMs != null) "${str.sleepTimer}: Đang bật" else str.sleepTimer,
                    active = playback.sleepTimerEndMs != null,
                ) {
                    toolsOpen = false
                    showSleepDialog = true
                }
                LiquidToolItem(
                    icon = Icons.Rounded.QueueMusic,
                    label = "${str.queue} (${playback.queue.size})",
                    active = mode == PlayerMode.QUEUE,
                ) {
                    mode = if (mode == PlayerMode.QUEUE) PlayerMode.COVER else PlayerMode.QUEUE
                    toolsOpen = false
                }
                LiquidToolItem(
                    icon = Icons.Rounded.Speed,
                    label = "${str.lyricsDelay} (${if (lyricsOffsetMs >= 0) "+" else ""}${lyricsOffsetMs}ms)",
                    active = lyricsOffsetMs != 0L,
                ) {
                    toolsOpen = false
                    showOffsetDialog = true
                }
                LiquidToolItem(
                    icon = Icons.Rounded.ScreenRotation,
                    label = if (isLandscape) "Xoay về dọc" else "Xoay ngang (Đĩa + Lời)",
                    active = isLandscape,
                ) {
                    toolsOpen = false
                    toggleLandscape()
                }
                LiquidToolItem(
                    icon = Icons.Rounded.Download,
                    label = "Lưu Đĩa & Lyrics (1080p)",
                    active = false,
                ) {
                    toolsOpen = false
                    exportAspect = if (isLandscape) ExportAspect.LANDSCAPE_16_9 else ExportAspect.PORTRAIT_9_16
                    exportStartSec = (progress.positionMs / 1000L).toInt()
                    exportPreviewPosMs = progress.positionMs
                    exportPreviewPlaying = false
                    exportStatus = null
                    showExportDialog = true
                }
                LiquidToolItem(
                    icon = Icons.Rounded.Equalizer,
                    label = "Audio Lab · EQ & Bass",
                    active = false,
                ) {
                    toolsOpen = false
                    onOpenAudioLab()
                }
            }
        }
    }
}

@Composable
private fun LiquidToolItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) OledColors.Accent.copy(alpha = 0.18f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (active) OledColors.Accent else Color.White, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            color = if (active) OledColors.Accent else Color.White,
            fontSize = 13.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SmallPlayerPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Đĩa nhạc xoay Vinyl sống động: xoay liên tục khi phát, hỗ trợ chụm 2 ngón phóng to/thu nhỏ hoặc chạm đúp để zoom nhanh. */
@Composable
private fun VinylDiscStage(
    artUrl: String?,
    isPlaying: Boolean,
    accent: Color,
    onSingleTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
        .fillMaxWidth(0.84f)
        .aspectRatio(1f),
) {
    var angle by remember { mutableFloatStateOf(0f) }
    var targetScale by remember { mutableFloatStateOf(1f) }
    val smoothScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
        label = "vinylZoom",
    )
    val lowSpec = LocalLowSpecMode.current
    LaunchedEffect(isPlaying, lowSpec) {
        if (!isPlaying) return@LaunchedEffect
        var lastNs = System.nanoTime()
        while (true) {
            withFrameNanos { now ->
                val dt = ((now - lastNs) / 1_000_000_000f).coerceIn(0f, 0.08f)
                lastNs = now
                // 32 độ/giây (mượt như đĩa than 33 vòng/phút)
                angle = (angle + dt * 32f) % 360f
            }
        }
    }

    Box(
        modifier = modifier
            // Chỉ bắt cử chỉ phóng to/thu nhỏ khi có 2 ngón chạm để không cản vuốt 1 ngón đóng trình phát
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        if (event.changes.count { it.pressed } >= 2) {
                            val zoom = event.calculateZoom()
                            if (zoom != 1f) {
                                targetScale = (targetScale * zoom).coerceIn(0.72f, 1.35f)
                                event.changes.forEach { it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .pointerInput(onSingleTap) {
                detectTapGestures(
                    onTap = { onSingleTap?.invoke() },
                    onDoubleTap = {
                        targetScale = if (targetScale > 1.08f || targetScale < 0.92f) 1f else 1.22f
                    },
                )
            }
            .graphicsLayer {
                rotationZ = angle
                scaleX = smoothScale
                scaleY = smoothScale
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFF15171D),
                    0.70f to Color(0xFF0A0B0F),
                    0.96f to Color(0xFF1A1E26),
                    1.0f to accent.copy(alpha = 0.55f),
                ),
                radius = r,
            )
            // Vòng rãnh đĩa than nhẹ
            listOf(0.88f, 0.78f, 0.68f).forEach { frac ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = r * frac,
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            }
        }
        // Ảnh bìa tròn ở tâm đĩa
        Box(
            modifier = Modifier
                .fillMaxWidth(0.58f)
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(OledColors.SurfaceElevated)
                .border(2.dp, Color.White.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!artUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(artUrl).crossfade(160).build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(44.dp))
            }
            // Lỗ trục giữa đĩa than
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF08090C))
                    .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            )
        }
    }
}

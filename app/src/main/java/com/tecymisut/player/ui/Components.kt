package com.tecymisut.player.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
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
import com.tecymisut.player.model.LandscapePlayerStyle
import com.tecymisut.player.model.LyricsStyle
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
    modifier: Modifier = Modifier,
) {
    val str = LocalStrings.current
    val quickPl = LocalQuickPlaylist.current
    val quickActive = quickPl?.targetPlaylist != null
    val inQuickTarget = quickActive && track.id in quickPl!!.targetTrackIds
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
                if (track.source == TrackSource.LOCAL || track.source == TrackSource.COMMUNITY) {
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
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = if (inQuickTarget) Icons.Rounded.PlaylistAddCheck else Icons.Rounded.PlaylistAdd,
                    contentDescription = "Thêm nhanh vào playlist",
                    tint = when {
                        inQuickTarget -> OledColors.Accent
                        quickActive -> Color.White.copy(alpha = 0.92f)
                        else -> OledColors.TextSecondary.copy(alpha = 0.65f)
                    },
                    modifier = Modifier.size(20.dp),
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
            IconButton(onClick = onDislike, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.ThumbDownOffAlt,
                    contentDescription = "Không thích",
                    tint = OledColors.TextSecondary.copy(alpha = 0.55f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        IconButton(onClick = onToggleLike, modifier = Modifier.size(38.dp)) {
            Icon(
                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Thích",
                tint = if (isLiked) OledColors.Accent else OledColors.TextSecondary.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp),
            )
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
) {
    val track = playback.currentTrack ?: return
    val uiStyle = LocalUiStyle.current
    val isGlass = uiStyle == UiStyle.LIQUID_GLASS
    val isClassic = uiStyle == UiStyle.CLASSIC
    val bgTint by animateColorAsState(
        targetValue = playback.accentTint.copy(alpha = if (isClassic) 0.34f else 0f),
        animationSpec = tween(360),
        label = "miniTint",
    )
    val frac = if (progress.durationMs > 0L) {
        (progress.positionMs.toFloat() / progress.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .glassSurface(
                cornerRadius = if (isClassic) 18.dp else 14.dp,
                elevated = true,
                tint = if (isGlass) playback.accentTint else Color.Transparent,
                showBorderInDefault = !isClassic,
            )
            .let { m -> if (isClassic) m.background(bgTint) else m }
            .clickable(onClick = onOpenFull),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CoverArt(url = track.highResThumb(160), size = 42.dp, cornerRadius = 8.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = OledColors.TextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist,
                    color = OledColors.TextSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (playback.isBuffering) {
                CircularProgressIndicator(
                    color = OledColors.TextPrimary,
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
                        tint = OledColors.TextPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = OledColors.TextPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        LinearProgressIndicator(
            progress = { frac },
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp),
            color = OledColors.TextPrimary.copy(alpha = 0.9f),
            trackColor = Color.White.copy(alpha = 0.08f),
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
    onSetSleepTimer: (Int?) -> Unit,
    onToggleVinylMode: () -> Unit,
    onToggleLyricsStyle: () -> Unit = {},
    onChangeLyricsOffset: (Long) -> Unit,
    onCycleLyricsVersion: () -> Unit = {},
    onOpenReview: (Track) -> Unit,
    onOpenShare: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenAudioLab: () -> Unit,
) {
    val track = playback.currentTrack ?: return
    val isGlass = LocalUiStyle.current == UiStyle.LIQUID_GLASS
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

    val bgBrush = when {
        mode == PlayerMode.LYRICS -> Brush.verticalGradient(0f to lyricsTopBg, 0.52f to lyricsMidBg, 1f to lyricsBotBg)
        isGlass -> Brush.verticalGradient(0f to tint.copy(alpha = 0.82f), 0.55f to lerp(Color(0xFF0B1017), tint, 0.28f), 1f to Color(0xFF05080D))
        else -> Brush.verticalGradient(0f to tint.copy(alpha = 0.68f), 0.50f to Color(0xFF0A0A0D), 1f to OledColors.Bg)
    }

    var scrubbing by remember { mutableStateOf(false) }
    var scrubMs by remember { mutableFloatStateOf(0f) }
    val durationMs = progress.durationMs.coerceAtLeast(1L)
    val displayPosMs = if (scrubbing) scrubMs.toLong() else progress.positionMs

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = smoothDragY.coerceAtLeast(0f)
                val dragProgress = (smoothDragY / 720f).coerceIn(0f, 0.35f)
                alpha = 1f - dragProgress
            }
            .background(OledColors.Bg)
            .background(bgBrush)
            .pointerInput(mode) {
                if (mode != PlayerMode.COVER) return@pointerInput
                detectVerticalDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = {
                        isDragging = false
                        if (rawDragY > 170f) onDismiss()
                        rawDragY = 0f
                    },
                    onDragCancel = {
                        isDragging = false
                        rawDragY = 0f
                    },
                    onVerticalDrag = { _, dragAmount ->
                        rawDragY = (rawDragY + dragAmount).coerceAtLeast(0f)
                    },
                )
            }
            .then(
                if (isLandscape) Modifier
                else Modifier.statusBarsPadding().navigationBarsPadding()
            ),
    ) {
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
                        VinylDiscStage(
                            artUrl = track.highResThumb(600),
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
                        onToggleLyricsStyle = onToggleLyricsStyle,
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
                            onToggleLyricsStyle = onToggleLyricsStyle,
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
                                    .clip(CircleShape)
                                    .background(Color(0xA6121A26))
                                    .border(
                                        1.dp,
                                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.10f))),
                                        CircleShape,
                                    )
                                    .clickable(onClick = toggleLandscape),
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
                                    .clip(CircleShape)
                                    .background(Color(0xA6121A26))
                                    .border(
                                        1.dp,
                                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.44f), Color.White.copy(alpha = 0.12f))),
                                        CircleShape,
                                    )
                                    .clickable { toolsOpen = !toolsOpen },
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
                                        TrackRow(
                                            track = item,
                                            isActive = index == playback.currentIndex,
                                            isLiked = item.id in likedIds,
                                            playCount = playCountOf(item.id),
                                            onClick = {
                                                onSelectQueueIndex(index)
                                                mode = PlayerMode.COVER
                                            },
                                            onToggleLike = { onToggleLike(item) },
                                            onDislike = { onDislike(item) },
                                        )
                                    }
                                }
                            }
                        } else {
                            BoxWithConstraints(
                                modifier = Modifier.fillMaxSize().padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                val stageSide = minOf(maxWidth * 0.86f, maxHeight * 0.94f).coerceAtLeast(140.dp)
                                if (vinylMode) {
                                    Box(modifier = Modifier.size(stageSide), contentAlignment = Alignment.Center) {
                                        VinylDiscStage(
                                            artUrl = track.highResThumb(600),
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
                                        val artUrl = track.highResThumb(600)
                                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = OledColors.TextSecondary.copy(alpha = 0.5f), modifier = Modifier.size(72.dp))
                                        if (!artUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = ImageRequest.Builder(LocalContext.current).data(artUrl).crossfade(160).build(),
                                                contentDescription = track.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tên bài + huy hiệu chất lượng + nghệ sĩ + số lần nghe
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = track.title,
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
                                        color = Color.White.copy(alpha = 0.86f),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            val countPart = if (playCount > 0) " · $playCount ${str.playsUnit}" else ""
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onOpenArtist(track.artist) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${track.artist}$countPart",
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

                    // Hàng thao tác nhanh: Đánh giá ★ · Chia sẻ bạn bè · + Playlist
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SmallPlayerPill(icon = Icons.Rounded.Star, label = str.reviews, tint = Color(0xFFFFD54F)) {
                            onOpenReview(track)
                        }
                        SmallPlayerPill(icon = Icons.Rounded.Share, label = "Chia sẻ", tint = OledColors.Accent) {
                            onOpenShare(track)
                        }
                        SmallPlayerPill(icon = Icons.Rounded.PlaylistAdd, label = "Playlist", tint = Color.White) {
                            onAddToPlaylist(track)
                        }
                    }

                    if (playback.error != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(playback.error, color = Color(0xFFFF7A7A), fontSize = 12.sp, maxLines = 2)
                    }

                    Spacer(Modifier.height(4.dp))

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
                        IconButton(onClick = onToggleShuffle) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (playback.shuffle) OledColors.Accent else OledColors.TextSecondary, modifier = Modifier.size(24.dp))
                        }
                        IconButton(onClick = onPrev, modifier = Modifier.size(52.dp)) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = OledColors.TextPrimary, modifier = Modifier.size(36.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(if (isGlass) Color.White.copy(alpha = 0.92f) else OledColors.TextPrimary)
                                .clickable(onClick = onTogglePlay),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (playback.isBuffering) {
                                CircularProgressIndicator(color = Color.Black, strokeWidth = 2.8.dp, modifier = Modifier.size(26.dp))
                            } else {
                                Icon(
                                    imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = Color.Black,
                                    modifier = Modifier.size(35.dp),
                                )
                            }
                        }
                        IconButton(onClick = onNext, modifier = Modifier.size(52.dp)) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = OledColors.TextPrimary, modifier = Modifier.size(36.dp))
                        }
                        IconButton(onClick = onCycleRepeat) {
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
                    .background(Color(0xCC0D131C))
                    .background(
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.18f), tint.copy(alpha = 0.14f), Color.White.copy(alpha = 0.03f))
                        )
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.22f))),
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

@Composable
private fun SyncedLyricsPanel(
    trackTitle: String = "",
    trackArtist: String = "",
    lyricsState: LyricsUiState,
    positionMs: Long,
    lyricsOffsetMs: Long,
    playbackSpeed: Float = 1.0f,
    isPlaying: Boolean,
    lyricsStyle: LyricsStyle = LyricsStyle.CLASSIC,
    onToggleLyricsStyle: () -> Unit = {},
    onSeek: (Long) -> Unit,
    onChangeLyricsOffset: (Long) -> Unit,
    onCycleLyricsVersion: () -> Unit = {},
    showOffsetBar: Boolean = true,
) {
    if (lyricsState.loading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp)
        }
        return
    }
    val data = lyricsState.data
    if (data == null || data.lines.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Chưa tìm thấy lời cho bài hát này",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    val lowSpec = LocalLowSpecMode.current
    val safeSpeed = playbackSpeed.coerceIn(0.5f, 2.0f)
    var smoothPosMs by remember { mutableLongStateOf(positionMs) }
    LaunchedEffect(positionMs, isPlaying, safeSpeed) {
        smoothPosMs = positionMs
        if (!isPlaying) return@LaunchedEffect
        val anchorNano = System.nanoTime()
        while (true) {
            withFrameNanos { now ->
                val rawDeltaMs = ((now - anchorNano) / 1_000_000L).coerceIn(0L, 1200L)
                smoothPosMs = positionMs + (rawDeltaMs * safeSpeed).toLong()
            }
        }
    }

    val adjustedPosMs = (smoothPosMs + lyricsOffsetMs).coerceAtLeast(0L)
    val activeIdx = remember(data, adjustedPosMs) {
        if (data.synced) LyricsClient.activeLineIndex(data.lines, adjustedPosMs) else -1
    }

    if (lyricsStyle == LyricsStyle.CODING) {
        CodingLyricsPanel(
            trackTitle = trackTitle,
            trackArtist = trackArtist,
            trackId = lyricsState.trackId.orEmpty(),
            data = data,
            versionIndex = lyricsState.versionIndex,
            adjustedPosMs = adjustedPosMs,
            activeIdx = activeIdx,
            lyricsOffsetMs = lyricsOffsetMs,
            lowSpec = lowSpec,
            showOffsetBar = showOffsetBar,
            onToggleLyricsStyle = onToggleLyricsStyle,
            onSeek = onSeek,
            onChangeLyricsOffset = onChangeLyricsOffset,
            onCycleLyricsVersion = onCycleLyricsVersion,
        )
        return
    }

    val listState = rememberLazyListState()
    LaunchedEffect(lyricsState.trackId) {
        listState.scrollToItem(0)
    }
    val supportsHardwareBlur = !lowSpec && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val appleEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    LaunchedEffect(activeIdx, data.lines) {
        if (activeIdx < 0) return@LaunchedEffect
        val visible = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == activeIdx }
        if (visible != null) {
            val desiredTop = (listState.layoutInfo.viewportSize.height * 0.27f).roundToInt()
            val delta = (visible.offset - desiredTop).toFloat()
            if (abs(delta) > 2f) {
                listState.animateScrollBy(
                    value = delta,
                    animationSpec = if (lowSpec) {
                        tween(durationMillis = 320, easing = appleEase)
                    } else {
                        spring(dampingRatio = 0.90f, stiffness = 175f)
                    },
                )
            }
        } else {
            listState.animateScrollToItem(index = (activeIdx - 1).coerceAtLeast(0))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 240.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
        itemsIndexed(data.lines, key = { i, l -> "${l.timeMs}:$i" }) { index, line ->
            val isActive = !data.synced || index == activeIdx
            val isPast = data.synced && activeIdx >= 0 && index < activeIdx
            val dist = if (activeIdx >= 0) abs(index - activeIdx) else 0

            val targetAlpha = when {
                !data.synced -> 0.90f
                isActive -> 1f
                isPast && dist == 1 -> 0.20f
                isPast -> 0.11f
                dist == 1 -> 0.36f
                dist == 2 -> 0.23f
                dist == 3 -> 0.16f
                else -> 0.11f
            }
            val targetBlur = when {
                !data.synced || !supportsHardwareBlur -> 0.dp
                isActive -> 0.dp
                isPast && dist == 1 -> 1.8.dp
                isPast -> 3.4.dp
                dist == 1 -> 1.4.dp
                dist == 2 -> 2.6.dp
                dist == 3 -> 3.6.dp
                else -> 4.6.dp
            }

            // Giữ kích thước chữ & chiều cao dòng cố định, chỉ chuyển mượt bằng GPU scale/alpha/blur -> 0 giật layout khi đổi câu
            val smoothAlpha by animateFloatAsState(
                targetValue = targetAlpha,
                animationSpec = tween(if (lowSpec) 180 else 520, easing = appleEase),
                label = "lyricAlpha",
            )
            val activeBlend by animateFloatAsState(
                targetValue = if (data.synced && isActive) 1f else 0f,
                animationSpec = tween(if (lowSpec) 160 else 440, easing = appleEase),
                label = "lyricActiveBlend",
            )
            val blurDp by animateDpAsState(
                targetValue = targetBlur,
                animationSpec = tween(if (lowSpec) 0 else 520, easing = appleEase),
                label = "lyricBlur",
            )
            val scale by animateFloatAsState(
                targetValue = if (data.synced && isActive) 1.04f else 0.91f,
                animationSpec = if (lowSpec) {
                    tween(180, easing = appleEase)
                } else {
                    spring(dampingRatio = 0.86f, stiffness = 215f)
                },
                label = "lyricScale",
            )
            val liftY by animateFloatAsState(
                targetValue = when {
                    !data.synced || isActive -> 0f
                    isPast -> -6f
                    else -> 6f
                },
                animationSpec = tween(if (lowSpec) 180 else 520, easing = appleEase),
                label = "lyricLift",
            )

            // Kiểu FULL_LINE sáng trọn 1 hàng luôn; kiểu CLASSIC lướt sáng ngang mềm từng ký tự
            val displayAnnotated = if (lyricsStyle == LyricsStyle.CLASSIC && data.synced && (isActive || activeBlend > 0.02f)) {
                val nextStart = data.lines.getOrNull(index + 1)?.timeMs ?: (line.timeMs + 4200L)
                val lineDurMs = (nextStart - line.timeMs).coerceIn(1400L, 7500L)
                val rawProgress = if (isActive) {
                    ((adjustedPosMs - line.timeMs).toFloat() / (lineDurMs * 0.90f)).coerceIn(0f, 1f)
                } else {
                    if (isPast) 1f else 0f
                }
                buildContinuousSweepLine(line.text, rawProgress, activeBlend)
            } else {
                AnnotatedString(line.text)
            }

            Text(
                text = displayAnnotated,
                color = Color.White,
                fontSize = 25.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationY = liftY
                        alpha = smoothAlpha
                    }
                    .let { m ->
                        if (supportsHardwareBlur && blurDp > 0.dp) {
                            m.blur(radius = blurDp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                        } else m
                    }
                    .let { m ->
                        if (data.synced && line.timeMs >= 0L) m.clickable { onSeek(line.timeMs) } else m
                    }
                    .padding(vertical = 3.dp),
            )
        }
        }

        // Thanh chỉnh nhịp lời nhanh 1 chạm (-0.5s / Đặt lại / +0.5s) chỉ hiện ở màn hình dọc để không che lời khi xoay ngang
        if (data.synced && showOffsetBar) {
            val offsetSecLabel = remember(lyricsOffsetMs) {
                if (lyricsOffsetMs == 0L) "Nhịp chuẩn"
                else String.format("%+.1fs", lyricsOffsetMs / 1000f)
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 14.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0x990D141E))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "-0.5s",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { onChangeLyricsOffset(lyricsOffsetMs - 500L) }
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                )
                Text(
                    text = offsetSecLabel,
                    color = if (lyricsOffsetMs != 0L) OledColors.Accent else Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { if (lyricsOffsetMs != 0L) onChangeLyricsOffset(0L) }
                        .padding(horizontal = 5.dp, vertical = 4.dp),
                )
                Text(
                    text = "+0.5s",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { onChangeLyricsOffset(lyricsOffsetMs + 500L) }
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                )
                if (data.alternates.size > 1) {
                    Text(
                        text = "Bản ${lyricsState.versionIndex + 1}/${data.alternates.size}",
                        color = OledColors.Accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(OledColors.Accent.copy(alpha = 0.14f))
                            .clickable(onClick = onCycleLyricsVersion)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

private fun codeTokenColor(kind: CodeTokenKind): Color = when (kind) {
    CodeTokenKind.KEYWORD -> Color(0xFFC678DD)
    CodeTokenKind.FUNCTION -> Color(0xFF61AFEF)
    CodeTokenKind.VARIABLE -> Color(0xFFE06C75)
    CodeTokenKind.STRING -> Color(0xFFE5C07B)
    CodeTokenKind.COMMENT -> Color(0xFFD87093)
    CodeTokenKind.PUNCT -> Color(0xFF8C97B2)
    CodeTokenKind.BRACKET -> Color(0xFFD9C08B)
}

private fun buildCodingAnnotatedString(
    tokens: List<CodeToken>,
    visibleChars: Int,
    alpha: Float,
    glow: Boolean,
    showCaret: Boolean,
    warnSquiggle: Boolean = false,
): AnnotatedString = buildAnnotatedString {
    var remaining = visibleChars
    for (tok in tokens) {
        if (remaining <= 0) break
        val slice = if (tok.text.length <= remaining) tok.text else tok.text.substring(0, remaining)
        remaining -= slice.length
        val baseColor = codeTokenColor(tok.kind).copy(alpha = alpha)
        val isItalic = tok.kind == CodeTokenKind.COMMENT
        val isWarnTok = warnSquiggle && tok.kind == CodeTokenKind.FUNCTION
        withStyle(
            SpanStyle(
                color = baseColor,
                fontFamily = FontFamily.Monospace,
                fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal,
                fontWeight = if (glow && (tok.kind == CodeTokenKind.FUNCTION || tok.kind == CodeTokenKind.STRING)) FontWeight.SemiBold else FontWeight.Medium,
                textDecoration = if (isWarnTok) TextDecoration.Underline else TextDecoration.None,
                shadow = if (glow) Shadow(color = baseColor.copy(alpha = 0.52f), offset = Offset.Zero, blurRadius = 12f) else null,
            )
        ) {
            append(slice)
        }
    }
    if (showCaret) {
        withStyle(
            SpanStyle(
                color = Color(0xFFFFF4D6),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                shadow = if (glow) Shadow(color = Color(0xDDFFE1A8), offset = Offset.Zero, blurRadius = 14f) else null,
            )
        ) {
            append("▎")
        }
    }
}

@Composable
private fun CodingLyricsPanel(
    trackTitle: String,
    trackArtist: String,
    trackId: String,
    data: com.tecymisut.player.model.LyricsData,
    versionIndex: Int,
    adjustedPosMs: Long,
    activeIdx: Int,
    lyricsOffsetMs: Long,
    lowSpec: Boolean,
    showOffsetBar: Boolean,
    onToggleLyricsStyle: () -> Unit,
    onSeek: (Long) -> Unit,
    onChangeLyricsOffset: (Long) -> Unit,
    onCycleLyricsVersion: () -> Unit,
) {
    val doc = remember(trackId, trackTitle, trackArtist, data.lines) {
        CodingLyricsFormatter.format(trackTitle, trackArtist, data.lines)
    }
    val listState = rememberLazyListState()
    LaunchedEffect(trackId) {
        listState.scrollToItem(0)
    }
    val ideEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    LaunchedEffect(activeIdx, doc.rows) {
        if (activeIdx < 0) return@LaunchedEffect
        val itemIdx = activeIdx + 1 // +1 vì item 0 là dòng header `async function ...`
        val visible = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == itemIdx }
        if (visible != null) {
            val desiredTop = (listState.layoutInfo.viewportSize.height * 0.30f).roundToInt()
            val delta = (visible.offset - desiredTop).toFloat()
            if (abs(delta) > 3f) {
                listState.animateScrollBy(
                    value = delta,
                    animationSpec = tween(durationMillis = if (lowSpec) 300 else 580, easing = ideEase),
                )
            }
        } else {
            listState.animateScrollToItem(index = (itemIdx - 2).coerceAtLeast(0))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0C12)),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // VS Code Tab Bar: [TS] songTitle.ts ●  |  artist.ts  |  [Mặc định]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F121B))
                    .border(0.5.dp, Color(0xFF1C2133)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .background(Color(0xFF0A0C12))
                        .padding(bottom = 6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(142.dp)
                            .height(2.dp)
                            .background(Color(0xFF61AFEF))
                    )
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFF3178C6))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                            Text("TS", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        }
                        Text(
                            text = doc.fileName,
                            color = Color(0xFFE6ECF7),
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(92.dp),
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE5C07B))
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = doc.secondaryTab,
                        color = Color(0xFF566077),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "Mặc định",
                    color = Color(0xFF8AA2C9),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF171C2B))
                        .border(0.5.dp, Color(0xFF28324A), RoundedCornerShape(6.dp))
                        .clickable(onClick = onToggleLyricsStyle)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            // Breadcrumb: src › inAnotherLife.ts › fn inAnotherLife
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A0C12))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(doc.folderName, color = Color(0xFF5C667E), fontSize = 10.5.sp, fontFamily = FontFamily.Monospace)
                Text("›", color = Color(0xFF3E465B), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Text(doc.fileName, color = Color(0xFF7B87A3), fontSize = 10.5.sp, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("›", color = Color(0xFF3E465B), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Text("fn", color = Color(0xFFC678DD), fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Text(doc.fnName, color = Color(0xFF61AFEF), fontSize = 10.5.sp, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(Color(0xFF1A1F30)))

            // Code editor viewport
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = 14.dp, bottom = 220.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                // Dòng 01: async function <song>(<artist>) {
                item(key = "code_hdr") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = "01",
                            color = Color(0xFF424B61),
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(28.dp).padding(end = 10.dp, top = 2.dp),
                        )
                        Text(
                            text = buildCodingAnnotatedString(
                                tokens = doc.headerTokens,
                                visibleChars = Int.MAX_VALUE,
                                alpha = 0.78f,
                                glow = false,
                                showCaret = false,
                            ),
                            fontSize = 14.5.sp,
                            lineHeight = 22.sp,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                itemsIndexed(doc.rows, key = { i, r -> "${r.lineNumber}:$i" }) { index, row ->
                    val line = data.lines[index]
                    val isActive = !data.synced || index == activeIdx
                    val isPast = data.synced && activeIdx >= 0 && index < activeIdx

                    val lineProgress = if (data.synced && isActive) {
                        val nextStart = data.lines.getOrNull(index + 1)?.timeMs ?: (line.timeMs + 4200L)
                        val lineDurMs = (nextStart - line.timeMs).coerceIn(1200L, 7500L)
                        ((adjustedPosMs - line.timeMs).toFloat() / (lineDurMs * 0.84f)).coerceIn(0.05f, 1f)
                    } else 1f

                    val visibleChars = if (data.synced && isActive) {
                        ceil(row.plainLength * lineProgress).toInt().coerceIn(1, row.plainLength.coerceAtLeast(1))
                    } else {
                        row.plainLength
                    }

                    val codeAlpha = when {
                        !data.synced -> 0.90f
                        isActive -> 1f
                        isPast -> 0.56f
                        else -> 0.20f
                    }
                    val lineNumColor = when {
                        isActive && data.synced -> Color(0xFFB5C4E0)
                        isPast -> Color(0xFF4B556E)
                        else -> Color(0xFF2D3447)
                    }
                    val rowBg = if (isActive && data.synced) Color(0xFF151A28).copy(alpha = 0.82f) else Color.Transparent

                    val annotated = buildCodingAnnotatedString(
                        tokens = row.tokens,
                        visibleChars = visibleChars,
                        alpha = codeAlpha,
                        glow = isActive && !lowSpec,
                        showCaret = data.synced && isActive,
                        warnSquiggle = row.hasWarnSquiggle && (isPast || isActive),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg)
                            .let { m ->
                                if (data.synced && line.timeMs >= 0L) m.clickable { onSeek(line.timeMs) } else m
                            }
                            .padding(vertical = if (isActive && data.synced) 7.dp else 5.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        // Active left indicator stripe
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height(if (isActive && data.synced) 24.dp else 18.dp)
                                .background(if (isActive && data.synced) Color(0xFF61AFEF) else Color.Transparent)
                        )
                        Text(
                            text = row.lineNumber.toString().padStart(2, '0'),
                            color = lineNumColor,
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isActive && data.synced) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(34.dp).padding(end = 10.dp, top = 2.dp),
                        )
                        // Indent guides (1 hoặc 2 mức)
                        repeat(row.indentLevel) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 13.dp, top = 2.dp)
                                    .width(1.dp)
                                    .height(20.dp)
                                    .background(Color(0xFF1D2335))
                            )
                        }
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = annotated,
                                fontSize = if (isActive && data.synced) 16.5.sp else 14.5.sp,
                                lineHeight = if (isActive && data.synced) 25.sp else 22.sp,
                            )
                            if (row.inlineHint != null && data.synced && isActive && lineProgress >= 0.80f) {
                                Text(
                                    text = row.inlineHint,
                                    color = Color(0xFFFF7A85),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier
                                        .padding(top = 3.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0x2EFF5370))
                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                }

                // Dòng cuối: }
                item(key = "code_end") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = doc.closingLineNumber.toString().padStart(2, '0'),
                            color = Color(0xFF3A4257),
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(28.dp).padding(end = 10.dp),
                        )
                        Text(
                            text = "}",
                            color = Color(0xFFD9C08B).copy(alpha = 0.65f),
                            fontSize = 14.5.sp,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
        }

        if (data.synced && showOffsetBar) {
            val offsetSecLabel = remember(lyricsOffsetMs) {
                if (lyricsOffsetMs == 0L) "Nhịp chuẩn"
                else String.format("%+.1fs", lyricsOffsetMs / 1000f)
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 14.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0xCC0F1420))
                    .border(1.dp, Color(0xFF28324A), RoundedCornerShape(99.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "-0.5s",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { onChangeLyricsOffset(lyricsOffsetMs - 500L) }
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                )
                Text(
                    text = offsetSecLabel,
                    color = if (lyricsOffsetMs != 0L) Color(0xFF61AFEF) else Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { if (lyricsOffsetMs != 0L) onChangeLyricsOffset(0L) }
                        .padding(horizontal = 5.dp, vertical = 4.dp),
                )
                Text(
                    text = "+0.5s",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { onChangeLyricsOffset(lyricsOffsetMs + 500L) }
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                )
                if (data.alternates.size > 1) {
                    Text(
                        text = "Bản ${versionIndex + 1}/${data.alternates.size}",
                        color = Color(0xFF61AFEF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color(0x2661AFEF))
                            .clickable(onClick = onCycleLyricsVersion)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

/**
 * Bìa Album / Radio kiểu Spotify Editorial: nền pastel đặc, logo sóng nhỏ góc trái trên,
 * nhãn RADIO/MIX góc phải trên, 3 chân dung tròn lồng nhau (ảnh giữa có viền cắt cùng màu nền)
 * và tên nghệ sĩ/album chữ đen đậm sát đáy trái.
 */
@Composable
fun SpotifyRadioCover(
    title: String,
    badge: String,
    pastelColor: Color,
    centerThumb: String?,
    leftThumb: String?,
    rightThumb: String?,
    size: Dp = 156.dp,
    cornerRadius: Dp = 8.dp,
    modifier: Modifier = Modifier,
) {
    val ctx = LocalContext.current
    val ink = Color(0xFF0D0D0F)
    val showLabels = size >= 96.dp
    val sideSize = size * if (showLabels) 0.44f else 0.50f
    val centerSize = size * if (showLabels) 0.56f else 0.64f
    val sideShift = size * 0.34f
    val portraitOffsetY = if (showLabels) -size * 0.03f else 0.dp

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(pastelColor),
    ) {
        // 3 chân dung tròn lồng nhau ở giữa (trái & phải tràn nhẹ ra mép, giữa đè lên với viền cắt cùng màu pastel)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = portraitOffsetY),
            contentAlignment = Alignment.Center,
        ) {
            // Trái
            Box(
                modifier = Modifier
                    .offset(x = -sideShift)
                    .size(sideSize)
                    .clip(CircleShape)
                    .background(ink.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center,
            ) {
                if (!leftThumb.isNullOrBlank()) {
                    AsyncImage(
                        model = remember(leftThumb) { ImageRequest.Builder(ctx).data(leftThumb).crossfade(120).build() },
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            // Phải
            Box(
                modifier = Modifier
                    .offset(x = sideShift)
                    .size(sideSize)
                    .clip(CircleShape)
                    .background(ink.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center,
            ) {
                if (!rightThumb.isNullOrBlank()) {
                    AsyncImage(
                        model = remember(rightThumb) { ImageRequest.Builder(ctx).data(rightThumb).crossfade(120).build() },
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            // Giữa (nổi trên cùng + viền cắt cùng màu pastel tạo rãnh sạch giống hệt Spotify)
            Box(
                modifier = Modifier
                    .size(centerSize)
                    .clip(CircleShape)
                    .background(pastelColor)
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(ink.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center,
            ) {
                if (!centerThumb.isNullOrBlank()) {
                    AsyncImage(
                        model = remember(centerThumb) { ImageRequest.Builder(ctx).data(centerThumb).crossfade(120).build() },
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(centerSize * 0.36f))
                }
            }
        }

        if (showLabels) {
            // Hàng trên cùng: Icon sóng nhỏ góc trái + nhãn RADIO / MIX góc phải
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val r = this.size.minDimension / 2f
                    drawCircle(color = ink, radius = r)
                    val armLen = r * 0.68f
                    val sw = r * 0.17f
                    val bsw = r * 0.14f
                    val branchBase = armLen * 0.56f
                    val branchLen = armLen * 0.30f
                    for (i in 0 until 6) {
                        val deg = i * 60.0 - 90.0
                        val rad = Math.toRadians(deg)
                        val cosA = kotlin.math.cos(rad).toFloat()
                        val sinA = kotlin.math.sin(rad).toFloat()
                        drawLine(
                            color = pastelColor,
                            start = Offset(cx, cy),
                            end = Offset(cx + cosA * armLen, cy + sinA * armLen),
                            strokeWidth = sw,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        )
                        val bx = cx + cosA * branchBase
                        val by = cy + sinA * branchBase
                        for (side in intArrayOf(-1, 1)) {
                            val bRad = Math.toRadians(deg + side * 48.0)
                            drawLine(
                                color = pastelColor,
                                start = Offset(bx, by),
                                end = Offset(
                                    bx + kotlin.math.cos(bRad).toFloat() * branchLen,
                                    by + kotlin.math.sin(bRad).toFloat() * branchLen,
                                ),
                                strokeWidth = bsw,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                            )
                        }
                    }
                }
                Text(
                    text = badge.uppercase(),
                    color = ink,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.1.sp,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            // Đáy trái: Tên nghệ sĩ / tuyển tập chữ đen đậm sắc nét
            Text(
                text = title,
                color = ink,
                fontSize = if (title.length > 13) 15.5.sp else 18.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
fun SpotifyRadioCard(
    title: String,
    badge: String,
    subtitle: String,
    pastelColor: Color,
    centerThumb: String?,
    leftThumb: String?,
    rightThumb: String?,
    cardWidth: Dp = 156.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(cardWidth)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        SpotifyRadioCover(
            title = title,
            badge = badge,
            pastelColor = pastelColor,
            centerThumb = centerThumb,
            leftThumb = leftThumb,
            rightThumb = rightThumb,
            size = cardWidth,
            cornerRadius = 8.dp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            color = OledColors.TextSecondary,
            fontSize = 12.5.sp,
            lineHeight = 16.5.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Lướt sáng ngang liên tục từng ký tự (dải chuyển mềm 7.5 ký tự) & hoà trộn mềm khi chuyển giữa 2 dòng. */
private fun buildContinuousSweepLine(text: String, progress: Float, activeBlend: Float = 1f): AnnotatedString {
    if (text.isEmpty()) return AnnotatedString("")
    val dimAlpha = 0.40f + 0.60f * (1f - activeBlend)
    val dim = Color.White.copy(alpha = dimAlpha.coerceIn(0.40f, 1f))
    val bright = Color.White
    val len = text.length.toFloat()
    val feather = (7.5f / len.coerceAtLeast(8f))
    val sweepHead = progress * (1f + feather)
    return buildAnnotatedString {
        for (i in text.indices) {
            val ch = text[i]
            if (ch == ' ') {
                append(' ')
            } else {
                val pos = i / len
                val lit = ((sweepHead - pos) / feather).coerceIn(0f, 1f)
                withStyle(SpanStyle(color = lerp(dim, bright, lit))) {
                    append(ch)
                }
            }
        }
    }
}

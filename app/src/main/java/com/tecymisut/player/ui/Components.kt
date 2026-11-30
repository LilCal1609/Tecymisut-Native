package com.tecymisut.player.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.ThumbDownOffAlt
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tecymisut.player.data.LyricsClient
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.model.formatDuration
import com.tecymisut.player.player.LyricsUiState
import com.tecymisut.player.player.PlaybackProgress
import com.tecymisut.player.player.PlaybackUiState
import com.tecymisut.player.player.RepeatMode
import kotlin.math.abs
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
                        .crossfade(140)
                        .build()
                },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun TrackRow(
    track: Track,
    isActive: Boolean,
    isLiked: Boolean,
    playCount: Int = 0,
    onClick: () -> Unit,
    onToggleLike: () -> Unit,
    onDislike: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoverArt(url = track.highResThumb(160), size = 50.dp, cornerRadius = 9.dp)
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
                if (track.source == TrackSource.LOCAL) {
                    Text(
                        text = "MÁY",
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
                val countText = if (playCount > 0) " · $playCount lượt" else ""
                Text(
                    text = "${track.artist}$durText$countText",
                    color = OledColors.TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onDislike != null) {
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
    val isGlass = LocalUiStyle.current == UiStyle.LIQUID_GLASS
    val bgTint by animateColorAsState(
        targetValue = playback.accentTint.copy(alpha = if (isGlass) 0.26f else 0.34f),
        animationSpec = tween(420),
        label = "miniTint",
    )
    val frac = if (progress.durationMs > 0L) {
        (progress.positionMs.toFloat() / progress.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .glassSurface(cornerRadius = 18.dp, elevated = true, tint = playback.accentTint, showBorderInDefault = false)
            .background(if (isGlass) Color.Transparent else bgTint)
            .clickable(onClick = onOpenFull),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CoverArt(url = track.highResThumb(160), size = 44.dp, cornerRadius = 10.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = OledColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist,
                    color = OledColors.TextSecondary,
                    fontSize = 12.sp,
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
                        .size(20.dp),
                )
            } else {
                IconButton(onClick = onTogglePlay, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Phát / Tạm dừng",
                        tint = OledColors.TextPrimary,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            IconButton(onClick = onNext, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Bài kế",
                    tint = OledColors.TextPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        LinearProgressIndicator(
            progress = { frac },
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp),
            color = OledColors.TextPrimary.copy(alpha = 0.85f),
            trackColor = Color.White.copy(alpha = 0.10f),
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
) {
    val track = playback.currentTrack ?: return
    val isGlass = LocalUiStyle.current == UiStyle.LIQUID_GLASS
    val isLiked = track.id in likedIds
    val playCount = playCountOf(track.id)
    var mode by remember { mutableStateOf(PlayerMode.COVER) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var showSleepDialog by remember { mutableStateOf(false) }

    if (showSleepDialog) {
        AlertDialog(
            onDismissRequest = { showSleepDialog = false },
            containerColor = OledColors.SurfaceElevated,
            title = { Text("Hẹn giờ tắt nhạc", color = OledColors.TextPrimary, fontWeight = FontWeight.Bold) },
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
                            Text(
                                text = "Tắt sau $mins phút",
                                color = OledColors.TextPrimary,
                                fontSize = 15.sp,
                                modifier = Modifier.fillMaxWidth(),
                            )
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
                            Text(
                                text = "Huỷ hẹn giờ hiện tại",
                                color = Color(0xFFFF7A7A),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepDialog = false }) {
                    Text("Đóng", color = OledColors.TextSecondary)
                }
            },
        )
    }

    // Bấm Back khi đang ở Lời bài hát / Hàng đợi sẽ quay lại Ảnh bìa trước
    BackHandler(enabled = mode != PlayerMode.COVER) {
        mode = PlayerMode.COVER
    }

    val tint by animateColorAsState(
        targetValue = playback.accentTint,
        animationSpec = tween(520),
        label = "playerTint",
    )
    val coverScale by animateFloatAsState(
        targetValue = if (playback.isPlaying) 1f else 0.92f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "coverScale",
    )

    // Nền phủ màu ảnh bìa toàn màn cho chế độ Lời bài hát (đúng kiểu Mochy / Apple Music)
    val lyricsTopBg = remember(tint) { lerp(Color(0xFF0A1613), tint, 0.72f) }
    val lyricsMidBg = remember(tint) { lerp(Color(0xFF091411), tint, 0.56f) }
    val lyricsBotBg = remember(tint) { lerp(Color(0xFF060E0C), tint, 0.34f) }

    val bgBrush = when {
        mode == PlayerMode.LYRICS -> Brush.verticalGradient(
            0f to lyricsTopBg,
            0.52f to lyricsMidBg,
            1f to lyricsBotBg,
        )
        isGlass -> Brush.verticalGradient(
            0f to tint.copy(alpha = 0.80f),
            0.55f to lerp(Color(0xFF0B1017), tint, 0.28f),
            1f to Color(0xFF05080D),
        )
        else -> Brush.verticalGradient(
            0f to tint.copy(alpha = 0.68f),
            0.50f to Color(0xFF0A0A0D),
            1f to OledColors.Bg,
        )
    }

    var scrubbing by remember { mutableStateOf(false) }
    var scrubMs by remember { mutableFloatStateOf(0f) }
    val durationMs = progress.durationMs.coerceAtLeast(1L)
    val displayPosMs = if (scrubbing) scrubMs.toLong() else progress.positionMs

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(0, dragOffsetY.roundToInt().coerceAtLeast(0)) }
            .background(OledColors.Bg)
            .background(bgBrush)
            .pointerInput(mode) {
                if (mode != PlayerMode.COVER) return@pointerInput
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragOffsetY > 180f) onDismiss()
                        dragOffsetY = 0f
                    },
                    onDragCancel = { dragOffsetY = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragOffsetY = (dragOffsetY + dragAmount).coerceAtLeast(0f)
                    },
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AnimatedContent(
            targetState = mode == PlayerMode.LYRICS,
            transitionSpec = {
                (fadeIn(tween(240)) + scaleIn(initialScale = 0.97f, animationSpec = tween(240))) togetherWith
                    (fadeOut(tween(180)) + scaleOut(targetScale = 0.97f, animationSpec = tween(180)))
            },
            label = "lyricsFullscreenSwap",
            modifier = Modifier.fillMaxSize(),
        ) { isLyricsFull ->
            if (isLyricsFull) {
                // Giao diện Lời bài hát toàn màn hình: thanh kéo + ảnh bìa nhỏ + tên bài + nền loang màu + lời mờ chiều sâu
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
                                    onVerticalDrag = { _, dragAmount ->
                                        if (dragAmount > 0f) pulled += dragAmount
                                    },
                                )
                            }
                            .clickable { mode = PlayerMode.COVER }
                            .padding(horizontal = 24.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Thanh grabber mảnh ở giữa trên cùng
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.30f))
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CoverArt(url = track.highResThumb(200), size = 54.dp, cornerRadius = 11.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = track.artist,
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(onClick = onTogglePlay, modifier = Modifier.size(38.dp)) {
                                Icon(
                                    imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Phát / Tạm dừng",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }

                    // Vùng lời bài hát toàn màn hình với viền mờ trên/dưới
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        SyncedLyricsPanel(
                            lyricsState = lyricsState,
                            positionMs = progress.positionMs,
                            isPlaying = playback.isPlaying,
                            onSeek = onSeek,
                        )
                        // Màn mờ trên cùng để lời cuộn biến mất êm dịu
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .align(Alignment.TopCenter)
                                .background(Brush.verticalGradient(listOf(lyricsTopBg, Color.Transparent)))
                        )
                        // Màn mờ đáy màn hình
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .align(Alignment.BottomCenter)
                                .background(Brush.verticalGradient(listOf(Color.Transparent, lyricsBotBg)))
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Thanh trên cùng: Thu xuống | Chuyển Ảnh bìa ↔ Lời bài hát | Hàng đợi
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Thu nhỏ",
                                tint = OledColors.TextPrimary,
                                modifier = Modifier.size(30.dp),
                            )
                        }

                        // Viên thuốc mở Lời bài hát toàn màn
                        val lyricsPillMod = if (isGlass) {
                            Modifier.glassSurface(cornerRadius = 20.dp, elevated = true, tint = tint)
                        } else {
                            Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                        }
                        Row(
                            modifier = lyricsPillMod
                                .clickable { mode = PlayerMode.LYRICS }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.Lyrics,
                                contentDescription = "Lời bài hát",
                                tint = OledColors.TextPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Lời bài hát",
                                color = OledColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { showSleepDialog = true }) {
                                Icon(
                                    Icons.Rounded.Bedtime,
                                    contentDescription = "Hẹn giờ tắt nhạc",
                                    tint = if (playback.sleepTimerEndMs != null) OledColors.Accent else OledColors.TextPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            IconButton(onClick = {
                                mode = if (mode == PlayerMode.QUEUE) PlayerMode.COVER else PlayerMode.QUEUE
                            }) {
                                Icon(
                                    Icons.Rounded.QueueMusic,
                                    contentDescription = "Hàng đợi",
                                    tint = if (mode == PlayerMode.QUEUE) OledColors.Accent else OledColors.TextPrimary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }

                    // Vùng sân khấu giữa: chuyển mượt giữa Ảnh bìa ↔ Hàng đợi
                    AnimatedContent(
                        targetState = mode,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220))) togetherWith
                                (fadeOut(tween(160)) + scaleOut(targetScale = 0.96f, animationSpec = tween(160)))
                        },
                        label = "playerStage",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) { stage ->
                        if (stage == PlayerMode.QUEUE) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Text(
                                    text = "Hàng đợi (${playback.queue.size})",
                                    color = OledColors.TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                )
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
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.88f)
                                        .aspectRatio(1f)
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
                                    Icon(
                                        Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = OledColors.TextSecondary.copy(alpha = 0.5f),
                                        modifier = Modifier.size(72.dp),
                                    )
                                    if (!artUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(artUrl)
                                                .crossfade(180)
                                                .build(),
                                            contentDescription = track.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Tên bài + huy hiệu chất lượng (OPUS/AAC kiểu Mochy) + nghệ sĩ + số lần nghe
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = track.title,
                                    color = OledColors.TextPrimary,
                                    fontSize = 21.sp,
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
                            val countPart = if (playCount > 0) " · $playCount lượt nghe" else ""
                            Text(
                                text = "${track.artist}$countPart",
                                color = OledColors.TextSecondary,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = { onDislike(track) }) {
                            Icon(
                                imageVector = Icons.Rounded.ThumbDownOffAlt,
                                contentDescription = "Không thích bài này",
                                tint = OledColors.TextSecondary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        IconButton(onClick = { onToggleLike(track) }) {
                            Icon(
                                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Yêu thích",
                                tint = if (isLiked) OledColors.Accent else OledColors.TextPrimary,
                                modifier = Modifier.size(25.dp),
                            )
                        }
                    }

                    if (playback.error != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = playback.error,
                            color = Color(0xFFFF7A7A),
                            fontSize = 12.sp,
                            maxLines = 2,
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    // Thanh tua thời gian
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
                        Text(
                            text = formatDuration((displayPosMs / 1000L).toInt()),
                            color = OledColors.TextSecondary,
                            fontSize = 12.sp,
                        )
                        Text(
                            text = formatDuration((durationMs / 1000L).toInt()),
                            color = OledColors.TextSecondary,
                            fontSize = 12.sp,
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Hàng điều khiển phát nhạc
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(onClick = onToggleShuffle) {
                            Icon(
                                Icons.Rounded.Shuffle,
                                contentDescription = "Trộn bài",
                                tint = if (playback.shuffle) OledColors.Accent else OledColors.TextSecondary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        IconButton(onClick = onPrev, modifier = Modifier.size(52.dp)) {
                            Icon(
                                Icons.Rounded.SkipPrevious,
                                contentDescription = "Bài trước",
                                tint = OledColors.TextPrimary,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isGlass) Color.White.copy(alpha = 0.90f) else OledColors.TextPrimary
                                )
                                .let { m ->
                                    if (isGlass) m.border(1.5.dp, Color.White, CircleShape) else m
                                }
                                .clickable(onClick = onTogglePlay),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (playback.isBuffering) {
                                CircularProgressIndicator(
                                    color = Color.Black,
                                    strokeWidth = 2.8.dp,
                                    modifier = Modifier.size(26.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Phát / Tạm dừng",
                                    tint = Color.Black,
                                    modifier = Modifier.size(36.dp),
                                )
                            }
                        }
                        IconButton(onClick = onNext, modifier = Modifier.size(52.dp)) {
                            Icon(
                                Icons.Rounded.SkipNext,
                                contentDescription = "Bài sau",
                                tint = OledColors.TextPrimary,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                        IconButton(onClick = onCycleRepeat) {
                            Icon(
                                imageVector = if (playback.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                contentDescription = "Lặp lại",
                                tint = if (playback.repeatMode != RepeatMode.OFF) OledColors.Accent else OledColors.TextSecondary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncedLyricsPanel(
    lyricsState: LyricsUiState,
    positionMs: Long,
    isPlaying: Boolean,
    onSeek: (Long) -> Unit,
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
            )
        }
        return
    }

    // Nội suy thời gian từng khung hình (60-120fps) để chữ sáng dần mượt mà không bị giật theo chu kỳ 400ms
    var smoothPosMs by remember { mutableLongStateOf(positionMs) }
    LaunchedEffect(positionMs, isPlaying) {
        smoothPosMs = positionMs
        if (!isPlaying) return@LaunchedEffect
        val anchorNano = System.nanoTime()
        while (true) {
            withFrameNanos { now ->
                val deltaMs = ((now - anchorNano) / 1_000_000L).coerceIn(0L, 1200L)
                smoothPosMs = positionMs + deltaMs
            }
        }
    }

    val activeIdx = remember(data, smoothPosMs) {
        if (data.synced) LyricsClient.activeLineIndex(data.lines, smoothPosMs) else -1
    }
    val listState = rememberLazyListState()
    val supportsHardwareBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val appleEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    // Trượt dòng chậm mượt kiểu Apple Music / lyrics.mp4 (720ms ease-out êm dịu)
    LaunchedEffect(activeIdx) {
        if (activeIdx < 0) return@LaunchedEffect
        val visible = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == activeIdx }
        if (visible != null) {
            val desiredTop = (listState.layoutInfo.viewportSize.height * 0.21f).roundToInt()
            val delta = (visible.offset - desiredTop).toFloat()
            if (abs(delta) > 3f) {
                listState.animateScrollBy(
                    value = delta,
                    animationSpec = tween(durationMillis = 720, easing = appleEase),
                )
            }
        } else {
            listState.animateScrollToItem(index = (activeIdx - 1).coerceAtLeast(0))
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 40.dp, bottom = 220.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp),
    ) {
        itemsIndexed(data.lines, key = { i, l -> "${l.timeMs}:$i" }) { index, line ->
            val isActive = !data.synced || index == activeIdx
            val isPast = data.synced && activeIdx >= 0 && index < activeIdx
            val dist = if (activeIdx >= 0) abs(index - activeIdx) else 0

            val targetAlpha = when {
                !data.synced -> 0.90f
                isActive -> 1f
                isPast && dist == 1 -> 0.16f
                isPast -> 0.09f
                dist == 1 -> 0.34f
                dist == 2 -> 0.22f
                dist == 3 -> 0.16f
                else -> 0.11f
            }
            val targetBlur = when {
                !data.synced || !supportsHardwareBlur -> 0.dp
                isActive -> 0.dp
                isPast && dist == 1 -> 2.6.dp
                isPast -> 4.2.dp
                dist == 1 -> 2.0.dp
                dist == 2 -> 3.4.dp
                dist == 3 -> 4.6.dp
                else -> 5.6.dp
            }

            val textColor by animateColorAsState(
                targetValue = Color.White.copy(alpha = targetAlpha),
                animationSpec = tween(520, easing = appleEase),
                label = "lyricAlpha",
            )
            val blurDp by animateDpAsState(
                targetValue = targetBlur,
                animationSpec = tween(540, easing = appleEase),
                label = "lyricBlur",
            )
            val scale by animateFloatAsState(
                targetValue = if (data.synced && isActive) 1.03f else 0.98f,
                animationSpec = tween(560, easing = appleEase),
                label = "lyricScale",
            )

            // Hiệu ứng karaoke: chữ chưa hát tới tối dịu (0.40), hát tới đâu sáng trắng rực tới đó (1.0)
            val displayAnnotated = if (data.synced && isActive) {
                val nextStart = data.lines.getOrNull(index + 1)?.timeMs ?: (line.timeMs + 4200L)
                val lineDurMs = (nextStart - line.timeMs).coerceIn(1400L, 7500L)
                val progress = ((smoothPosMs - line.timeMs).toFloat() / (lineDurMs * 0.88f)).coerceIn(0f, 1f)
                buildKaraokeLine(line.text, progress)
            } else {
                AnnotatedString(line.text)
            }

            Text(
                text = displayAnnotated,
                color = if (data.synced && isActive) Color.White else textColor,
                fontSize = if (data.synced && isActive) 26.sp else 24.sp,
                lineHeight = if (data.synced && isActive) 36.sp else 33.sp,
                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .let { m ->
                        if (supportsHardwareBlur && blurDp > 0.dp) {
                            m.blur(radius = blurDp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                        } else m
                    }
                    .let { m ->
                        if (data.synced && line.timeMs >= 0L) m.clickable { onSeek(line.timeMs) } else m
                    }
                    .padding(vertical = 2.dp),
            )
        }
    }
}

private fun buildKaraokeLine(text: String, progress: Float): AnnotatedString {
    if (text.isEmpty()) return AnnotatedString("")
    val dim = Color.White.copy(alpha = 0.40f)
    val bright = Color.White
    val words = text.split(" ")
    val totalChars = text.length.coerceAtLeast(1).toFloat()
    var cursor = 0
    return buildAnnotatedString {
        words.forEachIndexed { idx, word ->
            val startFrac = cursor / totalChars
            val endFrac = (cursor + word.length) / totalChars
            val wordLen = (endFrac - startFrac).coerceAtLeast(0.05f)
            val lit = ((progress - startFrac) / wordLen).coerceIn(0f, 1f)
            withStyle(SpanStyle(color = lerp(dim, bright, lit))) {
                append(word)
            }
            cursor += word.length
            if (idx < words.lastIndex) {
                append(" ")
                cursor += 1
            }
        }
    }
}

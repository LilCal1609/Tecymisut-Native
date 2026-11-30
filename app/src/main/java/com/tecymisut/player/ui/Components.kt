package com.tecymisut.player.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.formatDuration
import com.tecymisut.player.player.PlaybackProgress
import com.tecymisut.player.player.PlaybackUiState
import com.tecymisut.player.player.RepeatMode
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
    onClick: () -> Unit,
    onToggleLike: () -> Unit,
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
                Text(
                    text = "${track.artist}$durText",
                    color = OledColors.TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
    val bgTint by animateColorAsState(
        targetValue = playback.accentTint.copy(alpha = 0.32f),
        animationSpec = tween(420),
        label = "miniTint",
    )
    val frac = if (progress.durationMs > 0L) {
        (progress.positionMs.toFloat() / progress.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenFull),
        color = Color(0xFF141418),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.background(bgTint)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CoverArt(url = track.highResThumb(160), size = 44.dp, cornerRadius = 9.dp)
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
}

@Composable
fun FullPlayerSheet(
    playback: PlaybackUiState,
    progress: PlaybackProgress,
    likedIds: Set<String>,
    onDismiss: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: (Track) -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
) {
    val track = playback.currentTrack ?: return
    val isLiked = track.id in likedIds
    var showQueue by remember { mutableStateOf(false) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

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

    var scrubbing by remember { mutableStateOf(false) }
    var scrubMs by remember { mutableFloatStateOf(0f) }
    val durationMs = progress.durationMs.coerceAtLeast(1L)
    val displayPosMs = if (scrubbing) scrubMs.toLong() else progress.positionMs

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(0, dragOffsetY.roundToInt().coerceAtLeast(0)) }
            .background(OledColors.Bg)
            .background(
                Brush.verticalGradient(
                    0f to tint.copy(alpha = 0.68f),
                    0.50f to Color(0xFF0A0A0D),
                    1f to OledColors.Bg,
                )
            )
            .pointerInput(showQueue) {
                if (showQueue) return@pointerInput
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
        if (showQueue) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { showQueue = false }) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Đóng hàng đợi", tint = OledColors.TextPrimary)
                    }
                    Text(
                        text = "Hàng đợi (${playback.queue.size})",
                        color = OledColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    itemsIndexed(playback.queue, key = { i, t -> "${t.id}:$i" }) { index, item ->
                        TrackRow(
                            track = item,
                            isActive = index == playback.currentIndex,
                            isLiked = item.id in likedIds,
                            onClick = {
                                onSelectQueueIndex(index)
                                showQueue = false
                            },
                            onToggleLike = { onToggleLike(item) },
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Thanh đầu: nút thu xuống + nhãn nguồn phát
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
                    Text(
                        text = if (track.source == TrackSource.LOCAL) "NHẠC TRÊN MÁY" else "YOUTUBE MUSIC",
                        color = OledColors.TextPrimary.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    )
                    IconButton(onClick = { showQueue = true }) {
                        Icon(
                            Icons.Rounded.QueueMusic,
                            contentDescription = "Hàng đợi",
                            tint = OledColors.TextPrimary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                // Ảnh bìa lớn, bo góc mượt, phóng nhẹ khi phát (không dùng blur 2 lớp nặng GPU)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .aspectRatio(1f)
                        .graphicsLayer {
                            scaleX = coverScale
                            scaleY = coverScale
                        }
                        .clip(RoundedCornerShape(20.dp))
                        .background(OledColors.SurfaceElevated),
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

                Spacer(Modifier.weight(1f))

                // Tên bài + Nghệ sĩ + nút Tim
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            color = OledColors.TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = track.artist,
                            color = OledColors.TextSecondary,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = { onToggleLike(track) }) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Yêu thích",
                            tint = if (isLiked) OledColors.Accent else OledColors.TextPrimary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                if (playback.error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = playback.error,
                        color = Color(0xFFFF7A7A),
                        fontSize = 12.sp,
                        maxLines = 2,
                    )
                }

                Spacer(Modifier.height(14.dp))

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

                Spacer(Modifier.height(16.dp))

                // Hàng nút điều khiển chính
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 26.dp),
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
                    IconButton(onClick = onPrev, modifier = Modifier.size(54.dp)) {
                        Icon(
                            Icons.Rounded.SkipPrevious,
                            contentDescription = "Bài trước",
                            tint = OledColors.TextPrimary,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(OledColors.TextPrimary)
                            .clickable(onClick = onTogglePlay),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (playback.isBuffering) {
                            CircularProgressIndicator(
                                color = Color.Black,
                                strokeWidth = 2.8.dp,
                                modifier = Modifier.size(28.dp),
                            )
                        } else {
                            Icon(
                                imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Phát / Tạm dừng",
                                tint = Color.Black,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                    IconButton(onClick = onNext, modifier = Modifier.size(54.dp)) {
                        Icon(
                            Icons.Rounded.SkipNext,
                            contentDescription = "Bài sau",
                            tint = OledColors.TextPrimary,
                            modifier = Modifier.size(38.dp),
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

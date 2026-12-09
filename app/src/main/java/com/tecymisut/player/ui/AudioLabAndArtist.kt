package com.tecymisut.player.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.data.PlatformImporter
import com.tecymisut.player.model.AUDIO_LAB_PRESETS
import com.tecymisut.player.model.AlbumItem
import com.tecymisut.player.model.AudioLabSettings
import com.tecymisut.player.model.LinkedCollection
import com.tecymisut.player.model.MusicPlatform
import com.tecymisut.player.model.NotifArtStyle
import com.tecymisut.player.model.Track
import com.tecymisut.player.player.PlaybackProgress
import com.tecymisut.player.player.PlaybackUiState
import com.tecymisut.player.player.QueueOrigin
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Dynamic Island nổi ở cạnh trên màn hình:
 * - Thu gọn: viên thuốc đen bóng với ảnh bìa hoặc đĩa nhạc xoay mini + sóng âm + tên bài.
 * - Bấm vào để bung rộng điều khiển Lùi / Phát-Tạm dừng / Kế tiếp & mở trình phát ngay.
 */
@Composable
fun DynamicIslandPill(
    playback: PlaybackUiState,
    progress: PlaybackProgress,
    artStyle: NotifArtStyle,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onOpenFull: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val track = playback.currentTrack ?: return
    var expanded by remember { mutableStateOf(false) }
    var spinAngle by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(playback.isPlaying, artStyle) {
        if (!playback.isPlaying || artStyle != NotifArtStyle.VINYL_DISC) return@LaunchedEffect
        var lastNs = System.nanoTime()
        while (true) {
            withFrameNanos { now ->
                val dt = ((now - lastNs) / 1_000_000_000f).coerceIn(0f, 0.08f)
                lastNs = now
                spinAngle = (spinAngle + dt * 55f) % 360f
            }
        }
    }

    val frac = if (progress.durationMs > 0L) {
        (progress.positionMs.toFloat() / progress.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Box(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 4.dp, start = 16.dp, end = 16.dp)
            .animateContentSize(animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium))
            .clip(RoundedCornerShape(if (expanded) 26.dp else 22.dp))
            .background(Color(0xF206080C))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.28f), playback.accentTint.copy(alpha = 0.40f))
                ),
                shape = RoundedCornerShape(if (expanded) 26.dp else 22.dp),
            )
            .clickable { expanded = !expanded },
    ) {
        AnimatedContent(
            targetState = expanded,
            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
            label = "islandState",
        ) { isExp ->
            if (!isExp) {
                Row(
                    modifier = Modifier
                        .widthIn(min = 168.dp, max = 254.dp)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IslandArtwork(
                        url = track.highResThumb(120),
                        isVinyl = artStyle == NotifArtStyle.VINYL_DISC,
                        angle = spinAngle,
                        sizeDp = 24,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = track.title,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = if (playback.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.Pause,
                        contentDescription = null,
                        tint = if (playback.isPlaying) OledColors.Accent else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expanded = false
                                onOpenFull()
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IslandArtwork(
                            url = track.highResThumb(180),
                            isVinyl = artStyle == NotifArtStyle.VINYL_DISC,
                            angle = spinAngle,
                            sizeDp = 44,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, color = Color.White.copy(alpha = 0.68f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape),
                        color = OledColors.Accent,
                        trackColor = Color.White.copy(alpha = 0.16f),
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onPrev, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Prev", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        IconButton(onClick = onTogglePlay, modifier = Modifier.size(40.dp)) {
                            Icon(
                                imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = OledColors.Accent,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IslandArtwork(
    url: String?,
    isVinyl: Boolean,
    angle: Float,
    sizeDp: Int,
) {
    val shape = if (isVinyl) CircleShape else RoundedCornerShape(7.dp)
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .graphicsLayer { if (isVinyl) rotationZ = angle }
            .clip(shape)
            .background(Color(0xFF151820))
            .let { m -> if (isVinyl) m.border(1.5.dp, Color.White.copy(alpha = 0.28f), CircleShape) else m },
        contentAlignment = Alignment.Center,
    ) {
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(url).crossfade(120).build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (isVinyl) {
            Box(
                modifier = Modifier
                    .size((sizeDp * 0.28f).dp)
                    .clip(CircleShape)
                    .background(Color(0xFF06080C))
                    .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
            )
        }
    }
}

/**
 * Phòng thí nghiệm âm thanh (Audio Lab): Chỉnh Bass Boost, 5 băng tần EQ (60Hz–14kHz), Âm thanh vòm 3D & Tốc độ phát.
 */
@Composable
fun AudioLabScreen(
    settings: AudioLabSettings,
    onUpdate: (AudioLabSettings) -> Unit,
    onBack: () -> Unit,
) {
    val bandLabels = remember { listOf("60 Hz (Sub Bass)", "230 Hz (Bass)", "910 Hz (Mid)", "3.6 kHz (Vocal)", "14 kHz (Treble)") }
    val speeds = remember { listOf(0.75f, 1.0f, 1.15f, 1.25f, 1.5f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = OledColors.TextPrimary)
                    }
                    Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Audio Lab · EQ & Bass", color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                }
                Switch(
                    checked = settings.enabled,
                    onCheckedChange = { onUpdate(settings.copy(enabled = it)) },
                    colors = SwitchDefaults.colors(checkedTrackColor = OledColors.Accent),
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "lab_presets") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSurface(cornerRadius = 20.dp)
                            .padding(16.dp),
                    ) {
                        Text("Preset nhanh", color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AUDIO_LAB_PRESETS.forEach { (name, preset) ->
                                val active = settings.enabled && settings.preset == name
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (active) OledColors.Accent else Color.White.copy(alpha = 0.08f))
                                        .clickable { onUpdate(preset.copy(playbackSpeed = settings.playbackSpeed)) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                ) {
                                    Text(name, color = if (active) Color.Black else OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item(key = "lab_bass_3d") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSurface(cornerRadius = 20.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tăng trầm (Bass Boost)", color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("${settings.bassBoost}%", color = OledColors.Accent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Slider(
                            value = settings.bassBoost.toFloat(),
                            onValueChange = { onUpdate(settings.copy(enabled = true, preset = "Tùy chỉnh", bassBoost = it.toInt())) },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(thumbColor = OledColors.Accent, activeTrackColor = OledColors.Accent),
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Âm thanh vòm 3D (Virtualizer)", color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("${settings.virtualizer}%", color = OledColors.Accent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Slider(
                            value = settings.virtualizer.toFloat(),
                            onValueChange = { onUpdate(settings.copy(enabled = true, preset = "Tùy chỉnh", virtualizer = it.toInt())) },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(thumbColor = OledColors.Accent, activeTrackColor = OledColors.Accent),
                        )
                    }
                }

                item(key = "lab_eq") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSurface(cornerRadius = 20.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Bộ cân bằng tần số 5 băng tần (dB)", color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        bandLabels.forEachIndexed { idx, label ->
                            val curDb = settings.bandLevels.getOrNull(idx) ?: 0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(label, color = OledColors.TextSecondary, fontSize = 12.sp)
                                Text(
                                    text = if (curDb > 0) "+${curDb} dB" else "${curDb} dB",
                                    color = if (curDb != 0) OledColors.Accent else OledColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Slider(
                                value = curDb.toFloat(),
                                onValueChange = { v ->
                                    val next = settings.bandLevels.toMutableList()
                                    while (next.size < 5) next.add(0)
                                    next[idx] = v.toInt().coerceIn(-12, 12)
                                    onUpdate(settings.copy(enabled = true, preset = "Tùy chỉnh", bandLevels = next))
                                },
                                valueRange = -12f..12f,
                                colors = SliderDefaults.colors(thumbColor = OledColors.Accent, activeTrackColor = OledColors.Accent),
                            )
                        }
                    }
                }

                item(key = "lab_speed") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSurface(cornerRadius = 20.dp)
                            .padding(16.dp),
                    ) {
                        Text("Tốc độ phát nhạc", color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            speeds.forEach { sp ->
                                val active = kotlin.math.abs(settings.playbackSpeed - sp) < 0.02f
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (active) OledColors.Accent else Color.White.copy(alpha = 0.08f))
                                        .clickable { onUpdate(settings.copy(enabled = true, playbackSpeed = sp)) }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("${sp}x", color = if (active) Color.Black else OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Trang Nghệ sĩ: mở ngay khi bấm vào tên tác giả lúc đang nghe nhạc, hiện toàn bộ bài hát & album của nghệ sĩ đó.
 */
@Composable
fun ArtistDetailScreen(
    artistName: String,
    activeTrackId: String?,
    likedIds: Set<String>,
    playCountOf: (String) -> Int,
    onBack: () -> Unit,
    onPlay: (Track, List<Track>, QueueOrigin) -> Unit,
    onToggleLike: (Track) -> Unit,
    onDislike: (Track) -> Unit,
) {
    val cleanArtist = remember(artistName) {
        artistName.split(",", "•", "·", "&", "ft.", "feat.").firstOrNull()?.trim().orEmpty().ifBlank { artistName }
    }
    var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var albums by remember { mutableStateOf<List<AlbumItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(cleanArtist) {
        loading = true
        coroutineScope {
            val tJob = async { runCatching { InnerTubeClient.searchSongs(cleanArtist, extended = true) }.getOrDefault(emptyList()) }
            val aJob = async { runCatching { InnerTubeClient.searchAlbums(cleanArtist) }.getOrDefault(emptyList()) }
            tracks = tJob.await()
            albums = aJob.await()
        }
        loading = false
    }

    val bannerUrl = tracks.firstOrNull()?.highResThumb(600)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 48.dp),
        ) {
            item(key = "artist_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp),
                ) {
                    if (!bannerUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current).data(bannerUrl).crossfade(180).build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color(0x88000000),
                                    0.55f to Color(0xBB070A0E),
                                    1f to OledColors.Bg,
                                )
                            )
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f)),
                    ) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Text("NGHỆ SĨ", color = OledColors.Accent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                        Text(cleanArtist, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(10.dp))
                        if (tracks.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onPlay(tracks.first(), tracks, QueueOrigin.PLAYLIST) },
                                    colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                                    shape = RoundedCornerShape(20.dp),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Phát tất cả", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                }
                                Button(
                                    onClick = { val shuf = tracks.shuffled(); onPlay(shuf.first(), shuf, QueueOrigin.PLAYLIST) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.16f), contentColor = Color.White),
                                    shape = RoundedCornerShape(20.dp),
                                ) {
                                    Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Trộn bài", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (loading) {
                item(key = "art_loading") {
                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.5.dp)
                    }
                }
            } else {
                if (albums.isNotEmpty()) {
                    item(key = "art_alb_h") {
                        Text("Album của $cleanArtist", color = OledColors.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                    }
                    item(key = "art_alb_row") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(albums.take(10), key = { "aa:${it.id}" }) { alb ->
                                Column(
                                    modifier = Modifier
                                        .width(126.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            scope.launch {
                                                val list = InnerTubeClient.searchSongs(alb.query, extended = false)
                                                if (list.isNotEmpty()) onPlay(list.first(), list, QueueOrigin.ALBUM)
                                            }
                                        },
                                ) {
                                    CoverArt(url = alb.thumbUrl, size = 126.dp, cornerRadius = 14.dp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(alb.title, color = OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Album, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(alb.artist, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "art_songs_h") {
                    Text("Bài hát (${tracks.size})", color = OledColors.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                }
                items(tracks, key = { "as:${it.id}" }) { track ->
                    TrackRow(
                        track = track,
                        isActive = track.id == activeTrackId,
                        isLiked = track.id in likedIds,
                        playCount = playCountOf(track.id),
                        onClick = { onPlay(track, tracks, QueueOrigin.PLAYLIST) },
                        onToggleLike = { onToggleLike(track) },
                        onDislike = { onDislike(track) },
                    )
                }
            }
        }
    }
}

/**
 * Hộp thoại Liên kết nền tảng thật (YouTube Music / Spotify / SoundCloud / Tidal):
 * - Hỗ trợ nhập tối đa 200 bài hát mỗi tuyển tập (có tiến độ trực tiếp).
 * - Cho phép duyệt & bấm ✕ bỏ những bài không yêu thích ngay khi đem về trước lúc lưu vào Tuyển tập.
 */
@Composable
fun LinkPlatformDialog(
    platform: MusicPlatform,
    existingList: List<LinkedCollection>,
    spotifyCookie: String? = null,
    onLinked: (LinkedCollection) -> Unit,
    onRemove: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var progressText by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var successMsg by remember { mutableStateOf<String?>(null) }
    var draftCollection by remember { mutableStateOf<LinkedCollection?>(null) }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        containerColor = OledColors.SurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Link, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (draftCollection != null) "Lọc bài trước khi lưu" else "Liên kết ${platform.label}",
                    color = OledColors.TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        },
        text = {
            val pending = draftCollection
            if (pending != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${pending.title} · ${pending.tracks.size}/${PlatformImporter.MAX_IMPORT_TRACKS} bài",
                        color = OledColors.Accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Chạm nút ✕ bên phải để bỏ ngay những bài không yêu thích trước khi lưu vào Tuyển tập:",
                        color = OledColors.TextSecondary,
                        fontSize = 12.sp,
                    )
                    if (pending.tracks.isEmpty()) {
                        Text(
                            text = "Bạn đã bỏ hết bài trong danh sách này.",
                            color = Color(0xFFFF7A7A),
                            fontSize = 12.5.sp,
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(pending.tracks, key = { "draft_${it.id}" }) { tr ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CoverArt(url = tr.highResThumb(96), size = 36.dp, cornerRadius = 7.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tr.title, color = OledColors.TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(tr.artist, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x28FF6B6B))
                                            .clickable {
                                                draftCollection = pending.copy(tracks = pending.tracks.filterNot { it.id == tr.id })
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Bỏ bài không thích", tint = Color(0xFFFF8A80), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Dán link Playlist hoặc Album từ ${platform.label} (lưu tối đa ${PlatformImporter.MAX_IMPORT_TRACKS} bài/tuyển tập — thêm nhiều mục không mất cái cũ).",
                        color = OledColors.TextSecondary,
                        fontSize = 13.sp,
                    )
                    Button(
                        onClick = {
                            runCatching {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PlatformImporter.platformHomeUrl(platform))))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = OledColors.TextPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mở ${platform.label}", fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = {
                            urlInput = it
                            errorMsg = null
                            successMsg = null
                        },
                        singleLine = true,
                        placeholder = { Text("Dán link album / playlist mới (https://...)", fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (!progressText.isNullOrBlank()) {
                        Text(progressText!!, color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (!successMsg.isNullOrBlank()) {
                        Text(successMsg!!, color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (!errorMsg.isNullOrBlank()) {
                        Text(errorMsg!!, color = Color(0xFFFF7A7A), fontSize = 12.sp)
                    }

                    if (existingList.isNotEmpty()) {
                        Text("Đã liên kết (${existingList.size}):", color = OledColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 160.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            existingList.forEach { col ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(col.title, color = OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${col.tracks.size}/${PlatformImporter.MAX_IMPORT_TRACKS} bài hát", color = OledColors.Accent, fontSize = 11.sp)
                                    }
                                    IconButton(
                                        onClick = { onRemove(col.sourceUrl) },
                                        modifier = Modifier.size(30.dp),
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xoá mục này", tint = Color(0xFFFF7A7A), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val pending = draftCollection
            if (pending != null) {
                Button(
                    enabled = pending.tracks.isNotEmpty(),
                    onClick = {
                        onLinked(pending)
                        draftCollection = null
                        urlInput = ""
                        successMsg = "Đã lưu '${pending.title}' (${pending.tracks.size} bài)!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Lưu (${pending.tracks.size} bài)", fontWeight = FontWeight.ExtraBold)
                }
            } else {
                Button(
                    enabled = !busy && urlInput.isNotBlank(),
                    onClick = {
                        scope.launch {
                            busy = true
                            errorMsg = null
                            successMsg = null
                            progressText = "Đang tải danh sách bài hát..."
                            val res = PlatformImporter.importFromUrl(
                                platform = platform,
                                rawUrl = urlInput,
                                spotifyCookie = spotifyCookie,
                                onProgress = { done, total ->
                                    progressText = "Đang khớp $done/$total bài hát..."
                                },
                            )
                            busy = false
                            progressText = null
                            res.onSuccess { col ->
                                draftCollection = col
                            }.onFailure {
                                errorMsg = it.message ?: "Liên kết thất bại"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    if (busy) {
                        CircularProgressIndicator(color = Color.Black, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(if (busy) "Đang tải..." else "Tải về & lọc bài", fontWeight = FontWeight.ExtraBold)
                }
            }
        },
        dismissButton = {
            if (!busy) {
                TextButton(
                    onClick = {
                        if (draftCollection != null) draftCollection = null else onDismiss()
                    }
                ) {
                    Text(if (draftCollection != null) "Quay lại" else "Xong", color = OledColors.TextSecondary)
                }
            }
        },
    )
}

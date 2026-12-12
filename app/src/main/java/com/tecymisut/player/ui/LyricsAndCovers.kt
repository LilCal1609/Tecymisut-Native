package com.tecymisut.player.ui

import android.os.Build
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tecymisut.player.data.CodeToken
import com.tecymisut.player.data.CodeTokenKind
import com.tecymisut.player.data.CodingLyricsFormatter
import com.tecymisut.player.data.LyricsClient
import com.tecymisut.player.model.LYRICS_COLOR_PALETTE
import com.tecymisut.player.model.LyricsStyle
import com.tecymisut.player.player.LyricsUiState
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
internal fun SyncedLyricsPanel(
    trackTitle: String = "",
    trackArtist: String = "",
    lyricsState: LyricsUiState,
    positionMs: Long,
    lyricsOffsetMs: Long,
    playbackSpeed: Float = 1.0f,
    isPlaying: Boolean,
    lyricsStyle: LyricsStyle = LyricsStyle.CLASSIC,
    lyricsColorHex: Long = 0xFFFFFFFFL,
    onToggleLyricsStyle: () -> Unit = {},
    onChangeLyricsColor: (Long) -> Unit = {},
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

            val lyricBaseColor = Color(lyricsColorHex)
            // Kiểu FULL_LINE sáng trọn 1 hàng luôn; kiểu CLASSIC lướt sáng ngang mềm từng ký tự
            val displayAnnotated = if (lyricsStyle == LyricsStyle.CLASSIC && data.synced && (isActive || activeBlend > 0.02f)) {
                val nextStart = data.lines.getOrNull(index + 1)?.timeMs ?: (line.timeMs + 4200L)
                val lineDurMs = (nextStart - line.timeMs).coerceIn(1400L, 7500L)
                val rawProgress = if (isActive) {
                    ((adjustedPosMs - line.timeMs).toFloat() / (lineDurMs * 0.90f)).coerceIn(0f, 1f)
                } else {
                    if (isPast) 1f else 0f
                }
                buildContinuousSweepLine(line.text, rawProgress, activeBlend, lyricBaseColor)
            } else {
                AnnotatedString(line.text)
            }

            Text(
                text = displayAnnotated,
                color = lyricBaseColor,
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

        // Thanh chỉnh nhịp lời & bảng màu nhanh 1 chạm ở góc dưới
        if (showOffsetBar) {
            var showColorPalette by remember { mutableStateOf(false) }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 14.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showColorPalette) {
                    LazyRow(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color(0xD90D141E))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(99.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items(LYRICS_COLOR_PALETTE, key = { it.first }) { (hex, _) ->
                            val selected = (lyricsColorHex or 0xFF000000L) == hex
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
                                        shape = CircleShape,
                                    )
                                    .clickable {
                                        onChangeLyricsColor(hex)
                                        showColorPalette = false
                                    },
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0x990D141E))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(99.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .padding(start = 3.dp, end = 2.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(lyricsColorHex))
                            .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                            .clickable { showColorPalette = !showColorPalette },
                    )
                    if (data.synced) {
                        val offsetSecLabel = remember(lyricsOffsetMs) {
                            if (lyricsOffsetMs == 0L) "Nhịp chuẩn"
                            else String.format("%+.1fs", lyricsOffsetMs / 1000f)
                        }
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
private fun buildContinuousSweepLine(
    text: String,
    progress: Float,
    activeBlend: Float = 1f,
    baseColor: Color = Color.White,
): AnnotatedString {
    if (text.isEmpty()) return AnnotatedString("")
    val dimAlpha = 0.40f + 0.60f * (1f - activeBlend)
    val dim = baseColor.copy(alpha = dimAlpha.coerceIn(0.40f, 1f))
    val bright = baseColor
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

package com.tecymisut.player.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.core.content.FileProvider
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.RecapSummary
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.formatListenTotal
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.max
import kotlinx.coroutines.launch

/**
 * Hệ màu Editorial In Ấn / Bìa Đĩa (Anti-AI — tuyệt đối không gradient tím/hồng/neon hay icon lấp lánh).
 * Lấy cảm hứng từ tạp chí âm nhạc, bìa đĩa than vật lý, Apple Music Replay & Spotify Wrapped Print Zine.
 */
private object EditorialRecapTokens {
    val InkBg = Color(0xFF0A0A0C)
    val InkSurface = Color(0xFF121215)
    val InkHairline = Color(0x1EFFFFFF)
    val CreamPaper = Color(0xFFF4EFE6)
    val CreamSoft = Color(0xFFE8E0D2)
    val PaperInk = Color(0xFF111113)
    val PaperMuted = Color(0xFF5D5952)
    val PaperHairline = Color(0x24111113)
    val Vermilion = Color(0xFFD9381E)
    val PineMatte = Color(0xFF0F1916)
    val EspressoMatte = Color(0xFF161210)
    val Terracotta = Color(0xFFE0734A)
    val SlateMuted = Color(0xFF9A9AA3)
}

@Immutable
data class RecapBookFlipVisuals(
    val rotationYDeg: Float,
    val pivotX: Float,
    val scale: Float,
    val alpha: Float,
    val foldShadowAlpha: Float,
    val zIndex: Float,
)

/**
 * Toán học lật trang 3D kiểu sách/tập san (Book-Turn / Vinyl Gatefold) — thuần hàm để test Shift-Left.
 * - `pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction`
 *   - `0f`: trang đang mở phẳng chính diện
 *   - `0f -> +1f`: trang hiện tại đang lật sang trái quanh gáy sách (`pivotX = 0f`, `rotationY -> -68°`)
 *   - `-1f -> 0f`: trang kế tiếp nằm ngay bên dưới đang được vén mở (`scale 0.94 -> 1.0`, bóng tối dần tan)
 */
object RecapPageFlipPhysics {
    val Identity = RecapBookFlipVisuals(
        rotationYDeg = 0f,
        pivotX = 0.5f,
        scale = 1f,
        alpha = 1f,
        foldShadowAlpha = 0f,
        zIndex = 0f,
    )

    fun computeBookFlip(pageOffset: Float, lowSpec: Boolean = false): RecapBookFlipVisuals {
        if (!pageOffset.isFinite()) return Identity
        val clamped = pageOffset.coerceIn(-1.2f, 1.2f)
        if (lowSpec) {
            return RecapBookFlipVisuals(
                rotationYDeg = 0f,
                pivotX = 0.5f,
                scale = 1f,
                alpha = (1f - abs(clamped) * 0.25f).coerceIn(0f, 1f),
                foldShadowAlpha = 0f,
                zIndex = if (clamped >= 0f) 1f else 0f,
            )
        }
        return when {
            clamped >= 0f -> {
                // Trang đang lật qua trái quanh gáy trái
                val t = clamped.coerceIn(0f, 1f)
                RecapBookFlipVisuals(
                    rotationYDeg = -t * 68f,
                    pivotX = 0f,
                    scale = 1f - t * 0.03f,
                    alpha = (1f - max(0f, (t - 0.72f) / 0.28f)).coerceIn(0f, 1f),
                    foldShadowAlpha = (t * 0.46f).coerceIn(0f, 0.5f),
                    zIndex = 2f - t,
                )
            }
            else -> {
                // Trang bên dưới đang lộ dần ra khi trang trên lật mở
                val t = (-clamped).coerceIn(0f, 1f)
                RecapBookFlipVisuals(
                    rotationYDeg = 0f,
                    pivotX = 0.5f,
                    scale = 0.94f + (1f - t) * 0.06f,
                    alpha = (1f - t * 0.12f).coerceIn(0.6f, 1f),
                    foldShadowAlpha = (t * 0.36f).coerceIn(0f, 0.45f),
                    zIndex = 0f,
                )
            }
        }
    }
}

@Composable
fun EditorialRecapScreen(
    library: LibrarySnapshot,
    onBack: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
) {
    val ctx = LocalContext.current
    val availableMonths = remember(library.listenEvents) { LibraryStore.availableRecapMonths(library.listenEvents) }
    val availableYears = remember(library.listenEvents) { LibraryStore.availableRecapYears(library.listenEvents) }
    val smartDefault = remember(library.listenEvents) { LibraryStore.resolveDefaultRecapSelection(library.listenEvents) }

    var period by rememberSaveable { mutableStateOf(smartDefault.first) }
    var selectedMonthIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedYearIndex by rememberSaveable {
        val idx = availableYears.indexOf(smartDefault.second).coerceAtLeast(0)
        mutableIntStateOf(idx)
    }
    var storyOpen by rememberSaveable { mutableStateOf(false) }

    val activeMonth = availableMonths.getOrNull(selectedMonthIndex.coerceIn(0, availableMonths.lastIndex.coerceAtLeast(0)))
    val activeYear = availableYears.getOrNull(selectedYearIndex.coerceIn(0, availableYears.lastIndex.coerceAtLeast(0)))

    val summary = remember(library.listenEvents, period, activeMonth, activeYear) {
        when (period) {
            RecapPeriod.MONTH -> LibraryStore.buildRecap(
                events = library.listenEvents,
                period = RecapPeriod.MONTH,
                targetYear = activeMonth?.year,
                targetMonth = activeMonth?.month,
            )
            RecapPeriod.YEAR -> LibraryStore.buildRecap(
                events = library.listenEvents,
                period = RecapPeriod.YEAR,
                targetYear = activeYear,
            )
            RecapPeriod.ALL -> LibraryStore.buildRecap(
                events = library.listenEvents,
                period = RecapPeriod.ALL,
            )
        }
    }
    val subtitle = summary.periodLabel.ifBlank { period.label }
    val editionYear = when (period) {
        RecapPeriod.YEAR -> (activeYear ?: 2026).toString()
        RecapPeriod.MONTH -> (activeMonth?.year ?: 2026).toString()
        RecapPeriod.ALL -> "ALL"
    }

    val topPlaylistTracks = remember(summary.topTracks) {
        summary.topTracks.map { stat ->
            Track(
                id = stat.trackId,
                title = stat.title,
                artist = stat.artist,
                thumbUrl = stat.thumbUrl,
                source = when {
                    stat.trackId.startsWith("local:") -> TrackSource.LOCAL
                    stat.trackId.startsWith("comm:") -> TrackSource.COMMUNITY
                    else -> TrackSource.YOUTUBE
                },
            )
        }
    }

    if (storyOpen && (summary.totalPlays > 0 || summary.totalSeconds > 0)) {
        EditorialRecapBookDialog(
            userName = library.profile.name,
            editionYear = editionYear,
            summary = summary,
            period = period,
            onPlayTopTrack = {
                topPlaylistTracks.firstOrNull()?.let { first ->
                    storyOpen = false
                    onPlayTrack(first, topPlaylistTracks)
                }
            },
            onSharePoster = { shareEditorialRecapPoster(ctx, library.profile.name, editionYear, summary) },
            onDismiss = { storyOpen = false },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EditorialRecapTokens.InkBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header in ấn tối giản (không nền loang màu, chỉ chữ sắc + hairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại", tint = EditorialRecapTokens.CreamPaper)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RECAP ARCHIVE",
                        color = EditorialRecapTokens.SlateMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(
                        text = subtitle,
                        color = EditorialRecapTokens.CreamPaper,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (summary.totalPlays > 0 || summary.totalSeconds > 0) {
                    IconButton(onClick = { shareEditorialRecapPoster(ctx, library.profile.name, editionYear, summary) }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Chia sẻ Poster", tint = EditorialRecapTokens.CreamPaper)
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(0.75.dp).background(EditorialRecapTokens.InkHairline))

            // Bộ chọn kỳ thống kê đơn sắc
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(EditorialRecapTokens.InkSurface)
                    .border(0.75.dp, EditorialRecapTokens.InkHairline, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                listOf(RecapPeriod.YEAR, RecapPeriod.MONTH, RecapPeriod.ALL).forEach { p ->
                    val selected = p == period
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (selected) EditorialRecapTokens.CreamPaper else Color.Transparent)
                            .clickable { period = p }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = p.label,
                            color = if (selected) EditorialRecapTokens.PaperInk else EditorialRecapTokens.SlateMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Chips chọn Năm cụ thể (2026, 2027...) hoặc Tháng cụ thể
            if (period == RecapPeriod.YEAR && availableYears.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(availableYears, key = { _, yr -> "ey_$yr" }) { idx, yr ->
                        val sel = idx == selectedYearIndex.coerceIn(0, availableYears.lastIndex)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (sel) EditorialRecapTokens.CreamPaper else Color.Transparent)
                                .border(0.8.dp, if (sel) EditorialRecapTokens.CreamPaper else EditorialRecapTokens.InkHairline, RoundedCornerShape(99.dp))
                                .clickable { selectedYearIndex = idx }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (yr == 2026) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(EditorialRecapTokens.Vermilion))
                            }
                            Text(
                                text = "Năm $yr",
                                color = if (sel) EditorialRecapTokens.PaperInk else EditorialRecapTokens.CreamPaper,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            } else if (period == RecapPeriod.MONTH && availableMonths.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(availableMonths, key = { _, mk -> "${mk.year}-${mk.month}" }) { idx, mk ->
                        val sel = idx == selectedMonthIndex.coerceIn(0, availableMonths.lastIndex)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (sel) EditorialRecapTokens.CreamPaper else Color.Transparent)
                                .border(0.8.dp, if (sel) EditorialRecapTokens.CreamPaper else EditorialRecapTokens.InkHairline, RoundedCornerShape(99.dp))
                                .clickable { selectedMonthIndex = idx }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = mk.label,
                                color = if (sel) EditorialRecapTokens.PaperInk else EditorialRecapTokens.CreamPaper,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = summary,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "editorialRecapBody",
                modifier = Modifier.weight(1f),
            ) { data ->
                if (data.totalPlays == 0 && data.totalSeconds == 0) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(28.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "CHƯA CÓ DỮ LIỆU · ${subtitle.uppercase()}",
                            color = EditorialRecapTokens.SlateMuted,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.6.sp,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Chưa có lượt nghe trong $subtitle. Chọn Năm 2026 hoặc Tất cả để xem trọn tập san âm nhạc của bạn.",
                            color = EditorialRecapTokens.CreamPaper.copy(alpha = 0.8f),
                            fontSize = 13.5.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp,
                        )
                        val idx2026 = availableYears.indexOf(2026)
                        if (idx2026 >= 0 && !(period == RecapPeriod.YEAR && activeYear == 2026)) {
                            Spacer(Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(EditorialRecapTokens.CreamPaper)
                                    .clickable {
                                        period = RecapPeriod.YEAR
                                        selectedYearIndex = idx2026
                                    }
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                            ) {
                                Text("Mở Recap Năm 2026 →", color = EditorialRecapTokens.PaperInk, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // 1. Bìa Tập San 2026 (giấy kem in ấn + chữ lớn — bấm để mở chế độ Lật Trang 3D!)
                        item(key = "editorial_cover") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(EditorialRecapTokens.CreamPaper)
                                    .clickable { storyOpen = true }
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(EditorialRecapTokens.Vermilion))
                                        Text(
                                            text = "TECYMISUT EDITION",
                                            color = EditorialRecapTokens.PaperMuted,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.6.sp,
                                            fontFamily = FontFamily.Monospace,
                                        )
                                    }
                                    Text(
                                        text = "06 TRANG · LẬT 3D",
                                        color = EditorialRecapTokens.PaperMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = editionYear,
                                            color = EditorialRecapTokens.PaperInk,
                                            fontSize = 54.sp,
                                            lineHeight = 52.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = (-2.2).sp,
                                        )
                                        Text(
                                            text = "${formatListenTotal(data.totalSeconds)} · ${data.totalPlays} lượt trọn bài",
                                            color = EditorialRecapTokens.PaperMuted,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    val topThumb = data.topTracks.firstOrNull()?.thumbUrl
                                    if (!topThumb.isNullOrBlank()) {
                                        CoverArt(url = topThumb, size = 64.dp, cornerRadius = 8.dp)
                                    }
                                }
                                Box(Modifier.fillMaxWidth().height(0.75.dp).background(EditorialRecapTokens.PaperHairline))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Mở Tập San Lật Trang $subtitle",
                                        color = EditorialRecapTokens.PaperInk,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(EditorialRecapTokens.PaperInk),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = EditorialRecapTokens.CreamPaper, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        // 2. Bảng chỉ số in ấn (Hairline Grid — không hộp lồng hộp)
                        item(key = "metrics_strip") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(EditorialRecapTokens.InkSurface)
                                    .border(0.75.dp, EditorialRecapTokens.InkHairline, RoundedCornerShape(16.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = "TỔNG THỜI LƯỢNG · ${subtitle.uppercase()}",
                                            color = EditorialRecapTokens.SlateMuted,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            letterSpacing = 1.4.sp,
                                        )
                                        Text(
                                            text = formatListenTotal(data.totalSeconds),
                                            color = EditorialRecapTokens.CreamPaper,
                                            fontSize = 32.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = (-1).sp,
                                        )
                                    }
                                    if (topPlaylistTracks.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(EditorialRecapTokens.CreamPaper)
                                                .clickable { onPlayTrack(topPlaylistTracks.first(), topPlaylistTracks) }
                                                .padding(horizontal = 13.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = EditorialRecapTokens.PaperInk, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text("Phát Top", color = EditorialRecapTokens.PaperInk, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                                Box(Modifier.fillMaxWidth().height(0.75.dp).background(EditorialRecapTokens.InkHairline))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    EditorialStatCell("Lượt nghe", "${data.totalPlays}")
                                    EditorialStatCell("Ngày nghe", "${data.activeDays}")
                                    EditorialStatCell("Chuỗi dài nhất", "${data.longestStreakDays}d")
                                    EditorialStatCell("Nghệ sĩ", "${data.uniqueArtists}")
                                }
                                if (data.personaTitle.isNotBlank()) {
                                    Box(Modifier.fillMaxWidth().height(0.75.dp).background(EditorialRecapTokens.InkHairline))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "GU NGHE · ${data.personaTitle.uppercase()}",
                                                color = EditorialRecapTokens.Terracotta,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                letterSpacing = 1.sp,
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = data.personaDesc,
                                                color = EditorialRecapTokens.CreamPaper.copy(alpha = 0.8f),
                                                fontSize = 12.5.sp,
                                                lineHeight = 17.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Biểu đồ nhịp nghe 12 tháng / 7 ngày (Editorial Swiss Chart)
                        if (data.breakdownLabels.isNotEmpty() && data.breakdownSeconds.any { it > 0 }) {
                            item(key = "rhythm_editorial") {
                                EditorialRhythmChart(
                                    title = if (period == RecapPeriod.MONTH) "NHỊP NGHE TRONG TUẦN" else "NHỊP NGHE 12 THÁNG",
                                    labels = data.breakdownLabels,
                                    seconds = data.breakdownSeconds,
                                    peakHour = data.peakHour,
                                    todSeconds = data.timeOfDaySeconds,
                                    onLightPaper = false,
                                )
                            }
                        }

                        // 4. Danh sách Top bài hát (kiểu Tracklist mặt sau bìa đĩa than — hairline mảnh, đánh số 01, 02...)
                        if (data.topTracks.isNotEmpty()) {
                            item(key = "tracks_hdr") {
                                Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                                    Text("TOP BÀI HÁT", color = EditorialRecapTokens.SlateMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, letterSpacing = 1.8.sp)
                                    Text("Xếp theo thời lượng", color = EditorialRecapTokens.SlateMuted.copy(alpha = 0.7f), fontSize = 11.sp)
                                }
                            }
                            val maxSec = data.topTracks.first().totalSec.coerceAtLeast(1)
                            itemsIndexed(data.topTracks, key = { _, s -> "et:${s.trackId}" }) { idx, stat ->
                                val ratio = (stat.totalSec.toFloat() / maxSec.toFloat()).coerceIn(0.08f, 1f)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            topPlaylistTracks.getOrNull(idx)?.let { onPlayTrack(it, topPlaylistTracks) }
                                        }
                                        .padding(vertical = 4.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = String.format("%02d", idx + 1),
                                            color = if (idx == 0) EditorialRecapTokens.Vermilion else EditorialRecapTokens.SlateMuted,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.width(28.dp),
                                        )
                                        CoverArt(url = stat.thumbUrl, size = 44.dp, cornerRadius = 6.dp)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(stat.title, color = EditorialRecapTokens.CreamPaper, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(stat.artist, color = EditorialRecapTokens.SlateMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(formatListenTotal(stat.totalSec), color = EditorialRecapTokens.CreamPaper, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                            Text("${stat.playCount} lượt", color = EditorialRecapTokens.SlateMuted, fontSize = 10.5.sp)
                                        }
                                    }
                                    Spacer(Modifier.height(7.dp))
                                    Box(Modifier.fillMaxWidth().height(2.dp).background(EditorialRecapTokens.InkHairline)) {
                                        Box(
                                            Modifier
                                                .fillMaxWidth(ratio)
                                                .fillMaxHeight()
                                                .background(if (idx == 0) EditorialRecapTokens.Vermilion else EditorialRecapTokens.CreamPaper.copy(alpha = 0.65f)),
                                        )
                                    }
                                }
                            }
                        }

                        // 5. Top nghệ sĩ (Hairline roster)
                        if (data.topArtists.isNotEmpty()) {
                            item(key = "artists_hdr") {
                                Text("TOP NGHỆ SĨ", color = EditorialRecapTokens.SlateMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, letterSpacing = 1.8.sp, modifier = Modifier.padding(top = 8.dp))
                            }
                            itemsIndexed(data.topArtists, key = { _, a -> "ea:${a.artist}" }) { idx, art ->
                                val sharePct = if (data.totalSeconds > 0) ((art.totalSec * 100L) / data.totalSeconds).toInt().coerceIn(1, 100) else 0
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = String.format("%02d", idx + 1),
                                            color = if (idx == 0) EditorialRecapTokens.Vermilion else EditorialRecapTokens.SlateMuted,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.width(28.dp),
                                        )
                                        CoverArt(url = art.thumbUrl, size = 38.dp, cornerRadius = 19.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(art.artist, color = EditorialRecapTokens.CreamPaper, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${formatListenTotal(art.totalSec)} · ${art.playCount} lượt", color = EditorialRecapTokens.SlateMuted, fontSize = 11.5.sp)
                                        }
                                        Text(
                                            text = "$sharePct%",
                                            color = if (idx == 0) EditorialRecapTokens.Vermilion else EditorialRecapTokens.CreamPaper,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                        )
                                    }
                                    Box(Modifier.fillMaxWidth().height(0.75.dp).background(EditorialRecapTokens.InkHairline))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialStatCell(label: String, value: String) {
    Column {
        Text(value, color = EditorialRecapTokens.CreamPaper, fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
        Text(label, color = EditorialRecapTokens.SlateMuted, fontSize = 10.5.sp)
    }
}

@Composable
private fun EditorialRhythmChart(
    title: String,
    labels: List<String>,
    seconds: List<Int>,
    peakHour: Int,
    todSeconds: List<Int>,
    onLightPaper: Boolean,
) {
    val maxSec = seconds.maxOrNull()?.coerceAtLeast(1) ?: 1
    val peakIdx = seconds.indices.maxByOrNull { seconds[it] } ?: 0
    val todLabels = listOf("Sáng", "Chiều", "Tối", "Đêm")
    val todTotal = todSeconds.sum().coerceAtLeast(1)
    val ink = if (onLightPaper) EditorialRecapTokens.PaperInk else EditorialRecapTokens.CreamPaper
    val muted = if (onLightPaper) EditorialRecapTokens.PaperMuted else EditorialRecapTokens.SlateMuted
    val line = if (onLightPaper) EditorialRecapTokens.PaperHairline else EditorialRecapTokens.InkHairline
    val bg = if (onLightPaper) Color.Transparent else EditorialRecapTokens.InkSurface

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .let { m ->
                if (onLightPaper) m
                else m.clip(RoundedCornerShape(16.dp))
                    .background(bg)
                    .border(0.75.dp, line, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, color = muted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, letterSpacing = 1.4.sp)
            if (peakHour in 0..23) {
                Text("GIỜ VÀNG ${peakHour}:00", color = EditorialRecapTokens.Vermilion, fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(98.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            labels.forEachIndexed { idx, lbl ->
                val sec = seconds.getOrElse(idx) { 0 }
                val frac = (sec.toFloat() / maxSec.toFloat()).coerceIn(0.05f, 1f)
                val isPeak = idx == peakIdx && sec > 0
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .height((70f * frac).dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(
                                when {
                                    isPeak -> EditorialRecapTokens.Vermilion
                                    sec > 0 -> ink.copy(alpha = if (onLightPaper) 0.72f else 0.42f)
                                    else -> line
                                },
                            ),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = lbl,
                        color = if (isPeak) EditorialRecapTokens.Vermilion else muted,
                        fontSize = 9.5.sp,
                        fontWeight = if (isPeak) FontWeight.Black else FontWeight.Medium,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                    )
                }
            }
        }
        if (todSeconds.size == 4 && todSeconds.any { it > 0 }) {
            Box(Modifier.fillMaxWidth().height(0.75.dp).background(line))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                todLabels.forEachIndexed { i, lbl ->
                    val pct = (todSeconds[i] * 100) / todTotal
                    Column(horizontalAlignment = Alignment.Start) {
                        Text("$pct%", color = ink, fontSize = 13.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        Text(lbl, color = muted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

/**
 * Tập San Recap 6 Trang với hiệu ứng Lật Trang 3D thật (Book-Turn / Vinyl Gatefold):
 * - Vuốt ngang 1:1 bám tay để lật từng trang quanh gáy trái có chiều sâu 3D (`rotationY` + bóng nếp gấp)
 * - Chạm mép trái/phải để lật mượt bằng lò xo.
 */
@Composable
private fun EditorialRecapBookDialog(
    userName: String,
    editionYear: String,
    summary: RecapSummary,
    period: RecapPeriod,
    onPlayTopTrack: () -> Unit,
    onSharePoster: () -> Unit,
    onDismiss: () -> Unit,
) {
    val totalPages = 6
    val lowSpec = LocalLowSpecMode.current
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val flipSpring = remember { spring<Float>(dampingRatio = 0.86f, stiffness = 240f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF050506))
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(totalPages) {
                        detectTapGestures { offset ->
                            val cur = pagerState.currentPage
                            if (offset.x < size.width * 0.28f) {
                                if (cur > 0) scope.launch { pagerState.animateScrollToPage(cur - 1, animationSpec = flipSpring) }
                            } else if (offset.x > size.width * 0.72f) {
                                if (cur < totalPages - 1) scope.launch { pagerState.animateScrollToPage(cur + 1, animationSpec = flipSpring) }
                            }
                        }
                    },
            ) { page ->
                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val vis = RecapPageFlipPhysics.computeBookFlip(pageOffset, lowSpec = lowSpec)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(vis.zIndex)
                        .graphicsLayer {
                            // Giữ trang kế tiếp đứng yên ngay bên dưới để trang trên lật mở như trang sách thật
                            if (!lowSpec && pageOffset < 0f) {
                                translationX = pageOffset * size.width
                            }
                            transformOrigin = TransformOrigin(vis.pivotX, 0.5f)
                            rotationY = vis.rotationYDeg
                            cameraDistance = 14f * density
                            scaleX = vis.scale
                            scaleY = vis.scale
                            alpha = vis.alpha
                        }
                        .clipToBounds(),
                ) {
                    EditorialRecapPageContent(
                        page = page,
                        totalPages = totalPages,
                        userName = userName,
                        editionYear = editionYear,
                        summary = summary,
                        period = period,
                        onPlayTopTrack = onPlayTopTrack,
                        onSharePoster = onSharePoster,
                        onDismiss = onDismiss,
                        onFlipNext = {
                            if (page < totalPages - 1) {
                                scope.launch { pagerState.animateScrollToPage(page + 1, animationSpec = flipSpring) }
                            } else {
                                onDismiss()
                            }
                        },
                        onFlipPrev = {
                            if (page > 0) {
                                scope.launch { pagerState.animateScrollToPage(page - 1, animationSpec = flipSpring) }
                            }
                        },
                    )

                    // Bóng nếp gấp gáy sách thực tế khi trang đang xoay 3D
                    if (vis.foldShadowAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0f to Color.Black.copy(alpha = vis.foldShadowAlpha),
                                        0.38f to Color.Black.copy(alpha = vis.foldShadowAlpha * 0.45f),
                                        1f to Color.Black.copy(alpha = vis.foldShadowAlpha * 0.72f),
                                    ),
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialRecapPageContent(
    page: Int,
    totalPages: Int,
    userName: String,
    editionYear: String,
    summary: RecapSummary,
    period: RecapPeriod,
    onPlayTopTrack: () -> Unit,
    onSharePoster: () -> Unit,
    onDismiss: () -> Unit,
    onFlipNext: () -> Unit,
    onFlipPrev: () -> Unit,
) {
    val isLightPage = page == 1 || page == 5
    val pageBg = when (page) {
        0 -> EditorialRecapTokens.InkBg
        1 -> EditorialRecapTokens.CreamPaper
        2 -> Color(0xFF101114)
        3 -> EditorialRecapTokens.PineMatte
        4 -> EditorialRecapTokens.EspressoMatte
        else -> EditorialRecapTokens.CreamPaper
    }
    val fg = if (isLightPage) EditorialRecapTokens.PaperInk else EditorialRecapTokens.CreamPaper
    val muted = if (isLightPage) EditorialRecapTokens.PaperMuted else EditorialRecapTokens.SlateMuted
    val line = if (isLightPage) EditorialRecapTokens.PaperHairline else EditorialRecapTokens.InkHairline

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        // Thanh chỉ mục trang mỏng kiểu tạp chí
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            repeat(totalPages) { idx ->
                val fill by animateFloatAsState(
                    targetValue = if (idx <= page) 1f else 0f,
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    label = "pageBar$idx",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(line),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fill)
                            .fillMaxHeight()
                            .background(if (idx == page) EditorialRecapTokens.Vermilion else fg),
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "NO. 0${page + 1} / 0$totalPages  ·  ${summary.periodLabel.uppercase()}",
                color = muted,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.4.sp,
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = fg, modifier = Modifier.size(20.dp))
            }
        }

        // Nội dung trang
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (page) {
                0 -> {
                    // TRANG 01: BÌA ĐĨA 2026
                    val totalMin = (summary.totalSeconds / 60).coerceAtLeast(1)
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.padding(top = 18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(EditorialRecapTokens.Vermilion))
                                Text("TECYMISUT ANNUAL EDITION", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, letterSpacing = 1.8.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = editionYear,
                                color = fg,
                                fontSize = 86.sp,
                                lineHeight = 82.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-4).sp,
                            )
                            Text(
                                text = "Ấn bản âm nhạc của $userName",
                                color = muted,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.fillMaxWidth().height(0.8.dp).background(line))
                            Text("TỔNG THỜI GIAN ĐẮM CHÌM", color = muted, fontSize = 10.5.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.5.sp)
                            Text(
                                text = formatListenTotal(summary.totalSeconds),
                                color = fg,
                                fontSize = 44.sp,
                                lineHeight = 46.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-1.5).sp,
                            )
                            Text("$totalMin phút âm thanh liền mạch trong ${summary.periodLabel}", color = muted, fontSize = 13.sp)
                            Box(Modifier.fillMaxWidth().height(0.8.dp).background(line))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                EditorialStatCell("Lượt trọn bài", "${summary.totalPlays}")
                                EditorialStatCell("Ngày nghe", "${summary.activeDays}")
                                EditorialStatCell("Chuỗi dài nhất", "${summary.longestStreakDays} ngày")
                            }
                        }
                    }
                }

                1 -> {
                    // TRANG 02: NHỊP ĐIỆU 12 THÁNG (GIẤY KEM + MỰC ĐEN + ĐỎ VERMILION)
                    val peakIdx = summary.breakdownSeconds.indices.maxByOrNull { summary.breakdownSeconds[it] } ?: 0
                    val peakLabel = summary.breakdownLabels.getOrElse(peakIdx) { "—" }
                    val peakSec = summary.breakdownSeconds.getOrElse(peakIdx) { 0 }
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text("CHƯƠNG 02 · NHỊP ĐIỆU", color = EditorialRecapTokens.Vermilion, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, letterSpacing = 1.6.sp)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (period == RecapPeriod.MONTH) "Đỉnh cao rơi vào $peakLabel." else "$peakLabel là tháng bạn nghe nhiều nhất.",
                                color = fg,
                                fontSize = 32.sp,
                                lineHeight = 36.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-1).sp,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${formatListenTotal(peakSec)} chỉ riêng trong $peakLabel · Khung giờ quen thuộc ${if (summary.peakHour >= 0) "${summary.peakHour}:00" else "—"}.",
                                color = muted,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                            )
                        }
                        EditorialRhythmChart(
                            title = if (period == RecapPeriod.MONTH) "THỨ 2 → CHỦ NHẬT" else "THÁNG 1 → THÁNG 12 · $editionYear",
                            labels = summary.breakdownLabels,
                            seconds = summary.breakdownSeconds,
                            peakHour = summary.peakHour,
                            todSeconds = summary.timeOfDaySeconds,
                            onLightPaper = true,
                        )
                    }
                }

                2 -> {
                    // TRANG 03: BÀI HÁT #1 (PHONG CÁCH BÌA ĐĨA THAN 12" CÓ ĐĨA LÓ RA BÊN PHẢI)
                    val topSong = summary.topTracks.firstOrNull()
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            Text("CHƯƠNG 03 · ANTHEM NO. 01", color = EditorialRecapTokens.Vermilion, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, letterSpacing = 1.6.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("Bài hát gắn liền với $editionYear", color = muted, fontSize = 13.sp)
                        }

                        // Bìa đĩa vuông sắc nét + đĩa than đen ló nhẹ mép phải
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(modifier = Modifier.width(248.dp).height(198.dp), contentAlignment = Alignment.CenterStart) {
                                ComposeCanvas(
                                    modifier = Modifier
                                        .size(176.dp)
                                        .align(Alignment.CenterEnd),
                                ) {
                                    val c = Offset(size.width * 0.5f, size.height * 0.5f)
                                    val r = size.minDimension * 0.5f
                                    drawCircle(Color(0xFF1A1B1F), r, c)
                                    drawCircle(Color.White.copy(alpha = 0.08f), r * 0.84f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.2f))
                                    drawCircle(Color.White.copy(alpha = 0.06f), r * 0.68f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.2f))
                                    drawCircle(EditorialRecapTokens.Vermilion, r * 0.28f, c)
                                    drawCircle(Color(0xFF0A0A0C), r * 0.07f, c)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(192.dp)
                                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp)),
                                ) {
                                    CoverArt(url = topSong?.thumbUrl, size = 192.dp, cornerRadius = 8.dp)
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = topSong?.title ?: "Chưa có dữ liệu",
                                color = fg,
                                fontSize = 26.sp,
                                lineHeight = 30.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (topSong != null) {
                                Text(topSong.artist, color = muted, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Box(Modifier.fillMaxWidth().height(0.75.dp).background(line))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${formatListenTotal(topSong.totalSec)} · ${topSong.playCount} lượt",
                                        color = fg,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                    )
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(EditorialRecapTokens.CreamPaper)
                                            .clickable(onClick = onPlayTopTrack)
                                            .padding(horizontal = 16.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = EditorialRecapTokens.PaperInk, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Phát ngay", color = EditorialRecapTokens.PaperInk, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // TRANG 04: NGHỆ SĨ #1 (PINE MATTE + WARM SAND ROSTER)
                    val topArt = summary.topArtists.firstOrNull()
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            Text("CHƯƠNG 04 · NGHỆ SĨ SỐ 1", color = EditorialRecapTokens.Terracotta, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, letterSpacing = 1.6.sp)
                            Spacer(Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                CoverArt(url = topArt?.thumbUrl, size = 92.dp, cornerRadius = 46.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = topArt?.artist ?: "Chưa có dữ liệu",
                                        color = fg,
                                        fontSize = 26.sp,
                                        lineHeight = 30.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (topArt != null) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "${formatListenTotal(topArt.totalSec)} · chiếm ${summary.topArtistSharePct}% tổng thời lượng",
                                            color = muted,
                                            fontSize = 12.5.sp,
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("BẢNG XẾP HẠNG TOP 5", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(6.dp))
                            summary.topArtists.take(5).forEachIndexed { idx, a ->
                                Box(Modifier.fillMaxWidth().height(0.75.dp).background(line))
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "0${idx + 1}",
                                        color = if (idx == 0) EditorialRecapTokens.Terracotta else muted,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.width(28.dp),
                                    )
                                    Text(
                                        text = a.artist,
                                        color = fg,
                                        fontSize = 14.5.sp,
                                        fontWeight = if (idx == 0) FontWeight.Black else FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = formatListenTotal(a.totalSec),
                                        color = muted,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                    )
                                }
                            }
                        }
                    }
                }

                4 -> {
                    // TRANG 05: CHÂN DUNG GU ÂM NHẠC (ESPRESSO MATTE + TERRACOTTA STACKED BAR)
                    val todNames = listOf("Sáng", "Chiều", "Tối", "Đêm")
                    val todColors = listOf(Color(0xFFE8DFD1), Color(0xFFC9A67D), EditorialRecapTokens.Terracotta, Color(0xFF5A5652))
                    val todSum = summary.timeOfDaySeconds.sum().coerceAtLeast(1)
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.padding(top = 18.dp)) {
                            Text("CHƯƠNG 05 · CHÂN DUNG GU NHẠC", color = EditorialRecapTokens.Terracotta, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, letterSpacing = 1.6.sp)
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = summary.personaTitle.ifBlank { "Người Yêu Nhạc" },
                                color = fg,
                                fontSize = 38.sp,
                                lineHeight = 42.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-1.2).sp,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = summary.personaDesc,
                                color = fg.copy(alpha = 0.82f),
                                fontSize = 15.sp,
                                lineHeight = 23.sp,
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("PHÂN BỔ KHUNG GIỜ NGHE", color = muted, fontSize = 10.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.4.sp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                todNames.indices.forEach { i ->
                                    val w = (summary.timeOfDaySeconds.getOrElse(i) { 0 }.toFloat() / todSum.toFloat()).coerceAtLeast(0.04f)
                                    Box(Modifier.weight(w).fillMaxHeight().background(todColors[i]))
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                todNames.forEachIndexed { i, name ->
                                    val pct = (summary.timeOfDaySeconds.getOrElse(i) { 0 } * 100) / todSum
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Box(Modifier.size(7.dp).clip(CircleShape).background(todColors[i]))
                                            Text("$pct%", color = fg, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                        }
                                        Text(name, color = muted, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // TRANG 06: PHIẾU LƯU NIỆM / LINER NOTE 2026 (GIẤY KEM ARCHIVAL + CHIA SẺ PNG)
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .border(1.2.dp, EditorialRecapTokens.PaperInk, RoundedCornerShape(6.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                                Column {
                                    Text("TECYMISUT ARCHIVE", color = EditorialRecapTokens.PaperMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, letterSpacing = 1.6.sp)
                                    Text(editionYear, color = EditorialRecapTokens.PaperInk, fontSize = 36.sp, lineHeight = 36.sp, fontWeight = FontWeight.Black, letterSpacing = (-1.5).sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(userName.uppercase(), color = EditorialRecapTokens.PaperInk, fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                    Text(summary.periodLabel, color = EditorialRecapTokens.Vermilion, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Box(Modifier.fillMaxWidth().height(1.dp).background(EditorialRecapTokens.PaperInk))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("TOP NGHỆ SĨ", color = EditorialRecapTokens.PaperMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    summary.topArtists.take(5).forEachIndexed { idx, a ->
                                        Text("${idx + 1}. ${a.artist}", color = EditorialRecapTokens.PaperInk, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("TOP BÀI HÁT", color = EditorialRecapTokens.PaperMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    summary.topTracks.take(5).forEachIndexed { idx, t ->
                                        Text("${idx + 1}. ${t.title}", color = EditorialRecapTokens.PaperInk, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            Box(Modifier.fillMaxWidth().height(0.8.dp).background(EditorialRecapTokens.PaperHairline))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("THỜI LƯỢNG", color = EditorialRecapTokens.PaperMuted, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                                    Text(formatListenTotal(summary.totalSeconds), color = EditorialRecapTokens.PaperInk, fontSize = 20.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("GU ÂM NHẠC", color = EditorialRecapTokens.PaperMuted, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                                    Text(summary.personaTitle, color = EditorialRecapTokens.Vermilion, fontSize = 13.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(99.dp))
                                .background(EditorialRecapTokens.PaperInk)
                                .clickable(onClick = onSharePoster)
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = EditorialRecapTokens.CreamPaper, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Chia sẻ Poster $editionYear (PNG)", color = EditorialRecapTokens.CreamPaper, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Chân trang điều hướng lật sách
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (page > 0) "← Lật lại" else "Vuốt để lật trang",
                color = muted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(enabled = page > 0, onClick = onFlipPrev),
            )
            Text(
                text = if (page < totalPages - 1) "Lật tiếp →" else "Đóng tập san",
                color = fg,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.clickable(onClick = onFlipNext),
            )
        }
    }
}

/** Kết xuất Poster Recap Editorial 1080×1920 (giấy kem Archival + mực đen + điểm đỏ Vermilion, 0% AI). */
private fun shareEditorialRecapPoster(context: Context, userName: String, editionYear: String, summary: RecapSummary) {
    runCatching {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        canvas.drawColor(0xFFF4EFE6.toInt())

        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF111113.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        canvas.drawRect(RectF(52f, 52f, w - 52f, h - 52f), framePaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF111113.toInt()
            strokeWidth = 2.5f
        }
        val faintLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x33111113
            strokeWidth = 2f
        }
        val vermilionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD9381E.toInt()
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 32f
            letterSpacing = 0.12f
        }
        val inkHero = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF111113.toInt()
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 180f
            letterSpacing = -0.05f
        }
        val inkBig = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF111113.toInt()
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 96f
        }
        val inkLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF5D5952.toInt()
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 28f
            letterSpacing = 0.10f
        }
        val inkItem = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF111113.toInt()
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 40f
        }

        canvas.drawText("TECYMISUT ARCHIVE · ${summary.periodLabel.uppercase()}", 96f, 134f, vermilionPaint)
        canvas.drawText(editionYear, 90f, 304f, inkHero)
        canvas.drawText("${userName.uppercase()}  ·  ${summary.personaTitle.uppercase()}", 96f, 366f, inkLabel)
        canvas.drawLine(96f, 404f, w - 96f, 404f, linePaint)

        canvas.drawText("TỔNG THỜI LƯỢNG NGHE", 96f, 466f, inkLabel)
        canvas.drawText(formatListenTotal(summary.totalSeconds), 96f, 566f, inkBig)
        canvas.drawText(
            "${summary.totalPlays} LƯỢT TRỌN BÀI  ·  ${summary.activeDays} NGÀY  ·  CHUỖI ${summary.longestStreakDays} NGÀY",
            96f, 624f, inkLabel,
        )
        canvas.drawLine(96f, 668f, w - 96f, 668f, faintLine)

        canvas.drawText("TOP 5 BÀI HÁT", 96f, 730f, vermilionPaint)
        summary.topTracks.take(5).forEachIndexed { idx, t ->
            val y = 804f + idx * 78f
            canvas.drawText("0${idx + 1}  ${t.title.take(32)}", 96f, y, inkItem)
        }
        canvas.drawLine(96f, 1180f, w - 96f, 1180f, faintLine)

        canvas.drawText("TOP 5 NGHỆ SĨ", 96f, 1244f, vermilionPaint)
        summary.topArtists.take(5).forEachIndexed { idx, a ->
            val y = 1318f + idx * 78f
            canvas.drawText("0${idx + 1}  ${a.artist.take(32)}", 96f, y, inkItem)
        }
        canvas.drawLine(96f, 1710f, w - 96f, 1710f, linePaint)
        canvas.drawText("TECYMISUT · LINER NOTES $editionYear", 96f, 1800f, inkLabel)

        val dir = File(context.cacheDir, "recap").apply { mkdirs() }
        val outFile = File(dir, "tecymisut_recap_${editionYear}_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { fos -> bmp.compress(Bitmap.CompressFormat.PNG, 95, fos) }
        bmp.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Recap âm nhạc ${summary.periodLabel} trên Tecymisut!")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ Poster Recap"))
    }.onFailure {
        Toast.makeText(context, "Không thể tạo ảnh Recap lúc này", Toast.LENGTH_SHORT).show()
    }
}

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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate as drawRotate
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
import com.tecymisut.player.data.SocialClient
import com.tecymisut.player.model.ArtistListenerStanding
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.RecapSummary
import com.tecymisut.player.model.SavedRecapTicket
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.TrackStat
import com.tecymisut.player.model.formatListenTotal
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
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
    val paperSheenAlpha: Float = 0f,
    val zIndex: Float,
)

/**
 * Toán học lật trang 3D kiểu sách/tập san (Book-Turn / Vinyl Gatefold) — thuần hàm để test Shift-Left.
 * - `pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction`
 *   - `0f`: trang đang mở phẳng chính diện
 *   - `0f -> +1f`: trang hiện tại đang lật sang trái quanh gáy sách (`pivotX = 0f`, `rotationY -> -68°`) + vệt sáng giấy láng
 *   - `-1f -> 0f`: trang kế tiếp nằm ngay bên dưới đang được vén mở (`scale 0.94 -> 1.0`, bóng tối dần tan)
 */
object RecapPageFlipPhysics {
    val Identity = RecapBookFlipVisuals(
        rotationYDeg = 0f,
        pivotX = 0.5f,
        scale = 1f,
        alpha = 1f,
        foldShadowAlpha = 0f,
        paperSheenAlpha = 0f,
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
                paperSheenAlpha = 0f,
                zIndex = if (clamped >= 0f) 1f else 0f,
            )
        }
        return when {
            clamped >= 0f -> {
                // Trang đang lật qua trái quanh gáy trái
                val t = clamped.coerceIn(0f, 1f)
                val sheen = (sin(t * PI).toFloat() * 0.22f).coerceIn(0f, 0.24f)
                RecapBookFlipVisuals(
                    rotationYDeg = -t * 68f,
                    pivotX = 0f,
                    scale = 1f - t * 0.03f,
                    alpha = (1f - max(0f, (t - 0.72f) / 0.28f)).coerceIn(0f, 1f),
                    foldShadowAlpha = (t * 0.46f).coerceIn(0f, 0.5f),
                    paperSheenAlpha = sheen,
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
                    paperSheenAlpha = 0f,
                    zIndex = 0f,
                )
            }
        }
    }

    /** Tạo chuỗi mã vạch tất định (deterministic) từ dữ liệu nghe thật cho Phiếu Lưu Niệm & Poster PNG. */
    fun buildDeterministicBarcode(seed: String, bars: Int = 34): List<Int> {
        var h = 2166136261u
        for (ch in seed) {
            h = (h xor ch.code.toUInt()) * 16777619u
        }
        return List(bars.coerceIn(12, 64)) { idx ->
            val v = ((h shr (idx % 24)) xor (idx.toUInt() * 31u)) and 3u
            when (v.toInt()) {
                0 -> 1
                1 -> 2
                2 -> 3
                else -> 1
            }
        }
    }

    /** Tạo 3 phương án trắc nghiệm (1 đáp án đúng #1 + 2 mồi từ Top 2..5) xáo trộn tất định. */
    fun buildTrackQuizOptions(tracks: List<TrackStat>, seed: String): List<TrackStat> {
        val pool = tracks.distinctBy { it.trackId }.take(5)
        if (pool.size < 2) return pool
        val picked = mutableListOf(pool[0])
        picked.addAll(pool.drop(1).take(2))
        var h = 2166136261u
        for (ch in seed) h = (h xor ch.code.toUInt()) * 16777619u
        val shift = (h % picked.size.toUInt()).toInt()
        return List(picked.size) { idx -> picked[(idx + shift) % picked.size] }
    }
}

@Composable
fun EditorialRecapScreen(
    library: LibrarySnapshot,
    currentUserId: String? = null,
    onBack: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onSaveRecapTicket: (SavedRecapTicket) -> Unit = {},
    onRemoveRecapTicket: (String) -> Unit = {},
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
    var viewingSavedTicket by remember { mutableStateOf<SavedRecapTicket?>(null) }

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
    val currentTicketId = when (period) {
        RecapPeriod.YEAR -> "YEAR_${activeYear ?: 2026}"
        RecapPeriod.MONTH -> "MONTH_${activeMonth?.year ?: 2026}_${activeMonth?.month ?: 1}"
        RecapPeriod.ALL -> "ALL"
    }
    val isCurrentTicketSaved = library.savedRecapTickets.any { it.id == currentTicketId }

    val topArtistEntry = summary.topArtists.firstOrNull()
    var artistStanding by remember(topArtistEntry?.artist, topArtistEntry?.totalSec) {
        mutableStateOf<ArtistListenerStanding?>(null)
    }
    LaunchedEffect(topArtistEntry?.artist, topArtistEntry?.totalSec, currentUserId) {
        if (topArtistEntry != null) {
            artistStanding = SocialClient.fetchArtistListenerStanding(
                artistName = topArtistEntry.artist,
                mySeconds = topArtistEntry.totalSec,
                myUserId = currentUserId,
            )
        } else {
            artistStanding = null
        }
    }

    val saveCurrentTicket: () -> Unit = {
        val rankLine = artistStanding?.let { "${it.shortBadge()} · ${it.artistName}" }.orEmpty()
        onSaveRecapTicket(
            SavedRecapTicket(
                id = currentTicketId,
                editionYear = editionYear,
                periodLabel = subtitle,
                userName = library.profile.name,
                totalSeconds = summary.totalSeconds,
                totalPlays = summary.totalPlays,
                activeDays = summary.activeDays,
                longestStreakDays = summary.longestStreakDays,
                peakHour = summary.peakHour,
                personaTitle = summary.personaTitle.ifBlank { "Người Yêu Nhạc" },
                topTracks = summary.topTracks.take(5).map { it.title },
                topArtists = summary.topArtists.take(5).map { it.artist },
                artistRankLabel = rankLine,
                savedAtMs = System.currentTimeMillis(),
            ),
        )
        Toast.makeText(ctx, "Đã lưu Cuống Vé $subtitle vào Hộp Vé!", Toast.LENGTH_SHORT).show()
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

    viewingSavedTicket?.let { savedTk ->
        SavedRecapTicketViewerDialog(
            ticket = savedTk,
            onSharePoster = { shareSavedRecapTicketPoster(ctx, savedTk) },
            onDismiss = { viewingSavedTicket = null },
        )
    }

    if (storyOpen && (summary.totalPlays > 0 || summary.totalSeconds > 0)) {
        EditorialRecapBookDialog(
            userName = library.profile.name,
            editionYear = editionYear,
            summary = summary,
            period = period,
            artistStanding = artistStanding,
            isTicketSaved = isCurrentTicketSaved,
            onSaveTicket = saveCurrentTicket,
            onPlayTopTrack = {
                topPlaylistTracks.firstOrNull()?.let { first ->
                    storyOpen = false
                    onPlayTrack(first, topPlaylistTracks)
                }
            },
            onSharePoster = { shareEditorialRecapPoster(ctx, library.profile.name, editionYear, summary, artistStanding) },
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

                        // 1b. Hộp Vé Lưu Niệm Đã Lưu (Mở xem lại bất cứ lúc nào)
                        item(key = "saved_ticket_vault") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(EditorialRecapTokens.InkSurface)
                                    .border(0.75.dp, EditorialRecapTokens.InkHairline, RoundedCornerShape(16.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "HỘP VÉ LƯU NIỆM (${library.savedRecapTickets.size})",
                                        color = EditorialRecapTokens.CreamPaper,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 1.4.sp,
                                    )
                                    Text(
                                        text = if (isCurrentTicketSaved) "✓ Đã lưu $subtitle" else "+ Lưu vé $editionYear",
                                        color = if (isCurrentTicketSaved) EditorialRecapTokens.SlateMuted else EditorialRecapTokens.Vermilion,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.clickable(onClick = saveCurrentTicket),
                                    )
                                }
                                if (library.savedRecapTickets.isEmpty()) {
                                    Text(
                                        text = "Lưu cuống vé ở trang cuối Tập San (hoặc bấm + Lưu vé ở trên) để sưu tầm & mở lại bất cứ lúc nào.",
                                        color = EditorialRecapTokens.SlateMuted,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                    )
                                } else {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        itemsIndexed(library.savedRecapTickets, key = { _, tk -> tk.id }) { _, tk ->
                                            Column(
                                                modifier = Modifier
                                                    .width(172.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(EditorialRecapTokens.CreamPaper)
                                                    .border(1.2.dp, EditorialRecapTokens.PaperInk, RoundedCornerShape(8.dp))
                                                    .clickable { viewingSavedTicket = tk }
                                                    .padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Text("ADMIT ONE", color = EditorialRecapTokens.PaperMuted, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                                    Text("VERIFIED", color = EditorialRecapTokens.Vermilion, fontSize = 8.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                                }
                                                Text(tk.editionYear, color = EditorialRecapTokens.PaperInk, fontSize = 24.sp, lineHeight = 24.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
                                                Text(tk.periodLabel, color = EditorialRecapTokens.PaperMuted, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Box(Modifier.fillMaxWidth().height(0.8.dp).background(EditorialRecapTokens.PaperHairline))
                                                Text(formatListenTotal(tk.totalSeconds), color = EditorialRecapTokens.PaperInk, fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                                if (tk.artistRankLabel.isNotBlank()) {
                                                    Text(tk.artistRankLabel, color = EditorialRecapTokens.Vermilion, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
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
    artistStanding: ArtistListenerStanding?,
    isTicketSaved: Boolean,
    onSaveTicket: () -> Unit,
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
                        isCurrentPage = pagerState.currentPage == page,
                        userName = userName,
                        editionYear = editionYear,
                        summary = summary,
                        period = period,
                        artistStanding = artistStanding,
                        isTicketSaved = isTicketSaved,
                        onSaveTicket = onSaveTicket,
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

                    // Mép giấy xếp chồng ở cạnh phải — cảm giác cầm cuốn ấn bản dày có các trang nằm dưới
                    if (page < totalPages - 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .width(6.dp),
                        ) {
                            Box(Modifier.width(1.dp).fillMaxHeight().background(Color.Black.copy(alpha = 0.25f)))
                            Box(Modifier.width(1.5.dp).fillMaxHeight().background(EditorialRecapTokens.CreamSoft.copy(alpha = 0.45f)))
                            Box(Modifier.width(1.dp).fillMaxHeight().background(Color.Black.copy(alpha = 0.28f)))
                            Box(Modifier.width(1.5.dp).fillMaxHeight().background(EditorialRecapTokens.CreamSoft.copy(alpha = 0.32f)))
                            Box(Modifier.width(1.dp).fillMaxHeight().background(Color.Black.copy(alpha = 0.35f)))
                        }
                    }

                    // Vệt sáng giấy láng quét ngang mặt trang khi đang lật 3D
                    if (vis.paperSheenAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0f to Color.Transparent,
                                        0.42f to Color(0xFFFFFAF0).copy(alpha = vis.paperSheenAlpha),
                                        0.68f to Color.Transparent,
                                    ),
                                ),
                        )
                    }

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
    isCurrentPage: Boolean,
    userName: String,
    editionYear: String,
    summary: RecapSummary,
    period: RecapPeriod,
    artistStanding: ArtistListenerStanding?,
    isTicketSaved: Boolean,
    onSaveTicket: () -> Unit,
    onPlayTopTrack: () -> Unit,
    onSharePoster: () -> Unit,
    onDismiss: () -> Unit,
    onFlipNext: () -> Unit,
    onFlipPrev: () -> Unit,
) {
    val lowSpec = LocalLowSpecMode.current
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

    Box(modifier = Modifier.fillMaxSize().background(pageBg)) {
        // Trang 01 có Dải Obi-Strip Đỏ Son kiểu bìa đĩa than Nhật Bản chạy dọc toàn chiều cao cạnh phải
        if (page == 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(44.dp)
                    .background(EditorialRecapTokens.Vermilion)
                    .padding(vertical = 22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(EditorialRecapTokens.CreamPaper),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = editionYear.takeLast(2),
                            color = EditorialRecapTokens.PaperInk,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                    Text(
                        text = "STEREO · 33⅓ RPM · LP-$editionYear",
                        color = EditorialRecapTokens.CreamPaper,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.6.sp,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.rotate(90f),
                    )
                    Text(
                        text = "HI-FI",
                        color = EditorialRecapTokens.CreamPaper,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }

        // Trang 04 có chữ poster Nghệ sĩ #1 cực đại tràn mép kiểu áp-phích lễ hội âm nhạc Thụy Sĩ
        if (page == 3) {
            val ghostName = (summary.topArtists.firstOrNull()?.artist ?: "TECYMISUT").uppercase()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 64.dp),
                verticalArrangement = Arrangement.spacedBy((-14).dp),
            ) {
                repeat(2) {
                    Text(
                        text = ghostName,
                        color = EditorialRecapTokens.CreamPaper.copy(alpha = 0.055f),
                        fontSize = 86.sp,
                        lineHeight = 82.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-4).sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 24.dp,
                    end = if (page == 0) 58.dp else 24.dp,
                    top = 16.dp,
                    bottom = 16.dp,
                ),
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

            // Nội dung 6 chương đặc sắc
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (page) {
                    0 -> {
                        // CHƯƠNG 01: BÌA ĐĨA THAN NHẬT + DẢI OBI ĐỎ SON + SÓNG ÂM 12 THÁNG
                        val totalMin = (summary.totalSeconds / 60).coerceAtLeast(1)
                        val waveMax = summary.breakdownSeconds.maxOrNull()?.coerceAtLeast(1) ?: 1
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(modifier = Modifier.padding(top = 10.dp)) {
                                Text(
                                    text = editionYear.takeLast(2),
                                    color = EditorialRecapTokens.CreamPaper.copy(alpha = 0.055f),
                                    fontSize = 160.sp,
                                    lineHeight = 148.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-10).sp,
                                    modifier = Modifier.offset(x = (-8).dp, y = (-12).dp),
                                )
                                Column {
                                    Text(
                                        text = "PRESSING NO. 001 / $editionYear",
                                        color = EditorialRecapTokens.Vermilion,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 1.8.sp,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = editionYear,
                                        color = fg,
                                        fontSize = 84.sp,
                                        lineHeight = 80.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = (-4).sp,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Bản ép đĩa riêng của ${userName.uppercase()}",
                                        color = muted,
                                        fontSize = 12.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Dải sóng âm analog thật từ dữ liệu 12 tháng
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(28.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    val bars = if (summary.breakdownSeconds.isNotEmpty()) summary.breakdownSeconds else List(12) { 1 }
                                    val pk = bars.indices.maxByOrNull { bars[it] } ?: 0
                                    bars.forEachIndexed { idx, sec ->
                                        val h = (sec.toFloat() / waveMax.toFloat()).coerceIn(0.14f, 1f)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight(h)
                                                .background(if (idx == pk && sec > 0) EditorialRecapTokens.Vermilion else EditorialRecapTokens.CreamPaper.copy(alpha = 0.42f)),
                                        )
                                    }
                                }
                                Box(Modifier.fillMaxWidth().height(0.8.dp).background(line))
                                Text("TỔNG THỜI LƯỢNG ÉP ĐĨA", color = muted, fontSize = 10.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.5.sp)
                                Text(
                                    text = formatListenTotal(summary.totalSeconds),
                                    color = fg,
                                    fontSize = 42.sp,
                                    lineHeight = 44.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-1.5).sp,
                                )
                                Text("$totalMin phút âm thanh · ${summary.periodLabel}", color = muted, fontSize = 12.5.sp)
                                Box(Modifier.fillMaxWidth().height(0.8.dp).background(line))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    EditorialStatCell("Lượt phát", "${summary.totalPlays}")
                                    EditorialStatCell("Ngày nghe", "${summary.activeDays}")
                                    EditorialStatCell("Chuỗi dài", "${summary.longestStreakDays}d")
                                }
                            }
                        }
                    }

                    1 -> {
                        // CHƯƠNG 02: MÁY ĐO TẦN SỐ ANALOG / VU SCRUBBER CHẠM ĐỌC TỪNG THÁNG (GIẤY KEM)
                        val peakIdx = summary.breakdownSeconds.indices.maxByOrNull { summary.breakdownSeconds[it] } ?: 0
                        var activeIdx by remember(summary.periodLabel) { mutableIntStateOf(peakIdx) }
                        val selLabel = summary.breakdownLabels.getOrElse(activeIdx) { "—" }
                        val selSec = summary.breakdownSeconds.getOrElse(activeIdx) { 0 }
                        val maxSec = summary.breakdownSeconds.maxOrNull()?.coerceAtLeast(1) ?: 1
                        val selPct = ((selSec * 100) / maxSec).coerceIn(0, 100)

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                Text("CHƯƠNG 02 · STUDIO VU METER", color = EditorialRecapTokens.Vermilion, fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, letterSpacing = 1.6.sp)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (activeIdx == peakIdx) "$selLabel là đỉnh cao âm nhạc của bạn." else "Nhịp nghe tại $selLabel.",
                                    color = fg,
                                    fontSize = 30.sp,
                                    lineHeight = 34.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-1).sp,
                                )
                                Spacer(Modifier.height(10.dp))
                                // Khung đồng hồ đo Analog đọc trực tiếp tháng đang chọn
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, EditorialRecapTokens.PaperInk, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text("CON TRỎ ĐANG ĐỌC · $selLabel", color = muted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                        Text(formatListenTotal(selSec), color = fg, fontSize = 24.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = if (activeIdx == peakIdx) "PEAK 100%" else "$selPct% SO ĐỈNH",
                                            color = EditorialRecapTokens.Vermilion,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                        )
                                        Text("GIỜ VÀNG ${if (summary.peakHour >= 0) "${summary.peakHour}:00" else "—"}", color = muted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                    }
                                }
                            }

                            // Biểu đồ tần số kim mảnh có vạch chia dB + chạm từng cột để di chuyển kim Đỏ Son
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("CHẠM VÀO TỪNG CỘT ĐỂ DI CHUYỂN KIM ĐO", color = muted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, letterSpacing = 1.2.sp)
                                Box(modifier = Modifier.fillMaxWidth().height(176.dp)) {
                                    // Lưới vạch chia ngang tinh tế
                                    Column(modifier = Modifier.fillMaxSize().padding(bottom = 24.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                        repeat(4) {
                                            Box(Modifier.fillMaxWidth().height(0.75.dp).background(EditorialRecapTokens.PaperHairline))
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        verticalAlignment = Alignment.Bottom,
                                    ) {
                                        summary.breakdownLabels.forEachIndexed { idx, lbl ->
                                            val sec = summary.breakdownSeconds.getOrElse(idx) { 0 }
                                            val frac = (sec.toFloat() / maxSec.toFloat()).coerceIn(0.06f, 1f)
                                            val isSelected = idx == activeIdx
                                            val isPeak = idx == peakIdx && sec > 0
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clickable { activeIdx = idx },
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Bottom,
                                            ) {
                                                Box(
                                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                                    contentAlignment = Alignment.BottomCenter,
                                                ) {
                                                    // Kim dọc con trỏ đỏ chạy suốt chiều cao cột đang chọn
                                                    if (isSelected) {
                                                        Box(
                                                            modifier = Modifier
                                                                .width(1.5.dp)
                                                                .fillMaxHeight()
                                                                .background(EditorialRecapTokens.Vermilion.copy(alpha = 0.35f)),
                                                        )
                                                    }
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        if (isSelected) {
                                                            Box(Modifier.size(7.dp).clip(CircleShape).background(EditorialRecapTokens.Vermilion))
                                                            Spacer(Modifier.height(2.dp))
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth(if (isSelected) 0.72f else 0.56f)
                                                                .fillMaxHeight(frac)
                                                                .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                                                                .background(
                                                                    when {
                                                                        isSelected -> EditorialRecapTokens.Vermilion
                                                                        isPeak -> EditorialRecapTokens.PaperInk
                                                                        else -> EditorialRecapTokens.PaperInk.copy(alpha = 0.28f)
                                                                    },
                                                                ),
                                                        )
                                                    }
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                Text(
                                                    text = lbl,
                                                    color = if (isSelected) EditorialRecapTokens.Vermilion else muted,
                                                    fontSize = 9.sp,
                                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                                    fontFamily = FontFamily.Monospace,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // CHƯƠNG 03: CÂU HỎI ĐOÁN BÀI HÁT #1 -> LẬT MỞ MÂM ĐĨA THAN 12" QUAY 33⅓ RPM + CẦN KIM
                        val topSong = summary.topTracks.firstOrNull()
                        val quizOptions = remember(summary.topTracks, editionYear) {
                            RecapPageFlipPhysics.buildTrackQuizOptions(summary.topTracks, "$editionYear-${summary.totalSeconds}")
                        }
                        var pickedTrackId by remember(summary.periodLabel) { mutableStateOf<String?>(null) }
                        val quizRevealed = quizOptions.size < 2 || pickedTrackId != null
                        val quizCorrect = pickedTrackId != null && pickedTrackId == topSong?.trackId
                        var turntableSpinning by remember { mutableStateOf(true) }
                        val slideOut by animateFloatAsState(
                            targetValue = if (isCurrentPage && quizRevealed) 1f else 0f,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 170f),
                            label = "vinylSlideOut",
                        )
                        val tonearmDeg by animateFloatAsState(
                            targetValue = if (isCurrentPage && quizRevealed && turntableSpinning) 22f else 0f,
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 190f),
                            label = "tonearmDrop",
                        )
                        val spinTransition = rememberInfiniteTransition(label = "vinylSpin")
                        val spinDeg by spinTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 4800, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart,
                            ),
                            label = "vinylAngle",
                        )
                        val effectiveSpin = if (!lowSpec && isCurrentPage && quizRevealed && turntableSpinning) spinDeg else 0f

                        if (!quizRevealed) {
                            val letters = listOf("A", "B", "C")
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("CÂU HỎI #01 · TRƯỚC KHI LẬT ĐĨA", color = EditorialRecapTokens.Vermilion, fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, letterSpacing = 1.6.sp)
                                    Text(
                                        text = "Trong $editionYear, bản nhạc nào khiến bạn bật lại lâu nhất?",
                                        color = fg,
                                        fontSize = 27.sp,
                                        lineHeight = 31.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = (-0.8).sp,
                                    )
                                    Text("Chọn 1 đáp án để kéo đĩa than #01 ra khỏi bìa.", color = muted, fontSize = 12.5.sp)
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    quizOptions.forEachIndexed { idx, opt ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF17181D))
                                                .border(0.9.dp, EditorialRecapTokens.CreamPaper.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
                                                .clickable { pickedTrackId = opt.trackId }
                                                .padding(horizontal = 14.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .border(1.dp, EditorialRecapTokens.Vermilion, RoundedCornerShape(4.dp)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(letters.getOrElse(idx) { "A" }, color = EditorialRecapTokens.Vermilion, fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(opt.title, color = fg, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(opt.artist, color = muted, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = "Bỏ qua câu hỏi · Mở đáp án ngay →",
                                    color = muted,
                                    fontSize = 11.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.clickable { pickedTrackId = "__skip__" },
                                )
                            }
                        } else Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = when {
                                            pickedTrackId == null || pickedTrackId == "__skip__" -> "CHƯƠNG 03 · SIDE A #01"
                                            quizCorrect -> "CHÍNH XÁC · CHUẨN GU 100%"
                                            else -> "SUÝT TRÚNG · ĐÁP ÁN LÀ #01"
                                        },
                                        color = EditorialRecapTokens.Vermilion,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 1.6.sp,
                                    )
                                    Text("Chạm vào đĩa để hạ / nhấc kim", color = muted, fontSize = 12.sp)
                                }
                                Text(
                                    text = if (turntableSpinning) "33⅓ RPM ●" else "PAUSED",
                                    color = if (turntableSpinning) EditorialRecapTokens.Vermilion else muted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                )
                            }

                            // Cụm Mâm Đĩa Than Vật Lý: Đĩa trượt ra khỏi bìa + vệt sáng rãnh đĩa + Cần kim kim loại
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(232.dp)
                                    .clickable { turntableSpinning = !turntableSpinning },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(modifier = Modifier.width(292.dp).height(216.dp)) {
                                    // Đĩa than 12" trượt ra về bên phải và xoay tròn thực tế
                                    ComposeCanvas(
                                        modifier = Modifier
                                            .size(188.dp)
                                            .align(Alignment.CenterStart)
                                            .offset(x = (16f + slideOut * 84f).dp),
                                    ) {
                                        val c = Offset(size.width * 0.5f, size.height * 0.5f)
                                        val r = size.minDimension * 0.5f
                                        drawCircle(Color(0xFF141518), r, c)
                                        // Rãnh đĩa than xoay theo góc đĩa
                                        drawRotate(effectiveSpin, pivot = c) {
                                            for (step in listOf(0.92f, 0.84f, 0.76f, 0.68f, 0.58f, 0.48f)) {
                                                drawCircle(Color.White.copy(alpha = 0.065f), r * step, c, style = Stroke(1.1f))
                                            }
                                            // Nhãn đĩa Đỏ Son xoay thấy rõ tốc độ quay
                                            drawCircle(EditorialRecapTokens.Vermilion, r * 0.30f, c)
                                            drawLine(
                                                color = EditorialRecapTokens.CreamPaper.copy(alpha = 0.85f),
                                                start = Offset(c.x - r * 0.16f, c.y),
                                                end = Offset(c.x + r * 0.16f, c.y),
                                                strokeWidth = 3f,
                                                cap = StrokeCap.Round,
                                            )
                                            drawCircle(Color(0xFF0A0A0C), r * 0.075f, c)
                                        }
                                        // Vệt phản chiếu ánh sáng chéo cố định (anisotropic vinyl sheen)
                                        drawArc(
                                            color = Color.White.copy(alpha = 0.14f),
                                            startAngle = -52f,
                                            sweepAngle = 28f,
                                            useCenter = true,
                                            topLeft = Offset(c.x - r * 0.96f, c.y - r * 0.96f),
                                            size = Size(r * 1.92f, r * 1.92f),
                                        )
                                        drawArc(
                                            color = Color.White.copy(alpha = 0.10f),
                                            startAngle = 128f,
                                            sweepAngle = 28f,
                                            useCenter = true,
                                            topLeft = Offset(c.x - r * 0.96f, c.y - r * 0.96f),
                                            size = Size(r * 1.92f, r * 1.92f),
                                        )
                                        drawCircle(Color.White.copy(alpha = 0.16f), r, c, style = Stroke(1.2f))
                                    }

                                    // Cần kim Analog (Tonearm) xoay từ góc trên-phải hạ lên rãnh đĩa
                                    ComposeCanvas(
                                        modifier = Modifier
                                            .size(110.dp)
                                            .align(Alignment.TopEnd)
                                            .offset(x = 6.dp, y = (-4).dp),
                                    ) {
                                        val pivot = Offset(size.width * 0.82f, size.height * 0.18f)
                                        drawCircle(Color(0xFF2B2C32), 14f, pivot)
                                        drawCircle(EditorialRecapTokens.CreamPaper.copy(alpha = 0.65f), 5f, pivot)
                                        drawRotate(tonearmDeg, pivot = pivot) {
                                            val elbow = Offset(pivot.x - 10f, pivot.y + size.height * 0.56f)
                                            val head = Offset(elbow.x - 22f, elbow.y + 18f)
                                            drawLine(Color(0xFFD4D4D8), pivot, elbow, strokeWidth = 4.2f, cap = StrokeCap.Round)
                                            drawLine(Color(0xFFD4D4D8), elbow, head, strokeWidth = 4.2f, cap = StrokeCap.Round)
                                            drawCircle(EditorialRecapTokens.Vermilion, 5.5f, head)
                                        }
                                    }

                                    // Bìa đĩa vuông 12" nằm phía trước bên trái
                                    Box(
                                        modifier = Modifier
                                            .size(188.dp)
                                            .align(Alignment.CenterStart)
                                            .border(1.dp, EditorialRecapTokens.CreamPaper.copy(alpha = 0.22f), RoundedCornerShape(6.dp)),
                                    ) {
                                        CoverArt(url = topSong?.thumbUrl, size = 188.dp, cornerRadius = 6.dp)
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(8.dp)
                                                .background(EditorialRecapTokens.PaperInk.copy(alpha = 0.86f), RoundedCornerShape(3.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                        ) {
                                            Text("NO. 01", color = EditorialRecapTokens.CreamPaper, fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = topSong?.title ?: "Chưa có dữ liệu",
                                    color = fg,
                                    fontSize = 25.sp,
                                    lineHeight = 29.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (topSong != null) {
                                    Text(topSong.artist, color = muted, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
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
                        // CHƯƠNG 04: ÁP-PHÍCH LỄ HỘI ÂM NHẠC THỤY SĨ (HEADLINER BILLING)
                        val topArt = summary.topArtists.firstOrNull()
                        val tiers = listOf("HEADLINER", "CO-HEADLINER", "SPECIAL GUEST", "SUPPORT", "OPENER")
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("CHƯƠNG 04 · FESTIVAL BILLING", color = EditorialRecapTokens.Terracotta, fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, letterSpacing = 1.6.sp)
                                    Box(
                                        modifier = Modifier
                                            .background(EditorialRecapTokens.Vermilion, RoundedCornerShape(3.dp))
                                            .padding(horizontal = 7.dp, vertical = 2.dp),
                                    ) {
                                        Text("${summary.topArtistSharePct}% SHARE", color = EditorialRecapTokens.CreamPaper, fontSize = 9.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(96.dp)
                                            .border(1.5.dp, EditorialRecapTokens.CreamPaper.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                            .padding(4.dp),
                                    ) {
                                        CoverArt(url = topArt?.thumbUrl, size = 88.dp, cornerRadius = 2.dp)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("MAIN STAGE · $editionYear", color = EditorialRecapTokens.Terracotta, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                        Text(
                                            text = (topArt?.artist ?: "CHƯA CÓ DỮ LIỆU").uppercase(),
                                            color = fg,
                                            fontSize = 25.sp,
                                            lineHeight = 28.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = (-0.8).sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (topArt != null) {
                                            Spacer(Modifier.height(4.dp))
                                            Text("${formatListenTotal(topArt.totalSec)} · ${topArt.playCount} lượt", color = muted, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                                // Tem Thứ Hạng Người Nghe Cộng Đồng Thực Tế (Bạn nghe nhiều thứ mấy của nghệ sĩ này?)
                                if (topArt != null) {
                                    Spacer(Modifier.height(12.dp))
                                    val st = artistStanding
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, EditorialRecapTokens.CreamPaper.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
                                            .background(Color(0xFF13221D), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Text(
                                            text = if (st != null) "#${st.rank}" else "...",
                                            color = EditorialRecapTokens.Vermilion,
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = st?.shortBadge() ?: "ĐANG TRA CỨU THỨ HẠNG CỘNG ĐỒNG...",
                                                color = EditorialRecapTokens.CreamPaper,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace,
                                                letterSpacing = 0.6.sp,
                                            )
                                            Text(
                                                text = if (st != null && st.totalListeners > 1) {
                                                    "Trong số ${st.totalListeners} thành viên Tecymisut nghe ${topArt.artist}"
                                                } else {
                                                    "Thứ hạng người nghe ${topArt.artist} trên hệ thống Tecymisut"
                                                },
                                                color = muted,
                                                fontSize = 11.sp,
                                            )
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("LINEUP ĐÊM DIỄN $editionYear", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(6.dp))
                                summary.topArtists.take(5).forEachIndexed { idx, a ->
                                    Box(Modifier.fillMaxWidth().height(0.75.dp).background(line))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tiers.getOrElse(idx) { "GUEST" },
                                                color = if (idx == 0) EditorialRecapTokens.Terracotta else muted,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace,
                                                letterSpacing = 1.1.sp,
                                            )
                                            Text(
                                                text = a.artist,
                                                color = fg,
                                                fontSize = if (idx == 0) 16.sp else 14.sp,
                                                fontWeight = if (idx == 0) FontWeight.Black else FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            text = formatListenTotal(a.totalSec),
                                            color = if (idx == 0) EditorialRecapTokens.CreamPaper else muted,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    4 -> {
                        // CHƯƠNG 05: CÂU HỎI ĐOÁN KHUNG GIỜ VÀNG -> ĐỒNG HỒ MÂM ĐĨA 24 GIỜ + CASSETTE C-90
                        val todSum = summary.timeOfDaySeconds.sum().coerceAtLeast(1)
                        val todFracs = List(4) { i -> (summary.timeOfDaySeconds.getOrElse(i) { 0 }.toFloat() / todSum.toFloat()).coerceIn(0.08f, 1f) }
                        val peakH = if (summary.peakHour in 0..23) summary.peakHour else 22
                        val trueBucket = when (peakH) {
                            in 5..11 -> 0
                            in 12..17 -> 1
                            in 18..21 -> 2
                            else -> 3
                        }
                        var pickedBucket by remember(summary.periodLabel) { mutableStateOf<Int?>(null) }
                        val needleSweep by animateFloatAsState(
                            targetValue = if (pickedBucket != null) peakH.toFloat() else 0f,
                            animationSpec = spring(dampingRatio = 0.76f, stiffness = 140f),
                            label = "clockNeedleSweep",
                        )
                        val peakAngleRad = ((needleSweep / 24.0) * 2.0 * PI - PI / 2.0)

                        if (pickedBucket == null) {
                            val opts = listOf("Sáng sớm (05h–11h)", "Buổi chiều (12h–17h)", "Chập tối (18h–21h)", "Đêm khuya (22h–04h)")
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("CÂU HỎI #02 · NHỊP SINH HỌC ÂM NHẠC", color = EditorialRecapTokens.Terracotta, fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, letterSpacing = 1.6.sp)
                                    Text(
                                        text = "Bạn nghĩ khung giờ nào mình nghe nhạc nhiều nhất?",
                                        color = fg,
                                        fontSize = 27.sp,
                                        lineHeight = 31.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = (-0.8).sp,
                                    )
                                    Text("Chạm 1 khung giờ để kim Đỏ Son quay tới Giờ Vàng thật của bạn.", color = muted, fontSize = 12.5.sp)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    opts.forEachIndexed { idx, label ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF211A17))
                                                .border(0.9.dp, EditorialRecapTokens.CreamPaper.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
                                                .clickable { pickedBucket = idx }
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(label, color = fg, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            Text("0${idx + 1}", color = EditorialRecapTokens.Terracotta, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                                Text(
                                    text = "Mở thẳng Đồng Hồ 24H →",
                                    color = muted,
                                    fontSize = 11.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.clickable { pickedBucket = -1 },
                                )
                            }
                        } else Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            // Nhãn băng Cassette vật lý C-90 ở phần trên
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .border(1.dp, EditorialRecapTokens.CreamPaper.copy(alpha = 0.24f), RoundedCornerShape(6.dp))
                                    .background(Color(0xFF1F1916), RoundedCornerShape(6.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = when {
                                            pickedBucket == trueBucket -> "CHÍNH XÁC · GIỜ VÀNG ${peakH}:00"
                                            pickedBucket == -1 -> "SIDE B · CASSETTE C-90 · ${peakH}:00"
                                            else -> "THỰC TẾ LÀ ${peakH}:00 · CASSETTE C-90"
                                        },
                                        color = EditorialRecapTokens.Terracotta,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 1.2.sp,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        repeat(2) {
                                            Box(Modifier.size(12.dp).clip(CircleShape).border(1.2.dp, EditorialRecapTokens.CreamPaper.copy(alpha = 0.5f), CircleShape))
                                        }
                                    }
                                }
                                Text(
                                    text = summary.personaTitle.ifBlank { "Người Yêu Nhạc" },
                                    color = fg,
                                    fontSize = 30.sp,
                                    lineHeight = 33.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-0.8).sp,
                                )
                                Text(
                                    text = summary.personaDesc,
                                    color = fg.copy(alpha = 0.78f),
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                )
                            }

                            // Đồng hồ tròn 24 giờ kiểu đồng hồ Thụy Sĩ hiển thị 4 khung giờ + kim Đỏ Son chỉ đúng giờ vàng
                            Box(
                                modifier = Modifier.fillMaxWidth().height(198.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                ComposeCanvas(modifier = Modifier.size(188.dp)) {
                                    val c = Offset(size.width * 0.5f, size.height * 0.5f)
                                    val outerR = size.minDimension * 0.46f
                                    // Vòng tròn chia 24 vạch giờ
                                    drawCircle(EditorialRecapTokens.CreamPaper.copy(alpha = 0.16f), outerR, c, style = Stroke(1.2f))
                                    drawCircle(EditorialRecapTokens.CreamPaper.copy(alpha = 0.10f), outerR * 0.62f, c, style = Stroke(1f))
                                    for (h in 0 until 24) {
                                        val ang = (h / 24.0) * 2.0 * PI - PI / 2.0
                                        val major = h % 6 == 0
                                        val r0 = outerR * (if (major) 0.84f else 0.91f)
                                        drawLine(
                                            color = EditorialRecapTokens.CreamPaper.copy(alpha = if (major) 0.7f else 0.25f),
                                            start = Offset(c.x + (cos(ang) * r0).toFloat(), c.y + (sin(ang) * r0).toFloat()),
                                            end = Offset(c.x + (cos(ang) * outerR).toFloat(), c.y + (sin(ang) * outerR).toFloat()),
                                            strokeWidth = if (major) 2.2f else 1.1f,
                                        )
                                    }
                                    // 4 cung cường độ nghe: Sáng (5-11), Chiều (12-17), Tối (18-21), Đêm (22-4)
                                    val arcs = listOf(
                                        Triple(-15f, 90f, Color(0xFFE8DFD1)),
                                        Triple(90f, 80f, Color(0xFFC9A67D)),
                                        Triple(180f, 62f, EditorialRecapTokens.Terracotta),
                                        Triple(248f, 92f, Color(0xFF8B847E)),
                                    )
                                    arcs.forEachIndexed { idx, (startDeg, sweepDeg, col) ->
                                        val bandR = outerR * (0.36f + todFracs[idx] * 0.44f)
                                        drawArc(
                                            color = col.copy(alpha = 0.88f),
                                            startAngle = startDeg,
                                            sweepAngle = sweepDeg,
                                            useCenter = false,
                                            topLeft = Offset(c.x - bandR, c.y - bandR),
                                            size = Size(bandR * 2f, bandR * 2f),
                                            style = Stroke(width = 10f, cap = StrokeCap.Butt),
                                        )
                                    }
                                    // Kim Đỏ Son chỉ chính xác Giờ Vàng
                                    val needleEnd = Offset(
                                        c.x + (cos(peakAngleRad) * outerR * 0.94f).toFloat(),
                                        c.y + (sin(peakAngleRad) * outerR * 0.94f).toFloat(),
                                    )
                                    drawLine(EditorialRecapTokens.Vermilion, c, needleEnd, strokeWidth = 3.2f, cap = StrokeCap.Round)
                                    drawCircle(EditorialRecapTokens.Vermilion, 6f, c)
                                    drawCircle(EditorialRecapTokens.EspressoMatte, 2.5f, c)
                                }
                                Text("00H", color = muted, fontSize = 9.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.TopCenter))
                                Text("12H", color = muted, fontSize = 9.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.BottomCenter))
                                Text("18H", color = muted, fontSize = 9.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp))
                                Text("06H", color = muted, fontSize = 9.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp))
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                val todNames = listOf("Sáng", "Chiều", "Tối", "Đêm")
                                todNames.forEachIndexed { i, n ->
                                    val pct = (summary.timeOfDaySeconds.getOrElse(i) { 0 } * 100) / todSum
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$pct%", color = fg, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                        Text(n, color = muted, fontSize = 10.5.sp)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // CHƯƠNG 06: CUỐNG VÉ CONCERT ĐỤC LỖ + MÃ VẠCH TẤT ĐỊNH + DẤU MỘC MỰC ĐỎ NGHIÊNG -11°
                        val barcode = remember(summary.totalSeconds, summary.totalPlays, editionYear) {
                            RecapPageFlipPhysics.buildDeterministicBarcode("$editionYear-${summary.totalSeconds}-${summary.totalPlays}-$userName")
                        }
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.4.dp, EditorialRecapTokens.PaperInk, RoundedCornerShape(6.dp))
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                                        Column {
                                            Text("ADMIT ONE · ARCHIVE STUB", color = EditorialRecapTokens.PaperMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, letterSpacing = 1.5.sp)
                                            Text(editionYear, color = EditorialRecapTokens.PaperInk, fontSize = 36.sp, lineHeight = 36.sp, fontWeight = FontWeight.Black, letterSpacing = (-1.5).sp)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(userName.uppercase(), color = EditorialRecapTokens.PaperInk, fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                            Text(summary.periodLabel, color = EditorialRecapTokens.Vermilion, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Box(Modifier.fillMaxWidth().height(1.dp).background(EditorialRecapTokens.PaperInk))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text("TOP NGHỆ SĨ", color = EditorialRecapTokens.PaperMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                            summary.topArtists.take(4).forEachIndexed { idx, a ->
                                                Text("${idx + 1}. ${a.artist}", color = EditorialRecapTokens.PaperInk, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text("TOP BÀI HÁT", color = EditorialRecapTokens.PaperMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                            summary.topTracks.take(4).forEachIndexed { idx, t ->
                                                Text("${idx + 1}. ${t.title}", color = EditorialRecapTokens.PaperInk, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }

                                    // Đường răng cưa xé vé + 2 vết đục nửa vòng tròn hai bên mép
                                    ComposeCanvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                                        val midY = size.height * 0.5f
                                        drawLine(
                                            color = EditorialRecapTokens.PaperInk.copy(alpha = 0.45f),
                                            start = Offset(0f, midY),
                                            end = Offset(size.width, midY),
                                            strokeWidth = 2f,
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                                        )
                                        // Rãnh đục vé trùng màu giấy nền ngoài
                                        drawCircle(EditorialRecapTokens.CreamPaper, 18f, Offset(-18f, midY))
                                        drawCircle(EditorialRecapTokens.PaperInk, 18f, Offset(-18f, midY), style = Stroke(2.2f))
                                        drawCircle(EditorialRecapTokens.CreamPaper, 18f, Offset(size.width + 18f, midY))
                                        drawCircle(EditorialRecapTokens.PaperInk, 18f, Offset(size.width + 18f, midY), style = Stroke(2.2f))
                                    }

                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text("TỔNG THỜI LƯỢNG", color = EditorialRecapTokens.PaperMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                            Text(formatListenTotal(summary.totalSeconds), color = EditorialRecapTokens.PaperInk, fontSize = 20.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("GU ÂM NHẠC", color = EditorialRecapTokens.PaperMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                            Text(summary.personaTitle, color = EditorialRecapTokens.Vermilion, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                    if (artistStanding != null) {
                                        Text(
                                            text = "${artistStanding.shortBadge()} (${artistStanding.artistName})",
                                            color = EditorialRecapTokens.PaperInk,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    // Mã vạch tất định in sắc nét
                                    ComposeCanvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
                                        val totalUnits = barcode.sum() + barcode.size
                                        val unitW = size.width / totalUnits.toFloat()
                                        var x = 0f
                                        barcode.forEach { wUnits ->
                                            val bw = wUnits * unitW
                                            drawRect(EditorialRecapTokens.PaperInk, topLeft = Offset(x, 0f), size = Size(bw, size.height))
                                            x += bw + unitW
                                        }
                                    }
                                    Text(
                                        text = "TM-$editionYear-${summary.totalPlays.toString().padStart(4, '0')}-${summary.activeDays.toString().padStart(3, '0')}",
                                        color = EditorialRecapTokens.PaperMuted,
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 2.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }

                                // Dấu mộc mực Đỏ Son đóng nghiêng -11° kiểu vé phát hành thật
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 64.dp, end = 12.dp)
                                        .rotate(-11f)
                                        .border(1.8.dp, EditorialRecapTokens.Vermilion.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = "VERIFIED · $editionYear",
                                        color = EditorialRecapTokens.Vermilion.copy(alpha = 0.88f),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 1.2.sp,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(if (isTicketSaved) EditorialRecapTokens.CreamSoft else EditorialRecapTokens.Vermilion)
                                        .border(1.2.dp, if (isTicketSaved) EditorialRecapTokens.PaperInk else EditorialRecapTokens.Vermilion, RoundedCornerShape(99.dp))
                                        .clickable(onClick = onSaveTicket)
                                        .padding(vertical = 13.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (isTicketSaved) "✓ Đã lưu Hộp Vé" else "★ Lưu vào Hộp Vé",
                                        color = if (isTicketSaved) EditorialRecapTokens.PaperInk else EditorialRecapTokens.CreamPaper,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(EditorialRecapTokens.PaperInk)
                                        .clickable(onClick = onSharePoster)
                                        .padding(vertical = 13.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, tint = EditorialRecapTokens.CreamPaper, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Xuất PNG", color = EditorialRecapTokens.CreamPaper, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
                                }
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
}

/** Hộp xem lại Cuống Vé Lưu Niệm đã lưu bất cứ lúc nào (đục lỗ + mã vạch + dấu mộc đỏ + xuất PNG). */
@Composable
private fun SavedRecapTicketViewerDialog(
    ticket: SavedRecapTicket,
    onSharePoster: () -> Unit,
    onDismiss: () -> Unit,
) {
    val barcode = remember(ticket.id, ticket.totalSeconds, ticket.totalPlays) {
        RecapPageFlipPhysics.buildDeterministicBarcode("${ticket.editionYear}-${ticket.totalSeconds}-${ticket.totalPlays}-${ticket.userName}")
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE8060608))
                .clickable(onClick = onDismiss)
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EditorialRecapTokens.CreamPaper)
                    .clickable(enabled = false) {}
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.4.dp, EditorialRecapTokens.PaperInk, RoundedCornerShape(6.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                            Column {
                                Text("SAVED TICKET · ARCHIVE STUB", color = EditorialRecapTokens.PaperMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, letterSpacing = 1.4.sp)
                                Text(ticket.editionYear, color = EditorialRecapTokens.PaperInk, fontSize = 36.sp, lineHeight = 36.sp, fontWeight = FontWeight.Black, letterSpacing = (-1.5).sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(ticket.userName.uppercase(), color = EditorialRecapTokens.PaperInk, fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                Text(ticket.periodLabel, color = EditorialRecapTokens.Vermilion, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(EditorialRecapTokens.PaperInk))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("TOP NGHỆ SĨ", color = EditorialRecapTokens.PaperMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                ticket.topArtists.take(4).forEachIndexed { idx, a ->
                                    Text("${idx + 1}. $a", color = EditorialRecapTokens.PaperInk, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("TOP BÀI HÁT", color = EditorialRecapTokens.PaperMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                ticket.topTracks.take(4).forEachIndexed { idx, t ->
                                    Text("${idx + 1}. $t", color = EditorialRecapTokens.PaperInk, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        ComposeCanvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                            val midY = size.height * 0.5f
                            drawLine(
                                color = EditorialRecapTokens.PaperInk.copy(alpha = 0.45f),
                                start = Offset(0f, midY),
                                end = Offset(size.width, midY),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                            )
                            drawCircle(EditorialRecapTokens.CreamPaper, 18f, Offset(-18f, midY))
                            drawCircle(EditorialRecapTokens.PaperInk, 18f, Offset(-18f, midY), style = Stroke(2.2f))
                            drawCircle(EditorialRecapTokens.CreamPaper, 18f, Offset(size.width + 18f, midY))
                            drawCircle(EditorialRecapTokens.PaperInk, 18f, Offset(size.width + 18f, midY), style = Stroke(2.2f))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("TỔNG THỜI LƯỢNG", color = EditorialRecapTokens.PaperMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Text(formatListenTotal(ticket.totalSeconds), color = EditorialRecapTokens.PaperInk, fontSize = 20.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("GU ÂM NHẠC", color = EditorialRecapTokens.PaperMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Text(ticket.personaTitle, color = EditorialRecapTokens.Vermilion, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        if (ticket.artistRankLabel.isNotBlank()) {
                            Text(
                                text = ticket.artistRankLabel,
                                color = EditorialRecapTokens.PaperInk,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        ComposeCanvas(modifier = Modifier.fillMaxWidth().height(32.dp)) {
                            val totalUnits = barcode.sum() + barcode.size
                            val unitW = size.width / totalUnits.toFloat()
                            var x = 0f
                            barcode.forEach { wUnits ->
                                val bw = wUnits * unitW
                                drawRect(EditorialRecapTokens.PaperInk, topLeft = Offset(x, 0f), size = Size(bw, size.height))
                                x += bw + unitW
                            }
                        }
                        Text(
                            text = "TM-${ticket.editionYear}-${ticket.totalPlays.toString().padStart(4, '0')}-${ticket.activeDays.toString().padStart(3, '0')}",
                            color = EditorialRecapTokens.PaperMuted,
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 58.dp, end = 12.dp)
                            .rotate(-11f)
                            .border(1.8.dp, EditorialRecapTokens.Vermilion.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text("VERIFIED · ${ticket.editionYear}", color = EditorialRecapTokens.Vermilion, fontSize = 9.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(99.dp))
                            .border(1.2.dp, EditorialRecapTokens.PaperInk, RoundedCornerShape(99.dp))
                            .clickable(onClick = onDismiss)
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Đóng", color = EditorialRecapTokens.PaperInk, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(99.dp))
                            .background(EditorialRecapTokens.PaperInk)
                            .clickable(onClick = onSharePoster)
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = EditorialRecapTokens.CreamPaper, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Xuất PNG", color = EditorialRecapTokens.CreamPaper, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

private fun shareSavedRecapTicketPoster(context: Context, ticket: SavedRecapTicket) {
    val synthetic = RecapSummary(
        totalSeconds = ticket.totalSeconds,
        totalPlays = ticket.totalPlays,
        uniqueTracks = ticket.topTracks.size,
        uniqueArtists = ticket.topArtists.size,
        topTracks = ticket.topTracks.mapIndexed { i, title ->
            TrackStat(trackId = "tk_$i", title = title, artist = "", thumbUrl = null, playCount = 0, totalSec = 0)
        },
        topArtists = ticket.topArtists.map { name ->
            com.tecymisut.player.model.ArtistStat(artist = name, thumbUrl = null, playCount = 0, totalSec = 0)
        },
        periodLabel = ticket.periodLabel,
        activeDays = ticket.activeDays,
        longestStreakDays = ticket.longestStreakDays,
        peakHour = ticket.peakHour,
        personaTitle = ticket.personaTitle,
    )
    val standing = if (ticket.artistRankLabel.isNotBlank()) {
        ArtistListenerStanding(artistName = ticket.topArtists.firstOrNull().orEmpty(), rank = 1, totalListeners = 1, topPercent = 1, mySeconds = ticket.totalSeconds, isCommunityVerified = false)
    } else null
    shareEditorialRecapPoster(context, ticket.userName, ticket.editionYear, synthetic, standing, overrideRankText = ticket.artistRankLabel)
}

/** Kết xuất Poster Recap Editorial 1080×1920 (giấy kem Archival + mực đen + điểm đỏ Vermilion, 0% AI). */
private fun shareEditorialRecapPoster(
    context: Context,
    userName: String,
    editionYear: String,
    summary: RecapSummary,
    artistStanding: ArtistListenerStanding? = null,
    overrideRankText: String = "",
) {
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
        val rankPrint = overrideRankText.ifBlank {
            artistStanding?.let { "${it.shortBadge()} (${it.artistName})" }.orEmpty()
        }
        if (rankPrint.isNotBlank()) {
            canvas.drawText(rankPrint.take(44), 96f, 660f, vermilionPaint)
        }
        canvas.drawLine(96f, 682f, w - 96f, 682f, faintLine)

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
        canvas.drawLine(96f, 1650f, w - 96f, 1650f, linePaint)
        // Mã vạch tất định & dấu mộc đỏ nghiêng trên Poster PNG
        val barcode = RecapPageFlipPhysics.buildDeterministicBarcode("$editionYear-${summary.totalSeconds}-${summary.totalPlays}-$userName", 36)
        val totalU = barcode.sum() + barcode.size
        val barAreaW = w - 192f
        val uW = barAreaW / totalU.toFloat()
        var bx = 96f
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF111113.toInt() }
        barcode.forEach { units ->
            val bw = units * uW
            canvas.drawRect(bx, 1682f, bx + bw, 1776f, barPaint)
            bx += bw + uW
        }
        canvas.drawText("ADMIT ONE · TM-$editionYear-${summary.totalPlays.toString().padStart(4, '0')}", 96f, 1832f, inkLabel)

        // Dấu mộc mực Đỏ Son nghiêng -11° góc trên phải
        canvas.save()
        canvas.rotate(-11f, w - 240f, 240f)
        val stampStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD9381E.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawRoundRect(RectF(w - 415f, 195f, w - 75f, 285f), 12f, 12f, stampStroke)
        canvas.drawText("VERIFIED · $editionYear", w - 392f, 252f, vermilionPaint)
        canvas.restore()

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

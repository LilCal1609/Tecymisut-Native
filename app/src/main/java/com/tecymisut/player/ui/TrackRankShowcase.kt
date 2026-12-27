package com.tecymisut.player.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecymisut.player.model.AppLanguage
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackMasteryTier

@Immutable
data class TrackShowcaseEntry(
    val track: Track,
    val listenSec: Int,
    val tier: TrackMasteryTier?,
)

private fun DrawScope.poly(pts: List<Pair<Float, Float>>, fill: Color? = null, stroke: Color? = null, strokePx: Float = 0f) {
    val sx = size.width / 64f
    val sy = size.height / 64f
    val p = Path().apply {
        pts.forEachIndexed { i, (x, y) ->
            if (i == 0) moveTo(x * sx, y * sy) else lineTo(x * sx, y * sy)
        }
        close()
    }
    if (fill != null) drawPath(p, fill)
    if (stroke != null && strokePx > 0f) {
        drawPath(p, stroke, style = Stroke(width = strokePx * sx, join = StrokeJoin.Round))
    }
}

/**
 * Huy hiệu rank đa diện sắc nét kiểu Valorant (Sắt → Đồng → Bạc → Vàng → Bạch Kim → Kim Cương).
 * Khi tier == null (< 10 phút), vẽ đúng 1 ô khiên lục giác rỗng nhỏ gọn (có mực dâng mảnh nếu đã nghe > 0s).
 */
@Composable
fun ValorantRankEmblem(
    tier: TrackMasteryTier?,
    size: Dp = 18.dp,
    progressToIron: Float = 0f,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val sx = this.size.width / 64f
        val sy = this.size.height / 64f
        when (tier) {
            null -> {
                val hexPts = listOf(32f to 7f, 54f to 19f, 50f to 45f, 32f to 57f, 14f to 45f, 10f to 19f)
                val hexPath = Path().apply {
                    hexPts.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x * sx, y * sy) else lineTo(x * sx, y * sy) }
                    close()
                }
                drawPath(hexPath, Color.White.copy(alpha = 0.035f))
                val p = progressToIron.coerceIn(0f, 1f)
                if (p > 0.01f) {
                    clipPath(hexPath) {
                        val topY = (54f - p * 44f) * sy
                        drawRect(
                            color = Color.White.copy(alpha = 0.24f),
                            topLeft = Offset(0f, topY),
                            size = androidx.compose.ui.geometry.Size(this.size.width, this.size.height - topY),
                        )
                    }
                }
                drawPath(hexPath, Color.White.copy(alpha = 0.18f), style = Stroke(width = 2.4f * sx, join = StrokeJoin.Round))
                poly(
                    listOf(32f to 18f, 43f to 25f, 40f to 40f, 32f to 46f, 24f to 40f, 21f to 25f),
                    stroke = Color.White.copy(alpha = 0.10f),
                    strokePx = 1.5f,
                )
            }
            TrackMasteryTier.IRON -> {
                poly(listOf(32f to 6f, 54f to 18f, 49f to 45f, 32f to 58f, 15f to 45f, 10f to 18f), Color(0xFF2A303A), Color(0xFF9CA3AF), 2.2f)
                poly(listOf(32f to 6f, 54f to 18f, 32f to 32f, 10f to 18f), Color(0xA66B7280))
                poly(listOf(32f to 12f, 47f to 21f, 43f to 42f, 32f to 51f, 21f to 42f, 17f to 21f), Color(0xFF3F4754), Color(0xFFD1D5DB), 1.4f)
                poly(listOf(32f to 19f, 42f to 27f, 32f to 43f, 22f to 27f), Color(0xFF9CA3AF))
                poly(listOf(32f to 19f, 42f to 27f, 32f to 31f), Color(0xFFE5E7EB))
                poly(listOf(32f to 26f, 37f to 31f, 32f to 38f, 27f to 31f), Color(0xFF1F242D))
            }
            TrackMasteryTier.BRONZE -> {
                poly(listOf(32f to 5f, 56f to 16f, 51f to 44f, 32f to 59f, 13f to 44f, 8f to 16f), Color(0xFF462010), Color(0xFFE0925E), 2.2f)
                poly(listOf(8f to 16f, 21f to 23f, 19f to 40f, 13f to 44f), Color(0xFFB55D2E))
                poly(listOf(56f to 16f, 43f to 23f, 45f to 40f, 51f to 44f), Color(0xFF8C431E))
                poly(listOf(32f to 10f, 49f to 19f, 44f to 42f, 32f to 52f, 20f to 42f, 15f to 19f), Color(0xFF6E3317), Color(0xFFF4C29E), 1.4f)
                poly(listOf(32f to 16f, 43f to 26f, 32f to 46f, 21f to 26f), Color(0xFFD97D48))
                poly(listOf(32f to 16f, 43f to 26f, 32f to 31f), Color(0xFFFAD4B8))
                poly(listOf(32f to 25f, 38f to 31f, 32f to 40f, 26f to 31f), Color(0xFF3B1A0C), Color(0xFFF6C8A4), 1.2f)
            }
            TrackMasteryTier.SILVER -> {
                poly(listOf(6f to 16f, 21f to 11f, 32f to 4f, 43f to 11f, 58f to 16f, 50f to 45f, 32f to 60f, 14f to 45f), Color(0xFF273242), Color(0xFFE2E8F0), 2.0f)
                poly(listOf(6f to 16f, 22f to 22f, 20f to 42f, 14f to 45f), Color(0xFF94A3B8))
                poly(listOf(58f to 16f, 42f to 22f, 44f to 42f, 50f to 45f), Color(0xFF64748B))
                poly(listOf(32f to 9f, 48f to 20f, 43f to 43f, 32f to 54f, 21f to 43f, 16f to 20f), Color(0xFF475569), Color(0xFFF8FAFC), 1.5f)
                poly(listOf(32f to 14f, 44f to 27f, 32f to 48f, 20f to 27f), Color(0xFFCBD5E1))
                poly(listOf(32f to 14f, 44f to 27f, 32f to 30f), Color.White)
                poly(listOf(32f to 22f, 38f to 30f, 32f to 40f, 26f to 30f), Color(0xFFF8FAFC))
                poly(listOf(32f to 25f, 35f to 30f, 32f to 35f, 29f to 30f), Color(0xFF334155))
            }
            TrackMasteryTier.GOLD -> {
                poly(listOf(4f to 18f, 19f to 14f, 25f to 6f, 32f to 2f, 39f to 6f, 45f to 14f, 60f to 18f, 51f to 45f, 32f to 61f, 13f to 45f), Color(0xFF451A03), Color(0xFFFACC15), 2.0f)
                poly(listOf(4f to 18f, 20f to 23f, 19f to 41f, 13f to 45f), Color(0xFFD97706))
                poly(listOf(60f to 18f, 44f to 23f, 45f to 41f, 51f to 45f), Color(0xFFB45309))
                poly(listOf(32f to 6f, 49f to 19f, 44f to 44f, 32f to 55f, 20f to 44f, 15f to 19f), Color(0xFF92400E), Color(0xFFFEF08A), 1.6f)
                poly(listOf(32f to 12f, 45f to 27f, 32f to 49f, 19f to 27f), Color(0xFFF59E0B))
                poly(listOf(32f to 12f, 45f to 27f, 32f to 30f, 19f to 27f), Color(0xFFFDE047))
                poly(listOf(32f to 20f, 39f to 30f, 32f to 42f, 25f to 30f), Color(0xFFFEF9C3))
                poly(listOf(32f to 24f, 36f to 30f, 32f to 37f, 28f to 30f), Color(0xFFD97706))
            }
            TrackMasteryTier.PLATINUM -> {
                poly(listOf(3f to 19f, 19f to 12f, 32f to 3f, 45f to 12f, 61f to 19f, 52f to 44f, 32f to 61f, 12f to 44f), Color(0xFF083344), Color(0xFF67E8F9), 2.0f)
                poly(listOf(3f to 19f, 20f to 24f, 18f to 41f, 12f to 44f), Color(0xFF06B6D4))
                poly(listOf(61f to 19f, 44f to 24f, 46f to 41f, 52f to 44f), Color(0xFF0E7490))
                poly(listOf(19f to 12f, 32f to 3f, 32f to 19f, 17f to 22f), Color(0xFF22D3EE))
                poly(listOf(45f to 12f, 32f to 3f, 32f to 19f, 47f to 22f), Color(0xFF0891B2))
                poly(listOf(32f to 10f, 47f to 22f, 43f to 43f, 32f to 54f, 21f to 43f, 17f to 22f), Color(0xFF155E75), Color(0xFFCFFAFE), 1.6f)
                poly(listOf(32f to 15f, 43f to 29f, 32f to 48f, 21f to 29f), Color(0xFF22D3EE))
                poly(listOf(32f to 15f, 43f to 29f, 32f to 31f, 21f to 29f), Color(0xFFECFEFF))
                poly(listOf(32f to 23f, 38f to 31f, 32f to 41f, 26f to 31f), Color(0xFFA5F3FC))
                poly(listOf(32f to 27f, 35f to 31f, 32f to 36f, 29f to 31f), Color.White)
            }
            TrackMasteryTier.DIAMOND -> {
                poly(listOf(2f to 24f, 18f to 12f, 32f to 2f, 46f to 12f, 62f to 24f, 50f to 46f, 32f to 62f, 14f to 46f), Color(0xFF2E1065), Color(0xFFDDD6FE), 2.0f)
                poly(listOf(2f to 24f, 20f to 24f, 17f to 43f, 14f to 46f), Color(0xFF9333EA))
                poly(listOf(62f to 24f, 44f to 24f, 47f to 43f, 50f to 46f), Color(0xFF6D28D9))
                poly(listOf(32f to 2f, 46f to 12f, 32f to 24f, 18f to 12f), Color(0xFFC4B5FD))
                poly(listOf(32f to 9f, 49f to 24f, 43f to 44f, 32f to 56f, 21f to 44f, 15f to 24f), Color(0xFF4C1D95), Color(0xFFE0F2FE), 1.6f)
                poly(listOf(32f to 13f, 45f to 28f, 32f to 50f, 19f to 28f), Color(0xFFA855F7))
                poly(listOf(32f to 13f, 45f to 28f, 32f to 30f), Color(0xFFF5F3FF))
                poly(listOf(32f to 13f, 19f to 28f, 32f to 30f), Color(0xFF7DD3FC))
                poly(listOf(32f to 21f, 40f to 31f, 32f to 43f, 24f to 31f), Color(0xFFE0F2FE))
                poly(listOf(32f to 25f, 36f to 31f, 32f to 38f, 28f to 31f), Color.White)
            }
        }
    }
}

/**
 * Phòng trưng bày đĩa nhạc (Vinyl Showcase): kệ đĩa than xếp lưới 2 cột, dưới mỗi đĩa là 1 huy hiệu Rank kiểu Valorant.
 */
@Composable
fun VinylShowcaseGallery(
    entries: List<TrackShowcaseEntry>,
    activeTrackId: String?,
    bottomInset: Dp,
    onPlay: (Track, List<Track>) -> Unit,
) {
    val lang = LocalAppLanguage.current
    var selectedTierName by rememberSaveable { mutableStateOf("ALL") }
    val rankedEntries = remember(entries) { entries.filter { it.tier != null } }
    val tierCounts = remember(rankedEntries) {
        TrackMasteryTier.entries.associateWith { tier -> rankedEntries.count { it.tier == tier } }
    }
    val rankedTotal = rankedEntries.size
    val visibleEntries = remember(rankedEntries, selectedTierName) {
        if (selectedTierName == "ALL") rankedEntries
        else rankedEntries.filter { it.tier?.name == selectedTierName }
    }
    val playQueue = remember(visibleEntries) { visibleEntries.map { it.track } }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottomInset),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "showcase_head") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.EN) "Vinyl Rank Showcase" else "Phòng trưng bày đĩa nhạc",
                            color = OledColors.TextPrimary,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "10p Sắt · 30p Đồng · 1h Bạc · 5h Vàng · 10h Bạch Kim · 25h Kim Cương",
                            color = OledColors.TextSecondary,
                            fontSize = 11.sp,
                        )
                    }
                    Text(
                        text = "$rankedTotal rank",
                        color = OledColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    val allSelected = selectedTierName == "ALL"
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (allSelected) Color.White.copy(alpha = 0.14f) else OledColors.Surface)
                            .border(1.dp, if (allSelected) Color.White.copy(alpha = 0.38f) else OledColors.Divider, RoundedCornerShape(999.dp))
                            .clickable { selectedTierName = "ALL" }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = if (lang == AppLanguage.EN) "All (${entries.size})" else "Tất cả (${entries.size})",
                            color = if (allSelected) OledColors.TextPrimary else OledColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    TrackMasteryTier.entries.reversed().forEach { tier ->
                        val active = selectedTierName == tier.name
                        val accent = Color(tier.colorHex)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) accent.copy(alpha = 0.16f) else OledColors.Surface)
                                .border(1.dp, if (active) accent.copy(alpha = 0.65f) else OledColors.Divider, RoundedCornerShape(999.dp))
                                .clickable { selectedTierName = tier.name }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            ValorantRankEmblem(tier = tier, size = 15.dp)
                            Text(
                                text = "${tier.label(lang)} ${tierCounts[tier] ?: 0}",
                                color = if (active) accent else OledColors.TextSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

        if (visibleEntries.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "showcase_empty") {
                Text(
                    text = if (lang == AppLanguage.EN) "No vinyl discs at this rank yet." else "Chưa có đĩa nhạc nào đạt mốc này — nghe thêm để lấp đầy kệ đĩa nhé.",
                    color = OledColors.TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            }
        } else {
            items(visibleEntries.take(60), key = { "sc_${it.track.id}" }) { entry ->
                val accent = entry.tier?.let { Color(it.colorHex) } ?: Color.White.copy(alpha = 0.25f)
                val isPlaying = entry.track.id == activeTrackId
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.06f), Color(0xDD0B0C10)),
                            )
                        )
                        .border(
                            width = if (isPlaying) 1.4.dp else 1.dp,
                            color = if (isPlaying) accent else accent.copy(alpha = 0.30f),
                            shape = RoundedCornerShape(18.dp),
                        )
                        .clickable { onPlay(entry.track, playQueue) }
                        .padding(horizontal = 10.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Đĩa than trưng bày có rãnh bóng + ảnh bìa tròn giữa đĩa
                    Box(
                        modifier = Modifier.size(102.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.0f to Color(0xFF101015),
                                    0.36f to Color(0xFF1A1B23),
                                    0.46f to Color(0xFF0E0F14),
                                    0.62f to Color(0xFF1B1C25),
                                    0.78f to Color(0xFF0C0D12),
                                    0.95f to Color(0xFF1E202B),
                                    1.0f to Color.White.copy(alpha = 0.18f),
                                ),
                                radius = r,
                            )
                            drawCircle(Color.White.copy(alpha = 0.08f), radius = r * 0.72f, style = Stroke(1f))
                            drawCircle(Color.White.copy(alpha = 0.06f), radius = r * 0.56f, style = Stroke(1f))
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .border(1.8.dp, accent.copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            CoverArt(url = entry.track.highResThumb(200), size = 50.dp, cornerRadius = 25.dp)
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0A0A0D))
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    // Thanh kệ kính mảnh tách đĩa nhạc và bệ rank
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .height(2.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, accent.copy(alpha = 0.65f), Color.Transparent),
                                ),
                                RoundedCornerShape(999.dp),
                            ),
                    )
                    Spacer(Modifier.height(9.dp))

                    // Huy hiệu Rank kiểu Valorant nằm ngay bên dưới mỗi đĩa nhạc
                    ValorantRankEmblem(
                        tier = entry.tier,
                        size = 42.dp,
                        progressToIron = entry.listenSec.toFloat() / TrackMasteryTier.FIRST_TIER_SEC.toFloat(),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = entry.tier?.label(lang)?.uppercase() ?: if (lang == AppLanguage.EN) "UNRANKED" else "CHƯA LÊN HẠNG",
                        color = if (entry.tier != null) accent else OledColors.TextSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp,
                        maxLines = 1,
                    )
                    Text(
                        text = if (entry.listenSec > 0) TrackMasteryTier.formatListenShort(entry.listenSec, lang) else "0p / 10p",
                        color = OledColors.TextSecondary,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = entry.track.title,
                        color = OledColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = entry.track.artist,
                        color = OledColors.TextSecondary,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

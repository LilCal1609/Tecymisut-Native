package com.tecymisut.player.ui

import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.model.AppLanguage
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.CosmeticRarity
import com.tecymisut.player.model.NameEffect
import com.tecymisut.player.model.NameFont
import com.tecymisut.player.model.NameGachaBannerMode
import com.tecymisut.player.model.NameGachaOutcome
import com.tecymisut.player.model.NameGachaPullItem
import com.tecymisut.player.model.NameStyleGachaEngine
import com.tecymisut.player.model.ProfileBanner
import com.tecymisut.player.model.ProfileTitle
import com.tecymisut.player.model.XmasEventEngine
import com.tecymisut.player.model.XmasRewardKind
import com.tecymisut.player.model.XmasShopItem
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/** Biểu tượng hoa mai 5 cánh vàng kim sắc nét (dùng cho ô Sự kiện Tết Đinh Mùi 2027 ngoài Trang chủ & màn Chơi). */
@Composable
fun SnowflakeGlyphCanvas(
    size: Dp = 20.dp,
    tint: Color = Color(0xFFE5B85B),
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val r = this.size.minDimension * 0.30f
        val pr = this.size.minDimension * 0.175f
        for (i in 0 until 5) {
            val a = ((i * 72.0) - 90.0) * PI / 180.0
            val px = cx + cos(a).toFloat() * r
            val py = cy + sin(a).toFloat() * r
            drawCircle(tint, pr, Offset(px, py))
        }
        drawCircle(Color(0xFFC8281E), this.size.minDimension * 0.11f, Offset(cx, cy))
        drawCircle(Color(0xFFFDF3D7), this.size.minDimension * 0.05f, Offset(cx, cy))
    }
}

/** Thẻ vuông Sự kiện Tết 2027 (120dp × 120dp) nằm cùng hàng với Playlist Đã thích / Top 50 ngoài Trang chủ. */
@Composable
fun HomeSnowEventTile(
    snowballs: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lowSpec = LocalLowSpecMode.current
    val phase = if (!lowSpec) {
        val inf = rememberInfiniteTransition(label = "homeTetTile")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(7500, easing = LinearEasing), RepeatMode.Restart),
            label = "homeTetPhase",
        ).value
    } else 0.35f

    Column(
        modifier = modifier
            .width(120.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF2A0D11), Color(0xFF140809))))
                .border(1.dp, Color(0xFFE5B85B).copy(alpha = 0.28f), RoundedCornerShape(12.dp)),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    Brush.radialGradient(listOf(Color(0x33E5B85B), Color.Transparent), Offset(w * 0.5f, h * 0.52f), w * 0.55f),
                    w * 0.55f, Offset(w * 0.5f, h * 0.52f),
                )
                for (i in 0 until 10) {
                    val sx = ((i * 37 % 86) + 7) / 100f
                    val sp = 0.9f + (i % 3) * 0.32f
                    val py = ((phase * sp + i * 0.19f) % 1f) * (h + 12f) - 6f
                    val px = (sx * w + sin((phase * 6.283f + i).toDouble()).toFloat() * 7f + w) % w
                    val col = if (i % 3 == 0) Color(0xFFFDA4AF).copy(alpha = 0.48f) else Color(0xFFE5B85B).copy(alpha = 0.56f)
                    val pw = if (i % 3 == 0) 4.0.dp.toPx() else 3.0.dp.toPx()
                    drawOval(col, Offset(px - pw * 0.5f, py - pw * 0.3f), Size(pw, pw * 0.6f))
                }
            }
            LimitPillBadge("LIMIT", compact = true, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(46.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color(0xFFC8281E).copy(alpha = 0.28f))
                    .border(1.dp, Color(0xFFE5B85B).copy(alpha = 0.36f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                SnowflakeGlyphCanvas(size = 26.dp, tint = Color(0xFFE5B85B))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Tết 2027",
            color = OledColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "$snowballs Lì Xì",
            color = Color(0xFFE5B85B),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
fun LimitPillBadge(
    text: String = "LIMIT",
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(999.dp))
            .padding(horizontal = if (compact) 5.dp else 7.dp, vertical = if (compact) 1.dp else 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color(0xFFF4F4F5),
            fontSize = if (compact) 8.5.sp else 9.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * Nền ảnh động 60fps cho thẻ Hồ sơ Discord (Tuyết rơi, Cực quang 2026, Lò sưởi Noel, Phố Cyber, Đêm Anh Đào).
 */
@Composable
fun AnimatedProfileBannerCanvas(
    banner: ProfileBanner,
    cardTint: Color,
    modifier: Modifier = Modifier,
) {
    val lowSpec = LocalLowSpecMode.current
    val phase = if (banner.animated && !lowSpec) {
        val inf = rememberInfiniteTransition(label = "profileBanner")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
            label = "bannerPhase",
        ).value
    } else 0.15f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val t = phase * 9f
        val s = (h / 150f).coerceIn(0.65f, 1.8f)
        when (banner) {
            ProfileBanner.BANNER_TET_2027_FIREWORKS -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF12080A), Color(0xFF240D10), Color(0xFF331112))))
                val bursts = listOf(
                    Triple(w * 0.24f, h * 0.34f, Color(0xFFE5B85B)),
                    Triple(w * 0.56f, h * 0.28f, Color(0xFFC8281E)),
                    Triple(w * 0.80f, h * 0.42f, Color(0xFFFDF3D7)),
                )
                bursts.forEachIndexed { bIdx, (bx, by, bCol) ->
                    val life = ((phase * 1.45f + bIdx * 0.34f) % 1f)
                    val maxR = (28f + bIdx * 6f) * s
                    val alpha = (1f - life).coerceIn(0f, 1f)
                    drawCircle(bCol.copy(alpha = alpha * 0.22f), maxR * life * 0.7f, Offset(bx, by))
                    for (k in 0 until 12) {
                        val a = k * (PI.toFloat() * 2f / 12f)
                        val r0 = maxR * (life * 0.35f)
                        val r1 = maxR * life
                        drawLine(
                            color = bCol.copy(alpha = alpha * 0.92f),
                            start = Offset(bx + cos(a) * r0, by + sin(a) * r0),
                            end = Offset(bx + cos(a) * r1, by + sin(a) * r1),
                            strokeWidth = 1.6f * s,
                            cap = StrokeCap.Round,
                        )
                    }
                }
                for (i in 0 until 20) {
                    val life = (phase * (1.1f + (i % 3) * 0.3f) + i * 0.17f) % 1f
                    val x = ((i * 53.7f + sin(t + i) * 12f) % w + w) % w
                    drawCircle(Color(0xFFE5B85B).copy(alpha = 0.25f + (1f - life) * 0.45f), (1.1f + (i % 2)) * s, Offset(x, life * h))
                }
            }
            ProfileBanner.BANNER_TET_2027_BLOSSOM -> {
                drawRect(Brush.linearGradient(listOf(Color(0xFF1A090C), Color(0xFF3A1216), Color(0xFF281012))))
                drawCircle(
                    Brush.radialGradient(listOf(Color(0x4AE5B85B), Color(0x1EC8281E), Color.Transparent), Offset(w * 0.78f, h * 0.34f), 64f * s),
                    radius = 64f * s, center = Offset(w * 0.78f, h * 0.34f),
                )
                // Dark ink plum branch silhouette
                drawLine(Color(0xFF120608), Offset(0f, h * 0.22f), Offset(w * 0.46f, h * 0.44f), strokeWidth = 3.2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFF120608), Offset(w * 0.22f, h * 0.33f), Offset(w * 0.36f, h * 0.18f), strokeWidth = 2.0f * s, cap = StrokeCap.Round)
                for (i in 0 until 24) {
                    val life = (phase * (1.0f + (i % 3) * 0.28f) + i * 0.19f) % 1f
                    val x = w - life * (w + 26f) + sin(t + i) * 12f
                    val y = ((i * 27.3f + life * h * 0.85f) % h)
                    drawOval(
                        color = if (i % 2 == 0) Color(0xDDE5B85B) else Color(0xCCFDA4AF),
                        topLeft = Offset(x, y), size = Size(7.5f * s, 4.2f * s),
                    )
                }
            }
            ProfileBanner.BANNER_TET_2027_LANTERN -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF140709), Color(0xFF2B0E11), Color(0xFF18080A))))
                drawLine(Color(0x55E5B85B), Offset(0f, h * 0.16f), Offset(w, h * 0.16f), strokeWidth = 1.2f * s)
                for (i in 0 until 5) {
                    val lx = w * (0.14f + i * 0.18f)
                    val sway = sin(t * 1.4f + i * 1.3f) * 4.5f * s
                    val ly = h * (0.40f + (i % 2) * 0.12f)
                    drawLine(Color(0x99E5B85B), Offset(lx, h * 0.16f), Offset(lx + sway, ly - 12f * s), strokeWidth = 1.2f * s)
                    drawCircle(
                        Brush.radialGradient(listOf(Color(0x55E5B85B), Color(0x28C8281E), Color.Transparent), Offset(lx + sway, ly), 28f * s),
                        radius = 28f * s, center = Offset(lx + sway, ly),
                    )
                    drawOval(Color(0xFFC8281E), Offset(lx + sway - 9f * s, ly - 12f * s), Size(18f * s, 24f * s))
                    drawRect(Color(0xFFE5B85B), Offset(lx + sway - 5f * s, ly - 13f * s), Size(10f * s, 2.5f * s))
                    drawRect(Color(0xFFE5B85B), Offset(lx + sway - 5f * s, ly + 11f * s), Size(10f * s, 2.5f * s))
                    drawLine(Color(0xFFE5B85B), Offset(lx + sway, ly + 13.5f * s), Offset(lx + sway * 1.2f, ly + 23f * s), strokeWidth = 1.5f * s)
                }
            }
            ProfileBanner.BANNER_XMAS_2026_AURORA -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF040B1A), Color(0xFF09223B), Color(0xFF0F1B33))))
                val ribbonCols = listOf(Color(0x552EE6A6), Color(0x4738F9FF), Color(0x44C084FC))
                ribbonCols.forEachIndexed { r, col ->
                    val baseY = h * (0.28f + r * 0.14f)
                    val path = Path().apply {
                        moveTo(0f, h)
                        val steps = 20
                        for (i in 0..steps) {
                            val x = w * (i / steps.toFloat())
                            val wave = sin(x * 0.012f + t * (0.9f + r * 0.35f) + r * 2.1f) * 18f * s
                            lineTo(x, baseY + wave)
                        }
                        lineTo(w, h)
                        close()
                    }
                    drawPath(path, Brush.verticalGradient(listOf(col, Color.Transparent), startY = baseY - 20f * s, endY = h))
                }
                val peaks = Path().apply {
                    moveTo(0f, h); lineTo(w * 0.18f, h * 0.62f); lineTo(w * 0.36f, h * 0.84f)
                    lineTo(w * 0.58f, h * 0.54f); lineTo(w * 0.80f, h * 0.82f); lineTo(w, h * 0.64f)
                    lineTo(w, h); close()
                }
                drawPath(peaks, Color(0xFF071326))
                for (i in 0 until 28) {
                    val life = (phase * (1.2f + (i % 3) * 0.4f) + i * 0.19f) % 1f
                    val x = ((i * 73.1f + sin(t + i) * 16f) % w + w) % w
                    val y = life * h
                    drawCircle(Color(0xFFE0F2FE).copy(alpha = 0.35f + (i % 3) * 0.2f), (1.3f + (i % 3)) * s, Offset(x, y))
                }
            }
            ProfileBanner.BANNER_XMAS_2026_SNOWFALL -> {
                drawRect(Brush.linearGradient(listOf(Color(0xFF091930), Color(0xFF123154), Color(0xFF1B2848))))
                for (i in 0 until 7) {
                    val bx = (i * 0.15f + 0.08f) * w + sin(t + i) * 10f * s
                    val by = h * (0.28f + (i % 3) * 0.22f)
                    val r = (16f + (i % 3) * 8f) * s
                    val col = if (i % 2 == 0) Color(0x38FEF08A) else Color(0x30F87171)
                    drawCircle(Brush.radialGradient(listOf(col, Color.Transparent), Offset(bx, by), r), r, Offset(bx, by))
                }
                for (i in 0 until 9) {
                    val tx = (i / 8f) * w
                    val th = (28f + (i % 3) * 14f) * s
                    val tree = Path().apply {
                        moveTo(tx, h - th); lineTo(tx - th * 0.45f, h); lineTo(tx + th * 0.45f, h); close()
                    }
                    drawPath(tree, Color(0xD0051020))
                }
                for (i in 0 until 32) {
                    val life = (phase * (1.1f + (i % 4) * 0.35f) + i * 0.23f) % 1f
                    val x = ((i * 47.7f + sin(t + i) * 14f * s) % w + w) % w
                    drawCircle(Color.White.copy(alpha = 0.35f + (i % 3) * 0.18f), (1.2f + (i % 3) * 0.8f) * s, Offset(x, life * h))
                }
            }
            ProfileBanner.BANNER_XMAS_2026_FIREPLACE -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF1B090B), Color(0xFF3F140E), Color(0xFF6C220F))))
                val pulse = 0.5f + 0.5f * sin(t * 2.5f)
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0xFFFDE047).copy(alpha = 0.40f + pulse * 0.14f), Color(0xFFF97316).copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 1.02f), radius = w * 0.65f,
                    )
                )
                for (i in 0 until 26) {
                    val life = (phase * (1.6f + (i % 3) * 0.5f) + i * 0.17f) % 1f
                    val x = ((i * 59.3f + sin(t * 1.6f + i) * 16f * s) % w + w) % w
                    val y = h - life * h * 1.05f
                    val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                    val col = if (i % 2 == 0) Color(0xFFFEF08A) else Color(0xFFFB923C)
                    drawCircle(col.copy(alpha = a * 0.9f), (1.4f + (i % 3) * 0.8f) * s, Offset(x, y))
                }
            }
            ProfileBanner.BANNER_CYBER_CITY -> {
                drawRect(Brush.linearGradient(listOf(Color(0xFF070B19), Color(0xFF131636), Color(0xFF26103B))))
                val horizon = h * 0.62f
                for (i in 0 until 5) {
                    val y = horizon + ((i / 5f + (phase * 2f) % 0.2f) * (h - horizon))
                    drawLine(Color(0x3838F9FF), Offset(0f, y), Offset(w, y), strokeWidth = 1.2f)
                }
                for (i in -4..4) {
                    drawLine(Color(0x3338F9FF), Offset(w * 0.5f + i * 24f * s, horizon), Offset(w * 0.5f + i * 115f * s, h), strokeWidth = 1.2f)
                }
                val scanX = phase * w
                drawRect(
                    Brush.horizontalGradient(listOf(Color.Transparent, Color(0x44FF2E93), Color.Transparent), startX = scanX - 60f, endX = scanX + 60f)
                )
            }
            ProfileBanner.BANNER_SAKURA_NIGHT -> {
                drawRect(Brush.linearGradient(listOf(Color(0xFF160B24), Color(0xFF2E1438), Color(0xFF3D1935))))
                val mx = w * 0.80f; val my = h * 0.36f
                drawCircle(
                    Brush.radialGradient(listOf(Color(0xEEFEF3C7), Color(0x55FFB6D5), Color.Transparent), Offset(mx, my), 58f * s),
                    radius = 58f * s, center = Offset(mx, my),
                )
                for (i in 0 until 20) {
                    val life = (phase * (1.2f + (i % 3) * 0.3f) + i * 0.21f) % 1f
                    val x = w - life * (w + 30f) + sin(t + i) * 14f
                    val y = ((i * 29.3f + life * h * 0.85f) % h)
                    drawOval(
                        color = if (i % 2 == 0) Color(0xDDFFB6D5) else Color(0xCCFF85B3),
                        topLeft = Offset(x, y), size = Size(8f * s, 4.5f * s),
                    )
                }
            }
            ProfileBanner.BANNER_DEFAULT -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF1D1E23), Color(0xFF111214))))
            }
        }
    }
}

private enum class TetBloomKind { NORMAL, LANTERN_GOLD, FIREWORK_FEVER, DUD }

private class TetBloomTarget(
    val kind: TetBloomKind,
    val xFrac: Float,
    val yFrac: Float,
    var age: Float = 0f,
    val duration: Float = 1.45f,
    var pulsePhase: Float = 0f,
)

private class HitRippleBurst(
    val xFrac: Float,
    val yFrac: Float,
    val color: Color,
    var life: Float = 0f,
    val isPerfect: Boolean = false,
)

private class ShatterShard(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val r: Float,
    val color: Color,
    var life: Float = 0f,
)

/**
 * Màn Sự kiện Tết Đinh Mùi 2027: Kích Pháo Hoa Canh Nhịp · Máy Quay Tết · Nhiệm vụ nhận Vé · Đổi đồ LIMIT Xuân 2027.
 */
@Composable
fun ChristmasEventDialog(
    library: LibrarySnapshot,
    initialTab: Int = 0,
    onDismiss: () -> Unit,
    onClaimQuest: (String, Int) -> Unit,
    onSpendTicket: () -> Boolean,
    onFinishGame: (earned: Int, score: Int) -> Unit,
    onRedeemItem: (XmasShopItem) -> Result<String>,
    onEquipReward: (XmasRewardKind, String) -> Unit,
    onPullGacha: (count: Int, mode: NameGachaBannerMode, useTicket: Boolean) -> NameGachaOutcome = { _, _, _ -> NameGachaOutcome(false, library.profile.economy) },
    onEquipFx: (NameEffect) -> Unit = {},
    onEquipFont: (NameFont) -> Unit = {},
) {
    val ctx = LocalContext.current
    val lang = LocalAppLanguage.current
    val eco = library.profile.economy
    val quests = remember(library.listenEvents.size, eco) {
        XmasEventEngine.evaluateQuests(library.listenEvents, eco, lang)
    }
    val claimableCount = quests.count { it.canClaim }
    var activeTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }

    // Brand-new 60-120fps Spatial Timing-Ring Firework Bloom mini-game (zero falling sprites!)
    var gameRunning by remember { mutableStateOf(false) }
    var timeLeftSec by remember { mutableIntStateOf(25) }
    var score by remember { mutableIntStateOf(0) }
    var comboCount by remember { mutableIntStateOf(0) }
    var feverActive by remember { mutableStateOf(false) }
    var judgeText by remember { mutableStateOf("") }
    var judgeColor by remember { mutableStateOf(Color(0xFFE5B85B)) }
    var lastEarned by remember { mutableIntStateOf(-1) }
    var canvasPx by remember { mutableStateOf(IntSize(1, 1)) }
    val targets = remember { ArrayList<TetBloomTarget>(18) }
    val bursts = remember { ArrayList<HitRippleBurst>(24) }
    val shards = remember { ArrayList<ShatterShard>(140) }
    val roofPath = remember { Path() }
    val gameRuntime = remember { FloatArray(4) } // [0]=elapsed, [1]=duration, [2]=feverLeft, [3]=shakeAmp
    var frameTick by remember { mutableLongStateOf(0L) }

    fun spawnFireworkBloom(cx: Float, cy: Float, palette: List<Color>, count: Int, speedBoost: Float = 1f) {
        for (i in 0 until count) {
            val a = (i.toFloat() / count) * (PI.toFloat() * 2f) + Random.nextFloat() * 0.25f
            val spd = (140f + Random.nextFloat() * 240f) * speedBoost
            shards.add(
                ShatterShard(
                    x = cx, y = cy,
                    vx = cos(a) * spd, vy = sin(a) * spd - 45f,
                    r = 3.5f + Random.nextFloat() * 4.5f,
                    color = palette[i % palette.size],
                )
            )
        }
        while (shards.size > 160) shards.removeAt(0)
    }

    fun tapFirework(px: Float, py: Float) {
        val w = canvasPx.width.coerceAtLeast(1).toFloat()
        val h = canvasPx.height.coerceAtLeast(1).toFloat()
        var bestIdx = -1
        var bestDist = 112f
        for (i in targets.lastIndex downTo 0) {
            val it = targets[i]
            val d = hypot(px - it.xFrac * w, py - it.yFrac * h)
            if (d <= bestDist) { bestDist = d; bestIdx = i }
        }
        if (bestIdx < 0) return
        val it = targets.removeAt(bestIdx)
        val tx = it.xFrac * w
        val ty = it.yFrac * h
        val progress = (it.age / it.duration).coerceIn(0f, 1.2f)
        when (it.kind) {
            TetBloomKind.DUD -> {
                score = (score - 4).coerceAtLeast(0)
                comboCount = 0
                gameRuntime[3] = 16f
                judgeText = "PHÁO XỊT · -4"
                judgeColor = Color(0xFFF87171)
                bursts.add(HitRippleBurst(it.xFrac, it.yFrac, Color(0xFFEF4444)))
                spawnFireworkBloom(tx, ty, listOf(Color(0xFFEF4444), Color(0xFF475569), Color(0xFFF97316)), 10, 0.85f)
            }
            TetBloomKind.FIREWORK_FEVER -> {
                gameRuntime[2] = 4.6f
                gameRuntime[1] += 3f
                feverActive = true
                comboCount += 2
                score += 10
                gameRuntime[3] = 10f
                judgeText = "MÚA LÂN FEVER ×2 · +3s!"
                judgeColor = Color(0xFFFDF3D7)
                bursts.add(HitRippleBurst(it.xFrac, it.yFrac, Color(0xFFE5B85B), isPerfect = true))
                spawnFireworkBloom(tx, ty, listOf(Color(0xFFFDF3D7), Color(0xFFE5B85B), Color(0xFFC8281E), Color(0xFFF59E0B)), 22, 1.25f)
            }
            else -> {
                val isPerfect = progress in 0.70f..0.98f
                val isGood = progress in 0.45f..1.05f
                val basePts = when {
                    it.kind == TetBloomKind.LANTERN_GOLD && isPerfect -> 10
                    it.kind == TetBloomKind.LANTERN_GOLD && isGood -> 5
                    isPerfect -> 6
                    isGood -> 3
                    else -> 1
                }
                val mult = if (gameRuntime[2] > 0f || comboCount >= 6) 2 else 1
                val gained = basePts * mult
                score += gained
                if (isGood) comboCount += 1 else comboCount = 0
                judgeText = when {
                    isPerfect -> "HOÀN HẢO! +$gained"
                    isGood -> "CHUẨN! +$gained"
                    else -> "HƠI SỚM +$gained"
                }
                judgeColor = when {
                    isPerfect -> Color(0xFFFDF3D7)
                    isGood -> Color(0xFFE5B85B)
                    else -> Color(0xFFD6C7B2)
                }
                val pal = if (it.kind == TetBloomKind.LANTERN_GOLD) {
                    listOf(Color(0xFFFDF3D7), Color(0xFFE5B85B), Color(0xFFF59E0B))
                } else {
                    listOf(Color(0xFFC8281E), Color(0xFFE5B85B), Color(0xFFFDA4AF), Color(0xFFFDF3D7))
                }
                bursts.add(HitRippleBurst(it.xFrac, it.yFrac, pal.first(), isPerfect = isPerfect))
                spawnFireworkBloom(tx, ty, pal, if (isPerfect) 18 else 10, if (isPerfect) 1.15f else 0.85f)
            }
        }
    }

    LaunchedEffect(gameRunning) {
        if (!gameRunning) return@LaunchedEffect
        targets.clear()
        bursts.clear()
        shards.clear()
        score = 0
        comboCount = 0
        feverActive = false
        judgeText = ""
        timeLeftSec = 25
        gameRuntime[0] = 0f
        gameRuntime[1] = 25f
        gameRuntime[2] = 0f
        gameRuntime[3] = 0f
        var spawnAcc = 0.65f
        var prevNanos = 0L
        while (gameRunning && gameRuntime[0] < gameRuntime[1]) {
            withFrameNanos { nowNanos ->
                val dt = if (prevNanos == 0L) 0.016f else ((nowNanos - prevNanos) / 1_000_000_000f).coerceIn(0.001f, 0.033f)
                prevNanos = nowNanos
                gameRuntime[0] += dt
                if (gameRuntime[2] > 0f) {
                    gameRuntime[2] = (gameRuntime[2] - dt).coerceAtLeast(0f)
                    if (gameRuntime[2] <= 0f && feverActive) feverActive = false
                }
                if (gameRuntime[3] > 0f) gameRuntime[3] = (gameRuntime[3] - dt * 52f).coerceAtLeast(0f)
                val remFloat = (gameRuntime[1] - gameRuntime[0]).coerceAtLeast(0f)
                val remSec = remFloat.toInt()
                if (remSec != timeLeftSec) timeLeftSec = remSec
                val interval = when {
                    gameRuntime[2] > 0f -> 0.44f
                    remFloat <= 6f -> 0.50f
                    else -> 0.66f
                }
                spawnAcc += dt
                if (spawnAcc >= interval && targets.size < 6) {
                    spawnAcc = 0f
                    val r = Random.nextFloat()
                    val isFever = gameRuntime[2] > 0f
                    val kind = when {
                        r < 0.11f && !isFever -> TetBloomKind.FIREWORK_FEVER
                        r < 0.34f -> TetBloomKind.LANTERN_GOLD
                        r < 0.52f && !isFever -> TetBloomKind.DUD
                        else -> TetBloomKind.NORMAL
                    }
                    var nx = 0.16f + Random.nextFloat() * 0.68f
                    var ny = 0.20f + Random.nextFloat() * 0.56f
                    for (attempt in 0 until 6) {
                        val cx = 0.16f + Random.nextFloat() * 0.68f
                        val cy = 0.20f + Random.nextFloat() * 0.56f
                        if (targets.none { hypot(it.xFrac - cx, it.yFrac - cy) < 0.21f }) {
                            nx = cx; ny = cy; break
                        }
                    }
                    targets.add(
                        TetBloomTarget(
                            kind = kind,
                            xFrac = nx,
                            yFrac = ny,
                            duration = when (kind) {
                                TetBloomKind.LANTERN_GOLD -> 1.28f
                                TetBloomKind.FIREWORK_FEVER -> 1.35f
                                TetBloomKind.DUD -> 1.55f
                                TetBloomKind.NORMAL -> 1.48f
                            },
                        )
                    )
                }
                for (i in targets.lastIndex downTo 0) {
                    val it = targets[i]
                    it.age += dt
                    it.pulsePhase += dt * 4f
                    if (it.age >= it.duration * 1.08f) {
                        if (it.kind != TetBloomKind.DUD) comboCount = 0
                        targets.removeAt(i)
                    }
                }
                for (i in bursts.lastIndex downTo 0) {
                    val b = bursts[i]
                    b.life += dt * 2.1f
                    if (b.life >= 1f) bursts.removeAt(i)
                }
                for (i in shards.lastIndex downTo 0) {
                    val sh = shards[i]
                    sh.life += dt * 1.85f
                    sh.x += sh.vx * dt
                    sh.y += sh.vy * dt
                    sh.vy += 260f * dt
                    if (sh.life >= 1f) shards.removeAt(i)
                }
                frameTick = nowNanos
            }
        }
        if (gameRunning) {
            gameRunning = false
            feverActive = false
            val earned = score.coerceAtLeast(4)
            lastEarned = earned
            onFinishGame(earned, earned)
            Toast.makeText(ctx, "Hoàn thành! Nhận +$earned Bao Lì Xì Tết", Toast.LENGTH_SHORT).show()
        }
    }

    Dialog(onDismissRequest = { gameRunning = false; onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF12080A))
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = { gameRunning = false; onDismiss() }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color(0xFFF4ECE0))
                    }
                    Text(
                        text = if (lang == AppLanguage.EN) "Tet 2027" else "Tết Đinh Mùi 2027",
                        color = Color(0xFFF4ECE0),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    LimitPillBadge("LIMIT", compact = true)
                }
                Row(
                    modifier = Modifier.padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("${eco.snowballs} Lì Xì", color = Color(0xFFE5B85B), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("·", color = Color(0xFFD6C7B2), fontSize = 13.sp)
                    Text("Vé ${eco.eventTickets}", color = Color(0xFFD6C7B2), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // 4 Tab gạch chân sạch (Hứng Lì Xì · Máy Quay Tết · Nhiệm vụ · Đổi quà)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                listOf(
                    0 to (if (lang == AppLanguage.EN) "Firework Rhythm" else "Kích Pháo Hoa"),
                    1 to (if (lang == AppLanguage.EN) "Lucky Gacha" else "Máy Quay Tết"),
                    2 to (if (lang == AppLanguage.EN) "Quests" else "Nhiệm vụ") + if (claimableCount > 0) " ($claimableCount)" else "",
                    3 to (if (lang == AppLanguage.EN) "Rewards" else "Đổi quà"),
                ).forEach { (idx, label) ->
                    val sel = activeTab == idx
                    Column(
                        modifier = Modifier
                            .clickable { gameRunning = false; activeTab = idx }
                            .padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = label,
                            color = if (sel) Color(0xFFE5B85B) else Color(0xFFD6C7B2).copy(alpha = 0.72f),
                            fontSize = 13.5.sp,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(7.dp))
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(2.dp)
                                .background(if (sel) Color(0xFFE5B85B) else Color.Transparent, RoundedCornerShape(99.dp)),
                        )
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(Color(0xFFE5B85B).copy(alpha = 0.14f)))

            when (activeTab) {
                0 -> {
                    val mult = if (feverActive || comboCount >= 6) 2 else 1
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF140709))
                            .border(1.dp, if (feverActive) Color(0xFFE5B85B) else Color(0xFFE5B85B).copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                            .onSizeChanged { canvasPx = it }
                            .pointerInput(gameRunning) {
                                detectTapGestures { offset ->
                                    if (!gameRunning) return@detectTapGestures
                                    tapFirework(offset.x, offset.y)
                                }
                            },
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val tickRead = frameTick
                            if (tickRead < 0L) return@Canvas
                            val w = size.width
                            val h = size.height
                            val isFever = gameRuntime[2] > 0f
                            val shake = gameRuntime[3]
                            val ox = if (shake > 0.3f) (Random.nextFloat() - 0.5f) * shake else 0f
                            val oy = if (shake > 0.3f) (Random.nextFloat() - 0.5f) * shake else 0f

                            withTransform({ translate(ox, oy) }) {
                                drawRect(
                                    Brush.verticalGradient(
                                        if (isFever) listOf(Color(0xFF280B0D), Color(0xFF471612), Color(0xFF3E2610))
                                        else listOf(Color(0xFF100608), Color(0xFF1E0B0E), Color(0xFF2A1012))
                                    )
                                )
                                drawCircle(
                                    Brush.radialGradient(listOf(Color(0x2AE5B85B), Color.Transparent), Offset(w * 0.5f, h * 0.88f), w * 0.65f),
                                    w * 0.65f, Offset(w * 0.5f, h * 0.88f),
                                )
                                roofPath.reset()
                                roofPath.moveTo(0f, h)
                                roofPath.lineTo(0f, h - 22.dp.toPx())
                                roofPath.lineTo(w * 0.22f, h - 36.dp.toPx())
                                roofPath.lineTo(w * 0.42f, h - 20.dp.toPx())
                                roofPath.lineTo(w * 0.66f, h - 42.dp.toPx())
                                roofPath.lineTo(w * 0.86f, h - 22.dp.toPx())
                                roofPath.lineTo(w, h - 28.dp.toPx())
                                roofPath.lineTo(w, h)
                                roofPath.close()
                                drawPath(roofPath, Color(0xDD0B0405))

                                val coreR = 23.dp.toPx()
                                for (i in 0 until targets.size) {
                                    val it = targets[i]
                                    val cx = it.xFrac * w
                                    val cy = it.yFrac * h
                                    val p = (it.age / it.duration).coerceIn(0f, 1.08f)
                                    val ringR = coreR * (2.65f - 1.65f * p.coerceAtMost(1f))
                                    val inSweetSpot = p in 0.70f..0.98f
                                    when (it.kind) {
                                        TetBloomKind.NORMAL -> {
                                            val ringCol = if (inSweetSpot) Color(0xFFFDF3D7) else Color(0xFFE5B85B).copy(alpha = 0.75f)
                                            drawCircle(ringCol, ringR, Offset(cx, cy), style = Stroke(if (inSweetSpot) 3.4.dp.toPx() else 2.2.dp.toPx()))
                                            drawCircle(Color(0x30C8281E), coreR + 6.dp.toPx(), Offset(cx, cy))
                                            drawCircle(Color(0xFFC8281E), coreR, Offset(cx, cy))
                                            drawCircle(Color(0xFFE5B85B), coreR, Offset(cx, cy), style = Stroke(2.dp.toPx()))
                                            drawCircle(Color(0xFFFDF3D7), 4.5.dp.toPx(), Offset(cx, cy))
                                        }
                                        TetBloomKind.LANTERN_GOLD -> {
                                            val ringCol = if (inSweetSpot) Color.White else Color(0xFFFACC15).copy(alpha = 0.85f)
                                            drawCircle(ringCol, ringR, Offset(cx, cy), style = Stroke(if (inSweetSpot) 3.8.dp.toPx() else 2.4.dp.toPx()))
                                            drawCircle(Color(0x3AE5B85B), coreR + 8.dp.toPx(), Offset(cx, cy))
                                            drawCircle(Brush.radialGradient(listOf(Color(0xFFFDF3D7), Color(0xFFE5B85B), Color(0xFFB45309)), Offset(cx, cy), coreR), coreR, Offset(cx, cy))
                                            drawCircle(Color(0xFFC8281E), 6.dp.toPx(), Offset(cx, cy))
                                        }
                                        TetBloomKind.FIREWORK_FEVER -> {
                                            drawCircle(Color(0xFFFDF3D7), ringR, Offset(cx, cy), style = Stroke(3.6.dp.toPx()))
                                            drawCircle(Color(0x48E5B85B), coreR + 10.dp.toPx(), Offset(cx, cy))
                                            rotate(degrees = it.pulsePhase * 45f, pivot = Offset(cx, cy)) {
                                                for (k in 0 until 8) {
                                                    val a = k * (PI.toFloat() / 4f)
                                                    drawLine(Color(0xFFE5B85B), Offset(cx, cy), Offset(cx + cos(a) * coreR, cy + sin(a) * coreR), 2.8.dp.toPx(), StrokeCap.Round)
                                                }
                                            }
                                            drawCircle(Color(0xFFC8281E), coreR * 0.45f, Offset(cx, cy))
                                        }
                                        TetBloomKind.DUD -> {
                                            drawCircle(Color(0xAAEF4444), ringR, Offset(cx, cy), style = Stroke(2.dp.toPx()))
                                            drawCircle(Color(0xFF1F242D), coreR, Offset(cx, cy))
                                            drawCircle(Color(0xFFEF4444), coreR, Offset(cx, cy), style = Stroke(2.2.dp.toPx()))
                                            val xOff = 8.dp.toPx()
                                            drawLine(Color(0xFFEF4444), Offset(cx - xOff, cy - xOff), Offset(cx + xOff, cy + xOff), 2.6.dp.toPx(), StrokeCap.Round)
                                            drawLine(Color(0xFFEF4444), Offset(cx + xOff, cy - xOff), Offset(cx - xOff, cy + xOff), 2.6.dp.toPx(), StrokeCap.Round)
                                        }
                                    }
                                }

                                for (i in 0 until shards.size) {
                                    val sh = shards[i]
                                    val a = (1f - sh.life).coerceIn(0f, 1f)
                                    drawCircle(sh.color.copy(alpha = a), sh.r * (1f - sh.life * 0.4f), Offset(sh.x, sh.y))
                                }
                                for (i in 0 until bursts.size) {
                                    val b = bursts[i]
                                    val a = (1f - b.life).coerceIn(0f, 1f)
                                    val maxR = if (b.isPerfect) 56.dp.toPx() else 36.dp.toPx()
                                    val r = 14.dp.toPx() + b.life * maxR
                                    drawCircle(b.color.copy(alpha = a * 0.85f), r, Offset(b.xFrac * w, b.yFrac * h), style = Stroke(if (b.isPerfect) 3.dp.toPx() else 2.dp.toPx()))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .background(Brush.verticalGradient(listOf(Color(0xC8140709), Color.Transparent)))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${timeLeftSec}s", color = Color(0xFFF4ECE0), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("$score Lì Xì", color = Color(0xFFE5B85B), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        if (feverActive) "FEVER ×2" else "×$mult",
                                        color = if (feverActive) Color(0xFFFDF3D7) else Color(0xFFD6C7B2),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                if (gameRunning && judgeText.isNotBlank()) {
                                    Text(judgeText, color = judgeColor, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text("Kỷ lục ${eco.eventBestScore}", color = Color(0xFFF4ECE0).copy(alpha = 0.72f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }

                        if (!gameRunning) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color(0xB8140709)).padding(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    SnowflakeGlyphCanvas(size = 32.dp, tint = Color(0xFFE5B85B))
                                    Text("Đêm Giao Thừa · Kích Pháo Hoa", color = Color(0xFFF4ECE0), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Canh vòng vàng thu sát lõi rồi chạm đúng nhịp để nổ pháo hoa HOÀN HẢO!",
                                        color = Color(0xFFD6C7B2),
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        "Pháo Đỏ +6 · Lồng Đèn Vàng +10 · Pháo Fever ×2 (+3s) · Tránh dấu × (-4)",
                                        color = Color(0xFFE5B85B),
                                        fontSize = 11.5.sp,
                                        textAlign = TextAlign.Center,
                                    )
                                    if (lastEarned >= 0) {
                                        Text("Ván trước: +$lastEarned Bao Lì Xì", color = Color(0xFFE5B85B), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            if (onSpendTicket()) {
                                                gameRunning = true
                                            } else {
                                                Toast.makeText(ctx, "Hết Vé Tết — vào Nhiệm vụ nhận thêm!", Toast.LENGTH_SHORT).show()
                                                activeTab = 2
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5B85B), contentColor = Color(0xFF1A090B)),
                                    ) {
                                        Text(if (eco.eventTickets >= 1) "Bắt đầu · -1 Vé" else "Nhận Vé ở Nhiệm vụ", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    // Tab 1: Máy Gacha Kẹo Bi (Gumball Capsule Machine) nằm ngay trong Sự kiện Giáng Sinh
                    ChristmasGumballGachaTab(
                        library = library,
                        onPull = onPullGacha,
                        onEquipFx = onEquipFx,
                        onEquipFont = onEquipFont,
                    )
                }
                2 -> {
                    // Lưới 2 cột từng ô nhiệm vụ gọn đều
                    val questPairs = remember(quests) { quests.chunked(2) }
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(questPairs, key = { pair -> pair.joinToString("_") { it.claimKey } }) { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { q ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFF111214))
                                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                            Text(q.title, color = Color(0xFFFAFAFA), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                            Spacer(Modifier.width(4.dp))
                                            Text("+${q.ticketReward} Vé", color = Color(0xFFE4E4E7), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                        Text(q.subtitle, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        LinearProgressIndicator(
                                            progress = { (q.current.toFloat() / q.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(99.dp)),
                                            color = Color(0xFFE4E4E7),
                                            trackColor = Color.White.copy(alpha = 0.09f),
                                        )
                                        when {
                                            q.canClaim -> Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(Color(0xFFFAFAFA))
                                                    .clickable { onClaimQuest(q.claimKey, q.ticketReward) }
                                                    .padding(vertical = 7.dp),
                                                contentAlignment = Alignment.Center,
                                            ) { Text("Nhận +${q.ticketReward} Vé", color = Color(0xFF09090B), fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                                            q.claimed -> Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(Color.White.copy(alpha = 0.05f))
                                                    .padding(vertical = 7.dp),
                                                contentAlignment = Alignment.Center,
                                            ) { Text("Đã nhận", color = OledColors.TextSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.Medium) }
                                            else -> Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(Color.White.copy(alpha = 0.05f))
                                                    .padding(vertical = 7.dp),
                                                contentAlignment = Alignment.Center,
                                            ) { Text("${q.current}/${q.target}", color = OledColors.TextSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.Medium) }
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
                else -> {
                    val allPairs = remember { XmasEventEngine.SHOP_ITEMS.chunked(2) }
                    fun resolveItemMeta(item: XmasShopItem): Triple<String, String, CosmeticRarity> = when (item.kind) {
                        XmasRewardKind.FRAME -> {
                            val f = runCatching { AvatarFrame.valueOf(item.targetId) }.getOrNull()
                            Triple(f?.label(lang) ?: item.targetId, "Khung AVT", f?.rarity ?: CosmeticRarity.EPIC)
                        }
                        XmasRewardKind.BANNER -> {
                            val b = ProfileBanner.byId(item.targetId)
                            Triple(b.label(lang), "Nền động", b.rarity)
                        }
                        XmasRewardKind.NAME_EFFECT -> {
                            val n = runCatching { NameEffect.valueOf(item.targetId) }.getOrNull()
                            Triple(n?.label(lang) ?: item.targetId, "Hiệu ứng Tên", n?.rarity ?: CosmeticRarity.MYTHIC)
                        }
                        XmasRewardKind.NAME_FONT -> {
                            val fn = runCatching { NameFont.valueOf(item.targetId) }.getOrNull()
                            Triple(fn?.label(lang) ?: item.targetId, "Font Tên", fn?.rarity ?: CosmeticRarity.LEGENDARY)
                        }
                        XmasRewardKind.TITLE -> {
                            val tl = ProfileTitle.byId(item.targetId)
                            Triple(tl?.badge(lang) ?: item.targetId, "Danh hiệu", CosmeticRarity.MYTHIC)
                        }
                        XmasRewardKind.GACHA_TICKET -> Triple("Vé Gacha Tên ×1", "Vé Gacha", CosmeticRarity.RARE)
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Toàn bộ vật phẩm xếp lưới 2 cột đều nhau dạng từng ô
                        items(allPairs, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { item ->
                                    val (label, kindTxt, rarity) = resolveItemMeta(item)
                                    val owned = XmasEventEngine.isOwned(item, eco)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFF111214))
                                            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(14.dp))
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Box(modifier = Modifier.height(62.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            when (item.kind) {
                                                XmasRewardKind.FRAME -> {
                                                    val f = runCatching { AvatarFrame.valueOf(item.targetId) }.getOrDefault(AvatarFrame.NONE)
                                                    AvatarCircle(library.profile.avatarPath, library.profile.name, 56.dp, frame = f)
                                                }
                                                XmasRewardKind.BANNER -> {
                                                    Box(modifier = Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(10.dp))) {
                                                        AnimatedProfileBannerCanvas(ProfileBanner.byId(item.targetId), Color(0xFF0A192F), Modifier.fillMaxSize())
                                                    }
                                                }
                                                else -> Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFE4E4E7), modifier = Modifier.size(26.dp))
                                            }
                                        }
                                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(label, color = Color(0xFFFAFAFA), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text("$kindTxt · ${rarity.label(lang)}", color = OledColors.TextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                LimitPillBadge("LIMIT", compact = true)
                                            }
                                        }
                                        if (owned) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(Color(0xFF202127))
                                                    .clickable { onEquipReward(item.kind, item.targetId); Toast.makeText(ctx, "Đã trang bị!", Toast.LENGTH_SHORT).show() }
                                                    .padding(vertical = 7.dp),
                                                contentAlignment = Alignment.Center,
                                            ) { Text("Trang bị", color = Color(0xFFFAFAFA), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold) }
                                        } else {
                                            val canBuy = eco.snowballs >= item.snowballCost
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(if (canBuy) Color(0xFFE5B85B) else Color(0xFF241618))
                                                    .clickable {
                                                        val res = onRedeemItem(item)
                                                        Toast.makeText(ctx, res.getOrElse { it.message ?: "Chưa đủ Bao Lì Xì" }, Toast.LENGTH_SHORT).show()
                                                    }
                                                    .padding(vertical = 7.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text("${item.snowballCost} Lì Xì", color = if (canBuy) Color(0xFF1A090B) else Color(0xFFD6C7B2).copy(alpha = 0.6f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Máy Gacha Kẹo Bi (Vintage Gumball Capsule Machine) đặt trực tiếp trong Sự kiện Giáng Sinh 2026.
 * Bấm xoay núm vặn kim loại 360° hoặc chọn nút quay -> bóng rớt ra & bung mở hiệu ứng tuyết rơi / font Giáng Sinh!
 */
@Composable
fun ChristmasGumballGachaTab(
    library: LibrarySnapshot,
    onPull: (count: Int, mode: NameGachaBannerMode, useTicket: Boolean) -> NameGachaOutcome,
    onEquipFx: (NameEffect) -> Unit,
    onEquipFont: (NameFont) -> Unit,
) {
    val ctx = LocalContext.current
    val lang = LocalAppLanguage.current
    val eco = library.profile.economy
    var mode by rememberSaveable { mutableStateOf(NameGachaBannerMode.XMAS) }
    var lastResults by remember { mutableStateOf<List<NameGachaPullItem>>(emptyList()) }
    var spinNonce by remember { mutableIntStateOf(0) }
    var spinProgress by remember { mutableStateOf(0f) }
    var winningColor by remember { mutableStateOf(Color(0xFFFACC15)) }
    val pool = remember(mode) { NameStyleGachaEngine.pool(mode) }
    val xmasCount = remember { NameStyleGachaEngine.pool(NameGachaBannerMode.XMAS).size }
    val fxCount = remember { NameStyleGachaEngine.pool(NameGachaBannerMode.FX).size }
    val fontCount = remember { NameStyleGachaEngine.pool(NameGachaBannerMode.FONT).size }
    val allCount = remember { NameStyleGachaEngine.pool(NameGachaBannerMode.ALL).size }

    LaunchedEffect(spinNonce) {
        if (spinNonce <= 0) return@LaunchedEffect
        val startMs = System.currentTimeMillis()
        val dur = 1050L
        while (true) {
            val p = ((System.currentTimeMillis() - startMs).toFloat() / dur).coerceIn(0f, 1f)
            spinProgress = p
            if (p >= 1f) break
            delay(16L)
        }
        delay(220L)
        spinProgress = 0f
    }

    fun triggerPull(count: Int, useTicket: Boolean) {
        val out = onPull(count, mode, useTicket)
        if (!out.success) {
            Toast.makeText(ctx, out.error ?: "Chưa đủ Gem / Vé Gacha", Toast.LENGTH_SHORT).show()
            return
        }
        val best = out.results.firstOrNull { it.entry.rarity == CosmeticRarity.MYTHIC }
            ?: out.results.firstOrNull { it.entry.rarity == CosmeticRarity.LEGENDARY }
            ?: out.results.first()
        winningColor = Color(best.entry.rarity.colorHex)
        spinNonce += 1
        lastResults = out.results
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "gumball_top") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF111214))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CurrencyBadgePill("${eco.gachaTickets} Vé Quay", Color(0xFFE5B85B))
                        CurrencyBadgePill("${eco.gems} Gem", Color(0xFFC8281E))
                    }
                    Text("Mythic ${eco.gachaNamePityMythic}/${NameStyleGachaEngine.PITY_MYTHIC_MAX}", color = Color(0xFFE5B85B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        NameGachaBannerMode.XMAS to "Tết 2027 ($xmasCount)",
                        NameGachaBannerMode.FX to "Hiệu ứng Tết ($fxCount)",
                        NameGachaBannerMode.FONT to "Font Tết ($fontCount)",
                        NameGachaBannerMode.ALL to "Tất cả ($allCount)",
                    ).forEach { (m, lb) ->
                        val sel = mode == m
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (sel) Color(0xFFE5B85B) else Color.White.copy(alpha = 0.08f))
                                .clickable { mode = m }
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                        ) {
                            Text(lb, color = if (sel) Color(0xFF1A090B) else Color(0xFFF4ECE0), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Interactive Vintage Lacquer Lucky Capsule Machine (click dial to twist 360° & drop capsule)
                GumballGachaMachineCanvas(
                    spinProgress = spinProgress,
                    winningColor = winningColor,
                    onTapCrank = { triggerPull(1, eco.gachaTickets > 0) },
                    modifier = Modifier.size(width = 230.dp, height = 276.dp),
                )

                Text(
                    "Chạm núm xoay đồng trên máy hoặc chọn nút bên dưới · Pity Huyền Thoại ${eco.gachaNamePityLegend}/${NameStyleGachaEngine.PITY_LEGENDARY_MAX}",
                    color = OledColors.TextSecondary,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                )

                StyledProfileName(
                    text = library.profile.name,
                    effect = NameEffect.TET_GACHA_FX_FIREWORK_KING,
                    fontSize = 22.sp,
                    font = NameFont.TET_GACHA_FONT_ONG_DO,
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (eco.gachaTickets > 0) {
                        Button(
                            onClick = { triggerPull(1, true) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5B85B), contentColor = Color(0xFF1A090B)),
                        ) { Text("×1 Vé", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    }
                    Button(
                        onClick = { triggerPull(1, false) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF281316), contentColor = Color(0xFFF4ECE0)),
                    ) { Text("×1 (${NameStyleGachaEngine.SINGLE_COST})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    Button(
                        onClick = { triggerPull(10, false) },
                        modifier = Modifier.weight(1.2f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC8281E), contentColor = Color(0xFFFDF3D7)),
                    ) { Text("×10 (${NameStyleGachaEngine.TEN_COST})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                }
            }
        }

        if (lastResults.isNotEmpty()) {
            item(key = "gacha_res_title") {
                Text("Bóng kẹo vừa rớt ra", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            items(lastResults.size, key = { "res_$it" }) { idx ->
                val r = lastResults[idx]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF111214))
                        .border(1.dp, Color(r.entry.rarity.colorHex).copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${r.entry.rarity.label(lang)} · ${if (r.entry.isFont) "FONT" else "VFX"} ${if (r.isNew) "· NEW" else "· +${r.refundGems} Gem"}",
                            color = Color(r.entry.rarity.colorHex), fontSize = 10.5.sp, fontWeight = FontWeight.Bold,
                        )
                        if (r.entry.isFont) {
                            val nf = runCatching { NameFont.valueOf(r.entry.id) }.getOrDefault(NameFont.DEFAULT)
                            StyledProfileName(library.profile.name, library.profile.nameEffect, 17.sp, font = nf)
                        } else {
                            val fx = runCatching { NameEffect.valueOf(r.entry.id) }.getOrDefault(NameEffect.DEFAULT)
                            StyledProfileName(library.profile.name, fx, 17.sp, font = library.profile.nameFont)
                        }
                        Text(r.entry.labelVi, color = OledColors.TextSecondary, fontSize = 11.5.sp)
                    }
                    Button(
                        onClick = {
                            if (r.entry.isFont) runCatching { NameFont.valueOf(r.entry.id) }.getOrNull()?.let(onEquipFont)
                            else runCatching { NameEffect.valueOf(r.entry.id) }.getOrNull()?.let(onEquipFx)
                            Toast.makeText(ctx, "Đã trang bị ${r.entry.labelVi}!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    ) { Text("Dùng", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }

        item(key = "pool_title") {
            Text("Vật phẩm trong Máy Gacha (${pool.size} món)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        items(pool, key = { it.id }) { entry ->
            val owned = if (entry.isFont) entry.id in eco.ownedNameFonts else entry.id in eco.ownedNameEffects
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color(0xFF111214))
                    .border(1.dp, Color(entry.rarity.colorHex).copy(alpha = if (owned) 0.55f else 0.22f), RoundedCornerShape(13.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${entry.rarity.label(lang)} · ${if (entry.isFont) "FONT" else "VFX"}", color = Color(entry.rarity.colorHex), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        LimitPillBadge("LIMIT", compact = true)
                    }
                    if (entry.isFont) {
                        val nf = runCatching { NameFont.valueOf(entry.id) }.getOrDefault(NameFont.DEFAULT)
                        StyledProfileName(library.profile.name, NameEffect.DEFAULT, 16.sp, font = nf)
                    } else {
                        val fx = runCatching { NameEffect.valueOf(entry.id) }.getOrDefault(NameEffect.DEFAULT)
                        StyledProfileName(library.profile.name, fx, 16.sp)
                    }
                    Text(entry.labelVi, color = OledColors.TextSecondary, fontSize = 11.sp)
                }
                if (owned) {
                    Button(
                        onClick = {
                            if (entry.isFont) runCatching { NameFont.valueOf(entry.id) }.getOrNull()?.let(onEquipFont)
                            else runCatching { NameEffect.valueOf(entry.id) }.getOrNull()?.let(onEquipFx)
                            Toast.makeText(ctx, "Đã áp dụng ${entry.labelVi}!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2EE6A6), contentColor = Color.Black),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    ) { Text("Áp dụng", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                } else {
                    Text("Gacha", color = OledColors.TextSecondary, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun GumballGachaMachineCanvas(
    spinProgress: Float,
    winningColor: Color,
    onTapCrank: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = remember {
        listOf(Color(0xFFC8281E), Color(0xFFE5B85B), Color(0xFFFDA4AF), Color(0xFF10B981), Color(0xFFD97706), Color(0xFFFDF3D7))
    }
    val lowSpec = LocalLowSpecMode.current
    val idlePhase = if (!lowSpec) {
        val inf = rememberInfiniteTransition(label = "gumballIdle")
        inf.animateFloat(0f, 1f, infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Restart), label = "idleP").value
    } else 0f

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures { onTapCrank() }
        },
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val domeCy = h * 0.34f
        val domeR = w * 0.34f
        val bodyTop = domeCy + domeR * 0.78f
        val bodyBot = h * 0.92f
        val spinning = spinProgress > 0f && spinProgress < 1f

        // Red vintage machine trapezoid body
        val bodyPath = Path().apply {
            moveTo(cx - domeR * 0.62f, bodyTop)
            lineTo(cx + domeR * 0.62f, bodyTop)
            lineTo(cx + domeR * 0.80f, bodyBot)
            lineTo(cx - domeR * 0.80f, bodyBot)
            close()
        }
        drawPath(bodyPath, Brush.horizontalGradient(listOf(Color(0xFF7F1D1D), Color(0xFFDC2626), Color(0xFFEF4444), Color(0xFF6B1218)), cx - domeR, cx + domeR))
        // Chrome plinth base
        drawRoundRect(
            Brush.horizontalGradient(listOf(Color(0xFF64748B), Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFF475569))),
            Offset(cx - domeR * 0.86f, bodyBot - 4.dp.toPx()), Size(domeR * 1.72f, 12.dp.toPx()), CornerRadius(6.dp.toPx()),
        )

        // Glass globe & bouncing 2-tone capsules
        drawCircle(Color(0x940F172A), domeR, Offset(cx, domeCy))
        val swirl = if (spinning && spinProgress < 0.72f) sin(spinProgress * PI.toFloat() * 6f) * (1f - spinProgress) else 0f
        for (i in 0 until 15) {
            val ring = if (i < 6) 0.64f else if (i < 11) 0.40f else 0.18f
            val ang = i * 1.95f
            val bx = cx + cos(ang) * domeR * ring * 0.88f + swirl * (if (i % 2 == 0) 14f else -14f)
            val kick = if (spinning && spinProgress < 0.75f) kotlin.math.abs(sin(spinProgress * 22f + i)) * 12f else sin(idlePhase * 6.28f + i) * 1.5f
            val by = (domeCy + domeR * 0.22f + sin(ang) * domeR * ring * 0.50f - kick).coerceIn(domeCy - domeR * 0.7f, domeCy + domeR * 0.72f)
            val cr = domeR * 0.17f
            drawArc(Color(0xFFF1F5F9), 0f, 180f, true, Offset(bx - cr, by - cr), Size(cr * 2, cr * 2))
            drawArc(palette[i % palette.size], 180f, 180f, true, Offset(bx - cr, by - cr), Size(cr * 2, cr * 2))
            drawCircle(Color.White.copy(alpha = 0.45f), cr * 0.25f, Offset(bx - cr * 0.3f, by - cr * 0.35f))
        }
        // Glass rim & highlight crescent
        drawCircle(Color(0x70E0F2FE), domeR, Offset(cx, domeCy), style = Stroke(2.6.dp.toPx()))
        drawArc(
            Color.White.copy(alpha = 0.42f), -145f, 52f, false,
            Offset(cx - domeR * 0.86f, domeCy - domeR * 0.86f), Size(domeR * 1.72f, domeR * 1.72f),
            style = Stroke(4.5.dp.toPx(), cap = StrokeCap.Round),
        )
        // Festive cap + gold finial
        drawOval(Color(0xFFDC2626), Offset(cx - domeR * 0.44f, domeCy - domeR - 4.dp.toPx()), Size(domeR * 0.88f, 14.dp.toPx()))
        drawCircle(Color(0xFFFACC15), 7.dp.toPx(), Offset(cx, domeCy - domeR - 7.dp.toPx()))
        // Chrome collar
        drawRoundRect(
            Brush.horizontalGradient(listOf(Color(0xFF64748B), Color(0xFFF8FAFC), Color(0xFF64748B))),
            Offset(cx - domeR * 0.68f, bodyTop - 6.dp.toPx()), Size(domeR * 1.36f, 12.dp.toPx()), CornerRadius(6.dp.toPx()),
        )

        // Interactive Rotating Crank Dial (0° -> 360°)
        val dialCy = bodyTop + (bodyBot - bodyTop) * 0.36f
        val dialR = 23.dp.toPx()
        drawCircle(Color(0xFFCBD5E1), dialR, Offset(cx, dialCy))
        drawCircle(Color(0xFF0F172A), dialR * 0.80f, Offset(cx, dialCy))
        val crankDeg = if (spinning) (spinProgress / 0.60f).coerceAtMost(1f) * 360f else sin(idlePhase * 6.28f) * 4f
        rotate(degrees = crankDeg, pivot = Offset(cx, dialCy)) {
            drawRoundRect(Color(0xFFF1F5F9), Offset(cx - dialR * 0.78f, dialCy - 5.dp.toPx()), Size(dialR * 1.56f, 10.dp.toPx()), CornerRadius(5.dp.toPx()))
            drawCircle(Color(0xFFFACC15), 6.dp.toPx(), Offset(cx, dialCy))
        }

        // Exit Chute & Dropped Winning Capsule!
        val chuteY = bodyTop + (bodyBot - bodyTop) * 0.64f
        drawRoundRect(Color(0xFF0B0F19), Offset(cx - 24.dp.toPx(), chuteY), Size(48.dp.toPx(), 32.dp.toPx()), CornerRadius(8.dp.toPx()))
        drawRoundRect(Color.White.copy(alpha = 0.22f), Offset(cx - 24.dp.toPx(), chuteY), Size(48.dp.toPx(), 32.dp.toPx()), CornerRadius(8.dp.toPx()), style = Stroke(1.6.dp.toPx()))

        val dropP = if (spinning && spinProgress > 0.52f) ((spinProgress - 0.52f) / 0.48f).coerceIn(0f, 1f) else 0f
        if (dropP > 0f) {
            val dropCy = chuteY + 8.dp.toPx() + dropP * 26.dp.toPx()
            val crack = ((dropP - 0.72f) / 0.28f).coerceIn(0f, 1f)
            val cr = 13.dp.toPx()
            drawCircle(winningColor.copy(alpha = 0.32f), cr * (1.5f + crack), Offset(cx, dropCy))
            drawArc(Color(0xFFF1F5F9), 0f, 180f, true, Offset(cx - cr, dropCy - cr + crack * 5.dp.toPx()), Size(cr * 2, cr * 2))
            drawArc(winningColor, 180f, 180f, true, Offset(cx - cr, dropCy - cr - crack * 5.dp.toPx()), Size(cr * 2, cr * 2))
        }
    }
}

/** Legacy alias: redirects directly to ChristmasEventDialog on Tab 1 (Máy Gacha). */
@Composable
fun NameStyleGachaDialog(
    library: LibrarySnapshot,
    onDismiss: () -> Unit,
    onPull: (count: Int, mode: NameGachaBannerMode, useTicket: Boolean) -> NameGachaOutcome,
    onEquipFx: (NameEffect) -> Unit,
    onEquipFont: (NameFont) -> Unit,
) {
    ChristmasEventDialog(
        library = library,
        initialTab = 1,
        onDismiss = onDismiss,
        onClaimQuest = { _, _ -> },
        onSpendTicket = { false },
        onFinishGame = { _, _ -> },
        onRedeemItem = { Result.failure(IllegalStateException("Mở tab Đổi quà trong Sự kiện")) },
        onEquipReward = { _, _ -> },
        onPullGacha = onPull,
        onEquipFx = onEquipFx,
        onEquipFont = onEquipFont,
    )
}

@Composable
fun AnimatedBannerPickerDialog(
    library: LibrarySnapshot,
    onDismiss: () -> Unit,
    onSelectBanner: (ProfileBanner) -> Unit,
    onBuyBanner: (ProfileBanner) -> Result<Unit>,
    onOpenXmasEvent: () -> Unit,
) {
    val ctx = LocalContext.current
    val lang = LocalAppLanguage.current
    val eco = library.profile.economy
    val curBanner = ProfileBanner.byId(library.profile.profileBanner)
    val tint = Color(library.profile.profileCardColorHex)

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF06070A))
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Chọn Nền Ảnh Động Hồ Sơ", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White) }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(ProfileBanner.entries, key = { it.name }) { b ->
                    val unlocked = b.isUnlocked(eco.ownedBanners)
                    val active = b == curBanner
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(OledColors.Surface)
                            .border(1.2.dp, if (active) Color(0xFF2EE6A6) else OledColors.Divider, RoundedCornerShape(16.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(12.dp))) {
                            AnimatedProfileBannerCanvas(b, tint, Modifier.fillMaxSize())
                            if (b.isLimit) {
                                LimitPillBadge(b.seasonTag ?: "LIMIT", modifier = Modifier.align(Alignment.TopEnd).padding(8.dp))
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(b.label(lang), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(b.desc(lang), color = OledColors.TextSecondary, fontSize = 11.5.sp, maxLines = 2)
                            }
                            Spacer(Modifier.width(8.dp))
                            when {
                                active -> Text("✓ Đang dùng", color = Color(0xFF2EE6A6), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                unlocked -> Button(onClick = { onSelectBanner(b); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)) {
                                    Text("Áp dụng", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                b.snowballPrice > 0 -> Button(onClick = { onDismiss(); onOpenXmasEvent() }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5B85B), contentColor = Color(0xFF1A090B))) {
                                    Text("${b.snowballPrice} Lì Xì", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                else -> Button(onClick = {
                                    val r = onBuyBanner(b)
                                    Toast.makeText(ctx, r.fold({ "Đã mua nền!" }, { it.message ?: "Chưa đủ Gem" }), Toast.LENGTH_SHORT).show()
                                }) { Text("💎 ${b.gemPrice}", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencyBadgePill(text: String, accent: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(accent.copy(alpha = 0.22f))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(text, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun MiniHudCell(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = OledColors.TextSecondary, fontSize = 10.5.sp)
        Text(value, color = color, fontSize = 15.sp, fontWeight = FontWeight.Black)
    }
}

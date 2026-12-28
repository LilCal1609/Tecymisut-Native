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

/** Biểu tượng bông tuyết 6 nhánh sắc nét (dùng cho ô Sự kiện ngoài Trang chủ & màn Chơi). */
@Composable
fun SnowflakeGlyphCanvas(
    size: Dp = 20.dp,
    tint: Color = Color(0xFFE0F2FE),
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val r = this.size.minDimension * 0.44f
        val sw = (this.size.minDimension * 0.085f).coerceAtLeast(1.4f)
        for (i in 0 until 6) {
            val a = (i * 60.0) * PI / 180.0
            val dx = cos(a).toFloat()
            val dy = sin(a).toFloat()
            drawLine(
                color = tint,
                start = Offset(cx, cy),
                end = Offset(cx + dx * r, cy + dy * r),
                strokeWidth = sw,
                cap = StrokeCap.Round,
            )
            // 2 nhánh nhỏ ở đầu mỗi cánh tuyết
            val bx = cx + dx * r * 0.62f
            val by = cy + dy * r * 0.62f
            val br = r * 0.28f
            val a1 = a + 0.65
            val a2 = a - 0.65
            drawLine(tint, Offset(bx, by), Offset(bx + cos(a1).toFloat() * br, by + sin(a1).toFloat() * br), sw * 0.78f, StrokeCap.Round)
            drawLine(tint, Offset(bx, by), Offset(bx + cos(a2).toFloat() * br, by + sin(a2).toFloat() * br), sw * 0.78f, StrokeCap.Round)
        }
        drawCircle(tint, sw * 0.75f, Offset(cx, cy))
    }
}

/** Ô sự kiện Giáng Sinh vừa gọn đặt thẳng ngoài Trang chủ: bông tuyết + tuyết rơi nhẹ 60fps. */
@Composable
fun HomeSnowEventTile(
    snowballs: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lowSpec = LocalLowSpecMode.current
    val phase = if (!lowSpec) {
        val inf = rememberInfiniteTransition(label = "homeSnowTile")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart),
            label = "homeSnowPhase",
        ).value
    } else 0.35f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF121722), Color(0xFF111216))))
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 14) {
                val sx = ((i * 73 % 94) + 3) / 100f
                val sp = 1f + (i % 3) * 0.35f
                val py = ((phase * sp + i * 0.17f) % 1f) * (h + 10f) - 5f
                val px = (sx * w + sin((phase * 6.283f + i).toDouble()).toFloat() * 8f + w) % w
                val rad = if (i % 3 == 0) 2.2.dp.toPx() else 1.3.dp.toPx()
                drawCircle(Color.White.copy(alpha = 0.48f), rad, Offset(px, py))
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color.White.copy(alpha = 0.07f)),
                contentAlignment = Alignment.Center,
            ) {
                SnowflakeGlyphCanvas(size = 20.dp, tint = Color(0xFFE0F2FE))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Giáng Sinh 2026",
                        color = Color(0xFFFAFAFA),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    LimitPillBadge("LIMIT", compact = true)
                }
                Text(
                    text = "Hứng tuyết · Đổi khung & nền giới hạn",
                    color = OledColors.TextSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("❄ $snowballs", color = Color(0xFFE4E4E7), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = OledColors.TextSecondary, modifier = Modifier.size(18.dp))
            }
        }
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

private enum class FallingKind { SNOW, GIFT, STAR, BELL, COAL }

private class MutableSnowTarget(
    val kind: FallingKind,
    var xFrac: Float,
    var yFrac: Float,
    val speedFrac: Float,
    val driftFrac: Float,
    var rot: Float = 0f,
    val rotSpd: Float = 1.6f,
    val variant: Int = 0,
)

private class HitRippleBurst(
    val xFrac: Float,
    val yFrac: Float,
    val color: Color,
    var life: Float = 0f,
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

private class BladeTrailPoint(
    val x: Float,
    val y: Float,
    var life: Float = 0f,
)

/**
 * Màn Sự kiện Giáng Sinh 2026: Chơi hứng tuyết · Máy Gacha Kẹo Bi · Nhiệm vụ nhận Vé · Đổi đồ LIMIT Đông 2026.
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
    var activeTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) } // 0: Game, 1: Gumball Gacha, 2: Quests, 3: LIMIT Shop

    // Zero-recomposition 60-120fps vsync mini-game state
    var gameRunning by remember { mutableStateOf(false) }
    var timeLeftSec by remember { mutableIntStateOf(20) }
    var score by remember { mutableIntStateOf(0) }
    var comboCount by remember { mutableIntStateOf(0) }
    var feverActive by remember { mutableStateOf(false) }
    var lastEarned by remember { mutableIntStateOf(-1) }
    var canvasPx by remember { mutableStateOf(IntSize(1, 1)) }
    val targets = remember { ArrayList<MutableSnowTarget>(36) }
    val bursts = remember { ArrayList<HitRippleBurst>(24) }
    val shards = remember { ArrayList<ShatterShard>(96) }
    val blade = remember { ArrayList<BladeTrailPoint>(24) }
    val starPath = remember { Path() }
    val coalPath = remember { Path() }
    val bellPath = remember { Path() }
    val auroraPath = remember { Path() }
    val pinePath = remember { Path() }
    val gameRuntime = remember { FloatArray(4) } // [0]=elapsed, [1]=duration, [2]=feverLeft, [3]=shakeAmp
    var frameTick by remember { mutableLongStateOf(0L) }

    fun spawnShards(cx: Float, cy: Float, palette: List<Color>, count: Int) {
        for (i in 0 until count) {
            val a = (i.toFloat() / count) * (PI.toFloat() * 2f) + Random.nextFloat() * 0.45f
            val spd = 160f + Random.nextFloat() * 240f
            shards.add(
                ShatterShard(
                    x = cx, y = cy,
                    vx = cos(a) * spd, vy = sin(a) * spd - 90f,
                    r = 4f + Random.nextFloat() * 5f,
                    color = palette[i % palette.size],
                )
            )
        }
        while (shards.size > 120) shards.removeAt(0)
    }

    fun hitTest(px: Float, py: Float) {
        val w = canvasPx.width.coerceAtLeast(1).toFloat()
        val h = canvasPx.height.coerceAtLeast(1).toFloat()
        for (i in targets.lastIndex downTo 0) {
            val it = targets[i]
            val tx = it.xFrac * w
            val ty = it.yFrac * h
            if (hypot(px - tx, py - ty) <= 88f) {
                targets.removeAt(i)
                when (it.kind) {
                    FallingKind.COAL -> {
                        score = (score - 3).coerceAtLeast(0)
                        comboCount = 0
                        gameRuntime[3] = 14f
                        bursts.add(HitRippleBurst(it.xFrac, it.yFrac, Color(0xFFF87171)))
                        spawnShards(tx, ty, listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFF334155)), 10)
                    }
                    FallingKind.BELL -> {
                        gameRuntime[2] = 4.2f
                        gameRuntime[1] += 3f
                        feverActive = true
                        comboCount += 2
                        score += 8
                        gameRuntime[3] = 8f
                        bursts.add(HitRippleBurst(it.xFrac, it.yFrac, Color(0xFFFDE047)))
                        spawnShards(tx, ty, listOf(Color(0xFFFDE047), Color(0xFFF59E0B), Color.White, Color(0xFF2EE6A6)), 14)
                    }
                    else -> {
                        val pts = when (it.kind) {
                            FallingKind.STAR -> 6
                            FallingKind.GIFT -> 3
                            else -> 1
                        }
                        val m = if (gameRuntime[2] > 0f || comboCount >= 8) 2 else 1
                        score += pts * m
                        comboCount += 1
                        val pal = when (it.kind) {
                            FallingKind.STAR -> listOf(Color(0xFFFDE047), Color.White, Color(0xFFFBBF24))
                            FallingKind.GIFT -> listOf(Color(0xFF38F9FF), Color(0xFFEF4444), Color(0xFFFDE047))
                            else -> listOf(Color(0xFFE0F2FE), Color(0xFF7DD3FC), Color.White)
                        }
                        bursts.add(HitRippleBurst(it.xFrac, it.yFrac, pal.first()))
                        spawnShards(tx, ty, pal, if (it.kind == FallingKind.STAR) 12 else 8)
                    }
                }
            }
        }
    }

    LaunchedEffect(gameRunning) {
        if (!gameRunning) return@LaunchedEffect
        targets.clear()
        bursts.clear()
        shards.clear()
        blade.clear()
        score = 0
        comboCount = 0
        feverActive = false
        timeLeftSec = 20
        gameRuntime[0] = 0f
        gameRuntime[1] = 20f
        gameRuntime[2] = 0f
        gameRuntime[3] = 0f
        var spawnAcc = 0.40f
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
                if (gameRuntime[3] > 0f) gameRuntime[3] = (gameRuntime[3] - dt * 54f).coerceAtLeast(0f)
                val remFloat = (gameRuntime[1] - gameRuntime[0]).coerceAtLeast(0f)
                val remSec = remFloat.toInt()
                if (remSec != timeLeftSec) timeLeftSec = remSec
                val interval = when {
                    gameRuntime[2] > 0f -> 0.27f
                    remFloat <= 5f -> 0.30f
                    else -> 0.40f
                }
                spawnAcc += dt
                if (spawnAcc >= interval) {
                    spawnAcc -= interval
                    val r = Random.nextFloat()
                    val isFever = gameRuntime[2] > 0f
                    val kind = when {
                        r < 0.08f && !isFever -> FallingKind.BELL
                        r < 0.19f -> FallingKind.STAR
                        r < 0.42f -> FallingKind.GIFT
                        r < 0.60f && !isFever -> FallingKind.COAL
                        else -> FallingKind.SNOW
                    }
                    targets.add(
                        MutableSnowTarget(
                            kind = kind,
                            xFrac = 0.10f + Random.nextFloat() * 0.80f,
                            yFrac = -0.06f,
                            speedFrac = when (kind) {
                                FallingKind.STAR -> 0.44f
                                FallingKind.BELL -> 0.38f
                                FallingKind.GIFT -> 0.34f
                                FallingKind.COAL -> 0.32f
                                FallingKind.SNOW -> 0.28f
                            } + Random.nextFloat() * 0.10f,
                            driftFrac = (Random.nextFloat() - 0.5f) * 0.09f,
                            rotSpd = (Random.nextFloat() - 0.5f) * 2.8f,
                            variant = if (Random.nextBoolean()) 0 else 1,
                        )
                    )
                }
                for (i in targets.lastIndex downTo 0) {
                    val it = targets[i]
                    it.yFrac += it.speedFrac * dt
                    it.xFrac = (it.xFrac + it.driftFrac * dt).coerceIn(0.08f, 0.92f)
                    it.rot += it.rotSpd * dt
                    if (it.yFrac > 1.08f) {
                        if (it.kind != FallingKind.COAL) comboCount = 0
                        targets.removeAt(i)
                    }
                }
                for (i in bursts.lastIndex downTo 0) {
                    val b = bursts[i]
                    b.life += dt * 2.3f
                    if (b.life >= 1f) bursts.removeAt(i)
                }
                for (i in shards.lastIndex downTo 0) {
                    val sh = shards[i]
                    sh.life += dt * 2.1f
                    sh.x += sh.vx * dt
                    sh.y += sh.vy * dt
                    sh.vy += 580f * dt
                    if (sh.life >= 1f) shards.removeAt(i)
                }
                for (i in blade.lastIndex downTo 0) {
                    blade[i].life += dt * 4.8f
                    if (blade[i].life >= 1f) blade.removeAt(i)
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
            Toast.makeText(ctx, "Hoàn thành! Nhận +$earned ❄ Bóng tuyết", Toast.LENGTH_SHORT).show()
        }
    }

    Dialog(onDismissRequest = { gameRunning = false; onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0B0E))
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
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color(0xFFFAFAFA))
                    }
                    Text(
                        text = if (lang == AppLanguage.EN) "Winter 2026" else "Giáng Sinh 2026",
                        color = Color(0xFFFAFAFA),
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
                    Text("❄ ${eco.snowballs}", color = Color(0xFFFAFAFA), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("·", color = OledColors.TextSecondary, fontSize = 13.sp)
                    Text("Vé ${eco.eventTickets}", color = OledColors.TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // 4 Tab gạch chân sạch (Chơi · Máy Gacha · Nhiệm vụ · Đổi quà)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                listOf(
                    0 to (if (lang == AppLanguage.EN) "Play" else "Chơi hứng tuyết"),
                    1 to (if (lang == AppLanguage.EN) "Gumball Gacha" else "Máy Gacha"),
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
                            color = if (sel) Color(0xFFFAFAFA) else OledColors.TextSecondary,
                            fontSize = 13.5.sp,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(7.dp))
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(2.dp)
                                .background(if (sel) Color(0xFFFAFAFA) else Color.Transparent, RoundedCornerShape(99.dp)),
                        )
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(Color.White.copy(alpha = 0.08f)))

            when (activeTab) {
                0 -> {
                    val mult = if (feverActive || comboCount >= 8) 2 else 1
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF040B18))
                            .border(1.dp, if (feverActive) Color(0x99FDE047) else Color.White.copy(alpha = 0.09f), RoundedCornerShape(18.dp))
                            .onSizeChanged { canvasPx = it }
                            .pointerInput(gameRunning) {
                                detectTapGestures { offset ->
                                    if (!gameRunning) return@detectTapGestures
                                    blade.add(BladeTrailPoint(offset.x, offset.y))
                                    hitTest(offset.x, offset.y)
                                }
                            }
                            .pointerInput(gameRunning) {
                                detectDragGestures { change, _ ->
                                    if (!gameRunning) return@detectDragGestures
                                    val pos = change.position
                                    blade.add(BladeTrailPoint(pos.x, pos.y))
                                    if (blade.size > 22) blade.removeAt(0)
                                    hitTest(pos.x, pos.y)
                                }
                            },
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val tickRead = frameTick
                            if (tickRead < 0L) return@Canvas
                            val w = size.width
                            val h = size.height
                            val tSec = gameRuntime[0]
                            val isFever = gameRuntime[2] > 0f
                            val shake = gameRuntime[3]
                            val ox = if (shake > 0.3f) (Random.nextFloat() - 0.5f) * shake else 0f
                            val oy = if (shake > 0.3f) (Random.nextFloat() - 0.5f) * shake else 0f

                            withTransform({ translate(ox, oy) }) {
                                // 1. Layered Winter Night Sky + Twinkling Stars + Moon + Aurora Ribbons
                                drawRect(
                                    Brush.verticalGradient(
                                        if (isFever) listOf(Color(0xFF091529), Color(0xFF173642), Color(0xFF2D2A16))
                                        else listOf(Color(0xFF040B18), Color(0xFF0B1E38), Color(0xFF143052))
                                    )
                                )
                                for (i in 0 until 26) {
                                    val sx = ((i * 89.3f + 17f) % w)
                                    val sy = ((i * 31.7f + 9f) % (h * 0.52f))
                                    val a = 0.25f + 0.55f * (0.5f + 0.5f * sin(tSec * 2.5f + i * 1.3f))
                                    drawCircle(Color(0xFFE0F2FE).copy(alpha = a), (1.1f + (i % 3) * 0.5f).dp.toPx(), Offset(sx, sy))
                                }
                                // Crescent moon
                                val mx = w - 42.dp.toPx()
                                val my = 48.dp.toPx()
                                drawCircle(Color(0x28FEF9C3), 24.dp.toPx(), Offset(mx, my))
                                drawCircle(Color(0xFFFEF9C3), 12.dp.toPx(), Offset(mx, my))
                                drawCircle(if (isFever) Color(0xFF0D1D30) else Color(0xFF061124), 10.5.dp.toPx(), Offset(mx + 5.dp.toPx(), my - 2.dp.toPx()))

                                // Aurora curtains
                                for (r in 0 until 2) {
                                    val baseY = h * (0.24f + r * 0.13f)
                                    auroraPath.reset()
                                    auroraPath.moveTo(0f, baseY)
                                    for (step in 0..14) {
                                        val ax = w * (step / 14f)
                                        val ay = baseY + sin(ax * 0.01f + tSec * (1.1f + r * 0.4f) + r * 2f) * 18.dp.toPx()
                                        auroraPath.lineTo(ax, ay)
                                    }
                                    auroraPath.lineTo(w, baseY + 52.dp.toPx())
                                    auroraPath.lineTo(0f, baseY + 52.dp.toPx())
                                    auroraPath.close()
                                    val aCol = if (isFever) {
                                        if (r == 0) Color(0x28FACC15) else Color(0x242EE6A6)
                                    } else {
                                        if (r == 0) Color(0x202EE6A6) else Color(0x1AA855F7)
                                    }
                                    drawPath(auroraPath, aCol)
                                }

                                // Parallax pine silhouettes + snowy ground + cozy cabin window glints
                                for (i in 0 until 11) {
                                    val px = (i / 10f) * w
                                    val ph = (34f + (i % 4) * 14f).dp.toPx()
                                    pinePath.reset()
                                    pinePath.moveTo(px, h - ph - 10.dp.toPx())
                                    pinePath.lineTo(px - ph * 0.42f, h)
                                    pinePath.lineTo(px + ph * 0.42f, h)
                                    pinePath.close()
                                    drawPath(pinePath, if (i % 2 == 0) Color(0xB8071222) else Color(0xE8040C18))
                                }
                                drawRect(Color(0xFF0C1F38), Offset(0f, h - 14.dp.toPx()), Size(w, 14.dp.toPx()))
                                for (i in 0 until 4) {
                                    drawRect(Color(0xCCFDE047), Offset(w * (0.16f + i * 0.22f), h - 11.dp.toPx()), Size(4.dp.toPx(), 4.dp.toPx()))
                                }

                                // 2. Handcrafted Falling Sprites
                                val snowR = 22.dp.toPx()
                                val giftSz = 34.dp.toPx()
                                val starR = 20.dp.toPx()
                                val bellR = 21.dp.toPx()
                                val coalR = 21.dp.toPx()
                                for (i in 0 until targets.size) {
                                    val it = targets[i]
                                    val cx = it.xFrac * w
                                    val cy = it.yFrac * h
                                    when (it.kind) {
                                        FallingKind.SNOW -> {
                                            drawCircle(Color(0x387DD3FC), snowR + 5.dp.toPx(), Offset(cx, cy))
                                            drawCircle(
                                                Brush.radialGradient(listOf(Color.White, Color(0xFFBAE6FD), Color(0xFF38BDF8)), Offset(cx - 5f, cy - 5f), snowR),
                                                snowR, Offset(cx, cy),
                                            )
                                            for (k in 0 until 6) {
                                                val a = it.rot + k * (PI.toFloat() / 3f)
                                                drawLine(
                                                    Color.White.copy(alpha = 0.88f),
                                                    Offset(cx, cy),
                                                    Offset(cx + cos(a) * snowR * 0.65f, cy + sin(a) * snowR * 0.65f),
                                                    strokeWidth = 1.6.dp.toPx(),
                                                    cap = StrokeCap.Round,
                                                )
                                            }
                                        }
                                        FallingKind.GIFT -> {
                                            rotate(degrees = sin(it.rot) * 11f, pivot = Offset(cx, cy)) {
                                                val half = giftSz * 0.5f
                                                val bodyCol = if (it.variant == 0) Color(0xFFE11D48) else Color(0xFF059669)
                                                val lidCol = if (it.variant == 0) Color(0xFFFB7185) else Color(0xFF34D399)
                                                drawRoundRect(bodyCol, Offset(cx - half, cy - half + 4.dp.toPx()), Size(giftSz, giftSz - 4.dp.toPx()), CornerRadius(6.dp.toPx()))
                                                drawRoundRect(lidCol, Offset(cx - half - 2.dp.toPx(), cy - half), Size(giftSz + 4.dp.toPx(), 9.dp.toPx()), CornerRadius(4.dp.toPx()))
                                                drawRect(Color(0xFFFDE047), Offset(cx - 3.5.dp.toPx(), cy - half), Size(7.dp.toPx(), giftSz))
                                                drawRect(Color(0xFFFDE047), Offset(cx - half, cy - 1.dp.toPx()), Size(giftSz, 6.dp.toPx()))
                                                drawCircle(Color(0xFFFEF08A), 4.5.dp.toPx(), Offset(cx - 5.dp.toPx(), cy - half - 3.dp.toPx()), style = Stroke(2.2.dp.toPx()))
                                                drawCircle(Color(0xFFFEF08A), 4.5.dp.toPx(), Offset(cx + 5.dp.toPx(), cy - half - 3.dp.toPx()), style = Stroke(2.2.dp.toPx()))
                                            }
                                        }
                                        FallingKind.STAR -> {
                                            drawLine(
                                                Brush.verticalGradient(listOf(Color.Transparent, Color(0x80FDE047)), cy - starR * 2.2f, cy),
                                                Offset(cx, cy - starR * 2.2f), Offset(cx, cy), strokeWidth = 8.dp.toPx(), cap = StrokeCap.Round,
                                            )
                                            drawCircle(Color(0x40FACC15), starR + 7.dp.toPx(), Offset(cx, cy))
                                            starPath.reset()
                                            for (k in 0 until 16) {
                                                val rad = if (k % 2 == 0) (if (k % 4 == 0) starR * 1.12f else starR * 0.80f) else starR * 0.36f
                                                val a = it.rot + (k / 16f) * (PI.toFloat() * 2f)
                                                if (k == 0) starPath.moveTo(cx + cos(a) * rad, cy + sin(a) * rad)
                                                else starPath.lineTo(cx + cos(a) * rad, cy + sin(a) * rad)
                                            }
                                            starPath.close()
                                            drawPath(starPath, Color(0xFFFDE047))
                                            drawCircle(Color.White, starR * 0.30f, Offset(cx, cy))
                                        }
                                        FallingKind.BELL -> {
                                            rotate(degrees = sin(it.rot * 2.4f) * 14f, pivot = Offset(cx, cy)) {
                                                drawCircle(Color(0x44FACC15), bellR + 7.dp.toPx(), Offset(cx, cy))
                                                bellPath.reset()
                                                bellPath.moveTo(cx, cy - bellR * 0.78f)
                                                bellPath.cubicTo(cx + bellR * 0.65f, cy - bellR * 0.72f, cx + bellR * 0.75f, cy + bellR * 0.15f, cx + bellR * 0.90f, cy + bellR * 0.50f)
                                                bellPath.lineTo(cx - bellR * 0.90f, cy + bellR * 0.50f)
                                                bellPath.cubicTo(cx - bellR * 0.75f, cy + bellR * 0.15f, cx - bellR * 0.65f, cy - bellR * 0.72f, cx, cy - bellR * 0.78f)
                                                bellPath.close()
                                                drawPath(bellPath, Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFB45309)), cy - bellR, cy + bellR))
                                                drawCircle(Color(0xFFF59E0B), bellR * 0.25f, Offset(cx, cy + bellR * 0.60f))
                                                drawOval(Color(0xFF10B981), Offset(cx - 11.dp.toPx(), cy - bellR * 0.95f), Size(10.dp.toPx(), 5.dp.toPx()))
                                                drawOval(Color(0xFF10B981), Offset(cx + 1.dp.toPx(), cy - bellR * 0.95f), Size(10.dp.toPx(), 5.dp.toPx()))
                                                drawCircle(Color(0xFFEF4444), 3.dp.toPx(), Offset(cx - 2.dp.toPx(), cy - bellR * 0.78f))
                                                drawCircle(Color(0xFFEF4444), 3.dp.toPx(), Offset(cx + 2.dp.toPx(), cy - bellR * 0.78f))
                                            }
                                        }
                                        FallingKind.COAL -> {
                                            drawCircle(Color(0x36EF4444), coalR + 4.dp.toPx(), Offset(cx, cy))
                                            coalPath.reset()
                                            for (k in 0 until 9) {
                                                val rad = if (k % 2 == 0) coalR * 1.04f else coalR * 0.72f
                                                val a = it.rot * 0.6f + (k / 9f) * (PI.toFloat() * 2f)
                                                if (k == 0) coalPath.moveTo(cx + cos(a) * rad, cy + sin(a) * rad)
                                                else coalPath.lineTo(cx + cos(a) * rad, cy + sin(a) * rad)
                                            }
                                            coalPath.close()
                                            drawPath(coalPath, Color(0xFF1E293B))
                                            drawPath(coalPath, Color(0xFFEF4444), style = Stroke(2.2.dp.toPx()))
                                            drawLine(Color(0xFFF97316), Offset(cx - 6.dp.toPx(), cy - 4.dp.toPx()), Offset(cx, cy + 1.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
                                            drawLine(Color(0xFFF97316), Offset(cx, cy + 1.dp.toPx()), Offset(cx + 6.dp.toPx(), cy - 3.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
                                        }
                                    }
                                }

                                // 3. Ice Blade Swipe Trail
                                if (blade.size >= 2) {
                                    for (i in 1 until blade.size) {
                                        val a = (1f - blade[i].life).coerceIn(0f, 1f)
                                        val col = if (isFever) Color(0xFFFDE047).copy(alpha = a * 0.85f) else Color(0xFF7DD3FC).copy(alpha = a * 0.85f)
                                        drawLine(col, Offset(blade[i - 1].x, blade[i - 1].y), Offset(blade[i].x, blade[i].y), strokeWidth = (a * 7.dp.toPx()).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                                    }
                                }

                                // 4. Crystal Shatter Shards + Shockwave Rings
                                for (i in 0 until shards.size) {
                                    val sh = shards[i]
                                    val a = (1f - sh.life).coerceIn(0f, 1f)
                                    drawRect(sh.color.copy(alpha = a), Offset(sh.x - sh.r * 0.5f, sh.y - sh.r * 0.5f), Size(sh.r, sh.r))
                                }
                                for (i in 0 until bursts.size) {
                                    val b = bursts[i]
                                    val a = (1f - b.life).coerceIn(0f, 1f)
                                    val r = (12.dp.toPx() + b.life * 34.dp.toPx())
                                    drawCircle(b.color.copy(alpha = a * 0.8f), r, Offset(b.xFrac * w, b.yFrac * h), style = Stroke(2.2.dp.toPx()))
                                }
                            }
                        }

                        // Floating translucent HUD
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .background(Brush.verticalGradient(listOf(Color(0xB8060C18), Color.Transparent)))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${timeLeftSec}s", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("$score ❄", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    if (feverActive) "FEVER ×2" else "×$mult",
                                    color = if (feverActive) Color(0xFFFDE047) else Color(0xFFBAE6FD),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text("Kỷ lục ${eco.eventBestScore}❄", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }

                        if (!gameRunning) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color(0xA6060C18)).padding(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    SnowflakeGlyphCanvas(size = 30.dp, tint = Color(0xFFE0F2FE))
                                    Text("Đêm Tuyết Rơi · Chém & Hứng", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        "❄ +1 · Quà +3 · ★ +6 · 🔔 Fever ×2 (+3s) · 💣 -3",
                                        color = Color.White.copy(alpha = 0.76f),
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        "Vuốt nhanh để chém tia băng hoặc chạm trực tiếp!",
                                        color = Color(0xFFBAE6FD),
                                        fontSize = 11.5.sp,
                                    )
                                    if (lastEarned >= 0) {
                                        Text("Ván trước: +$lastEarned ❄", color = Color(0xFFBAE6FD), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            if (onSpendTicket()) {
                                                gameRunning = true
                                            } else {
                                                Toast.makeText(ctx, "Hết Vé sự kiện — vào Nhiệm vụ nhận thêm!", Toast.LENGTH_SHORT).show()
                                                activeTab = 2
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFAFAFA), contentColor = Color(0xFF09090B)),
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
                                                    .background(if (canBuy) Color(0xFFFAFAFA) else Color(0xFF202127))
                                                    .clickable {
                                                        val res = onRedeemItem(item)
                                                        Toast.makeText(ctx, res.getOrElse { it.message ?: "Chưa đủ Bóng Tuyết" }, Toast.LENGTH_SHORT).show()
                                                    }
                                                    .padding(vertical = 7.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text("❄ ${item.snowballCost}", color = if (canBuy) Color(0xFF09090B) else OledColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                        CurrencyBadgePill("🎟 ${eco.gachaTickets} Vé", Color(0xFFC084FC))
                        CurrencyBadgePill("💎 ${eco.gems}", Color(0xFF38BDF8))
                    }
                    Text("Mythic ${eco.gachaNamePityMythic}/${NameStyleGachaEngine.PITY_MYTHIC_MAX}", color = Color(0xFFFF4D6D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        NameGachaBannerMode.XMAS to "Noel 2026 ($xmasCount)",
                        NameGachaBannerMode.FX to "Hiệu ứng Noel ($fxCount)",
                        NameGachaBannerMode.FONT to "Font Noel ($fontCount)",
                        NameGachaBannerMode.ALL to "Tất cả ($allCount)",
                    ).forEach { (m, lb) ->
                        val sel = mode == m
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (sel) Color(0xFFFAFAFA) else Color.White.copy(alpha = 0.08f))
                                .clickable { mode = m }
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                        ) {
                            Text(lb, color = if (sel) Color(0xFF09090B) else Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Interactive Vintage Gumball Machine Canvas (click dial to twist 360° & drop capsule)
                GumballGachaMachineCanvas(
                    spinProgress = spinProgress,
                    winningColor = winningColor,
                    onTapCrank = { triggerPull(1, eco.gachaTickets > 0) },
                    modifier = Modifier.size(width = 230.dp, height = 276.dp),
                )

                Text(
                    "Chạm núm xoay trên máy hoặc chọn nút bên dưới · Pity Huyền Thoại ${eco.gachaNamePityLegend}/${NameStyleGachaEngine.PITY_LEGENDARY_MAX}",
                    color = OledColors.TextSecondary,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                )

                StyledProfileName(
                    text = library.profile.name,
                    effect = NameEffect.XMAS_GACHA_FX_BLIZZARD_CROWN,
                    fontSize = 22.sp,
                    font = NameFont.XMAS_GACHA_FONT_NORTH_STAR,
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (eco.gachaTickets > 0) {
                        Button(
                            onClick = { triggerPull(1, true) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC084FC), contentColor = Color.Black),
                        ) { Text("🎟 ×1 Vé", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    }
                    Button(
                        onClick = { triggerPull(1, false) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = OledColors.SurfaceElevated, contentColor = Color.White),
                    ) { Text("×1 (${NameStyleGachaEngine.SINGLE_COST})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    Button(
                        onClick = { triggerPull(10, false) },
                        modifier = Modifier.weight(1.2f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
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
        listOf(Color(0xFFFF4D6D), Color(0xFFFACC15), Color(0xFFC084FC), Color(0xFF34D399), Color(0xFF38BDF8), Color(0xFFFB7185))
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
                                b.snowballPrice > 0 -> Button(onClick = { onDismiss(); onOpenXmasEvent() }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8), contentColor = Color.Black)) {
                                    Text("❄ ${b.snowballPrice}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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

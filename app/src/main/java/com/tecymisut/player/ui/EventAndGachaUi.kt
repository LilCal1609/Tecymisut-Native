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
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.Close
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

@Composable
fun LimitPillBadge(
    text: String = "LIMIT",
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFF59E0B))))
            .padding(horizontal = if (compact) 5.dp else 7.dp, vertical = if (compact) 1.dp else 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = if (compact) 8.5.sp else 9.5.sp,
            fontWeight = FontWeight.Black,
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
                drawRect(Brush.linearGradient(listOf(cardTint, Color(0xFF0E141D), Color(0xFF080B10))))
                drawCircle(
                    Brush.radialGradient(listOf(Color.White.copy(alpha = 0.13f), Color.Transparent), Offset(w * 0.82f, h * 0.22f), w * 0.55f),
                    radius = w * 0.55f, center = Offset(w * 0.82f, h * 0.22f),
                )
            }
        }
    }
}

private enum class FallingKind { SNOW, GIFT, STAR, COAL }

private class MutableSnowTarget(
    val kind: FallingKind,
    var xFrac: Float,
    var yFrac: Float,
    val speedFrac: Float,
    val driftFrac: Float,
    var rot: Float = 0f,
)

private class HitRippleBurst(
    val xFrac: Float,
    val yFrac: Float,
    val color: Color,
    var life: Float = 0f,
)

/**
 * Màn Sự kiện Giáng Sinh 2026: Chơi hứng Bóng Tuyết · Nhiệm vụ nhận Vé · Đổi đồ LIMIT Đông 2026.
 */
@Composable
fun ChristmasEventDialog(
    library: LibrarySnapshot,
    onDismiss: () -> Unit,
    onClaimQuest: (String, Int) -> Unit,
    onSpendTicket: () -> Boolean,
    onFinishGame: (earned: Int, score: Int) -> Unit,
    onRedeemItem: (XmasShopItem) -> Result<String>,
    onEquipReward: (XmasRewardKind, String) -> Unit,
) {
    val ctx = LocalContext.current
    val lang = LocalAppLanguage.current
    val eco = library.profile.economy
    val quests = remember(library.listenEvents.size, eco) {
        XmasEventEngine.evaluateQuests(library.listenEvents, eco, lang)
    }
    val claimableCount = quests.count { it.canClaim }
    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0: Game, 1: Quests, 2: LIMIT Shop

    // Zero-recomposition 60-120fps vsync mini-game state
    var gameRunning by remember { mutableStateOf(false) }
    var timeLeftSec by remember { mutableIntStateOf(20) }
    var score by remember { mutableIntStateOf(0) }
    var comboCount by remember { mutableIntStateOf(0) }
    var lastEarned by remember { mutableIntStateOf(-1) }
    var canvasPx by remember { mutableStateOf(IntSize(1, 1)) }
    val targets = remember { ArrayList<MutableSnowTarget>(32) }
    val bursts = remember { ArrayList<HitRippleBurst>(24) }
    val starPath = remember { Path() }
    var frameTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(gameRunning) {
        if (!gameRunning) return@LaunchedEffect
        targets.clear()
        bursts.clear()
        score = 0
        comboCount = 0
        timeLeftSec = 20
        var elapsed = 0f
        var spawnAcc = 0.42f
        var prevNanos = 0L
        while (gameRunning && elapsed < 20f) {
            withFrameNanos { nowNanos ->
                val dt = if (prevNanos == 0L) 0.016f else ((nowNanos - prevNanos) / 1_000_000_000f).coerceIn(0.001f, 0.033f)
                prevNanos = nowNanos
                elapsed += dt
                val remSec = (20f - elapsed).coerceAtLeast(0f).toInt()
                if (remSec != timeLeftSec) timeLeftSec = remSec
                spawnAcc += dt
                if (spawnAcc >= 0.42f) {
                    spawnAcc -= 0.42f
                    val r = Random.nextFloat()
                    val kind = when {
                        r < 0.11f -> FallingKind.STAR
                        r < 0.30f -> FallingKind.GIFT
                        r < 0.52f -> FallingKind.COAL
                        else -> FallingKind.SNOW
                    }
                    targets.add(
                        MutableSnowTarget(
                            kind = kind,
                            xFrac = 0.10f + Random.nextFloat() * 0.80f,
                            yFrac = -0.06f,
                            speedFrac = when (kind) {
                                FallingKind.STAR -> 0.48f
                                FallingKind.GIFT -> 0.35f
                                FallingKind.COAL -> 0.33f
                                FallingKind.SNOW -> 0.29f
                            } + Random.nextFloat() * 0.10f,
                            driftFrac = (Random.nextFloat() - 0.5f) * 0.08f,
                        )
                    )
                }
                for (i in targets.lastIndex downTo 0) {
                    val it = targets[i]
                    it.yFrac += it.speedFrac * dt
                    it.xFrac = (it.xFrac + it.driftFrac * dt).coerceIn(0.08f, 0.92f)
                    it.rot += dt * 1.6f
                    if (it.yFrac > 1.08f) {
                        if (it.kind != FallingKind.COAL) comboCount = 0
                        targets.removeAt(i)
                    }
                }
                for (i in bursts.lastIndex downTo 0) {
                    val b = bursts[i]
                    b.life += dt * 2.6f
                    if (b.life >= 1f) bursts.removeAt(i)
                }
                frameTick = nowNanos
            }
        }
        if (gameRunning) {
            gameRunning = false
            val earned = score.coerceAtLeast(3)
            lastEarned = earned
            onFinishGame(earned, earned)
            Toast.makeText(ctx, "Hoàn thành! Nhận +$earned ❄ Bóng tuyết", Toast.LENGTH_SHORT).show()
        }
    }

    Dialog(onDismissRequest = { gameRunning = false; onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF06070A))
                .statusBarsPadding(),
        ) {
            // Festive Aurora Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
            ) {
                AnimatedProfileBannerCanvas(
                    banner = ProfileBanner.BANNER_XMAS_2026_AURORA,
                    cardTint = Color(0xFF062233),
                    modifier = Modifier.fillMaxSize(),
                )
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.42f)))
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { gameRunning = false; onDismiss() }) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CurrencyBadgePill("❄ ${eco.snowballs}", Color(0xFF38BDF8))
                            CurrencyBadgePill("🎫 ${eco.eventTickets}", Color(0xFFFACC15))
                            CurrencyBadgePill("🎟 ${eco.gachaTickets}", Color(0xFFC084FC))
                        }
                    }
                    Column {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            LimitPillBadge(XmasEventEngine.LIMIT_TAG)
                            Text("Mùa Đông 2026", color = Color(0xFFBAE6FD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = if (lang == AppLanguage.EN) "Christmas Festival 2026" else "Lễ Hội Giáng Sinh 2026",
                            color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black,
                        )
                    }
                }
            }

            // 3 Sub-tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    0 to "❄ Hứng Tuyết",
                    1 to "🎫 Nhiệm vụ${if (claimableCount > 0) " (+$claimableCount)" else ""}",
                    2 to "🎁 Đổi LIMIT",
                ).forEach { (idx, label) ->
                    val sel = activeTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) Color.White else OledColors.Surface)
                            .border(1.dp, if (sel) Color.White else OledColors.Divider, RoundedCornerShape(12.dp))
                            .clickable { gameRunning = false; activeTab = idx }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, color = if (sel) Color.Black else OledColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    val mult = if (comboCount >= 10) 2 else 1
                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(OledColors.Surface)
                                .border(1.dp, OledColors.Divider, RoundedCornerShape(14.dp))
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            MiniHudCell("Thời gian", "${timeLeftSec}s", Color.White)
                            MiniHudCell("Bóng tuyết", "$score ❄", Color(0xFF7DD3FC))
                            MiniHudCell("Combo", "x$mult", Color(0xFFFDE047))
                            MiniHudCell("Kỷ lục", "${eco.eventBestScore} ❄", Color(0xFF2EE6A6))
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(bottom = 16.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF071529), Color(0xFF132A46))))
                                .border(1.dp, Color(0x557DD3FC), RoundedCornerShape(20.dp))
                                .onSizeChanged { canvasPx = it }
                                .pointerInput(gameRunning) {
                                    detectTapGestures { offset ->
                                        if (!gameRunning) return@detectTapGestures
                                        val w = canvasPx.width.coerceAtLeast(1).toFloat()
                                        val h = canvasPx.height.coerceAtLeast(1).toFloat()
                                        for (i in targets.lastIndex downTo 0) {
                                            val it = targets[i]
                                            val tx = it.xFrac * w
                                            val ty = it.yFrac * h
                                            if (hypot(offset.x - tx, offset.y - ty) <= 84f) {
                                                targets.removeAt(i)
                                                if (it.kind == FallingKind.COAL) {
                                                    score = (score - 3).coerceAtLeast(0)
                                                    comboCount = 0
                                                    bursts.add(HitRippleBurst(it.xFrac, it.yFrac, Color(0xFFF87171)))
                                                } else {
                                                    val pts = when (it.kind) {
                                                        FallingKind.STAR -> 6
                                                        FallingKind.GIFT -> 3
                                                        else -> 1
                                                    }
                                                    val m = if (comboCount >= 10) 2 else 1
                                                    score += pts * m
                                                    comboCount += 1
                                                    val col = when (it.kind) {
                                                        FallingKind.STAR -> Color(0xFFFDE047)
                                                        FallingKind.GIFT -> Color(0xFF38F9FF)
                                                        else -> Color(0xFFE0F2FE)
                                                    }
                                                    bursts.add(HitRippleBurst(it.xFrac, it.yFrac, col))
                                                }
                                                break
                                            }
                                        }
                                    }
                                },
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val tickRead = frameTick // chỉ kích vẽ lại Canvas, không recompose cây UI!
                                if (tickRead < 0L) return@Canvas
                                val snowR = 21.dp.toPx()
                                val giftSz = 34.dp.toPx()
                                val starR = 20.dp.toPx()
                                val coalR = 20.dp.toPx()
                                for (i in 0 until targets.size) {
                                    val it = targets[i]
                                    val cx = it.xFrac * size.width
                                    val cy = it.yFrac * size.height
                                    when (it.kind) {
                                        FallingKind.SNOW -> {
                                            drawCircle(Color(0x3D38BDF8), snowR + 5.dp.toPx(), Offset(cx, cy))
                                            drawCircle(Color(0xFFE0F2FE), snowR, Offset(cx, cy))
                                            drawCircle(Color.White, snowR * 0.42f, Offset(cx - 4.dp.toPx(), cy - 4.dp.toPx()))
                                        }
                                        FallingKind.GIFT -> {
                                            drawRoundRect(Color(0xFFEF4444), Offset(cx - giftSz / 2, cy - giftSz / 2), Size(giftSz, giftSz), CornerRadius(7.dp.toPx()))
                                            drawRect(Color(0xFFFDE047), Offset(cx - 3.5.dp.toPx(), cy - giftSz / 2), Size(7.dp.toPx(), giftSz))
                                            drawRect(Color(0xFFFDE047), Offset(cx - giftSz / 2, cy - 3.5.dp.toPx()), Size(giftSz, 7.dp.toPx()))
                                        }
                                        FallingKind.STAR -> {
                                            drawCircle(Color(0x40FACC15), starR + 6.dp.toPx(), Offset(cx, cy))
                                            starPath.reset()
                                            for (k in 0 until 10) {
                                                val rad = if (k % 2 == 0) starR else starR * 0.42f
                                                val a = it.rot + (k / 10f) * (PI.toFloat() * 2f)
                                                if (k == 0) starPath.moveTo(cx + cos(a) * rad, cy + sin(a) * rad)
                                                else starPath.lineTo(cx + cos(a) * rad, cy + sin(a) * rad)
                                            }
                                            starPath.close()
                                            drawPath(starPath, Color(0xFFFDE047))
                                        }
                                        FallingKind.COAL -> {
                                            drawCircle(Color(0xFF1E293B), coalR, Offset(cx, cy))
                                            drawCircle(Color(0xFFEF4444), coalR, Offset(cx, cy), style = Stroke(2.6.dp.toPx()))
                                        }
                                    }
                                }
                                for (i in 0 until bursts.size) {
                                    val b = bursts[i]
                                    val a = (1f - b.life).coerceIn(0f, 1f)
                                    val r = (12.dp.toPx() + b.life * 32.dp.toPx())
                                    drawCircle(b.color.copy(alpha = a * 0.8f), r, Offset(b.xFrac * size.width, b.yFrac * size.height), style = Stroke(2.2.dp.toPx()))
                                }
                            }

                            if (!gameRunning) {
                                Box(
                                    modifier = Modifier.fillMaxSize().background(Color(0xB8050C1A)).padding(20.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(Color(0xEE0C1628))
                                            .border(1.dp, Color(0x667DD3FC), RoundedCornerShape(18.dp))
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        LimitPillBadge(XmasEventEngine.LIMIT_TAG)
                                        Text("Hứng Bóng Tuyết Đêm Noel", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                                        Text(
                                            "Chạm vào Bóng Tuyết (+1❄), Hộp Quà (+3❄), Sao Vàng (+6❄). Né cục Than Đen (-3❄) để giữ Combo ×2!",
                                            color = OledColors.TextSecondary, fontSize = 12.5.sp, textAlign = TextAlign.Center,
                                        )
                                        if (lastEarned >= 0) {
                                            Text("Ván vừa rồi: +$lastEarned ❄ Bóng tuyết!", color = Color(0xFF2EE6A6), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Button(
                                            onClick = {
                                                if (onSpendTicket()) {
                                                    gameRunning = true
                                                } else {
                                                    Toast.makeText(ctx, "Hết Vé sự kiện — vào Nhiệm vụ nhận thêm!", Toast.LENGTH_SHORT).show()
                                                    activeTab = 1
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                                        ) {
                                            Text(if (eco.eventTickets >= 1) "Chơi ngay (-1 Vé sự kiện)" else "Nhận Vé ở Nhiệm vụ", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        items(quests, key = { it.claimKey }) { q ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(OledColors.Surface)
                                    .border(1.dp, if (q.canClaim) Color(0x8838BDF8) else OledColors.Divider, RoundedCornerShape(14.dp))
                                    .padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(q.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text(q.subtitle, color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    when {
                                        q.canClaim -> Button(
                                            onClick = { onClaimQuest(q.claimKey, q.ticketReward) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8), contentColor = Color.Black),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        ) { Text("+${q.ticketReward} Vé", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                                        q.claimed -> Text("✓ Đã nhận", color = Color(0xFF2EE6A6), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        else -> Text("${q.current}/${q.target} · +${q.ticketReward} Vé", color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { (q.current.toFloat() / q.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(99.dp)),
                                    color = Color(0xFF38BDF8),
                                    trackColor = Color.White.copy(alpha = 0.10f),
                                )
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(XmasEventEngine.SHOP_ITEMS, key = { it.id }) { item ->
                            val owned = XmasEventEngine.isOwned(item, eco)
                            val (label, kindTxt, rarity) = when (item.kind) {
                                XmasRewardKind.FRAME -> {
                                    val f = runCatching { AvatarFrame.valueOf(item.targetId) }.getOrNull()
                                    Triple(f?.label(lang) ?: item.targetId, "Khung AVT", f?.rarity ?: CosmeticRarity.EPIC)
                                }
                                XmasRewardKind.BANNER -> {
                                    val b = ProfileBanner.byId(item.targetId)
                                    Triple(b.label(lang), "Nền ảnh động", b.rarity)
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
                                XmasRewardKind.GACHA_TICKET -> Triple("Vé Quay Gacha Tên & Font ×1", "Vé Gacha", CosmeticRarity.RARE)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(OledColors.Surface)
                                    .border(1.dp, Color(rarity.colorHex).copy(alpha = 0.40f), RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                when (item.kind) {
                                    XmasRewardKind.FRAME -> {
                                        val f = runCatching { AvatarFrame.valueOf(item.targetId) }.getOrDefault(AvatarFrame.NONE)
                                        AvatarCircle(library.profile.avatarPath, library.profile.name, 56.dp, frame = f)
                                    }
                                    XmasRewardKind.BANNER -> {
                                        Box(modifier = Modifier.size(68.dp, 46.dp).clip(RoundedCornerShape(10.dp))) {
                                            AnimatedProfileBannerCanvas(ProfileBanner.byId(item.targetId), Color(0xFF0A192F), Modifier.fillMaxSize())
                                        }
                                    }
                                    else -> {
                                        Box(
                                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(Color(rarity.colorHex).copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(rarity.colorHex), modifier = Modifier.size(24.dp))
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                        LimitPillBadge(item.limitTag, compact = true)
                                        Text(rarity.label(lang), color = Color(rarity.colorHex), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(label, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(kindTxt, color = OledColors.TextSecondary, fontSize = 11.sp)
                                }
                                if (owned) {
                                    Button(
                                        onClick = { onEquipReward(item.kind, item.targetId); Toast.makeText(ctx, "Đã trang bị!", Toast.LENGTH_SHORT).show() },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2EE6A6), contentColor = Color.Black),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    ) { Text("Đeo", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                                } else {
                                    Button(
                                        onClick = {
                                            val res = onRedeemItem(item)
                                            Toast.makeText(ctx, res.getOrElse { it.message ?: "Chưa đủ Bóng Tuyết" }, Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (eco.snowballs >= item.snowballCost) Color.White else OledColors.SurfaceElevated,
                                            contentColor = if (eco.snowballs >= item.snowballCost) Color.Black else OledColors.TextSecondary,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    ) { Text("❄ ${item.snowballCost}", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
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
 * Màn Gacha Font Tên & Hiệu Ứng Tên (giảm 50% tỉ lệ & số lượng Mythic / Legendary / Epic chuẩn TecyTest).
 */
@Composable
fun NameStyleGachaDialog(
    library: LibrarySnapshot,
    onDismiss: () -> Unit,
    onPull: (count: Int, mode: NameGachaBannerMode, useTicket: Boolean) -> NameGachaOutcome,
    onEquipFx: (NameEffect) -> Unit,
    onEquipFont: (NameFont) -> Unit,
) {
    val ctx = LocalContext.current
    val lang = LocalAppLanguage.current
    val eco = library.profile.economy
    var mode by rememberSaveable { mutableStateOf(NameGachaBannerMode.ALL) }
    var lastResults by remember { mutableStateOf<List<NameGachaPullItem>>(emptyList()) }
    val pool = remember(mode) { NameStyleGachaEngine.pool(mode) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF06070A))
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White) }
                    Column {
                        Text("Gacha Font & Hiệu Ứng Tên", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                        Text("Mythic 0.75% · Legend 3.25% · Epic 13.5%", color = OledColors.TextSecondary, fontSize = 11.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CurrencyBadgePill("🎟 ${eco.gachaTickets}", Color(0xFFC084FC))
                    CurrencyBadgePill("💎 ${eco.gems}", Color(0xFF38BDF8))
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "gacha_head") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF1F1235), Color(0xFF0B0E17))))
                            .border(1.dp, Color(0x66C084FC), RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                NameGachaBannerMode.ALL to "Tất cả (28)",
                                NameGachaBannerMode.FX to "Hiệu ứng (15)",
                                NameGachaBannerMode.FONT to "Font Tên (13)",
                            ).forEach { (m, lb) ->
                                val sel = mode == m
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (sel) Color.White else Color.White.copy(alpha = 0.08f))
                                        .clickable { mode = m }
                                        .padding(horizontal = 11.dp, vertical = 5.dp),
                                ) {
                                    Text(lb, color = if (sel) Color.Black else Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            "Pity Thần Thoại: ${eco.gachaNamePityMythic}/${NameStyleGachaEngine.PITY_MYTHIC_MAX} · Huyền Thoại: ${eco.gachaNamePityLegend}/${NameStyleGachaEngine.PITY_LEGENDARY_MAX}",
                            color = Color(0xFFE9D5FF), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold,
                        )
                        StyledProfileName(
                            text = library.profile.name,
                            effect = NameEffect.GACHA_FX_PRISM_NOVA,
                            fontSize = 24.sp,
                            font = NameFont.GACHA_FONT_SOVEREIGN,
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (eco.gachaTickets > 0) {
                                Button(
                                    onClick = {
                                        val out = onPull(1, mode, true)
                                        if (out.success) lastResults = out.results
                                        else Toast.makeText(ctx, out.error ?: "Lỗi", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC084FC), contentColor = Color.Black),
                                ) { Text("🎟 ×1 Vé", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                            }
                            Button(
                                onClick = {
                                    val out = onPull(1, mode, false)
                                    if (out.success) lastResults = out.results
                                    else Toast.makeText(ctx, out.error ?: "Chưa đủ Gem", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = OledColors.SurfaceElevated, contentColor = Color.White),
                            ) { Text("×1 (${NameStyleGachaEngine.SINGLE_COST})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                            Button(
                                onClick = {
                                    val out = onPull(10, mode, false)
                                    if (out.success) lastResults = out.results
                                    else Toast.makeText(ctx, out.error ?: "Chưa đủ Gem", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1.2f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                            ) { Text("×10 (${NameStyleGachaEngine.TEN_COST})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                        }
                    }
                }

                if (lastResults.isNotEmpty()) {
                    item(key = "gacha_res_title") {
                        Text("Kết quả vừa quay", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    items(lastResults.size, key = { "res_$it" }) { idx ->
                        val r = lastResults[idx]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(OledColors.Surface)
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
                                Text(r.entry.labelVi, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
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
                    Text("Danh sách bể Gacha (${pool.size} món)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                items(pool, key = { it.id }) { entry ->
                    val owned = if (entry.isFont) entry.id in eco.ownedNameFonts else entry.id in eco.ownedNameEffects
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(13.dp))
                            .background(OledColors.Surface)
                            .border(1.dp, Color(entry.rarity.colorHex).copy(alpha = if (owned) 0.55f else 0.22f), RoundedCornerShape(13.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${entry.rarity.label(lang)} · ${if (entry.isFont) "Font Tên" else "Hiệu ứng Tên"}", color = Color(entry.rarity.colorHex), fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
    }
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

package com.tecymisut.player.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import com.tecymisut.player.model.AvatarFrame
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

private const val TAU = (2.0 * PI).toFloat()
private const val REF_R = 68f

/**
 * 10 Khung Avatar PEAK 3D Z-Depth (Vẽ tách 2 lớp: Back phía sau avatar + Front phía trước avatar).
 * Hệ tọa độ chuẩn hóa 320x320 (R_avatar = 68 => innerAvatarScale = 0.629f trên khung 1.48x).
 * Mọi chu kỳ dùng bội số nguyên của 2*PI theo phase [0..1) để lặp 60fps liền mạch tuyệt đối.
 */
@Composable
fun PeakFrameBackLayer(
    frame: AvatarFrame,
    phase: Float,
    lowSpec: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!frame.isPeak) return
    val p = if (lowSpec) 0.12f else phase
    Canvas(modifier = modifier) {
        val s = size.minDimension / 320f
        if (s <= 0.05f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (frame) {
            AvatarFrame.PEAK_SOLAR_SERAPH -> drawSolarSeraphBack(cx, cy, s, p)
            AvatarFrame.PEAK_ABYSSAL_VOLT -> drawAbyssalVoltBack(cx, cy, s, p)
            AvatarFrame.PEAK_KINTSUGI_INK -> drawKintsugiBack(cx, cy, s, p)
            AvatarFrame.PEAK_LYCORIS_BLOOD -> drawLycorisBack(cx, cy, s, p)
            AvatarFrame.PEAK_AZUR_DRAGON -> drawAzurDragonBack(cx, cy, s, p)
            AvatarFrame.PEAK_CYBER_MECHA -> drawCyberMechaBack(cx, cy, s, p)
            AvatarFrame.PEAK_MIDNIGHT_MOTH -> drawMidnightMothBack(cx, cy, s, p)
            AvatarFrame.PEAK_GOTHIC_ROSE -> drawGothicRoseBack(cx, cy, s, p)
            AvatarFrame.PEAK_NEON_NEKO_3D -> drawNeonNekoBack(cx, cy, s, p)
            AvatarFrame.PEAK_CHRONO_CLOCK -> drawChronoClockBack(cx, cy, s, p)
            AvatarFrame.XMAS_2026_FROST_CROWN -> drawXmasFrostCrownBack(cx, cy, s, p)
            AvatarFrame.XMAS_2026_AURORA_WREATH -> drawXmasAuroraWreathBack(cx, cy, s, p)
            AvatarFrame.XMAS_2026_CANDY_BELL -> drawXmasCandyBellBack(cx, cy, s, p)
            AvatarFrame.XMAS_2026_SNOW_GLOBE -> drawXmasSnowGlobeBack(cx, cy, s, p)
            AvatarFrame.TET_2027_IMPERIAL_DRAGON -> drawTetDragonBack(cx, cy, s, p)
            AvatarFrame.TET_2027_APRICOT_BLOSSOM -> drawTetApricotBack(cx, cy, s, p)
            AvatarFrame.TET_2027_PEACH_LANTERN -> drawTetLanternBack(cx, cy, s, p)
            AvatarFrame.TET_2027_LUCKY_ENVELOPE -> drawTetEnvelopeBack(cx, cy, s, p)
            else -> Unit
        }
    }
}

@Composable
fun PeakFrameFrontLayer(
    frame: AvatarFrame,
    phase: Float,
    lowSpec: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!frame.isPeak) return
    val p = if (lowSpec) 0.12f else phase
    val hankoPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FFFBEB")
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
    }
    Canvas(modifier = modifier) {
        val s = size.minDimension / 320f
        if (s <= 0.05f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (frame) {
            AvatarFrame.PEAK_SOLAR_SERAPH -> drawSolarSeraphFront(cx, cy, s, p)
            AvatarFrame.PEAK_ABYSSAL_VOLT -> drawAbyssalVoltFront(cx, cy, s, p)
            AvatarFrame.PEAK_KINTSUGI_INK -> drawKintsugiFront(cx, cy, s, p, hankoPaint)
            AvatarFrame.PEAK_LYCORIS_BLOOD -> drawLycorisFront(cx, cy, s, p)
            AvatarFrame.PEAK_AZUR_DRAGON -> drawAzurDragonFront(cx, cy, s, p)
            AvatarFrame.PEAK_CYBER_MECHA -> drawCyberMechaFront(cx, cy, s, p)
            AvatarFrame.PEAK_MIDNIGHT_MOTH -> drawMidnightMothFront(cx, cy, s, p)
            AvatarFrame.PEAK_GOTHIC_ROSE -> drawGothicRoseFront(cx, cy, s, p)
            AvatarFrame.PEAK_NEON_NEKO_3D -> drawNeonNekoFront(cx, cy, s, p)
            AvatarFrame.PEAK_CHRONO_CLOCK -> drawChronoClockFront(cx, cy, s, p)
            AvatarFrame.XMAS_2026_FROST_CROWN -> drawXmasFrostCrownFront(cx, cy, s, p)
            AvatarFrame.XMAS_2026_AURORA_WREATH -> drawXmasAuroraWreathFront(cx, cy, s, p)
            AvatarFrame.XMAS_2026_CANDY_BELL -> drawXmasCandyBellFront(cx, cy, s, p)
            AvatarFrame.XMAS_2026_SNOW_GLOBE -> drawXmasSnowGlobeFront(cx, cy, s, p)
            AvatarFrame.TET_2027_IMPERIAL_DRAGON -> drawTetDragonFront(cx, cy, s, p)
            AvatarFrame.TET_2027_APRICOT_BLOSSOM -> drawTetApricotFront(cx, cy, s, p)
            AvatarFrame.TET_2027_PEACH_LANTERN -> drawTetLanternFront(cx, cy, s, p)
            AvatarFrame.TET_2027_LUCKY_ENVELOPE -> drawTetEnvelopeFront(cx, cy, s, p)
            else -> Unit
        }
    }
}

// =========================================================================
// Shared vector primitives
// =========================================================================
private fun DrawScope.drawStar4(x: Float, y: Float, r: Float, color: Color) {
    val ir = r * 0.28f
    val path = Path().apply {
        moveTo(x, y - r)
        lineTo(x + ir, y - ir)
        lineTo(x + r, y)
        lineTo(x + ir, y + ir)
        lineTo(x, y + r)
        lineTo(x - ir, y + ir)
        lineTo(x - r, y)
        lineTo(x - ir, y - ir)
        close()
    }
    drawPath(path, color = color)
}

private fun makeFractalBolt(
    x1: Float, y1: Float, x2: Float, y2: Float,
    disp: Float, seedInit: Int,
): List<Offset> {
    var seed = if (seedInit == 0) 1337 else abs(seedInit)
    fun nextRand(): Float {
        seed = ((seed.toLong() * 16807L) % 2147483647L).toInt()
        return (seed - 1).toFloat() / 2147483646f
    }
    var pts = mutableListOf(Offset(x1, y1), Offset(x2, y2))
    var d = disp
    repeat(4) {
        val next = ArrayList<Offset>(pts.size * 2)
        next.add(pts[0])
        for (i in 0 until pts.size - 1) {
            val a = pts[i]
            val b = pts[i + 1]
            val mx = (a.x + b.x) * 0.5f
            val my = (a.y + b.y) * 0.5f
            val dx = b.x - a.x
            val dy = b.y - a.y
            val len = hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
            val off = (nextRand() - 0.5f) * 2f * d
            next.add(Offset(mx - (dy / len) * off, my + (dx / len) * off))
            next.add(b)
        }
        pts = next
        d *= 0.54f
    }
    return pts
}

private fun DrawScope.strokeLightning(pts: List<Offset>, col: Color, w: Float) {
    if (pts.size < 2) return
    val path = Path().apply {
        moveTo(pts[0].x, pts[0].y)
        for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
    }
    drawPath(
        path = path,
        color = col.copy(alpha = 0.34f),
        style = Stroke(width = w * 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Miter),
        blendMode = BlendMode.Plus,
    )
    drawPath(
        path = path,
        color = Color.White.copy(alpha = 0.96f),
        style = Stroke(width = w, cap = StrokeCap.Round, join = StrokeJoin.Miter),
        blendMode = BlendMode.Plus,
    )
}

private fun DrawScope.drawAvatarSpecRim(cx: Float, cy: Float, s: Float, color: Color, width: Float = 2.2f) {
    drawCircle(
        color = color,
        radius = REF_R * s,
        center = Offset(cx, cy),
        style = Stroke(width = width * s),
    )
}

// =========================================================================
// 1. SOLAR SERAPHIM — Articulated 6-Feather Wings + 3D Astrolabe + Halo
// =========================================================================
private fun DrawScope.drawSeraphWing(cx: Float, cy: Float, s: Float, side: Float, flap: Float) {
    val feathers = arrayOf(
        floatArrayOf(102f, 18f, -35.5f, -22f),
        floatArrayOf(112f, 19f, -20.6f, -10f),
        floatArrayOf(104f, 17f, -5.7f, 4f),
        floatArrayOf(90f, 15f, 9.2f, 16f),
        floatArrayOf(74f, 13f, 24.1f, 26f),
        floatArrayOf(56f, 11f, 39.0f, 34f),
    )
    translate(cx, cy) {
        scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
            translate(46f * s, 6f * s) {
                rotate(-10.3f + flap * 9.2f, pivot = Offset.Zero) {
                    feathers.forEachIndexed { idx, f ->
                        val len = f[0] * s
                        val w = f[1] * s
                        val deg = f[2] + flap * (2.3f + idx * 0.85f)
                        val fy = f[3] * s
                        translate(0f, fy) {
                            rotate(deg, pivot = Offset.Zero) {
                                val path = Path().apply {
                                    moveTo(0f, 0f)
                                    cubicTo(len * 0.35f, -w, len * 0.78f, -w * 0.65f, len, 0f)
                                    cubicTo(len * 0.72f, w * 0.55f, len * 0.32f, w * 0.72f, 0f, 0f)
                                    close()
                                }
                                drawPath(
                                    path = path,
                                    brush = Brush.linearGradient(
                                        0f to Color(0xFF92400E),
                                        0.28f to Color(0xFFF59E0B),
                                        0.72f to Color(0xFFFEF08A),
                                        1f to Color.White,
                                        start = Offset.Zero,
                                        end = Offset(len, 0f),
                                    ),
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.85f),
                                    start = Offset(4f * s, 0f),
                                    end = Offset(len * 0.88f, 0f),
                                    strokeWidth = 1.1f * s,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSeraphAstrolabe(cx: Float, cy: Float, s: Float, p: Float, backPass: Boolean) {
    val rx = 128f * s
    val ry = 38f * s
    translate(cx, cy) {
        rotate(-19.5f, pivot = Offset.Zero) {
            drawArc(
                color = if (backPass) Color(0x8CF59E0B) else Color(0xFFFEF08A),
                startAngle = if (backPass) 180f else 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(-rx, -ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = (if (backPass) 3.2f else 4.6f) * s, cap = StrokeCap.Round),
            )
            if (!backPass) {
                drawArc(
                    color = Color.White.copy(alpha = 0.75f),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(-rx, -ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 1.6f * s, cap = StrokeCap.Round),
                )
            }
            for (i in 0 until 16) {
                val ang = (i / 16f + p) * TAU
                val norm = ((ang % TAU) + TAU) % TAU
                val isBack = norm >= PI.toFloat()
                if (isBack != backPass) continue
                val x = cos(ang) * rx
                val y = sin(ang) * ry
                val rad = (if (i % 4 == 0) 5.0f else 2.2f) * s
                drawCircle(
                    color = if (i % 4 == 0) Color.White else Color(0xFFFDE047),
                    radius = rad,
                    center = Offset(x, y),
                )
            }
        }
    }
}

private fun DrawScope.drawSolarSeraphBack(cx: Float, cy: Float, s: Float, p: Float) {
    val energy = sin(p * 2f * TAU).coerceAtLeast(0f).pow(3)
    val flap = sin(p * 2f * TAU) * (0.55f + energy * 0.35f)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFFEF08A).copy(alpha = 0.34f + energy * 0.22f),
            0.55f to Color(0xFFF59E0B).copy(alpha = 0.18f),
            1f to Color.Transparent,
            center = Offset(cx, cy - 4f * s),
            radius = 148f * s,
        ),
        radius = 148f * s,
        center = Offset(cx, cy),
    )
    drawSeraphWing(cx, cy, s, -1f, flap)
    drawSeraphWing(cx, cy, s, 1f, flap)
    drawSeraphAstrolabe(cx, cy, s, p, backPass = true)
    // Angelic Halo above
    val hy = cy - (REF_R + 26f) * s + sin(p * 2f * TAU) * 4f * s
    val hrx = 52f * s
    val hry = 13f * s
    drawOval(
        color = Color(0x80FACC15),
        topLeft = Offset(cx - hrx, hy - hry),
        size = Size(hrx * 2f, hry * 2f),
        style = Stroke(width = 8f * s),
    )
    drawOval(
        color = Color(0xFFFFFBEB),
        topLeft = Offset(cx - hrx, hy - hry),
        size = Size(hrx * 2f, hry * 2f),
        style = Stroke(width = 3.8f * s),
    )
    val diamond = Path().apply {
        moveTo(cx, hy - 18f * s)
        lineTo(cx + 7f * s, hy - 8f * s)
        lineTo(cx, hy + 2f * s)
        lineTo(cx - 7f * s, hy - 8f * s)
        close()
    }
    drawPath(diamond, color = Color.White)
}

private fun DrawScope.drawSolarSeraphFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xD9FEF08A))
    drawSeraphAstrolabe(cx, cy, s, p, backPass = false)
    for (i in 0 until 14) {
        val life = (p * 2f + i / 14f) % 1f
        val yy = cy + (95f - life * 210f) * s
        val xx = cx + (sin(i * 7.3f) * 92f + sin(p * TAU * 2f + i) * 12f) * s
        val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        drawCircle(
            color = Color(0xFFFEF08A).copy(alpha = a * 0.9f),
            radius = (1.6f + (i % 3) * 1.0f) * s,
            center = Offset(xx, yy),
            blendMode = BlendMode.Plus,
        )
    }
}

// =========================================================================
// 2. ABYSSAL VOLT — 16fps Sakuga Fractal Lightning + Obsidian Oni Horns
// =========================================================================
private fun DrawScope.drawOniHorn(cx: Float, cy: Float, s: Float, side: Float) {
    translate(cx, cy) {
        scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
            translate(42f * s, -52f * s) {
                val path = Path().apply {
                    moveTo(-6f * s, 18f * s)
                    cubicTo(22f * s, 8f * s, 44f * s, -22f * s, 34f * s, -56f * s)
                    cubicTo(22f * s, -32f * s, 6f * s, -12f * s, -16f * s, 4f * s)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(
                        0f to Color(0xFF09090B),
                        0.45f to Color(0xFF1E1B4B),
                        0.82f to Color(0xFF06B6D4),
                        1f to Color(0xFFECFEFF),
                        start = Offset(0f, 12f * s),
                        end = Offset(42f * s, -56f * s),
                    ),
                )
                drawPath(path, color = Color(0xFF67E8F9), style = Stroke(width = 1.4f * s))
            }
        }
    }
}

private fun DrawScope.drawAbyssalVoltBack(cx: Float, cy: Float, s: Float, p: Float) {
    val energy = sin(p * 3f * TAU).coerceAtLeast(0f).pow(3)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFF8B5CF6).copy(alpha = 0.28f + energy * 0.28f),
            0.55f to Color(0xFF06B6D4).copy(alpha = 0.22f + energy * 0.20f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 146f * s,
        ),
        radius = 146f * s,
        center = Offset(cx, cy),
    )
    drawOniHorn(cx, cy, s, -1f)
    drawOniHorn(cx, cy, s, 1f)
    // 6 levitating dark crystal shards
    for (i in 0 until 6) {
        val ang = (i / 6f + p) * TAU
        val rr = (REF_R + 32f + sin(p * 2f * TAU + i * 2f) * 6f + energy * 8f) * s
        val px = cx + cos(ang) * rr
        val py = cy + sin(ang) * rr
        translate(px, py) {
            rotate(ang * 180f / PI.toFloat() + 28f, pivot = Offset.Zero) {
                val shard = Path().apply {
                    moveTo(0f, -10f * s)
                    lineTo(5f * s, 0f)
                    lineTo(0f, 10f * s)
                    lineTo(-5f * s, 0f)
                    close()
                }
                drawPath(shard, color = Color(0xFF0F172A))
                drawPath(
                    shard,
                    color = if (i % 2 == 1) Color(0xFF38F9FF) else Color(0xFFC084FC),
                    style = Stroke(width = 1.6f * s),
                )
            }
        }
    }
    if (energy > 0.15f) {
        drawCircle(
            color = Color(0xFFFF2878).copy(alpha = energy * 0.55f),
            radius = (REF_R + 7f) * s,
            center = Offset(cx - 3.5f * energy * s, cy),
            style = Stroke(width = 3f * s),
            blendMode = BlendMode.Plus,
        )
        drawCircle(
            color = Color(0xFF38F9FF).copy(alpha = energy * 0.7f),
            radius = (REF_R + 7f) * s,
            center = Offset(cx + 3.5f * energy * s, cy),
            style = Stroke(width = 3f * s),
            blendMode = BlendMode.Plus,
        )
    }
}

private fun DrawScope.drawAbyssalVoltFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF38F9FF))
    val energy = sin(p * 3f * TAU).coerceAtLeast(0f).pow(3)
    // Authentic stepped 16fps anime sakuga lightning cadence (64 snaps per 4.2s loop)
    val snapTick = floor(p * 64f).toInt()
    val arcCount = if (energy > 0.35f) 5 else 3
    for (k in 0 until arcCount) {
        val a1 = ((snapTick * 1.7f + k * 2.1f) % TAU)
        val a2 = a1 + 1.15f + (k % 2) * 0.55f
        val r1 = (REF_R + 4f) * s
        val r2 = (REF_R + 24f + (k % 2) * 14f) * s
        val pts = makeFractalBolt(
            cx + cos(a1) * r1, cy + sin(a1) * r1,
            cx + cos(a2) * r2, cy + sin(a2) * r2,
            (18f + energy * 12f) * s,
            (snapTick + 1) * 97 + k * 313,
        )
        strokeLightning(pts, if (k % 2 == 0) Color(0xFF38F9FF) else Color(0xFFC084FC), (1.8f + energy * 1.0f) * s)
        val mid = pts[pts.size / 2]
        val branch = makeFractalBolt(
            mid.x, mid.y,
            mid.x + cos(a2 + 0.5f) * 32f * s, mid.y + sin(a2 + 0.5f) * 32f * s,
            10f * s,
            (snapTick + 5) * 53 + k * 71,
        )
        strokeLightning(branch, Color(0xFF67E8F9), 1.1f * s)
    }
}

// =========================================================================
// 3. KINTSUGI INK — Sumi-e Brush + 24K Gold Leaf + Swaying Crimson Seal
// =========================================================================
private fun DrawScope.drawKintsugiBack(cx: Float, cy: Float, s: Float, p: Float) {
    val pulse = 0.5f + 0.5f * sin(p * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFF5D08A).copy(alpha = 0.22f + pulse * 0.14f),
            0.6f to Color(0x1AB45309),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 142f * s,
        ),
        radius = 142f * s,
        center = Offset(cx, cy),
    )
}

private fun DrawScope.drawKintsugiFront(cx: Float, cy: Float, s: Float, p: Float, hankoPaint: Paint) {
    drawAvatarSpecRim(cx, cy, s, Color(0xA8F5D08A))
    val brushRotDeg = p * 360f
    // Tapered Sumi-e brushstrokes + 24K gold leaf vein
    val strokes = arrayOf(0f to 200f, 192f to 132f)
    for ((offDeg, sweepTotal) in strokes) {
        val segs = 32
        for (i in 0 until segs) {
            val f = i.toFloat() / segs
            val startDeg = brushRotDeg + offDeg + f * sweepTotal
            val stepDeg = (1.35f / segs) * sweepTotal
            val taper = sin(f * PI.toFloat())
            val w = taper * (if (offDeg == 0f) 21f else 17f)
            if (w < 1f) continue
            val rr = (REF_R + 12f + sin(f * PI.toFloat() * 3f) * 3.5f) * s
            drawArc(
                color = Color(0xFF09090B),
                startAngle = startDeg,
                sweepAngle = stepDeg,
                useCenter = false,
                topLeft = Offset(cx - rr, cy - rr),
                size = Size(rr * 2f, rr * 2f),
                style = Stroke(width = (w + 3f) * s, cap = StrokeCap.Round),
            )
            val shine = 0.55f + 0.45f * sin(f * 10f - p * 2f * TAU)
            val veinR = rr + sin(f * 14f) * 2.2f * s
            drawArc(
                color = Color(0xFFFDE084).copy(alpha = (taper * (0.65f + shine * 0.35f)).coerceIn(0f, 1f)),
                startAngle = startDeg,
                sweepAngle = stepDeg,
                useCenter = false,
                topLeft = Offset(cx - veinR, cy - veinR),
                size = Size(veinR * 2f, veinR * 2f),
                style = Stroke(width = (w * 0.24f).coerceAtLeast(1.2f) * s, cap = StrokeCap.Round),
            )
        }
    }
    // Shimmering 24K gold flakes
    for (i in 0 until 14) {
        val ang = (i / 14f - p) * TAU
        val rr = (REF_R + 12f + (i % 5) * 9f + sin(p * 2f * TAU + i * 1.4f) * 4f) * s
        val fx = cx + cos(ang) * rr
        val fy = cy + sin(ang) * rr
        val glint = abs(sin(p * 2f * TAU + i * 1.4f)).pow(3)
        val sz = (2.2f + (i % 3) * 1.5f) * s
        translate(fx, fy) {
            rotate(p * 360f + i * 25f, pivot = Offset.Zero) {
                drawRect(
                    color = if (glint > 0.7f) Color.White else Color(0xFFFBBF24).copy(alpha = 0.48f + glint * 0.52f),
                    topLeft = Offset(-sz, -sz * 0.45f),
                    size = Size(sz * 2f, sz * 0.9f),
                )
            }
        }
    }
    // Swaying Crimson Japanese Hanko Seal at bottom-left
    val sx = cx - REF_R * 0.82f * s
    val sy = cy + REF_R * 0.76f * s
    val swayDeg = sin(p * 2f * TAU) * 8.5f
    translate(sx, sy) {
        rotate(swayDeg, pivot = Offset.Zero) {
            drawLine(Color(0xFFEF4444), Offset(0f, -14f * s), Offset.Zero, strokeWidth = 2f * s)
            drawRoundRect(
                color = Color(0xFFDC2626),
                topLeft = Offset(-13f * s, 0f),
                size = Size(26f * s, 26f * s),
                cornerRadius = CornerRadius(5f * s, 5f * s),
            )
            drawRect(
                color = Color(0xFFFEF08A),
                topLeft = Offset(-9.5f * s, 3.5f * s),
                size = Size(19f * s, 19f * s),
                style = Stroke(width = 1.3f * s),
            )
            hankoPaint.textSize = 13.5f * s
            drawContext.canvas.nativeCanvas.drawText("音", 0f, 17.5f * s, hankoPaint)
            for (dx in floatArrayOf(-3f, 0f, 3f)) {
                val tassel = Path().apply {
                    moveTo(dx * 0.6f * s, 26f * s)
                    quadraticTo((dx + sin(p * 2f * TAU + dx) * 3f) * s, 36f * s, dx * 1.4f * s, 44f * s)
                }
                drawPath(tassel, color = Color(0xFFF87171), style = Stroke(width = 1.6f * s, cap = StrokeCap.Round))
            }
        }
    }
}

// =========================================================================
// 4. BLOOD LYCORIS — Blood Crescent Moon + Sculpted Spider Lily + Sweeping Stamens
// =========================================================================
private fun DrawScope.drawSpiderLilyFlower(x: Float, y: Float, s: Float, scaleF: Float, rotDeg: Float) {
    translate(x, y) {
        rotate(rotDeg, pivot = Offset.Zero) {
            for (i in 0 until 7) {
                rotate(i * (360f / 7f), pivot = Offset.Zero) {
                    val len = 34f * s * scaleF
                    val w = 7.5f * s * scaleF
                    val petal = Path().apply {
                        moveTo(0f, 0f)
                        cubicTo(len * 0.35f, -w, len * 0.78f, -w * 0.9f, len, -w * 0.25f)
                        cubicTo(len * 0.72f, w * 0.35f, len * 0.32f, w * 0.45f, 0f, 0f)
                        close()
                    }
                    drawPath(
                        petal,
                        brush = Brush.linearGradient(
                            0f to Color(0xFF7F1D1D),
                            0.45f to Color(0xFFDC2626),
                            0.85f to Color(0xFFFF4D6D),
                            1f to Color(0xFFFECDD3),
                            start = Offset.Zero,
                            end = Offset(len, 0f),
                        ),
                    )
                }
            }
            drawCircle(color = Color(0xFFFDE047), radius = 4.2f * s * scaleF, center = Offset.Zero)
        }
    }
}

private fun DrawScope.drawLycorisBack(cx: Float, cy: Float, s: Float, p: Float) {
    val pulse = 0.5f + 0.5f * sin(p * 2f * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFDC2626).copy(alpha = 0.30f + pulse * 0.16f),
            0.6f to Color(0xFF7F1D1D).copy(alpha = 0.14f),
            1f to Color.Transparent,
            center = Offset(cx - 20f * s, cy - 20f * s),
            radius = 148f * s,
        ),
        radius = 148f * s,
        center = Offset(cx, cy),
    )
    // Glowing Blood Crescent Moon rising top-left
    val mx = cx - 44f * s
    val my = cy - 52f * s
    val mr = 54f * s
    val moon = Path().apply {
        moveTo(mx + mr * 0.45f, my - mr * 0.88f)
        cubicTo(mx - mr * 0.85f, my - mr * 0.75f, mx - mr * 0.95f, my + mr * 0.72f, mx + mr * 0.45f, my + mr * 0.88f)
        cubicTo(mx - mr * 0.32f, my + mr * 0.52f, mx - mr * 0.32f, my - mr * 0.52f, mx + mr * 0.45f, my - mr * 0.88f)
        close()
    }
    drawPath(
        moon,
        brush = Brush.linearGradient(
            0f to Color(0xFFFCA5A5),
            0.45f to Color(0xFFEF4444),
            1f to Color(0xFF7F1D1D),
            start = Offset(mx - mr, my - mr),
            end = Offset(mx + mr, my + mr),
        ),
    )
    // Sculpted crimson Spider Lilies bursting behind top-right & bottom-left
    val sway = sin(p * TAU) * 5f
    drawSpiderLilyFlower(cx + 68f * s, cy - 54f * s, s, 1.05f, 18f + sway)
    drawSpiderLilyFlower(cx - 64f * s, cy + 56f * s, s, 1.15f, -24f - sway)
}

private fun DrawScope.drawLycorisFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xD9EF4444))
    // Long arching gossamer Lycoris stamens sweeping across rim foreground
    val sway = sin(p * 2f * TAU) * 7f * s
    for (k in 0 until 6) {
        val fromLeft = k < 3
        val idx = k % 3
        val sx = cx + (if (fromLeft) -66f else 68f) * s
        val sy = cy + (if (fromLeft) 56f else -54f) * s
        val ex = cx + (if (fromLeft) 18f + idx * 18f else -10f - idx * 18f) * s + sway * (idx + 1) * 0.25f
        val ey = cy + (if (fromLeft) 72f - idx * 16f else -68f + idx * 18f) * s
        val cpx = (sx + ex) * 0.5f + (if (fromLeft) -16f else 16f) * s
        val cpy = (sy + ey) * 0.5f + (if (fromLeft) 26f else -26f) * s
        val stamen = Path().apply {
            moveTo(sx, sy)
            quadraticTo(cpx, cpy, ex, ey)
        }
        drawPath(stamen, color = Color(0xFFFCA5A5).copy(alpha = 0.85f), style = Stroke(width = 1.6f * s, cap = StrokeCap.Round))
        drawCircle(color = Color(0xFFFEF08A), radius = 3.0f * s, center = Offset(ex, ey), blendMode = BlendMode.Plus)
    }
    // Foreground crimson petals drifting across
    for (i in 0 until 10) {
        val life = (p + i / 10f) % 1f
        val px = cx + (90f - life * 190f) * s
        val py = cy + (-70f + life * 155f + sin(p * 2f * TAU + i * 1.7f) * 16f) * s
        val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        translate(px, py) {
            rotate(p * 360f + i * 36f, pivot = Offset.Zero) {
                val pth = Path().apply {
                    moveTo(-7f * s, 0f)
                    quadraticTo(0f, -4f * s, 7f * s, 0f)
                    quadraticTo(0f, 3.5f * s, -7f * s, 0f)
                    close()
                }
                drawPath(pth, color = Color(0xFFFF3355).copy(alpha = a * 0.92f))
            }
        }
    }
}

// =========================================================================
// 5. AZURE INK DRAGON — Jade-Gold Serpentine Dragon + Clouds + Orbiting Pearl
// =========================================================================
private fun DrawScope.drawAzurDragonBack(cx: Float, cy: Float, s: Float, p: Float) {
    val wave = sin(p * 2f * TAU) * 5f * s
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFF2DD4BF).copy(alpha = 0.28f),
            0.55f to Color(0xFF0F766E).copy(alpha = 0.16f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 148f * s,
        ),
        radius = 148f * s,
        center = Offset(cx, cy),
    )
    // Upper serpentine dragon coil wrapping behind top-left to top-right
    val coil = Path().apply {
        moveTo(cx - 105f * s, cy + 12f * s + wave)
        cubicTo(cx - 110f * s, cy - 88f * s, cx - 22f * s, cy - 118f * s - wave, cx + 48f * s, cy - 86f * s)
        cubicTo(cx + 102f * s, cy - 62f * s + wave, cx + 112f * s, cy + 18f * s, cx + 76f * s, cy + 56f * s)
    }
    drawPath(coil, color = Color(0xFF064E3B), style = Stroke(width = 24f * s, cap = StrokeCap.Round))
    drawPath(
        coil,
        brush = Brush.linearGradient(
            0f to Color(0xFF0D9488),
            0.5f to Color(0xFF2DD4BF),
            1f to Color(0xFF99F6E4),
            start = Offset(cx - 110f * s, cy - 100f * s),
            end = Offset(cx + 110f * s, cy + 60f * s),
        ),
        style = Stroke(width = 16f * s, cap = StrokeCap.Round),
    )
    // Golden dorsal ridge spikes along coil
    for (i in 0 until 8) {
        val deg = 195f + i * 22f
        val rad = deg * PI.toFloat() / 180f
        val rr = (REF_R + 34f) * s
        val bx = cx + cos(rad) * rr
        val by = cy + sin(rad) * rr
        val tx = cx + cos(rad) * (rr + 16f * s)
        val ty = cy + sin(rad) * (rr + 16f * s)
        drawLine(Color(0xFFFDE047), Offset(bx, by), Offset(tx, ty), strokeWidth = 3.2f * s, cap = StrokeCap.Round)
    }
    // Stylized Eastern Ink Clouds
    for (cOff in arrayOf(Offset(-76f, -54f), Offset(78f, -46f), Offset(-66f, 64f))) {
        val x = cx + cOff.x * s + sin(p * TAU + cOff.x) * 4f * s
        val y = cy + cOff.y * s
        drawOval(color = Color(0x3899F6E4), topLeft = Offset(x - 24f * s, y - 9f * s), size = Size(48f * s, 18f * s))
    }
}

private fun DrawScope.drawAzurDragonFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xD92DD4BF))
    // Sculpted Dragon Head surging across bottom-right foreground!
    val bob = sin(p * 2f * TAU) * 3.5f * s
    val hx = cx + 52f * s
    val hy = cy + 56f * s + bob
    translate(hx, hy) {
        rotate(-24f + sin(p * TAU) * 4f, pivot = Offset.Zero) {
            // Horned crown
            drawLine(Color(0xFFFDE047), Offset(8f * s, -8f * s), Offset(28f * s, -28f * s), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
            drawLine(Color(0xFFFDE047), Offset(14f * s, -4f * s), Offset(34f * s, -16f * s), strokeWidth = 2.6f * s, cap = StrokeCap.Round)
            // Snout silhouette
            val head = Path().apply {
                moveTo(-26f * s, 2f * s)
                cubicTo(-16f * s, -14f * s, 14f * s, -14f * s, 24f * s, -2f * s)
                cubicTo(14f * s, 12f * s, -10f * s, 14f * s, -26f * s, 2f * s)
                close()
            }
            drawPath(
                head,
                brush = Brush.linearGradient(
                    0f to Color(0xFF99F6E4),
                    0.5f to Color(0xFF14B8A6),
                    1f to Color(0xFF064E3B),
                    start = Offset(-26f * s, 0f),
                    end = Offset(24f * s, 0f),
                ),
            )
            drawPath(head, color = Color(0xFFFDE047), style = Stroke(width = 1.6f * s))
            // Glowing golden eye
            drawCircle(Color(0xFFFEF08A), radius = 3.2f * s, center = Offset(-4f * s, -3f * s))
            // Flowing golden whiskers
            for (wy in floatArrayOf(-1f, 1f)) {
                val whisk = Path().apply {
                    moveTo(-22f * s, wy * 3f * s)
                    cubicTo(-42f * s, wy * 16f * s + bob, -56f * s, -wy * 12f * s, -74f * s, wy * 8f * s - bob)
                }
                drawPath(whisk, color = Color(0xFFFDE047), style = Stroke(width = 2.0f * s, cap = StrokeCap.Round))
            }
        }
    }
    // Orbiting Luminous Dragon Pearl (龍珠) circling across bottom arc
    val pearlAng = p * TAU
    val px = cx + cos(pearlAng) * (REF_R + 20f) * s
    val py = cy + sin(pearlAng) * (REF_R + 20f) * s
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color.White,
            0.35f to Color(0xFFFEF08A),
            0.7f to Color(0xFF2DD4BF).copy(alpha = 0.6f),
            1f to Color.Transparent,
            center = Offset(px, py),
            radius = 16f * s,
        ),
        radius = 16f * s,
        center = Offset(px, py),
        blendMode = BlendMode.Plus,
    )
}

// =========================================================================
// 6. CYBER MECHA — Sculpted Gold V-Fin + Twin Thruster Wings + HUD Brackets
// =========================================================================
private fun DrawScope.drawMechaThrusterWing(cx: Float, cy: Float, s: Float, side: Float, thrust: Float) {
    translate(cx, cy) {
        scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
            // Upper armor wing blade
            val w1 = Path().apply {
                moveTo(52f * s, -22f * s)
                lineTo(136f * s, -78f * s)
                lineTo(144f * s, -54f * s)
                lineTo(84f * s, -2f * s)
                close()
            }
            drawPath(
                w1,
                brush = Brush.linearGradient(
                    0f to Color(0xFFCBD5E1),
                    0.5f to Color(0xFFF8FAFC),
                    1f to Color(0xFF38BDF8),
                    start = Offset(52f * s, -22f * s),
                    end = Offset(144f * s, -78f * s),
                ),
            )
            drawPath(w1, color = Color(0xFF0F172A), style = Stroke(width = 1.6f * s))
            // Lower sapphire thruster stabilizer
            val w2 = Path().apply {
                moveTo(58f * s, 8f * s)
                lineTo(132f * s, 26f * s)
                lineTo(118f * s, 46f * s)
                lineTo(56f * s, 28f * s)
                close()
            }
            drawPath(w2, color = Color(0xFF1E3A8A))
            drawPath(w2, color = Color(0xFF38F9FF), style = Stroke(width = 1.5f * s))
            // Plasma jet flare
            val jetLen = (26f + thrust * 20f) * s
            val jet = Path().apply {
                moveTo(90f * s, 32f * s)
                lineTo(90f * s + jetLen * 0.55f, 32f * s + jetLen)
                lineTo(74f * s, 30f * s)
                close()
            }
            drawPath(jet, color = Color(0xFF38F9FF).copy(alpha = 0.72f), blendMode = BlendMode.Plus)
        }
    }
}

private fun DrawScope.drawCyberMechaBack(cx: Float, cy: Float, s: Float, p: Float) {
    val thrust = 0.5f + 0.5f * sin(p * 4f * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFF38F9FF).copy(alpha = 0.24f + thrust * 0.14f),
            0.65f to Color(0xFF1D4ED8).copy(alpha = 0.14f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 148f * s,
        ),
        radius = 148f * s,
        center = Offset(cx, cy),
    )
    drawMechaThrusterWing(cx, cy, s, -1f, thrust)
    drawMechaThrusterWing(cx, cy, s, 1f, thrust)
}

private fun DrawScope.drawCyberMechaFront(cx: Float, cy: Float, s: Float, p: Float) {
    // Segmented armored titanium rim
    drawAvatarSpecRim(cx, cy, s, Color(0xFFE2E8F0), width = 2.8f)
    val rot = p * 360f
    for (k in 0 until 4) {
        drawArc(
            color = Color(0xFF38F9FF).copy(alpha = 0.85f),
            startAngle = rot + k * 90f,
            sweepAngle = 24f,
            useCenter = false,
            topLeft = Offset(cx - (REF_R + 8f) * s, cy - (REF_R + 8f) * s),
            size = Size((REF_R + 8f) * 2f * s, (REF_R + 8f) * 2f * s),
            style = Stroke(width = 2.8f * s, cap = StrokeCap.Butt),
        )
    }
    // Iconic Sculpted Gold V-Fin Crest locked at top center!
    val vy = cy - REF_R * s - 4f * s
    for (side in floatArrayOf(-1f, 1f)) {
        translate(cx, vy) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
                val fin = Path().apply {
                    moveTo(0f, 4f * s)
                    lineTo(74f * s, -44f * s)
                    lineTo(66f * s, -22f * s)
                    lineTo(6f * s, 14f * s)
                    close()
                }
                drawPath(
                    fin,
                    brush = Brush.linearGradient(
                        0f to Color(0xFFB45309),
                        0.45f to Color(0xFFFACC15),
                        1f to Color(0xFFFEF9C3),
                        start = Offset.Zero,
                        end = Offset(74f * s, -44f * s),
                    ),
                )
                drawPath(fin, color = Color(0xFF0F172A), style = Stroke(width = 1.4f * s))
            }
        }
    }
    // Central ruby sensor jewel on forehead
    val gem = Path().apply {
        moveTo(cx, vy - 12f * s)
        lineTo(cx + 9f * s, vy + 2f * s)
        lineTo(cx, vy + 16f * s)
        lineTo(cx - 9f * s, vy + 2f * s)
        close()
    }
    drawPath(gem, color = Color(0xFFEF4444))
    drawPath(gem, color = Color(0xFFFECACA), style = Stroke(width = 1.4f * s))
    // Bottom cyan thruster readout chevron
    val ch = Path().apply {
        moveTo(cx - 22f * s, cy + (REF_R + 10f) * s)
        lineTo(cx, cy + (REF_R + 22f) * s)
        lineTo(cx + 22f * s, cy + (REF_R + 10f) * s)
    }
    drawPath(ch, color = Color(0xFF38F9FF), style = Stroke(width = 2.6f * s, cap = StrokeCap.Round, join = StrokeJoin.Miter))
}

// =========================================================================
// 7. MIDNIGHT MOTH — Velvet Lunar Moth Wings + Eyespots + Silver Stardust
// =========================================================================
private fun DrawScope.drawMothWing(cx: Float, cy: Float, s: Float, side: Float, flap: Float) {
    translate(cx, cy) {
        scale(scaleX = side * (0.94f + flap * 0.08f), scaleY = 1f, pivot = Offset.Zero) {
            rotate(flap * 6f, pivot = Offset.Zero) {
                // Upper forewing
                val fore = Path().apply {
                    moveTo(36f * s, -8f * s)
                    cubicTo(78f * s, -88f * s, 148f * s, -84f * s, 146f * s, -22f * s)
                    cubicTo(142f * s, 16f * s, 94f * s, 26f * s, 42f * s, 12f * s)
                    close()
                }
                drawPath(
                    fore,
                    brush = Brush.linearGradient(
                        0f to Color(0xFF1E1B4B),
                        0.5f to Color(0xFF4338CA),
                        0.85f to Color(0xFFA78BFA),
                        1f to Color(0xFFE2E8F0),
                        start = Offset(36f * s, 0f),
                        end = Offset(146f * s, -54f * s),
                    ),
                )
                drawPath(fore, color = Color(0xFFE2E8F0).copy(alpha = 0.72f), style = Stroke(width = 1.6f * s))
                // Lower swallowtail hindwing
                val hind = Path().apply {
                    moveTo(38f * s, 12f * s)
                    cubicTo(98f * s, 22f * s, 118f * s, 68f * s, 88f * s, 114f * s)
                    cubicTo(74f * s, 84f * s, 60f * s, 72f * s, 32f * s, 46f * s)
                    close()
                }
                drawPath(hind, color = Color(0xFF312E81))
                drawPath(hind, color = Color(0xFFC4B5FD).copy(alpha = 0.7f), style = Stroke(width = 1.3f * s))
                // Iridescent Lunar Eyespot
                val ex = 104f * s
                val ey = -32f * s
                drawCircle(Color(0xFF0F172A), radius = 14f * s, center = Offset(ex, ey))
                drawCircle(Color(0xFF38F9FF), radius = 9.5f * s, center = Offset(ex, ey), style = Stroke(width = 2.2f * s))
                drawCircle(Color(0xFFE0E7FF), radius = 4.2f * s, center = Offset(ex, ey))
            }
        }
    }
}

private fun DrawScope.drawMidnightMothBack(cx: Float, cy: Float, s: Float, p: Float) {
    val flap = sin(p * 2f * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFA78BFA).copy(alpha = 0.28f),
            0.6f to Color(0xFF312E81).copy(alpha = 0.18f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 148f * s,
        ),
        radius = 148f * s,
        center = Offset(cx, cy),
    )
    drawMothWing(cx, cy, s, -1f, flap)
    drawMothWing(cx, cy, s, 1f, flap)
    // Delicate silver crescent above avatar
    val my = cy - (REF_R + 24f) * s
    drawArc(
        color = Color(0xFFE2E8F0),
        startAngle = 25f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(cx - 24f * s, my - 18f * s),
        size = Size(48f * s, 36f * s),
        style = Stroke(width = 3.2f * s, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawMidnightMothFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xCCE2E8F0))
    // Feathery silver antennae arching at top
    for (side in floatArrayOf(-1f, 1f)) {
        val ant = Path().apply {
            moveTo(cx + side * 12f * s, cy - REF_R * s)
            cubicTo(cx + side * 26f * s, cy - (REF_R + 30f) * s, cx + side * 46f * s, cy - (REF_R + 38f) * s, cx + side * 56f * s, cy - (REF_R + 24f) * s)
        }
        drawPath(ant, color = Color(0xFFE2E8F0), style = Stroke(width = 1.8f * s, cap = StrokeCap.Round))
    }
    // Sweeping front moonlit stardust band
    for (i in 0 until 14) {
        val f = (i / 14f + p) % 1f
        val ang = f * PI.toFloat() // lower foreground half-arc
        val rr = (REF_R + 12f + sin(f * PI.toFloat() * 4f) * 8f) * s
        val sx = cx + cos(ang) * rr * 1.18f
        val sy = cy + sin(ang) * rr * 0.56f + 22f * s
        val a = sin(f * PI.toFloat()).coerceIn(0f, 1f)
        if (i % 3 == 0) {
            drawStar4(sx, sy, 6.2f * s * a, Color(0xFFF8FAFC).copy(alpha = a))
        } else {
            drawCircle(Color(0xFFC4B5FD).copy(alpha = a * 0.85f), radius = 2.4f * s, center = Offset(sx, sy), blendMode = BlendMode.Plus)
        }
    }
}

// =========================================================================
// 8. GOTHIC CRIMSON ROSE — Cathedral Thorns Arch + Sculpted Velvet Roses
// =========================================================================
private fun DrawScope.drawSculptedRose(x: Float, y: Float, s: Float, rScale: Float) {
    val base = 18f * s * rScale
    // Outer dark velvet petals
    for (i in 0 until 5) {
        val rad = (i * 72f) * PI.toFloat() / 180f
        drawCircle(
            color = Color(0xFF881337),
            radius = base * 0.62f,
            center = Offset(x + cos(rad) * base * 0.44f, y + sin(rad) * base * 0.44f),
        )
    }
    // Mid crimson petals
    for (i in 0 until 5) {
        val rad = (i * 72f + 36f) * PI.toFloat() / 180f
        drawCircle(
            color = Color(0xFFE11D48),
            radius = base * 0.46f,
            center = Offset(x + cos(rad) * base * 0.28f, y + sin(rad) * base * 0.28f),
        )
    }
    // Inner glowing ruby spiral core
    drawCircle(color = Color(0xFFFB7185), radius = base * 0.30f, center = Offset(x, y))
    drawArc(
        color = Color(0xFFFFE4E6),
        startAngle = 30f,
        sweepAngle = 210f,
        useCenter = false,
        topLeft = Offset(x - base * 0.2f, y - base * 0.2f),
        size = Size(base * 0.4f, base * 0.4f),
        style = Stroke(width = 1.5f * s, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawGothicRoseBack(cx: Float, cy: Float, s: Float, p: Float) {
    val pulse = 0.5f + 0.5f * sin(p * 2f * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFE11D48).copy(alpha = 0.26f + pulse * 0.14f),
            0.6f to Color(0xFF581C87).copy(alpha = 0.18f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 146f * s,
        ),
        radius = 146f * s,
        center = Offset(cx, cy),
    )
    // Wrought-iron Gothic Cathedral Spire Arch rising behind avatar!
    val arch = Path().apply {
        moveTo(cx - 88f * s, cy + 72f * s)
        cubicTo(cx - 98f * s, cy - 34f * s, cx - 54f * s, cy - 92f * s, cx, cy - 126f * s)
        cubicTo(cx + 54f * s, cy - 92f * s, cx + 98f * s, cy - 34f * s, cx + 88f * s, cy + 72f * s)
    }
    drawPath(arch, color = Color(0xFF18181B), style = Stroke(width = 9f * s, cap = StrokeCap.Round))
    drawPath(arch, color = Color(0xFFA855F7).copy(alpha = 0.65f), style = Stroke(width = 2.2f * s, cap = StrokeCap.Round))
    // Sharp Gothic thorns protruding from iron arch
    for (i in 0 until 8) {
        val deg = 160f + i * 31f
        val rad = deg * PI.toFloat() / 180f
        val p0 = Offset(cx + cos(rad) * (REF_R + 18f) * s, cy + sin(rad) * (REF_R + 18f) * s)
        val p1 = Offset(cx + cos(rad + 0.12f) * (REF_R + 36f) * s, cy + sin(rad + 0.12f) * (REF_R + 36f) * s)
        drawLine(Color(0xFF27272A), p0, p1, strokeWidth = 3.2f * s, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawGothicRoseFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xCCF43F5E))
    // Foreground twisted briar vine sweeping across lower rim
    val vine = Path().apply {
        moveTo(cx - 72f * s, cy + 36f * s)
        cubicTo(cx - 32f * s, cy + 88f * s, cx + 38f * s, cy + 86f * s, cx + 74f * s, cy + 32f * s)
    }
    drawPath(vine, color = Color(0xFF18181B), style = Stroke(width = 5.5f * s, cap = StrokeCap.Round))
    drawPath(vine, color = Color(0xFF9F1239), style = Stroke(width = 1.6f * s, cap = StrokeCap.Round))
    // 3 Sculpted Crimson Roses clustered asymmetrically
    drawSculptedRose(cx - 56f * s, cy + 50f * s, s, 1.15f)
    drawSculptedRose(cx - 28f * s, cy + 68f * s, s, 0.85f)
    drawSculptedRose(cx + 58f * s, cy - 48f * s, s, 0.95f)
    // Violet spectral wisps & falling ruby petals
    for (i in 0 until 10) {
        val life = (p + i / 10f) % 1f
        val px = cx + (sin(i * 4.7f) * 86f + sin(p * 2f * TAU + i) * 10f) * s
        val py = cy + (-85f + life * 185f) * s
        val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        drawCircle(
            color = (if (i % 2 == 0) Color(0xFFE11D48) else Color(0xFFC084FC)).copy(alpha = a * 0.9f),
            radius = (2.2f + (i % 3) * 0.9f) * s,
            center = Offset(px, py),
            blendMode = BlendMode.Plus,
        )
    }
}

// =========================================================================
// 9. CYBER NEKO PRO — Sculpted Matte Cat Ears + EQ LEDs + Holo Whiskers + Bell
// =========================================================================
private fun DrawScope.drawCyberCatEar(cx: Float, cy: Float, s: Float, side: Float, eq: Float) {
    translate(cx, cy) {
        scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
            translate(40f * s, -48f * s) {
                val outer = Path().apply {
                    moveTo(-18f * s, 14f * s)
                    lineTo(24f * s, -54f * s)
                    lineTo(42f * s, 10f * s)
                    close()
                }
                drawPath(outer, color = Color(0xFF0F172A))
                drawPath(outer, color = Color(0xFF38F9FF), style = Stroke(width = 2.0f * s, join = StrokeJoin.Round))
                val inner = Path().apply {
                    moveTo(-6f * s, 6f * s)
                    lineTo(21f * s, -36f * s)
                    lineTo(31f * s, 4f * s)
                    close()
                }
                drawPath(
                    inner,
                    brush = Brush.linearGradient(
                        0f to Color(0xFFFF4D9D).copy(alpha = 0.55f + eq * 0.45f),
                        1f to Color(0xFF38F9FF).copy(alpha = 0.75f),
                        start = Offset(12f * s, 6f * s),
                        end = Offset(21f * s, -36f * s),
                    ),
                )
                // Pulsing horizontal EQ LED bars inside ear
                for (bar in 0 until 3) {
                    val by = (-4f - bar * 8f) * s
                    val bw = (16f - bar * 4f) * (0.65f + eq * 0.35f) * s
                    drawLine(
                        color = Color.White.copy(alpha = 0.92f),
                        start = Offset(14f * s - bw * 0.5f, by),
                        end = Offset(14f * s + bw * 0.5f, by),
                        strokeWidth = 2.2f * s,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawNeonNekoBack(cx: Float, cy: Float, s: Float, p: Float) {
    val eq = 0.5f + 0.5f * sin(p * 4f * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFFF4D9D).copy(alpha = 0.28f + eq * 0.16f),
            0.55f to Color(0xFF38F9FF).copy(alpha = 0.20f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 146f * s,
        ),
        radius = 146f * s,
        center = Offset(cx, cy),
    )
    drawCyberCatEar(cx, cy, s, -1f, eq)
    drawCyberCatEar(cx, cy, s, 1f, 1f - eq * 0.5f)
}

private fun DrawScope.drawNeonNekoFront(cx: Float, cy: Float, s: Float, p: Float) {
    val eq = 0.5f + 0.5f * sin(p * 4f * TAU)
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFF4D9D), width = 2.6f)
    // Holographic audio-wave whiskers left & right
    for (side in floatArrayOf(-1f, 1f)) {
        for (i in 0 until 3) {
            val yOff = (i - 1) * 14f * s
            val len = (34f + (if (i == 1) 12f else 0f) + eq * 8f) * s
            val x0 = cx + side * (REF_R - 4f) * s
            val x1 = cx + side * (REF_R + len) * s
            val col = if (i % 2 == 0) Color(0xFF38F9FF) else Color(0xFFFF4D9D)
            drawLine(col, Offset(x0, cy + yOff), Offset(x1, cy + yOff + (i - 1) * 6f * s), strokeWidth = 2.6f * s, cap = StrokeCap.Round)
        }
    }
    // Choker collar ribbon + swaying sculpted 24K golden bell at bottom center
    drawArc(
        color = Color(0xFF18181B),
        startAngle = 55f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(cx - (REF_R + 4f) * s, cy - (REF_R + 4f) * s),
        size = Size((REF_R + 4f) * 2f * s, (REF_R + 4f) * 2f * s),
        style = Stroke(width = 7f * s, cap = StrokeCap.Round),
    )
    val bellY = cy + (REF_R + 12f) * s
    val sway = sin(p * 2f * TAU) * 12f
    translate(cx, bellY) {
        rotate(sway, pivot = Offset(0f, -6f * s)) {
            drawCircle(
                brush = Brush.radialGradient(
                    0f to Color(0xFFFEF9C3),
                    0.55f to Color(0xFFFACC15),
                    1f to Color(0xFFB45309),
                    center = Offset(-3f * s, -3f * s),
                    radius = 12f * s,
                ),
                radius = 11f * s,
                center = Offset(0f, 5f * s),
            )
            drawLine(Color(0xFF78350F), Offset(-7f * s, 8f * s), Offset(7f * s, 8f * s), strokeWidth = 2.0f * s, cap = StrokeCap.Round)
            drawCircle(Color(0xFF78350F), radius = 2.4f * s, center = Offset(0f, 8f * s))
        }
    }
}

// =========================================================================
// 10. CHRONO ASTRAL CLOCK — Counter-Rotating Skeleton Gears + Sweeping Hands
// =========================================================================
private fun DrawScope.drawSkeletonGear(x: Float, y: Float, r: Float, teeth: Int, rotDeg: Float, col: Color, s: Float) {
    translate(x, y) {
        rotate(rotDeg, pivot = Offset.Zero) {
            drawCircle(col, radius = r * 0.78f, center = Offset.Zero, style = Stroke(width = 4.2f * s))
            drawCircle(col, radius = r * 0.30f, center = Offset.Zero, style = Stroke(width = 2.6f * s))
            for (i in 0 until 4) {
                val a = (i * 90f) * PI.toFloat() / 180f
                drawLine(col, Offset(cos(a) * r * 0.30f, sin(a) * r * 0.30f), Offset(cos(a) * r * 0.78f, sin(a) * r * 0.78f), strokeWidth = 2.4f * s)
            }
            for (i in 0 until teeth) {
                val a = (i.toFloat() / teeth) * TAU
                val p0 = Offset(cos(a) * r * 0.80f, sin(a) * r * 0.80f)
                val p1 = Offset(cos(a) * r, sin(a) * r)
                drawLine(col, p0, p1, strokeWidth = 3.8f * s, cap = StrokeCap.Butt)
            }
        }
    }
}

private fun DrawScope.drawChronoClockBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFF60A5FA).copy(alpha = 0.28f),
            0.55f to Color(0xFFFDE047).copy(alpha = 0.16f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 148f * s,
        ),
        radius = 148f * s,
        center = Offset(cx, cy),
    )
    // 3 meshing skeleton watchmaking gears behind avatar!
    drawSkeletonGear(cx - 64f * s, cy - 52f * s, 46f * s, 12, p * 360f, Color(0xCCFACC15), s)
    drawSkeletonGear(cx + 68f * s, cy - 38f * s, 38f * s, 10, -p * 360f, Color(0xCC60A5FA), s)
    drawSkeletonGear(cx + 58f * s, cy + 62f * s, 34f * s, 10, p * 360f * 2f, Color(0xCCFDE047), s)
}

private fun DrawScope.drawChronoClockFront(cx: Float, cy: Float, s: Float, p: Float) {
    // Sapphire-gold precision watch bezel
    drawCircle(Color(0xFF1E3A8A).copy(alpha = 0.78f), radius = (REF_R + 10f) * s, center = Offset(cx, cy), style = Stroke(width = 7f * s))
    drawCircle(Color(0xFFFDE047), radius = (REF_R + 13.5f) * s, center = Offset(cx, cy), style = Stroke(width = 1.8f * s))
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFDE047), width = 2.0f)
    // 12 crisp clock indices around bezel
    for (i in 0 until 12) {
        val a = (i / 12f) * TAU
        val major = i % 3 == 0
        val r0 = (REF_R + (if (major) 4f else 7f)) * s
        val r1 = (REF_R + 13f) * s
        drawLine(
            color = if (major) Color.White else Color(0xFFFDE047),
            start = Offset(cx + cos(a) * r0, cy + sin(a) * r0),
            end = Offset(cx + cos(a) * r1, cy + sin(a) * r1),
            strokeWidth = (if (major) 2.8f else 1.5f) * s,
            cap = StrokeCap.Round,
        )
    }
    // Sweeping golden clock hands anchored on bottom-right sub-dial bezel jewel
    val pivot = Offset(cx, cy + (REF_R + 10f) * s)
    val minAng = -PI.toFloat() / 2f + p * TAU
    val hrAng = -PI.toFloat() / 2f + p * TAU * 2f
    drawLine(Color(0xFFFEF08A), pivot, Offset(pivot.x + cos(minAng) * 28f * s, pivot.y + sin(minAng) * 28f * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)
    drawLine(Color(0xFF60A5FA), pivot, Offset(pivot.x + cos(hrAng) * 20f * s, pivot.y + sin(hrAng) * 20f * s), strokeWidth = 1.8f * s, cap = StrokeCap.Round)
    drawStar4(pivot.x, pivot.y, 7.5f * s, Color.White)
    // Drifting golden sand motes
    for (i in 0 until 10) {
        val life = (p * 2f + i / 10f) % 1f
        val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        val ang = (i / 10f + p) * TAU
        val rr = (REF_R + 18f + (i % 3) * 8f) * s
        drawCircle(
            color = Color(0xFFFEF08A).copy(alpha = a * 0.9f),
            radius = 2.0f * s,
            center = Offset(cx + cos(ang) * rr, cy + sin(ang) * rr),
            blendMode = BlendMode.Plus,
        )
    }
}

// =========================================================================
// 11–14. CHRISTMAS 2026 LIMIT FRAMES (Procedural 3D Z-Depth)
// =========================================================================
private fun DrawScope.drawXmasSnowflake(x: Float, y: Float, r: Float, color: Color, rotRad: Float) {
    val sw = (r * 0.16f).coerceAtLeast(1.2f)
    for (i in 0 until 6) {
        val a = rotRad + i * (PI.toFloat() / 3f)
        val dx = cos(a); val dy = sin(a)
        drawLine(color, Offset(x, y), Offset(x + dx * r, y + dy * r), strokeWidth = sw, cap = StrokeCap.Round)
        val mx = x + dx * r * 0.58f; val my = y + dy * r * 0.58f
        val a1 = a + 0.55f; val a2 = a - 0.55f
        drawLine(color, Offset(mx, my), Offset(mx + cos(a1) * r * 0.30f, my + sin(a1) * r * 0.30f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
        drawLine(color, Offset(mx, my), Offset(mx + cos(a2) * r * 0.30f, my + sin(a2) * r * 0.30f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawXmasFrostCrownBack(cx: Float, cy: Float, s: Float, p: Float) {
    val pulse = 0.5f + 0.5f * sin(p * TAU * 2f)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFBAE6FD).copy(alpha = 0.34f + pulse * 0.14f),
            0.55f to Color(0xFFA855F7).copy(alpha = 0.16f),
            1f to Color.Transparent,
            center = Offset(cx, cy - 8f * s), radius = 148f * s,
        ),
        radius = 148f * s, center = Offset(cx, cy - 8f * s),
    )
    for (i in -2..2) {
        val ang = -PI.toFloat() * 0.5f + i * 0.26f
        val len = (if (i == 0) 52f else if (kotlin.math.abs(i) == 1) 40f else 30f) * s
        val bx = cx + cos(ang) * (REF_R + 4f) * s
        val by = cy + sin(ang) * (REF_R + 4f) * s
        val tx = bx + cos(ang) * len
        val ty = by + sin(ang) * len
        val perpX = -sin(ang) * 9f * s
        val perpY = cos(ang) * 9f * s
        val spike = Path().apply {
            moveTo(bx - perpX, by - perpY)
            lineTo(tx, ty)
            lineTo(bx + perpX, by + perpY)
            close()
        }
        drawPath(spike, Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFFBAE6FD), Color.White), Offset(bx, by), Offset(tx, ty)))
    }
}

private fun DrawScope.drawXmasFrostCrownFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFBAE6FD), width = 3.0f)
    for (i in 0 until 6) {
        val a = (i / 6f + p) * TAU
        val rr = (REF_R + 18f + sin(p * TAU * 2f + i) * 5f) * s
        drawXmasSnowflake(cx + cos(a) * rr, cy + sin(a) * rr, (if (i % 2 == 0) 10f else 7f) * s, Color(0xFFE0F2FE), p * TAU + i)
    }
    drawStar4(cx, cy - (REF_R + 46f) * s, (9f + sin(p * TAU * 2f) * 2.5f) * s, Color.White)
}

private fun DrawScope.drawXmasAuroraWreathBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFF2EE6A6).copy(alpha = 0.28f),
            0.6f to Color(0xFFFACC15).copy(alpha = 0.14f),
            1f to Color.Transparent,
            center = Offset(cx, cy), radius = 142f * s,
        ),
        radius = 142f * s, center = Offset(cx, cy),
    )
    for (i in 0 until 24) {
        val a = (i / 24f) * TAU
        val rr = (REF_R + 8f) * s
        drawCircle(
            color = if (i % 2 == 0) Color(0xFF059669) else Color(0xFF2EE6A6),
            radius = 9f * s,
            center = Offset(cx + cos(a) * rr, cy + sin(a) * rr),
        )
    }
}

private fun DrawScope.drawXmasAuroraWreathFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF2EE6A6), width = 2.4f)
    for (i in 0 until 12) {
        val a = (i / 12f) * TAU + 0.15f
        val rr = (REF_R + 10f) * s
        val tw = 0.55f + 0.45f * sin(p * TAU * 3f + i * 1.4f)
        drawCircle(
            color = if (i % 2 == 0) Color(0xFFEF4444) else Color(0xFFFEF08A).copy(alpha = tw),
            radius = (if (i % 2 == 0) 4.8f else 3.6f) * s,
            center = Offset(cx + cos(a) * rr, cy + sin(a) * rr),
        )
    }
    val topY = cy - (REF_R + 10f) * s
    val bow = Path().apply {
        moveTo(cx, topY); lineTo(cx - 22f * s, topY - 14f * s); lineTo(cx - 16f * s, topY + 8f * s); close()
        moveTo(cx, topY); lineTo(cx + 22f * s, topY - 14f * s); lineTo(cx + 16f * s, topY + 8f * s); close()
    }
    drawPath(bow, Color(0xFFEF4444))
    drawStar4(cx, topY - 2f * s, 7f * s, Color(0xFFFDE047))
}

private fun DrawScope.drawXmasCandyBellBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFFACC15).copy(alpha = 0.26f),
            0.6f to Color(0xFFEF4444).copy(alpha = 0.14f),
            1f to Color.Transparent,
            center = Offset(cx, cy), radius = 134f * s,
        ),
        radius = 134f * s, center = Offset(cx, cy),
    )
}

private fun DrawScope.drawXmasCandyBellFront(cx: Float, cy: Float, s: Float, p: Float) {
    for (i in 0 until 16) {
        val startDeg = (i * 22.5f + p * 360f) % 360f
        drawArc(
            color = if (i % 2 == 0) Color(0xFFEF4444) else Color(0xFFFEF08A),
            startAngle = startDeg,
            sweepAngle = 11.25f,
            useCenter = false,
            topLeft = Offset(cx - (REF_R + 3f) * s, cy - (REF_R + 3f) * s),
            size = Size((REF_R + 3f) * 2f * s, (REF_R + 3f) * 2f * s),
            style = Stroke(width = 4.2f * s),
        )
    }
    val bx = cx + REF_R * 0.72f * s
    val by = cy + REF_R * 0.72f * s
    val bell = Path().apply {
        moveTo(bx, by - 14f * s)
        quadraticTo(bx + 13f * s, by - 10f * s, bx + 15f * s, by + 10f * s)
        lineTo(bx - 15f * s, by + 10f * s)
        quadraticTo(bx - 13f * s, by - 10f * s, bx, by - 14f * s)
        close()
    }
    drawPath(bell, Brush.linearGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFB45309)), Offset(bx - 12f * s, by - 12f * s), Offset(bx + 12f * s, by + 14f * s)))
    drawCircle(Color.White, radius = 3.6f * s, center = Offset(bx, by + 13f * s))
    drawStar4(cx - REF_R * 0.78f * s, cy - REF_R * 0.62f * s, 7.5f * s, Color(0xFFFEF08A))
}

private fun DrawScope.drawXmasSnowGlobeBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFBAE6FD).copy(alpha = 0.24f),
            1f to Color.Transparent,
            center = Offset(cx, cy), radius = 126f * s,
        ),
        radius = 126f * s, center = Offset(cx, cy),
    )
}

private fun DrawScope.drawXmasSnowGlobeFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFE0F2FE).copy(alpha = 0.90f), width = 2.8f)
    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.45f), radius = (REF_R + 6f) * s, center = Offset(cx, cy), style = Stroke(width = 5.5f * s))
    for (i in 0 until 10) {
        val life = (p + i * 0.17f) % 1f
        val x = cx + sin(i * 4.2f + p * TAU) * (REF_R * 0.85f) * s
        val y = cy + (-REF_R + life * REF_R * 2f) * s
        drawCircle(Color.White.copy(alpha = sin(life * PI.toFloat()).coerceIn(0f, 1f) * 0.9f), radius = (2.2f + (i % 2)) * s, center = Offset(x, y))
    }
}

// =========================================================================
// 4 Khung Tết Đinh Mùi 2027 (Sơn Mài Đỏ Son · Vàng Kim · Hoa Mai · Đèn Lồng)
// =========================================================================
private fun DrawScope.drawTetDragonBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFC8281E).copy(alpha = 0.28f),
            0.7f to Color(0xFFE5B85B).copy(alpha = 0.14f),
            1f to Color.Transparent,
            center = Offset(cx, cy), radius = 136f * s,
        ),
        radius = 136f * s, center = Offset(cx, cy),
    )
}

private fun DrawScope.drawTetDragonFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawCircle(Color(0xFFC8281E), radius = (REF_R + 5f) * s, center = Offset(cx, cy), style = Stroke(width = 7.5f * s))
    drawAvatarSpecRim(cx, cy, s, Color(0xFFE5B85B), width = 3.2f)
    for (i in 0 until 8) {
        val a = (i / 8f) * TAU + p * TAU * 0.25f
        val px = cx + cos(a) * (REF_R + 9f) * s
        val py = cy + sin(a) * (REF_R + 9f) * s
        drawStar4(px, py, (5.5f + (i % 2) * 2.5f) * s, if (i % 2 == 0) Color(0xFFFDE047) else Color(0xFFF4ECE0))
    }
    // Ấn triện vàng trên đỉnh
    drawRoundRect(
        color = Color(0xFFC8281E),
        topLeft = Offset(cx - 14f * s, cy - (REF_R + 18f) * s),
        size = Size(28f * s, 16f * s),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f * s, 3f * s),
    )
    drawRoundRect(
        color = Color(0xFFE5B85B),
        topLeft = Offset(cx - 14f * s, cy - (REF_R + 18f) * s),
        size = Size(28f * s, 16f * s),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f * s, 3f * s),
        style = Stroke(width = 2.2f * s),
    )
}

private fun DrawScope.drawTetApricotBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFFACC15).copy(alpha = 0.24f),
            1f to Color.Transparent,
            center = Offset(cx, cy), radius = 128f * s,
        ),
        radius = 128f * s, center = Offset(cx, cy),
    )
}

private fun DrawScope.drawTetApricotFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFE5B85B), width = 3.6f)
    // 4 bông hoa mai 5 cánh quanh khung
    val spots = listOf(-0.6f, 0.7f, 2.3f, 3.8f)
    spots.forEachIndexed { idx, baseAng ->
        val bx = cx + cos(baseAng) * (REF_R + 4f) * s
        val by = cy + sin(baseAng) * (REF_R + 4f) * s
        val pr = (6.8f + (idx % 2) * 1.4f) * s
        for (k in 0 until 5) {
            val ka = (k / 5f) * TAU + p * 0.6f
            drawCircle(Color(0xFFFACC15), radius = pr * 0.46f, center = Offset(bx + cos(ka) * pr * 0.52f, by + sin(ka) * pr * 0.52f))
        }
        drawCircle(Color(0xFFC8281E), radius = pr * 0.24f, center = Offset(bx, by))
    }
}

private fun DrawScope.drawTetLanternBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFC8281E).copy(alpha = 0.24f),
            1f to Color.Transparent,
            center = Offset(cx, cy), radius = 126f * s,
        ),
        radius = 126f * s, center = Offset(cx, cy),
    )
}

private fun DrawScope.drawTetLanternFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFC8281E), width = 4.2f)
    drawCircle(Color(0xFFE5B85B), radius = (REF_R + 5f) * s, center = Offset(cx, cy), style = Stroke(width = 1.6f * s))
    val sway = sin(p * TAU) * 4f * s
    val lx = cx + REF_R * 0.76f * s + sway
    val ly = cy + REF_R * 0.66f * s
    drawOval(Color(0xFFC8281E), Offset(lx - 11f * s, ly - 13f * s), Size(22f * s, 26f * s))
    drawOval(Color(0xFFE5B85B), Offset(lx - 11f * s, ly - 13f * s), Size(22f * s, 26f * s), style = Stroke(1.8f * s))
    drawLine(Color(0xFFE5B85B), Offset(lx, ly + 13f * s), Offset(lx + sway * 0.5f, ly + 25f * s), strokeWidth = 2.4f * s)
    drawCircle(Color(0xFFFDA4AF), radius = 5.5f * s, center = Offset(cx - REF_R * 0.76f * s, cy - REF_R * 0.64f * s))
}

private fun DrawScope.drawTetEnvelopeBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFDC2626).copy(alpha = 0.20f),
            1f to Color.Transparent,
            center = Offset(cx, cy), radius = 122f * s,
        ),
        radius = 122f * s, center = Offset(cx, cy),
    )
}

private fun DrawScope.drawTetEnvelopeFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFC8281E), width = 3.8f)
    for (i in 0 until 4) {
        val a = (i / 4f) * TAU + p * TAU * 0.5f
        val x = cx + cos(a) * (REF_R + 5f) * s
        val y = cy + sin(a) * (REF_R + 5f) * s
        drawCircle(Color(0xFFE5B85B), radius = 5.5f * s, center = Offset(x, y))
        drawRect(Color(0xFF140A0A), Offset(x - 2f * s, y - 2f * s), Size(4f * s, 4f * s))
    }
}

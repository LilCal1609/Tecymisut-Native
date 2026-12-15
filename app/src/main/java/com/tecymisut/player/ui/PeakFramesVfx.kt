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
 * 10 Khung Avatar ULTRA-PEAK V2 (3D Z-Depth: Back phía sau avatar + Front phía trước avatar).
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
    val p = if (lowSpec) 0.14f else phase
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
            else -> drawPack50Back(frame, cx, cy, s, p)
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
    val p = if (lowSpec) 0.14f else phase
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
            else -> drawPack50Front(frame, cx, cy, s, p)
        }
    }
}

// =========================================================================
// Shared vector primitives
// =========================================================================
internal fun DrawScope.drawStar4(x: Float, y: Float, r: Float, color: Color, additive: Boolean = false) {
    val ir = r * 0.24f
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
    drawPath(path, color = color, blendMode = if (additive) BlendMode.Plus else BlendMode.SrcOver)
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
        color = col.copy(alpha = 0.22f),
        style = Stroke(width = w * 5.2f, cap = StrokeCap.Round, join = StrokeJoin.Miter),
        blendMode = BlendMode.Plus,
    )
    drawPath(
        path = path,
        color = col.copy(alpha = 0.55f),
        style = Stroke(width = w * 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Miter),
        blendMode = BlendMode.Plus,
    )
    drawPath(
        path = path,
        color = Color.White.copy(alpha = 0.98f),
        style = Stroke(width = w, cap = StrokeCap.Round, join = StrokeJoin.Miter),
        blendMode = BlendMode.Plus,
    )
}

internal fun DrawScope.drawAvatarSpecRim(cx: Float, cy: Float, s: Float, color: Color, width: Float = 2.4f) {
    drawCircle(
        color = color.copy(alpha = (color.alpha * 0.45f).coerceIn(0f, 1f)),
        radius = (REF_R + 1.4f) * s,
        center = Offset(cx, cy),
        style = Stroke(width = (width + 2.8f) * s),
    )
    drawCircle(
        color = color,
        radius = REF_R * s,
        center = Offset(cx, cy),
        style = Stroke(width = width * s),
    )
}

internal fun DrawScope.drawTilted3DRingHalf(
    cx: Float, cy: Float, s: Float,
    rx: Float, ry: Float, tiltDeg: Float,
    backPass: Boolean,
    ringColor: Color, coreColor: Color, strokeW: Float,
    p: Float, nodeCount: Int, nodeDir: Float,
) {
    translate(cx, cy) {
        rotate(tiltDeg, pivot = Offset.Zero) {
            drawArc(
                color = ringColor.copy(alpha = if (backPass) 0.48f else 0.92f),
                startAngle = if (backPass) 180f else 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(-rx * s, -ry * s),
                size = Size(rx * 2f * s, ry * 2f * s),
                style = Stroke(width = (if (backPass) strokeW * 0.72f else strokeW) * s, cap = StrokeCap.Round),
            )
            if (!backPass) {
                drawArc(
                    color = coreColor.copy(alpha = 0.85f),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(-rx * s, -ry * s),
                    size = Size(rx * 2f * s, ry * 2f * s),
                    style = Stroke(width = (strokeW * 0.34f) * s, cap = StrokeCap.Round),
                )
            }
            for (i in 0 until nodeCount) {
                val ang = (i.toFloat() / nodeCount + p * nodeDir) * TAU
                val norm = ((ang % TAU) + TAU) % TAU
                val isBack = norm >= PI.toFloat()
                if (isBack != backPass) continue
                val nx = cos(ang) * rx * s
                val ny = sin(ang) * ry * s
                if (i % 4 == 0) {
                    drawStar4(nx, ny, (if (backPass) 4.2f else 6.8f) * s, coreColor, additive = !backPass)
                } else {
                    drawCircle(
                        color = ringColor,
                        radius = (if (backPass) 1.8f else 2.6f) * s,
                        center = Offset(nx, ny),
                    )
                }
            }
        }
    }
}

// =========================================================================
// 1. SOLAR SERAPHIM ULTRA — 12 Sunburst Rays + 2-Tier 10-Feather Wings + Dual 3D Astrolabes
// =========================================================================
private fun DrawScope.drawSeraphWingUltra(cx: Float, cy: Float, s: Float, side: Float, flap: Float) {
    val primaries = arrayOf(
        floatArrayOf(112f, 19f, -38f, -24f),
        floatArrayOf(122f, 20f, -21f, -10f),
        floatArrayOf(112f, 18f, -5f, 4f),
        floatArrayOf(96f, 16f, 11f, 16f),
        floatArrayOf(78f, 14f, 26f, 27f),
        floatArrayOf(60f, 11f, 42f, 36f),
    )
    val coverts = arrayOf(
        floatArrayOf(64f, 13f, -28f, -14f),
        floatArrayOf(68f, 13f, -8f, -2f),
        floatArrayOf(58f, 12f, 12f, 10f),
        floatArrayOf(46f, 10f, 30f, 22f),
    )
    translate(cx, cy) {
        scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
            translate(44f * s, 5f * s) {
                rotate(-10f + flap * 9.5f, pivot = Offset.Zero) {
                    // Primary outer golden-white feathers
                    primaries.forEachIndexed { idx, f ->
                        val len = f[0] * s
                        val w = f[1] * s
                        val deg = f[2] + flap * (2.4f + idx * 0.9f)
                        translate(0f, f[3] * s) {
                            rotate(deg, pivot = Offset.Zero) {
                                val path = Path().apply {
                                    moveTo(0f, 0f)
                                    cubicTo(len * 0.34f, -w, len * 0.78f, -w * 0.62f, len, 0f)
                                    cubicTo(len * 0.72f, w * 0.52f, len * 0.32f, w * 0.74f, 0f, 0f)
                                    close()
                                }
                                drawPath(
                                    path,
                                    brush = Brush.linearGradient(
                                        0f to Color(0xFF78350F),
                                        0.26f to Color(0xFFF59E0B),
                                        0.72f to Color(0xFFFEF08A),
                                        1f to Color.White,
                                        start = Offset.Zero,
                                        end = Offset(len, 0f),
                                    ),
                                )
                                drawPath(path, color = Color(0x88FFFBEB), style = Stroke(width = 0.9f * s))
                                drawLine(Color.White.copy(alpha = 0.9f), Offset(4f * s, 0f), Offset(len * 0.9f, 0f), strokeWidth = 1.2f * s)
                            }
                        }
                    }
                    // Inner ruby-amber secondary coverts for rich depth
                    coverts.forEachIndexed { idx, f ->
                        val len = f[0] * s
                        val w = f[1] * s
                        translate(4f * s, f[3] * s) {
                            rotate(f[2] + flap * (1.8f + idx * 0.6f), pivot = Offset.Zero) {
                                val path = Path().apply {
                                    moveTo(0f, 0f)
                                    cubicTo(len * 0.35f, -w, len * 0.78f, -w * 0.55f, len, 0f)
                                    cubicTo(len * 0.70f, w * 0.55f, len * 0.32f, w * 0.68f, 0f, 0f)
                                    close()
                                }
                                drawPath(
                                    path,
                                    brush = Brush.linearGradient(
                                        0f to Color(0xFF991B1B),
                                        0.45f to Color(0xFFEA580C),
                                        1f to Color(0xFFFDE047),
                                        start = Offset.Zero,
                                        end = Offset(len, 0f),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSolarSeraphBack(cx: Float, cy: Float, s: Float, p: Float) {
    val energy = sin(p * 2f * TAU).coerceAtLeast(0f).pow(3)
    val flap = sin(p * 2f * TAU) * (0.58f + energy * 0.38f)
    // 12 rotating golden sunburst god-rays behind everything
    translate(cx, cy) {
        rotate(p * 60f, pivot = Offset.Zero) {
            for (i in 0 until 12) {
                rotate(i * 30f, pivot = Offset.Zero) {
                    val rayLen = (if (i % 2 == 0) 146f else 118f) * s
                    val rw = (if (i % 2 == 0) 11f else 6f) * s
                    val ray = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(-rw, -rayLen)
                        lineTo(rw, -rayLen)
                        close()
                    }
                    drawPath(
                        ray,
                        brush = Brush.verticalGradient(
                            0f to Color(0x48FEF08A),
                            0.65f to Color(0x18F59E0B),
                            1f to Color.Transparent,
                            startY = 0f,
                            endY = -rayLen,
                        ),
                        blendMode = BlendMode.Plus,
                    )
                }
            }
        }
    }
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFFEF08A).copy(alpha = 0.38f + energy * 0.24f),
            0.55f to Color(0xFFF59E0B).copy(alpha = 0.20f),
            1f to Color.Transparent,
            center = Offset(cx, cy - 4f * s),
            radius = 152f * s,
        ),
        radius = 152f * s,
        center = Offset(cx, cy),
    )
    drawSeraphWingUltra(cx, cy, s, -1f, flap)
    drawSeraphWingUltra(cx, cy, s, 1f, flap)
    drawTilted3DRingHalf(cx, cy, s, 132f, 38f, -20f, true, Color(0xFFF59E0B), Color.White, 4.6f, p, 16, 1f)
    drawTilted3DRingHalf(cx, cy, s, 114f, 30f, 18f, true, Color(0xFFFDE047), Color.White, 2.8f, p, 12, -1f)
    // Floating Angelic Crown Halo + apex diamond + orbiting starlight
    val hy = cy - (REF_R + 27f) * s + sin(p * 2f * TAU) * 4f * s
    val hrx = 54f * s
    val hry = 13.5f * s
    drawOval(Color(0x66FACC15), Offset(cx - hrx, hy - hry), Size(hrx * 2f, hry * 2f), style = Stroke(width = 9f * s), blendMode = BlendMode.Plus)
    drawOval(Color(0xFFFFFBEB), Offset(cx - hrx, hy - hry), Size(hrx * 2f, hry * 2f), style = Stroke(width = 3.8f * s))
    val diamond = Path().apply {
        moveTo(cx, hy - 20f * s)
        lineTo(cx + 7.5f * s, hy - 8f * s)
        lineTo(cx, hy + 4f * s)
        lineTo(cx - 7.5f * s, hy - 8f * s)
        close()
    }
    drawPath(diamond, color = Color.White)
    drawStar4(cx, hy - 8f * s, 14f * s, Color(0xCCFEF08A), additive = true)
}

private fun DrawScope.drawSolarSeraphFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFEF08A), width = 2.6f)
    drawTilted3DRingHalf(cx, cy, s, 132f, 38f, -20f, false, Color(0xFFFEF08A), Color.White, 4.8f, p, 16, 1f)
    drawTilted3DRingHalf(cx, cy, s, 114f, 30f, 18f, false, Color(0xFFFBBF24), Color.White, 2.8f, p, 12, -1f)
    // Specular lens-flare star gliding along upper-right rim
    val flareAng = (-52f + sin(p * TAU) * 28f) * PI.toFloat() / 180f
    drawStar4(cx + cos(flareAng) * REF_R * s, cy + sin(flareAng) * REF_R * s, 13f * s, Color.White, additive = true)
    for (i in 0 until 16) {
        val life = (p * 2f + i / 16f) % 1f
        val yy = cy + (98f - life * 215f) * s
        val xx = cx + (sin(i * 7.3f) * 96f + sin(p * TAU * 2f + i) * 14f) * s
        val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        drawCircle(
            color = (if (i % 3 == 0) Color.White else Color(0xFFFEF08A)).copy(alpha = a * 0.92f),
            radius = (1.6f + (i % 3) * 1.1f) * s,
            center = Offset(xx, yy),
            blendMode = BlendMode.Plus,
        )
    }
}

// =========================================================================
// 2. ABYSSAL VOLT ULTRA — Twin Spurred Cyber-Oni Horns + Horn-to-Horn Arc + 16fps Sakuga
// =========================================================================
private fun DrawScope.drawOniHornUltra(cx: Float, cy: Float, s: Float, side: Float, energy: Float) {
    translate(cx, cy) {
        scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
            translate(40f * s, -50f * s) {
                // Main sweeping obsidian-plasma horn
                val main = Path().apply {
                    moveTo(-8f * s, 20f * s)
                    cubicTo(24f * s, 8f * s, 48f * s, -24f * s, 38f * s, -64f * s)
                    cubicTo(24f * s, -34f * s, 8f * s, -12f * s, -18f * s, 4f * s)
                    close()
                }
                drawPath(
                    main,
                    brush = Brush.linearGradient(
                        0f to Color(0xFF09090B),
                        0.40f to Color(0xFF1E1B4B),
                        0.78f to Color(0xFF06B6D4),
                        1f to Color(0xFFECFEFF),
                        start = Offset(0f, 14f * s),
                        end = Offset(44f * s, -62f * s),
                    ),
                )
                drawPath(main, color = Color(0xFF67E8F9), style = Stroke(width = 1.6f * s))
                // Secondary jagged electro-spur horn
                val spur = Path().apply {
                    moveTo(12f * s, 4f * s)
                    lineTo(44f * s, -18f * s)
                    lineTo(24f * s, 10f * s)
                    close()
                }
                drawPath(spur, color = Color(0xFF1E1B4B))
                drawPath(spur, color = Color(0xFFC084FC), style = Stroke(width = 1.3f * s))
                // Glowing etched cyber rune bands across horn
                for (r in 0 until 3) {
                    val ry = (-10f - r * 14f) * s
                    val rx = (6f + r * 8f) * s
                    drawLine(
                        Color(0xFF38F9FF).copy(alpha = 0.65f + energy * 0.35f),
                        Offset(rx - 6f * s, ry + 3f * s),
                        Offset(rx + 8f * s, ry - 4f * s),
                        strokeWidth = 1.6f * s,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawAbyssalVoltBack(cx: Float, cy: Float, s: Float, p: Float) {
    val energy = sin(p * 3f * TAU).coerceAtLeast(0f).pow(3)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFF8B5CF6).copy(alpha = 0.32f + energy * 0.32f),
            0.52f to Color(0xFF06B6D4).copy(alpha = 0.26f + energy * 0.22f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 152f * s,
        ),
        radius = 152f * s,
        center = Offset(cx, cy),
    )
    drawOniHornUltra(cx, cy, s, -1f, energy)
    drawOniHornUltra(cx, cy, s, 1f, energy)
    // 8 orbiting obsidian crystal shards with plasma motion trails
    for (i in 0 until 8) {
        val ang = (i / 8f + p) * TAU
        val rr = (REF_R + 34f + sin(p * 2f * TAU + i * 2f) * 6f + energy * 9f) * s
        val px = cx + cos(ang) * rr
        val py = cy + sin(ang) * rr
        val tx = cx + cos(ang - 0.18f) * rr
        val ty = cy + sin(ang - 0.18f) * rr
        val col = if (i % 2 == 1) Color(0xFF38F9FF) else Color(0xFFC084FC)
        drawLine(col.copy(alpha = 0.55f), Offset(tx, ty), Offset(px, py), strokeWidth = 2.4f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
        translate(px, py) {
            rotate(ang * 180f / PI.toFloat() + 28f, pivot = Offset.Zero) {
                val shard = Path().apply {
                    moveTo(0f, -11f * s)
                    lineTo(5.5f * s, 0f)
                    lineTo(0f, 11f * s)
                    lineTo(-5.5f * s, 0f)
                    close()
                }
                drawPath(shard, color = Color(0xFF090D18))
                drawPath(shard, color = col, style = Stroke(width = 1.6f * s))
            }
        }
    }
    // Chromatic RGB split energy ring
    val shift = (2.5f + energy * 4.5f) * s
    drawCircle(Color(0xFFFF2878).copy(alpha = 0.35f + energy * 0.45f), (REF_R + 7f) * s, Offset(cx - shift, cy), style = Stroke(width = 2.8f * s), blendMode = BlendMode.Plus)
    drawCircle(Color(0xFF38F9FF).copy(alpha = 0.45f + energy * 0.45f), (REF_R + 7f) * s, Offset(cx + shift, cy), style = Stroke(width = 2.8f * s), blendMode = BlendMode.Plus)
}

private fun DrawScope.drawAbyssalVoltFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF38F9FF), width = 2.6f)
    val energy = sin(p * 3f * TAU).coerceAtLeast(0f).pow(3)
    val snapTick = floor(p * 64f).toInt()
    // Horn-tip to horn-tip crackling voltage crown arc!
    val hornBridge = makeFractalBolt(
        cx - 76f * s, cy - 110f * s,
        cx + 76f * s, cy - 110f * s,
        (16f + energy * 12f) * s,
        (snapTick + 3) * 191,
    )
    strokeLightning(hornBridge, Color(0xFFC084FC), (1.7f + energy * 0.9f) * s)
    // Rim & cross-edge Sakuga fractal lightning arcs + forked branches
    val arcCount = if (energy > 0.30f) 5 else 4
    for (k in 0 until arcCount) {
        val a1 = ((snapTick * 1.7f + k * 1.65f) % TAU)
        val a2 = a1 + 1.15f + (k % 2) * 0.55f
        val r1 = (REF_R + 3f) * s
        val r2 = (REF_R + 28f + (k % 2) * 16f) * s
        val pts = makeFractalBolt(
            cx + cos(a1) * r1, cy + sin(a1) * r1,
            cx + cos(a2) * r2, cy + sin(a2) * r2,
            (19f + energy * 13f) * s,
            (snapTick + 1) * 97 + k * 313,
        )
        strokeLightning(pts, if (k % 2 == 0) Color(0xFF38F9FF) else Color(0xFFC084FC), (1.9f + energy * 1.0f) * s)
        val mid = pts[pts.size / 2]
        val branch = makeFractalBolt(
            mid.x, mid.y,
            mid.x + cos(a2 + 0.55f) * 34f * s, mid.y + sin(a2 + 0.55f) * 34f * s,
            11f * s,
            (snapTick + 5) * 53 + k * 71,
        )
        strokeLightning(branch, Color(0xFF67E8F9), 1.15f * s)
    }
    // Crisp white electric sparks
    for (i in 0 until 8) {
        val a = ((snapTick * 2.3f + i * 0.82f) % TAU)
        val r = (REF_R + 12f + (i % 4) * 10f) * s
        drawStar4(cx + cos(a) * r, cy + sin(a) * r, (4f + (i % 2) * 2.5f) * s, Color.White, additive = true)
    }
}

// =========================================================================
// 3. KINTSUGI INK ULTRA — Sumi-e Splatter + Branching 24K Gold Veins + Tassel Seal
// =========================================================================
private fun DrawScope.drawKintsugiBack(cx: Float, cy: Float, s: Float, p: Float) {
    val pulse = 0.5f + 0.5f * sin(p * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFF5D08A).copy(alpha = 0.28f + pulse * 0.16f),
            0.58f to Color(0x28B45309),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 150f * s,
        ),
        radius = 150f * s,
        center = Offset(cx, cy),
    )
    // Hand-splattered calligraphic sumi-e ink droplets halo orbiting slowly
    for (i in 0 until 14) {
        val a = (i / 14f) * TAU + p * TAU * 0.5f
        val r = (REF_R + 28f + (i % 4) * 11f) * s
        val dx = cx + cos(a) * r
        val dy = cy + sin(a) * r
        drawCircle(Color(0xCC09090B), radius = (3.0f + (i % 3) * 2.4f) * s, center = Offset(dx, dy))
        if (i % 3 == 0) {
            drawCircle(Color(0x99FDE084), radius = (1.6f + (i % 2) * 1.0f) * s, center = Offset(dx + 2f * s, dy - 2f * s))
        }
    }
}

private fun DrawScope.drawKintsugiFront(cx: Float, cy: Float, s: Float, p: Float, hankoPaint: Paint) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFF5D08A), width = 2.4f)
    val brushRotDeg = p * 360f
    // Dual tapered Sumi-e brushstrokes + branching 24K gold kintsugi veins
    val strokes = arrayOf(0f to 206f, 196f to 134f)
    for ((offDeg, sweepTotal) in strokes) {
        val segs = 34
        for (i in 0 until segs) {
            val f = i.toFloat() / segs
            val startDeg = brushRotDeg + offDeg + f * sweepTotal
            val stepDeg = (1.35f / segs) * sweepTotal
            val taper = sin(f * PI.toFloat())
            val w = taper * (if (offDeg == 0f) 22f else 18f)
            if (w < 1f) continue
            val rr = (REF_R + 12f + sin(f * PI.toFloat() * 3f) * 3.8f) * s
            drawArc(
                color = Color(0xFF09090B),
                startAngle = startDeg,
                sweepAngle = stepDeg,
                useCenter = false,
                topLeft = Offset(cx - rr, cy - rr),
                size = Size(rr * 2f, rr * 2f),
                style = Stroke(width = (w + 3.5f) * s, cap = StrokeCap.Round),
            )
            val shine = 0.55f + 0.45f * sin(f * 10f - p * 2f * TAU)
            val veinR = rr + sin(f * 14f) * 2.6f * s
            drawArc(
                color = Color(0xFFFDE084).copy(alpha = (taper * (0.72f + shine * 0.28f)).coerceIn(0f, 1f)),
                startAngle = startDeg,
                sweepAngle = stepDeg,
                useCenter = false,
                topLeft = Offset(cx - veinR, cy - veinR),
                size = Size(veinR * 2f, veinR * 2f),
                style = Stroke(width = (w * 0.26f).coerceAtLeast(1.3f) * s, cap = StrokeCap.Round),
            )
            // Secondary fracture micro-vein
            if (i % 5 == 2 && taper > 0.4f) {
                val rad = startDeg * PI.toFloat() / 180f
                drawLine(
                    Color(0xFFFEF9C3).copy(alpha = taper * 0.85f),
                    Offset(cx + cos(rad) * veinR, cy + sin(rad) * veinR),
                    Offset(cx + cos(rad + 0.11f) * (veinR + 8f * s), cy + sin(rad + 0.11f) * (veinR + 8f * s)),
                    strokeWidth = 1.2f * s,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
    // Tumbling 24K gold leaf flakes
    for (i in 0 until 18) {
        val ang = (i / 18f - p) * TAU
        val rr = (REF_R + 12f + (i % 5) * 9.5f + sin(p * 2f * TAU + i * 1.4f) * 4.5f) * s
        val fx = cx + cos(ang) * rr
        val fy = cy + sin(ang) * rr
        val glint = abs(sin(p * 2f * TAU + i * 1.4f)).pow(3)
        val sz = (2.2f + (i % 3) * 1.6f) * s
        translate(fx, fy) {
            rotate(p * 360f + i * 25f, pivot = Offset.Zero) {
                drawRect(
                    color = if (glint > 0.72f) Color.White else Color(0xFFFBBF24).copy(alpha = 0.50f + glint * 0.50f),
                    topLeft = Offset(-sz, -sz * 0.45f),
                    size = Size(sz * 2f, sz * 0.9f),
                )
            }
        }
    }
    // Swaying Crimson Japanese Hanko Seal + double gold border + 5 silk tassels
    val sx = cx - REF_R * 0.82f * s
    val sy = cy + REF_R * 0.74f * s
    val swayDeg = sin(p * 2f * TAU) * 8.5f
    translate(sx, sy) {
        rotate(swayDeg, pivot = Offset.Zero) {
            drawLine(Color(0xFFEF4444), Offset(0f, -16f * s), Offset.Zero, strokeWidth = 2.4f * s)
            drawCircle(Color(0xFFFDE047), radius = 3.2f * s, center = Offset(0f, -2f * s))
            drawRoundRect(Color(0xFF991B1B), Offset(-14.5f * s, 0f), Size(29f * s, 29f * s), CornerRadius(5.5f * s, 5.5f * s))
            drawRoundRect(Color(0xFFDC2626), Offset(-13f * s, 1.5f * s), Size(26f * s, 26f * s), CornerRadius(4.5f * s, 4.5f * s))
            drawRect(Color(0xFFFEF08A), Offset(-9.5f * s, 5f * s), Size(19f * s, 19f * s), style = Stroke(width = 1.4f * s))
            hankoPaint.textSize = 14f * s
            drawContext.canvas.nativeCanvas.drawText("音", 0f, 19f * s, hankoPaint)
            for (dx in floatArrayOf(-5f, -2.5f, 0f, 2.5f, 5f)) {
                val tassel = Path().apply {
                    moveTo(dx * 0.55f * s, 29f * s)
                    quadraticTo((dx + sin(p * 2f * TAU + dx) * 3.5f) * s, 39f * s, dx * 1.45f * s, 49f * s)
                }
                drawPath(
                    tassel,
                    color = if (dx == 0f) Color(0xFFFDE047) else Color(0xFFF87171),
                    style = Stroke(width = 1.6f * s, cap = StrokeCap.Round),
                )
            }
        }
    }
}

// =========================================================================
// 4. BLOOD LYCORIS ULTRA — Blood Eclipse Moon + 3 Lush Spider Lilies + 10 Sweeping Stamens
// =========================================================================
private fun DrawScope.drawSpiderLilyUltra(x: Float, y: Float, s: Float, sc: Float, rotDeg: Float) {
    translate(x, y) {
        rotate(rotDeg, pivot = Offset.Zero) {
            for (i in 0 until 9) {
                rotate(i * 40f, pivot = Offset.Zero) {
                    val len = (36f + (i % 2) * 6f) * s * sc
                    val w = 7.8f * s * sc
                    val petal = Path().apply {
                        moveTo(0f, 0f)
                        cubicTo(len * 0.34f, -w * 1.15f, len * 0.78f, -w * 0.95f, len, -w * 0.35f)
                        cubicTo(len * 0.74f, w * 0.38f, len * 0.32f, w * 0.50f, 0f, 0f)
                        close()
                    }
                    drawPath(
                        petal,
                        brush = Brush.linearGradient(
                            0f to Color(0xFF450A0A),
                            0.38f to Color(0xFFDC2626),
                            0.82f to Color(0xFFFF3355),
                            1f to Color(0xFFFFE4E6),
                            start = Offset.Zero,
                            end = Offset(len, 0f),
                        ),
                    )
                    drawLine(Color(0x88FECDD3), Offset(3f * s * sc, 0f), Offset(len * 0.84f, -w * 0.25f), strokeWidth = 0.8f * s)
                }
            }
            drawCircle(Color(0xFF7F1D1D), radius = 6.5f * s * sc, center = Offset.Zero)
            drawCircle(Color(0xFFFDE047), radius = 3.8f * s * sc, center = Offset.Zero)
        }
    }
}

private fun DrawScope.drawLycorisBack(cx: Float, cy: Float, s: Float, p: Float) {
    val pulse = 0.5f + 0.5f * sin(p * 2f * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFEF4444).copy(alpha = 0.36f + pulse * 0.18f),
            0.55f to Color(0xFF7F1D1D).copy(alpha = 0.18f),
            1f to Color.Transparent,
            center = Offset(cx - 18f * s, cy - 22f * s),
            radius = 154f * s,
        ),
        radius = 154f * s,
        center = Offset(cx, cy),
    )
    // Blood Eclipse Crescent Moon + crimson corona ring behind top-left
    val mx = cx - 42f * s
    val my = cy - 48f * s
    val mr = 58f * s
    drawCircle(Color(0x44EF4444), radius = mr * 1.12f, center = Offset(mx, my), style = Stroke(width = 3.5f * s), blendMode = BlendMode.Plus)
    val moon = Path().apply {
        moveTo(mx + mr * 0.48f, my - mr * 0.88f)
        cubicTo(mx - mr * 0.86f, my - mr * 0.76f, mx - mr * 0.96f, my + mr * 0.74f, mx + mr * 0.48f, my + mr * 0.88f)
        cubicTo(mx - mr * 0.28f, my + mr * 0.50f, mx - mr * 0.28f, my - mr * 0.50f, mx + mr * 0.48f, my - mr * 0.88f)
        close()
    }
    drawPath(
        moon,
        brush = Brush.linearGradient(
            0f to Color(0xFFFECACA),
            0.40f to Color(0xFFEF4444),
            1f to Color(0xFF7F1D1D),
            start = Offset(mx - mr, my - mr),
            end = Offset(mx + mr, my + mr),
        ),
    )
    val sway = sin(p * TAU) * 5.5f
    drawSpiderLilyUltra(cx + 68f * s, cy - 54f * s, s, 1.08f, 18f + sway)
    drawSpiderLilyUltra(cx - 66f * s, cy + 54f * s, s, 1.22f, -24f - sway)
    drawSpiderLilyUltra(cx + 62f * s, cy + 62f * s, s, 0.82f, 44f + sway * 0.7f)
}

private fun DrawScope.drawLycorisFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFF4D6D), width = 2.6f)
    // 10 long sweeping whip-like crimson-gold Spider Lily stamens curling across foreground!
    val sway = sin(p * 2f * TAU) * 8f * s
    for (k in 0 until 10) {
        val fromLeft = k < 5
        val idx = k % 5
        val sx = cx + (if (fromLeft) -66f else 68f) * s
        val sy = cy + (if (fromLeft) 54f else -54f) * s
        val ex = cx + (if (fromLeft) -6f + idx * 18f else 10f - idx * 18f) * s + sway * (idx + 1) * 0.18f
        val ey = cy + (if (fromLeft) 80f - idx * 15f else -76f + idx * 16f) * s
        val cpx = (sx + ex) * 0.5f + (if (fromLeft) -18f else 18f) * s
        val cpy = (sy + ey) * 0.5f + (if (fromLeft) 30f else -30f) * s
        val stamen = Path().apply {
            moveTo(sx, sy)
            quadraticTo(cpx, cpy, ex, ey)
        }
        drawPath(stamen, color = Color(0xFFFB7185).copy(alpha = 0.88f), style = Stroke(width = 1.7f * s, cap = StrokeCap.Round))
        drawCircle(Color(0xFFFEF08A), radius = 3.2f * s, center = Offset(ex, ey), blendMode = BlendMode.Plus)
    }
    // Drifting crimson petals + spirit-fire hitodama motes
    for (i in 0 until 14) {
        val life = (p + i / 14f) % 1f
        val px = cx + (96f - life * 204f) * s
        val py = cy + (-76f + life * 168f + sin(p * 2f * TAU + i * 1.7f) * 18f) * s
        val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        translate(px, py) {
            rotate(p * 360f + i * 32f, pivot = Offset.Zero) {
                val pth = Path().apply {
                    moveTo(-8f * s, 0f)
                    quadraticTo(0f, -4.6f * s, 8f * s, 0f)
                    quadraticTo(0f, 3.8f * s, -8f * s, 0f)
                    close()
                }
                drawPath(pth, color = (if (i % 3 == 0) Color(0xFFFCA5A5) else Color(0xFFFF2E55)).copy(alpha = a * 0.94f))
            }
        }
    }
}

// =========================================================================
// 5. AZURE INK DRAGON ULTRA — 18-Scale Jade Dragon Body + Cloud Scrolls + Antlered Head + Pearl
// =========================================================================
private fun DrawScope.drawCloudScroll(x: Float, y: Float, s: Float, sc: Float) {
    val c = Color(0x5299F6E4)
    drawOval(c, Offset(x - 26f * s * sc, y - 9f * s * sc), Size(52f * s * sc, 18f * s * sc))
    drawCircle(c, radius = 11f * s * sc, center = Offset(x - 10f * s * sc, y - 6f * s * sc))
    drawCircle(c, radius = 13f * s * sc, center = Offset(x + 8f * s * sc, y - 7f * s * sc))
    drawArc(
        color = Color(0x88CCFBF1),
        startAngle = 180f,
        sweepAngle = 210f,
        useCenter = false,
        topLeft = Offset(x - 18f * s * sc, y - 10f * s * sc),
        size = Size(20f * s * sc, 14f * s * sc),
        style = Stroke(width = 1.6f * s, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawAzurDragonBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFF2DD4BF).copy(alpha = 0.34f),
            0.55f to Color(0xFF0F766E).copy(alpha = 0.18f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 152f * s,
        ),
        radius = 152f * s,
        center = Offset(cx, cy),
    )
    // Layered Eastern Jade Cloud Scrolls behind
    val drift = sin(p * TAU) * 5f * s
    drawCloudScroll(cx - 82f * s + drift, cy - 52f * s, s, 1.05f)
    drawCloudScroll(cx + 84f * s - drift, cy - 46f * s, s, 0.95f)
    drawCloudScroll(cx - 72f * s - drift, cy + 64f * s, s, 0.90f)
    // 18 Overlapping Scalloped Jade Dragon Scales coiling behind top-left to right!
    for (i in 0 until 18) {
        val f = i / 17f
        val deg = 175f + f * 215f
        val rad = deg * PI.toFloat() / 180f
        val rr = (REF_R + 30f + sin(f * PI.toFloat() * 3f + p * 2f * TAU) * 7f) * s
        val sx = cx + cos(rad) * rr
        val sy = cy + sin(rad) * rr
        val scaleR = (10f + sin(f * PI.toFloat()) * 6.5f) * s
        // Golden dorsal spine flame
        if (i % 2 == 0) {
            val fx = cx + cos(rad) * (rr + scaleR + 11f * s)
            val fy = cy + sin(rad) * (rr + scaleR + 11f * s)
            drawLine(Color(0xFFFDE047), Offset(sx, sy), Offset(fx, fy), strokeWidth = 3.2f * s, cap = StrokeCap.Round)
        }
        drawCircle(Color(0xFF064E3B), radius = scaleR + 2.2f * s, center = Offset(sx, sy))
        drawCircle(
            brush = Brush.radialGradient(
                0f to Color(0xFF99F6E4),
                0.55f to Color(0xFF14B8A6),
                1f to Color(0xFF0F766E),
                center = Offset(sx - scaleR * 0.25f, sy - scaleR * 0.25f),
                radius = scaleR,
            ),
            radius = scaleR,
            center = Offset(sx, sy),
        )
        drawCircle(Color(0x99FDE047), radius = scaleR * 0.72f, center = Offset(sx, sy), style = Stroke(width = 1.1f * s))
    }
}

private fun DrawScope.drawAzurDragonFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF2DD4BF), width = 2.6f)
    // Dragon Tail Tip curling back across bottom-left foreground!
    val tailWag = sin(p * 2f * TAU) * 6f * s
    val tail = Path().apply {
        moveTo(cx - 84f * s, cy + 36f * s)
        cubicTo(cx - 72f * s, cy + 78f * s + tailWag, cx - 34f * s, cy + 92f * s, cx - 10f * s, cy + 78f * s - tailWag * 0.5f)
    }
    drawPath(tail, color = Color(0xFF064E3B), style = Stroke(width = 11f * s, cap = StrokeCap.Round))
    drawPath(tail, color = Color(0xFF2DD4BF), style = Stroke(width = 6.5f * s, cap = StrokeCap.Round))
    drawPath(tail, color = Color(0xFFFDE047), style = Stroke(width = 1.8f * s, cap = StrokeCap.Round))

    // Fierce Sculpted Eastern Dragon Head surging across bottom-right foreground!
    val bob = sin(p * 2f * TAU) * 3.8f * s
    val hx = cx + 52f * s
    val hy = cy + 54f * s + bob
    translate(hx, hy) {
        rotate(-24f + sin(p * TAU) * 4.5f, pivot = Offset.Zero) {
            // Branching 24K Gold Stag Antlers
            drawLine(Color(0xFFFDE047), Offset(6f * s, -9f * s), Offset(32f * s, -34f * s), strokeWidth = 3.8f * s, cap = StrokeCap.Round)
            drawLine(Color(0xFFFEF9C3), Offset(18f * s, -20f * s), Offset(16f * s, -36f * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)
            drawLine(Color(0xFFFDE047), Offset(14f * s, -4f * s), Offset(38f * s, -18f * s), strokeWidth = 2.8f * s, cap = StrokeCap.Round)
            // Flowing turquoise-gold mane behind jaw
            val mane = Path().apply {
                moveTo(12f * s, 6f * s)
                cubicTo(34f * s, 14f * s, 44f * s, 2f * s, 32f * s, -10f * s)
                close()
            }
            drawPath(mane, color = Color(0xFF0D9488))
            // Sculpted Dragon Snout
            val head = Path().apply {
                moveTo(-30f * s, 2f * s)
                cubicTo(-18f * s, -15f * s, 14f * s, -15f * s, 26f * s, -2f * s)
                cubicTo(16f * s, 13f * s, -12f * s, 15f * s, -30f * s, 2f * s)
                close()
            }
            drawPath(
                head,
                brush = Brush.linearGradient(
                    0f to Color(0xFFCCFBF1),
                    0.45f to Color(0xFF14B8A6),
                    1f to Color(0xFF064E3B),
                    start = Offset(-30f * s, 0f),
                    end = Offset(26f * s, 0f),
                ),
            )
            drawPath(head, color = Color(0xFFFDE047), style = Stroke(width = 1.8f * s))
            // Blazing golden dragon eye + brow ridge
            drawCircle(Color(0xFFF59E0B), radius = 4.5f * s, center = Offset(-4f * s, -3f * s))
            drawCircle(Color.White, radius = 2.1f * s, center = Offset(-4.5f * s, -3.5f * s))
            // Twin flowing 24K golden whiskers
            for (wy in floatArrayOf(-1f, 1f)) {
                val whisk = Path().apply {
                    moveTo(-25f * s, wy * 3.5f * s)
                    cubicTo(-46f * s, wy * 18f * s + bob, -62f * s, -wy * 14f * s, -82f * s, wy * 9f * s - bob)
                }
                drawPath(whisk, color = Color(0xFFFDE047), style = Stroke(width = 2.2f * s, cap = StrokeCap.Round))
            }
        }
    }
    // Orbiting Luminous Dragon Pearl (龍珠) with comet sparkle trail!
    for (tr in 5 downTo 0) {
        val pearlAng = (p - tr * 0.025f) * TAU
        val px = cx + cos(pearlAng) * (REF_R + 20f) * s
        val py = cy + sin(pearlAng) * (REF_R + 20f) * s
        if (tr == 0) {
            drawCircle(
                brush = Brush.radialGradient(
                    0f to Color.White,
                    0.32f to Color(0xFFFEF08A),
                    0.68f to Color(0xFF2DD4BF).copy(alpha = 0.65f),
                    1f to Color.Transparent,
                    center = Offset(px, py),
                    radius = 18f * s,
                ),
                radius = 18f * s,
                center = Offset(px, py),
                blendMode = BlendMode.Plus,
            )
            drawStar4(px, py, 11f * s, Color.White, additive = true)
        } else {
            drawCircle(
                Color(0xFF5EEAD4).copy(alpha = (1f - tr / 6f) * 0.55f),
                radius = (7f - tr) * s,
                center = Offset(px, py),
                blendMode = BlendMode.Plus,
            )
        }
    }
}

// =========================================================================
// 6. CYBER MECHA ULTRA — Master-Grade 3-Blade Vernier Wings + Psychoframe + 3-Tier V-Fin + HUD
// =========================================================================
private fun DrawScope.drawMechaWingUltra(cx: Float, cy: Float, s: Float, side: Float, thrust: Float) {
    translate(cx, cy) {
        scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
            // Blade 1: Upper swept titanium wing with cyan psychoframe slit
            val w1 = Path().apply {
                moveTo(50f * s, -22f * s)
                lineTo(142f * s, -86f * s)
                lineTo(150f * s, -58f * s)
                lineTo(82f * s, 2f * s)
                close()
            }
            drawPath(
                w1,
                brush = Brush.linearGradient(
                    0f to Color(0xFF94A3B8),
                    0.45f to Color(0xFFF8FAFC),
                    1f to Color(0xFF38BDF8),
                    start = Offset(50f * s, -22f * s),
                    end = Offset(150f * s, -86f * s),
                ),
            )
            drawPath(w1, color = Color(0xFF0F172A), style = Stroke(width = 1.6f * s))
            drawLine(Color(0xFF38F9FF), Offset(72f * s, -22f * s), Offset(138f * s, -68f * s), strokeWidth = 3.2f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
            // Blade 2: Mid cobalt-steel stabilizer wing
            val w2 = Path().apply {
                moveTo(60f * s, -2f * s)
                lineTo(146f * s, -22f * s)
                lineTo(138f * s, 4f * s)
                lineTo(64f * s, 14f * s)
                close()
            }
            drawPath(w2, color = Color(0xFF1E3A8A))
            drawPath(w2, color = Color(0xFF38F9FF), style = Stroke(width = 1.5f * s))
            // Blade 3: Lower thruster vernier pod
            val w3 = Path().apply {
                moveTo(56f * s, 16f * s)
                lineTo(128f * s, 32f * s)
                lineTo(114f * s, 54f * s)
                lineTo(54f * s, 34f * s)
                close()
            }
            drawPath(w3, color = Color(0xFF0F172A))
            drawPath(w3, color = Color(0xFFFACC15), style = Stroke(width = 1.4f * s))
            // Pulsing dual plasma afterburner plumes!
            val jetLen = (32f + thrust * 26f) * s
            val outerJet = Path().apply {
                moveTo(96f * s, 38f * s)
                lineTo(96f * s + jetLen * 0.58f, 38f * s + jetLen)
                lineTo(74f * s, 35f * s)
                close()
            }
            drawPath(outerJet, color = Color(0xFF38F9FF).copy(alpha = 0.72f), blendMode = BlendMode.Plus)
            val innerJet = Path().apply {
                moveTo(90f * s, 37f * s)
                lineTo(90f * s + jetLen * 0.36f, 37f * s + jetLen * 0.65f)
                lineTo(80f * s, 36f * s)
                close()
            }
            drawPath(innerJet, color = Color.White.copy(alpha = 0.92f), blendMode = BlendMode.Plus)
        }
    }
}

private fun DrawScope.drawCyberMechaBack(cx: Float, cy: Float, s: Float, p: Float) {
    val thrust = 0.5f + 0.5f * sin(p * 4f * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFF38F9FF).copy(alpha = 0.30f + thrust * 0.16f),
            0.62f to Color(0xFF1D4ED8).copy(alpha = 0.18f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 152f * s,
        ),
        radius = 152f * s,
        center = Offset(cx, cy),
    )
    drawMechaWingUltra(cx, cy, s, -1f, thrust)
    drawMechaWingUltra(cx, cy, s, 1f, thrust)
}

private fun DrawScope.drawCyberMechaFront(cx: Float, cy: Float, s: Float, p: Float) {
    // Segmented armored titanium + glowing psychoframe rim
    drawAvatarSpecRim(cx, cy, s, Color(0xFFF8FAFC), width = 2.8f)
    val rot = p * 360f
    for (k in 0 until 4) {
        drawArc(
            color = Color(0xFF38F9FF).copy(alpha = 0.90f),
            startAngle = rot + k * 90f,
            sweepAngle = 28f,
            useCenter = false,
            topLeft = Offset(cx - (REF_R + 9f) * s, cy - (REF_R + 9f) * s),
            size = Size((REF_R + 9f) * 2f * s, (REF_R + 9f) * 2f * s),
            style = Stroke(width = 3.2f * s, cap = StrokeCap.Butt),
        )
        // Tactical HUD tick marks
        val rad = (rot + k * 90f + 45f) * PI.toFloat() / 180f
        drawLine(
            Color(0xFFFACC15),
            Offset(cx + cos(rad) * (REF_R + 5f) * s, cy + sin(rad) * (REF_R + 5f) * s),
            Offset(cx + cos(rad) * (REF_R + 14f) * s, cy + sin(rad) * (REF_R + 14f) * s),
            strokeWidth = 2.2f * s,
        )
    }
    // Iconic Master-Grade 3-Tier Gold V-Fin Crown!
    val vy = cy - REF_R * s - 4f * s
    for (side in floatArrayOf(-1f, 1f)) {
        translate(cx, vy) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
                // Upper secondary white-silver antenna
                val subFin = Path().apply {
                    moveTo(4f * s, -4f * s)
                    lineTo(54f * s, -54f * s)
                    lineTo(48f * s, -36f * s)
                    lineTo(10f * s, 4f * s)
                    close()
                }
                drawPath(subFin, color = Color(0xFFF8FAFC))
                drawPath(subFin, color = Color(0xFF0F172A), style = Stroke(width = 1.2f * s))
                // Primary beveled 24K Gold V-Fin blade
                val mainFin = Path().apply {
                    moveTo(0f, 4f * s)
                    lineTo(82f * s, -44f * s)
                    lineTo(72f * s, -20f * s)
                    lineTo(6f * s, 16f * s)
                    close()
                }
                drawPath(
                    mainFin,
                    brush = Brush.linearGradient(
                        0f to Color(0xFF92400E),
                        0.45f to Color(0xFFFACC15),
                        1f to Color(0xFFFEF9C3),
                        start = Offset.Zero,
                        end = Offset(82f * s, -44f * s),
                    ),
                )
                drawPath(mainFin, color = Color(0xFF0F172A), style = Stroke(width = 1.5f * s))
                drawLine(Color.White.copy(alpha = 0.85f), Offset(6f * s, 6f * s), Offset(72f * s, -34f * s), strokeWidth = 1.2f * s)
            }
        }
    }
    // Central crimson-emerald targeting camera crest
    val brow = Path().apply {
        moveTo(cx, vy - 15f * s)
        lineTo(cx + 11f * s, vy + 2f * s)
        lineTo(cx, vy + 18f * s)
        lineTo(cx - 11f * s, vy + 2f * s)
        close()
    }
    drawPath(brow, color = Color(0xFFDC2626))
    drawPath(brow, color = Color(0xFFFECACA), style = Stroke(width = 1.4f * s))
    drawCircle(Color(0xFF4ADE80), radius = 3.5f * s, center = Offset(cx, vy + 2f * s), blendMode = BlendMode.Plus)
    // Bottom cyan thruster readout chevron + sparks
    val ch = Path().apply {
        moveTo(cx - 26f * s, cy + (REF_R + 10f) * s)
        lineTo(cx, cy + (REF_R + 24f) * s)
        lineTo(cx + 26f * s, cy + (REF_R + 10f) * s)
    }
    drawPath(ch, color = Color(0xFF38F9FF), style = Stroke(width = 2.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Miter))
}

// =========================================================================
// 7. MIDNIGHT MOTH ULTRA — Stained-Glass Venation + 4 Crescent Eyespots + 3D Stardust Ring
// =========================================================================
private fun DrawScope.drawMothWingUltra(cx: Float, cy: Float, s: Float, side: Float, flap: Float) {
    translate(cx, cy) {
        scale(scaleX = side * (0.94f + flap * 0.08f), scaleY = 1f, pivot = Offset.Zero) {
            rotate(flap * 6.5f, pivot = Offset.Zero) {
                // Upper forewing with velvet indigo-violet-pearl gradient
                val fore = Path().apply {
                    moveTo(34f * s, -8f * s)
                    cubicTo(78f * s, -94f * s, 152f * s, -88f * s, 150f * s, -22f * s)
                    cubicTo(144f * s, 18f * s, 96f * s, 28f * s, 40f * s, 12f * s)
                    close()
                }
                drawPath(
                    fore,
                    brush = Brush.linearGradient(
                        0f to Color(0xFF1E1B4B),
                        0.45f to Color(0xFF4338CA),
                        0.82f to Color(0xFFA78BFA),
                        1f to Color(0xFFF1F5F9),
                        start = Offset(34f * s, 0f),
                        end = Offset(150f * s, -56f * s),
                    ),
                )
                drawPath(fore, color = Color(0xFFE2E8F0).copy(alpha = 0.82f), style = Stroke(width = 1.8f * s))
                // Stained-glass silver wing venation lines!
                for (vy in floatArrayOf(-54f, -34f, -14f, 4f)) {
                    val vein = Path().apply {
                        moveTo(42f * s, 0f)
                        quadraticTo(90f * s, vy * 0.6f * s, 138f * s, vy * s)
                    }
                    drawPath(vein, color = Color(0x66E0E7FF), style = Stroke(width = 1.1f * s))
                }
                // Lower swallowtail hindwing with graceful ribbon tail
                val hind = Path().apply {
                    moveTo(36f * s, 12f * s)
                    cubicTo(100f * s, 20f * s, 122f * s, 68f * s, 94f * s, 122f * s)
                    cubicTo(78f * s, 92f * s, 62f * s, 74f * s, 30f * s, 46f * s)
                    close()
                }
                drawPath(
                    hind,
                    brush = Brush.linearGradient(
                        0f to Color(0xFF1E1B4B),
                        0.65f to Color(0xFF4C1D95),
                        1f to Color(0xFFC4B5FD),
                        start = Offset(36f * s, 12f * s),
                        end = Offset(94f * s, 122f * s),
                    ),
                )
                drawPath(hind, color = Color(0xFFC4B5FD).copy(alpha = 0.78f), style = Stroke(width = 1.4f * s))
                // Primary Iridescent Lunar Eyespot (forewing)
                val ex = 104f * s
                val ey = -34f * s
                drawCircle(Color(0xFF090D18), radius = 15.5f * s, center = Offset(ex, ey))
                drawCircle(Color(0xFF38F9FF), radius = 11f * s, center = Offset(ex, ey), style = Stroke(width = 2.4f * s))
                drawCircle(Color(0xFFC084FC), radius = 7f * s, center = Offset(ex, ey), style = Stroke(width = 1.6f * s))
                drawCircle(Color(0xFFF8FAFC), radius = 4.2f * s, center = Offset(ex - 2f * s, ey - 2f * s))
                // Secondary eyespot (hindwing)
                drawCircle(Color(0xFF090D18), radius = 8.5f * s, center = Offset(78f * s, 50f * s))
                drawCircle(Color(0xFFA78BFA), radius = 5.5f * s, center = Offset(78f * s, 50f * s), style = Stroke(width = 1.6f * s))
                drawCircle(Color.White, radius = 2.2f * s, center = Offset(78f * s, 50f * s))
            }
        }
    }
}

private fun DrawScope.drawMidnightMothBack(cx: Float, cy: Float, s: Float, p: Float) {
    val flap = sin(p * 2f * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFA78BFA).copy(alpha = 0.34f),
            0.6f to Color(0xFF312E81).copy(alpha = 0.22f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 152f * s,
        ),
        radius = 152f * s,
        center = Offset(cx, cy),
    )
    drawMothWingUltra(cx, cy, s, -1f, flap)
    drawMothWingUltra(cx, cy, s, 1f, flap)
    drawTilted3DRingHalf(cx, cy, s, 126f, 34f, 14f, true, Color(0xFFC4B5FD), Color.White, 2.8f, p, 14, 1f)
    // Triple-Moon Goddess Silver Crest above avatar
    val my = cy - (REF_R + 26f) * s + sin(p * 2f * TAU) * 3f * s
    drawCircle(Color(0xFFF8FAFC), radius = 8.5f * s, center = Offset(cx, my))
    drawCircle(Color(0x66A78BFA), radius = 14f * s, center = Offset(cx, my), blendMode = BlendMode.Plus)
    for (side in floatArrayOf(-1f, 1f)) {
        drawArc(
            color = Color(0xFFE2E8F0),
            startAngle = if (side < 0f) 115f else -65f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(cx + side * 22f * s - 10f * s, my - 10f * s),
            size = Size(20f * s, 20f * s),
            style = Stroke(width = 2.6f * s, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawMidnightMothFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFE2E8F0), width = 2.4f)
    drawTilted3DRingHalf(cx, cy, s, 126f, 34f, 14f, false, Color(0xFFC4B5FD), Color.White, 3.0f, p, 14, 1f)
    // Delicate feathery silver antennae arching over top rim
    for (side in floatArrayOf(-1f, 1f)) {
        val ant = Path().apply {
            moveTo(cx + side * 12f * s, cy - REF_R * s)
            cubicTo(cx + side * 28f * s, cy - (REF_R + 34f) * s, cx + side * 50f * s, cy - (REF_R + 42f) * s, cx + side * 60f * s, cy - (REF_R + 26f) * s)
        }
        drawPath(ant, color = Color(0xFFF1F5F9), style = Stroke(width = 2.0f * s, cap = StrokeCap.Round))
    }
    // Glowing moonlit stardust band sweeping across foreground
    for (i in 0 until 14) {
        val f = (i / 14f + p) % 1f
        val ang = f * PI.toFloat()
        val rr = (REF_R + 12f + sin(f * PI.toFloat() * 4f) * 8f) * s
        val sx = cx + cos(ang) * rr * 1.18f
        val sy = cy + sin(ang) * rr * 0.54f + 22f * s
        val a = sin(f * PI.toFloat()).coerceIn(0f, 1f)
        if (i % 3 == 0) drawStar4(sx, sy, 7.2f * s * a, Color.White.copy(alpha = a), additive = true)
        else drawCircle(Color(0xFFC4B5FD).copy(alpha = a * 0.88f), radius = 2.5f * s, center = Offset(sx, sy), blendMode = BlendMode.Plus)
    }
}

// =========================================================================
// 8. GOTHIC CRIMSON ROSE ULTRA — Stained-Glass Cathedral Arch + Candles + Sculpted Velvet Roses
// =========================================================================
private fun DrawScope.drawVelvetRoseUltra(x: Float, y: Float, s: Float, sc: Float) {
    val b = 22f * s * sc
    // Dark emerald-obsidian rose leaves peeking beneath petals
    for (leafDeg in floatArrayOf(-145f, -35f, 85f)) {
        translate(x, y) {
            rotate(leafDeg, pivot = Offset.Zero) {
                val lf = Path().apply {
                    moveTo(0f, 0f)
                    cubicTo(b * 0.55f, -b * 0.45f, b * 1.15f, -b * 0.30f, b * 1.45f, 0f)
                    cubicTo(b * 1.15f, b * 0.30f, b * 0.55f, b * 0.45f, 0f, 0f)
                    close()
                }
                drawPath(lf, color = Color(0xFF064E3B))
                drawPath(lf, color = Color(0xFF34D399).copy(alpha = 0.45f), style = Stroke(width = 0.9f * s))
            }
        }
    }
    // 3 rings of sculpted overlapping crescent Bézier velvet petals (ZERO flat circles!)
    val tiers = arrayOf(
        Triple(5, b * 0.95f, Color(0xFF4C0519) to Color(0xFF9F1239)),
        Triple(5, b * 0.66f, Color(0xFF881337) to Color(0xFFE11D48)),
        Triple(4, b * 0.40f, Color(0xFFBE123C) to Color(0xFFFB7185)),
    )
    tiers.forEachIndexed { tIdx, (count, rad, cols) ->
        val baseOff = tIdx * 34f
        for (i in 0 until count) {
            translate(x, y) {
                rotate(baseOff + i * (360f / count), pivot = Offset.Zero) {
                    val petal = Path().apply {
                        moveTo(-rad * 0.42f, -rad * 0.15f)
                        cubicTo(-rad * 0.65f, -rad * 0.98f, rad * 0.65f, -rad * 0.98f, rad * 0.42f, -rad * 0.15f)
                        cubicTo(rad * 0.22f, -rad * 0.38f, -rad * 0.22f, -rad * 0.38f, -rad * 0.42f, -rad * 0.15f)
                        close()
                    }
                    drawPath(
                        petal,
                        brush = Brush.verticalGradient(
                            0f to cols.second,
                            1f to cols.first,
                            startY = -rad,
                            endY = 0f,
                        ),
                    )
                    drawPath(petal, color = Color(0x66FFE4E6), style = Stroke(width = 0.85f * s))
                }
            }
        }
    }
    // Luminous ruby spiral rose heart
    drawArc(
        color = Color(0xFFFFE4E6),
        startAngle = 25f,
        sweepAngle = 230f,
        useCenter = false,
        topLeft = Offset(x - b * 0.18f, y - b * 0.18f),
        size = Size(b * 0.36f, b * 0.36f),
        style = Stroke(width = 1.6f * s, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawGothicRoseBack(cx: Float, cy: Float, s: Float, p: Float) {
    val pulse = 0.5f + 0.5f * sin(p * 2f * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFE11D48).copy(alpha = 0.32f + pulse * 0.16f),
            0.58f to Color(0xFF581C87).copy(alpha = 0.24f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 152f * s,
        ),
        radius = 152f * s,
        center = Offset(cx, cy),
    )
    // Stained-glass Gothic rose-window spokes behind upper arch
    for (i in 0 until 8) {
        val rad = (-165f + i * 21.4f) * PI.toFloat() / 180f
        drawLine(
            Color(0x55C084FC),
            Offset(cx + cos(rad) * REF_R * s, cy + sin(rad) * REF_R * s),
            Offset(cx + cos(rad) * 116f * s, cy + sin(rad) * 116f * s),
            strokeWidth = 1.8f * s,
        )
    }
    // Ornate Wrought-Iron Gothic Cathedral Spire Arch (outer + inner lancet tracery)
    val archOuter = Path().apply {
        moveTo(cx - 94f * s, cy + 74f * s)
        cubicTo(cx - 104f * s, cy - 36f * s, cx - 58f * s, cy - 96f * s, cx, cy - 134f * s)
        cubicTo(cx + 58f * s, cy - 96f * s, cx + 104f * s, cy - 36f * s, cx + 94f * s, cy + 74f * s)
    }
    drawPath(archOuter, color = Color(0xFF09090B), style = Stroke(width = 10f * s, cap = StrokeCap.Round))
    drawPath(archOuter, color = Color(0xFFA855F7).copy(alpha = 0.78f), style = Stroke(width = 2.4f * s, cap = StrokeCap.Round))
    // Cathedral finial cross jewel at apex
    drawLine(Color(0xFFE9D5FF), Offset(cx, cy - 146f * s), Offset(cx, cy - 122f * s), strokeWidth = 2.6f * s, cap = StrokeCap.Round)
    drawLine(Color(0xFFE9D5FF), Offset(cx - 8f * s, cy - 137f * s), Offset(cx + 8f * s, cy - 137f * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)
    // Sharp Gothic thorns + twin flickering amethyst spectral candle wisps
    for (side in floatArrayOf(-1f, 1f)) {
        val fx = cx + side * 86f * s
        val fy = cy - 42f * s + sin(p * 3f * TAU + side) * 3f * s
        drawCircle(Color(0x66C084FC), radius = 14f * s, center = Offset(fx, fy), blendMode = BlendMode.Plus)
        val flame = Path().apply {
            moveTo(fx, fy - 14f * s)
            quadraticTo(fx + 6f * s, fy, fx, fy + 6f * s)
            quadraticTo(fx - 6f * s, fy, fx, fy - 14f * s)
            close()
        }
        drawPath(flame, color = Color(0xFFF5D0FE), blendMode = BlendMode.Plus)
    }
}

private fun DrawScope.drawGothicRoseFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFF43F5E), width = 2.5f)
    // Foreground twisted briar thorn vine
    val vine = Path().apply {
        moveTo(cx - 76f * s, cy + 32f * s)
        cubicTo(cx - 34f * s, cy + 92f * s, cx + 40f * s, cy + 90f * s, cx + 78f * s, cy + 30f * s)
    }
    drawPath(vine, color = Color(0xFF09090B), style = Stroke(width = 6.2f * s, cap = StrokeCap.Round))
    drawPath(vine, color = Color(0xFFBE123C), style = Stroke(width = 1.8f * s, cap = StrokeCap.Round))
    // 3 Sculpted Multi-Petal Velvet Crimson Roses!
    drawVelvetRoseUltra(cx - 56f * s, cy + 50f * s, s, 1.15f)
    drawVelvetRoseUltra(cx - 24f * s, cy + 72f * s, s, 0.82f)
    drawVelvetRoseUltra(cx + 58f * s, cy - 48f * s, s, 0.96f)
    // Falling ruby petals + violet spectral motes
    for (i in 0 until 12) {
        val life = (p + i / 12f) % 1f
        val px = cx + (sin(i * 4.7f) * 90f + sin(p * 2f * TAU + i) * 12f) * s
        val py = cy + (-88f + life * 190f) * s
        val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        drawCircle(
            color = (if (i % 2 == 0) Color(0xFFE11D48) else Color(0xFFC084FC)).copy(alpha = a * 0.92f),
            radius = (2.3f + (i % 3) * 1.0f) * s,
            center = Offset(px, py),
            blendMode = BlendMode.Plus,
        )
    }
}

// =========================================================================
// 9. CYBER NEKO PRO ULTRA — Multi-Panel Mecha Cat Ears + Piercings + 5-Band EQ + Holo Ribbons & Bell
// =========================================================================
private fun DrawScope.drawCyberCatEarUltra(cx: Float, cy: Float, s: Float, side: Float, eq: Float, phaseShift: Float) {
    translate(cx, cy) {
        scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
            translate(38f * s, -48f * s) {
                val outer = Path().apply {
                    moveTo(-20f * s, 16f * s)
                    lineTo(26f * s, -62f * s)
                    lineTo(46f * s, 12f * s)
                    close()
                }
                drawPath(
                    outer,
                    brush = Brush.linearGradient(
                        0f to Color(0xFF090D16),
                        0.65f to Color(0xFF1E293B),
                        1f to Color(0xFF0F172A),
                        start = Offset(-16f * s, 16f * s),
                        end = Offset(30f * s, -60f * s),
                    ),
                )
                drawPath(outer, color = Color(0xFF38F9FF), style = Stroke(width = 2.2f * s, join = StrokeJoin.Round))
                // Inner glowing holographic cavity
                val inner = Path().apply {
                    moveTo(-6f * s, 8f * s)
                    lineTo(22f * s, -42f * s)
                    lineTo(34f * s, 6f * s)
                    close()
                }
                drawPath(
                    inner,
                    brush = Brush.linearGradient(
                        0f to Color(0xFFFF4D9D).copy(alpha = 0.65f + eq * 0.35f),
                        1f to Color(0xFF38F9FF).copy(alpha = 0.85f),
                        start = Offset(14f * s, 8f * s),
                        end = Offset(22f * s, -42f * s),
                    ),
                )
                // 5 animated neon EQ LED bars inside ear!
                for (bar in 0 until 5) {
                    val by = (2f - bar * 7.2f) * s
                    val level = 0.55f + 0.45f * sin(phaseShift + bar * 1.1f)
                    val bw = (20f - bar * 3.2f) * level * s
                    drawLine(
                        color = if (bar >= 3) Color(0xFFFEF08A) else Color.White,
                        start = Offset(16f * s - bw * 0.5f, by),
                        end = Offset(16f * s + bw * 0.5f, by),
                        strokeWidth = 2.2f * s,
                        cap = StrokeCap.Round,
                    )
                }
                // Twin silver cyber ear-piercing rings on left ear (side < 0)
                if (side < 0f) {
                    for (ry in floatArrayOf(-26f, -15f)) {
                        drawCircle(Color(0xFFF8FAFC), radius = 4.6f * s, center = Offset(36f * s, ry * s), style = Stroke(width = 1.9f * s))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawNeonNekoBack(cx: Float, cy: Float, s: Float, p: Float) {
    val eq = 0.5f + 0.5f * sin(p * 4f * TAU)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFFFF4D9D).copy(alpha = 0.34f + eq * 0.18f),
            0.55f to Color(0xFF38F9FF).copy(alpha = 0.24f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 152f * s,
        ),
        radius = 152f * s,
        center = Offset(cx, cy),
    )
    drawCyberCatEarUltra(cx, cy, s, -1f, eq, p * 4f * TAU)
    drawCyberCatEarUltra(cx, cy, s, 1f, 1f - eq * 0.45f, p * 4f * TAU + 1.6f)
}

private fun DrawScope.drawNeonNekoFront(cx: Float, cy: Float, s: Float, p: Float) {
    val eq = 0.5f + 0.5f * sin(p * 4f * TAU)
    // Chromatic Neon Cyber Double-Rim
    drawCircle(Color(0x8838F9FF), (REF_R + 2f) * s, Offset(cx + 2f * s, cy), style = Stroke(width = 2.4f * s), blendMode = BlendMode.Plus)
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFF4D9D), width = 2.8f)
    // 6 Animated Audio-Wave Holo Whiskers
    for (side in floatArrayOf(-1f, 1f)) {
        for (i in 0 until 3) {
            val yOff = (i - 1) * 14f * s
            val wavePulse = 0.5f + 0.5f * sin(p * 4f * TAU + i * 1.4f)
            val len = (36f + (if (i == 1) 14f else 0f) + wavePulse * 11f) * s
            val x0 = cx + side * (REF_R - 4f) * s
            val x1 = cx + side * (REF_R + len) * s
            val col = if (i % 2 == 0) Color(0xFF38F9FF) else Color(0xFFFF4D9D)
            drawLine(col.copy(alpha = 0.45f), Offset(x0, cy + yOff), Offset(x1, cy + yOff + (i - 1) * 6f * s), strokeWidth = 5.5f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
            drawLine(Color.White, Offset(x0, cy + yOff), Offset(x1, cy + yOff + (i - 1) * 6f * s), strokeWidth = 1.9f * s, cap = StrokeCap.Round)
        }
    }
    // Cyber Choker Collar + Fluttering Neon Ribbons + 3D Golden Bell
    drawArc(
        color = Color(0xFF09090B),
        startAngle = 52f,
        sweepAngle = 76f,
        useCenter = false,
        topLeft = Offset(cx - (REF_R + 5f) * s, cy - (REF_R + 5f) * s),
        size = Size((REF_R + 5f) * 2f * s, (REF_R + 5f) * 2f * s),
        style = Stroke(width = 8f * s, cap = StrokeCap.Round),
    )
    val bellY = cy + (REF_R + 10f) * s
    val sway = sin(p * 2f * TAU) * 13f
    // Fluttering twin cyber silk ribbons
    for (side in floatArrayOf(-1f, 1f)) {
        val rib = Path().apply {
            moveTo(cx, bellY - 2f * s)
            quadraticTo(cx + side * 24f * s, bellY + 12f * s + sin(p * 2f * TAU + side) * 6f * s, cx + side * 36f * s, bellY + 28f * s)
        }
        drawPath(rib, color = if (side < 0f) Color(0xFFFF4D9D) else Color(0xFF38F9FF), style = Stroke(width = 3.2f * s, cap = StrokeCap.Round))
    }
    translate(cx, bellY) {
        rotate(sway, pivot = Offset(0f, -6f * s)) {
            drawCircle(
                brush = Brush.radialGradient(
                    0f to Color.White,
                    0.35f to Color(0xFFFEF08A),
                    0.72f to Color(0xFFFACC15),
                    1f to Color(0xFFB45309),
                    center = Offset(-3.5f * s, 2f * s),
                    radius = 13f * s,
                ),
                radius = 12f * s,
                center = Offset(0f, 6f * s),
            )
            drawLine(Color(0xFF78350F), Offset(-8f * s, 10f * s), Offset(8f * s, 10f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
            drawCircle(Color(0xFF78350F), radius = 2.6f * s, center = Offset(0f, 10f * s))
        }
    }
}

// =========================================================================
// 10. CHRONO ASTRAL CLOCK ULTRA — 4 Tourbillon Gears + Ruby Bearings + 3D Runic Time Ring + Filigree Hands
// =========================================================================
private fun DrawScope.drawTourbillonGear(x: Float, y: Float, r: Float, teeth: Int, rotDeg: Float, col: Color, s: Float) {
    translate(x, y) {
        rotate(rotDeg, pivot = Offset.Zero) {
            drawCircle(col.copy(alpha = 0.20f), radius = r * 0.78f, center = Offset.Zero)
            drawCircle(col, radius = r * 0.78f, center = Offset.Zero, style = Stroke(width = 4.6f * s))
            drawCircle(col, radius = r * 0.34f, center = Offset.Zero, style = Stroke(width = 2.6f * s))
            for (i in 0 until 5) {
                val a = (i * 72f) * PI.toFloat() / 180f
                drawLine(col, Offset(cos(a) * r * 0.34f, sin(a) * r * 0.34f), Offset(cos(a) * r * 0.78f, sin(a) * r * 0.78f), strokeWidth = 2.5f * s)
            }
            for (i in 0 until teeth) {
                val a = (i.toFloat() / teeth) * TAU
                drawLine(col, Offset(cos(a) * r * 0.80f, sin(a) * r * 0.80f), Offset(cos(a) * r * 1.02f, sin(a) * r * 1.02f), strokeWidth = 4.2f * s, cap = StrokeCap.Butt)
            }
            // Gleaming Swiss Watchmaker Ruby Jewel Bearing at center!
            drawCircle(Color(0xFFBE123C), radius = r * 0.18f, center = Offset.Zero)
            drawCircle(Color(0xFFFDA4AF), radius = r * 0.08f, center = Offset(-r * 0.05f, -r * 0.05f))
        }
    }
}

private fun DrawScope.drawChronoClockBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0xFF60A5FA).copy(alpha = 0.34f),
            0.55f to Color(0xFFFDE047).copy(alpha = 0.20f),
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = 152f * s,
        ),
        radius = 152f * s,
        center = Offset(cx, cy),
    )
    // 4 interlocking tourbillon skeleton gears with ruby bearings!
    drawTourbillonGear(cx - 66f * s, cy - 52f * s, 48f * s, 14, p * 360f, Color(0xDDFACC15), s)
    drawTourbillonGear(cx + 70f * s, cy - 40f * s, 40f * s, 12, -p * 360f, Color(0xDD60A5FA), s)
    drawTourbillonGear(cx + 60f * s, cy + 62f * s, 36f * s, 10, p * 360f * 2f, Color(0xDDFDE047), s)
    drawTourbillonGear(cx - 64f * s, cy + 56f * s, 30f * s, 10, -p * 360f * 2f, Color(0xDDF59E0B), s)
    // Back half of 3D Eldritch Runic Time-Ring
    drawTilted3DRingHalf(cx, cy, s, 134f, 36f, -16f, true, Color(0xFF60A5FA), Color(0xFFFEF08A), 3.6f, p, 16, 1f)
}

private fun DrawScope.drawChronoClockFront(cx: Float, cy: Float, s: Float, p: Float) {
    // Precision Sapphire-Gold Astronomical Bezel
    drawCircle(Color(0xCC1E3A8A), radius = (REF_R + 10.5f) * s, center = Offset(cx, cy), style = Stroke(width = 8f * s))
    drawCircle(Color(0xFFFDE047), radius = (REF_R + 14.5f) * s, center = Offset(cx, cy), style = Stroke(width = 2.0f * s))
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFDE047), width = 2.2f)
    // 12 precision watch indices + 4 diamond cardinal jewels
    for (i in 0 until 12) {
        val a = (i / 12f) * TAU
        if (i % 3 == 0) {
            drawStar4(cx + cos(a) * (REF_R + 10.5f) * s, cy + sin(a) * (REF_R + 10.5f) * s, 6.5f * s, Color.White, additive = true)
        } else {
            drawLine(
                Color(0xFFFDE047),
                Offset(cx + cos(a) * (REF_R + 7f) * s, cy + sin(a) * (REF_R + 7f) * s),
                Offset(cx + cos(a) * (REF_R + 13.5f) * s, cy + sin(a) * (REF_R + 13.5f) * s),
                strokeWidth = 1.7f * s,
                cap = StrokeCap.Round,
            )
        }
    }
    // Front half of 3D Eldritch Runic Time-Ring sweeping cleanly IN FRONT of avatar!
    drawTilted3DRingHalf(cx, cy, s, 134f, 36f, -16f, false, Color(0xFF60A5FA), Color(0xFFFEF08A), 3.8f, p, 16, 1f)
    // Sculpted Cathedral Filigree Golden Hands anchored on bottom tourbillon dial
    val pivot = Offset(cx, cy + (REF_R + 10.5f) * s)
    val minAng = -PI.toFloat() / 2f + p * TAU
    val hrAng = -PI.toFloat() / 2f + p * TAU * 2f
    drawLine(Color(0xFFFEF08A), pivot, Offset(pivot.x + cos(minAng) * 32f * s, pivot.y + sin(minAng) * 32f * s), strokeWidth = 2.6f * s, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFEF08A), radius = 3.5f * s, center = Offset(pivot.x + cos(minAng) * 20f * s, pivot.y + sin(minAng) * 20f * s), style = Stroke(width = 1.5f * s))
    drawLine(Color(0xFF60A5FA), pivot, Offset(pivot.x + cos(hrAng) * 22f * s, pivot.y + sin(hrAng) * 22f * s), strokeWidth = 2.0f * s, cap = StrokeCap.Round)
    drawCircle(Color(0xFFBE123C), radius = 4.2f * s, center = pivot)
    drawStar4(pivot.x, pivot.y, 9f * s, Color.White, additive = true)
    // Golden hourglass chrono-sand sparks
    for (i in 0 until 12) {
        val life = (p * 2f + i / 12f) % 1f
        val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        val ang = (i / 12f + p) * TAU
        val rr = (REF_R + 19f + (i % 3) * 8.5f) * s
        drawCircle(
            color = (if (i % 2 == 0) Color(0xFFFEF08A) else Color(0xFF93C5FD)).copy(alpha = a * 0.92f),
            radius = 2.1f * s,
            center = Offset(cx + cos(ang) * rr, cy + sin(ang) * rr),
            blendMode = BlendMode.Plus,
        )
    }
}

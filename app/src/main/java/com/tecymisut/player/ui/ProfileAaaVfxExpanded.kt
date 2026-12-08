package com.tecymisut.player.ui

import android.graphics.Bitmap
import android.graphics.Paint as AndroidPaint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate as drawRotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.ProfileCardEffect
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

internal enum class ExpandedFrameRigType {
    WING_FLAP,
    OUTER_WAVE,
    CLOUD_SWAY,
    CRYSTAL_PULSE,
    COSMIC_ORBIT,
    MECHA_HUD,
    CLOCKWORK_ORBIT,
    CREATURE_BREATH,
}

internal data class ExpandedFrameSpec(
    val rig: ExpandedFrameRigType,
    val c0: Color,
    val c1: Color,
    val extra: String,
)

/** Bảng rig 35 Khung AVT nghệ thuật còn lại — kết hợp 10 khung chủ lực thành 45/45 khung AAA toàn app! */
internal val EXPANDED_FRAME_SPECS: Map<AvatarFrame, ExpandedFrameSpec> = mapOf(
    // 1) WING_FLAP
    AvatarFrame.ROYAL_DRAGON to ExpandedFrameSpec(ExpandedFrameRigType.WING_FLAP, Color(0xFF1ED760), Color(0xFFFFD54F), "lightning"),
    AvatarFrame.VALKYRIE_WING to ExpandedFrameSpec(ExpandedFrameRigType.WING_FLAP, Color(0xFFFFD54F), Color(0xFFFFFFFF), "feathers"),
    AvatarFrame.PHARAOH_SUN to ExpandedFrameSpec(ExpandedFrameRigType.WING_FLAP, Color(0xFFFFD54F), Color(0xFF38BDF8), "suncrest"),
    AvatarFrame.ANGEL_SERAPH to ExpandedFrameSpec(ExpandedFrameRigType.WING_FLAP, Color(0xFFFFFFFF), Color(0xFFBAE6FD), "seraph"),
    AvatarFrame.SOLAR_PHOENIX to ExpandedFrameSpec(ExpandedFrameRigType.WING_FLAP, Color(0xFFFFD54F), Color(0xFFFF6D00), "embers"),
    AvatarFrame.MECHA_WING_ZERO to ExpandedFrameSpec(ExpandedFrameRigType.WING_FLAP, Color(0xFF38F9FF), Color(0xFFFFD54F), "mecha"),

    // 2) OUTER_WAVE
    AvatarFrame.HELLFIRE_VORTEX to ExpandedFrameSpec(ExpandedFrameRigType.OUTER_WAVE, Color(0xFFFF2E93), Color(0xFFC084FC), "embers"),
    AvatarFrame.INK_ECLIPSE to ExpandedFrameSpec(ExpandedFrameRigType.OUTER_WAVE, Color(0xFF67E8F9), Color(0xFFFFFFFF), "ink"),
    AvatarFrame.SOUL_SYMPHONY to ExpandedFrameSpec(ExpandedFrameRigType.OUTER_WAVE, Color(0xFF1ED760), Color(0xFFFF4D6D), "notes"),
    AvatarFrame.SYNTHWAVE_80S to ExpandedFrameSpec(ExpandedFrameRigType.OUTER_WAVE, Color(0xFFFF2E93), Color(0xFF00F5D4), "neon"),
    AvatarFrame.OCEAN_KOI to ExpandedFrameSpec(ExpandedFrameRigType.OUTER_WAVE, Color(0xFFFF8A00), Color(0xFF22D3EE), "bubbles"),
    AvatarFrame.MAGMA_TITAN to ExpandedFrameSpec(ExpandedFrameRigType.OUTER_WAVE, Color(0xFFFF5722), Color(0xFFFFC107), "magma"),
    AvatarFrame.SHADOW_NINJA to ExpandedFrameSpec(ExpandedFrameRigType.OUTER_WAVE, Color(0xFF818CF8), Color(0xFFE0E7FF), "shuriken"),

    // 3) CLOUD_SWAY
    AvatarFrame.MOONLIGHT_CLOUD to ExpandedFrameSpec(ExpandedFrameRigType.CLOUD_SWAY, Color(0xFFE0E7FF), Color(0xFFC4B5FD), "moon"),
    AvatarFrame.CORAL_MERMAID to ExpandedFrameSpec(ExpandedFrameRigType.CLOUD_SWAY, Color(0xFF2DD4BF), Color(0xFFF9A8D4), "bubbles"),
    AvatarFrame.LOTUS_LANTERN to ExpandedFrameSpec(ExpandedFrameRigType.CLOUD_SWAY, Color(0xFFFFB74D), Color(0xFFFF85B3), "lantern"),
    AvatarFrame.EMERALD_ELF to ExpandedFrameSpec(ExpandedFrameRigType.CLOUD_SWAY, Color(0xFF10B981), Color(0xFFFDE68A), "fireflies"),

    // 4) CRYSTAL_PULSE
    AvatarFrame.CRYSTAL_PRISM to ExpandedFrameSpec(ExpandedFrameRigType.CRYSTAL_PULSE, Color(0xFF38F9FF), Color(0xFFE879F9), "prism"),
    AvatarFrame.BUTTERFLY_FAIRY to ExpandedFrameSpec(ExpandedFrameRigType.CRYSTAL_PULSE, Color(0xFF38F9FF), Color(0xFFFF85B3), "fairy"),
    AvatarFrame.CHERRY_SODA to ExpandedFrameSpec(ExpandedFrameRigType.CRYSTAL_PULSE, Color(0xFFFF4D8D), Color(0xFFFFE066), "fizzy"),
    AvatarFrame.AMETHYST_GEODE to ExpandedFrameSpec(ExpandedFrameRigType.CRYSTAL_PULSE, Color(0xFFC084FC), Color(0xFFF5D0FE), "prism"),

    // 5) COSMIC_ORBIT
    AvatarFrame.COSMIC_NEBULA to ExpandedFrameSpec(ExpandedFrameRigType.COSMIC_ORBIT, Color(0xFFC084FC), Color(0xFF38BDF8), "planets"),
    AvatarFrame.GALAXY_ASTRO to ExpandedFrameSpec(ExpandedFrameRigType.COSMIC_ORBIT, Color(0xFF60A5FA), Color(0xFFFDE047), "planets"),
    AvatarFrame.CELESTIAL_ECLIPSE to ExpandedFrameSpec(ExpandedFrameRigType.COSMIC_ORBIT, Color(0xFFFFD54F), Color(0xFFFF6D00), "eclipse"),

    // 6) MECHA_HUD
    AvatarFrame.CYBER_MECHA to ExpandedFrameSpec(ExpandedFrameRigType.MECHA_HUD, Color(0xFF00F5D4), Color(0xFFFF30A8), "vents"),
    AvatarFrame.PIXEL_ARCADE to ExpandedFrameSpec(ExpandedFrameRigType.MECHA_HUD, Color(0xFF1ED760), Color(0xFFFFD54F), "pixel"),
    AvatarFrame.TOXIC_BIO to ExpandedFrameSpec(ExpandedFrameRigType.MECHA_HUD, Color(0xFF84CC16), Color(0xFFFACC15), "toxic"),

    // 7) CLOCKWORK_ORBIT
    AvatarFrame.CHRONO_MASTER to ExpandedFrameSpec(ExpandedFrameRigType.CLOCKWORK_ORBIT, Color(0xFFFFD54F), Color(0xFF38BDF8), "chrono"),
    AvatarFrame.STEAMPUNK_GEAR to ExpandedFrameSpec(ExpandedFrameRigType.CLOCKWORK_ORBIT, Color(0xFFF59E0B), Color(0xFFFDE68A), "steam"),
    AvatarFrame.VINYL_DJ to ExpandedFrameSpec(ExpandedFrameRigType.CLOCKWORK_ORBIT, Color(0xFFFFD54F), Color(0xFF1ED760), "vinyl"),
    AvatarFrame.ARCANE_MAESTRO to ExpandedFrameSpec(ExpandedFrameRigType.CLOCKWORK_ORBIT, Color(0xFFC084FC), Color(0xFFFFD54F), "arcane"),
    AvatarFrame.TAROT_MYSTIC to ExpandedFrameSpec(ExpandedFrameRigType.CLOCKWORK_ORBIT, Color(0xFFEAB308), Color(0xFFA855F7), "tarot"),

    // 8) CREATURE_BREATH
    AvatarFrame.FROST_WYRM to ExpandedFrameSpec(ExpandedFrameRigType.CREATURE_BREATH, Color(0xFF7DD3FC), Color(0xFFE0F2FE), "wyrm"),
    AvatarFrame.BLOOD_MOON to ExpandedFrameSpec(ExpandedFrameRigType.CREATURE_BREATH, Color(0xFFFF1744), Color(0xFFFF8A80), "bloodmoon"),
    AvatarFrame.VAMPIRE_ROSE to ExpandedFrameSpec(ExpandedFrameRigType.CREATURE_BREATH, Color(0xFFFF1744), Color(0xFFFDA4AF), "rose"),
)

private fun DrawScope.drawGlowDot(cx: Float, cy: Float, r: Float, core: Color, mid: Color, alpha: Float = 1f) {
    if (r <= 0.5f || alpha <= 0.01f) return
    val a = alpha.coerceIn(0f, 1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(core.copy(alpha = core.alpha * a), mid.copy(alpha = mid.alpha * a * 0.65f), Color.Transparent),
            center = Offset(cx, cy),
            radius = r,
        ),
        radius = r,
        center = Offset(cx, cy),
        blendMode = BlendMode.Plus,
    )
}

internal fun DrawScope.drawExpandedRiggedFrame(
    frame: AvatarFrame,
    bmp: Bitmap,
    phase: Float,
    tRad: Float,
    pulse: Float,
    padX: Float,
    padY: Float,
    dim: Float,
    cx: Float,
    cy: Float,
    verts10: FloatArray,
    paint: AndroidPaint,
) {
    val spec = EXPANDED_FRAME_SPECS[frame] ?: return
    val c0 = spec.c0
    val c1 = spec.c1
    val extra = spec.extra

    when (spec.rig) {
        ExpandedFrameRigType.WING_FLAP -> {
            val flap = sin(tRad * 2f) * 0.036f + sin(tRad * 6f) * 0.006f
            val spread = (0.5f + 0.5f * sin(tRad * 2f)) * 0.022f
            AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                val dx = u - 0.5f
                val w = AaaVfxMath.smoothstep(0.34f, 0.49f, abs(dx))
                (sign(dx) * spread * w) to (-flap * w * (0.65f + 0.35f * (0.5f - v)))
            }
        }

        ExpandedFrameRigType.OUTER_WAVE -> {
            val isMagma = extra == "magma"
            AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                val d = hypot((u - 0.5f).toDouble(), (v - 0.5f).toDouble()).toFloat()
                var w = AaaVfxMath.smoothstep(0.36f, 0.49f, d)
                if (isMagma && v < 0.25f) w *= 0.25f
                val ox = (sin(v * 16f + tRad * 4f) * 0.018f + cos(u * 14f - tRad * 3f) * 0.008f) * w
                val oy = (cos(u * 15f - tRad * 4f) * 0.016f - 0.008f) * w
                ox to oy
            }
        }

        ExpandedFrameRigType.CLOUD_SWAY -> {
            val sway = sin(tRad * 2f) * 0.022f
            val lift = cos(tRad * 2f) * 0.014f
            AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                val d = hypot((u - 0.5f).toDouble(), (v - 0.5f).toDouble()).toFloat()
                val w = AaaVfxMath.smoothstep(0.35f, 0.49f, d) * (if (extra == "moon") AaaVfxMath.smoothstep(0.45f, 0.65f, v) else 1f)
                (sway * sin(v * 6f + 0.5f) * w) to (lift * w)
            }
        }

        ExpandedFrameRigType.CRYSTAL_PULSE -> {
            val breathe = sin(tRad * 2f) * 0.024f
            AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                val dx = u - 0.5f
                val dy = v - 0.5f
                val d = hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1e-4f)
                val w = AaaVfxMath.smoothstep(0.37f, 0.50f, d)
                ((dx / d) * breathe * w) to ((dy / d) * breathe * w)
            }
        }

        ExpandedFrameRigType.COSMIC_ORBIT -> {
            val rock = sin(tRad * 2f) * 0.018f
            AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                val dx = u - 0.5f
                val dy = v - 0.5f
                val d = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                val w = AaaVfxMath.smoothstep(0.37f, 0.50f, d)
                (-dy * rock * w * 1.4f) to (dx * rock * w * 1.4f)
            }
        }

        ExpandedFrameRigType.MECHA_HUD -> {
            val pump = (0.5f + 0.5f * sin(tRad * 3f)).pow(2) * 0.024f
            AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                val dx = u - 0.5f
                val dy = v - 0.5f
                val wSide = AaaVfxMath.smoothstep(0.37f, 0.49f, abs(dx)) * (1f - AaaVfxMath.smoothstep(0.26f, 0.42f, abs(dy)))
                val wTopBot = if (extra == "pixel") AaaVfxMath.smoothstep(0.37f, 0.49f, abs(dy)) * (1f - AaaVfxMath.smoothstep(0.22f, 0.36f, abs(dx))) else 0f
                (sign(dx) * pump * wSide) to (sign(dy) * pump * wTopBot)
            }
        }

        ExpandedFrameRigType.CLOCKWORK_ORBIT -> {
            val tick = sin(tRad * 2f) * 0.014f
            AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                val dx = u - 0.5f
                val dy = v - 0.5f
                val d = hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1e-4f)
                val w = AaaVfxMath.smoothstep(0.38f, 0.50f, d)
                ((dx / d) * tick * w) to ((dy / d) * tick * w)
            }
        }

        ExpandedFrameRigType.CREATURE_BREATH -> {
            val bob = sin(tRad * 2f) * 0.020f
            AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                val d = hypot((u - 0.5f).toDouble(), (v - 0.5f).toDouble()).toFloat()
                if (extra == "wyrm") {
                    val w = AaaVfxMath.smoothstep(0.52f, 0.70f, u) * (1f - AaaVfxMath.smoothstep(0.34f, 0.50f, v)) * AaaVfxMath.smoothstep(0.32f, 0.44f, d)
                    (sin(tRad * 3f + v * 8f) * 0.014f * w) to (bob * w)
                } else {
                    val w = AaaVfxMath.smoothstep(0.37f, 0.49f, d)
                    (sign(u - 0.5f) * bob * 0.5f * w) to (bob * 0.6f * w)
                }
            }
        }
    }

    drawIntoCanvas { canvas ->
        canvas.nativeCanvas.drawBitmapMesh(bmp, 10, 10, verts10, 0, null, 0, paint)
    }

    // Lớp VFX đặc trưng cho từng nhóm khung (BlendMode.Plus)
    when (extra) {
        "lightning", "mecha" -> {
            val tick = (phase * 36f).toInt()
            if (sin(tRad * 5f) > -0.15f) {
                drawBranchingLightning(cx, padY + 0.12f * dim, padX + 0.12f * dim, padY + 0.34f * dim, dim * 0.07f, 2, tick * 7 + 1, c0.copy(alpha = 0.9f), dim * 0.014f)
                drawBranchingLightning(cx, padY + 0.12f * dim, padX + 0.88f * dim, padY + 0.34f * dim, dim * 0.07f, 2, tick * 11 + 3, c1.copy(alpha = 0.9f), dim * 0.014f)
            }
            drawAaaStar(cx, padY + 0.12f * dim, dim * (0.045f + 0.025f * pulse), Color.White)
            drawAaaStar(cx, padY + 0.88f * dim, dim * (0.040f + 0.020f * (1f - pulse)), c0)
        }

        "suncrest", "seraph", "eclipse", "moon" -> {
            val gy = padY + 0.11f * dim
            drawGlowDot(cx, gy, dim * (0.08f + 0.03f * pulse), Color.White, c0, 0.80f + 0.18f * pulse)
            drawAaaStar(cx, gy, dim * (0.055f + 0.030f * pulse), Color.White)
            for (i in 0 until 6) {
                val ang = tRad + i * (PI.toFloat() / 3f)
                val rad = dim * (0.45f + 0.03f * sin(tRad * 2f + i))
                val a = 0.5f + 0.5f * sin(tRad * 3f + i * 1.4f)
                drawAaaStar(cx + cos(ang) * rad, cy + sin(ang) * rad, dim * 0.028f * a, (if (i % 2 == 0) c0 else c1).copy(alpha = a))
            }
        }

        "feathers", "rose", "bloodmoon" -> {
            if (extra == "bloodmoon" || extra == "rose") {
                drawGlowDot(cx, padY + 0.11f * dim, dim * (0.075f + 0.025f * pulse), Color.White, c0, 0.74f + 0.22f * pulse)
            }
            for (i in 0 until 7) {
                val life = ((phase + i / 7f) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val side = if (i % 2 == 0) -1f else 1f
                val px = cx + side * dim * (0.38f + 0.10f * sin(tRad + i)) - life * dim * 0.10f
                val py = padY + (0.16f + life * 0.74f) * dim
                drawSakuraPetal(px, py, dim * 0.030f, phase * 360f + i * 50f, abs(cos(tRad * 2f + i)), (if (i % 2 == 0) c0 else c1).copy(alpha = a * 0.92f))
            }
        }

        "prism", "fairy", "fizzy" -> {
            listOf(0.5f to 0.08f, 0.92f to 0.5f, 0.5f to 0.92f, 0.08f to 0.5f).forEachIndexed { idx, (px, py) ->
                val p = 0.4f + 0.6f * sin(tRad * 3f + idx * 1.57f)
                drawAaaStar(padX + px * dim, padY + py * dim, dim * (0.038f + 0.028f * p), if (idx % 2 == 0) Color.White else c1)
            }
            for (i in 0 until 8) {
                val life = ((phase * 2f + i / 8f) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val ang = (i / 8f) * 2f * PI.toFloat() + tRad
                val rad = dim * (0.43f + life * 0.09f)
                drawCircle(
                    color = (if (i % 2 == 0) c0 else c1).copy(alpha = a * 0.88f),
                    radius = dim * 0.016f * a,
                    center = Offset(cx + cos(ang) * rad, cy + sin(ang) * rad - (if (extra == "fizzy") life * dim * 0.10f else 0f)),
                    blendMode = BlendMode.Plus,
                )
            }
        }

        "planets", "chrono", "vinyl", "arcane", "tarot" -> {
            for (k in 0..1) {
                val ang = tRad * (if (k == 0) 2f else -1f) + k * PI.toFloat()
                val rx = dim * 0.47f
                val ry = dim * (if (extra == "planets") 0.41f else 0.47f)
                val ox = cx + cos(ang) * rx
                val oy = cy + sin(ang) * ry
                drawGlowDot(ox, oy, dim * 0.055f, Color.White, if (k == 0) c0 else c1, 0.90f)
                drawAaaStar(ox, oy, dim * 0.045f, Color.White)
            }
            if (extra == "chrono") {
                drawGlowDot(cx, padY + 0.11f * dim, dim * (0.065f + 0.02f * pulse), Color.White, c1, 0.85f)
            }
        }

        "vents", "pixel", "toxic" -> {
            val a = 0.55f + 0.45f * sin(tRad * 4f)
            listOf(Triple(0.08f, 0.5f, c0), Triple(0.92f, 0.5f, c1), Triple(0.5f, 0.08f, c0), Triple(0.5f, 0.92f, c1)).forEach { (lx, ly, col) ->
                drawGlowDot(padX + lx * dim, padY + ly * dim, dim * 0.055f, Color.White, col, a * 0.85f)
            }
            drawArc(
                color = c0.copy(alpha = 0.74f),
                startAngle = phase * 360f * 2f,
                sweepAngle = 52f,
                useCenter = false,
                topLeft = Offset(cx - dim * 0.46f, cy - dim * 0.46f),
                size = Size(dim * 0.92f, dim * 0.92f),
                style = Stroke(width = (dim * 0.016f).coerceAtLeast(1.8f), cap = StrokeCap.Round),
                blendMode = BlendMode.Plus,
            )
        }

        "wyrm" -> {
            val ex = padX + 0.76f * dim
            val ey = padY + 0.25f * dim
            drawGlowDot(ex, ey, dim * (0.075f + 0.025f * pulse), Color.White, Color(0xFF38F9FF), 0.92f)
            for (i in 0 until 6) {
                val life = ((phase * 2f + i / 6f) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val px = padX + (0.60f + 0.28f * sin(i * 2.3f + tRad)) * dim
                val py = padY + (0.42f - life * 0.36f) * dim
                drawAaaStar(px, py, dim * 0.032f * a, (if (i % 2 == 0) c0 else Color.White).copy(alpha = a))
            }
        }

        else -> {
            for (i in 0 until 10) {
                val life = ((phase * 2f + i / 10f) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val ang = (i / 10f) * 2f * PI.toFloat() + tRad
                val rad = dim * (0.44f + 0.04f * sin(tRad * 2f + i))
                val fx = cx + cos(ang) * rad
                val fy = cy + sin(ang) * rad - life * dim * 0.09f
                if (extra == "shuriken" || extra == "notes" || extra == "fireflies") {
                    drawAaaStar(fx, fy, dim * 0.032f * a, (if (i % 2 == 0) c0 else c1).copy(alpha = a * 0.92f))
                } else {
                    drawCircle(
                        color = (if (i % 2 == 0) c0 else c1).copy(alpha = a * 0.88f),
                        radius = dim * (0.014f + (i % 3) * 0.005f) * a,
                        center = Offset(fx, fy),
                        blendMode = BlendMode.Plus,
                    )
                }
            }
        }
    }
}

/** 25 Hiệu ứng Thẻ Profile VFX AAA mở rộng (cùng 6 thẻ chủ lực = 31/31 hiệu ứng thẻ toàn app, chuẩn hoá DPI bằng s). */
internal fun DrawScope.drawExpandedAaaCard(
    effect: ProfileCardEffect,
    phase: Float,
    tRad: Float,
    pulse: Float,
    lowSpec: Boolean,
    s: Float,
) {
    val w = this.size.width
    val h = this.size.height
    if (w <= 4f || h <= 4f) return
    val twoPi = 2f * PI.toFloat()

    fun fillAtmo(cx: Float, cy: Float, rad: Float, c0: Color, c1: Color) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(c0, c1, Color.Transparent),
                center = Offset(cx, cy),
                radius = rad,
            )
        )
    }

    when (effect) {
        ProfileCardEffect.CARD_STARFALL_AURORA -> {
            fillAtmo(w * 0.75f, h * 0.18f, max(w * 0.7f, h), Color(0xFF38F9FF).copy(alpha = 0.26f + 0.08f * pulse), Color(0xFF8B5CF6).copy(alpha = 0.20f))
            for (r in 0..1) {
                val baseY = h * (0.28f + r * 0.24f)
                val step = (w / 24f).coerceAtLeast(10f)
                val path = Path().apply {
                    moveTo(0f, baseY)
                    var x = 0f
                    while (x <= w + step) {
                        val cx = min(x, w)
                        val y = baseY + sin((cx / w) * 6f + tRad * (1f + r) + r) * h * 0.14f
                        lineTo(cx, y)
                        x += step
                    }
                }
                drawPath(path, color = (if (r == 0) Color(0xFF38F9FF) else Color(0xFFC084FC)).copy(alpha = 0.34f), style = Stroke(width = 24f * s, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
            }
            val stars = if (lowSpec) 4 else 7
            for (i in 0 until stars) {
                val life = ((phase * 2f + i * 0.19f) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val sx = w * (0.25f + ((i * 37) % 75) / 100f)
                val px = sx - life * w * 0.42f
                val py = -10f * s + life * h * 1.15f
                val col = if (i % 2 == 0) Color(0xFF38F9FF) else Color(0xFFC084FC)
                drawLine(
                    brush = Brush.linearGradient(listOf(Color.Transparent, col.copy(alpha = a * 0.88f), Color.White.copy(alpha = a)), start = Offset(px + 42f * s, py - 24f * s), end = Offset(px, py)),
                    start = Offset(px + 42f * s, py - 24f * s),
                    end = Offset(px, py),
                    strokeWidth = 2.4f * s,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Plus,
                )
                drawAaaStar(px, py, 6.5f * s * a, Color.White.copy(alpha = a))
            }
        }

        ProfileCardEffect.CARD_ICE_SHARDS -> {
            fillAtmo(w * 0.82f, h * 0.22f, max(w * 0.65f, h), Color(0xFF7DD3FC).copy(alpha = 0.34f + 0.08f * pulse), Color(0xFF0EA5E9).copy(alpha = 0.18f))
            val n = if (lowSpec) 8 else 18
            for (i in 0 until n) {
                val life = ((phase + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val px = w * (0.10f + ((i * 47) % 90) / 100f) - life * w * 0.25f
                val py = -12f * s + life * (h + 24f * s)
                val len = (14f + (i % 4) * 6f) * s
                val shard = Path().apply {
                    moveTo(0f, -len * 0.5f)
                    lineTo(len * 0.22f, 0f)
                    lineTo(0f, len * 0.5f)
                    lineTo(-len * 0.22f, 0f)
                    close()
                }
                withTransform({
                    translate(px, py)
                    rotate(-26f + sin(tRad + i) * 9f, Offset.Zero)
                }) {
                    drawPath(shard, color = (if (i % 2 == 0) Color(0xFF38BDF8) else Color(0xFFE0F2FE)).copy(alpha = a * 0.86f), blendMode = BlendMode.Plus)
                }
            }
        }

        ProfileCardEffect.CARD_NEON_PAWS -> {
            fillAtmo(w * 0.80f, h * 0.30f, max(w * 0.6f, h), Color(0xFFFF4DCA).copy(alpha = 0.30f + 0.08f * pulse), Color(0xFF00F5D4).copy(alpha = 0.16f))
            val n = if (lowSpec) 5 else 10
            for (i in 0 until n) {
                val life = ((phase + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val px = w * (0.12f + ((i * 23) % 78) / 100f)
                val py = h * (0.20f + ((i * 37) % 64) / 100f)
                val col = (if (i % 2 == 0) Color(0xFFFF4DCA) else Color(0xFF00F5D4)).copy(alpha = a * 0.86f)
                val r = 7.5f * s
                withTransform({
                    translate(px, py)
                    rotate(if (i % 2 == 0) 20f else -20f, Offset.Zero)
                }) {
                    drawOval(color = col, topLeft = Offset(-r * 0.95f, -r * 0.27f), size = Size(r * 1.9f, r * 1.44f), blendMode = BlendMode.Plus)
                    listOf(-0.95f to -0.3f, -0.35f to -0.78f, 0.35f to -0.78f, 0.95f to -0.3f).forEach { (tx, ty) ->
                        drawOval(color = col, topLeft = Offset((tx - 0.34f) * r, (ty - 0.42f) * r), size = Size(r * 0.68f, r * 0.84f), blendMode = BlendMode.Plus)
                    }
                }
            }
        }

        ProfileCardEffect.CARD_FLOATING_LANTERNS -> {
            fillAtmo(w * 0.78f, h * 0.75f, max(w * 0.65f, h), Color(0xFFFFB74D).copy(alpha = 0.34f + 0.10f * pulse), Color(0xFFB45309).copy(alpha = 0.20f))
            val n = if (lowSpec) 7 else 14
            for (i in 0 until n) {
                val life = ((phase + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val x = w * (0.08f + ((i * 41) % 86) / 100f) + sin(tRad + i) * 14f * s
                val y = h + 16f * s - life * (h + 34f * s)
                val lw = (9f + (i % 3) * 3f) * s
                val lh = lw * 1.25f
                drawGlowDot(x, y, lw * 2.2f, Color(0xFFFFEBAA), Color(0xFFFF8A00), a * 0.75f)
                val body = Path().apply {
                    moveTo(x - lw * 0.5f, y - lh * 0.5f)
                    lineTo(x + lw * 0.5f, y - lh * 0.5f)
                    lineTo(x + lw * 0.36f, y + lh * 0.5f)
                    lineTo(x - lw * 0.36f, y + lh * 0.5f)
                    close()
                }
                drawPath(body, color = Color(0xFFFFB040).copy(alpha = a * 0.92f), blendMode = BlendMode.Plus)
                drawCircle(color = Color(0xFFFFFADC).copy(alpha = a), radius = lw * 0.22f, center = Offset(x, y + lh * 0.2f), blendMode = BlendMode.Plus)
            }
        }

        ProfileCardEffect.CARD_FAIRY_POLLEN -> {
            fillAtmo(w * 0.72f, h * 0.35f, max(w * 0.65f, h), Color(0xFFE879F9).copy(alpha = 0.30f + 0.08f * pulse), Color(0xFF38F9FF).copy(alpha = 0.18f))
            val step = (w / 24f).coerceAtLeast(10f)
            val ribbon = Path().apply {
                var x = 0f
                var first = true
                while (x <= w + step) {
                    val cx = min(x, w)
                    val y = h * 0.52f + sin((cx / w) * 9f - tRad * 2f) * h * 0.24f
                    if (first) { moveTo(cx, y); first = false } else lineTo(cx, y)
                    x += step
                }
            }
            drawPath(ribbon, color = Color(0xFFE879F9).copy(alpha = 0.28f), style = Stroke(width = 14f * s, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
            val n = if (lowSpec) 10 else 22
            for (i in 0 until n) {
                val life = ((phase + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val x = ((life * 1.1f + (i * 0.17f)) % 1f) * w
                val y = h * 0.50f + sin((x / w) * 9f - tRad * 2f + i * 0.3f) * h * 0.28f + cos(tRad * 2f + i) * 10f * s
                val col = when (i % 3) { 0 -> Color(0xFFFFE082); 1 -> Color(0xFF38F9FF); else -> Color(0xFFE879F9) }
                drawAaaStar(x, y, (4f + (i % 3) * 2.2f) * s * a, col.copy(alpha = a * 0.94f))
            }
        }

        ProfileCardEffect.CARD_SOUND_WAVES -> {
            fillAtmo(w * 0.5f, h * 0.95f, max(w * 0.65f, h), Color(0xFF1ED760).copy(alpha = 0.28f + 0.08f * pulse), Color(0xFF38BDF8).copy(alpha = 0.18f))
            val bars = if (lowSpec) 14 else 22
            val gap = w / bars
            val bw = gap * 0.62f
            for (i in 0 until bars) {
                val lvl = 0.20f + 0.75f * (0.5f + 0.5f * sin(tRad * 3f + i * 0.55f) * cos(tRad * 2f - i * 0.28f)).coerceIn(0f, 1f).pow(1.2f)
                val bh = max(8f * s, h * 0.56f * lvl)
                val x = i * gap + (gap - bw) * 0.5f
                val topCol = when (i % 3) { 0 -> Color(0xFFFFD54F); 1 -> Color(0xFF38BDF8); else -> Color(0xFF1ED760) }
                drawRect(
                    brush = Brush.verticalGradient(listOf(topCol, Color(0x381ED760)), startY = h - bh, endY = h),
                    topLeft = Offset(x, h - bh),
                    size = Size(bw, bh),
                    blendMode = BlendMode.Plus,
                )
                drawRect(color = Color.White, topLeft = Offset(x, h - bh - 3.5f * s), size = Size(bw, 2.2f * s), blendMode = BlendMode.Plus)
            }
        }

        ProfileCardEffect.CARD_ROSE_PETALS -> {
            fillAtmo(w * 0.80f, h * 0.26f, max(w * 0.65f, h), Color(0xFFFF1744).copy(alpha = 0.36f + 0.08f * pulse), Color(0xFF881337).copy(alpha = 0.24f))
            val n = if (lowSpec) 10 else 24
            for (i in 0 until n) {
                val life = ((phase + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val sx = w * (0.15f + ((i * 43) % 90) / 100f)
                val px = sx - life * w * 0.36f + sin(tRad * 2f + i) * 14f * s
                val py = -10f * s + life * (h + 20f * s)
                val col = if (i % 3 == 0) Color(0xFFFDA4AF) else Color(0xFFE11D48)
                drawSakuraPetal(px, py, (6.5f + (i % 3) * 1.8f) * s, phase * 360f + i * 40f, abs(cos(tRad * 2f + i)), col.copy(alpha = a * 0.94f))
            }
        }

        ProfileCardEffect.CARD_STEAM_SPARKS -> {
            fillAtmo(w * 0.72f, h * 0.85f, max(w * 0.65f, h), Color(0xFFF59E0B).copy(alpha = 0.32f + 0.08f * pulse), Color(0xFF78350F).copy(alpha = 0.22f))
            for (i in 0 until 8) {
                val life = ((phase + i / 8f) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f) * 0.22f
                val x = w * (0.12f + ((i * 29) % 78) / 100f) + sin(tRad + i) * 16f * s
                val y = h + 20f * s - life * (h + 40f * s)
                drawGlowDot(x, y, (34f + (i % 3) * 14f) * s, Color(0xFFE2E8F0), Color(0xFF94A3B8), a)
            }
            val sparks = if (lowSpec) 10 else 24
            for (i in 0 until sparks) {
                val life = ((phase * 2f + i * 0.13f) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val x = w * (0.08f + ((i * 53) % 86) / 100f) + sin(life * twoPi + i) * 20f * s
                val y = h - life * h * 1.05f
                drawLine(
                    color = (if (i % 2 == 0) Color(0xFFF59E0B) else Color(0xFFFDE68A)).copy(alpha = a),
                    start = Offset(x, y),
                    end = Offset(x - 5f * s, y + 9f * s),
                    strokeWidth = 2.0f * s,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Plus,
                )
            }
        }

        ProfileCardEffect.CARD_WATER_RIPPLES -> {
            fillAtmo(w * 0.75f, h * 0.45f, max(w * 0.68f, h), Color(0xFF22D3EE).copy(alpha = 0.30f + 0.08f * pulse), Color(0xFF0E7490).copy(alpha = 0.20f))
            for (i in 0 until 6) {
                val life = ((phase + i / 6f) % 1f)
                val a = (1f - life) * (life * 4f).coerceAtMost(1f)
                val rx = w * (0.20f + ((i * 31) % 68) / 100f)
                val ry = h * (0.28f + ((i * 23) % 52) / 100f)
                val rad = (12f + life * 74f) * s
                drawOval(
                    color = Color(0xFF67E8F9).copy(alpha = a * 0.65f),
                    topLeft = Offset(rx - rad, ry - rad * 0.52f),
                    size = Size(rad * 2f, rad * 1.04f),
                    style = Stroke(width = (2.4f * (1f - life * 0.5f)) * s),
                    blendMode = BlendMode.Plus,
                )
            }
            for (i in 0 until 10) {
                val life = ((phase + i / 10f) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val px = w * (0.10f + ((i * 43) % 82) / 100f) + life * 32f * s
                val py = h * (0.20f + ((i * 29) % 66) / 100f)
                drawSakuraPetal(px, py, 5.5f * s, phase * 180f + i * 35f, 0.85f, (if (i % 2 == 0) Color(0xFFFFD6E6) else Color(0xFFFFB74D)).copy(alpha = a * 0.90f))
            }
        }

        ProfileCardEffect.CARD_WARP_STARS -> {
            fillAtmo(w * 0.5f, h * 0.5f, max(w * 0.65f, h), Color(0xFF60A5FA).copy(alpha = 0.26f + 0.08f * pulse), Color(0xFF7E22CE).copy(alpha = 0.22f))
            val cx = w * 0.58f
            val cy = h * 0.50f
            val maxR = hypot(w.toDouble(), h.toDouble()).toFloat() * 0.65f
            val n = if (lowSpec) 14 else 32
            for (i in 0 until n) {
                val life = ((phase * 2f + i.toFloat() / n) % 1f)
                val ang = i * 2.39996f + (i % 3) * 0.1f
                val r0 = life.pow(2.2f) * maxR
                val r1 = min(1f, life + 0.14f).pow(2.2f) * maxR
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val col = when (i % 3) { 0 -> Color.White; 1 -> Color(0xFF60A5FA); else -> Color(0xFFC084FC) }
                drawLine(
                    color = col.copy(alpha = a * 0.92f),
                    start = Offset(cx + cos(ang) * r0, cy + sin(ang) * r0),
                    end = Offset(cx + cos(ang) * r1, cy + sin(ang) * r1),
                    strokeWidth = (1.2f + life * 2.2f) * s,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Plus,
                )
            }
        }

        ProfileCardEffect.CARD_FIREFLY_GLADE -> {
            fillAtmo(w * 0.78f, h * 0.68f, max(w * 0.68f, h), Color(0xFF10B981).copy(alpha = 0.32f + 0.08f * pulse), Color(0xFF064E3B).copy(alpha = 0.22f))
            val n = if (lowSpec) 10 else 22
            for (i in 0 until n) {
                val p = tRad * (1f + (i % 2)) + i * 1.7f
                val blink = (0.5f + 0.5f * sin(p * 2f)).pow(2)
                val bx = w * (0.06f + ((i * 47) % 88) / 100f)
                val by = h * (0.14f + ((i * 31) % 74) / 100f)
                val x = bx + sin(p) * 24f * s
                val y = by + sin(p * 2f) * 12f * s
                val rad = (9f + (i % 3) * 5f) * s * (0.5f + 0.6f * blink)
                drawGlowDot(x, y, rad, Color.White, if (i % 2 == 0) Color(0xFF6EE7B7) else Color(0xFFFDE047), 0.28f + 0.72f * blink)
            }
        }

        ProfileCardEffect.CARD_GOLDEN_FEATHERS -> {
            fillAtmo(w * 0.78f, h * 0.16f, max(w * 0.68f, h), Color(0xFFFFD54F).copy(alpha = 0.34f + 0.10f * pulse), Color(0xFFB45309).copy(alpha = 0.20f))
            val n = if (lowSpec) 8 else 16
            for (i in 0 until n) {
                val life = ((phase + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val x = w * (0.10f + ((i * 41) % 86) / 100f) + sin(tRad + i) * 22f * s
                val y = -12f * s + life * (h + 24f * s)
                val fl = (13f + (i % 3) * 4f) * s
                withTransform({
                    translate(x, y)
                    rotate(-24f + sin(tRad * 2f + i) * 26f, Offset.Zero)
                }) {
                    drawOval(
                        color = (if (i % 2 == 0) Color(0xFFFFD54F) else Color(0xFFFFF8DC)).copy(alpha = a * 0.92f),
                        topLeft = Offset(-fl, -fl * 0.28f),
                        size = Size(fl * 2f, fl * 0.56f),
                        blendMode = BlendMode.Plus,
                    )
                    drawLine(Color.White.copy(alpha = a * 0.85f), Offset(-fl * 0.95f, 0f), Offset(fl * 0.95f, 0f), strokeWidth = 1.2f * s, blendMode = BlendMode.Plus)
                }
            }
        }

        ProfileCardEffect.CARD_RETRO_GRID -> {
            fillAtmo(w * 0.78f, h * 0.36f, max(w * 0.55f, h), Color(0x57FF2E93), Color(0x387B2CBF))
            val sunX = w * 0.80f
            val sunY = h * 0.44f
            val sunR = h * 0.32f
            val sunClip = Path().apply { addOval(androidx.compose.ui.geometry.Rect(sunX - sunR, sunY - sunR, sunX + sunR, sunY + sunR)) }
            clipPath(sunClip) {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFE066), Color(0xFFFF4D8D), Color(0xFF7B2CBF)), startY = sunY - sunR, endY = sunY + sunR),
                    topLeft = Offset(sunX - sunR, sunY - sunR),
                    size = Size(sunR * 2f, sunR * 2f),
                )
                for (k in 0 until 5) {
                    val sy = sunY + sunR * (0.10f + k * 0.19f)
                    drawRect(color = Color(0xB80C0A16), topLeft = Offset(sunX - sunR, sy), size = Size(sunR * 2f, (2f + k * 1.2f) * s))
                }
            }
            val horiz = h * 0.54f
            for (r in 0 until 7) {
                val p = ((r / 7f) + phase * 2f) % 1f
                val y = horiz + p.pow(1.8f) * (h - horiz)
                drawLine(Color(0xFF00F5D4).copy(alpha = (0.25f + 0.65f * p) * 0.75f), Offset(0f, y), Offset(w, y), strokeWidth = 1.4f * s, blendMode = BlendMode.Plus)
            }
            for (c in -6..6) {
                drawLine(Color(0x7AFF2E93), Offset(w * 0.5f + c * w * 0.06f, horiz), Offset(w * 0.5f + c * w * 0.22f, h), strokeWidth = 1.3f * s, blendMode = BlendMode.Plus)
            }
        }

        ProfileCardEffect.CARD_DESERT_GOLD -> {
            fillAtmo(w * 0.78f, h * 0.50f, max(w * 0.7f, h), Color(0xFFFFD54F).copy(alpha = 0.30f + 0.08f * pulse), Color(0xFFB45309).copy(alpha = 0.24f))
            val step = (w / 24f).coerceAtLeast(10f)
            for (r in 0..2) {
                val yBase = h * (0.26f + r * 0.26f)
                val path = Path().apply {
                    var x = 0f
                    var first = true
                    while (x <= w + step) {
                        val cx = min(x, w)
                        val y = yBase + sin((cx / w) * 8f - tRad * (2f + r * 0.5f) + r) * 14f * s
                        if (first) { moveTo(cx, y); first = false } else lineTo(cx, y)
                        x += step
                    }
                }
                drawPath(path, color = (if (r == 1) Color(0xFFFFF8DC) else Color(0xFFFFD54F)).copy(alpha = 0.24f), style = Stroke(width = 10f * s, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
            }
            val n = if (lowSpec) 12 else 28
            for (i in 0 until n) {
                val life = ((phase * 2f + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val x = -10f * s + life * (w + 20f * s)
                val y = h * (0.08f + ((i * 37) % 86) / 100f) + sin(tRad * 2f + i) * 8f * s
                drawCircle(color = (if (i % 3 == 0) Color(0xFFFFF8DC) else Color(0xFFFFD54F)).copy(alpha = a * 0.92f), radius = (1.8f + (i % 3) * 1.1f) * s, center = Offset(x, y), blendMode = BlendMode.Plus)
            }
        }

        ProfileCardEffect.CARD_PIXEL_RAIN -> {
            fillAtmo(w * 0.80f, h * 0.25f, max(w * 0.65f, h), Color(0xFF1ED760).copy(alpha = 0.26f + 0.08f * pulse), Color(0xFF38BDF8).copy(alpha = 0.16f))
            val palette = listOf(Color(0xFF1ED760), Color(0xFFFFD54F), Color(0xFF38BDF8), Color(0xFFFF4D6D))
            val n = if (lowSpec) 12 else 26
            for (i in 0 until n) {
                val life = ((phase * (1f + (i % 2)) + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val sz = (6f + (i % 3) * 3f) * s
                val x = floor((((i * 43) % 94) / 100f * w) / sz) * sz
                val y = floor((-sz + life * (h + sz * 2f)) / (sz * 0.5f)) * (sz * 0.5f)
                drawRect(color = palette[i % palette.size].copy(alpha = a * 0.92f), topLeft = Offset(x, y), size = Size(sz, sz), blendMode = BlendMode.Plus)
                if (i % 4 == 0) {
                    drawRect(color = Color.White.copy(alpha = a), topLeft = Offset(x + sz * 0.25f, y + sz * 0.25f), size = Size(sz * 0.5f, sz * 0.5f), blendMode = BlendMode.Plus)
                }
            }
        }

        ProfileCardEffect.CARD_HEAVEN_RAYS -> {
            fillAtmo(w * 0.82f, h * 0.06f, max(w * 0.72f, h * 1.1f), Color(0xFFFFF8DC).copy(alpha = 0.36f + 0.10f * pulse), Color(0xFFBAE6FD).copy(alpha = 0.20f))
            for (r in 0 until 4) {
                val sway = sin(tRad + r * 1.1f) * 18f * s
                val topX = w * (0.48f + r * 0.16f) + sway
                val botX = topX - h * 0.68f
                val beam = Path().apply {
                    moveTo(topX - 18f * s, 0f)
                    lineTo(topX + 18f * s, 0f)
                    lineTo(botX + 42f * s, h)
                    lineTo(botX - 42f * s, h)
                    close()
                }
                drawPath(
                    beam,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFFFFAE6).copy(alpha = 0.26f + 0.08f * sin(tRad + r)), Color.Transparent),
                        start = Offset(topX, 0f),
                        end = Offset(botX, h),
                    ),
                    blendMode = BlendMode.Plus,
                )
            }
            val n = if (lowSpec) 10 else 20
            for (i in 0 until n) {
                val life = ((phase + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val x = w * (0.12f + ((i * 47) % 82) / 100f) + sin(tRad + i) * 10f * s
                val y = h + 8f * s - life * (h + 16f * s)
                drawAaaStar(x, y, (4f + (i % 3) * 2.2f) * s * a, (if (i % 2 == 0) Color.White else Color(0xFFFFF59D)).copy(alpha = a))
            }
        }

        ProfileCardEffect.CARD_ACID_BUBBLES -> {
            drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF84CC16).copy(alpha = 0.38f + 0.10f * pulse)), startY = h * 0.40f, endY = h))
            val n = if (lowSpec) 10 else 20
            for (i in 0 until n) {
                val life = ((phase * (1f + (i % 2)) + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val x = w * (0.06f + ((i * 53) % 88) / 100f) + sin(tRad * 2f + i) * 10f * s
                val y = h + 10f * s - life * (h + 22f * s)
                val r = (5f + (i % 4) * 3.2f) * s * (0.65f + 0.45f * life)
                val col = if (i % 3 == 0) Color(0xFFFACC15) else Color(0xFF84CC16)
                drawCircle(color = Color(0xFFA3E635).copy(alpha = a * 0.24f), radius = r, center = Offset(x, y), blendMode = BlendMode.Plus)
                drawCircle(color = col.copy(alpha = a * 0.92f), radius = r, center = Offset(x, y), style = Stroke(width = 1.8f * s), blendMode = BlendMode.Plus)
                drawCircle(color = Color.White.copy(alpha = a * 0.80f), radius = r * 0.22f, center = Offset(x - r * 0.32f, y - r * 0.32f), blendMode = BlendMode.Plus)
            }
        }

        ProfileCardEffect.CARD_TAROT_RUNES -> {
            fillAtmo(w * 0.80f, h * 0.48f, max(w * 0.62f, h), Color(0xFFA855F7).copy(alpha = 0.32f + 0.08f * pulse), Color(0xFFEAB308).copy(alpha = 0.18f))
            val rx = w * 0.82f
            val ry = h * 0.50f
            val rr = h * 0.38f
            drawRotate(degrees = phase * 360f, pivot = Offset(rx, ry)) {
                drawCircle(Color(0x85EAB308), radius = rr, center = Offset(rx, ry), style = Stroke(1.6f * s), blendMode = BlendMode.Plus)
                drawCircle(Color(0x85EAB308), radius = rr * 0.68f, center = Offset(rx, ry), style = Stroke(1.4f * s), blendMode = BlendMode.Plus)
                for (k in 0..1) {
                    val tri = Path().apply {
                        for (v in 0 until 3) {
                            val a = (v * 2.0 * PI / 3.0) + (k * PI / 3.0)
                            val vx = rx + (cos(a) * rr * 0.96f).toFloat()
                            val vy = ry + (sin(a) * rr * 0.96f).toFloat()
                            if (v == 0) moveTo(vx, vy) else lineTo(vx, vy)
                        }
                        close()
                    }
                    drawPath(tri, color = if (k == 0) Color(0x7AFEF08A) else Color(0x73C084FC), style = Stroke(1.5f * s), blendMode = BlendMode.Plus)
                }
            }
            for (i in 0 until 14) {
                val life = ((phase + i / 14f) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                drawAaaStar(w * (0.12f + ((i * 59) % 82) / 100f), h * (0.15f + ((i * 37) % 72) / 100f), (5f + (i % 3) * 2.5f) * s * a, (if (i % 2 == 0) Color(0xFFC084FC) else Color(0xFFFEF08A)).copy(alpha = a))
            }
        }

        ProfileCardEffect.CARD_OCEAN_BUBBLES -> {
            fillAtmo(w * 0.78f, h * 0.18f, max(w * 0.68f, h), Color(0xFF2DD4BF).copy(alpha = 0.32f + 0.08f * pulse), Color(0xFF0E7490).copy(alpha = 0.22f))
            val n = if (lowSpec) 10 else 22
            for (i in 0 until n) {
                val life = ((phase + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val x = w * (0.06f + ((i * 47) % 88) / 100f) + sin(tRad * 2f + i) * 14f * s
                val y = h + 12f * s - life * (h + 24f * s)
                val r = (4.5f + (i % 4) * 3.0f) * s
                val rim = if (i % 3 == 0) Color(0xFFF9A8D4) else Color(0xFFBAE6FD)
                drawCircle(color = Color(0xFF2DD4BF).copy(alpha = a * 0.18f), radius = r, center = Offset(x, y), blendMode = BlendMode.Plus)
                drawCircle(color = rim.copy(alpha = a * 0.90f), radius = r, center = Offset(x, y), style = Stroke(1.6f * s), blendMode = BlendMode.Plus)
                drawCircle(color = Color.White.copy(alpha = a * 0.85f), radius = r * 0.24f, center = Offset(x - r * 0.3f, y - r * 0.3f), blendMode = BlendMode.Plus)
            }
        }

        ProfileCardEffect.CARD_LAVA_FLOW -> {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xFFD50000).copy(alpha = 0.28f + 0.10f * pulse), Color(0xFFFF6D00).copy(alpha = 0.60f + 0.14f * pulse)),
                    startY = h * 0.35f,
                    endY = h,
                )
            )
            val step = (w / 32f).coerceAtLeast(8f)
            val lava = Path().apply {
                moveTo(0f, h)
                var x = 0f
                while (x <= w + step) {
                    val cx = min(x, w)
                    val nx = cx / w
                    val fh = h * 0.20f + sin(nx * 10f + tRad * 2f) * h * 0.06f + cos(nx * 21f - tRad * 3f) * h * 0.035f
                    lineTo(cx, h - fh)
                    x += step
                }
                lineTo(w, h)
                close()
            }
            drawPath(lava, brush = Brush.verticalGradient(listOf(Color(0xB8FFAB00), Color(0xD9D50000)), startY = h * 0.65f, endY = h), blendMode = BlendMode.Plus)
            val n = if (lowSpec) 10 else 20
            for (i in 0 until n) {
                val life = ((phase * 2f + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val x = w * (0.08f + ((i * 53) % 86) / 100f) + sin(life * twoPi + i) * 12f * s
                val y = h - sin(life * PI.toFloat()) * h * (0.35f + (i % 3) * 0.20f)
                drawGlowDot(x, y, (5f + (i % 3) * 2.5f) * s * a, Color(0xFFFFF8DC), Color(0xFFFF5722), a)
            }
        }

        ProfileCardEffect.CARD_FIZZY_SPARKLE -> {
            fillAtmo(w * 0.80f, h * 0.24f, max(w * 0.65f, h), Color(0xFFFF4D8D).copy(alpha = 0.36f + 0.08f * pulse), Color(0xFFFFE066).copy(alpha = 0.18f))
            val n = if (lowSpec) 14 else 30
            for (i in 0 until n) {
                val life = ((phase * (1f + (i % 2)) + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val x = w * (0.06f + ((i * 37) % 88) / 100f) + sin(tRad * 3f + i) * 8f * s
                val y = h + 8f * s - life * (h + 16f * s)
                if (i % 4 == 0) {
                    drawAaaStar(x, y, (6f + (i % 3) * 2.4f) * s * a, (if (i % 8 == 0) Color.White else Color(0xFFFFE066)).copy(alpha = a))
                } else {
                    drawCircle(
                        color = (if (i % 2 == 0) Color(0xFFFF4D8D) else Color(0xFFFFE066)).copy(alpha = a * 0.90f),
                        radius = (3.2f + (i % 3) * 2.2f) * s * a,
                        center = Offset(x, y),
                        style = Stroke(1.6f * s),
                        blendMode = BlendMode.Plus,
                    )
                }
            }
        }

        ProfileCardEffect.CARD_SHADOW_SMOKE -> {
            fillAtmo(w * 0.78f, h * 0.45f, max(w * 0.68f, h), Color(0xFF818CF8).copy(alpha = 0.30f + 0.08f * pulse), Color(0xFF312E81).copy(alpha = 0.26f))
            for (i in 0 until 7) {
                val life = ((phase + i / 7f) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f) * 0.34f
                val x = w * (0.10f + ((i * 31) % 84) / 100f) - life * 36f * s
                val y = h * (0.30f + ((i * 23) % 52) / 100f)
                drawGlowDot(x, y, (46f + (i % 3) * 16f) * s, Color(0xFF4F46E5), Color(0xFF1E1B4B), a)
            }
            for (i in 0 until 4) {
                val p = ((phase * 3f + i * 0.25f) % 1f)
                if (p < 0.36f) {
                    val sp = p / 0.36f
                    val a = sin(sp * PI.toFloat()).coerceIn(0f, 1f)
                    val y0 = h * (0.20f + i * 0.20f)
                    val ex = w * (0.06f + 0.88f * sp)
                    drawLine(Color(0xFFA5B4FC).copy(alpha = a * 0.90f), Offset(ex - 48f * s, y0 + 16f * s), Offset(ex, y0 - 8f * s), strokeWidth = 3.2f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                    drawAaaStar(ex, y0 - 8f * s, 9.5f * s * a, Color.White.copy(alpha = a))
                }
            }
        }

        ProfileCardEffect.CARD_CRYSTAL_SHIMMER -> {
            fillAtmo(w * 0.80f, h * 0.28f, max(w * 0.65f, h), Color(0xFFC084FC).copy(alpha = 0.36f + 0.08f * pulse), Color(0xFF9333EA).copy(alpha = 0.22f))
            val n = if (lowSpec) 8 else 16
            for (i in 0 until n) {
                val life = ((phase + i.toFloat() / n) % 1f)
                val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                val x = w * (0.08f + ((i * 43) % 86) / 100f)
                val y = h + 12f * s - life * (h + 24f * s)
                val sz = (7f + (i % 4) * 3.0f) * s
                val gem = Path().apply {
                    moveTo(0f, -sz)
                    lineTo(sz * 0.58f, 0f)
                    lineTo(0f, sz)
                    lineTo(-sz * 0.58f, 0f)
                    close()
                }
                withTransform({
                    translate(x, y)
                    rotate(phase * 360f + i * 30f, Offset.Zero)
                }) {
                    drawPath(gem, color = (if (i % 2 == 0) Color(0xFFC084FC) else Color(0xFFF5D0FE)).copy(alpha = a * 0.82f), blendMode = BlendMode.Plus)
                    drawPath(gem, color = Color.White.copy(alpha = a * 0.85f), style = Stroke(1.2f * s), blendMode = BlendMode.Plus)
                }
            }
        }

        ProfileCardEffect.CARD_HUD_RADAR -> {
            fillAtmo(w * 0.84f, h * 0.50f, max(w * 0.58f, h), Color(0xFF38F9FF).copy(alpha = 0.28f + 0.08f * pulse), Color(0xFF0EA5E9).copy(alpha = 0.18f))
            val bLen = 18f * s
            val pad = 10f * s
            val corners = listOf(
                listOf(pad, pad, 1f, 1f),
                listOf(w - pad, pad, -1f, 1f),
                listOf(pad, h - pad, 1f, -1f),
                listOf(w - pad, h - pad, -1f, -1f),
            )
            corners.forEach { (bx, by, dx, dy) ->
                val br = Path().apply {
                    moveTo(bx + dx * bLen, by)
                    lineTo(bx, by)
                    lineTo(bx, by + dy * bLen)
                }
                drawPath(br, color = Color(0xAD38F9FF), style = Stroke(width = 2.0f * s, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
            }
            val rx = w * 0.84f
            val ry = h * 0.50f
            val rr = h * 0.36f
            drawCircle(Color(0x5738F9FF), radius = rr, center = Offset(rx, ry), style = Stroke(1.4f * s), blendMode = BlendMode.Plus)
            drawCircle(Color(0x5738F9FF), radius = rr * 0.58f, center = Offset(rx, ry), style = Stroke(1.2f * s), blendMode = BlendMode.Plus)
            val ang = tRad * 2f
            drawLine(Color(0xEBFFD54F), Offset(rx, ry), Offset(rx + cos(ang) * rr, ry + sin(ang) * rr), strokeWidth = 2.5f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
            drawGlowDot(rx + cos(ang - 0.5f) * rr * 0.65f, ry + sin(ang - 0.5f) * rr * 0.65f, 9f * s, Color.White, Color(0xFFFFD54F), 0.85f)
        }

        ProfileCardEffect.CARD_ECLIPSE_CORONA -> {
            val ex = w * 0.82f
            val ey = h * 0.48f
            val er = h * 0.27f
            fillAtmo(ex, ey, max(w * 0.55f, h), Color(0xFFFF6D00).copy(alpha = 0.40f + 0.10f * pulse), Color(0xFF7C2D12).copy(alpha = 0.22f))
            drawGlowDot(ex, ey, er * 2.1f, Color(0xFFFFF8DC), Color(0xFFFF6D00), 0.56f + 0.14f * pulse)
            for (i in 0 until 12) {
                val ang = (i / 12f) * twoPi + tRad * 0.5f
                val len = er * (1.28f + 0.28f * sin(tRad * 2f + i * 1.7f))
                drawLine(
                    color = (if (i % 2 == 0) Color(0xFFFF6D00) else Color(0xFFFFD54F)).copy(alpha = 0.72f),
                    start = Offset(ex + cos(ang) * er * 0.96f, ey + sin(ang) * er * 0.96f),
                    end = Offset(ex + cos(ang) * len, ey + sin(ang) * len),
                    strokeWidth = 2.4f * s,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Plus,
                )
            }
            drawCircle(color = Color(0xFF07070B), radius = er * 0.92f, center = Offset(ex, ey))
            drawCircle(color = Color(0xFFFFF59D), radius = er * 0.92f, center = Offset(ex, ey), style = Stroke(2.2f * s))
        }

        else -> Unit
    }
}

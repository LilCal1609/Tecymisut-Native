package com.tecymisut.player.ui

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
import com.tecymisut.player.model.AvatarFrame
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private const val TAU50 = (2.0 * PI).toFloat()
private const val R50 = 68f

internal fun DrawScope.drawPack50Back(frame: AvatarFrame, cx: Float, cy: Float, s: Float, p: Float) {
    when (frame) {
        // --- MYTHIC #5 ---
        AvatarFrame.PEAK_PHOENIX_ECLIPSE -> drawPhoenixEclipseBack(cx, cy, s, p)
        // --- 4 NEW LEGENDARY ---
        AvatarFrame.PEAK_CYBER_KITSUNE -> drawCyberKitsuneBack(cx, cy, s, p)
        AvatarFrame.PEAK_FROST_VALKYRIE -> drawFrostValkyrieBack(cx, cy, s, p)
        AvatarFrame.PEAK_ABYSS_LEVIATHAN -> drawAbyssLeviathanBack(cx, cy, s, p)
        AvatarFrame.PEAK_SAKUGA_SHOGUN -> drawSakugaShogunBack(cx, cy, s, p)
        // --- 20 EPIC ---
        AvatarFrame.PEAK_E01_SOLAR_PHARAOH -> drawEpicPharaohBack(cx, cy, s, p)
        AvatarFrame.PEAK_E02_SAKURA_SHRINE -> drawEpicSakuraShrineBack(cx, cy, s, p)
        AvatarFrame.PEAK_E03_ARCANE_HEX -> drawEpicArcaneHexBack(cx, cy, s, p)
        AvatarFrame.PEAK_E04_SYNTH_HORIZON -> drawEpicSynthHorizonBack(cx, cy, s, p)
        AvatarFrame.PEAK_E05_AMETHYST_GEODE -> drawEpicAmethystBack(cx, cy, s, p)
        AvatarFrame.PEAK_E06_OCEAN_KOI -> drawEpicKoiBack(cx, cy, s, p)
        AvatarFrame.PEAK_E07_ROYAL_CROWN -> drawEpicRoyalCrownBack(cx, cy, s, p)
        AvatarFrame.PEAK_E08_SHADOW_SHINOBI -> drawEpicShinobiBack(cx, cy, s, p)
        AvatarFrame.PEAK_E09_EMERALD_ELF -> drawEpicEmeraldElfBack(cx, cy, s, p)
        AvatarFrame.PEAK_E10_MAGMA_TITAN -> drawEpicMagmaBack(cx, cy, s, p)
        AvatarFrame.PEAK_E11_PLASMA_REACTOR -> drawEpicPlasmaBack(cx, cy, s, p)
        AvatarFrame.PEAK_E12_STARLIGHT_HARP -> drawEpicHarpBack(cx, cy, s, p)
        AvatarFrame.PEAK_E13_CRIMSON_ONI -> drawEpicCrimsonOniBack(cx, cy, s, p)
        AvatarFrame.PEAK_E14_JADE_LOTUS -> drawEpicJadeLotusBack(cx, cy, s, p)
        AvatarFrame.PEAK_E15_ANGEL_DOVE -> drawEpicAngelDoveBack(cx, cy, s, p)
        AvatarFrame.PEAK_E16_VINYL_GOLD -> drawEpicVinylGoldBack(cx, cy, s, p)
        AvatarFrame.PEAK_E17_TAROT_ECLIPSE -> drawEpicTarotBack(cx, cy, s, p)
        AvatarFrame.PEAK_E18_BUTTERFLY_PRISM -> drawEpicButterflyBack(cx, cy, s, p)
        AvatarFrame.PEAK_E19_VOLT_STRIKER -> drawEpicVoltStrikerBack(cx, cy, s, p)
        AvatarFrame.PEAK_E20_FROST_CROWN -> drawEpicFrostCrownBack(cx, cy, s, p)
        // --- 15 UNCOMMON ---
        else -> drawUncommonBack(frame, cx, cy, s, p)
    }
}

internal fun DrawScope.drawPack50Front(frame: AvatarFrame, cx: Float, cy: Float, s: Float, p: Float) {
    when (frame) {
        AvatarFrame.PEAK_PHOENIX_ECLIPSE -> drawPhoenixEclipseFront(cx, cy, s, p)
        AvatarFrame.PEAK_CYBER_KITSUNE -> drawCyberKitsuneFront(cx, cy, s, p)
        AvatarFrame.PEAK_FROST_VALKYRIE -> drawFrostValkyrieFront(cx, cy, s, p)
        AvatarFrame.PEAK_ABYSS_LEVIATHAN -> drawAbyssLeviathanFront(cx, cy, s, p)
        AvatarFrame.PEAK_SAKUGA_SHOGUN -> drawSakugaShogunFront(cx, cy, s, p)
        AvatarFrame.PEAK_E01_SOLAR_PHARAOH -> drawEpicPharaohFront(cx, cy, s, p)
        AvatarFrame.PEAK_E02_SAKURA_SHRINE -> drawEpicSakuraShrineFront(cx, cy, s, p)
        AvatarFrame.PEAK_E03_ARCANE_HEX -> drawEpicArcaneHexFront(cx, cy, s, p)
        AvatarFrame.PEAK_E04_SYNTH_HORIZON -> drawEpicSynthHorizonFront(cx, cy, s, p)
        AvatarFrame.PEAK_E05_AMETHYST_GEODE -> drawEpicAmethystFront(cx, cy, s, p)
        AvatarFrame.PEAK_E06_OCEAN_KOI -> drawEpicKoiFront(cx, cy, s, p)
        AvatarFrame.PEAK_E07_ROYAL_CROWN -> drawEpicRoyalCrownFront(cx, cy, s, p)
        AvatarFrame.PEAK_E08_SHADOW_SHINOBI -> drawEpicShinobiFront(cx, cy, s, p)
        AvatarFrame.PEAK_E09_EMERALD_ELF -> drawEpicEmeraldElfFront(cx, cy, s, p)
        AvatarFrame.PEAK_E10_MAGMA_TITAN -> drawEpicMagmaFront(cx, cy, s, p)
        AvatarFrame.PEAK_E11_PLASMA_REACTOR -> drawEpicPlasmaFront(cx, cy, s, p)
        AvatarFrame.PEAK_E12_STARLIGHT_HARP -> drawEpicHarpFront(cx, cy, s, p)
        AvatarFrame.PEAK_E13_CRIMSON_ONI -> drawEpicCrimsonOniFront(cx, cy, s, p)
        AvatarFrame.PEAK_E14_JADE_LOTUS -> drawEpicJadeLotusFront(cx, cy, s, p)
        AvatarFrame.PEAK_E15_ANGEL_DOVE -> drawEpicAngelDoveFront(cx, cy, s, p)
        AvatarFrame.PEAK_E16_VINYL_GOLD -> drawEpicVinylGoldFront(cx, cy, s, p)
        AvatarFrame.PEAK_E17_TAROT_ECLIPSE -> drawEpicTarotFront(cx, cy, s, p)
        AvatarFrame.PEAK_E18_BUTTERFLY_PRISM -> drawEpicButterflyFront(cx, cy, s, p)
        AvatarFrame.PEAK_E19_VOLT_STRIKER -> drawEpicVoltStrikerFront(cx, cy, s, p)
        AvatarFrame.PEAK_E20_FROST_CROWN -> drawEpicFrostCrownFront(cx, cy, s, p)
        else -> drawUncommonFront(frame, cx, cy, s, p)
    }
}

private fun DrawScope.drawGlowHalo(cx: Float, cy: Float, s: Float, c0: Color, c1: Color, rad: Float = 148f) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to c0,
            0.55f to c1,
            1f to Color.Transparent,
            center = Offset(cx, cy),
            radius = rad * s,
        ),
        radius = rad * s,
        center = Offset(cx, cy),
    )
}

private fun DrawScope.drawPolygonRing(cx: Float, cy: Float, r: Float, sides: Int, rotDeg: Float, col: Color, sw: Float) {
    val path = Path()
    for (i in 0 until sides) {
        val a = (rotDeg + i * (360f / sides)) * PI.toFloat() / 180f
        val x = cx + cos(a) * r
        val y = cy + sin(a) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = col, style = Stroke(width = sw, join = StrokeJoin.Miter))
}

// =========================================================================
// MYTHIC #5: PHOENIX ECLIPSE — Blazing Obsidian Solar Eclipse + 3-Tier Fire Wings + Flame Tail
// =========================================================================
private fun DrawScope.drawPhoenixEclipseBack(cx: Float, cy: Float, s: Float, p: Float) {
    val energy = sin(p * 2f * TAU50).coerceAtLeast(0f).pow(2)
    val flap = sin(p * 2f * TAU50)
    drawGlowHalo(cx, cy, s, Color(0xFFFF5722).copy(alpha = 0.42f + energy * 0.22f), Color(0xFF991B1B).copy(alpha = 0.20f), 154f)
    // Pitch-black eclipsed sun disk rising above top-center with blazing golden corona!
    val ey = cy - 68f * s
    drawCircle(Color(0x88FF6D00), radius = 48f * s, center = Offset(cx, ey), blendMode = BlendMode.Plus)
    drawCircle(Color(0xFF09090B), radius = 36f * s, center = Offset(cx, ey))
    drawCircle(Color(0xFFFDE047), radius = 37f * s, center = Offset(cx, ey), style = Stroke(width = 3.2f * s))
    // 3-Tier Articulated Crimson-Gold Phoenix Fire Wings!
    val feathers = arrayOf(
        floatArrayOf(118f, 20f, -42f, -20f),
        floatArrayOf(128f, 21f, -22f, -8f),
        floatArrayOf(116f, 19f, -4f, 6f),
        floatArrayOf(100f, 16f, 14f, 18f),
        floatArrayOf(82f, 14f, 32f, 28f),
        floatArrayOf(64f, 11f, 48f, 38f),
    )
    for (side in floatArrayOf(-1f, 1f)) {
        translate(cx, cy) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
                translate(42f * s, 4f * s) {
                    rotate(-8f + flap * 10f, pivot = Offset.Zero) {
                        feathers.forEachIndexed { idx, f ->
                            val len = f[0] * s
                            val w = f[1] * s
                            translate(0f, f[3] * s) {
                                rotate(f[2] + flap * (2.5f + idx * 0.9f), pivot = Offset.Zero) {
                                    val flame = Path().apply {
                                        moveTo(0f, 0f)
                                        cubicTo(len * 0.32f, -w * 1.1f, len * 0.75f, -w * 0.7f, len, -w * 0.25f)
                                        cubicTo(len * 0.72f, w * 0.65f, len * 0.30f, w * 0.70f, 0f, 0f)
                                        close()
                                    }
                                    drawPath(
                                        flame,
                                        brush = Brush.linearGradient(
                                            0f to Color(0xFF7F1D1D),
                                            0.35f to Color(0xFFFF3D00),
                                            0.75f to Color(0xFFFFAB00),
                                            1f to Color(0xFFFFFBEB),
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
    drawTilted3DRingHalf(cx, cy, s, 134f, 36f, 18f, true, Color(0xFFFF5722), Color(0xFFFEF08A), 4.2f, p, 14, -1f)
}

private fun DrawScope.drawPhoenixEclipseFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFFAB00), width = 2.8f)
    drawTilted3DRingHalf(cx, cy, s, 134f, 36f, 18f, false, Color(0xFFFF6D00), Color(0xFFFFFBEB), 4.4f, p, 14, -1f)
    // Sweeping Blazing Phoenix Tail Plume curling across foreground!
    val wag = sin(p * 2f * TAU50) * 8f * s
    val plume = Path().apply {
        moveTo(cx - 88f * s, cy + 44f * s)
        cubicTo(cx - 26f * s, cy + 96f * s + wag, cx + 44f * s, cy + 88f * s - wag, cx + 92f * s, cy + 28f * s)
    }
    drawPath(plume, color = Color(0x88FF3D00), style = Stroke(width = 13f * s, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
    drawPath(plume, color = Color(0xFFFDE047), style = Stroke(width = 4.5f * s, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
    // Crown plume jewel at top
    drawStar4(cx, cy - (R50 + 20f) * s, 12f * s, Color(0xFFFFFBEB), additive = true)
    for (i in 0 until 16) {
        val life = (p * 2f + i / 16f) % 1f
        val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        val xx = cx + (sin(i * 6.3f) * 98f + sin(p * 2f * TAU50 + i) * 14f) * s
        val yy = cy + (96f - life * 214f) * s
        drawCircle(
            color = (if (i % 2 == 0) Color(0xFFFFAB00) else Color(0xFFFF3D00)).copy(alpha = a * 0.94f),
            radius = (2.0f + (i % 3) * 1.1f) * s,
            center = Offset(xx, yy),
            blendMode = BlendMode.Plus,
        )
    }
}

// =========================================================================
// LEGENDARY #7: CYBER KITSUNE — 6 Ethereal Swaying Fox Tails + Shrine Ears + Kitsunebi Orbs
// =========================================================================
private fun DrawScope.drawCyberKitsuneBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFF38F9FF).copy(alpha = 0.34f), Color(0xFFFF4D6D).copy(alpha = 0.16f), 152f)
    // 6 Ethereal Fanning Fox Tails waving behind!
    for (i in 0 until 6) {
        val side = if (i < 3) -1f else 1f
        val idx = i % 3
        val baseDeg = side * (32f + idx * 34f) + sin(p * 2f * TAU50 + i * 1.1f) * 7f
        translate(cx, cy + 14f * s) {
            rotate(baseDeg, pivot = Offset.Zero) {
                val len = (118f - idx * 10f) * s
                val w = 22f * s
                val tail = Path().apply {
                    moveTo(0f, 0f)
                    cubicTo(side * w, -len * 0.35f, side * w * 1.25f, -len * 0.78f, 0f, -len)
                    cubicTo(-side * w * 0.6f, -len * 0.75f, -side * w * 0.5f, -len * 0.32f, 0f, 0f)
                    close()
                }
                drawPath(
                    tail,
                    brush = Brush.verticalGradient(
                        0f to Color(0xFFFF4D6D),
                        0.32f to Color(0xFFF8FAFC),
                        0.82f to Color(0xFF38F9FF),
                        1f to Color(0xFF0F172A),
                        startY = -len,
                        endY = 0f,
                    ),
                )
                drawPath(tail, color = Color(0x8838F9FF), style = Stroke(width = 1.4f * s))
            }
        }
    }
    // Tall Sculpted Kitsune Fox Ears with crimson shrine markings
    for (side in floatArrayOf(-1f, 1f)) {
        translate(cx, cy) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
                val ear = Path().apply {
                    moveTo(22f * s, -54f * s)
                    lineTo(66f * s, -124f * s)
                    lineTo(78f * s, -42f * s)
                    close()
                }
                drawPath(ear, color = Color(0xFFF8FAFC))
                drawPath(ear, color = Color(0xFFFF4D6D), style = Stroke(width = 2.0f * s))
                val inner = Path().apply {
                    moveTo(34f * s, -58f * s)
                    lineTo(62f * s, -106f * s)
                    lineTo(68f * s, -50f * s)
                    close()
                }
                drawPath(inner, color = Color(0xFFFF4D6D).copy(alpha = 0.85f))
            }
        }
    }
}

private fun DrawScope.drawCyberKitsuneFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF38F9FF), width = 2.6f)
    // Shrine crimson forehead diamond mark at top
    drawStar4(cx, cy - R50 * s, 9f * s, Color(0xFFFF4D6D))
    // 5 Orbiting Blue Kitsunebi Fox-Fire Flames floating in front!
    for (i in 0 until 5) {
        val ang = (i / 5f + p) * TAU50
        val rr = (R50 + 20f + sin(p * 2f * TAU50 + i * 2f) * 6f) * s
        val fx = cx + cos(ang) * rr
        val fy = cy + sin(ang) * rr
        drawCircle(Color(0x6638F9FF), radius = 13f * s, center = Offset(fx, fy), blendMode = BlendMode.Plus)
        val flame = Path().apply {
            moveTo(fx, fy - 12f * s)
            quadraticTo(fx + 7f * s, fy, fx, fy + 6f * s)
            quadraticTo(fx - 7f * s, fy, fx, fy - 12f * s)
            close()
        }
        drawPath(flame, color = Color(0xFFE0F2FE), blendMode = BlendMode.Plus)
    }
}

// =========================================================================
// LEGENDARY #8: FROST VALKYRIE — Sculpted Crystal Ice Wings + Diamond Tiara + 3D Frost Ring
// =========================================================================
private fun DrawScope.drawFrostValkyrieBack(cx: Float, cy: Float, s: Float, p: Float) {
    val flap = sin(p * 2f * TAU50)
    drawGlowHalo(cx, cy, s, Color(0xFF38BDF8).copy(alpha = 0.38f), Color(0xFF1D4ED8).copy(alpha = 0.18f), 152f)
    // Sharp Faceted Crystal Ice Wings!
    for (side in floatArrayOf(-1f, 1f)) {
        translate(cx, cy) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
                rotate(flap * 5f, pivot = Offset.Zero) {
                    val shards = arrayOf(
                        floatArrayOf(46f, -18f, 142f, -84f, 126f, -44f),
                        floatArrayOf(54f, -4f, 148f, -34f, 134f, -4f),
                        floatArrayOf(54f, 12f, 138f, 14f, 114f, 34f),
                        floatArrayOf(46f, 26f, 112f, 52f, 84f, 64f),
                    )
                    shards.forEach { sh ->
                        val path = Path().apply {
                            moveTo(sh[0] * s, sh[1] * s)
                            lineTo(sh[2] * s, sh[3] * s)
                            lineTo(sh[4] * s, sh[5] * s)
                            close()
                        }
                        drawPath(
                            path,
                            brush = Brush.linearGradient(
                                0f to Color(0xFF1E40AF),
                                0.5f to Color(0xFF38BDF8),
                                1f to Color(0xFFF0F9FF),
                                start = Offset(sh[0] * s, sh[1] * s),
                                end = Offset(sh[2] * s, sh[3] * s),
                            ),
                        )
                        drawPath(path, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 1.4f * s))
                    }
                }
            }
        }
    }
    drawTilted3DRingHalf(cx, cy, s, 126f, 34f, -16f, true, Color(0xFF7DD3FC), Color.White, 3.2f, p, 12, 1f)
}

private fun DrawScope.drawFrostValkyrieFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFE0F2FE), width = 2.6f)
    drawTilted3DRingHalf(cx, cy, s, 126f, 34f, -16f, false, Color(0xFF7DD3FC), Color.White, 3.4f, p, 12, 1f)
    // Sculpted Diamond Ice Valkyrie Tiara at top!
    val ty = cy - R50 * s - 4f * s
    val tiara = Path().apply {
        moveTo(cx - 42f * s, ty + 14f * s)
        lineTo(cx - 24f * s, ty - 18f * s)
        lineTo(cx - 10f * s, ty - 2f * s)
        lineTo(cx, ty - 34f * s)
        lineTo(cx + 10f * s, ty - 2f * s)
        lineTo(cx + 24f * s, ty - 18f * s)
        lineTo(cx + 42f * s, ty + 14f * s)
        close()
    }
    drawPath(tiara, brush = Brush.verticalGradient(0f to Color.White, 1f to Color(0xFF0284C7), startY = ty - 34f * s, endY = ty + 14f * s))
    drawPath(tiara, color = Color.White, style = Stroke(width = 1.6f * s))
    drawStar4(cx, ty - 16f * s, 9f * s, Color.White, additive = true)
    // Tumbling 6-point snow crystals
    for (i in 0 until 8) {
        val a = (i / 8f - p) * TAU50
        val rr = (R50 + 22f + (i % 3) * 8f) * s
        drawStar4(cx + cos(a) * rr, cy + sin(a) * rr, (4.5f + (i % 2) * 2.5f) * s, Color(0xFFE0F2FE), additive = true)
    }
}

// =========================================================================
// LEGENDARY #9: ABYSS LEVIATHAN — Bioluminescent Trident + Sea-Dragon Fins + 3D Tide Ring
// =========================================================================
private fun DrawScope.drawAbyssLeviathanBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFF06B6D4).copy(alpha = 0.36f), Color(0xFF0C4A6E).copy(alpha = 0.24f), 152f)
    // Golden-Cyan Royal Poseidon Trident rising vertically behind!
    val tx = cx
    drawLine(Color(0xFF0E7490), Offset(tx, cy + 124f * s), Offset(tx, cy - 134f * s), strokeWidth = 5.5f * s, cap = StrokeCap.Round)
    drawLine(Color(0xFF2EE6A6), Offset(tx, cy + 120f * s), Offset(tx, cy - 132f * s), strokeWidth = 2.0f * s, cap = StrokeCap.Round)
    for (side in floatArrayOf(-1f, 1f)) {
        val prong = Path().apply {
            moveTo(tx, cy - 86f * s)
            cubicTo(tx + side * 34f * s, cy - 86f * s, tx + side * 38f * s, cy - 114f * s, tx + side * 26f * s, cy - 134f * s)
        }
        drawPath(prong, color = Color(0xFF2EE6A6), style = Stroke(width = 4.2f * s, cap = StrokeCap.Round))
        // Abyssal bioluminescent sea-dragon fins flanking sides
        translate(cx, cy) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
                val wave = sin(p * 2f * TAU50) * 6f
                rotate(wave, pivot = Offset.Zero) {
                    val fin = Path().apply {
                        moveTo(56f * s, -32f * s)
                        cubicTo(118f * s, -64f * s, 142f * s, -12f * s, 128f * s, 24f * s)
                        cubicTo(106f * s, 52f * s, 72f * s, 44f * s, 54f * s, 26f * s)
                        close()
                    }
                    drawPath(fin, brush = Brush.linearGradient(0f to Color(0xFF0C4A6E), 0.6f to Color(0xFF06B6D4), 1f to Color(0xFF2EE6A6), start = Offset(54f * s, 0f), end = Offset(136f * s, 0f)))
                    drawPath(fin, color = Color(0xFF67E8F9), style = Stroke(width = 1.5f * s))
                }
            }
        }
    }
    drawTilted3DRingHalf(cx, cy, s, 130f, 36f, 20f, true, Color(0xFF06B6D4), Color(0xFF2EE6A6), 4.0f, p, 14, 1f)
}

private fun DrawScope.drawAbyssLeviathanFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF2EE6A6), width = 2.6f)
    drawTilted3DRingHalf(cx, cy, s, 130f, 36f, 20f, false, Color(0xFF2EE6A6), Color.White, 4.2f, p, 14, 1f)
    // Rising luminous deep-sea bubbles
    for (i in 0 until 12) {
        val life = (p * 2f + i / 12f) % 1f
        val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        val bx = cx + (sin(i * 5.1f) * 92f + sin(p * 2f * TAU50 + i) * 10f) * s
        val by = cy + (96f - life * 206f) * s
        val r = (2.8f + (i % 3) * 1.8f) * s
        drawCircle(Color(0xFF67E8F9).copy(alpha = a * 0.85f), radius = r, center = Offset(bx, by), style = Stroke(width = 1.4f * s))
        drawCircle(Color.White.copy(alpha = a * 0.8f), radius = r * 0.3f, center = Offset(bx - r * 0.3f, by - r * 0.3f))
    }
}

// =========================================================================
// LEGENDARY #10: SAKUGA SHOGUN — Crossed Crimson Katanas + Glowing Torii + Moonlight Slash
// =========================================================================
private fun DrawScope.drawSakugaShogunBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFFF2E55).copy(alpha = 0.36f), Color(0xFF09090B).copy(alpha = 0.25f), 152f)
    // Glowing Crimson Torii Gate silhouette behind top
    val ty = cy - 92f * s
    drawLine(Color(0xFFDC2626), Offset(cx - 78f * s, ty - 14f * s), Offset(cx + 78f * s, ty - 14f * s), strokeWidth = 9f * s, cap = StrokeCap.Round)
    drawLine(Color(0xFF991B1B), Offset(cx - 64f * s, ty + 4f * s), Offset(cx + 64f * s, ty + 4f * s), strokeWidth = 5.5f * s)
    drawLine(Color(0xFFDC2626), Offset(cx - 48f * s, ty - 10f * s), Offset(cx - 56f * s, cy + 44f * s), strokeWidth = 7f * s)
    drawLine(Color(0xFFDC2626), Offset(cx + 48f * s, ty - 10f * s), Offset(cx + 56f * s, cy + 44f * s), strokeWidth = 7f * s)
    // Twin Crossed Obsidian-Crimson Katana Blades!
    for (deg in floatArrayOf(-42f, 42f)) {
        translate(cx, cy) {
            rotate(deg, pivot = Offset.Zero) {
                val blade = Path().apply {
                    moveTo(-4f * s, 108f * s)
                    lineTo(-4f * s, -124f * s)
                    lineTo(5f * s, -138f * s)
                    lineTo(5f * s, 108f * s)
                    close()
                }
                drawPath(blade, brush = Brush.verticalGradient(0f to Color.White, 0.45f to Color(0xFFCBD5E1), 1f to Color(0xFF09090B), startY = -138f * s, endY = 108f * s))
                drawLine(Color(0xFFFF2E55), Offset(4.5f * s, -134f * s), Offset(4.5f * s, 88f * s), strokeWidth = 2.0f * s, blendMode = BlendMode.Plus)
                // Tsuba handguard & hilt
                drawLine(Color(0xFFFACC15), Offset(-14f * s, 92f * s), Offset(14f * s, 92f * s), strokeWidth = 4.5f * s, cap = StrokeCap.Round)
            }
        }
    }
}

private fun DrawScope.drawSakugaShogunFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFF2E55), width = 2.6f)
    // Sweeping anime katana slash arc crossing foreground!
    val slashProg = (p * 2f) % 1f
    val slashAlpha = sin(slashProg * PI.toFloat()).coerceIn(0f, 1f)
    val startDeg = -35f + slashProg * 40f
    drawArc(
        color = Color(0xFFFF2E55).copy(alpha = slashAlpha * 0.85f),
        startAngle = startDeg,
        sweepAngle = 145f,
        useCenter = false,
        topLeft = Offset(cx - (R50 + 18f) * s, cy - (R50 + 18f) * s),
        size = Size((R50 + 18f) * 2f * s, (R50 + 18f) * 2f * s),
        style = Stroke(width = 10f * s * slashAlpha, cap = StrokeCap.Round),
        blendMode = BlendMode.Plus,
    )
    drawArc(
        color = Color.White.copy(alpha = slashAlpha),
        startAngle = startDeg + 15f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(cx - (R50 + 18f) * s, cy - (R50 + 18f) * s),
        size = Size((R50 + 18f) * 2f * s, (R50 + 18f) * 2f * s),
        style = Stroke(width = 3.2f * s * slashAlpha, cap = StrokeCap.Round),
        blendMode = BlendMode.Plus,
    )
    // Falling sakura petals
    for (i in 0 until 10) {
        val life = (p + i / 10f) % 1f
        val px = cx + (90f - life * 192f) * s
        val py = cy + (-72f + life * 164f + sin(p * 2f * TAU50 + i) * 14f) * s
        val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        translate(px, py) {
            rotate(p * 360f + i * 36f, pivot = Offset.Zero) {
                drawOval(Color(0xFFFFB3C6).copy(alpha = a * 0.92f), Offset(-6f * s, -3.2f * s), Size(12f * s, 6.4f * s))
            }
        }
    }
}

// =========================================================================
// 20 EPIC FRAMES (E01 .. E20) — Distinct Sculpted Silhouettes + Theme VFX
// =========================================================================
private fun DrawScope.drawEpicPharaohBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFFACC15).copy(alpha = 0.34f), Color(0xFF1D4ED8).copy(alpha = 0.16f))
    // Golden Winged Egyptian Sun-Disc Crest behind top!
    val sy = cy - 92f * s
    for (side in floatArrayOf(-1f, 1f)) {
        translate(cx, sy) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
                val wing = Path().apply {
                    moveTo(16f * s, 0f); lineTo(92f * s, -18f * s); lineTo(82f * s, 8f * s); lineTo(20f * s, 14f * s); close()
                }
                drawPath(wing, brush = Brush.linearGradient(0f to Color(0xFFFACC15), 1f to Color(0xFF2563EB), start = Offset.Zero, end = Offset(92f * s, 0f)))
            }
        }
    }
    drawCircle(Color(0xFFFACC15), radius = 20f * s, center = Offset(cx, sy))
    drawCircle(Color(0xFFFEF08A), radius = 14f * s, center = Offset(cx, sy))
}
private fun DrawScope.drawEpicPharaohFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFACC15), width = 3.0f)
    drawCircle(Color(0xFF1D4ED8), radius = (R50 + 7f) * s, center = Offset(cx, cy), style = Stroke(width = 4.2f * s))
    drawStar4(cx, cy + (R50 + 8f) * s, 9f * s, Color(0xFF38BDF8), additive = true)
    for (i in 0 until 8) {
        val a = (i / 8f + p) * TAU50
        drawCircle(Color(0xFFFEF08A), radius = 2.4f * s, center = Offset(cx + cos(a) * (R50 + 16f) * s, cy + sin(a) * (R50 + 16f) * s), blendMode = BlendMode.Plus)
    }
}

private fun DrawScope.drawSakuraBlossom5(x: Float, y: Float, r: Float, rotDeg: Float) {
    translate(x, y) {
        rotate(rotDeg, pivot = Offset.Zero) {
            for (i in 0 until 5) {
                rotate(i * 72f, pivot = Offset.Zero) {
                    val pt = Path().apply {
                        moveTo(0f, 0f)
                        cubicTo(-r * 0.55f, -r * 0.5f, -r * 0.35f, -r, 0f, -r * 0.85f)
                        cubicTo(r * 0.35f, -r, r * 0.55f, -r * 0.5f, 0f, 0f)
                        close()
                    }
                    drawPath(pt, color = Color(0xFFFFB3C6))
                }
            }
            drawCircle(Color(0xFFFDE047), radius = r * 0.22f, center = Offset.Zero)
        }
    }
}
private fun DrawScope.drawEpicSakuraShrineBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFFF8FAB).copy(alpha = 0.32f), Color(0xFFDC2626).copy(alpha = 0.14f))
    val ty = cy - 90f * s
    drawLine(Color(0xFFDC2626), Offset(cx - 72f * s, ty), Offset(cx + 72f * s, ty), strokeWidth = 8f * s, cap = StrokeCap.Round)
    drawLine(Color(0xFFDC2626), Offset(cx - 46f * s, ty), Offset(cx - 46f * s, cy + 40f * s), strokeWidth = 6f * s)
    drawLine(Color(0xFFDC2626), Offset(cx + 46f * s, ty), Offset(cx + 46f * s, cy + 40f * s), strokeWidth = 6f * s)
}
private fun DrawScope.drawEpicSakuraShrineFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFF8FAB), width = 2.4f)
    val sw = sin(p * TAU50) * 8f
    drawSakuraBlossom5(cx - 58f * s, cy + 48f * s, 20f * s, sw)
    drawSakuraBlossom5(cx + 58f * s, cy - 48f * s, 17f * s, -sw)
    for (i in 0 until 8) {
        val l = (p + i / 8f) % 1f
        val a = sin(l * PI.toFloat()).coerceIn(0f, 1f)
        drawOval(Color(0xFFFFD1E8).copy(alpha = a), Offset(cx + (80f - l * 170f) * s, cy + (-70f + l * 150f) * s), Size(9f * s, 5f * s))
    }
}

private fun DrawScope.drawEpicArcaneHexBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFC084FC).copy(alpha = 0.34f), Color(0xFF581C87).copy(alpha = 0.18f))
    drawPolygonRing(cx, cy, 110f * s, 3, p * 360f, Color(0xCCFDE047), 2.4f * s)
    drawPolygonRing(cx, cy, 110f * s, 3, p * 360f + 60f, Color(0xCCC084FC), 2.4f * s)
    drawCircle(Color(0x88C084FC), radius = 110f * s, center = Offset(cx, cy), style = Stroke(width = 2.0f * s))
}
private fun DrawScope.drawEpicArcaneHexFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFC084FC), width = 2.4f)
    for (i in 0 until 6) {
        val a = (i / 6f - p) * TAU50
        drawStar4(cx + cos(a) * (R50 + 18f) * s, cy + sin(a) * (R50 + 18f) * s, 7f * s, Color(0xFFFEF08A), additive = true)
    }
}

private fun DrawScope.drawEpicSynthHorizonBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFFF2E93).copy(alpha = 0.34f), Color(0xFF00F5D4).copy(alpha = 0.16f))
    // Striped 80s Sunset Sun peaking behind top!
    val sy = cy - 42f * s
    val sr = 66f * s
    drawCircle(brush = Brush.verticalGradient(0f to Color(0xFFFFE066), 0.55f to Color(0xFFFF2E93), 1f to Color(0xFF7E22CE), startY = sy - sr, endY = sy + sr), radius = sr, center = Offset(cx, sy))
    for (stripe in 0 until 4) {
        val y = sy + (12f + stripe * 13f) * s
        drawLine(Color(0xFF09090B), Offset(cx - sr, y), Offset(cx + sr, y), strokeWidth = (3f + stripe * 1.2f) * s)
    }
}
private fun DrawScope.drawEpicSynthHorizonFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF00F5D4), width = 2.6f)
    drawPolygonRing(cx, cy, (R50 + 18f) * s, 3, -90f + sin(p * TAU50) * 8f, Color(0xFFFF2E93), 2.6f * s)
    for (i in 0 until 7) {
        val bh = (6f + (0.5f + 0.5f * sin(p * 4f * TAU50 + i * 0.9f)) * 14f) * s
        val bx = cx + (i - 3) * 11f * s
        drawLine(Color(0xFF00F5D4), Offset(bx, cy + (R50 + 12f) * s), Offset(bx, cy + (R50 + 12f) * s + bh), strokeWidth = 3.2f * s, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawEpicAmethystBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFA855F7).copy(alpha = 0.34f), Color(0xFF581C87).copy(alpha = 0.20f))
    for (i in 0 until 10) {
        val deg = i * 36f + 12f
        val len = (36f + (i % 3) * 14f) * s
        translate(cx, cy) {
            rotate(deg, pivot = Offset.Zero) {
                val cr = Path().apply {
                    moveTo(-9f * s, -R50 * s)
                    lineTo(0f, -(R50 * s + len))
                    lineTo(9f * s, -R50 * s)
                    close()
                }
                drawPath(cr, brush = Brush.verticalGradient(0f to Color(0xFFF3E8FF), 0.45f to Color(0xFFA855F7), 1f to Color(0xFF3B0764), startY = -(R50 * s + len), endY = -R50 * s))
                drawPath(cr, color = Color(0xFFE9D5FF), style = Stroke(width = 1.2f * s))
            }
        }
    }
}
private fun DrawScope.drawEpicAmethystFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFE9D5FF), width = 2.4f)
    for (i in 0 until 5) {
        val a = (i / 5f + p) * TAU50
        drawStar4(cx + cos(a) * (R50 + 22f) * s, cy + sin(a) * (R50 + 22f) * s, 7.5f * s, Color.White, additive = true)
    }
}

private fun DrawScope.drawKoiFish(cx: Float, cy: Float, rr: Float, ang: Float, bodyCol: Color, finCol: Color, s: Float) {
    val x = cx + cos(ang) * rr
    val y = cy + sin(ang) * rr
    translate(x, y) {
        rotate(ang * 180f / PI.toFloat() + 90f, pivot = Offset.Zero) {
            val body = Path().apply {
                moveTo(0f, -18f * s)
                cubicTo(11f * s, -8f * s, 8f * s, 10f * s, 0f, 22f * s)
                cubicTo(-8f * s, 10f * s, -11f * s, -8f * s, 0f, -18f * s)
                close()
            }
            drawPath(body, color = bodyCol)
            drawPath(body, color = finCol, style = Stroke(width = 1.2f * s))
            val tail = Path().apply { moveTo(0f, 20f * s); lineTo(-10f * s, 32f * s); lineTo(10f * s, 32f * s); close() }
            drawPath(tail, color = finCol)
        }
    }
}
private fun DrawScope.drawEpicKoiBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFF2DD4BF).copy(alpha = 0.30f), Color(0xFF0E7490).copy(alpha = 0.16f))
    val rRipple = (R50 + 18f + (p * 32f)) * s
    drawCircle(Color(0xFF5EEAD4).copy(alpha = (1f - p) * 0.65f), radius = rRipple, center = Offset(cx, cy), style = Stroke(width = 2.0f * s))
}
private fun DrawScope.drawEpicKoiFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF5EEAD4), width = 2.4f)
    val a = p * TAU50
    drawKoiFish(cx, cy, (R50 + 18f) * s, a, Color(0xFFFF5722), Color(0xFFFDE047), s)
    drawKoiFish(cx, cy, (R50 + 18f) * s, a + PI.toFloat(), Color(0xFFF8FAFC), Color(0xFFFF5722), s)
}

private fun DrawScope.drawEpicRoyalCrownBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFFACC15).copy(alpha = 0.36f), Color(0xFFB45309).copy(alpha = 0.16f))
}
private fun DrawScope.drawEpicRoyalCrownFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFACC15), width = 3.0f)
    val ty = cy - R50 * s - 4f * s
    val crown = Path().apply {
        moveTo(cx - 46f * s, ty + 14f * s)
        lineTo(cx - 52f * s, ty - 24f * s)
        lineTo(cx - 24f * s, ty - 4f * s)
        lineTo(cx, ty - 38f * s)
        lineTo(cx + 24f * s, ty - 4f * s)
        lineTo(cx + 52f * s, ty - 24f * s)
        lineTo(cx + 46f * s, ty + 14f * s)
        close()
    }
    drawPath(crown, brush = Brush.verticalGradient(0f to Color(0xFFFEF9C3), 0.55f to Color(0xFFFACC15), 1f to Color(0xFFB45309), startY = ty - 38f * s, endY = ty + 14f * s))
    drawPath(crown, color = Color(0xFF78350F), style = Stroke(width = 1.5f * s))
    drawCircle(Color(0xFFE11D48), radius = 5.5f * s, center = Offset(cx, ty - 4f * s))
    drawCircle(Color(0xFF10B981), radius = 4f * s, center = Offset(cx - 24f * s, ty + 2f * s))
    drawCircle(Color(0xFF10B981), radius = 4f * s, center = Offset(cx + 24f * s, ty + 2f * s))
    drawStar4(cx, ty - 38f * s, 9f * s, Color.White, additive = true)
}

private fun DrawScope.drawEpicShinobiBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFF6366F1).copy(alpha = 0.34f), Color(0xFF1E1B4B).copy(alpha = 0.24f))
}
private fun DrawScope.drawEpicShinobiFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF818CF8), width = 2.4f)
    for (i in 0 until 4) {
        val orb = (i / 4f + p) * TAU50
        val sx = cx + cos(orb) * (R50 + 24f) * s
        val sy = cy + sin(orb) * (R50 + 24f) * s
        translate(sx, sy) {
            rotate(p * 1080f + i * 45f, pivot = Offset.Zero) {
                drawStar4(0f, 0f, 15f * s, Color(0xFF1E1B4B))
                drawStar4(0f, 0f, 11f * s, Color(0xFFC7D2FE))
                drawCircle(Color(0xFF09090B), radius = 3.2f * s, center = Offset.Zero)
            }
        }
    }
}

private fun DrawScope.drawEpicEmeraldElfBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFF10B981).copy(alpha = 0.32f), Color(0xFF064E3B).copy(alpha = 0.18f))
    for (i in 0 until 12) {
        val deg = i * 30f
        val rad = deg * PI.toFloat() / 180f
        val lx = cx + cos(rad) * (R50 + 16f) * s
        val ly = cy + sin(rad) * (R50 + 16f) * s
        translate(lx, ly) {
            rotate(deg + 45f + sin(p * 2f * TAU50 + i) * 5f, pivot = Offset.Zero) {
                drawOval(Color(0xFF10B981), Offset(-11f * s, -4.5f * s), Size(22f * s, 9f * s))
                drawOval(Color(0xFF6EE7B7), Offset(-11f * s, -4.5f * s), Size(22f * s, 9f * s), style = Stroke(width = 1.1f * s))
            }
        }
    }
}
private fun DrawScope.drawEpicEmeraldElfFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF6EE7B7), width = 2.4f)
    for (i in 0 until 8) {
        val a = (i / 8f + p) * TAU50
        val rr = (R50 + 16f + sin(p * 3f * TAU50 + i * 2f) * 8f) * s
        drawCircle(Color(0xFFFDE68A), radius = 2.8f * s, center = Offset(cx + cos(a) * rr, cy + sin(a) * rr), blendMode = BlendMode.Plus)
    }
}

private fun DrawScope.drawEpicMagmaBack(cx: Float, cy: Float, s: Float, p: Float) {
    val pulse = 0.5f + 0.5f * sin(p * 2f * TAU50)
    drawGlowHalo(cx, cy, s, Color(0xFFFF5722).copy(alpha = 0.36f + pulse * 0.18f), Color(0xFF451A03).copy(alpha = 0.25f))
    for (i in 0 until 8) {
        val deg = i * 45f
        translate(cx, cy) {
            rotate(deg, pivot = Offset.Zero) {
                val rock = Path().apply { moveTo(-18f * s, -(R50 + 2f) * s); lineTo(-12f * s, -(R50 + 24f) * s); lineTo(12f * s, -(R50 + 20f) * s); lineTo(18f * s, -(R50 + 2f) * s); close() }
                drawPath(rock, color = Color(0xFF1C1917))
                drawPath(rock, color = Color(0xFFFF5722).copy(alpha = 0.7f + pulse * 0.3f), style = Stroke(width = 2.2f * s))
            }
        }
    }
}
private fun DrawScope.drawEpicMagmaFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFF6D00), width = 2.8f)
    for (i in 0 until 10) {
        val l = (p * 2f + i / 10f) % 1f
        val a = sin(l * PI.toFloat()).coerceIn(0f, 1f)
        drawCircle(Color(0xFFFFC107).copy(alpha = a), radius = 2.5f * s, center = Offset(cx + sin(i * 6.1f) * 84f * s, cy + (84f - l * 184f) * s), blendMode = BlendMode.Plus)
    }
}

private fun DrawScope.drawEpicPlasmaBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFF00F5D4).copy(alpha = 0.32f), Color(0xFF065F46).copy(alpha = 0.18f))
    drawPolygonRing(cx, cy, (R50 + 28f) * s, 6, p * 360f, Color(0xFF00F5D4), 2.8f * s)
    drawPolygonRing(cx, cy, (R50 + 18f) * s, 6, -p * 360f, Color(0xFF22C55E), 2.2f * s)
}
private fun DrawScope.drawEpicPlasmaFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF00F5D4), width = 2.4f)
    for (i in 0 until 6) {
        val a = (i / 6f + p) * TAU50
        drawCircle(Color.White, radius = 3.5f * s, center = Offset(cx + cos(a) * (R50 + 28f) * s, cy + sin(a) * (R50 + 28f) * s), blendMode = BlendMode.Plus)
    }
}

private fun DrawScope.drawEpicHarpBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFFDE047).copy(alpha = 0.30f), Color(0xFF3B82F6).copy(alpha = 0.18f))
    for (side in floatArrayOf(-1f, 1f)) {
        translate(cx, cy) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
                val frame = Path().apply {
                    moveTo(32f * s, 62f * s)
                    cubicTo(106f * s, 44f * s, 118f * s, -48f * s, 72f * s, -94f * s)
                    cubicTo(54f * s, -108f * s, 44f * s, -84f * s, 58f * s, -72f * s)
                }
                drawPath(frame, color = Color(0xFFFACC15), style = Stroke(width = 5.5f * s, cap = StrokeCap.Round))
                for (st in 0 until 3) {
                    val sx = (64f + st * 12f) * s
                    drawLine(Color(0x9993C5FD), Offset(sx, -64f * s), Offset(sx - 10f * s, 44f * s), strokeWidth = 1.2f * s)
                }
            }
        }
    }
}
private fun DrawScope.drawEpicHarpFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFDE047), width = 2.4f)
    for (i in 0 until 6) {
        val a = (i / 6f + p) * TAU50
        drawStar4(cx + cos(a) * (R50 + 18f) * s, cy + sin(a) * (R50 + 18f) * s, 7f * s, Color.White, additive = true)
    }
}

private fun DrawScope.drawEpicCrimsonOniBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFDC2626).copy(alpha = 0.34f), Color(0xFF18181B).copy(alpha = 0.22f))
    for (side in floatArrayOf(-1f, 1f)) {
        translate(cx, cy) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
                val horn = Path().apply {
                    moveTo(32f * s, -46f * s)
                    cubicTo(62f * s, -66f * s, 78f * s, -96f * s, 58f * s, -124f * s)
                    cubicTo(54f * s, -96f * s, 34f * s, -72f * s, 16f * s, -54f * s)
                    close()
                }
                drawPath(horn, brush = Brush.linearGradient(0f to Color(0xFF7F1D1D), 0.7f to Color(0xFFEF4444), 1f to Color(0xFFFACC15), start = Offset(24f * s, -50f * s), end = Offset(62f * s, -124f * s)))
                drawPath(horn, color = Color(0xFFFACC15), style = Stroke(width = 1.4f * s))
            }
        }
    }
}
private fun DrawScope.drawEpicCrimsonOniFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFEF4444), width = 2.6f)
    // Braided golden shimenawa cord below rim
    drawArc(Color(0xFFFACC15), 40f, 100f, false, Offset(cx - (R50 + 9f) * s, cy - (R50 + 9f) * s), Size((R50 + 9f) * 2f * s, (R50 + 9f) * 2f * s), style = Stroke(width = 6.5f * s, cap = StrokeCap.Round))
    for (i in 0 until 8) {
        val l = (p * 2f + i / 8f) % 1f
        drawCircle(Color(0xFFFFAB00).copy(alpha = sin(l * PI.toFloat()).coerceIn(0f, 1f)), radius = 2.4f * s, center = Offset(cx + sin(i * 5.7f) * 86f * s, cy + (84f - l * 180f) * s), blendMode = BlendMode.Plus)
    }
}

private fun DrawScope.drawEpicJadeLotusBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFF2DD4BF).copy(alpha = 0.32f), Color(0xFF0F766E).copy(alpha = 0.16f))
}
private fun DrawScope.drawEpicJadeLotusFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFF99F6E4), width = 2.4f)
    val breathe = sin(p * 2f * TAU50) * 4f
    for (i in -3..3) {
        translate(cx, cy + R50 * s + 4f * s) {
            rotate(i * 22f + breathe * (if (i < 0) -1f else 1f), pivot = Offset.Zero) {
                val len = (36f - kotlin.math.abs(i) * 4f) * s
                val pt = Path().apply { moveTo(0f, 0f); cubicTo(-14f * s, -len * 0.45f, -10f * s, -len, 0f, -len * 1.08f); cubicTo(10f * s, -len, 14f * s, -len * 0.45f, 0f, 0f); close() }
                drawPath(pt, brush = Brush.verticalGradient(0f to Color.White, 0.55f to Color(0xFF5EEAD4), 1f to Color(0xFF0F766E), startY = -len, endY = 0f))
                drawPath(pt, color = Color(0xFFF0FDFA), style = Stroke(width = 1.1f * s))
            }
        }
    }
}

private fun DrawScope.drawEpicAngelDoveBack(cx: Float, cy: Float, s: Float, p: Float) {
    val fl = sin(p * 2f * TAU50)
    drawGlowHalo(cx, cy, s, Color.White.copy(alpha = 0.30f), Color(0xFFBAE6FD).copy(alpha = 0.16f))
    for (side in floatArrayOf(-1f, 1f)) {
        translate(cx, cy) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
                rotate(fl * 7f, pivot = Offset.Zero) {
                    for (idx in 0 until 4) {
                        val len = (96f - idx * 14f) * s
                        rotate(-26f + idx * 18f, pivot = Offset(44f * s, 0f)) {
                            val feather = Path().apply {
                                moveTo(44f * s, 0f)
                                cubicTo(44f * s + len * 0.4f, -16f * s, 44f * s + len * 0.8f, -10f * s, 44f * s + len, 0f)
                                cubicTo(44f * s + len * 0.7f, 10f * s, 44f * s + len * 0.35f, 12f * s, 44f * s, 0f)
                                close()
                            }
                            drawPath(feather, brush = Brush.linearGradient(0f to Color(0xFFBAE6FD), 0.55f to Color.White, 1f to Color(0xFFFFFBEB), start = Offset(44f * s, 0f), end = Offset(44f * s + len, 0f)))
                        }
                    }
                }
            }
        }
    }
    drawOval(Color(0xFFFFFBEB), Offset(cx - 42f * s, cy - (R50 + 30f) * s), Size(84f * s, 18f * s), style = Stroke(width = 3.2f * s))
}
private fun DrawScope.drawEpicAngelDoveFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color.White, width = 2.4f)
    drawStar4(cx, cy - (R50 + 21f) * s, 8f * s, Color(0xFFFEF08A), additive = true)
}

private fun DrawScope.drawEpicVinylGoldBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFFACC15).copy(alpha = 0.28f), Color(0xFF18181B).copy(alpha = 0.25f))
    // Spinning Grooved Gold-Black Audiophile Vinyl Disc peeking right!
    val vx = cx + 26f * s
    drawCircle(Color(0xFF09090B), radius = 84f * s, center = Offset(vx, cy))
    for (gr in 0 until 4) {
        drawCircle(Color(0x55FACC15), radius = (58f + gr * 7f) * s, center = Offset(vx, cy), style = Stroke(width = 1.2f * s))
    }
    drawArc(Color(0x88FEF08A), p * 360f, 55f, false, Offset(vx - 74f * s, cy - 74f * s), Size(148f * s, 148f * s), style = Stroke(width = 4.5f * s, cap = StrokeCap.Round))
}
private fun DrawScope.drawEpicVinylGoldFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFACC15), width = 2.6f)
    // Sleek metallic tonearm resting on upper-right edge
    drawLine(Color(0xFFE2E8F0), Offset(cx + 88f * s, cy - 72f * s), Offset(cx + 58f * s, cy + 16f * s), strokeWidth = 3.2f * s, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFACC15), radius = 7f * s, center = Offset(cx + 88f * s, cy - 72f * s))
}

private fun DrawScope.drawEpicTarotBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFA855F7).copy(alpha = 0.30f), Color(0xFFEAB308).copy(alpha = 0.16f))
    // Ornate Art-Deco Gold Diamond Frame behind
    drawPolygonRing(cx, cy, (R50 + 38f) * s, 4, 0f, Color(0xFFEAB308), 2.6f * s)
    drawPolygonRing(cx, cy, (R50 + 30f) * s, 4, 45f, Color(0x99C084FC), 1.8f * s)
}
private fun DrawScope.drawEpicTarotFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFEAB308), width = 2.4f)
    // All-Seeing Mystic Eye crest at bottom
    val ey = cy + (R50 + 14f) * s
    val eye = Path().apply { moveTo(cx - 22f * s, ey); quadraticTo(cx, ey - 14f * s, cx + 22f * s, ey); quadraticTo(cx, ey + 14f * s, cx - 22f * s, ey); close() }
    drawPath(eye, color = Color(0xFF1E1B4B))
    drawPath(eye, color = Color(0xFFFEF08A), style = Stroke(width = 1.8f * s))
    drawCircle(Color(0xFFC084FC), radius = 5f * s, center = Offset(cx, ey))
    drawCircle(Color.White, radius = 2f * s, center = Offset(cx, ey))
}

private fun DrawScope.drawMiniButterfly(x: Float, y: Float, sc: Float, flap: Float, c0: Color, c1: Color) {
    translate(x, y) {
        for (side in floatArrayOf(-1f, 1f)) {
            scale(scaleX = side * (0.65f + flap * 0.35f), scaleY = 1f, pivot = Offset.Zero) {
                drawOval(c0, Offset(0f, -10f * sc), Size(14f * sc, 11f * sc))
                drawOval(c1, Offset(0f, 0f), Size(10f * sc, 9f * sc))
            }
        }
    }
}
private fun DrawScope.drawEpicButterflyBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFF472B6).copy(alpha = 0.28f), Color(0xFF38BDF8).copy(alpha = 0.18f))
}
private fun DrawScope.drawEpicButterflyFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFF9A8D4), width = 2.4f)
    val cols = arrayOf(Color(0xFFF472B6) to Color(0xFFC084FC), Color(0xFF38BDF8) to Color(0xFF818CF8))
    for (i in 0 until 4) {
        val a = (i / 4f + p) * TAU50
        val rr = (R50 + 22f + sin(p * 3f * TAU50 + i * 2f) * 6f) * s
        val fl = 0.5f + 0.5f * sin(p * 6f * TAU50 + i)
        val c = cols[i % 2]
        drawMiniButterfly(cx + cos(a) * rr, cy + sin(a) * rr, s * 1.15f, fl, c.first, c.second)
    }
}

private fun DrawScope.drawEpicVoltStrikerBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFFFACC15).copy(alpha = 0.34f), Color(0xFF38BDF8).copy(alpha = 0.18f))
    for (side in floatArrayOf(-1f, 1f)) {
        translate(cx, cy) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset.Zero) {
                val bolt = Path().apply {
                    moveTo(54f * s, -22f * s); lineTo(128f * s, -58f * s); lineTo(98f * s, -10f * s)
                    lineTo(136f * s, -4f * s); lineTo(62f * s, 42f * s); lineTo(82f * s, 6f * s); close()
                }
                drawPath(bolt, brush = Brush.linearGradient(0f to Color(0xFFF59E0B), 0.7f to Color(0xFFFEF08A), 1f to Color.White, start = Offset(54f * s, 0f), end = Offset(136f * s, -40f * s)))
            }
        }
    }
}
private fun DrawScope.drawEpicVoltStrikerFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFFACC15), width = 2.6f)
    for (i in 0 until 6) {
        val a = (i / 6f + p * 2f) * TAU50
        drawStar4(cx + cos(a) * (R50 + 16f) * s, cy + sin(a) * (R50 + 16f) * s, 6.5f * s, Color.White, additive = true)
    }
}

private fun DrawScope.drawEpicFrostCrownBack(cx: Float, cy: Float, s: Float, p: Float) {
    drawGlowHalo(cx, cy, s, Color(0xFF7DD3FC).copy(alpha = 0.34f), Color(0xFF0284C7).copy(alpha = 0.16f))
    drawPolygonRing(cx, cy, (R50 + 24f) * s, 6, p * 180f, Color(0x99BAE6FD), 2.0f * s)
}
private fun DrawScope.drawEpicFrostCrownFront(cx: Float, cy: Float, s: Float, p: Float) {
    drawAvatarSpecRim(cx, cy, s, Color(0xFFBAE6FD), width = 2.6f)
    val ty = cy - R50 * s - 4f * s
    for (i in -2..2) {
        val h = (32f - kotlin.math.abs(i) * 7f) * s
        val bx = cx + i * 16f * s
        val sp = Path().apply { moveTo(bx - 6f * s, ty + 8f * s); lineTo(bx, ty - h); lineTo(bx + 6f * s, ty + 8f * s); close() }
        drawPath(sp, color = Color(0xFFE0F2FE))
        drawPath(sp, color = Color(0xFF38BDF8), style = Stroke(width = 1.2f * s))
    }
    for (i in 0 until 6) {
        val a = (i / 6f + p) * TAU50
        drawStar4(cx + cos(a) * (R50 + 20f) * s, cy + sin(a) * (R50 + 20f) * s, 6.5f * s, Color.White, additive = true)
    }
}

// =========================================================================
// 15 UNCOMMON FRAMES (U01 .. U15) — Crisp, Clean, Signature Minimal-Animated
// =========================================================================
private fun DrawScope.drawUncommonBack(frame: AvatarFrame, cx: Float, cy: Float, s: Float, p: Float) {
    val c0 = Color(frame.colors.firstOrNull() ?: 0xFF2EE6A6L)
    val pulse = 0.5f + 0.5f * sin(p * 2f * TAU50)
    drawGlowHalo(cx, cy, s, c0.copy(alpha = 0.22f + pulse * 0.10f), Color.Transparent, 124f)
}

private fun DrawScope.drawUncommonFront(frame: AvatarFrame, cx: Float, cy: Float, s: Float, p: Float) {
    val c0 = Color(frame.colors.firstOrNull() ?: 0xFF2EE6A6L)
    val c1 = Color(frame.colors.getOrElse(1) { frame.colors.firstOrNull() ?: 0xFFFFFFFFL })
    val rot = p * 360f
    drawAvatarSpecRim(cx, cy, s, c0, width = 2.2f)
    when (frame) {
        AvatarFrame.PEAK_U01_MINT_ORBIT -> {
            drawArc(c1, rot, 110f, false, Offset(cx - (R50 + 9f) * s, cy - (R50 + 9f) * s), Size((R50 + 9f) * 2f * s, (R50 + 9f) * 2f * s), style = Stroke(width = 2.6f * s, cap = StrokeCap.Round))
            drawArc(c0, rot + 180f, 110f, false, Offset(cx - (R50 + 9f) * s, cy - (R50 + 9f) * s), Size((R50 + 9f) * 2f * s, (R50 + 9f) * 2f * s), style = Stroke(width = 2.6f * s, cap = StrokeCap.Round))
            val a = p * TAU50
            drawCircle(Color.White, radius = 4f * s, center = Offset(cx + cos(a) * (R50 + 9f) * s, cy + sin(a) * (R50 + 9f) * s), blendMode = BlendMode.Plus)
        }
        AvatarFrame.PEAK_U02_ROSE_QUARTZ -> {
            drawPolygonRing(cx, cy, (R50 + 10f) * s, 8, 22.5f, c1.copy(alpha = 0.85f), 2.0f * s)
            drawStar4(cx + 56f * s, cy - 52f * s, 8f * s, Color.White, additive = true)
            drawStar4(cx - 56f * s, cy + 52f * s, 6f * s, c0, additive = true)
        }
        AvatarFrame.PEAK_U03_COBALT_HUD -> {
            for (k in 0 until 4) {
                drawArc(c0, rot + k * 90f, 32f, false, Offset(cx - (R50 + 10f) * s, cy - (R50 + 10f) * s), Size((R50 + 10f) * 2f * s, (R50 + 10f) * 2f * s), style = Stroke(width = 3.2f * s))
            }
        }
        AvatarFrame.PEAK_U04_AMBER_PULSE -> {
            val w = (2.0f + sin(p * 2f * TAU50) * 1.2f) * s
            drawCircle(c1.copy(alpha = 0.78f), radius = (R50 + 10f) * s, center = Offset(cx, cy), style = Stroke(width = w))
        }
        AvatarFrame.PEAK_U05_SILVER_CRESCENT -> {
            val mx = cx + 52f * s
            val my = cy - 52f * s
            drawArc(Color.White, 130f, 220f, false, Offset(mx - 12f * s, my - 12f * s), Size(24f * s, 24f * s), style = Stroke(width = 3.2f * s, cap = StrokeCap.Round))
            drawStar4(mx - 8f * s, my - 8f * s, 5.5f * s, c0, additive = true)
        }
        AvatarFrame.PEAK_U06_MINI_EQUALIZER -> {
            for (i in 0 until 16) {
                val a = (i / 16f) * TAU50
                val h = (5f + (0.5f + 0.5f * sin(p * 4f * TAU50 + i * 0.9f)) * 10f) * s
                drawLine(if (i % 2 == 0) c0 else c1, Offset(cx + cos(a) * (R50 + 5f) * s, cy + sin(a) * (R50 + 5f) * s), Offset(cx + cos(a) * (R50 + 5f + h / s) * s, cy + sin(a) * (R50 + 5f + h / s) * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)
            }
        }
        AvatarFrame.PEAK_U07_SAKURA_MIST -> {
            for (i in 0 until 4) {
                val a = (i / 4f + p) * TAU50
                translate(cx + cos(a) * (R50 + 12f) * s, cy + sin(a) * (R50 + 12f) * s) {
                    rotate(rot + i * 45f, pivot = Offset.Zero) {
                        drawOval(c0, Offset(-6f * s, -3.2f * s), Size(12f * s, 6.4f * s))
                    }
                }
            }
        }
        AvatarFrame.PEAK_U08_OBSIDIAN_GOLD -> {
            drawCircle(Color(0xFF18181B), radius = (R50 + 6f) * s, center = Offset(cx, cy), style = Stroke(width = 7f * s))
            drawCircle(c0.copy(alpha = 0.85f), radius = (R50 + 10f) * s, center = Offset(cx, cy), style = Stroke(width = 1.6f * s))
            drawArc(Color.White, rot, 36f, false, Offset(cx - (R50 + 10f) * s, cy - (R50 + 10f) * s), Size((R50 + 10f) * 2f * s, (R50 + 10f) * 2f * s), style = Stroke(width = 2.4f * s, cap = StrokeCap.Round))
        }
        AvatarFrame.PEAK_U09_AURORA_THREAD -> {
            drawTilted3DRingHalf(cx, cy, s, 96f, 24f, -18f, false, c0, Color.White, 2.6f, p, 8, 1f)
        }
        AvatarFrame.PEAK_U10_CORAL_WAVE -> {
            drawArc(c0, rot, 130f, false, Offset(cx - (R50 + 8f) * s, cy - (R50 + 8f) * s), Size((R50 + 8f) * 2f * s, (R50 + 8f) * 2f * s), style = Stroke(width = 3.0f * s, cap = StrokeCap.Round))
            drawArc(c1, -rot, 130f, false, Offset(cx - (R50 + 14f) * s, cy - (R50 + 14f) * s), Size((R50 + 14f) * 2f * s, (R50 + 14f) * 2f * s), style = Stroke(width = 2.2f * s, cap = StrokeCap.Round))
        }
        AvatarFrame.PEAK_U11_CYBER_GRID -> {
            drawPolygonRing(cx, cy, (R50 + 13f) * s, 8, 0f, c0, 2.2f * s)
            for (i in 0 until 4) {
                val a = (i * 90f) * PI.toFloat() / 180f
                val pulse = 0.45f + 0.55f * sin(p * 4f * TAU50 + i)
                drawCircle(c1.copy(alpha = pulse), radius = 3.5f * s, center = Offset(cx + cos(a) * (R50 + 13f) * s, cy + sin(a) * (R50 + 13f) * s))
            }
        }
        AvatarFrame.PEAK_U12_LAVENDER_STAR -> {
            for (i in 0 until 4) {
                val a = (i / 4f + 0.125f) * TAU50
                val sc = 0.65f + 0.45f * sin(p * 2f * TAU50 + i * 1.5f)
                drawStar4(cx + cos(a) * (R50 + 12f) * s, cy + sin(a) * (R50 + 12f) * s, 8f * s * sc, Color.White, additive = true)
            }
        }
        AvatarFrame.PEAK_U13_RUBY_SPARK -> {
            val a = p * TAU50
            drawArc(c0, rot - 48f, 48f, false, Offset(cx - (R50 + 8f) * s, cy - (R50 + 8f) * s), Size((R50 + 8f) * 2f * s, (R50 + 8f) * 2f * s), style = Stroke(width = 3.5f * s, cap = StrokeCap.Round))
            drawCircle(Color.White, radius = 4.2f * s, center = Offset(cx + cos(a) * (R50 + 8f) * s, cy + sin(a) * (R50 + 8f) * s), blendMode = BlendMode.Plus)
        }
        AvatarFrame.PEAK_U14_FOREST_DEW -> {
            drawArc(c0, 35f, 110f, false, Offset(cx - (R50 + 8f) * s, cy - (R50 + 8f) * s), Size((R50 + 8f) * 2f * s, (R50 + 8f) * 2f * s), style = Stroke(width = 3.2f * s, cap = StrokeCap.Round))
            for (side in floatArrayOf(-1f, 1f)) {
                translate(cx + side * 46f * s, cy + 56f * s) {
                    rotate(side * -30f, pivot = Offset.Zero) { drawOval(c1, Offset(-9f * s, -4f * s), Size(18f * s, 8f * s)) }
                }
            }
            drawCircle(Color.White, radius = 3.5f * s, center = Offset(cx, cy + (R50 + 8f) * s), blendMode = BlendMode.Plus)
        }
        AvatarFrame.PEAK_U15_PLATINUM_WIRE -> {
            drawCircle(c1.copy(alpha = 0.72f), radius = (R50 + 9f) * s, center = Offset(cx, cy), style = Stroke(width = 1.6f * s))
            drawArc(Color.White, rot, 44f, false, Offset(cx - (R50 + 9f) * s, cy - (R50 + 9f) * s), Size((R50 + 9f) * 2f * s, (R50 + 9f) * 2f * s), style = Stroke(width = 2.6f * s, cap = StrokeCap.Round))
        }
        else -> Unit
    }
}

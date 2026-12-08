package com.tecymisut.player.ui

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint as AndroidPaint
import android.graphics.Rect as AndroidRect
import android.graphics.RectF as AndroidRectF
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate as drawRotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import com.tecymisut.player.R
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.ProfileCardEffect
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Engine VFX AAA (v1.2.34):
 * - Chuyển động bộ phận thật trên 10 Khung AVT chủ lực bằng Android native drawBitmapMesh (không cắt hở, viền kim loại đứng yên)
 * - 6 Hiệu ứng Thẻ Profile đa lớp 60fps (bao gồm cây hoa anh đào vẽ tay đung đưa rụng cánh 3D)
 * - Hiệu ứng rung impact + burst điện ảnh cho Flex Profile.
 */

internal object AaaVfxMath {
    val ABYSSAL_LEFT_HORN_POLY: Array<FloatArray> = arrayOf(
        floatArrayOf(0.120f, 0.038f),
        floatArrayOf(0.048f, 0.136f),
        floatArrayOf(0.106f, 0.262f),
        floatArrayOf(0.224f, 0.340f),
        floatArrayOf(0.260f, 0.296f),
        floatArrayOf(0.168f, 0.220f),
        floatArrayOf(0.130f, 0.140f),
    )

    val SAKURA_BLOSSOM_SPAWNS: Array<FloatArray> = arrayOf(
        floatArrayOf(0.56f, 0.16f),
        floatArrayOf(0.50f, 0.30f),
        floatArrayOf(0.76f, 0.08f),
        floatArrayOf(0.83f, 0.35f),
        floatArrayOf(0.75f, 0.44f),
        floatArrayOf(0.85f, 0.60f),
        floatArrayOf(0.94f, 0.14f),
        floatArrayOf(0.60f, 0.22f),
    )

    fun smoothstep(e0: Float, e1: Float, x: Float): Float {
        val t = ((x - e0) / (e1 - e0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    fun pointInPolygon(px: Float, py: Float, poly: Array<FloatArray>, mirrorX: Boolean = false): Boolean {
        var inside = false
        var j = poly.lastIndex
        for (i in poly.indices) {
            val xi = if (mirrorX) 1f - poly[i][0] else poly[i][0]
            val yi = poly[i][1]
            val xj = if (mirrorX) 1f - poly[j][0] else poly[j][0]
            val yj = poly[j][1]
            val intersect = ((yi > py) != (yj > py)) &&
                (px < (xj - xi) * (py - yi) / ((yj - yi).takeIf { abs(it) > 1e-6f } ?: 1e-6f) + xi)
            if (intersect) inside = !inside
            j = i
        }
        return inside
    }

    fun isInAbyssalHorn(nx: Float, ny: Float): Boolean =
        pointInPolygon(nx, ny, ABYSSAL_LEFT_HORN_POLY, mirrorX = false) ||
            pointInPolygon(nx, ny, ABYSSAL_LEFT_HORN_POLY, mirrorX = true)

    fun isInSkullLowerJaw(nx: Float, ny: Float): Boolean =
        ny in 0.924f..0.988f && nx in 0.456f..0.544f

    fun fireLayerWeight(nx: Float, ny: Float, isAbyssalDemon: Boolean): Float {
        val dist = hypot((nx - 0.5f).toDouble(), (ny - 0.5f).toDouble()).toFloat()
        var fm = smoothstep(0.338f, 0.368f, dist) * (1f - smoothstep(0.68f, 0.76f, ny))
        if (isAbyssalDemon && isInAbyssalHorn(nx, ny)) fm = 0f
        return fm.coerceIn(0f, 1f)
    }

    /** Nhịp há hàm đầu lâu tự nhiên: mở êm -> giữ gầm rung nhẹ -> khép dứt khoát. */
    fun computeSkullJawOpen(phase: Float): Float {
        val c = ((phase % 1f) + 1f) % 1f
        return when {
            c < 0.36f -> sin((c / 0.36f) * (PI.toFloat() * 0.5f))
            c < 0.58f -> 1f + sin(c * 24f * PI.toFloat()) * 0.04f
            c < 0.76f -> cos(((c - 0.58f) / 0.18f) * (PI.toFloat() * 0.5f))
            else -> 0f
        }.coerceIn(0f, 1.06f)
    }

    /** Nhịp đớp cơ khí hàm cá mập: mở căng -> sập mạnh -> chớp impact. */
    fun computeSharkSnap(phase: Float): Pair<Float, Float> {
        val c = ((phase % 1f) + 1f) % 1f
        return when {
            c < 0.52f -> sin((c / 0.52f) * (PI.toFloat() * 0.5f)) to 0f
            c < 0.64f -> (1f - (c - 0.52f) / 0.12f) to 0f
            c < 0.78f -> {
                val p = (c - 0.64f) / 0.14f
                (-0.14f * sin(p * PI.toFloat())) to (1f - p)
            }
            else -> 0f to 0f
        }
    }

    /** Tỉ lệ chuẩn hoá theo DPI & chiều cao thẻ (tham chiếu Preview 196dp = 1.0x) để VFX Android sắc nét y hệt bản duyệt. */
    fun vfxScale(cardHeightPx: Float, density: Float): Float {
        val safeDensity = density.coerceAtLeast(1f)
        val heightFactor = (cardHeightPx / (196f * safeDensity)).coerceIn(0.68f, 1.45f)
        return safeDensity * heightFactor
    }

    /** Tính khung chữ nhật [x, y, w, h] cho cây anh đào 16:9 neo góc phải-dưới, không bị kéo dẹt trên thẻ rộng. */
    fun sakuraTreeRect(cardW: Float, cardH: Float): FloatArray {
        val treeH = cardH * 1.04f
        val treeW = min(cardW, max(cardW * 0.62f, treeH * (16f / 9f)))
        return floatArrayOf(cardW - treeW, cardH - treeH, treeW, treeH)
    }

    /** Tính mảng đỉnh (cols+1)*(rows+1)*2 cho Android Canvas.drawBitmapMesh. */
    fun buildElasticMeshVerts(
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        cols: Int,
        rows: Int,
        out: FloatArray = FloatArray((cols + 1) * (rows + 1) * 2),
        deform: (u: Float, v: Float) -> Pair<Float, Float>,
    ): FloatArray {
        var idx = 0
        for (r in 0..rows) {
            val v = r.toFloat() / rows
            for (c in 0..cols) {
                val u = c.toFloat() / cols
                val (ox, oy) = deform(u, v)
                out[idx++] = left + (u + ox) * width
                out[idx++] = top + (v + oy) * height
            }
        }
        return out
    }
}

internal fun AvatarFrame.hasAaaRig(): Boolean = when (this) {
    AvatarFrame.ABYSSAL_DEMON,
    AvatarFrame.HADES_FLAME,
    AvatarFrame.PHANTOM_REAPER,
    AvatarFrame.SHARK_FANG,
    AvatarFrame.THUNDER_GOD,
    AvatarFrame.FROST_KITSUNE,
    AvatarFrame.NEON_NEKO,
    AvatarFrame.RONIN_BLADE,
    AvatarFrame.SAKURA_SHRINE -> true
    else -> false
}

internal fun AvatarFrame.hasAaaBadge(): Boolean = hasAaaRig() || this == AvatarFrame.ETERNAL_SOVEREIGN

internal fun ProfileCardEffect.hasAaaCardVfx(): Boolean = when (this) {
    ProfileCardEffect.CARD_SAKURA_STORM,
    ProfileCardEffect.CARD_INFERNO_EMBERS,
    ProfileCardEffect.CARD_THUNDER_STORM,
    ProfileCardEffect.CARD_KATANA_SLASH,
    ProfileCardEffect.CARD_FROST_BLIZZARD,
    ProfileCardEffect.CARD_CYBER_MATRIX -> true
    else -> false
}

internal data class SplitFireBitmaps(
    val full: Bitmap,
    val rigid: Bitmap,
    val fire: Bitmap,
)

internal object AaaFrameBitmapCache {
    private val rawCache = ConcurrentHashMap<Int, Bitmap>()
    private val splitCache = ConcurrentHashMap<String, SplitFireBitmaps>()

    fun getBitmap(resources: Resources, resId: Int): Bitmap? {
        rawCache[resId]?.let { return it }
        val opts = BitmapFactory.Options().apply { inScaled = false; inPreferredConfig = Bitmap.Config.ARGB_8888 }
        val bmp = runCatching { BitmapFactory.decodeResource(resources, resId, opts) }.getOrNull() ?: return null
        rawCache.putIfAbsent(resId, bmp)
        return rawCache[resId] ?: bmp
    }

    fun getSplitFire(resources: Resources, frame: AvatarFrame, resId: Int): SplitFireBitmaps? {
        splitCache[frame.name]?.let { return it }
        val src = getBitmap(resources, resId) ?: return null
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        val rigidPx = IntArray(w * h)
        val firePx = IntArray(w * h)
        val isDemon = frame == AvatarFrame.ABYSSAL_DEMON

        for (y in 0 until h) {
            val ny = y.toFloat() / h
            val rowOff = y * w
            for (x in 0 until w) {
                val p = pixels[rowOff + x]
                val a = (p ushr 24) and 0xFF
                if (a == 0) continue
                val nx = x.toFloat() / w
                val fm = AaaVfxMath.fireLayerWeight(nx, ny, isDemon)
                val inLowerJaw = AaaVfxMath.isInSkullLowerJaw(nx, ny)
                val rgb = p and 0x00FFFFFF
                val rigidA = if (inLowerJaw) 0 else (a * (1f - fm * 0.92f)).toInt().coerceIn(0, 255)
                val fireA = (a * fm).toInt().coerceIn(0, 255)
                rigidPx[rowOff + x] = (rigidA shl 24) or rgb
                firePx[rowOff + x] = (fireA shl 24) or rgb
            }
        }
        val rigidBmp = Bitmap.createBitmap(rigidPx, w, h, Bitmap.Config.ARGB_8888)
        val fireBmp = Bitmap.createBitmap(firePx, w, h, Bitmap.Config.ARGB_8888)
        val result = SplitFireBitmaps(full = src, rigid = rigidBmp, fire = fireBmp)
        splitCache.putIfAbsent(frame.name, result)
        return splitCache[frame.name] ?: result
    }
}

internal fun DrawScope.drawAaaStar(cx: Float, cy: Float, r: Float, color: Color, blendMode: BlendMode = BlendMode.Plus) {
    if (r <= 0.5f) return
    val inner = r * 0.24f
    val path = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + inner, cy - inner)
        lineTo(cx + r, cy)
        lineTo(cx + inner, cy + inner)
        lineTo(cx, cy + r)
        lineTo(cx - inner, cy + inner)
        lineTo(cx - r, cy)
        lineTo(cx - inner, cy - inner)
        close()
    }
    drawPath(path = path, color = color, blendMode = blendMode)
}

/** Tia sét rẽ nhánh đệ quy ổn định theo seed (không nhấp nháy hỗn loạn). */
internal fun DrawScope.drawBranchingLightning(
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float,
    displace: Float,
    depth: Int,
    seed: Int,
    color: Color,
    width: Float,
) {
    if (depth <= 0) {
        drawLine(color = color, start = Offset(x1, y1), end = Offset(x2, y2), strokeWidth = width, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
        return
    }
    val j1 = sin(seed * 12.9898 + depth * 78.233).toFloat()
    val j2 = cos(seed * 41.1357 + depth * 19.713).toFloat()
    val mx = (x1 + x2) * 0.5f + j1 * displace * 0.5f
    val my = (y1 + y2) * 0.5f + j2 * displace * 0.5f
    drawBranchingLightning(x1, y1, mx, my, displace * 0.56f, depth - 1, seed * 3 + 1, color, width)
    drawBranchingLightning(mx, my, x2, y2, displace * 0.56f, depth - 1, seed * 3 + 2, color, width)
    if (depth >= 2 && abs(j1) > 0.35f) {
        val bx = mx + j2 * displace * 0.85f
        val by = my + abs(j1) * displace * 0.72f
        drawBranchingLightning(mx, my, bx, by, displace * 0.42f, depth - 2, seed * 5 + 7, color.copy(alpha = color.alpha * 0.78f), width * 0.55f)
    }
}

private fun DrawScope.drawSakuraPetal(cx: Float, cy: Float, radius: Float, angleDeg: Float, flipY: Float, color: Color) {
    withTransform({
        translate(cx, cy)
        rotate(angleDeg, Offset.Zero)
        scale(1f, flipY.coerceIn(0.28f, 1f), Offset.Zero)
    }) {
        val path = Path().apply {
            moveTo(-radius, 0f)
            quadraticTo(-radius * 0.35f, -radius * 0.72f, radius * 0.82f, -radius * 0.45f)
            lineTo(radius * 0.54f, 0f)
            lineTo(radius * 0.82f, radius * 0.45f)
            quadraticTo(-radius * 0.35f, radius * 0.72f, -radius, 0f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

/**
 * Vẽ 9 Khung AVT Chủ Lực với chuyển động điểm nhấn thật (Android native hardware drawBitmapMesh).
 */
@Composable
internal fun AaaRiggedFrameLayer(
    frame: AvatarFrame,
    artRes: Int,
    phase: Float,
    modifier: Modifier = Modifier,
) {
    val resources = LocalContext.current.resources
    val isSkullFlame = frame == AvatarFrame.ABYSSAL_DEMON || frame == AvatarFrame.HADES_FLAME || frame == AvatarFrame.PHANTOM_REAPER
    val split = remember(frame, artRes) {
        if (isSkullFlame) AaaFrameBitmapCache.getSplitFire(resources, frame, artRes) else null
    }
    val bitmap = remember(frame, artRes) {
        if (!isSkullFlame) AaaFrameBitmapCache.getBitmap(resources, artRes) else split?.full
    }
    val paint = remember { AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG or AndroidPaint.FILTER_BITMAP_FLAG) }
    val verts10 = remember { FloatArray(11 * 11 * 2) }
    val verts12 = remember { FloatArray(13 * 13 * 2) }
    val dstRect = remember { AndroidRectF() }
    val jawSrc = remember { AndroidRect() }
    val jawDst = remember { AndroidRectF() }

    val twoPi = 2f * PI.toFloat()
    val tRad = phase * twoPi
    val pulse = 0.5f + 0.5f * sin(tRad)

    ComposeCanvas(modifier = modifier) {
        val w = this.size.width
        val h = this.size.height
        if (w <= 4f || h <= 4f) return@ComposeCanvas
        val cx = w * 0.5f
        val cy = h * 0.5f
        val boxDim = min(w, h)
        // Lề thở 8% khớp bản Preview để lửa ngoài, cánh giáp & hàm há không bao giờ bị cắt cạnh!
        val dim = boxDim * 0.84f
        val padX = (w - dim) * 0.5f
        val padY = (h - dim) * 0.5f

        when (frame) {
            AvatarFrame.ABYSSAL_DEMON, AvatarFrame.HADES_FLAME, AvatarFrame.PHANTOM_REAPER -> {
                val sp = split ?: return@ComposeCanvas
                val isRed = frame == AvatarFrame.ABYSSAL_DEMON
                val isBlue = frame == AvatarFrame.HADES_FLAME
                val flameCore = when {
                    isRed -> Color(0xFFFFF3B0)
                    isBlue -> Color(0xFFE0FAFF)
                    else -> Color(0xFFF5D0FE)
                }
                val flameMid = when {
                    isRed -> Color(0xFFFF5722)
                    isBlue -> Color(0xFF00E5FF)
                    else -> Color(0xFFC084FC)
                }
                val throatBg = when {
                    isRed -> Color(0xFF210A08)
                    isBlue -> Color(0xFF071724)
                    else -> Color(0xFF180826)
                }
                val jawOpen = AaaVfxMath.computeSkullJawOpen(phase)
                val jawDrop = jawOpen * dim * 0.036f

                // A) Lớp lửa ngoài tách rời uốn sóng nhịp sống động (7.4 rad/s khớp Preview) — vòng kim loại & sừng đứng yên 100%!
                AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                    val d = hypot((u - 0.5f).toDouble(), (v - 0.5f).toDouble()).toFloat()
                    val weight = AaaVfxMath.smoothstep(0.35f, 0.49f, d) * (1f - AaaVfxMath.smoothstep(0.68f, 0.76f, v))
                    val ox = (sin(v * 18f + tRad * 4f) * 0.024f + cos(v * 28f - tRad * 6f) * 0.011f) * weight
                    val oy = (-0.015f - sin(u * 14f - tRad * 4f) * 0.015f) * weight
                    ox to oy
                }
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawBitmapMesh(sp.fire, 10, 10, verts10, 0, null, 0, paint)
                }

                // B) Họng lửa & vách khớp hàm vẽ DƯỚI hàm răng trên + hàm dưới
                if (jawOpen > 0.02f) {
                    val mx0 = padX + 0.458f * dim
                    val mx1 = padX + 0.542f * dim
                    val myTop = padY + 0.905f * dim
                    val myBot = padY + 0.938f * dim + jawDrop
                    val mcx = (mx0 + mx1) * 0.5f
                    val mcy = (myTop + myBot) * 0.5f + 1f
                    val wall = Path().apply {
                        moveTo(mx0 - 1f, myTop)
                        lineTo(mx1 + 1f, myTop)
                        lineTo(mx1 - 1f, myBot + 2f)
                        lineTo(mx0 + 1f, myBot + 2f)
                        close()
                    }
                    drawPath(wall, color = throatBg)
                    val glowR = (mx1 - mx0) * 0.65f
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, flameCore, flameMid, Color.Transparent),
                            center = Offset(mcx, mcy),
                            radius = glowR,
                        ),
                        topLeft = Offset(mcx - (mx1 - mx0) * 0.46f, mcy - (myBot - myTop) * 0.52f),
                        size = Size((mx1 - mx0) * 0.92f, (myBot - myTop) * 1.04f),
                    )
                }

                // C) Lõi khung cứng + sừng + hộp sọ & hàm răng trên ĐỨNG YÊN SẮC NÉT
                dstRect.set(padX, padY, padX + dim, padY + dim)
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawBitmap(sp.rigid, null, dstRect, paint)
                }

                // D) Hàm dưới (y=92.4%..98.6%) bản lề há xuống mượt mà
                val sw = sp.full.width
                val sh = sp.full.height
                jawSrc.set(
                    (0.456f * sw).toInt(),
                    (0.924f * sh).toInt(),
                    (0.544f * sw).toInt(),
                    (0.986f * sh).toInt(),
                )
                jawDst.set(
                    padX + 0.456f * dim,
                    padY + 0.924f * dim + jawDrop,
                    padX + 0.544f * dim,
                    padY + 0.986f * dim + jawDrop,
                )
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawBitmap(sp.full, jawSrc, jawDst, paint)
                }

                // E) Tàn lửa bốc quanh viền + Mắt đầu lâu rực sáng khi há miệng
                for (i in 0 until 12) {
                    val side = if (i % 2 == 0) -1f else 1f
                    val life = ((phase * 2f + i / 12f) % 1f)
                    val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                    val ang = if (side < 0f) (PI.toFloat() * 0.74f + life * 0.68f) else (PI.toFloat() * 0.26f - life * 0.68f)
                    val rad = dim * (0.44f + 0.038f * sin(tRad * 2f + i))
                    val fx = cx + cos(ang) * rad
                    val fy = cy + sin(ang) * rad - life * dim * 0.08f
                    drawCircle(
                        color = (if (i % 2 == 0) flameCore else flameMid).copy(alpha = a * 0.85f),
                        radius = dim * (0.011f + (i % 3) * 0.004f) * a,
                        center = Offset(fx, fy),
                        blendMode = BlendMode.Plus,
                    )
                }
                val eyeBoost = 0.45f + 0.55f * jawOpen
                listOf(
                    Triple(0.470f, 0.852f, 0.024f),
                    Triple(0.530f, 0.852f, 0.024f),
                    Triple(0.244f, 0.768f, 0.016f),
                    Triple(0.756f, 0.768f, 0.016f),
                ).forEach { (ex, ey, er) ->
                    val px = padX + ex * dim
                    val py = padY + ey * dim
                    val rr = dim * er * (1f + 0.35f * eyeBoost)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.7f + 0.25f * eyeBoost), flameMid.copy(alpha = 0.6f), Color.Transparent),
                            center = Offset(px, py),
                            radius = rr,
                        ),
                        radius = rr,
                        center = Offset(px, py),
                        blendMode = BlendMode.Plus,
                    )
                }
            }

            AvatarFrame.SHARK_FANG -> {
                val bmp = bitmap ?: return@ComposeCanvas
                val (openF, snapFlash) = AaaVfxMath.computeSharkSnap(phase)
                AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { _, v ->
                    val shiftY = tanh(((v - 0.5f) * 9.0)).toFloat() * (openF * 0.052f)
                    0f to shiftY
                }
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawBitmapMesh(bmp, 10, 10, verts10, 0, null, 0, paint)
                }
                val ledAlpha = (0.55f + 0.45f * sin(tRad * 2f) + snapFlash * 0.45f).coerceIn(0f, 1f)
                listOf(0.088f to 0.435f, 0.088f to 0.565f, 0.912f to 0.435f, 0.912f to 0.565f).forEach { (lx, ly) ->
                    val sy = tanh(((ly - 0.5f) * 9.0)).toFloat() * (openF * 0.052f)
                    val pt = Offset(padX + lx * dim, padY + (ly + sy) * dim)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFF8A80).copy(alpha = ledAlpha), Color(0xFFFF1744).copy(alpha = ledAlpha * 0.55f), Color.Transparent),
                            center = pt,
                            radius = dim * 0.044f,
                        ),
                        radius = dim * 0.044f,
                        center = pt,
                        blendMode = BlendMode.Plus,
                    )
                }
                if (snapFlash > 0.05f) {
                    drawLine(
                        color = Color(0xFFE0F2FE).copy(alpha = snapFlash * 0.9f),
                        start = Offset(padX + 0.16f * dim, cy),
                        end = Offset(padX + 0.84f * dim, cy),
                        strokeWidth = dim * 0.014f,
                        cap = StrokeCap.Round,
                        blendMode = BlendMode.Plus,
                    )
                    drawAaaStar(padX + 0.25f * dim, cy, dim * 0.065f * snapFlash, Color.White)
                    drawAaaStar(padX + 0.75f * dim, cy, dim * 0.065f * snapFlash, Color(0xFF38BDF8))
                }
            }

            AvatarFrame.THUNDER_GOD -> {
                val bmp = bitmap ?: return@ComposeCanvas
                val flap = sin(tRad * 2f) * 0.040f + sin(tRad * 6f) * 0.009f
                val spread = (0.5f + 0.5f * sin(tRad * 2f)) * 0.022f
                AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 12, 12, verts12) { u, v ->
                    val dx = u - 0.5f
                    val wingW = AaaVfxMath.smoothstep(0.32f, 0.49f, abs(dx))
                    (sign(dx) * spread * wingW) to (-flap * wingW * (0.65f + 0.35f * (0.5f - v)))
                }
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawBitmapMesh(bmp, 12, 12, verts12, 0, null, 0, paint)
                }
                val topGem = Offset(cx, padY + 0.155f * dim)
                val botGem = Offset(cx, padY + 0.845f * dim)
                val wdy = -flap * dim * 0.75f
                val tick = (phase * 40f).toInt()
                if (sin(tRad * 6f) > -0.25f) {
                    drawBranchingLightning(topGem.x, topGem.y, padX + 0.08f * dim, padY + 0.27f * dim + wdy, dim * 0.085f, 3, tick * 7 + 1, Color(0xFF38F9FF).copy(alpha = 0.90f), dim * 0.018f)
                    drawBranchingLightning(topGem.x, topGem.y, padX + 0.08f * dim, padY + 0.27f * dim + wdy, dim * 0.055f, 2, tick * 7 + 1, Color.White, dim * 0.008f)
                }
                if (cos(tRad * 5f) > -0.25f) {
                    drawBranchingLightning(topGem.x, topGem.y, padX + 0.92f * dim, padY + 0.27f * dim + wdy, dim * 0.085f, 3, tick * 11 + 3, Color(0xFFFFD54F).copy(alpha = 0.90f), dim * 0.018f)
                    drawBranchingLightning(topGem.x, topGem.y, padX + 0.92f * dim, padY + 0.27f * dim + wdy, dim * 0.055f, 2, tick * 11 + 3, Color.White, dim * 0.008f)
                }
                if (sin(tRad * 8f + 1.5f) > 0.05f) {
                    drawBranchingLightning(botGem.x, botGem.y, padX + 0.14f * dim, padY + 0.76f * dim, dim * 0.075f, 2, tick * 13 + 5, Color(0xFF38F9FF).copy(alpha = 0.80f), dim * 0.013f)
                    drawBranchingLightning(botGem.x, botGem.y, padX + 0.86f * dim, padY + 0.76f * dim, dim * 0.075f, 2, tick * 17 + 9, Color(0xFFFFD54F).copy(alpha = 0.80f), dim * 0.013f)
                }
                drawAaaStar(topGem.x, topGem.y, dim * (0.042f + 0.024f * pulse), Color(0xFFE0FAFF))
                drawAaaStar(botGem.x, botGem.y, dim * (0.038f + 0.022f * (1f - pulse)), Color(0xFFFFF3B0))
            }

            AvatarFrame.FROST_KITSUNE -> {
                val bmp = bitmap ?: return@ComposeCanvas
                val bob = sin(tRad * 2f) * 0.016f
                AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                    val d = hypot((u - 0.5f).toDouble(), (v - 0.5f).toDouble()).toFloat()
                    val weight = AaaVfxMath.smoothstep(0.54f, 0.72f, u) *
                        (1f - AaaVfxMath.smoothstep(0.36f, 0.50f, v)) *
                        AaaVfxMath.smoothstep(0.32f, 0.44f, d)
                    (sin(tRad * 3f + v * 10f) * 0.012f * weight) to (bob * weight)
                }
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawBitmapMesh(bmp, 10, 10, verts10, 0, null, 0, paint)
                }
                val eyePt = Offset(padX + 0.75f * dim, padY + (0.275f + bob * 0.8f) * dim)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.65f + 0.35f * pulse), Color(0xFF38F9FF).copy(alpha = 0.55f), Color.Transparent),
                        center = eyePt,
                        radius = dim * 0.068f,
                    ),
                    radius = dim * 0.068f,
                    center = eyePt,
                    blendMode = BlendMode.Plus,
                )
                for (i in 0 until 6) {
                    val life = ((phase * 2f + i / 6f) % 1f)
                    val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                    val px = padX + (0.64f + 0.24f * sin(i * 2.1f + tRad)) * dim
                    val py = padY + (0.38f - life * 0.34f) * dim
                    drawAaaStar(px, py, dim * 0.032f * a, (if (i % 2 == 0) Color(0xFF38F9FF) else Color(0xFFE0FAFF)).copy(alpha = a * 0.9f))
                }
            }

            AvatarFrame.NEON_NEKO -> {
                val bmp = bitmap ?: return@ComposeCanvas
                val twL = max(0f, sin(tRad * 2f)).pow(8) * 0.045f
                val twR = max(0f, sin(tRad * 2f + 2.2f)).pow(8) * 0.045f
                AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 12, 12, verts12) { u, v ->
                    val d = hypot((u - 0.5f).toDouble(), (v - 0.5f).toDouble()).toFloat()
                    val er = AaaVfxMath.smoothstep(0.37f, 0.48f, d)
                    val wL = er * (1f - AaaVfxMath.smoothstep(0.36f, 0.44f, u)) * (1f - AaaVfxMath.smoothstep(0.20f, 0.27f, v))
                    val wR = er * AaaVfxMath.smoothstep(0.56f, 0.64f, u) * (1f - AaaVfxMath.smoothstep(0.20f, 0.27f, v))
                    (-twL * wL + twR * wR) to ((twL * 0.55f) * wL + (twR * 0.55f) * wR)
                }
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawBitmapMesh(bmp, 12, 12, verts12, 0, null, 0, paint)
                }
                for (b in 0 until 4) {
                    val level = 0.35f + 0.65f * abs(sin(tRad * 3f + b * 1.1f))
                    val bw = dim * 0.055f * level
                    val by = padY + (0.445f + b * 0.036f) * dim
                    val col = if (b % 2 == 0) Color(0xFF38F9FF) else Color(0xFFFF4DCA)
                    drawRect(color = col, topLeft = Offset(padX + 0.115f * dim - bw, by), size = Size(bw, dim * 0.017f), blendMode = BlendMode.Plus)
                    drawRect(color = col, topLeft = Offset(padX + 0.885f * dim, by), size = Size(bw, dim * 0.017f), blendMode = BlendMode.Plus)
                }
            }

            AvatarFrame.RONIN_BLADE -> {
                val bmp = bitmap ?: return@ComposeCanvas
                val spCyc = (phase * 2f) % 1f
                val kick = if (spCyc < 0.14f) sin((spCyc / 0.14f) * PI.toFloat()) * 0.018f else 0f
                AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                    val d = hypot((u - 0.5f).toDouble(), (v - 0.5f).toDouble()).toFloat()
                    val weight = (1f - AaaVfxMath.smoothstep(0.14f, 0.24f, v)) * AaaVfxMath.smoothstep(0.36f, 0.48f, d)
                    (sign(u - 0.5f) * kick * weight) to (-kick * weight)
                }
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawBitmapMesh(bmp, 10, 10, verts10, 0, null, 0, paint)
                }
                val moonPt = Offset(padX + 0.11f * dim, padY + 0.50f * dim)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF8A80), Color(0xAAFF1744), Color.Transparent),
                        center = moonPt,
                        radius = dim * (0.09f + 0.03f * pulse),
                    ),
                    radius = dim * 0.12f,
                    center = moonPt,
                    blendMode = BlendMode.Plus,
                )
                if (spCyc < 0.38f) {
                    val sp = spCyc / 0.38f
                    val alpha = sin(sp * PI.toFloat()).coerceIn(0f, 1f)
                    val start = Offset(padX + 0.08f * dim, padY + 0.84f * dim)
                    val end = Offset(padX + (0.08f + 0.84f * sp) * dim, padY + (0.84f - 0.72f * sp) * dim)
                    drawLine(Color(0xFFFF2E4C).copy(alpha = alpha * 0.92f), start, end, strokeWidth = dim * 0.035f, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                    drawLine(Color.White.copy(alpha = alpha), start, end, strokeWidth = dim * 0.012f, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                    drawAaaStar(end.x, end.y, dim * 0.075f * alpha, Color.White)
                }
            }

            AvatarFrame.SAKURA_SHRINE -> {
                val bmp = bitmap ?: return@ComposeCanvas
                val sway = sin(tRad * 2f) * 0.032f
                AaaVfxMath.buildElasticMeshVerts(padX, padY, dim, dim, 10, 10, verts10) { u, v ->
                    val weight = AaaVfxMath.smoothstep(0.83f, 0.96f, v) *
                        (1f - AaaVfxMath.smoothstep(0.08f, 0.16f, abs(abs(u - 0.5f) - 0.115f)))
                    (sway * weight) to 0f
                }
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawBitmapMesh(bmp, 10, 10, verts10, 0, null, 0, paint)
                }
                drawAaaStar(cx, padY + 0.165f * dim, dim * (0.032f + 0.025f * pulse), Color(0xFFFFE4F0))
                for (i in 0 until 8) {
                    val life = ((phase + i / 8f) % 1f)
                    val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                    val sx = padX + (0.15f + ((i * 37) % 70) / 100f) * dim
                    val px = sx - life * dim * 0.25f + sin(tRad + i) * dim * 0.04f
                    val py = padY + (0.18f + life * 0.72f) * dim
                    drawSakuraPetal(px, py, dim * 0.026f, (phase * 360f + i * 45f), abs(cos(tRad * 2f + i)), Color(0xFFFFB4D6).copy(alpha = a * 0.92f))
                }
            }

            else -> Unit
        }
    }
}

/**
 * 6 Hiệu ứng Thẻ Profile VFX AAA đa lớp 60fps (bao gồm cây hoa anh đào vẽ tay đung đưa rụng cánh).
 */
@Composable
internal fun AaaCardVfxOverlay(
    effect: ProfileCardEffect,
    modifier: Modifier = Modifier,
) {
    val lowSpec = LocalLowSpecMode.current
    val resources = LocalContext.current.resources
    val sakuraTreeBmp = remember(effect) {
        if (effect == ProfileCardEffect.CARD_SAKURA_STORM) {
            AaaFrameBitmapCache.getBitmap(resources, R.drawable.card_vfx_sakura_tree)
        } else null
    }
    val paint = remember { AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG or AndroidPaint.FILTER_BITMAP_FLAG) }
    val treeVerts = remember { FloatArray(11 * 7 * 2) }

    val phase = if (!lowSpec) {
        val inf = rememberInfiniteTransition(label = "aaaCardVfxAnim")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = when (effect) {
                        ProfileCardEffect.CARD_THUNDER_STORM -> 3400
                        ProfileCardEffect.CARD_INFERNO_EMBERS -> 4200
                        ProfileCardEffect.CARD_CYBER_MATRIX -> 3800
                        else -> 5800
                    },
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "aaaCardPhase",
        ).value
    } else 0f

    val twoPi = 2f * PI.toFloat()
    val tRad = phase * twoPi
    val pulse = 0.5f + 0.5f * sin(tRad)

    ComposeCanvas(modifier = modifier) {
        val w = this.size.width
        val h = this.size.height
        if (w <= 4f || h <= 4f) return@ComposeCanvas
        val s = AaaVfxMath.vfxScale(h, this.density)

        when (effect) {
            ProfileCardEffect.CARD_SAKURA_STORM -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF8CC0).copy(alpha = 0.44f + 0.10f * pulse),
                            Color(0xFF831843).copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.78f, h * 0.24f),
                        radius = max(w * 0.62f, h * 1.1f),
                    )
                )
                // Cây hoa anh đào 16:9 neo góc phải-dưới đúng tỉ lệ gốc (không bị kéo dẹt trên mọi cỡ thẻ)
                val tr = AaaVfxMath.sakuraTreeRect(w, h)
                val treeX = tr[0]
                val treeY = tr[1]
                val treeW = tr[2]
                val treeH = tr[3]
                if (sakuraTreeBmp != null) {
                    AaaVfxMath.buildElasticMeshVerts(treeX, treeY, treeW, treeH, 10, 6, treeVerts) { u, v ->
                        val sw = ((1f - v) * 0.75f + (1f - u) * 0.55f).coerceIn(0f, 1f).pow(1.35f)
                        val ox = if (lowSpec) 0f else (sin(tRad * 2f) * 0.012f + sin(tRad * 4f + 0.8f) * 0.003f) * sw
                        val oy = if (lowSpec) 0f else (sin(tRad * 2f - 0.5f) * 0.014f + cos(tRad * 4f) * 0.004f) * sw
                        ox to oy
                    }
                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawBitmapMesh(sakuraTreeBmp, 10, 6, treeVerts, 0, null, 0, paint)
                    }
                }
                val count = if (lowSpec) 10 else 28
                val spawns = AaaVfxMath.SAKURA_BLOSSOM_SPAWNS
                for (i in 0 until count) {
                    val life = ((phase + i.toFloat() / count) % 1f)
                    val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                    val sp = spawns[i % spawns.size]
                    val sx = treeX + sp[0] * treeW + sin(i * 4.1f) * 10f * s
                    val sy = treeY + sp[1] * treeH + cos(i * 3.3f) * 8f * s
                    val px = sx - life * w * (0.58f + (i % 3) * 0.12f) + sin(tRad * 2f + i) * 14f * s
                    val py = sy + life * h * (0.76f + (i % 4) * 0.08f)
                    val col = if (i % 3 == 0) Color(0xFFFFECF6) else Color(0xFFF472B6)
                    drawSakuraPetal(px, py, (6.0f + (i % 3) * 1.4f) * s, (phase * 360f + i * 37f), abs(cos(tRad * 3f + i)), col.copy(alpha = a * 0.94f))
                }
            }

            ProfileCardEffect.CARD_INFERNO_EMBERS -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF3D00).copy(alpha = 0.34f + 0.12f * pulse),
                            Color(0xFFB41C0C).copy(alpha = 0.22f + 0.08f * pulse),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.5f, h * 0.92f),
                        radius = max(w * 0.72f, h * 1.1f),
                    )
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFFFF3D00).copy(alpha = 0.26f + 0.10f * pulse),
                            Color(0xFFFF9100).copy(alpha = 0.54f + 0.14f * pulse),
                        ),
                        startY = h * 0.26f,
                        endY = h,
                    )
                )
                // 2 lớp lưỡi lửa uốn sóng chuẩn hoá theo chiều rộng thẻ (additive bloom rực rõ trên mọi màn hình)
                for (layer in 0..1) {
                    val step = (w / 32f).coerceAtLeast(8f)
                    val flamePath = Path().apply {
                        moveTo(0f, h)
                        var x = 0f
                        while (x <= w + step) {
                            val cx = min(x, w)
                            val nx = cx / w
                            val w1 = sin(nx * 14f + tRad * (3f + layer)) * h * 0.095f
                            val w2 = cos(nx * 31f - tRad * (5f + layer)) * h * 0.058f
                            val fh = (if (layer == 0) h * 0.27f else h * 0.16f) + w1 + w2
                            lineTo(cx, h - max(6f * s, fh))
                            x += step
                        }
                        lineTo(w, h)
                        close()
                    }
                    drawPath(
                        path = flamePath,
                        brush = Brush.verticalGradient(
                            colors = if (layer == 0) {
                                listOf(Color.Transparent, Color(0x8FFF3D00), Color(0xB8FF1744))
                            } else {
                                listOf(Color.Transparent, Color(0x9EFFD54F), Color(0xBDFFF8DC))
                            },
                            startY = h * 0.52f,
                            endY = h,
                        ),
                        blendMode = BlendMode.Plus,
                    )
                }
                val count = if (lowSpec) 12 else 30
                for (i in 0 until count) {
                    val life = ((phase * (1f + (i % 2)) + i * 0.13f) % 1f)
                    val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                    val bx = ((i * 53 + 11) % 100) / 100f * w
                    val px = bx + sin(life * twoPi + i) * 20f * s
                    val py = h + 8f * s - life * (h + 24f * s)
                    val col = if (i % 3 == 0) Color(0xFFFFF3B0) else Color(0xFFFF6D00)
                    drawLine(
                        color = col.copy(alpha = a * 0.95f),
                        start = Offset(px, py),
                        end = Offset(px - cos(life * twoPi + i) * 6f * s, py + 12f * s),
                        strokeWidth = (1.8f + (i % 3) * 0.85f) * s,
                        cap = StrokeCap.Round,
                        blendMode = BlendMode.Plus,
                    )
                }
            }

            ProfileCardEffect.CARD_THUNDER_STORM -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.26f + 0.12f * pulse), Color(0xFF0E2A52).copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(w * 0.68f, h * 0.22f),
                        radius = max(w * 0.65f, h),
                    )
                )
                val stormFlash = max(0f, sin(tRad * 3f)).pow(8)
                if (stormFlash > 0.04f) {
                    drawRect(color = Color(0xFF7DD3FC).copy(alpha = stormFlash * 0.30f), blendMode = BlendMode.Plus)
                }
                val tick = (phase * 36f).toInt()
                val bolts = if (lowSpec) 2 else 3
                for (b in 0 until bolts) {
                    val p = ((phase * 2f + b * 0.34f) % 1f)
                    if (p < 0.42f) {
                        val bx = w * (0.20f + b * 0.30f)
                        val endX = bx + (b - 1) * 68f * s
                        val col = if (b % 2 == 0) Color(0xFF38F9FF) else Color(0xFFFFD54F)
                        drawBranchingLightning(bx, 0f, endX, h, 54f * s, 3, tick * 5 + b * 17, col.copy(alpha = 0.34f), 7.2f * s)
                        drawBranchingLightning(bx, 0f, endX, h, 48f * s, 3, tick * 5 + b * 17, col.copy(alpha = 0.94f), 3.0f * s)
                        drawBranchingLightning(bx, 0f, endX, h, 32f * s, 2, tick * 5 + b * 17, Color.White, 1.3f * s)
                    }
                }
                val perim = (phase * 2f) % 1f
                val rx = if (perim < 0.5f) (perim * 2f) * w else (1f - (perim - 0.5f) * 2f) * w
                val ry = if (perim < 0.5f) 3f * s else h - 3f * s
                val runnerR = 62f * s
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xCC38F9FF), Color.Transparent),
                        center = Offset(rx, ry),
                        radius = runnerR,
                    ),
                    radius = runnerR,
                    center = Offset(rx, ry),
                    blendMode = BlendMode.Plus,
                )
            }

            ProfileCardEffect.CARD_KATANA_SLASH -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF1744).copy(alpha = 0.44f + 0.10f * pulse), Color(0xFF881337).copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(w * 0.84f, h * 0.28f),
                        radius = max(h * 0.72f, w * 0.36f),
                    )
                )
                val slashes = if (lowSpec) 2 else 3
                for (i in 0 until slashes) {
                    val p = ((phase * 2f + i * 0.33f) % 1f)
                    if (p < 0.48f) {
                        val sp = p / 0.48f
                        val a = sin(sp * PI.toFloat()).coerceIn(0f, 1f)
                        val y0 = h * (0.26f + i * 0.26f)
                        val dySpan = h * 0.32f
                        val start = Offset(w * 0.04f, y0 + dySpan * 0.45f)
                        val end = Offset(w * (0.04f + 0.92f * sp), y0 + dySpan * 0.45f - dySpan * sp)
                        drawLine(Color(0xFFFF2E4C).copy(alpha = a * 0.92f), start, end, strokeWidth = 7.0f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                        drawLine(Color.White.copy(alpha = a), start, end, strokeWidth = 2.4f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                        drawAaaStar(end.x, end.y, 13f * s * a, Color.White)
                    }
                }
                val sparks = if (lowSpec) 10 else 20
                for (i in 0 until sparks) {
                    val life = ((phase * 2f + i * 0.19f) % 1f)
                    val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                    val px = w * (0.10f + ((i * 31) % 85) / 100f) + life * 40f * s
                    val py = h * (0.15f + ((i * 57) % 75) / 100f) - life * 24f * s
                    drawCircle(
                        color = (if (i % 2 == 0) Color(0xFFFFD54F) else Color(0xFFFF2E4C)).copy(alpha = a),
                        radius = 2.6f * s * a,
                        center = Offset(px, py),
                        blendMode = BlendMode.Plus,
                    )
                }
            }

            ProfileCardEffect.CARD_FROST_BLIZZARD -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF67E8F9).copy(alpha = 0.38f + 0.10f * pulse), Color(0xFF0E7490).copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(w * 0.86f, h * 0.16f),
                        radius = max(w * 0.56f, h * 0.95f),
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(w * 0.14f, h * 0.86f),
                        radius = max(w * 0.44f, h * 0.75f),
                    )
                )
                val count = if (lowSpec) 10 else 24
                for (i in 0 until count) {
                    val life = ((phase + i.toFloat() / count) % 1f)
                    val a = sin(life * PI.toFloat()).coerceIn(0f, 1f)
                    val px = ((((i * 67) % 100) / 100f) * w + life * w * 0.24f) % w
                    val py = -8f * s + life * (h + 16f * s)
                    val sz = (3.6f + (i % 4) * 2.2f) * s * a
                    if (i % 2 == 0) {
                        drawAaaStar(px, py, sz * 1.45f, Color(0xFFE0FAFF).copy(alpha = a * 0.95f))
                    } else {
                        drawRotate(degrees = phase * 360f + i * 30f, pivot = Offset(px, py)) {
                            for (arm in 0 until 3) {
                                val rad = arm * (PI / 3.0)
                                val dx = (cos(rad) * sz).toFloat()
                                val dy = (sin(rad) * sz).toFloat()
                                drawLine(Color(0xFF38BDF8).copy(alpha = a * 0.90f), Offset(px - dx, py - dy), Offset(px + dx, py + dy), strokeWidth = 1.6f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                            }
                        }
                    }
                }
            }

            ProfileCardEffect.CARD_CYBER_MATRIX -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF00F5D4).copy(alpha = 0.26f + 0.08f * pulse), Color(0xFF082438).copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(w * 0.82f, h * 0.50f),
                        radius = max(w * 0.55f, h * 0.9f),
                    )
                )
                val scanY = ((phase * 2f) % 1f) * h
                val scanHalf = 20f * s
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0x6B00F5D4), Color.Transparent),
                        startY = scanY - scanHalf,
                        endY = scanY + scanHalf,
                    ),
                    topLeft = Offset(0f, scanY - scanHalf),
                    size = Size(w, scanHalf * 2f),
                    blendMode = BlendMode.Plus,
                )
                val cols = if (lowSpec) 10 else 18
                val streamLen = max(32f * s, h * 0.24f)
                for (i in 0 until cols) {
                    val life = ((phase * 2f + i * 0.17f) % 1f)
                    val x = (i + 0.5f) * (w / cols)
                    val y = -streamLen + life * (h + streamLen * 2f)
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xAD00F5D4), Color.White),
                            startY = y - streamLen,
                            endY = y,
                        ),
                        start = Offset(x, y - streamLen),
                        end = Offset(x, y),
                        strokeWidth = 2.3f * s,
                        cap = StrokeCap.Round,
                        blendMode = BlendMode.Plus,
                    )
                }
                val rx = w * 0.85f
                val ry = h * 0.50f
                val rr = h * 0.36f
                drawCircle(Color(0x5238F9FF), radius = rr, center = Offset(rx, ry), style = Stroke(1.4f * s), blendMode = BlendMode.Plus)
                drawCircle(Color(0x5238F9FF), radius = rr * 0.58f, center = Offset(rx, ry), style = Stroke(1.2f * s), blendMode = BlendMode.Plus)
                val ang = tRad * 2f
                drawLine(
                    color = Color(0xEB38F9FF),
                    start = Offset(rx, ry),
                    end = Offset(rx + cos(ang) * rr, ry + sin(ang) * rr),
                    strokeWidth = 2.6f * s,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Plus,
                )
            }

            else -> Unit
        }
    }
}

/**
 * Hiệu ứng rung va chạm điện ảnh 0.45s (Impact Shake) cho thẻ VIP mỗi khi Flex Profile kích hoạt.
 */
fun Modifier.flexImpactShake(triggerKey: Any?): Modifier = composed {
    val lowSpec = LocalLowSpecMode.current
    val anim = remember { Animatable(1f) }
    LaunchedEffect(triggerKey, lowSpec) {
        if (lowSpec || triggerKey == null) return@LaunchedEffect
        anim.snapTo(0f)
        anim.animateTo(1f, animationSpec = tween(durationMillis = 440, easing = LinearEasing))
    }
    val p = anim.value
    if (lowSpec || p >= 0.99f) {
        this
    } else {
        val damp = (1f - p) * (1f - p)
        val dx = sin(p * 6f * PI.toFloat()) * 11f * damp
        val dy = cos(p * 5f * PI.toFloat()) * 5.5f * damp
        val sc = 1f + 0.018f * sin(p * PI.toFloat()) * (1f - p)
        this.graphicsLayer {
            translationX = dx
            translationY = dy
            scaleX = sc
            scaleY = sc
        }
    }
}

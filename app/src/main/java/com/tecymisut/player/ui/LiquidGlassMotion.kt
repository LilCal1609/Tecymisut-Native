package com.tecymisut.player.ui

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Thông số vật lý chuyển động tập trung cho Liquid Glass đơn sắc & giọt nước SDF metaball.
 * Khi bật lowSpecMode, mọi hiệu ứng tự hạ về tween ngắn siêu nhẹ.
 */
object LiquidMotionSpecs {
    val pressSpring: FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.62f,
        stiffness = 580f,
    )
    val navSlideSpring: FiniteAnimationSpec<Dp> = spring(
        dampingRatio = 0.68f,
        stiffness = 390f,
    )
    val waterDropSpring: FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.60f,
        stiffness = 340f,
    )
    val waterDropTrailSpring: FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.64f,
        stiffness = 135f,
    )
    val waterDropMicroTrailSpring: FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.68f,
        stiffness = 92f,
    )
    val navStretchSpring: FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.52f,
        stiffness = 440f,
    )
    val sheetSnapSpring: FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.78f,
        stiffness = 360f,
    )
    val coverSnapSpring: FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.68f,
        stiffness = 440f,
    )
    val playMorphSpring: FiniteAnimationSpec<Dp> = spring(
        dampingRatio = 0.68f,
        stiffness = 460f,
    )
    val lowSpecFastTween: FiniteAnimationSpec<Float> = tween(durationMillis = 100)
    val lowSpecDpTween: FiniteAnimationSpec<Dp> = tween(durationMillis = 140)
}

/**
 * Vật lý giọt nước SDF metaball bảo toàn thể tích (squash & stretch + cầu nước nối + tách giọt con)
 * dùng chung công thức với WebGL shader trên Desktop/Web.
 */
object LiquidDropPhysics {
    data class DropDeform(
        val scaleX: Float,
        val scaleY: Float,
        val trailAlpha: Float,
        val trailScale: Float,
        val sheenShift: Float,
    )

    data class TabIconTransform(
        val scale: Float,
        val translationY: Float,
        val rotationZ: Float,
    )

    data class MetaballRadii(
        val drop1RadiusPx: Float,
        val drop2RadiusPx: Float,
    )

    data class PagerPageVisuals(
        val scale: Float,
        val alpha: Float,
        val parallaxFraction: Float,
    )

    val IdentityPagerVisuals = PagerPageVisuals(scale = 1f, alpha = 1f, parallaxFraction = 0f)

    /**
     * Đồng bộ chiều sâu thị giác giữa 2 trang kề nhau khi kéo HorizontalPager:
     * thu nhẹ 3.6%, hoà độ mờ mượt theo đường cong bậc 2 và kéo parallax nhẹ để 4 trang liền thành 1 không gian.
     */
    fun computePagerPageVisuals(pageOffset: Float, lowSpec: Boolean = false): PagerPageVisuals {
        if (lowSpec || !pageOffset.isFinite()) return IdentityPagerVisuals
        val clamped = pageOffset.coerceIn(-1f, 1f)
        val d = abs(clamped)
        if (d < 0.002f) return IdentityPagerVisuals
        return PagerPageVisuals(
            scale = 1f - 0.036f * d,
            alpha = (1f - 0.56f * d * d).coerceIn(0.42f, 1f),
            parallaxFraction = -clamped * 0.055f,
        )
    }

    val IdentityDeform = DropDeform(
        scaleX = 1f,
        scaleY = 1f,
        trailAlpha = 0f,
        trailScale = 0f,
        sheenShift = 0f,
    )

    val IdentityIcon = TabIconTransform(
        scale = 1f,
        translationY = 0f,
        rotationZ = 0f,
    )

    fun sminCubic(a: Float, b: Float, k: Float): Float {
        if (k <= 0.0001f) return min(a, b)
        val h = max(k - abs(a - b), 0f) / k
        return min(a, b) - h * h * h * k * (1f / 6f)
    }

    /**
     * Quy đổi vị trí kéo liên tục (0f..last) sang cặp (page, offsetFraction trong -0.5f..0.5f)
     * để HorizontalPager.scrollToPage trượt 1:1 mượt tuyệt đối không nhảy bậc ở mốc 0.5.
     */
    fun continuousSlotToPager(slot: Float, pageCount: Int): Pair<Int, Float> {
        val last = (pageCount - 1).coerceAtLeast(0)
        if (last == 0 || !slot.isFinite()) return 0 to 0f
        val clamped = slot.coerceIn(0f, last.toFloat())
        val nearest = kotlin.math.round(clamped).toInt().coerceIn(0, last)
        val frac = (clamped - nearest.toFloat()).coerceIn(-0.5f, 0.5f)
        return nearest to frac
    }

    fun computeMetaballRadii(
        sep1Px: Float,
        sep2Px: Float,
        minHalfExtentPx: Float,
        lowSpec: Boolean = false,
    ): MetaballRadii {
        if (lowSpec || minHalfExtentPx <= 0f) return MetaballRadii(0f, 0f)
        val base1 = min(minHalfExtentPx * 0.74f, 44f)
        val base2 = min(minHalfExtentPx * 0.50f, 28f)
        val fade1 = if (sep1Px > 4f) 1f else (sep1Px / 4f).coerceIn(0f, 1f)
        val r1 = min(base1, sep1Px * 0.34f) * fade1
        val r2 = if (sep2Px > 10f) min(base2, (sep2Px - 10f) * 0.24f) else 0f
        return MetaballRadii(r1.coerceAtLeast(0f), r2.coerceAtLeast(0f))
    }

    fun computeDeform(
        velocityPxPerSec: Float,
        maxVelocityRef: Float = 1500f,
        horizontal: Boolean = true,
        lowSpec: Boolean = false,
    ): DropDeform {
        if (lowSpec || !velocityPxPerSec.isFinite() || maxVelocityRef <= 0f) return IdentityDeform
        val speed = abs(velocityPxPerSec)
        if (speed < 18f) return IdentityDeform
        val norm = (speed / maxVelocityRef).coerceIn(0f, 1f)
        val stretch = 1f + 0.24f * norm
        val squash = (1f / sqrt(stretch.toDouble()).toFloat()).coerceIn(0.84f, 1f)
        val dir = if (velocityPxPerSec >= 0f) 1f else -1f
        val trailAlpha = ((norm - 0.10f) / 0.90f).coerceIn(0f, 1f) * 0.68f
        val trailScale = if (trailAlpha > 0f) 0.44f + 0.30f * norm else 0f
        return if (horizontal) {
            DropDeform(
                scaleX = stretch,
                scaleY = squash,
                trailAlpha = trailAlpha,
                trailScale = trailScale,
                sheenShift = dir * norm,
            )
        } else {
            DropDeform(
                scaleX = squash,
                scaleY = stretch,
                trailAlpha = trailAlpha,
                trailScale = trailScale,
                sheenShift = dir * norm,
            )
        }
    }

    /**
     * Chuyển động vi mô tinh tế đơn sắc cho từng icon tab khi được chọn (không loè loẹt màu).
     */
    fun computeTabIconFx(
        tabOrdinal: Int,
        selected: Boolean,
        impulse: Float,
        lowSpec: Boolean = false,
    ): TabIconTransform {
        if (lowSpec) return IdentityIcon
        val p = impulse.coerceIn(0f, 1f)
        val baseScale = if (selected) 1.07f else 1f
        if (p <= 0.001f) {
            return TabIconTransform(scale = baseScale, translationY = 0f, rotationZ = 0f)
        }
        return when (tabOrdinal % 4) {
            0 -> TabIconTransform(scale = baseScale + 0.08f * p, translationY = -2.2f * p, rotationZ = 0f)
            1 -> TabIconTransform(scale = baseScale + 0.07f * p, translationY = -1.2f * p, rotationZ = -9.5f * p)
            2 -> TabIconTransform(scale = baseScale + 0.09f * p, translationY = -1.8f * p, rotationZ = 5f * p)
            else -> TabIconTransform(scale = baseScale + 0.08f * p, translationY = -1.8f * p, rotationZ = 0f)
        }
    }

    data class AdjacentJumpOffsets(
        val outgoingTx: Float,
        val incomingTx: Float,
    )

    /** Bấm nhảy xa (>= 2 trang, vd 1 -> 3) thì ghép 2 trang sát nhau và bỏ qua trang giữa để không giật. */
    fun shouldUseAdjacentSkipJump(fromIdx: Int, toIdx: Int, lowSpec: Boolean = false): Boolean =
        !lowSpec && kotlin.math.abs(toIdx - fromIdx) > 1

    /** Vị trí X của trang cũ (trượt ra) và trang đích (nằm sát ngay cạnh, trượt vào đúng 1 màn hình). */
    fun computeAdjacentJumpOffsets(
        progress: Float,
        forward: Boolean,
        widthPx: Float,
        spacingPx: Float = 0f,
    ): AdjacentJumpOffsets {
        val p = progress.coerceIn(0f, 1f)
        val stride = (widthPx + spacingPx).coerceAtLeast(1f)
        return if (forward) {
            AdjacentJumpOffsets(outgoingTx = -p * stride, incomingTx = (1f - p) * stride)
        } else {
            AdjacentJumpOffsets(outgoingTx = p * stride, incomingTx = -(1f - p) * stride)
        }
    }
}

/**
 * Cử chỉ nhấn nén đàn hồi (spring press) tương thích hoàn toàn với cuộn LazyColumn/LazyRow.
 */
fun Modifier.liquidPress(
    enabled: Boolean = true,
    scaleDown: Float = 0.95f,
    onClick: () -> Unit,
): Modifier = composed {
    val lowSpec = LocalLowSpecMode.current
    if (lowSpec) {
        this.clickable(enabled = enabled, onClick = onClick)
    } else {
        val interactionSource = remember { MutableInteractionSource() }
        val pressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (pressed) scaleDown else 1f,
            animationSpec = LiquidMotionSpecs.pressSpring,
            label = "liquidPressScale",
        )
        this
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
    }
}

/**
 * Shader quang học AGSL (Android 13+ / API 33+) tạo:
 * 1) Bề mặt kính lỏng ĐƠN SẮC trong suốt (AGSL_SURFACE_SOURCE)
 * 2) Trường giọt nước SDF metaball toàn thanh (AGSL_WATER_FIELD_SOURCE): nối cầu nước, tách giọt con,
 *    lõi trong suốt như nước thật, viền cong Fresnel 3D + vệt sáng specular trên + tụ sáng caustic đáy.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal object LiquidGlassShader {
    internal const val AGSL_SURFACE_SOURCE = """
        uniform float2 iResolution;
        uniform float iElevated;

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(iResolution, float2(1.0, 1.0));
            float2 edge = min(uv, 1.0 - uv);
            float minEdge = min(edge.x, edge.y);
            float rimMask = 1.0 - smoothstep(0.0, 0.14, minEdge);
            float topArc = pow(clamp(1.0 - uv.y * 1.45, 0.0001, 1.0), 2.6) * (0.14 + 0.06 * iElevated);
            float diagSpec = pow(clamp(1.0 - (uv.x * 0.55 + uv.y * 0.95), 0.0001, 1.0), 3.0) * (0.09 + 0.04 * iElevated);
            float bottomBounce = smoothstep(0.76, 1.0, uv.y) * rimMask * (0.10 + 0.05 * iElevated);
            float rimWeight = rimMask * (0.12 + 0.05 * iElevated);
            float alpha = clamp(rimWeight + topArc + diagSpec + bottomBounce, 0.0, 0.28);
            float3 crystalWhite = float3(0.97, 0.98, 1.0);
            return half4(half3(crystalWhite * alpha), half(alpha));
        }
    """

    internal const val AGSL_WATER_FIELD_SOURCE = """
        uniform float4 iMain;     // cx, cy, halfW, halfH (px)
        uniform float iRadius;    // corner radius (px)
        uniform float3 iDrop1;    // cx, cy, radius (px)
        uniform float3 iDrop2;    // cx, cy, radius (px)
        uniform float iMergeK;    // smooth-min bridge radius (px)
        uniform float iWobble;    // organic landing ripple (px)
        uniform float iPhase;     // ripple phase (rad)
        uniform float iSolid;     // 0.0 = crystal transparent water drop, 1.0 = luminous solid segment drop
        uniform float iStrength;  // 0.65 .. 1.0
        uniform float iDpr;       // density px per dp

        float sdRoundBox(float2 p, float2 b, float r) {
            float rr = min(r, min(b.x, b.y));
            float2 q = abs(p) - (b - float2(rr));
            return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - rr;
        }

        float smin(float a, float b, float k) {
            float kk = max(k, 0.001);
            float h = max(kk - abs(a - b), 0.0) / kk;
            return min(a, b) - h * h * h * kk * (1.0 / 6.0);
        }

        float mapWater(float2 p) {
            float2 rel = p - iMain.xy;
            float ang = atan(rel.y, rel.x);
            float rip = (sin(ang * 2.0 + iPhase) * 0.58 + cos(ang * 3.0 - iPhase * 1.25) * 0.42) * iWobble;
            float d = sdRoundBox(rel, max(iMain.zw, float2(2.0)), iRadius) + rip;
            if (iDrop1.z > 0.6) {
                float d1 = length(p - iDrop1.xy) - iDrop1.z;
                d = smin(d, d1, iMergeK);
            }
            if (iDrop2.z > 0.6) {
                float d2 = length(p - iDrop2.xy) - iDrop2.z;
                d = smin(d, d2, iMergeK * 0.82);
            }
            return d;
        }

        half4 main(float2 fragCoord) {
            float dpr = max(iDpr, 1.0);
            float d = mapWater(fragCoord);
            if (d > 8.5 * dpr) {
                return half4(0.0);
            }

            float eps = 1.25 * dpr;
            float gx = mapWater(fragCoord + float2(eps, 0.0)) - mapWater(fragCoord - float2(eps, 0.0));
            float gy = mapWater(fragCoord + float2(0.0, eps)) - mapWater(fragCoord - float2(0.0, eps));
            float2 grad = normalize(float2(gx, gy) + float2(0.0001, 0.0));

            float aa = smoothstep(0.9 * dpr, -0.75 * dpr, d);
            float outerShadow = (1.0 - aa) * exp(-max(d, 0.0) / max(2.4 * dpr, 1.0)) * (0.42 * iStrength);
            if (aa <= 0.001) {
                return half4(0.0, 0.0, 0.0, half(outerShadow));
            }

            float depth = max(0.0, -d);
            float rimW = mix(10.5, 6.5, iSolid) * dpr;
            float t = clamp(depth / max(rimW, 1.0), 0.0, 1.0);
            float invT = 1.0 - t;
            float slope = invT * invT;

            float3 N = normalize(float3(grad * slope * 1.55, 0.56 + 0.44 * t));
            float fresnel = (1.0 - N.z) * (1.0 - N.z);

            float3 Ltop = normalize(float3(-0.24, -0.90, 0.36));
            float3 Lbot = normalize(float3(0.22, 0.92, 0.32));
            float ndlTop = max(dot(N, Ltop), 0.0);
            float s2 = ndlTop * ndlTop;
            float s4 = s2 * s2;
            float s16 = s4 * s4 * s4 * s4;
            float topArc = (s4 * 0.30 + s16 * 0.78) * invT;

            float ndlBot = max(dot(N, Lbot), 0.0);
            float b2 = ndlBot * ndlBot;
            float b8 = b2 * b2 * b2 * b2;
            float botCaustic = (b2 * 0.16 + b8 * 0.48) * smoothstep(0.0, 0.85, invT);

            float outerRing = smoothstep(2.6 * dpr, 0.0, depth);
            float darkGroove = smoothstep(0.8 * dpr, 3.2 * dpr, depth) *
                (1.0 - smoothstep(3.2 * dpr, 8.2 * dpr, depth)) * (1.0 - iSolid);

            if (iSolid > 0.5) {
                float shade = clamp(0.90 + topArc * 0.12 + outerRing * 0.08 - b2 * 0.05, 0.84, 1.0);
                float3 col = float3(shade);
                return half4(half3(col * aa), half(aa * 0.96 + outerShadow * (1.0 - aa)));
            }

            float whiteEnergy = (0.025 + fresnel * 0.42 + topArc * 0.72 + botCaustic * 0.38 + outerRing * 0.42) * iStrength;
            float darkAlpha = darkGroove * 0.30 * iStrength;
            float dropAlpha = clamp(whiteEnergy + darkAlpha, 0.0, 0.88);
            float3 col = float3(0.98, 0.985, 1.0) * clamp(whiteEnergy / max(dropAlpha, 0.001), 0.0, 1.0);

            float finalAlpha = dropAlpha * aa + outerShadow * (1.0 - aa);
            return half4(half3(col * (dropAlpha * aa)), half(finalAlpha));
        }
    """

    fun newSurfaceShader(): RuntimeShader = RuntimeShader(AGSL_SURFACE_SOURCE)
    fun newWaterFieldShader(): RuntimeShader = RuntimeShader(AGSL_WATER_FIELD_SOURCE)
}

/**
 * Bề mặt quang học Liquid Glass 26 ĐƠN SẮC.
 */
@Composable
internal fun Modifier.liquidGlass26Surface(
    cornerRadius: Dp,
    elevated: Boolean,
    @Suppress("UNUSED_PARAMETER") tint: Color,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val baseGlass = if (elevated) Color(0xA60B0B0E) else Color(0x8C0E0E11)
    val outerRim = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (elevated) 0.46f else 0.34f),
            Color.White.copy(alpha = 0.10f),
            Color.White.copy(alpha = if (elevated) 0.24f else 0.16f),
        ),
    )
    val innerRim = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (elevated) 0.26f else 0.18f),
            Color.Transparent,
            Color.White.copy(alpha = if (elevated) 0.12f else 0.08f),
        ),
    )
    val opticalOverlay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { LiquidGlassShader.newSurfaceShader() }
        val brush = remember(shader) { ShaderBrush(shader) }
        Modifier.drawWithCache {
            val rad = cornerRadius.toPx()
            val w = size.width.coerceAtLeast(1f)
            val h = size.height.coerceAtLeast(1f)
            onDrawBehind {
                shader.setFloatUniform("iResolution", w, h)
                shader.setFloatUniform("iElevated", if (elevated) 1f else 0f)
                drawRoundRect(
                    brush = brush,
                    cornerRadius = CornerRadius(rad, rad),
                )
            }
        }
    } else {
        Modifier.drawWithCache {
            val rad = cornerRadius.toPx()
            val safeRadius = (maxOf(size.width, size.height) * 0.90f).coerceAtLeast(1f)
            val topSpecular = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (elevated) 0.18f else 0.13f),
                    Color.White.copy(alpha = 0.04f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.22f, size.height * 0.06f),
                radius = safeRadius,
            )
            onDrawBehind {
                drawRoundRect(
                    brush = topSpecular,
                    cornerRadius = CornerRadius(rad, rad),
                )
            }
        }
    }

    return this
        .graphicsLayer {
            shadowElevation = if (elevated) 18f else 10f
            this.shape = shape
            clip = true
            ambientShadowColor = Color(0x66000000)
            spotShadowColor = Color(0x88000000)
        }
        .clip(shape)
        .background(baseGlass)
        .then(opticalOverlay)
        .border(1.dp, outerRim, shape)
        .border(0.5.dp, innerRim, shape)
}

/**
 * Trường giọt nước SDF metaball toàn thanh (1 pass GPU duy nhất trên Android 13+, Canvas hữu cơ trên API 26-32):
 * vẽ viên giọt nước chính + cầu nước nối + 2 giọt con tách/hợp mượt như giọt nước thật.
 */
@Composable
internal fun Modifier.liquidWaterMetaballField(
    mainCenterX: Float,
    mainCenterY: Float,
    mainHalfW: Float,
    mainHalfH: Float,
    cornerRadiusDp: Dp,
    drop1X: Float,
    drop1Y: Float,
    drop1RadiusPx: Float,
    drop2X: Float,
    drop2Y: Float,
    drop2RadiusPx: Float,
    mergeKDp: Dp = 16.dp,
    wobblePx: Float = 0f,
    phaseRad: Float = 0f,
    solid: Boolean = false,
    strength: Float = 1f,
    solidTint: Color = Color(0xFFF5F5F7),
): Modifier {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && (!solid || solidTint == Color(0xFFF5F5F7) || solidTint == OledColors.TextPrimary)) {
        val shader = remember { LiquidGlassShader.newWaterFieldShader() }
        val brush = remember(shader) { ShaderBrush(shader) }
        return this.drawBehind {
            val dpr = density.coerceAtLeast(1f)
            shader.setFloatUniform("iMain", mainCenterX, mainCenterY, mainHalfW.coerceAtLeast(2f), mainHalfH.coerceAtLeast(2f))
            shader.setFloatUniform("iRadius", cornerRadiusDp.toPx())
            shader.setFloatUniform("iDrop1", drop1X, drop1Y, drop1RadiusPx.coerceAtLeast(0f))
            shader.setFloatUniform("iDrop2", drop2X, drop2Y, drop2RadiusPx.coerceAtLeast(0f))
            shader.setFloatUniform("iMergeK", mergeKDp.toPx())
            shader.setFloatUniform("iWobble", wobblePx)
            shader.setFloatUniform("iPhase", phaseRad)
            shader.setFloatUniform("iSolid", if (solid) 1f else 0f)
            shader.setFloatUniform("iStrength", strength.coerceIn(0.4f, 1.2f))
            shader.setFloatUniform("iDpr", dpr)
            drawRect(brush = brush)
        }
    }

    // Fallback gọn nhẹ cho Android 8–12 hoặc thanh có màu nhấn riêng (Classic)
    return this.drawBehind {
        val radPx = cornerRadiusDp.toPx().coerceAtMost(min(mainHalfW, mainHalfH))
        val topLeft = Offset(mainCenterX - mainHalfW, mainCenterY - mainHalfH)
        val pillSize = Size(mainHalfW * 2f, mainHalfH * 2f)
        val rimStroke = Stroke(width = 1.2.dp.toPx())

        if (drop2RadiusPx > 1f) {
            drawCircle(
                color = if (solid) solidTint.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f * strength),
                radius = drop2RadiusPx,
                center = Offset(drop2X, drop2Y),
            )
            if (!solid) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.44f * strength),
                    radius = drop2RadiusPx,
                    center = Offset(drop2X, drop2Y),
                    style = rimStroke,
                )
            }
        }
        if (drop1RadiusPx > 1f) {
            val bridgeDist = hypot(mainCenterX - drop1X, mainCenterY - drop1Y)
            if (bridgeDist > 4f && bridgeDist < (mainHalfW + drop1RadiusPx * 2.2f)) {
                drawLine(
                    color = if (solid) solidTint.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.16f * strength),
                    start = Offset(drop1X, drop1Y),
                    end = Offset(mainCenterX, mainCenterY),
                    strokeWidth = (drop1RadiusPx * 1.15f).coerceAtLeast(3f),
                )
            }
            drawCircle(
                color = if (solid) solidTint.copy(alpha = 0.82f) else Color.White.copy(alpha = 0.10f * strength),
                radius = drop1RadiusPx,
                center = Offset(drop1X, drop1Y),
            )
            if (!solid) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.52f * strength),
                    radius = drop1RadiusPx,
                    center = Offset(drop1X, drop1Y),
                    style = rimStroke,
                )
            }
        }
        if (solid) {
            drawRoundRect(
                color = solidTint,
                topLeft = topLeft,
                size = pillSize,
                cornerRadius = CornerRadius(radPx, radPx),
            )
        } else {
            // Lõi trong suốt như nước + viền sáng Fresnel trên/dưới
            drawRoundRect(
                color = Color.White.copy(alpha = 0.04f * strength),
                topLeft = topLeft,
                size = pillSize,
                cornerRadius = CornerRadius(radPx, radPx),
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.62f * strength),
                        Color.White.copy(alpha = 0.12f * strength),
                        Color.White.copy(alpha = 0.36f * strength),
                    ),
                    startY = topLeft.y,
                    endY = topLeft.y + pillSize.height,
                ),
                topLeft = topLeft,
                size = pillSize,
                cornerRadius = CornerRadius(radPx, radPx),
                style = rimStroke,
            )
        }
    }
}

/**
 * Nền Fluid Mesh chuyển động (chỉ dùng cho chủ đề Motion Pro):
 * 3 luồng sáng màu hòa trộn theo màu bìa bài hát, tự đứng yên khi bật lowSpecMode.
 */
@Composable
internal fun MotionProFluidMeshBackground(
    accentTint: Color,
    modifier: Modifier = Modifier,
) {
    val lowSpec = LocalLowSpecMode.current
    val orbit = if (lowSpec) {
        0f
    } else {
        val infinite = rememberInfiniteTransition(label = "mpFluidMesh")
        val phase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "mpMeshPhase",
        )
        phase
    }

    val orb1 = remember(accentTint) { lerp(Color(0xFF0F766E), accentTint, 0.55f) }
    val orb2 = remember(accentTint) { lerp(Color(0xFF4F46E5), accentTint, 0.32f) }
    val orb3 = remember(accentTint) { lerp(Color(0xFF065F46), OledColors.Accent, 0.45f) }

    Canvas(modifier = modifier.background(Color(0xFF07090D))) {
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        val r = max(w, h) * 0.72f
        val c1 = Offset(w * (0.24f + 0.14f * cos(orbit)), h * (0.18f + 0.10f * sin(orbit * 0.8f)))
        val c2 = Offset(w * (0.80f + 0.12f * sin(orbit * 0.9f)), h * (0.48f + 0.12f * cos(orbit)))
        val c3 = Offset(w * (0.42f + 0.16f * cos(orbit * 0.7f + 2.1f)), h * (0.86f + 0.08f * sin(orbit)))
        drawCircle(
            brush = Brush.radialGradient(listOf(orb1.copy(alpha = 0.54f), Color.Transparent), center = c1, radius = r),
            radius = r,
            center = c1,
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(orb2.copy(alpha = 0.40f), Color.Transparent), center = c2, radius = r * 0.92f),
            radius = r * 0.92f,
            center = c2,
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(orb3.copy(alpha = 0.34f), Color.Transparent), center = c3, radius = r * 0.85f),
            radius = r * 0.85f,
            center = c3,
        )
    }
}

/**
 * Thanh tua lượn sóng M3 Expressive (chỉ bật trong chủ đề Motion Pro):
 * lượn sóng sống động khi đang phát, tự duỗi phẳng khi tạm dừng, chạm/kéo tua 1:1.
 */
@Composable
internal fun MotionProWavySeekbar(
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    accentColor: Color,
    onScrub: (Long) -> Unit,
    onSeekFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lowSpec = LocalLowSpecMode.current
    val safeDur = durationMs.coerceAtLeast(1L)
    val frac = (positionMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)
    val ampScale by animateFloatAsState(
        targetValue = if (isPlaying && !lowSpec) 1f else 0f,
        animationSpec = tween(durationMillis = 280),
        label = "mpWaveAmp",
    )
    val wavePhase = if (isPlaying && !lowSpec) {
        val infinite = rememberInfiniteTransition(label = "mpWaveFlow")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "mpWavePhase",
        )
        p
    } else 0f

    val latestDur = androidx.compose.runtime.rememberUpdatedState(safeDur)
    val latestOnScrub = androidx.compose.runtime.rememberUpdatedState(onScrub)
    val latestOnFinish = androidx.compose.runtime.rememberUpdatedState(onSeekFinished)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val ratio = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                    val target = (ratio * latestDur.value).toLong()
                    latestOnScrub.value(target)
                    latestOnFinish.value(target)
                }
            }
            .pointerInput(Unit) {
                var lastTarget = 0L
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val ratio = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        lastTarget = (ratio * latestDur.value).toLong()
                        latestOnScrub.value(lastTarget)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val ratio = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        lastTarget = (ratio * latestDur.value).toLong()
                        latestOnScrub.value(lastTarget)
                    },
                    onDragEnd = { latestOnFinish.value(lastTarget) },
                    onDragCancel = { latestOnFinish.value(lastTarget) },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
            val w = size.width.coerceAtLeast(1f)
            val cy = size.height * 0.5f
            val pad = 7.dp.toPx()
            val usableW = (w - pad * 2f).coerceAtLeast(1f)
            val activeEndX = pad + usableW * frac
            val trackStroke = 3.2.dp.toPx()

            // Phần chưa phát (thẳng mượt)
            drawLine(
                color = Color.White.copy(alpha = 0.22f),
                start = Offset(activeEndX, cy),
                end = Offset(pad + usableW, cy),
                strokeWidth = trackStroke,
                cap = StrokeCap.Round,
            )

            // Phần đã phát (lượn sóng sine khi đang nghe, duỗi phẳng khi dừng)
            val amp = 3.4.dp.toPx() * ampScale
            val waveLen = 22.dp.toPx().coerceAtLeast(8f)
            val path = Path()
            val span = (activeEndX - pad).coerceAtLeast(0f)
            if (span > 1f) {
                val steps = (span / 3.dp.toPx()).toInt().coerceIn(8, 120)
                for (i in 0..steps) {
                    val t = i.toFloat() / steps.toFloat()
                    val x = pad + span * t
                    // Dập sóng êm dần sát đầu mút nút kéo
                    val edgeFade = min(1f, (1f - t) * 8f)
                    val y = cy + sin((x / waveLen) * (PI * 2.0).toFloat() - wavePhase) * amp * edgeFade
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = accentColor,
                    style = Stroke(width = trackStroke, cap = StrokeCap.Round),
                )
            }

            // Nút kéo dạng viên thuốc đứng đặc trưng M3 Expressive
            val thumbW = 4.dp.toPx()
            val thumbH = 16.dp.toPx()
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(activeEndX - thumbW * 0.5f, cy - thumbH * 0.5f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbW * 0.5f, thumbW * 0.5f),
            )
        }
    }
}

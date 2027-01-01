package com.tecymisut.player.ui

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader as AndroidShader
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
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

    /**
     * Ánh xạ tọa độ ngón tay X trên toàn hàng thanh công cụ 3+1 (Home orb · Viên thuốc 3 tab · Profile orb)
     * sang chỉ số trang liên tục [0f..4f] đơn điệu tuyệt đối, không bước nhảy cóc ở cả 2 chiều (giữa→2 bên & 2 bên→giữa).
     */
    fun computeDockRowContinuousSlot(
        xPx: Float,
        rowWidthPx: Float,
        homeEndPx: Float,
        pillStartPx: Float,
        pillEndPx: Float,
        profileStartPx: Float,
        profileOpenFrac: Float,
    ): Float {
        if (!xPx.isFinite() || rowWidthPx <= 1f) return 0f
        val homeCenter = (homeEndPx * 0.5f).coerceAtLeast(1f)
        val pillW = (pillEndPx - pillStartPx).coerceAtLeast(3f)
        val searchCenter = pillStartPx + pillW / 6f
        val libraryCenter = pillStartPx + pillW * (5f / 6f)
        val orbSpan = homeEndPx.coerceAtLeast(32f)
        val openFrac = profileOpenFrac.coerceIn(0f, 1f)
        val closedProfileCenter = pillEndPx
        val openProfileCenter = profileStartPx + (rowWidthPx - profileStartPx).coerceAtLeast(orbSpan) * 0.5f
        val profileCenter = (closedProfileCenter + (openProfileCenter - closedProfileCenter) * openFrac)
            .coerceAtLeast(libraryCenter + 4f)
        return when {
            xPx <= homeCenter -> 0f
            xPx < searchCenter -> {
                val span = (searchCenter - homeCenter).coerceAtLeast(1f)
                ((xPx - homeCenter) / span).coerceIn(0f, 1f)
            }
            xPx <= libraryCenter -> {
                val span = (libraryCenter - searchCenter).coerceAtLeast(1f)
                1f + ((xPx - searchCenter) / span) * 2f
            }
            else -> {
                val span = (profileCenter - libraryCenter).coerceAtLeast(1f)
                (3f + ((xPx - libraryCenter) / span)).coerceIn(3f, 4f)
            }
        }
    }

    /**
     * Độ rõ của giọt nước trong thanh 3 tab ứng với vị trí liên tục [0f..4f]:
     * đối xứng tuyệt đối giữa 2 chiều Trang chủ ↔ Tìm kiếm (0..1) và Thư viện ↔ Hồ sơ (3..4).
     */
    fun computePillDropVisibility(continuousPos: Float): Float {
        if (!continuousPos.isFinite()) return 0f
        return when {
            continuousPos <= 1f -> ((continuousPos - 0.12f) / 0.72f).coerceIn(0f, 1f)
            continuousPos >= 3f -> ((3.88f - continuousPos) / 0.72f).coerceIn(0f, 1f)
            else -> 1f
        }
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

    internal const val AGSL_BACKDROP_REFRACTION_SOURCE = """
        uniform shader composable;
        uniform float2 iSize;
        uniform float iRadius;
        uniform float iPad;

        half4 main(float2 fragCoord) {
            float2 local = fragCoord - float2(iPad);
            float2 halfSize = max(iSize * 0.5, float2(1.0));
            float2 p = local - halfSize;
            float rr = min(iRadius, min(halfSize.x, halfSize.y));
            float2 q = abs(p) - (halfSize - float2(rr));
            float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - rr;

            // Subtle convex curved-edge light refraction along capsule rim (Liquid Glass depth)
            float rim = clamp(1.0 - max(-d, 0.0) / 20.0, 0.0, 1.0);
            float refractPx = rim * rim * 6.5;
            float2 dir = normalize(p + float2(0.0001, 0.0));
            half4 sampled = composable.eval(fragCoord - dir * refractPx);

            // Gentle vibrancy boost so blurred cover art glows cleanly behind dark smoke tint
            half luma = dot(sampled.rgb, half3(0.299, 0.587, 0.114));
            half3 vibrant = mix(half3(luma), sampled.rgb, half(1.22));
            return half4(clamp(vibrant, half3(0.0), half3(1.0)), sampled.a);
        }
    """

    private val surfaceShaderPool = LinkedHashMap<String, RuntimeShader>()
    private val waterFieldShaderPool = LinkedHashMap<String, RuntimeShader>()

    fun newSurfaceShader(): RuntimeShader = RuntimeShader(AGSL_SURFACE_SOURCE)
    fun newWaterFieldShader(): RuntimeShader = RuntimeShader(AGSL_WATER_FIELD_SOURCE)
    fun newBackdropRefractionShader(): RuntimeShader = RuntimeShader(AGSL_BACKDROP_REFRACTION_SOURCE)

    fun cachedSurfaceShader(key: String): RuntimeShader =
        surfaceShaderPool.getOrPut(key) { RuntimeShader(AGSL_SURFACE_SOURCE) }

    fun cachedWaterFieldShader(key: String): RuntimeShader =
        waterFieldShaderPool.getOrPut(key) { RuntimeShader(AGSL_WATER_FIELD_SOURCE) }
}

/**
 * Hệ thông số đồng nhất cho Floating Mini-Player và Floating Bottom Navigation Bar
 * nhằm đảm bảo cùng chất liệu kính mờ, cùng độ tương phản, cùng viền specular hướng chéo và cùng độ nổi.
 */
object LiquidGlassDockTokens {
    val HorizontalPadding: Dp = 14.dp
    val VerticalGap: Dp = 8.dp
    val NavBottomPadding: Dp = 8.dp
    val BlurRadius: Dp = 5.dp
    val ScrimHeadroom: Dp = 46.dp
    val ShadowElevationPx: Float = 24f

    // Lớp phủ tối bán trong suốt 25% khi có GPU backdrop blur 5dp; dự phòng 55% ở API < 31 / máy yếu
    val DarkSmokeTintBlurred: Color = Color(0x400A0C12)
    val DarkSmokeTintFallback: Color = Color(0x8C0A0C12)
    val MiniTitleColor: Color = Color(0xFFF7F7FA)
    val MiniArtistColor: Color = Color(0xFFC2C6D2)
    val InactiveNavTint: Color = Color(0xFFB3B8C6)

    fun dockCornerRadius(isLiquid26: Boolean, isGlass: Boolean, isClassic: Boolean = false): Dp = when {
        isLiquid26 -> 999.dp
        isGlass -> 28.dp
        isClassic -> 18.dp
        else -> 14.dp
    }

    fun supportsLiveBackdropBlur(lowSpec: Boolean): Boolean =
        !lowSpec && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    fun directionalSpecularBorderBrush(size: Size, elevated: Boolean): Brush {
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        return Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to Color.White.copy(alpha = if (elevated) 0.58f else 0.42f),
                0.18f to Color.White.copy(alpha = if (elevated) 0.24f else 0.17f),
                0.50f to Color.White.copy(alpha = 0.06f),
                0.82f to Color.White.copy(alpha = if (elevated) 0.14f else 0.10f),
                1.00f to Color.White.copy(alpha = if (elevated) 0.30f else 0.20f),
            ),
            start = Offset.Zero,
            end = Offset(w, h),
        )
    }
}

internal class LiquidGlassBackdropSlot(
    val id: String,
    var left: Float = 0f,
    var top: Float = 0f,
    var width: Float = 0f,
    var height: Float = 0f,
    var cornerRadiusPx: Float = 0f,
    var visibilityProvider: (() -> Float)? = null,
)

class LiquidGlassBackdropState internal constructor(
    internal val contentLayer: GraphicsLayer,
    internal val sharedDockBlurLayer: GraphicsLayer,
) {
    internal var hostOriginInRoot: Offset = Offset.Zero
    internal val slots = LinkedHashMap<String, LiquidGlassBackdropSlot>()
    internal var slotRevision by mutableIntStateOf(0)
        private set

    internal fun updateSlot(
        id: String,
        posInRoot: Offset,
        size: IntSize,
        cornerRadiusPx: Float,
        visibilityProvider: (() -> Float)? = null,
    ) {
        val left = (posInRoot.x - hostOriginInRoot.x).roundToInt().toFloat()
        val top = (posInRoot.y - hostOriginInRoot.y).roundToInt().toFloat()
        val w = size.width.toFloat()
        val h = size.height.toFloat()
        if (w < 4f || h < 4f) {
            if (slots.remove(id) != null) slotRevision++
            return
        }
        val existing = slots[id]
        if (existing != null) {
            existing.visibilityProvider = visibilityProvider
            if (abs(existing.left - left) < 2f && abs(existing.top - top) < 2f && abs(existing.width - w) < 2f && abs(existing.height - h) < 2f && abs(existing.cornerRadiusPx - cornerRadiusPx) < 1f) {
                return
            }
            existing.left = left
            existing.top = top
            existing.width = w
            existing.height = h
            existing.cornerRadiusPx = cornerRadiusPx
        } else {
            slots[id] = LiquidGlassBackdropSlot(
                id = id,
                left = left,
                top = top,
                width = w,
                height = h,
                cornerRadiusPx = cornerRadiusPx,
                visibilityProvider = visibilityProvider,
            )
        }
        slotRevision++
    }

    internal fun unregister(id: String) {
        if (slots.remove(id) != null) slotRevision++
    }
}

val LocalLiquidGlassBackdrop = staticCompositionLocalOf<LiquidGlassBackdropState?> { null }

@Composable
fun rememberLiquidGlassBackdropState(): LiquidGlassBackdropState {
    val contentLayer = rememberGraphicsLayer()
    val sharedDockBlurLayer = rememberGraphicsLayer()
    return remember(contentLayer, sharedDockBlurLayer) {
        LiquidGlassBackdropState(contentLayer, sharedDockBlurLayer)
    }
}

/**
 * Bao quanh nội dung cuộn phía sau thanh nổi (HorizontalPager) để:
 * 1) Ghi 1 lần vào GPU GraphicsLayer (zero CPU copy)
 * 2) Phủ lớp Bottom Gradient Scrim làm dịu nội dung trước khi trượt vào vùng thanh nổi
 * 3) Chạy DUY NHẤT 1 pass GPU Blur + AGSL (cache sẵn RuntimeShader & RenderEffect, không bao giờ biên dịch lại
 *    khi ô tròn Trang chủ / Hồ sơ bung nở) rồi cắt vẽ vào toàn bộ các slot Mini-Player & Bottom Nav ở 120fps.
 */
@Composable
fun Modifier.liquidGlassBackdropHost(
    state: LiquidGlassBackdropState,
    blurEnabled: Boolean,
    scrimEnabled: Boolean,
    scrimHeightDp: Dp = 176.dp,
): Modifier {
    val blurPx = with(LocalDensity.current) { LiquidGlassDockTokens.BlurRadius.toPx() }
    val scrimHeightPx = with(LocalDensity.current) { scrimHeightDp.toPx() }
    val clipPath = remember { Path() }
    val effectCache = remember { IntArray(3) { -1 } } // [0]=stripW, [1]=stripH, [2]=blurPxInt

    return this
        .onGloballyPositioned { coords ->
            state.hostOriginInRoot = coords.positionInRoot()
        }
        .drawWithContent {
            val hardwareBlur = blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            if (hardwareBlur) {
                state.contentLayer.record {
                    this@drawWithContent.drawContent()
                }
                drawLayer(state.contentLayer)
            } else {
                drawContent()
            }

            // Lớp Bottom Gradient Scrim giúp nội dung cuộn tối dịu dần trước khi trượt xuống dưới thanh kính
            if (scrimEnabled && size.height > 1f) {
                val topY = (size.height - scrimHeightPx).coerceAtLeast(0f)
                drawRect(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.Transparent,
                            0.28f to Color(0x3D050609),
                            0.62f to Color(0xA6050609),
                            0.88f to Color(0xE0050609),
                            1.00f to Color(0xF5050609),
                        ),
                        startY = topY,
                        endY = size.height,
                    ),
                    topLeft = Offset(0f, topY),
                    size = Size(size.width, size.height - topY),
                )
            }

            // 1-pass GPU Blur + AGSL chung cho toàn dải Dock dưới cùng (zero shader recompile khi bung/nẩy ô tròn!)
            val rev = state.slotRevision
            if (hardwareBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && rev >= 0 && state.slots.isNotEmpty()) {
                val pad = blurPx.toInt().coerceIn(8, 32)
                var minTop = Float.MAX_VALUE
                var maxBottom = 0f
                for (slot in state.slots.values) {
                    val vis = slot.visibilityProvider?.invoke() ?: 1f
                    if (vis <= 0.02f || slot.width < 2f || slot.height < 2f) continue
                    if (slot.top < minTop) minTop = slot.top
                    val b = slot.top + slot.height
                    if (b > maxBottom) maxBottom = b
                }
                if (maxBottom > minTop && size.width >= 2f && size.height >= 2f) {
                    val stripTop = (minTop - pad).coerceAtLeast(0f)
                    val stripBottom = (maxBottom + pad).coerceAtMost(size.height)
                    val stripW = size.width.toInt().coerceAtLeast(2)
                    val stripH = (stripBottom - stripTop).toInt().coerceAtLeast(2)
                    val blurInt = (blurPx * 10f).toInt()
                    if (abs(effectCache[0] - stripW) >= 32 || abs(effectCache[1] - stripH) >= 32 || effectCache[2] != blurInt) {
                        effectCache[0] = stripW
                        effectCache[1] = stripH
                        effectCache[2] = blurInt
                        state.sharedDockBlurLayer.renderEffect = runCatching {
                            // 1 pass hardware BlurEffect duy nhất (bỏ chain AGSL refraction FBO kép gây stall Mali/Immortalis khi lướt trang 120Hz)
                            AndroidRenderEffect.createBlurEffect(
                                blurPx,
                                blurPx,
                                AndroidShader.TileMode.CLAMP,
                            ).asComposeRenderEffect()
                        }.getOrNull()
                    }
                    state.sharedDockBlurLayer.record(size = IntSize(stripW, stripH)) {
                        translate(left = 0f, top = -stripTop) {
                            drawLayer(state.contentLayer)
                        }
                    }
                    for (slot in state.slots.values) {
                        val vis = slot.visibilityProvider?.invoke() ?: 1f
                        val w = slot.width
                        val h = slot.height
                        if (vis <= 0.02f || w < 2f || h < 2f) continue
                        val clampedR = slot.cornerRadiusPx.coerceAtMost(min(w, h) * 0.5f)
                        clipPath.reset()
                        clipPath.addRoundRect(
                            RoundRect(
                                left = slot.left,
                                top = slot.top,
                                right = slot.left + w,
                                bottom = slot.top + h,
                                cornerRadius = CornerRadius(clampedR, clampedR),
                            ),
                        )
                        clipPath(clipPath) {
                            translate(left = 0f, top = stripTop) {
                                drawLayer(state.sharedDockBlurLayer)
                            }
                        }
                    }
                }
            }
        }
}

/**
 * Bề mặt kính nổi đồng bộ cho Mini-Player & Bottom Navigation Bar:
 * - Tự đăng ký toạ độ vào LiquidGlassBackdropState để nhận GPU backdrop blur 120fps phía dưới
 * - Lớp phủ tối bán trong suốt (~54%) đảm bảo chữ & icon tương phản sắc nét trước mọi ảnh bìa rực rỡ
 * - Viền specular gradient hướng chéo (sáng sắc góc trên-trái, êm ở giữa, phản chiếu mềm góc dưới-phải) + đổ bóng chiều sâu.
 */
@Composable
fun Modifier.liquidGlassDockSurface(
    slotId: String,
    cornerRadius: Dp,
    tint: Color = Color.Transparent,
    offsetY: Float = 0f,
    slotActive: Boolean = true,
    slotVisibilityProvider: (() -> Float)? = null,
): Modifier {
    val uiStyle = LocalUiStyle.current
    val lowSpec = LocalLowSpecMode.current
    val isGlass = uiStyle.isAnyGlass()
    val isLiquid26 = uiStyle.isLiquid26()
    val isMotionPro = uiStyle.isMotionPro()
    val backdrop = LocalLiquidGlassBackdrop.current
    val liveBlur = isGlass && backdrop != null && LiquidGlassDockTokens.supportsLiveBackdropBlur(lowSpec) && slotActive
    val cornerRadiusPx = with(LocalDensity.current) { cornerRadius.toPx() }

    DisposableEffect(backdrop, slotId, liveBlur) {
        if (!liveBlur) backdrop?.unregister(slotId)
        onDispose { backdrop?.unregister(slotId) }
    }

    if (!isGlass) {
        return this.glassSurface(cornerRadius = cornerRadius, elevated = true, tint = tint, showBorderInDefault = uiStyle != com.tecymisut.player.model.UiStyle.CLASSIC)
    }

    val shape = RoundedCornerShape(cornerRadius)
    val smokeTint = if (liveBlur) {
        if (isMotionPro) Color(0x400B101A) else LiquidGlassDockTokens.DarkSmokeTintBlurred
    } else {
        if (isMotionPro) Color(0x8C0B101A) else LiquidGlassDockTokens.DarkSmokeTintFallback
    }
    val topGloss = Brush.verticalGradient(
        colorStops = arrayOf(
            0.00f to Color.White.copy(alpha = if (isLiquid26) 0.14f else 0.11f),
            0.36f to Color.White.copy(alpha = 0.03f),
            1.00f to Color.Transparent,
        ),
    )
    val motionTintWash = if (isMotionPro && tint != Color.Transparent) {
        Brush.linearGradient(
            colors = listOf(
                tint.copy(alpha = 0.14f),
                Color.Transparent,
                OledColors.Accent.copy(alpha = 0.06f),
            ),
        )
    } else null

    val opticalOverlay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !lowSpec) {
        val shader = remember(slotId) { LiquidGlassShader.cachedSurfaceShader(slotId) }
        val brush = remember(shader) { ShaderBrush(shader) }
        Modifier.drawWithCache {
            val rad = cornerRadius.toPx()
            val w = size.width.coerceAtLeast(1f)
            val h = size.height.coerceAtLeast(1f)
            onDrawBehind {
                shader.setFloatUniform("iResolution", w, h)
                shader.setFloatUniform("iElevated", 1f)
                drawRoundRect(
                    brush = brush,
                    cornerRadius = CornerRadius(rad, rad),
                )
            }
        }
    } else {
        Modifier
    }

    val specularBorderMod = Modifier.drawWithCache {
        val rad = cornerRadius.toPx().coerceAtMost(min(size.width, size.height) * 0.5f)
        val outerBrush = LiquidGlassDockTokens.directionalSpecularBorderBrush(size, elevated = true)
        val innerBrush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color.White.copy(alpha = 0.24f),
                0.35f to Color.Transparent,
                1.00f to Color.White.copy(alpha = 0.08f),
            ),
        )
        val outerStroke = Stroke(width = 1.15.dp.toPx())
        val innerStroke = Stroke(width = 0.6.dp.toPx())
        onDrawWithContent {
            drawContent()
            drawRoundRect(
                brush = outerBrush,
                topLeft = Offset(outerStroke.width * 0.5f, outerStroke.width * 0.5f),
                size = Size(
                    (size.width - outerStroke.width).coerceAtLeast(1f),
                    (size.height - outerStroke.width).coerceAtLeast(1f),
                ),
                cornerRadius = CornerRadius(rad, rad),
                style = outerStroke,
            )
            drawRoundRect(
                brush = innerBrush,
                topLeft = Offset(1.3.dp.toPx(), 1.3.dp.toPx()),
                size = Size(
                    (size.width - 2.6.dp.toPx()).coerceAtLeast(1f),
                    (size.height - 2.6.dp.toPx()).coerceAtLeast(1f),
                ),
                cornerRadius = CornerRadius((rad - 1.dp.toPx()).coerceAtLeast(0f), (rad - 1.dp.toPx()).coerceAtLeast(0f)),
                style = innerStroke,
            )
        }
    }

    val trackingMod = if (liveBlur && backdrop != null) {
        Modifier.onGloballyPositioned { coords ->
            val pos = coords.positionInRoot()
            backdrop.updateSlot(
                id = slotId,
                posInRoot = Offset(pos.x, pos.y + offsetY),
                size = coords.size,
                cornerRadiusPx = cornerRadiusPx,
                visibilityProvider = slotVisibilityProvider,
            )
        }
    } else Modifier

    return this
        .then(trackingMod)
        .graphicsLayer {
            shadowElevation = if (lowSpec) 8f else LiquidGlassDockTokens.ShadowElevationPx
            this.shape = shape
            clip = true
            ambientShadowColor = Color(0x7A000000)
            spotShadowColor = Color(0xB8000000)
        }
        .clip(shape)
        .background(smokeTint)
        .background(topGloss)
        .let { m -> if (motionTintWash != null) m.background(motionTintWash) else m }
        .then(opticalOverlay)
        .then(specularBorderMod)
}

/**
 * Bề mặt quang học Liquid Glass 26 ĐƠN SẮC cho thẻ & hộp thoại (viền specular hướng chéo).
 */
@Composable
internal fun Modifier.liquidGlass26Surface(
    cornerRadius: Dp,
    elevated: Boolean,
    @Suppress("UNUSED_PARAMETER") tint: Color,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val baseGlass = if (elevated) Color(0xC20A0C12) else Color(0xA80E1016)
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
                    Color.White.copy(alpha = if (elevated) 0.16f else 0.11f),
                    Color.White.copy(alpha = 0.03f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.20f, size.height * 0.06f),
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
    val specularRimMod = Modifier.drawWithCache {
        val rad = cornerRadius.toPx().coerceAtMost(min(size.width, size.height) * 0.5f)
        val outerBrush = LiquidGlassDockTokens.directionalSpecularBorderBrush(size, elevated = elevated)
        val stroke = Stroke(width = 1.dp.toPx())
        onDrawWithContent {
            drawContent()
            drawRoundRect(
                brush = outerBrush,
                topLeft = Offset(stroke.width * 0.5f, stroke.width * 0.5f),
                size = Size(
                    (size.width - stroke.width).coerceAtLeast(1f),
                    (size.height - stroke.width).coerceAtLeast(1f),
                ),
                cornerRadius = CornerRadius(rad, rad),
                style = stroke,
            )
        }
    }

    return this
        .graphicsLayer {
            shadowElevation = if (elevated) 20f else 10f
            this.shape = shape
            clip = true
            ambientShadowColor = Color(0x66000000)
            spotShadowColor = Color(0x99000000)
        }
        .clip(shape)
        .background(baseGlass)
        .then(opticalOverlay)
        .then(specularRimMod)
}

internal class WaterFieldDrawParams(
    var mainCenterX: Float = 0f,
    var mainCenterY: Float = 0f,
    var mainHalfW: Float = 10f,
    var mainHalfH: Float = 10f,
    var drop1X: Float = 0f,
    var drop1Y: Float = 0f,
    var drop1RadiusPx: Float = 0f,
    var wobblePx: Float = 0f,
    var phaseRad: Float = 0f,
    var strength: Float = 0f,
)

/**
 * Phiên bản draw-phase 0-recompose cho trường giọt nước SDF metaball:
 * đọc toàn bộ Animatable / pagerOffset / size trực tiếp bên trong drawBehind → 0 recompose khi lướt hoặc chuyển tab!
 */
@Composable
internal fun Modifier.liquidWaterMetaballFieldDeferred(
    cornerRadiusDp: Dp,
    mergeKDp: Dp = 20.dp,
    solid: Boolean = false,
    solidTint: Color = Color(0xFFF5F5F7),
    updateParams: androidx.compose.ui.graphics.drawscope.DrawScope.(WaterFieldDrawParams) -> Unit,
): Modifier {
    val params = remember { WaterFieldDrawParams() }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && (!solid || solidTint == Color(0xFFF5F5F7) || solidTint == OledColors.TextPrimary)) {
        val shader = remember { LiquidGlassShader.cachedWaterFieldShader("nav_pill") }
        val brush = remember(shader) { ShaderBrush(shader) }
        return this.drawBehind {
            updateParams(params)
            if (params.strength <= 0.01f) return@drawBehind
            val dpr = density.coerceAtLeast(1f)
            shader.setFloatUniform("iMain", params.mainCenterX, params.mainCenterY, params.mainHalfW.coerceAtLeast(2f), params.mainHalfH.coerceAtLeast(2f))
            shader.setFloatUniform("iRadius", cornerRadiusDp.toPx())
            shader.setFloatUniform("iDrop1", params.drop1X, params.drop1Y, params.drop1RadiusPx.coerceAtLeast(0f))
            shader.setFloatUniform("iDrop2", params.drop1X, params.drop1Y, 0f)
            shader.setFloatUniform("iMergeK", mergeKDp.toPx())
            shader.setFloatUniform("iWobble", params.wobblePx)
            shader.setFloatUniform("iPhase", params.phaseRad)
            shader.setFloatUniform("iSolid", if (solid) 1f else 0f)
            shader.setFloatUniform("iStrength", params.strength.coerceIn(0.02f, 1.2f))
            shader.setFloatUniform("iDpr", dpr)
            drawRect(brush = brush)
        }
    }

    return this.drawBehind {
        updateParams(params)
        if (params.strength <= 0.01f) return@drawBehind
        val radPx = cornerRadiusDp.toPx().coerceAtMost(min(params.mainHalfW, params.mainHalfH))
        val topLeft = Offset(params.mainCenterX - params.mainHalfW, params.mainCenterY - params.mainHalfH)
        val pillSize = Size(params.mainHalfW * 2f, params.mainHalfH * 2f)
        val rimStroke = Stroke(width = 1.2.dp.toPx())
        if (params.drop1RadiusPx > 1f) {
            drawCircle(
                color = if (solid) solidTint.copy(alpha = 0.82f) else Color.White.copy(alpha = 0.10f * params.strength),
                radius = params.drop1RadiusPx,
                center = Offset(params.drop1X, params.drop1Y),
            )
        }
        if (solid) {
            drawRoundRect(color = solidTint, topLeft = topLeft, size = pillSize, cornerRadius = CornerRadius(radPx, radPx))
        } else {
            drawRoundRect(color = Color.White.copy(alpha = 0.04f * params.strength), topLeft = topLeft, size = pillSize, cornerRadius = CornerRadius(radPx, radPx))
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.62f * params.strength), Color.White.copy(alpha = 0.12f * params.strength), Color.White.copy(alpha = 0.36f * params.strength)),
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
        val shader = remember { LiquidGlassShader.cachedWaterFieldShader("nav_pill") }
        val brush = remember(shader) { ShaderBrush(shader) }
        return this.drawBehind {
            if (strength <= 0.01f) return@drawBehind
            val dpr = density.coerceAtLeast(1f)
            shader.setFloatUniform("iMain", mainCenterX, mainCenterY, mainHalfW.coerceAtLeast(2f), mainHalfH.coerceAtLeast(2f))
            shader.setFloatUniform("iRadius", cornerRadiusDp.toPx())
            shader.setFloatUniform("iDrop1", drop1X, drop1Y, drop1RadiusPx.coerceAtLeast(0f))
            shader.setFloatUniform("iDrop2", drop2X, drop2Y, drop2RadiusPx.coerceAtLeast(0f))
            shader.setFloatUniform("iMergeK", mergeKDp.toPx())
            shader.setFloatUniform("iWobble", wobblePx)
            shader.setFloatUniform("iPhase", phaseRad)
            shader.setFloatUniform("iSolid", if (solid) 1f else 0f)
            shader.setFloatUniform("iStrength", strength.coerceIn(0.02f, 1.2f))
            shader.setFloatUniform("iDpr", dpr)
            drawRect(brush = brush)
        }
    }

    // Fallback gọn nhẹ cho Android 8–12 hoặc thanh có màu nhấn riêng (Classic)
    return this.drawBehind {
        if (strength <= 0.01f) return@drawBehind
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
 * Thanh tua lượn sóng M3 Expressive / PixelPlayer (dùng chung mọi giao diện khi tắt lowSpec):
 * - Đang phát: lượn sóng sine chảy mượt, dập êm hai đầu, khe hở sạch trước phần chưa phát.
 * - Khi chạm / kéo tua: sóng duỗi phẳng tức thì để ngắm chuẩn, thanh đã phát nở đàn hồi (3.6dp → 6.5dp),
 *   viên thuốc đứng giãn cao (4.5×15dp → 6×21dp) và nẩy nhẹ đàn hồi khi thả tay.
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
    var isScrubbing by remember { mutableStateOf(false) }

    val ampScale by animateFloatAsState(
        targetValue = if (isPlaying && !isScrubbing && !lowSpec) 1f else 0f,
        animationSpec = tween(durationMillis = if (isScrubbing) 160 else 280),
        label = "mpWaveAmp",
    )
    val activeStrokeDp by animateFloatAsState(
        targetValue = if (isScrubbing) 6.5f else 3.6f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 560f),
        label = "mpActiveStroke",
    )
    val thumbWidthDp by animateFloatAsState(
        targetValue = if (isScrubbing) 6.0f else 4.5f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 540f),
        label = "mpThumbW",
    )
    val thumbHeightDp by animateFloatAsState(
        targetValue = if (isScrubbing) 21.0f else 15.0f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 540f),
        label = "mpThumbH",
    )
    val wavePhase = if (isPlaying && !lowSpec) {
        val infinite = rememberInfiniteTransition(label = "mpWaveFlow")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1150, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "mpWavePhase",
        )
        p
    } else 0f

    val latestDur = rememberUpdatedState(safeDur)
    val latestOnScrub = rememberUpdatedState(onScrub)
    val latestOnFinish = rememberUpdatedState(onSeekFinished)
    val padPx = with(LocalDensity.current) { 8.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(padPx) {
                fun xToTargetMs(x: Float): Long {
                    val usable = (size.width.toFloat() - padPx * 2f).coerceAtLeast(1f)
                    val ratio = ((x - padPx) / usable).coerceIn(0f, 1f)
                    return (ratio * latestDur.value).toLong()
                }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downX = down.position.x
                    val downY = down.position.y
                    var lastTarget = xToTargetMs(downX)
                    var didDrag = false
                    var abortedVertical = false
                    isScrubbing = true
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull() ?: break
                            if (!change.pressed) {
                                if (didDrag) {
                                    change.consume()
                                    latestOnFinish.value(lastTarget)
                                } else if (!abortedVertical) {
                                    latestOnScrub.value(lastTarget)
                                    latestOnFinish.value(lastTarget)
                                }
                                break
                            }
                            val dx = change.position.x - downX
                            val dy = change.position.y - downY
                            if (!didDrag) {
                                if (abs(dy) > viewConfiguration.touchSlop && abs(dy) > abs(dx) * 1.4f) {
                                    abortedVertical = true
                                    isScrubbing = false
                                    break
                                }
                                if (abs(dx) > 4f) {
                                    didDrag = true
                                }
                            }
                            if (didDrag) {
                                change.consume()
                                lastTarget = xToTargetMs(change.position.x)
                                latestOnScrub.value(lastTarget)
                            }
                        }
                    } finally {
                        isScrubbing = false
                    }
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width.coerceAtLeast(1f)
            val cy = size.height * 0.5f
            val pad = 8.dp.toPx()
            val usableW = (w - pad * 2f).coerceAtLeast(1f)
            val activeEndX = pad + usableW * frac
            val inactiveStroke = 3.2.dp.toPx()
            val activeStroke = activeStrokeDp.dp.toPx()
            val thumbW = thumbWidthDp.dp.toPx()
            val thumbH = thumbHeightDp.dp.toPx()
            val gap = thumbW * 0.5f + 4.dp.toPx()

            // Phần chưa phát (thẳng mượt, chừa khe hở sạch sau viên thuốc kéo)
            val inactiveStartX = activeEndX + gap
            val rightEdge = pad + usableW
            if (inactiveStartX < rightEdge) {
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset(inactiveStartX, cy),
                    end = Offset(rightEdge, cy),
                    strokeWidth = inactiveStroke,
                    cap = StrokeCap.Round,
                )
            }

            // Phần đã phát (lượn sóng sine khi đang nghe, duỗi phẳng + nở dày đàn hồi khi kéo tua)
            val amp = 3.8.dp.toPx() * ampScale
            val waveLen = 24.dp.toPx().coerceAtLeast(8f)
            val leftFadePx = 14.dp.toPx()
            val rightFadePx = 12.dp.toPx()
            val span = (activeEndX - pad).coerceAtLeast(0f)
            if (span > 0.5f) {
                if (amp < 0.08f) {
                    drawLine(
                        color = accentColor,
                        start = Offset(pad, cy),
                        end = Offset(activeEndX, cy),
                        strokeWidth = activeStroke,
                        cap = StrokeCap.Round,
                    )
                } else {
                    val path = Path()
                    val steps = (span / 2.2.dp.toPx()).toInt().coerceIn(10, 160)
                    for (i in 0..steps) {
                        val t = i.toFloat() / steps.toFloat()
                        val x = pad + span * t
                        val edgeFade = min(1f, min((x - pad) / leftFadePx, (activeEndX - x) / rightFadePx)).coerceAtLeast(0f)
                        val y = cy + sin((x / waveLen) * (PI * 2.0).toFloat() - wavePhase) * amp * edgeFade
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = accentColor,
                        style = Stroke(width = activeStroke, cap = StrokeCap.Round),
                    )
                }
            }

            // Nút kéo dạng viên thuốc đứng M3 Expressive (giãn cao + đậm hơn mượt mà khi kéo)
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(activeEndX - thumbW * 0.5f, cy - thumbH * 0.5f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbW * 0.5f, thumbW * 0.5f),
            )
        }
    }
}

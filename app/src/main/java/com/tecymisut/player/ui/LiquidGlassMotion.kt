package com.tecymisut.player.ui

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Thông số vật lý chuyển động tập trung cho Liquid Glass đơn sắc & toàn bộ cử chỉ.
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
        dampingRatio = 0.66f,
        stiffness = 380f,
    )
    val waterDropTrailSpring: FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.70f,
        stiffness = 195f,
    )
    val navStretchSpring: FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.56f,
        stiffness = 460f,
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
 * Mô phỏng biến dạng giọt nước bảo toàn thể tích (squash & stretch) theo vận tốc trượt
 * và hiệu ứng giọt nước nhỏ tách nhẹ theo đuôi khi chuyển tab nhanh.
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
        // Bảo toàn thể tích gần như chuẩn nước thật: trục di chuyển kéo dài, trục vuông góc thắt nhẹ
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
            1 -> TabIconTransform(scale = baseScale + 0.07f * p, translationY = -1.2f * p, rotationZ = -9f * p)
            2 -> TabIconTransform(scale = baseScale + 0.09f * p, translationY = -1.6f * p, rotationZ = 4.5f * p)
            else -> TabIconTransform(scale = baseScale + 0.08f * p, translationY = -1.8f * p, rotationZ = 0f)
        }
    }
}

/**
 * Cử chỉ nhấn nén đàn hồi (spring press) tương thích hoàn toàn với cuộn LazyColumn/LazyRow.
 * Đặt TRƯỚC .glassSurface() / .clip() / .background() để toàn bộ bề mặt thẻ co giãn cùng nhau.
 * Trên máy yếu (lowSpecMode = true), bỏ qua animation scale và dùng clickable gốc siêu nhẹ.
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
 * Shader quang học AGSL (Android 13+ / API 33+) tạo bề mặt kính lỏng ĐƠN SẮC trong suốt:
 * chỉ dùng ánh sáng khúc xạ trắng trung tính & Fresnel meniscus (tuyệt đối không loang màu cầu vồng).
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal object LiquidGlassShader {
    private const val AGSL_SURFACE_SOURCE = """
        uniform float2 iResolution;
        uniform float iElevated;

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(iResolution, float2(1.0, 1.0));
            float2 edge = min(uv, 1.0 - uv);
            float minEdge = min(edge.x, edge.y);
            // Viền khúc xạ Fresnel trắng trong dọc theo mép kính
            float rimMask = 1.0 - smoothstep(0.0, 0.14, minEdge);
            // Vệt sáng phản xạ mặt kính phía trên-trái (meniscus specular)
            float topArc = pow(clamp(1.0 - uv.y * 1.45, 0.0, 1.0), 2.6) * (0.14 + 0.06 * iElevated);
            float diagSpec = pow(clamp(1.0 - (uv.x * 0.55 + uv.y * 0.95), 0.0001, 1.0), 3.0) * (0.09 + 0.04 * iElevated);
            // Ánh sáng phản chiếu ngược rất mảnh ở đáy mép kính
            float bottomBounce = smoothstep(0.76, 1.0, uv.y) * rimMask * (0.10 + 0.05 * iElevated);
            float rimWeight = rimMask * (0.12 + 0.05 * iElevated);
            float alpha = clamp(rimWeight + topArc + diagSpec + bottomBounce, 0.0, 0.28);
            float3 crystalWhite = float3(0.97, 0.98, 1.0);
            return half4(half3(crystalWhite * alpha), half(alpha));
        }
    """

    private const val AGSL_WATER_DROP_SOURCE = """
        uniform float2 iResolution;
        uniform float iSheenShift;
        uniform float iIntensity;

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(iResolution, float2(1.0, 1.0));
            // Tọa độ chuẩn hoá tâm giọt nước [-1, 1]
            float2 p = uv * 2.0 - 1.0;
            float r2 = clamp(dot(p * float2(0.82, 1.0), p * float2(0.82, 1.0)), 0.0, 1.4);
            // Độ cong thấu kính giọt nước (Fresnel nổi ở mép, trong suốt ở giữa)
            float fresnel = smoothstep(0.45, 1.0, r2) * 0.34;
            // Dải sáng specular cong uốn theo cạnh trên của giọt nước & dịch nhẹ theo hướng trượt
            float specX = (uv.x - (0.5 + iSheenShift * 0.22));
            float topMeniscus = exp(-specX * specX * 3.6) * exp(-pow((uv.y - 0.16) * 5.2, 2.0)) * 0.44;
            // Caustic đáy giọt nước (ánh sáng tụ lại ở cạnh dưới như giọt nước thật)
            float bottomCaustic = exp(-specX * specX * 2.8) * exp(-pow((uv.y - 0.88) * 6.5, 2.0)) * 0.22;
            float innerFill = 0.09;
            float alpha = clamp((innerFill + fresnel + topMeniscus + bottomCaustic) * iIntensity, 0.0, 0.62);
            float3 pureCrystal = float3(0.98, 0.985, 1.0);
            return half4(half3(pureCrystal * alpha), half(alpha));
        }
    """

    fun createSurfaceBrush(width: Float, height: Float, elevated: Boolean): ShaderBrush {
        val shader = RuntimeShader(AGSL_SURFACE_SOURCE)
        shader.setFloatUniform("iResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        shader.setFloatUniform("iElevated", if (elevated) 1f else 0f)
        return ShaderBrush(shader)
    }

    fun createWaterDropBrush(width: Float, height: Float, sheenShift: Float, intensity: Float): ShaderBrush {
        val shader = RuntimeShader(AGSL_WATER_DROP_SOURCE)
        shader.setFloatUniform("iResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        shader.setFloatUniform("iSheenShift", sheenShift.coerceIn(-1f, 1f))
        shader.setFloatUniform("iIntensity", intensity.coerceIn(0.2f, 1.3f))
        return ShaderBrush(shader)
    }
}

/**
 * Bề mặt quang học Liquid Glass 26 ĐƠN SẮC:
 * - Nền thủy tinh khói obsidian trung tính (tuyệt đối không ngả xanh/tím, giữ chữ #F5F5F7 cực nét)
 * - Lớp khúc xạ Fresnel AGSL (API 33+) hoặc meniscus catchlight trung tính (API 26-32)
 * - Viền quang học 2 lớp trắng trong tinh khiết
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
        Modifier.drawWithCache {
            val brush = LiquidGlassShader.createSurfaceBrush(size.width, size.height, elevated)
            val rad = cornerRadius.toPx()
            onDrawBehind {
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
 * Viên giọt nước quang học (Water-Drop Liquid Pill) cho BottomNav / LandscapeRail / SegmentBar:
 * mô phỏng độ cong giọt nước trong suốt đơn sắc với vòng sáng meniscus trên và điểm tụ caustic dưới.
 */
@Composable
internal fun Modifier.liquidWaterDropPill(
    cornerRadius: Dp,
    sheenShift: Float = 0f,
    strongOptical: Boolean = true,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val intensity = if (strongOptical) 1.0f else 0.56f
    val opticalFill = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Modifier.drawWithCache {
            val brush = LiquidGlassShader.createWaterDropBrush(
                width = size.width,
                height = size.height,
                sheenShift = sheenShift,
                intensity = intensity,
            )
            val rad = cornerRadius.toPx()
            onDrawBehind {
                drawRoundRect(
                    brush = brush,
                    cornerRadius = CornerRadius(rad, rad),
                )
            }
        }
    } else {
        Modifier.drawWithCache {
            val rad = cornerRadius.toPx()
            val cx = (0.5f + sheenShift.coerceIn(-1f, 1f) * 0.20f) * size.width
            val topArc = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.30f * intensity),
                    Color.White.copy(alpha = 0.09f * intensity),
                    Color.Transparent,
                ),
                center = Offset(cx, size.height * 0.12f),
                radius = (maxOf(size.width, size.height) * 0.72f).coerceAtLeast(1f),
            )
            val bodyShade = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.20f * intensity),
                    Color.White.copy(alpha = 0.07f * intensity),
                    Color.White.copy(alpha = 0.15f * intensity),
                ),
            )
            onDrawBehind {
                drawRoundRect(brush = bodyShade, cornerRadius = CornerRadius(rad, rad))
                drawRoundRect(brush = topArc, cornerRadius = CornerRadius(rad, rad))
            }
        }
    }

    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (strongOptical) 0.62f else 0.30f),
            Color.White.copy(alpha = if (strongOptical) 0.14f else 0.07f),
            Color.White.copy(alpha = if (strongOptical) 0.32f else 0.14f),
        ),
    )

    return this
        .clip(shape)
        .background(Color.White.copy(alpha = if (strongOptical) 0.08f else 0.05f))
        .then(opticalFill)
        .border(if (strongOptical) 1.dp else 0.75.dp, rimBrush, shape)
}

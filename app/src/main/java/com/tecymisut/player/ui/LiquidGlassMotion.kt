package com.tecymisut.player.ui

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.AnimationSpec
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

/**
 * Thông số vật lý chuyển động tập trung cho Liquid Glass 26 & toàn bộ cử chỉ.
 * Khi bật lowSpecMode, mọi hiệu ứng tự hạ về tween ngắn siêu nhẹ giống bản cũ.
 */
object LiquidMotionSpecs {
    val pressSpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.58f,
        stiffness = 560f,
    )
    val navSlideSpring: AnimationSpec<Dp> = spring(
        dampingRatio = 0.72f,
        stiffness = 420f,
    )
    val navStretchSpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.52f,
        stiffness = 480f,
    )
    val sheetSnapSpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.76f,
        stiffness = 380f,
    )
    val coverSnapSpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.65f,
        stiffness = 440f,
    )
    val lowSpecFastTween: AnimationSpec<Float> = tween(durationMillis = 100)
    val lowSpecDpTween: AnimationSpec<Dp> = tween(durationMillis = 140)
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
 * Shader quang học AGSL (Android 13+ / API 33+) tạo viền khúc xạ màu nhẹ và vệt sáng specular
 * đặc trưng của Apple Liquid Glass 26 — chạy trực tiếp trên GPU, không cần thư viện ngoài.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal object LiquidGlassShader {
    private const val AGSL_SOURCE = """
        uniform float2 iResolution;
        uniform float iElevated;
        uniform float4 iTint;

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(iResolution, float2(1.0, 1.0));
            float2 edge = min(uv, 1.0 - uv);
            float minEdge = min(edge.x, edge.y);
            float rimMask = 1.0 - smoothstep(0.0, 0.16, minEdge);
            float diag = clamp(1.0 - (uv.x * 0.65 + uv.y * 0.85), 0.0001, 1.0);
            float topGlow = pow(diag, 2.2) * (0.18 + 0.08 * iElevated);
            float3 dispersion = mix(
                float3(0.76, 0.92, 1.0),
                float3(0.95, 0.82, 1.0),
                clamp(uv.x * 0.7 + uv.y * 0.3, 0.0, 1.0)
            );
            float rimWeight = rimMask * (0.18 + 0.07 * iElevated);
            float tintWeight = 0.08 * iTint.a;
            float alpha = clamp(rimWeight + topGlow + tintWeight, 0.0, 0.36);
            float3 col = mix(
                dispersion,
                float3(1.0),
                clamp(topGlow / max(alpha, 0.001), 0.0, 1.0)
            );
            col = mix(col, iTint.rgb, clamp(tintWeight / max(alpha, 0.001), 0.0, 0.5));
            return half4(half3(col * alpha), half(alpha));
        }
    """

    fun createBrush(width: Float, height: Float, elevated: Boolean, tint: Color): ShaderBrush {
        val shader = RuntimeShader(AGSL_SOURCE)
        shader.setFloatUniform("iResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        shader.setFloatUniform("iElevated", if (elevated) 1f else 0f)
        shader.setFloatUniform("iTint", tint.red, tint.green, tint.blue, tint.alpha)
        return ShaderBrush(shader)
    }
}

/**
 * Bề mặt quang học Liquid Glass 26:
 * - Nền bán trong suốt giàu chiều sâu (đảm bảo chữ #F5F5F7 luôn sắc nét)
 * - Lớp khúc xạ AGSL (API 33+) hoặc radial specular catchlight (API 26-32)
 * - Viền quang học 2 lớp (outer chromatic rim + inner top specular highlight)
 */
@Composable
internal fun Modifier.liquidGlass26Surface(
    cornerRadius: Dp,
    elevated: Boolean,
    tint: Color,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val baseGlass = if (elevated) Color(0x9E0B111C) else Color(0x820D1420)
    val outerRim = Brush.linearGradient(
        colors = listOf(
            Color(0xA6FFFFFF),
            Color(0x52A8E4FF),
            Color(0x1CFFFFFF),
            Color(0x4AD4B8FF),
            Color(0x66FFFFFF),
        ),
    )
    val innerRim = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (elevated) 0.34f else 0.24f),
            Color.Transparent,
            Color.White.copy(alpha = if (elevated) 0.14f else 0.09f),
        ),
    )
    val opticalOverlay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Modifier.drawWithCache {
            val brush = LiquidGlassShader.createBrush(size.width, size.height, elevated, tint)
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
            val safeRadius = (maxOf(size.width, size.height) * 0.92f).coerceAtLeast(1f)
            val midColor = if (tint == Color.Transparent) Color.White.copy(alpha = 0.06f) else tint.copy(alpha = 0.14f)
            val topSpecular = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (elevated) 0.22f else 0.16f),
                    midColor,
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.18f, size.height * 0.08f),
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
        .border(1.1.dp, outerRim, shape)
        .border(0.6.dp, innerRim, shape)
}

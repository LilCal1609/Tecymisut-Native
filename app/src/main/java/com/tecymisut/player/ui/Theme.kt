package com.tecymisut.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tecymisut.player.model.UiStyle

val LocalUiStyle = staticCompositionLocalOf { UiStyle.DEFAULT }
val LocalLowSpecMode = staticCompositionLocalOf { false }
val LocalCompactPhone = staticCompositionLocalOf { false }

/**
 * Chuẩn hoá mật độ & cỡ chữ cho đa dòng máy Android:
 * - Máy màn lớn chuẩn như Vivo X300 Pro (~412–430dp rộng, ~915dp cao, fontScale 1.0): giữ nguyên 100% không đổi.
 * - Máy màn nhỏ/hẹp (< 395dp rộng hoặc < 825dp cao) hoặc bật cỡ chữ hệ thống quá to (> 1.12x): bật chế độ gọn
 *   và giới hạn fontScale để thẻ Hồ sơ, Trang chủ & Trình phát không bị kéo dài / tràn chữ.
 */
object ResponsiveUiMetrics {
    data class Result(
        val isCompact: Boolean,
        val effectiveFontScale: Float,
        val densityMultiplier: Float,
    )

    fun compute(screenWidthDp: Int, screenHeightDp: Int, rawFontScale: Float): Result {
        val isCompact = screenWidthDp < 395 || screenHeightDp < 825
        val clampedFont = rawFontScale.coerceIn(0.85f, if (screenWidthDp < 370) 1.06f else 1.12f)
        // Chỉ thu nhẹ tỉ lệ dp trên máy rất hẹp (< 365dp) để giao diện đồng đều mà không làm mờ trên máy lớn
        val densityMult = if (screenWidthDp in 260 until 365) {
            (screenWidthDp / 375f).coerceIn(0.88f, 1.0f)
        } else 1.0f
        return Result(
            isCompact = isCompact,
            effectiveFontScale = clampedFont,
            densityMultiplier = densityMult,
        )
    }
}

object OledColors {
    val Bg = Color(0xFF000000)
    val Surface = Color(0xFF111113)
    val SurfaceElevated = Color(0xFF19191D)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextSecondary = Color(0xFF8E8E93)
    val Accent = Color(0xFF2EE6A6)
    val Divider = Color(0x14FFFFFF)
}

/**
 * Thẻ kính Liquid Glass có độ mờ cân bằng (60%-74%) giúp nhìn rõ màu sắc/chuyển động phía sau
 * nhưng CHỮ LUÔN SẮC NÉT KHÔNG BỊ TRÙNG RỐI, đồng thời cực nhẹ trên máy yếu.
 */
@Composable
fun Modifier.glassSurface(
    cornerRadius: Dp = 20.dp,
    elevated: Boolean = false,
    tint: Color = Color.Transparent,
    showBorderInDefault: Boolean = true,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val uiStyle = LocalUiStyle.current
    val lowSpec = LocalLowSpecMode.current
    if (uiStyle.isLiquid26() && !lowSpec) {
        return this.liquidGlass26Surface(cornerRadius = cornerRadius, elevated = elevated, tint = tint)
    }
    if (uiStyle.isMotionPro() && !lowSpec) {
        val mpBase = if (elevated) Color(0xB80E141E) else Color(0x94111824)
        val mpSheen = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (elevated) 0.16f else 0.11f),
                (if (tint == Color.Transparent) OledColors.Accent else tint).copy(alpha = if (elevated) 0.16f else 0.10f),
                Color.White.copy(alpha = 0.03f),
            ),
        )
        val mpRim = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (elevated) 0.38f else 0.26f),
                (if (tint == Color.Transparent) OledColors.Accent else tint).copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.10f),
            ),
        )
        return this
            .clip(shape)
            .background(mpBase)
            .background(mpSheen)
            .border(1.dp, mpRim, shape)
    }
    return if (uiStyle.isAnyGlass()) {
        val frostedBase = if (elevated) Color(0xBD0D0D10) else Color(0x9C101014)
        val glassSheen = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (elevated) 0.14f else 0.10f),
                Color.White.copy(alpha = 0.04f),
                Color.White.copy(alpha = 0.01f),
            )
        )
        val glassRim = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (elevated) 0.38f else 0.28f),
                Color.White.copy(alpha = 0.07f),
                Color.White.copy(alpha = if (elevated) 0.18f else 0.12f),
            )
        )
        this
            .clip(shape)
            .background(frostedBase)
            .background(glassSheen)
            .border(1.dp, glassRim, shape)
    } else {
        val base = if (elevated) OledColors.SurfaceElevated else OledColors.Surface
        this
            .clip(shape)
            .background(base)
            .let { m -> if (showBorderInDefault) m.border(1.dp, OledColors.Divider, shape) else m }
    }
}

private val OledScheme = darkColorScheme(
    primary = OledColors.Accent,
    onPrimary = Color.Black,
    background = OledColors.Bg,
    onBackground = OledColors.TextPrimary,
    surface = OledColors.Surface,
    onSurface = OledColors.TextPrimary,
    surfaceVariant = OledColors.SurfaceElevated,
    onSurfaceVariant = OledColors.TextSecondary,
)

@Composable
fun TecymisutTheme(content: @Composable () -> Unit) {
    val cfg = LocalConfiguration.current
    val baseDensity = LocalDensity.current
    val metrics = ResponsiveUiMetrics.compute(
        screenWidthDp = cfg.screenWidthDp,
        screenHeightDp = cfg.screenHeightDp,
        rawFontScale = baseDensity.fontScale,
    )
    val adaptedDensity = Density(
        density = baseDensity.density * metrics.densityMultiplier,
        fontScale = metrics.effectiveFontScale,
    )
    CompositionLocalProvider(
        LocalDensity provides adaptedDensity,
        LocalCompactPhone provides metrics.isCompact,
    ) {
        MaterialTheme(
            colorScheme = OledScheme,
            content = content,
        )
    }
}

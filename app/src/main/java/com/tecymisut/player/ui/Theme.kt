package com.tecymisut.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tecymisut.player.model.UiStyle

val LocalUiStyle = staticCompositionLocalOf { UiStyle.DEFAULT }

object OledColors {
    val Bg = Color(0xFF000000)
    val Surface = Color(0xFF101014)
    val SurfaceElevated = Color(0xFF1A1A22)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFA0A0AC)
    val Accent = Color(0xFF2EE6A6)
    val Divider = Color(0x18FFFFFF)
}

/**
 * Thẻ kính trong suốt thật (nhìn xuyên rõ nền & nội dung cuộn phía sau ở 120fps):
 * - Nền siêu mỏng 18%-28% để thấy rõ lớp dưới
 * - Dải phản chiếu ánh sáng chéo + viền bắt sáng trên/dưới kiểu Apple Liquid Glass
 */
@Composable
fun Modifier.glassSurface(
    cornerRadius: Dp = 20.dp,
    elevated: Boolean = false,
    tint: Color = Color.Transparent,
    showBorderInDefault: Boolean = true,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return if (LocalUiStyle.current == UiStyle.LIQUID_GLASS) {
        val sheerBase = if (elevated) Color(0x420A1018) else Color(0x2E0B111A)
        val glassSheen = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (elevated) 0.22f else 0.16f),
                tint.copy(alpha = if (tint == Color.Transparent) 0.05f else 0.14f),
                Color.White.copy(alpha = 0.03f),
            )
        )
        val glassRim = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (elevated) 0.50f else 0.36f),
                Color.White.copy(alpha = 0.09f),
                Color.White.copy(alpha = if (elevated) 0.26f else 0.18f),
            )
        )
        this
            .clip(shape)
            .background(sheerBase)
            .background(glassSheen)
            .border(1.1.dp, glassRim, shape)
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
    MaterialTheme(
        colorScheme = OledScheme,
        content = content,
    )
}

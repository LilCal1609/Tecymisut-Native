package com.tecymisut.player.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object OledColors {
    val Bg = Color(0xFF000000)
    val Surface = Color(0xFF101014)
    val SurfaceElevated = Color(0xFF1A1A22)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFA0A0AC)
    val Accent = Color(0xFF2EE6A6)
    val Divider = Color(0x18FFFFFF)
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

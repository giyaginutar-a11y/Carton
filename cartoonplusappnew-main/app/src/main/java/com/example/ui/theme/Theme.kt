package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CinemoonDarkColorScheme = darkColorScheme(
    primary = CinemoonRed,
    onPrimary = Color.White,
    primaryContainer = CinemoonDarkRed,
    onPrimaryContainer = Color.White,
    secondary = CinemoonGold,
    onSecondary = Color.Black,
    background = CinemoonDarkBg,
    onBackground = CinemoonTextPrimary,
    surface = CinemoonSurface,
    onSurface = CinemoonTextPrimary,
    surfaceVariant = CinemoonSurfaceVariant,
    onSurfaceVariant = CinemoonTextSecondary,
    outline = CinemoonBorder
)

@Composable
fun CinemoonTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CinemoonDarkColorScheme,
        typography = Typography,
        content = content
    )
}

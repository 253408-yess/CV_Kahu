package com.upchiapas.kahu.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val KahuColorScheme = lightColorScheme(
    primary = KahuTerracotta,
    onPrimary = KahuWhite,
    primaryContainer = KahuSand,
    onPrimaryContainer = KahuDarkCoffee,
    secondary = KahuTerracottaDark,
    onSecondary = KahuWhite,
    background = KahuCream,
    onBackground = KahuDarkCoffee,
    surface = KahuCream,
    onSurface = KahuDarkCoffee,
    surfaceVariant = KahuSand,
    onSurfaceVariant = KahuMutedText,
    outline = KahuBorder,
    error = KahuRed,
    onError = KahuWhite
)

@Composable
fun KahuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KahuColorScheme,
        typography = Typography,
        content = content
    )
}

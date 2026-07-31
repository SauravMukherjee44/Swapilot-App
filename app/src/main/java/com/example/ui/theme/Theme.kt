package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SwaPilotColorScheme = darkColorScheme(
    primary = SwaAcidLime,
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF1F2B0E),
    onPrimaryContainer = SwaAcidLime,
    secondary = SwaAcidLimeDim,
    onSecondary = Color(0xFF000000),
    secondaryContainer = SwaSurfaceVariant,
    onSecondaryContainer = SwaWarmOffWhite,
    tertiary = SwaInfoCyan,
    onTertiary = Color(0xFF000000),
    background = SwaBackground,
    onBackground = SwaWarmOffWhite,
    surface = SwaSurface,
    onSurface = SwaWarmOffWhite,
    surfaceVariant = SwaSurfaceVariant,
    onSurfaceVariant = SwaMutedText,
    outline = SwaCardBorder,
    outlineVariant = Color(0xFF1A221D),
    error = SwaErrorRed,
    onError = Color(0xFF000000)
)

@Composable
fun SwaPilotTheme(
    darkTheme: Boolean = true, // Primary dark theme
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SwaPilotColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    SwaPilotTheme(darkTheme = true, content = content)
}


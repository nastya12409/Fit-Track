package com.example.fitnesstracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Макети мають лише світлу палітру, тому тема одна
private val LightColorScheme = lightColorScheme(
    primary = FitColors.Primary,
    onPrimary = FitColors.Surface,
    primaryContainer = FitColors.PrimaryContainer,
    onPrimaryContainer = FitColors.Primary,
    secondary = FitColors.Primary,
    onSecondary = FitColors.Surface,
    secondaryContainer = FitColors.PrimaryContainer,
    onSecondaryContainer = FitColors.Primary,
    background = FitColors.Background,
    onBackground = FitColors.OnSurface,
    surface = FitColors.Surface,
    onSurface = FitColors.OnSurface,
    surfaceVariant = FitColors.SurfaceMuted,
    onSurfaceVariant = FitColors.OnSurfaceVariant,
    surfaceTint = FitColors.Surface,
    surfaceContainerLowest = FitColors.Surface,
    surfaceContainerLow = FitColors.Surface,
    surfaceContainer = FitColors.Surface,
    surfaceContainerHigh = FitColors.Surface,
    surfaceContainerHighest = FitColors.SurfaceMuted,
    // M3 малює рамки полів кольором outline
    outline = FitColors.OutlineStrong,
    outlineVariant = FitColors.Outline,
    scrim = FitColors.Scrim,
    error = FitColors.Error,
    errorContainer = FitColors.ErrorContainer,
    onErrorContainer = FitColors.OnErrorContainer
)

@Composable
fun MyApplicationTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

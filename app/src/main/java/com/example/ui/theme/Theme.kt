package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EchoDarkColorScheme = darkColorScheme(
    primary = PlayerCyan,
    onPrimary = DarkSlateBg,
    primaryContainer = ElevatedSlateCard,
    onPrimaryContainer = PlayerCyan,
    secondary = PlateAmber,
    onSecondary = DarkSlateBg,
    secondaryContainer = ElevatedSlateCard,
    onSecondaryContainer = PlateAmber,
    tertiary = GoalEmerald,
    onTertiary = DarkSlateBg,
    background = DarkSlateBg,
    onBackground = TextPrimary,
    surface = DeepSlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSlateCard,
    onSurfaceVariant = TextSecondary,
    error = ParadoxCrimson,
    onError = TextPrimary
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EchoDarkColorScheme,
        typography = Typography,
        content = content
    )
}

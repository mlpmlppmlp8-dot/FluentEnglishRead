package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LexiDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color(0xFF002026),
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = Color(0xFFA5F3FC),
    secondary = SolarAmber,
    onSecondary = Color(0xFF2B1D00),
    secondaryContainer = DeepAmberContainer,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = ElectricLime,
    onTertiary = Color(0xFF142400),
    tertiaryContainer = DeepLimeContainer,
    onTertiaryContainer = Color(0xFFD9F99D),
    error = NeonCoral,
    onError = Color(0xFF3B0615),
    errorContainer = DeepCoralContainer,
    onErrorContainer = Color(0xFFFECDD3),
    background = MidnightObsidian,
    onBackground = IceWhite,
    surface = DeepSlate,
    onSurface = IceWhite,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = SoftSteel,
    outline = GlassBorder,
    outlineVariant = Color(0xFF1E293B)
)

@Composable
fun LexiPulseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LexiDarkColorScheme,
        typography = LexiTypography,
        content = content
    )
}

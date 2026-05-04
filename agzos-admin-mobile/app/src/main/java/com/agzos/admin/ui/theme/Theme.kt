package com.agzos.admin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PurplePrimary,
    onPrimary = TextOnPurple,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = PurpleLight,
    secondary = PurpleLight,
    onSecondary = TextOnPurple,
    secondaryContainer = PurpleAlpha20,
    onSecondaryContainer = PurpleLight,
    tertiary = StatBlue,
    onTertiary = Color.White,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondary,
    outline = BorderColor,
    outlineVariant = BorderColor,
    error = RedError,
    onError = Color.White,
    errorContainer = RedContainer,
    onErrorContainer = Color(0xFFFFCDD2),
    scrim = Color(0x80000000),
    inverseSurface = Color(0xFFE2E8F0),
    inverseOnSurface = SurfaceDark,
    inversePrimary = PurpleDark,
)

@Composable
fun AgzosAdminTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = AgzosTypography,
        content = content
    )
}

package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioDarkColorScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = StudioBg,
    primaryContainer = CyanMuted,
    onPrimaryContainer = CyanAccent,
    secondary = VioletAccent,
    onSecondary = StudioBg,
    secondaryContainer = VioletMuted,
    onSecondaryContainer = VioletAccent,
    tertiary = CoralAccent,
    onTertiary = StudioBg,
    background = StudioBg,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerHigh = StudioSurfaceElevated,
    surfaceContainerHighest = StudioSurfaceHighest,
    outline = StudioBorder,
    error = RedDanger,
    onError = StudioBg,
)

private val StudioLightColorScheme = lightColorScheme(
    primary = ColorTokens.PrimaryDarkTeal,
    onPrimary = LightSurface,
    secondary = VioletAccent,
    onSecondary = LightSurface,
    tertiary = CoralAccent,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
)

private object ColorTokens {
    val PrimaryDarkTeal = androidx.compose.ui.graphics.Color(0xFF0D9488)
}

val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PixmaStudioTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) StudioDarkColorScheme else StudioLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = StudioShapes,
        content = content,
    )
}

package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = AccentTealLight,
    onPrimary = Color.White,
    primaryContainer = MintSoft,
    onPrimaryContainer = ForestDeep,
    secondary = ForestElevated,
    onSecondary = Color.White,
    secondaryContainer = RecessedSoft,
    onSecondaryContainer = ForestHeading,
    tertiary = AccentFreshLight,
    onTertiary = Color.White,
    background = CanvasLight,
    onBackground = ForestDeep,
    surface = SurfaceWhite,
    onSurface = ForestDeep,
    surfaceVariant = RecessedLight,
    onSurfaceVariant = TextMutedLight,
    outline = BorderLight,
    error = StatusFaultTextLight,
    onError = Color.White,
    errorContainer = StatusFaultBgLight,
    onErrorContainer = StopButtonText,
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentTealDark,
    onPrimary = ForestDarkest,
    primaryContainer = ForestElevated,
    onPrimaryContainer = MintSoft,
    secondary = AccentSageDark,
    onSecondary = ForestDarkest,
    secondaryContainer = ForestNightRecessed,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = AccentFreshDark,
    onTertiary = ForestDarkest,
    background = ForestNightCanvas,
    onBackground = TextPrimaryDark,
    surface = ForestNightCard,
    onSurface = TextPrimaryDark,
    surfaceVariant = ForestNightRecessed,
    onSurfaceVariant = TextMutedDark,
    outline = ForestNightBorder,
    error = StatusFaultTextDark,
    onError = ForestDarkest,
    errorContainer = StatusFaultBgDark,
    onErrorContainer = StatusFaultTextDark,
)

val CocoflowShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CocoflowTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val extendedColors = if (darkTheme) DarkCocoflowColors else LightCocoflowColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalCocoflowColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CocoflowTypography,
            shapes = CocoflowShapes,
            content = content,
        )
    }
}

object CocoflowThemeTokens {
    val colors: CocoflowColors
        @Composable
        get() = LocalCocoflowColors.current
}

package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = FieldGreen,
    onPrimary = Color.White,
    primaryContainer = MeadowSage,
    onPrimaryContainer = FieldGreenDark,
    secondary = HarvestGold,
    onSecondary = Color.White,
    secondaryContainer = ChaffContainer,
    onSecondaryContainer = OnChaffContainer,
    tertiary = TerracottaFiber,
    onTertiary = Color.White,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracottaContainer,
    background = ParchmentBg,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceWarmAlt,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = Color(0xFFFDFBF6),
    surfaceContainer = SurfaceWarmAlt,
    surfaceContainerHigh = Color(0xFFECE6D8),
    outline = SurfaceBorder,
    outlineVariant = Color(0xFFEBE5D6),
    error = StatusLow,
    onError = Color.White,
    errorContainer = StatusLowBg,
    onErrorContainer = StatusLow,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkFieldGreen,
    onPrimary = FieldGreenDark,
    primaryContainer = DarkFieldContainer,
    onPrimaryContainer = MeadowSage,
    secondary = DarkGold,
    onSecondary = OnChaffContainer,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = ChaffContainer,
    tertiary = DarkTerracotta,
    onTertiary = OnTerracottaContainer,
    tertiaryContainer = DarkTerracottaContainer,
    onTertiaryContainer = TerracottaContainer,
    background = DarkForestBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceAlt,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = Color(0xFF0C120D),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceAlt,
    surfaceContainerHigh = Color(0xFF28342A),
    outline = DarkBorder,
    outlineVariant = Color(0xFF283329),
    error = Color(0xFFF29B92),
    onError = Color(0xFF5A160E),
    errorContainer = Color(0xFF4D1A15),
    onErrorContainer = Color(0xFFFBD5D1),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MizanAlAlafTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}

package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KingLightColorScheme = lightColorScheme(
    primary = BlueBright,
    onPrimary = Color.White,
    primaryContainer = BlueContainerLight,
    onPrimaryContainer = BlueOnContainerLight,
    secondary = NavyPrimary,
    onSecondary = Color.White,
    secondaryContainer = IceVariantLight,
    onSecondaryContainer = NavyPrimary,
    tertiary = StatusGreen,
    onTertiary = Color.White,
    tertiaryContainer = StatusGreenContainerLight,
    onTertiaryContainer = Color(0xFF063D20),
    background = IceBackgroundLight,
    onBackground = NavyDeep,
    surface = IceSurfaceLight,
    onSurface = NavyDeep,
    surfaceVariant = IceVariantLight,
    onSurfaceVariant = SlateTextMutedLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FBFF),
    surfaceContainer = IceVariantLight,
    surfaceContainerHigh = Color(0xFFDEE8F7),
    surfaceContainerHighest = Color(0xFFD2E0F5),
    outline = SlateOutlineLight,
    outlineVariant = Color(0xFFE0E9F5),
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerContainerLight,
    onErrorContainer = Color(0xFF6B0000),
)

private val KingDarkColorScheme = darkColorScheme(
    primary = BlueElectric,
    onPrimary = Color(0xFF002152),
    primaryContainer = BlueContainerDark,
    onPrimaryContainer = BlueOnContainerDark,
    secondary = BlueSky,
    onSecondary = NavyDeep,
    secondaryContainer = NavyCardDark,
    onSecondaryContainer = Color(0xFFD9E8FF),
    tertiary = StatusGreenOnDark,
    onTertiary = Color(0xFF00391B),
    tertiaryContainer = StatusGreenContainerDark,
    onTertiaryContainer = StatusGreenOnDark,
    background = DarkBackground,
    onBackground = Color(0xFFEAF2FF),
    surface = NavyPrimary,
    onSurface = Color(0xFFEAF2FF),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = SlateTextMutedDark,
    surfaceContainerLowest = NavyDeep,
    surfaceContainerLow = NavyPrimary,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavyCardDark,
    surfaceContainerHighest = Color(0xFF1A3766),
    outline = NavyOutlineDark,
    outlineVariant = Color(0xFF1B3660),
    error = DangerOnDark,
    onError = Color(0xFF560000),
    errorContainer = DangerContainerDark,
    onErrorContainer = DangerOnDark,
)

val KingShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun KingComputerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // Intentionally lock to King Computer's signature deep navy + bright blue brand palette
    val colorScheme = if (darkTheme) KingDarkColorScheme else KingLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = KingShapes,
        content = content,
    )
}

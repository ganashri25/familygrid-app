package com.familygrid.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val FamilygridDarkColorScheme = darkColorScheme(
    primary = SoftLavender,
    onPrimary = RoyalPlum,
    primaryContainer = PlumContainerDark,
    onPrimaryContainer = CreamWhite,
    secondary = CoralPeach,
    onSecondary = RoyalPlum,
    secondaryContainer = Color(0xFF5E3939),
    onSecondaryContainer = CreamWhite,
    tertiary = SageGreen,
    onTertiary = RoyalPlum,
    tertiaryContainer = Color(0xFF394A36),
    onTertiaryContainer = CreamWhite,
    background = RoyalPlum,
    onBackground = CreamWhite,
    surface = RoyalPlum,
    onSurface = CreamWhite,
    surfaceVariant = PlumElevated,
    onSurfaceVariant = SoftLavender,
    surfaceContainerLowest = RoyalPlum,
    surfaceContainerLow = Color(0xFF3D2746),
    surfaceContainer = PlumElevated,
    surfaceContainerHigh = PlumContainerDark,
    surfaceContainerHighest = Color(0xFF5A3D68),
    outline = OutlineDark,
    outlineVariant = PlumContainerDark
)

private val FamilygridLightColorScheme = lightColorScheme(
    primary = RoyalPlum,
    onPrimary = CreamWhite,
    primaryContainer = SoftLavender,
    onPrimaryContainer = RoyalPlum,
    secondary = CoralPeach,
    onSecondary = RoyalPlum,
    secondaryContainer = PeachTint,
    onSecondaryContainer = RoyalPlum,
    tertiary = SageGreen,
    onTertiary = RoyalPlum,
    tertiaryContainer = SageTint,
    onTertiaryContainer = RoyalPlum,
    background = CreamWhite,
    onBackground = RoyalPlum,
    surface = CreamWhite,
    onSurface = RoyalPlum,
    surfaceVariant = CreamCard,
    onSurfaceVariant = PlumMuted,
    surfaceContainerLowest = CreamWhite,
    surfaceContainerLow = Color(0xFFFBF3EB),
    surfaceContainer = CreamCard,
    surfaceContainerHigh = CreamSurfaceHigh,
    surfaceContainerHighest = LavenderTint,
    outline = SoftLavender,
    outlineVariant = LavenderTint
)

private val FamilygridShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

/**
 * Custom Material 3 theme for Familygrid built around
 * Royal Plum (#35213D), Soft Lavender (#B8A1D9), Coral Peach (#F28C7B),
 * Cream White (#FFF8F0), and Sage Green (#A8C3A0).
 *
 * Dynamic color is disabled by default so the brand palette is always applied.
 */
@Composable
fun FamilygridTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        FamilygridDarkColorScheme
    } else {
        FamilygridLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = FamilygridShapes,
        content = content
    )
}

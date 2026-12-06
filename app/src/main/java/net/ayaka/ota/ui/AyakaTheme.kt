/*
 * SPDX-FileCopyrightText: 2026 AyakaUI
 * SPDX-License-Identifier: Apache-2.0
 */

package net.ayaka.ota.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkBackground = Color(0xFF0A0B10)
private val DarkSurface = Color(0xFF101118)
private val DarkSurfaceContainer = Color(0xFF171820)
private val DarkSurfaceContainerHigh = Color(0xFF1E1F29)
private val DarkSurfaceContainerHighest = Color(0xFF262733)

private val AyakaPrimary = Color(0xFFC79BFF)
private val AyakaPrimaryContainer = Color(0xFF4A3A8C)
private val AyakaOnPrimary = Color(0xFF1A0A33)

private val DarkOnSurface = Color(0xFFE8EAFF)
private val DarkOnSurfaceVariant = Color(0xFFB0B3C8)
private val DarkOutline = Color(0xFF2A2B38)
private val DarkOutlineVariant = Color(0xFF1F202C)
private val DarkScrim = Color(0x80000000)

private val AyakaError = Color(0xFFFF5C8A)
private val AyakaOnError = Color(0xFF000000)

private val AyakaDarkScheme = ColorScheme(
    primary = AyakaPrimary,
    onPrimary = AyakaOnPrimary,
    primaryContainer = AyakaPrimaryContainer,
    onPrimaryContainer = DarkOnSurface,
    secondary = AyakaPrimary,
    onSecondary = AyakaOnPrimary,
    secondaryContainer = AyakaPrimaryContainer,
    onSecondaryContainer = DarkOnSurface,
    tertiary = AyakaPrimary,
    onTertiary = AyakaOnPrimary,
    tertiaryContainer = AyakaPrimaryContainer,
    onTertiaryContainer = DarkOnSurface,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceTint = AyakaPrimary,
    inverseSurface = DarkOnSurface,
    inverseOnSurface = DarkSurface,
    error = AyakaError,
    onError = AyakaOnError,
    errorContainer = AyakaPrimaryContainer,
    onErrorContainer = AyakaOnPrimary,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    scrim = DarkScrim,
    surfaceBright = DarkSurfaceContainerHigh,
    surfaceDim = DarkSurfaceContainer,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    surfaceContainerLow = DarkSurface,
    surfaceContainerLowest = DarkBackground,
    inversePrimary = AyakaOnPrimary,
)

private val AyakaTypography = Typography(
    displayLarge = TextStyle(fontSize = 57.sp, fontWeight = FontWeight.Normal),
    displayMedium = TextStyle(fontSize = 45.sp, fontWeight = FontWeight.Normal),
    displaySmall = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Medium),
    headlineLarge = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Normal),
    headlineMedium = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Normal),
    headlineSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Normal),
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Normal),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium),
)

private val AyakaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(28.dp),
)

@Composable
fun AyakaUiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AyakaDarkScheme,
        typography = AyakaTypography,
        shapes = AyakaShapes,
        content = content,
    )
}

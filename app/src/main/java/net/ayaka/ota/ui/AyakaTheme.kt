/*
 * SPDX-FileCopyrightText: 2026 AyakaUI
 * SPDX-License-Identifier: Apache-2.0
 */

package net.ayaka.ota.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AyakaUiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFD0A6FF),
            onPrimary = Color(0xFF27113D),
            primaryContainer = Color(0xFF50366F),
            onPrimaryContainer = Color(0xFFF0DFFF),
            secondary = Color(0xFFCBB8E8),
            onSecondary = Color(0xFF302442),
            secondaryContainer = Color(0xFF443653),
            onSecondaryContainer = Color(0xFFEADDFB),
            background = Color(0xFF0D0B12),
            onBackground = Color(0xFFEAE4F0),
            surface = Color(0xFF121018),
            onSurface = Color(0xFFEAE4F0),
            surfaceVariant = Color(0xFF292432),
            onSurfaceVariant = Color(0xFFC9BDD5),
            surfaceContainerLowest = Color(0xFF0A080F),
            surfaceContainerLow = Color(0xFF17141E),
            surfaceContainer = Color(0xFF1B1723),
            surfaceContainerHigh = Color(0xFF24202D),
            surfaceContainerHighest = Color(0xFF302A3A),
            outline = Color(0xFF8E829B),
            outlineVariant = Color(0xFF494151),
        ),
        typography = Typography(
            displayLarge = TextStyle(fontSize = 57.sp),
            displayMedium = TextStyle(fontSize = 45.sp),
            displaySmall = TextStyle(fontSize = 36.sp),
            headlineLarge = TextStyle(fontSize = 32.sp),
            headlineMedium = TextStyle(fontSize = 28.sp),
            headlineSmall = TextStyle(fontSize = 24.sp),
            titleLarge = TextStyle(fontSize = 22.sp),
            titleMedium = TextStyle(fontSize = 16.sp),
            titleSmall = TextStyle(fontSize = 14.sp),
            bodyLarge = TextStyle(fontSize = 16.sp),
            bodyMedium = TextStyle(fontSize = 14.sp),
            bodySmall = TextStyle(fontSize = 12.sp),
            labelLarge = TextStyle(fontSize = 14.sp),
            labelMedium = TextStyle(fontSize = 12.sp),
            labelSmall = TextStyle(fontSize = 11.sp),
        ),
        shapes = Shapes(
            small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(28.dp),
        ),
        content = content,
    )
}
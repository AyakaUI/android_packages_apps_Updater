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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AyakaUiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = Color(0xFFC79BFF),
            onPrimary = Color(0xFF1A0A33),
            primaryContainer = Color(0xFF4A3A8C),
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
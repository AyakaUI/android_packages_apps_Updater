/*
 * SPDX-FileCopyrightText: 2026 AyakaUI
 * SPDX-License-Identifier: Apache-2.0
 */

package net.ayaka.ota.ui

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

@Composable
fun AyakaUiTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val fallbackColorScheme = darkColorScheme(
        primary = Color(0xFFAACBFF),
        onPrimary = Color(0xFF102F52),
        primaryContainer = Color(0xFF29496D),
        onPrimaryContainer = Color(0xFFD7E6FF),
        secondary = Color(0xFFB8C8DC),
        onSecondary = Color(0xFF243447),
        secondaryContainer = Color(0xFF394B60),
        onSecondaryContainer = Color(0xFFDCE6F3),
        background = Color(0xFF0B1018),
        onBackground = Color(0xFFE2E8F0),
        surface = Color(0xFF101722),
        onSurface = Color(0xFFE2E8F0),
        surfaceVariant = Color(0xFF263241),
        onSurfaceVariant = Color(0xFFB8C4D3),
        surfaceContainerLowest = Color(0xFF080D14),
        surfaceContainerLow = Color(0xFF141D29),
        surfaceContainer = Color(0xFF192331),
        surfaceContainerHigh = Color(0xFF202D3D),
        surfaceContainerHighest = Color(0xFF2A394B),
        outline = Color(0xFF8292A5),
        outlineVariant = Color(0xFF3F4D5E),
    )
    val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(context)
    } else {
        fallbackColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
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

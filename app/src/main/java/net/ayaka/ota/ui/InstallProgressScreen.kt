@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

/*
 * SPDX-FileCopyrightText: 2026 AyakaUI
 * SPDX-License-Identifier: Apache-2.0
 */

package net.ayaka.ota.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.ayaka.ota.R
import net.ayaka.ota.updates.state.ProgressState
import net.ayaka.ota.updates.state.UpdateItemState

@Composable
fun InstallProgressScreen(
    item: UpdateItemState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(38.dp))

        InstallUpdateIcon(
            modifier = Modifier.size(width = 92.dp, height = 112.dp),
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = stringResource(R.string.ayaka_installing_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.ayaka_installing_description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(34.dp))

        when (val progress = item.progress) {
            is ProgressState.Determinate -> {
                LinearWavyProgressIndicator(
                    progress = { (progress.percent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
                val percent = progress.percent.toInt().coerceIn(0, 100)
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            ProgressState.Indeterminate, null -> {
                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }

        Text(
            text = item.status.ifBlank {
                stringResource(R.string.ayaka_installing_status)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp),
        )

        Spacer(modifier = Modifier.height(38.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ayakaui_icon),
                        contentDescription = stringResource(R.string.brand_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(20.dp)),
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(R.string.brand_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val version = item.buildVersion
                                .removePrefix(stringResource(R.string.brand_name))
                                .trim()
                                .removePrefix("v")

                            Text(
                                text = "v$version",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )

                            if (item.androidUpdateInfo.isNotBlank()) {
                                Text(
                                    text = "• ${item.androidUpdateInfo}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            InstallNewUpdateBadge()
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp),
                ) {}

                Text(
                    text = item.buildDate,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun InstallUpdateIcon(
    modifier: Modifier = Modifier,
) {
    val iconColor = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier) {
        val strokeWidth = 5.dp.toPx()
        val left = size.width * 0.12f
        val top = size.height * 0.03f
        val phoneWidth = size.width * 0.76f
        val phoneHeight = size.height * 0.94f
        val corner = CornerRadius(10.dp.toPx(), 10.dp.toPx())

        drawRoundRect(
            color = iconColor,
            topLeft = Offset(left, top),
            size = Size(phoneWidth, phoneHeight),
            cornerRadius = corner,
            style = Stroke(width = strokeWidth),
        )

        drawLine(
            color = iconColor,
            start = Offset(left + strokeWidth * 1.5f, top + phoneHeight * 0.16f),
            end = Offset(left + phoneWidth - strokeWidth * 1.5f, top + phoneHeight * 0.16f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )

        drawLine(
            color = iconColor,
            start = Offset(left + strokeWidth * 1.5f, top + phoneHeight * 0.84f),
            end = Offset(left + phoneWidth - strokeWidth * 1.5f, top + phoneHeight * 0.84f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )

        val centerX = size.width / 2f
        val arrowTop = top + phoneHeight * 0.34f
        val arrowBottom = top + phoneHeight * 0.63f

        drawLine(
            color = iconColor,
            start = Offset(centerX, arrowTop),
            end = Offset(centerX, arrowBottom),
            strokeWidth = strokeWidth * 1.5f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = iconColor,
            start = Offset(centerX - phoneWidth * 0.19f, arrowBottom - phoneHeight * 0.16f),
            end = Offset(centerX, arrowBottom),
            strokeWidth = strokeWidth * 1.5f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = iconColor,
            start = Offset(centerX + phoneWidth * 0.19f, arrowBottom - phoneHeight * 0.16f),
            end = Offset(centerX, arrowBottom),
            strokeWidth = strokeWidth * 1.5f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun InstallNewUpdateBadge() {
    Text(
        text = stringResource(R.string.update_new),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .background(
                MaterialTheme.colorScheme.primaryContainer,
                RoundedCornerShape(50),
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

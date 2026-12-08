/*
 * SPDX-FileCopyrightText: 2026 AyakaUI
 * SPDX-License-Identifier: Apache-2.0
 */

package net.ayaka.ota.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.ayaka.ota.R
import net.ayaka.ota.data.ChangelogState
import net.ayaka.ota.updates.state.ProgressState
import net.ayaka.ota.updates.state.UpdateItemState

private val DownloadBackground = Color(0xFF160F22)
private val DownloadAccent = Color(0xFFC78BFF)
private val DownloadCard = Color(0xFF30243F).copy(alpha = 0.78f)

@Composable
fun DownloadProgressScreen(
    item: UpdateItemState,
    changelogState: ChangelogState,
    modifier: Modifier = Modifier,
) {
    val determinate = item.progress as? ProgressState.Determinate
    val percent = determinate?.percent?.toInt()?.coerceIn(0, 100) ?: 0

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DownloadBackground),
    ) {
        Image(
            painter = painterResource(R.drawable.ayakaui_download_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .width(250.dp)
                .height(440.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(460.dp)
                .background(
                    Brush.horizontalGradient(
                        0f to DownloadBackground,
                        0.28f to DownloadBackground.copy(alpha = 0.92f),
                        0.72f to DownloadBackground.copy(alpha = 0.28f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.58f to DownloadBackground.copy(alpha = 0.24f),
                        1f to DownloadBackground,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(166.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ayakaui_icon),
                    contentDescription = stringResource(R.string.brand_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(20.dp)),
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = "AyakaUI",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Updater",
                        color = DownloadAccent,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(Modifier.height(54.dp))
            Text(
                text = "Downloading\\nupdate...",
                color = Color(0xFFF7F0FF),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 40.sp,
                    lineHeight = 48.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Please keep this app open until\\nthe download is complete.",
                color = Color(0xFFD2C5DF),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 17.sp,
                    lineHeight = 23.sp,
                ),
            )

            Spacer(Modifier.height(38.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = DownloadCard,
                shape = RoundedCornerShape(30.dp),
                tonalElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DownloadProgressRing(
                        progress = if (item.progress is ProgressState.Determinate) {
                            percent / 100f
                        } else null,
                        modifier = Modifier.size(112.dp),
                    )
                    Spacer(Modifier.width(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (item.progress is ProgressState.Determinate) "$percent%" else "...",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        val sizeAndEta = listOfNotNull(
                            determinate?.downloadedSize?.takeIf(String::isNotBlank),
                            determinate?.eta?.takeIf(String::isNotBlank)?.let { "~ $it left" },
                        ).joinToString(" • ")
                        Text(
                            text = sizeAndEta,
                            color = Color(0xFFD0C3DC),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Spacer(Modifier.height(18.dp))
                        LinearProgressIndicator(
                            progress = { (percent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = DownloadAccent,
                            trackColor = Color(0xFF49365F),
                            strokeCap = StrokeCap.Round,
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = DownloadCard,
                shape = RoundedCornerShape(30.dp),
                tonalElevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("✦", color = DownloadAccent, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.width(18.dp))
                        Text(
                            text = item.buildVersion,
                            color = Color(0xFFF7F0FF),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("▣", color = DownloadAccent, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(22.dp))
                        Text(
                            text = item.buildDate,
                            color = Color(0xFFD0C3DC),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(1.dp),
                        color = Color(0xFF59466D),
                    ) {}
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚑", color = DownloadAccent, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(18.dp))
                        Text(
                            text = "What's new?",
                            color = DownloadAccent,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    when (changelogState) {
                        ChangelogState.Idle, ChangelogState.Loading -> Text(
                            text = stringResource(R.string.changelog_loading),
                            color = Color(0xFFD0C3DC),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        ChangelogState.Error -> Text(
                            text = stringResource(R.string.changelog_error),
                            color = Color(0xFFD0C3DC),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        is ChangelogState.Loaded -> MarkdownText(
                            markdown = changelogState.markdown,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DownloadProgressRing(
    progress: Float?,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 12.dp.toPx()
            val inset = stroke / 2f
            val arcSize = androidx.compose.ui.geometry.Size(
                size.width - stroke,
                size.height - stroke,
            )
            drawArc(
                color = Color(0xFF58436F),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (progress != null) {
                drawArc(
                    color = DownloadAccent,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = "↓",
            color = DownloadAccent,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Medium,
        )
    }
}

/*
 * SPDX-FileCopyrightText: 2026 AyakaUI
 * SPDX-License-Identifier: Apache-2.0
 */

package net.ayaka.ota.ui.changelog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import net.ayaka.ota.R
import net.ayaka.ota.data.ChangelogState
import net.ayaka.ota.ui.MarkdownText

private val CardPadding = 16.dp
private val ItemSpacing = 12.dp
private val IconSize = 20.dp

@Composable
fun ChangelogCard(
    changelogState: ChangelogState,
    onRetry: () -> Unit,
    onOpenRepository: () -> Unit,
    modifier: Modifier = Modifier,
    buildTimestampSeconds: Long? = null,
) {
    var expanded by remember { mutableStateOf(true) }
    var olderExpanded by remember { mutableStateOf(false) }
    var latestExpanded by remember { mutableStateOf(false) }

    val parsedEntries = when (val state = changelogState) {
        is ChangelogState.Loaded -> ChangelogParser.parse(state.markdown)
        else -> emptyList()
    }
    val entries = if (buildTimestampSeconds != null) {
        val buildDate = java.time.Instant.ofEpochSecond(buildTimestampSeconds)
            .atZone(java.time.ZoneOffset.UTC)
            .toLocalDate()
        parsedEntries.filter { entry ->
            entry.dateMillis > 0L &&
                java.time.Instant.ofEpochMilli(entry.dateMillis)
                    .atZone(java.time.ZoneOffset.UTC)
                    .toLocalDate() == buildDate
        }
    } else {
        parsedEntries
    }
    val latestEntry = entries.firstOrNull()
    val olderEntries = entries.drop(1)
    val latestIsLong = (latestEntry?.body?.length ?: 0) > 420 ||
        (latestEntry?.body?.lines()?.size ?: 0) > 5

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = { expanded = !expanded }),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.List,
                contentDescription = null,
                modifier = Modifier.size(IconSize),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(8.dp))
            val context = LocalContext.current
            Text(
                text = context.getString(R.string.changelog_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.size(IconSize),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(expandFrom = Alignment.Top),
            exit = fadeOut(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(CardPadding)) {
                        when (changelogState) {
                            ChangelogState.Loading, ChangelogState.Idle -> {
                                val context = LocalContext.current
                                Text(
                                    text = context.getString(R.string.changelog_loading),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            ChangelogState.Error -> {
                                val context = LocalContext.current
                                Text(
                                    text = context.getString(R.string.changelog_error),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = context.getString(R.string.changelog_retry),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clickable(onClick = onRetry),
                                )
                            }
                            is ChangelogState.Loaded -> {
                                if (latestEntry == null) {
                                    val context = LocalContext.current
                                    Text(
                                        text = context.getString(R.string.changelog_empty),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    ChangelogEntryRow(
                                        entry = latestEntry,
                                        bodyOverride = if (latestIsLong && !latestExpanded) {
                                            latestEntry.body.lines().take(4).joinToString("\n").trimEnd() + "…"
                                        } else {
                                            latestEntry.body
                                        },
                                    )
                                    if (latestIsLong) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = if (latestExpanded) "Show less" else "Show more",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable { latestExpanded = !latestExpanded },
                                        )
                                    }
                                    if (olderEntries.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                            modifier = Modifier.fillMaxWidth().height(1.dp),
                                        ) {}
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = if (olderExpanded) "Hide older changelog" else "View older changelog (${olderEntries.size})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable { olderExpanded = !olderExpanded },
                                        )
                                        AnimatedVisibility(visible = olderExpanded, enter = expandVertically()) {
                                            Column(modifier = Modifier.padding(top = 16.dp)) {
                                                olderEntries.forEachIndexed { index, entry ->
                                                    ChangelogEntryRow(entry = entry)
                                                    if (index != olderEntries.lastIndex) {
                                                        Spacer(modifier = Modifier.height(ItemSpacing))
                                                        Surface(
                                                            color = MaterialTheme.colorScheme.outlineVariant,
                                                            modifier = Modifier.fillMaxWidth().height(1.dp),
                                                        ) {}
                                                        Spacer(modifier = Modifier.height(ItemSpacing))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenRepository)
                        .padding(horizontal = 4.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val context = LocalContext.current
                    Text(
                        text = "${context.getString(R.string.changelog_source, "AyakaUI", "official_devices")} • ${context.getString(R.string.changelog_open_repository)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChangelogEntryRow(entry: ChangelogEntry, bodyOverride: String = entry.body) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier
                .width(28.dp)
                .height(28.dp)
                .padding(top = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(10.dp),
            ) {}
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.displayDate,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .padding(vertical = 4.dp, horizontal = 8.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
            if (bodyOverride.isNotEmpty()) {
                MarkdownText(
                    markdown = bodyOverride,
                    modifier = Modifier.padding(top = 8.dp, end = CardPadding),
                )
            }
        }
    }
}
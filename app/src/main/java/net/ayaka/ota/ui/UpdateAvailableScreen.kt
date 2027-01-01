/*
 * SPDX-FileCopyrightText: 2026 AyakaUI
 * SPDX-License-Identifier: Apache-2.0
 */

package net.ayaka.ota.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.ayaka.ota.R
import net.ayaka.ota.data.ChangelogState
import net.ayaka.ota.data.Update
import net.ayaka.ota.ui.changelog.ChangelogCard
import net.ayaka.ota.ui.changelog.ChangelogParser

private val HeaderIconSize = 76.dp
private val SectionSpacing = 24.dp

@Composable
fun UpdateAvailableScreen(
    update: Update,
    changelogState: ChangelogState,
    onRetryChangelog: () -> Unit,
    onOpenRepository: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    // Online updates use the device changelog feed. For a locally imported OTA,
    // show changelog only when a dated entry matches that package's build date.
    val localChangelogMatches = remember(changelogState, update.timestamp) {
        val loaded = changelogState as? ChangelogState.Loaded
        loaded != null && ChangelogParser.hasEntryForBuildDate(
            loaded.markdown,
            update.timestamp,
        )
    }
    val shouldShowChangelog = update.isAvailableOnline || localChangelogMatches

    LaunchedEffect(changelogState, update.isAvailableOnline, update.timestamp) {
        val canResolveLocalBuildDate = !update.isAvailableOnline && update.timestamp > 0L
        if (changelogState is ChangelogState.Idle &&
            (update.isAvailableOnline || canResolveLocalBuildDate)
        ) {
            onRetryChangelog()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = SystemUpdateIcon,
            contentDescription = null,
            modifier = Modifier.size(HeaderIconSize),
            tint = MaterialTheme.colorScheme.primary,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = context.getString(R.string.ayaka_update_available_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = context.getString(R.string.ayaka_update_available_description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .widthIn(max = 560.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(SectionSpacing))

        UpdateInfoCard(
            update = update,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (shouldShowChangelog) {
            ChangelogCard(
                changelogState = changelogState,
                onRetry = onRetryChangelog,
                onOpenRepository = onOpenRepository,
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                buildTimestampSeconds = update.timestamp.takeUnless { update.isAvailableOnline },
            )
        }
    }
}

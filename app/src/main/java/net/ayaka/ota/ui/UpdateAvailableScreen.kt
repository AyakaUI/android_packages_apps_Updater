/*
 * SPDX-FileCopyrightText: 2026 AyakaUI
 * SPDX-License-Identifier: Apache-2.0
 */

package net.ayaka.ota.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.ayaka.ota.R
import net.ayaka.ota.data.ChangelogState
import net.ayaka.ota.data.Update
import net.ayaka.ota.deviceinfo.DeviceInfoUtils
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
    val changelogDescription = remember(changelogState) {
        when (val state = changelogState) {
            is ChangelogState.Loaded -> {
                val entries = ChangelogParser.parse(state.markdown)
                entries.firstOrNull()?.body?.let { body ->
                    body.lines().firstOrNull { it.isNotBlank() } ?: ""
                } ?: ""
            }
            else -> ""
        }
    }

    // A tela pode ser aberta diretamente com o estado Idle; nesse caso, solicite
    // o changelog aqui para não deixar apenas o rodapé "Source" visível.
    LaunchedEffect(changelogState) {
        if (changelogState is ChangelogState.Idle) {
            onRetryChangelog()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = SystemUpdateIcon,
                contentDescription = null,
                modifier = Modifier.size(HeaderIconSize),
                tint = MaterialTheme.colorScheme.primary,
            )
        }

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
            changelogDescription = changelogDescription,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(24.dp))

        ChangelogCard(
            changelogState = changelogState,
            deviceCodename = DeviceInfoUtils.device,
            onRetry = onRetryChangelog,
            onOpenRepository = onOpenRepository,
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        )
    }
}

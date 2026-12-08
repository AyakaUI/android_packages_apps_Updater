/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package net.ayaka.ota.ui

import android.content.Intent
import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.core.net.toUri
import com.android.settingslib.spa.debug.UiModePreviews
import com.android.settingslib.spa.framework.theme.SettingsTheme
import net.ayaka.ota.R
import net.ayaka.ota.data.ChangelogState
import net.ayaka.ota.data.Update
import net.ayaka.ota.deviceinfo.DeviceInfoUtils
import net.ayaka.ota.updates.action.UpdateAction
import net.ayaka.ota.updates.action.UpdateActionType
import net.ayaka.ota.updates.state.ProgressState
import net.ayaka.ota.updates.state.UpdateItemState
import net.ayaka.ota.ui.changelog.ChangelogCard
import net.ayaka.ota.util.StringUtil
import java.util.Date

private val ContentMaxWidth = 560.dp
private val HorizontalPadding = 24.dp
private val ButtonHeight = 56.dp

@Composable
fun SystemUpdateScreen(
    headline: String,
    supportingText: String?,
    supportingTextIsError: Boolean = false,
    isBusy: Boolean,
    canCheckForUpdates: Boolean,
    showDeviceInfo: Boolean,
    lastCheckedTimestamp: Long,
    onBackClick: () -> Unit,
    onCheckClick: () -> Unit,
    onLocalUpdateClick: () -> Unit,
    onPreferencesClick: () -> Unit,
    modifier: Modifier = Modifier,
    updateItem: UpdateItemState? = null,
    rawUpdate: Update? = null,
    changelogState: ChangelogState = ChangelogState.Idle,
    onRetryChangelog: () -> Unit = {},
    onUpdateAction: (UpdateAction) -> Unit = {},
) {
    // The bottom bar only offers a check while no update is displayed.
    val showCheckButton = !isBusy && updateItem == null
    val isUpdateAvailableIdle = updateItem != null && updateItem.progress == null
    // A successful A/B install is complete only after UpdateEngine reports UPDATED_NEED_REBOOT.
    // The mapper exposes this state through the REBOOT primary action.
    val isWaitingForReboot = updateItem?.actions?.primary?.type == UpdateActionType.REBOOT
    val isDownloadInProgress = updateItem?.let { item ->
        item.progress != null && item.actions.primary.type in setOf(
            UpdateActionType.PAUSE_DOWNLOAD,
            UpdateActionType.RESUME_DOWNLOAD,
        )
    } == true
    val isInstallInProgress = updateItem?.let { item ->
        item.progress != null && item.actions.primary.type in setOf(
            UpdateActionType.PAUSE_INSTALL,
            UpdateActionType.RESUME_INSTALL,
            UpdateActionType.CANCEL_INSTALL,
            UpdateActionType.REBOOT,
        )
    } == true

    val isUpToDateHome = showDeviceInfo && supportingText == null &&
            headline == stringResource(R.string.system_up_to_date_title)

    val context = LocalContext.current
    val repoUrl = context.getString(R.string.changelog_repository_url)
    val onOpenRepository = {
        if (repoUrl.isNotBlank()) {
            context.startActivity(Intent(Intent.ACTION_VIEW, repoUrl.toUri()))
        }
    }

    AyakaUiTheme {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = if (isUpToDateHome || isDownloadInProgress) Color(0xFF160F22) else MaterialTheme.colorScheme.surfaceContainer,
            topBar = {
                SystemUpdateTopBar(
                    onBackClick = onBackClick,
                    showCheckAction = !showCheckButton,
                    canCheckForUpdates = canCheckForUpdates,
                    onCheckClick = onCheckClick,
                    onLocalUpdateClick = onLocalUpdateClick,
                    onPreferencesClick = onPreferencesClick,
                    updateOverflowActions = updateItem?.actions?.overflow ?: emptyList(),
                    onUpdateAction = onUpdateAction,
                )
            },
            bottomBar = {
                if (showCheckButton) {
                    CheckForUpdateButton(
                        enabled = canCheckForUpdates,
                        onClick = onCheckClick,
                    )
                } else if (!isBusy && updateItem != null) {
                    if (isWaitingForReboot) {
                        PendingRebootButtons(
                            primary = updateItem.actions.primary,
                            onReboot = { onUpdateAction(updateItem.actions.primary) },
                            onLater = onBackClick,
                        )
                    } else if (isDownloadInProgress) {
                        DownloadCancelButton(
                            primary = updateItem.actions.primary,
                            secondary = updateItem.actions.secondary,
                            onAction = onUpdateAction,
                        )
                    } else if (isInstallInProgress || updateItem.progress != null) {
                        UpdateActionButtons(
                            item = updateItem,
                            onAction = onUpdateAction,
                        )
                    } else {
                        val primary = updateItem.actions.primary
                        DownloadDecisionButtons(
                            primary = primary,
                            onDownload = { onUpdateAction(primary) },
                            onLater = onBackClick,
                        )
                    }
                }
            },
        ) { paddingValues ->
            if (isBusy) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(modifier = Modifier.widthIn(max = ContentMaxWidth)) {
                        ScreenHeader(headline)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        UpdateCheckAnimation()
                    }
                }
                return@Scaffold
            }

            if (isWaitingForReboot && updateItem != null) {
                PendingRebootScreen(
                    item = updateItem,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                )
                return@Scaffold
            }

            if (isDownloadInProgress && updateItem != null) {
                DownloadProgressScreen(
                    item = updateItem,
                    changelogState = changelogState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                )
                return@Scaffold
            }

            if (isInstallInProgress && updateItem != null) {
                InstallProgressScreen(
                    item = updateItem,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                )
                return@Scaffold
            }

            if (isUpToDateHome) {
                UpToDateHomeContent(
                    headline = headline,
                    lastCheckedTimestamp = lastCheckedTimestamp,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                )
                return@Scaffold
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!isUpdateAvailableIdle) {
                    Column(modifier = Modifier.widthIn(max = ContentMaxWidth)) {
                        ScreenHeader(headline)

                        supportingText?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (supportingTextIsError) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(
                                    start = HorizontalPadding,
                                    top = 32.dp,
                                    end = HorizontalPadding,
                                ),
                            )
                        }

                        if (showDeviceInfo) {
                            DeviceInfoText(
                                modifier = Modifier.padding(
                                    start = HorizontalPadding,
                                    top = 32.dp,
                                    end = HorizontalPadding,
                                ),
                            )
                        }

                        if (lastCheckedTimestamp > 0) {
                            LastCheckedText(
                                timestampMillis = lastCheckedTimestamp,
                                modifier = Modifier.padding(
                                    start = HorizontalPadding,
                                    top = 24.dp,
                                    end = HorizontalPadding,
                                ),
                            )
                        }
                    }
                }

                updateItem?.let { item ->
                    if (isUpdateAvailableIdle) {
                        UpdateAvailableScreen(
                            update = rawUpdate ?: UpdateItemStateToUpdate(item),
                            changelogState = changelogState,
                            onRetryChangelog = onRetryChangelog,
                            onOpenRepository = onOpenRepository,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        UpdateDetails(
                            item = item,
                            changelogState = changelogState,
                            modifier = Modifier.padding(horizontal = HorizontalPadding),
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

private fun UpdateItemStateToUpdate(item: UpdateItemState): Update {
    // Fallback quando o Update bruto não está disponível: reconstitui a partir do estado
    // apresentado. A versão é extraída da string formatada "AyakaUI <versão>".
    val version = item.buildVersion.removePrefix(
        item.buildVersion.substringBeforeLast(' ').takeIf { it.endsWith("UI") } ?: "AyakaUI "
    ).trim()
    return Update(
        name = "AyakaUI",
        version = version,
        fileSize = 0,
        downloadId = item.downloadId,
        isAvailableOnline = true,
        timestamp = 0,
        osSdkLevel = 0,
    )
}

@Composable
private fun PendingRebootScreen(
    item: UpdateItemState,
    modifier: Modifier = Modifier,
) {
    val version = item.buildVersion
        .removePrefix(stringResource(R.string.brand_name))
        .trim()
        .removePrefix("-")
        .trim()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = HorizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(44.dp))

        Surface(
            modifier = Modifier.size(124.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(82.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = stringResource(R.string.ayaka_update_complete_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.ayaka_update_complete_description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(38.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Android,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.size(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.brand_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (version.startsWith("v")) version else "v${version.ifBlank { item.buildVersion }}",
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

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.ayaka_update_ready_to_reboot),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = item.buildDate,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun PendingRebootButtons(
    primary: UpdateAction,
    onReboot: () -> Unit,
    onLater: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Button(
            onClick = onReboot,
            enabled = primary.enabled,
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(64.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text(
                text = stringResource(R.string.ayaka_reboot_now),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onLater,
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .height(60.dp)
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(60.dp),
                ),
            shape = RoundedCornerShape(60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Text(
                text = stringResource(R.string.ayaka_reboot_later),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun DownloadDecisionButtons(
    primary: UpdateAction,
    onDownload: () -> Unit,
    onLater: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Button(
            onClick = onDownload,
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .height(ButtonHeight),
            shape = RoundedCornerShape(ButtonHeight / 2),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text(
                text = stringResource(R.string.action_download_update),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onLater,
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .height(ButtonHeight)
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(ButtonHeight / 2),
                ),
            shape = RoundedCornerShape(ButtonHeight / 2),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Text(
                text = stringResource(R.string.action_later),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun UpdateDetails(
    item: UpdateItemState,
    changelogState: ChangelogState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        item.progress?.let { progress ->
            UpdateProgress(progress)
        }

        Text(
            text = "${item.buildVersion} - ${item.buildDate}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 32.dp),
        )

        when (changelogState) {
            ChangelogState.Idle -> Unit
            ChangelogState.Loading -> Text(
                text = stringResource(R.string.changelog_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
            ChangelogState.Error -> Text(
                text = stringResource(R.string.changelog_error),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 12.dp),
            )
            is ChangelogState.Loaded -> if (changelogState.markdown.isEmpty()) {
                Text(
                    text = stringResource(R.string.changelog_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
            } else {
                MarkdownText(
                    markdown = changelogState.markdown,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }

        val showsInstallInfo = item.progress == null &&
                item.actions.primary.type in setOf(
            UpdateActionType.START_DOWNLOAD,
            UpdateActionType.START_INSTALL,
        )
        if (showsInstallInfo) {
            if (item.fileSize.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.list_update_size, item.fileSize),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }

            Row(modifier = Modifier.padding(top = 24.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.metered_warning_footnote),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.UpdateProgress(progress: ProgressState) {
    when (progress) {
        is ProgressState.Determinate -> {
            LinearWavyProgressIndicator(
                progress = { progress.percent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp),
            )
            val caption = listOf(progress.downloadedSize, progress.eta)
                .filter { it.isNotEmpty() }
                .joinToString(" • ")
            if (caption.isNotEmpty()) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 12.dp),
                )
            }
        }

        ProgressState.Indeterminate -> {
            LinearWavyProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp),
            )
            Text(
                text = stringResource(R.string.downloading_installing_caption),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 12.dp),
            )
        }
    }
}

@Composable
private fun DownloadCancelButton(
    primary: UpdateAction,
    secondary: UpdateAction?,
    onAction: (UpdateAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (primary.type == UpdateActionType.RESUME_DOWNLOAD) {
            Button(
                onClick = { onAction(primary) },
                enabled = primary.enabled,
                modifier = Modifier
                    .widthIn(max = ContentMaxWidth)
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(50),
            ) {
                Text(primary.type.title(LocalContext.current))
            }
            Spacer(Modifier.height(10.dp))
        }
        if (secondary != null) {
            Box(
                modifier = Modifier
                    .widthIn(max = ContentMaxWidth)
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFD49BFF), Color(0xFFB98BFF)),
                        ),
                    )
                    .clickable(enabled = secondary.enabled) { onAction(secondary) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Cancel",
                    color = Color(0xFF24152F),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun UpdateActionButtons(
    item: UpdateItemState,
    onAction: (UpdateAction) -> Unit,
) {
    val context = LocalContext.current
    val primary = item.actions.primary
    val primaryLabel = when (primary.type) {
        UpdateActionType.START_DOWNLOAD -> stringResource(R.string.action_download_install)
        else -> primary.type.title(context)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item.actions.secondary?.let { secondary ->
            TextButton(
                onClick = { onAction(secondary) },
                enabled = secondary.enabled,
            ) {
                Text(secondary.type.title(context))
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Button(
            onClick = { onAction(primary) },
            enabled = primary.enabled,
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .height(ButtonHeight),
            shape = RoundedCornerShape(ButtonHeight / 2),
        ) {
            Text(
                text = primaryLabel,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun ScreenHeader(headline: String) {
    Text(
        text = headline,
        style = MaterialTheme.typography.displaySmall,
        fontFamily = DisplaySmallEmphasizedFontFamily,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(
            start = HorizontalPadding,
            top = 20.dp,
            end = HorizontalPadding,
        ),
    )
}

@Composable
private fun SystemUpdateTopBar(
    onBackClick: () -> Unit,
    showCheckAction: Boolean,
    canCheckForUpdates: Boolean,
    onCheckClick: () -> Unit,
    onLocalUpdateClick: () -> Unit,
    onPreferencesClick: () -> Unit,
    updateOverflowActions: List<UpdateAction> = emptyList(),
    onUpdateAction: (UpdateAction) -> Unit = {},
) {
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = HorizontalPadding, vertical = 8.dp),
    ) {
        FilledTonalIconButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.CenterStart),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
            )
        }

        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            FilledTonalIconButton(
                onClick = { menuExpanded = true },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = stringResource(R.string.menu_more_options),
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                if (showCheckAction) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.check_for_update)) },
                        enabled = canCheckForUpdates,
                        onClick = {
                            menuExpanded = false
                            onCheckClick()
                        },
                    )
                }
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.local_update_import)) },
                    onClick = {
                        menuExpanded = false
                        onLocalUpdateClick()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_preferences)) },
                    onClick = {
                        menuExpanded = false
                        onPreferencesClick()
                    },
                )
                val reportIssueUrl = stringResource(R.string.report_issue_url)
                if (reportIssueUrl.isNotBlank()) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.report_issues)) },
                        onClick = {
                            menuExpanded = false
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, reportIssueUrl.toUri())
                            )
                        },
                    )
                }
                updateOverflowActions.forEach { action ->
                    DropdownMenuItem(
                        text = { Text(action.type.title(context)) },
                        enabled = action.enabled,
                        onClick = {
                            menuExpanded = false
                            onUpdateAction(action)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckForUpdateButton(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .height(ButtonHeight)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFC98CFF), Color(0xFFDAB4FF)),
                    ),
                    shape = RoundedCornerShape(ButtonHeight / 2),
                ),
            shape = RoundedCornerShape(ButtonHeight / 2),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color(0xFF32164D),
                disabledContainerColor = Color(0xFF7A6590),
                disabledContentColor = Color(0xFF30233C),
            ),
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = stringResource(R.string.check_for_update),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

@Composable
private fun UpToDateHomeContent(
    headline: String,
    lastCheckedTimestamp: Long,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val locale = remember(context, configuration.locales) { StringUtil.getCurrentLocale(context) }
    val securityPatch = remember(locale) {
        runCatching {
            StringUtil.formatSecurityPatchFullDate(context, DeviceInfoUtils.buildSecurityPatch)
        }.getOrDefault(DeviceInfoUtils.buildSecurityPatch)
    }
    val lastChecked = remember(lastCheckedTimestamp) {
        if (lastCheckedTimestamp <= 0L) "" else {
            val date = DateUtils.formatDateTime(
                context,
                lastCheckedTimestamp,
                DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_NO_YEAR,
            )
            val time = DateFormat.getTimeFormat(context).format(Date(lastCheckedTimestamp))
            "$date ($time)"
        }
    }
    val prefix = headline.removeSuffix("up to date").trim()
    val hasExpectedTitle = prefix != headline

    Column(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1B102C),
                        Color(0xFF191126),
                        Color(0xFF160F22),
                    ),
                ),
            )
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(R.drawable.ayakaui_up_to_date_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(218.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
        ) {
            if (hasExpectedTitle) {
                Text(
                    text = prefix,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 34.sp,
                        lineHeight = 39.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    fontFamily = DisplaySmallEmphasizedFontFamily,
                    color = Color(0xFFF4EDF9),
                )
                Text(
                    text = "up to date",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 34.sp,
                        lineHeight = 39.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    fontFamily = DisplaySmallEmphasizedFontFamily,
                    color = Color(0xFFD0A0FF),
                )
            } else {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.SemiBold),
                    fontFamily = DisplaySmallEmphasizedFontFamily,
                    color = Color(0xFFF4EDF9),
                )
            }
            Canvas(
                modifier = Modifier
                    .padding(top = 8.dp, start = 2.dp)
                    .size(width = 104.dp, height = 14.dp),
            ) {
                val path = Path().apply {
                    moveTo(0f, size.height * 0.72f)
                    cubicTo(size.width * 0.18f, -size.height * 0.05f, size.width * 0.18f, size.height * 1.25f, size.width * 0.38f, size.height * 0.58f)
                    cubicTo(size.width * 0.55f, 0f, size.width * 0.67f, size.height * 0.88f, size.width, size.height * 0.45f)
                }
                drawPath(
                    path = path,
                    color = Color(0xFFD0A0FF),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2038)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                UpToDateInfoRow(
                    icon = Icons.Filled.Android,
                    label = stringResource(R.string.header_android_version_label),
                    value = DeviceInfoUtils.androidVersion,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = Color(0xFF493A5A),
                )
                UpToDateInfoRow(
                    icon = Icons.Outlined.Security,
                    label = stringResource(R.string.header_security_update_label),
                    value = securityPatch,
                )
            }
        }

        if (lastChecked.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 14.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2038)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                UpToDateInfoRow(
                    icon = Icons.Outlined.History,
                    label = stringResource(R.string.header_last_check_label),
                    value = lastChecked,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun UpToDateInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = Color(0xFF493064),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFFD5A7FF),
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Column(modifier = Modifier.padding(start = 18.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                color = Color(0xFFD4C8E1),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color(0xFFF4EDF9),
            )
        }
    }
}

@Composable
private fun DeviceInfoText(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val locale = remember(context, configuration.locales) { StringUtil.getCurrentLocale(context) }
    val securityPatch = remember(locale) {
        runCatching {
            StringUtil.formatSecurityPatchFullDate(context, DeviceInfoUtils.buildSecurityPatch)
        }.getOrDefault(DeviceInfoUtils.buildSecurityPatch)
    }

    Column(modifier = modifier) {
        InfoLine(stringResource(R.string.header_android_version_full, DeviceInfoUtils.androidVersion))
        InfoLine(stringResource(R.string.header_security_update_full, securityPatch))
    }
}

@Composable
private fun LastCheckedText(
    timestampMillis: Long,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val dateText = remember(timestampMillis) {
        val date = DateUtils.formatDateTime(
            context,
            timestampMillis,
            DateUtils.FORMAT_SHOW_DATE or
                    DateUtils.FORMAT_ABBREV_MONTH or
                    DateUtils.FORMAT_NO_YEAR,
        )
        val time = DateFormat.getTimeFormat(context).format(Date(timestampMillis))
        "$date ($time)"
    }

    Column(modifier = modifier) {
        InfoLine(stringResource(R.string.header_last_check))
        InfoLine(dateText)
    }
}

@Composable
private fun InfoLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@UiModePreviews
@Composable
private fun SystemUpdateScreenUpToDatePreview() {
    SettingsTheme {
        AyakaUiTheme {
            SystemUpdateScreen(
                headline = "Your system is up to date",
                supportingText = null,
                isBusy = false,
                canCheckForUpdates = true,
                showDeviceInfo = false,
                lastCheckedTimestamp = 1_754_000_000_000L,
                onBackClick = {},
                onCheckClick = {},
                onLocalUpdateClick = {},
                onPreferencesClick = {},
            )
        }
    }
}

@UiModePreviews
@Composable
private fun SystemUpdateScreenCheckingPreview() {
    SettingsTheme {
        AyakaUiTheme {
            SystemUpdateScreen(
                headline = "Checking for update…",
                supportingText = null,
                isBusy = true,
                canCheckForUpdates = false,
                showDeviceInfo = false,
                lastCheckedTimestamp = 0L,
                onBackClick = {},
                onCheckClick = {},
                onLocalUpdateClick = {},
                onPreferencesClick = {},
            )
        }
    }
}

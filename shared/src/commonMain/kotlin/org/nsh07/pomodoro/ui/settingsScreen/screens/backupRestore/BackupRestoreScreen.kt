/*
 * Copyright (c) 2026 Nishant Mishra
 *
 * This file is part of Tomato - a minimalist pomodoro timer for Android.
 *
 * Tomato is free software: you can redistribute it and/or modify it under the terms of the GNU
 * General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * Tomato is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even
 * the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General
 * Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with Tomato.
 * If not, see <https://www.gnu.org/licenses/>.
 */

package org.nsh07.pomodoro.ui.settingsScreen.screens.backupRestore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.nsh07.pomodoro.ui.mergePaddingValues
import org.nsh07.pomodoro.ui.settingsScreen.screens.backupRestore.viewModel.BackupRestoreState
import org.nsh07.pomodoro.ui.settingsScreen.screens.backupRestore.viewModel.BackupRestoreViewModel
import org.nsh07.pomodoro.ui.theme.CustomColors.detailPaneTopBarColors
import org.nsh07.pomodoro.ui.theme.CustomColors.listItemColors
import org.nsh07.pomodoro.ui.theme.CustomColors.topBarColors
import org.nsh07.pomodoro.ui.theme.LocalAppFonts
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.PANE_MAX_WIDTH
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.segmentedListItemShapes
import org.nsh07.pomodoro.ui.theme.TomatoTheme
import org.nsh07.pomodoro.ui.topBarWindowInsets
import org.nsh07.pomodoro.utils.PlatformBackupHooks
import tomato.shared.generated.resources.Res
import tomato.shared.generated.resources.arrow_back
import tomato.shared.generated.resources.back
import tomato.shared.generated.resources.backup
import tomato.shared.generated.resources.backup_and_restore
import tomato.shared.generated.resources.backup_desc
import tomato.shared.generated.resources.restore
import tomato.shared.generated.resources.restore_desc
import tomato.shared.generated.resources.settings

@Composable
fun BackupRestoreScreen(
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BackupRestoreViewModel = koinViewModel()
) {
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var showDialog by remember { mutableIntStateOf(0) }

    var backupState by remember { mutableStateOf(BackupRestoreState.CHOOSE_FILE) }

    var selectedFrequency by rememberSaveable { mutableStateOf("Daily") }
    var isCshLinked by rememberSaveable { mutableStateOf(false) }
    var lastSyncText by rememberSaveable { mutableStateOf("Not synced yet") }

    val widthExpanded = currentWindowAdaptiveInfoV2()
        .windowSizeClass
        .isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND)

    if (showDialog == 1) BackupBottomSheet(
        backupState = backupState,
        onDismissRequest = { showDialog = 0 },
        onStartBackup = {
            scope.launch {
                backupState = BackupRestoreState.LOADING
                viewModel.performBackup(it)
                isCshLinked = true
                lastSyncText = "Just now"
                PlatformBackupHooks.scheduleAutoBackup?.invoke(selectedFrequency)
                backupState = BackupRestoreState.DONE
            }
        },
        resetBackupState = { backupState = BackupRestoreState.CHOOSE_FILE }
    )
    else if (showDialog == 2) RestoreBottomSheet(
        restoreState = backupState,
        onDismissRequest = if (backupState == BackupRestoreState.DONE)
            viewModel::restartApp
        else {
            { showDialog = 0 }
        },
        onStartRestore = {
            scope.launch {
                backupState = BackupRestoreState.LOADING
                viewModel.performRestore(it)
                backupState = BackupRestoreState.DONE
            }
        },
        resetRestoreState = { backupState = BackupRestoreState.CHOOSE_FILE }
    )

    val barColors = if (widthExpanded) detailPaneTopBarColors
    else topBarColors

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(barColors.containerColor)
    ) {
        Scaffold(
            topBar = {
                LargeFlexibleTopAppBar(
                    windowInsets = topBarWindowInsets(),
                    title = {
                        Text(
                            stringResource(Res.string.backup_and_restore),
                            fontFamily = LocalAppFonts.current.topBarTitle
                        )
                    },
                    subtitle = {
                        Text(stringResource(Res.string.settings))
                    },
                    navigationIcon = {
                        if (!widthExpanded)
                            FilledTonalIconButton(
                                onClick = onBack,
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = listItemColors.containerColor
                                )
                            ) {
                                Icon(
                                    painterResource(Res.drawable.arrow_back),
                                    stringResource(Res.string.back)
                                )
                            }
                    },
                    colors = barColors,
                    scrollBehavior = scrollBehavior
                )
            },
            containerColor = barColors.containerColor,
            modifier = modifier
                .widthIn(max = PANE_MAX_WIDTH)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
        ) { innerPadding ->
            val insets = mergePaddingValues(innerPadding, contentPadding)
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = insets,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    Spacer(Modifier.height(14.dp))
                }

                item {
                    SegmentedListItem(
                        onClick = { showDialog = 1 },
                        content = { Text(stringResource(Res.string.backup)) },
                        supportingContent = { Text(stringResource(Res.string.backup_desc)) },
                        leadingContent = { Icon(painterResource(Res.drawable.backup), null) },
                        selected = showDialog == 1,
                        shapes = segmentedListItemShapes(0, 2),
                        colors = listItemColors
                    )
                }
                item {
                    SegmentedListItem(
                        onClick = { showDialog = 2 },
                        content = { Text(stringResource(Res.string.restore)) },
                        supportingContent = { Text(stringResource(Res.string.restore_desc)) },
                        leadingContent = { Icon(painterResource(Res.drawable.restore), null) },
                        selected = showDialog == 2,
                        shapes = segmentedListItemShapes(1, 2),
                        colors = listItemColors
                    )
                }

                item { Spacer(Modifier.height(20.dp)) }

                item {
                    Text(
                        text = "Auto .csh backup",
                        style = typography.titleMedium,
                        color = colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                }

                // Serverless .csh backup status hero card
                item {
                    Card(
                        shape = shapes.extraLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = colorScheme.surfaceContainerHigh
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text(
                                text = "Serverless .csh backup",
                                style = typography.titleLarge,
                                fontFamily = LocalAppFonts.current.topBarTitle,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = if (isCshLinked) {
                                    "Linked • Last sync: $lastSyncText • Every: $selectedFrequency"
                                } else {
                                    "Not linked • Choose a cloud-synced folder for .csh backup"
                                },
                                style = typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(10.dp)) }

                // Side-by-side Sync now & Restore cards
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Card(
                            shape = shapes.extraLarge,
                            colors = CardDefaults.cardColors(
                                containerColor = colorScheme.primaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(shapes.extraLarge)
                                .clickable { showDialog = 1 }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.primary)
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.backup),
                                        contentDescription = null,
                                        tint = colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Sync now",
                                        style = typography.titleSmall,
                                        color = colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = ".csh file",
                                        style = typography.bodySmall,
                                        color = colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                                    )
                                }
                            }
                        }

                        Card(
                            shape = shapes.extraLarge,
                            colors = CardDefaults.cardColors(
                                containerColor = listItemColors.containerColor
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(shapes.extraLarge)
                                .clickable { showDialog = 2 }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.surfaceContainerHighest)
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.restore),
                                        contentDescription = null,
                                        tint = colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Restore",
                                        style = typography.titleSmall,
                                        color = colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Direct import",
                                        style = typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(10.dp)) }

                // Auto-backup frequency card with 5 pill chips
                item {
                    val frequencies = listOf("6h", "12h", "Daily", "Weekly", "On change")
                    Card(
                        shape = shapes.extraLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = listItemColors.containerColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Text(
                                text = "Auto-backup frequency",
                                style = typography.titleMedium,
                                color = colorScheme.onSurface
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                frequencies.forEach { freq ->
                                    val selected = selectedFrequency == freq
                                    Surface(
                                        onClick = {
                                            selectedFrequency = freq
                                            if (isCshLinked) {
                                                PlatformBackupHooks.scheduleAutoBackup?.invoke(freq)
                                            }
                                        },
                                        shape = shapes.large,
                                        color = if (selected) colorScheme.primaryContainer
                                        else colorScheme.surfaceContainerHighest,
                                        contentColor = if (selected) colorScheme.onPrimaryContainer
                                        else colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = freq,
                                            style = typography.labelMedium,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                        )
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    if (isCshLinked) {
                                        isCshLinked = false
                                        lastSyncText = "Not synced yet"
                                        PlatformBackupHooks.cancelAutoBackup?.invoke()
                                    } else {
                                        showDialog = 1
                                    }
                                },
                                shapes = ButtonDefaults.shapes(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = if (isCshLinked) "Unlink .csh file" else "Link .csh file",
                                    style = typography.labelLarge
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(10.dp)) }

                // Battery optimization exemption card for reliable background auto-backup
                item {
                    var isUnrestricted by remember {
                        mutableStateOf(
                            PlatformBackupHooks.isIgnoringBatteryOptimizations?.invoke() ?: false
                        )
                    }
                    Card(
                        shape = shapes.extraLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = listItemColors.containerColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Text(
                                text = "Disable battery optimization",
                                style = typography.titleMedium,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = "Allow CSchron to run unrestricted in the background so Android battery saver does not stop or freeze auto-backup and sync.",
                                style = typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    PlatformBackupHooks.requestIgnoreBatteryOptimizations?.invoke()
                                    isUnrestricted =
                                        PlatformBackupHooks.isIgnoringBatteryOptimizations?.invoke()
                                            ?: isUnrestricted
                                },
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isUnrestricted) colorScheme.secondaryContainer
                                    else colorScheme.primary,
                                    contentColor = if (isUnrestricted) colorScheme.onSecondaryContainer
                                    else colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = if (isUnrestricted) "Allowed" else "Allow",
                                    style = typography.labelLarge
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Preview
@Composable
fun BackupRestoreScreenPreview() {
    TomatoTheme(dynamicColor = false) {
        BackupRestoreScreen(
            contentPadding = PaddingValues(),
            onBack = {}
        )
    }
}
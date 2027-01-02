/*
 * Copyright (c) 2026 Nishant Mishra / Modified for CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 *
 * CSchron is free software: you can redistribute it and/or modify it under the terms of the GNU
 * General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package org.nsh07.pomodoro.ui.settingsScreen.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import org.nsh07.pomodoro.ui.settingsScreen.components.UpdateFullScreenDialog
import org.nsh07.pomodoro.utils.UpdateChecker
import org.nsh07.pomodoro.utils.UpdateInfo
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.nsh07.pomodoro.BuildKonfig
import org.nsh07.pomodoro.ui.mergePaddingValues
import org.nsh07.pomodoro.ui.performToggle
import org.nsh07.pomodoro.ui.settingsScreen.viewModel.SettingsAction
import org.nsh07.pomodoro.ui.settingsScreen.viewModel.SettingsState
import org.nsh07.pomodoro.ui.theme.CustomColors.detailPaneTopBarColors
import org.nsh07.pomodoro.ui.theme.CustomColors.listItemColors
import org.nsh07.pomodoro.ui.theme.CustomColors.topBarColors
import org.nsh07.pomodoro.ui.theme.LocalAppFonts
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.PANE_MAX_WIDTH
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.segmentedListItemShapes
import org.nsh07.pomodoro.ui.topBarWindowInsets
import tomato.shared.generated.resources.Res
import tomato.shared.generated.resources.app_name
import tomato.shared.generated.resources.arrow_back
import tomato.shared.generated.resources.arrow_down
import tomato.shared.generated.resources.back
import tomato.shared.generated.resources.changelog
import tomato.shared.generated.resources.changelog_desc
import tomato.shared.generated.resources.check
import tomato.shared.generated.resources.clear
import tomato.shared.generated.resources.ic_launcher_monochrome
import tomato.shared.generated.resources.open_in_browser
import tomato.shared.generated.resources.auto_update
import tomato.shared.generated.resources.auto_update_desc
import tomato.shared.generated.resources.up_to_date
import tomato.shared.generated.resources.updates_and_releases

private data class ReleaseNote(
    val version: String,
    val date: String,
    val notes: List<String>
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdatesScreen(
    settingsState: SettingsState,
    contentPadding: PaddingValues,
    onAction: (SettingsAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var activeUpdateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var isCheckingUpdate by remember { mutableStateOf(false) }

    val widthExpanded = currentWindowAdaptiveInfoV2()
        .windowSizeClass
        .isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND)

    val barColors = if (widthExpanded) detailPaneTopBarColors else topBarColors

    var changelogExpanded by rememberSaveable { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(if (changelogExpanded) 180f else 0f)

    val cookieTransition = rememberInfiniteTransition(label = "heroCookie")
    val cookieRotation by cookieTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "heroCookieAngle"
    )

    val releaseNotes = remember {
        listOf(
            ReleaseNote(
                version = "v3.0.6",
                date = "Latest",
                notes = listOf(
                    "Fixed Morn / Aftn / Eve / Night time-bracket pills in the (+) add-on sheet to write directly to the selected quarter (Q2, Q3, Q4, Q1)",
                    "Replaced the tablet/landscape sidebar collapse/expand menu button with the tertiary circular (+) quick-add button and kept the sidebar always collapsed",
                    "Synced the tablet/landscape sidebar color dynamically with the active page/topic theme"
                )
            ),
            ReleaseNote(
                version = "v3.0.5",
                date = "Previous",
                notes = listOf(
                    "Synced floating (+) add-on button with the active topic stats page (and Overall when on Overall)",
                    "Added 4 compact time-bracket pills (Morn, Aftn, Eve, Night) inside the add-on focus sheet, auto-selecting the current quarter",
                    "Added dynamic active-topic color adaptation (SeededTheme) to the add-on focus sheet",
                    "Live reactive updates via Room when adding focus time from the floating (+) button",
                    "Removed duplicate quarter selector block in EditStatBottomSheet"
                )
            ),
            ReleaseNote(
                version = "v3.0.4",
                date = "Previous",
                notes = listOf(
                    "Fixed broken bottom navigation bar where the Settings tab was pushed out of view behind the (+) button",
                    "Centered the 3-tab floating toolbar and independent tertiary (+) button side-by-side cleanly",
                    "Fixed (+) quick-add button to open the empty-by-default EditStatBottomSheet with synced presets",
                    "Kept the developer profile photo steady while only the wavy Cookie12Sided frame rotates behind it",
                    "Updated in-app changelog with v3.0.3 and v3.0.4 notes"
                )
            ),
            ReleaseNote(
                version = "v3.0.3",
                date = "Previous",
                notes = listOf(
                    "Updated in-app changelog with release notes from v2.1.1 onward",
                    "Reduced floating bottom navigation bar height (46dp) and selected label size (14sp)",
                    "Added independent tertiary circular (+) button beside the Settings tab",
                    "Enlarged and animated the developer cookie profile picture (84dp rotating Cookie12Sided)",
                    "Renamed BuyMeACoffee to Support the development across all pages",
                    "Added rounded dynamic-color attribution line on About with nsh07 linked to github.com/nsh07/tomato",
                    "Removed auto .csh backup UI and deleted AutoBackupHelper, AutoBackupWorker, and PlatformBackupHooks"
                )
            ),
            ReleaseNote(
                version = "v3.0.2",
                date = "Previous",
                notes = listOf(
                    "Fixed manual backup export format from .csh to .db so standard .db import accepts it cleanly",
                    "Implemented serverless .csh auto-backup helper using Storage Access Framework (ACTION_CREATE_DOCUMENT, persistable URI, wt overwrite mode, SQLite header validation)",
                    "Remembered backup folder support so manual and auto-backups reuse the chosen folder without prompting every time",
                    "Simplified Reset all data dialog to a clean AlertDialog (normal text color) that transforms into Restart app after clearing",
                    "Wired streak cookie animation, stats card order, and hidden stats cards from StatsScreen into StatsMainScreen"
                )
            ),
            ReleaseNote(
                version = "v3.0.1",
                date = "Previous",
                notes = listOf(
                    "Removed cropping from Weekly, Monthly & Yearly totals (always fully visible) and removed the Full total numbers toggle from Tweaks",
                    "Darkened total numbers contrast to match the Show chart and Back buttons",
                    "Added Streak cookie animation toggle and Stats page cards reorder & hide/unhide section in Tweaks",
                    "Hardened manual backup/restore (safe filenames, SQLite validation) and .csh auto-backup (excludes WorkManager DB)",
                    "About page: removed Instagram link from CSchron+ header, updated GitHub links to csehsaan/cschron, and fixed version text"
                )
            ),
            ReleaseNote(
                version = "v3.0.0",
                date = "Previous",
                notes = listOf(
                    "Fixed v2.1.2 crash caused by incompatible tint/color attributes in the Tweaks wrench icon (build.xml) under Compose Resources",
                    "Defaulted Full total numbers to enabled so Weekly, Monthly & Yearly totals display without cropping",
                    "Kept the Lifetime card on the Stats main page normal and always fully visible",
                    "Bumped versionName to 3.0.0 (versionCode 50) so About, Updates, and the auto-updater show the correct version"
                )
            ),
            ReleaseNote(
                version = "v2.1.2",
                date = "Previous",
                notes = listOf(
                    "Quick Focus widget: removed divider lines and added +15, +25, and +30 pill buttons per topic",
                    "Topic Tracker widget: removed background cards from each topic category",
                    "Added oversized aggregate total duration typography for Weekly, Monthly & Yearly totals",
                    "Added Full total numbers toggle and updated Tweaks icon"
                )
            ),
            ReleaseNote(
                version = "v2.1.1",
                date = "Ehsaan's birthday special",
                notes = listOf(
                    "Added monochrome Aggregate Total cards: Weekly total, Monthly total, Yearly total & updated Lifetime card",
                    "Only numeric digits adapt to dynamic/topic primary color (plus 'Monochrome total cards' toggle in Tweaks)",
                    "Restyled Tweaks quick-add preset input boxes to match the expressive focus input sheet",
                    "Redesigned Topic Tracker widget (Option A: spacious stacked Material You pills)",
                    "Added new minimalist Quick Focus widget (Option B: calm rows with single +25 pill)",
                    "Live cross-widget sync between Topic Tracker, Quick Focus, and Today widgets"
                )
            ),
            ReleaseNote(
                version = "v2.1.0",
                date = "Previous",
                notes = listOf(
                    "Added Topic Tracker home screen widget (Jetpack Glance) with adaptive wide & compact layouts",
                    "Add +15m, +25m, or +30m directly to any topic without opening CSchron (with header Undo button)",
                    "Topic-colored dot & tap-to-open CSchron on each widget row",
                    "Added new Tweaks tab below Alarm in Settings",
                    "Customizable manual quick-add presets (default +15m, +25m, +1h) in Tweaks",
                    "Moved Open focus input on launch, Monochrome topic pills, and Immersive mode toggles into Tweaks"
                )
            ),
            ReleaseNote(
                version = "v2.0.9",
                date = "Previous",
                notes = listOf(
                    "Enabled 'Monochrome topic pills' toggle by default in Appearance settings",
                    "Added an info note under Focus history calendar: 'Long press any date to edit the time manually'"
                )
            ),
            ReleaseNote(
                version = "v2.0.8",
                date = "Previous",
                notes = listOf(
                    "Manual focus input now records newly added time into the exact current quarter of the day (Q1-Q4), matching real timer behavior",
                    "Earlier quarters' real recorded timestamps remain intact when adding or reducing manual time",
                    "Focus breakdown charts now accurately reflect when you actually studied"
                )
            ),
            ReleaseNote(
                version = "v2.0.7",
                date = "Previous",
                notes = listOf(
                    "Moved 'Check for updates' inside the Auto update hero card with rotating CSchron cookie badge",
                    "Two-way topic sync: switching topics on Stats also updates the Home/Timer topic when idle",
                    "Added 'Other apps from CS' and 'Web apps' sections at the bottom of About",
                    "Swipe down (pull-to-refresh) on Stats switches back to Overall with bounce & shuffle heading animation",
                    "Tapping a topic pill in Topics stats opens a standalone topic-colored calendar bottom sheet",
                    "Added 'Monochrome topic pills' toggle in Appearance settings",
                    "Added 'Immersive mode' toggle in Appearance to hide status bar & bottom gesture bar",
                    "Updated top Settings promo label to 'CSchron+'",
                    "Added serverless .csh backup UI with WorkManager auto-backup (6h, 12h, Daily, Weekly, On change)",
                    "Added 'Disable battery optimization' exemption card for reliable background auto-backup"
                )
            ),
            ReleaseNote(
                version = "v2.0.6",
                date = "Previous",
                notes = listOf(
                    "Daily focus goal ring now consistently tracks overall combined focus time across all topic pages",
                    "Added 'Topics stats' card below Lifetime on Overall stats with colored pills, rotating 7-sided streak cookie, and all-time study totals",
                    "Added 'Default start page' card switcher (Home | Stats) in Appearance settings",
                    "Removed leading '0' from Hours & Minutes input boxes (now shows faint placeholder)",
                    "Added 'Open focus input on launch' toggle in Appearance settings (disabled by default)"
                )
            ),
            ReleaseNote(
                version = "v2.0.5",
                date = "Previous",
                notes = listOf(
                    "Fixed per-topic manual input saving directly to the selected topic instead of falling back to Overall",
                    "Individual topic edits now sync automatically with Overall analytics, totals, charts, and streaks"
                )
            ),
            ReleaseNote(
                version = "v2.0.4",
                date = "Previous",
                notes = listOf(
                    "Real GitHub auto-updater on launch + manual Check for updates button",
                    "Fullscreen Material 3 Expressive update dialog with live wavy download bar",
                    "Direct in-app APK installer via FileProvider + REQUEST_INSTALL_PACKAGES",
                    "Material update notification with wavy cookie badge & one-tap Download action",
                    "Per-topic SQL filtering in Stats with 'Overall' default topic",
                    "Auto-sync active Timer topic to Stats topic & adaptive SeededTheme colors",
                    "Daily focus goal progress ring & streak pill strip below Focus/Break cards",
                    "Cumulative quick-add chips (+15m, +25m, +1h) in manual edit bottom sheet",
                    "Hidden bottom floating nav bar on all sub-pages",
                    "Rebranded backup filename to cschron-backup-<timestamp>.db with remembered folder"
                )
            ),
            ReleaseNote(
                version = "v2.0.3",
                date = "Previous",
                notes = listOf(
                    "Added Updates and releases tab below About with primary hero card & Auto update toggle",
                    "Added expandable Material 3 Expressive Changelog card with release notes",
                    "Redesigned manual stats editor bottom sheet with expressive time input boxes",
                    "Fixed crash when saving manual focus/break edits (synthetic topicId = -1)",
                    "CSchron branding now stays visible on the home screen until the timer starts"
                )
            ),
            ReleaseNote(
                version = "v2.0.2",
                date = "Previous",
                notes = listOf(
                    "Rebranded app to CSchron (com.ehsaan.chron)",
                    "Flipped timer ring animation (wavy on Focus, plain on Break) with Appearance toggle",
                    "Added pencil icon on Stats Focus & Break cards for manual editing",
                    "Added long-press bottom sheet on Focus history calendar dates",
                    "Added minimalist CSchron line-art adaptive icon",
                    "Updated About page developer, GitHub, social, and support links"
                )
            ),
            ReleaseNote(
                version = "v2.0.1",
                date = "Upstream Base",
                notes = listOf(
                    "Original Tomato v2.0.1 Material 3 Expressive base",
                    "Focus & break timer, topics, stats charts, widgets, and backup/restore"
                )
            )
        )
    }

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
                            stringResource(Res.string.updates_and_releases),
                            fontFamily = LocalAppFonts.current.topBarTitle
                        )
                    },
                    subtitle = {
                        Text(stringResource(Res.string.app_name))
                    },
                    navigationIcon = {
                        if (!widthExpanded) {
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = insets,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }

                // High-saturation primary Material 3 Expressive Hero Card with Auto-update toggle
                item {
                    Card(
                        shape = shapes.extraLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .graphicsLayer { rotationZ = cookieRotation }
                                            .background(
                                                colorScheme.onPrimary,
                                                MaterialShapes.Cookie12Sided.toShape()
                                            )
                                    )
                                    Icon(
                                        painterResource(Res.drawable.ic_launcher_monochrome),
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${stringResource(Res.string.app_name)} v${BuildKonfig.VERSION_NAME}",
                                        style = typography.titleLarge,
                                        fontFamily = LocalAppFonts.current.topBarTitle,
                                        color = colorScheme.onPrimary
                                    )
                                    Text(
                                        text = stringResource(Res.string.up_to_date),
                                        style = typography.bodyMedium,
                                        color = colorScheme.onPrimary.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            HorizontalDivider(
                                color = colorScheme.onPrimary.copy(alpha = 0.2f)
                            )

                            Spacer(Modifier.height(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shapes.large)
                                    .clickable {
                                        val next = !settingsState.autoUpdate
                                        haptic.performToggle(next)
                                        onAction(SettingsAction.SaveAutoUpdate(next))
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(Res.string.auto_update),
                                        style = typography.titleMedium,
                                        color = colorScheme.onPrimary
                                    )
                                    Text(
                                        text = stringResource(Res.string.auto_update_desc),
                                        style = typography.bodySmall,
                                        color = colorScheme.onPrimary.copy(alpha = 0.8f)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Switch(
                                    checked = settingsState.autoUpdate,
                                    onCheckedChange = {
                                        haptic.performToggle(it)
                                        onAction(SettingsAction.SaveAutoUpdate(it))
                                    },
                                    thumbContent = {
                                        Icon(
                                            painter = painterResource(
                                                if (settingsState.autoUpdate) Res.drawable.check
                                                else Res.drawable.clear
                                            ),
                                            contentDescription = null,
                                            modifier = Modifier.size(SwitchDefaults.IconSize)
                                        )
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = colorScheme.primary,
                                        checkedTrackColor = colorScheme.onPrimary,
                                        checkedIconColor = colorScheme.onPrimary,
                                        uncheckedThumbColor = colorScheme.onPrimary.copy(alpha = 0.85f),
                                        uncheckedTrackColor = colorScheme.primaryContainer.copy(alpha = 0.35f),
                                        uncheckedBorderColor = colorScheme.onPrimary.copy(alpha = 0.6f)
                                    )
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    if (!isCheckingUpdate) {
                                        isCheckingUpdate = true
                                        activeUpdateInfo = UpdateInfo(
                                            latestVersion = BuildKonfig.VERSION_NAME,
                                            currentVersion = BuildKonfig.VERSION_NAME,
                                            isUpdateAvailable = false,
                                            releaseNotes = "",
                                            htmlUrl = "https://github.com/csehsaan/cschron/releases",
                                            apkDownloadUrl = null
                                        )
                                        scope.launch {
                                            val result = UpdateChecker.checkForUpdates(BuildKonfig.VERSION_NAME)
                                            isCheckingUpdate = false
                                            if (result != null) {
                                                activeUpdateInfo = result
                                            }
                                        }
                                    }
                                },
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colorScheme.onPrimary,
                                    contentColor = colorScheme.primary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = if (isCheckingUpdate) "Checking..." else "Check for updates",
                                    style = typography.labelLarge
                                )
                            }
                        }
                    }
                }

                // Expandable Changelog Card
                item {
                    Card(
                        shape = shapes.extraLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = listItemColors.containerColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { changelogExpanded = !changelogExpanded }
                                    .padding(horizontal = 20.dp, vertical = 18.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(Res.string.changelog),
                                        style = typography.titleLarge,
                                        fontFamily = LocalAppFonts.current.topBarTitle,
                                        color = colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(Res.string.changelog_desc),
                                        style = typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    painter = painterResource(Res.drawable.arrow_down),
                                    contentDescription = null,
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.rotate(arrowRotation)
                                )
                            }

                            AnimatedVisibility(
                                visible = changelogExpanded,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp)
                                        .padding(bottom = 20.dp)
                                ) {
                                    releaseNotes.forEachIndexed { idx, release ->
                                        if (idx > 0) {
                                            HorizontalDivider(
                                                color = colorScheme.outlineVariant
                                            )
                                        }
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = release.version,
                                                    style = typography.titleMedium,
                                                    color = colorScheme.primary
                                                )
                                                Text(
                                                    text = "• ${release.date}",
                                                    style = typography.labelMedium,
                                                    color = colorScheme.onSurfaceVariant
                                                )
                                            }
                                            release.notes.forEach { note ->
                                                Text(
                                                    text = "• $note",
                                                    style = typography.bodyMedium,
                                                    color = colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // GitHub Releases link
                item {
                    SegmentedListItem(
                        onClick = {
                            uriHandler.openUri("https://github.com/csehsaan/cschron/releases")
                        },
                        content = { Text("GitHub Releases") },
                        supportingContent = { Text("github.com/csehsaan/cschron/releases") },
                        trailingContent = {
                            Icon(painterResource(Res.drawable.open_in_browser), null)
                        },
                        shapes = segmentedListItemShapes(0, 1),
                        colors = listItemColors
                    )
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }

    activeUpdateInfo?.let { info ->
        UpdateFullScreenDialog(
            updateInfo = info,
            isChecking = isCheckingUpdate,
            onDismiss = {
                activeUpdateInfo = null
                isCheckingUpdate = false
            }
        )
    }
}

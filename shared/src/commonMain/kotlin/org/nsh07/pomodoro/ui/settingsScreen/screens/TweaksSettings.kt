/*
 * Copyright (c) 2027 CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.ui.settingsScreen.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.nsh07.pomodoro.ui.mergePaddingValues
import org.nsh07.pomodoro.ui.performToggle
import org.nsh07.pomodoro.ui.settingsScreen.viewModel.SettingsAction
import org.nsh07.pomodoro.ui.settingsScreen.viewModel.SettingsState
import org.nsh07.pomodoro.ui.theme.CustomColors.detailPaneTopBarColors
import org.nsh07.pomodoro.ui.theme.CustomColors.listItemColors
import org.nsh07.pomodoro.ui.theme.CustomColors.switchColors
import org.nsh07.pomodoro.ui.theme.CustomColors.topBarColors
import org.nsh07.pomodoro.ui.theme.LocalAppFonts
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.PANE_MAX_WIDTH
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.segmentedListItemShapes
import org.nsh07.pomodoro.ui.topBarWindowInsets
import tomato.shared.generated.resources.Res
import tomato.shared.generated.resources.arrow_back
import tomato.shared.generated.resources.back
import tomato.shared.generated.resources.check
import tomato.shared.generated.resources.clear
import tomato.shared.generated.resources.settings
import tomato.shared.generated.resources.tweaks

@Composable
fun TweaksSettings(
    settingsState: SettingsState,
    contentPadding: PaddingValues,
    onAction: (SettingsAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val widthExpanded = currentWindowAdaptiveInfoV2()
        .windowSizeClass
        .isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND)

    val barColors = if (widthExpanded) detailPaneTopBarColors else topBarColors

    var preset1Text by remember(settingsState.quickAddPreset1) {
        mutableStateOf(settingsState.quickAddPreset1.toString())
    }
    var preset2Text by remember(settingsState.quickAddPreset2) {
        mutableStateOf(settingsState.quickAddPreset2.toString())
    }
    var preset3Text by remember(settingsState.quickAddPreset3) {
        mutableStateOf(settingsState.quickAddPreset3.toString())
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
                            stringResource(Res.string.tweaks),
                            fontFamily = LocalAppFonts.current.topBarTitle
                        )
                    },
                    subtitle = {
                        Text(stringResource(Res.string.settings))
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
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = insets,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                item { Spacer(Modifier.height(14.dp)) }

                // Custom quick-add presets card
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.extraLarge)
                            .background(listItemColors.containerColor)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Manual quick-add presets",
                            style = typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "Customize the 3 quick-add buttons (in minutes) shown in the manual focus & break edit panel",
                            style = typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                Triple(preset1Text, "1st (m)") { input: String ->
                                    if (input.all { it.isDigit() } && input.length <= 3) {
                                        preset1Text = input
                                        input.toIntOrNull()?.takeIf { it > 0 }?.let {
                                            onAction(SettingsAction.SaveQuickAddPreset1(it))
                                        }
                                    }
                                },
                                Triple(preset2Text, "2nd (m)") { input: String ->
                                    if (input.all { it.isDigit() } && input.length <= 3) {
                                        preset2Text = input
                                        input.toIntOrNull()?.takeIf { it > 0 }?.let {
                                            onAction(SettingsAction.SaveQuickAddPreset2(it))
                                        }
                                    }
                                },
                                Triple(preset3Text, "3rd (m)") { input: String ->
                                    if (input.all { it.isDigit() } && input.length <= 3) {
                                        preset3Text = input
                                        input.toIntOrNull()?.takeIf { it > 0 }?.let {
                                            onAction(SettingsAction.SaveQuickAddPreset3(it))
                                        }
                                    }
                                }
                            ).forEach { (value, label, onChange) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(68.dp)
                                            .clip(shapes.largeIncreased)
                                            .background(colorScheme.surfaceContainerHighest)
                                    ) {
                                        BasicTextField(
                                            value = value,
                                            onValueChange = onChange,
                                            singleLine = true,
                                            textStyle = TextStyle(
                                                fontFamily = typography.bodyLarge.fontFamily,
                                                fontSize = 28.sp,
                                                color = colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            cursorBrush = SolidColor(colorScheme.primary),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 6.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = label,
                                        style = typography.labelMedium,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }

                item {
                    SegmentedListItem(
                        onClick = {
                            val next = !settingsState.openFocusInputOnLaunch
                            haptic.performToggle(next)
                            onAction(SettingsAction.SaveOpenFocusInputOnLaunch(next))
                        },
                        content = { Text("Open focus input on launch") },
                        supportingContent = { Text("Show the manual focus edit sheet every time CSchron opens") },
                        trailingContent = {
                            Switch(
                                checked = settingsState.openFocusInputOnLaunch,
                                onCheckedChange = {
                                    haptic.performToggle(it)
                                    onAction(SettingsAction.SaveOpenFocusInputOnLaunch(it))
                                },
                                thumbContent = {
                                    Icon(
                                        painter = painterResource(
                                            if (settingsState.openFocusInputOnLaunch) Res.drawable.check
                                            else Res.drawable.clear
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.size(SwitchDefaults.IconSize),
                                    )
                                },
                                colors = switchColors
                            )
                        },
                        colors = listItemColors,
                        shapes = segmentedListItemShapes(0, 5)
                    )
                }

                item {
                    SegmentedListItem(
                        onClick = {
                            val next = !settingsState.monochromeTopicPills
                            haptic.performToggle(next)
                            onAction(SettingsAction.SaveMonochromeTopicPills(next))
                        },
                        content = { Text("Monochrome topic pills") },
                        supportingContent = { Text("Remove topic colors from pills in the Topics stats card") },
                        trailingContent = {
                            Switch(
                                checked = settingsState.monochromeTopicPills,
                                onCheckedChange = {
                                    haptic.performToggle(it)
                                    onAction(SettingsAction.SaveMonochromeTopicPills(it))
                                },
                                thumbContent = {
                                    Icon(
                                        painter = painterResource(
                                            if (settingsState.monochromeTopicPills) Res.drawable.check
                                            else Res.drawable.clear
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.size(SwitchDefaults.IconSize),
                                    )
                                },
                                colors = switchColors
                            )
                        },
                        colors = listItemColors,
                        shapes = segmentedListItemShapes(1, 5)
                    )
                }

                item {
                    SegmentedListItem(
                        onClick = {
                            val next = !settingsState.immersiveMode
                            haptic.performToggle(next)
                            onAction(SettingsAction.SaveImmersiveMode(next))
                        },
                        content = { Text("Immersive mode") },
                        supportingContent = { Text("Hide the status bar and system navigation bar") },
                        trailingContent = {
                            Switch(
                                checked = settingsState.immersiveMode,
                                onCheckedChange = {
                                    haptic.performToggle(it)
                                    onAction(SettingsAction.SaveImmersiveMode(it))
                                },
                                thumbContent = {
                                    Icon(
                                        painter = painterResource(
                                            if (settingsState.immersiveMode) Res.drawable.check
                                            else Res.drawable.clear
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.size(SwitchDefaults.IconSize),
                                    )
                                },
                                colors = switchColors
                            )
                        },
                        colors = listItemColors,
                        shapes = segmentedListItemShapes(2, 5)
                    )
                }

                item {
                    SegmentedListItem(
                        onClick = {
                            val next = !settingsState.monochromeTotalCards
                            haptic.performToggle(next)
                            onAction(SettingsAction.SaveMonochromeTotalCards(next))
                        },
                        content = { Text("Monochrome total cards") },
                        supportingContent = { Text("Keep numbers monochrome in Weekly, Monthly, Yearly & Lifetime total cards") },
                        trailingContent = {
                            Switch(
                                checked = settingsState.monochromeTotalCards,
                                onCheckedChange = {
                                    haptic.performToggle(it)
                                    onAction(SettingsAction.SaveMonochromeTotalCards(it))
                                },
                                thumbContent = {
                                    Icon(
                                        painter = painterResource(
                                            if (settingsState.monochromeTotalCards) Res.drawable.check
                                            else Res.drawable.clear
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.size(SwitchDefaults.IconSize),
                                    )
                                },
                                colors = switchColors
                            )
                        },
                        colors = listItemColors,
                        shapes = segmentedListItemShapes(3, 5)
                    )
                }

                item {
                    SegmentedListItem(
                        onClick = {
                            val next = !settingsState.streakCookieAnimation
                            haptic.performToggle(next)
                            onAction(SettingsAction.SaveStreakCookieAnimation(next))
                        },
                        content = { Text("Streak cookie animation") },
                        supportingContent = { Text("Animate the rotating cookie badge on the Streak card") },
                        trailingContent = {
                            Switch(
                                checked = settingsState.streakCookieAnimation,
                                onCheckedChange = {
                                    haptic.performToggle(it)
                                    onAction(SettingsAction.SaveStreakCookieAnimation(it))
                                },
                                thumbContent = {
                                    Icon(
                                        painter = painterResource(
                                            if (settingsState.streakCookieAnimation) Res.drawable.check
                                            else Res.drawable.clear
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.size(SwitchDefaults.IconSize),
                                    )
                                },
                                colors = switchColors
                            )
                        },
                        colors = listItemColors,
                        shapes = segmentedListItemShapes(4, 5)
                    )
                }

                item { Spacer(Modifier.height(14.dp)) }

                item {
                    val cardLabels = remember {
                        mapOf(
                            "focus" to "Focus",
                            "break" to "Break",
                            "streak" to "Streak",
                            "this_week" to "This week",
                            "this_month" to "This month",
                            "this_year" to "This year",
                            "lifetime" to "Lifetime",
                            "topic_stats" to "Topic stats"
                        )
                    }
                    val allKeys = remember { cardLabels.keys.toList() }
                    val currentOrder = remember(settingsState.statsCardOrder) {
                        val parsed = settingsState.statsCardOrder
                            .split(",")
                            .map { it.trim() }
                            .filter { it in cardLabels }
                            .distinct()
                        parsed + allKeys.filterNot { it in parsed }
                    }
                    val hiddenSet = remember(settingsState.hiddenStatsCards) {
                        settingsState.hiddenStatsCards
                            .split(",")
                            .map { it.trim() }
                            .filter { it in cardLabels }
                            .toSet()
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.extraLarge)
                            .background(listItemColors.containerColor)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Stats page cards",
                            style = typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "Reorder or hide cards shown on the Stats page",
                            style = typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(2.dp))
                        currentOrder.forEachIndexed { index, key ->
                            val isVisible = key !in hiddenSet
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shapes.largeIncreased)
                                    .background(colorScheme.surfaceContainerHighest)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = cardLabels[key] ?: key,
                                    style = typography.bodyLarge,
                                    color = if (isVisible) colorScheme.onSurface
                                    else colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.weight(1f)
                                )
                                FilledTonalIconButton(
                                    onClick = {
                                        if (index > 0) {
                                            val updated = currentOrder.toMutableList()
                                            val tmp = updated[index - 1]
                                            updated[index - 1] = updated[index]
                                            updated[index] = tmp
                                            onAction(SettingsAction.SaveStatsCardOrder(updated.joinToString(",")))
                                        }
                                    },
                                    enabled = index > 0,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("▲", fontSize = 11.sp)
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        if (index < currentOrder.lastIndex) {
                                            val updated = currentOrder.toMutableList()
                                            val tmp = updated[index + 1]
                                            updated[index + 1] = updated[index]
                                            updated[index] = tmp
                                            onAction(SettingsAction.SaveStatsCardOrder(updated.joinToString(",")))
                                        }
                                    },
                                    enabled = index < currentOrder.lastIndex,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("▼", fontSize = 11.sp)
                                }
                                Switch(
                                    checked = isVisible,
                                    onCheckedChange = { show ->
                                        haptic.performToggle(show)
                                        val nextHidden = hiddenSet.toMutableSet()
                                        if (show) nextHidden.remove(key) else nextHidden.add(key)
                                        onAction(SettingsAction.SaveHiddenStatsCards(nextHidden.joinToString(",")))
                                    },
                                    colors = switchColors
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

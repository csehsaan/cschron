/*
 * Copyright (c) 2026 Nishant Mishra / Modified for CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 *
 * CSchron is free software: you can redistribute it and/or modify it under the terms of the GNU
 * General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package org.nsh07.pomodoro.ui.statsScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import org.nsh07.pomodoro.ui.theme.LocalAppFonts
import tomato.shared.generated.resources.Res
import tomato.shared.generated.resources.cancel
import tomato.shared.generated.resources.hours
import tomato.shared.generated.resources.minutes
import tomato.shared.generated.resources.save

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EditStatBottomSheet(
    title: String,
    initialMillis: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit,
    subtitle: String? = null,
    quickAddPresets: List<Int> = listOf(15, 25, 60),
    showQuarterSelector: Boolean = false,
    onQuarterSelected: (Int) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialTotalMinutes = (initialMillis / 60_000L).coerceAtLeast(0L)
    val initialHours = initialTotalMinutes / 60L
    val initialMinutes = initialTotalMinutes % 60L
    var hoursText by remember(initialMillis) { mutableStateOf(if (initialHours == 0L) "" else initialHours.toString()) }
    var minutesText by remember(initialMillis) { mutableStateOf(if (initialMinutes == 0L) "" else initialMinutes.toString()) }
    var selectedQuarter by remember {
        mutableStateOf(
            when (java.time.LocalTime.now().hour) {
                in 0..5 -> 1   // Night (Q1)
                in 6..11 -> 2  // Morn  (Q2)
                in 12..17 -> 3 // Aftn  (Q3)
                else -> 4      // Eve   (Q4)
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = colorScheme.surfaceContainerLow,
        shape = shapes.extraLarge
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = title,
                style = typography.headlineSmall,
                fontFamily = LocalAppFonts.current.topBarTitle,
                color = colorScheme.onSurface
            )
            if (subtitle != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = typography.labelLarge,
                    color = colorScheme.primary
                )
            }
            Spacer(Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ExpressiveTimeInputBox(
                    value = hoursText,
                    label = stringResource(Res.string.hours),
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 2) {
                            hoursText = input
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = ":",
                    style = typography.displaySmall,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 22.dp)
                )

                ExpressiveTimeInputBox(
                    value = minutesText,
                    label = stringResource(Res.string.minutes),
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 2) {
                            minutesText = input
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(18.dp))

            // Cumulative quick-add preset chips (+15m, +25m, +1h)
            val addMinutes: (Long) -> Unit = { deltaMinutes ->
                val currentHours = hoursText.toLongOrNull() ?: 0L
                val currentMinutes = minutesText.toLongOrNull() ?: 0L
                val newTotal = (currentHours * 60L + currentMinutes + deltaMinutes).coerceAtLeast(0L)
                hoursText = (newTotal / 60L).toString()
                minutesText = (newTotal % 60L).toString()
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                quickAddPresets.forEach { presetMin ->
                    val label = if (presetMin >= 60 && presetMin % 60 == 0) "+${presetMin / 60}h" else "+${presetMin}m"
                    FilledTonalButton(
                        onClick = { addMinutes(presetMin.toLong()) },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(label)
                    }
                }
            }

            if (showQuarterSelector) {
                Spacer(Modifier.height(12.dp))
                val brackets = remember {
                    listOf(
                        2 to "Morn",
                        3 to "Aftn",
                        4 to "Eve",
                        1 to "Night"
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    brackets.forEach { (quarter, label) ->
                        val selected = selectedQuarter == quarter
                        if (selected) {
                            Button(
                                onClick = {
                                    selectedQuarter = quarter
                                    onQuarterSelected(quarter)
                                },
                                shapes = ButtonDefaults.shapes(),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(label, maxLines = 1)
                            }
                        } else {
                            FilledTonalButton(
                                onClick = {
                                    selectedQuarter = quarter
                                    onQuarterSelected(quarter)
                                },
                                shapes = ButtonDefaults.shapes(),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(stringResource(Res.string.cancel))
                }
                Button(
                    onClick = {
                        val h = hoursText.toLongOrNull() ?: 0L
                        val m = minutesText.toLongOrNull() ?: 0L
                        val totalMillis = ((h * 60L) + m) * 60_000L
                        onSave(totalMillis)
                        onDismiss()
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(stringResource(Res.string.save))
                }
            }
        }
    }
}

@Composable
private fun ExpressiveTimeInputBox(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(shapes.largeIncreased)
                .background(colorScheme.surfaceContainerHighest)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = typography.bodyLarge.fontFamily,
                    fontSize = 40.sp,
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    fontFeatureSettings = "tnum"
                ),
                cursorBrush = SolidColor(colorScheme.primary),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                        if (value.isEmpty()) {
                            Text(
                                text = "0",
                                style = TextStyle(
                                    fontFamily = typography.bodyLarge.fontFamily,
                                    fontSize = 40.sp,
                                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                                    textAlign = TextAlign.Center,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            style = typography.labelMedium,
            color = colorScheme.onSurfaceVariant
        )
    }
}

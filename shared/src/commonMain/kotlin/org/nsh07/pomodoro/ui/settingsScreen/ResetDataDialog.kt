/*
 * Copyright (c) 2025-2026 Nishant Mishra / Modified for CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.ui.settingsScreen

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import org.nsh07.pomodoro.ui.performConfirm
import org.nsh07.pomodoro.ui.theme.TomatoTheme
import tomato.shared.generated.resources.Res
import tomato.shared.generated.resources.cancel
import tomato.shared.generated.resources.reset_data_dialog_text
import tomato.shared.generated.resources.reset_data_dialog_title

@Composable
fun ResetDataDialog(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    resetData: () -> Unit,
    onBackup: () -> Unit = {},
    onRestartApp: () -> Unit = onDismiss
) {
    val haptic = LocalHapticFeedback.current
    var didReset by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!didReset) onDismiss() },
        title = {
            Text(
                if (didReset) "All data cleared"
                else stringResource(Res.string.reset_data_dialog_title)
            )
        },
        text = {
            Text(
                if (didReset) "Restart CSchron to apply the reset cleanly."
                else stringResource(Res.string.reset_data_dialog_text)
            )
        },
        confirmButton = {
            if (!didReset) {
                TextButton(
                    onClick = {
                        haptic.performConfirm()
                        resetData()
                        didReset = true
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text("Reset all")
                }
            } else {
                TextButton(
                    onClick = {
                        haptic.performConfirm()
                        onRestartApp()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = colorScheme.primary
                    ),
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text("Restart app")
                }
            }
        },
        dismissButton = {
            if (!didReset) {
                TextButton(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(Res.string.cancel))
                }
            }
        },
        modifier = modifier
    )
}

@Preview
@Composable
fun PreviewResetDataDialog() {
    TomatoTheme {
        Surface {
            ResetDataDialog(
                onDismiss = {},
                resetData = {}
            )
        }
    }
}

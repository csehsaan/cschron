/*
 * Copyright (c) 2025-2026 Nishant Mishra / Modified for CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.ui.settingsScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import org.nsh07.pomodoro.ui.performConfirm
import org.nsh07.pomodoro.ui.theme.TomatoTheme
import tomato.shared.generated.resources.Res
import tomato.shared.generated.resources.cancel
import tomato.shared.generated.resources.reset_data_dialog_text
import tomato.shared.generated.resources.reset_data_dialog_title

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResetDataDialog(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    resetData: () -> Unit,
    onBackup: () -> Unit = {},
    onRestartApp: () -> Unit = onDismiss
) {
    val haptic = LocalHapticFeedback.current
    var didErase by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = { if (!didErase) onDismiss() },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 28.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colorScheme.errorContainer)
            ) {
                Text(
                    text = "!",
                    color = colorScheme.error,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.height(16.dp))

            if (!didErase) {
                Text(
                    text = stringResource(Res.string.reset_data_dialog_title),
                    textAlign = TextAlign.Center,
                    style = typography.headlineSmall,
                    color = colorScheme.onSurface
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(Res.string.reset_data_dialog_text),
                    textAlign = TextAlign.Center,
                    style = typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            haptic.performConfirm()
                            resetData()
                            didErase = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.error,
                            contentColor = colorScheme.onError
                        ),
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Remove")
                    }

                    FilledTonalButton(
                        onClick = {
                            onDismiss()
                            onBackup()
                        },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Backup")
                    }
                }

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.tertiary,
                        contentColor = colorScheme.onTertiary
                    ),
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(Res.string.cancel))
                }
            } else {
                Text(
                    text = "All data erased",
                    textAlign = TextAlign.Center,
                    style = typography.headlineSmall,
                    color = colorScheme.onSurface
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Please restart CSchron to finish clearing all stats and reload cleanly.",
                    textAlign = TextAlign.Center,
                    style = typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        haptic.performConfirm()
                        onRestartApp()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    ),
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Restart app")
                }
            }
        }
    }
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

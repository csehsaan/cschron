/*
 * Copyright (c) 2026 Nishant Mishra / Modified for CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 *
 * CSchron is free software: you can redistribute it and/or modify it under the terms of the GNU
 * General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package org.nsh07.pomodoro.ui.settingsScreen.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import org.nsh07.pomodoro.ui.theme.LocalAppFonts
import org.nsh07.pomodoro.utils.UpdateChecker
import org.nsh07.pomodoro.utils.UpdateInfo
import tomato.shared.generated.resources.Res
import tomato.shared.generated.resources.arrow_down
import tomato.shared.generated.resources.check
import tomato.shared.generated.resources.clear
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdateFullScreenDialog(
    updateInfo: UpdateInfo,
    onDismiss: () -> Unit,
    isChecking: Boolean = false
) {
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()

    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var downloadStatus by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !isDownloading,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            color = colorScheme.surface,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                // Top-right circular close button
                FilledTonalIconButton(
                    onClick = { if (!isDownloading) onDismiss() },
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colorScheme.surfaceContainerHigh,
                        contentColor = colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 24.dp)
                        .size(48.dp)
                ) {
                    Icon(
                        painterResource(Res.drawable.clear),
                        contentDescription = "Close"
                    )
                }

                // Center hero section
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(bottom = 48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(164.dp)
                            .background(
                                color = if (updateInfo.isUpdateAvailable) colorScheme.primaryContainer
                                else colorScheme.secondaryContainer,
                                shape = MaterialShapes.Cookie12Sided.toShape()
                            )
                    ) {
                        Icon(
                            painter = painterResource(
                                if (updateInfo.isUpdateAvailable) Res.drawable.arrow_down
                                else Res.drawable.check
                            ),
                            contentDescription = null,
                            tint = if (updateInfo.isUpdateAvailable) colorScheme.onPrimaryContainer
                            else colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(64.dp)
                        )
                    }

                    Spacer(Modifier.height(32.dp))

                    Text(
                        text = when {
                            isChecking -> "Checking for updates..."
                            updateInfo.isUpdateAvailable -> "Update available!"
                            else -> "You're up to date!"
                        },
                        style = typography.headlineLarge,
                        fontFamily = LocalAppFonts.current.topBarTitle,
                        color = colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = when {
                            isChecking -> "Connecting to GitHub Releases..."
                            updateInfo.isUpdateAvailable ->
                                "CSchron v${updateInfo.latestVersion} is available (installed v${updateInfo.currentVersion})."
                            else -> "CSchron v${updateInfo.currentVersion} is the latest version."
                        },
                        style = typography.bodyLarge,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    AnimatedVisibility(visible = isChecking || isDownloading || downloadStatus != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 28.dp, start = 16.dp, end = 16.dp)
                        ) {
                            if (isDownloading) {
                                LinearWavyProgressIndicator(
                                    progress = { downloadProgress },
                                    color = colorScheme.primary,
                                    trackColor = colorScheme.primaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "${(downloadProgress * 100).toInt()}%",
                                    style = typography.labelLarge,
                                    color = colorScheme.primary
                                )
                            } else if (isChecking) {
                                LinearWavyProgressIndicator(
                                    color = colorScheme.primary,
                                    trackColor = colorScheme.primaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            downloadStatus?.let { status ->
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = status,
                                    style = typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Bottom split pill buttons (matches screenshot style)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    val leftShape = RoundedCornerShape(
                        topStart = 28.dp,
                        bottomStart = 28.dp,
                        topEnd = 6.dp,
                        bottomEnd = 6.dp
                    )
                    val rightShape = RoundedCornerShape(
                        topStart = 6.dp,
                        bottomStart = 6.dp,
                        topEnd = 28.dp,
                        bottomEnd = 28.dp
                    )

                    Button(
                        onClick = {
                            val apkUrl = updateInfo.apkDownloadUrl
                            if (updateInfo.isUpdateAvailable && apkUrl != null && !isDownloading) {
                                isDownloading = true
                                downloadProgress = 0f
                                downloadStatus = "Downloading CSchron v${updateInfo.latestVersion}..."
                                scope.launch {
                                    val savedFile = downloadApkWithProgress(
                                        apkUrl = apkUrl,
                                        version = updateInfo.latestVersion,
                                        onProgress = { progress -> downloadProgress = progress }
                                    )
                                    isDownloading = false
                                    if (savedFile != null) {
                                        val launched = UpdateChecker.onInstallApk?.invoke(savedFile) ?: false
                                        if (launched) {
                                            downloadStatus = "Opening installer..."
                                        } else {
                                            downloadStatus = "Downloaded! Opening release page to install."
                                            uriHandler.openUri(apkUrl)
                                        }
                                    } else {
                                        downloadStatus = "Opening browser download..."
                                        uriHandler.openUri(apkUrl)
                                    }
                                }
                            } else {
                                uriHandler.openUri(updateInfo.htmlUrl)
                            }
                        },
                        enabled = !isChecking && !isDownloading,
                        shape = leftShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        Text(
                            text = if (updateInfo.isUpdateAvailable) "Download" else "Releases",
                            style = typography.labelLarge
                        )
                    }

                    Button(
                        onClick = onDismiss,
                        enabled = !isDownloading,
                        shape = rightShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.secondaryContainer,
                            contentColor = colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        Text(
                            text = "Close",
                            style = typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

private suspend fun downloadApkWithProgress(
    apkUrl: String,
    version: String,
    onProgress: (Float) -> Unit
): File? = withContext(Dispatchers.IO) {
    var connection: HttpURLConnection? = null
    try {
        val url = URL(apkUrl)
        connection = (url.openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 10_000
            readTimeout = 20_000
            setRequestProperty("User-Agent", "CSchron/$version")
        }
        if (connection.responseCode !in 200..299) return@withContext null

        val contentLength = connection.contentLengthLong
        val outFile = File(System.getProperty("java.io.tmpdir"), "CSchron-v$version.apk")

        connection.inputStream.use { input ->
            FileOutputStream(outFile).use { output ->
                val buffer = ByteArray(8 * 1024)
                var totalRead = 0L
                var bytesRead: Int
                while (input.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                    totalRead += bytesRead
                    if (contentLength > 0L) {
                        val progress = (totalRead.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f)
                        withContext(Dispatchers.Main) {
                            onProgress(progress)
                        }
                    }
                }
            }
        }
        outFile
    } catch (_: Exception) {
        null
    } finally {
        connection?.disconnect()
    }
}

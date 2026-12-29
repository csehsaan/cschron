/*
 * Copyright (c) 2026 Nishant Mishra / Modified for CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 *
 * CSchron is free software: you can redistribute it and/or modify it under the terms of the GNU
 * General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package org.nsh07.pomodoro.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val latestVersion: String,
    val currentVersion: String,
    val isUpdateAvailable: Boolean,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?
)

object UpdateChecker {
    private const val RELEASES_API_URL =
        "https://api.github.com/repos/csehsaan/cschron/releases/latest"

    /** Optional platform callback to post a system notification when an update is found. */
    var onUpdateFound: ((UpdateInfo) -> Unit)? = null

    /** Optional platform callback to launch the Android package installer for a downloaded APK. */
    var onInstallApk: ((java.io.File) -> Boolean)? = null

    /**
     * Fetches the latest GitHub release and compares its semantic version against [currentVersion].
     * Returns null if the network request fails or cannot be parsed.
     */
    suspend fun checkForUpdates(currentVersion: String): UpdateInfo? =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(RELEASES_API_URL)
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "CSchron/$currentVersion")
                }

                if (connection.responseCode !in 200..299) return@withContext null

                val body = BufferedReader(InputStreamReader(connection.inputStream)).use {
                    it.readText()
                }

                val tagName = extractJsonString(body, "tag_name") ?: return@withContext null
                val htmlUrl = extractJsonString(body, "html_url")
                    ?: "https://github.com/csehsaan/cschron/releases"
                val releaseNotes = extractJsonString(body, "body")?.replace("\\n", "\n") ?: ""
                val apkUrl = extractApkDownloadUrl(body)

                val cleanLatest = tagName.removePrefix("v").removePrefix("V").trim()
                val cleanCurrent = currentVersion.removePrefix("v").removePrefix("V").trim()
                val updateAvailable = isNewerVersion(cleanLatest, cleanCurrent)

                UpdateInfo(
                    latestVersion = cleanLatest,
                    currentVersion = cleanCurrent,
                    isUpdateAvailable = updateAvailable,
                    releaseNotes = releaseNotes,
                    htmlUrl = htmlUrl,
                    apkDownloadUrl = apkUrl
                )
            } catch (_: Exception) {
                null
            } finally {
                connection?.disconnect()
            }
        }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    private fun extractJsonString(json: String, key: String): String? {
        val pattern = Regex(""""$key"\s*:\s*"((?:\\.|[^"\\])*)"""")
        return pattern.find(json)?.groupValues?.getOrNull(1)
    }

    private fun extractApkDownloadUrl(json: String): String? {
        val pattern = Regex(""""browser_download_url"\s*:\s*"([^"]*\.apk[^"]*)"""")
        return pattern.find(json)?.groupValues?.getOrNull(1)
    }
}

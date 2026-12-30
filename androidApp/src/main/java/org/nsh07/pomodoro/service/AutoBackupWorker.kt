/*
 * Copyright (c) 2026 Nishant Mishra / Modified for CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.service

import android.content.Context
import android.provider.DocumentsContract
import androidx.core.net.toUri
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class AutoBackupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val uriStr = prefs.getString(KEY_BACKUP_FOLDER_URI, null) ?: return Result.success()

        return try {
            val treeUri = uriStr.toUri()
            val documentId = DocumentsContract.getTreeDocumentId(treeUri)
            val parentDocumentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)

            val dbName = applicationContext.databaseList()
                .firstOrNull { !it.endsWith("-wal") && !it.endsWith("-shm") && !it.endsWith("-journal") }
                ?: return Result.success()
            val dbFile = applicationContext.getDatabasePath(dbName)
            if (!dbFile.exists()) return Result.success()

            val fileName = "cschron-auto-backup.csh"
            val fileUri = DocumentsContract.createDocument(
                applicationContext.contentResolver,
                parentDocumentUri,
                "application/octet-stream",
                fileName
            )

            fileUri?.let {
                applicationContext.contentResolver.openOutputStream(it)?.use { output ->
                    FileInputStream(dbFile).use { input ->
                        input.copyTo(output)
                    }
                }
            }

            val stamp = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date())
            prefs.edit().putString(KEY_LAST_SYNC, stamp).apply()
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "cschron_auto_backup"
        private const val PREFS_NAME = "cschron_backup_prefs"
        private const val KEY_BACKUP_FOLDER_URI = "backup_folder_uri"
        private const val KEY_LAST_SYNC = "last_backup_timestamp"

        fun schedule(context: Context, frequency: String) {
            val intervalMinutes = when (frequency) {
                "6h" -> 6L * 60L
                "12h" -> 12L * 60L
                "Daily" -> 24L * 60L
                "Weekly" -> 7L * 24L * 60L
                "On change" -> 15L // WorkManager minimum periodic interval
                else -> 24L * 60L
            }

            val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(
                intervalMinutes,
                TimeUnit.MINUTES
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
        }
    }
}

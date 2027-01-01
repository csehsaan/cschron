/*
 * Copyright (c) 2027 CSchron by EHSAAN ULLAH
 *
 * Serverless auto-backup helper (.csh) based on the Storage Access Framework blueprint.
 */

package org.nsh07.pomodoro.service

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AutoBackupHelper {
    private const val PREFS_NAME = "cschron_backup_prefs"
    private const val KEY_URI = "auto_backup_uri"
    private const val KEY_ENABLED = "auto_backup_enabled"
    private const val KEY_LAST_SYNC = "auto_backup_last_sync"
    private const val KEY_FREQUENCY = "auto_backup_frequency"

    private val SQLITE_MAGIC = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)

    val FREQUENCIES = listOf("6h", "12h", "Daily", "Weekly", "On change")

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun savedUri(context: Context): Uri? =
        prefs(context).getString(KEY_URI, null)?.takeIf { it.isNotBlank() }?.toUri()

    fun isEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENABLED, false) && savedUri(context) != null

    fun lastSync(context: Context): String =
        prefs(context).getString(KEY_LAST_SYNC, "Never synced") ?: "Never synced"

    fun frequency(context: Context): String =
        prefs(context).getString(KEY_FREQUENCY, "On change") ?: "On change"

    fun setFrequency(context: Context, value: String) {
        prefs(context).edit().putString(KEY_FREQUENCY, value).apply()
    }

    fun saveLinkedUri(context: Context, uri: Uri) {
        runCatching {
            val flags =
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        }
        prefs(context).edit()
            .putString(KEY_URI, uri.toString())
            .putBoolean(KEY_ENABLED, true)
            .apply()
    }

    fun clearLinkedUri(context: Context) {
        prefs(context).edit()
            .putString(KEY_URI, "")
            .putBoolean(KEY_ENABLED, false)
            .apply()
    }

    fun createDocumentIntent(fileName: String = "cschron-auto-backup.csh"): Intent =
        Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_TITLE, fileName)
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        }

    fun openDocumentIntent(): Intent =
        Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        }

    private fun findMainDbFile(context: Context): File? {
        val dbName = context.databaseList()
            .firstOrNull {
                !it.endsWith("-wal") &&
                    !it.endsWith("-shm") &&
                    !it.endsWith("-journal") &&
                    !it.contains("androidx.work")
            } ?: return null
        val file = context.getDatabasePath(dbName)
        return file.takeIf { it.exists() }
    }

    suspend fun syncNow(context: Context): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val uri = savedUri(context) ?: error("No backup file linked yet")
            val dbFile = findMainDbFile(context) ?: error("Database file not found")

            context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                FileInputStream(dbFile).use { input ->
                    input.copyTo(output)
                }
            } ?: error("Cannot write to linked backup file")

            val stamp =
                SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date())
            prefs(context).edit().putString(KEY_LAST_SYNC, stamp).apply()
            stamp
        }
    }

    suspend fun restoreFromUri(context: Context, uri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val dbFile = findMainDbFile(context) ?: error("Database file not found")
                val tempFile = File(context.cacheDir, "cschron_auto_restore_temp.db")
                try {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                        }
                    } ?: error("Cannot read backup file")

                    if (!isValidSqliteFile(tempFile)) {
                        error("Selected file is not a valid CSchron (.csh) backup")
                    }

                    File("${dbFile.path}-wal").delete()
                    File("${dbFile.path}-shm").delete()
                    File("${dbFile.path}-journal").delete()

                    FileInputStream(tempFile).use { input ->
                        FileOutputStream(dbFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    Unit
                } finally {
                    tempFile.delete()
                }
            }
        }

    private fun isValidSqliteFile(file: File): Boolean {
        if (!file.exists() || file.length() < 16L) return false
        val header = ByteArray(16)
        FileInputStream(file).use { input ->
            if (input.read(header) != 16) return false
        }
        return header.contentEquals(SQLITE_MAGIC)
    }
}

/*
 * Copyright (c) 2026 Nishant Mishra / Modified for CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.data

import android.content.Context
import android.content.Intent
import android.provider.DocumentsContract
import androidx.core.net.toUri
import androidx.room3.RoomRawQuery
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.nsh07.pomodoro.BuildKonfig
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AndroidBackupRestoreManager(
    private val database: AppDatabase,
    private val systemDao: SystemDao,
    private val context: Context
) : BackupRestoreManager {

    fun getSavedBackupFolderUri(): String? =
        context.getSharedPreferences(BACKUP_PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BACKUP_FOLDER_URI, null)
            ?.takeIf { it.isNotBlank() }

    /**
     * Exports a `.db` backup directly to the previously remembered folder URI
     * without prompting the user to pick a folder again.
     * Returns `false` if no folder has been saved yet.
     */
    suspend fun performBackupToSavedFolder(): Boolean {
        val savedUri = getSavedBackupFolderUri() ?: return false
        performBackup(PlatformFile(savedUri))
        return true
    }

    override suspend fun performBackup(directory: PlatformFile) {
        withContext(Dispatchers.IO) {
            systemDao.checkpoint(RoomRawQuery("PRAGMA wal_checkpoint(FULL)"))

            val dbName = BuildKonfig.DATABASE_NAME
            val dbFile = context.getDatabasePath(dbName)
            if (!dbFile.exists()) {
                throw IllegalStateException("Database file not found: $dbName")
            }

            val treeUri = directory.path.toUri()
            try {
                context.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Provider may already hold permission or not support persistable grants
            }

            val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(Date())
            val fileName = "cschron-backup-$stamp.db"

            val documentId = DocumentsContract.getTreeDocumentId(treeUri)
            val parentDocumentUri =
                DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)

            val fileUri = DocumentsContract.createDocument(
                context.contentResolver,
                parentDocumentUri,
                "application/octet-stream",
                fileName
            ) ?: throw IllegalStateException("Could not create backup file in selected folder")

            context.contentResolver.openOutputStream(fileUri, "w")?.use { output ->
                FileInputStream(dbFile).use { input ->
                    input.copyTo(output)
                }
            } ?: throw IllegalStateException("Could not open backup output stream")

            val displayStamp = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date())
            context.getSharedPreferences(BACKUP_PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_BACKUP_FOLDER_URI, treeUri.toString())
                .putString(KEY_LAST_SYNC, displayStamp)
                .apply()
        }
    }

    override suspend fun performRestore(file: PlatformFile?) {
        if (file == null) return
        withContext(Dispatchers.IO) {
            val dbName = BuildKonfig.DATABASE_NAME
            val dbFile = context.getDatabasePath(dbName)
            val parentDir = dbFile.parentFile
            if (parentDir != null && !parentDir.exists()) parentDir.mkdirs()

            // Stage restore into a temp file first so a corrupt/invalid file never destroys user data
            val tempFile = File(context.cacheDir, "cschron_restore_temp.db")
            try {
                context.contentResolver.openInputStream(file.path.toUri())?.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: throw IllegalStateException("Could not read selected backup file")

                if (!isValidSqliteFile(tempFile)) {
                    throw IllegalArgumentException("Selected file is not a valid CSchron (.db) backup")
                }

                database.close()

                File("${dbFile.path}-wal").delete()
                File("${dbFile.path}-shm").delete()
                File("${dbFile.path}-journal").delete()

                FileInputStream(tempFile).use { input ->
                    FileOutputStream(dbFile).use { output ->
                        input.copyTo(output)
                    }
                }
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

    override fun restartApp() {
        val packageManager = context.packageManager
        val intent = packageManager.getLaunchIntentForPackage(context.packageName)
        val componentName = intent?.component

        val mainIntent = Intent.makeRestartActivityTask(componentName)
        mainIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)

        context.startActivity(mainIntent)
        Runtime.getRuntime().exit(0)
    }

    companion object {
        private const val BACKUP_PREFS_NAME = "cschron_backup_prefs"
        private const val KEY_BACKUP_FOLDER_URI = "backup_folder_uri"
        private const val KEY_LAST_SYNC = "last_backup_timestamp"
        private val SQLITE_MAGIC = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
    }
}

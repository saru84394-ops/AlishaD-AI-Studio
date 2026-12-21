package com.anishad.ai

import java.io.File
import java.security.MessageDigest

data class NexusBackupResult(
    val success: Boolean,
    val originalPath: String,
    val backupPath: String?,
    val originalHash: String?,
    val backupHash: String?,
    val message: String
)

object NexusSafeFileManager {

    fun createBackup(
        sourcePath: String,
        backupPath: String
    ): NexusBackupResult {

        val source = File(sourcePath)
        val backup = File(backupPath)

        if (!source.isFile) {
            return failure(sourcePath, "Source file does not exist.")
        }

        if (backup.exists()) {
            return failure(
                sourcePath,
                "Backup destination already exists. Nothing was overwritten."
            )
        }

        return try {
            backup.parentFile?.let { parent ->
                if (!parent.exists() && !parent.mkdirs()) {
                    return failure(sourcePath, "Could not create backup directory.")
                }
            }

            source.copyTo(backup, overwrite = false)

            val originalHash = sha256(source)
            val backupHash = sha256(backup)

            if (originalHash != backupHash) {
                backup.delete()
                return failure(sourcePath, "Backup verification failed.")
            }

            NexusBackupResult(
                success = true,
                originalPath = source.absolutePath,
                backupPath = backup.absolutePath,
                originalHash = originalHash,
                backupHash = backupHash,
                message = "Backup created and SHA-256 verified."
            )
        } catch (error: Exception) {
            failure(
                sourcePath,
                "Backup failed: ${error.message ?: "Unknown error"}"
            )
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")

        file.inputStream().use { input ->
            val buffer = ByteArray(8192)

            while (true) {
                val count = input.read(buffer)
                if (count == -1) break
                digest.update(buffer, 0, count)
            }
        }

        return digest.digest().joinToString("") {
            "%02x".format(it)
        }
    }

    private fun failure(
        sourcePath: String,
        message: String
    ) = NexusBackupResult(
        success = false,
        originalPath = sourcePath,
        backupPath = null,
        originalHash = null,
        backupHash = null,
        message = message
    )
}

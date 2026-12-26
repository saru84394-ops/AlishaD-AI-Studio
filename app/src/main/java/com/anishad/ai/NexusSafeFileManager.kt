package com.anishad.ai

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest

data class NexusBackupResult(
    val success: Boolean,
    val originalPath: String,
    val backupPath: String?,
    val originalHash: String?,
    val backupHash: String?,
    val message: String
)

data class NexusBackupVerificationResult(
    val success: Boolean,
    val backupPath: String,
    val expectedHash: String?,
    val actualHash: String?,
    val message: String
)

data class NexusRestoreResult(
    val success: Boolean,
    val originalPath: String,
    val backupPath: String,
    val safetyBackupPath: String?,
    val restoredHash: String?,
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

        var stagedBackup: File? = null
        var destinationCreated = false

        return try {
            val parent = backup.absoluteFile.parentFile
                ?: return failure(sourcePath, "Invalid backup directory.")

            if (!parent.exists() && !parent.mkdirs()) {
                return failure(sourcePath, "Could not create backup directory.")
            }

            stagedBackup = File.createTempFile(".nexus-backup-", ".tmp", parent)
            copyAndSync(source, stagedBackup)

            val originalHash = sha256(source)
            val stagedHash = sha256(stagedBackup)

            if (originalHash != stagedHash) {
                return failure(sourcePath, "Backup verification failed.")
            }

            if (!backup.createNewFile()) {
                return failure(
                    sourcePath,
                    "Backup destination already exists. Nothing was overwritten."
                )
            }
            destinationCreated = true

            copyAndSync(stagedBackup, backup)

            val backupHash = sha256(backup)
            if (originalHash != backupHash) {
                return failure(sourcePath, "Final backup verification failed.")
            }

            destinationCreated = false

            NexusBackupResult(
                success = true,
                originalPath = source.canonicalPath,
                backupPath = backup.canonicalPath,
                originalHash = originalHash,
                backupHash = backupHash,
                message = "Backup created and SHA-256 verified."
            )
        } catch (error: Exception) {
            failure(
                sourcePath,
                "Backup failed: ${error.message ?: "Unknown error"}"
            )
        } finally {
            stagedBackup?.let { if (it.exists()) it.delete() }
            if (destinationCreated && backup.exists()) backup.delete()
        }
    }

    fun verifyBackup(
        backupPath: String,
        expectedHash: String
    ): NexusBackupVerificationResult {
        val backup = File(backupPath)

        if (!backup.isFile) {
            return verificationFailure(
                backupPath,
                expectedHash,
                "Backup file does not exist."
            )
        }

        if (!expectedHash.matches(Regex("[a-fA-F0-9]{64}"))) {
            return verificationFailure(
                backupPath,
                expectedHash,
                "A valid SHA-256 hash is required."
            )
        }

        return try {
            val actualHash = sha256(backup)
            val valid = actualHash.equals(expectedHash, ignoreCase = true)

            NexusBackupVerificationResult(
                success = valid,
                backupPath = backup.canonicalPath,
                expectedHash = expectedHash,
                actualHash = actualHash,
                message = if (valid) {
                    "Backup SHA-256 verification successful."
                } else {
                    "Backup hash mismatch. Restore is blocked."
                }
            )
        } catch (error: Exception) {
            verificationFailure(
                backupPath,
                expectedHash,
                "Verification failed: ${error.message ?: "Unknown error"}"
            )
        }
    }

    fun restoreBackup(
        originalPath: String,
        backupPath: String,
        expectedBackupHash: String,
        approvalConfirmed: Boolean
    ): NexusRestoreResult {
        val original = File(originalPath)
        val backup = File(backupPath)

        if (!approvalConfirmed) {
            return restoreFailure(
                originalPath,
                backupPath,
                "Approval required. No restore operation performed."
            )
        }

        if (!original.isFile) {
            return restoreFailure(
                originalPath,
                backupPath,
                "Original target file does not exist."
            )
        }

        if (!backup.isFile) {
            return restoreFailure(
                originalPath,
                backupPath,
                "Backup file does not exist."
            )
        }

        return try {
            val target = original.canonicalFile
            val source = backup.canonicalFile

            if (target == source) {
                return restoreFailure(
                    originalPath,
                    backupPath,
                    "Source backup and restore target must be different files."
                )
            }

            val parent = target.parentFile
                ?: return restoreFailure(
                    originalPath,
                    backupPath,
                    "Invalid restore target directory."
                )

            if (!parent.isDirectory || !parent.canWrite()) {
                return restoreFailure(
                    originalPath,
                    backupPath,
                    "Restore target directory is not writable."
                )
            }

            val verification = verifyBackup(
                source.path,
                expectedBackupHash
            )

            if (!verification.success) {
                return restoreFailure(
                    originalPath,
                    backupPath,
                    verification.message
                )
            }

            val originalHash = sha256(target)

            var safetyBackup: File? = null
            var stagedRestore: File? = null
            var displacedOriginal: File? = null
            var originalMoved = false

            try {
                safetyBackup = File.createTempFile(
                    ".nexus-safety-",
                    ".bak",
                    parent
                )
                copyAndSync(target, safetyBackup)

                if (sha256(safetyBackup) != originalHash) {
                    throw IllegalStateException(
                        "Original safety backup verification failed."
                    )
                }

                stagedRestore = File.createTempFile(
                    ".nexus-restore-",
                    ".tmp",
                    parent
                )
                copyAndSync(source, stagedRestore)

                val expectedHash = verification.actualHash
                    ?: throw IllegalStateException("Verified backup hash unavailable.")

                if (sha256(stagedRestore) != expectedHash) {
                    throw IllegalStateException(
                        "Temporary restore verification failed."
                    )
                }

                displacedOriginal = File.createTempFile(
                    ".nexus-displaced-",
                    ".tmp",
                    parent
                )

                if (!displacedOriginal.delete()) {
                    throw IllegalStateException(
                        "Could not prepare safe replacement path."
                    )
                }

                if (!target.renameTo(displacedOriginal)) {
                    throw IllegalStateException(
                        "Could not safely move original file."
                    )
                }
                originalMoved = true

                if (!stagedRestore.renameTo(target)) {
                    val rolledBack = displacedOriginal.renameTo(target)
                    originalMoved = !rolledBack

                    if (!rolledBack) {
                        throw IllegalStateException(
                            "Restore failed and automatic rollback failed. " +
                                "Original remains at ${displacedOriginal.path}"
                        )
                    }

                    throw IllegalStateException(
                        "Restore replacement failed. Original file was restored."
                    )
                }

                stagedRestore = null

                val finalHash = sha256(target)
                if (finalHash != expectedHash) {
                    target.delete()
                    val rolledBack = displacedOriginal.renameTo(target)
                    originalMoved = !rolledBack

                    if (!rolledBack) {
                        throw IllegalStateException(
                            "Final verification failed. Original remains at " +
                                displacedOriginal.path
                        )
                    }

                    throw IllegalStateException(
                        "Final verification failed. Original file was restored."
                    )
                }

                originalMoved = false
                displacedOriginal.delete()
                displacedOriginal = null

                NexusRestoreResult(
                    success = true,
                    originalPath = target.path,
                    backupPath = source.path,
                    safetyBackupPath = safetyBackup.path,
                    restoredHash = finalHash,
                    message = "Restore successful. SHA-256 verified. " +
                        "Original safety backup retained."
                )
            } catch (error: Exception) {
                if (originalMoved &&
                    displacedOriginal != null &&
                    displacedOriginal.exists()
                ) {
                    val targetCleared = !target.exists() || target.delete()
                    if (targetCleared && displacedOriginal.renameTo(target)) {
                        originalMoved = false
                    }
                }

                stagedRestore?.delete()

                NexusRestoreResult(
                    success = false,
                    originalPath = target.path,
                    backupPath = source.path,
                    safetyBackupPath = safetyBackup?.takeIf { it.exists() }?.path
                        ?: displacedOriginal?.takeIf { it.exists() }?.path,
                    restoredHash = null,
                    message = "Restore failed: ${error.message ?: "Unknown error"}"
                )
            }
        } catch (error: Exception) {
            restoreFailure(
                originalPath,
                backupPath,
                "Restore preparation failed: ${error.message ?: "Unknown error"}"
            )
        }
    }

    private fun copyAndSync(source: File, destination: File) {
        FileInputStream(source).use { input ->
            FileOutputStream(destination, false).use { output ->
                val buffer = ByteArray(8192)

                while (true) {
                    val count = input.read(buffer)
                    if (count == -1) break
                    output.write(buffer, 0, count)
                }

                output.fd.sync()
            }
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

        return digest.digest().toHex()
    }

    private fun ByteArray.toHex(): String =
        joinToString("") { "%02x".format(it) }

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

    private fun verificationFailure(
        backupPath: String,
        expectedHash: String?,
        message: String
    ) = NexusBackupVerificationResult(
        success = false,
        backupPath = backupPath,
        expectedHash = expectedHash,
        actualHash = null,
        message = message
    )

    private fun restoreFailure(
        originalPath: String,
        backupPath: String,
        message: String
    ) = NexusRestoreResult(
        success = false,
        originalPath = originalPath,
        backupPath = backupPath,
        safetyBackupPath = null,
        restoredHash = null,
        message = message
    )
}

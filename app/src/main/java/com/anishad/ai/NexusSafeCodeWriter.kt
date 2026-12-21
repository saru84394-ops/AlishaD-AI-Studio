package com.anishad.ai

import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

data class NexusCodeWriteResult(
    val success: Boolean,
    val filePath: String?,
    val sha256: String?,
    val message: String
)

object NexusSafeCodeWriter {

    fun writeNewFile(
        projectRoot: String,
        relativePath: String,
        sourceCode: String,
        approvalConfirmed: Boolean
    ): NexusCodeWriteResult {

        if (!approvalConfirmed) {
            return failure("Approval required. No file was written.")
        }

        if (relativePath.isBlank() || sourceCode.isBlank()) {
            return failure("File path and source code must not be blank.")
        }

        return try {
            val root = File(projectRoot).canonicalFile

            if (!root.isDirectory) {
                return failure("Project root directory does not exist.")
            }

            val target = File(root, relativePath).canonicalFile
            val rootPrefix = root.path + File.separator

            if (!target.path.startsWith(rootPrefix)) {
                return failure("Target path is outside the project directory.")
            }

            val parent = target.parentFile
                ?: return failure("Invalid target directory.")

            if (!parent.isDirectory) {
                return failure("Target directory does not exist.")
            }

            if (target.exists()) {
                return failure("File already exists. Nothing was overwritten.")
            }

            if (!target.createNewFile()) {
                return failure("Could not safely create a new file.")
            }

            try {
                val bytes = sourceCode.toByteArray(Charsets.UTF_8)

                FileOutputStream(target).use { output ->
                    output.write(bytes)
                    output.fd.sync()
                }

                val writtenHash = sha256(target)
                val expectedHash = sha256(bytes)

                if (writtenHash != expectedHash) {
                    target.delete()
                    return failure("SHA-256 verification failed.")
                }

                NexusCodeWriteResult(
                    success = true,
                    filePath = target.absolutePath,
                    sha256 = writtenHash,
                    message = "New file created and SHA-256 verified."
                )
            } catch (error: Exception) {
                target.delete()
                throw error
            }

        } catch (error: Exception) {
            failure("File creation failed: ${error.message}")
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

    private fun sha256(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .toHex()
    }

    private fun ByteArray.toHex(): String =
        joinToString("") { "%02x".format(it) }

    private fun failure(message: String) =
        NexusCodeWriteResult(
            success = false,
            filePath = null,
            sha256 = null,
            message = message
        )
}

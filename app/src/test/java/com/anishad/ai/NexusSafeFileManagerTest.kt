package com.anishad.ai

import java.io.File
import java.nio.file.Files
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class NexusSafeFileManagerTest {

    private lateinit var testDirectory: File

    @Before
    fun setUp() {
        testDirectory = Files.createTempDirectory("nexus-backup-test").toFile()
    }

    @After
    fun tearDown() {
        testDirectory.deleteRecursively()
    }

    @Test
    fun createBackup_createsVerifiedCopy() {
        val source = File(testDirectory, "source.txt")
        val backup = File(testDirectory, "backup.txt")
        source.writeText("ALISHA NEXUS backup test")

        val result = NexusSafeFileManager.createBackup(
            source.absolutePath,
            backup.absolutePath
        )

        assertTrue(result.message, result.success)
        assertTrue(backup.isFile)
        assertEquals(source.readText(), backup.readText())
        assertEquals(result.originalHash, result.backupHash)
    }

    @Test
    fun verifyBackup_rejectsIncorrectHash() {
        val backup = File(testDirectory, "backup.txt")
        backup.writeText("verified content")

        val result = NexusSafeFileManager.verifyBackup(
            backup.absolutePath,
            "0".repeat(64)
        )

        assertFalse(result.success)
        assertEquals("Backup hash mismatch. Restore is blocked.", result.message)
    }

    @Test
    fun restoreBackup_requiresApproval() {
        val original = File(testDirectory, "original.txt")
        val backup = File(testDirectory, "backup.txt")
        original.writeText("current content")
        backup.writeText("backup content")

        val result = NexusSafeFileManager.restoreBackup(
            original.absolutePath,
            backup.absolutePath,
            "0".repeat(64),
            approvalConfirmed = false
        )

        assertFalse(result.success)
        assertEquals("current content", original.readText())
    }

    @Test
    fun restoreBackup_restoresVerifiedContent() {
        val original = File(testDirectory, "original.txt")
        val backup = File(testDirectory, "backup.txt")
        original.writeText("old content")
        backup.writeText("restored content")

        val backupResult = NexusSafeFileManager.verifyBackup(
            backup.absolutePath,
            "0".repeat(64)
        )
        assertFalse(backupResult.success)

        val backupHash = backup.inputStream().use { input ->
            val digest = java.security.MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count == -1) break
                digest.update(buffer, 0, count)
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        }

        original.writeText("content to be replaced")

        val result = NexusSafeFileManager.restoreBackup(
            original.absolutePath,
            backup.absolutePath,
            backupHash,
            approvalConfirmed = true
        )

        assertTrue(result.message, result.success)
        assertEquals("restored content", original.readText())
        assertEquals(backupHash, result.restoredHash)
        assertNotNull(result.safetyBackupPath)
        assertTrue(File(result.safetyBackupPath!!).isFile)
    }
}

package com.anishad.ai

import java.io.File

data class NexusProjectReport(
    val projectPath: String,
    val kotlinFileCount: Int,
    val backupSourceFiles: List<String>,
    val hasRootBuildFile: Boolean,
    val hasSettingsFile: Boolean,
    val hasAppBuildFile: Boolean,
    val hasGradleWrapper: Boolean,
    val hasAndroidSdk: Boolean,
    val findings: List<String>,
    val suggestions: List<String>
)

object NexusProjectAnalyzer {

    fun analyze(projectPath: String): NexusProjectReport {
        val root = File(projectPath)
        val findings = mutableListOf<String>()
        val suggestions = mutableListOf<String>()

        if (!root.exists() || !root.isDirectory) {
            return NexusProjectReport(
                projectPath = projectPath,
                kotlinFileCount = 0,
                backupSourceFiles = emptyList(),
                hasRootBuildFile = false,
                hasSettingsFile = false,
                hasAppBuildFile = false,
                hasGradleWrapper = false,
                hasAndroidSdk = false,
                findings = listOf("Project directory does not exist."),
                suggestions = listOf("Check the project path.")
            )
        }

        val sourceDirectory = File(
            root,
            "app/src/main/java"
        )

        val kotlinFiles = sourceDirectory
            .walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .toList()

        val backupFiles = kotlinFiles.filter {
            val name = it.name.lowercase()
            name.contains("backup") ||
                name.contains("before") ||
                name.endsWith(".bak.kt")
        }.map {
            it.relativeTo(root).path
        }

        val hasRootBuild = File(root, "build.gradle.kts").isFile
        val hasSettings = File(root, "settings.gradle.kts").isFile
        val hasAppBuild = File(root, "app/build.gradle.kts").isFile

        val hasWrapper =
            File(root, "gradlew").isFile &&
                File(root, "gradle/wrapper/gradle-wrapper.properties").isFile

        val hasSdk =
            !System.getenv("ANDROID_HOME").isNullOrBlank() ||
                !System.getenv("ANDROID_SDK_ROOT").isNullOrBlank()

        if (kotlinFiles.isEmpty()) {
            findings.add("No Kotlin source files found.")
            suggestions.add("Check the app source directory.")
        }

        if (backupFiles.isNotEmpty()) {
            findings.add(
                "${backupFiles.size} possible backup Kotlin files are inside the source directory."
            )
            suggestions.add(
                "Review backup files carefully; do not delete them automatically."
            )
        }

        if (!hasRootBuild || !hasSettings || !hasAppBuild) {
            findings.add("One or more Gradle configuration files are missing.")
            suggestions.add("Inspect the Gradle project configuration.")
        }

        if (!hasWrapper) {
            findings.add("Gradle Wrapper is not available.")
            suggestions.add("Consider adding a compatible Gradle Wrapper.")
        }

        if (!hasSdk) {
            findings.add("Android SDK environment variable is not configured.")
            suggestions.add("Configure an Android SDK or use a supported remote build environment.")
        }

        if (findings.isEmpty()) {
            findings.add("Basic project structure checks passed.")
        }

        return NexusProjectReport(
            projectPath = root.absolutePath,
            kotlinFileCount = kotlinFiles.size,
            backupSourceFiles = backupFiles,
            hasRootBuildFile = hasRootBuild,
            hasSettingsFile = hasSettings,
            hasAppBuildFile = hasAppBuild,
            hasGradleWrapper = hasWrapper,
            hasAndroidSdk = hasSdk,
            findings = findings,
            suggestions = suggestions
        )
    }
}

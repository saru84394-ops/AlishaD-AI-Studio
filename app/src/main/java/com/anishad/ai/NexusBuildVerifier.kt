package com.anishad.ai

import java.io.File

data class NexusBuildReport(
    val javaAvailable: Boolean,
    val gradleAvailable: Boolean,
    val androidSdkAvailable: Boolean,
    val wrapperAvailable: Boolean,
    val projectBuildFilesAvailable: Boolean,
    val readyForAndroidBuild: Boolean,
    val findings: List<String>
)

object NexusBuildVerifier {

    fun inspect(projectPath: String): NexusBuildReport {
        val root = File(projectPath).canonicalFile

        val javaAvailable =
            System.getProperty("java.home") != null

        val gradleAvailable =
            System.getenv("PATH")
                ?.split(File.pathSeparator)
                ?.any { File(it, "gradle").canExecute() } == true

        val sdkPath = System.getenv("ANDROID_HOME")
            ?: System.getenv("ANDROID_SDK_ROOT")

        val sdk = sdkPath?.let { File(it) }

        val sdkAvailable = sdk?.let {
            File(it, "platforms").isDirectory &&
            File(it, "build-tools").isDirectory
        } ?: false

        val wrapperAvailable =
            File(root, "gradlew").isFile &&
            File(root, "gradle/wrapper/gradle-wrapper.properties").isFile

        val buildFilesAvailable =
            File(root, "settings.gradle.kts").isFile &&
            File(root, "build.gradle.kts").isFile &&
            File(root, "app/build.gradle.kts").isFile

        val findings = mutableListOf<String>()

        if (!javaAvailable) findings.add("Java runtime unavailable.")
        if (!gradleAvailable) findings.add("Gradle availability not confirmed.")
        if (!sdkAvailable) findings.add("Android SDK is missing or incomplete.")
        if (!wrapperAvailable) findings.add("Gradle Wrapper is missing.")
        if (!buildFilesAvailable) findings.add("Project build files are incomplete.")

        if (findings.isEmpty()) {
            findings.add("Build prerequisites detected. Actual build still needs verification.")
        }

        return NexusBuildReport(
            javaAvailable = javaAvailable,
            gradleAvailable = gradleAvailable,
            androidSdkAvailable = sdkAvailable,
            wrapperAvailable = wrapperAvailable,
            projectBuildFilesAvailable = buildFilesAvailable,
            readyForAndroidBuild =
                javaAvailable && gradleAvailable &&
                sdkAvailable && wrapperAvailable && buildFilesAvailable,
            findings = findings
        )
    }
}

package com.anishad.ai

data class NexusSelfBuildReport(
    val plan: NexusTaskPlan,
    val project: NexusProjectReport,
    val suggestions: List<String>,
    val executionConnected: Boolean = false
)

object NexusSelfBuildEngine {

    fun prepare(
        command: String,
        projectPath: String
    ): NexusSelfBuildReport {

        val plan = NexusTaskPlanner.createPlan(command)
        val project = NexusProjectAnalyzer.analyze(projectPath)

        val suggestions = (
            project.suggestions +
                listOf(
                    "Review the development plan before implementation.",
                    "Generate and validate code proposals.",
                    "Create and verify backups before approved changes.",
                    "Run builds and tests after implementation.",
                    "Verify results before reporting completion."
                )
            ).distinct()

        return NexusSelfBuildReport(
            plan = plan,
            project = project,
            suggestions = suggestions
        )
    }

    fun generateCodeProposal(
        packageName: String,
        className: String,
        description: String
    ): NexusCodeProposal {
        return NexusCodeGenerator.generateKotlinClass(
            packageName,
            className,
            description
        )
    }

    fun validateCodeProposal(
        proposal: NexusCodeProposal
    ): Boolean {
        return NexusCodeGenerator.validateProposal(proposal)
    }

    fun writeApprovedCodeProposal(
        projectRoot: String,
        relativePath: String,
        proposal: NexusCodeProposal,
        approvalConfirmed: Boolean
    ): NexusCodeWriteResult {

        if (!validateCodeProposal(proposal)) {
            return NexusCodeWriteResult(
                success = false,
                filePath = null,
                sha256 = null,
                message = "Code validation failed. No file was written."
            )
        }

        return NexusSafeCodeWriter.writeNewFile(
            projectRoot,
            relativePath,
            proposal.sourceCode,
            approvalConfirmed
        )
    }

    fun createApprovedBackup(
        sourcePath: String,
        backupPath: String,
        approvalConfirmed: Boolean
    ): NexusBackupResult {

        if (!approvalConfirmed) {
            return NexusBackupResult(
                success = false,
                originalPath = sourcePath,
                backupPath = null,
                originalHash = null,
                backupHash = null,
                message = "Approval required. No backup operation performed."
            )
        }

        return NexusSafeFileManager.createBackup(
            sourcePath,
            backupPath
        )
    }

    fun progressSummary(report: NexusSelfBuildReport): String {
        return buildString {
            appendLine("ALISHA NEXUS SELF-BUILD REPORT")
            appendLine("Task type: ${report.plan.taskType}")
            appendLine("Project Kotlin files: ${report.project.kotlinFileCount}")
            appendLine("Development steps: ${report.plan.steps.size}")
            appendLine("Execution connected: ${report.executionConnected}")
            appendLine(NexusTaskPlanner.progressSummary(report.plan))
        }
    }
}

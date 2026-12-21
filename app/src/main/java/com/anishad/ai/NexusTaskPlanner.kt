package com.anishad.ai

enum class NexusTaskStatus {
    PLANNED,
    IN_PROGRESS,
    WAITING_FOR_APPROVAL,
    COMPLETED,
    FAILED,
    CANCELLED
}

enum class NexusTaskType {
    GENERAL,
    CODING,
    SELF_APP_DEVELOPMENT
}

data class NexusTaskStep(
    val id: Int,
    val title: String,
    val status: NexusTaskStatus = NexusTaskStatus.PLANNED,
    val requiresApproval: Boolean = false,
    val detail: String = "Not started"
)

data class NexusTaskPlan(
    val originalCommand: String,
    val goal: String,
    val capabilityId: Int?,
    val steps: List<NexusTaskStep>,
    val executionConnected: Boolean = false,
    val taskType: NexusTaskType = NexusTaskType.GENERAL
)

object NexusTaskPlanner {

    fun createPlan(command: String): NexusTaskPlan {
        val brain = NexusBrain.process(command)
        val input = command.lowercase()

        val selfDevelopmentKeywords = listOf(
            "alisha", "self development", "self-development",
            "develop itself", "develop itself", "own app",
            "this app", "app afai", "afai develop",
            "new feature", "add feature"
        )

        val codingKeywords = listOf(
            "code", "coding", "program", "programming",
            "android", "kotlin", "debug", "bug",
            "compile", "build", "software", "developer"
        )

        val isSelfDevelopment =
            selfDevelopmentKeywords.any { input.contains(it) }

        val isCoding =
            codingKeywords.any { input.contains(it) } ||
                input.contains("app")

        val taskType = when {
            isSelfDevelopment -> NexusTaskType.SELF_APP_DEVELOPMENT
            isCoding -> NexusTaskType.CODING
            else -> NexusTaskType.GENERAL
        }

        val goal: String
        val steps: List<NexusTaskStep>
        val capabilityId: Int?

        when (taskType) {
            NexusTaskType.SELF_APP_DEVELOPMENT -> {
                goal = "Plan and develop approved ALISHA AI app improvements."
                capabilityId = null
                steps = listOf(
                    NexusTaskStep(1, "Understand requested app improvement"),
                    NexusTaskStep(2, "Inspect ALISHA AI project and existing files"),
                    NexusTaskStep(3, "Design the feature and implementation plan"),
                    NexusTaskStep(4, "Create and verify a project backup"),
                    NexusTaskStep(
                        5,
                        "Implement approved app changes",
                        requiresApproval = true,
                        detail = "Waiting for explicit approval"
                    ),
                    NexusTaskStep(6, "Build and test the updated app"),
                    NexusTaskStep(7, "Verify results and report progress")
                )
            }

            NexusTaskType.CODING -> {
                goal = "Generate, explain, debug and test code safely."
                capabilityId = null
                steps = listOf(
                    NexusTaskStep(1, "Understand coding requirements"),
                    NexusTaskStep(2, "Inspect relevant code and project files"),
                    NexusTaskStep(3, "Generate or prepare the code solution"),
                    NexusTaskStep(
                        4,
                        "Apply approved code changes",
                        requiresApproval = true,
                        detail = "Waiting for explicit approval"
                    ),
                    NexusTaskStep(5, "Compile and run available tests"),
                    NexusTaskStep(6, "Verify results and explain the outcome")
                )
            }

            NexusTaskType.GENERAL -> {
                goal = brain.actionPlan
                capabilityId = brain.capabilityId
                steps = listOf(
                    NexusTaskStep(1, "Understand the request"),
                    NexusTaskStep(2, "Select the required capability"),
                    NexusTaskStep(3, "Prepare the action plan"),
                    NexusTaskStep(4, "Verify the result"),
                    NexusTaskStep(5, "Report progress and outcome")
                )
            }
        }

        return NexusTaskPlan(
            originalCommand = command,
            goal = goal,
            capabilityId = capabilityId,
            steps = steps,
            taskType = taskType
        )
    }

    fun updateStep(
        plan: NexusTaskPlan,
        stepId: Int,
        status: NexusTaskStatus,
        detail: String
    ): NexusTaskPlan {
        val updatedSteps = plan.steps.map { step ->
            if (step.id == stepId) {
                step.copy(status = status, detail = detail)
            } else {
                step
            }
        }

        return plan.copy(steps = updatedSteps)
    }

    fun progressSummary(plan: NexusTaskPlan): String {
        val completed = plan.steps.count {
            it.status == NexusTaskStatus.COMPLETED
        }

        return "Progress: $completed/${plan.steps.size} steps completed. " +
            if (plan.executionConnected) {
                "Execution engine connected."
            } else {
                "Planning and tracking are available; automatic execution is not connected yet."
            }
    }
}

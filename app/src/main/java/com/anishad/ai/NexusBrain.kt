package com.anishad.ai

data class BrainResponse(
    val department: String,
    val understoodCommand: String,
    val actionPlan: String,
    val requiresPermission: Boolean
)

object NexusBrain {

    fun process(command: String): BrainResponse {
        val input = command.lowercase().trim()

        return when {
            input.contains("weather") ||
            input.contains("mausam") -> BrainResponse(
                "Weather Intelligence",
                command,
                "Check weather information from a trusted source.",
                false
            )

            input.contains("study") ||
            input.contains("homework") ||
            input.contains("math") -> BrainResponse(
                "Education Intelligence",
                command,
                "Understand the question and prepare an explanation.",
                false
            )

            input.contains("security") ||
            input.contains("virus") -> BrainResponse(
                "Cyber Security",
                command,
                "Review safe device-security guidance.",
                false
            )

            input.contains("camera") ||
            input.contains("photo") -> BrainResponse(
                "Creative Intelligence",
                command,
                "Prepare a camera or photo task. Ask permission before accessing media.",
                true
            )

            else -> BrainResponse(
                "Universal Knowledge",
                command,
                "Understand the request and prepare a response.",
                false
            )
        }
    }
}

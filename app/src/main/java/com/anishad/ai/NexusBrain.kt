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
            listOf(
                "weather", "mausam", "मौसम",
                "pani parcha", "jhari", "बर्षा",
                "वर्षा", "तापक्रम", "temperature"
            ).any { input.contains(it) } -> BrainResponse(
                "Weather Intelligence",
                command,
                "Get weather information from a trusted weather source.",
                false
            )

            listOf(
                "study", "homework", "math",
                "sikau", "padhai", "गणित",
                "पढाइ", "गृहकार्य", "शिक्षा"
            ).any { input.contains(it) } -> BrainResponse(
                "Education Intelligence",
                command,
                "Understand the question and prepare a learning explanation.",
                false
            )

            listOf(
                "security", "virus", "suraksha",
                "सुरक्षा", "भाइरस", "फोन जाँच"
            ).any { input.contains(it) } -> BrainResponse(
                "Cyber Security",
                command,
                "Review safe device-security guidance.",
                false
            )

            listOf(
                "camera", "photo", "tasbir",
                "फोटो", "तस्बिर", "क्यामेरा"
            ).any { input.contains(it) } -> BrainResponse(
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

package com.anishad.ai

data class BrainResponse(
    val department: String,
    val understoodCommand: String,
    val actionPlan: String,
    val requiresPermission: Boolean,
    val capabilityId: Int? = null,
    val capabilityName: String? = null
)

object NexusBrain {

    fun process(command: String): BrainResponse {
        val input = command.lowercase().trim()

        return when {
            listOf(
                "weather", "mausam", "मौसम",
                "pani parcha", "jhari", "बर्षा",
                "वर्षा", "तापक्रम", "temperature"
            ).any { input.contains(it) } -> responseFor(
                71, command,
                "Prepare a weather information request. A trusted weather source is not connected yet.",
                false
            )

            listOf(
                "study", "homework", "math",
                "sikau", "padhai", "गणित",
                "पढाइ", "गृहकार्य", "शिक्षा"
            ).any { input.contains(it) } -> responseFor(
                11, command,
                "Understand the question and prepare a learning explanation.",
                false
            )

            listOf(
                "security", "virus", "suraksha",
                "सुरक्षा", "भाइरस", "फोन जाँच"
            ).any { input.contains(it) } -> responseFor(
                5, command,
                "Review safe device-security guidance.",
                false
            )

            listOf(
                "camera", "photo", "tasbir",
                "फोटो", "तस्बिर", "क्यामेरा"
            ).any { input.contains(it) } -> responseFor(
                32, command,
                "Prepare a camera or photo task. Android permission and user approval are required before accessing media.",
                true
            )

            else -> {
                val ignoredWords = setOf(
                    "please", "help", "with", "from",
                    "this", "that", "want", "need",
                    "make", "show", "tell", "about",
                    "alisha", "nexus", "mero", "malai"
                )

                var matched: NexusCapability? = null

                for (word in input.split(Regex("[^\\p{L}\\p{N}]+"))) {
                    if (word.length >= 4 && word !in ignoredWords) {
                        matched = NexusCapabilityRegistry
                            .findByName(word)
                            .firstOrNull()

                        if (matched != null) break
                    }
                }

                if (matched != null) {
                    responseFor(
                        matched.id,
                        command,
                        "Command matched with the capability registry. Actual execution is not implemented yet.",
                        false
                    )
                } else {
                    responseFor(
                        1,
                        command,
                        "No specific capability match found. Route to Universal Knowledge.",
                        false
                    )
                }
            }
        }
    }

    private fun responseFor(
        id: Int,
        command: String,
        actionPlan: String,
        requiresPermission: Boolean
    ): BrainResponse {
        val capability = NexusCapabilityRegistry.findById(id)

        return BrainResponse(
            department = capability?.department ?: "Universal Intelligence",
            understoodCommand = command,
            actionPlan = actionPlan,
            requiresPermission = requiresPermission,
            capabilityId = capability?.id,
            capabilityName = capability?.name
        )
    }
}

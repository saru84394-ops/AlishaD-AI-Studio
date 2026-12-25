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
        val route = NexusUnifiedCapabilityRouter.route(command)
        val primary = route.matches.firstOrNull()?.capability
            ?: NexusCapabilityRegistry.findById(1)

        val risk = if (route.requiresPermission) {
            NexusActionRisk.DEVICE_CONTROL
        } else {
            NexusActionRisk.INFORMATIONAL
        }

        val permission = NexusActionPermissionGuard.evaluate(risk)

        val matchedNames = route.matches
            .joinToString(", ") { it.capability.name }

        val plan = buildString {
            append(route.coordinationPlan)

            if (route.matches.isNotEmpty()) {
                append(" Primary capability: ")
                append(primary?.name ?: "Universal Intelligence")
                append(". Matched capabilities: ")
                append(matchedNames)
                append(".")
            } else {
                append(" Using Universal Knowledge fallback.")
            }

            if (permission.requiresExplicitApproval) {
                append(" Explicit approval is required before sensitive action.")
            }

            if (route.matches.any { it.capability.id == 32 }) {
                append(" Camera access also requires Android runtime permission.")
            }

            append(" Specialist execution is not connected yet.")
        }

        return BrainResponse(
            department = primary?.department ?: "Universal Intelligence",
            understoodCommand = command,
            actionPlan = plan,
            requiresPermission = permission.requiresExplicitApproval,
            capabilityId = primary?.id,
            capabilityName = primary?.name
        )
    }
}

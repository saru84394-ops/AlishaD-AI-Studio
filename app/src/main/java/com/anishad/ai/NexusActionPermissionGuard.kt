package com.anishad.ai

enum class NexusActionRisk {
    INFORMATIONAL,
    CALCULATION,
    EXTERNAL_ACTION,
    FINANCIAL_TRANSACTION,
    LEGAL_SUBMISSION,
    DEVICE_CONTROL
}

data class NexusPermissionDecision(
    val allowedWithoutApproval: Boolean,
    val requiresExplicitApproval: Boolean,
    val reason: String
)

object NexusActionPermissionGuard {

    fun evaluate(
        risk: NexusActionRisk,
        approvalConfirmed: Boolean = false
    ): NexusPermissionDecision {

        return when (risk) {
            NexusActionRisk.INFORMATIONAL,
            NexusActionRisk.CALCULATION -> {
                NexusPermissionDecision(
                    true,
                    false,
                    "Informational and calculation tasks do not require action approval."
                )
            }

            else -> {
                NexusPermissionDecision(
                    approvalConfirmed,
                    !approvalConfirmed,
                    if (approvalConfirmed)
                        "Explicit approval confirmed. Other safety checks still apply."
                    else
                        "Explicit approval is required before this action."
                )
            }
        }
    }
}

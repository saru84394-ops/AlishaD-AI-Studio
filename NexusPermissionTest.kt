import com.anishad.ai.*

fun main() {
    val tests = listOf(
        NexusActionRisk.INFORMATIONAL,
        NexusActionRisk.CALCULATION,
        NexusActionRisk.FINANCIAL_TRANSACTION,
        NexusActionRisk.LEGAL_SUBMISSION,
        NexusActionRisk.DEVICE_CONTROL
    )

    tests.forEach { risk ->
        val result = NexusActionPermissionGuard.evaluate(risk)
        println("$risk -> Approval required: ${result.requiresExplicitApproval}")
    }

    val approved = NexusActionPermissionGuard.evaluate(
        NexusActionRisk.FINANCIAL_TRANSACTION,
        approvalConfirmed = true
    )

    println("Approved transaction -> ${approved.allowedWithoutApproval}")
}

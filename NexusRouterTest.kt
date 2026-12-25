import com.anishad.ai.*

fun main() {
    val commands = listOf(
        "Research Nepal aviation and aircraft using satellite information",
        "Study mathematics and explain the science",
        "Analyze business profit, share market and tax planning",
        "Create an anime story and draw a storyboard"
    )

    commands.forEach { command ->
        val result = NexusUnifiedCapabilityRouter.route(command)

        println("\nCOMMAND: $command")
        println("MATCHES: ${result.matches.map {
            "${it.capability.id}:${it.capability.name} (${it.score})"
        }}")
        println("PERMISSION: ${result.requiresPermission}")
        println("PLAN: ${result.coordinationPlan}")
    }

    println("\nREGISTRY COUNT: ${NexusCapabilityRegistry.all.size}")
}

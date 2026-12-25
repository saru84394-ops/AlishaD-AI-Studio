import com.anishad.ai.NexusBrain

fun main() {
    val tests = listOf(
        "camera",
        "study math",
        "weather and drawing",
        "hello"
    )

    for (command in tests) {
        val result = NexusBrain.process(command)
        println("\nCOMMAND: $command")
        println("CAPABILITY: ${result.capabilityId} - ${result.capabilityName}")
        println("PERMISSION: ${result.requiresPermission}")
        println("PLAN: ${result.actionPlan}")
    }
}

import com.anishad.ai.*

fun main() {
    println(NexusMasterSpecification.audit())

    println("Original registry valid: " +
        (NexusCapabilityRegistry.all.size == 78 &&
         NexusCapabilityRegistry.all.map { it.id }.distinct().size == 78))

    println("Original wording stored: " +
        NexusMasterSpecification.originalUserRequirements.isNotBlank())
}

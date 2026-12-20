package com.anishad.ai

data class NexusCapability(
    val id: Int,
    val name: String,
    val department: String
)

object NexusCapabilityRegistry {
    const val TOTAL_CAPABILITIES = 78

    val all = listOf(
        NexusCapability(1, "Universal Knowledge Brain", "Universal Intelligence"),
        NexusCapability(2, "Human-Like Conversation", "Conversation"),
        NexusCapability(3, "Personal JARVIS Assistant", "Personal Assistant"),
        NexusCapability(4, "Phone Control System", "Device Intelligence"),
        NexusCapability(5, "Cyber Security Guardian", "Cyber Security"),
        NexusCapability(6, "Investigation Intelligence", "Investigation"),
        NexusCapability(7, "Medical & Health Intelligence (informational only)", "Health"),
        NexusCapability(8, "Healthy Life Assistant", "Health"),
        NexusCapability(9, "Police & Public Safety Support (not impersonating police)", "Public Safety"),
        NexusCapability(10, "Hospital Management & Medical Support", "Medical Support"),
        NexusCapability(11, "School & Education Intelligence", "Education"),
        NexusCapability(12, "Movie & Anime Studio", "Creative Studio"),
        NexusCapability(13, "Creative Studio", "Creative Studio"),
        NexusCapability(14, "Science & Discovery Lab", "Science"),
        NexusCapability(15, "Nanotechnology Intelligence & Research", "Research"),
        NexusCapability(16, "Environmental Intelligence", "Environment"),
        NexusCapability(17, "Smart Home Control", "Smart Home"),
        NexusCapability(18, "Multi-Device Intelligence", "Device Intelligence"),
        NexusCapability(19, "Memory & Learning System", "Memory"),
        NexusCapability(20, "Autonomous Intelligence Engine", "Central Intelligence"),
        NexusCapability(21, "Photo Editing Studio", "Creative Studio"),
        NexusCapability(22, "Professional Movie & Anime Editing", "Creative Studio"),
        NexusCapability(23, "Game Development Studio", "Development"),
        NexusCapability(24, "Software Engineering Lab", "Development"),
        NexusCapability(25, "Advanced Reasoning Brain", "Central Intelligence"),
        NexusCapability(26, "Robotics & Engineering Lab", "Engineering"),
        NexusCapability(27, "Global Research Intelligence", "Research"),
        NexusCapability(28, "Personal Knowledge & Decision Support", "Personal Assistant"),
        NexusCapability(29, "Advanced Security & Recovery", "Cyber Security"),
        NexusCapability(30, "AI System Management", "System Management"),
        NexusCapability(31, "Advanced Voice & Hearing Intelligence (no covert listening)", "Voice Intelligence"),
        NexusCapability(32, "Direct Smartphone Camera", "Device Intelligence"),
        NexusCapability(33, "Advanced Recording & Media Manager (authorized only)", "Media Management"),
        NexusCapability(34, "Advanced Sensor Intelligence", "Sensor Intelligence"),
        NexusCapability(35, "Vehicle Speed Detection (approximate, not legal enforcement)", "Vehicle Intelligence"),
        NexusCapability(36, "Secure AI Device Transfer", "Device Intelligence"),
        NexusCapability(37, "Personal Safety & Emergency Protection System", "Public Safety"),
        NexusCapability(38, "Emotion & Behaviour Understanding (uncertain inference)", "Human Understanding"),
        NexusCapability(39, "World Monitoring Intelligence", "Global Intelligence"),
        NexusCapability(40, "Personal Communication Assistant", "Communication"),
        NexusCapability(41, "Memory & Identity Protection", "Security"),
        NexusCapability(42, "Smart Navigation Intelligence", "Navigation"),
        NexusCapability(43, "Invention & Innovation Lab", "Research"),
        NexusCapability(44, "Personal Robot Brain", "Robotics"),
        NexusCapability(45, "Self-Learning & Performance System", "Learning"),
        NexusCapability(46, "Personal Voice Cloning & Voice Identity (user’s own voice with explicit consent)", "Voice Intelligence"),
        NexusCapability(47, "Universal Language Intelligence", "Language"),
        NexusCapability(48, "Custom Naming & Personality System", "Personalization"),
        NexusCapability(49, "Context & Situation Awareness", "Central Intelligence"),
        NexusCapability(50, "Offline Intelligence Mode", "System Intelligence"),
        NexusCapability(51, "Owner Voice Command Authentication (voice alone weak; PIN/biometric for sensitive actions)", "Authentication"),
        NexusCapability(52, "Complete Cloud Backup & Restore", "Backup & Recovery"),
        NexusCapability(53, "Emergency Device Recovery", "Device Recovery"),
        NexusCapability(54, "Advanced Device Lock Protection (normal apps cannot override Android lock)", "Device Security"),
        NexusCapability(55, "Power-Up & Restart Protection (subject to Android OS)", "Device Security"),
        NexusCapability(56, "Anti-Theft & Device Recovery Intelligence (no powered-off tracking)", "Device Security"),
        NexusCapability(57, "ALISHA NEXUS CENTRAL INTELLIGENCE CORE", "Central Intelligence"),
        NexusCapability(58, "Digital Twin & Personal AI Profile", "Personalization"),
        NexusCapability(59, "Advanced Workflow Automation", "Automation"),
        NexusCapability(60, "File & Document Intelligence", "File Intelligence"),
        NexusCapability(61, "Advanced Data Analytics", "Data Intelligence"),
        NexusCapability(62, "Digital Assistant Dashboard", "Dashboard"),
        NexusCapability(63, "Knowledge Graph & Relationship Intelligence", "Knowledge Intelligence"),
        NexusCapability(64, "Advanced Time & Schedule Intelligence", "Time Intelligence"),
        NexusCapability(65, "Emergency Communication Intelligence", "Communication"),
        NexusCapability(66, "System Health & Maintenance Intelligence", "System Management"),
        NexusCapability(67, "Environmental & Natural Intelligence System", "Environment"),
        NexusCapability(68, "Advanced Cyber Security Shield", "Cyber Security"),
        NexusCapability(69, "Predictive Environmental Intelligence", "Environment"),
        NexusCapability(70, "Autonomous Security Operations Center (AI SOC)", "Cyber Security"),
        NexusCapability(71, "Advanced Weather Forecast Intelligence", "Weather"),
        NexusCapability(72, "Smart Food & Vegetable Scanner (camera-visible condition only; no hidden pesticide/toxin/bacteria detection)", "Food Intelligence"),
        NexusCapability(73, "Smart Vehicle Damage & Safety Scanner (cannot estimate safe driving distance from photo; serious brakes/steering/tyres = don't drive, mechanic)", "Vehicle Intelligence"),
        NexusCapability(74, "Portable Walk-Around Scanner (camera plus external Bluetooth/USB-C sensors for measurements)", "Sensor Intelligence"),
        NexusCapability(75, "Always-On Predictive Intelligence & Protection", "Central Intelligence"),
        NexusCapability(76, "NEXUS TOTAL BACKUP & DISASTER RECOVERY", "Backup & Recovery"),
        NexusCapability(77, "Dynamic Identity & System Renaming", "Personalization"),
        NexusCapability(78, "NEXUS CONTINUOUS OPERATIONS & DEVICE FAILOVER", "System Intelligence")
    )

    fun findById(id: Int): NexusCapability? =
        all.firstOrNull { it.id == id }

    fun findByName(query: String): List<NexusCapability> {
        val normalized = query.trim().lowercase()
        if (normalized.isBlank()) return emptyList()

        return all.filter {
            it.name.lowercase().contains(normalized) ||
            it.department.lowercase().contains(normalized)
        }
    }
}

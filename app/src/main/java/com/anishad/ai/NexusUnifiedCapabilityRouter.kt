package com.anishad.ai

data class NexusCapabilityMatch(
    val capability: NexusCapability,
    val score: Int,
    val matchedTerms: List<String>
)

data class NexusUnifiedRoute(
    val originalCommand: String,
    val matches: List<NexusCapabilityMatch>,
    val requiresPermission: Boolean,
    val coordinationPlan: String,
    val executionConnected: Boolean = false
)

object NexusUnifiedCapabilityRouter {

    private val keywordMap = listOf(
        1 to listOf("knowledge", "information", "explain", "nepal knowledge", "nepal information"),
        2 to listOf("conversation", "chat", "talk"),
        3 to listOf("assistant", "jarvis", "help me"),
        4 to listOf("phone control", "control my phone"),
        5 to listOf("cyber security", "virus", "malware"),
        6 to listOf("investigate", "investigation"),
        7 to listOf("health", "medical", "symptom"),
        8 to listOf("healthy life", "fitness"),
        9 to listOf("public safety", "police safety"),
        10 to listOf("hospital", "hospital management"),
        11 to listOf("study", "homework", "school", "exam", "math"),
        12 to listOf("movie", "anime movie"),
        13 to listOf("draw", "drawing", "sketch", "art", "anime art", "manga", "story writing", "storyboard"),
        14 to listOf("science", "scientific research", "uranium", "antimatter", "materials science"),
        15 to listOf("nanotechnology", "nanotech"),
        16 to listOf("environment", "pollution"),
        17 to listOf("smart home"),
        18 to listOf("multiple devices", "multi device"),
        19 to listOf("memory", "remember"),
        20 to listOf("autonomous intelligence"),
        21 to listOf("photo", "picture", "image editing"),
        22 to listOf("video editing", "movie editing"),
        23 to listOf("game development", "make a game"),
        24 to listOf("coding", "programming", "software development"),
        25 to listOf("reasoning", "logical reasoning"),
        26 to listOf("robotics", "engineering", "robot", "spaceship", "spacecraft", "machine design"),
        27 to listOf("research", "research about", "satellite research", "satellite imagery", "aviation", "aircraft", "helicopter", "flight tracking"),
        28 to listOf("decision", "decision making"),
        29 to listOf("security recovery"),
        30 to listOf("system management"),
        31 to listOf("voice", "speech", "hearing"),
        32 to listOf("camera", "take a photo"),
        33 to listOf("recording", "media manager"),
        34 to listOf("sensor", "measure using sensor"),
        35 to listOf("vehicle speed"),
        36 to listOf("device transfer"),
        37 to listOf("emergency", "personal safety"),
        38 to listOf("emotion", "behaviour", "behavior"),
        39 to listOf("world monitoring"),
        40 to listOf("communication", "message"),
        41 to listOf("identity protection"),
        42 to listOf("navigation", "directions", "route", "nepal map", "district map", "offline map"),
        43 to listOf("invention", "invent", "innovation"),
        44 to listOf("personal robot"),
        45 to listOf("self learning", "improve performance"),
        46 to listOf("voice cloning", "my own voice"),
        47 to listOf("language", "translate", "translation"),
        48 to listOf("rename", "personality"),
        49 to listOf("situation awareness", "context"),
        50 to listOf("offline", "without internet"),
        51 to listOf("voice authentication"),
        52 to listOf("cloud backup", "restore backup"),
        53 to listOf("device recovery"),
        54 to listOf("device lock"),
        55 to listOf("restart protection"),
        56 to listOf("anti theft", "lost phone"),
        57 to listOf("nexus brain", "central intelligence"),
        58 to listOf("digital twin", "personal ai profile"),
        59 to listOf("workflow", "automate task"),
        60 to listOf("document", "file analysis", "pdf"),
        61 to listOf("data analytics", "analyze data", "business", "profit", "income", "cash flow", "share market", "stock market", "investment", "loan", "home loan", "emi", "tax planning", "tax calculation"),
        62 to listOf("dashboard"),
        63 to listOf("knowledge graph", "relationships"),
        64 to listOf("schedule", "time management"),
        65 to listOf("emergency communication"),
        66 to listOf("system health", "maintenance"),
        67 to listOf("natural intelligence"),
        68 to listOf("security shield"),
        69 to listOf("environment prediction"),
        70 to listOf("security operations center"),
        71 to listOf("weather", "temperature", "rain", "mausam"),
        72 to listOf("food scanner", "vegetable scanner"),
        73 to listOf("vehicle damage", "car safety"),
        74 to listOf("walk around scanner", "portable scanner"),
        75 to listOf("predictive protection"),
        76 to listOf("total backup", "disaster recovery"),
        77 to listOf("system renaming", "change alisha name"),
        78 to listOf("device failover", "continuous operations")
    ).groupBy(
        keySelector = { it.first },
        valueTransform = { it.second }
    ).mapValues { (_, groups) -> groups.flatten() }

    private val permissionSensitiveIds = setOf(
        4, 17, 18, 32, 33, 36, 46, 51, 52, 53,
        54, 55, 56, 59, 65, 76, 78
    )

    fun route(command: String): NexusUnifiedRoute {
        val input = command.lowercase().trim()

        if (input.isBlank()) {
            return NexusUnifiedRoute(
                originalCommand = command,
                matches = emptyList(),
                requiresPermission = false,
                coordinationPlan = "A command is required before routing."
            )
        }

        val scores = mutableMapOf<Int, MutableList<String>>()

        keywordMap.forEach { (id, terms) ->
            terms.forEach { term ->
                if (input.contains(term)) {
                    scores.getOrPut(id) { mutableListOf() }.add(term)
                }
            }
        }

        val matches = scores.mapNotNull { (id, terms) ->
            val capability = NexusCapabilityRegistry.findById(id)
                ?: return@mapNotNull null

            NexusCapabilityMatch(
                capability = capability,
                score = terms.distinct().size * 10,
                matchedTerms = terms.distinct()
            )
        }.sortedWith(
            compareByDescending<NexusCapabilityMatch> { it.score }
                .thenBy { it.capability.id }
        )

        val permissionRequired = matches.any {
            it.capability.id in permissionSensitiveIds
        }

        val plan = when {
            matches.isEmpty() ->
                "No reliable specialist match found. Request clarification or use Universal Knowledge."

            else ->
                "Coordinate ${matches.size} specialist capabilities through NEXUS Brain. " +
                "Verify sources, identify dependencies, check permissions, and combine results."
        }

        return NexusUnifiedRoute(
            originalCommand = command,
            matches = matches,
            requiresPermission = permissionRequired,
            coordinationPlan = plan
        )
    }
}

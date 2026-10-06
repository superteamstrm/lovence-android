package com.aleksekhhin.lovence.domain.ai

sealed interface SimStep {
    /** Status under my bubble: "Delivered", "Read 11:48 PM". */
    data class Meta(val text: String) : SimStep
    data object Typing : SimStep
    data class Reply(val text: String, val meta: String? = null) : SimStep
    /** The "Still want to send it?" card. */
    data object Question : SimStep
}

/** Delay from start (ms) → step. */
data class SimulationScript(val myMessage: String, val steps: List<Pair<Long, SimStep>>)

/** The AI boundary. Part 1 ships a stub; the backend implementation replaces only the Koin binding. */
interface ReflectionService {
    suspend fun simulateReply(draft: String): SimulationScript
}

/** Prototype script. Server-provided text by design, hence the one place English lives outside strings.xml. */
class StubReflectionService : ReflectionService {
    override suspend fun simulateReply(draft: String) = SimulationScript(
        myMessage = draft.trim().ifEmpty { "I miss you. Can we talk?" },
        steps = listOf(
            900L to SimStep.Meta("Delivered"),
            2200L to SimStep.Meta("Read 11:48 PM"),
            2700L to SimStep.Typing,
            3600L to SimStep.Reply("hey"),
            4300L to SimStep.Typing,
            5200L to SimStep.Reply("it’s late. i don’t think this is a good idea", meta = "Left on read"),
            5700L to SimStep.Question,
        ),
    )
}

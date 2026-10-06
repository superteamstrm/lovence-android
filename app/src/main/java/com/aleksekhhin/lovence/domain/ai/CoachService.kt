package com.aleksekhhin.lovence.domain.ai

import com.aleksekhhin.lovence.data.network.ProxyClient
import com.aleksekhhin.lovence.domain.journal.nameDistortion
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.util.Locale

/** What the coach says about one thought. `fromCoach` false = the on-device keyword guess stood in. */
data class NamedPattern(val distortion: String, val explanation: String?, val reframeStarter: String?, val fromCoach: Boolean)

interface CoachService {
    /** Never throws and never takes longer than ~12 s: the journal step must not block. */
    suspend fun namePattern(situation: String, thought: String, feelings: List<String>): NamedPattern
}

/** Gemini through the api-str.click proxy, same prompt and JSON contract as iOS `JournalCoachService`. */
class GeminiCoachService(private val proxy: ProxyClient, private val model: String = DEFAULT_MODEL) : CoachService {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun namePattern(situation: String, thought: String, feelings: List<String>): NamedPattern {
        val guess = NamedPattern(nameDistortion(thought), null, null, fromCoach = false)
        if (thought.isBlank()) return guess
        val raw = withTimeoutOrNull(TIMEOUT_MS) { runCatching { complete(prompt(situation, thought, feelings)) }.onFailure { android.util.Log.w(TAG, "coach request failed, using the on-device guess", it) }.getOrNull() }
            ?: return guess.also { android.util.Log.w(TAG, "coach: no answer within ${TIMEOUT_MS} ms") }
        return parse(raw) ?: guess.also { android.util.Log.w(TAG, "coach: unparseable reply: ${raw.take(200)}") }
    }

    private suspend fun complete(prompt: String): String {
        val body = buildJsonObject {
            put("provider", "google"); put("model", model)
            put("input", buildJsonObject {
                put("contents", buildJsonArray { add(buildJsonObject { put("role", "user"); put("parts", buildJsonArray { add(buildJsonObject { put("text", prompt) }) }) }) })
                put("systemInstruction", buildJsonObject { put("parts", buildJsonArray { add(buildJsonObject { put("text", systemPrompt()) }) }) })
                put("generationConfig", buildJsonObject { put("temperature", 0.4); put("maxOutputTokens", 600); put("responseMimeType", "application/json"); put("thinkingConfig", buildJsonObject { put("thinkingBudget", 0) }) })
            })
        }
        return extractText(proxy.post("chat/completions", body)) ?: error("empty reply")
    }

    /** The proxy is a pass-through, so three envelopes are accepted: Gemini's own, `{result: …}`, OpenAI-style. */
    private fun extractText(r: JsonObject): String? {
        fun gemini(o: JsonObject?): String? = (o?.get("candidates") as? JsonArray)?.firstOrNull()?.jsonObject?.get("content")?.jsonObject?.get("parts")?.jsonArray
            ?.mapNotNull { it.jsonObject["text"]?.jsonPrimitive?.content }?.joinToString("")?.ifBlank { null }
        return gemini(r) ?: gemini(r["result"] as? JsonObject)
            ?: (r["choices"] as? JsonArray)?.firstOrNull()?.jsonObject?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.content?.ifBlank { null }
    }

    private fun parse(raw: String): NamedPattern? {
        val start = raw.indexOf('{'); val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        val o = runCatching { json.parseToJsonElement(raw.substring(start, end + 1)).jsonObject }.getOrNull() ?: return null
        val key = o["pattern"]?.jsonPrimitive?.content?.trim() ?: return null
        val name = PATTERNS[key] ?: return null
        return NamedPattern(name, o["explanation"]?.jsonPrimitive?.content?.trim()?.ifBlank { null }, o["reframe"]?.jsonPrimitive?.content?.trim()?.ifBlank { null }, fromCoach = true)
    }

    private fun prompt(situation: String, thought: String, feelings: List<String>) =
        "What happened: ${situation.ifBlank { "-" }}\nThe thought: $thought\nFeelings: ${feelings.joinToString(", ").ifBlank { "-" }}"

    private fun systemPrompt() = """
        You help someone after a breakup look at one painful thought, CBT-style. You are not a therapist and never diagnose.
        Pick the single thinking pattern that fits the thought best, from exactly these keys: ${PATTERNS.keys.joinToString(", ")}.
        Answer with JSON only: {"pattern": "<key>", "explanation": "<text>", "reframe": "<text>"}.
        - explanation: 1-2 short sentences to the person ("you"), quoting a few of their own words, saying what part is a guess or a jump rather than a fact. Gentle, never blaming.
        - reframe: 1-2 sentences in the first person ("I"), truer and kinder, that they could keep as their own. No advice, no exclamation marks.
        - Write both texts in ${Locale.getDefault().getDisplayLanguage(Locale.ENGLISH)}.
    """.trimIndent()

    companion object {
        /** iOS reads this from Adapty remote config (`aiCoachModel`); the default is the same there. */
        private const val TAG = "Coach"
        const val DEFAULT_MODEL = "gemini-3.5-flash"
        const val TIMEOUT_MS = 12_000L
        /** Model keys (shared with iOS `RDDistortion`) → the names the journal stores and shows. */
        val PATTERNS = linkedMapOf(
            "mindReading" to "Mind reading", "fortuneTelling" to "Fortune telling", "catastrophising" to "Catastrophising", "allOrNothing" to "All-or-nothing",
            "overgeneralising" to "Overgeneralising", "personalising" to "Personalising", "labelling" to "Labelling", "shouldStatements" to "Should statements",
            "emotionalReasoning" to "Emotional reasoning", "discountingPositive" to "Discounting the positive",
        )
    }
}

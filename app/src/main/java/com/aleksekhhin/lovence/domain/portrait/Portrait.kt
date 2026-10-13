package com.aleksekhhin.lovence.domain.portrait

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Portrait of Your Future Love (prototype 20 / 23 / 24, iOS `SoulmateFlow`): seven scored questions put the user into one
 * of four ways of loving. Words only, no faces, no genders. Content in `assets/content/portrait.json`, exported from the iOS strings
 * by `tools/import_ios_content.py`-style extraction; the option → archetype weights live here because iOS keeps them in code.
 */
enum class Archetype(val key: String) { SteadyAnchor("steadyAnchor"), WarmConfidant("warmConfidant"), IndependentEqual("independentEqual"), CuriousExplorer("curiousExplorer") }

/** Every text carries all the languages iOS ships; `Localized.pick()` resolves one at load time. */
typealias Localized = Map<String, String>

data class Trait(val title: String, val description: String)
data class ArchetypeText(val title: String, val summary: String, val teaser: String, val qualities: List<Trait>, val healthyLove: List<Trait>, val redFlags: List<Trait>)
data class PortraitOption(val id: String, val title: String)
data class PortraitQuestion(val id: String, val title: String, val options: List<PortraitOption>)

@Serializable private data class TraitDto(val title: Localized, val description: Localized)
@Serializable private data class ArchetypeDto(val title: Localized, val summary: Localized, val teaser: Localized, val qualities: List<TraitDto>, val healthyLove: List<TraitDto>, val redFlags: List<TraitDto>)
@Serializable private data class OptionDto(val id: String, val title: Localized)
@Serializable private data class QuestionDto(val id: String, val title: Localized, val options: List<OptionDto>)
@Serializable private data class PortraitDto(val archetypes: Map<String, ArchetypeDto>, val questions: List<QuestionDto>)

object PortraitCatalog {
    var questions: List<PortraitQuestion> = emptyList(); private set
    private var texts: Map<String, ArchetypeText> = emptyMap()
    fun text(a: Archetype): ArchetypeText = texts.getValue(a.key)
    fun load(context: Context) = load(context.assets.open("content/portrait.json").bufferedReader().readText())
    fun load(jsonText: String) {
        val dto = Json { ignoreUnknownKeys = true }.decodeFromString<PortraitDto>(jsonText)
        fun trait(t: TraitDto) = Trait(t.title.pick(), t.description.pick())
        questions = dto.questions.map { q -> PortraitQuestion(q.id, q.title.pick(), q.options.map { PortraitOption(it.id, it.title.pick()) }) }
        texts = dto.archetypes.mapValues { (_, a) ->
            ArchetypeText(a.title.pick(), a.summary.pick(), a.teaser.pick(), a.qualities.map(::trait), a.healthyLove.map(::trait), a.redFlags.map(::trait))
        }
    }
}

/** Device language against the iOS-style keys (`en`, `pt-BR`, `zh-Hans`), widest match first, English last. */
fun Localized.pick(): String {
    val l = java.util.Locale.getDefault()
    val lang = l.language.lowercase()
    val script = l.script
    val region = l.country.uppercase()
    val candidates = buildList {
        if (script.isNotEmpty() && region.isNotEmpty()) add("$lang-$script-$region")
        if (script.isNotEmpty()) add("$lang-$script")
        if (region.isNotEmpty()) add("$lang-$region")
        if (lang == "zh") add(if (region in setOf("TW", "HK", "MO")) "zh-Hant" else "zh-Hans")
        add(lang)
        add("en")
    }
    for (key in candidates) this[key]?.takeIf { it.isNotBlank() }?.let { return it }
    return values.firstOrNull() ?: ""
}

object PortraitScoring {
    private val A = Archetype.SteadyAnchor; private val W = Archetype.WarmConfidant; private val I = Archetype.IndependentEqual; private val C = Archetype.CuriousExplorer
    /** option id → (primary +2, secondary +1), exactly as iOS `SoulmatePersonalityQuestion.options`. */
    val weights: Map<String, Pair<Archetype, Archetype>> = mapOf(
        "emotionalSafety" to (A to W), "passion" to (C to W), "mutualSupport" to (W to A), "freedom" to (I to C), "growingTogether" to (C to I),
        "calm" to (A to I), "desired" to (W to C), "understood" to (W to A), "inspired" to (C to W), "freeToBeMyself" to (I to C),
        "honestWords" to (W to A), "qualityTime" to (W to A), "affection" to (W to C), "thoughtfulActions" to (A to W), "consistentlyPresent" to (A to W),
        "talkCalmly" to (A to W), "takeSpace" to (I to A), "feelHeard" to (W to A), "practicalSolution" to (I to A), "reassurance" to (W to A),
        "calmGrounded" to (A to I), "warmCaring" to (W to A), "confidentDecisive" to (I to C), "curiousAdventurous" to (C to I), "creativeExpressive" to (C to W),
        "together" to (W to A), "closeWithIndependence" to (A to W), "equalBalance" to (I to A), "plentyOfSpace" to (I to C),
        "emotionalAvailability" to (W to A), "consistency" to (A to W), "honesty" to (W to I), "respectForBoundaries" to (I to A), "opennessToGrowth" to (C to I),
    )
    /** Tie-break order from the spec: Q1, Q2, Q7, Q5, Q6, Q4, Q3; then a fixed fallback order. Never random. */
    private val tieBreak = listOf("q1", "q2", "q7", "q5", "q6", "q4", "q3")
    private val fallback = listOf(A, W, I, C)

    /** @param answers question id → option id, all seven present. Ranked best match first. */
    fun rank(answers: Map<String, String>): List<Archetype> {
        val scores = Archetype.entries.associateWith { 0 }.toMutableMap(); val primaries = Archetype.entries.associateWith { 0 }.toMutableMap()
        answers.values.mapNotNull { weights[it] }.forEach { (p, s) -> scores[p] = scores.getValue(p) + 2; scores[s] = scores.getValue(s) + 1; primaries[p] = primaries.getValue(p) + 1 }
        val cmp = Comparator<Archetype> { a, b ->
            if (scores[a] != scores[b]) return@Comparator scores.getValue(b) - scores.getValue(a)
            if (primaries[a] != primaries[b]) return@Comparator primaries.getValue(b) - primaries.getValue(a)
            for (q in tieBreak) { val p = answers[q]?.let { weights[it]?.first } ?: continue; if ((p == a) != (p == b)) return@Comparator if (p == a) -1 else 1 }
            fallback.indexOf(a) - fallback.indexOf(b)
        }
        return Archetype.entries.sortedWith(cmp)
    }
}

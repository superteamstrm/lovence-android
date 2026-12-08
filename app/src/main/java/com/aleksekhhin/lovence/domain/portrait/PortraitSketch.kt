package com.aleksekhhin.lovence.domain.portrait

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/** Who the sketch shows — what the "who would you like to see" step resolves to. */
enum class PortraitSubject(internal val words: String) {
    Man("an adult man"), Woman("an adult woman"), Androgynous("an adult androgynous person"),
}

/** Where a drawing is in the proxy's queue. Anything unrecognised reads as "keep waiting". */
enum class SketchStatus { Queued, InProgress, Completed, Failed, Unknown }

/**
 * The Future Love sketch (iOS `PortraitSketch` + `PortraitSketchAPIService`, MT-113): the prompt
 * built from the quiz, and the shape of the proxy's image queue. Pure, so all of it is tested.
 *
 * The prompt is iOS's word for word and stays English whatever the app language — it is for the
 * model only, and the two apps must draw the same thing. The archetype sets the mood, the
 * "energy" answer (question five) the expression, the last step who is drawn.
 */
object PortraitSketch {
    /** Nano Banana 2 text-to-image, as iOS. `portrait_model` in the general config overrides it. */
    const val DEFAULT_MODEL = "fal-ai/nano-banana-2"

    /** The question whose answer adds the expression (`SoulmatePersonalityQuestion.energy`). */
    const val ENERGY_QUESTION_ID = "q5"

    fun prompt(archetype: Archetype, energyOptionId: String?, subject: PortraitSubject): String {
        val details = listOfNotNull(mood(archetype), ENERGY_DETAIL[energyOptionId]).joinToString("; ")
        return "A hand-drawn pencil sketch portrait of ${subject.words}, head and shoulders, three-quarter view. $details. " +
            "Graphite on warm cream paper, loose confident linework, soft cross-hatching, gentle light, a few faint " +
            "background strokes, subtle warm sepia accents. Tender, hopeful, romantic mood — an artist's sketchbook study. " +
            "An imagined person, not a real or famous individual. No text, letters, signature, frame or watermark."
    }

    /**
     * fal's text-to-image input. The Flux family sizes the image with `image_size`; Nano Banana,
     * Imagen and most others take `aspect_ratio` — a model swapped in from the config gets
     * whichever its family expects.
     */
    fun input(prompt: String, model: String): JsonObject = buildJsonObject {
        put("prompt", prompt)
        put("num_images", 1)
        put("output_format", "jpeg")
        if ("flux" in model) put("image_size", "portrait_4_3") else put("aspect_ratio", "3:4")
    }

    /** Body of `POST queue/submit`. */
    fun submitBody(prompt: String, model: String): JsonObject = buildJsonObject {
        put("provider", "fal")
        put("model", model)
        put("input", input(prompt, model))
    }

    fun requestId(response: JsonObject): String? = response.string("request_id")

    fun status(response: JsonObject): SketchStatus = when (response.string("status")?.lowercase()) {
        "queued" -> SketchStatus.Queued
        "in_progress" -> SketchStatus.InProgress
        "completed" -> SketchStatus.Completed
        "failed" -> SketchStatus.Failed
        else -> SketchStatus.Unknown
    }

    /**
     * `{images: [{url}]}` — fal's text-to-image output. Nano Banana can answer with words and no
     * image (a refusal), which leaves this null. Only an https address is taken: the app goes and
     * fetches whatever this returns.
     */
    fun imageUrl(result: JsonObject): String? =
        ((result["images"] as? JsonArray)?.firstOrNull() as? JsonObject)?.string("url")?.takeIf { it.startsWith("https://") }

    private fun JsonObject.string(key: String): String? =
        runCatching { this[key]?.jsonPrimitive?.contentOrNull }.getOrNull()?.takeIf { it.isNotBlank() }

    private fun mood(archetype: Archetype): String = when (archetype) {
        Archetype.SteadyAnchor -> "a calm, steady gaze and a soft reassuring smile, relaxed shoulders, a grounded and patient presence"
        Archetype.WarmConfidant -> "warm kind eyes and an open, attentive expression, head slightly tilted as if really listening"
        Archetype.IndependentEqual -> "a self-assured direct gaze and a quiet half-smile, upright composed posture, respectful and sure of themselves"
        Archetype.CuriousExplorer -> "bright curious eyes and an easy grin, slightly windswept hair, lively playful energy"
    }

    /** Keyed by the option id of question five. */
    private val ENERGY_DETAIL = mapOf(
        "calmGrounded" to "an unhurried, peaceful air",
        "warmCaring" to "a caring warmth in the face",
        "confidentDecisive" to "a confident, decisive look",
        "curiousAdventurous" to "a spark of adventure in the eyes",
        "creativeExpressive" to "an artistic, expressive feel",
    )
}

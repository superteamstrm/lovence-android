package com.aleksekhhin.lovence.domain.palm

import android.graphics.Bitmap
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.data.network.BackendClient
import com.aleksekhhin.lovence.data.network.BackendFunction
import com.aleksekhhin.lovence.data.network.ImageEncoder
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.Locale

enum class PalmSide(val labelRes: Int, val prompt: String) { Left(R.string.palm_left, "left palm"), Right(R.string.palm_right, "right palm"), Either(R.string.palm_either, "palm") }

/** `title` is the one-line reading, `description` the paragraph under it (API.md). */
data class PalmSection(val title: String, val description: String)

/** The five blocks of screen 25 Palm reading: three line readings plus two synthesis blocks, all free. Server keys are fixed (lovePalm schema); the prompt tells it what each block means. */
data class PalmReading(val heart: PalmSection, val head: PalmSection, val life: PalmSection, val together: PalmSection, val question: PalmSection) {
    val lines get() = listOf(heart, head, life)
}

interface PalmService { suspend fun read(photo: Bitmap, side: PalmSide): PalmReading }

class PalmServiceImpl(private val backend: BackendClient, private val encoder: ImageEncoder) : PalmService {
    override suspend fun read(photo: Bitmap, side: PalmSide): PalmReading {
        val language = Locale.getDefault().getDisplayLanguage(Locale.ENGLISH)
        val prompt = "Write a warm, personal palm reading about how this person loves, based on the attached photo of a ${side.prompt}. " +
            "They are recently out of a relationship. Palmistry is a story, not a science: use the lines as prompts for reflection, never as predictions, " +
            "and phrase each block as a reflection that ends with one honest question to them. Fill every section: " +
            "loveStyle — the heart line: how they love; title is a short name for the shape of the line (e.g. “Long and slightly curved”), description reads it and ends with a question; " +
            "howYouConnect — the head line: how they decide, especially about people; same shape; " +
            "feelsSafe — the life line: what steadies them, routines and anchors that are theirs; same shape; " +
            "relationshipStrength — how the three lines talk to each other: one synthesis of heart, head and life together; " +
            "patternToWatch — one question to sit with this week, drawn from the reading; title is the question itself, description says gently why. " +
            "Each title is a single short line, each description around 500 characters of plain prose (no headers, no lists, no markdown). " +
            "Write every title and description in $language."
        val r = backend.send(BackendFunction.LovePalm, prompt, listOf(encoder.encode(photo, 1)))
        fun s(key: String) = r[key]!!.jsonObject.let { PalmSection(it["title"]!!.jsonPrimitive.content, it["description"]!!.jsonPrimitive.content) }
        return PalmReading(heart = s("loveStyle"), head = s("howYouConnect"), life = s("feelsSafe"), together = s("relationshipStrength"), question = s("patternToWatch"))
    }
}

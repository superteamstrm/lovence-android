package com.aleksekhhin.lovence.domain.findwords

import android.graphics.Bitmap
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.data.network.BackendClient
import com.aleksekhhin.lovence.data.network.BackendFunction
import com.aleksekhhin.lovence.data.network.ImageEncoder
import com.aleksekhhin.lovence.domain.profile.Goal
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import java.util.Locale

/** Modes re-cut for the declared goal (prototype FindWordsStart.html). "Start a conversation" is a mode in iOS too, with no day-30 lock. */
enum class WordsMode(val titleRes: Int, val subRes: Int, val prompt: String) {
    Reply(R.string.fw_mode_reply, R.string.fw_mode_reply_sub, "help the user reply to the last message they received without restarting the relationship"),
    SayNo(R.string.fw_mode_sayno, R.string.fw_mode_sayno_sub, "help the user decline an invitation or a request to talk, kindly but clearly"),
    Close(R.string.fw_mode_close, R.string.fw_mode_close_sub, "help the user end the conversation without a fight and without leaving the door open"),
    Start(R.string.fw_mode_start, R.string.fw_mode_start_sub, "help the user start a conversation with their ex after a stretch of distance, without pressure and without asking to get back together"),
}
enum class WordsTone(val titleRes: Int, val prompt: String) {
    Warm(R.string.fw_tone_warm, "warm but firm"), Plain(R.string.fw_tone_plain, "plain and matter-of-fact"), Firm(R.string.fw_tone_firm, "firm and brief"),
}

interface FindWordsService {
    /** 1–5 screenshots in reading order. Returns the suggested replies — usually 10, never guaranteed (API.md). */
    suspend fun suggest(screenshots: List<Bitmap>, mode: WordsMode, tone: WordsTone, goal: Goal?, theirMessage: String, context: String): List<String>
}

class FindWordsServiceImpl(private val backend: BackendClient, private val encoder: ImageEncoder) : FindWordsService {
    override suspend fun suggest(screenshots: List<Bitmap>, mode: WordsMode, tone: WordsTone, goal: Goal?, theirMessage: String, context: String): List<String> {
        require(screenshots.size in 1..5)
        val goalLine = when (goal) {
            Goal.distance -> "keep distance from this ex — no bait, no questions, nothing that restarts the loop"
            Goal.clarity -> "stay calm and honest with this ex — one message, no pressure, leave them free to choose"
            else -> "stay calm with this ex — nothing that commits either way"
        }
        val prompt = buildString {
            append("Read the attached conversation screenshot(s) with the user's ex-partner and suggest short reply options the user could send next, one or two sentences each. ")
            append("Situation: ${mode.prompt}. The user's goal: $goalLine. Tone: ${tone.prompt}. No flirting, no bait. ")
            if (theirMessage.isNotBlank()) append("Their last message, as the user typed it: \"${theirMessage.trim()}\". ")
            if (context.isNotBlank()) append("Additional context from the user: ${context.trim()}. ")
            append("Write every reply in ${Locale.getDefault().getDisplayLanguage(Locale.ENGLISH)}.")
        }
        val r = backend.send(BackendFunction.FlirtOne, prompt, screenshots.map { encoder.encode(it, screenshots.size) })
        return r["phrases"]!!.jsonArray.map { it.jsonPrimitive.content }.filter { it.isNotBlank() }
    }
}

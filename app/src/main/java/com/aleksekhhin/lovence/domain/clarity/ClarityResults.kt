package com.aleksekhhin.lovence.domain.clarity

import androidx.annotation.StringRes
import com.aleksekhhin.lovence.R

/**
 * The copy is carried as resource ids, not text: the branch a reader lands on is logic worth testing
 * without a Context, while the words themselves have to translate with the rest of the app.
 */
data class ResultContent(
    @StringRes val titleRes: Int,
    @StringRes val paragraphs: List<Int>,
    @StringRes val ctaRes: Int = R.string.common_continue,
)

/** Pure port of iOS `ReconnectionResultEngine`: answers (field → option ids) in, copy out. */
object ClarityResults {
    private fun Map<String, List<String>>.one(field: String) = this[field]?.firstOrNull()
    private fun Map<String, List<String>>.set(field: String) = this[field].orEmpty().toSet()

    fun contactAllowed(a: Map<String, List<String>>) = !(a.one("day5BoundaryRequest") == "yes" || a.one("day5Blocked") == "yes")

    fun reconnectionReady(a: Map<String, List<String>>) = !(a.one("day11RequestedNoContact") == "yes" || a.one("day11Blocked") == "yes" ||
        a.one("day11AcceptNoResponse") == "no" || a.one("day11AcceptDirectRejection") == "no" || a.one("day11StopAfterOneMessage") == "no")

    fun day3Type(a: Map<String, List<String>>): String {
        val s = a.set("day3ReconnectionReasons")
        val love = s.intersect(setOf("i_genuinely_love_them", "we_were_good_together", "i_believe_things_could_be_different")).size
        val fear = s.intersect(setOf("i'm_afraid_of_losing_them", "i_don't_want_them_with_someone_else", "i'm_scared_of_being_alone", "i_miss_how_they_made_me_feel")).size
        return when { fear > love -> "fear_of_loss"; love > fear -> "emotional_attachment"; else -> "mixed" }
    }

    fun day8Type(a: Map<String, List<String>>): String {
        val s = a.set("day8ReciprocitySignals")
        if (s.any { it in setOf("ignored_me", "asked_me_not_to_contact_them") }) return "low"
        return if (s.intersect(setOf("contacted_me_first", "asked_about_my_life", "kept_conversations_going", "suggested_seeing_me", "responded_warmly")).size >= 3) "strong" else "mixed"
    }

    fun content(kind: ResultKind, a: Map<String, List<String>>): ResultContent = when (kind) {
        ResultKind.Day3 -> when (day3Type(a)) {
            "fear_of_loss" -> ResultContent(R.string.clr_d3_fear_title, listOf(R.string.clr_d3_fear_p1))
            "emotional_attachment" -> ResultContent(R.string.clr_d3_love_title, listOf(R.string.clr_d3_love_p1))
            else -> ResultContent(R.string.clr_d3_mixed_title, listOf(R.string.clr_d3_mixed_p1))
        }
        ResultKind.Day5Boundary -> if (!contactAllowed(a)) ResultContent(R.string.clr_d5_clear_title, listOf(R.string.clr_d5_clear_p1))
            else ResultContent(R.string.clr_d5_open_title, listOf(R.string.clr_d5_open_p1))
        ResultKind.Day8Reciprocity -> when (day8Type(a)) {
            "strong" -> ResultContent(R.string.clr_d8_strong_title, listOf(R.string.clr_d8_strong_p1))
            "low" -> ResultContent(R.string.clr_d8_low_title, listOf(R.string.clr_d8_low_p1))
            else -> ResultContent(R.string.clr_d8_mixed_title, listOf(R.string.clr_d8_mixed_p1))
        }
        ResultKind.Day9Intentions -> {
            val reaction = a.one("day9DesiredReaction"); val noReply = a.one("day9AcceptNoReply")
            when {
                reaction in setOf("guilty", "afraid_of_losing_me") || noReply == "no" ->
                    ResultContent(R.string.clr_d9_pressure_title, listOf(R.string.clr_d9_pressure_p1))
                reaction in setOf("safe_to_respond", "curious", "understood") && noReply == "yes" ->
                    ResultContent(R.string.clr_d9_connection_title, listOf(R.string.clr_d9_connection_p1))
                else -> ResultContent(R.string.clr_d9_reassurance_title, listOf(R.string.clr_d9_reassurance_p1))
            }
        }
        ResultKind.Day11Readiness -> if (reconnectionReady(a)) ResultContent(R.string.clr_d11_ready_title, listOf(R.string.clr_d11_ready_p1))
            else ResultContent(
                R.string.clr_d11_notready_title,
                listOf(
                    if (a.one("day11RequestedNoContact") == "yes" || a.one("day11Blocked") == "yes") R.string.clr_d11_notready_boundary
                    else R.string.clr_d11_notready_silence,
                ),
            )
        ResultKind.Day12Message -> if (!contactAllowed(a) || !reconnectionReady(a)) ResultContent(
            R.string.clr_d12_hold_title,
            listOf(
                if (!contactAllowed(a)) R.string.clr_d12_hold_boundary else R.string.clr_d12_hold_notready,
                R.string.clr_d12_hold_p2,
            ),
        )
            else ResultContent(
                R.string.clr_d12_send_title,
                listOf(
                    R.string.clr_d12_send_p1,
                    when (a.one("day9ContactReason")) {
                        "i_want_to_apologize" -> R.string.clr_d12_msg_apology
                        "they_contacted_me_first" -> R.string.clr_d12_msg_they_first
                        else -> R.string.clr_d12_msg_default
                    },
                    R.string.clr_d12_send_p3,
                ),
            )
        ResultKind.Day13Response -> when (a.one("day13ResponseType")) {
            "they_replied_warmly" -> ResultContent(R.string.clr_d13_warm_title, listOf(R.string.clr_d13_warm_p1))
            "they_replied_neutrally" -> ResultContent(R.string.clr_d13_neutral_title, listOf(R.string.clr_d13_neutral_p1))
            "they_replied_coldly" -> ResultContent(R.string.clr_d13_cold_title, listOf(R.string.clr_d13_cold_p1))
            "they_said_they_don't_want_contact" -> ResultContent(R.string.clr_d13_no_title, listOf(R.string.clr_d13_no_p1))
            else -> ResultContent(R.string.clr_d13_silence_title, listOf(R.string.clr_d13_silence_p1))
        }
        ResultKind.Day14Final -> when (a.one("day13ResponseType")) {
            "they_replied_warmly" -> ResultContent(R.string.clr_d14_warm_title, listOf(R.string.clr_d14_warm_p1), R.string.clr_d14_warm_cta)
            "they_replied_neutrally" -> ResultContent(R.string.clr_d14_neutral_title, listOf(R.string.clr_d14_neutral_p1), R.string.clr_d14_neutral_cta)
            "they_replied_coldly" -> ResultContent(R.string.clr_d14_cold_title, listOf(R.string.clr_d14_cold_p1), R.string.clr_d14_cold_cta)
            "they_said_they_don't_want_contact" -> ResultContent(R.string.clr_d14_no_title, listOf(R.string.clr_d14_no_p1), R.string.clr_d14_no_cta)
            else -> ResultContent(R.string.clr_d14_silence_title, listOf(R.string.clr_d14_silence_p1), R.string.clr_d14_silence_cta)
        }
    }
}

package com.aleksekhhin.lovence.domain.clarity

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import com.aleksekhhin.lovence.R

/** Screen kinds of a Clarity day (ported from iOS `ReconnectionCourseContent`, 2026-10-05). Days 1–4 and 14 keep their hand-built screens. */
sealed interface CScreen {
    /**
     * [options] is the array a reader sees; [optionIds] is what gets stored and what the result engine
     * matches on. They are separate on purpose — an answer saved in German has to still mean "yes" after
     * the phone switches to English, and the ids are the iOS ones, so saved sessions survive both.
     */
    data class Single(@StringRes val question: Int, @ArrayRes val options: Int, val optionIds: List<String>, val field: String) : CScreen
    data class Multi(
        @StringRes val question: Int,
        @StringRes val subtitle: Int?,
        @ArrayRes val options: Int,
        val optionIds: List<String>,
        val field: String,
        val min: Int = 1,
        val max: Int? = null,
    ) : CScreen
    data class Insight(@StringRes val title: Int, @ArrayRes val paragraphs: Int) : CScreen
    data class Result(val kind: ResultKind) : CScreen
    data object MoodRing : CScreen
    data object MoodCompare : CScreen
    data class Timer(val seconds: Int, @StringRes val title: Int, @StringRes val subtitle: Int) : CScreen
    data object Commitments : CScreen
    data class DayComplete(@StringRes val title: Int, @StringRes val body: Int) : CScreen
}

enum class ResultKind { Day3, Day5Boundary, Day8Reciprocity, Day9Intentions, Day11Readiness, Day12Message, Day13Response, Day14Final }

data class ClarityDay(
    val index: Int,
    @StringRes val title: Int,
    @StringRes val subtitle: Int? = null,
    val minutes: Int,
    val screens: List<CScreen> = emptyList(),
) {
    /** Hand-built in `ClarityDayScreen` (prototype design); the generic flow renders the rest. */
    val isHandBuilt get() = screens.isEmpty()
}

/** iOS stores an option as its id: lowercase, spaces → underscores. Results match on these. */
fun optionId(title: String) = title.lowercase().replace(' ', '_')

object ClarityContent {
    val phases = listOf(1..4 to R.string.cl_phase_break, 5..9 to R.string.cl_phase_see, 10..14 to R.string.cl_phase_choose)

    private val yesUnsureNo = listOf("yes", "i'm_not_sure", "no")
    private val yesNo = listOf("yes", "no")

    val days: List<ClarityDay> = listOf(
        ClarityDay(1, R.string.cl_d1_title, R.string.cl_d1_sub, 5),
        ClarityDay(2, R.string.cl_d2_title, null, 6),
        ClarityDay(3, R.string.cl_d3_title, null, 5),
        ClarityDay(4, R.string.cl_d4_title, null, 6),
        ClarityDay(5, R.string.cl_d5_title, null, 5, listOf(
            CScreen.Single(R.string.cl_d5_q1, R.array.cl_d5_q1_options, listOf("yes", "no", "i'm_not_sure"), "day5BoundaryRequest"),
            CScreen.Single(R.string.cl_d5_q2, R.array.cl_yes_no, yesNo, "day5Blocked"),
            CScreen.Single(R.string.cl_d5_q3, R.array.cl_d5_q3_options, listOf("yes", "no", "it_was_unclear"), "day5RelationshipOver"),
            CScreen.Result(ResultKind.Day5Boundary),
            CScreen.Insight(R.string.cl_d5_insight, R.array.cl_d5_insight_paragraphs),
            CScreen.MoodRing,
            CScreen.DayComplete(R.string.cl_d5_done, R.string.cl_d5_done_body),
        )),
        ClarityDay(6, R.string.cl_d6_title, null, 6, listOf(
            CScreen.Insight(R.string.cl_d6_insight, R.array.cl_d6_insight_paragraphs),
            CScreen.Commitments,
            CScreen.MoodRing,
            CScreen.DayComplete(R.string.cl_d6_done, R.string.cl_d6_done_body),
        )),
        ClarityDay(7, R.string.cl_d7_title, null, 5, listOf(
            CScreen.MoodCompare,
            CScreen.Single(R.string.cl_d7_q1, R.array.cl_yes_unsure_no, yesUnsureNo, "day7StillWantsRelationship"),
            CScreen.Single(R.string.cl_d7_q2, R.array.cl_yes_unsure_no, yesUnsureNo, "day7AcceptRejection"),
            CScreen.Insight(R.string.cl_d7_insight, R.array.cl_d7_insight_paragraphs),
            CScreen.DayComplete(R.string.cl_d7_done, R.string.cl_d7_done_body),
        )),
        ClarityDay(8, R.string.cl_d8_title, null, 5, listOf(
            CScreen.Multi(
                R.string.cl_d8_q1, null, R.array.cl_d8_q1_options,
                listOf("contacted_me_first", "asked_about_my_life", "kept_conversations_going", "suggested_seeing_me", "responded_warmly", "responded_briefly", "ignored_me", "asked_me_not_to_contact_them"),
                "day8ReciprocitySignals",
            ),
            CScreen.Result(ResultKind.Day8Reciprocity),
            CScreen.Insight(R.string.cl_d8_insight, R.array.cl_d8_insight_paragraphs),
            CScreen.MoodRing,
            CScreen.DayComplete(R.string.cl_d8_done, R.string.cl_d8_done_body),
        )),
        ClarityDay(9, R.string.cl_d9_title, null, 5, listOf(
            CScreen.Single(
                R.string.cl_d9_q1, R.array.cl_d9_q1_options,
                listOf("i_want_to_reconnect", "i_want_to_apologize", "i_need_closure", "i_want_to_know_if_they_miss_me", "i_want_another_chance", "they_contacted_me_first"),
                "day9ContactReason",
            ),
            CScreen.Single(
                R.string.cl_d9_q2, R.array.cl_d9_q2_options,
                listOf("safe_to_respond", "curious", "loved", "guilty", "afraid_of_losing_me", "understood"),
                "day9DesiredReaction",
            ),
            CScreen.Single(R.string.cl_d9_q3, R.array.cl_yes_unsure_no, yesUnsureNo, "day9AcceptNoReply"),
            CScreen.Result(ResultKind.Day9Intentions),
            CScreen.Insight(R.string.cl_d9_insight, R.array.cl_d9_insight_paragraphs),
            CScreen.MoodRing,
            CScreen.DayComplete(R.string.cl_d9_done, R.string.cl_d9_done_body),
        )),
        ClarityDay(10, R.string.cl_d10_title, null, 6, listOf(
            CScreen.Timer(90, R.string.cl_d10_timer, R.string.cl_d10_timer_sub),
            CScreen.Single(
                R.string.cl_d10_q1, R.array.cl_d10_q1_options,
                listOf("chest", "stomach", "throat", "everywhere", "i'm_not_sure"),
                "day10DiscomfortLocation",
            ),
            CScreen.Multi(
                R.string.cl_d10_q2, R.string.cl_d10_q2_sub, R.array.cl_d10_q2_options,
                listOf("put_my_phone_away", "go_for_a_walk", "listen_to_music", "text_a_friend_instead", "write_in_unsent_messages", "use_sos", "take_a_shower", "go_to_sleep_without_checking_again"),
                "day10CopingPlan", 1, 3,
            ),
            CScreen.Insight(R.string.cl_d10_insight, R.array.cl_d10_insight_paragraphs),
            CScreen.MoodRing,
            CScreen.DayComplete(R.string.cl_d10_done, R.string.cl_d10_done_body),
        )),
        ClarityDay(11, R.string.cl_d11_title, null, 5, listOf(
            CScreen.Single(R.string.cl_d11_q1, R.array.cl_yes_no, yesNo, "day11RequestedNoContact"),
            CScreen.Single(R.string.cl_d11_q2, R.array.cl_yes_no, yesNo, "day11Blocked"),
            CScreen.Single(R.string.cl_d11_q3, R.array.cl_yes_unsure_no, yesUnsureNo, "day11AcceptNoResponse"),
            CScreen.Single(R.string.cl_d11_q4, R.array.cl_yes_unsure_no, yesUnsureNo, "day11AcceptDirectRejection"),
            CScreen.Single(R.string.cl_d11_q5, R.array.cl_yes_unsure_no, yesUnsureNo, "day11StopAfterOneMessage"),
            CScreen.Single(R.string.cl_d11_q6, R.array.cl_d11_q6_options, listOf("to_connect", "mostly_to_feel_better", "i'm_not_sure"), "day11ReachingOutWhy"),
            CScreen.Result(ResultKind.Day11Readiness),
            CScreen.Insight(R.string.cl_d11_insight, R.array.cl_d11_insight_paragraphs),
            CScreen.MoodRing,
            CScreen.DayComplete(R.string.cl_d11_done, R.string.cl_d11_done_body),
        )),
        ClarityDay(12, R.string.cl_d12_title, R.string.cl_d12_sub, 5, listOf(
            CScreen.Result(ResultKind.Day12Message),
            CScreen.MoodRing,
            CScreen.DayComplete(R.string.cl_d12_done, R.string.cl_d12_done_body),
        )),
        ClarityDay(13, R.string.cl_d13_title, null, 5, listOf(
            CScreen.Single(
                R.string.cl_d13_q1, R.array.cl_d13_q1_options,
                listOf("they_replied_warmly", "they_replied_neutrally", "they_replied_coldly", "they_said_they_don't_want_contact", "they_haven't_replied"),
                "day13ResponseType",
            ),
            CScreen.Result(ResultKind.Day13Response),
            CScreen.Insight(R.string.cl_d13_insight, R.array.cl_d13_insight_paragraphs),
            CScreen.MoodRing,
            CScreen.DayComplete(R.string.cl_d13_done, R.string.cl_d13_done_body),
        )),
        ClarityDay(14, R.string.cl_d14_title, null, 7),
    )

    fun day(index: Int) = days.firstOrNull { it.index == index }
}

package com.aleksekhhin.lovence.domain.notifications

/** The three daily slots a nudge can fire in (PRD §Notifications: one push a day, never in quiet hours). */
enum class Slot { CheckIn, Task, Coach }

sealed interface Nudge {
    data object CheckIn : Nudge
    data class Task(val programName: String, val unitTitle: String) : Nudge
    data class Milestone(val days: Int) : Nudge
    data object Coach : Nudge
}

data class NudgeFlags(val quiet: Boolean, val task: Boolean, val checkIn: Boolean, val milestones: Boolean, val coach: Boolean)

data class NudgeInput(
    val slot: Slot,
    val hour: Int,
    val flags: NudgeFlags,
    val capUsedToday: Boolean,
    val checkedInToday: Boolean,
    val pendingTask: Nudge.Task?,
    val milestoneDaysToday: Int?,
    val weekCheckIns: Int,
)

object NudgePlanner {
    const val QUIET_FROM = 22
    const val QUIET_UNTIL = 8
    fun isQuiet(hour: Int) = hour >= QUIET_FROM || hour < QUIET_UNTIL

    /** Pure: which nudges to post for this run. Milestones do not count toward the daily cap. */
    fun plan(i: NudgeInput): List<Nudge> {
        if (i.flags.quiet && isQuiet(i.hour)) return emptyList()
        val out = mutableListOf<Nudge>()
        val capped = i.capUsedToday
        when (i.slot) {
            Slot.CheckIn -> {
                if (i.flags.checkIn && !i.checkedInToday && !capped) out += Nudge.CheckIn
                if (i.flags.milestones && i.milestoneDaysToday != null) out += Nudge.Milestone(i.milestoneDaysToday)
            }
            Slot.Task -> if (i.flags.task && !capped && i.pendingTask != null) out += i.pendingTask
            Slot.Coach -> if (i.flags.coach && !capped && i.weekCheckIns >= 3) out += Nudge.Coach
        }
        return out
    }
}

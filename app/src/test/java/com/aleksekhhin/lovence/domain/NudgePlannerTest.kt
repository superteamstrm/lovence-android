package com.aleksekhhin.lovence.domain

import com.aleksekhhin.lovence.domain.notifications.Nudge
import com.aleksekhhin.lovence.domain.notifications.NudgeFlags
import com.aleksekhhin.lovence.domain.notifications.NudgeInput
import com.aleksekhhin.lovence.domain.notifications.NudgePlanner
import com.aleksekhhin.lovence.domain.notifications.Slot
import org.junit.Assert.assertEquals
import org.junit.Test

class NudgePlannerTest {
    private val all = NudgeFlags(quiet = true, task = true, checkIn = true, milestones = true, coach = true)
    private val task = Nudge.Task("30-day action plan", "Put the phone in another room.")
    private fun input(slot: Slot, hour: Int = 20, flags: NudgeFlags = all, cap: Boolean = false, checked: Boolean = false, pending: Nudge.Task? = task, milestone: Int? = null, week: Int = 0) =
        NudgeInput(slot, hour, flags, cap, checked, pending, milestone, week)

    @Test fun `quiet hours silence everything, including milestones`() {
        assertEquals(emptyList<Nudge>(), NudgePlanner.plan(input(Slot.CheckIn, hour = 23, milestone = 7)))
        assertEquals(emptyList<Nudge>(), NudgePlanner.plan(input(Slot.Task, hour = 7)))
        assertEquals(listOf(task), NudgePlanner.plan(input(Slot.Task, hour = 21)))
    }

    @Test fun `quiet hours off lets the night through`() {
        assertEquals(listOf<Nudge>(Nudge.CheckIn), NudgePlanner.plan(input(Slot.CheckIn, hour = 23, flags = all.copy(quiet = false))))
    }

    @Test fun `check-in slot nudges only when not checked in and cap is free`() {
        assertEquals(listOf<Nudge>(Nudge.CheckIn), NudgePlanner.plan(input(Slot.CheckIn)))
        assertEquals(emptyList<Nudge>(), NudgePlanner.plan(input(Slot.CheckIn, checked = true)))
        assertEquals(emptyList<Nudge>(), NudgePlanner.plan(input(Slot.CheckIn, cap = true)))
    }

    @Test fun `milestone ignores the cap and comes with the check-in slot`() {
        assertEquals(listOf<Nudge>(Nudge.Milestone(7)), NudgePlanner.plan(input(Slot.CheckIn, cap = true, milestone = 7)))
        assertEquals(listOf(Nudge.CheckIn, Nudge.Milestone(1)), NudgePlanner.plan(input(Slot.CheckIn, milestone = 1)))
        assertEquals(emptyList<Nudge>(), NudgePlanner.plan(input(Slot.CheckIn, cap = true, milestone = 7, flags = all.copy(milestones = false))))
    }

    @Test fun `task slot needs a pending task and the flag`() {
        assertEquals(listOf(task), NudgePlanner.plan(input(Slot.Task)))
        assertEquals(emptyList<Nudge>(), NudgePlanner.plan(input(Slot.Task, pending = null)))
        assertEquals(emptyList<Nudge>(), NudgePlanner.plan(input(Slot.Task, flags = all.copy(task = false))))
        assertEquals(emptyList<Nudge>(), NudgePlanner.plan(input(Slot.Task, cap = true)))
    }

    @Test fun `coach note needs three check-ins this week`() {
        assertEquals(emptyList<Nudge>(), NudgePlanner.plan(input(Slot.Coach, hour = 9, week = 2)))
        assertEquals(listOf<Nudge>(Nudge.Coach), NudgePlanner.plan(input(Slot.Coach, hour = 9, week = 3)))
    }
}

package com.aleksekhhin.lovence.service.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.domain.checkin.CheckInRepository
import com.aleksekhhin.lovence.domain.nocontact.MILESTONE_DAYS
import com.aleksekhhin.lovence.domain.nocontact.NoContactRepository
import com.aleksekhhin.lovence.domain.notifications.Nudge
import com.aleksekhhin.lovence.domain.notifications.NudgeFlags
import com.aleksekhhin.lovence.domain.notifications.NudgeInput
import com.aleksekhhin.lovence.domain.notifications.NudgePlanner
import com.aleksekhhin.lovence.domain.notifications.Slot
import com.aleksekhhin.lovence.domain.programs.ProgramKind
import com.aleksekhhin.lovence.domain.programs.ProgramStatus
import com.aleksekhhin.lovence.domain.programs.ProgramsRepository
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.LocalDate
import java.time.LocalTime

/** Reads the toggles and today's state, asks the planner, posts. One run per slot per day. */
class NudgeWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params), KoinComponent {
    private val prefs: PreferencesRepository by inject()
    private val checkIns: CheckInRepository by inject()
    private val programs: ProgramsRepository by inject()
    private val noContact: NoContactRepository by inject()
    private val notifier: NudgeNotifier by inject()

    override suspend fun doWork(): Result {
        val slot = inputData.getString(KEY_SLOT)?.let { runCatching { Slot.valueOf(it) }.getOrNull() } ?: return Result.success()
        val today = LocalDate.now().toEpochDay()
        val all = checkIns.all.first()
        val week = checkIns.week(all).count { it != null }
        val pending = programs.progress.first().firstOrNull { it.status == ProgramStatus.Active && it.program.kind == ProgramKind.Daily && !it.todayDone }
            ?.let { Nudge.Task(it.program.name, it.unit.title) }
        val milestone = noContact.state.first().earnedTiers.entries.firstOrNull { it.value == today }?.key?.let { MILESTONE_DAYS[it - 1] }
        val input = NudgeInput(
            slot = slot,
            hour = LocalTime.now().hour,
            flags = NudgeFlags(
                quiet = prefs.notificationFlag("quiet", true), task = prefs.notificationFlag("task", true), checkIn = prefs.notificationFlag("checkin", true),
                milestones = prefs.notificationFlag("milestones", true), coach = prefs.notificationFlag("coach", true),
            ),
            capUsedToday = prefs.nudgeDay() == today,
            checkedInToday = all.any { it.epochDay == today },
            pendingTask = pending,
            milestoneDaysToday = milestone,
            weekCheckIns = week,
            quietFrom = prefs.quietFrom(), quietUntil = prefs.quietUntil(),
        )
        val nudges = NudgePlanner.plan(input)
        nudges.forEach(notifier::post)
        if (nudges.any { it !is Nudge.Milestone }) prefs.setNudgeDay(today)
        return Result.success()
    }

    companion object { const val KEY_SLOT = "slot" }
}

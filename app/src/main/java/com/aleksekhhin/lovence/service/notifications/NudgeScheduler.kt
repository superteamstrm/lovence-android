package com.aleksekhhin.lovence.service.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.aleksekhhin.lovence.domain.notifications.Slot
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

/**
 * Three unique periodic jobs: check-in 20:00 daily, task 21:30 daily, coach Sunday 09:00 weekly.
 * The worker re-reads the toggles each run, so flipping a switch needs no rescheduling.
 * ponytail: periodic work drifts by minutes per day; AlarmManager.setExactAndAllowWhileIdle if the time must be sharp.
 */
class NudgeScheduler(private val context: Context) {
    fun schedule(now: LocalDateTime = LocalDateTime.now()) {
        val wm = WorkManager.getInstance(context)
        enqueue(wm, Slot.CheckIn, delayTo(now, LocalTime.of(20, 0)), Duration.ofDays(1))
        enqueue(wm, Slot.Task, delayTo(now, LocalTime.of(21, 30)), Duration.ofDays(1))
        enqueue(wm, Slot.Coach, delayToSunday(now, LocalTime.of(9, 0)), Duration.ofDays(7))
    }

    /** Debug only: run one slot right now (adb: am start … --es nudge Task). */
    fun runNow(slot: Slot) { WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<NudgeWorker>().setInputData(workDataOf(NudgeWorker.KEY_SLOT to slot.name)).build()) }

    private fun enqueue(wm: WorkManager, slot: Slot, delay: Duration, period: Duration) {
        val req = PeriodicWorkRequestBuilder<NudgeWorker>(period).setInitialDelay(delay).setInputData(workDataOf(NudgeWorker.KEY_SLOT to slot.name)).build()
        wm.enqueueUniquePeriodicWork("nudge-${slot.name}", ExistingPeriodicWorkPolicy.KEEP, req)
    }

    companion object {
        fun delayTo(now: LocalDateTime, at: LocalTime): Duration {
            var t = now.toLocalDate().atTime(at)
            if (!t.isAfter(now)) t = t.plusDays(1)
            return Duration.between(now, t)
        }
        fun delayToSunday(now: LocalDateTime, at: LocalTime): Duration {
            var t = now.toLocalDate().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).atTime(at)
            if (!t.isAfter(now)) t = t.plusWeeks(1)
            return Duration.between(now, t)
        }
    }
}

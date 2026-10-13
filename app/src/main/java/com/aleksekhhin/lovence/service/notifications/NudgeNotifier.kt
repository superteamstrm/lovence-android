package com.aleksekhhin.lovence.service.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.notifications.Nudge

/** Platform wrapper: the one channel and the one way a nudge becomes a notification. */
class NudgeNotifier(private val context: Context) {
    private val manager get() = context.getSystemService(NotificationManager::class.java)

    /** Called inline in App.onCreate — a WorkManager wake-up has no Activity to defer to. */
    fun ensureChannel() {
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.ntf_channel_name), NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = context.getString(R.string.ntf_channel_desc); enableVibration(false) },
        )
    }

    val canPost: Boolean
        get() = manager.areNotificationsEnabled() &&
            (android.os.Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)

    fun post(nudge: Nudge) {
        if (!canPost) return
        val (title, body) = when (nudge) {
            Nudge.CheckIn -> context.getString(R.string.ntf_push_checkin_title) to context.getString(R.string.ntf_push_checkin_body)
            is Nudge.Task -> context.getString(R.string.ntf_push_task_title, nudge.programName) to nudge.unitTitle
            is Nudge.Milestone -> context.resources.getQuantityString(R.plurals.milestone_contact_free_days, nudge.days, nudge.days) to context.getString(R.string.ntf_push_milestone_body)
            Nudge.Coach -> context.getString(R.string.ntf_push_coach_title) to context.getString(R.string.ntf_push_coach_body)
        }
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val tap = PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_nudge)
            .setContentTitle(title).setContentText(body).setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(tap).setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
        manager.notify(idOf(nudge), n)
    }

    private fun idOf(n: Nudge) = when (n) { Nudge.CheckIn -> 1; is Nudge.Task -> 2; is Nudge.Milestone -> 3; Nudge.Coach -> 4 }

    companion object { const val CHANNEL = "nudges" }
}

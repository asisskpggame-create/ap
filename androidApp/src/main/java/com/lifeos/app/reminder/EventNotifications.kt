package com.lifeos.app.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.lifeos.app.MainActivity
import com.lifeos.app.R
import com.lifeos.app.fa
import com.lifeos.core.domain.planner.EventAlarms
import com.lifeos.core.domain.planner.atTehran
import kotlinx.datetime.LocalDate

internal class EventNotifications(private val app: Context) {
    private val manager = app.getSystemService(NotificationManager::class.java)
    private val channel = "calendar_events"
    private val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT

    fun enabled(): Boolean = (Build.VERSION.SDK_INT < 33 ||
        app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
        manager.areNotificationsEnabled() &&
        manager.getNotificationChannel(channel)?.importance != NotificationManager.IMPORTANCE_NONE

    fun cancel(id: String, day: LocalDate? = null) {
        if (day != null) manager.cancel(tag(id, day), 1)
        else manager.activeNotifications.filter { it.tag?.startsWith("event/$id/") == true }
            .forEach { manager.cancel(it.tag, it.id) }
    }

    /** [due] identifies each due reminder and its trigger time, so only a newly due one makes a sound. */
    fun personal(due: Set<String>) {
        val prefs = app.getSharedPreferences("personal_alerts", Context.MODE_PRIVATE)
        if (due.isEmpty()) {
            manager.cancel("personal", 2)
            prefs.edit().remove("alerted").apply()
            return
        }
        if (!enabled()) return
        manager.createNotificationChannel(NotificationChannel(channel,
            app.getString(R.string.reminder_channel_name), NotificationManager.IMPORTANCE_HIGH))
        val open = PendingIntent.getActivity(app, 2, Intent(app, MainActivity::class.java)
            .setData(Uri.parse("lifeos://personal")), flags)
        val alerted = prefs.getStringSet("alerted", null).orEmpty()
        val notice = NotificationCompat.Builder(app, channel)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .setContentTitle(app.getString(R.string.app_name))
            .setContentText(app.getString(R.string.private_reminder))
            .setSilent(alerted.containsAll(due))
            .setContentIntent(open)
            .build()
        try {
            manager.notify("personal", 2, notice)
            prefs.edit().putStringSet("alerted", due).apply()
        } catch (_: SecurityException) {
            // Notification access can change after the check.
        }
    }

    fun show(state: EventAlarms, day: LocalDate, now: Long) {
        if (!enabled()) return
        manager.createNotificationChannel(NotificationChannel(channel,
            app.getString(R.string.reminder_channel_name), NotificationManager.IMPORTANCE_HIGH))
        val event = state.event
        val uri = Uri.Builder().scheme("lifeos").authority("event")
            .appendPath(event.id).appendPath(state.revision).appendPath(day.toString()).build()
        val open = PendingIntent.getActivity(app, 0, Intent(app, MainActivity::class.java)
            .setData(uri).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP), flags)
        val notification = NotificationCompat.Builder(app, channel)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentTitle(app.getString(R.string.app_name))
            .setContentText(app.getString(R.string.private_reminder))
            .setAutoCancel(true)
            .setTimeoutAfter(maxOf(60000L, day.atTehran(event.end) - now))
            .setContentIntent(open)
        if (now < day.atTehran(event.end)) {
            val snooze = PendingIntent.getBroadcast(app, 0, Intent(app, ReminderReceiver::class.java)
                .setAction(ReminderReceiver.SNOOZE).setData(uri), flags or PendingIntent.FLAG_ONE_SHOT)
            notification.addAction(android.R.drawable.ic_popup_reminder,
                app.getString(R.string.event_snooze_action, event.snoozeMinutes.fa()), snooze)
        }
        try {
            manager.notify(tag(event.id, day), 1, notification.build())
        } catch (_: SecurityException) {
            // Access was revoked in the meantime. Future occurrences must still be armed.
        }
    }

    private fun tag(id: String, date: LocalDate) = "event/$id/$date"
}

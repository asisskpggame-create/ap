package com.lifeos.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

/** A single replaceable wake-up for all calendars, including snoozes. */
internal class AlarmManagerReminderScheduler(context: Context) {
    private val alarms = context.getSystemService(AlarmManager::class.java)
    private val pending = PendingIntent.getBroadcast(context, 0,
        Intent(context, ReminderReceiver::class.java).setAction("com.lifeos.app.CALENDAR_TICK"),
        PendingIntent.FLAG_IMMUTABLE)

    val exact: Boolean get() = Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms()

    fun arm(at: Long?) {
        if (at == null) {
            alarms.cancel(pending)
            return
        }
        if (exact) {
            try {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                return
            } catch (_: SecurityException) {
                // Special access can change between checking it and registering the alarm.
            }
        }
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
    }
}

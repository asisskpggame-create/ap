package com.lifeos.app.reminder

import android.Manifest
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import com.lifeos.app.LifeApplication
import com.lifeos.app.MainActivity
import com.lifeos.app.R
import com.lifeos.app.fa
import com.lifeos.app.gregorianMonths
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.common.calendar.IranCalendar
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.planner.*

internal class DayNotice(private val app: LifeApplication) {
    private val manager = app.getSystemService(NotificationManager::class.java)
    private val channel = "today_summary"
    private val prefs = app.getSharedPreferences(channel, 0)

    private fun icon(day: Int): Icon {
        val bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = app.resources.getFont(R.font.vazirmatn_extrabold)
            textSize = 84f
        }
        Canvas(bitmap).drawText(day.fa(), 48f, 48f - (paint.ascent() + paint.descent()) / 2, paint)
        return Icon.createWithBitmap(bitmap)
    }

    suspend fun refresh(now: Long, events: List<CalendarEvent>): Long? {
        if (!prefs.getBoolean("enabled", true)) {
            manager.cancel(channel, 3)
            return null
        }
        if (Build.VERSION.SDK_INT >= 33 && app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) return null
        if (!manager.areNotificationsEnabled()) return null
        manager.createNotificationChannel(NotificationChannel(channel, "تاریخ و خلاصهٔ امروز", NotificationManager.IMPORTANCE_LOW))
        if (manager.getNotificationChannel(channel)?.importance == NotificationManager.IMPORTANCE_NONE) return null
        val today = Dates.today(now)
        val date = Dates.fromGregorian(today)
        val weekday = app.resources.getStringArray(R.array.weekdays)[today.weekIndex()]
        val month = app.resources.getStringArray(R.array.months)[date.month - 1]
        val official = IranCalendar.lookup(date)
        val title = weekday + " " + date.day.fa() + " " + month + " " + date.year.fa() +
            if (official?.holiday == true) " • تعطیل" else ""
        val civil = today.day.fa() + " " + gregorianMonths[today.month.ordinal] + " " + today.year.fa()
        val lunar = official?.hijri?.let { "  •  " + it.year.fa() + "/" + it.month.fa() + "/" + it.day.fa() + " قمری" }.orEmpty()
        val agenda = events.filter { it.occursOn(today) }
        val next = agenda.map { it.start }.filter { today.atTehran(it) > now }.minOrNull()
        val lines = mutableListOf(civil + lunar)
        official?.occasions?.firstOrNull()?.let { lines.add(it) }
        app.storage.tasks.getAll().getOrNull()?.let { tasks ->
            val due = tasks.filterNot { it.isCompleted || it.status == TaskStatus.CANCELLED }.mapNotNull { it.dueDate }
            lines.add("کار امروز " + due.count { it == today }.fa() + "  •  عقب‌افتاده " + due.count { it < today }.fa())
        }
        val habits = app.storage.habits.getAll().getOrNull()?.filter { !it.isArchived && it.scheduled(today) }
        val done = app.storage.habits.getAllCheckIns().getOrNull()?.filter { it.date == today }?.map { it.habitId }?.toSet()
        if (habits != null && done != null && habits.isNotEmpty())
            lines.add("عادت‌های انجام‌شده " + habits.count { it.id in done }.fa() + " از " + habits.size.fa())
        lines.add("رویدادهای امروز " + agenda.size.fa() + (next?.let { "  •  بعدی " + clockLabel(it) } ?: ""))
        val open = PendingIntent.getActivity(app, 3, Intent(app, MainActivity::class.java)
            .setData(Uri.parse("lifeos://event/today/" + today)), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = Notification.Builder(app, channel)
            .setContentTitle(title).setContentText(lines.first()).setSmallIcon(icon(date.day))
            .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).setShowWhen(false)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setStyle(Notification.BigTextStyle().bigText(lines.joinToString("\n"))).build()
        manager.notify(channel, 3, notification)
        return next?.let { today.atTehran(it) } ?: today.atTehran(1440)
    }
}

package com.lifeos.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lifeos.app.LifeApplication
import kotlinx.datetime.LocalDate

internal data class SnoozeRequest(val id: String, val revision: String, val date: LocalDate)

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val calendar = (context.applicationContext as LifeApplication).calendar
        val request = if (intent.action == SNOOZE) {
            val parts = intent.data?.pathSegments ?: return
            if (parts.size != 3) return
            SnoozeRequest(parts[0], parts[1], LocalDate.parse(parts[2]))
        } else null
        val pending = goAsync()
        calendar.refresh(request).invokeOnCompletion { pending.finish() }
    }

    internal companion object {
        const val SNOOZE = "com.lifeos.app.SNOOZE_EVENT"
    }
}

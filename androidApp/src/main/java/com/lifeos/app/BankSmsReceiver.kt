package com.lifeos.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import kotlin.concurrent.thread

/** Runs only after the user grants RECEIVE_SMS. It never reads the inbox and has no network access. */
class BankSmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val parts = Telephony.Sms.Intents.getMessagesFromIntent(intent).orEmpty()
        if (parts.isEmpty()) return
        val sender = parts.first().originatingAddress ?: return
        val body = parts.joinToString("") { it.messageBody.orEmpty() }
        val time = parts.first().timestampMillis
        val app = context.applicationContext
        val pending = goAsync()
        thread {
            try {
                SmsStore.receive(app, sender, body, time)
            } catch (_: Exception) {
                // The text is never logged. The message stays in the phone's SMS app for manual checking.
            } finally {
                pending.finish()
            }
        }
    }
}

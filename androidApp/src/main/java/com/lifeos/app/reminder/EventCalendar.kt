package com.lifeos.app.reminder

import com.lifeos.app.LifeApplication
import com.lifeos.core.domain.planner.CalendarEvent
import com.lifeos.core.domain.planner.EventAlarms
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.reminder.SnoozeReminder
import com.lifeos.core.domain.reminder.effectiveTriggerAtEpochMillis
import com.lifeos.core.domain.reminder.rescheduleAllReminders
import com.lifeos.core.domain.reminder.retryDelayMillis
import com.lifeos.feature.dashboard.PersonalQueue
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate

internal data class CalendarState(
    val events: List<CalendarEvent> = emptyList(),
    val personal: List<Reminder> = emptyList(),
    val reminderError: Boolean = false,
    val loaded: Boolean = false,
    val failed: Boolean = false,
    val notifications: Boolean = false,
    val exact: Boolean = false,
)

/** The UI, boot receiver and notification actions all serialize their changes here. */
internal class EventCalendar(app: LifeApplication) {
    private val store by lazy { app.storage.calendar }
    private val reminders by lazy { app.storage.reminders }
    private val scheduler = AlarmManagerReminderScheduler(app)
    private val summary = DayNotice(app)
    private val notices = EventNotifications(app)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lock = Mutex()
    // Persisted: an alarm may start a fresh process, which must not restart the backoff.
    private val retry = app.getSharedPreferences("reminder_retry", 0)

    private fun retryAt(now: Long): Long {
        val failures = retry.getInt("failures", 0)
        retry.edit().putInt("failures", (failures + 1).coerceAtMost(10)).apply()
        return now + retryDelayMillis(failures)
    }
    private val state = MutableStateFlow(CalendarState())
    val ui = state.asStateFlow()

    fun refresh(request: SnoozeRequest? = null) = scope.launch {
        lock.withLock { reconcile(request) }
    }

    suspend fun updateReminder(item: Reminder, snooze: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        lock.withLock {
            val saved = if (snooze) SnoozeReminder(reminders, PersonalQueue()).snooze(item.id, System.currentTimeMillis())
                else reminders.upsert(item)
            if (saved.isSuccess) reconcile()
            saved.isSuccess
        }
    }

    /** With a date, only detach that occurrence. A null replacement means deletion. */
    suspend fun change(id: String, occurrence: LocalDate?, replacement: CalendarEvent?) =
        withContext(Dispatchers.IO) {
            lock.withLock {
                val updated = replacement?.let {
                    EventAlarms(it, UUID.randomUUID().toString(), System.currentTimeMillis() - 1)
                }
                when {
                    occurrence != null -> store.detach(id, occurrence, updated)
                    updated != null -> store.save(updated)
                    else -> store.delete(id)
                }
                // From here the write has committed. A scheduling retry must never duplicate it.
                reconcile(cancel = id to occurrence)
            }
        }

    private suspend fun reconcile(request: SnoozeRequest? = null, cancel: Pair<String, LocalDate?>? = null) {
        try {
            val records = store.all()
            cancel?.let { notices.cancel(it.first, it.second) }
            val now = System.currentTimeMillis()
            val queue = PersonalQueue()
            val available = rescheduleAllReminders(reminders, queue).isSuccess
            val personal = if (available) queue.ordered() else state.value.personal
            state.value = CalendarState(records.map { it.event }, personal, reminderError = !available,
                loaded = true, notifications = notices.enabled(), exact = scheduler.exact)
            val triggers = personal.mapNotNull { it.effectiveTriggerAtEpochMillis() }
            var next = triggers.firstOrNull { it > now }
            if (!available) next = minOf(next ?: Long.MAX_VALUE, retryAt(now))
            for (record in records) {
                val current = if (request != null && request.id == record.event.id &&
                    request.revision == record.revision && record.event.occursOn(request.date)) {
                    notices.cancel(request.id, request.date)
                    record.snooze(request.date, now)
                } else record
                val batch = current.poll(now)
                batch.due.forEach { notices.show(batch.state, it, now) }
                if (batch.state != record) store.save(batch.state)
                batch.next?.let { next = minOf(next ?: it, it) }
            }
            val update = try {
                summary.refresh(now, state.value.events)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) { null }
            if (update != null) next = minOf(next ?: update, update)
            scheduler.arm(next)
            if (available) retry.edit().remove("failures").apply()
            if (available) notices.personal(personal.mapNotNull { item ->
                item.effectiveTriggerAtEpochMillis()?.takeIf { it <= now }?.let { "${item.id.value}@$it" }
            }.toSet())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            state.value = state.value.copy(failed = true)
            // A transient database or system-service failure must not break the alarm chain.
            runCatching { scheduler.arm(retryAt(System.currentTimeMillis())) }
        }
    }
}

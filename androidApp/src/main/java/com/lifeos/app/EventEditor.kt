package com.lifeos.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lifeos.app.reminder.EventCalendar
import com.lifeos.core.domain.planner.CalendarEvent
import com.lifeos.core.domain.planner.Frequency
import com.lifeos.feature.tasks.EventCheck
import com.lifeos.feature.tasks.EventError
import com.lifeos.feature.tasks.EventForm
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.datetime.LocalDate

internal class EventEditor(
    private val calendar: EventCalendar,
    private val scope: CoroutineScope,
    private val select: (LocalDate) -> Unit,
) {
    var draft by mutableStateOf<EventForm?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<EventError?>(null)
        private set
    var failed by mutableStateOf(false)
        private set
    var conflict by mutableStateOf<LocalDate?>(null)
        private set
    var series by mutableStateOf<Pair<CalendarEvent, LocalDate>?>(null)
        private set

    fun create(day: LocalDate, hour: Int) = change(EventForm.create(UUID.randomUUID().toString(), day, hour))

    fun open(event: CalendarEvent, day: LocalDate) {
        if (event.frequency == Frequency.ONCE) change(EventForm.edit(event))
        else series = event to day
    }

    fun choose(single: Boolean) {
        val (event, day) = series ?: return
        change(if (single) EventForm.edit(event, day, UUID.randomUUID().toString()) else EventForm.edit(event))
    }

    fun change(form: EventForm?) {
        if (busy) return
        draft = form
        series = null
        error = null
        failed = false
        conflict = null
    }

    fun submit(delete: Boolean = false, acceptConflict: Boolean = false) {
        val form = draft ?: return
        if (busy) return
        busy = true
        failed = false
        conflict = null
        scope.launch {
            try {
                val result = if (delete) null else withContext(Dispatchers.Default) {
                    form.check(calendar.ui.value.events)
                }
                when (result) {
                    is EventCheck.Invalid -> error = result.error
                    is EventCheck.Ready -> {
                        if (!acceptConflict && result.conflict != null) conflict = result.conflict
                        else {
                            calendar.change(form.original?.id ?: form.id, form.occurrence, result.event)
                            draft = null
                            if (form.original?.date != result.event.date || form.occurrence != null) {
                                result.event.nextDate(result.event.date)?.let(select)
                            }
                        }
                    }
                    null -> {
                        calendar.change(requireNotNull(form.original).id, form.occurrence, null)
                        draft = null
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                failed = true
            } finally {
                busy = false
            }
        }
    }
}

package com.lifeos.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.reminder.EventCalendar
import com.lifeos.core.common.calendar.CalendarDateEngine
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.AndroidStorage
import com.lifeos.core.data.JournalEntry
import com.lifeos.core.data.JournalKind
import com.lifeos.core.domain.model.*
import com.lifeos.feature.tasks.*
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

class LifeApplication : Application() {
    val storage by lazy { AndroidStorage(this) }
    internal val calendar by lazy { EventCalendar(this) }
}

internal data class Editor(
    val id: TaskId,
    val original: Task?,
    val input: TaskFormInput,
    val dateText: String,
    val dateInvalid: Boolean = false,
    val errors: Map<TaskField, TaskFieldError> = emptyMap(),
    val status: TaskStatus = original?.status ?: TaskStatus.TODO,
)

internal data class WorkState(
    val tasks: List<Task>? = null,
    val topics: List<Topic> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val history: Map<HabitId, Set<LocalDate>> = emptyMap(),
    val amounts: Map<Pair<String, String>, Int> = emptyMap(),
    val habitDraft: Habit? = null,
    val topicDraft: TopicSession? = null,
    val editor: Editor? = null,
    val busy: Boolean = false,
    val failed: Boolean = false,
    val journalRevision: Long = 0,
)

internal class TasksModel(application: Application) : AndroidViewModel(application) {
    val calendar = getApplication<LifeApplication>().calendar
    val requestedDay = MutableStateFlow<String?>(null)
    var reminderHabit: HabitId? = null
    val showReminders = MutableStateFlow(false)
    val requestedTopic = MutableStateFlow<String?>(null)
    val eventEditor = EventEditor(calendar, viewModelScope) {
        requestedDay.value = CalendarDateEngine.fromGregorian(it).ascii()
    }
    private val storage get() = getApplication<LifeApplication>().storage
    val extras get() = storage.extras
    private val repo get() = storage.tasks
    private val state = MutableStateFlow(WorkState())
    private val journal get() = storage.journal
    private val autosave = TopicAutosave(viewModelScope, state) { journal }
    val ui = state.asStateFlow()

    init { reload() }

    fun reload() = runStorage { loadWork() }

    private suspend fun loadWork(): AppResult<WorkState> {
        val tasks = repo.getAll()
        if (tasks is AppResult.Failure) return tasks
        val topics = storage.topics.getAll()
        if (topics is AppResult.Failure) return topics
        val habits = storage.habits.getAll()
        if (habits is AppResult.Failure) return habits
        val amounts = extras.amounts().associate { (it.habitId to it.day) to it.amount }
        return storage.habits.getAllCheckIns().map { records ->
            WorkState(tasks = tasks.getOrNull(), topics = topics.getOrNull().orEmpty(),
                habits = habits.getOrNull().orEmpty(),
                amounts = amounts,
                history = records.groupBy({ it.habitId }, { it.date }).mapValues { it.value.toSet() })
        }
    }

    fun editHabit(habit: Habit?) {
        if (!state.value.busy) state.value = state.value.copy(habitDraft = habit, failed = false)
    }

    fun saveHabit(habit: Habit) = runStorage {
        storage.habits.upsert(habit).map {
            val current = state.value
            val habits = current.habits.filterNot { it.id == habit.id } + habit
            current.copy(habits = habits.sortedBy { it.title }, habitDraft = null)
        }
    }

    fun checkHabit(id: HabitId, day: LocalDate) {
        val current = state.value
        val habit = current.habits.find { it.id == id } ?: return
        if (!habit.canRecord(day, CalendarDateEngine.today(System.currentTimeMillis()))) return
        recordAmount(habit, day, if (day in current.history[id].orEmpty()) 0 else habit.target)
    }

    fun recordAmount(habit: Habit, day: LocalDate, amount: Int) {
        if (!habit.canRecord(day, CalendarDateEngine.today(System.currentTimeMillis()))) return
        val id = habit.id
        val key = id.value to day.toString()
        runStorage {
            extras.record(habit, day, amount)
            val current = state.value
            val days = current.history[id].orEmpty()
            val updated = if (amount == habit.target) days + day else days - day
            val partial = if (amount in 1 until habit.target) current.amounts + (key to amount) else current.amounts - key
            AppResult.Success(current.copy(history = current.history + (id to updated), amounts = partial))
        }
    }

    fun changeTopic(topic: Topic) = runStorage {
        val recovered = journal.draft(topic.id)
        val current = state.value
        val base = recovered?.let { current.resolveRestored(it.content) } ?: topic
        val session = TopicSession(base, current.topics.none { it.id == topic.id }, recovered)
        AppResult.Success(current.copy(topicDraft = session))
    }

    fun flushTopic(close: Boolean = false) = autosave.flush(close)

    fun saveTopic(updated: Topic, open: Boolean = false) = runStorage {
        require(TopicTree(state.value.topics).valid(updated))
        journal.save(updated, System.currentTimeMillis())
        if (open) requestedTopic.value = updated.id.value
        AppResult.Success(state.value.withTopic(updated))
    }

    suspend fun entries(topic: TopicId?) = withContext(Dispatchers.IO) {
        if (topic == null) journal.library() else journal.history(topic)
    }

    suspend fun preview(entry: JournalEntry) = withContext(Dispatchers.IO) { journal.preview(entry) }

    fun trashTopic(topic: Topic) = runStorage {
        journal.trashTopic(topic.id, System.currentTimeMillis())
        AppResult.Success(state.value.copy(topics = state.value.topics.filterNot { it.id == topic.id }))
    }

    fun journalAction(entry: JournalEntry, delete: Boolean) = runStorage {
        val now = System.currentTimeMillis()
        when {
            delete && entry.kind == JournalKind.DRAFT -> journal.trashDraft(entry, now)
            delete -> journal.purge(entry)
            entry.kind == JournalKind.TRASH_TASK -> journal.restoreTask(entry)
            entry.kind == JournalKind.TRASH_DRAFT -> journal.restoreDraft(entry, TopicId(UUID.randomUUID().toString()), now)
            else -> journal.restoreTopic(entry, now, state.value::resolveRestored)
        }
        val revision = state.value.journalRevision + 1
        loadWork().map { it.copy(journalRevision = revision) }
    }

    fun moveCard(id: TaskId, to: TaskStatus, before: TaskId?) {
        val tasks = state.value.tasks ?: return
        val today = CalendarDateEngine.today(System.currentTimeMillis())
        val changes = boardMove(tasks, id, to, before, today)
        if (changes.isEmpty()) return
        runStorage {
            storage.board.applyMove(changes).map {
                val byId = changes.associateBy { it.id }
                state.value.copy(tasks = tasks.map { byId[it.id] ?: it })
            }
        }
    }

    fun edit(task: Task?, date: JalaliDate? = null, topic: Topic? = null, title: String = "",
             status: TaskStatus = TaskStatus.TODO) {
        if (state.value.busy) return
        val input = if (task == null) TaskFormInput(title, TaskCategory.PERSONAL,
            topic?.priority ?: TaskPriority.MEDIUM, topicId = topic?.id)
        else TaskFormInput(
            task.title, task.category, task.priority, task.description, task.dueDate,
            task.topicId, task.linkedDebtId, task.isMajorMission,
            task.subtasks.map { SubtaskDraft(it.id, it.title, it.isCompleted) },
            task.customCategory,
        )
        val draft = Editor(task?.id ?: TaskId(UUID.randomUUID().toString()), task, input,
            (task?.dueDate?.let { JalaliDate.fromGregorian(it) } ?: date)?.persian().orEmpty(),
            status = task?.status ?: status)
        state.value = state.value.copy(editor = draft, failed = false)
    }

    fun change(editor: Editor?) {
        if (!state.value.busy) state.value = state.value.copy(editor = editor, failed = false)
    }

    fun save() {
        val draft = state.value.editor ?: return
        val date = parseDueDate(draft.dateText, CalendarDateEngine.DEFAULT_ZONE, System.currentTimeMillis())
        val input = draft.input.copy(dueDate = (date as? DueDateParse.Valid)?.date)
        val form = validateTaskForm(draft.id, input, draft.original)
        if (date is DueDateParse.Invalid || form is TaskFormResult.Invalid) {
            change(draft.copy(dateInvalid = date is DueDateParse.Invalid,
                errors = (form as? TaskFormResult.Invalid)?.errors.orEmpty()))
            return
        }
        if (form is TaskFormResult.Valid) {
            val completion = if (draft.status == TaskStatus.COMPLETED)
                form.task.completedOn ?: CalendarDateEngine.today(System.currentTimeMillis()) else null
            store(form.task.copy(status = draft.status, completedOn = completion,
                boardIndex = form.task.boardIndex.takeIf { form.task.status == draft.status }))
        }
    }

    fun toggle(task: Task) {
        if (task.status == TaskStatus.CANCELLED) return
        val updated = if (task.isCompleted) task.copy(status = TaskStatus.TODO, completedOn = null)
        else task.copy(status = TaskStatus.COMPLETED, completedOn = CalendarDateEngine.today(System.currentTimeMillis()))
        store(updated.copy(boardIndex = null))
    }

    fun remove(task: Task) = runStorage {
        journal.trashTask(task.id, System.currentTimeMillis())
        AppResult.Success(updatedTasks(task.id, null))
    }

    private fun store(task: Task) = runStorage {
        repo.upsert(task).map { updatedTasks(task.id, task) }
    }

    private fun updatedTasks(id: TaskId, replacement: Task?): WorkState {
        val current = state.value
        val remaining = current.tasks.orEmpty().filterNot { it.id == id }
        return current.copy(tasks = remaining + listOfNotNull(replacement), editor = null)
    }

    // Only one write at a time. Preserve drafts and the previous list on failure.
    private fun runStorage(operation: suspend () -> AppResult<WorkState>) {
        if (state.value.busy) return
        state.value = state.value.copy(busy = true, failed = false)
        viewModelScope.launch {
            val updated = try {
                withContext(Dispatchers.IO) { operation().getOrNull() }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
            state.value = updated?.copy(busy = false, failed = false) ?: state.value.copy(busy = false, failed = true)
            updated?.topicDraft?.let(autosave::watch)
        }
    }
}

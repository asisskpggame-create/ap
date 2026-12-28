package com.lifeos.core.data.backup

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.repository.AccountRepositoryImpl
import com.lifeos.core.data.repository.BudgetRepositoryImpl
import com.lifeos.core.data.repository.DebtRepositoryImpl
import com.lifeos.core.data.repository.DirectTransactions
import com.lifeos.core.data.repository.FakeAccountDao
import com.lifeos.core.data.repository.FakeBudgetDao
import com.lifeos.core.data.repository.FakeDebtDao
import com.lifeos.core.data.repository.FakeHabitDao
import com.lifeos.core.data.repository.FakeReminderDao
import com.lifeos.core.data.repository.FakeTaskDao
import com.lifeos.core.data.repository.FakeTopicDao
import com.lifeos.core.data.repository.FakeTransactionDao
import com.lifeos.core.data.repository.HabitRepositoryImpl
import com.lifeos.core.data.repository.ReminderRepositoryImpl
import com.lifeos.core.data.repository.TaskRepositoryImpl
import com.lifeos.core.data.repository.TopicRepositoryImpl
import com.lifeos.core.data.repository.TransactionRepositoryImpl
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.AccountType
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Habit
import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.HabitId
import com.lifeos.core.domain.model.IdempotencyKey
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId
import com.lifeos.core.domain.model.ReminderTarget
import com.lifeos.core.domain.model.Subtask
import com.lifeos.core.domain.model.SubtaskId
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId
import com.lifeos.core.domain.model.TransactionId
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BackupRestorerTest {
    private val accountDao = FakeAccountDao()
    private val transactionDao = FakeTransactionDao()
    private val debtDao = FakeDebtDao()
    private val budgetDao = FakeBudgetDao()
    private val taskDao = FakeTaskDao()
    private val topicDao = FakeTopicDao()
    private val habitDao = FakeHabitDao()
    private val reminderDao = FakeReminderDao()

    private val accountRepo = AccountRepositoryImpl(accountDao)
    private val transactionRepo = TransactionRepositoryImpl(transactionDao)
    private val debtRepo = DebtRepositoryImpl(debtDao, DirectTransactions())
    private val budgetRepo = BudgetRepositoryImpl(budgetDao)
    private val taskRepo = TaskRepositoryImpl(taskDao, DirectTransactions())
    private val topicRepo = TopicRepositoryImpl(topicDao)
    private val habitRepo = HabitRepositoryImpl(habitDao, DirectTransactions())
    private val reminderRepo = ReminderRepositoryImpl(reminderDao)

    private val restorer = BackupRestorer(
        accountRepo, transactionRepo, debtRepo, budgetRepo, taskRepo, topicRepo, habitRepo, reminderRepo,
    )
    private val exporter = BackupExporter(
        accountRepo, transactionRepo, debtRepo, budgetRepo, taskRepo, topicRepo, habitRepo, reminderRepo,
    )

    private val key = IdempotencyKey("c".repeat(64))
    private val habit = Habit(HabitId("h1"), "مطالعه", LocalDate(2026, 12, 1))
    private val snapshot = BackupSnapshot(
        accounts = listOf(Account(AccountId("a1"), "نقد", AccountType.CASH, Money(1_000))),
        transactions = listOf(
            Expense(TransactionId("t1"), LocalDate(2026, 12, 19), Money(100), AccountId("a1"), idempotencyKey = key),
        ),
        debts = listOf(
            Debt(
                DebtId("d1"), "وام", DebtKind.OWED_BY_ME, "علی", Money(1_000),
                payments = listOf(DebtPayment(DebtPaymentId("p1"), LocalDate(2026, 12, 10), Money(300))),
            ),
        ),
        budgets = listOf(Budget(BudgetId("b1"), "خوراک", Money(5_000))),
        tasks = listOf(
            Task(TaskId("k1"), "کار", TaskCategory.WORK, TaskPriority.HIGH, subtasks = listOf(Subtask(SubtaskId("s1"), "گام"))),
        ),
        topics = listOf(Topic(TopicId("c1"), "دانشگاه", LocalDate(2026, 9, 23))),
        habits = listOf(habit),
        habitCheckIns = listOf(
            HabitCheckIn(HabitId("h1"), LocalDate(2026, 12, 10)),
            HabitCheckIn(HabitId("h1"), LocalDate(2026, 12, 11)),
        ),
        reminders = listOf(Reminder(ReminderId("r1"), ReminderTarget.DailyExpenseLog, "یادآور", 1_000)),
    )

    private fun assertInvalid(result: AppResult<Unit>) =
        assertIs<AppError.Validation>(assertIs<AppResult.Failure>(result).error)

    private suspend fun assertDatabaseUntouched() = assertTrue(exporter.exportAll().getOrNull()!!.isEmpty)

    @Test
    fun restoreIntoEmptyDatabaseThenExportGivesTheSameSnapshot() = runTest {
        assertTrue(restorer.restore(snapshot).isSuccess)
        assertEquals(snapshot, exporter.exportAll().getOrNull())
    }

    @Test
    fun emptySnapshotIntoEmptyDatabaseSucceeds() = runTest {
        assertTrue(restorer.restore(BackupSnapshot()).isSuccess)
        assertDatabaseUntouched()
    }

    @Test
    fun nonEmptyDatabaseIsRefusedAndNothingIsChanged() = runTest {
        budgetRepo.upsert(Budget(BudgetId("old"), "قدیمی", Money(7)))
        assertInvalid(restorer.restore(snapshot))
        assertEquals(1, budgetDao.rows.size)
        assertTrue(accountDao.rows.isEmpty() && habitDao.getAll().isEmpty())
    }

    @Test
    fun unknownVersionIsRefusedBeforeAnyWrite() = runTest {
        assertInvalid(restorer.restore(snapshot.copy(version = 2)))
        assertDatabaseUntouched()
    }

    @Test
    fun duplicateIdsOrKeysAreRefusedBeforeAnyWrite() = runTest {
        val tx = snapshot.transactions.single()
        val sameKey = Expense(TransactionId("t2"), LocalDate(2026, 12, 19), Money(5), AccountId("a1"), idempotencyKey = key)
        assertInvalid(restorer.restore(snapshot.copy(transactions = listOf(tx, sameKey))))
        assertInvalid(restorer.restore(snapshot.copy(budgets = snapshot.budgets + snapshot.budgets)))
        assertInvalid(restorer.restore(snapshot.copy(habitCheckIns = snapshot.habitCheckIns + snapshot.habitCheckIns)))
        assertDatabaseUntouched()
    }

    @Test
    fun checkInForUnknownHabitIsRefused() = runTest {
        val orphan = HabitCheckIn(HabitId("ghost"), LocalDate(2026, 12, 10))
        assertInvalid(restorer.restore(snapshot.copy(habitCheckIns = listOf(orphan))))
        assertDatabaseUntouched()
    }

    @Test
    fun storageErrorsBecomeFailures() = runTest {
        reminderDao.failWith = IllegalStateException("boom")
        assertIs<AppError.Storage>(assertIs<AppResult.Failure>(restorer.restore(snapshot)).error)
    }
}

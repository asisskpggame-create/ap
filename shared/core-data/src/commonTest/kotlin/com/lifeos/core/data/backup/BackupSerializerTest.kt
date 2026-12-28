package com.lifeos.core.data.backup

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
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
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId
import com.lifeos.core.domain.model.ReminderRepeat
import com.lifeos.core.domain.model.ReminderTarget
import com.lifeos.core.domain.model.Subtask
import com.lifeos.core.domain.model.SubtaskId
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.TransactionSource
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BackupSerializerTest {
    private val day = LocalDate(2026, 12, 1)
    private val key = IdempotencyKey("a".repeat(64))

    private fun sample() = BackupSnapshot(
        accounts = listOf(
            Account(AccountId("a1"), "نقد", AccountType.CASH, Money(1_000), "ملی", "6037", false),
            Account(AccountId("a2"), "کیف پول", AccountType.WALLET, isArchived = true),
        ),
        transactions = listOf(
            Expense(TransactionId("t1"), day, Money(500), AccountId("a1"), "نان", "خوراک", "یادداشت", TransactionSource.SMS, key),
            Income(TransactionId("t2"), day, Money(900), AccountId("a1")),
            Transfer(TransactionId("t3"), day, Money(50), AccountId("a1"), AccountId("a2"), category = "انتقال"),
        ),
        debts = listOf(
            Debt(
                DebtId("d1"), "وام", DebtKind.OWED_TO_ME, "علی", Money(1_000), day,
                listOf(DebtPayment(DebtPaymentId("p2"), day, Money(100)), DebtPayment(DebtPaymentId("p1"), day, Money(200))),
            ),
        ),
        budgets = listOf(Budget(BudgetId("b1"), "خوراک", Money(5_000))),
        tasks = listOf(
            Task(
                TaskId("k1"), "کار", TaskCategory.STUDY, TaskPriority.URGENT, "شرح", TaskStatus.COMPLETED, day,
                TopicId("p1"), DebtId("d1"), listOf(Subtask(SubtaskId("s2"), "ب", true), Subtask(SubtaskId("s1"), "الف")),
                true, day,
            ),
        ),
        topics = listOf(Topic(TopicId("p1"), "زبان", day, "شرح", "تگ", TaskPriority.HIGH, LocalDate(2027, 1, 1), true, 0xFF2196F3, "book")),
        habits = listOf(Habit(HabitId("h1"), "ورزش", day, TaskCategory.HEALTH, false,
            weekdays = setOf(0, 2, 4), topicId = TopicId("p1"))),
        habitCheckIns = listOf(HabitCheckIn(HabitId("h1"), day), HabitCheckIn(HabitId("h1"), LocalDate(2026, 12, 2))),
        reminders = listOf(
            Reminder(ReminderId("r1"), ReminderTarget.ForTask(TaskId("k1")), "الف", 1_000L),
            Reminder(ReminderId("r2"), ReminderTarget.ForTopic(TopicId("p1")), "ب", 2_000L, ReminderRepeat.WEEKLY, 15),
            Reminder(ReminderId("r3"), ReminderTarget.ForDebt(DebtId("d1")), "ج", 3_000L, snoozedUntilEpochMillis = 4_000L),
            Reminder(ReminderId("r4"), ReminderTarget.ForHabit(HabitId("h1")), "د", 5_000L, isEnabled = false, completedAtEpochMillis = 6_000L),
            Reminder(ReminderId("r5"), ReminderTarget.DailyExpenseLog, "ه", 7_000L),
        ),
    )

    private fun text(s: BackupSnapshot) = BackupSerializer.encode(s).decodeToString()

    @Test
    fun everyTableSurvivesARoundTrip() {
        val original = sample()
        assertEquals(original, BackupSerializer.decode(BackupSerializer.encode(original)).getOrNull())
    }

    @Test
    fun emptySnapshotRoundTrips() {
        assertEquals(BackupSnapshot(), BackupSerializer.decode(BackupSerializer.encode(BackupSnapshot())).getOrNull())
    }

    @Test
    fun outputIsVersionedJson() {
        assertTrue("\"version\":1" in text(BackupSnapshot()))
    }

    @Test
    fun unknownVersionIsRejected() {
        val bytes = text(sample()).replace("\"version\":1", "\"version\":99").encodeToByteArray()
        val failure = assertIs<AppResult.Failure>(BackupSerializer.decode(bytes))
        assertEquals("Unsupported backup version", failure.error.message)
    }

    @Test
    fun garbageIsRejectedWithoutLeakingContent() {
        val failure = assertIs<AppResult.Failure>(BackupSerializer.decode("card 6037-1234 amount 5000".encodeToByteArray()))
        assertIs<AppError.Validation>(failure.error)
        assertTrue("6037" !in failure.error.message && "5000" !in failure.error.message)
    }

    @Test
    fun invalidUtf8IsRejected() {
        assertIs<AppResult.Failure>(BackupSerializer.decode(byteArrayOf(0x7B, 0xC3.toByte(), 0x28, 0x7D)))
    }

    @Test
    fun missingVersionIsRejected() {
        assertIs<AppResult.Failure>(BackupSerializer.decode("{}".encodeToByteArray()))
    }

    @Test
    fun missingRequiredFieldIsRejected() {
        val bytes = text(sample()).replace("\"openingBalanceMinor\":1000,", "").encodeToByteArray()
        assertIs<AppResult.Failure>(BackupSerializer.decode(bytes))
    }

    @Test
    fun tamperedValueIsRejectedByTheDomainRules() {
        val bytes = text(sample()).replace("\"type\":\"CASH\"", "\"type\":\"BAD\"").encodeToByteArray()
        val failure = assertIs<AppResult.Failure>(BackupSerializer.decode(bytes))
        assertEquals("Backup data is invalid", failure.error.message)
    }

    @Test
    fun negativeAmountIsRejectedByTheDomainRules() {
        val bytes = text(sample()).replace("\"amountMinor\":500", "\"amountMinor\":-500").encodeToByteArray()
        assertIs<AppResult.Failure>(BackupSerializer.decode(bytes))
    }
}

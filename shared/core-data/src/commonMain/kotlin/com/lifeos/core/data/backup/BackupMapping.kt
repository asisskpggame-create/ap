package com.lifeos.core.data.backup

import com.lifeos.core.data.BlockDto
import com.lifeos.core.data.toBlockDto

import com.lifeos.core.common.money.Money
import com.lifeos.core.data.entity.ReminderEntity
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.entity.toEntity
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
import com.lifeos.core.domain.model.Subtask
import com.lifeos.core.domain.model.SubtaskId
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.TransactionSource
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate

// Domain -> file format. Reading a DTO back goes through the domain constructors, so an invalid or tampered
// value throws IllegalArgumentException (the serializer turns that into a generic failure).

internal fun BackupSnapshot.toDto() = BackupDto(
    version, accounts.map { it.toDto() }, transactions.map { it.toDto() }, debts.map { it.toDto() },
    budgets.map { it.toDto() }, tasks.map { it.toDto() }, topics.map { it.toDto() }, habits.map { it.toDto() },
    habitCheckIns.map { HabitCheckInDto(it.habitId.value, it.date.toString()) }, reminders.map { it.toDto() },
)

internal fun BackupDto.toSnapshot() = BackupSnapshot(
    version, accounts.map { it.toDomain() }, transactions.map { it.toDomain() }, debts.map { it.toDomain() },
    budgets.map { it.toDomain() }, tasks.map { it.toDomain() }, topics.map { it.toDomain() },
    habits.map { it.toDomain() }, habitCheckIns.map { HabitCheckIn(HabitId(it.habitId), LocalDate.parse(it.date)) },
    reminders.map { it.toDomain() },
)

private fun Account.toDto() =
    AccountDto(id.value, name, type.name, openingBalance.amountMinor, bankName, cardLastFour, isArchived)

private fun AccountDto.toDomain() =
    Account(AccountId(id), name, AccountType.valueOf(type), Money(openingBalanceMinor), bankName, cardLastFour, isArchived)

private fun Transaction.dto(kind: String, accountId: String? = null, from: String? = null, to: String? = null) =
    TransactionDto(
        kind, id.value, date.toString(), amount.amountMinor, accountId, from, to,
        title, category, note, source.name, idempotencyKey?.value,
    )

private fun Transaction.toDto(): TransactionDto = when (this) {
    is Expense -> dto("EXPENSE", accountId = accountId.value)
    is Income -> dto("INCOME", accountId = accountId.value)
    is Transfer -> dto("TRANSFER", from = fromAccountId.value, to = toAccountId.value)
}

private fun TransactionDto.toDomain(): Transaction {
    val txId = TransactionId(id)
    val day = LocalDate.parse(date)
    val money = Money(amountMinor)
    val src = TransactionSource.valueOf(source)
    val key = idempotencyKey?.let { IdempotencyKey(it) }
    return when (kind) {
        "EXPENSE" -> Expense(txId, day, money, AccountId(requireNotNull(accountId)), title, category, note, src, key)
        "INCOME" -> Income(txId, day, money, AccountId(requireNotNull(accountId)), title, category, note, src, key)
        "TRANSFER" -> Transfer(
            txId, day, money, AccountId(requireNotNull(fromAccountId)), AccountId(requireNotNull(toAccountId)),
            title, category, note, src, key,
        )
        else -> throw IllegalArgumentException("Unknown transaction kind")
    }
}

private fun Debt.toDto() = DebtDto(
    id.value, title, kind.name, counterparty, total.amountMinor, dueDate?.toString(),
    payments.map { DebtPaymentDto(it.id.value, it.date.toString(), it.amount.amountMinor) },
)

private fun DebtDto.toDomain() = Debt(
    DebtId(id), title, DebtKind.valueOf(kind), counterparty, Money(totalMinor), dueDate?.let { LocalDate.parse(it) },
    payments.map { DebtPayment(DebtPaymentId(it.id), LocalDate.parse(it.date), Money(it.amountMinor)) },
)

private fun Budget.toDto() = BudgetDto(id.value, category, monthlyLimit.amountMinor)

private fun BudgetDto.toDomain() = Budget(BudgetId(id), category, Money(monthlyLimitMinor))

internal fun Task.toDto() = TaskDto(
    id.value, title, category.name, priority.name, description, status.name, dueDate?.toString(),
    topicId?.value, linkedDebtId?.value, subtasks.map { SubtaskDto(it.id.value, it.title, it.isCompleted) },
    isMajorMission, completedOn?.toString(), boardIndex, customCategory,
)

internal fun TaskDto.toDomain() = Task(
    id = TaskId(id),
    title = title,
    category = TaskCategory.valueOf(category),
    priority = TaskPriority.valueOf(priority),
    description = description,
    status = TaskStatus.valueOf(status),
    dueDate = dueDate?.let { LocalDate.parse(it) },
    topicId = topicId?.let { TopicId(it) },
    linkedDebtId = linkedDebtId?.let { DebtId(it) },
    subtasks = subtasks.map { Subtask(SubtaskId(it.id), it.title, it.isCompleted) },
    isMajorMission = isMajorMission,
    completedOn = completedOn?.let { LocalDate.parse(it) },
    boardIndex = boardIndex,
    customCategory = customCategory,
)

internal fun Topic.toDto() = TopicDto(
    id.value, title, startDate.toString(), description, tag, priority.name, endDate?.toString(),
    isArchived, colorArgb, iconKey, parentId?.value, isFolder, blocks.map { it.toBlockDto() },
)

internal fun TopicDto.toDomain() = Topic(
    id = TopicId(id),
    title = title,
    startDate = LocalDate.parse(startDate),
    description = description,
    tag = tag,
    priority = TaskPriority.valueOf(priority),
    endDate = endDate?.let { LocalDate.parse(it) },
    isArchived = isArchived,
    colorArgb = colorArgb,
    iconKey = iconKey,
    parentId = parentId?.let(::TopicId),
    isFolder = isFolder,
    blocks = blocks.map(BlockDto::block),
)

private fun Habit.toDto() = HabitDto(id.value, title, startDate.toString(), category.name, isArchived, weekdays, topicId?.value, target, unit)

private fun HabitDto.toDomain() =
    Habit(HabitId(id), title, LocalDate.parse(startDate), TaskCategory.valueOf(category), isArchived,
        weekdays, topicId?.let(::TopicId), target, unit)

// The typed reminder target (and its validation) already lives in the entity mapping: reuse it, do not copy it.
private fun Reminder.toDto(): ReminderDto = toEntity().let {
    ReminderDto(
        it.id, it.targetType, it.targetId, it.title, it.triggerAtEpochMillis, it.repeat, it.snoozeMinutes,
        it.isEnabled, it.snoozedUntilEpochMillis, it.completedAtEpochMillis,
    )
}

private fun ReminderDto.toDomain(): Reminder = ReminderEntity(
    id, targetType, targetId, title, triggerAtEpochMillis, repeat, snoozeMinutes,
    isEnabled, snoozedUntilEpochMillis, completedAtEpochMillis,
).toDomain()

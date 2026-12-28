package com.lifeos.core.data.backup

import kotlinx.serialization.Serializable
import com.lifeos.core.data.BlockDto

/**
 * File-format classes (primitives only), deliberately separate from domain models and Room entities so a change
 * there cannot silently change the backup format (ADR-006). Money is rials; dates are ISO text; enums are names.
 * Changing any field = new backup version.
 */
@Serializable
internal class BackupDto(
    val version: Int,
    val accounts: List<AccountDto> = emptyList(),
    val transactions: List<TransactionDto> = emptyList(),
    val debts: List<DebtDto> = emptyList(),
    val budgets: List<BudgetDto> = emptyList(),
    val tasks: List<TaskDto> = emptyList(),
    val topics: List<TopicDto> = emptyList(),
    val habits: List<HabitDto> = emptyList(),
    val habitCheckIns: List<HabitCheckInDto> = emptyList(),
    val reminders: List<ReminderDto> = emptyList(),
)

@Serializable
internal class AccountDto(
    val id: String,
    val name: String,
    val type: String,
    val openingBalanceMinor: Long,
    val bankName: String? = null,
    val cardLastFour: String? = null,
    val isArchived: Boolean = false,
)

/** [kind] is EXPENSE, INCOME or TRANSFER; EXPENSE/INCOME use [accountId], TRANSFER uses [fromAccountId]/[toAccountId]. */
@Serializable
internal class TransactionDto(
    val kind: String,
    val id: String,
    val date: String,
    val amountMinor: Long,
    val accountId: String? = null,
    val fromAccountId: String? = null,
    val toAccountId: String? = null,
    val title: String = "",
    val category: String? = null,
    val note: String = "",
    val source: String,
    val idempotencyKey: String? = null,
)

@Serializable
internal class DebtPaymentDto(val id: String, val date: String, val amountMinor: Long)

@Serializable
internal class DebtDto(
    val id: String,
    val title: String,
    val kind: String,
    val counterparty: String,
    val totalMinor: Long,
    val dueDate: String? = null,
    val payments: List<DebtPaymentDto> = emptyList(),
)

@Serializable
internal class BudgetDto(val id: String, val category: String, val monthlyLimitMinor: Long)

@Serializable
internal class SubtaskDto(val id: String, val title: String, val isCompleted: Boolean = false)

@Serializable
internal class TaskDto(
    val id: String,
    val title: String,
    val category: String,
    val priority: String,
    val description: String = "",
    val status: String,
    val dueDate: String? = null,
    val topicId: String? = null,
    val linkedDebtId: String? = null,
    val subtasks: List<SubtaskDto> = emptyList(),
    val isMajorMission: Boolean = false,
    val completedOn: String? = null,
    val boardIndex: Int? = null,
    val customCategory: String? = null,
)

@Serializable
internal class TopicDto(
    val id: String,
    val title: String,
    val startDate: String,
    val description: String = "",
    val tag: String? = null,
    val priority: String,
    val endDate: String? = null,
    val isArchived: Boolean = false,
    val colorArgb: Long? = null,
    val iconKey: String? = null,
    val parentId: String? = null,
    val isFolder: Boolean = false,
    val blocks: List<BlockDto> = emptyList(),
)

@Serializable
internal class HabitDto(
    val id: String,
    val title: String,
    val startDate: String,
    val category: String,
    val isArchived: Boolean = false,
    val weekdays: Set<Int> = (0..6).toSet(),
    val topicId: String? = null,
    val target: Int = 1,
    val unit: String = "بار",
)

@Serializable
internal class HabitCheckInDto(val habitId: String, val date: String)

/** Same shape as the stored reminder: the typed target is [targetType] + [targetId] (null only for the daily log). */
@Serializable
internal class ReminderDto(
    val id: String,
    val targetType: String,
    val targetId: String? = null,
    val title: String,
    val triggerAtEpochMillis: Long,
    val repeat: String,
    val snoozeMinutes: Int,
    val isEnabled: Boolean = true,
    val snoozedUntilEpochMillis: Long? = null,
    val completedAtEpochMillis: Long? = null,
)

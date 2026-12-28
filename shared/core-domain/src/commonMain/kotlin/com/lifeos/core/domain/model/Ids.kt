package com.lifeos.core.domain.model

import kotlin.jvm.JvmInline

/*
 * Typed identifiers: an AccountId can never be passed where a DebtId is expected.
 * The domain does NOT generate ids (no randomness/clock here): the caller (repository/use case) supplies them.
 */

@JvmInline value class AccountId(val value: String) { init { requireNotBlank(value, "AccountId") } }
@JvmInline value class TransactionId(val value: String) { init { requireNotBlank(value, "TransactionId") } }
@JvmInline value class DebtId(val value: String) { init { requireNotBlank(value, "DebtId") } }
@JvmInline value class DebtPaymentId(val value: String) { init { requireNotBlank(value, "DebtPaymentId") } }
@JvmInline value class BudgetId(val value: String) { init { requireNotBlank(value, "BudgetId") } }
@JvmInline value class TaskId(val value: String) { init { requireNotBlank(value, "TaskId") } }
@JvmInline value class SubtaskId(val value: String) { init { requireNotBlank(value, "SubtaskId") } }
@JvmInline value class TopicId(val value: String) { init { requireNotBlank(value, "TopicId") } }
@JvmInline value class HabitId(val value: String) { init { requireNotBlank(value, "HabitId") } }
@JvmInline value class ReminderId(val value: String) { init { requireNotBlank(value, "ReminderId") } }

/** Lower-case hex SHA-256 (64 chars) that makes an imported/retried financial record idempotent (ROADMAP §3 ✅6). */
@JvmInline
value class IdempotencyKey(val value: String) {
    init { require(PATTERN.matches(value)) { "IdempotencyKey must be 64 lowercase hex chars" } }

    private companion object {
        val PATTERN = Regex("^[0-9a-f]{64}$")
    }
}

internal fun requireNotBlank(value: String, what: String) = require(value.isNotBlank()) { "$what must not be blank" }

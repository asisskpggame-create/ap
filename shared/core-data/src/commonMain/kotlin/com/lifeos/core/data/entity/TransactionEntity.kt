package com.lifeos.core.data.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.IdempotencyKey
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.TransactionSource
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate

/**
 * One table for all three kinds (D-10). [type] is `EXPENSE`/`INCOME`/`TRANSFER`, stored by name.
 * Account columns: Expense -> [fromAccountId] only (money leaves it); Income -> [toAccountId] only (money enters it);
 * Transfer -> both. [date] is ISO `yyyy-MM-dd` (civil date). [amountMinor] is always positive rials.
 * [idempotencyKey] has a UNIQUE index (P1-4a); SQLite allows many NULLs in a unique index, so manual
 * transactions without a key never collide.
 */
@Entity(
    tableName = "transactions",
    indices = [Index(value = ["idempotencyKey"], unique = true)],
)
@kotlinx.serialization.Serializable
data class TransactionEntity(
    @PrimaryKey val id: String,
    val type: String,
    val date: String,
    val amountMinor: Long,
    val fromAccountId: String?,
    val toAccountId: String?,
    val title: String,
    val category: String?,
    val note: String,
    val source: String,
    val idempotencyKey: String?,
)

internal const val TYPE_EXPENSE = "EXPENSE"
internal const val TYPE_INCOME = "INCOME"
internal const val TYPE_TRANSFER = "TRANSFER"

fun Transaction.toEntity(): TransactionEntity {
    val (type, from, to) = when (this) {
        is Expense -> Triple(TYPE_EXPENSE, accountId.value, null)
        is Income -> Triple(TYPE_INCOME, null, accountId.value)
        is Transfer -> Triple(TYPE_TRANSFER, fromAccountId.value, toAccountId.value)
    }
    return TransactionEntity(
        id = id.value,
        type = type,
        date = date.toString(),
        amountMinor = amount.amountMinor,
        fromAccountId = from,
        toAccountId = to,
        title = title,
        category = category,
        note = note,
        source = source.name,
        idempotencyKey = idempotencyKey?.value,
    )
}

/** Throws [IllegalArgumentException] for a corrupt row (unknown type, missing/extra account) instead of guessing. */
fun TransactionEntity.toDomain(): Transaction {
    val txId = TransactionId(id)
    val day = LocalDate.parse(date)
    val money = Money(amountMinor)
    val src = TransactionSource.valueOf(source)
    val key = idempotencyKey?.let { IdempotencyKey(it) }
    return when (type) {
        TYPE_EXPENSE -> {
            require(toAccountId == null) { "EXPENSE row must not have toAccountId" }
            Expense(txId, day, money, AccountId(requireNotNull(fromAccountId) { "EXPENSE row needs fromAccountId" }),
                title, category, note, src, key)
        }
        TYPE_INCOME -> {
            require(fromAccountId == null) { "INCOME row must not have fromAccountId" }
            Income(txId, day, money, AccountId(requireNotNull(toAccountId) { "INCOME row needs toAccountId" }),
                title, category, note, src, key)
        }
        TYPE_TRANSFER -> Transfer(txId, day, money,
            AccountId(requireNotNull(fromAccountId) { "TRANSFER row needs fromAccountId" }),
            AccountId(requireNotNull(toAccountId) { "TRANSFER row needs toAccountId" }),
            title, category, note, src, key)
        else -> throw IllegalArgumentException("Unknown transaction type: $type")
    }
}

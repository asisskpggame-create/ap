package com.lifeos.core.data.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import kotlinx.datetime.LocalDate

/**
 * Debt header (table `debts`). Paid/remaining/settled are NOT stored: they are derived from the payment rows
 * (same single-source-of-truth rule as the domain model). [kind] is stored by name; [dueDate] is ISO or null.
 */
@Entity(tableName = "debts")
@kotlinx.serialization.Serializable
data class DebtEntity(
    @PrimaryKey val id: String,
    val title: String,
    val kind: String,
    val counterparty: String,
    val totalMinor: Long,
    val dueDate: String?,
)

/**
 * One payment (table `debt_payments`), deleted together with its debt. [sortIndex] keeps the domain list order
 * because SQL rows have no inherent order.
 */
@Entity(
    tableName = "debt_payments",
    foreignKeys = [
        ForeignKey(
            entity = DebtEntity::class,
            parentColumns = ["id"],
            childColumns = ["debtId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("debtId")],
)
@kotlinx.serialization.Serializable
data class DebtPaymentEntity(
    @PrimaryKey val id: String,
    val debtId: String,
    val sortIndex: Int,
    val date: String,
    val amountMinor: Long,
)

fun Debt.toEntity(): DebtEntity = DebtEntity(
    id = id.value,
    title = title,
    kind = kind.name,
    counterparty = counterparty,
    totalMinor = total.amountMinor,
    dueDate = dueDate?.toString(),
)

fun Debt.toPaymentEntities(): List<DebtPaymentEntity> = payments.mapIndexed { index, p ->
    DebtPaymentEntity(
        id = p.id.value,
        debtId = id.value,
        sortIndex = index,
        date = p.date.toString(),
        amountMinor = p.amount.amountMinor,
    )
}

fun DebtPaymentEntity.toDomain(): DebtPayment =
    DebtPayment(DebtPaymentId(id), LocalDate.parse(date), Money(amountMinor))

/** Rebuilds the debt; [payments] may come in any order and are sorted by [DebtPaymentEntity.sortIndex]. */
fun DebtEntity.toDomain(payments: List<DebtPaymentEntity>): Debt {
    require(payments.all { it.debtId == id }) { "Payment row belongs to a different debt" }
    return Debt(
        id = DebtId(id),
        title = title,
        kind = DebtKind.valueOf(kind),
        counterparty = counterparty,
        total = Money(totalMinor),
        dueDate = dueDate?.let { LocalDate.parse(it) },
        payments = payments.sortedBy { it.sortIndex }.map { it.toDomain() },
    )
}

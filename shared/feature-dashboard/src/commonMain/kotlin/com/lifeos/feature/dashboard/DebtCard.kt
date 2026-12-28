package com.lifeos.feature.dashboard

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import kotlinx.datetime.LocalDate

/** The unsettled debt I owe whose due date is the earliest. [remaining] is derived from payments (ADR-003). */
data class DebtCardData(
    val debtId: DebtId,
    val title: String,
    val remaining: Money,
    val dueDate: LocalDate,
    val isOverdue: Boolean,
)

data class DebtCard(val state: CardState<DebtCardData>) : DashboardCard {
    override val id: DashboardCardId get() = DashboardCardId.DEBT
}

/**
 * P5-1e. Only debts I OWE ([DebtKind.OWED_BY_ME]), unsettled, and WITH a due date are candidates; an overdue one
 * (due < [today]) wins over later ones because it is the most urgent. Ties on the date are broken by id so the
 * result is deterministic. No candidate ⇒ [CardState.NoData]. Debts without a due date are not shown here (D-22).
 */
fun buildDebtCard(debts: List<Debt>, today: LocalDate): DebtCard {
    val nearest = debts
        .filter { it.kind == DebtKind.OWED_BY_ME && !it.isSettled && it.dueDate != null }
        .minWithOrNull(compareBy<Debt>({ it.dueDate }, { it.id.value }))
        ?: return DebtCard(CardState.NoData)

    val due = nearest.dueDate ?: return DebtCard(CardState.NoData) // unreachable: filtered above
    return DebtCard(CardState.Ready(DebtCardData(nearest.id, nearest.title, nearest.remaining, due, isOverdue = due < today)))
}

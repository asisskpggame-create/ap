package com.lifeos.feature.finance.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.feature.finance.DebtListItem
import com.lifeos.feature.finance.R

/** P3-3a/e. Stateless; items come from `buildDebtList`. A settled debt shows a label instead of a remaining amount. */
@Composable
fun DebtListScreen(items: List<DebtListItem>, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (items.isEmpty()) {
            Text(stringResource(R.string.finance_debts_empty), modifier.padding(16.dp))
        } else {
            LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items, key = { it.debt.id.value }) { DebtRow(it) }
            }
        }
    }
}

@Composable
private fun DebtRow(item: DebtListItem) {
    val debt = item.debt
    val kind = if (debt.kind == DebtKind.OWED_BY_ME) R.string.finance_debt_owed_by_me else R.string.finance_debt_owed_to_me
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(debt.title, style = MaterialTheme.typography.titleSmall)
            Text("${stringResource(kind)} · ${debt.counterparty}", style = MaterialTheme.typography.bodySmall)
            AmountRow(label = stringResource(R.string.finance_debt_total), amount = debt.total)
            AmountRow(label = stringResource(R.string.finance_debt_paid), amount = item.paid)
            if (item.isSettled) {
                Text(stringResource(R.string.finance_debt_settled), color = MaterialTheme.colorScheme.primary)
            } else {
                AmountRow(label = stringResource(R.string.finance_debt_remaining), amount = item.remaining, emphasized = true)
            }
            debt.dueDate?.let {
                Text(stringResource(R.string.finance_debt_due, JalaliDate.fromGregorian(it).persian()), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

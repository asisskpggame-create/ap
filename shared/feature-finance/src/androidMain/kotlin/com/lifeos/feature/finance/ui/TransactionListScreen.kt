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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.Transfer
import com.lifeos.feature.finance.R

/**
 * P3-2d/e. Stateless: the caller filters with `filterTransactions` and owns [query]. Shows the list only; edit/delete
 * (P3-2g) is not here. A Transfer is labelled as such and is never drawn as income or expense.
 */
@Composable
fun TransactionListScreen(
    transactions: List<Transaction>,
    query: String,
    onQueryChange: (String) -> Unit,
    onEdit: (Transaction) -> Unit,
    onDeleteRequest: (Transaction) -> Unit,
    pendingDelete: Transaction?,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text(stringResource(R.string.finance_search)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (pendingDelete != null) ConfirmDeleteDialog(onDeleteConfirm, onDeleteDismiss)
            if (transactions.isEmpty()) {
                Text(stringResource(R.string.finance_transactions_empty), style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(transactions, key = { it.id.value }) { TransactionRow(it, onEdit, onDeleteRequest) }
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(tx: Transaction, onEdit: (Transaction) -> Unit, onDeleteRequest: (Transaction) -> Unit) {
    val kind = when (tx) {
        is Expense -> R.string.finance_expense
        is Income -> R.string.finance_income
        is Transfer -> R.string.finance_transfer
    }
    Card(modifier = Modifier.fillMaxWidth(), onClick = { onEdit(tx) }) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(tx.title.ifBlank { stringResource(kind) }, style = MaterialTheme.typography.titleSmall)
            Text(
                listOfNotNull(stringResource(kind), tx.category, JalaliDate.fromGregorian(tx.date).persian()).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
            )
            AmountRow(label = stringResource(R.string.finance_amount), amount = tx.amount)
            TextButton(onClick = { onDeleteRequest(tx) }) { Text(stringResource(R.string.finance_delete)) }
        }
    }
}

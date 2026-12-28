package com.lifeos.feature.finance.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lifeos.feature.finance.AccountsSummary
import com.lifeos.feature.finance.R

/** P3-1c. Stateless: shows balances computed in core-domain; an empty list is "no account yet", never a zero total. */
@Composable
fun AccountsBalanceCard(summary: AccountsSummary, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.finance_accounts_title), style = MaterialTheme.typography.titleMedium)
            if (summary.items.isEmpty()) {
                Text(stringResource(R.string.finance_accounts_empty), style = MaterialTheme.typography.bodyMedium)
            } else {
                summary.items.forEach { AmountRow(label = it.name, amount = it.balance) }
                AmountRow(label = stringResource(R.string.finance_accounts_total), amount = summary.total, emphasized = true)
            }
        }
    }
}

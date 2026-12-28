package com.lifeos.feature.finance.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lifeos.feature.finance.FinanceHomeState
import com.lifeos.feature.finance.JalaliMonth
import com.lifeos.feature.finance.R
import com.lifeos.feature.finance.toFormula

/**
 * P3-1f + P3-1g. Stateless: the caller owns [state], [formulaExpanded] and the callbacks.
 * No financial rule here: every number was computed in core-domain / [FinanceHomeState].
 * [FinanceHomeState.NotEnoughData] shows an explanation card instead of zeros (ROADMAP P3-1); balances stay visible.
 */
@Composable
fun FinanceHomeScreen(
    state: FinanceHomeState,
    formulaExpanded: Boolean,
    onToggleFormula: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        when (state) {
            FinanceHomeState.Loading -> Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                CircularProgressIndicator()
            }
            is FinanceHomeState.Failed -> Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // The AppError text is English/internal; the user sees only a fixed Persian message (no amounts, ROADMAP §6).
                Text(stringResource(R.string.finance_failed), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onRetry) { Text(stringResource(R.string.finance_retry)) }
            }
            is FinanceHomeState.NotEnoughData -> HomeColumn(modifier) {
                AccountsBalanceCard(state.accounts)
                NotEnoughDataCard(state.month)
            }
            is FinanceHomeState.Ready -> HomeColumn(modifier) {
                AccountsBalanceCard(state.accounts)
                MonthIncomeExpenseCard(state.month, state.income, state.expense)
                SafeToSpendCard(state.safeToSpend.toFormula(), formulaExpanded, onToggleFormula)
            }
        }
    }
}

@Composable
private fun HomeColumn(modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { content() }
}

/** P3-1f: month without income/expense. Deliberately no amounts at all, so it can never look like "zero". */
@Composable
fun NotEnoughDataCard(month: JalaliMonth, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(monthTitle(month), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.finance_not_enough_data), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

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
import com.lifeos.core.common.money.Money
import com.lifeos.feature.finance.JalaliMonth
import com.lifeos.feature.finance.R

/** P3-1d. Stateless. Transfers are already excluded by core-domain (`totalIncome`/`totalExpense`). */
@Composable
fun MonthIncomeExpenseCard(month: JalaliMonth, income: Money, expense: Money, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(monthTitle(month), style = MaterialTheme.typography.titleMedium)
            AmountRow(label = stringResource(R.string.finance_income), amount = income)
            AmountRow(label = stringResource(R.string.finance_expense), amount = expense)
        }
    }
}

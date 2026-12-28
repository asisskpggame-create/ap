package com.lifeos.feature.finance.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.PersianDigits
import com.lifeos.core.domain.finance.BudgetUsage
import com.lifeos.feature.finance.CategoryReportRow
import com.lifeos.feature.finance.JalaliMonth
import com.lifeos.feature.finance.MonthlyReport
import com.lifeos.feature.finance.R

/** P3-4d. Stateless. The percentage is rounded down by core-domain; the bar is capped at full, the text is not. */
@Composable
fun BudgetProgressCard(usage: BudgetUsage, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(usage.budget.category, style = MaterialTheme.typography.titleSmall)
            LinearProgressIndicator(
                progress = { (usage.percentUsed.coerceIn(0, 100)) / 100f },
                color = if (usage.isOverLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                stringResource(R.string.finance_budget_percent, PersianDigits.toPersian(usage.percentUsed.toString())),
                color = if (usage.isOverLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            AmountRow(label = stringResource(R.string.finance_budget_spent), amount = usage.spent)
            AmountRow(label = stringResource(R.string.finance_budget_remaining), amount = usage.remaining)
        }
    }
}

/** P3-4e. Stateless monthly report: totals, then one line per category (budgeted ones with a progress card). */
@Composable
fun MonthlyReportScreen(month: JalaliMonth, report: MonthlyReport, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { MonthIncomeExpenseCard(month, report.income, report.expense) }
            items(report.rows, key = { it.category ?: "\u0000none" }) { row -> ReportRow(row) }
        }
    }
}

@Composable
private fun ReportRow(row: CategoryReportRow) {
    val usage = row.usage
    if (usage != null) {
        BudgetProgressCard(usage)
    } else {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                AmountRow(label = row.category ?: stringResource(R.string.finance_report_uncategorised), amount = row.spent)
            }
        }
    }
}

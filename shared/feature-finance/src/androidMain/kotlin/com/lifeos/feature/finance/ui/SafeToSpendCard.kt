package com.lifeos.feature.finance.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lifeos.feature.finance.R
import com.lifeos.feature.finance.SafeToSpendCapSource
import com.lifeos.feature.finance.SafeToSpendFormula

/**
 * P3-1e. Stateless: [expanded] and [onToggleFormula] are owned by the caller. Every number comes from [formula];
 * a negative result is drawn as a shortfall in the error colour, never as zero (ADR-004 step 6).
 */
@Composable
fun SafeToSpendCard(
    formula: SafeToSpendFormula,
    expanded: Boolean,
    onToggleFormula: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.finance_safe_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = moneyText(formula.result),
                style = MaterialTheme.typography.headlineSmall,
                color = if (formula.isShortfall) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            if (formula.isShortfall) {
                Text(stringResource(R.string.finance_safe_shortfall), color = MaterialTheme.colorScheme.error)
            }
            TextButton(onClick = onToggleFormula) {
                Text(stringResource(if (expanded) R.string.finance_formula_hide else R.string.finance_formula_show))
            }
            if (expanded) {
                val capLabel = when (formula.capSource) {
                    SafeToSpendCapSource.INCOME -> R.string.finance_formula_cap_income
                    SafeToSpendCapSource.BUDGET -> R.string.finance_formula_cap_budget
                }
                AmountRow(label = stringResource(capLabel), amount = formula.cap)
                AmountRow(label = stringResource(R.string.finance_formula_expense), amount = formula.expense)
                AmountRow(label = stringResource(R.string.finance_formula_debt), amount = formula.upcomingDebt)
                AmountRow(label = stringResource(R.string.finance_formula_result), amount = formula.result, emphasized = true)
            }
        }
    }
}

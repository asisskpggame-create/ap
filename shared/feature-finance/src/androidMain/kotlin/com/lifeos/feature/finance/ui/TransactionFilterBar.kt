package com.lifeos.feature.finance.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lifeos.core.domain.finance.DateRange
import com.lifeos.feature.finance.AccountBalanceItem
import com.lifeos.feature.finance.R
import com.lifeos.feature.finance.TransactionFilter

/**
 * P3-2f. Stateless chips for category / account / "this month". Tapping a selected chip clears that restriction.
 * [categories] = distinct non-null categories the caller found in the data; [currentMonthRange] comes from
 * `jalaliMonthRange` (null hides the chip). The search text is NOT handled here; it stays in the list screen.
 */
@Composable
fun TransactionFilterBar(
    filter: TransactionFilter,
    categories: List<String>,
    accounts: List<AccountBalanceItem>,
    currentMonthRange: DateRange?,
    onFilterChange: (TransactionFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ChipRow {
            if (currentMonthRange != null) {
                val selected = filter.range == currentMonthRange
                FilterChip(selected, { onFilterChange(filter.copy(range = if (selected) null else currentMonthRange)) }, { Text(stringResource(R.string.finance_filter_this_month)) })
            }
        }
        ChipRow {
            accounts.forEach { acc ->
                val selected = filter.accountId == acc.id
                FilterChip(selected, { onFilterChange(filter.copy(accountId = if (selected) null else acc.id)) }, { Text(acc.name) })
            }
        }
        ChipRow {
            categories.forEach { cat ->
                val selected = filter.category == cat
                FilterChip(selected, { onFilterChange(filter.copy(category = if (selected) null else cat)) }, { Text(cat) })
            }
        }
    }
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

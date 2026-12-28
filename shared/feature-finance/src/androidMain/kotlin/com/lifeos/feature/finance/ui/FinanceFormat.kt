package com.lifeos.feature.finance.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.lifeos.core.common.PersianDigits
import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyFormat
import com.lifeos.feature.finance.JalaliMonth
import com.lifeos.feature.finance.R

/** "1٬234 تومان" style text. The digits come from [MoneyFormat]; only the unit word is a resource. */
@Composable
internal fun moneyText(money: Money): String =
    stringResource(R.string.finance_amount_toman, MoneyFormat.tomanDigits(money))

@Composable
internal fun monthTitle(month: JalaliMonth): String {
    val names = stringArrayResource(R.array.finance_jalali_months)
    return stringResource(R.string.finance_month_title, names[month.month - 1], PersianDigits.toPersian(month.year.toString()))
}

/** One "label ........ amount" line shared by all finance cards. A negative amount is drawn in the error colour. */
@Composable
internal fun AmountRow(label: String, amount: Money, modifier: Modifier = Modifier, emphasized: Boolean = false) {
    val weight = if (emphasized) FontWeight.Bold else FontWeight.Normal
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = weight)
        Text(
            text = moneyText(amount),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = weight,
            color = if (amount.isNegative) MaterialTheme.colorScheme.error else Color.Unspecified,
        )
    }
}

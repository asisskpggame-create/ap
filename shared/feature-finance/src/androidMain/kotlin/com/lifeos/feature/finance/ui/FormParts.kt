package com.lifeos.feature.finance.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lifeos.feature.finance.BudgetFieldError
import com.lifeos.feature.finance.DebtFieldError
import com.lifeos.feature.finance.FieldError
import com.lifeos.feature.finance.PaymentError
import com.lifeos.feature.finance.R

/** Error -> Persian message. The only place that maps validation codes to text (no text in commonMain). */
@StringRes internal fun FieldError.message(): Int = when (this) {
    FieldError.REQUIRED -> R.string.finance_err_required
    FieldError.INVALID_AMOUNT -> R.string.finance_err_amount
    FieldError.SAME_ACCOUNT -> R.string.finance_err_same_account
}

@StringRes internal fun BudgetFieldError.message(): Int = when (this) {
    BudgetFieldError.REQUIRED -> R.string.finance_err_required
    BudgetFieldError.INVALID_AMOUNT -> R.string.finance_err_amount
    BudgetFieldError.DUPLICATE_CATEGORY -> R.string.finance_err_duplicate_category
}

@StringRes internal fun DebtFieldError.message(): Int = when (this) {
    DebtFieldError.REQUIRED -> R.string.finance_err_required
    DebtFieldError.INVALID_AMOUNT -> R.string.finance_err_amount
}

@StringRes internal fun PaymentError.message(): Int = when (this) {
    PaymentError.REQUIRED -> R.string.finance_err_required
    PaymentError.INVALID_AMOUNT -> R.string.finance_err_amount
    PaymentError.EXCEEDS_REMAINING -> R.string.finance_err_exceeds_remaining
    PaymentError.ALREADY_SETTLED -> R.string.finance_err_already_settled
}

/** Text field with an optional error line. [numeric] only picks the keyboard; parsing stays in core-common. */
@Composable
internal fun FormField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    @StringRes error: Int?,
    modifier: Modifier = Modifier,
    numeric: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(stringResource(it), color = MaterialTheme.colorScheme.error) } },
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Single-choice chip row. */
@Composable
internal fun <T> ChoiceChips(options: List<Pair<T, String>>, selected: T?, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, label) ->
            FilterChip(selected = value == selected, onClick = { onSelect(value) }, label = { Text(label) })
        }
    }
}

/** P3-2g: nothing is deleted until the user taps confirm; dismissing keeps the record. */
@Composable
internal fun ConfirmDeleteDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.finance_delete_title)) },
        text = { Text(stringResource(R.string.finance_delete_message)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.finance_delete)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.finance_cancel)) } },
    )
}

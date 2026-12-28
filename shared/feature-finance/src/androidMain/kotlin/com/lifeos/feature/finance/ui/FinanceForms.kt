package com.lifeos.feature.finance.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import com.lifeos.feature.finance.AccountBalanceItem
import com.lifeos.feature.finance.AddTransactionInput
import com.lifeos.feature.finance.BudgetField
import com.lifeos.feature.finance.BudgetFieldError
import com.lifeos.feature.finance.DebtField
import com.lifeos.feature.finance.DebtFieldError
import com.lifeos.feature.finance.FieldError
import com.lifeos.feature.finance.PaymentError
import com.lifeos.feature.finance.R
import com.lifeos.feature.finance.TransactionField
import com.lifeos.feature.finance.TransactionKind

@Composable
private fun FormColumn(modifier: Modifier, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

/**
 * P3-2b/2c. Stateless: [input] and [errors] belong to the caller, who runs `validateAddTransaction` on [onSubmit].
 * [accounts] must already exclude archived accounts. The date is shown (Jalali) but a date picker is NOT built yet.
 * For a transfer the second picker is the destination; the category field is hidden (it is dropped by validation).
 */
@Composable
fun AddTransactionForm(
    input: AddTransactionInput,
    errors: Map<TransactionField, FieldError>,
    accounts: List<AccountBalanceItem>,
    onInputChange: (AddTransactionInput) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isTransfer = input.kind == TransactionKind.TRANSFER
    val accountOptions = accounts.map { it.id to it.name }
    FormColumn(modifier) {
        ChoiceChips(
            listOf(
                TransactionKind.EXPENSE to stringResource(R.string.finance_expense),
                TransactionKind.INCOME to stringResource(R.string.finance_income),
                TransactionKind.TRANSFER to stringResource(R.string.finance_transfer),
            ),
            input.kind,
        ) { onInputChange(input.copy(kind = it)) }
        FormField(stringResource(R.string.finance_amount_toman_label), input.amountText, { onInputChange(input.copy(amountText = it)) }, errors[TransactionField.AMOUNT]?.message(), numeric = true)
        Text(stringResource(if (isTransfer) R.string.finance_from_account else R.string.finance_account))
        ChoiceChips(accountOptions, input.accountId) { onInputChange(input.copy(accountId = it)) }
        (errors[TransactionField.ACCOUNT] ?: errors[TransactionField.FROM_ACCOUNT])?.let { Text(stringResource(it.message())) }
        if (isTransfer) {
            Text(stringResource(R.string.finance_to_account))
            ChoiceChips(accountOptions, input.toAccountId) { onInputChange(input.copy(toAccountId = it)) }
            errors[TransactionField.TO_ACCOUNT]?.let { Text(stringResource(it.message())) }
        } else {
            FormField(stringResource(R.string.finance_category), input.category, { onInputChange(input.copy(category = it)) }, null)
        }
        FormField(stringResource(R.string.finance_title_label), input.title, { onInputChange(input.copy(title = it)) }, null)
        FormField(stringResource(R.string.finance_note), input.note, { onInputChange(input.copy(note = it)) }, null)
        Text(stringResource(R.string.finance_date_value, JalaliDate.fromGregorian(input.date).persian()))
        Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.finance_save)) }
    }
}

/** P3-3b. Raw text of the "add debt" form; the caller validates with `validateAddDebt`. */
data class AddDebtDraft(
    val kind: DebtKind = DebtKind.OWED_BY_ME,
    val title: String = "",
    val counterparty: String = "",
    val totalText: String = "",
)

@Composable
fun AddDebtForm(
    draft: AddDebtDraft,
    errors: Map<DebtField, DebtFieldError>,
    onDraftChange: (AddDebtDraft) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) = FormColumn(modifier) {
    ChoiceChips(
        listOf(DebtKind.OWED_BY_ME to stringResource(R.string.finance_debt_owed_by_me), DebtKind.OWED_TO_ME to stringResource(R.string.finance_debt_owed_to_me)),
        draft.kind,
    ) { onDraftChange(draft.copy(kind = it)) }
    FormField(stringResource(R.string.finance_title_label), draft.title, { onDraftChange(draft.copy(title = it)) }, errors[DebtField.TITLE]?.message())
    FormField(stringResource(R.string.finance_counterparty), draft.counterparty, { onDraftChange(draft.copy(counterparty = it)) }, errors[DebtField.COUNTERPARTY]?.message())
    FormField(stringResource(R.string.finance_amount_toman_label), draft.totalText, { onDraftChange(draft.copy(totalText = it)) }, errors[DebtField.TOTAL]?.message(), numeric = true)
    Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.finance_save)) }
}

/** P3-3c/d. [error] comes from `RecordPaymentResult.Rejected`; a settled debt shows the error and the button stays harmless. */
@Composable
fun DebtPaymentForm(
    amountText: String,
    error: PaymentError?,
    onAmountChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) = FormColumn(modifier) {
    FormField(stringResource(R.string.finance_amount_toman_label), amountText, onAmountChange, error?.message(), numeric = true)
    Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.finance_pay)) }
}

/** P3-4c. Category + monthly limit; the caller validates with `validateBudgetForm`. */
@Composable
fun BudgetForm(
    categoryText: String,
    limitText: String,
    errors: Map<BudgetField, BudgetFieldError>,
    onCategoryChange: (String) -> Unit,
    onLimitChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) = FormColumn(modifier) {
    FormField(stringResource(R.string.finance_category), categoryText, onCategoryChange, errors[BudgetField.CATEGORY]?.message())
    FormField(stringResource(R.string.finance_budget_limit), limitText, onLimitChange, errors[BudgetField.LIMIT]?.message(), numeric = true)
    Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.finance_save)) }
}

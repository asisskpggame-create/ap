package com.lifeos.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.finance.currentJalaliMonth
import com.lifeos.core.domain.model.*
import com.lifeos.feature.finance.*
import com.lifeos.feature.finance.ui.*
import java.util.UUID
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

internal enum class FinancePage(val title: String) {
    TRANSACTIONS("تراکنش‌ها"), DEBTS("بدهی و طلب"), BUDGETS("بودجه و گزارش")
}

/** Lists and forms for one finance page. Its parent must not scroll: the children scroll themselves. */
@Composable
internal fun FinanceRecords(page: FinancePage, today: LocalDate, accounts: List<AccountBalanceItem>) {
    val storage = (androidx.compose.ui.platform.LocalContext.current.applicationContext as LifeApplication).storage
    val scope = rememberCoroutineScope()
    var transactions by remember { mutableStateOf(emptyList<Transaction>()) }
    var debts by remember { mutableStateOf(emptyList<Debt>()) }
    var budgets by remember { mutableStateOf(emptyList<Budget>()) }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    suspend fun reload() {
        val t = storage.transactions.getAll()
        val d = storage.debts.getAll()
        val b = storage.budgets.getAll()
        if (t is AppResult.Success) transactions = t.value
        if (d is AppResult.Success) debts = d.value
        if (b is AppResult.Success) budgets = b.value
        if (t is AppResult.Failure || d is AppResult.Failure || b is AppResult.Failure) message = "خواندن اطلاعات ناموفق بود."
    }
    LaunchedEffect(page) { reload() }

    fun run(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        message = null
        scope.launch {
            try {
                action()
                reload()
            } finally {
                busy = false
            }
        }
    }
    fun saved(result: AppResult<*>): Boolean {
        if (result is AppResult.Failure) message = "ذخیره نشد. دوباره تلاش کنید."
        return result is AppResult.Success
    }

    Column(Modifier.fillMaxSize()) {
        message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        when (page) {
            FinancePage.TRANSACTIONS -> {
                var query by remember { mutableStateOf("") }
                var editing by remember { mutableStateOf<Transaction?>(null) }
                var input by remember { mutableStateOf<AddTransactionInput?>(null) }
                var errors by remember { mutableStateOf<Map<TransactionField, FieldError>>(emptyMap()) }
                var deleting by remember { mutableStateOf<Transaction?>(null) }
                val original = editing
                val form = input
                if (original != null && form != null) {
                    TextButton(onClick = { editing = null }) { Text("انصراف") }
                    AddTransactionForm(form, errors, accounts, { input = it }, {
                        run {
                            when (val result = editTransaction(storage.transactions, original, form)) {
                                is EditTransactionResult.Invalid -> errors = result.errors
                                is EditTransactionResult.Failed -> message = "ذخیره نشد. دوباره تلاش کنید."
                                else -> editing = null
                            }
                        }
                    })
                } else {
                    TransactionListScreen(
                        filterTransactions(transactions, TransactionFilter(query = query)), query, { query = it },
                        onEdit = { errors = emptyMap(); input = it.toInput(); editing = it },
                        onDeleteRequest = { deleting = it },
                        pendingDelete = deleting,
                        onDeleteConfirm = {
                            deleting?.let { tx ->
                                run { saved(deleteTransaction(storage.transactions, tx.id, true)); deleting = null }
                            }
                        },
                        onDeleteDismiss = { deleting = null },
                    )
                }
            }
            FinancePage.DEBTS -> {
                var draft by remember { mutableStateOf<AddDebtDraft?>(null) }
                var errors by remember { mutableStateOf<Map<DebtField, DebtFieldError>>(emptyMap()) }
                var id by remember { mutableStateOf(DebtId(UUID.randomUUID().toString())) }
                var paying by remember { mutableStateOf<Debt?>(null) }
                var amount by remember { mutableStateOf("") }
                var paymentError by remember { mutableStateOf<PaymentError?>(null) }
                var paymentId by remember { mutableStateOf(DebtPaymentId(UUID.randomUUID().toString())) }
                val form = draft
                val debt = paying
                if (form != null) {
                    TextButton(onClick = { draft = null }) { Text("انصراف") }
                    AddDebtForm(form, errors, { draft = it }, {
                        when (val result = validateAddDebt(id, form.kind, form.title, form.counterparty, form.totalText, null)) {
                            is DebtFormResult.Invalid -> errors = result.errors
                            is DebtFormResult.Valid -> run { if (saved(storage.debts.upsert(result.debt))) draft = null }
                        }
                    })
                } else if (debt != null) {
                    TextButton(onClick = { paying = null }) { Text("انصراف") }
                    Text("پرداخت برای: " + debt.title)
                    DebtPaymentForm(amount, paymentError, { amount = it }, {
                        run {
                            when (val result = RecordDebtPayment(storage.debts)(debt.id, amount, today, paymentId)) {
                                is RecordPaymentResult.Rejected -> paymentError = result.error
                                is RecordPaymentResult.Failed -> message = "ذخیره نشد. دوباره تلاش کنید."
                                else -> paying = null
                            }
                        }
                    })
                } else {
                    Button(onClick = {
                        id = DebtId(UUID.randomUUID().toString())
                        errors = emptyMap()
                        draft = AddDebtDraft()
                    }) { Text("بدهی یا طلب جدید") }
                    Column(Modifier.heightIn(max = 160.dp).verticalScroll(rememberScrollState())) {
                        debts.filterNot { it.isSettled }.forEach { item ->
                            TextButton(onClick = {
                                amount = ""
                                paymentError = null
                                paymentId = DebtPaymentId(UUID.randomUUID().toString())
                                paying = item
                            }) { Text("ثبت پرداخت: " + item.title) }
                        }
                    }
                    Box(Modifier.weight(1f)) { DebtListScreen(buildDebtList(debts)) }
                }
            }
            FinancePage.BUDGETS -> {
                var adding by remember { mutableStateOf(false) }
                var category by remember { mutableStateOf("") }
                var limit by remember { mutableStateOf("") }
                var errors by remember { mutableStateOf<Map<BudgetField, BudgetFieldError>>(emptyMap()) }
                var id by remember { mutableStateOf(BudgetId(UUID.randomUUID().toString())) }
                if (adding) {
                    TextButton(onClick = { adding = false }) { Text("انصراف") }
                    BudgetForm(category, limit, errors, { category = it }, { limit = it }, {
                        when (val result = validateBudgetForm(category, limit, id, budgets)) {
                            is BudgetFormResult.Invalid -> errors = result.errors
                            is BudgetFormResult.Valid -> run { if (saved(storage.budgets.upsert(result.budget))) adding = false }
                        }
                    })
                } else {
                    Button(onClick = {
                        id = BudgetId(UUID.randomUUID().toString())
                        category = ""
                        limit = ""
                        errors = emptyMap()
                        adding = true
                    }) { Text("بودجهٔ جدید") }
                    currentJalaliMonth(today)?.let { month ->
                        Box(Modifier.weight(1f)) {
                            MonthlyReportScreen(JalaliMonth(month.year, month.month),
                                buildMonthlyReport(budgets, transactions, month.range))
                        }
                    }
                }
            }
        }
    }
}

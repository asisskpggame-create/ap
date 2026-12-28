package com.lifeos.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.*
import com.lifeos.feature.finance.*
import com.lifeos.feature.finance.ui.AddTransactionForm
import com.lifeos.feature.finance.ui.FinanceHomeScreen
import java.util.UUID
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

private fun AccountType.label() = when (this) {
    AccountType.CASH -> "نقد"
    AccountType.BANK_ACCOUNT -> "حساب بانکی"
    AccountType.WALLET -> "کیف پول"
    AccountType.OTHER -> "سایر"
}

/** Accounts and new transactions. A full-screen dialog, so the app navigation is unchanged. */
@Composable
internal fun FinanceEntry(today: LocalDate) {
    var open by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { open = true }, Modifier.fillMaxWidth()) { Text("مالی و حساب‌ها") }
    if (!open) return

    val storage = (LocalContext.current.applicationContext as LifeApplication).storage
    val model = remember(today) {
        FinanceHomeViewModel(storage.accounts, storage.transactions, storage.debts, storage.budgets) { today }
    }
    val state by model.state.collectAsState()
    val scope = rememberCoroutineScope()
    var accounts by remember { mutableStateOf(emptyList<Account>()) }
    var failed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var formula by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Account?>(null) }
    var showAccount by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf<AddTransactionInput?>(null) }
    var errors by remember { mutableStateOf<Map<TransactionField, FieldError>>(emptyMap()) }
    var transactionId by remember { mutableStateOf(TransactionId(UUID.randomUUID().toString())) }

    var page by remember { mutableStateOf<FinancePage?>(null) }

    suspend fun reload() {
        model.refresh()
        val result = storage.accounts.getAll()
        if (result is AppResult.Success) accounts = result.value
    }
    LaunchedEffect(model) { reload() }

    fun save(action: suspend () -> AppResult<*>, done: () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            failed = action() is AppResult.Failure
            if (!failed) done()
            reload()
            busy = false
        }
    }

    Dialog(onDismissRequest = { open = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            // Forms and lists scroll themselves; a scrolling parent around them crashes Compose.
            val scroll = rememberScrollState()
            Column(Modifier.safeDrawingPadding().padding(16.dp)
                .then(if (input == null && page == null) Modifier.verticalScroll(scroll) else Modifier),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(onClick = { open = false }) { Text("بستن") }
                if (failed) Text("ذخیره نشد. دوباره تلاش کنید.", color = MaterialTheme.colorScheme.error)
                val form = input
                val shown = page
                when {
                    shown != null -> {
                        TextButton(onClick = { page = null; scope.launch { reload() } }) { Text("بازگشت") }
                        val items = when (val current = state) {
                            is FinanceHomeState.Ready -> current.accounts.items
                            is FinanceHomeState.NotEnoughData -> current.accounts.items
                            else -> emptyList()
                        }
                        FinanceRecords(shown, today, items)
                    }
                    showAccount -> AccountForm(editing, busy, { showAccount = false }) { account ->
                        save({ storage.accounts.upsert(account) }) { showAccount = false }
                    }
                    form != null -> {
                        val items = when (val current = state) {
                            is FinanceHomeState.Ready -> current.accounts.items
                            is FinanceHomeState.NotEnoughData -> current.accounts.items
                            else -> emptyList()
                        }
                        AddTransactionForm(form, errors, items, { input = it }, {
                            when (val checked = validateAddTransaction(form, transactionId)) {
                                is AddTransactionValidation.Invalid -> errors = checked.errors
                                is AddTransactionValidation.Valid ->
                                    save({ storage.transactions.add(checked.transaction) }) { input = null }
                            }
                        })
                        TextButton(onClick = { input = null }) { Text("انصراف") }
                    }
                    else -> {
                        Button(onClick = { editing = null; showAccount = true }) { Text("حساب جدید") }
                        accounts.filterNot { it.isArchived }.forEach { account ->
                            OutlinedButton(onClick = { editing = account; showAccount = true }, Modifier.fillMaxWidth()) {
                                Text("ویرایش " + account.name)
                            }
                        }
                        if (accounts.any { !it.isArchived }) Button(onClick = {
                            errors = emptyMap()
                            transactionId = TransactionId(UUID.randomUUID().toString())
                            input = AddTransactionInput(TransactionKind.EXPENSE, date = today)
                        }) { Text("تراکنش جدید") }
                        FinancePage.entries.forEach { entry ->
                            OutlinedButton(onClick = { page = entry }, Modifier.fillMaxWidth()) { Text(entry.title) }
                        }
                        Box(Modifier.fillMaxWidth().height(520.dp)) {
                            FinanceHomeScreen(state, formula, { formula = !formula }, { scope.launch { reload() } })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountForm(old: Account?, busy: Boolean, onCancel: () -> Unit, onSave: (Account) -> Unit) {
    val id = remember { old?.id ?: AccountId(UUID.randomUUID().toString()) }
    var name by remember { mutableStateOf(old?.name.orEmpty()) }
    var type by remember { mutableStateOf(old?.type ?: AccountType.BANK_ACCOUNT) }
    var balance by remember { mutableStateOf("") }
    var lastFour by remember { mutableStateOf(old?.cardLastFour.orEmpty()) }
    val amount = if (balance.isBlank()) old?.openingBalance ?: Money.zero()
        else Money.parse(balance, MoneyUnit.TOMAN)

    OutlinedTextField(name, { name = it.take(60) }, Modifier.fillMaxWidth(), label = { Text("نام حساب") })
    AccountType.entries.forEach { entry ->
        FilterChip(type == entry, { type = entry }, label = { Text(entry.label()) })
    }
    OutlinedTextField(balance, { balance = it.take(20) }, Modifier.fillMaxWidth(), isError = amount == null,
        label = { Text(if (old == null) "موجودی اولیه (تومان)" else "موجودی اولیهٔ جدید (خالی = بدون تغییر)") })
    OutlinedTextField(lastFour, { typed ->
        lastFour = com.lifeos.core.common.PersianDigits.normalize(typed).filter { it in '0'..'9' }.take(4)
    }, Modifier.fillMaxWidth(), label = { Text("۴ رقم آخر کارت (اختیاری)") })
    Button(onClick = {
        if (amount != null) onSave(Account(id, name.trim(), type, amount, old?.bankName,
            lastFour.ifEmpty { null }, old?.isArchived ?: false))
    }, enabled = !busy && name.isNotBlank() && amount != null && (lastFour.isEmpty() || lastFour.length == 4)) {
        Text("ذخیرهٔ حساب")
    }
    if (old != null) TextButton(onClick = {
        onSave(Account(id, old.name, old.type, old.openingBalance, old.bankName, old.cardLastFour, true))
    }, enabled = !busy) { Text("بایگانی حساب") }
    TextButton(onClick = onCancel) { Text("انصراف") }
}

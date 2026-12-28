package com.lifeos.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lifeos.core.common.PersianDigits
import com.lifeos.core.common.calendar.CalendarDateEngine
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.*
import com.lifeos.feature.finance.*
import com.lifeos.feature.finance.ui.AddTransactionForm
import com.lifeos.feature.sms.SmsTransactionDirection
import java.util.UUID
import kotlinx.coroutines.launch

/** Turns one SMS result into a ledger entry, only after the user reviews and saves the form. */
@Composable
internal fun SmsRecordButton(item: SmsItem, lastFour: String?, title: String) {
    val amount = item.amount ?: return
    val storage = (LocalContext.current.applicationContext as LifeApplication).storage
    val scope = rememberCoroutineScope()
    // The SMS hash is the idempotency key, so one message can be recorded only once.
    var recorded by remember(item.key) { mutableStateOf<Boolean?>(null) }
    var open by remember(item.key) { mutableStateOf(false) }

    suspend fun check() {
        val all = storage.transactions.getAll()
        if (all is AppResult.Success) recorded = all.value.any { it.idempotencyKey?.value == item.key }
    }
    LaunchedEffect(item.key) { check() }

    when (recorded) {
        null -> return
        true -> {
            Text("در حساب ثبت شده ✓", color = MaterialTheme.colorScheme.primary)
            return
        }
        false -> OutlinedButton(onClick = { open = true }) { Text("ثبت در حساب") }
    }
    if (!open) return

    val date = remember(item.key) { CalendarDateEngine.today(item.time) }
    val model = remember(item.key) {
        FinanceHomeViewModel(storage.accounts, storage.transactions, storage.debts, storage.budgets) { date }
    }
    val state by model.state.collectAsState()
    var input by remember(item.key) { mutableStateOf<AddTransactionInput?>(null) }
    var errors by remember(item.key) { mutableStateOf<Map<TransactionField, FieldError>>(emptyMap()) }
    var message by remember(item.key) { mutableStateOf<String?>(null) }
    var busy by remember(item.key) { mutableStateOf(false) }
    var matched by remember(item.key) { mutableStateOf<AccountId?>(null) }

    fun start(kind: TransactionKind) {
        val plain = PersianDigits.normalize(amount).replace('٫', '.').filter { it in '0'..'9' || it == '.' }
        input = AddTransactionInput(kind, amountText = plain, accountId = matched, date = date, title = title)
    }
    LaunchedEffect(model) {
        model.refresh()
        val accounts = storage.accounts.getAll()
        if (accounts is AppResult.Success && lastFour != null) {
            matched = accounts.value.singleOrNull { !it.isArchived && it.cardLastFour == lastFour }?.id
        }
        // Transfers and unknown directions are left for the user to decide.
        when (item.direction) {
            SmsTransactionDirection.DEPOSIT -> start(TransactionKind.INCOME)
            SmsTransactionDirection.WITHDRAWAL, SmsTransactionDirection.PURCHASE -> start(TransactionKind.EXPENSE)
            else -> Unit
        }
    }
    val accounts = when (val current = state) {
        is FinanceHomeState.Ready -> current.accounts.items
        is FinanceHomeState.NotEnoughData -> current.accounts.items
        else -> emptyList()
    }

    Dialog(onDismissRequest = { open = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().padding(16.dp)) {
                TextButton(onClick = { open = false }) { Text("انصراف") }
                message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                val form = input
                if (accounts.isEmpty()) {
                    Text("اول از «مالی و حساب‌ها» یک حساب بسازید.")
                } else if (form == null) {
                    Text("این پیامک چه نوع تراکنشی است؟")
                    Button(onClick = { start(TransactionKind.EXPENSE) }) { Text("هزینه") }
                    Button(onClick = { start(TransactionKind.INCOME) }) { Text("درآمد") }
                    Button(onClick = { start(TransactionKind.TRANSFER) }) { Text("انتقال بین حساب‌های خودم") }
                } else {
                    AddTransactionForm(form, errors, accounts, { input = it }, submit@{
                        if (busy) return@submit
                        when (val checked = validateAddTransaction(form, TransactionId(UUID.randomUUID().toString()))) {
                            is AddTransactionValidation.Invalid -> errors = checked.errors
                            is AddTransactionValidation.Valid -> {
                                busy = true
                                val key = IdempotencyKey(item.key)
                                val transaction = when (val tx = checked.transaction) {
                                    is Expense -> tx.copy(source = TransactionSource.SMS, idempotencyKey = key)
                                    is Income -> tx.copy(source = TransactionSource.SMS, idempotencyKey = key)
                                    is Transfer -> tx.copy(source = TransactionSource.SMS, idempotencyKey = key)
                                }
                                scope.launch {
                                    if (storage.transactions.add(transaction) is AppResult.Failure) {
                                        message = "ذخیره نشد. دوباره تلاش کنید."
                                    } else {
                                        open = false
                                        check()
                                    }
                                    busy = false
                                }
                            }
                        }
                    })
                }
            }
        }
    }
}

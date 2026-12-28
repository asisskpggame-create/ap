package com.lifeos.app

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.lifeos.core.common.PersianDigits
import com.lifeos.feature.sms.BankType
import com.lifeos.feature.sms.SmsTransactionDirection
import com.lifeos.feature.sms.isPersonalSender
import java.text.DateFormat
import java.util.Date

/** Card registration and recent results. Lives inside the SMS screen; the bottom bar is unchanged. */
@Composable
internal fun SmsCardsSection() {
    val context = LocalContext.current
    fun granted() = context.checkSelfPermission(Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED
    var data by remember { mutableStateOf<SmsData?>(null) }
    var failed by remember { mutableStateOf(false) }
    var allowed by remember { mutableStateOf(granted()) }
    fun run(action: () -> SmsData) {
        val result = runCatching(action)
        failed = result.isFailure
        result.getOrNull()?.let { data = it }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        allowed = granted()
        run { SmsStore.load(context) }
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = it }

    var bank by remember { mutableStateOf<BankType?>(null) }
    var menu by remember { mutableStateOf(false) }
    var sender by remember { mutableStateOf("") }
    var lastFour by remember { mutableStateOf("") }

    HorizontalDivider()
    Text("کارت‌های من", style = MaterialTheme.typography.titleLarge)
    if (failed) Text("اطلاعات کارت‌ها خوانده یا ذخیره نشد.", color = MaterialTheme.colorScheme.error)
    val current = data ?: return

    current.cards.forEach { card ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(card.bank.persianName() + " •••• " + PersianDigits.toPersian(card.lastFour) + "\n" + card.sender,
                Modifier.weight(1f))
            TextButton(onClick = {
                run {
                    SmsStore.update(context) { old ->
                        val left = old.cards.filterNot { it.id == card.id }
                        // Unmatched results are hidden once no card is left, so they are removed too.
                        old.copy(cards = left,
                            items = if (left.isEmpty()) emptyList() else old.items.filterNot { it.cardId == card.id })
                    }
                }
            }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
        }
    }

    Box {
        OutlinedButton(onClick = { menu = true }) { Text(bank?.persianName() ?: "انتخاب بانک") }
        DropdownMenu(menu, onDismissRequest = { menu = false }) {
            BankType.entries.filter { it != BankType.CUSTOM && it != BankType.UNKNOWN }.forEach { entry ->
                DropdownMenuItem(text = { Text(entry.persianName()) }, onClick = { bank = entry; menu = false })
            }
        }
    }
    OutlinedTextField(sender, { sender = it.take(32) }, Modifier.fillMaxWidth(), singleLine = true,
        label = { Text("سرشماره یا نام فرستندهٔ پیامک بانک") },
        supportingText = { Text("دقیقاً همان چیزی که بالای پیامک‌های بانک نوشته شده.") })
    OutlinedTextField(lastFour, { typed ->
        lastFour = PersianDigits.normalize(typed).filter { it in '0'..'9' }.take(4)
    }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("۴ رقم آخر کارت") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
    val chosen = bank
    Button(onClick = {
        if (chosen != null) {
            run { SmsStore.update(context) { it.copy(cards = it.cards + SmsStore.newCard(chosen, sender, lastFour)) } }
            if (!failed) {
                bank = null
                sender = ""
                lastFour = ""
            }
        }
    }, enabled = chosen != null && sender.isNotBlank() && !isPersonalSender(sender) && lastFour.length == 4) {
        Text("ثبت کارت")
    }

    if (current.cards.isEmpty()) return
    if (!allowed) {
        Text("برای خواندن خودکار، اجازهٔ دریافت پیامک لازم است. فقط پیامک‌های سرشماره‌های ثبت‌شده بررسی می‌شوند و متن آن‌ها ذخیره نمی‌شود.")
        Button(onClick = { request.launch(Manifest.permission.RECEIVE_SMS) }) { Text("اجازهٔ دریافت پیامک") }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("خواندن خودکار پیامک", Modifier.weight(1f))
            Switch(current.enabled, { on -> run { SmsStore.update(context) { it.copy(enabled = on) } } })
        }
    }

    current.items.forEach { item ->
        val card = current.cards.firstOrNull { it.id == item.cardId }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text((card?.bank?.persianName() ?: "کارت نامشخص") + " • " +
                    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(item.time)))
                if (item.amount == null) Text("نیاز به بررسی: متن پیامک را بالا جای‌گذاری کنید.")
                else Text((item.direction?.persianName().orEmpty()) + " " + item.amount + " تومان")
                item.balance?.let { Text("مانده: $it تومان") }
                var picking by remember(item.key) { mutableStateOf(false) }
                Box {
                    TextButton(onClick = { picking = true }) { Text("انتخاب کارت") }
                    DropdownMenu(picking, onDismissRequest = { picking = false }) {
                        current.cards.forEach { entry ->
                            DropdownMenuItem(
                                text = { Text(entry.bank.persianName() + " •••• " + PersianDigits.toPersian(entry.lastFour)) },
                                onClick = {
                                    picking = false
                                    run {
                                        SmsStore.update(context) { old ->
                                            old.copy(items = old.items.map {
                                                if (it.key == item.key) it.copy(cardId = entry.id) else it
                                            })
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
                SmsRecordButton(item, card?.lastFour,
                    (item.direction?.persianName() ?: "پیامک") + " " + card?.bank?.persianName().orEmpty())
            }
        }
    }
}

private fun SmsTransactionDirection.persianName() = when (this) {
    SmsTransactionDirection.DEPOSIT -> "واریز"
    SmsTransactionDirection.WITHDRAWAL -> "برداشت"
    SmsTransactionDirection.PURCHASE -> "خرید"
    SmsTransactionDirection.TRANSFER_POL -> "انتقال پل"
    SmsTransactionDirection.TRANSFER_PAYA -> "انتقال پایا"
    SmsTransactionDirection.TRANSFER_CARD -> "کارت به کارت"
    SmsTransactionDirection.UNKNOWN -> "نامشخص"
}

private fun BankType.persianName() = when (this) {
    BankType.MELLI -> "ملی"
    BankType.BLUBANK -> "بلوبانک"
    BankType.BLUBANK_POL -> "بلوبانک (پل)"
    BankType.GARDESHGARI -> "گردشگری"
    BankType.SADERAT -> "صادرات"
    BankType.MELLAT -> "ملت"
    BankType.TEJARAT -> "تجارت"
    BankType.KESHAVARZI -> "کشاورزی"
    BankType.SAMAN -> "سامان"
    BankType.PASARGAD -> "پاسارگاد"
    BankType.REFAH -> "رفاه"
    BankType.MASKAN -> "مسکن"
    BankType.SEPAH -> "سپه"
    BankType.VEPOD -> "ویپاد"
    BankType.TOSEE_TAAVON -> "توسعه تعاون"
    BankType.SANAT_MADAN -> "صنعت و معدن"
    BankType.TOSEE_SADERAT -> "توسعه صادرات"
    BankType.POST_BANK -> "پست بانک"
    BankType.MEHR_IRAN -> "مهر ایران"
    BankType.RESALAT -> "رسالت"
    BankType.PARSIAN -> "پارسیان"
    BankType.AYANDEH -> "آینده"
    BankType.SHAHR -> "شهر"
    BankType.EGHTESAD_NOVIN -> "اقتصاد نوین"
    BankType.SINA -> "سینا"
    BankType.DAY -> "دی"
    BankType.KARAFARIN -> "کارآفرین"
    BankType.IRAN_ZAMIN -> "ایران زمین"
    BankType.SARMAYE -> "سرمایه"
    BankType.KHAVARMIANEH -> "خاورمیانه"
    BankType.MELAL -> "ملل"
    BankType.KOSAR -> "کوثر"
    BankType.NOOR -> "نور"
    BankType.CUSTOM, BankType.UNKNOWN -> "نامشخص"
}

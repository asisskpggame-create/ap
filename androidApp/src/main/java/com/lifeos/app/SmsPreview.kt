package com.lifeos.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyFormat
import com.lifeos.feature.sms.previewBankSms

@Composable
internal fun SmsPreview(onBack: () -> Unit) {
    // Deliberately not saveable. Leaving the screen discards the pasted SMS.
    var body by remember { mutableStateOf("") }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { body = "" }
    val preview = remember(body) { previewBankSms(body) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.sms_title), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        }
        Text(stringResource(R.string.sms_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(value = body, onValueChange = { if (it.length <= 4096) body = it },
            modifier = Modifier.fillMaxWidth(), minLines = 4, maxLines = 7,
            label = { Text(stringResource(R.string.sms_input)) })
        if (preview != null) {
            preview.amount?.let { TomanCard(stringResource(R.string.sms_amount), it) }
            preview.balance?.let { TomanCard(stringResource(R.string.sms_balance), it) }
        } else if (body.isNotBlank()) {
            Text(stringResource(R.string.sms_unknown), color = MaterialTheme.colorScheme.error)
        }
        if (body.isNotEmpty()) TextButton(onClick = { body = "" }) { Text(stringResource(R.string.clear_sms)) }
        SmsCardsSection()
    }
}

@Composable
private fun TomanCard(label: String, value: Money) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label)
            Text(stringResource(R.string.toman, MoneyFormat.tomanDigits(value)), style = MaterialTheme.typography.titleLarge)
        }
    }
}

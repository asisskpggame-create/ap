package com.lifeos.app.security

import androidx.activity.compose.BackHandler
import com.lifeos.app.AppearanceSwitch
import com.lifeos.app.Glyph
import com.lifeos.app.Mark
import com.lifeos.app.LiquidOrb
import com.lifeos.app.glass
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

@Composable
private fun Secret(label: String, value: String, enabled: Boolean, update: (String) -> Unit) {
    OutlinedTextField(
        value, { if (it.length <= 128) update(it) }, Modifier.fillMaxWidth(),
        enabled = enabled, label = { Text(label) }, singleLine = true, shape = RoundedCornerShape(18.dp),
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
    )
}

@Composable
private fun Notice(model: SecurityModel) {
    if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (model.message.isNotEmpty()) Text(model.message, style = MaterialTheme.typography.bodyMedium)
}

@Composable
internal fun AccessScreen(model: SecurityModel) {
    val open = model.access == Access.OPEN
    val setup = model.access == Access.SETUP
    val operation = if (open) model.action else null
    val ready = !model.busy && model.challenge == null
    BackHandler { if (!model.busy) model.lock() }
    Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 24.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 436.dp).fillMaxWidth().glass(34, raised = true).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (model.access == Access.LOADING) {
                CircularProgressIndicator()
                return@Column
            }
            if (model.access == Access.UNAVAILABLE) {
                Text("دسترسی به قفل دستگاه ممکن نشد. برای حفظ داده‌ها قفل باز نشد.")
                TextButton(onClick = model::lock) { Text("بازگشت") }
                Button(onClick = model::refresh, enabled = ready) { Text("تلاش دوباره") }
                return@Column
            }
            LiquidOrb(if (open) 66 else 92) { Mark(Glyph.LOCK, Color.White, if (open) 27 else 34) }
            Text("Life OS", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(when (operation) {
                Action.CHANGE -> "تغییر رمز یادداشت‌ها"
                Action.ENABLE -> "فعال‌سازی ورود زیستی"
                Action.DISABLE -> "غیرفعال‌سازی ورود زیستی"
                Action.EXPORT -> "پشتیبان رمزگذاری‌شده"
                Action.IMPORT -> "بازیابی پشتیبان"
                null -> if (setup) "ساخت رمز یادداشت‌های خصوصی" else "یادداشت‌های خصوصی"
            }, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            val archive = operation == Action.EXPORT || operation == Action.IMPORT
            val confirm = setup || operation == Action.CHANGE || operation == Action.EXPORT
            if (setup || operation == Action.CHANGE) {
                Text("حداقل ۸ نویسه انتخاب کن. رمز یادداشت‌ها قابل بازیابی نیست. پشتیبانت را جدا نگه دار.",
                    style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (operation == Action.EXPORT) {
                Text("برای فایل یک رمز جداگانه با حداقل ۱۲ نویسه بسازید. برای بازیابی روی دستگاه دیگر این رمز لازم است.")
            }
            if (operation == Action.IMPORT) {
                Text("رمز فایل پشتیبان را وارد کنید. بازیابی فقط در برنامهٔ خالی انجام می‌شود.")
            }
            if (operation == Action.ENABLE) {
                Text("هر اثر انگشت یا روش زیستی قوی ثبت‌شده روی این دستگاه می‌تواند بخش یادداشت‌های خصوصی را باز کند.")
            }
            key(model.access, operation) {
                // Deliberately excluded from rememberSaveable and activity state.
                var current by remember { mutableStateOf("") }
                var next by remember { mutableStateOf("") }
                var repeat by remember { mutableStateOf("") }
                var excludeVault by remember { mutableStateOf(false) }
                if (operation == Action.EXPORT) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(excludeVault, { excludeVault = it }, enabled = ready)
                        Text("اگر گاوصندوق یادداشت دارد، پشتیبان را بدون محتوای آن بساز.")
                    }
                }
                LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
                    current = ""
                    next = ""
                    repeat = ""
                }
                if (!setup && !archive) Secret(if (open) "رمز فعلی یادداشت‌ها" else "رمز یادداشت‌ها", current, ready) { current = it }
                if (confirm || archive) Secret(if (archive) "رمز فایل پشتیبان" else "رمز جدید یادداشت‌ها", next, ready) { next = it }
                if (confirm) Secret("تکرار رمز جدید", repeat, ready) { repeat = it }
                val match = !confirm || next == repeat
                if (!match && repeat.isNotEmpty()) Text("تکرار رمز یکسان نیست.", color = MaterialTheme.colorScheme.error)
                Notice(model)
                val valid = (archive || setup || current.length >= 8 && current.isNotBlank()) &&
                    (!(confirm || archive) || next.isNotBlank() && next.length >= (if (archive) 12 else 8))
                Button(onClick = {
                    if (open) model.submit(current.toCharArray(), next.toCharArray(), excludeVault)
                    else model.login((if (setup) next else current).toCharArray())
                    current = ""
                    next = ""
                    repeat = ""
                }, enabled = ready && valid && match, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                    Text(when (operation) {
                        Action.EXPORT -> "رمزگذاری و ذخیره"
                        Action.IMPORT -> "بررسی و بازیابی"
                        null -> if (setup) "ثبت رمز و ورود" else "ورود"
                        else -> "تأیید"
                    })
                }
            }
            if (!open && !setup && model.biometric) {
                OutlinedButton(onClick = model::startBiometric, enabled = ready, modifier = Modifier.fillMaxWidth()) {
                    Text("ورود با اثر انگشت یا تشخیص زیستی")
                }
            }
            if (!open) AppearanceSwitch(Modifier.fillMaxWidth())
            TextButton(onClick = { if (open) model.cancel() else model.lock() }, enabled = ready) { Text("بازگشت") }
        }
    }
}

@Composable
internal fun SecurityPanel(model: SecurityModel, pick: (Action) -> Unit) {
    val context = LocalContext.current
    val available = BiometricManager.from(context).canAuthenticate(BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).glass(26).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppearanceSwitch(Modifier.fillMaxWidth())
        Text("امنیت و حریم خصوصی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Notice(model)
        Text("ورود به برنامه آزاد است. فقط یادداشت‌های خصوصی داخل گاوصندوق رمز دارند. با خروج یا یک دقیقه بی‌کاری صندوق قفل می‌شود.")
        if (model.configured) {
            OutlinedButton(onClick = { model.select(Action.CHANGE) }, modifier = Modifier.fillMaxWidth()) { Text("تغییر رمز یادداشت‌های خصوصی") }
            if (available || model.biometric) {
                OutlinedButton(onClick = { model.select(if (model.biometric) Action.DISABLE else Action.ENABLE) },
                    modifier = Modifier.fillMaxWidth()) {
                    Text(if (model.biometric) "غیرفعال کردن ورود زیستی" else "فعال کردن اثر انگشت برای یادداشت‌ها")
                }
            }
        }
        HorizontalDivider()
        Text("پشتیبان‌گیری", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("پشتیبان شامل پیام‌ها و پیوست‌های تاپیک‌ها، تقویم، یادداشت‌های عادی، کارها، عادت‌ها، تاریخچه و سطل زباله است. برای پیوست‌ها سقف حجم کلی وجود ندارد.")
        OutlinedButton(onClick = { pick(Action.EXPORT) }, modifier = Modifier.fillMaxWidth()) { Text("ساخت فایل پشتیبان") }
        OutlinedButton(onClick = { pick(Action.IMPORT) }, modifier = Modifier.fillMaxWidth()) { Text("بازیابی در برنامهٔ خالی") }
    }
}

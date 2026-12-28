package com.lifeos.app.security

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.LifeApplication
import com.lifeos.app.fa
import com.lifeos.core.data.ArchiveTooLarge
import com.lifeos.core.data.BadPassword
import com.lifeos.core.data.CoolingDown
import com.lifeos.core.data.DestinationNotEmpty
import com.lifeos.core.data.DeviceOnlyNotes
import javax.crypto.Cipher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal enum class Access { LOADING, SETUP, LOCKED, OPEN, UNAVAILABLE }
internal enum class Action { CHANGE, ENABLE, DISABLE, EXPORT, IMPORT }
internal class Challenge(val cipher: Cipher, val enrolling: Boolean) {
    var launched = false
}

internal class SecurityModel(application: Application) : AndroidViewModel(application) {
    private val app = getApplication<LifeApplication>()
    private val credentials = Credentials(app)
    private val documents = BackupDocuments(app)
    private var generation = 0L
    private var document: Uri? = null

    var access by mutableStateOf(Access.OPEN)
        private set
    var biometric by mutableStateOf(false)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf("")
        private set
    var action by mutableStateOf<Action?>(null)
        private set
    var challenge by mutableStateOf<Challenge?>(null)
        private set
    var restored by mutableStateOf(false)
        private set
    var requestedDay by mutableStateOf<String?>(null)
    var requestedReminders by mutableStateOf(false)

    var configured by mutableStateOf(false)
        private set
    var vaultGrant by mutableStateOf(false)
        private set

    init {
        work {
            configured = withContext(Dispatchers.IO) { credentials.configured() }
            biometric = configured && withContext(Dispatchers.IO) { credentials.biometricEnabled() }
        }
    }

    fun consumeGrant(): Boolean {
        if (!vaultGrant || access != Access.OPEN) return false
        vaultGrant = false
        return true
    }

    fun refresh() {
        if (busy) return
        access = Access.LOADING
        work {
            val attempt = generation
            configured = withContext(Dispatchers.IO) { credentials.configured() }
            biometric = configured && withContext(Dispatchers.IO) { credentials.biometricEnabled() }
            if (attempt != generation) return@work
            access = if (configured) Access.LOCKED else Access.SETUP
        }
    }

    fun lock() {
        generation++
        challenge = null
        vaultGrant = false
        access = Access.OPEN
        cancel()
        message = ""
    }

    fun cancel() {
        // Never while busy: a running export may not have written its first byte yet.
        val abandoned = document.takeIf { action == Action.EXPORT && !busy }
        if (abandoned != null) viewModelScope.launch(Dispatchers.IO) { documents.discardIfEmpty(abandoned) }
        action = null
        document = null
        message = ""
    }

    fun select(next: Action, uri: Uri? = null) {
        if (busy || challenge != null) return
        if (next == Action.EXPORT || next == Action.IMPORT) {
            if (uri?.scheme != "content") return
        } else if (access != Access.OPEN) return
        document = uri
        action = next
        message = ""
    }

    fun fileUnavailable() { message = "انتخاب‌گر فایل در دسترس نیست." }

    fun login(password: CharArray) {
        val setup = access == Access.SETUP
        if (!setup && access != Access.LOCKED) return
        val attempt = generation
        work(password) {
            biometric = withContext(Dispatchers.IO) {
                if (setup) credentials.enroll(password) else credentials.verify(password)
                credentials.biometricEnabled()
            }
            configured = true
            if (generation == attempt) {
                vaultGrant = true
                access = Access.OPEN
            }
        }
    }

    fun startBiometric() {
        if (access != Access.LOCKED || !biometric) return
        val attempt = generation
        work {
            val cipher = withContext(Dispatchers.IO) { credentials.prepareBiometric(null) }
            if (generation == attempt) challenge = Challenge(cipher, false)
        }
    }

    // AndroidX retains an existing prompt on rotation. Only reattach its callback.
    fun claim(pending: Challenge): Boolean {
        if (challenge !== pending || pending.launched) return false
        pending.launched = true
        return true
    }

    fun finishBiometric(result: Cipher?) {
        val pending = challenge ?: return
        if (result !== pending.cipher) return biometricError()
        challenge = null
        val attempt = generation
        work {
            withContext(Dispatchers.IO) { credentials.completeBiometric(pending.cipher, pending.enrolling) }
            biometric = true
            if (generation != attempt) return@work
            if (!pending.enrolling) {
                vaultGrant = true
                access = Access.OPEN
            }
            else {
                cancel()
                message = "ورود زیستی فعال شد."
            }
        }
    }

    fun biometricError() {
        if (challenge == null) return
        challenge = null
        message = "تأیید زیستی انجام نشد. با رمز وارد شوید یا دوباره تلاش کنید."
    }

    fun submit(current: CharArray, next: CharArray, excludeVault: Boolean) {
        val operation = action ?: return
        if (access != Access.OPEN) return
        val uri = document
        val attempt = generation
        work(current, next) {
            if (operation == Action.ENABLE) {
                val cipher = withContext(Dispatchers.IO) { credentials.prepareBiometric(current) }
                if (generation == attempt) challenge = Challenge(cipher, true)
                return@work
            }
            val status = withContext(Dispatchers.IO) {
                when (operation) {
                    Action.CHANGE -> {
                        credentials.change(current, next)
                        "رمز تغییر کرد. برای ورود زیستی دوباره آن را فعال کنید."
                    }
                    Action.DISABLE -> {
                        credentials.disable(current)
                        "ورود زیستی غیرفعال شد."
                    }
                    Action.EXPORT -> {
                        documents.export(requireNotNull(uri), next, excludeVault)
                        if (excludeVault) "پشتیبان بدون گاوصندوق ذخیره و بررسی شد."
                        else "پشتیبان رمزگذاری‌شده ذخیره و صحت فایل بررسی شد."
                    }
                    Action.IMPORT -> {
                        documents.restore(requireNotNull(uri), next)
                        "اطلاعات بازیابی شد."
                    }
                    Action.ENABLE -> error("Unexpected biometric action")
                }
            }
            if (operation == Action.IMPORT) restored = true
            if (operation == Action.CHANGE || operation == Action.DISABLE) biometric = false
            if (generation == attempt) {
                cancel()
                message = status
            }
        }
    }

    fun acknowledgeRestore() { restored = false }

    private fun work(vararg secrets: CharArray, block: suspend () -> Unit) {
        if (busy || challenge != null) {
            secrets.forEach { it.fill('\u0000') }
            return
        }
        busy = true
        message = ""
        val attempt = generation
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (access == Access.LOADING) access = Access.UNAVAILABLE
                if (attempt == generation) message = when (e) {
                    is BadPassword -> "رمز یادداشت‌ها درست نیست."
                    is UnverifiedWrite -> "صحت فایل ذخیره‌شده تأیید نشد. با نامی تازه در پوشه‌ای دیگر پشتیبان بگیرید."
                    is CoolingDown -> "پس از " + e.seconds.toInt().fa() + " ثانیه دوباره تلاش کنید."
                    is DestinationNotEmpty -> "بازیابی فقط در برنامهٔ خالی ممکن است. اطلاعات فعلی حفظ شد."
                    is DeviceOnlyNotes -> "یادداشت‌های گاوصندوق قابل انتقال نیستند. برای پشتیبان بقیهٔ اطلاعات، گزینهٔ بدون گاوصندوق را انتخاب کنید."
                    is ArchiveTooLarge -> "حجم اطلاعات از سقف پشتیبان بیشتر است."
                    else -> when (action) {
                        Action.IMPORT -> "فایل یا رمز پشتیبان معتبر نیست یا امکان خواندن آن وجود ندارد."
                        Action.EXPORT -> "ذخیره نشد. فضای آزاد و دسترسی به فایل را بررسی کنید."
                        else -> "عملیات امنیتی انجام نشد. با رمز یادداشت‌ها دوباره تلاش کنید."
                    }
                }
            } finally {
                secrets.forEach { it.fill('\u0000') }
                busy = false
            }
        }
    }
}

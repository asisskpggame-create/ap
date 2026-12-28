package com.lifeos.app

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import com.lifeos.core.common.calendar.CalendarDateEngine
import com.lifeos.app.security.*
import com.lifeos.core.domain.planner.plannerEnd
import kotlinx.datetime.LocalDate

class MainActivity : FragmentActivity() {
    private val security by viewModels<SecurityModel>()
    private val tasks by viewModels<TasksModel>()
    private val vault by lazy { VaultSession(this, security) }
    private lateinit var prompt: BiometricPrompt
    private val create = registerForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) {
        if (it != null) security.select(Action.EXPORT, it)
    }
    private val restore = registerForActivityResult(ActivityResultContracts.OpenDocument()) {
        if (it != null) security.select(Action.IMPORT, it)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        prompt = BiometricPrompt(this, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                security.finishBiometric(result.cryptoObject?.cipher)
            }

            override fun onAuthenticationError(code: Int, message: CharSequence) {
                security.biometricError()
            }
        })
        if (savedInstanceState == null) openCalendar(intent)
        setContent {
            LifeTheme(window) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl,
                    LocalSaveableStateRegistry provides null) {
                    // Preserve the current workspace across a lock, without serializing it into a Bundle.
                    val workspace = rememberSaveableStateHolder()
                    val pending = security.challenge
                    LaunchedEffect(pending) {
                        if (pending != null && security.claim(pending) && !authenticate(pending)) {
                            security.biometricError()
                        }
                    }
                    if (security.access == Access.OPEN) {
                        LaunchedEffect(security.requestedDay, security.restored, security.requestedReminders) {
                            if (security.requestedReminders) {
                                tasks.showReminders.value = true
                                security.requestedReminders = false
                            }
                            security.requestedDay?.let {
                                tasks.requestedDay.value = it
                                security.requestedDay = null
                            }
                            if (security.restored) {
                                tasks.reload()
                                tasks.calendar.refresh()
                                security.acknowledgeRestore()
                            }
                        }
                    }
                    if (security.access != Access.OPEN || security.action != null) {
                        AccessScreen(security)
                    } else {
                        workspace.SaveableStateProvider("workspace") {
                            TasksHome(tasks, security.message.isNotEmpty(), vault) {
                                SecurityPanel(security, ::pickDocument)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (security.access == Access.OPEN) {
            tasks.calendar.refresh()
        }
    }

    override fun onPause() {
        if (security.access == Access.OPEN) tasks.flushTopic()
        super.onPause()
    }

    override fun onStop() {
        if (!isChangingConfigurations) {
            vault.lock()
            if (security.challenge != null) prompt.cancelAuthentication()
            security.lock()
        }
        super.onStop()
    }

    override fun onDestroy() {
        vault.close()
        super.onDestroy()
    }

    private fun pickDocument(action: Action) {
        try {
            if (action == Action.EXPORT) create.launch("LifeOS-" + System.currentTimeMillis() + ".losb")
            else restore.launch(arrayOf("*/*"))
        } catch (_: android.content.ActivityNotFoundException) {
            security.fileUnavailable()
        }
    }

    private fun authenticate(challenge: Challenge): Boolean = try {
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(if (challenge.enrolling) "تأیید فعال‌سازی ورود زیستی" else "باز کردن یادداشت‌های خصوصی")
            .setAllowedAuthenticators(BIOMETRIC_STRONG)
            .setNegativeButtonText(if (challenge.enrolling) "انصراف" else "ورود با رمز")
            .build()
        prompt.authenticate(info, BiometricPrompt.CryptoObject(challenge.cipher))
        true
    } catch (_: RuntimeException) { false }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openCalendar(intent)
    }

    private fun openCalendar(intent: Intent) {
        val uri = intent.data ?: return
        if (uri.scheme == "lifeos" && uri.authority == "personal") {
            security.requestedReminders = true
            return
        }
        if (uri.scheme != "lifeos" || uri.authority != "event") return
        val raw = uri.lastPathSegment?.takeIf { it.length == 10 } ?: return
        val day = runCatching { LocalDate.parse(raw) }.getOrNull() ?: return
        if (day > plannerEnd || day.year < CalendarDateEngine.MIN_YEAR + 621) return
        val jalali = CalendarDateEngine.fromGregorian(day)
        if (jalali.year >= CalendarDateEngine.MIN_YEAR) security.requestedDay = jalali.ascii()
    }
}

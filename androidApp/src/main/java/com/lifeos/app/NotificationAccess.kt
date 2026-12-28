package com.lifeos.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lifeos.app.reminder.CalendarState

@Composable
internal fun NotificationAccess(state: CalendarState, refresh: () -> Unit) {
    val context = LocalContext.current
    var settingsError by remember { mutableStateOf(false) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refresh() }
    fun open(intent: Intent) {
        settingsError = runCatching { context.startActivity(intent) }.isFailure
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        if (!state.notifications) {
            Text(stringResource(R.string.event_blocked), color = MaterialTheme.colorScheme.error)
            if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                OutlinedButton(onClick = { request.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                    Text(stringResource(R.string.event_permission))
                }
            }
            TextButton(onClick = {
                open(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
            }) { Text(stringResource(R.string.event_settings)) }
        } else if (!state.exact && Build.VERSION.SDK_INT >= 31) {
            Text(stringResource(R.string.event_inexact), style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = {
                open(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.fromParts("package", context.packageName, null)))
            }) { Text(stringResource(R.string.event_exact)) }
        }
        if (settingsError) Text(stringResource(R.string.event_settings_error), color = MaterialTheme.colorScheme.error)
    }
}

@Composable
internal fun DayNoticeAccess(model: TasksModel, state: WorkState) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("today_summary", 0) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { model.calendar.refresh() }
    LaunchedEffect(state.tasks, state.habits, state.history) {
        if (state.tasks == null || !prefs.getBoolean("enabled", true)) return@LaunchedEffect
        if (Build.VERSION.SDK_INT >= 33 && !prefs.getBoolean("asked", false) &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            prefs.edit().putBoolean("asked", true).apply()
            request.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else model.calendar.refresh()
    }
}

@Composable
internal fun DayNoticeToggle(model: TasksModel) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("today_summary", 0) }
    var enabled by remember { mutableStateOf(prefs.getBoolean("enabled", true)) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { model.calendar.refresh() }
    FilterChip(enabled, {
        enabled = !enabled
        prefs.edit().putBoolean("enabled", enabled).apply()
        if (enabled && Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            request.launch(Manifest.permission.POST_NOTIFICATIONS)
        else model.calendar.refresh()
    }, { Text("اعلان روز") })
}

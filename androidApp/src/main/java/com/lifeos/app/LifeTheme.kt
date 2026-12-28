package com.lifeos.app

import android.content.Context
import android.view.Window
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// Vazirmatn 33.003, SIL OFL 1.1. License is packaged in res/raw/vazirmatn_ofl.txt.
private val vazir = FontFamily(
    Font(R.font.vazirmatn_regular),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
)

private fun style(size: Int, height: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = vazir, fontWeight = weight, fontSize = size.sp, lineHeight = height.sp, letterSpacing = 0.sp)

private val type = Typography(
    displayLarge = style(56, 74, FontWeight.ExtraBold),
    displayMedium = style(46, 62, FontWeight.ExtraBold),
    displaySmall = style(36, 50, FontWeight.Bold),
    headlineLarge = style(32, 46, FontWeight.ExtraBold),
    headlineMedium = style(28, 41, FontWeight.ExtraBold),
    headlineSmall = style(23, 35, FontWeight.Bold),
    titleLarge = style(21, 32, FontWeight.Bold),
    titleMedium = style(17, 27, FontWeight.SemiBold),
    titleSmall = style(15, 24, FontWeight.SemiBold),
    bodyLarge = style(16, 26), bodyMedium = style(14, 23), bodySmall = style(13, 21),
    labelLarge = style(15, 23, FontWeight.SemiBold),
    labelMedium = style(13, 21, FontWeight.Medium),
    labelSmall = style(12, 18, FontWeight.Medium),
)

// Digital approximation of the warm Cloud Dancer white.
internal val Cloud = Color(0xFFF0EEE9)
private val day = lightColorScheme(
    primary = Color(0xFF00665F), onPrimary = Color.White,
    primaryContainer = Color(0xFFBDEEE2), onPrimaryContainer = Color(0xFF003E3B),
    secondary = Color(0xFF495A87), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE6FA), onSecondaryContainer = Color(0xFF1A3157),
    tertiary = Color(0xFF6D5091), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEFE3FA), onTertiaryContainer = Color(0xFF432364),
    error = Color(0xFFAB324B), onError = Color.White,
    background = Cloud, onBackground = Color(0xFF122F39),
    surface = Color(0xFFFAFCFB), onSurface = Color(0xFF122F39),
    surfaceVariant = Color(0xFFE0ECEB), onSurfaceVariant = Color(0xFF405761),
    surfaceDim = Color(0xFFD7E1DF), surfaceBright = Color.White,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF6FAF9),
    surfaceContainer = Color(0xFFEAF2F2), surfaceContainerHigh = Color(0xFFE4EFEF),
    surfaceContainerHighest = Color(0xFFDFE9E9),
    outline = Color(0xFF657F85), outlineVariant = Color(0xFFCBDCDA),
)
private val night = darkColorScheme(
    primary = Color(0xFF8DE7D2), onPrimary = Color(0xFF043930),
    primaryContainer = Color(0xFF164D4D), onPrimaryContainer = Color(0xFFBFF8E9),
    secondary = Color(0xFFB5CBFF), onSecondary = Color(0xFF142B4D),
    secondaryContainer = Color(0xFF293D60), onSecondaryContainer = Color(0xFFE2EBFF),
    tertiary = Color(0xFFD4BAFF), onTertiary = Color(0xFF3A2159),
    tertiaryContainer = Color(0xFF47345F), onTertiaryContainer = Color(0xFFF3E9FF),
    error = Color(0xFFFFA7B4), onError = Color(0xFF510F22),
    background = Color(0xFF0B1423), onBackground = Color(0xFFF1F6FB),
    surface = Color(0xFF162636), onSurface = Color(0xFFF1F6FB),
    surfaceVariant = Color(0xFF263C4D), onSurfaceVariant = Color(0xFFBFD0DD),
    surfaceDim = Color(0xFF0D1826), surfaceBright = Color(0xFF2B4051),
    surfaceContainerLowest = Color(0xFF081421), surfaceContainerLow = Color(0xFF132434),
    surfaceContainer = Color(0xFF182B3C), surfaceContainerHigh = Color(0xFF203646),
    surfaceContainerHighest = Color(0xFF293F50),
    outline = Color(0xFF94AAB7), outlineVariant = Color(0xFF394F60),
)

internal enum class Appearance(val title: String) { SYSTEM("سیستم"), LIGHT("روشن"), DARK("تاریک") }
internal class Look(val mode: Appearance, val dark: Boolean, val select: (Appearance) -> Unit)
internal val LocalLook = staticCompositionLocalOf<Look> { error("Missing LifeTheme") }

@Composable
internal fun LifeTheme(window: Window, content: @Composable () -> Unit) {
    val app = LocalContext.current.applicationContext
    val prefs = remember { app.getSharedPreferences("home_layout", Context.MODE_PRIVATE) }
    var mode by remember {
        mutableStateOf(Appearance.entries.find { it.name == prefs.getString("appearance", null) } ?: Appearance.SYSTEM)
    }
    val dark = when (mode) {
        Appearance.SYSTEM -> isSystemInDarkTheme()
        Appearance.LIGHT -> false
        Appearance.DARK -> true
    }
    val look = remember(mode, dark) {
        Look(mode, dark) {
            mode = it
            prefs.edit().putString("appearance", it.name).apply()
        }
    }
    SideEffect {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    MaterialTheme(colorScheme = if (dark) night else day, typography = type,
        shapes = Shapes(extraSmall = RoundedCornerShape(10.dp), small = RoundedCornerShape(14.dp),
            medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(25.dp), extraLarge = RoundedCornerShape(32.dp))) {
        CompositionLocalProvider(LocalLook provides look, LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Box(Modifier.fillMaxSize().sky(dark)) { content() }
        }
    }
}

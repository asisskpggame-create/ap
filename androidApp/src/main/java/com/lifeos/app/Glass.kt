package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp

/** The same soft field sits behind every page. Nothing is captured from the window. */
internal fun Modifier.sky(dark: Boolean) = drawWithCache {
    val w = size.width
    val h = size.height
    val floor = Brush.verticalGradient(if (dark) listOf(Color(0xFF0A1624), Color(0xFF0C1427), Color(0xFF0D1F2C))
        else listOf(Cloud, Color(0xFFE5F1F0), Color(0xFFEEF1F7)))
    fun light(x: Float, y: Float, radius: Float, day: Long, night: Long): Brush {
        val tint = Color(if (dark) night else day)
        return Brush.radialGradient(listOf(tint, tint.copy(alpha = 0f)), Offset(w*x, h*y), radius * size.minDimension)
    }
    val lights = listOf(
        light(.95f, .04f, .93f, 0xFFACE9D9, 0xFF164849),
        light(.03f, .22f, .72f, 0xFFC1D6F6, 0xFF293762),
        light(1.06f, .59f, .78f, 0xFFDAD1F7, 0xFF30294E),
        light(-.06f, .79f, .81f, 0xFFAADFD6, 0xFF11494C),
        light(.85f, 1.05f, .78f, 0xFFF8DFCA, 0xFF2C3048),
    )
    onDrawBehind {
        drawRect(floor)
        lights.forEach { drawRect(it) }
    }
}

/** Gradient rim, inner glints and a translucent body. The content itself is always at full opacity. */
@Composable
internal fun Modifier.glass(radius: Int = 24, raised: Boolean = false, tinted: Boolean = false): Modifier {
    val dark = LocalLook.current.dark
    val shape = RoundedCornerShape(radius.dp)
    val edge = if (dark) .40f else .96f
    val white = Color.White
    val body = if (dark) Color(0xFF142635) else Color(0xFFFDFEFA)
    val fill = when {
        tinted -> .055f
        raised -> if (dark) .77f else .67f
        else -> if (dark) .65f else .56f
    }
    val rim = Brush.linearGradient(listOf(white.copy(edge), white.copy(edge * .28f),
        white.copy(edge * .1f), white.copy(edge * .66f)))
    return this.then(if (raised) Modifier.shadow(10.dp, shape, clip = false,
        ambientColor = Color(0x47202848), spotColor = Color(0x4A1B394F)) else Modifier)
        .clip(shape)
        .background(if (tinted) white.copy(fill) else body.copy(fill))
        .background(Brush.linearGradient(listOf(white.copy(if (tinted) .045f else if (dark) .075f else .24f),
            white.copy(0f), Color(0x0B8AC4E5))))
        .drawWithCache {
            val band = (6.dp.toPx() / size.height.coerceAtLeast(1f)).coerceAtMost(.32f)
            val strength = if (tinted || dark) .16f else .54f
            val bevel = Brush.verticalGradient(
                0f to white.copy(strength),
                band to white.copy(0f),
                1f - band to white.copy(0f),
                1f to white.copy(strength * .52f),
            )
            onDrawBehind { drawRect(bevel) }
        }
        .border(1.dp, rim, shape)
}

@Composable
internal fun GlassCard(modifier: Modifier = Modifier, radius: Int = 24, content: @Composable () -> Unit) {
    Surface(modifier.glass(radius), color = Color.Transparent, contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(radius.dp), content = content)
}

@Composable
internal fun AppearanceSwitch(modifier: Modifier = Modifier) {
    val look = LocalLook.current
    Row(modifier.glass(30).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Appearance.entries.forEach { mode ->
            val active = look.mode == mode
            Surface(onClick = { look.select(mode) }, shape = RoundedCornerShape(30.dp),
                modifier = Modifier.weight(1f), color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface) {
                Box(Modifier.heightIn(min = 44.dp).padding(horizontal = 4.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text(mode.title, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

package com.lifeos.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlin.math.roundToInt
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal enum class Page { HOME, CALENDAR, TASKS, TOPICS, HABITS, SECURITY, VAULT, JOURNAL, BOARD }

internal enum class Glyph(val path: String) {
    HOME("M3 10 L12 3 L21 10 V21 H15 V14 H9 V21 H3 Z"),
    DATE("M3 5 H21 V21 H3 Z M3 10 H21 M8 3 V7 M16 3 V7 M8 14 H10 M14 14 H16 M8 17 H10"),
    TASK("M20 11 V20 H4 V4 H15 M8 11 L12 15 L21 5"),
    NOTE("M5 3 H19 V16 L14 21 H5 Z M14 21 V16 H19 M9 8 H15 M9 12 H13"),
    HABIT("M12 3 A9 9 0 1 0 21 12 M12 7 A5 5 0 1 0 17 12 M12 12 L20 4 M16 8 V4 L19 1 V5 H23 L20 8 Z"),
    LOCK("M5 10 H19 V21 H5 Z M8 10 V7 A4 4 0 0 1 16 7 V10 M12 14 V17"),
    SEARCH("M17 10 A7 7 0 1 1 3 10 A7 7 0 1 1 17 10 M15 15 L21 21"),
    OPTIONS("M3 7 H8 M12 7 H21 M8 5 H12 V9 H8 Z M3 17 H13 M17 17 H21 M13 15 H17 V19 H13 Z"),
    SUN("M17 12 A5 5 0 1 1 7 12 A5 5 0 1 1 17 12 M12 2 V4 M12 20 V22 M2 12 H4 M20 12 H22 M5 5 L6 6 M18 18 L19 19 M5 19 L6 18 M18 6 L19 5"),
    MOON("M21 15 A10 10 0 0 1 9 3 A9.5 9.5 0 1 0 21 15 Z"),
    PLUS("M12 5 V19 M5 12 H19"),
    BOARD("M3 4 H8 V20 H3 Z M11 4 H16 V15 H11 Z M19 4 H21 V11 H19 Z"),
}

@Composable
internal fun Mark(glyph: Glyph, color: Color = LocalContentColor.current, size: Int = 22) {
    val path = remember(glyph) { PathParser().parsePathString(glyph.path).toPath() }
    Canvas(Modifier.size(size.dp)) {
        scale(this.size.width / 24f, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            drawPath(path, color, style = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

private val sections = listOf(
    Triple(Page.HOME, Glyph.HOME, "خانه"),
    Triple(Page.CALENDAR, Glyph.DATE, "تقویم"),
    Triple(Page.TASKS, Glyph.TASK, "کارها"),
    Triple(Page.TOPICS, Glyph.NOTE, "تاپیک‌ها"),
    Triple(Page.HABITS, Glyph.HABIT, "عادت‌ها"),
)

@Composable
internal fun WorkspaceNavigation(current: Page, navigate: (Page) -> Unit) {
    val index = sections.indexOfFirst { it.first == current }
    val haptic = LocalHapticFeedback.current
    val onSelect by rememberUpdatedState(navigate)
    var drag by remember { mutableStateOf<Float?>(null) }
    val position = animateFloatAsState(drag ?: index.coerceAtLeast(0).toFloat(),
        spring(dampingRatio = .79f, stiffness = if (drag == null) 420f else 1250f), label = "dock position")
    val ink = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center) {
        BoxWithConstraints(Modifier.widthIn(max = 600.dp).fillMaxWidth().glass(40, raised = true).padding(5.dp)) {
            val width = maxWidth / sections.size
            if (index >= 0 || drag != null) {
                Box(Modifier.align(androidx.compose.ui.AbsoluteAlignment.CenterLeft).width(width).matchDockHeight().graphicsLayer {
                    val value = position.value
                    translationX = (sections.lastIndex - value) * size.width
                    val distance = if (drag != null) 1f else kotlin.math.abs(value - index).coerceAtMost(1f)
                    scaleX = 1f + .11f * distance
                    scaleY = 1f - .06f * distance
                }.background(ink.primary.copy(alpha = .14f), androidx.compose.foundation.shape.CircleShape))
            }
            Row(Modifier.fillMaxWidth().selectableGroup().pointerInput(Unit) {
                fun move(x: Float) {
                    // The first page is on the right. Clamp touches past the ends of the capsule.
                    val target = ((1f - x / size.width.coerceAtLeast(1)) * sections.size - .5f)
                        .coerceIn(0f, sections.lastIndex.toFloat())
                    if (drag?.roundToInt() != target.roundToInt()) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    drag = target
                }
                detectHorizontalDragGestures(
                    onDragStart = { move(it.x) },
                    onHorizontalDrag = { change, _ -> move(change.position.x) },
                    onDragCancel = { drag = null },
                    onDragEnd = {
                        val release = drag
                        drag = null
                        if (release != null) onSelect(sections[release.roundToInt()].first)
                    },
                )
            }) {
                sections.forEach { (page, icon, title) ->
                    val selected = current == page
                    val tint = if (selected) ink.primary else ink.onSurfaceVariant
                    Column(Modifier.weight(1f).matchDockHeight().selectable(selected, role = Role.Tab,
                        interactionSource = remember { MutableInteractionSource() }, indication = null,
                        onClick = { navigate(page) }), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        Mark(icon, tint, if (selected) 23 else 21)
                        Text(title, color = tint, style = MaterialTheme.typography.labelSmall, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
        }
    }
}

private fun Modifier.matchDockHeight() = height(58.dp)

package com.lifeos.app

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import kotlinx.coroutines.isActive

/** Coordinates stay in the root's physical pixels, including in RTL and during auto-scroll. */
internal class WorkspaceDrag {
    private val handles = mutableMapOf<String, LayoutCoordinates>()
    private val rows = mutableMapOf<String, LayoutCoordinates>()
    private val lanes = mutableMapOf<String, LayoutCoordinates>()
    var host: LayoutCoordinates? = null
    var moving by mutableStateOf<String?>(null)
        private set
    var position by mutableStateOf(Offset.Zero, neverEqualPolicy())
        private set

    private fun LayoutCoordinates.rect() = Rect(positionInRoot(), size.toSize())
    private fun Map<String, LayoutCoordinates>.hit(p: Offset) =
        entries.firstOrNull { it.value.isAttached && it.value.rect().contains(p) }?.key

    fun handleAt(p: Offset) = handles.hit(p)
    fun lane(): String? {
        val viewport = host?.takeIf { it.isAttached } ?: return null
        if (moving == null || !viewport.rect().contains(position)) return null
        return lanes.hit(position)
    }

    fun insertBefore(ids: List<String>): String? {
        return ids.firstOrNull { id ->
            val row = rows[id]
            id != moving && row != null && row.isAttached && row.rect().center.y > position.y
        }
    }

    fun update(id: String?, point: Offset) {
        position = point
        moving = id
    }
    // Re-evaluate targets under a stationary finger after the viewport scrolls.
    fun scrolled() { position = position.copy() }

    @Composable
    private fun track(key: String, registry: MutableMap<String, LayoutCoordinates>): Modifier {
        DisposableEffect(key, registry) { onDispose { registry.remove(key) } }
        return Modifier.onGloballyPositioned { registry[key] = it }
    }

    @Composable fun row(id: String) = track(id, rows)
    @Composable fun column(id: String) = track(id, lanes)

    @Composable
    fun Handle(id: String) {
        val description = stringResource(R.string.drag_item)
        Text("⠿", track(id, handles).semantics { contentDescription = description }
            .width(40.dp).padding(vertical = 10.dp), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
    }
}

/** Own the gesture above the lazy list so scrolling the source row off-screen cannot cancel a drop. */
@Composable
internal fun DragHost(
    drag: WorkspaceDrag,
    modifier: Modifier,
    label: (String) -> String,
    scroll: suspend (Float, Float) -> Unit,
    drop: (String) -> Unit,
    content: @Composable () -> Unit,
) {
    val currentDrop by rememberUpdatedState(drop)
    val currentScroll by rememberUpdatedState(scroll)
    val edge = with(LocalDensity.current) { 44.dp.toPx() }
    LaunchedEffect(drag.moving) {
        if (drag.moving == null) return@LaunchedEffect
        fun speed(x: Float, max: Int) = when {
            x < edge -> -edge / 7
            x > max - edge -> edge / 7
            else -> 0f
        }
        while (isActive) {
            withFrameNanos { }
            val host = drag.host?.takeIf { it.isAttached } ?: break
            val p = drag.position - host.positionInRoot()
            val dx = speed(p.x, host.size.width)
            val dy = speed(p.y, host.size.height)
            if (dx != 0f || dy != 0f) {
                currentScroll(dx, dy)
                drag.scrolled()
            }
        }
    }
    Box(modifier.onGloballyPositioned { drag.host = it }.pointerInput(drag) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val origin = drag.host?.takeIf { it.isAttached }?.positionInRoot() ?: return@awaitEachGesture
            val id = drag.handleAt(origin + down.position) ?: return@awaitEachGesture
            down.consume()
            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (event.changes.size != 1 || change.isConsumed) break
                    val p = change.position
                    change.consume()
                    if (drag.moving == null && (p - down.position).getDistance() < viewConfiguration.touchSlop) {
                        if (!change.pressed) break
                        continue
                    }
                    drag.update(id, origin + p)
                    if (!change.pressed) {
                        if (p.x in 0f..size.width.toFloat() && p.y in 0f..size.height.toFloat()) currentDrop(id)
                        break
                    }
                }
            } finally {
                drag.update(null, Offset.Zero)
            }
        }
    }) {
        content()
        drag.moving?.let { id ->
            Surface(Modifier.align(AbsoluteAlignment.TopLeft).absoluteOffset {
                val p = drag.position - (drag.host?.takeIf { it.isAttached }?.positionInRoot() ?: Offset.Zero)
                IntOffset((p.x.toInt() - 90.dp.roundToPx()).coerceIn(0, (drag.host?.size?.width ?: 0)
                    .minus(180.dp.roundToPx()).coerceAtLeast(0)), p.y.toInt() - 54.dp.roundToPx())
            }.width(180.dp), shape = MaterialTheme.shapes.medium, shadowElevation = 5.dp,
                color = MaterialTheme.colorScheme.primary) {
                Text(label(id), Modifier.padding(12.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

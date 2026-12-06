package com.gymday.ui.planner

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.gymday.ui.theme.NeonLime
import kotlinx.coroutines.delay

/**
 * Describes the vertical scroll container that hosts reorderable lists, so a drag near its
 * top/bottom edge can auto-scroll it. viewTop/viewBottom are window coordinates of the viewport.
 */
class ReorderScrollHost(val scroll: ScrollState) {
    var viewTop by mutableFloatStateOf(0f)
    var viewBottom by mutableFloatStateOf(Float.MAX_VALUE)
}

val LocalReorderScroll = staticCompositionLocalOf<ReorderScrollHost?> { null }

/**
 * A non-lazy column whose children can be reordered with long-press + drag.
 *
 * - Long-press inside the grab zone starts a drag (haptic tick).
 * - The dragged child follows the finger; an outlined slot shows where it will land.
 * - Dragging near the edge of the host scroll container auto-scrolls it.
 * - Releasing calls [onReorder] once with the new order (only if it changed).
 * - A short tap inside the grab zone calls [onTap].
 * - Touches in the last [endExclusion] of the width (action buttons) and below [grabHeight]
 *   are ignored, so Edit/Delete buttons never start a drag.
 */
@Composable
fun <T> ReorderableColumn(
    items: List<T>,
    itemKey: (T) -> Long,
    onReorder: (List<T>) -> Unit,
    modifier: Modifier = Modifier,
    spacing: Dp = 0.dp,
    grabHeight: Dp? = null,
    endExclusion: Dp = 0.dp,
    placeholderRadius: Dp = 16.dp,
    onTap: ((T) -> Unit)? = null,
    content: @Composable (item: T, isDragging: Boolean) -> Unit
) {
    val host = LocalReorderScroll.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val spacingPx = with(density) { spacing.toPx() }
    val edgePx = with(density) { 72.dp.toPx() }
    val speedPx = with(density) { 16.dp.toPx() }
    val onReorderState by rememberUpdatedState(onReorder)
    val onTapState by rememberUpdatedState(onTap)

    var local by remember { mutableStateOf(items) }
    var draggingKey by remember { mutableStateOf<Long?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    var listTop by remember { mutableFloatStateOf(0f) }
    var startKeys by remember { mutableStateOf<List<Long>>(emptyList()) }
    val heights = remember { mutableStateMapOf<Long, Int>() }

    LaunchedEffect(items) { if (draggingKey == null) local = items }

    // Swap the dragged child with its neighbours once its centre crosses theirs.
    fun reconcile() {
        val k = draggingKey ?: return
        val list = local.toMutableList()
        var idx = list.indexOfFirst { itemKey(it) == k }
        if (idx < 0) return
        val h = (heights[k] ?: 0).toFloat()
        var moved = false
        while (idx < list.lastIndex) {
            val nh = (heights[itemKey(list[idx + 1])] ?: 0).toFloat()
            if (offset > h / 2f + spacingPx + nh / 2f) {
                list.add(idx + 1, list.removeAt(idx))
                offset -= nh + spacingPx
                idx++
                moved = true
            } else break
        }
        while (idx > 0) {
            val ph = (heights[itemKey(list[idx - 1])] ?: 0).toFloat()
            if (offset < -(h / 2f + spacingPx + ph / 2f)) {
                list.add(idx - 1, list.removeAt(idx))
                offset += ph + spacingPx
                idx--
                moved = true
            } else break
        }
        if (moved) local = list
    }

    fun finishDrag() {
        if (draggingKey == null) return
        draggingKey = null
        offset = 0f
        val order = local
        if (order.map(itemKey) != startKeys) onReorderState(order)
    }

    // Auto-scroll the host while a drag is held near its top or bottom edge.
    LaunchedEffect(draggingKey) {
        if (draggingKey == null || host == null) return@LaunchedEffect
        while (true) {
            val k = draggingKey ?: break
            val idx = local.indexOfFirst { itemKey(it) == k }
            if (idx >= 0) {
                var top = listTop + offset
                for (i in 0 until idx) top += (heights[itemKey(local[i])] ?: 0) + spacingPx
                val bottom = top + (heights[k] ?: 0)
                val delta = when {
                    top < host.viewTop + edgePx -> -speedPx
                    bottom > host.viewBottom - edgePx -> speedPx
                    else -> 0f
                }
                if (delta != 0f) {
                    val used = host.scroll.scrollBy(delta)
                    offset += used
                    reconcile()
                }
            }
            delay(16)
        }
    }

    Column(
        modifier.onGloballyPositioned { listTop = it.positionInWindow().y },
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        local.forEach { item ->
            val k = itemKey(item)
            key(k) {
                val isDragging = draggingKey == k
                var originY by remember { mutableFloatStateOf(0f) }
                val slotShape = RoundedCornerShape(placeholderRadius)
                Box(
                    Modifier.fillMaxWidth()
                        .zIndex(if (isDragging) 1f else 0f)
                        .onSizeChanged { heights[k] = it.height }
                        .onGloballyPositioned { originY = it.positionInWindow().y }
                        .pointerInput(k) {
                            val endPx = endExclusion.toPx()
                            val grabPx = grabHeight?.toPx()
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val inZone = down.position.x < size.width - endPx &&
                                    (grabPx == null || down.position.y < grabPx)
                                if (!inZone) return@awaitEachGesture
                                val press = awaitLongPressOrCancellation(down.id)
                                if (press == null) {
                                    val change = currentEvent.changes.firstOrNull { it.id == down.id }
                                    if (change != null && !change.pressed) {
                                        local.firstOrNull { itemKey(it) == k }?.let { onTapState?.invoke(it) }
                                    }
                                    return@awaitEachGesture
                                }
                                draggingKey = k
                                offset = 0f
                                startKeys = local.map(itemKey)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                // Track the finger in window coordinates so auto-scroll and
                                // row swaps (which move this node) never distort the delta.
                                var lastY = originY + press.position.y
                                try {
                                    drag(press.id) { change ->
                                        val y = originY + change.position.y
                                        offset += y - lastY
                                        lastY = y
                                        change.consume()
                                        reconcile()
                                    }
                                } finally {
                                    finishDrag()
                                }
                            }
                        }
                ) {
                    if (isDragging) {
                        // Outlined slot = where the item will be dropped.
                        Box(
                            Modifier.matchParentSize().clip(slotShape)
                                .background(NeonLime.copy(alpha = 0.10f))
                                .border(1.5.dp, NeonLime.copy(alpha = 0.65f), slotShape)
                        )
                    }
                    Box(
                        Modifier.graphicsLayer {
                            translationY = if (isDragging) offset else 0f
                            val s = if (isDragging) 1.02f else 1f
                            scaleX = s
                            scaleY = s
                        }
                    ) { content(item, isDragging) }
                }
            }
        }
    }
}

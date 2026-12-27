package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex

/**
 * Hold a cell of a grid and carry it to another place. The cell follows the finger; the others make room as its middle
 * reaches theirs, and near the ends the grid scrolls along.
 */
class Reorder(internal val grid: LazyGridState, private val touch: HapticFeedback) {
    var held by mutableStateOf<String?>(null); private set
    private var from = Offset.Zero // where the cell was when it was lifted
    private var pull by mutableStateOf(Offset.Zero)
    internal var can: (String) -> Boolean = { true }
    internal var onStep: (String, String) -> Unit = { _, _ -> }
    internal var onDrop: () -> Unit = {}

    private fun cell(key: Any?): LazyGridItemInfo? = grid.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }
    private fun LazyGridItemInfo.at() = Offset(offset.x.toFloat(), offset.y.toFloat())

    internal fun lift(key: String) {
        val it = cell(key) ?: return
        from = it.at()
        pull = Offset.Zero
        held = key
        touch.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    internal fun carry(by: Offset) {
        if (held == null) return
        pull += by
        step()
    }

    internal fun drop() {
        if (held == null) return
        held = null
        onDrop()
    }

    /** How far the held cell is drawn from its own place. */
    internal fun shift(): Offset = cell(held)?.let { from + pull - it.at() } ?: Offset.Zero

    private fun step() {
        val key = held ?: return
        val me = cell(key) ?: return
        val x = from.x + pull.x + me.size.width / 2
        val y = from.y + pull.y + me.size.height / 2
        val over = grid.layoutInfo.visibleItemsInfo.firstOrNull {
            val name = it.key as? String ?: return@firstOrNull false
            name != key && can(name) && x >= it.offset.x && x < it.offset.x + it.size.width && y >= it.offset.y && y < it.offset.y + it.size.height
        } ?: return
        // the grid holds on to its first visible cell; when that one moves, the page must not go with it
        val first = grid.firstVisibleItemIndex
        if (over.index == first || me.index == first) grid.requestScrollToItem(first, grid.firstVisibleItemScrollOffset)
        onStep(key, over.key as String)
        touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }

    internal suspend fun scrollAlong(edge: Float) {
        while (held != null) {
            withFrameNanos { }
            val me = cell(held) ?: continue
            val top = from.y + pull.y - grid.layoutInfo.viewportStartOffset
            val end = grid.layoutInfo.viewportSize.height - (top + me.size.height)
            val by = if (top < edge && pull.y < 0) -(edge - top) / 9 else if (end < edge * 1.6f && pull.y > 0) (edge * 1.6f - end) / 9 else 0f
            if (by != 0f && grid.scrollBy(by.coerceIn(-26f, 26f)) != 0f) step()
        }
    }
}

@Composable
fun rememberReorder(grid: LazyGridState, can: (String) -> Boolean, onStep: (String, String) -> Unit, onDrop: () -> Unit): Reorder {
    val touch = LocalHapticFeedback.current
    val r = remember(grid) { Reorder(grid, touch) }
    val may by rememberUpdatedState(can)
    val step by rememberUpdatedState(onStep)
    val drop by rememberUpdatedState(onDrop)
    r.can = { may(it) }
    r.onStep = { a, b -> step(a, b) }
    r.onDrop = { drop() }
    LaunchedEffect(r.held != null) { if (r.held != null) r.scrollAlong(160f) }
    return r
}

/** Stands outside the tap: draws the held cell where the finger has it. */
fun Modifier.carried(r: Reorder, key: String): Modifier = zIndex(if (r.held == key) 1f else 0f).graphicsLayer {
    if (r.held == key) {
        val at = r.shift()
        translationX = at.x
        translationY = at.y
        scaleX = 1.04f
        scaleY = 1.04f
    }
}

/** Stands inside the tap, so a cell lifted and put back does not open. */
fun Modifier.lifts(r: Reorder, key: String, on: Boolean): Modifier = if (!on) this else pointerInput(key) {
    detectDragGesturesAfterLongPress(onDragStart = { r.lift(key) }, onDragEnd = { r.drop() }, onDragCancel = { r.drop() }) { change, by ->
        change.consume()
        r.carry(by)
    }
}

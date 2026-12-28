package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * A bar from 0 to 1. [value] is read while drawing only, so a moving song redraws this bar and nothing else.
 * Tap or slide sideways; a move up or down is left to the page, so pulling the player down never gets stuck here.
 */
@Composable
fun Slide(label: String, value: () -> Float, onMove: (Float) -> Unit = {}, onDone: (Float) -> Unit, modifier: Modifier = Modifier, fill: Color = Color(0xE6FFFFFF), track: Color = Color(0x38FFFFFF), thick: Dp = 6.dp, knob: Boolean = false, dots: Color? = null) {
    val scope = rememberCoroutineScope()
    val grow = remember { Animatable(0f) }
    var held by remember { mutableFloatStateOf(-1f) }
    val move by rememberUpdatedState(onMove)
    val done by rememberUpdatedState(onDone)
    val path = remember { Path() }
    Spacer(
        modifier.fillMaxWidth().height(32.dp)
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(value().coerceIn(0f, 1f), 0f..1f)
                setProgress { done(it.coerceIn(0f, 1f)); true }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val from = (down.position.x / size.width).coerceIn(0f, 1f)
                    val slop = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                    if (slop == null) {
                        val up = currentEvent.changes.firstOrNull { it.id == down.id }
                        if (up != null && !up.pressed && !up.isConsumed) {
                            move(from)
                            done(from)
                        }
                        return@awaitEachGesture
                    }
                    scope.launch { grow.animateTo(1f, spring(0.6f, 600f)) }
                    held = from
                    move(from)
                    horizontalDrag(slop.id) { change ->
                        held = (from + (change.position.x - down.position.x) / size.width).coerceIn(0f, 1f)
                        move(held)
                        change.consume()
                    }
                    done(held)
                    held = -1f
                    scope.launch { grow.animateTo(0f, spring(0.7f, 600f)) }
                }
            }
            .drawBehind {
                val h = thick.toPx() * (1f + 0.6f * grow.value)
                val top = (size.height - h) / 2
                val r = CornerRadius(h / 2)
                val at = if (held >= 0f) held else value().coerceIn(0f, 1f)
                if (dots != null) { // Dot: a row of dots, the head is the style's one red dot
                    val y = size.height / 2
                    val step = 8.dp.toPx()
                    val end = size.width * at
                    var x = 2.dp.toPx()
                    while (x <= size.width - 1.dp.toPx()) {
                        drawCircle(if (x <= end) fill else track, 2.dp.toPx(), Offset(x, y))
                        x += step
                    }
                    drawCircle(dots, 6.dp.toPx() * (1f + 0.3f * grow.value), Offset(end, y))
                    return@drawBehind
                }
                drawRoundRect(track, Offset(0f, top), Size(size.width, h), r)
                path.rewind()
                path.addRoundRect(RoundRect(0f, top, size.width, top + h, r))
                clipPath(path) { drawRect(fill, Offset(0f, top), Size(size.width * at, h)) }
                if (knob) {
                    val s = 14.dp.toPx() * (1f + 0.2f * grow.value)
                    drawRoundRect(fill, Offset(size.width * at - s / 2, (size.height - s) / 2), Size(s, s), CornerRadius(4.dp.toPx()))
                }
            }
    )
}

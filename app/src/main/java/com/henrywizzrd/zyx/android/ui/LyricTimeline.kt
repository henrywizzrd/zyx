package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.EditLine
import com.henrywizzrd.zyx.android.link.LyricTime
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// where the rows stand, in dp
private const val LINE_Y = 40f
private const val LINE_H = 46f
private const val WORD_Y = 98f
private const val WORD_H = 34f
private const val SONG_Y = 148f
private const val SONG_H = 56f
private const val GRIP = 18f
private const val SHORTEST = 0.3 // seconds a line is at least long

enum class Pull { Scrub, Move, From, To, Word }

/** What a finger is doing to the picked line; read only while drawing. */
private class Held {
    val from = mutableDoubleStateOf(0.0) // how far its start and its end have been dragged, in seconds
    val to = mutableDoubleStateOf(0.0)
    val word = mutableDoubleStateOf(0.0)
    var which by mutableIntStateOf(-1)
    fun clear() {
        from.doubleValue = 0.0
        to.doubleValue = 0.0
        word.doubleValue = 0.0
        which = -1
    }
}

/**
 * The time line of Edit lyrics (ZYX Lab: src/components/lyrics/Timeline.tsx), laid out like a video editor's: the playhead
 * stands still in the middle and the song runs under it. Three rows: the lines, their words, the song itself. Drag to go
 * through the song, pinch to zoom, tap a line to pick it; a picked line can be moved, made longer or shorter by its two
 * grips, and its words moved one by one. All of it is one drawing, so a moving finger or song lays nothing out again.
 */
@Composable
fun LyricTimeline(clock: SongClock, lines: () -> List<EditLine>, sel: Int, locked: Boolean, onPick: (Int) -> Unit, onPull: (Pull, Double, Double, Int) -> Unit) {
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val measure = rememberTextMeasurer(0)
    val texts = remember(c) { HashMap<String, TextLayoutResult>() }
    fun text(s: String, size: TextUnit, color: Color): TextLayoutResult {
        if (texts.size > 700) texts.clear()
        return texts.getOrPut("$size/${color.value}/$s") { measure.measure(s, TextStyle(color = color, fontSize = size, fontWeight = FontWeight.SemiBold), maxLines = 1, softWrap = false) }
    }
    var zoom by remember { mutableFloatStateOf(88f) } // dp to a second
    val held = remember { Held() }
    val pickNow by rememberUpdatedState(onPick)
    val pullNow by rememberUpdatedState(onPull)
    val selNow by rememberUpdatedState(sel)
    val linesNow by rememberUpdatedState(lines)
    Spacer(
        Modifier.fillMaxWidth().height(220.dp).background(if (c.dark) Color.Black.copy(alpha = 0.42f) else Color.Black.copy(alpha = 0.06f)).clipToBounds()
            .semantics { contentDescription = say("Dòng thời gian", "Time line") }
            .pointerInput(locked, clock) {
                if (locked) return@pointerInput
                val far = 5.dp.toPx()
                awaitEachGesture {
                    val first = awaitFirstDown()
                    val rolling = clock.roll?.isActive == true
                    clock.roll?.cancel()
                    clock.roll = null
                    val k = { zoom * density }
                    val p0 = clock.pos.doubleValue
                    val at = selNow
                    val all = linesNow()
                    val one = all.getOrNull(at)
                    val lo = all.getOrNull(at - 1)?.end ?: 0.0
                    val hi = all.getOrNull(at + 1)?.t ?: clock.duration
                    val x0 = first.position.x
                    val y = first.position.y / density
                    fun px(t: Double) = size.width / 2f + ((t - p0) * k()).toFloat()
                    var kind = Pull.Scrub
                    if (one != null) {
                        if (y > LINE_Y - 10 && y < WORD_Y - 4) {
                            val a = px(one.t)
                            val b = px(one.end)
                            if (x0 > a - (GRIP + 10) * density && x0 < a + 8 * density) kind = Pull.From
                            else if (x0 < b + (GRIP + 10) * density && x0 > b - 8 * density) kind = Pull.To
                            else if (x0 in a..b) kind = Pull.Move
                        } else if (y >= WORD_Y - 4 && y < WORD_Y + WORD_H + 10) {
                            val i = one.w.indices.lastOrNull { x0 >= px(one.w[it]) - 3 * density }
                            if (i != null && x0 < px(one.w.getOrNull(i + 1) ?: one.end)) {
                                kind = Pull.Word
                                held.which = i
                            }
                        }
                    }
                    var moved = false
                    var pinched = false
                    var wide = 0f
                    var zoom0 = zoom
                    val speed = VelocityTracker()
                    speed.addPointerInputChange(first)
                    while (true) {
                        val e = awaitPointerEvent()
                        val down = e.changes.filter { it.pressed }
                        if (down.isEmpty()) {
                            e.changes.forEach { it.consume() }
                            break
                        }
                        if (down.size >= 2) {
                            val d = abs(down[0].position.x - down[1].position.x).coerceAtLeast(abs(down[0].position.y - down[1].position.y))
                            if (wide == 0f) {
                                wide = d.coerceAtLeast(1f)
                                zoom0 = zoom
                                held.clear()
                            }
                            pinched = true
                            zoom = (zoom0 * d / wide).coerceIn(24f, 180f)
                            down.forEach { it.consume() }
                            continue
                        }
                        val f = down[0]
                        if (pinched) { f.consume(); continue }
                        speed.addPointerInputChange(f)
                        val dx = f.position.x - x0
                        if (!moved && abs(dx) > far) {
                            moved = true
                            clock.held = true
                            clock.play(false)
                        }
                        if (!moved) continue
                        f.consume()
                        val d = dx / k().toDouble()
                        if (kind == Pull.Scrub || one == null) clock.pos.doubleValue = (p0 - d).coerceIn(0.0, clock.duration)
                        else when (kind) {
                            Pull.Move -> d.coerceIn(min(0.0, lo - one.t), max(0.0, hi - one.end)).let { held.from.doubleValue = it; held.to.doubleValue = it }
                            Pull.From -> held.from.doubleValue = max(lo - one.t, min(one.end - SHORTEST - one.t, d))
                            Pull.To -> held.to.doubleValue = min(hi - one.end, max(one.t + SHORTEST - one.end, d))
                            else -> held.which.let { i -> held.word.doubleValue = max((if (i > 0) one.w[i - 1] + 0.06 else lo) - one.w[i], min((one.w.getOrNull(i + 1) ?: one.end) - 0.06 - one.w[i], d)) }
                        }
                    }
                    val x = clock.pos.doubleValue
                    when {
                        pinched -> { held.clear(); if (moved || rolling) clock.seek(x) }
                        moved && (kind == Pull.Scrub || one == null) -> {
                            val v = -speed.calculateVelocity().x
                            if (abs(v) < 120 * density) clock.seek(x)
                            else clock.roll = scope.launch {
                                AnimationState(x.toFloat(), v / k()).animateDecay(exponentialDecay(1.1f)) {
                                    val to = value.toDouble().coerceIn(0.0, clock.duration)
                                    clock.pos.doubleValue = to
                                    if (to != value.toDouble()) cancelAnimation()
                                }
                                clock.roll = null
                                clock.seek(clock.pos.doubleValue)
                            }
                        }
                        moved && one != null -> {
                            clock.held = false
                            val i = held.which
                            val (a, b) = if (kind == Pull.Word) one.w[i] + held.word.doubleValue to 0.0 else one.t + held.from.doubleValue to one.end + held.to.doubleValue
                            held.clear()
                            pullNow(kind, a, b, i)
                        }
                        rolling -> clock.seek(x) // a tap on a rolling time line only stops it
                        else -> {
                            held.clear()
                            val t = x + (x0 - size.width / 2f) / k()
                            val near = 6 * density / k()
                            pickNow(if (y > LINE_Y - 8 && y < WORD_Y + WORD_H + 8) linesNow().indexOfFirst { t >= it.t - near && t <= it.end + near } else -1)
                        }
                    }
                }
            }
            .drawBehind {
                val k = zoom * density
                val pos = clock.pos.doubleValue
                val end = clock.duration
                fun px(t: Double) = size.width / 2 + ((t - pos) * k).toFloat()
                val lo = pos - size.width / 2 / k
                val hi = pos + size.width / 2 / k
                // the seconds
                val step = if (zoom > 110) 1 else if (zoom > 40) 2 else 5
                var s = max(0, ((lo - step) / step).toInt() * step)
                while (s <= min(end, hi + step)) {
                    text(clockOf(s.toDouble()), 11.sp, c.soft).let { drawText(it, topLeft = Offset(px(s.toDouble()) - it.size.width / 2f, 8.dp.toPx())) }
                    drawCircle(c.soft.copy(alpha = 0.6f), 1.5.dp.toPx(), Offset(px(s + step / 2.0), 16.5.dp.toPx()))
                    s += step
                }
                song(clock, px(0.0), px(end), c, Now.cover.takeIf { Now.song?.id == clock.song.id }, text(clock.song.title, 12.sp, Color.White))
                // the lines, the picked one last: its grips lie over its neighbours
                val all = lines()
                fun one(l: EditLine, picked: Boolean) {
                    val a = l.t + if (picked) held.from.doubleValue else 0.0
                    val b = l.end + if (picked) held.to.doubleValue else 0.0
                    val r = CornerRadius(9.dp.toPx())
                    val x = px(a)
                    val wide = max(12.dp.toPx(), px(b) - x - 2.dp.toPx())
                    val y = LINE_Y.dp.toPx()
                    val h = LINE_H.dp.toPx()
                    val ink = if (picked) c.onAccent else c.sheet
                    if (picked) {
                        val g = GRIP.dp.toPx()
                        drawRoundRect(c.accent, Offset(x - g, y), Size(wide + 2 * g, h), r)
                        for (gx in floatArrayOf(x - g / 2, x + wide + g / 2)) drawRoundRect(ink, Offset(gx - 1.25.dp.toPx(), y + h / 2 - 8.5.dp.toPx()), Size(2.5.dp.toPx(), 17.dp.toPx()), CornerRadius(1.25.dp.toPx()))
                    } else drawRoundRect(c.text.copy(alpha = 0.86f), Offset(x, y), Size(wide, h), r)
                    val pad = (if (picked) 8 else 10).dp.toPx()
                    // a long line still says what it is when its start is off the screen
                    write(text(l.text, 13.sp, ink), x + pad, y, wide - 2 * pad, h)
                    val words = LyricTime.wordsIn(l.text)
                    val stretch = (b - a) / max(0.01, l.end - l.t)
                    fun at(j: Int): Double = a + ((if (j < l.w.size) l.w[j] else l.end) - l.t) * stretch + if (picked && j == held.which) held.word.doubleValue else 0.0
                    for (j in words.indices) {
                        if (j >= l.w.size) break
                        val wx = px(at(j))
                        val ww = max(8.dp.toPx(), px(at(j + 1)) - wx - 2.dp.toPx())
                        if (wx > size.width || wx + ww < 0) continue
                        drawRoundRect(c.text.copy(alpha = if (picked) 0.36f else 0.16f), Offset(wx, WORD_Y.dp.toPx()), Size(ww, WORD_H.dp.toPx()), CornerRadius(7.dp.toPx()))
                        write(text(words[j], 12.sp, c.text), wx + 4.dp.toPx(), WORD_Y.dp.toPx(), ww - 8.dp.toPx(), WORD_H.dp.toPx())
                    }
                }
                for (i in all.indices) if (i != sel && all[i].end > lo && all[i].t < hi) one(all[i], false)
                all.getOrNull(sel)?.let { one(it, true) }
                drawRoundRect(c.text, Offset(size.width / 2 - 1.dp.toPx(), 30.dp.toPx()), Size(2.dp.toPx(), size.height - 40.dp.toPx()), CornerRadius(1.dp.toPx()))
            },
    )
}

/** Words in the middle of a box, cut at its side. */
private fun DrawScope.write(t: TextLayoutResult, x: Float, y: Float, wide: Float, tall: Float) {
    if (wide > 2) clipRect(x, y, x + wide, y + tall) { drawText(t, topLeft = Offset(x, y + (tall - t.size.height) / 2)) }
}

/** The song: its cover repeated along the line, like the frames of a clip. */
private fun DrawScope.song(clock: SongClock, from: Float, to: Float, c: Colors, cover: androidx.compose.ui.graphics.ImageBitmap?, title: TextLayoutResult) {
    val y = SONG_Y.dp.toPx()
    val h = SONG_H.dp.toPx()
    if (to <= from) return
    // the two ends may lie far off the screen: only what is near is drawn
    val a = max(from, -20.dp.toPx())
    val b = min(to, size.width + 20.dp.toPx())
    if (b <= a) return
    val shape = Path().apply { addRoundRect(RoundRect(a, y, b, y + h, CornerRadius(9.dp.toPx()))) }
    clipPath(shape) {
        drawRect(c.fill, Offset(a, y), Size(b - a, h))
        if (cover != null) {
            val edge = min(cover.width, cover.height)
            val src = IntOffset((cover.width - edge) / 2, (cover.height - edge) / 2)
            var i = ((a - from) / h).toInt()
            while (from + i * h < b) {
                drawImage(cover, src, IntSize(edge, edge), IntOffset((from + i * h).roundToInt(), y.roundToInt()), IntSize(h.roundToInt() + 1, h.roundToInt() + 1), alpha = 0.6f)
                i++
            }
        }
        val x = from + 8.dp.toPx()
        val wide = min(title.size.width.toFloat(), 260.dp.toPx())
        if (x + wide > 0) {
            drawRoundRect(Color.Black.copy(alpha = 0.62f), Offset(x, y + 8.dp.toPx()), Size(wide + 16.dp.toPx(), title.size.height + 6.dp.toPx()), CornerRadius(7.dp.toPx()))
            write(title, x + 8.dp.toPx(), y + 11.dp.toPx(), wide, title.size.height.toFloat())
        }
    }
}

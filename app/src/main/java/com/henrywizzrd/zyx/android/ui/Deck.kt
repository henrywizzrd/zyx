package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.roomSeconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.roundToInt

/** The colours of the tape deck in the Default style (ZYX Lab, src/components/deck/look.ts). */
internal object Deck {
    private fun tone(s: Float, l: Float) = Color.hsl(44f, s, l)
    val sheet = tone(0.18f, 0.125f)
    val ink = tone(0.6f, 0.92f)
    val on = tone(1f, 0.91f)
    val soft = tone(0.26f, 0.64f)
    val screen = tone(0.28f, 0.06f)
    val line = tone(0.84f, 0.64f)
    val grid = Color(0x1AFFFFFF)
    val rail = tone(0.28f, 0.16f)
    val knob = tone(0.45f, 0.84f)
    val dark = tone(0.18f, 0.125f) // on the keys and the knobs
    val tick = tone(0.18f, 0.47f)
    val tickBig = tone(0.4f, 0.75f)
    val needle = Color(0xFFE4572E)
    val tray = tone(0.33f, 0.047f)
    val lip = tone(0.21f, 0.53f)
    val faceOn = listOf(tone(0.28f, 0.705f), tone(0.33f, 0.77f))
    val face = listOf(tone(0.5f, 0.875f), tone(0.34f, 0.752f))
    val lamp = Color(0xFFD9431B)
    val button = tone(0.2f, 0.19f)

    // the tape
    val shell = tone(0.24f, 0.187f)
    val raised = tone(0.23f, 0.276f)
    val metal = tone(0.18f, 0.47f)
    val label = tone(0.53f, 0.866f)
    val stripes = listOf(Color(0xFFD98E32), Color(0xFFB4502F), Color(0xFF3F5A55))
    val print = Color(0xFF26231A)
    val pack = Color(0xFF5A3D22)

    // the sea
    val swells = listOf(Color(0xFF6FA39A), Color(0xFF3F7C77), Color(0xFF2B5F60), Color(0xFF1D494E))
    val deep = Color(0xFF071619)
    val foam = Color(0xFFE3F1E6)
    val phones = Color(0xFFF3D9A0)
}

internal const val PAGE_H = 184f
internal const val FOOT_H = 48f
private const val TOP_H = 44f

/** Draws in points instead of pixels. */
internal fun DrawScope.inDp(draw: DrawScope.(w: Float, h: Float) -> Unit) {
    val w = size.width / density
    val h = size.height / density
    scale(density, density, Offset.Zero) { draw(w, h) }
}

internal fun roomName(size: Float) = when ((size * 4).toInt().coerceIn(0, 3)) {
    0 -> say("Phòng thu", "Studio")
    1 -> say("Phòng", "Room")
    2 -> say("Nhà thờ", "Church")
    else -> say("Thánh đường", "Cathedral")
}

internal fun seconds(v: Float) = (if (v % 1f == 0f) "${v.toInt()}" else "%.1f".format(java.util.Locale.US, v)).let { say("$it giây", "$it s") }
private fun times(v: Float) = "%.2f".format(java.util.Locale.US, v).trimEnd('0').trimEnd('.') + "x"

/**
 * Audio mode as a tape deck (ZYX Lab, src/components/deck/DeckSheet.tsx). From the top: the display with a ruler under it, four
 * press-down keys that change the sound, and four flat buttons. The display shows the page of the key pressed last; all pages
 * are equally high. Concert hall and Underwater are heard alone: the rest is locked while one is on and comes back after.
 */
fun openSound() = Popup.open(round = 36.dp, back = Deck.sheet) {
    var side by remember { mutableStateOf<String?>(null) } // the page of Crossfade or Sleep is up
    var front by remember { mutableStateOf("reverb") } // both on: the one pressed last
    var live by remember { mutableStateOf<Float?>(null) } // what is under the needle while its scale is pulled
    val fadePos = remember { Animatable(Fx.crossfade) }
    val hall = Fx.mode == "hall"
    val sea = Fx.mode == "water"
    val alone = Fx.alone
    val eight = Fx.mode == "8d"
    val epic = Fx.mode == "epic"
    val eqOn = Fx.eq.on && !alone
    val vast = Fx.reverb && !alone && !epic // Epic has a hall of its own
    val page = side ?: when {
        sea -> "sea"
        hall -> "hall"
        vast && eqOn -> front
        vast -> "reverb"
        eqOn -> "eq"
        eight -> "8d"
        epic -> "epic"
        else -> "tape"
    }
    var minutes by remember { mutableIntStateOf(0) }
    LaunchedEffect(Fx.sleepAt) {
        while (true) {
            minutes = if (Fx.sleepAt > 0) ceil((Fx.sleepAt - System.currentTimeMillis()) / 60_000f).toInt().coerceAtLeast(0) else 0
            delay(15_000)
        }
    }
    fun show(s: String?) { live = null; side = s }
    fun press(id: String, on: Boolean, flip: () -> Unit) {
        show(null)
        if (id == "reverb" || id == "eq") front = id
        if (on && page != id) return // only back to its page
        flip()
    }
    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 22.dp)) {
        Box(Modifier.height(48.dp), Alignment.CenterStart) { Words(say("Chế độ âm thanh", "Audio mode"), 20.sp, color = Deck.ink, weight = FontWeight.SemiBold) }
        BoxWithConstraints(Modifier.padding(top = 4.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Deck.screen)) {
            val w = maxWidth.value
            Column {
                Box(Modifier.fillMaxWidth().height((TOP_H + PAGE_H + FOOT_H).dp)) {
                    if (page == "sea") Sea(w, TOP_H + PAGE_H + FOOT_H)
                    Row(Modifier.fillMaxWidth().height(TOP_H.dp).padding(horizontal = 16.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                        val title = when (page) {
                            "fade" -> "Crossfade"
                            "sleep" -> say("Hẹn giờ tắt nhạc", "Sleep timer")
                            "sea" -> say("Dưới nước", "Underwater")
                            "hall" -> say("Nhà hát", "Concert hall")
                            "reverb" -> say("Tiếng vang", "Reverb")
                            "eq" -> "Equalizer"
                            "8d" -> say("Âm thanh 8D", "8D audio")
                            "epic" -> "Epic"
                            else -> say("Âm thanh gốc", "Original sound")
                        }
                        Words(title, 15.sp, Modifier.weight(1f), color = Deck.on, weight = FontWeight.SemiBold)
                        val at = live ?: Fx.speed
                        when {
                            (page == "tape" || page == "8d" || page == "epic") && at != 1f -> Words(times(at), 14.sp, color = Deck.soft, weight = FontWeight.SemiBold)
                            page == "reverb" -> Words("${roomName(Fx.size)}, ${"%.1f".format(java.util.Locale.US, roomSeconds(Fx.size)).let { say("$it giây", "$it s") }}", 14.sp, color = Deck.soft, weight = FontWeight.SemiBold)
                            page == "sleep" && (Fx.sleepAt > 0 || Fx.sleepAtEnd) -> DeckWord(say("Tắt hẹn", "Turn off")) { Fx.wake() }
                            page == "eq" -> Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                DeckWord(say("Đơn giản", "Simple"), !Fx.eq.advanced) { Fx.eqKind(false) }
                                DeckWord(say("Nâng cao", "Advanced"), Fx.eq.advanced) { Fx.eqKind(true) }
                            }
                            page == "sea" -> (Fx.depth * 100).roundToInt().let { n -> Words(say("Sâu $n%", "$n% deep"), 14.sp, color = Deck.on, weight = FontWeight.SemiBold) }
                        }
                    }
                    Column(Modifier.padding(top = TOP_H.dp)) {
                        when (page) {
                            "tape" -> TapePage(w)
                            "eq" -> EqPage(w)
                            "reverb" -> RoomPage(w)
                            "hall" -> HallPage(w)
                            "8d" -> EightPage(w)
                            "epic" -> EpicPage(w)
                            "sleep" -> SleepPage(live)
                            "fade" -> FadePage(w, live ?: Fx.crossfade) { fadePos.value }
                        }
                    }
                    if (page == "sea" || page == "hall") Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(FOOT_H.dp).padding(horizontal = 16.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                        Words(say("Các chế độ khác đang tạm tắt", "Other modes are off for now"), 12.sp, Modifier.weight(1f), color = if (page == "sea") Deck.foam else Deck.soft)
                        DeckWord(say("Đặt lại", "Reset"), color = if (page == "sea") Deck.foam else Deck.on) { if (page == "sea") Fx.resetDepth() else Fx.resetHall() }
                    }
                }
                Spacer(Modifier.fillMaxWidth().height(1.dp).background(Deck.grid))
                val off = say("Tắt", "Off")
                when (side) {
                    "fade" -> key("fade") { Scale(FADE, Fx.crossfade, fadePos, "Crossfade", if (Fx.crossfade > 0) seconds(Fx.crossfade) else off, off, onLive = { live = it }) { Fx.overlap(it) } }
                    // stops at the end of the song: the minutes are not in use, pulling the scale brings them back
                    "sleep" -> key("sleep") { Scale(SLEEP, minutes.toFloat(), remember { Animatable(minutes.toFloat()) }, say("Hẹn giờ tắt nhạc", "Sleep timer"), if (minutes > 0) say("$minutes phút", "$minutes min") else off, off, pale = Fx.sleepAtEnd && live == null, onLive = { live = it }) { if (it > 0) Fx.sleepIn(it.roundToInt()) else Fx.wake() } }
                    else -> key("speed") { Scale(SPEED, Fx.speed, remember { Animatable(Fx.speed) }, say("Tốc độ", "Speed"), times(Fx.speed), "", locked = alone, onLive = { live = it }) { Fx.changeSpeed(it) } }
                }
            }
        }
        Row(Modifier.padding(top = 16.dp).fillMaxWidth().background(Deck.tray, RoundedCornerShape(18.dp)).padding(start = 3.dp, end = 3.dp, top = 3.dp, bottom = 8.dp), Arrangement.spacedBy(3.dp)) {
            DeckKey(0, say("Vang", "Reverb"), say("Tiếng vang", "Reverb"), vast, alone || epic) { press("reverb", vast) { Fx.switchReverb(!Fx.reverb) } }
            DeckKey(1, say("Nhà hát", "Hall"), say("Nhà hát", "Concert hall"), hall, sea) { press("hall", hall) { Fx.solo("hall") } }
            DeckKey(2, say("Nước", "Water"), say("Dưới nước", "Underwater"), sea, hall) { press("sea", sea) { Fx.solo("water") } }
            DeckKey(3, "EQ", "Equalizer", eqOn, alone) { press("eq", eqOn) { Fx.switchEq(!Fx.eq.on) } }
        }
        Row(Modifier.padding(top = 10.dp).fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
            val yes = say("Bật", "On")
            val no = say("Tắt", "Off")
            DeckButton("8D", if (eight) yes else no, eight, alone) { Fx.choose(if (eight) "off" else "8d") }
            DeckButton("Epic", if (epic) yes else no, epic, alone) { show(null); Fx.choose(if (epic) "off" else "epic") }
            DeckButton("Crossfade", if (Fx.crossfade > 0) seconds(Fx.crossfade) else no, side == "fade") { show(if (side == "fade") null else "fade") }
            DeckButton(say("Hẹn giờ", "Sleep"), rememberLeft()?.let(::clockOf) ?: no, side == "sleep") { show(if (side == "sleep") null else "sleep") }
        }
    }
}

/** A word on the display that can be pressed; [line]: a line under the picked one. */
@Composable
internal fun DeckWord(text: String, on: Boolean? = null, line: Boolean = false, color: Color = Deck.on, onTap: () -> Unit) = Box(Modifier.height(44.dp).then(if (on != null) Modifier.semantics { selected = on } else Modifier).tap(null, 0.95f, onClick = onTap), Alignment.Center) {
    Words(text, 14.sp, color = if (on == false) Deck.soft else color, weight = FontWeight.SemiBold)
    if (line && on == true) Spacer(Modifier.matchParentSize().drawBehind { drawRoundRect(Deck.line, Offset(0f, size.height - 9.dp.toPx()), Size(size.width, 2.dp.toPx()), CornerRadius(1.dp.toPx())) })
}

@Composable
private fun RowScope.DeckKey(i: Int, label: String, name: String, on: Boolean, locked: Boolean, onTap: () -> Unit) {
    val touch = LocalHapticFeedback.current
    val finger = remember { MutableInteractionSource() }
    val held by finger.collectIsPressedAsState()
    val sunk = on || held // a key goes down under the finger, before it changes
    val down = animateFloatAsState(if (sunk) 1f else 0f, tween(120), label = "key")
    Column(
        Modifier.weight(1f).height(88.dp).semantics { contentDescription = name }
            .toggleable(on, finger, null, !locked, Role.Switch) { touch.performHapticFeedback(HapticFeedbackType.ContextClick); onTap() }
            .graphicsLayer { translationY = 4.dp.toPx() * down.value }
            .drawBehind {
                val big = CornerRadius(15.dp.toPx())
                val small = CornerRadius(6.dp.toPx())
                fun face(y: Float) = Path().apply { addRoundRect(RoundRect(0f, y, size.width, size.height + y, if (i == 0) big else small, if (i == 3) big else small, if (i == 3) big else small, if (i == 0) big else small)) }
                if (down.value < 1f) drawPath(face(5.dp.toPx() * (1 - down.value)), Deck.lip)
                drawPath(face(0f), Brush.verticalGradient(if (sunk) Deck.faceOn else Deck.face))
                if (sunk) drawPath(face(0f), Brush.verticalGradient(0f to Color(0x4D000000), 0.06f to Color.Transparent))
            }.padding(horizontal = 3.dp, vertical = 14.dp),
        Arrangement.SpaceBetween, Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.size(24.dp, 4.dp).background(if (on) Deck.lamp else Color(0x4026231A), RoundedCornerShape(2.dp)))
        Words(label, 14.sp, Modifier.graphicsLayer { alpha = if (locked) 0.38f else 1f }, color = Deck.dark, weight = FontWeight.SemiBold, align = TextAlign.Center)
    }
}

@Composable
private fun RowScope.DeckButton(name: String, now: String, on: Boolean, locked: Boolean = false, onTap: () -> Unit) {
    val ink = if (on) Deck.dark else Deck.ink
    Column(Modifier.weight(1f).height(58.dp).semantics { selected = on }.tap(name, 0.96f, !locked, onClick = onTap).background(if (on) Deck.on else Deck.button, RoundedCornerShape(18.dp)).padding(horizontal = 4.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Words(name, if (name.length > 8) 13.sp else 15.sp, color = ink.copy(alpha = if (locked) 0.38f else 1f), weight = FontWeight.SemiBold)
        Words(now, 12.sp, color = ink.copy(alpha = if (locked) 0.3f else 0.7f), weight = FontWeight.SemiBold)
    }
}

// ---- a scale under a needle that stands still in the middle (ZYX Lab, src/components/deck/Scale.tsx)

internal class Marks(val min: Float, val max: Float, val step: Float, val unit: Float, val tick: Float, val mid: Float, val big: Float, val glide: Float, val names: Boolean = false)

private val FADE = Marks(0f, 6f, 0.5f, 48f, 0.25f, 0.5f, 1f, 0.05f)
private val SLEEP = Marks(0f, 600f, 1f, 8f, 1f, 5f, 15f, 0.25f)
private val SPEED = Marks(0.5f, 2f, 0.05f, 700f, 0.01f, 0.05f, 0.25f, 0.06f, true)
private fun speedNames() = listOf(0.5f to "0.5x", 0.75f to "0.75x", 0.85f to "Slowed", 1f to say("Gốc", "Original"), 1.15f to "Sped up", 1.25f to "Nightcore", 1.5f to "1.5x", 1.75f to "1.75x", 2f to "2x")

private fun near(a: Float, b: Float) = abs(a - b) < 1e-3f

@Composable
private fun Scale(s: Marks, value: Float, pos: Animatable<Float, AnimationVector1D>, label: String, text: String, zero: String, locked: Boolean = false, pale: Boolean = false, onLive: (Float?) -> Unit, onPick: (Float) -> Unit) {
    val scope = rememberCoroutineScope()
    val touch = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    val measure = rememberTextMeasurer(64)
    var held by remember { mutableStateOf(false) }
    var under by remember { mutableStateOf<Float?>(null) }
    val pick by rememberUpdatedState(onPick)
    val names = remember(label) { if (s.names) speedNames() else emptyList() }
    fun snap(v: Float) = ((v.coerceIn(s.min, s.max) / s.step).roundToInt() * s.step * 1000).roundToInt() / 1000f
    LaunchedEffect(value) { if (!held) pos.animateTo(value, tween(240, easing = EaseSheet)) }
    LaunchedEffect(Unit) {
        snapshotFlow { snap(pos.value) }.collect { v ->
            if (held && under != v) {
                if (under != null) touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                under = v
                onLive(v)
            }
        }
    }
    val style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Canvas(
        Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(0.dp))
            .semantics {
                contentDescription = "$label, $text"
                progressBarRangeInfo = ProgressBarRangeInfo(value, s.min..s.max)
                if (!locked) setProgress { pick(snap(it)); true }
            }
            .pointerInput(locked) {
                if (locked) return@pointerInput
                detectTapGestures { at ->
                    val v = pos.value + (at.x - size.width / 2f) / density / s.unit
                    val to = if (s.names) names.minByOrNull { abs(it.first - v) }?.first?.takeIf { abs(it - v) * s.unit < 34 } else null
                    if (to != null && !near(to, pos.value)) { touch.performHapticFeedback(HapticFeedbackType.SegmentTick); pick(to) }
                }
            }
            .pointerInput(locked) {
                if (locked) return@pointerInput
                val speed = VelocityTracker()
                var raw = 0f
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val slop = awaitHorizontalTouchSlopOrCancellation(down.id) { c, _ -> c.consume() } ?: return@awaitEachGesture
                    speed.resetTracking()
                    held = true
                    under = null
                    raw = pos.value
                    val ok = horizontalDrag(slop.id) { c ->
                        speed.addPointerInputChange(c)
                        raw -= (c.position.x - c.previousPosition.x) / density / s.unit
                        c.consume()
                        val v = if (raw < s.min) s.min + (raw - s.min) * 0.3f else if (raw > s.max) s.max + (raw - s.max) * 0.3f else raw
                        scope.launch { pos.snapTo(v) }
                    }
                    val fly = if (ok) speed.calculateVelocity().x / density else 0f
                    scope.launch {
                        val to = snap(pos.value - fly * s.glide / s.unit)
                        pos.animateTo(to, tween(min(700f, 180 + abs(to - pos.value) * s.unit).toInt(), easing = EaseSheet))
                        held = false
                        under = null
                        pick(to)
                        onLive(null)
                    }
                }
            },
    ) {
        val at = pos.value
        val dim = if (locked || pale) 0.38f else 1f
        inDp { w, _ ->
            val from = ((at - w / 2 / s.unit).coerceAtLeast(s.min) / s.tick).toInt() - 1
            val to = ((at + w / 2 / s.unit).coerceAtMost(s.max) / s.tick).toInt() + 1
            for (k in from..to) {
                val v = k * s.tick
                if (v < s.min - 1e-3f || v > s.max + 1e-3f) continue
                val x = w / 2 + (v - at) * s.unit
                val big = if (s.names) names.any { near(it.first, v) } else near(v / s.big, (v / s.big).roundToInt().toFloat())
                val mid = near(v / s.mid, (v / s.mid).roundToInt().toFloat())
                drawLine((if (big) Deck.tickBig else Deck.tick).copy(alpha = dim), Offset(x, 10f), Offset(x, 10f + if (big) 16f else if (mid) 12f else 8f), 1.5f)
            }
        }
        fun word(t: String, v: Float, picked: Boolean) {
            val m = measure.measure(t, style)
            drawText(m, (if (picked) Deck.on else Deck.soft).copy(alpha = dim), Offset(size.width / 2 + (v - at) * s.unit * density - m.size.width / 2, 37 * density))
        }
        if (s.names) {
            val here = under ?: value
            val named = names.any { near(it.first, here) }
            for ((v, t) in names) if (abs(v - at) * s.unit < size.width / density && (named || abs(v - here) * s.unit >= 48)) word(t, v, near(v, here))
            if (!named) word(times(here), here, true)
        } else {
            for (k in ((at - size.width / density / 2 / s.unit) / s.big).toInt() - 1..((at + size.width / density / 2 / s.unit) / s.big).toInt() + 1) {
                val v = k * s.big
                if (v in s.min..s.max) word(if (k == 0) zero else "${v.toInt()}", v, !pale && near(v, value))
            }
        }
        val edge = 48 * density
        drawRect(Brush.horizontalGradient(listOf(Deck.screen, Deck.screen.copy(alpha = 0f)), 0f, edge), size = Size(edge, size.height))
        drawRect(Brush.horizontalGradient(listOf(Deck.screen.copy(alpha = 0f), Deck.screen), size.width - edge, size.width), Offset(size.width - edge, 0f), Size(edge, size.height))
        drawRoundRect(Deck.needle.copy(alpha = if (locked) 0.38f else 1f), Offset(size.width / 2 - 1.5f * density, 0f), Size(3 * density, 30 * density), CornerRadius(2 * density))
    }
}

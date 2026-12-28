package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.play.Eq
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// What the display of the tape deck shows for each key (ZYX Lab, src/components/deck/pages.tsx, Cassette.tsx, Room.tsx, Sea.tsx)

private fun p(d: String): Path = PathParser().parsePathString(d).toPath()

internal fun clockOf(s: Int): String {
    val h = s / 3600
    val m = s % 3600 / 60
    return (if (h > 0) "$h:%02d".format(m) else "$m") + ":%02d".format(s % 60)
}

/** Seconds until the music stops, null without a timer. */
@Composable
internal fun rememberLeft(): Int? {
    var left by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Fx.sleepAt, Fx.sleepAtEnd) {
        while (true) {
            left = if (Fx.sleepAt > 0) ((Fx.sleepAt - System.currentTimeMillis() + 999) / 1000).toInt().coerceAtLeast(0) else if (Fx.sleepAtEnd) ((Now.lengthMs - Now.atMs()) / 1000).toInt().coerceAtLeast(0) else null
            if (left == null) break
            delay(500)
        }
    }
    return left
}

/** Seconds that go on while the page is up; read while drawing only. */
@Composable
private fun rememberClock(on: Boolean = true): State<Float> {
    val t = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(on) {
        if (!on) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) withFrameNanos { t.floatValue += (it - last) / 1e9f; last = it }
    }
    return t
}

// ---- bands: a curve or faders, one column to touch per band

private const val DRAG_H = 146f
private const val ROOM = 14f

private class Band(val name: String, val value: String, val u: Float, val hot: Boolean, val steps: Int, val set: (Float) -> Unit)

@Composable
private fun Bands(w: Float, bands: List<Band>, faders: Boolean = false) = Column(Modifier.height(PAGE_H.dp)) {
    val touch = LocalHapticFeedback.current
    Box(Modifier.fillMaxWidth().height(DRAG_H.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            inDp { w, h ->
                val col = w / bands.size
                val at = bands.mapIndexed { i, b -> Offset(col * (i + 0.5f), h - ROOM - b.u * (h - 2 * ROOM)) }
                for (y in listOf(ROOM, h / 2, h - ROOM)) drawLine(Deck.grid, Offset(0f, y), Offset(w, y), 1f)
                if (faders) for (q in at) {
                    drawLine(Deck.rail, Offset(q.x, ROOM), Offset(q.x, h - ROOM), 4f, StrokeCap.Round)
                    drawLine(Deck.line, Offset(q.x, h / 2), q, 4f, StrokeCap.Round)
                    drawRoundRect(Deck.knob, Offset(q.x - 11, q.y - 7), Size(22f, 14f), CornerRadius(4f))
                    drawLine(Deck.dark, Offset(q.x - 6, q.y), Offset(q.x + 6, q.y), 2f)
                } else {
                    val d = Path().apply {
                        moveTo(0f, at[0].y)
                        lineTo(at[0].x, at[0].y)
                        for (i in 1 until at.size) cubicTo(at[i - 1].x + col / 2, at[i - 1].y, at[i].x - col / 2, at[i].y, at[i].x, at[i].y)
                        lineTo(w, at.last().y)
                    }
                    drawPath(d, Deck.line, style = Stroke(Deck.worn.bar, cap = StrokeCap.Round, pathEffect = if (Deck.worn.dotted) PathEffect.dashPathEffect(floatArrayOf(0.01f, 9f)) else null))
                    for (q in at) drawCircle(Deck.line, Deck.worn.spot, q)
                }
            }
        }
        Row(Modifier.fillMaxSize()) {
            for (b in bands) key(b.name) {
                val now by rememberUpdatedState(b)
                Spacer(
                    Modifier.weight(1f).fillMaxHeight()
                        .semantics {
                            contentDescription = "${b.name}, ${b.value}"
                            progressBarRangeInfo = ProgressBarRangeInfo(b.u, 0f..1f, b.steps - 1)
                            setProgress { now.set(it.coerceIn(0f, 1f)); true }
                        }
                        .pointerInput(b.steps) {
                            detectVerticalDragGestures { change, _ ->
                                change.consume()
                                val pad = ROOM.dp.toPx()
                                val v = ((size.height - pad - change.position.y) / (size.height - 2 * pad)).coerceIn(0f, 1f).let { (it * now.steps).roundToInt() / now.steps.toFloat() }
                                if (abs(v - now.u) > 1e-4f) {
                                    if ((v * 10).roundToInt() != (now.u * 10).roundToInt()) touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                    now.set(v)
                                }
                            }
                        }
                )
            }
        }
    }
    Row(Modifier.fillMaxWidth()) {
        for (b in bands) Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Words(b.value, if (faders) 12.sp else 14.sp, color = if (b.hot) Deck.on else Deck.soft, weight = FontWeight.SemiBold)
            Words(b.name, if (faders) 11.sp else 12.sp, color = Deck.soft)
        }
    }
}

@Composable
private fun Foot(center: Boolean = false, content: @Composable RowScope.() -> Unit) = Row(Modifier.fillMaxWidth().height(FOOT_H.dp).padding(horizontal = 16.dp), if (center) Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally) else Arrangement.SpaceBetween, Alignment.CenterVertically, content)

@Composable
internal fun EqPage(w: Float) {
    val eq = Fx.eq
    val freqs = if (eq.advanced) listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k") else listOf("60", "150", "400", "1k", "2.4k", "15k")
    fun signed(v: Float) = (if (v % 1f == 0f) "${v.toInt()}" else "$v").let { if (v > 0) "+$it" else it.replace('-', '−') }
    Bands(w, eq.gains.mapIndexed { i, g -> Band(freqs[i], signed(g), (g + Eq.MOST) / (2 * Eq.MOST), g != 0f, 48) { u -> Fx.eqBand(i, ((u * 2 * Eq.MOST - Eq.MOST) * 2).roundToInt() / 2f) } }, eq.advanced)
    Foot {
        for ((id, name) in listOf("flat" to say("Phẳng", "Flat"), "bass" to "Bass", "vocal" to say("Giọng hát", "Vocal"), "custom" to say("Tự chỉnh", "Custom"))) DeckWord(name, eq.preset == id, true) { Fx.eqPreset(id) }
    }
}

@Composable
internal fun HallPage(w: Float) = Bands(w, listOf(say("Nhạc", "Music") to Fx.music, say("Giọng", "Voice") to Fx.voice, say("Độ vang", "Reverb") to Fx.echo).mapIndexed { i, (name, v) -> Band(name, "${(v * 100).roundToInt()}%", v, true, 20) { Fx.hall(i, it) } })

@Composable
internal fun EightPage(w: Float) = Column(Modifier.height(PAGE_H.dp).padding(top = 50.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    Canvas(Modifier.fillMaxWidth().height(60.dp)) {
        inDp { w, _ ->
            val d = Path()
            for (i in 0..144) (30f - 22f * sin(i / 24f * 2 * PI.toFloat())).let { y -> if (i == 0) d.moveTo(0f, y) else d.lineTo(w * i / 144, y) }
            drawPath(d, Deck.line, style = Stroke(Deck.worn.bar, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = if (Deck.worn.dotted) PathEffect.dashPathEffect(floatArrayOf(0.01f, 9f)) else null))
        }
    }
    Words(say("Tiếng xoay quanh bạn", "Sound moves around you"), 14.sp, Modifier.padding(top = 20.dp), color = Deck.soft, weight = FontWeight.SemiBold)
}

// ---- Epic: the singer in the middle, the band around; the bigger hall has more rows

@Composable
internal fun EpicPage(w: Float) {
    val grand = Fx.epic == "epic"
    Column(Modifier.height(PAGE_H.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.fillMaxWidth().height(150.dp)) {
            inDp { w, _ ->
                for (i in 0 until if (grand) 5 else 3) {
                    val rx = 44 + i * ((minOf(w, 380f) / 2 - 62) / 4)
                    val ry = 26f + i * 21
                    val k = 7 + i * 2
                    for (j in 0 until k) {
                        val a = PI.toFloat() * (0.04f + 0.92f * j / (k - 1))
                        drawCircle(Deck.soft, if (grand) 3f else 3.5f, Offset(w / 2 - rx * cos(a), 136 - ry * sin(a)))
                    }
                }
                drawCircle(Deck.line, 9f, Offset(w / 2, 132f))
            }
        }
        if (grand) Words(say("Ca sĩ ở giữa, dàn nhạc quanh bạn. Nghe bằng tai nghe", "The singer in the middle, the band around you. For headphones"), 13.sp, Modifier.width(236.dp), color = Deck.soft, lines = 2, align = TextAlign.Center)
        else Row(Modifier.height(32.dp), Arrangement.spacedBy(22.dp), Alignment.CenterVertically) {
            Words(say("Vọng", "Echo"), 13.sp, color = Deck.soft)
            for (n in 8..10) DeckWord(say("$n lần", "${n}x"), Fx.echoes == n, true) { Fx.chooseEchoes(n) }
        }
    }
    Foot(true) {
        DeckWord(say("Rạp phim", "Cinema"), !grand, true) { Fx.chooseEpic("cinema") }
        DeckWord(say("Khán phòng", "Grand hall"), grand, true) { Fx.chooseEpic("epic") }
    }
}

// ---- crossfade: this song and the next one, overlapping by the picked seconds

@Composable
internal fun FadePage(w: Float, sec: Float, pos: () -> Float) = Box(Modifier.fillMaxWidth().height((PAGE_H + FOOT_H).dp)) {
    val waits = !Fx.plain
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Huge(if (sec > 0) seconds(sec) else say("Tắt", "Off"), 48)
        Canvas(Modifier.padding(top = 12.dp).fillMaxWidth().height(78.dp)) {
            inDp { w, h ->
                val ov = pos().coerceIn(0f, 6f) / 6 * w * 0.58f
                val gap = if (ov < 3) 2f else 0f // off: the songs stand side by side
                fun ramp(next: Boolean) = Path().apply {
                    fun x(v: Float) = if (next) w - v else v
                    val from = w / 2 - ov / 2 - gap
                    moveTo(x(0f), h)
                    lineTo(x(0f), 0f)
                    lineTo(x(from), 0f)
                    for (i in 1..24) lineTo(x(from + ov * i / 24), h * (1 - cos(i / 24f * PI.toFloat() / 2)))
                    lineTo(x(from + ov), h)
                    close()
                }
                val a = if (waits) 0.45f else 1f
                drawPath(ramp(false), Deck.line, a)
                drawPath(ramp(true), Deck.soft, 0.6f * a)
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp), Arrangement.spacedBy(16.dp)) {
            Words(Now.song?.title.orEmpty(), 13.sp, Modifier.weight(1f), color = Deck.on, weight = FontWeight.SemiBold)
            Words(Now.queue.getOrNull(Now.index + 1)?.title.orEmpty(), 13.sp, Modifier.weight(1f), color = Deck.soft, weight = FontWeight.SemiBold, align = TextAlign.End)
        }
    }
    Words(if (waits) say("Tạm nghỉ khi đang bật chế độ tiếng hoặc đổi tốc độ", "Paused while a sound mode or another speed is on") else say("Với âm thanh gốc", "With the original sound"), 12.sp, Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = 12.dp), color = Deck.soft, lines = 2, align = TextAlign.Center)
}

@Composable
private fun Huge(text: String, size: Int) = BasicText(text, style = TextStyle(color = Deck.on, fontSize = size.sp, lineHeight = (size * 1.17f).sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1.5).sp, fontFeatureSettings = "tnum"), maxLines = 1)

@Composable
internal fun SleepPage(live: Float?) {
    val left = rememberLeft()
    fun at(ms: Long) = java.util.Calendar.getInstance().run { timeInMillis = ms; "${get(java.util.Calendar.HOUR_OF_DAY)}:%02d".format(get(java.util.Calendar.MINUTE)) }
    fun stops(ms: Long) = say("Nhạc dừng lúc ${at(ms)}", "Music stops at ${at(ms)}")
    val end = Fx.sleepAtEnd && live == null
    Column(Modifier.fillMaxWidth().height(PAGE_H.dp), Arrangement.spacedBy(4.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
        Huge(if (live != null) { if (live > 0) clockOf((live * 60).roundToInt()) else say("Tắt", "Off") } else left?.let(::clockOf) ?: say("Tắt", "Off"), 60)
        Words(
            when {
                live != null && live > 0 -> stops(System.currentTimeMillis() + (live * 60_000).toLong())
                live == 0f || Fx.sleepAt == 0L && !Fx.sleepAtEnd -> say("Vuốt thước để chọn số phút", "Swipe the scale to pick the minutes")
                Fx.sleepAt > 0 -> stops(Fx.sleepAt)
                else -> say("Dừng khi hết bài này", "Stops when this song ends")
            }, 14.sp, Modifier.padding(horizontal = 16.dp), color = Deck.soft, weight = FontWeight.SemiBold, align = TextAlign.Center,
        )
    }
    Foot(true) { DeckWord(say("Khi hết bài này", "When the song ends"), end, true) { if (end) Fx.wake() else Fx.sleepAtSongEnd() } }
}

// ---- nothing on: the song as a cassette; tape moves from the left reel to the right one as it plays

private val FOOTPLATE = lazy { p("M54 173L64 135a4 4 0 0 1 4 -3H206a4 4 0 0 1 4 3L220 173z") }

@Composable
internal fun TapePage(w: Float) = Box(Modifier.fillMaxWidth().height((PAGE_H + FOOT_H).dp).padding(bottom = 18.dp), Alignment.Center) {
    val song = Now.song
    val turn = rememberClock(Now.playing)
    var share by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(song?.id, Now.playing) {
        while (true) {
            share = if (Now.lengthMs > 0) (Now.atMs() * 100 / Now.lengthMs).coerceIn(0, 100) / 100f else 0f
            if (!Now.playing) break
            delay(1000)
        }
    }
    val k = minOf(1f, (w - 24) / 274)
    Box(Modifier.requiredSize(274.dp, 174.dp).graphicsLayer { scaleX = k; scaleY = k }) {
        Canvas(Modifier.fillMaxSize()) {
            inDp { _, _ ->
                fun box(x: Float, y: Float, w: Float, h: Float, r: Float, c: Color) = drawRoundRect(c, Offset(x, y), Size(w, h), CornerRadius(r))
                box(1f, 1f, 272f, 172f, 11f, Deck.shell)
                drawRoundRect(Deck.raised, Offset(5f, 5f), Size(264f, 164f), CornerRadius(7f), Stroke(1.5f))
                box(20f, 14f, 234f, 110f, 7f, Deck.stripes[2])
                clipRect(20f, 14f, 254f, 112f) { box(20f, 14f, 234f, 110f, 7f, Deck.label) }
                Deck.stripes.take(2).forEachIndexed { i, c -> drawRect(c, Offset(20f, 88f + i * 12), Size(234f, 12f)) }
                drawLine(Deck.print, Offset(62f, 38f), Offset(242f, 38f), 0.8f, alpha = 0.3f)
                drawLine(Deck.print, Offset(62f, 53f), Offset(242f, 53f), 0.8f, alpha = 0.3f)
                box(30f, 22f, 22f, 22f, 4f, Deck.print)
                drawPath(FOOTPLATE.value, Deck.raised)
                drawCircle(Deck.screen, 6f, Offset(88f, 156f))
                drawCircle(Deck.screen, 6f, Offset(186f, 156f))
                box(110f, 151f, 9f, 9f, 2f, Deck.screen)
                box(155f, 151f, 9f, 9f, 2f, Deck.screen)
                for ((x, y) in listOf(14f to 14f, 260f to 14f, 14f to 160f, 260f to 160f, 137f to 147f)) {
                    drawCircle(Deck.metal, 4.5f, Offset(x, y))
                    rotate((x * 7 + y) % 60, Offset(x, y)) {
                        drawLine(Deck.shell, Offset(x - 2.2f, y), Offset(x + 2.2f, y), 1.4f, StrokeCap.Round)
                        drawLine(Deck.shell, Offset(x, y - 2.2f), Offset(x, y + 2.2f), 1.4f, StrokeCap.Round)
                    }
                }
                // the window with the two reels: a reel's area is what is left of the song on that side
                box(54f, 56f, 166f, 68f, 34f, Deck.shell)
                box(58f, 60f, 158f, 60f, 30f, Deck.screen)
                fun rim(s: Float) = sqrt(15.5f * 15.5f + (28f * 28f - 15.5f * 15.5f) * s)
                val rims = listOf(rim(1 - share), rim(share))
                val hubs = listOf(92f, 182f)
                val nx = (rims[0] - rims[1]) / 90f
                val ny = sqrt(1 - nx * nx)
                drawLine(Deck.pack, Offset(hubs[0] + (rims[0] - 0.9f) * nx, 90 + (rims[0] - 0.9f) * ny), Offset(hubs[1] + (rims[1] - 0.9f) * nx, 90 + (rims[1] - 0.9f) * ny), 1.8f)
                for (i in 0..1) {
                    val at = Offset(hubs[i], 90f)
                    drawCircle(Deck.pack, rims[i], at)
                    for (q in listOf(0.35f, 0.7f)) drawCircle(Deck.shell, 15.5f + (rims[i] - 15.5f) * q, at, 0.6f, Stroke(0.8f))
                    drawCircle(Deck.label, 13f, at)
                    drawCircle(Deck.shell, 8.5f, at)
                    rotate(-(turn.value / 4.2f % 1f) * 360, at) { for (a in 0 until 360 step 60) rotate(a.toFloat(), at) { drawRect(Deck.label, Offset(at.x - 1.6f, at.y - 9), Size(3.2f, 4.6f)) } }
                }
            }
        }
        Words("A", 15.sp, Modifier.offset(30.dp, 23.dp).width(22.dp), color = Deck.label, weight = FontWeight.SemiBold, align = TextAlign.Center)
        Words(song?.title.orEmpty(), 13.5.sp, Modifier.offset(63.dp, 20.dp).width(180.dp), color = Deck.print, weight = FontWeight.SemiBold)
        Words(song?.artist.orEmpty(), 10.5.sp, Modifier.offset(63.dp, 38.dp).width(180.dp), color = Deck.print)
    }
}

// ---- reverb: a microphone in a room that gets deeper, from a studio to a cathedral

private val PICKS = listOf(0.08f, 0.36f, 0.62f, 0.95f)
private const val EYE = 0.47f // the height we look at
private fun back(a: Float) = 1 / (1.25f + a * a * 5 + a * 2)
private fun walls() = List(9) { lerp(lerp(Deck.screen, Deck.metal, 0.62f), lerp(Deck.screen, Color.Black, 0.6f), (it / 8f).pow(0.85f)) }

private fun wall(i: Int, a: Float, w: Float): Path? {
    val n = 2 + a * 6
    if (i > n + 0.999f) return null
    val z = 1 / (1 + (1 / back(a) - 1) * minOf(i.toFloat(), n) / n)
    val vx = w / 2
    val vy = PAGE_H * EYE
    val half = (w / 2 + 3) * z
    val y1 = vy + (PAGE_H - vy + 3) * z
    val y0 = vy - (vy + 3) * z
    val ys = y0 + (y1 - y0) * (0.05f + 0.42f * a)
    val k = y0 + (ys - y0) * 0.3f
    return Path().apply {
        moveTo(vx - half, y1)
        lineTo(vx - half, ys)
        cubicTo(vx - half, k, vx - half * 0.55f, y0, vx, y0)
        cubicTo(vx + half * 0.55f, y0, vx + half, k, vx + half, ys)
        lineTo(vx + half, y1)
        close()
    }
}

@Composable
internal fun RoomPage(w: Float) {
    val scope = rememberCoroutineScope()
    val touch = LocalHapticFeedback.current
    val at = remember { Animatable(Fx.size) }
    fun go(v: Float) {
        scope.launch { at.animateTo(v, tween(420, easing = EaseSheet)) }
        Fx.chooseRoom(v)
    }
    Canvas(
        Modifier.fillMaxWidth().height(PAGE_H.dp).clipToBounds()
            .semantics {
                contentDescription = say("Tiếng vang", "Reverb") + ", " + roomName(Fx.size)
                progressBarRangeInfo = ProgressBarRangeInfo(Fx.size, 0f..1f)
                setProgress { go(it.coerceIn(0f, 1f)); true }
            }
            .pointerInput(Unit) {
                var a = 0f
                detectDragGestures(onDragStart = { a = at.value }) { change, by ->
                    change.consume()
                    // right or up: into the room
                    a = (a + (by.x - by.y * 1.2f) / (size.width * 0.66f)).coerceIn(0f, 1f)
                    val v = (a * 100).roundToInt() / 100f
                    scope.launch { at.snapTo(a) }
                    if (v != Fx.size) {
                        if (roomName(v) != roomName(Fx.size)) touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        Fx.chooseRoom(v)
                    }
                }
            },
    ) {
        inDp { w, _ ->
            val a = at.value
            val walls = walls()
            for (i in 0 until 9) wall(i, a, w)?.let { drawPath(it, walls[i]) }
            val z = back(a)
            val vy = PAGE_H * EYE
            val y = vy + (PAGE_H - vy + 3) * z
            drawPath(Path().apply { moveTo(-3f, PAGE_H + 3); lineTo(w + 3, PAGE_H + 3); lineTo(w / 2 + (w / 2 + 3) * z, y); lineTo(w / 2 - (w / 2 + 3) * z, y); close() }, Deck.label, 0.14f)
            translate(w * 0.27f, PAGE_H - 10 - 10 * a) { scale(1.14f - 0.36f * a, 1.14f - 0.36f * a, Offset.Zero) { mic() } }
        }
    }
    Foot { for (v in PICKS) DeckWord(roomName(v), roomName(v) == roomName(Fx.size), true) { go(v) } }
}

private val MIC_FOOT = lazy { p("M-20 -4a20 4.6 0 0 0 40 0v-2.5h-40z") }
private val MIC_YOKE = lazy { p("M-18.5 -84V-75C-18.5 -63 -10 -57 0 -57S18.5 -63 18.5 -75V-84") }
private val MIC_RIBS = lazy { p(listOf(-109f to 6.5f, -105f to 9.6f, -101f to 11.2f, -97f to 12f, -93f to 12f, -89f to 12f).joinToString("") { (y, x) -> "M${-x} ${y}H$x" } + "M0 -114V-86") }
private val MIC_SHINE = lazy { p("M-10.5 -88V-101C-10.5 -107 -7 -110.5 -3 -111.5") }
private val MIC_MID get() = lerp(Deck.label, Deck.shell, 0.45f)

/** A studio microphone in its yoke; the middle of its foot is at 0, 0. */
private fun DrawScope.mic() {
    fun oval(y: Float, rx: Float, ry: Float, c: Color, a: Float = 1f) = drawOval(c, Offset(-rx, y - ry), Size(rx * 2, ry * 2), a)
    fun box(x: Float, y: Float, w: Float, h: Float, r: Float, c: Color) = drawRoundRect(c, Offset(x, y), Size(w, h), CornerRadius(r))
    val body = Deck.label
    val pale = Deck.metal
    oval(0f, 30f, 5f, Color.Black, 0.16f)
    drawPath(MIC_FOOT.value, body)
    oval(-6.5f, 20f, 4.6f, MIC_MID)
    oval(-7.3f, 6f, 1.7f, body)
    box(-1.6f, -56f, 3.2f, 49f, 0f, body)
    drawLine(pale, Offset(-0.7f, -55f), Offset(-0.7f, -8f), 0.8f)
    box(-3.4f, -36f, 6.8f, 9f, 2f, body)
    box(3.4f, -33.5f, 5f, 4f, 1.5f, MIC_MID)
    drawPath(MIC_YOKE.value, body, style = Stroke(3f, cap = StrokeCap.Round))
    box(-14f, -115f, 28f, 52f, 14f, body)
    drawPath(MIC_RIBS.value, MIC_MID, style = Stroke(1.6f))
    drawPath(MIC_SHINE.value, Color.White, 0.55f, Stroke(1.6f, cap = StrokeCap.Round))
    box(-14f, -86f, 28f, 4.5f, 0f, pale)
    drawLine(Color.White, Offset(-14f, -85.2f), Offset(14f, -85.2f), 0.8f, alpha = 0.7f)
    drawCircle(Deck.needle, 2.2f, Offset(0f, -74f))
    for (x in listOf(-18.5f, 18.5f)) {
        drawCircle(MIC_MID, 4f, Offset(x, -82f))
        drawCircle(pale, 1.5f, Offset(x, -82f))
    }
}

// ---- underwater: a sea in section; the headphones hang at the picked depth

private class Swell(val long: Float, val y: Float, val parts: List<Triple<Float, Float, Float>>, val sharp: Float, val sec: Float, val bob: Float, val back: Boolean)

private val SWELLS = listOf(
    Swell(212f, 78f, listOf(Triple(11f, 1f, 0.4f), Triple(5f, 2f, 1.9f)), 0f, 13f, 6f, false),
    Swell(318f, 88f, listOf(Triple(13f, 1f, 2.2f), Triple(5f, 3f, 0.5f), Triple(2f, 5f, 2f)), 0f, 17f, 8f, true),
    Swell(159f, 99f, listOf(Triple(8f, 1f, 1f), Triple(3f, 2f, 0.3f)), 7f, 8f, 5f, false),
    Swell(265f, 112f, listOf(Triple(9f, 1f, 3.1f), Triple(4f, 2f, 1.2f), Triple(1.8f, 5f, 0.6f)), 0f, 11f, 7f, true),
)

private fun crest(s: Swell, w: Float) = Path().apply {
    var x = 0f
    while (x <= w + s.long + 8) {
        val t = 2 * PI.toFloat() * x / s.long
        var v = 0f
        for ((a, k, q) in s.parts) v += a * sin(k * t + q)
        if (s.sharp > 0) v -= s.sharp * abs(cos(t + s.parts[0].third)).pow(3)
        if (x == 0f) moveTo(x, s.y - v) else lineTo(x, s.y - v)
        x += 6
    }
}

private const val HANG = 118f // where the headphones hang at 0, and how much lower at 1
private const val RUN = 84f
private val BUBBLES = listOf(Triple(-15f, 2.4f, 0f), Triple(13f, 3.4f, 0.45f), Triple(-6f, 1.6f, 0.7f), Triple(18f, 2f, 0.2f))
private val BAND = lazy { p("M-21 4V-1a21 21 0 0 1 42 0V4") }
private val FOAM = listOf(null, floatArrayOf(20f, 30f, 44f, 16f), floatArrayOf(34f, 9f, 12f, 26f, 58f, 20f), floatArrayOf(20f, 30f, 44f, 16f))

@Composable
internal fun Sea(w: Float, h: Float) {
    val time = rememberClock()
    val touch = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val at = remember { Animatable(Fx.depth) }
    var held by remember { mutableStateOf(false) }
    LaunchedEffect(Fx.depth) { if (!held) at.animateTo(Fx.depth, tween(260)) }
    val lines = remember(w) { SWELLS.map { crest(it, w) } }
    val bodies = remember(w) { SWELLS.mapIndexed { i, s -> Path().apply { addPath(lines[i]); lineTo(w + s.long + 8, h + 12); lineTo(0f, h + 12); close() } } }
    Canvas(
        Modifier.fillMaxSize().clipToBounds()
            .semantics {
                contentDescription = say("Dưới nước", "Underwater") + ", ${(Fx.depth * 100).roundToInt()}%"
                progressBarRangeInfo = ProgressBarRangeInfo(Fx.depth, 0f..1f)
                setProgress { Fx.dive(it); true }
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(onDragStart = { held = true }, onDragEnd = { held = false }, onDragCancel = { held = false }) { change, _ ->
                    change.consume()
                    val v = ((change.position.y / density - HANG) / RUN).coerceIn(0f, 1f)
                    scope.launch { at.snapTo(v) }
                    val step = (v * 50).roundToInt() / 50f
                    if (step != Fx.depth) {
                        if (floor(step * 10) != floor(Fx.depth * 10)) touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        Fx.dive(step)
                    }
                }
            },
    ) {
        inDp { w, h ->
            val t = time.value
            SWELLS.forEachIndexed { i, s ->
                val v = t / s.sec % 1f
                translate(if (s.back) -s.long * v else -s.long * (1 - v), sin(v * PI.toFloat() * 4) * (s.bob / 2)) {
                    drawPath(bodies[i], Deck.swells[i])
                    FOAM[i]?.let { drawPath(lines[i], Deck.foam, if (i == 2) 1f else 0.45f, Stroke(if (i == 2) 2.5f else 1.5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(it))) }
                }
            }
            drawRect(Brush.verticalGradient(0f to Deck.deep.copy(alpha = 0f), 0.45f to Deck.deep, startY = 92f, endY = h), Offset(0f, 92f), Size(w, h - 92), at.value * 0.74f)
            translate(w / 2, HANG + at.value * RUN) {
                val life = t / 4.6f % 1f
                for ((x, r, from) in BUBBLES) {
                    val v = (life + from) % 1f
                    drawCircle(Deck.foam, r, Offset(x + v * 7, -12 - v * 86), (if (v < 0.12f) v * 7 else (1 - v) * 0.95f).coerceIn(0f, 1f), Stroke(1.3f))
                }
                val a = sin(life * PI.toFloat() * 2)
                translate(0f, a * 2) {
                    rotate(a * 7, Offset.Zero) {
                        drawPath(BAND.value, Deck.phones, style = Stroke(4.5f, cap = StrokeCap.Round))
                        for (x in listOf(-27f, 14f)) drawRoundRect(Deck.phones, Offset(x, 0f), Size(13f, 21f), CornerRadius(6f))
                    }
                }
            }
        }
    }
}

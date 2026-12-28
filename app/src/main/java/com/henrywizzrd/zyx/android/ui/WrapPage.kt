package com.henrywizzrd.zyx.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.BuildConfig
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.keep.Often
import com.henrywizzrd.zyx.android.keep.YearHeard
import com.henrywizzrd.zyx.android.keep.enough
import com.henrywizzrd.zyx.android.keep.yearOf
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.Normalizer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

// The year in listening, told as a flight in seven screens, always in Dot and in English like ZYX Lab's
// (src/screens/WrapScreen.tsx and src/components/WrapPill.tsx).

private val FOIL = listOf(Color(0xFFB9C7FF), Color(0xFFE6B8FF), Color(0xFFFFD9A8), Color(0xFFB4F3E6), Color(0xFFB9C7FF), Color(0xFFE6B8FF), Color(0xFFFFD9A8))
private val INK = Color(0xFF16131F)
private val EASE = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
private val TURN = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)
private val MONTHS = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
private val WEEK = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
private fun num(n: Number) = "%,d".format(java.util.Locale.US, n.toDouble().roundToInt())
private fun dur(s: Float) = if (s >= 3600) "${(s / 3600).roundToInt()}H" else "${max(1, (s / 60).roundToInt())}M"
private fun words(s: Float) = if (s >= 3600) "${(s / 3600).roundToInt()} hours" else "${max(1, (s / 60).roundToInt())} minutes"
private fun day(at: Long) = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).toLocalDate().let { "${MONTHS[it.monthValue - 1].take(3).uppercase()} ${"%02d".format(it.dayOfMonth)}" }
private fun part(h: Int) = if (h >= 22 || h < 5) "night" else if (h < 12) "morning" else if (h < 18) "afternoon" else "evening"

/** Three letters for an artist, like an airport's code. */
private fun code(name: String): String {
    val w = Normalizer.normalize(name, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").replace('đ', 'd').replace('Đ', 'D').split(Regex("[^A-Za-z0-9]+")).filter { it.isNotEmpty() }
    fun hard(s: String) = s.filter { it.lowercaseChar() !in "aeiou" }
    return when {
        w.isEmpty() -> name.filter { !it.isWhitespace() }.take(2)
        w.size >= 3 -> w.take(3).joinToString("") { it.take(1) }
        w.size == 2 -> w[0].take(1) + (hard(w[0].drop(1)).takeLast(1).ifEmpty { w[0].drop(1).take(1) }) + w[1].take(1)
        else -> w[0].take(1) + hard(w[0].drop(1)).let { if (it.length >= 2) "${it.first()}${it.last()}" else w[0].drop(1).take(2) }
    }.uppercase()
}

object Wrap {
    var from by mutableStateOf<Offset?>(null); private set
    var year by mutableStateOf<YearHeard?>(null); private set

    /** December shows this year, January the last one, other months none. */
    fun yearNow(): Int? = LocalDate.now().let { if (it.monthValue == 12) it.year else if (it.monthValue == 1) it.year - 1 else null }
    private fun span(year: Int) = LocalDate.of(year, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() to LocalDate.of(year + 1, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    suspend fun ready(year: Int) = span(year).let { enough(Library.heard(it.first, it.second)) || BuildConfig.TRY_SOUND.isNotEmpty() }

    fun open(at: Offset) { year = null; from = at }
    fun close() { from = null }

    internal suspend fun read() {
        val y = yearNow() ?: return close()
        val d = span(y).let { yearOf(y, Library.heard(it.first, it.second)) }
        if (d == null || d.top.isEmpty() || d.artists.isEmpty()) {
            AppLog.add("ui", "wrap $y: not enough history to draw · ui/WrapPage.kt")
            return close()
        }
        AppLog.add("ui", "wrap $y opened: ${(d.secs / 60).toInt()} min, ${d.songs} songs, ${d.legs.size} legs · ui/WrapPage.kt")
        year = d
    }
}

/** The foil bar on Home: only in December and January, and only with enough listening. */
@Composable
fun WrapBar() {
    val year = remember { Wrap.yearNow() } ?: return
    val ready by produceState(false, Library.recent.size) { if (!value) { delay(600); value = Wrap.ready(year) } }
    if (!ready) return
    val c = LocalColors.current
    var at by remember { mutableStateOf(Offset.Zero) }
    val go = rememberInfiniteTransition(label = "foil")
    val slide = go.animateFloat(0f, 1f, infiniteRepeatable(tween(5000, easing = LinearEasing)), label = "slide")
    val glint = go.animateFloat(0f, 1f, infiniteRepeatable(tween(2800, easing = LinearEasing)), label = "glint")
    val grey = c.minimal
    val foil = if (!grey) FOIL else if (c.dark) listOf(0xFF2A2A2A, 0xFF3A3A3A, 0xFF242424, 0xFF404040, 0xFF2A2A2A, 0xFF3A3A3A, 0xFF242424).map { Color(it) } else listOf(0xFFD2D2D2, 0xFFDEDEDE, 0xFFC8C8C8, 0xFFE4E4E4, 0xFFD2D2D2, 0xFFDEDEDE, 0xFFC8C8C8).map { Color(it) }
    val ink = if (grey && c.dark) Color.White else INK
    Row(
        Modifier.padding(bottom = 26.dp).fillMaxWidth().height(54.dp).onGloballyPositioned { at = it.boundsInWindow().center }.tap("Wrap $year", 0.97f) { Wrap.open(at) }
            .then(if (grey) Modifier else Modifier.border(3.dp, Color(0x59B9C7FF), CircleShape).padding(2.dp)).clip(CircleShape).drawBehind {
                // three bars wide and the same after two: it runs round without a seam
                val x = -2 * size.width * slide.value
                drawRect(Brush.linearGradient(foil, Offset(x, size.height * 0.35f), Offset(x + 3 * size.width, size.height * 0.65f)))
                val g = ((glint.value - 0.35f) / 0.4f).coerceIn(0f, 1f)
                val gx = size.width * (-0.35f + 1.5f * TURN.transform(g))
                drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = if (grey && c.dark) 0.22f else 0.8f), Color.Transparent), gx, gx + size.width * 0.26f))
            }.padding(horizontal = 18.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically,
    ) {
        Icon(Glyphs.spark, 18.dp, ink)
        Words("Wrap $year", 19.sp, color = ink, weight = FontWeight.ExtraBold)
        Words("your year is ready", 15.sp, Modifier.weight(1f), color = ink.copy(alpha = 0.72f), weight = FontWeight.SemiBold)
        Icon(Glyphs.forward, 16.dp, ink)
    }
}

/** Over everything: a foil circle grows out of the bar, and the story shows under it. */
@Composable
fun WrapHost() {
    val from = Wrap.from ?: return
    val worn = LocalColors.current
    val dot = Wear("dot", dotDark = worn.dark).colors(worn.dark)
    val flood = remember(from) { Animatable(0f) }
    val veil = remember(from) { Animatable(1f) }
    var shown by remember(from) { mutableStateOf(false) }
    LaunchedEffect(from) {
        launch { flood.animateTo(1f, tween(560, easing = EASE)) }
        delay(120)
        Wrap.read()
        delay(780)
        shown = true
        delay(100)
        veil.animateTo(0f, tween(620))
    }
    BackHandler { Wrap.close() }
    CompositionLocalProvider(LocalColors provides dot) {
        Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } }) {
            val d = Wrap.year
            if (shown && d != null) Story(d)
            if (veil.value > 0f) Box(Modifier.fillMaxSize().graphicsLayer { alpha = veil.value }.drawBehind {
                val r = hypot(max(from.x, size.width - from.x), max(from.y, size.height - from.y)) + 8
                drawCircle(Brush.linearGradient(FOIL, Offset(from.x - r, from.y - r), Offset(from.x + r, from.y + r)), r * (0.04f + 0.96f * flood.value), from)
            }, Alignment.Center) {
                Column(Modifier.graphicsLayer { alpha = ((flood.value - 0.45f) / 0.55f).coerceIn(0f, 1f); translationY = 10 * density * (1 - flood.value) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Words("ZYX AIR", 22.sp, color = INK, weight = FontWeight.Bold)
                    Words("WRAP ${Wrap.yearNow() ?: ""}", 56.sp, color = INK, weight = FontWeight.Bold)
                }
            }
        }
    }
}

// ---------- pieces

/** Heavy letters that shrink until they fit their [lines]. */
@Composable
private fun Big1(text: String, size: Int, modifier: Modifier = Modifier, color: Color = LocalColors.current.text, lines: Int = 1, align: TextAlign = TextAlign.Unspecified) {
    var now by remember(text, size) { mutableIntStateOf(size) }
    val c = LocalColors.current
    androidx.compose.foundation.text.BasicText(
        text, modifier, androidx.compose.ui.text.TextStyle(color = color, fontSize = now.sp, lineHeight = (now * 0.96f).sp, fontWeight = FontWeight.Bold, textAlign = align).face(c, text), maxLines = lines,
        overflow = if (now <= size * 0.5f) androidx.compose.ui.text.style.TextOverflow.Ellipsis else androidx.compose.ui.text.style.TextOverflow.Clip, onTextLayout = { if (it.hasVisualOverflow && now > size * 0.5f) now = (now * 0.92f).toInt() },
    )
}

@Composable
private fun Lab(text: String, modifier: Modifier = Modifier, lines: Int = 1, align: TextAlign = TextAlign.Unspecified) = Words(text, 19.sp, modifier, LocalColors.current.soft, FontWeight.Bold, lines, align)

@Composable
private fun Modifier.well(r: Dp = 20.dp) = pressed(LocalColors.current, RoundedCornerShape(r))

/** Rises in after [i] steps. */
@Composable
private fun In(i: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val v = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(60L * i); v.animateTo(1f, tween(450, easing = EASE)) }
    Box(modifier.graphicsLayer { alpha = v.value; translationY = 24.dp.toPx() * (1 - v.value) }) { content() }
}

/** A cover; without one the name's first letter. */
@Composable
private fun Pic(url: String?, side: Dp, round: Dp, name: String = "", heart: Boolean = false) {
    val c = LocalColors.current
    Box(Modifier.size(side).clip(RoundedCornerShape(round)).background(c.card), Alignment.Center) {
        if (heart) Icon(Glyphs.heartFull, side * 0.46f, c.soft) else Words(name.trim().take(1).uppercase(), (side.value * 0.5f).sp, color = c.soft, weight = FontWeight.Bold)
        Picture(url, if (side > 120.dp) 720 else 226)
    }
}

@Composable
private fun RowScope.Field(label: String, value: String, name: Boolean = false) = Column(Modifier.weight(1f).well(16.dp).padding(horizontal = 12.dp, vertical = 7.dp)) {
    Words(label, 16.sp, color = LocalColors.current.soft)
    Big1(value, if (name) 20 else 24, lines = if (name) 2 else 1)
}

@Composable
private fun Count(to: Float, size: Int, modifier: Modifier = Modifier) {
    val v = remember { Animatable(0f) }
    LaunchedEffect(Unit) { v.animateTo(1f, tween(1300, easing = { 1 - (1 - it).pow(3) })) }
    Box(modifier) {
        Big1(num(to), size, Modifier.graphicsLayer { alpha = 0f }) // keeps the room and finds the size
        Big1(num(to * v.value), (size * if (num(to).length > 6) 0.8f else 1f).toInt())
    }
}

/** The same bars every time for one [seed]. */
@Composable
private fun Code(seed: Int, tall: Dp) {
    val ink = LocalColors.current.text
    val bars = remember(seed) { var s = seed * 9301 + 49297; List(44) { s = (s * 9301 + 49297) % 233280; val a = s / 233280f; s = (s * 9301 + 49297) % 233280; 0.35f + 0.65f * a to (s / 233280f < 0.22f) } }
    Spacer(Modifier.fillMaxWidth().height(tall).drawBehind {
        val w = (size.width - 43 * 2.dp.toPx()) / 44
        bars.forEachIndexed { i, (h, dim) -> drawRoundRect(ink.copy(alpha = if (dim) 0.35f else 1f), Offset(i * (w + 2.dp.toPx()), size.height * (1 - h)), Size(w, size.height * h), CornerRadius(1.dp.toPx())) }
    })
}

@Composable
private fun Dots(d: Float, gap: Float, color: Color, modifier: Modifier) = Spacer(modifier.fillMaxWidth().height(d.dp).drawBehind {
    val n = ((size.width / density + gap) / (d + gap)).toInt().coerceAtLeast(2)
    val step = (size.width - d * density) / (n - 1)
    for (i in 0 until n) drawCircle(color, d * density / 2, Offset(d * density / 2 + i * step, size.height / 2))
})

private fun handle() = "@${Account.me?.username ?: "you"}"
private fun List<Number>.peak() = indices.maxByOrNull { this[it].toFloat() } ?: 0

// ---------- the story

private enum class Stop { Boarding, Route, Destinations, Flown, Seat, Fly, Landed }

/** A screen that takes the taps itself puts what it does with them here; true: it used the tap. */
private class Hands { var step: ((Int) -> Boolean)? = null }

@Composable
private fun Story(d: YearHeard) {
    val c = LocalColors.current
    val stops = remember(d) { Stop.entries.filter { it != Stop.Fly || d.lists.isNotEmpty() } }
    var i by remember { mutableIntStateOf(0) }
    val hands = remember { Hands() }
    val run = remember { Animatable(0f) }
    fun on(dir: Int) {
        if (hands.step?.invoke(dir) == true) return
        if (dir < 0 && stops[i] == Stop.Landed) return // landed: no way back
        val to = (i + dir).coerceAtLeast(0)
        if (to > stops.lastIndex) Wrap.close() else i = to
    }
    val turn by rememberUpdatedState(::on)
    LaunchedEffect(i) {
        run.snapTo(0f)
        if (stops[i] < Stop.Seat) { run.animateTo(1f, tween(8000, easing = LinearEasing)); i++ } else run.snapTo(1f)
    }
    Column(Modifier.fillMaxSize().background(c.page).pointerInput(Unit) { detectTapGestures { turn(if (it.x < size.width * 0.3f) -1 else 1) } }.statusBarsPadding().padding(top = 8.dp)) {
        Row(Modifier.padding(horizontal = 18.dp), Arrangement.spacedBy(5.dp)) {
            for (j in stops.indices) Box(Modifier.weight(1f).height(6.dp).well(3.dp)) { if (j <= i) Spacer(Modifier.fillMaxHeight().fillMaxWidth(if (j < i) 1f else run.value).background(c.text, CircleShape)) }
        }
        Row(Modifier.padding(horizontal = 18.dp).padding(top = 8.dp, bottom = 10.dp).height(36.dp), verticalAlignment = Alignment.CenterVertically) {
            Words("ZYX AIR WRAP", 19.sp, Modifier.weight(1f), weight = FontWeight.Bold)
            Lab("FLIGHT ${d.year}")
            Box(Modifier.padding(start = 10.dp).size(36.dp).tap("Close") { Wrap.close() }.raised(c, CircleShape), Alignment.Center) { Icon(Glyphs.close, 18.dp, c.text) }
        }
        Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            val s = stops[i]
            val cabin = s == Stop.Seat || s == Stop.Fly
            key(if (cabin) "cabin" else s) {
                if (cabin) Cabin(d, s == Stop.Fly, hands) { i = stops.lastIndex }
                else {
                    hands.step = null
                    Column(Modifier.fillMaxSize().navigationBarsPadding().padding(start = 18.dp, end = 18.dp, bottom = 14.dp)) {
                        when (s) {
                            Stop.Boarding -> Boarding(d)
                            Stop.Route -> Route(d)
                            Stop.Destinations -> Destinations(d)
                            Stop.Flown -> Flown(d)
                            else -> Landed(d)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.Boarding(d: YearHeard) {
    val c = LocalColors.current
    val fly = remember { Animatable(0f) }
    LaunchedEffect(Unit) { fly.animateTo(1f, tween(4600, easing = TURN)) }
    In(0) { Lab("Boarding pass") }
    In(1, Modifier.padding(top = 8.dp)) {
        Column(Modifier.fillMaxWidth().well(22.dp).padding(vertical = 14.dp)) {
            Row(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                Big1(MONTHS[d.legs.first().start.monthValue - 1].take(3).uppercase(), 54)
                Box(Modifier.weight(1f).height(14.dp), Alignment.CenterStart) {
                    Dots(4f, 8f, c.text, Modifier)
                    Spacer(Modifier.fillMaxWidth().height(14.dp).drawBehind { drawCircle(c.mark, 7.dp.toPx(), Offset(7.dp.toPx() + (size.width - 14.dp.toPx()) * fly.value, size.height / 2)) })
                }
                Big1(MONTHS[(Instant.ofEpochMilli(d.top.maxOf { it.last }).atZone(ZoneId.systemDefault()).monthValue.coerceAtLeast(d.legs.last().start.monthValue)) - 1].take(3).uppercase(), 54)
            }
            Row(Modifier.padding(horizontal = 16.dp).padding(top = 14.dp), Arrangement.spacedBy(12.dp)) {
                Avatar(58.dp, null)
                Column(Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f)) { Words("Passenger", 17.sp, color = c.soft); Big1(handle(), 24) }
                        Column(horizontalAlignment = Alignment.End) { Words("Seat", 17.sp, color = c.soft); Big1("1A", 24) }
                    }
                    Words("Top artist", 17.sp, Modifier.padding(top = 8.dp), color = c.soft)
                    Big1(d.artists[0].name, 24, lines = 2)
                }
            }
            Dots(6f, 8f, c.page, Modifier.padding(vertical = 12.dp))
            Column(Modifier.padding(horizontal = 16.dp)) {
                Lab("Time in the air")
                Row(Modifier.padding(top = 2.dp), Arrangement.spacedBy(8.dp), Alignment.Bottom) { Count(d.secs / 60, 92, Modifier.weight(1f, false)); Lab("MIN", Modifier.padding(bottom = 10.dp)) }
            }
        }
    }
    In(2, Modifier.padding(top = 10.dp)) { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Field("Flights", num(d.plays)); Field("Days flown", num(d.days)); Field("Gate", "%02d:00".format(d.hours.peak())) } }
    Spacer(Modifier.weight(1f))
    In(3) {
        Column(Modifier.fillMaxWidth().well().padding(horizontal = 14.dp, vertical = 12.dp)) {
            Lab("In your bag, ${num(d.songs)} songs")
            BoxWithConstraints(Modifier.padding(top = 8.dp)) { val side = minOf(64.dp, (maxWidth - 30.dp) / 6); Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { for (u in d.bag) Pic(u, side, 12.dp) } }
            Spacer(Modifier.height(12.dp))
            Code(11, 38.dp)
        }
    }
}

@Composable
private fun ColumnScope.Route(d: YearHeard) {
    val c = LocalColors.current
    val month = d.cut == "month"
    val n = d.legs.size
    fun long(x: LocalDate) = if (month) MONTHS[x.monthValue - 1] else "${MONTHS[x.monthValue - 1]} ${x.dayOfMonth}"
    In(0) { Lab(if (month) "Your route" else if (d.cut == "week") "Your route, week by week" else "Your route, day by day") }
    In(1, Modifier.padding(top = 4.dp)) { Big1(if (month && n == 12) "12 legs,\none year" else if (n == 1) "One leg,\n${long(d.legs[0].start)}" else "$n legs since\n${long(d.legs[0].start)}", 50, lines = 2) }
    In(2, Modifier.padding(top = 12.dp)) {
        Column(Modifier.fillMaxWidth().well().padding(horizontal = 14.dp, vertical = 10.dp)) {
            d.legs.forEachIndexed { i, m ->
                Row(Modifier.fillMaxWidth().height(26.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                    val has = m.secs > 0
                    Words(MONTHS[m.start.monthValue - 1].take(3).uppercase() + if (month) "" else " %02d".format(m.start.dayOfMonth), 20.sp, Modifier.width(if (month) 44.dp else 74.dp), weight = FontWeight.Bold)
                    if (has) Pic(m.thumb, 22.dp, 6.dp, m.artist.orEmpty()) else Spacer(Modifier.size(22.dp).border(1.5.dp, c.soft, RoundedCornerShape(6.dp)))
                    Words(if (has) m.artist.orEmpty().uppercase() else "LAYOVER", 20.sp, Modifier.weight(1f), color = if (has) c.text else c.soft)
                    if (i == d.busiest) Spacer(Modifier.size(10.dp).background(c.mark, CircleShape))
                    Words(if (has) dur(m.secs) else "–", 20.sp, color = if (has) c.text else c.soft, weight = FontWeight.Bold)
                }
            }
        }
    }
    val most = d.legs.maxOf { it.secs }.coerceAtLeast(1f)
    In(3, Modifier.padding(top = 12.dp)) {
        Row(Modifier.fillMaxWidth().height(34.dp), if (n > 1) Arrangement.SpaceBetween else Arrangement.Start, Alignment.CenterVertically) {
            d.legs.forEachIndexed { i, m -> Spacer(Modifier.size(if (m.secs > 0) (8 + 18 * m.secs / most).dp else 5.dp).background(if (i == d.busiest) c.mark else if (m.secs > 0) c.text else c.soft, CircleShape)) }
        }
    }
    if (n <= 8) In(4, Modifier.padding(top = 12.dp)) {
        val top = d.weekdays.peak()
        val tall = d.weekdays.max().coerceAtLeast(1f)
        Column(Modifier.fillMaxWidth().well().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Lab("Your flying days")
            Row(Modifier.padding(top = 6.dp).height(46.dp), Arrangement.spacedBy(8.dp), Alignment.Bottom) { d.weekdays.forEachIndexed { i, v -> Spacer(Modifier.weight(1f).height((46 * v / tall).coerceAtLeast(4f).dp).background(if (i == top) c.mark else c.text.copy(alpha = if (v > 0) 1f else 0.3f), RoundedCornerShape(5.dp))) } }
            Row(Modifier.padding(top = 3.dp), Arrangement.spacedBy(8.dp)) { WEEK.forEachIndexed { i, w -> Words(w.take(2).uppercase(), 15.sp, Modifier.weight(1f), color = if (i == top) c.text else c.soft, weight = if (i == top) FontWeight.Bold else FontWeight.Normal, align = TextAlign.Center) } }
            Words("Mostly a ${WEEK[top]} flyer", 20.sp, Modifier.padding(top = 4.dp), weight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.weight(1f))
    if (n > 1 && d.busiest >= 0) In(4) { Lab("Busiest leg: ${if (d.cut == "week") "the week of " else ""}${long(d.legs[d.busiest].start)}, ${words(d.legs[d.busiest].secs)}", lines = 2) }
}

@Composable
private fun ColumnScope.Destinations(d: YearHeard) {
    val c = LocalColors.current
    In(0) { Lab("Top destinations") }
    In(1, Modifier.padding(top = 4.dp, bottom = 5.dp)) { Big1("Where you kept\nlanding", 50, lines = 2) }
    d.artists.forEachIndexed { i, a ->
        In(2 + i, Modifier.padding(top = 9.dp)) {
            Row(Modifier.fillMaxWidth().well(18.dp).padding(horizontal = 12.dp, vertical = 9.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Pic(Artists.picture(a.name) ?: a.thumb, 50.dp, 25.dp, a.name)
                Big1(code(a.name), 32, Modifier.width(58.dp))
                Column(Modifier.weight(1f)) {
                    Big1(a.name, 22)
                    Row(Modifier.padding(top = 3.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                        val f = (a.secs / d.artists[0].secs * 12).roundToInt().coerceAtLeast(1)
                        Row(Modifier.weight(1f).clipToBounds(), Arrangement.spacedBy(3.dp)) { repeat(12) { Spacer(Modifier.size(7.dp).background(if (it < f) (if (i == 0) c.mark else c.text) else c.card, CircleShape)) } }
                        Words("${num(a.secs / 60)} min", 18.sp, color = c.soft)
                    }
                }
            }
        }
    }
    if (d.more.isNotEmpty()) In(7, Modifier.padding(top = 10.dp)) {
        Column(Modifier.fillMaxWidth().well(18.dp).padding(horizontal = 14.dp, vertical = 9.dp)) {
            Lab("Also on the route, ${num(d.artistCount)} artists in all")
            Words(d.more.joinToString(", "), 20.sp, Modifier.padding(top = 2.dp), weight = FontWeight.Bold, lines = 2)
        }
    }
    Spacer(Modifier.weight(1f))
    In(8) { Lab("${listOf("One artist", "Two artists", "Three artists", "Four artists", "Five artists")[d.artists.size - 1]}, ${(d.share * 100).roundToInt()}% of your air time", lines = 2) }
}

@Composable
private fun ColumnScope.Flown(d: YearHeard) {
    val c = LocalColors.current
    val o = d.top[0]
    val holds by produceState<List<Pair<String, String?>>>(emptyList()) { val ids = Library.holding(o.song); value = Library.playlists.filter { it.id in ids }.take(3).map { it.title to it.thumb } }
    In(0) { Lab("Most flown route") }
    In(1, Modifier.padding(top = 8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Pic(o.song.thumb, 96.dp, 20.dp, o.song.title)
            Column(Modifier.weight(1f)) { if (o.song.artist.isNotEmpty()) Lab(o.song.artist); Big1(o.song.title, 46, lines = 2) }
        }
    }
    In(2, Modifier.padding(top = 10.dp)) { Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) { Count(o.plays.toFloat(), 92); Lab(if (o.plays == 1) "FLIGHT" else "FLIGHTS", Modifier.padding(bottom = 10.dp)) } }
    if (holds.isNotEmpty()) In(3, Modifier.padding(top = 8.dp)) {
        Column {
            Lab(if (holds.size == 1) "On board in one of your playlists" else "On board in ${if (holds.size == 2) "two" else "three"} of your playlists")
            if (holds.size == 1) Row(Modifier.padding(top = 8.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) { Pic(holds[0].second, 96.dp, 16.dp, holds[0].first); Big1(holds[0].first, 46, Modifier.weight(1f), lines = 2) }
            else BoxWithConstraints(Modifier.padding(top = 8.dp)) { val side = minOf(124.dp, (maxWidth - 20.dp) / 3); Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { for ((t, u) in holds) Column(Modifier.width(side)) { Pic(u, side, 14.dp, t); Words(t, 17.sp, Modifier.padding(top = 5.dp)) } } }
        }
    }
    In(4, Modifier.padding(top = 10.dp)) { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Field("First flight", day(o.first)); Field("Latest", day(o.last)); Field("In the air", "${num(max(1f, o.secs / 60))} min") } }
    Spacer(Modifier.weight(1f))
    In(4) {
        val most = d.topHours.max().coerceAtLeast(1)
        val peak = d.topHours.peak()
        Column(Modifier.fillMaxWidth().well().padding(horizontal = 14.dp, vertical = 12.dp)) {
            Lab("When you played it, 24 hours")
            for (from in listOf(0, 12)) {
                Row(Modifier.padding(top = 5.dp).height(24.dp), verticalAlignment = Alignment.CenterVertically) { for (h in from until from + 12) Box(Modifier.weight(1f), Alignment.Center) { val v = d.topHours[h]; Spacer(Modifier.size((5 + 15f * v / most).dp).background(if (h == peak && v > 0) c.mark else c.text.copy(alpha = if (v > 0) 1f else 0.3f), CircleShape)) } }
                Row { for (h in from until from + 12) Words(if (h % 2 == 0) "%02d".format(h) else " ", 14.sp, Modifier.weight(1f), color = c.soft, align = TextAlign.Center) }
            }
            Words("Mostly ${when (part(peak)) { "night" -> "a night"; "morning" -> "a morning"; "afternoon" -> "an afternoon"; else -> "an evening" }} flight: peak at ${"%02d".format(peak)}:00", 22.sp, Modifier.padding(top = 8.dp), weight = FontWeight.Bold, lines = 2)
        }
    }
}

@Composable
private fun ColumnScope.Landed(d: YearHeard) {
    val c = LocalColors.current
    val clock = remember { Animatable(0f) }
    LaunchedEffect(Unit) { clock.animateTo(1100f, tween(1100, easing = LinearEasing)) }
    In(0) { Lab("Arrival") }
    BoxWithConstraints(Modifier.padding(top = 2.dp).semantics { heading(); contentDescription = "Landed" }) {
        val size = minOf(96f, maxWidth.value / 2.95f)
        Row { "LANDED".forEachIndexed { i, ch -> Words("$ch", size.sp, Modifier.height((size * 0.98f).dp).graphicsLayer {
            val e = 1 - (1 - ((clock.value - i * 90) / 550).coerceIn(0f, 1f)).pow(3)
            alpha = ((clock.value - i * 90) / 180).coerceIn(0f, 1f)
            translationX = 420 * density * (1 - e)
            rotationZ = 14 * (1 - e)
        }, weight = FontWeight.Bold) } }
    }
    In(12, Modifier.padding(top = 10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(84.dp, null)
            Column(Modifier.weight(1f)) {
                Big1(handle(), 30)
                Lab(when (part(d.hours.peak())) { "night" -> "Night owl class"; "morning" -> "Early bird class"; "afternoon" -> "Daylight class"; else -> "Sunset class" }, lines = 2)
            }
            Column(Modifier.size(124.dp).graphicsLayer { rotationZ = -12f }.drawBehind { val n = 40; for (i in 0 until n) { val a = i * 2 * PI / n; drawCircle(c.mark, 2.dp.toPx(), center + Offset((cos(a) * (size.width / 2 - 2.dp.toPx())).toFloat(), (sin(a) * (size.width / 2 - 2.dp.toPx())).toFloat())) } }, Arrangement.Center, Alignment.CenterHorizontally) {
                Words("ZYX AIR", 20.sp, Modifier.height(20.dp), color = c.mark, weight = FontWeight.Bold)
                Big1("${d.year}", 40, color = c.mark)
                Words("ARRIVED", 20.sp, Modifier.height(24.dp), color = c.mark, weight = FontWeight.Bold)
            }
        }
    }
    @Composable fun two(i: Int, top: Dp, content: @Composable RowScope.() -> Unit) = In(12 + i, Modifier.padding(top = top)) { Row(horizontalArrangement = Arrangement.spacedBy(10.dp), content = content) }
    two(1, 14.dp) { Field("Minutes", num(d.secs / 60)); Field("Songs", num(d.songs)) }
    two(2, 10.dp) { Field("Top artist", d.artists[0].name, true); Field("Longest streak", "${d.streak} ${if (d.streak == 1) "day" else "days"}") }
    two(3, 10.dp) { Field("Top song", d.top[0].song.title, true); Field("Days flown", num(d.days)) }
    d.lists.firstOrNull()?.let { l ->
        In(15, Modifier.padding(top = 10.dp)) {
            Row(Modifier.fillMaxWidth().well(18.dp).padding(horizontal = 12.dp, vertical = 9.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Pic(l.thumb, 56.dp, 12.dp, l.title, l.kind == "liked")
                Column(Modifier.weight(1f)) { Words("Most played playlist", 17.sp, color = c.soft); Words(nameOf(l.title, l.kind), 26.sp, weight = FontWeight.Bold) }
                Column(horizontalAlignment = Alignment.End) { Words("Plays", 17.sp, color = c.soft); Words(num(l.plays), 26.sp, weight = FontWeight.Bold) }
            }
        }
    }
    Spacer(Modifier.weight(1f))
    In(16) { Column(Modifier.fillMaxWidth().well().padding(horizontal = 14.dp, vertical = 12.dp)) { Code(23, 30.dp); Words("See you on the next flight.", 22.sp, Modifier.padding(top = 8.dp), weight = FontWeight.Bold) } }
}

private fun nameOf(title: String, kind: String) = title.ifEmpty { if (kind == "liked") "Liked Songs" else "Playlist" }

// ---------- the plane: one flat drawing, 520 by 244; its middle window is the window of the window seat

private fun p(d: String) = PathParser().parsePathString(d).toPath()
private val LOGO_ROWS: List<List<Int>> = listOf(listOf<Int>(0, 1, 2, 3, 4, 6, 10), listOf<Int>(4, 6, 10), listOf<Int>(3, 7, 9), listOf<Int>(2, 8), listOf<Int>(1, 7, 9), listOf<Int>(0, 6, 10), listOf<Int>(0, 1, 2, 3, 4, 6, 10), listOf<Int>(), listOf<Int>(1, 2, 3, 6), listOf<Int>(0, 4, 6), listOf<Int>(0, 4, 6), listOf<Int>(0, 1, 2, 3, 4, 6), listOf<Int>(0, 4, 6), listOf<Int>(0, 4, 6), listOf<Int>(0, 4, 6, 7, 8, 9, 10))
private object Plane {
    val hull = p("M26 86 C60 70 100 58 150 56 H380 C440 56 500 72 502 104 C504 134 450 152 390 152 H190 C120 152 60 120 30 100 C24 96 22 90 26 86 Z")
    val wing = p("M224 137.4 C277.4 136.1 331.4 132.3 382 125.8 Q398.9 123.6 383.2 139.1 C346 176 222 226 134 239 C118 241 112 229 122 219 C150 193 182 164 204 148 C211 143 217 138.5 224 137.4 Z")
    val tail = p("M97 102 C93 96 70 94 50 96 C28 99 10 107 6 113 C3 119 10 122 18 120 C46 116 78 112 93 108 C98 107 99 104 97 102 Z")
    val visor = p("M415 90 C421 79 437 67 452 58 L524 58 L524 76 C496 84 452 94 428 98 C421 99 414 96 415 90 Z")
    val well = p("M107 67 C118 64 130 64 141 67 C144.5 68 146 70 146 73 V103 C146 106 144.5 108 141 109 C130 112 118 112 107 109 C103.5 108 102 106 102 103 V73 C102 70 103.5 68 107 67 Z")
    val fin = p("M50 82 C38 60 30 32 34 15 C36 6 48 3 55 10 C78 30 98 52 112 66 Z")
    val finShade = p("M50 82 C38 60 30 32 34 15 C35 10 39 7 43 7 C40 30 50 58 66 78 Z")
    val finLight = p("M49 17 C53 14 58 16 61 21 C69 35 79 49 90 61 C76 54 60 40 49 17 Z")
    val finFoot = p("M50 82 L112 66 C106 60 100 54 96 50 C82 60 64 68 46 73 Z")
    val shine = p("M120 63 C210 59 330 59 404 63 C330 66 210 66 120 63 Z")
    val belly = p("M0 126 C150 148 380 140 520 98 V230 H0 Z")
    val belly2 = p("M0 141 C150 163 380 155 520 113 V230 H0 Z")
    val line = p("M0 119 C150 141 380 133 520 91")
    val line2 = p("M0 123.6 C150 145.6 380 137.6 520 95.6")
    val flap = p("M336 150 C294 178 228 206 158 224")
    // the ZX AL of the app in dots, closing up toward the top and the bottom as on a round body
    val logo = LOGO_ROWS.flatMapIndexed { r, cols -> val wrap = 34 * PI / 180; val th = (r - 7) / 7.0 * wrap; cols.map { Triple((124 + (it - 5) * 2.55).toFloat(), (88 + 15.2 * sin(th) / sin(wrap)).toFloat(), (1.08 * cos(th)).toFloat()) } }
    const val W = 520f
    const val H = 244f
    val glass = Rect(270f, 67f, 296f, 101.711f)
}

private fun DrawScope.plane(c: Colors) {
    val dark = c.dark
    val body = if (dark) Color(0xFFF2F2EE) else Color(0xFFFBFBFA)
    val shade = if (dark) Color(0xFFDADAD4) else Color(0xFFE6E6E2)
    val slat = if (dark) Color(0xFFBDBDB7) else Color(0xFFCFCFCA)
    val under = if (dark) Color(0xFFBDBDB7) else Color(0xFFD5D5D1)
    val liv = if (dark) Color(0xFF7A8490) else Color(0xFF6B7480)
    val liv2 = if (dark) Color(0xFF667079) else Color(0xFF59616C)
    val red2 = if (dark) Color(0xFFC9342B) else Color(0xFFA8231B)
    val frame = c.card
    scale(size.width / Plane.W, size.width / Plane.W, Offset.Zero) {
        drawPath(Plane.fin, c.mark)
        drawPath(Plane.finShade, red2)
        drawPath(Plane.finLight, Color.White, 0.2f)
        drawPath(Plane.finFoot, red2, 0.35f)
        drawPath(Plane.hull, Brush.verticalGradient(0f to body, 0.55f to body, 1f to shade, startY = 56f, endY = 130f))
        clipPath(Plane.hull) {
            drawPath(Plane.shine, Color.White)
            drawPath(Plane.belly, liv)
            drawPath(Plane.belly2, liv2)
            drawPath(Plane.line, c.mark, style = Stroke(8f))
            drawPath(Plane.line2, red2, style = Stroke(2f))
            drawPath(Plane.visor, frame, style = Stroke(3.5f, join = StrokeJoin.Round))
            drawPath(Plane.visor, Color(0xFF2F343B))
            rotate(-12f, Offset(444f, 84f)) { drawOval(Color.White, Offset(433f, 81f), Size(22f, 6f), 0.9f) }
        }
        for (x in listOf(174f, 222f, 270f, 318f, 366f)) {
            for ((dy, e, o) in listOf(Triple(0.5f, 0.35f, 0.06f), Triple(1f, 0.75f, 0.05f), Triple(1.5f, 1.15f, 0.04f), Triple(2f, 1.6f, 0.03f))) drawRoundRect(Color.Black, Offset(x - 1.742f - e, 67f - 1.742f - e + dy), Size(26f + 2 * (1.742f + e), 34.711f + 2 * (1.742f + e)), CornerRadius(12.33f + e), alpha = o)
            drawRoundRect(frame, Offset(x - 1.742f, 65.258f), Size(29.484f, 38.195f), CornerRadius(12.33f))
            drawRoundRect(if (x == 270f) Color(0xFF222222) else shade, Offset(x, 67f), Size(26f, 34.711f), CornerRadius(10.722f))
            if (x != 270f) {
                for (y in listOf(78f, 87f)) drawLine(slat, Offset(x + 3, y), Offset(x + 23, y), 1.4f, StrokeCap.Round)
                drawRoundRect(slat, Offset(x + 9, 94f), Size(8f, 3f), CornerRadius(1.5f))
            }
        }
        rotate(-3f, Offset(124f, 88f)) {
            translate(0f, 1f) { drawPath(Plane.well, Color.White) }
            drawPath(Plane.well, shade)
            clipPath(Plane.well) { translate(0.7f, 1.5f) { drawPath(Plane.well, Color.Black, 0.17f, Stroke(3.2f)) } }
            for ((x, y, r) in Plane.logo) drawOval(Color(0xFF2F343B), Offset(x - 1.08f, y - r), Size(2.16f, 2 * r))
            drawCircle(c.mark, 1.3f, Offset(141f, 71.5f))
        }
        drawPath(Plane.tail, under)
        clipPath(Plane.tail) { translate(1f, -4f) { drawPath(Plane.tail, body) } }
        drawPath(Plane.wing, liv2)
        clipPath(Plane.wing) {
            translate(-4f, -7f) { drawPath(Plane.wing, Brush.linearGradient(listOf(body, shade), Offset(380f, 130f), Offset(130f, 240f))) }
            drawPath(Plane.flap, slat, 0.7f, Stroke(1.4f, cap = StrokeCap.Round))
        }
    }
}

private fun seg(v: Float, a: Float, b: Float) = ((v - a) / (b - a)).coerceIn(0f, 1f)
private fun io(x: Float) = if (x < 0.5f) 4 * x * x * x else 1 - (-2 * x + 2).pow(3) / 2
private fun out(x: Float) = 1 - (1 - x).pow(3)

/** A flat cloud: a pill with two bumps, shaded along its underside. */
private fun DrawScope.cloud(x: Float, y: Float, w: Float, h: Float, a: Color, b: Color, alpha: Float) {
    drawCircle(a, w * 0.22f, Offset(x + w * 0.36f, y + 0.1f * w - w * 0.1f), alpha)
    drawCircle(a, w * 0.17f, Offset(x + w * 0.65f, y + w * 0.017f), alpha)
    drawRoundRect(b, Offset(x, y), Size(w, h), CornerRadius(h / 2), alpha = alpha)
    clipPath(Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(x, y, x + w, y + h, h / 2, h / 2)) }) { drawRoundRect(a, Offset(x, y - 8 * density), Size(w, h), CornerRadius(h / 2), alpha = alpha) }
}

private const val OPEN = -0.86f // how far up the shade rests
private const val WIND = 520f
private const val DASH = 750f

/** The window seat with the three songs flown most; from it the view goes out to the whole plane, which flies over the lists played most. */
@Composable
private fun Cabin(d: YearHeard, flying: Boolean, hands: Hands, onLand: () -> Unit) {
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val land by rememberUpdatedState(onLand)
    var k by remember { mutableIntStateOf(0) }
    var at by remember { mutableIntStateOf(0) }
    val shade = remember { Animatable(0f) }
    val fly = remember { Animatable(0f) }
    val track = remember { Animatable(0f) }
    val leave = remember { Animatable(0f) }
    var busy by remember { mutableStateOf(false) }
    var root by remember { mutableStateOf(Offset.Zero) }
    var glass by remember { mutableStateOf(Rect(80f, 300f, 400f, 720f)) }
    val rank = listOf(c.mark, if (c.dark) Color(0xFFFFB627) else Color(0xFFE39A12), if (c.dark) Color(0xFF5B93FF) else Color(0xFF2F6BDE))
    LaunchedEffect(Unit) { delay(350); shade.animateTo(OPEN, tween(700, easing = EASE)) }
    LaunchedEffect(flying) {
        if (flying) { at = 0; track.snapTo(0f); fly.animateTo(1f, tween(1700, easing = LinearEasing)) } else if (fly.value > 0f) fly.animateTo(0f, tween(1300, easing = LinearEasing))
    }
    fun show(to: Int) {
        if (busy) return
        busy = true
        scope.launch {
            shade.animateTo(0f, tween(260))
            k = to
            delay(220)
            shade.animateTo(OPEN, tween(520, easing = EASE))
            busy = false
        }
    }
    val sky = rememberInfiniteTransition(label = "sky")
    val far = sky.animateFloat(0f, 1f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "far")
    val gust = sky.animateFloat(0f, 1f, infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "gust")
    val bob = sky.animateFloat(0f, 1f, infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart), label = "bob")
    BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned { root = it.boundsInWindow().topLeft }) {
        val wide = maxWidth.value
        val high = maxHeight.value
        val flyW = minOf(330f, wide - 60)
        val homeX = (wide - flyW) / 2
        val homeY = 96f
        val gone = WIND + DASH
        hands.step = hands@{ dir ->
            if (leave.value > 0f) return@hands true
            if (flying) {
                if (fly.value < 1f) return@hands true
                val to = at + dir
                if (to < 0) return@hands false
                if (to > d.lists.lastIndex) { scope.launch { leave.animateTo(gone + 1000, tween((gone + 1000).toInt(), easing = LinearEasing)); land() }; return@hands true }
                at = to
                scope.launch { track.animateTo(to.toFloat(), tween(1100, easing = TURN)) }
                return@hands true
            }
            if (fly.value > 0f) return@hands true
            val to = k + dir
            if (to !in d.top.indices) return@hands false
            show(to)
            true
        }
        val o = d.top[k]
        val frameW = minOf(260f, (wide - 36) * 0.62f)
        val innerW = frameW - 26
        val innerH = innerW * 4 / 3
        // ---- the seat
        if (fly.value < 1f) Column(Modifier.fillMaxSize().navigationBarsPadding().padding(start = 18.dp, end = 18.dp, bottom = 14.dp)) {
            val up = Modifier.graphicsLayer { translationY = -280 * density * io(seg(fly.value, 0f, 0.36f)) }
            val down = Modifier.graphicsLayer { translationY = (high + 60) * density * io(seg(fly.value, 0f, 0.36f)) }
            In(0, up) { Lab("Window seat") }
            In(1, up.padding(top = 4.dp)) { Big1("One last look\noutside", 50, lines = 2) }
            In(2, Modifier.padding(top = 14.dp).align(Alignment.CenterHorizontally)) {
                Box(Modifier.graphicsLayer { alpha = 1 - seg(fly.value, 0.14f, 0.28f) }.raised(c, RoundedCornerShape(92.dp)).padding(13.dp)) {
                    Box(
                        Modifier.size(innerW.dp, innerH.dp).onGloballyPositioned { if (fly.value == 0f) glass = it.boundsInWindow() }.clip(RoundedCornerShape(80.dp)).background(Color(0xFF222222)).semantics { contentDescription = "Pull the shade for the next song" }
                            .pointerInput(d) { detectTapGestures { if (!flying) show((k + 1) % d.top.size) } }
                            .pointerInput(d) { detectVerticalDragGestures(onDragEnd = { if (!busy) { if (shade.value > OPEN * 0.5f) show((k + 1) % d.top.size) else scope.launch { shade.animateTo(OPEN, tween(260, easing = EASE)) } } }) { ch, by -> ch.consume(); if (!busy) scope.launch { shade.snapTo((shade.value + by / size.height).coerceIn(OPEN, 0f)) } } },
                    ) {
                        Picture(o.song.thumb, 720)
                        Box(Modifier.fillMaxSize().graphicsLayer { translationY = shade.value * size.height }.background(Color(0xFFE8E8E5)).drawBehind { var y = 11.dp.toPx(); while (y < size.height - 24.dp.toPx()) { drawLine(Color(0xFFD9D9D5), Offset(0f, y), Offset(size.width, y), 1.dp.toPx()); y += 12.dp.toPx() } }.padding(bottom = 12.dp), Alignment.BottomCenter) { Spacer(Modifier.size(62.dp, 12.dp).background(Color(0xFFFBFBFA), CircleShape)) }
                    }
                }
            }
            In(3, down.padding(top = 14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.size(14.dp).background(rank[k], CircleShape))
                    Column(Modifier.weight(1f)) { Big1(o.song.title, 42); Lab(listOf(o.song.artist, "${num(o.plays)} ${if (o.plays == 1) "flight" else "flights"}").filter { it.isNotEmpty() }.joinToString(", ")) }
                    Big1("${k + 1}", 84, color = rank[k])
                }
            }
            In(4, down.padding(top = 12.dp)) { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Field("Rank", "#${k + 1}"); Field("In the air", "${num(max(1f, o.secs / 60))} min"); Field("Latest", day(o.last)) } }
            Spacer(Modifier.weight(1f))
            In(4, down.fillMaxWidth()) { Lab(if (k < d.top.lastIndex) "Tap right for the next view" else if (d.lists.isNotEmpty()) "Tap right to fly out" else "Tap right to land", Modifier.fillMaxWidth(), align = TextAlign.Center) }
        }
        // ---- the flight
        if (flying || fly.value > 0f) {
            val a = if (c.dark) Color(0xFF34343A) else Color(0xFFFBFBFA)
            val b = if (c.dark) Color(0xFF1F1F23) else Color(0xFFDFDFDC)
            fun DrawScope.lane(y: Float, turns: Int, alpha: Float, vararg l: Triple<Float, Float, Float>) {
                val shift = 780 * ((far.value * turns) % 1f)
                for (j in 0..1) for ((x, w, h) in l) cloud((x + j * 780 - shift) * density, y * density, w * density, h * density, a, b, alpha)
            }
            val under = homeY + flyW * Plane.H / Plane.W + 22
            Spacer(Modifier.fillMaxSize().graphicsLayer { alpha = seg(fly.value, 0.05f, 0.4f) }.drawBehind { lane(homeY - 22, 2, 0.55f, Triple(60f, 120f, 34f), Triple(520f, 90f, 34f)) })
            // the lists: a row as wide as three screens; the plane stays, the row moves under it
            val u = ((high - under - 96) / 290).coerceIn(0.62f, 1f)
            for ((i, l) in d.lists.withIndex()) Box(Modifier.fillMaxSize().graphicsLayer {
                translationX = (i - track.value) * size.width
                translationY = under * density + (high + 80) * density * (1 - io(seg(fly.value, 0.5f, 0.94f)) + io(seg(leave.value, 0f, 520f)))
            }.padding(horizontal = 18.dp)) {
                Big1("${i + 1}", (150 * u).toInt(), Modifier.align(Alignment.TopEnd).offset(y = (-26 * u).dp), rank[i])
                Column {
                    Box(Modifier.padding(start = 20.dp, top = 6.dp).graphicsLayer { rotationZ = -4f }) { Pic(l.thumb, (150 * u).dp, (25 * u).dp, nameOf(l.title, l.kind), l.kind == "liked") }
                    Spacer(Modifier.offset(y = (-24).dp).size((190 * u).dp, 44.dp).drawBehind { cloud(0f, 6 * density, size.width, 38 * density, c.card, c.sunk, 1f) })
                    Big1(nameOf(l.title, l.kind), (46 * u).toInt())
                    Lab("${num(l.plays)} ${if (l.plays == 1) "flight" else "flights"}, ${words(l.secs)}")
                }
            }
            Spacer(Modifier.fillMaxSize().graphicsLayer { alpha = seg(fly.value, 0.05f, 0.4f) }.drawBehind {
                lane(under + 54 * u, 3, 1f, Triple(250f, 150f, 40f), Triple(640f, 110f, 34f))
                lane(under + 150 * u, 5, 1f, Triple(40f, 180f, 44f), Triple(470f, 120f, 36f))
                lane(high - 20, 7, 1f, Triple(20f, 220f, 50f), Triple(430f, 160f, 42f))
                val w = seg(fly.value, 0.7f, 0.95f)
                for ((q, m) in listOf(listOf(18f, 54f, 7f, 0f, 0f), listOf(42f, 34f, 5f, 0.5f, 1f), listOf(80f, 70f, 8f, 0.3f, 0f), listOf(132f, 44f, 5f, 0.8f, 1f), listOf(156f, 60f, 4f, 0.2f, 1f), listOf(-6f, 30f, 5f, 0.9f, 0f)).withIndex()) {
                    val z = (gust.value * m[2] + m[3] + seg(leave.value, 0f, 1300f) * 4 + q * 0f) % 1f
                    drawRoundRect(c.soft, Offset((wide + 40 - z * (wide + 180)) * density, (homeY + m[0] * flyW / 330) * density), Size(m[1] * density, 4 * density), CornerRadius(2 * density), alpha = w * if (m[4] > 0) 0.28f else 0.5f)
                }
                // the smoke: small puffs while it pulls back, then one every few moments of the dash; at last they swell over the screen
                val t = leave.value
                if (t > 0) {
                    val dash = wide - homeX + 70
                    fun tail(x: Float) = homeX + 10 * flyW / Plane.W + if (x < WIND) -52 * out(seg(x, 0f, 500f)) else -52 + (dash + 52) * seg(x, WIND, gone).pow(2.6f)
                    var n = 0
                    fun puff(t0: Float, dd: Float, dy: Float) {
                        val pop = out(seg(t, t0, t0 + 260))
                        val swell = io(seg(t, gone + n * 14, gone + n * 14 + 620))
                        val r = dd / 2 * pop * (1 + (1.85f * max(wide, high) / dd - 1) * swell)
                        if (r > 0) drawCircle(if (n % 2 == 1) b else a, r * density, Offset(tail(t0) * density, (homeY + 115 * flyW / Plane.W + dy) * density))
                        n++
                    }
                    var t0 = 110f
                    while (t0 < WIND) { puff(t0, 30f + n * 5, 0f); t0 += 110 }
                    t0 = WIND
                    while (t0 < gone && n < 26) { if (tail(t0) < wide + 14) puff(t0, minOf(150f, 64f + n * 5), ((n % 3) - 1) * 9f); t0 += 30 }
                }
            })
            // the plane is laid out three times as large and drawn smaller, so it stays sharp while its window fills the seat's
            val base = flyW * 3
            val unit = base / Plane.W
            val s0 = innerW / (Plane.glass.width * unit)
            Box(Modifier.graphicsLayer {
                val f = fly.value
                val z = io(seg(f, 0f, 0.9f))
                val s = s0 + (1f / 3 - s0) * z
                val t = leave.value
                val cruise = if (f >= 1f) 1 - seg(t, 0f, 200f) else 0f
                val w = bob.value * 2 * PI.toFloat()
                val back = out(seg(t, 0f, 500f))
                val dash = seg(t, WIND, gone).pow(2.6f)
                val x0 = (glass.left - root.x) / density - Plane.glass.left * unit * s0
                val y0 = (glass.top - root.y) / density - Plane.glass.top * unit * s0
                transformOrigin = TransformOrigin(0f, 0f)
                alpha = seg(f, 0.1f, 0.24f)
                translationX = (x0 + (homeX - x0) * z + cruise * 3 * sin(w) + if (t < WIND) -52 * back else -52 + (wide - homeX + 70 + 52) * dash) * density
                translationY = (y0 + (homeY - y0) * z - cruise * 4.5f * (1 - cos(w)) + 4 * back - 22 * dash) * density
                rotationZ = cruise * 0.8f * sin(w + 1.2f) + 2.5f * back * (1 - seg(t, WIND, WIND + 200)) - 5 * seg(t, WIND, WIND + 200)
                scaleX = s
                scaleY = s
            }) {
                Box(Modifier.androidSize(base, base * Plane.H / Plane.W)) {
                    Spacer(Modifier.fillMaxSize().drawBehind { plane(c) })
                    Box(Modifier.offset((Plane.glass.left * unit).dp, (Plane.glass.top * unit).dp).size((Plane.glass.width * unit).dp, (Plane.glass.height * unit).dp).clip(RoundedCornerShape((10.722f * unit).dp))) {
                        Picture(o.song.thumb, 544)
                        Spacer(Modifier.fillMaxWidth().fillMaxHeight(1 + OPEN).background(Color(0xFFE8E8E5)))
                    }
                }
            }
            Column(Modifier.padding(horizontal = 18.dp).graphicsLayer { translationY = -170 * density * (1 - io(seg(fly.value, 0.5f, 0.86f)) + io(seg(leave.value, 0f, 500f))) }) {
                Lab("Now passing")
                Big1("Your most\nplayed playlists", 34, lines = 2)
            }
            Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 14.dp).graphicsLayer { translationY = 200 * density * (1 - io(seg(fly.value, 0.56f, 0.92f)) + io(seg(leave.value, 0f, 420f))) }, Arrangement.spacedBy(18.dp), Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { for (i in d.lists.indices) Spacer(Modifier.size(10.dp).then(if (i == at) Modifier.background(c.mark, CircleShape) else Modifier.well(5.dp))) }
                Lab(if (at == d.lists.lastIndex) "Tap right to land" else "Tap right for the next one")
            }
            Spacer(Modifier.fillMaxSize().graphicsLayer { alpha = seg(leave.value, gone + 740, gone + 960) }.background(c.page))
        }
    }
}

/** Larger than the screen: its own size whatever room there is. */
private fun Modifier.androidSize(w: Float, h: Float): Modifier = layout { m, _ ->
    val k = androidx.compose.ui.unit.Constraints.fixed((w * density).roundToInt(), (h * density).roundToInt())
    val p = m.measure(k)
    layout(0, 0) { p.place(0, 0) }
}

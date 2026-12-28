package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Repeat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private val INK = Color(0xFFF3EEE8)
private val INK2 = Color(0xADFFFFFF)
private val FROST = Color(0x57080810)
private val HAIR = Color(0x1FFFFFFF)
private const val EDGE = 14f

/** The volume as an upright line: hold it and move. */
@Composable
internal fun TallVolume(modifier: Modifier, fill: Color, track: Color, wide: Float = 6f) {
    var level by remember { mutableFloatStateOf(Now.volume) }
    LaunchedEffect(Sheet.up) { if (Sheet.up) level = Now.volume }
    Spacer(modifier.semantics {
        contentDescription = say("Âm lượng", "Volume")
        progressBarRangeInfo = ProgressBarRangeInfo(level, 0f..1f)
        setProgress { level = it.coerceIn(0f, 1f); Now.volume = level; true }
    }.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown()
            down.consume()
            val was = level
            while (true) {
                val c = awaitPointerEvent().changes.first()
                level = (was - (c.position.y - down.position.y) / size.height).coerceIn(0f, 1f)
                Now.volume = level
                c.consume()
                if (!c.pressed) break
            }
        }
    }.drawBehind {
        val x = size.width / 2
        val r = wide * density / 2
        drawLine(track, Offset(x, r), Offset(x, size.height - r), 2 * r, StrokeCap.Round)
        if (level > 0) drawLine(fill, Offset(x, size.height - r - (size.height - 2 * r) * level), Offset(x, size.height - r), 2 * r, StrokeCap.Round)
    })
}

/** Where the record and its time line are: a for the record in the corner, b for the record at the top over the words. */
private class Geo(val w: Float, val h: Float, top: Float, foot: Float) {
    val big = min(w * 1.46f, h - 270 - foot * 0.5f)
    val r = big + 18
    val rt = r + 14
    val rim = top + 96
    private fun cut(s: Float, e: Float) = (s + (e - s) * 0.125f) to (e - (e - s) * 0.125f)
    private fun half(q: Float) = asin(min(1f, (w / 2 - EDGE) / q))
    private val quarter = (PI / 2).toFloat()
    val a = cut(acos(EDGE / r), acos(min(1f, (w - EDGE) / r)))
    val b = cut(quarter + half(r), quarter - half(r))
    val ta = cut(acos(EDGE / rt), acos(min(1f, (w - EDGE) / rt)))
    val tb = cut(quarter + half(rt), quarter - half(rt))
    val left = r * sin(acos(EDGE / r))
    val low = rim + 18
    fun cx(k: Float) = w / 2 * k
    fun cy(k: Float) = (rim - big) * k
}
private fun mix(a: Float, b: Float, k: Float) = a + (b - a) * k

/** The Vinyl player (ZYX Lab, src/screens/VinylPlayer.tsx, upright): a huge record in the upper left corner whose label is the cover, the time along its rim. A swipe up lifts it to the top and brings the words. */
@Composable
fun VinylPlayer() = BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
    val song = Now.song ?: return@BoxWithConstraints
    val scope = rememberCoroutineScope()
    val u = LocalDensity.current.density
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    val foot = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value
    val w = maxWidth.value
    val h = maxHeight.value
    val g = remember(w, h, top, foot) { Geo(w, h, top, foot) }
    val lp = remember { Animatable(0f) }
    var words by remember { mutableStateOf(false) }
    var queue by remember { mutableStateOf(false) }
    fun show(on: Boolean) { words = on; scope.launch { lp.animateTo(if (on) 1f else 0f, tween(520, easing = CubicBezierEasing(0.25f, 0.8f, 0.25f, 1f))) } }
    LaunchedEffect(Sheet.up) { if (!Sheet.up) { queue = false; words = false; delay(400); lp.snapTo(0f) } }
    val found = rememberLyrics(song, Sheet.up)
    val at by rememberAt()
    var held by remember { mutableFloatStateOf(-1f) }
    val part = if (held >= 0) held else if (Now.lengthMs > 0) (at / Now.lengthMs.toFloat()).coerceIn(0f, 1f) else 0f

    // the record rolls in from the left when the player opens, turns slowly while it plays, and slides out for the next song
    val swap = remember { Animatable(0f) }
    LaunchedEffect(song.id) { if (Sheet.up) { swap.snapTo(1f); swap.animateTo(0f, tween(620, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) } }
    val turn = remember { mutableFloatStateOf(0f) }
    val t = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Sheet.up) {
        var last = 0L
        var pace = if (Now.playing) 1f else 0f
        while (Sheet.up) withFrameNanos { n ->
            if (last != 0L) {
                val dt = min(0.05f, (n - last) / 1e9f)
                pace += ((if (Now.playing) 1f else 0f) - pace) * min(1f, dt * 2.2f)
                turn.floatValue = (turn.floatValue + 18 * dt * pace) % 360
                t.floatValue += dt * pace
            }
            last = n
        }
    }
    SideEffect { Sheet.landing = { val r = g.big * 0.84f; Rect(Offset((g.cx(lp.value) - r) * u, (g.cy(lp.value) - r) * u), Size(2 * r * u, 2 * r * u)) to r * u } }

    Spacer(Modifier.fillMaxSize().drawBehind {
        val haze = Now.haze
        if (haze == null) drawRect(Now.tone)
        else {
            val dx = size.width * 0.14f * sin(t.floatValue * 0.11f)
            val dy = size.height * 0.1f * cos(t.floatValue * 0.083f)
            drawCover(haze, Rect(-size.width * 0.2f + dx, -size.height * 0.15f + dy, size.width * 1.2f + dx, size.height * 1.15f + dy))
        }
        drawRect(Color(0x4D000000))
    })

    // ---- the record
    fun slide(k: Float) = (g.big + 40) / sqrt(2f) * (1 - k)
    Spacer(Modifier.fillMaxSize().graphicsLayer {
        val s = swap.value
        translationX = (g.cx(lp.value) - slide(lp.value) * s) * u
        translationY = (g.cy(lp.value) - (slide(lp.value) + (g.rim + 40) * lp.value) * s) * u
    }.drawBehind {
        val big = g.big * u
        drawCircle(Color(0x40000000), big + 5 * u, Offset(0f, 5 * u))
        drawCircle(Color(0xFF0B0B0C), big, Offset.Zero)
        var q = g.big * 0.855f
        var i = 0
        while (q < g.big - 3) { drawCircle(if (i % 5 == 0) Color(0x1FFFFFFF) else Color(0x0FFFFFFF), q * u, Offset.Zero, style = Stroke(u * 0.8f)); q += 3.1f; i++ }
        drawCircle(Color(0x24FFFFFF), big - u, Offset.Zero, style = Stroke(u))
    })
    val round = remember { Path() }
    Spacer(Modifier.fillMaxSize().drawBehind {
        val s = swap.value
        val x = (g.cx(lp.value) - slide(lp.value) * s) * u
        val y = (g.cy(lp.value) - (slide(lp.value) + (g.rim + 40) * lp.value) * s) * u
        val r = g.big * 0.84f * u
        round.rewind()
        round.addOval(Rect(x - r, y - r, x + r, y + r))
        clipPath(round) {
            drawCircle(Now.tone, r, Offset(x, y))
            rotate(turn.floatValue - 200 * s, Offset(x, y)) { Now.cover?.let { drawCover(it, Rect(x - r, y - r, x + r, y + r)) } }
        }
        val c = Offset(x, y)
        drawCircle(Color(0xFF0B0B0B), r + 1.5f * u, c, style = Stroke(3.5f * u))
        drawCircle(Color(0xFF6D6862), 11 * u, c)
        drawCircle(Color(0xFFC9C3BB), 7.5f * u, c)
        drawCircle(Color(0xFF050505), 5 * u, c)
    })

    // ---- the time along the rim, and what a finger on the empty part does
    val open by rememberUpdatedState(words)
    val hasWords by rememberUpdatedState(found.words != null)
    val ruler = rememberTextMeasurer(8)
    Spacer(Modifier.fillMaxSize().semantics { contentDescription = say("Tua", "Seek"); progressBarRangeInfo = ProgressBarRangeInfo(part, 0f..1f); setProgress { Now.seek(it); true } }.pointerInput(g) {
        fun raw(p: Offset): Pair<Float, Float> {
            val k = lp.value
            val x = p.x / u - g.cx(k)
            val y = p.y / u - g.cy(k)
            val (s, e) = if (k > 0.5f) g.b else g.a
            return (atan2(y, x) - s) / (e - s) to abs(hypot(x, y) - g.r)
        }
        awaitEachGesture {
            val down = awaitFirstDown()
            val (q, off) = raw(down.position)
            if (off < 30 && q > -0.05f && q < 1.05f) {
                down.consume()
                held = q.coerceIn(0f, 1f)
                while (true) {
                    val c = awaitPointerEvent().changes.first()
                    c.consume()
                    val (v, far) = raw(c.position)
                    if (far > 60) { held = -1f; return@awaitEachGesture }
                    held = v.coerceIn(0f, 1f)
                    if (!c.pressed) break
                }
                Now.seek(held)
                scope.launch { delay(350); held = -1f }
            } else while (true) {
                val c = awaitPointerEvent().changes.first()
                if (!c.pressed || c.isConsumed) break
                val dy = c.position.y - down.position.y
                if (abs(dy) > viewConfiguration.touchSlop * 0.8f) {
                    if (dy < 0 && !open || dy > 0 && open) { c.consume(); show(dy < 0); while (true) { val e = awaitPointerEvent(); e.changes.forEach { it.consume() }; if (e.changes.none { it.pressed }) break } }
                    break
                }
            }
        }
    }.drawBehind {
        val k = lp.value
        val c = Offset(g.cx(k) * u, g.cy(k) * u)
        val r = g.r * u
        val s = mix(g.a.first, g.b.first, k)
        val e = mix(g.a.second, g.b.second, k)
        fun deg(v: Float) = v * 180 / PI.toFloat()
        val box = Offset(c.x - r, c.y - r)
        drawArc(Color(0x2EFFFFFF), deg(s), deg(e - s), false, box, Size(2 * r, 2 * r), style = Stroke(3 * u, cap = StrokeCap.Round))
        drawArc(Now.shades.accent, deg(s), deg((e - s) * part), false, box, Size(2 * r, 2 * r), style = Stroke(3 * u, cap = StrokeCap.Round))
        val a = s + (e - s) * part
        drawCircle(Color.White, (if (held >= 0) 9f else 6.5f) * u, c + Offset(r * cos(a), r * sin(a)))
        val right = if (Now.loading) say("Đang tải", "Loading") else if (Now.failed) say("Không phát được", "Couldn't play") else clock(Now.lengthMs)
        for ((text, end, th) in listOf(Triple(clock((part * Now.lengthMs).toLong()), false, mix(g.ta.first, g.tb.first, k)), Triple(right, true, mix(g.ta.second, g.tb.second, k)))) {
            val p = c + Offset(g.rt * u * cos(th), g.rt * u * sin(th))
            val m = ruler.measure(text, TextStyle(INK2, 12.sp, FontWeight.SemiBold), maxLines = 1)
            rotate(deg(atan2(-cos(th), sin(th))), p) { drawText(m, topLeft = p + Offset(if (end) -m.size.width.toFloat() else 0f, -m.size.height / 2f)) }
        }
    })

    // ---- the words, between the record's rim and the buttons
    val icons = g.left + 38
    val lyTop = g.low + 26
    if (lp.value > 0f || words) Box(Modifier.offset(20.dp, lyTop.dp).size((w - 40).dp, (icons - 2 - lyTop).coerceAtLeast(80f).dp).graphicsLayer { alpha = ((lp.value - 0.35f) / 0.65f).coerceIn(0f, 1f); translationY = (1 - lp.value) * 90 * u }) {
        LyricsBody(found, Modifier.fillMaxSize(), INK, 23.sp, 0.42f, 0.12f)
    }

    // ---- the rest: close, the song's menu, the column of buttons, the volume, the name and two frosted trays
    Box(Modifier.align(Alignment.TopCenter).offset(y = (top + 4).dp).size(88.dp, 28.dp).tap(say("Đóng trình phát", "Close the player")) { scope.launch { Sheet.close() } }, Alignment.Center) { Spacer(Modifier.size(40.dp, 5.dp).background(Color(0x73FFFFFF), CircleShape)) }
    Box(Modifier.offset((w - 52).dp, (top + 6).dp).size(40.dp).tap(say("Thêm về bài này", "More about this song")) { openSongMenu(song) }.background(FROST, RoundedCornerShape(15.dp)), Alignment.Center) { Icon(Glyphs.dots, 22.dp, INK) }
    Column(Modifier.offset(12.dp, icons.dp), Arrangement.spacedBy(8.dp)) {
        @Composable fun key(name: String, on: Boolean, run: () -> Unit, sign: @Composable (Color) -> Unit) = Box(Modifier.size(44.dp).tap(name, 0.9f, onClick = run), Alignment.Center) { sign(if (on) Now.shades.accent else INK) }
        key(if (words) say("Trở lại đĩa", "Back to the record") else say("Lời bài hát", "Lyrics"), words, { show(!words) }) { Icon(Glyphs.lyrics, 23.dp, if (hasWords || !found.ready) it else it.copy(alpha = 0.4f)) }
        key(say("Hàng đợi", "Queue"), false, { queue = true }) { Icon(Glyphs.queue, 23.dp, it) }
        key(say("Trộn bài", "Shuffle"), Now.shuffle, { Now.toggleShuffle() }) { Icon(Glyphs.shuffle, 22.dp, it) }
        key(say("Lặp lại", "Repeat"), Now.repeat != Repeat.Off, { Now.turnRepeat() }) { Icon(Glyphs.repeat, 22.dp, it); if (Now.repeat == Repeat.One) Words("1", 8.sp, color = it, weight = FontWeight.Black) }
    }
    val low = foot + 12
    Column(Modifier.offset((w - 58).dp, (h - low - 230).dp).size(40.dp, 230.dp), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
        Words("+", 15.sp, color = INK2, weight = FontWeight.Bold)
        TallVolume(Modifier.weight(1f).width(40.dp), INK, Color(0x38FFFFFF))
        Words("−", 15.sp, color = INK2, weight = FontWeight.Bold)
    }
    Column(Modifier.align(Alignment.BottomCenter).padding(start = 64.dp, end = 64.dp, bottom = (low + 142).dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Words(song.artist, 14.sp, color = INK2, weight = FontWeight.SemiBold)
        Words(song.title, 24.sp, Modifier.padding(top = 2.dp), color = INK, weight = FontWeight.ExtraBold)
    }
    Row(Modifier.align(Alignment.BottomCenter).padding(bottom = (low + 80).dp).height(46.dp).background(FROST, CircleShape).border(1.dp, HAIR, CircleShape).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        val liked = Library.likes(song)
        Box(Modifier.size(52.dp, 46.dp).tap(if (liked) say("Bỏ thích", "Unlike") else say("Thích", "Like")) { Library.toggleLike(song) }, Alignment.Center) { Icon(if (liked) Glyphs.heartFull else Glyphs.heart, 23.dp, INK) }
        Spacer(Modifier.size(1.dp, 20.dp).background(Color(0x47FFFFFF)))
        Box(Modifier.size(52.dp, 46.dp).tap(say("Chế độ âm thanh", "Audio mode")) { openSound() }, Alignment.Center) { Icon(Glyphs.headphones, 23.dp, if (Fx.on || Fx.sleepAt > 0 || Fx.sleepAtEnd) Now.shades.accent else INK) }
    }
    Row(Modifier.align(Alignment.BottomCenter).padding(bottom = low.dp).background(FROST, RoundedCornerShape(22.dp)).border(1.dp, HAIR, RoundedCornerShape(22.dp)).padding(6.dp), Arrangement.spacedBy(6.dp)) {
        val key = Modifier.size(62.dp, 56.dp)
        Box(key.tap(say("Bài trước", "Previous")) { Now.previous() }, Alignment.Center) { SkipIcon(true, 26.dp, INK) }
        Box(key.tap(if (Now.playing) say("Tạm dừng", "Pause") else say("Phát", "Play")) { Now.toggle() }.background(Now.shades.accent, RoundedCornerShape(16.dp)), Alignment.Center) { if (Now.loading) Waiting(26.dp, Now.shades.ink) else PlayPauseIcon(Now.playing, 28.dp, Now.shades.ink) }
        Box(key.tap(say("Bài sau", "Next")) { Now.next() }, Alignment.Center) { SkipIcon(false, 26.dp, INK) }
    }
    QueuePanel(queue) { queue = false }
}

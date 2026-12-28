package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Repeat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** Where the song is, read a few times a second while the player is up. */
@Composable
internal fun rememberAt(every: Long = 250): State<Long> = produceState(Now.atMs(), Now.song?.id, Sheet.up, Now.playing) { value = Now.atMs(); while (Sheet.up && Now.playing) { delay(every); value = Now.atMs() } }

/** About 30 pictures a second: enough for water, fire and a slow record, and half the work for a small phone. */
internal suspend fun slowFrame(run: (Long) -> Unit) {
    androidx.compose.runtime.withFrameNanos(run)
    delay(if (com.henrywizzrd.zyx.android.BuildConfig.TRY_SOUND.isNotEmpty()) 700 else 18)
}

/** The line of timed words being sung now; -1 before the first, or without timed words. */
@Composable
internal fun rememberSung(of: LyricsState): State<Int> {
    val lines = of.words?.takeIf { it.timed }?.lines
    return produceState(-1, lines, Sheet.up) { if (lines == null) value = -1 else while (Sheet.up) { val t = Now.atMs() / 1000.0 + 0.15; value = lines.indexOfLast { (it.t ?: Double.MAX_VALUE) <= t }; delay(120) } }
}

private class Pal(val bg: Color, val fg: Color, val soft: Color, val track: Color, val ring: Color, val tonal: Color, val on: Color, val onInk: Color, val light: Boolean, val pop: Boolean = false, val head: Color? = null, val dots: Boolean = false)

private val HALOS = listOf("album", "dot", "material", "pop", "black", "white")
private fun haloName(id: String) = when (id) { "album" -> say("Màu ảnh bìa", "Cover colours"); "dot" -> "Dot"; "material" -> "Material"; "pop" -> "Pop"; "black" -> say("Đen", "Black"); else -> say("Trắng", "White") }

private fun palOf(kind: String, c: Colors): Pal {
    fun dark(bg: Color) = Pal(bg, Color.White, Color(0xA8FFFFFF), Color(0x38FFFFFF), Color.White, Color(0x24FFFFFF), Color.White, Color(0xFF111111), false)
    return when (kind) {
        "black" -> dark(Color.Black)
        "white" -> Pal(Color.White, Color(0xFF111111), Color(0x99111111), Color(0x24111111), Color(0xFF111111), Color(0x12111111), Color(0xFF111111), Color.White, true)
        "dot" -> Wear("dot", dotDark = Kept.wear.dotDark).colors(false).let { Pal(it.page, it.text, it.soft, it.sunk, it.text, it.card, it.mark, Color.White, !it.dark, head = Color(0xFFD71921), dots = true) }
        "material" -> Kept.wear.copy(style = "material").colors(false).let { Pal(it.page, it.text, it.soft, it.sunk, it.accent, it.tonal, it.accent, it.onAccent, !it.dark) }
        "pop" -> Pal(Color(0xFFA98BF5), Color(0xFF111111), Color(0x9E111111), Color.White, Color(0xFF111111), Color.White, Color(0xFFD4F25A), Color(0xFF111111), true, true, Color(0xFFD4F25A))
        else -> dark(Now.tone)
    }
}

private val MOVE = tween<Float>(520, easing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f))

/** A rounded square from the middle of its top, clockwise. */
private fun ring(s: Float, o: Float, r: Float) = Path().apply {
    val a = o; val b = s - o
    moveTo(s / 2, a); lineTo(b - r, a); arcTo(Rect(b - 2 * r, a, b, a + 2 * r), -90f, 90f, false); lineTo(b, b - r); arcTo(Rect(b - 2 * r, b - 2 * r, b, b), 0f, 90f, false)
    lineTo(a + r, b); arcTo(Rect(a, b - 2 * r, a + 2 * r, b), 90f, 90f, false); lineTo(a, a + r); arcTo(Rect(a, a, a + 2 * r, a + 2 * r), 180f, 90f, false); close()
}

/** How far round the square a touch lies, 0 to 1. */
private fun round(x: Float, y: Float, s: Float): Float {
    val dx = x - s / 2; val dy = y - s / 2
    val m = max(abs(dx), abs(dy)).coerceAtLeast(1f)
    val px = dx / m; val py = dy / m
    val d = if (py <= -0.999f && px >= 0) px else if (px >= 0.999f) 2 + py else if (py >= 0.999f) 4 - px else if (px <= -0.999f) 6 - py else 8 + px
    return (d / 8).coerceIn(0f, 1f)
}

/** The Halo player (ZYX Lab, src/screens/HaloPlayer.tsx): the time runs round the cover; a tap on it plays or pauses, the room beside it changes the song. */
@Composable
fun HaloPlayer() = BoxWithConstraints(Modifier.fillMaxSize()) {
    val song = Now.song ?: return@BoxWithConstraints
    val c = LocalColors.current
    val kind = Kept.halo
    val p = remember(kind, c, Now.tone) { palOf(kind, c) }
    val scope = rememberCoroutineScope()
    val touch = LocalHapticFeedback.current
    val lp = remember { Animatable(0f) }
    var full by remember { mutableStateOf(false) }
    var queue by remember { mutableStateOf(false) }
    fun open(on: Boolean) { full = on; scope.launch { lp.animateTo(if (on) 1f else 0f, MOVE) } }
    LaunchedEffect(Sheet.up) { if (!Sheet.up) { queue = false; full = false; delay(400); lp.snapTo(0f) } }
    val found = rememberLyrics(song, Sheet.up)
    val at by rememberAt()
    var held by remember { mutableFloatStateOf(-1f) }
    var wait by remember { mutableLongStateOf(0L) }
    val long = Now.lengthMs.coerceAtLeast(1)
    val part = if (held >= 0) held else (at / long.toFloat()).coerceIn(0f, 1f)

    val w = maxWidth.value
    val h = maxHeight.value
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value + 6
    val foot = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value + 16
    val side = min(w * 0.605f, h * 0.3f)
    val left = (w - side) / 2
    val y0 = top + 60
    val row = y0 + side + 38
    val vol = foot + 64
    val from = row + 56
    val to = h - vol - 36
    val fullTop = top + 66
    val fullH = h - foot - 54 - fullTop
    val small = 54f
    val u = LocalDensity.current.density
    val inset = side * 0.06f
    val round = if (p.pop) side * 0.07f else side * 0.115f
    SideEffect { Sheet.landing = { val z = 1 + (small / side - 1) * lp.value; val s = (side - 2 * inset) * z; val cx = w / 2 + (64 + small / 2 - w / 2) * lp.value; val cy = y0 + side / 2 + (top + 22 - y0 - side / 2) * lp.value; Rect(Offset((cx - s / 2) * u, (cy - s / 2) * u), Size(s * u, s * u)) to round * z * u } }

    Spacer(Modifier.fillMaxSize().background(p.bg).drawWithCache {
        onDrawBehind {
            val haze = Now.haze
            if (kind == "album" && haze != null) { drawCover(haze, Rect(0f, 0f, size.width, size.height)); drawRect(Color(0x61000000)) }
            if (p.dots) { val ink = if (p.light) Color(0x21000000) else Color(0x21FFFFFF); var y = 2 * density; while (y < size.height) { var x = 2 * density; while (x < size.width) { drawCircle(ink, 1.1f * density, Offset(x, y)); x += 13 * density }; y += 13 * density } }
        }
    })

    // ---- the row on top
    val edge = if (p.pop) Modifier.border(2.5.dp, Color(0xFF111111), RoundedCornerShape(14.dp)) else Modifier
    Box(Modifier.offset(16.dp, (top + 2).dp).size(40.dp).tap(say("Đóng trình phát", "Close the player")) { scope.launch { Sheet.close() } }.then(if (p.pop) Modifier.background(Color.White, RoundedCornerShape(14.dp)) else Modifier).then(edge), Alignment.Center) { Icon(Glyphs.down, 24.dp, p.fg) }
    Box(Modifier.offset(64.dp, top.dp).size((w - 128).dp, 44.dp).graphicsLayer { alpha = 1 - (lp.value / 0.4f).coerceIn(0f, 1f) }, Alignment.Center) { Words(song.title, 18.sp, color = p.fg, weight = FontWeight.Bold, align = TextAlign.Center) }
    if (lp.value > 0) androidx.compose.foundation.layout.Column(Modifier.offset(128.dp, top.dp).size((w - 144).dp, 44.dp).graphicsLayer { alpha = ((lp.value - 0.5f) * 2).coerceIn(0f, 1f); translationX = (1 - lp.value) * 28 * density }, Arrangement.Center) {
        Words(song.title, 17.sp, color = p.fg, weight = FontWeight.Bold)
        Words(song.artist, 13.sp, color = p.soft, weight = FontWeight.SemiBold)
    }

    if (!full) {
        Spacer(Modifier.offset(0.dp, y0.dp).size((left - 4).dp, side.dp).semantics { contentDescription = say("Bài trước", "Previous"); onClick { Now.previous(); true } }.pointerInput(Unit) { detectTapGestures { Now.previous() } })
        Spacer(Modifier.offset((w - left + 4).dp, y0.dp).size((left - 4).dp, side.dp).semantics { contentDescription = say("Bài sau", "Next"); onClick { Now.next(); true } }.pointerInput(Unit) { detectTapGestures { Now.next() } })
    }

    // ---- the cover and its ring
    Box(
        Modifier.offset(left.dp, y0.dp).size(side.dp).graphicsLayer {
            val v = lp.value
            scaleX = 1 + (small / side - 1) * v
            scaleY = scaleX
            translationX = (64 + small / 2 - w / 2) * v * density
            translationY = (top + 22 - (y0 + side / 2)) * v * density
        }.semantics { contentDescription = if (Now.playing) say("Tạm dừng", "Pause") else say("Phát", "Play"); onClick { Now.toggle(); true } }
            .pointerInput(Unit) { detectTapGestures { if (full) open(false) else Now.toggle() } }
            .pointerInput(full) {
                if (full) return@pointerInput
                detectDragGesturesAfterLongPress({ held = round(it.x, it.y, size.width.toFloat()); touch.performHapticFeedback(HapticFeedbackType.LongPress) }, { val v = held; Now.seek(v); wait = System.nanoTime(); scope.launch { delay(350); held = -1f } }, { held = -1f }) { ch, _ -> ch.consume(); held = round(ch.position.x, ch.position.y, size.width.toFloat()) }
            },
    ) {
        Box(Modifier.padding(inset.dp).fillMaxSize().clip(RoundedCornerShape(round.dp)).background(c.wait).drawBehind { Now.cover?.let { drawCover(it, Rect(0f, 0f, size.width, size.height)) } }, Alignment.Center) {
            if (!Now.playing || Now.loading) Box(Modifier.fillMaxSize().background(Color(0x47000000)), Alignment.Center) { if (Now.loading) Waiting(34.dp, Color.White) else Icon(Glyphs.play, (side * 0.24f).dp, Color.White) }
        }
        Spacer(Modifier.fillMaxSize().drawWithCache {
            val wide = (if (p.pop) 8f else 4.5f) * density
            val path = ring(size.width, (if (p.pop) 7 else 5) * density, side * 34 / 236 * density)
            val m = PathMeasure().apply { setPath(path, false) }
            val run = Path()
            onDrawBehind {
                val e = 1 - (lp.value / 0.5f).coerceIn(0f, 1f)
                if (e <= 0) return@onDrawBehind
                if (p.pop) drawPath(path, Color(0xFF111111), e, Stroke(wide + 5 * density))
                drawPath(path, p.track, e, Stroke(wide))
                run.rewind()
                val z = part * m.length
                m.getSegment(0f, z, run, true)
                drawPath(run, p.ring, e, Stroke(if (held >= 0) wide + 3 * density else wide, cap = if (p.pop) StrokeCap.Butt else StrokeCap.Round))
                val r = if (held >= 0) (if (p.pop) 12f else 9f) else if (p.pop) 10f else if (p.head != null) 6.5f else 0f
                if (r > 0) { val q = m.getPosition(z); drawCircle(p.head ?: p.ring, r * density, q, e); if (p.pop) drawCircle(Color(0xFF111111), r * density, q, e, Stroke(2.5f * density)) }
            }
        })
    }

    // ---- the time, then the row under the cover
    val outside = Modifier.graphicsLayer { alpha = 1 - (lp.value * 2).coerceIn(0f, 1f); translationY = -36 * lp.value * density }
    val time = "${clock((part * long).toLong())} / ${clock(Now.lengthMs)}"
    Words(if (Now.failed) say("Không phát được bài này", "Couldn't play this song") else time, 12.5.sp, Modifier.offset(0.dp, (y0 + side + 8).dp).fillMaxWidth().then(outside), color = p.soft, weight = FontWeight.SemiBold, align = TextAlign.Center)
    @Composable fun key(name: String, on: Boolean, run: () -> Unit, sign: @Composable (Color) -> Unit) = Box(Modifier.size(40.dp).tap(name, 0.9f, !full, onClick = run).background(if (on) p.on else p.tonal, CircleShape).then(if (p.pop) Modifier.border(2.5.dp, Color(0xFF111111), CircleShape) else Modifier), Alignment.Center) { sign(if (on) p.onInk else p.fg) }
    Row(Modifier.offset(22.dp, row.dp).size((w - 44).dp, 44.dp).then(outside).then(if (full) Modifier.clearAndSetSemantics { } else Modifier), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        key(say("Trộn bài", "Shuffle"), Now.shuffle, { Now.toggleShuffle() }) { Icon(Glyphs.shuffle, 20.dp, it) }
        key(say("Lặp lại", "Repeat"), Now.repeat != Repeat.Off, { Now.turnRepeat() }) { Icon(Glyphs.repeat, 20.dp, it); if (Now.repeat == Repeat.One) Words("1", 8.sp, color = it, weight = FontWeight.Black) }
        val context = LocalContext.current
        Words(song.artist, 16.sp, Modifier.weight(1f).tap(null, 0.97f, !full) { scope.launch { Sheet.close() }; openArtist(context, song.artist) }, color = p.fg, weight = FontWeight.SemiBold, align = TextAlign.Center)
        val liked = Library.likes(song)
        key(if (liked) say("Bỏ thích", "Unlike") else say("Thích", "Like"), liked, { Library.toggleLike(song) }) { Icon(if (liked) Glyphs.heartFull else Glyphs.heart, 20.dp, it) }
        key(say("Nền trình phát", "Player background"), false, { openChoice(say("Nền trình phát", "Player background"), HALOS.map { it to haloName(it) }, Kept.halo) { Kept.haloOn(it) } }) { Icon(Glyphs.dots, 20.dp, it) }
    }

    // ---- the words: a window that grows from the preview to the whole middle
    LyricsBody(found, Modifier.graphicsLayer {
        val v = lp.value
        translationY = (from + (fullTop - from) * v) * density
    }.padding(horizontal = 14.dp).size((w - 28).dp, (max(60f, to - from) + (fullH - max(60f, to - from)) * lp.value).dp), p.fg, (18 + 6 * lp.value).sp, 0.45f, 0.16f)

    // ---- the volume at the dock's height, and three buttons under it
    val down = Modifier.graphicsLayer { alpha = 1 - (lp.value / 0.6f).coerceIn(0f, 1f); translationY = 70 * lp.value * density }
    if (!full) Row(Modifier.offset(26.dp, (h - vol - 24).dp).size((w - 52).dp, 24.dp).then(down), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Loudness(p.ring, p.track, p.soft)
    }
    @Composable fun tile(name: String, m: Modifier = Modifier, run: () -> Unit, sign: @Composable () -> Unit) = Box(m.size(54.dp, 46.dp).tap(name, 0.92f, onClick = run).then(if (p.pop || p.dots) Modifier.background(p.tonal, RoundedCornerShape(16.dp)) else Modifier).then(if (p.pop) Modifier.border(2.5.dp, Color(0xFF111111), RoundedCornerShape(16.dp)) else Modifier), Alignment.Center) { sign() }
    if (!full) Row(Modifier.offset(44.dp, (h - foot - 46).dp).size((w - 88).dp, 46.dp).then(down), Arrangement.SpaceBetween) {
        tile(say("Lời bài hát", "Lyrics"), run = { open(true) }) { Icon(Glyphs.lyrics, 24.dp, p.fg) }
        val on = Fx.on || Fx.sleepAt > 0 || Fx.sleepAtEnd
        tile(say("Chế độ âm thanh", "Audio mode"), run = { openSound() }) { Icon(Glyphs.headphones, 23.dp, if (on && !p.pop) p.on else p.fg) }
        tile(say("Hàng đợi", "Queue"), run = { queue = true }) { Icon(Glyphs.queue, 24.dp, p.fg) }
    } else {
        Words(time, 13.5.sp, Modifier.offset(26.dp, (h - foot - 32).dp).graphicsLayer { alpha = ((lp.value - 0.4f) / 0.6f).coerceIn(0f, 1f) }, color = p.soft, weight = FontWeight.SemiBold)
        tile(say("Trở lại ảnh bìa", "Back to the cover"), Modifier.offset((w - 76).dp, (h - foot - 46).dp), { open(false) }) { Icon(Glyphs.shrink, 22.dp, p.fg) }
    }
    QueuePanel(queue) { queue = false }
}

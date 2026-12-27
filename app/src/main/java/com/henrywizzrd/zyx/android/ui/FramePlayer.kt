package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Repeat
import com.henrywizzrd.zyx.android.play.Shades
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private val Glass = Color(0x2BFFFFFF)
private val Pale = Color(0xB8FFFFFF)
private val Lit = Color(0xEBFFFFFF) // shuffle and repeat switched on
private val Glide = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
private const val SMALL = 56f // the cover in the corner
private const val INSET = 18f // from the time line's outer edge to the cover
private const val BAND = 14f // the line can be held this far outside it
private const val EDGE = 20f

/**
 * The Frame player of ZYX Lab (src/screens/FramePlayer.tsx, upright), the one a new listener gets: the cover in a rounded
 * square with the time running round it, the words at the left, the buttons and the volume under the right thumb. For the
 * lyrics the cover shrinks into the top left corner and the words take its place. One value does it all: lp, 0 = player,
 * 1 = lyrics.
 */
@Composable
fun FramePlayer() = BoxWithConstraints(Modifier.fillMaxSize()) {
    val song = Now.song ?: return@BoxWithConstraints
    val shades = Now.shades
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val shown by remember { derivedStateOf { Sheet.p.value > 0f } }
    val found = rememberLyrics(song, Sheet.up)
    var full by remember { mutableStateOf(false) }
    var queueOpen by remember { mutableStateOf(false) }
    val lp = remember { Animatable(0f) }
    val wordsSeen by remember { derivedStateOf { lp.value > 0f } }
    val smallSeen by remember { derivedStateOf { lp.value < 1f } }
    fun open(on: Boolean) {
        full = on
        scope.launch { lp.animateTo(if (on) 1f else 0f, tween(520, easing = Glide)) }
    }

    // the next song has no lyrics: back to the cover. The player was closed: the cover is back when it opens again
    val none = found.ready && found.words == null
    LaunchedEffect(none) { if (none && full) open(false) }
    LaunchedEffect(Sheet.up, shown) {
        if (Sheet.up) return@LaunchedEffect
        queueOpen = false
        if (!shown) {
            full = false
            lp.snapTo(0f)
        }
    }

    // ---- the pill and the columns are placed from the bottom, the frame takes what is left above them
    val w = maxWidth.value
    val h = maxHeight.value
    val head = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    val foot = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value
    val k = ((h - head - foot) / 734f).coerceIn(0.82f, 1.16f)
    val col = min(68f, w * 0.165f).roundToInt().toFloat()
    val buttonsRight = 13f + 9f + 11f
    val pillTop = h - max(foot + 8, 16f) - 52
    val colH = (272 * k).roundToInt().toFloat()
    val colTop = pillTop - 16 - colH
    val headTop = head + 4
    val room = colTop - (headTop + 52) - 82
    val side = min(w * 0.74f, room)
    val stageX = (w - side) / 2
    val stageTop = headTop + 52 + max(0f, (room - side) / 2)
    val corner = side * 0.17f
    val pic = side - INSET * 2 // the cover's side
    val picX = stageX + INSET
    val picY = stageTop + INSET
    val cornerTop = headTop + (44 - SMALL) / 2
    val wordsWide = w - EDGE - 4 - buttonsRight - col - 14
    val fullTop = cornerTop + SMALL + 12
    val fullH = colTop + colH - fullTop
    val ruler = rememberTextMeasurer(4)
    fun wide(size: Float) = with(density) { ruler.measure(song.title, TextStyle(fontSize = size.sp, fontWeight = FontWeight.Bold), softWrap = false, maxLines = 1).size.width.toDp().value }
    val titleW = remember(song.title, w) { wide(20f) }
    val long = titleW * 1.3f > (w - 56) * 1.08f
    val longSize = if (titleW > (w - 56) * 1.85f) 16f else 20f

    // where the flying cover of the opening player lands
    SideEffect {
        val u = density.density
        val big = Rect(Offset(picX * u, picY * u), Size(pic * u, pic * u))
        val small = Rect(Offset(EDGE * u, cornerTop * u), Size(SMALL * u, SMALL * u))
        Sheet.landing = { lerp(big, small, lp.value) to (corner - 5 + (14f - corner + 5) * lp.value) * u }
    }

    Backdrop(shades)

    // ---- the row on top
    Row(Modifier.offset(y = headTop.dp).padding(horizontal = 12.dp).fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        Corner(say("Đóng trình phát", "Close the player"), !full, Modifier.graphicsLayer { alpha = early(lp.value) }, { scope.launch { Sheet.close() } }) { Icon(Glyphs.down, 26.dp, Color.White) }
        Words(song.artist, 17.sp, Modifier.weight(1f).padding(start = 44.dp).graphicsLayer { alpha = early(lp.value) }, color = Color.White, weight = FontWeight.SemiBold, align = TextAlign.Center)
        Box {
            Corner(say("Thêm về bài này", "More about this song"), !full, Modifier.graphicsLayer { alpha = early(lp.value) }, { openSongMenu(song) }) { Icon(Glyphs.dots, 24.dp, Color.White) }
            if (wordsSeen) Corner(say("Trở lại ảnh bìa", "Back to the cover"), full, Modifier.graphicsLayer { alpha = ((lp.value - 0.8f) / 0.2f).coerceIn(0f, 1f) }, { open(false) }) { Icon(Glyphs.shrink, 21.dp, Color.White) }
        }
        val liked = Library.likes(song)
        Corner(if (liked) say("Bỏ thích", "Unlike") else say("Thích", "Like"), true, Modifier, { Library.toggleLike(song) }) { Icon(if (liked) Glyphs.heartFull else Glyphs.heart, 26.dp, if (liked) shades.accent else Color.White) }
    }

    // ---- the cover, the time round it, and the name under them
    Ring(shades, side, corner, !full, Modifier.offset((stageX - BAND).dp, (stageTop - BAND).dp).size((side + BAND * 2).dp).graphicsLayer { alpha = early(lp.value) }, Modifier.offset((stageX + 2).dp, (stageTop + side + 5).dp).size((side - 4).dp, 20.dp).graphicsLayer { alpha = early(lp.value) })
    Box(
        Modifier.offset(picX.dp, picY.dp).size(pic.dp).graphicsLayer {
            val v = lp.value
            val s = 1f + (SMALL / pic - 1f) * v
            scaleX = s
            scaleY = s
            translationX = (EDGE + SMALL / 2 - (picX + pic / 2)).dp.toPx() * v
            translationY = (cornerTop + SMALL / 2 - (picY + pic / 2)).dp.toPx() * v
            shape = RoundedCornerShape((corner - 5 + (14f * pic / SMALL - corner + 5) * v).dp)
            clip = true
        }.drawBehind {
            drawRect(Color(0x33000000))
            Now.cover?.let { drawCover(it, Rect(0f, 0f, size.width, size.height)) }
        }.then(if (full) Modifier.tap(say("Trở lại ảnh bìa", "Back to the cover"), 1f) { open(false) } else Modifier),
        Alignment.Center,
    ) { if (song.thumb == null) Icon(Glyphs.song, 56.dp, Pale) }
    Words(
        song.title, if (long) longSize.sp else 26.sp,
        Modifier.offset(y = (stageTop + side + if (long && longSize < 20f) 30 else 26).dp).padding(horizontal = if (long) 18.dp else 28.dp).fillMaxWidth().graphicsLayer {
            alpha = 1f - (lp.value / 0.4f).coerceIn(0f, 1f)
            translationY = -70.dp.toPx() * lp.value
            scaleX = 1f - 0.2f * lp.value
            scaleY = scaleX
        },
        color = Color.White, weight = FontWeight.Bold, lines = if (long) 2 else 1, align = TextAlign.Center,
    )

    // ---- the words, small beside the buttons and large once they are opened
    if (smallSeen) Box(Modifier.offset((EDGE + 4).dp, colTop.dp).size(wordsWide.dp, colH.dp).graphicsLayer {
        alpha = 1f - (lp.value / 0.4f).coerceIn(0f, 1f)
        translationX = -44.dp.toPx() * lp.value
    }) {
        val coming = if (none) Now.queue.drop(Now.index + 1).take(12) else emptyList()
        if (coming.isNotEmpty()) LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            item { Words(say("Tiếp theo", "Next up"), 14.sp, color = shades.accent, weight = FontWeight.SemiBold) }
            itemsIndexed(coming) { i, next ->
                Row(Modifier.fillMaxWidth().tap("${next.title}, ${next.artist}", 0.98f, !full) { Now.jump(Now.index + 1 + i) }, Arrangement.spacedBy(9.dp), Alignment.CenterVertically) {
                    Cover(next.thumb, 38.dp, 10.dp)
                    Column(Modifier.weight(1f)) {
                        Words(next.title, 14.sp, color = Color.White, weight = FontWeight.SemiBold)
                        Words(next.artist, 12.5.sp, color = Pale)
                    }
                }
            }
        } else {
            LyricsBody(found, Modifier.fillMaxSize(), Color.White, (17.6f * min(1.08f, k)).sp, 0.4f, 0.2f)
            // the whole box opens them: a tap on one line would jump in the song instead
            if (found.words != null && !full) Box(Modifier.fillMaxSize().tap(say("Mở lời bài hát", "Open the lyrics"), 1f) { open(true) })
        }
    }
    if (wordsSeen) {
        // the names ride on the cover's right edge all the way, so the two never cross
        Column(
            Modifier.offset((EDGE + SMALL + 12).dp, cornerTop.dp).size((w - EDGE - SMALL - 12 - 100).dp, SMALL.dp).graphicsLayer {
                val back = 1f - lp.value
                alpha = ((lp.value - 0.62f) / 0.34f).coerceIn(0f, 1f)
                translationX = (picX + pic - EDGE - SMALL).dp.toPx() * back
                translationY = (picY + pic / 2 - cornerTop - SMALL / 2).dp.toPx() * back
            }.then(if (full) Modifier.tap(null, 1f) { open(false) } else Modifier.clearAndSetSemantics {}),
            Arrangement.Center,
        ) {
            Words(song.artist, 14.sp, color = Pale, weight = FontWeight.Medium)
            val two = titleW * 0.9f > w - EDGE - SMALL - 112
            Words(song.title, if (two) 14.5.sp else 18.sp, color = Color.White, weight = FontWeight.Bold, lines = if (two) 2 else 1)
        }
        LyricsBody(
            found,
            Modifier.offset((EDGE + 4).dp, fullTop.dp).size(wordsWide.dp, fullH.dp).graphicsLayer {
                val v = lp.value
                alpha = ((v - 0.35f) / 0.5f).coerceIn(0f, 1f)
                translationX = 44.dp.toPx() * (1f - v)
                translationY = (colTop + colH / 2 - fullTop - fullH / 2).dp.toPx() * (1f - v)
                scaleX = 0.82f + 0.18f * v
                scaleY = scaleX
            },
            Color.White, (22.4f * min(1.12f, k)).sp, 0.4f, 0.12f,
        )
    }

    // ---- the buttons, top to bottom, and the volume at the edge beside them
    Column(Modifier.offset((w - buttonsRight - col).dp, colTop.dp).size(col.dp, colH.dp), Arrangement.SpaceBetween) {
        Tile(say("Trộn bài", "Shuffle"), 40f * k, 14.4.dp, if (Now.shuffle) Lit else Glass, { Now.toggleShuffle() }) { Icon(Glyphs.shuffle, 21.dp, if (Now.shuffle) shades.deep else Color.White) }
        Tile(say("Bài trước", "Previous"), 46f * k, 16.6.dp, Glass, { Now.previous() }) { SkipIcon(true, 24.dp, Color.White) }
        Tile(if (Now.playing) say("Tạm dừng", "Pause") else say("Phát", "Play"), 72f * k, 23.dp, shades.accent, { Now.toggle() }) { if (Now.loading) Waiting(26.dp, shades.ink) else PlayPauseIcon(Now.playing, 28.dp, shades.ink) }
        Tile(say("Bài sau", "Next"), 46f * k, 16.6.dp, Glass, { Now.next() }) { SkipIcon(false, 24.dp, Color.White) }
        val on = Now.repeat != Repeat.Off
        Tile(say("Lặp lại", "Repeat"), 40f * k, 14.4.dp, if (on) Lit else Glass, { Now.turnRepeat() }) {
            Icon(Glyphs.repeat, 21.dp, if (on) shades.deep else Color.White)
            if (Now.repeat == Repeat.One) Words("1", 8.sp, color = shades.deep, weight = FontWeight.Black)
        }
    }
    Volume(Modifier.offset((w - 13 - 9 - 11).dp, colTop.dp).size(31.dp, colH.dp))

    // ---- the pill
    Row(Modifier.offset(((w - 178) / 2).dp, pillTop.dp).size(178.dp, 52.dp).background(Glass, CircleShape).padding(horizontal = 8.dp)) {
        Small(if (full) say("Trở lại ảnh bìa", "Back to the cover") else say("Lời bài hát", "Lyrics"), { if (!none) open(!full) }) { Icon(Glyphs.lyrics, 24.dp, if (none) Color(0x59FFFFFF) else if (full) shades.accent else Color.White) }
        Small(say("Chế độ âm thanh", "Audio mode"), { openSound() }) { Icon(Glyphs.headphones, 24.dp, if (Fx.on || Fx.sleepAt > 0 || Fx.sleepAtEnd) shades.accent else Color.White) }
        Small(say("Hàng đợi", "Queue"), { queueOpen = true }) { Icon(Glyphs.queue, 24.dp, Color.White) }
    }
    QueuePanel(queueOpen) { queueOpen = false }
}

/** The line, the times and the close arrow go first. */
private fun early(v: Float) = 1f - (v / 0.35f).coerceIn(0f, 1f)

/** A gradient of the cover's own colours; a new song's fades in over the old one's. */
@Composable
private fun Backdrop(shades: Shades) {
    var under by remember { mutableStateOf(shades) }
    var over by remember { mutableStateOf(shades) }
    val fade = remember { Animatable(1f) }
    LaunchedEffect(shades) {
        if (shades === over) return@LaunchedEffect
        under = over
        fade.snapTo(0f)
        over = shades
        fade.animateTo(1f, tween(450))
    }
    Spacer(Modifier.fillMaxSize().drawWithCache {
        val a = washes(under, size)
        val b = washes(over, size)
        onDrawBehind {
            val v = fade.value
            if (v < 1f) for (x in a) drawRect(x)
            for (x in b) drawRect(x, alpha = v)
        }
    })
}

private fun washes(c: Shades, size: Size): List<Brush> {
    fun glow(x: Float, y: Float, color: Color) = Brush.radialGradient(0f to color, 0.48f to color.copy(alpha = color.alpha * 0.45f), 1f to color.copy(alpha = 0f), center = Offset(x, y), radius = max(1f, size.width * 0.88f))
    return listOf(
        Brush.verticalGradient(0f to c.top, 0.26f to c.top, 0.72f to c.deep, 1f to c.end),
        glow(0f, size.height * 0.58f, c.third),
        glow(size.width, size.height * 0.3f, c.side),
    )
}

/**
 * The time as a line round the cover: held, it follows the finger. Its clock runs only while the player is on the screen;
 * a tick redraws the line, a new second the two times under it.
 */
@Composable
private fun Ring(shades: Shades, side: Float, corner: Float, live: Boolean, modifier: Modifier, times: Modifier) {
    val touch = LocalHapticFeedback.current
    var at by remember { mutableLongStateOf(0L) }
    var held by remember { mutableFloatStateOf(-1f) }
    var wait by remember { mutableLongStateOf(0L) } // after a jump the old time is still reported for a moment
    val shown by remember { derivedStateOf { Sheet.p.value > 0f } }
    LaunchedEffect(Now.song?.id, Now.playing, shown) {
        while (shown) {
            if (System.currentTimeMillis() > wait) at = Now.atMs()
            if (!Now.playing) break
            delay(200)
        }
    }
    fun part() = if (held >= 0f) held else if (Now.lengthMs > 0) (at.toFloat() / Now.lengthMs).coerceIn(0f, 1f) else 0f
    fun seek(to: Float) {
        held = -1f
        at = (to * Now.lengthMs).toLong()
        wait = System.currentTimeMillis() + 700
        Now.seek(to)
    }
    val can by rememberUpdatedState(live && Now.lengthMs > 0)
    Spacer(
        modifier.semantics {
            contentDescription = say("Thời gian", "Time")
            progressBarRangeInfo = ProgressBarRangeInfo(part(), 0f..1f)
            setProgress { seek(it.coerceIn(0f, 1f)); true }
        }.pointerInput(side) {
            val s = side.dp.toPx()
            val band = BAND.dp.toPx()
            val inset = INSET.dp.toPx()
            fun near(p: Offset) = nearest(p.x - band, p.y - band, s)
            awaitEachGesture {
                val down = awaitFirstDown()
                val p = down.position - Offset(band, band)
                // on the cover itself a pull still closes the player
                if (!can || (p.x > inset && p.y > inset && p.x < s - inset && p.y < s - inset)) return@awaitEachGesture
                val start = awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                if (start == null) {
                    val up = currentEvent.changes.firstOrNull { it.id == down.id }
                    if (up != null && !up.pressed && !up.isConsumed) seek(near(down.position))
                    return@awaitEachGesture
                }
                touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                held = near(start.position)
                val whole = drag(start.id) { change ->
                    // past the top the line would jump from the end to the start: it waits there instead
                    val to = near(change.position)
                    if (abs(to - held) <= 0.5f) held = to
                    change.consume()
                }
                if (whole) seek(held) else held = -1f
            }
        }.drawWithCache {
            val o = 5.dp.toPx()
            val b = BAND.dp.toPx()
            val s = side.dp.toPx()
            val r = corner.dp.toPx()
            val line = square(b + o, b + s - o, r)
            val measure = PathMeasure().apply { setPath(line, false) }
            val thin = Stroke(4.5.dp.toPx())
            val run = Path()
            onDrawBehind {
                val v = part()
                drawPath(line, Color(0x3DFFFFFF), style = thin)
                run.rewind()
                measure.getSegment(0f, measure.length * v, run, true)
                drawPath(run, shades.accent, style = Stroke((if (held >= 0f) 7.5f else 4.5f).dp.toPx(), cap = StrokeCap.Round))
                drawCircle(shades.accent, (if (held >= 0f) 9f else 6.5f).dp.toPx(), measure.getPosition(measure.length * v))
            }
        }
    )
    val second by remember { derivedStateOf { (if (held >= 0f) (held * Now.lengthMs).toLong() else at) / 1000 } }
    Row(times, Arrangement.SpaceBetween) {
        Words(clock(second * 1000), 13.5.sp, color = Pale, weight = FontWeight.Medium)
        Words(if (Now.failed) say("Không phát được", "Couldn't play") else clock(Now.lengthMs), 13.5.sp, color = if (Now.failed) Color.White else Pale, weight = FontWeight.Medium)
    }
}

/** A rounded square drawn from the middle of its top, clockwise. */
private fun square(a: Float, b: Float, r: Float) = Path().apply {
    moveTo((a + b) / 2, a)
    lineTo(b - r, a)
    arcTo(Rect(b - 2 * r, a, b, a + 2 * r), -90f, 90f, false)
    lineTo(b, b - r)
    arcTo(Rect(b - 2 * r, b - 2 * r, b, b), 0f, 90f, false)
    lineTo(a + r, b)
    arcTo(Rect(a, b - 2 * r, a + 2 * r, b), 90f, 90f, false)
    lineTo(a, a + r)
    arcTo(Rect(a, a, a + 2 * r, a + 2 * r), 180f, 90f, false)
    close()
}

/** How far along the line the point nearest to a finger lies, 0 to 1; the corners count as square. */
private fun nearest(x: Float, y: Float, s: Float): Float {
    val dx = x - s / 2
    val dy = y - s / 2
    val m = max(abs(dx), abs(dy)).takeIf { it > 0f } ?: 1f
    val px = dx / m
    val py = dy / m
    val d = when {
        py <= -0.999f && px >= 0f -> px
        px >= 0.999f -> 2f + py
        py >= 0.999f -> 4f - px
        px <= -0.999f -> 6f - py
        else -> 8f + px
    }
    return (d / 8f).coerceIn(0f, 1f)
}

/** It moves with the finger from where it is: touching it low or high never makes the sound jump. */
@Composable
private fun Volume(modifier: Modifier) {
    val touch = LocalHapticFeedback.current
    var level by remember { mutableFloatStateOf(Now.volume) }
    val shown by remember { derivedStateOf { Sheet.p.value > 0f } }
    LaunchedEffect(shown) { if (shown) level = Now.volume }
    val shape = remember { Path() }
    Box(modifier.semantics {
        contentDescription = say("Âm lượng", "Volume")
        progressBarRangeInfo = ProgressBarRangeInfo(level, 0f..1f)
        setProgress { level = it.coerceIn(0f, 1f); Now.volume = level; true }
    }.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown()
            val start = awaitVerticalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() } ?: return@awaitEachGesture
            val from = level
            val y = start.position.y
            verticalDrag(start.id) { change ->
                val to = (from - (change.position.y - y) / (size.height - 21.dp.toPx())).coerceIn(0f, 1f)
                if (to != level) {
                    if (to == 0f || to == 1f) touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    level = to
                    Now.volume = to
                }
                change.consume()
            }
        }
    }.drawBehind {
        val bar = 9.dp.toPx()
        val tall = size.height - 21.dp.toPx()
        val x = (size.width - bar) / 2
        drawRoundRect(Glass, Offset(x, 0f), Size(bar, tall), CornerRadius(bar / 2))
        clipTo(shape, Rect(x, 0f, x + bar, tall), bar / 2) { drawRect(Color(0x9EFFFFFF), Offset(x, tall * (1f - level)), Size(bar, tall * level)) }
    }, Alignment.BottomCenter) { Icon(if (level < 0.5f) Glyphs.quiet else Glyphs.loud, 14.dp, Pale) }
}

private inline fun DrawScope.clipTo(path: Path, box: Rect, r: Float, crossinline draw: DrawScope.() -> Unit) {
    path.rewind()
    path.addRoundRect(androidx.compose.ui.geometry.RoundRect(box, CornerRadius(r)))
    clipPath(path) { draw() }
}

@Composable
private fun Corner(label: String, live: Boolean, modifier: Modifier, onTap: () -> Unit, content: @Composable BoxScope.() -> Unit) =
    Box(modifier.size(44.dp).then(if (live) Modifier.tap(label, 0.88f, onClick = onTap) else Modifier), Alignment.Center, content = content)

@Composable
private fun Tile(label: String, height: Float, corner: Dp, color: Color, onTap: () -> Unit, content: @Composable BoxScope.() -> Unit) {
    val touch = LocalHapticFeedback.current
    Box(Modifier.fillMaxWidth().height(height.dp).tap(label) { touch.performHapticFeedback(HapticFeedbackType.ContextClick); onTap() }.background(color, RoundedCornerShape(corner)), Alignment.Center, content = content)
}

@Composable
private fun Small(label: String, onTap: () -> Unit, content: @Composable BoxScope.() -> Unit) =
    Box(Modifier.size(54.dp, 52.dp).tap(label, 0.88f, onClick = onTap), Alignment.Center, content = content)

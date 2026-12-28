package com.henrywizzrd.zyx.android.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale

import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.henrywizzrd.zyx.android.R
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The colours of a Paper scene (ZYX Lab: PAPER in src/theme/skin.ts). [land] the sheets of the page from the top down, [deep]
 * the lyric sheets from light to dark, [tones] the papers of the cards, [sung], [past], [unsung] the lyric.
 */
@Immutable
class Ink(
    val scene: String, val deepInk: Color, val mat: Color, val well: Color, val card: Color, val ink: Color, val light: Color, val dim: Color, val glow: Color, val dock: Color, val sky: Color,
    val land: List<Color>, val bar: List<Color>, val rim: Color, val cream: Color, val sung: Color, val past: Color, val unsung: Color, val tones: List<Color>, val deep: List<Color>, val field: Color,
)

private fun row(vararg v: Long) = v.map { Color(0xFF000000 or it) }

private val SEA = Ink(
    "sea", Color(0xFF0C2536), Color(0xFFEFE9DC), Color(0xFFD9D0BE), Color(0xFFFBF8F0), Color(0xFF22303F), Color(0xFFF7F1E2), Color(0xFFB9C9CF), Color(0xFFFFC48A), Color(0xFF1D4568), Color(0xFFCDB987),
    row(0x325D80, 0x2D5475, 0x254867, 0x1F3B56, 0x183047, 0x16283B), row(0x4F86A8, 0xF3CF92, 0x345E82), Color(0xFFD9C391), Color(0xFFF6E3BB), Color(0xFFF6B765), Color(0xFF1D4763), Color(0xFF93C0CE),
    row(0x2F6580, 0x28706F, 0x3F5C8C, 0x365D70), row(0x5B93AE, 0x33698C, 0x2A5A80, 0x234C70, 0x1C3F60, 0x173452, 0x132C47), Color(0xFF122A40),
)
private val FOREST = Ink(
    "forest", Color(0xFF0A2A22), Color(0xFFE8F3EA), Color(0xFFCFE0CF), Color(0xFFF0F6EA), Color(0xFF163F36), Color(0xFFF0F8EE), Color(0xFFB3CDBF), Color(0xFFFFE09A), Color(0xFF1F5A4D), Color(0xFFA5D5C1),
    row(0x367668, 0x2E695B, 0x275B4F, 0x214F46, 0x193F38, 0x17362F), row(0x4F9683, 0xF1D68C, 0x34705F), Color(0xFFB9DCC6), Color(0xFFF1E9C0), Color(0xFFF3CB6B), Color(0xFF17493D), Color(0xFFA3D3BB),
    row(0x2F7561, 0x3F7A52, 0x276B6A, 0x3D6D5B), row(0x5FA892, 0x357A67, 0x2C6A5A, 0x255B4D, 0x1F4E42, 0x1A4238, 0x153830), Color(0xFF12302A),
)

fun inkOf(scene: String): Ink = if (scene == "forest") FOREST else SEA
private fun viewOf(scene: String, view: String) = (if (scene == "forest") FOREST_VIEWS else SEA_VIEWS).getValue(view)
internal fun homeLands(scene: String) = if (scene == "forest") FOREST_HOME else SEA_HOME
internal fun playLands(scene: String) = if (scene == "forest") FOREST_PLAY else SEA_PLAY
internal fun landsOf(scene: String) = if (scene == "forest") FOREST_LANDS else SEA_LANDS

// ---- the pictures

/** The finished pictures of the styles. They live on the graphics chip, so drawing one costs next to nothing. */
object Pics {
    private val have = HashMap<Int, ImageBitmap>()
    private lateinit var context: Context

    fun open(context: Context) {
        this.context = context.applicationContext
    }

    @Synchronized
    fun of(id: Int): ImageBitmap? = have[id]

    /** Reads it here and now: only for the small ones. */
    fun now(id: Int): ImageBitmap? = of(id) ?: read(id)

    fun read(id: Int): ImageBitmap? {
        of(id)?.let { return it }
        val how = BitmapFactory.Options().apply {
            inScaled = false
            if (Build.VERSION.SDK_INT >= 26) inPreferredConfig = android.graphics.Bitmap.Config.HARDWARE
        }
        val b = BitmapFactory.decodeResource(context.resources, id, how)?.asImageBitmap() ?: return null
        synchronized(this) { have[id] = b }
        return b
    }

    /** Another style is worn: its pictures are not needed any more. */
    @Synchronized
    fun drop() = have.clear()
}

/** True once all of them are there; they are read away from the screen's own thread. */
@Composable
fun rememberPics(ids: List<Int>): State<Boolean> {
    val ready = remember(ids) { mutableStateOf(ids.all { Pics.of(it) != null }) }
    LaunchedEffect(ids) {
        if (!ready.value) withContext(Dispatchers.IO) { ids.forEach { Pics.read(it) } }
        ready.value = true
    }
    return ready
}

private val FISHES = listOf(R.drawable.paper_fish_a, R.drawable.paper_fish_b)
private fun picsOf(v: View, lands: List<Land>, more: List<Int> = emptyList()) = (v.sheets.map { it.pic }.filter { it != 0 } + lands.map { it.pic } + more).distinct()

// ---- the clock

private const val LOOP = (40 * PI).toFloat() // seconds: every sine below comes back to its start after this long
const val PAPER_W = 368f
const val HOME_TOP = 52f // where the mock's header row starts
const val HOME_BODY = 290f // where its first cards start

/** How often the pictures move: 30 times a second, slow swaying needs no more. A phone that comes late with them gets 20, then 15. */
private object Pace {
    var rate = 30
    private var n = 0
    private var late = 0

    fun frame(ms: Float) {
        n++
        if (ms > 28) late++
        if (n < 90) return
        if (late > 30 && rate > 15) {
            rate = if (rate == 30) 20 else 15
            AppLog.add("perf", "paper pictures: $late of $n frames late, now $rate a second · ui/Paper.kt Pace")
        }
        n = 0
        late = 0
    }
}

/** Seconds for the pictures, in steps. */
@Composable
fun rememberPaperClock(on: Boolean): FloatState {
    val t = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(on) {
        if (!on || coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
        var was = 0L
        while (true) withFrameNanos {
            if (was != 0L) Pace.frame((it - was) / 1e6f)
            was = it
            t.floatValue = floor((it / 1_000_000_000.0 % LOOP) * Pace.rate).toFloat() / Pace.rate
        }
    }
    return t
}

/** The app is seen: the player does not cover it. */
@Composable
fun rememberSeen(): State<Boolean> = remember { derivedStateOf { Sheet.p.value < 1f } }

/** The phone's clock lies on a light part of a picture: dark letters. */
object BarInk {
    private val asks = mutableStateMapOf<Any, Boolean>()
    val dark: Boolean get() = asks.values.any { it }
    internal fun ask(who: Any, on: Boolean) {
        if (asks[who] != on) asks[who] = on
    }
    internal fun leave(who: Any) {
        asks.remove(who)
    }
}

@Composable
private fun DarkClock(mine: () -> Boolean, y: () -> Float, until: Float) {
    val key = remember { Any() }
    LaunchedEffect(until) { snapshotFlow { mine() && y() < until }.collect { BarInk.ask(key, it) } }
    DisposableEffect(Unit) { onDispose { BarInk.leave(key) } }
}

// ---- drawing the sheets

private fun DrawScope.pic(id: Int, w: Float, h: Float) {
    val b = Pics.of(id) ?: return
    drawImage(b, IntOffset.Zero, IntSize(b.width, b.height), IntOffset.Zero, IntSize(w.roundToInt(), h.roundToInt()))
}

private const val FW = 112f
private const val FH = 72f
private fun DrawScope.fish(id: Int, x: Float, y: Float, k: Float, s: Float, t: Float, p: Float) {
    val b = Pics.of(id) ?: return
    val i = floor(((t * 3 / (2 * PI) + p) % 1) * 24).toInt()
    val w = b.width / 6
    val h = b.height / 4
    translate(x * s + sin(t * 0.8f + p) * 12 * s, y * s + sin(t * 1.15f + p * 1.7f) * 2.5f * s) {
        drawImage(b, IntOffset(i % 6 * w, i / 6 * h), IntSize(w, h), IntOffset.Zero, IntSize((FW * k * s).roundToInt(), (FH * k * s).roundToInt()))
    }
}

/** [y] the page's scroll, below 0 while it is pulled down; [lift] how far the front of the picture goes up (the player's lyrics), what lies deeper goes less. */
private fun DrawScope.sheet(l: Cut, s: Float, dy: Float, t: Float, y: Float, lift: Float) {
    val back = max(0f, -y) + max(0f, y) * (1 - l.z) * 0.32f
    if (l.kind == FISH) return translate(0f, dy + back) { fish(l.pic, l.x, l.y, l.k, s, t, l.p) }
    val sky = l.kind == SKY
    val fall = if (l.kind == PAGE) -y else if (sky) 0f else back
    val up = if (sky) 0f else lift * (0.35f + 0.65f * l.z)
    val x = l.x * s + sin(t * 0.8f + l.p) * l.sway * s
    val top = (if (sky) 0f else l.y * s + dy) + fall + sin(t * 1.15f + l.p * 1.7f) * l.bob * s - up
    val w = l.w * s
    val h = l.h * s
    if (top > size.height || top + h < 0) return
    translate(x, top) {
        when {
            l.kind == FALL -> clipRect(0f, 0f, w, h) {
                val turns = if (l.w > 50) 54 else 48
                translate(0f, ((t / LOOP * turns) % 1) * 120 * s - 120 * s) { pic(l.pic, w, l.k * s) }
            }
            l.rock -> rotate(sin(t * 1.1f) * 1.1f, Offset(w / 2, h / 2)) { pic(l.pic, w, h) }
            else -> pic(l.pic, w, h)
        }
    }
}

/** One sheet of the page: its cut edge, with what stands on it, and [below] pixels of plain paper. */
internal fun DrawScope.land(l: Land, s: Float, top: Float, below: Float, t: Float) {
    val x = l.x * s + sin(t * 0.8f + l.p) * l.sway * s
    val y = top + sin(t * 1.15f + l.p * 1.7f) * l.bob * s
    val foot = (l.dy + l.h) * s
    if (y + l.dy * s > size.height || y + max(below, foot) < 0) return
    if (below > foot) drawRect(l.c, Offset(x, y + foot - 1), Size(l.w * s, below - foot + 1))
    translate(x, y + l.dy * s) { pic(l.pic, l.w * s, l.h * s) }
}

private fun frame(size: Size, d: Float, tall: Float) = Path().apply { addRoundRect(RoundRect(Rect(14 * d, 14 * d, size.width - 14 * d, tall), CornerRadius(38 * d), CornerRadius(38 * d), CornerRadius.Zero, CornerRadius.Zero)) }

/** Width of the phone over the mock's 368. */
@Composable
fun paperScale(): Float = LocalConfiguration.current.let { min(it.screenWidthDp, it.screenHeightDp) / PAPER_W }

/**
 * The picture alone: a cream frame and the sheets in it. [hung] is what hangs in it, at its place between the sheets.
 * [front] draws what lies before the frame, the sheets of the page.
 */
@Composable
internal fun PaperLayers(scene: String, view: String, dy: Float, t: FloatState, y: () -> Float, lift: () -> Float = { 0f }, seen: () -> Boolean = { true }, hung: (@Composable BoxScope.() -> Unit)? = null, front: DrawScope.(Float) -> Unit) {
    val c = inkOf(scene)
    val v = viewOf(scene, view)
    val lands = if (view == "play") playLands(scene) else if (view == "home") homeLands(scene) else landsOf(scene)
    val ready by rememberPics(remember(scene, view) { picsOf(v, lands, if (scene == "sea" && view == "home") FISHES else emptyList()) })
    val at = v.sheets.indexOfFirst { it.kind == COVER }.let { if (it < 0) v.sheets.size else it }
    val s0 = paperScale()
    val path = remember(scene, view, dy, s0) { arrayOfNulls<Path>(1) }
    fun DrawScope.inFrame(content: DrawScope.() -> Unit) {
        val p = path[0] ?: frame(size, density, v.tall * s0 * density + max(0f, dy) + 400 * density).also { path[0] = it }
        val up = -max(0f, y())
        translate(0f, up) { clipPath(p) { content() } }
    }
    Spacer(Modifier.fillMaxSize().drawBehind {
        if (!ready || !seen()) return@drawBehind
        val s = s0 * density
        drawRect(c.mat, Offset.Zero, Size(size.width, max(0f, v.tall * s + max(0f, dy) + 400 * density - max(0f, y()))))
        inFrame {
            drawRect(c.sky, size = Size(size.width, size.height * 2))
            for (i in 0 until at) if (v.sheets[i].kind != PAGE) sheet(v.sheets[i], s, dy, t.floatValue, y(), lift())
        }
    })
    if (hung != null) {
        Box(Modifier.fillMaxSize(), content = hung)
        Spacer(Modifier.fillMaxSize().drawBehind {
            if (!ready || !seen()) return@drawBehind
            inFrame { for (i in at until v.sheets.size) if (v.sheets[i].kind != PAGE && v.sheets[i].kind != COVER) sheet(v.sheets[i], s0 * density, dy, t.floatValue, y(), lift()) }
        })
    }
    Spacer(Modifier.fillMaxSize().drawBehind {
        if (!ready) return@drawBehind
        val s = s0 * density
        if (seen()) {
            // the frame throws its shadow on what lies in it
            inFrame { for (w in SHADE) drawRoundRect(Color.Black, Offset(15.5f * density, 17 * density), Size(size.width - 28 * density, size.height * 2), CornerRadius(38 * density), Stroke(w * density), 0.055f) }
            for (l in v.sheets) if (l.kind == PAGE) sheet(l, s, dy, t.floatValue, y(), lift())
        }
        front(t.floatValue)
    })
}

private val SHADE = floatArrayOf(2f, 5f, 8f, 11f, 15f, 19f, 24f, 30f)

/** The picture of a page other than Home, and the sheets below it. [dy]: how far the page's header row stands under the mock's, in pixels. */
@Composable
fun PageScene(view: String, y: () -> Float, dy: Float, mine: () -> Boolean, on: Boolean = true, hung: (@Composable BoxScope.() -> Unit)? = null) {
    val scene = LocalColors.current.scene
    val v = viewOf(scene, view)
    val lands = landsOf(scene)
    val seen by rememberSeen()
    val t = rememberPaperClock(on && seen)
    val u = paperScale()
    val d = androidx.compose.ui.platform.LocalDensity.current.density
    val s = u * d
    if (on && !(view == "lib" && scene == "sea")) DarkClock(mine, y, v.tall * s - 110 * d)
    Box(Modifier.fillMaxSize().clipToBounds().background(lands[v.tops.size - 1].c).clearAndSetSemantics { }) {
        PaperLayers(scene, view, dy, t, y, seen = { y() < v.tall * s + dy + 40 * d }, hung = hung?.let { h -> { Hung(t, y, s, dy, view == "live", h) } }) { time ->
            v.tops.forEachIndexed { i, top ->
                land(lands[i], s, top * s + dy - y(), if (i + 1 < v.tops.size) (v.tops[i + 1] - top + 120) * s else size.height * 1.6f + max(0f, y()), time)
            }
        }
    }
}

/** What hangs between the sheets: a list's cover sways, Live's sign swings from its ropes. */
@Composable
private fun Hung(t: FloatState, y: () -> Float, s: Float, dy: Float, swing: Boolean, content: @Composable BoxScope.() -> Unit) = Box(Modifier.fillMaxSize().padding(top = 14.dp).clipToBounds()) {
    Box(Modifier.fillMaxSize().offset(y = (-14).dp).graphicsLayer {
        transformOrigin = TransformOrigin(0.5f, 0f)
        translationX = if (swing) 0f else sin(t.floatValue * 0.8f + 1) * 3 * s
        translationY = dy + max(0f, -y()) + max(0f, y()) * 0.16f - max(0f, y()) + if (swing) 0f else sin(t.floatValue * 1.15f + 1.7f) * 3 * s
        rotationZ = if (swing) sin(t.floatValue * 0.9f) * 1.6f else 0f
    }, content = content)
}

/** A picture in a cream frame. */
@Composable
fun HungCover(content: @Composable (Dp) -> Unit) {
    val s = paperScale()
    val c = inkOf(LocalColors.current.scene)
    val shape = RoundedCornerShape((3 * s).dp)
    Box(
        Modifier.offset((89 * s).dp, (70 * s).dp).size((190 * s).dp).dropShadow(shape, Shadow(16.dp, Color.Black.copy(alpha = 0.45f), offset = DpOffset(0.dp, 9.dp))).dropShadow(shape, Shadow(1.dp, Color.Black.copy(alpha = 0.3f), offset = DpOffset(0.dp, 1.dp)))
            .background(c.card, shape).padding((11 * s).dp).background(c.land[1]).clipToBounds(),
    ) {
        content((168 * s).dp)
        Spacer(Modifier.fillMaxSize().sunkIn(9.dp, 0.42f))
    }
}

/** The shadow of an edge lying higher, on what is inside it. */
fun Modifier.sunkIn(deep: Dp, dark: Float): Modifier = drawBehind {
    val h = deep.toPx()
    drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Black.copy(alpha = dark), Color.Transparent), 0f, h), size = Size(size.width, h))
    drawRect(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color.Black.copy(alpha = dark * 0.6f), Color.Transparent), 0f, h * 0.7f), size = Size(h * 0.7f, size.height))
}

@Composable
fun HungSign() {
    val s = paperScale()
    val there by rememberPics(remember { listOf(R.drawable.paper_sign) })
    Spacer(Modifier.fillMaxSize().drawBehind {
        if (!there) return@drawBehind
        val u = s * density
        for (x in listOf(104, 260)) drawRect(Color(0xFF6B4A2C), Offset(x * u, -700 * density), Size(4 * u, 700 * density - 118 * u))
        translate(54 * u, -120 * u) { pic(R.drawable.paper_sign, 260 * u, 449.6f * u) }
    })
}

/** Room above the section of a page in Paper, and how much of it lies above the sheet's edge. */
val PAPER_GAP = 78.dp
private const val EDGE = 27f

/** The top of Home and the sheets under it: a new one starts at every section. [list]'s items are the sections. */
@Composable
fun HomeScene(list: LazyListState, dy: Float, sections: Boolean, mine: () -> Boolean) {
    val scene = LocalColors.current.scene
    val view = if (sections) "home" else "feed"
    val v = viewOf(scene, view)
    val lands = if (sections) homeLands(scene) else landsOf(scene)
    val seen by rememberSeen()
    val t = rememberPaperClock(seen)
    val d = androidx.compose.ui.platform.LocalDensity.current.density
    val s = paperScale() * d
    val body = HOME_BODY * s + dy
    val y = { list.gone() }
    DarkClock(mine, y, 170 * d)
    Box(Modifier.fillMaxSize().clipToBounds().background(lands.last().c).clearAndSetSemantics { }) {
        PaperLayers(scene, view, dy, t, y, seen = { y() < body + 40 * d }) { time ->
            if (!sections) {
                v.tops.forEachIndexed { i, top -> land(lands[i], s, top * s + dy - y(), if (i + 1 < v.tops.size) (v.tops[i + 1] - top + 120) * s else size.height * 1.6f + min(max(0f, y()), 100_000f), time) }
                return@PaperLayers
            }
            val shown = list.layoutInfo.visibleItemsInfo
            val first = shown.firstOrNull()?.index ?: 0
            val gap = PAPER_GAP.toPx()
            // the sheet that began above the screen
            if (first > 0) drawRect(lands[min(first - 1, lands.lastIndex)].c)
            for (n in shown.indices) {
                val item = shown[n]
                val i = item.index
                if (i > lands.lastIndex) break
                val top = if (i == 0) lands[0].y * s + dy - y() else body + item.offset + gap - EDGE * s
                val next = shown.getOrNull(n + 1)?.takeIf { it.index <= lands.lastIndex }
                if (scene == "sea" && (i == 2 || i == 4)) {
                    val a = if (i == 2) 0 else 1
                    val at = top / s
                    fish(FISHES[a], if (i == 2) 152f else 202f, at + if (i == 2) -67 else -76, 0.97f, s, time, 1.6f)
                    fish(FISHES[1 - a], if (i == 2) 258f else 148f, at + if (i == 2) -66 else -74, 0.53f, s, time, 1f)
                    fish(FISHES[1 - a], if (i == 2) 288f else 112f, at + if (i == 2) -44 else -52, 0.46f, s, time, 1.3f)
                }
                land(lands[i], s, top, if (next != null) next.offset - item.offset + 120 * s + gap else size.height * 1.6f, time)
            }
        }
    }
}

/** How far a list has been scrolled as long as its first item is there; very far after that. */
fun LazyListState.gone(): Float = layoutInfo.visibleItemsInfo.firstOrNull()?.let { if (it.index == 0) -it.offset.toFloat() else 100_000f } ?: 0f

/** Behind every other page: the lower sheets alone, still. */
@Composable
fun PaperGround(scene: String) {
    val l = landsOf(scene)
    val ready by rememberPics(remember(scene) { listOf(l[1].pic, l[3].pic, l[5].pic) })
    Spacer(Modifier.fillMaxSize().drawBehind {
        drawRect(l[0].c)
        if (!ready) return@drawBehind
        val s = max(size.width / PAPER_W, density)
        val at = floatArrayOf(0.13f, 0.42f, 0.72f, 1f)
        for (n in 0..2) land(l[n * 2 + 1], s, size.height * at[n], size.height * (at[n + 1] - at[n]) + 60 * density, 0f)
    })
}

/** The boat of the sea or the bird of the forest, [w] wide; its foot is the middle of the lower edge. */
val MARKS = listOf(R.drawable.paper_boat, R.drawable.paper_bird, R.drawable.paper_wing_far, R.drawable.paper_wing_near)
fun DrawScope.mark(scene: String, w: Float, t: Float) {
    val k = w / 56
    if (scene == "sea") return pic(R.drawable.paper_boat, w, 54 * k)
    fun wing(id: Int, x: Float) = translate(x * k, 13 * k) { scale(1f, 0.35f + 0.65f * sin(t * 3 + 1.2f), Offset(10 * k, 32 * k * 0.84f)) { pic(id, 20 * k, 32 * k) } }
    wing(R.drawable.paper_wing_far, 24f)
    translate(6 * k, 29 * k) { pic(R.drawable.paper_bird, 46 * k, 24 * k) }
    wing(R.drawable.paper_wing_near, 20f)
}

// ---- plain sheets with a waved upper edge (ZYX Lab: src/components/paper/Sheets.tsx)

private fun wave(n: Int, w: Float) = Path().apply {
    var x = 0f
    while (x <= w + 8) {
        val y = 14 + sin(x * 0.017f + n * 2.1f) * 6 + sin(x * 0.038f + n * 3.7f) * 3
        if (x == 0f) moveTo(x, y) else lineTo(x, y)
        x += 8f
    }
}

/** The edge of sheet [n], worked out once for a width in dp. */
class Wave(n: Int, private val w: Float, up: Boolean = false) {
    private val line = wave(n, w)
    private val body = Path().apply {
        addPath(line)
        lineTo(w + 8, if (up) 0f else 40f)
        lineTo(0f, if (up) 0f else 40f)
        close()
    }
    private val sign = if (up) 1f else -1f

    /** Draws the sheet from where the drawing stands, [tall] dp of it. */
    fun DrawScope.sheet(color: Color, tall: Float, alpha: Float = 1f) {
        if (tall > 39) drawRect(color, Offset(0f, 39 * density), Size(w * density, (tall - 39) * density), alpha)
        edge(color, alpha)
    }

    fun DrawScope.edge(color: Color, alpha: Float = 1f) = scale(density, density, Offset.Zero) {
        translate(0f, 7 * sign) { drawPath(body, Color.Black, 0.13f * alpha) }
        translate(0f, 3 * sign) { drawPath(body, Color.Black, 0.33f * alpha) }
        drawPath(body, color, alpha)
        drawPath(line, Color(0xFFFFFAF0), 0.5f * alpha, Stroke(0.9f))
    }
}

/** The picture at rest, as small as asked (the drawings of the theme page). */
@Composable
fun PaperArt(scene: String, modifier: Modifier = Modifier) {
    val v = viewOf(scene, "home")
    val lands = homeLands(scene)
    val c = inkOf(scene)
    val ready by rememberPics(remember(scene) { picsOf(v, lands.take(4)) })
    Spacer(modifier.drawBehind {
        val s = size.width / PAPER_W
        val tall = size.height / s
        drawRect(c.mat)
        fun put(l: Cut) = translate(l.x * s, l.y * s) { pic(l.pic, l.w * s, l.h * s) }
        fun block(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color) {
            drawRoundRect(Color.Black, Offset(x * s, y * s + 1.dp.toPx()), Size(w * s, h * s), CornerRadius(r * s), alpha = 0.3f)
            drawRoundRect(color, Offset(x * s, y * s), Size(w * s, h * s), CornerRadius(r * s))
        }
        if (ready) {
            clipPath(frame(size, s, 334 * s)) { for (l in v.sheets) if (l.kind == SHEET || l.kind == SKY) put(l) }
            for (l in v.sheets) if (l.kind == PAGE) put(l)
            lands.take(4).forEachIndexed { i, l -> land(l, s, (l.y + i * 14) * s, 300 * s, 0f) }
        }
        for (i in 0..3) block(18f + i % 2 * 171, 292f + i / 2 * 72, 161f, 62f, 10f, c.tones[i])
        for (i in 0..2) block(18f + i * 140, 486f, 126f, 126f, 10f, if (i % 2 == 1) c.rim else c.sung)
        block(18f, tall - 148, 332f, 56f, 28f, c.dock)
        block(18f, tall - 82, 260f, 62f, 31f, c.dock)
        block(288f, tall - 82, 62f, 62f, 31f, c.dock)
    })
}

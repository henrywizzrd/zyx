package com.henrywizzrd.zyx.android.ui

import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.R
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Repeat
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

private val SAND = Color(0xFFEAD2A6)
private val LIP = Color(0x4D281606)
private val FOAM = Color(0xFFFDFDF6)
private const val TAU = 6.283f
private class Dice(private var seed: Long) { fun next(): Float { seed = seed * 16807 % 2147483647; return seed / 2147483647f } }
private class Arc(val x: Float, val w: Float, val ph: Float)
private class Star(val x: Float, val y: Float, val r: Float, val at: Float, val every: Float)

/** The beach of ZYX Lab (src/screens/beachFlat.ts), in its own numbers: still sand, and water whose edges are worked out for every moment. */
private class Beach(val w: Float, val h: Float, topBand: Float) {
    val len = hypot(w, h * 0.39f)
    val ay = h * 0.2f
    val toX = -(h * 0.39f) / len
    val toY = -w / len
    val angle = -atan2(h * 0.39f, w) * 180 / PI.toFloat()
    val x0 = -len - 250
    val x1 = 250f
    val far = h * 1.7f
    private val d = Dice(7)
    private fun Path.lobes(map: (Float, Float) -> Offset, u0: Float, u1: Float, v: Float, least: Float, most: Float, depth: Float, dir: Int): Float {
        var u = u0
        map(u0, v).let { moveTo(it.x, it.y) }
        while (u < u1) {
            val q = least + d.next() * (most - least)
            val z = depth * (0.55f + d.next() * 0.45f) * dir
            val a = map(u + q * 0.1f, v + z * 1.25f); val b = map(u + q * 0.9f, v + z * 1.25f); val c = map(u + q, v)
            cubicTo(a.x, a.y, b.x, b.y, c.x, c.y)
            u += q
        }
        return u
    }
    private val same = { u: Float, v: Float -> Offset(u, v) }
    private val turn = { u: Float, v: Float -> Offset(-v, u) }
    val top = Path().apply { val e = lobes(same, -20f, w + 30, topBand, 56f, 120f, 12f, 1); lineTo(e, -20f); lineTo(-20f, -20f); close() }
    val left = Path().apply { val e = lobes(turn, -20f, h * 0.76f, -24f, 48f, 112f, 13f, -1); lineTo(-20f, e); lineTo(-20f, -20f); close() }
    val right = Path().apply { val e = lobes(turn, -20f, ay + 92, -(w - 24), 48f, 100f, 12f, 1); lineTo(w + 20, e); lineTo(w + 20, -20f); close() }
    private fun band(v: Float, a: Float, b: Float, z: Float) = Path().apply { val e = lobes(same, x0, x1, v, a, b, z, -1); lineTo(e, far); lineTo(x0, far); close() }
    val along = band(-30f, 56f, 124f, 14f)
    val grains = Path().apply { repeat(26) { val on = d.next() < 0.5f; val a = d.next(); val x = if (on) 30 + a * (w - 60) else 34 + d.next() * 16; val y = if (on) topBand + 12 + d.next() * 16 else topBand + 24 + a * h * 0.36f; addOval(Rect(Offset(x, y), 1.6f + d.next() * 2.2f)) } }
    val shoreGrains = Path().apply { repeat(18) { addOval(Rect(Offset(-len + 40 + d.next() * (len - 60), -48 - d.next() * 16), 1.6f + d.next() * 2.2f)) } }
    val wet = band(-26f, 120f, 200f, 8f)
    private val arcs = buildList { var a = x0; while (a < x1) { val q = 105 + d.next() * 95; add(Arc(a, q, d.next() * TAU)); a += q } }
    val stars = List(9) { Star(-len + 30 + d.next() * (len - 40), 80 + d.next() * h * 0.62f, 6 + d.next() * 6, d.next() * 4, 2.4f + d.next() * 2) }

    // the front's places, asked for once: which arc, and how far into it
    private val n = ((x1 - x0) / 8).toInt() + 1
    private val ofArc = Array(n) { i -> val x = x0 + i * 8; arcs.firstOrNull { x < it.x + it.w } ?: arcs.last() }
    private val s = FloatArray(n) { i -> sin(PI.toFloat() * ((x0 + i * 8 - ofArc[i].x) / ofArc[i].w).coerceIn(0f, 1f)) }
    private val s75 = FloatArray(n) { s[it].coerceAtLeast(0f).pow(0.75f) }
    private fun front(i: Int, k: Float) = -(25 + 16 * sin(TAU * k / 4 + ofArc[i].ph)) * s75[i]
    private inline fun Path.trace(count: Int, go: Boolean, at: (Int) -> Offset) {
        var p = at(0)
        if (go) moveTo(p.x, p.y) else lineTo(p.x, p.y)
        for (i in 1 until count) { val q = at(i); if (i > 1) quadraticTo(p.x, p.y, (p.x + q.x) / 2, (p.y + q.y) / 2); p = q }
        lineTo(p.x, p.y)
    }
    fun foam(p: Path, y0: Float, thin: Float, k: Float) {
        p.rewind()
        p.trace(n, true) { i -> val x = x0 + i * 8; Offset(x, y0 + front(i, k) - 2.5f * sin(x * 0.09f) - 1.5f * sin(x * 0.23f + 1)) }
        p.trace(n, false) { j -> val i = n - 1 - j; val x = x0 + i * 8; Offset(x, y0 + front(i, k) * 0.55f + thin + 20 * s[i] + 6 * sin(x * 0.045f + 2 + 1.57f * k)) }
        p.close()
    }
    fun water(p: Path, k: Float) { p.rewind(); p.trace(n, true) { i -> Offset(x0 + i * 8, 30 + front(i, k)) }; p.lineTo(x1, far); p.lineTo(x0, far); p.close() }
    fun swell(p: Path, y0: Float, turn: Float, a1: Float, l1: Float, a2: Float, l2: Float, ph: Float) {
        p.rewind()
        p.trace(((x1 - x0) / 10).toInt() + 1, true) { i -> val x = x0 + i * 10; Offset(x, y0 + a1 * sin(x / l1 + ph + turn) + a2 * sin(x / l2 + ph * 2.3f - turn)) }
        p.lineTo(x1, far); p.lineTo(x0, far); p.close()
    }
}

/** The name drawn in the sand with a fingertip, and the crumbs pushed up beside the grooves. In stage points. */
private fun sandTitle(face: Typeface, name: String, cx: Float, base: Float, most: Float): Pair<Path, Path> {
    val pen = Paint().apply { typeface = face; textSize = 30f }
    fun wide(s: String) = pen.measureText(s) + 1.6f * (s.length - 1)
    var text = name.trim().ifEmpty { "♪" }
    val fit = (most / max(1f, wide(text))).coerceIn(20 / 30f, 1f)
    while (wide(text) * fit > most && text.length > 4) text = text.dropLast(2).trimEnd() + "…"
    val out = android.graphics.Path()
    var x = -wide(text) / 2
    var i = 0
    while (i < text.length) {
        val step = Character.charCount(text.codePointAt(i))
        val r = (sin((text.codePointAt(i) * 7 + i * 131) * 12.9898) * 43758.5453).let { it - floor(it) }.toFloat()
        val one = android.graphics.Path()
        pen.getTextPath(text, i, i + step, 0f, 0f, one)
        out.addPath(one, Matrix().apply { postRotate((r * 97 % 1 - 0.5f) * 16); postTranslate(x, (r - 0.5f) * 6) })
        x += pen.measureText(text, i, i + step) + 1.6f
        i += step
    }
    out.transform(Matrix().apply { postScale(fit, fit); postTranslate(cx, base) })
    val crumbs = Path()
    val d = Dice(11L + text.length)
    val m = android.graphics.PathMeasure(out, false)
    val p = FloatArray(2); val q = FloatArray(2)
    do {
        var at = d.next() * 4
        while (at < m.length) {
            m.getPosTan(at, p, q)
            val z = (if (d.next() < 0.5f) -1 else 1) * (2.8f + d.next() * 4.6f)
            if (d.next() >= 0.3f) crumbs.addOval(Rect(Offset(p[0] - q[1] * z, p[1] + q[0] * z), 0.7f + d.next() * 1.5f))
            at += 3.2f + d.next() * 3.6f
        }
    } while (m.nextContour())
    return out.asComposePath() to crumbs
}

private fun part(v: Float) = v - floor(v)
private fun noise(j: Int, a: Float, b: Float) = part(sin(j * a + b) * 43758.547f)

/** The Beach player (ZYX Lab, src/screens/BeachPlayer.tsx): the cover half buried in the sand, the sea in its colour, the line being sung on a patch of foam. */
@Composable
fun BeachPlayer() = BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
    val song = Now.song ?: return@BoxWithConstraints
    val context = LocalContext.current
    val u = LocalDensity.current.density
    val w = maxWidth.value
    val h = maxHeight.value
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    val foot = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value
    val topBand = top + 60
    val b = remember(w, h, topBand) { Beach(w, h, topBand) }
    val face = remember { runCatching { context.resources.getFont(R.font.zyxhand) }.getOrDefault(Typeface.DEFAULT) }
    val name = remember(song.id, song.title, w) { sandTitle(face, song.title, w / 2, top + 44, w - 72) }
    val acc = Now.shades.accent
    val deep = lerp(acc, Color.Black, 0.7f)
    val shade = lerp(acc, Color.Black, 0.58f)
    var queue by remember { mutableStateOf(false) }
    LaunchedEffect(Sheet.up) { if (!Sheet.up) queue = false }
    SideEffect { Sheet.landing = { Rect(0f, (topBand - 20) * u, w * u, (topBand - 20 + h * 0.7f) * u) to 0f } }

    val t = remember { mutableFloatStateOf(0f) }
    val lean = remember { mutableFloatStateOf(1f) }
    LaunchedEffect(Sheet.up) {
        var last = 0L
        var calm = if (Now.playing) 1f else 0.35f
        while (Sheet.up) withFrameNanos { n ->
            if (last != 0L) {
                val dt = min(0.05f, (n - last) / 1e9f)
                calm += ((if (Now.playing) 1f else 0.35f) - calm) * min(1f, dt * 3)
                lean.floatValue = calm
                t.floatValue = (t.floatValue + dt * (0.3f + 0.7f * calm)) % 3465
            }
            last = n
        }
    }

    // ---- the lyric: the line being sung on its foam, and the two after it
    val found = rememberLyrics(song, Sheet.up)
    val lines = found.words?.takeIf { it.timed }?.lines
    val at by rememberSung(found)
    var shown by remember(song.id) { mutableIntStateOf(-1) }
    val open = remember { Animatable(1f) }
    LaunchedEffect(at) { if (at != shown) { open.animateTo(0f, tween(180)); shown = at; open.animateTo(1f, tween(220)) } }
    fun line(i: Int) = lines?.getOrNull(i)?.text.orEmpty()
    val now = line(shown).ifBlank { "♪" }
    var box by remember { mutableStateOf(Size.Zero) }
    var tall by remember { mutableStateOf(false) }
    val pill = h - foot - 56
    val colH = 316f
    val colTop = pill - 16 - colH
    val lx = 34f
    val ly = colTop + 162

    val a = remember { Path() }
    val patch = remember { Path() }
    Spacer(Modifier.fillMaxSize().background(deep).drawBehind {
        Now.cover?.let { drawCover(it, Rect(0f, (topBand - 20) * density, size.width, (topBand - 20 + h * 0.7f) * density)) } ?: drawRect(Color(0xFF27364F))
        scale(density, density, Offset.Zero) {
            val now0 = t.floatValue
            val shore: DrawScope.(DrawScope.() -> Unit) -> Unit = { run -> withTransform({ translate(b.w, b.ay); rotate(b.angle, Offset.Zero) }) { run() } }
            translate(0f, 5f) { drawPath(b.top, LIP) }
            translate(5f, 0f) { drawPath(b.left, LIP) }
            translate(-5f, 0f) { drawPath(b.right, LIP) }
            shore { translate(0f, -5f) { drawPath(b.along, LIP) } }
            drawPath(b.top, SAND); drawPath(b.left, SAND); drawPath(b.right, SAND)
            shore {
                drawPath(b.along, SAND)
                drawPath(b.shoreGrains, SAND)
                drawPath(b.wet, Color(0x3346260A))
                val v = now0 % 5.7f / 5.7f
                val c = if (v < 0.46f) v / 0.46f else 1 - (v - 0.46f) / 0.54f
                val surge = 12 - 34 * c * c * (3 - 2 * c)
                val k = now0 / 11 * 4
                translate(0f, surge) { b.water(a, k); drawPath(a, lerp(acc, Color.Black, 0.15f)) }
                translate(0f, -1 - 15 * cos(TAU * now0 / 7.4f)) { b.swell(a, 170f, TAU * now0 / 15, 20f, 62f, 9f, 27f, 1.1f); drawPath(a, lerp(acc, Color.Black, 0.45f)) }
                translate(0f, 1 + 11 * cos(TAU * now0 / 9.2f)) { b.swell(a, 384f, TAU * now0 / 21, 24f, 74f, 10f, 31f, 4.2f); drawPath(a, deep) }
                translate(0f, surge) { b.foam(a, 27f, 18f, k); drawPath(a, shade, 0.5f); b.foam(a, 18f, 17f, k); drawPath(a, FOAM) }
                for (s in b.stars) {
                    val z = sin(PI.toFloat() * part((now0 + s.at) / s.every))
                    val r = s.r * (0.2f + 0.8f * z)
                    a.rewind(); a.moveTo(0f, -r); a.quadraticTo(0f, 0f, r, 0f); a.quadraticTo(0f, 0f, 0f, r); a.quadraticTo(0f, 0f, -r, 0f); a.quadraticTo(0f, 0f, 0f, -r); a.close()
                    translate(s.x, s.y) { rotate(z * 45, Offset.Zero) { drawPath(a, Color(0xFFFFF6CF), z) } }
                }
            }
            drawPath(b.grains, SAND)
            // the song's name: the crumbs, then the groove
            for ((x, y, c) in listOf(Triple(1.1f, 1.6f, Color(0x999C7A45)), Triple(-0.7f, -0.9f, Color(0xFFFBF0D6)), Triple(0f, 0f, Color(0xFFCDAA72)))) translate(x, y) { drawPath(name.second, c) }
            for ((x, y, c) in listOf(Triple(1f, 1.7f, Color(0xFFFBF0D6)), Triple(-0.7f, -1.1f, Color(0xFF8A6A3C)), Triple(0f, 0f, Color(0xFFB9955C)))) translate(x, y) { drawPath(name.first, c); drawPath(name.first, c, style = Stroke(1.7f, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
            if (lines != null && box.width > 2) {
                foamPatch(patch, lx - 12, ly - 7, lx + box.width + 12, ly + box.height + 7, now0)
                translate(0f, 5f) { drawPath(patch, shade, open.value) }
                drawPath(patch, FOAM, open.value)
                for (j in 0 until 7) { val n = noise(j, 45.164f, 9.2f); val n2 = n * 31.7f % 1; drawCircle(lerp(acc, Color.White, 0.5f), ((1.6f + n2 * 2.2f) * sin(PI.toFloat() * part(now0 / (1.2f + n2 * 1.4f) + n))).coerceAtLeast(0f), Offset(lx - 4 + n * (box.width + 8), ly + box.height + 4 - n2 * 5), open.value) }
            }
        }
    })

    if (lines != null) Column(Modifier.offset(lx.dp, ly.dp).width((w - lx - 136).dp)) {
        BasicText(now, Modifier.padding(bottom = 30.dp).graphicsLayer { alpha = open.value; scaleX = 0.92f + 0.08f * open.value; scaleY = scaleX; transformOrigin = TransformOrigin(0f, 0.5f) }, TextStyle(deep, 25.sp, fontFamily = ITIM, lineHeight = 31.sp),
            onTextLayout = { r -> box = Size((0 until r.lineCount).maxOf { r.getLineRight(it) } / u, r.size.height / u); tall = r.lineCount > 1 })
        if (line(shown + 1).isNotBlank()) Wading(line(shown + 1), Color(0x80FFFFFF), t, lean, b.toX, b.toY, u)
        if (!tall && line(shown + 2).isNotBlank()) Wading(line(shown + 2), Color(0x52FFFFFF), t, lean, b.toX, b.toY, u)
    }

    // ---- the column at the right, the volume beside it, the artist and one pill at the foot
    val soft = Color(0x8CFFFFFF)
    Column(Modifier.offset((w - 98).dp, colTop.dp), Arrangement.spacedBy(10.dp)) {
        @Composable fun key(name: String, run: () -> Unit, sign: @Composable () -> Unit) = Box(Modifier.size(52.dp).tap(name, 0.92f, onClick = run).background(Color(0x29FFFFFF), RoundedCornerShape(18.dp)), Alignment.Center) { sign() }
        key(say("Trộn bài", "Shuffle"), { Now.toggleShuffle() }) { Icon(Glyphs.shuffle, 22.dp, if (Now.shuffle) Color.White else soft) }
        key(say("Bài trước", "Previous"), { Now.previous() }) { SkipIcon(true, 22.dp, Color.White) }
        Box(Modifier.size(52.dp, 68.dp).tap(if (Now.playing) say("Tạm dừng", "Pause") else say("Phát", "Play"), 0.94f) { Now.toggle() }.background(Color.White, RoundedCornerShape(22.dp)), Alignment.Center) { if (Now.loading) Waiting(24.dp, deep) else PlayPauseIcon(Now.playing, 24.dp, deep) }
        key(say("Bài sau", "Next"), { Now.next() }) { SkipIcon(false, 22.dp, Color.White) }
        key(say("Lặp lại", "Repeat"), { Now.turnRepeat() }) { val i = if (Now.repeat != Repeat.Off) Color.White else soft; Icon(Glyphs.repeat, 22.dp, i); if (Now.repeat == Repeat.One) Words("1", 8.sp, color = i) }
    }
    TallVolume(Modifier.offset((w - 40).dp, (colTop + colH * 0.1f).dp).size(30.dp, (colH * 0.8f - 26).dp), FOAM, Color(0x38FFFFFF))
    Icon(Glyphs.quiet, 18.dp, Color(0xCCFFFFFF), Modifier.offset((w - 34).dp, (colTop + colH * 0.9f - 18).dp))
    BasicText(song.artist, Modifier.offset(40.dp, (pill - 30).dp).width((w - 80).dp), TextStyle(Color(0xC7FFFFFF), 16.sp, fontFamily = ITIM, textAlign = TextAlign.Center), maxLines = 1)
    Row(Modifier.offset(((w - 168) / 2).dp, pill.dp).size(168.dp, 44.dp).background(Color(0x29FFFFFF), CircleShape), verticalAlignment = Alignment.CenterVertically) {
        val liked = Library.likes(song)
        val cell = Modifier.weight(1f).fillMaxHeight()
        Box(cell.tap(if (liked) say("Bỏ thích", "Unlike") else say("Thích", "Like")) { Library.toggleLike(song) }, Alignment.Center) { Icon(if (liked) Glyphs.heartFull else Glyphs.heart, 22.dp, Color.White) }
        Spacer(Modifier.size(1.dp, 20.dp).background(Color(0x47FFFFFF)))
        Box(cell.tap(say("Chế độ âm thanh", "Audio mode")) { openSound() }, Alignment.Center) { Icon(Glyphs.headphones, 22.dp, if (Fx.on || Fx.sleepAt > 0 || Fx.sleepAtEnd) Color.White else Color(0xCCFFFFFF)) }
        Spacer(Modifier.size(1.dp, 20.dp).background(Color(0x47FFFFFF)))
        Box(cell.tap(say("Hàng đợi", "Queue")) { queue = true }, Alignment.Center) { Icon(Glyphs.queue, 22.dp, Color.White) }
    }
    QueuePanel(queue) { queue = false }
}

/** A soft white body, a rim of puffs that swell and shrink out of step, and bubbles that pop just outside it. */
private fun foamPatch(p: Path, x0: Float, y0: Float, x1: Float, y1: Float, t: Float) {
    p.rewind()
    val r = min(24f, (y1 - y0) / 2)
    p.addRoundRect(RoundRect(x0, y0, x1, y1, CornerRadius(r)))
    var i = 0
    fun puff(x: Float, y: Float, nx: Float, ny: Float) { val n = noise(i, 12.9898f, 4.1f); p.addOval(Rect(Offset(x + nx * 2, y + ny * 2), (8 + n * 7) * (0.98f + 0.18f * sin(t * TAU / (0.9f + n * 57.3f % 1 * 1.3f) + n * 40)))); i++ }
    fun corner(cx: Float, cy: Float, from: Float) { var a = from; while (a < from + 1.5708f) { puff(cx + r * cos(a), cy + r * sin(a), cos(a), sin(a)); a += 0.5f } }
    var x = x0 + r; while (x < x1 - r) { puff(x, y0, 0f, -1f); x += 13 }
    corner(x1 - r, y0 + r, -1.5708f)
    var y = y0 + r; while (y < y1 - r) { puff(x1, y, 1f, 0f); y += 13 }
    corner(x1 - r, y1 - r, 0f)
    x = x1 - r; while (x > x0 + r) { puff(x, y1, 0f, 1f); x -= 13 }
    corner(x0 + r, y1 - r, 1.5708f)
    y = y1 - r; while (y > y0 + r) { puff(x0, y, -1f, 0f); y -= 13 }
    corner(x0 + r, y0 + r, 3.1416f)
    for (j in 0 until 14) {
        val n = noise(j, 78.233f, 1.7f); val n2 = n * 31.7f % 1; val n3 = n * 91.3f % 1; val a = n * TAU
        val reach = 1 / max(abs(cos(a)) / ((x1 - x0) / 2), abs(sin(a)) / ((y1 - y0) / 2)) + 15 + n2 * 13
        val v = part(t / (1.3f + n3 * 1.7f) + n2)
        val k = if (v < 0.45f) v / 0.45f * 1.15f else if (v < 0.7f) 1.15f - (v - 0.45f) / 0.25f * 0.15f else if (v < 0.88f) 1 - (v - 0.7f) / 0.18f else 0f
        if (k > 0.02f) p.addOval(Rect(Offset((x0 + x1) / 2 + cos(a) * reach, (y0 + y1) / 2 + sin(a) * reach), (2 + n3 * 3.6f) * k))
    }
}

/** A waiting line in the water: each letter leans with the swell that passes it and stands up again. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Wading(text: String, color: Color, t: FloatState, lean: FloatState, toX: Float, toY: Float, u: Float) {
    FlowRow(Modifier.padding(bottom = 9.dp).clearAndSetSemantics { contentDescription = text }, Arrangement.spacedBy(6.dp), Arrangement.spacedBy(2.dp)) {
        for (word in text.split(' ').filter { it.isNotEmpty() }) Row {
            for (ch in word) {
                var at by remember { mutableStateOf(Offset.Zero) }
                BasicText(ch.toString(), Modifier.onPlaced { at = it.positionInRoot() / u }.graphicsLayer {
                    val crest = max(0f, sin((at.x * toX + at.y * toY) * TAU / 150 - 1.1f * t.floatValue))
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    rotationZ = (if (toX < 0) -1 else 1) * 13.75f * lean.floatValue * crest * crest
                }, TextStyle(color, 17.sp, fontFamily = ITIM, lineHeight = 22.sp))
            }
        }
    }
}

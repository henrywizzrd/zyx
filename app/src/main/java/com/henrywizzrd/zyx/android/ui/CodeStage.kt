package com.henrywizzrd.zyx.android.ui

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.core.content.res.ResourcesCompat
import com.henrywizzrd.zyx.android.R
import com.henrywizzrd.zyx.android.link.CodeRow
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// The Code player, the picture (ZYX Lab: src/components/codePlayer/CodeStage.tsx): the song as a source file typed in time, a
// camera that follows the letters, and the curved glass over it. Every row is drawn once into a picture, a few rows ahead of
// the singing, away from the screen's own thread; a frame only moves those pictures.

private const val SIZE = 26f // letters, in the page's own units
private const val CELL = SIZE * 0.6f // one letter's width in this font
private const val H = 44f // a row
private const val GUTTER = 72f // left of the code: the row numbers
private const val PADX = 16f
private const val PADY = 14f // room round a row's picture for its glow
private const val BEHIND = 12
private const val AHEAD = 6 // rows kept as pictures round the one being typed
private const val SPREAD = 1.36f // text beyond the edges, to bend into view
private const val GX = 7.3f
private const val GY = 10.4f // one character of the moving pictures
private const val LETTER = 1.5f
val CURSOR = listOf(Color(0xFFFFD84A), Color(0xFFFF9C8A), Color(0xFFF4F7FF), Color(0xFF7CF5B4), Color(0xFF8FD3FF))

/** [code]: where the code starts in the picture, [xs]: where each letter ends. */
private class RowPic(val plain: ImageBitmap, val glow: ImageBitmap, val w: Float, val code: Float, val xs: FloatArray)

private class Pens(val face: Typeface, density: Float) {
    val res = min(density, 2.6f)

    fun pic(w: Float, h: Float, k: Float, paint: (android.graphics.Canvas) -> Unit): ImageBitmap {
        val b = Bitmap.createBitmap(max(1, ceil(w * k).toInt()), max(1, ceil(h * k).toInt()), Bitmap.Config.ARGB_8888)
        paint(android.graphics.Canvas(b).apply { scale(k, k) })
        // on the graphics chip from the start: nothing is sent over while the camera moves
        val hard = b.copy(Bitmap.Config.HARDWARE, false)
        if (hard != null) b.recycle()
        return (hard ?: b).asImageBitmap()
    }

    fun row(r: CodeRow, i: Int): RowPic {
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply { typeface = face; textSize = SIZE }
        // where each letter ends, from the letters themselves: scripts this font does not have come from the phone's own fonts
        val xs = ArrayList<Float>().apply { add(0f) }
        val starts = r.bits.map { b ->
            val from = xs.last()
            val wide = FloatArray(b.text.length)
            p.getTextWidths(b.text, wide)
            var at = 0
            var x = from
            while (at < b.text.length) {
                val n = Character.charCount(b.text.codePointAt(at))
                for (q in 0 until n) x += wide[at + q]
                at += n
                xs.add(x)
            }
            from
        }
        val w = max(CELL, xs.last())
        val code = GUTTER + r.lv * 2 * CELL // the numbers stand in one column, however deep the row is
        val full = code + w + PADX
        fun line(size: Float) = PADY + H / 2 - (p.apply { textSize = size }.let { it.ascent() + it.descent() }) / 2
        fun letters(c: android.graphics.Canvas, glow: Boolean) {
            val y = line(SIZE)
            r.bits.forEachIndexed { n, b ->
                p.color = b.color.toInt()
                if (glow) p.setShadowLayer(9f, 0f, 0f, b.color.toInt()) else p.clearShadowLayer()
                c.drawText(b.text, code + starts[n], y, p)
            }
        }
        return RowPic(
            pic(full, H + PADY * 2, res) { c ->
                val y = line(17f)
                p.color = 0xFF565C70.toInt()
                c.drawText("${i + 1}", GUTTER - 26 - p.measureText("${i + 1}"), y, p)
                letters(c, false)
            },
            pic(full, H + PADY * 2, res * 0.5f) { letters(it, true) }, full, code, xs.toFloatArray(),
        )
    }

    /** Every character of the moving pictures side by side, white: the shader colours them. */
    fun strip(): Bitmap {
        val w = GX * LETTER * res
        val h = ceil(GY * LETTER * res)
        val b = Bitmap.createBitmap(ceil(w * SCENE_CHARS.length).toInt(), h.toInt(), Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(b)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = face; textSize = 11.2f * LETTER * res; color = android.graphics.Color.WHITE }
        SCENE_CHARS.forEachIndexed { i, ch -> c.drawText("$ch", i * w + (w - p.measureText("$ch")) / 2, h / 2 - (p.ascent() + p.descent()) / 2, p) }
        return b
    }

    val beam: ImageBitmap by lazy {
        pic(52f, 81f, res) { c ->
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE; maskFilter = BlurMaskFilter(8f, BlurMaskFilter.Blur.SOLID) }
            c.drawRect(24f, 24f, 28f, 57f, p)
        }
    }
}

/** A phone whose graphics chip refuses one goes without it; the app does not fall over. */
@RequiresApi(33)
internal fun shaderOf(name: String, text: String): RuntimeShader? = runCatching { RuntimeShader(text) }.onFailure { AppLog.add("perf", "code: no $name on this phone: ${it.message?.take(300)} · ui/CodeStage.kt shaderOf()") }.getOrNull()

// ---- the numbers of the wave and the galaxy (src/components/codePlayer/sceneMath.ts)

private class Pose(val t: Float, val len: Float, val now: Float, val cols: Int, val rows: Int, val line: Float, val ax: Float, val still: Boolean)

private fun ease(x: Float): Float = x.coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }
private fun rnd(a: Double, b: Double): Float = (sin(a * 127.1 + b * 311.7) * 43758.5453).let { it - floor(it) }.toFloat()
private fun waves(len: Float) = max(1, (len / 7.2f).roundToInt()) // always a whole number of them
private fun hitAt(p: Float) = max(0.45f, min(0.76f, 1 - 2.7f / p))
private fun fade(t: Float, len: Float) = min(1f, 2 * ease(t / 0.7f) * ease((len - t) / 0.7f))

/** Seconds since the lip hit the water, negative before. */
private fun sinceHit(t: Float, len: Float): Float {
    val n = waves(len)
    val p = len / n
    return t - floor(t / p).coerceIn(0f, n - 1f) * p - hitAt(p) * p
}

private fun shake(t: Float, len: Float): Float = sinceHit(t, len).let { if (t < 0 || t > len || it < 0 || it > 0.7f) 0f else exp(-it * 4.6f) * sin(it * 50) * 15 }
private fun flash(t: Float, len: Float): Float = sinceHit(t, len).let { if (t < 0 || t > len || it < 0 || it > 0.22f) 0f else (1 - it / 0.22f) * 0.2f }

@RequiresApi(33)
private operator fun RuntimeShader.set(name: String, v: Float) = setFloatUniform(name, v)

@RequiresApi(33)
private fun waveNumbers(s: RuntimeShader, o: Pose) {
    val n = waves(o.len)
    val p = o.len / n
    val hitPart = hitAt(p)
    val k = floor(o.t / p).coerceIn(0f, n - 1f)
    val f = max(0f, o.t / p - k)
    val hit = f * p - hitPart * p
    val up = ease(f / (hitPart * 0.62f))
    val curl = ease((f - hitPart * 0.46f) / (hitPart * 0.54f))
    val gone = ease(hit / 0.62f)
    val tall = (0.26f + 0.66f * up) * (1 - gone)
    val calm = if (k == n - 1f) 1 - ease(hit - 1.1f) else 1f
    val start = if (k > 0) 1f else ease(o.t / 0.8f)
    val lvl = (0.085f + 0.02f * sin(o.now * 1.1f)) * start * calm
    val vis = o.ax * 0.8f
    val a0 = (PI * 0.62).toFloat()
    s.setFloatUniform("grid", o.cols.toFloat(), o.rows.toFloat())
    s["S"] = o.now
    s["A"] = fade(o.t, o.len)
    s["line"] = o.line
    s["hit"] = hit
    s["K"] = tall
    s["curl"] = curl
    s["up"] = up
    s["gone"] = gone
    s.setFloatUniform("mid", -vis - 0.62f + (vis + 0.55f) * (1 - (1 - min(1f, f / hitPart)).pow(1.55f)) + max(0f, hit) * 0.1f, lvl + tall * (0.62f - 0.305f * curl.pow(6)))
    s["R"] = 0.285f * tall
    s.setFloatUniform("ang", a0, a0 - curl * PI.toFloat())
    s["lvl"] = lvl
    s["calm"] = calm
    s["start"] = start
    s["ax"] = o.ax
}

@RequiresApi(33)
private fun galaxyNumbers(g: RuntimeShader, o: Pose) {
    val s = o.now
    val rot = (s * 0.2f) % (2 * PI).toFloat()
    val flat = cos(0.9f + 0.13f * sin(s * 0.13f))
    val lean = -0.45f + 0.09f * sin(s * 0.09f)
    val c = cos(lean)
    val d = sin(lean)
    val free = o.rows - o.line
    val cy = o.line + free * 0.5f
    val sz = min(o.cols * GX * 0.58f, free * GY * 0.8f)
    // a star in an arm flares up every few seconds
    val kn = floor(s / 3.4f)
    val an = s - kn * 3.4f
    val r = 0.35f + rnd(kn.toDouble(), 91.0) * 0.45f
    val th = (if (rnd(kn.toDouble(), 92.0) < 0.5f) 0f else PI.toFloat()) - ln(r / 0.09f) * 2.15f + rot
    val x = r * cos(th)
    val y = r * sin(th) * flat
    val light = if (o.t < 2.4f) 0f else if (an < 0.18f) an / 0.18f else max(0f, 1 - (an - 0.18f) / 1.1f)
    val kc = floor((s + 2) / 5.3f)
    val ac = s + 2 - kc * 5.3f
    g.setFloatUniform("grid", o.cols.toFloat(), o.rows.toFloat())
    g["S"] = s
    g["A"] = fade(o.t, o.len)
    g["line"] = o.line
    g["t"] = o.t
    g.setFloatUniform("tilt", c, d)
    g["flat_"] = flat
    g["rot"] = rot
    g["beat"] = if (o.still) 0f else abs(sin(s * 2.1f)).pow(4)
    g.setFloatUniform("nova", o.cols / 2 + ((x * c - y * d) * sz) / GX, cy + ((x * d + y * c) * sz) / GY, light)
    val k = kc.toDouble()
    g.setFloatUniform("comet", o.cols * (0.15f + 0.8f * rnd(k, 95.0)), o.line + free * 0.05f + rnd(k, 96.0) * free * 0.25f, if (rnd(k, 97.0) < 0.5f) -1f else 1f, if (ac < 0.85f && !o.still) max(0.001f, ac) else 0f)
}

// ---- the camera

/** The clock, the camera and the cursor. Read while drawing; [tick] says that something moved. */
private class Stage {
    val tick = mutableLongStateOf(0L)
    var time = 0f
    var cur = -1
    val cam = floatArrayOf(0f, 0f, 1f, 0f, 0f) // x, y, zoom, roll and turn in degrees
    val vel = FloatArray(5)
    var headX = 0f
    var headY = 0f
    var headOn = true
    var frames = 0
    var late = 0

    fun step(rows: List<CodeRow>, xs: (Int) -> FloatArray?, w: Float, h: Float, dt: Float, playing: Boolean, real: Float, still: Boolean) {
        val n = rows.size
        // our own clock, pulled gently to the player's; a seek is followed at once
        var t = time + if (playing) dt * Fx.speed else 0f
        val err = real - t
        val jumped = abs(err) > 0.6f || cur < 0
        t = if (jumped) real else t + err * 0.08f
        time = t
        var i = if (jumped) 0 else min(cur, n - 1)
        while (i > 0 && rows[i].t > t) i--
        while (i < n - 1 && rows[i + 1].t <= t) i++
        cur = i
        val row = rows[i]
        // the cursor stands behind the last typed letter
        val p = ((t - row.t) / row.d).toFloat().coerceIn(0f, 1f)
        val x = xs(i)
        fun at(u: Float): Float {
            if (x == null) return (u * row.w).toFloat() * CELL
            val j = u * (x.size - 1)
            val a = j.toInt()
            return if (a >= x.size - 1) x.last() else x[a] + (x[a + 1] - x[a]) * (j - a)
        }
        val left = row.lv * 2 * CELL
        headX = left + if (x != null) x[(p * (x.size - 1) + 0.001f).toInt()] else at(p)
        headY = i * H
        headOn = !(p >= 1 && playing && (t * 2) % 1 > 0.55f)

        // the camera: on the letters while they are typed. After a line it stays there and sways until the next one is near.
        // Only the card of a song without lyrics is seen whole
        val zoom = min(w / (CELL * 19), h / (H * 4))
        fun stay(k: Int) = rows[k].sung || rows[k].fly != null
        val card = rows.none { it.sung }
        val go: FloatArray
        if (card && !stay(i) && !(i > 0 && stay(i - 1)) && i < n - 1) {
            var wide = 0f
            for (j in row.top..i) wide = max(wide, (rows[j].lv * 2 + rows[j].w).toFloat())
            wide += 1
            val tall = (i - row.top + 1) * H
            go = floatArrayOf((wide / 2 - 1.6f) * CELL, row.top * H + tall / 2, max(0.42f, minOf(1.1f, (w - 40) / ((wide + 3.4f) * CELL), h * 0.74f / tall)), sin(t * 0.7f), 0f)
        } else {
            var m = i
            var to = left + at(p)
            var rest = 0f
            if (stay(i)) rest = ((t - row.t - row.d) / 0.7).toFloat().coerceIn(0f, 1f)
            else if (i > 0) {
                // brackets: on the way to the next line already; behind the last one the camera stays where it was
                m = i + 1
                while (m < n && !stay(m)) m++
                if (m < n) to = rows[m].lv * 2 * CELL
                else {
                    m = i - 1
                    while (m > 0 && !stay(m)) m--
                    to = rows[m].lv * 2 * CELL + (xs(m)?.last() ?: (rows[m].w.toFloat() * CELL))
                    rest = 1f
                }
            }
            rest = ease(rest)
            // over a stretch of music the line moves up and leaves the screen to the picture
            val low = if (rows[m].fly != null) min(H * 2.35f, h / zoom * 0.23f) * rest else 0f
            go = floatArrayOf(
                to - CELL * 3.5f - 2.6f * CELL * rest, m * H + H / 2 + low, zoom,
                (if (m % 2 == 1) 6f else -6f) * (1 - rest) + sin(t * 0.95f + 1) * 4.5f * rest,
                (if (m == i) (p - 0.5f) * -20 else 10f) * (1 - rest) + sin(t * 0.7f) * 9 * rest,
            )
            if (!still) {
                go[0] += sin(t * 0.85f) * 1.5f * CELL * rest
                go[1] += sin(t * 1.25f) * 7 * rest
            }
        }
        if (still) { go[3] = 0f; go[4] = 0f }
        if (jumped) {
            go.copyInto(cam)
            vel.fill(0f)
        } else {
            val k = if (still) 120f else 46f
            val damp = 2 * sqrt(k)
            val steps = max(1, ceil(dt / 0.008f).toInt())
            val u = dt / steps
            repeat(steps) { for (j in 0 until 5) { vel[j] += ((go[j] - cam[j]) * k - vel[j] * damp) * u; cam[j] += vel[j] * u } }
        }
        tick.longValue++
    }
}

/** [area]: the television on the screen in dp, x, y, width, height. [onRow]: the row being typed. */
@Composable
fun CodeStage(rows: List<CodeRow>, active: Boolean, area: () -> Rect, onRow: (Int) -> Unit) {
    val context = LocalContext.current
    val density = androidx.compose.ui.platform.LocalDensity.current.density
    val pens = remember { Pens(ResourcesCompat.getFont(context, R.font.zyxcode) ?: Typeface.MONOSPACE, density) }
    val stage = remember(rows) { Stage() }
    val pics = remember(rows) { mutableStateMapOf<Int, RowPic>() }
    var at by remember(rows) { mutableIntStateOf(0) }
    val tell by rememberUpdatedState(onRow)
    LaunchedEffect(at, rows) {
        tell(at)
        pics.keys.filter { it < at - BEHIND - 4 || it > at + AHEAD + 4 }.forEach { pics.remove(it) }
        // the row being typed first, then those to come, then those above it
        val want = (at..min(rows.lastIndex, at + AHEAD)) + (at - 1 downTo max(0, at - BEHIND))
        for (i in want) if (i !in pics) pics[i] = withContext(Dispatchers.Default) { pens.row(rows[i], i) }
    }
    LaunchedEffect(rows, active) {
        if (!active) return@LaunchedEffect
        val still = coroutineContext[MotionDurationScale]?.scaleFactor == 0f
        var was = 0L
        while (true) withFrameNanos { now ->
            val ms = if (was == 0L) 16f else (now - was) / 1e6f
            was = now
            stage.frames++
            if (ms > 25) stage.late++
            val a = area()
            stage.step(rows, { pics[it]?.xs }, a.width, a.height, min(0.05f, ms / 1000), Now.playing && !Now.loading, Now.atMs() / 1000f, still)
            at = stage.cur
        }
    }
    DisposableEffect(stage) {
        onDispose { if (stage.frames > 120) AppLog.add("perf", "code player: ${stage.frames} frames, ${stage.late * 100 / stage.frames}% late (over 25 ms) · ui/CodeStage.kt") }
    }

    val guides = remember(rows) {
        rows.mapIndexedNotNull { i, r ->
            var j = i + 1
            while (j < rows.size && rows[j].lv > r.lv) j++
            if (j > i + 1) Triple(i, j, (r.lv * 2 + 0.4f) * CELL) else null
        }
    }
    val new = Build.VERSION.SDK_INT >= 33
    val glass = remember { if (new) shaderOf("glass", CODE_GLASS) else null }
    val scene = remember(rows) { if (new) Scene(pens, rows.none { it.sung }).takeIf { it.works } else null }
    val layer = rememberGraphicsLayer()
    val bent = glass != null
    val spread = if (bent) SPREAD else 1f
    Spacer(
        Modifier.fillMaxSize().then(
            if (glass == null || !new) Modifier else Modifier.graphicsLayer {
                stage.tick.longValue
                clip = true
                val a = area()
                glass.setFloatUniform("size", size.width / density, size.height / density)
                glass.setFloatUniform("area", a.left, a.top, a.width, a.height)
                glass.setFloatUniform("r", density)
                glass.setFloatUniform("rz", stage.cam[3] * RAD)
                glass.setFloatUniform("ry", stage.cam[4] * RAD)
                renderEffect = RenderEffect.createRuntimeShaderEffect(glass, "image").asComposeRenderEffect()
            },
        ).drawBehind {
            stage.tick.longValue
            if (stage.cur < 0) return@drawBehind
            val c = stage.cam
            val k = c[2] / spread * density // pixels per unit
            val time = stage.time
            val i = stage.cur
            val now = rows[i]
            val fly = (i downTo max(0, i - 6)).firstOrNull { rows[it].fly != null }
            val jolt = now.fly?.takeIf { rows.any { r -> r.sung } }?.let { shake(time - it.first.toFloat(), (it.second - it.first).toFloat()) } ?: 0f
            val a = area()
            // without the glass the page stands in the middle of the television itself
            val midX = if (bent) size.width / 2 else (a.left + a.width / 2) * density
            val midY = if (bent) size.height / 2 else (a.top + a.height / 2) * density
            val px = midX - c[0] * k
            val py = midY - (c[1] + jolt) * k
            translate(px, py) {
                scale(k, k, Offset.Zero) {
                    drawRect(Brush.horizontalGradient(0f to Color(0x00141B31), 0.28f to Color(0xFF141B31), 0.6f to Color(0xFF141B31), 1f to Color(0x00141B31), startX = -700f, endX = 1700f), Offset(-700f, i * H), Size(2400f, H))
                    val seen = guides.filter { it.first < i && it.second > i - BEHIND }
                    val deep = seen.lastOrNull { i < it.second }
                    for (g in seen) {
                        val from = max(g.first + 1, i - BEHIND)
                        drawRect(if (g === deep) Color(0xFF66719F) else Color(0xFF2B3143), Offset(g.third, from * H), Size(1.5f, max(0, min(i, g.second - 1) + 1 - from) * H))
                    }
                    for (q in max(0, i - BEHIND)..min(rows.lastIndex, i + 1)) pics[q]?.let { typed(it, rows, q, time, if (q >= i) 1f else if (q >= now.top) 0.74f else 0.32f) }
                    if (stage.headOn) drawImage(pens.beam, IntOffset.Zero, IntSize(pens.beam.width, pens.beam.height), IntOffset((stage.headX + 2 - 24).roundToInt(), (stage.headY + 6 - 24).roundToInt()), IntSize(52, 81), colorFilter = ColorFilter.tint(CURSOR[i % 5]))
                }
            }
            if (scene != null && fly != null && new) with(scene) { draw(layer, rows[fly], fly, pics[fly]?.xs, time, a, k, px, py) }
        }
    )
}

private const val RAD = (PI / 180).toFloat()

/** One row: its picture uncovered letter by letter, with a glow while it is the row being sung. */
private fun DrawScope.typed(m: RowPic, rows: List<CodeRow>, i: Int, time: Float, dim: Float) {
    val r = rows[i]
    if (time < r.t) return
    val p = ((time - r.t) / r.d).toFloat().coerceIn(0f, 1f)
    val end = if (p >= 1) m.w else if (p > 0) m.code + m.xs[(p * (m.xs.size - 1) + 0.001f).toInt()] + 1 else return
    val until = (rows.getOrNull(i + 1)?.t ?: 1e9).toFloat()
    val glow = if (time < until) 1f else max(0f, 1 - (time - until) / 0.3f)
    val tall = H + PADY * 2
    translate(-GUTTER, i * H - PADY) {
        clipRect(0f, 0f, end, tall) {
            val box = IntSize(m.w.roundToInt(), tall.roundToInt())
            if (glow > 0) drawImage(m.glow, IntOffset.Zero, IntSize(m.glow.width, m.glow.height), IntOffset.Zero, box, glow * dim, filterQuality = FilterQuality.Medium)
            drawImage(m.plain, IntOffset.Zero, IntSize(m.plain.width, m.plain.height), IntOffset.Zero, box, dim, filterQuality = FilterQuality.Medium)
        }
    }
}

/**
 * The picture that moves while only music plays: the wave, or the galaxy in a song without lyrics. A small picture (one pixel
 * is one character) is drawn into the corner of a layer, then that layer's effect turns it into letters. A phone that cannot
 * keep up draws it every second or third frame.
 */
@RequiresApi(33)
private class Scene(private val pens: Pens, private val galaxy: Boolean) {
    private val drawn = if (galaxy) shaderOf("galaxy", CODE_GALAXY) else shaderOf("wave", CODE_WAVE)
    private val glyphs = shaderOf("glyphs", CODE_GLYPHS)
    val works = drawn != null && glyphs != null
    private val small get() = drawn!!
    private val letters by lazy {
        glyphs!!.apply {
            val b = pens.strip()
            setInputBuffer("strip", BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply { filterMode = BitmapShader.FILTER_MODE_LINEAR })
            setFloatUniform("letter", GX * LETTER * pens.res, ceil(GY * LETTER * pens.res))
        }
    }
    private var pace = 1
    private var count = 0
    private var last = 0L
    private var seen = 0
    private var late = 0
    private var drawnAt = Float.NaN
    private var unit = 0f

    fun DrawScope.draw(layer: GraphicsLayer, r: CodeRow, row: Int, xs: FloatArray?, time: Float, a: Rect, k: Float, px: Float, py: Float) {
        val (from, to) = r.fly ?: return
        val t = time - from.toFloat()
        val len = (to - from).toFloat()
        if (t < 0 || t > len) return
        val now = System.nanoTime()
        seen++
        if (last != 0L && now - last > 25_000_000L) late++
        last = now
        if (seen >= 60) {
            if (late > 15 && pace < 3) pace++
            seen = 0
            late = 0
        }
        val z = min(a.width / (CELL * 19), a.height / (H * 4))
        val vh = a.height / z
        val cols = min(84, ceil(a.width / z / GX * 1.24f).toInt())
        val lines = min(72, ceil(vh / GY).toInt() + 2)
        val end = r.lv * 2 * CELL + (xs?.last() ?: (r.w.toFloat() * CELL))
        val top = row * H + H / 2 + min(H * 2.35f, vh * 0.23f) - vh / 2 - GY
        val left = end - CELL * 6 - cols * GX / 2
        val edge = 40f
        if (drawnAt != time && count++ % pace == 0 || unit == 0f) {
            drawnAt = time
            unit = k
            val o = Pose(t, len, time, cols, lines, (row * H + H - top) / GY, (cols * GX) / (lines * GY) * 0.5f, false)
            if (galaxy) galaxyNumbers(small, o) else waveNumbers(small, o)
            letters.setFloatUniform("grid", cols.toFloat(), lines.toFloat())
            letters.setFloatUniform("flash", if (galaxy) 0f else flash(t, len))
            letters.setFloatUniform("unit", k)
            letters.setFloatUniform("edge", edge)
            layer.record(IntSize(ceil((cols * GX + 2 * edge) * k).toInt(), ceil((lines * GY + 2 * edge) * k).toInt())) { drawRect(ShaderBrush(small), size = Size(cols * 2f, lines.toFloat())) }
            layer.renderEffect = RenderEffect.createRuntimeShaderEffect(letters, "cells").asComposeRenderEffect()
        }
        // the zoom may have moved on since it was drawn
        translate(px + (left - edge) * k, py + (top - edge) * k) { scale(k / unit, k / unit, Offset.Zero) { drawLayer(layer) } }
    }
}

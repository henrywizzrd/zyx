package com.henrywizzrd.zyx.android.ui

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.SystemClock
import android.text.TextPaint
import android.text.TextUtils
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Velocity
import com.henrywizzrd.zyx.android.keep.Placed
import com.henrywizzrd.zyx.android.keep.Places
import com.henrywizzrd.zyx.android.keep.Spot
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Downloads
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

private const val SCALE = 2f // points of the picture for one point of the surface
private const val BACK = 0xFF0B0911.toInt()
private const val HALF_PI = 1.5707964f

/** The globe of ZYX Lab (src/components/collection/Globe.tsx): the flat picture bent over a ball, the card being filled lifted, the chosen one in a white line. */
private const val BALL = """
uniform shader tex;
uniform float px;
uniform float2 res;
uniform float2 cam;
uniform float2 size;
uniform float R;
uniform float zoom;
uniform float ts;
uniform float pickOn;
uniform float4 pickR;
uniform float4 fxR[4];
uniform float2 fxV[4];
float2 near(float2 q, float2 c) { return mod(q - c + size * 0.5, size) - size * 0.5; }
half4 main(float2 at) {
  float2 p = (at / px - res * 0.5) / zoom;
  float r = length(p);
  float3 bg = float3(0.027, 0.024, 0.043);
  if (r >= R) return half4(half3(bg), 1.0);
  float th = asin(r / R);
  float2 q = cam;
  if (r > 0.001) q += p / r * (R * th);
  q = mod(q, size);
  float2 qs = q;
  float veil = 0.0;
  float lift = 0.0;
  float shade = 1.0;
  for (int i = 0; i < 4; i++) {
    float l = fxV[i].x;
    if (l > 0.001 || fxV[i].y > 0.001) {
      float2 dd = near(q, fxR[i].xy);
      float s = 1.0 + 0.09 * l;
      float rad = fxR[i].z * 0.22 * s;
      float2 e = abs(dd) - fxR[i].zw * s + rad;
      float sd = length(max(e, float2(0.0))) + min(max(e.x, e.y), 0.0) - rad;
      if (sd <= 0.0) { qs = fxR[i].xy + dd / s; veil = fxV[i].y; lift = l; }
      else { shade *= 1.0 - 0.5 * l * (1.0 - smoothstep(0.0, 18.0, sd)); }
    }
  }
  float3 col = float3(tex.eval(mod(qs, size) * ts).rgb);
  col = mix(col, float3(0.6, 0.58, 0.68), veil);
  col *= shade * (1.0 + 0.12 * lift);
  float2 b = abs(near(q, pickR.xy));
  float m = max(b.x - pickR.z, b.y - pickR.w);
  col = mix(col, float3(1.0), pickOn * smoothstep(-7.0, -3.0, m) * (1.0 - smoothstep(-1.0, 2.0, m)));
  col *= mix(0.16, 1.0, pow(cos(th), 1.15));
  float glow = max(0.0, 1.0 - length(p - float2(-0.28, -0.34) * R) / (R * 0.9));
  col += 0.06 * glow * glow;
  col = mix(bg, col, 1.0 - smoothstep(R * 0.93, R, r));
  return half4(half3(col), 1.0);
}"""

/** Where one looks at the globe from, and what moves on it. Nothing here is laid out again while it turns. */
internal class Globe(private val scope: CoroutineScope) {
    var picture by mutableStateOf<Bitmap?>(null)
    var frame by mutableLongStateOf(0L); private set
    var wide = 1f
    var tall = 1f
    val radius get() = max(wide, tall) * 0.64f
    var x = Places.W / 2; private set
    var y = Places.H / 2; private set
    var zoom = 1f; private set
    private var vx = 14f // a slow drift while nobody touches it
    private var vy = 4f
    private var held = false
    private var left = 0L
    private var was = 0L
    private var turned = false

    private class Glide(val x0: Float, val y0: Float, val dx: Float, val dy: Float, var from: Long = 0L)
    private var glide: Glide? = null

    /** Up to four cards can be changing at once. */
    class Lift(var at: Int = -1, val up: Animatable<Float, AnimationVector1D> = Animatable(0f), val veil: Animatable<Float, AnimationVector1D> = Animatable(0f))
    val lifts = List(4) { Lift() }
    private var next = 0

    private fun wrap(d: Float, m: Float) = ((d % m) + m * 1.5f) % m - m / 2

    fun step(now: Long, drift: Boolean) {
        val dt = if (was == 0L) 0f else min(0.05f, (now - was) / 1e9f)
        was = now
        val x0 = x
        val y0 = y
        val g = glide
        if (g != null) {
            if (g.from == 0L) g.from = now
            val t = ((now - g.from) / 900e6f).coerceIn(0f, 1f)
            val k = if (t < 0.5f) 4 * t * t * t else 1 - (-2 * t + 2).pow(3) / 2
            x = g.x0 + g.dx * k
            y = g.y0 + g.dy * k
            if (t >= 1f) {
                glide = null
                left = now
            }
        } else if (!held) {
            val speed = hypot(vx, vy)
            if (speed > 16f) 0.05f.pow(dt).let { vx *= it; vy *= it } // loses 95 % of its speed each second
            else if (drift && now - left > 5_000_000_000L) {
                vx += (14 - vx) * min(1f, dt * 2)
                vy += (4 - vy) * min(1f, dt * 2)
            } else 0.02f.pow(dt).let { vx *= it; vy *= it }
            if (hypot(vx, vy) < 0.5f) {
                vx = 0f
                vy = 0f
            }
            x += vx * dt
            y += vy * dt
        }
        // a globe that stands still is not drawn again
        if (x != x0 || y != y0 || turned) frame = now
        turned = false
    }

    fun grab() {
        glide = null
        held = true
        vx = 0f
        vy = 0f
    }

    fun move(dx: Float, dy: Float, by: Float) {
        turned = true
        x -= dx / zoom
        y -= dy / zoom
        if (by > 0f && by.isFinite()) zoom = (zoom * by).coerceIn(0.85f, 1.9f)
    }

    fun letGo(sx: Float, sy: Float) {
        held = false
        vx = -sx / zoom
        vy = -sy / zoom
        left = was
    }

    /** Turns until this place is in the middle, or [up] points above it. */
    fun face(at: Int, up: Float = 0f) {
        val s = Places.spots[at]
        vx = 0f
        vy = 0f
        glide = Glide(x, y, wrap(s.cx - x, Places.W), wrap(s.cy + up / zoom - y, Places.H))
    }

    /** The place of [free] nearest to what one looks at, [up] points above the middle. */
    fun nearest(free: List<Int>, up: Float): Int = free.minByOrNull { i -> Places.spots[i].let { hypot(wrap(it.cx - x, Places.W), wrap(it.cy - (y - up / zoom), Places.H)) } } ?: -1

    /** Which place is under the finger: the bend of the picture, backwards. */
    fun placeAt(ex: Float, ey: Float): Int {
        val px = (ex - wide / 2) / zoom
        val py = (ey - tall / 2) / zoom
        val r = hypot(px, py)
        if (r >= radius) return -1
        val k = if (r > 0.001f) radius * asin(r / radius) / r else 0f
        val qx = (x + px * k).mod(Places.W)
        val qy = (y + py * k).mod(Places.H)
        return Places.spots.indexOfFirst { qx >= it.x && qx < it.x + it.w && ((qy >= it.y && qy < it.y + it.h) || (qy + Places.H >= it.y && qy + Places.H < it.y + it.h)) }
    }

    private fun liftOf(at: Int): Lift = lifts.firstOrNull { it.at == at } ?: lifts[next].also { it.at = at; next = (next + 1) % 4 }

    /** The card rises and a veil covers it ... */
    fun raise(at: Int) {
        val l = liftOf(at)
        scope.launch { l.up.go(1f, 320, Out) }
        scope.launch { l.veil.go(1f, 320, Out) }
    }

    /** ... and once its new content is in the picture the veil clears and it sinks back. */
    fun settle(at: Int) {
        val l = lifts.firstOrNull { it.at == at } ?: return
        scope.launch { l.veil.go(0f, 520, FastOutSlowInEasing) }
        scope.launch {
            delay(380)
            l.up.go(0f, 460, FastOutSlowInEasing)
        }
    }

    /** A short rise, for a card that has just moved here. */
    fun pop(at: Int) {
        val l = liftOf(at)
        scope.launch {
            l.up.go(1f, 200, Out)
            l.up.go(0f, 420, FastOutSlowInEasing)
        }
    }

    private suspend fun Animatable<Float, AnimationVector1D>.go(to: Float, ms: Int, ease: Easing) = animateTo(to, tween(ms, easing = ease))

    private companion object {
        val Out = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
    }
}

@Composable
internal fun GlobeView(globe: Globe, picked: Int?, moving: Boolean, onTap: (Int) -> Unit, onHold: (Int) -> Unit) {
    val tapped by rememberUpdatedState(onTap)
    val heldOn by rememberUpdatedState(onHold)
    LaunchedEffect(moving) {
        val drift = coroutineContext[MotionDurationScale]?.scaleFactor != 0f
        if (moving) while (true) withFrameNanos { globe.step(it, drift) }
    }
    val shader = remember { if (Build.VERSION.SDK_INT >= 33) shaderOf("globe", BALL) else null }
    val paint = remember { Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG) }
    val pic = globe.picture
    remember(pic, shader) {
        if (Build.VERSION.SDK_INT >= 33 && shader != null && pic != null) {
            shader.setInputShader("tex", BitmapShader(pic, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply { filterMode = BitmapShader.FILTER_MODE_LINEAR })
            paint.shader = shader
        }
        0
    }
    Spacer(
        Modifier.fillMaxSize().pointerInput(globe) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val speed = VelocityTracker()
                var moved = false
                var done = false
                globe.grab()
                while (true) {
                    val rest = 420L - (SystemClock.uptimeMillis() - down.uptimeMillis)
                    val e: PointerEvent? = if (!moved && !done) (if (rest <= 0) null else withTimeoutOrNull(rest) { awaitPointerEvent() }) else awaitPointerEvent()
                    if (e == null) {
                        done = true
                        globe.placeAt(down.position.x / density, down.position.y / density).let { if (it >= 0) heldOn(it) }
                        continue
                    }
                    val fingers = e.changes.filter { it.pressed }
                    if (fingers.isEmpty()) {
                        if (!moved && !done) globe.placeAt(down.position.x / density, down.position.y / density).let { if (it >= 0) tapped(it) }
                        break
                    }
                    if (!moved && !done && (fingers.size > 1 || (fingers[0].position - down.position).getDistance() > viewConfiguration.touchSlop)) moved = true
                    if (moved) {
                        val by = e.calculatePan()
                        globe.move(by.x / density, by.y / density, e.calculateZoom())
                        if (fingers.size == 1) speed.addPosition(fingers[0].uptimeMillis, fingers[0].position) else speed.resetTracking()
                        e.changes.forEach { it.consume() }
                    }
                }
                val v = if (moved) speed.calculateVelocity() else Velocity.Zero
                globe.letGo(v.x / density, v.y / density)
            }
        }.drawBehind {
            globe.frame // draws again at every step
            globe.wide = size.width / density
            globe.tall = size.height / density
            if (pic == null) return@drawBehind
            if (Build.VERSION.SDK_INT >= 33 && shader != null) ball(globe, shader, paint, picked) else mesh(globe, pic, paint, picked)
        }
    )
}

private fun box(i: Int): FloatArray = if (i < 0) FloatArray(4) else Places.spots[i].let { floatArrayOf(it.cx, it.cy, (it.w - Places.GAP) / 2, (it.h - Places.GAP) / 2) }

@RequiresApi(33)
private fun DrawScope.ball(g: Globe, s: RuntimeShader, paint: Paint, picked: Int?) {
    s.setFloatUniform("px", density)
    s.setFloatUniform("res", g.wide, g.tall)
    s.setFloatUniform("cam", g.x.mod(Places.W), g.y.mod(Places.H))
    s.setFloatUniform("size", Places.W, Places.H)
    s.setFloatUniform("R", g.radius)
    s.setFloatUniform("zoom", g.zoom)
    s.setFloatUniform("ts", SCALE)
    s.setFloatUniform("pickOn", if (picked != null) 1f else 0f)
    s.setFloatUniform("pickR", box(picked ?: -1))
    val r = FloatArray(16)
    val v = FloatArray(8)
    g.lifts.forEachIndexed { i, l ->
        box(l.at).copyInto(r, i * 4)
        v[i * 2] = l.up.value
        v[i * 2 + 1] = l.veil.value
    }
    s.setFloatUniform("fxR", r)
    s.setFloatUniform("fxV", v)
    drawIntoCanvas { it.nativeCanvas.drawRect(0f, 0f, size.width, size.height, paint) }
}

/** Before Android 13 there are no shaders of one's own: the picture is bent as a net of small pieces, without the lifting. */
private fun DrawScope.mesh(g: Globe, pic: Bitmap, paint: Paint, picked: Int?) {
    val nx = 27
    val ny = 30
    val R = g.radius
    val reach = R * min(HALF_PI, asin(min(1f, hypot(g.wide, g.tall) / 2 / g.zoom / R)) + 0.08f)
    val cx = g.x.mod(Places.W)
    val cy = g.y.mod(Places.H)
    fun bend(qx: Float, qy: Float): Offset {
        val dx = qx - cx
        val dy = qy - cy
        val d = hypot(dx, dy)
        val k = if (d < 0.001f) 1f else R * sin(min(d / R, HALF_PI)) / d
        return Offset((g.wide / 2 + dx * k * g.zoom) * density, (g.tall / 2 + dy * k * g.zoom) * density)
    }
    drawIntoCanvas { canvas ->
        val c = canvas.nativeCanvas
        val to = FloatArray((nx + 1) * (ny + 1) * 2)
        for (i in floor((cx - reach) / Places.W).toInt()..floor((cx + reach) / Places.W).toInt()) for (j in floor((cy - reach) / Places.H).toInt()..floor((cy + reach) / Places.H).toInt()) {
            var n = 0
            for (v in 0..ny) for (u in 0..nx) bend((i + u / nx.toFloat()) * Places.W, (j + v / ny.toFloat()) * Places.H).let {
                to[n++] = it.x
                to[n++] = it.y
            }
            c.drawBitmapMesh(pic, nx, ny, to, 0, null, 0, paint)
        }
        val shade = Paint()
        val far = R * g.zoom * density
        val stops = FloatArray(12) { it / 11f }
        shade.shader = RadialGradient(size.width / 2, size.height / 2, far, IntArray(12) { val t = asin(min(1f, stops[it])); ((1 - (0.16f + 0.84f * cos(t).coerceAtLeast(0f).pow(1.15f))) * 255).toInt() shl 24 or 0x07060B }, stops, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, size.width, size.height, shade)
        if (picked != null) {
            val b = box(picked)
            val line = Path()
            val qx = b[0] + (((cx - b[0]) / Places.W).let { floor(it + 0.5f) }) * Places.W
            val qy = b[1] + (((cy - b[1]) / Places.H).let { floor(it + 0.5f) }) * Places.H
            val corners = listOf(-1f to -1f, 1f to -1f, 1f to 1f, -1f to 1f, -1f to -1f)
            for (k in 0 until 4) for (t in 0..6) {
                val f = t / 6f
                val o = bend(qx + b[2] * (corners[k].first * (1 - f) + corners[k + 1].first * f), qy + b[3] * (corners[k].second * (1 - f) + corners[k + 1].second * f))
                if (k == 0 && t == 0) line.moveTo(o.x, o.y) else line.lineTo(o.x, o.y)
            }
            c.drawPath(line, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3 * density; color = -1 })
        }
    }
}

// ---- the flat picture

/**
 * Every place drawn as a card (ZYX Lab, src/components/collection/globeTexture.ts): the cover, the title and the artist
 * on the cover's own blurred colours; an empty place is a grey card with a plus. Drawn off the main thread.
 */
internal class GlobePicture(private val scope: CoroutineScope, private val globe: Globe) {
    private val pen = Executors.newSingleThreadExecutor { Thread(it, "zyx-globe") }
    private val work = pen.asCoroutineDispatcher()
    private val flat = Bitmap.createBitmap((Places.W * SCALE).toInt(), (Places.H * SCALE).toInt(), Bitmap.Config.ARGB_8888)
    private val canvas = Canvas(flat).apply { drawColor(BACK) }
    private val drawn = arrayOfNulls<String>(Places.spots.size).also { it.fill("?") }
    private val filling = HashMap<Int, Long>()
    private var showing = false
    private var again = false

    fun close() = pen.shutdown()

    /** A card was just filled and is up: it sinks back when its cover is in the picture, or after a while without one. */
    fun wait(at: Int) {
        globe.raise(at)
        filling[at] = System.currentTimeMillis()
        scope.launch {
            delay(2600)
            if (filling.remove(at) != null) globe.settle(at)
        }
    }

    /** Brings the picture in line with what stands in the places. */
    fun sync(items: List<Placed?>) {
        val changed = items.indices.filter { drawn[it] != items[it]?.key }
        if (changed.isEmpty()) return
        for (i in changed) drawn[i] = items[i]?.key
        scope.launch {
            withContext(work) { for (i in changed) card(Places.spots[i], items[i], null, null, items[i]?.thumb != null) }
            show(changed.filter { items[it]?.thumb == null })
            for (some in changed.filter { items[it]?.thumb != null }.chunked(4)) {
                for (i in some) {
                    val it = items[i]!!
                    val s = Places.spots[i]
                    val cover = runCatching { Now.bitmap(Downloads.picture(it.thumb!!, min(720, (s.w * SCALE * 1.2f).toInt().coerceAtLeast(226))), (s.w * SCALE).toInt(), false) }.getOrNull()
                    if (drawn[i] != it.key) continue // something else stands there by now
                    withContext(work) { card(s, it, cover, cover?.let { b -> Now.soften(b).first }, false) }
                }
                show(some)
            }
        }
    }

    /** Hands a copy to the globe; [ready] are the cards that are complete in it. */
    private suspend fun show(ready: List<Int>) {
        try {
            val copy = withContext(work) { flat.copy(Bitmap.Config.HARDWARE, false) ?: flat.copy(Bitmap.Config.ARGB_8888, false) }
            globe.picture = copy
        } catch (e: OutOfMemoryError) {
            AppLog.add("perf", "My Collection: no memory for the globe's picture · ui/Globe.kt show()")
            return
        }
        val now = System.currentTimeMillis()
        for (at in ready) filling.remove(at)?.let { t ->
            scope.launch {
                delay(max(80L, 460 - (now - t)))
                globe.settle(at)
            }
        }
    }

    private fun card(s: Spot, it: Placed?, cover: Bitmap?, soft: Bitmap?, waiting: Boolean) {
        for (dy in if (s.y + s.h > Places.H) listOf(0f, -Places.H) else listOf(0f)) {
            canvas.save()
            canvas.scale(SCALE, SCALE)
            canvas.clipRect(s.x, s.y + dy, s.x + s.w, s.y + dy + s.h)
            paint(s, dy, it, cover, soft, waiting)
            canvas.restore()
        }
    }

    private fun middle(b: Bitmap): Rect = min(b.width, b.height).let { Rect((b.width - it) / 2, (b.height - it) / 2, (b.width + it) / 2, (b.height + it) / 2) }

    private fun paint(s: Spot, dy: Float, it: Placed?, cover: Bitmap?, soft: Bitmap?, waiting: Boolean) {
        val c = canvas
        val x = s.x + Places.GAP / 2
        val y = s.y + dy + Places.GAP / 2
        val w = s.w - Places.GAP
        val h = s.h - Places.GAP
        val pad = w * 0.07f
        val cw = w - pad * 2
        val r = w * 0.11f
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        c.drawColor(BACK)
        val body = Path().apply { addRoundRect(RectF(x, y, x + w, y + h), r, r, Path.Direction.CW) }
        val hue = if (it == null) 0f else hueOf(it.color, it.key)
        fun fade(top: Int, foot: Int) = LinearGradient(0f, y, 0f, y + h, top, foot, Shader.TileMode.CLAMP)
        if (cover != null && soft != null) {
            // the card takes its colour from its own cover, darker towards the foot so the title stays readable
            c.save()
            c.clipPath(body)
            c.drawBitmap(soft, null, RectF(x - (h - w) / 2, y, x + w + (h - w) / 2, y + h), p)
            p.shader = fade(0, 0x73000000)
            c.drawRect(x, y, x + w, y + h, p)
            c.restore()
        } else {
            p.shader = if (it != null && !waiting) fade(hsl(hue, 0.4f, 0.31f), hsl(hue, 0.46f, 0.15f)) else fade(0xFF3B3944.toInt(), 0xFF222029.toInt())
            c.drawPath(body, p)
        }
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1f
        p.color = 0x29FFFFFF
        c.drawPath(body, p)
        p.style = Paint.Style.FILL
        p.color = -1 // a picture takes the paint's strength too

        val box = RectF(x + pad, y + pad, x + pad + cw, y + pad + cw)
        val under = y + pad + cw
        val room = h - pad * 2 - cw
        if (it == null) {
            p.color = 0x12FFFFFF
            c.drawRoundRect(box, r * 0.7f, r * 0.7f, p)
            p.color = 0x4DFFFFFF
            val m = cw * 0.11f
            c.drawRect(box.centerX() - m, box.centerY() - m * 0.12f, box.centerX() + m, box.centerY() + m * 0.12f, p)
            c.drawRect(box.centerX() - m * 0.12f, box.centerY() - m, box.centerX() + m * 0.12f, box.centerY() + m, p)
            fun bar(top: Float, wide: Float, tall: Float, color: Int) {
                p.color = color
                c.drawRoundRect(x + pad, top, x + pad + wide, top + tall, tall / 2, tall / 2, p)
            }
            bar(under + room * 0.3f, cw * 0.62f, w * 0.055f, 0x21FFFFFF)
            bar(under + room * 0.3f + w * 0.1f, cw * 0.38f, w * 0.045f, 0x14FFFFFF)
            return
        }
        c.save()
        c.clipPath(Path().apply { addRoundRect(box, r * 0.7f, r * 0.7f, Path.Direction.CW) })
        if (cover != null) c.drawBitmap(cover, middle(cover), box, p)
        else if (waiting) {
            p.color = 0x12FFFFFF
            c.drawRect(box, p)
        } else {
            p.shader = LinearGradient(box.left, box.top, box.right, box.bottom, hsl(hue, 0.72f, 0.58f), hsl((hue + 48) % 360, 0.7f, 0.34f), Shader.TileMode.CLAMP)
            c.drawRect(box, p)
            p.shader = null
            val t = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xEDFFFFFF.toInt(); textSize = cw * 0.36f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
            c.drawText(it.title.trim().take(1).uppercase().ifEmpty { "♪" }, box.centerX(), box.centerY() - (t.ascent() + t.descent()) / 2, t)
        }
        c.restore()
        val big = w * 0.088f
        val small = w * 0.07f
        val top = under + max(0f, (room - big * 1.25f - small * 1.3f) / 2)
        fun line(text: String, y: Float, size: Float, color: Int, face: Typeface) {
            val t = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; textSize = size; typeface = face }
            c.drawText(TextUtils.ellipsize(text, t, cw, TextUtils.TruncateAt.END).toString(), x + pad, y - t.ascent(), t)
        }
        line(it.title, top, big, -1, Typeface.DEFAULT_BOLD)
        line(if (it.song != null) it.sub else if (it.album) "Album" else "Playlist", top + big * 1.28f, small, 0x99FFFFFF.toInt(), Typeface.create("sans-serif-medium", Typeface.NORMAL))
    }

    private fun hueOf(color: Int?, key: String): Float {
        if (color != null) {
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(color or (0xFF shl 24), hsv)
            if (hsv[1] * hsv[2] > 0.04f) return hsv[0]
        }
        return key.fold(0) { a, ch -> (a * 31 + ch.code) % 360 }.toFloat()
    }

    private fun hsl(h: Float, s: Float, l: Float): Int {
        val a = s * min(l, 1 - l)
        fun f(n: Int): Int {
            val k = (n + h / 30) % 12
            return (255 * (l - a * max(-1f, min(min(k - 3, 9 - k), 1f)))).toInt().coerceIn(0, 255)
        }
        return (0xFF shl 24) or (f(0) shl 16) or (f(8) shl 8) or f(4)
    }
}

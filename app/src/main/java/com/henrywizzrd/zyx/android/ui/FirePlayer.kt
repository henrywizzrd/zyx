package com.henrywizzrd.zyx.android.ui

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.R
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Repeat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/** The hand of the Fireplace and Beach players. */
val ITIM = FontFamily(Font(R.font.zyxhand))
private val HEAVY = FontFamily(Font(R.font.zyxtoon_black))

// The room is laid out on 390 by 844 and scaled to cover the screen. Every number is ZYX Lab's (src/screens/FireplacePlayer.tsx).
private const val SW = 390f
private const val SH = 844f
private val BOX = Rect(86.9f, 440.1f, 293.7f, 572.1f) // the firebox
private const val FOOT = 553.9f
private val BACK = listOf(listOf(102.9f, 30f, 62f, 0f), listOf(122.9f, 40f, 88f, 1.3f), listOf(144.9f, 36f, 104f, 0.6f), listOf(164.9f, 44f, 118f, 1.9f), listOf(235.7f, 36f, 100f, 2.9f), listOf(257.7f, 40f, 90f, 2.2f), listOf(277.7f, 30f, 60f, 3.1f))
private val FRONT = listOf(listOf(104.4f, 30f, 30f, 0.5f), listOf(123.1f, 34f, 44f, 1.7f), listOf(145.3f, 40f, 52f, 2.6f), listOf(169.9f, 42f, 64f, 3.5f), listOf(193.2f, 46f, 72f, 4.4f), listOf(217.8f, 42f, 62f, 5.1f), listOf(241.2f, 40f, 50f, 0.9f), listOf(263.4f, 34f, 40f, 2.2f), listOf(280.9f, 28f, 28f, 3.3f))
private val FLAME = listOf(Color(0xFFE8461F) to 1f, Color(0xFFFF8A25) to 0.78f, Color(0xFFFFC53D) to 0.56f, Color(0xFFFFF0A8) to 0.32f)
private const val FW = 600f
private const val FD = 130f
private const val X0 = 80f
private const val X1 = 488f

/** The hearth's top face, where the time bar lies: [u] across, [v] from back to front. */
private fun face(u: Float, v: Float): Offset {
    val l = 31.993f + (12.128f - 31.993f) * v
    val r = 376.119f + (390.725f - 376.119f) * v
    return Offset(l + (r - l) * u, 576.82f + (588.937f - 576.82f) * v)
}

private fun Path.tear(cx: Float, by: Float, w: Float, h: Float, sw: Float) {
    val tx = cx + sw; val ty = by - h
    moveTo(cx - w / 2, by); cubicTo(cx - w * 0.6f, by - h * 0.45f, tx - w * 0.35f, by - h * 0.75f, tx, ty); cubicTo(tx + w * 0.35f, by - h * 0.75f, cx + w * 0.6f, by - h * 0.45f, cx + w / 2, by); quadraticTo(cx, by + w * 0.35f, cx - w / 2, by); close()
}

private fun DrawScope.flames(of: List<List<Float>>, t: Float, base: Float, path: Path) {
    val now = of.map { (x, w, h, p) -> listOf(x, w, h * (1 + 0.16f * sin(t * 6.3f + p * 2.3f) + 0.07f * sin(t * 10.7f + p * 4.1f)), 5 * sin(t * 3.1f + p) + 2.2f * sin(t * 7.9f + p * 3)) }
    for ((x, w, h) in now) drawOval(Brush.radialGradient(listOf(Color(0x66FF7A22), Color(0x00FF7A22)), Offset(x, base - h * 0.35f), max(w * 1.1f, h * 0.7f)), Offset(x - w * 1.1f, base - h * 1.05f), Size(w * 2.2f, h * 1.4f), blendMode = BlendMode.Screen)
    for ((color, k) in FLAME) {
        path.rewind()
        for ((x, w, h, sw) in now) path.tear(x + sw * (1 - k) * 0.4f, base - 2 * (1 - k), w * (k * 0.85f + 0.15f), h * k, sw * k)
        drawPath(path, color)
    }
}

/** A rounded strip in the hearth's perspective. */
private fun Path.strip(x0: Float, x1: Float, yc: Float, r: Float) {
    for (i in 0..21) {
        val a = if (i <= 10) -PI / 2 + PI * i / 10 else PI / 2 + PI * (i - 11) / 10
        val x = (if (i <= 10) x1 - r else x0 + r) + cos(a).toFloat() * r
        val o = face(x / FW, (yc + sin(a).toFloat() * r) / FD)
        if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
    }
    close()
}

/** Drawn each time from scratch: a candle that breathes, shivers, and now and then ducks in a draught. */
private fun DrawScope.candle(x: Float, y: Float, w: Float, h: Float, r: Float, p: Float, t: Float, path: Path) {
    val draught = max(0f, sin(t * 0.53f + p * 1.9f)).pow(8)
    val lean = 0.9f * sin(t * 1.7f + p) + 0.45f * sin(t * 4.3f + p * 2.1f) + draught * (3.2f + 1.1f * sin(t * 11 + p))
    val tall = 1 + 0.07f * sin(t * 2.3f + p * 1.3f) + 0.035f * sin(t * 7.1f + p * 3) - 0.2f * draught
    for ((kw, kh, up, color) in listOf(Drop(1.12f, 1.07f, -0.4f, Color(0xFFFF9A2E)), Drop(0.94f, 0.94f, 0f, Color(0xFFFFE766)), Drop(0.56f, 0.56f, 0.7f, Color(0xFFFFFBD6)))) {
        val by = y - 1.2f - up; val a = w * kw / 2; val b = h * kh * tall; val tx = x + lean * kh; val my = by - b * 0.36f
        path.rewind()
        path.moveTo(tx, by - b)
        path.cubicTo(x + lean * 0.45f * kh + a * 0.28f, by - b * 0.74f, x + a + lean * 0.1f, by - b * 0.56f, x + a, my); path.cubicTo(x + a, by - b * 0.12f, x + a * 0.5f, by, x, by)
        path.cubicTo(x - a * 0.5f, by, x - a, by - b * 0.12f, x - a, my); path.cubicTo(x - a + lean * 0.1f, by - b * 0.56f, x + lean * 0.45f * kh - a * 0.28f, by - b * 0.74f, tx, by - b)
        path.close()
        drawPath(path, color)
    }
    drawOval(Color(0xFFA8420F), Offset(x - 1.15f, y - 5), Size(2.3f, 5.6f))
    val lit = (0.34f + 0.9f * (tall - 1) + 0.05f * sin(t * 9 + p)).coerceIn(0f, 1f)
    val at = Offset(x, y - h / 2)
    drawCircle(Brush.radialGradient(0f to Color(0xE6FFD36B), 0.4f to Color(0x59FFBE5A), 1f to Color(0x00FFBE5A), center = at, radius = r), r, at, lit, blendMode = BlendMode.Screen)
}
private data class Drop(val w: Float, val h: Float, val up: Float, val color: Color)

private class Pillow(val x: Float, val y: Float, val w: Float, val x0: Float, val y0: Float, val x1: Float, val y1: Float)
private val PILLOWS = mapOf(
    "shuf" to Pillow(89.3f, 660.5f, 36.5f, 64f, 639f, 116f, 687f), "prev" to Pillow(142.4f, 660.5f, 38.2f, 116f, 639f, 166.2f, 687f), "play" to Pillow(195.5f, 660.5f, 51.2f, 166.2f, 639f, 224.8f, 687f),
    "next" to Pillow(248.5f, 660.5f, 38.2f, 224.8f, 639f, 275f, 687f), "rep" to Pillow(301.6f, 660.5f, 36.5f, 275f, 639f, 327f, 687f),
    "heart" to Pillow(141.6f, 707.8f, 39.4f, 112f, 687f, 169f, 731f), "phones" to Pillow(194.8f, 707.8f, 39.4f, 169f, 687f, 221f, 731f), "queue" to Pillow(248.1f, 707.8f, 39.4f, 221f, 687f, 278f, 731f),
)

/** The Fireplace player: a warm room. The cover hangs on the chimney, the words rise out of the fire as smoke, the time lies on the hearth with a cookie on it, the buttons are pillows on the rug. */
@Composable
fun FirePlayer() = BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF2A1420)).clipToBounds()) {
    val song = Now.song ?: return@BoxWithConstraints
    val d = LocalDensity.current
    val scope = rememberCoroutineScope()
    val touch = LocalHapticFeedback.current
    val w = maxWidth.value
    val h = maxHeight.value
    val k = max(w / SW, h / SH)
    val ox = (w - SW * k) / 2
    val oy = (h - SH * k) / 2
    fun at(x: Float, y: Float, a: Float, b: Float) = Modifier.offset((ox + x * k).dp, (oy + y * k).dp).size((a * k).dp, (b * k).dp)
    SideEffect { Sheet.landing = { Rect(Offset((ox + 135.5f * k) * d.density, (oy + 209.7f * k) * d.density), Size(112 * k * d.density, 112 * k * d.density)) to 17 * k * d.density } }
    var queue by remember { mutableStateOf(false) }
    LaunchedEffect(Sheet.up) { if (!Sheet.up) queue = false }
    val t = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Sheet.up) { var last = 0L; while (Sheet.up) slowFrame { n -> if (last != 0L) t.floatValue = (t.floatValue + min(0.05f, (n - last) / 1e9f)) % 1000f; last = n } }
    val pos by rememberAt(500)
    var held by remember { mutableFloatStateOf(-1f) }
    val part = if (held >= 0) held else if (Now.lengthMs > 0) (pos / Now.lengthMs.toFloat()).coerceIn(0f, 1f) else 0f
    val grip = remember { Animatable(0f) }

    val logs = ImageBitmap.imageResource(R.drawable.fire_logs)
    val ruler = rememberTextMeasurer(8)
    val title = remember(song.id, song.title) { fit(ruler, song.title.uppercase(), ITIM, 26f, 250f, 17f, d.density) }
    val artist = remember(song.id, song.artist) { fit(ruler, song.artist, HEAVY, 13f, 250f, 10.4f, d.density) }
    Image(painterResource(R.drawable.fire_room), null, Modifier.offset(((w - SW * k) / 2).dp, ((h - SH * k) / 2).dp).requiredSizeAt(SW * k, SH * k), contentScale = ContentScale.FillBounds)
    val path = remember { Path() }
    Spacer(Modifier.fillMaxSize().drawBehind {
        val now = t.floatValue
        val u = density
        withTransform({ translate(ox * u, oy * u); scale(k * u, k * u, Offset.Zero) }) {
            clipRect(BOX.left, BOX.top, BOX.right, BOX.bottom) { flames(BACK, now, FOOT + 8, path); flames(FRONT, now + 0.4f, FOOT + 12, path) }
            drawImage(logs, IntOffset.Zero, IntSize(logs.width, logs.height), IntOffset(100, 541), IntSize(181, 32), filterQuality = FilterQuality.Medium)
            clipRect(BOX.left, BOX.top, BOX.right, BOX.bottom) {
                for (i in 0 until 10) { val u = ((now * (0.5f + ((i * 37) % 10) / 12f) + i * 0.7f) % 2) / 2; drawCircle(Color(0xFFFFE08A), 1.6f * (1 - u) + 0.3f, Offset(BOX.left + 20 + (i * 53) % 110 + 8 * sin(now * 4 + i), FOOT - u * 120)) }
            }
            // the fire's light over the room, and the candles on the mantel
            drawCircle(Brush.radialGradient(0f to Color(0x66FFB35C), 0.5f to Color(0x1AFF8A3D), 1f to Color(0x00FF8A3D), center = Offset(195f, 528.8f), radius = 380f), 380f, Offset(195f, 528.8f), (0.85f + 0.15f * sin(now * 6.1f) + 0.06f * sin(now * 13.7f)).coerceIn(0f, 1f), blendMode = BlendMode.Screen)
            candle(84.6f, 326.4f, 11.6f, 19.6f, 30f, 0f, now, path)
            candle(109.1f, 340f, 9.8f, 16.2f, 24f, 2.7f, now, path)
            // the time bar: milk white, a cookie on it
            val big = 1 + 0.25f * grip.value
            val xe = max(X0 + 60, X0 + (X1 - X0) * part + 18)
            fun strip(color: Color, a: Float, x0: Float, x1: Float, yc: Float, r: Float) { path.rewind(); path.strip(x0, x1, yc, r); drawPath(path, color, a) }
            strip(Color(0xFF7A3418), 0.35f, X0 - 5, X1 + 5, 65f, 35f)
            strip(Color(0xFF2E120C), 0.8f, X0, X1, 65f, 30f)
            strip(Color(0xFF1E0A06), 0.45f, X0 + 3, X1 - 3, 71f, 24f)
            strip(Color(0xFFEADFCD), 1f, X0 + 2, xe, 68f, 27f)
            strip(Color(0xFFFFFAF0), 1f, X0 + 2, xe, 66f, 26f)
            strip(Color.White, 0.8f, X0 + 10, xe - 8, 61f, 16f)
            val at = face((xe - 18) / FW, 0.5f) - Offset(0f, 2.5f)
            drawOval(Color(0x592A0C08), at + Offset(-13 * big, 0f), Size(26 * big, 9 * big))
            for ((dy, color) in listOf(2.6f to Color(0xFF9A5A24), 0f to Color(0xFFD99A4E))) {
                path.rewind()
                for (i in 0..22) { val a = i / 22f * 2 * PI.toFloat(); val j = (1 + 0.07f * sin(a * 5 + 1) + 0.04f * sin(a * 9)) * big; val x = at.x + cos(a) * 12 * j; val y = at.y + sin(a) * 6.6f * j + dy; if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }
                path.close()
                drawPath(path, color)
            }
            for ((cx, cy, r) in CHIPS) drawCircle(Color(0xFF4A2414), r * big, at + Offset(cx * big, cy * big))
        }
        // carved into the beams: the lit lip under the groove, the groove, its floor
        for ((of, y) in listOf(title to 94f, artist to 145.6f)) {
            val deep = if (y < 100) 1.3f else 0.9f
            withTransform({ translate(ox * u + SW / 2 * k * u, (oy + y * k) * u); scale(k * of.second, k * of.second, Offset.Zero) }) {
                val o = Offset(-of.first.size.width / 2f, -of.first.firstBaseline)
                drawText(of.first, Color(0xBFC47A78), o + Offset(0f, deep * u))
                drawText(of.first, Color(0xFF1C050C), o)
                drawText(of.first, Color(0xFF3D1322), o - Offset(0f, (deep - 0.2f) * u))
            }
        }
    })

    // ---- the cover on the chimney wall, warmed by the fire
    Box(at(135.5f, 209.7f, 112f, 112f).clip(RoundedCornerShape((17 * k).dp)).drawBehind {
        drawRect(Color(0xFF233A63)); Now.cover?.let { drawCover(it, Rect(0f, 0f, size.width, size.height)) }
        drawRect(Color(0x611E0C2C), size = Size(size.width, 7 * k * density))
        drawRect(Color(0xFFFF9A50), alpha = 0.08f + 0.05f * sin(t.floatValue * 6.1f))
    })

    Smoke(rememberLyrics(song, Sheet.up), at(BOX.left + 6, BOX.top, BOX.width - 12, BOX.height), k, t)

    for ((x, s) in listOf(83.4f to clock((part * Now.lengthMs).toLong()), 303.1f to clock(Now.lengthMs))) androidx.compose.foundation.text.BasicText(s, at(x - 30, 588f, 60f, 16f), TextStyle(Color(0xFF5A1E12), (10 * k).sp, FontWeight.ExtraBold, textAlign = TextAlign.Center, shadow = Shadow(Color(0x8CFFD2A8), Offset(0f, 1.1f * d.density), 0f)))

    // ---- the pillows
    val play = ImageBitmap.imageResource(R.drawable.fire_btns_play)
    val pause = ImageBitmap.imageResource(R.drawable.fire_btns_pause)
    val gold = ImageBitmap.imageResource(R.drawable.fire_btns_on)
    @Composable fun pillow(key: String, name: String, on: Boolean = false, one: Boolean = false, run: () -> Unit) {
        val p = PILLOWS.getValue(key)
        val press = remember { Animatable(0f) }
        Box(at(p.x - p.w / 2, p.y - p.w * 0.43f, p.w, p.w * 0.86f).semantics { contentDescription = name; selected = on; onClick { run(); true } }.pointerInput(key) {
            awaitEachGesture {
                awaitFirstDown().consume()
                scope.launch { press.animateTo(1f, tween(55)) }
                var out = false
                while (true) { val e = awaitPointerEvent(); val c = e.changes.first(); if (c.positionChange().getDistance() > 14) out = true; if (!c.pressed) { if (!out) { c.consume(); touch.performHapticFeedback(HapticFeedbackType.LongPress); run() }; break } }
                scope.launch { press.animateTo(1f, tween(45)); press.animateTo(0f, tween(130)) }
            }
        }) {
            Spacer(Modifier.offset(((p.x0 - p.x + p.w / 2) * k).dp, ((p.y0 - p.y + p.w * 0.43f) * k).dp).requiredSizeAt((p.x1 - p.x0) * k, (p.y1 - p.y0) * k).graphicsLayer { transformOrigin = TransformOrigin(0.5f, 1f); scaleY = 1 - 0.11f * press.value }.drawBehind {
                val from = if (on) gold else if (Now.playing) pause else play
                val z = from.width / 258.67f
                drawImage(from, IntOffset(((p.x0 - 66) * z).toInt().coerceAtLeast(0), ((p.y0 - 640.67f) * z).toInt().coerceAtLeast(0)), IntSize(((p.x1 - max(66f, p.x0)) * z).toInt().coerceAtMost(from.width - ((p.x0 - 66) * z).toInt().coerceAtLeast(0)), ((p.y1 - max(640.67f, p.y0)) * z).toInt().coerceAtMost(from.height - ((p.y0 - 640.67f) * z).toInt().coerceAtLeast(0))),
                    IntOffset(((max(66f, p.x0) - p.x0) * k * density).toInt(), ((max(640.67f, p.y0) - p.y0) * k * density).toInt()), IntSize(((min(324.67f, p.x1) - max(66f, p.x0)) * k * density).toInt(), ((min(729.67f, p.y1) - max(640.67f, p.y0)) * k * density).toInt()), filterQuality = FilterQuality.Medium)
            })
            if (one) Box(Modifier.align(Alignment.TopEnd).size((15 * k).dp).background(Color(0xFFFFF4E2), CircleShape), Alignment.Center) { Box(Modifier.size((12 * k).dp).background(Color(0xFFC8323C), CircleShape), Alignment.Center) { Words("1", (9 * k).sp, color = Color(0xFFFFF4E2), weight = FontWeight.Black) } }
        }
    }
    pillow("shuf", say("Trộn bài", "Shuffle"), Now.shuffle) { Now.toggleShuffle() }
    pillow("prev", say("Bài trước", "Previous")) { Now.previous() }
    pillow("play", if (Now.playing) say("Tạm dừng", "Pause") else say("Phát", "Play")) { Now.toggle() }
    pillow("next", say("Bài sau", "Next")) { Now.next() }
    pillow("rep", say("Lặp lại", "Repeat"), Now.repeat != Repeat.Off, Now.repeat == Repeat.One) { Now.turnRepeat() }
    pillow("heart", say("Thích", "Like"), Library.likes(song)) { Now.song?.let { Library.toggleLike(it) } }
    pillow("phones", say("Chế độ âm thanh", "Audio mode")) { openSound() }
    pillow("queue", say("Hàng đợi", "Queue")) { queue = true }

    // ---- the time bar: press or drag anywhere along the hearth's edge
    Spacer(at(56f, 562f, 278f, 44f).semantics { contentDescription = say("Tua", "Seek") }.pointerInput(k) {
        fun along(x: Float): Float { val l = face(X0 / FW, 0.5f).x; val r = face(X1 / FW, 0.5f).x; return ((x / (k * density) + 56 - l) / (r - l)).coerceIn(0f, 1f) }
        awaitEachGesture {
            val down = awaitFirstDown()
            down.consume()
            held = along(down.position.x)
            scope.launch { grip.animateTo(1f, tween(120)) }
            while (true) { val e = awaitPointerEvent(); val c = e.changes.first(); held = along(c.position.x); c.consume(); if (!c.pressed) break }
            Now.seek(held)
            scope.launch { grip.animateTo(0f, tween(160)); delay(500); held = -1f }
        }
    })
    for ((x, g, name) in listOf(Triple(22f, Glyphs.down, say("Đóng trình phát", "Close the player")), Triple(328f, Glyphs.dots, say("Thêm về bài này", "More about this song")))) Box(at(x, 50f, 40f, 40f).tap(name) { if (x < 100) scope.launch { Sheet.close() } else openSongMenu(song) }.background(Color(0x40000000), RoundedCornerShape((14 * k).dp)), Alignment.Center) { Icon(g, (21 * k).dp, Color.White) }

    // ---- the way in: a wooden door that swings open while the player comes up, and shuts as it is pulled down
    val door = ImageBitmap.imageResource(R.drawable.fire_door)
    Spacer(Modifier.fillMaxSize().graphicsLayer {
        val v = ((Sheet.p.value - 0.45f) / 0.55f).coerceIn(0f, 1f)
        val s = if (v < 0.5f) 4 * v * v * v else 1 - (-2 * v + 2).pow(3) / 2
        alpha = if (v >= 0.995f) 0f else 1f
        transformOrigin = TransformOrigin(0f, 0.5f)
        cameraDistance = 14f
        rotationY = -100f * s
    }.drawBehind { if (Sheet.p.value < 1f) { val z = max(size.width / door.width, size.height / door.height); drawImage(door, IntOffset.Zero, IntSize(door.width, door.height), IntOffset(((size.width - door.width * z) / 2).toInt(), ((size.height - door.height * z) / 2).toInt()), IntSize((door.width * z).toInt(), (door.height * z).toInt())) } })
    QueuePanel(queue) { queue = false }
}
private val CHIPS = listOf(Triple(-6f, -1f, 1.7f), Triple(1f, -3f, 1.5f), Triple(5f, 1f, 1.8f), Triple(-1f, 2.5f, 1.4f), Triple(7.5f, -2.5f, 1.2f), Triple(-8f, 2f, 1.1f), Triple(2f, 0f, 1f))

/** Its own size even when that is more than the room it is in, from the upper left corner. */
internal fun Modifier.requiredSizeAt(w: Float, h: Float): Modifier = layout { m, _ ->
    val p = m.measure(androidx.compose.ui.unit.Constraints.fixed((w * density).toInt(), (h * density).toInt()))
    layout(0, 0) { p.place(0, 0) }
}

/** One line no wider than [max] stage units: made smaller down to [least], then cut; and the scale that takes it from measured pixels to the stage. */
private fun fit(ruler: androidx.compose.ui.text.TextMeasurer, text: String, font: FontFamily, size: Float, max: Float, least: Float, density: Float): Pair<androidx.compose.ui.text.TextLayoutResult, Float> {
    fun set(s: Float, wide: Int) = ruler.measure(text, TextStyle(fontSize = s.sp, fontFamily = font), TextOverflow.Ellipsis, false, 1, androidx.compose.ui.unit.Constraints(maxWidth = wide))
    val room = (max * density).toInt()
    val whole = ruler.measure(text, TextStyle(fontSize = size.sp, fontFamily = font), softWrap = false, maxLines = 1).size.width
    return set((size * min(1f, room / whole.toFloat().coerceAtLeast(1f))).coerceAtLeast(least), room) to 1f
}

/** The line being sung rises out of the fire as smoke and slips up the flue. */
@Composable
private fun Smoke(of: LyricsState, modifier: Modifier, k: Float, t: androidx.compose.runtime.FloatState) {
    val at by rememberSung(of)
    val lines = of.words?.takeIf { it.timed }?.lines
    val none = of.ready && lines == null
    val text = if (none) say("Bài này chưa có lời chạy theo nhạc", "No timed lyrics for this song") else lines?.getOrNull(at)?.text?.trim().orEmpty()
    val rise = remember { mutableFloatStateOf(1f) }
    LaunchedEffect(at, none, Now.song?.id) {
        rise.floatValue = 0f
        val a = lines?.getOrNull(at)?.t ?: 0.0
        val long = if (none) 6.0 else ((lines?.getOrNull(at + 1)?.t ?: (a + 4.2)) - a).coerceIn(2.4, 7.0)
        // in step with the fire, about 30 times a second, not with every picture of the screen
        var from = 0L
        while (rise.floatValue < 1f) slowFrame { n -> if (from == 0L) from = n; rise.floatValue = ((n - from) / (long * 1e9)).toFloat().coerceAtMost(1f) }
    }
    if (text.isEmpty()) return
    Box(modifier.clipToBounds(), Alignment.TopCenter) {
        // everything that moves is read while drawing: a rising line never lays the room out again
        fun sm(a: Float, b: Float) = ((rise.floatValue - a) / (b - a)).coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }
        fun a() = sm(0f, 0.26f)
        fun b() = sm(0.72f, 1f)
        fun y() = (BOX.height - 40) + (BOX.height * 0.34f - BOX.height + 40) * a() + (-38 - BOX.height * 0.34f) * b()
        fun seen() = min(a() * 1.2f, 1f) * (1 - b() * 0.55f)
        Spacer(Modifier.size((150 * k).dp, (62 * k).dp).graphicsLayer { translationY = (y() - 30) * k * density; alpha = seen() }.drawBehind { drawOval(Brush.radialGradient(listOf(Color(0x8C1A0C08), Color(0x001A0C08)))) })
        Column(Modifier.fillMaxWidth().graphicsLayer {
            translationY = (y() - 24) * k * density
            alpha = seen()
            scaleX = 1 - 0.3f * b()
            rotationZ = sin(t.floatValue * 1.1f) * 0.8f
            // the blur goes in whole steps, so the words are not blurred anew for every picture
            if (Build.VERSION.SDK_INT >= 31) { val f = kotlin.math.round((2.4f * (1 - a()) + 0.35f + 2 * b()) * 4) / 4 * k * density / 2; renderEffect = BlurEffect(f, f, TileMode.Decal) }
        }, horizontalAlignment = Alignment.CenterHorizontally) {
            val size = if (text.length > 46) 13.5f else if (text.length > 34) 15.5f else 18f
            androidx.compose.foundation.text.BasicText(text, Modifier.fillMaxWidth(), TextStyle(Color(0xFFF6EEE6), (size * k).sp, fontFamily = ITIM, lineHeight = (size * 1.26f * k).sp, textAlign = TextAlign.Center, shadow = Shadow(Color(0xE6EFE3D8), Offset.Zero, 16f * k)), maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
    }
}

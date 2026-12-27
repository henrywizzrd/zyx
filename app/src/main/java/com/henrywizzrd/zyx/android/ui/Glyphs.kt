package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** One stroke or block of an icon in a 24 x 24 box; [clear] cuts it out of what lies below. */
class Mark(val path: Path, val width: Float = 0f, val round: Boolean = false, val clear: Boolean = false)

class Glyph(val scale: Float, vararg val marks: Mark) {
    val cut = marks.any { it.clear }
}

private fun d(text: String): Path = PathParser().parsePathString(text).toPath()
private fun dot(x: Float, y: Float, r: Float): Path = Path().apply { addOval(Rect(Offset(x, y), r)) }

/** The same drawings as ZYX Lab: src/components/DockIcons.tsx and NowPlayingScreen.tsx. */
object Glyphs {
    private const val HOUSE = "M12 2.8 L19.3 8.6 Q20.25 9.35 20.25 10.7 V20.25 H14.25 V15.2 Q14.25 14.25 13.3 14.25 H10.7 Q9.75 14.25 9.75 15.2 V20.25 H3.75 V10.7 Q3.75 9.35 4.7 8.6 Z"
    val home = Glyph(0.94f, Mark(d(HOUSE)), Mark(d(HOUSE), 2f, true))
    val library = Glyph(
        0.9f,
        Mark(d("M7.4 2.5 Q12 1.7 16.6 2.5"), 1.8f),
        Mark(d("M5.6 5.1 Q12 4.1 18.4 5.1"), 1.8f),
        Mark(d("M4.3 7.6 Q12 6.4 19.7 7.6 Q21.6 7.9 21.85 10 Q22.5 14.5 21.85 19 Q21.6 21.1 19.7 21.4 Q12 22.6 4.3 21.4 Q2.4 21.1 2.15 19 Q1.5 14.5 2.15 10 Q2.4 7.9 4.3 7.6 Z")),
        Mark(dot(9.5f, 17.1f, 2.4f), clear = true),
        Mark(d("M10.95 17 V10.7"), 1.75f, clear = true),
        Mark(d("M11.3 10.4 L15.3 11.6"), 2.4f, clear = true),
    )
    val settings = Glyph(
        0.92f,
        Mark(d("M7.6 2.8 H16.4 Q21.2 2.8 21.2 7.6 V16.4 Q21.2 21.2 16.4 21.2 H7.6 Q2.8 21.2 2.8 16.4 V7.6 Q2.8 2.8 7.6 2.8 Z")),
        Mark(d("M7 9.2 H14.7"), 1.9f, true, true),
        Mark(dot(14.7f, 9.2f, 2.75f), clear = true),
        Mark(dot(14.7f, 9.2f, 1.55f)),
        Mark(d("M9.3 14.8 H17"), 1.9f, true, true),
        Mark(dot(9.3f, 14.8f, 2.75f), clear = true),
        Mark(dot(9.3f, 14.8f, 1.55f)),
    )
    val search = Glyph(0.93f, Mark(dot(10.2f, 10.2f, 6.4f), 2.7f), Mark(d("M15 15 L20.6 20.6"), 2.9f))
    val repeat = Glyph(1f, Mark(d("M4 12.5V8.5A3.5 3.5 0 0 1 7.5 5H18.5M15.5 2L18.5 5L15.5 8M20 11.5V15.5A3.5 3.5 0 0 1 16.5 19H5.5M8.5 22L5.5 19L8.5 16"), 2f))
    val shuffle = Glyph(1f, Mark(d("M3 7H6.2Q8 7 9.1 8.5L14.9 15.5Q16 17 17.8 17H20.5M3 17H6.2Q8 17 9.1 15.5L10.2 14.2M13.8 9.8L14.9 8.5Q16 7 17.8 7H20.5M18 4.2L20.8 7L18 9.8M18 14.2L20.8 17L18 19.8"), 1.9f, true))
    val lyrics = Glyph(1f, Mark(d("M2.5 5H12.5M2.5 8.6H12.5M2.5 12.2H8"), 1.8f, true), Mark(d("M16 17.8V4.2A4.9 4.9 0 0 1 20.9 9.1"), 1.8f, true), Mark(dot(13.2f, 17.8f, 3.7f)))
    val queue = Glyph(1f, Mark(d("M5.75 3.75H18.25A2.75 2.75 0 0 1 18.25 9.25H5.75A2.75 2.75 0 0 1 5.75 3.75Z"), 1.8f, true), Mark(d("M3 14.5H11M3 19.5H11M17.5 13.5V20.5M14 17H21"), 1.8f, true))
    val headphones = Glyph(1f, Mark(d("M4 14V12A8 8 0 0 1 20 12V14"), 1.9f, true), Mark(d("M4 14.2H6.2Q7.4 14.2 7.4 15.4V18.6Q7.4 19.8 6.2 19.8H5.6Q4 19.8 4 18.2ZM20 14.2H17.8Q16.6 14.2 16.6 15.4V18.6Q16.6 19.8 17.8 19.8H18.4Q20 19.8 20 18.2Z")))
    val quiet = Glyph(1f, Mark(d("M4 9.5H7L11.5 5.5V18.5L7 14.5H4Z"), 1.6f, true), Mark(d("M4 9.5H7L11.5 5.5V18.5L7 14.5H4Z")), Mark(d("M15 9.6Q16.6 12 15 14.4"), 1.7f, true))
    val loud = Glyph(1f, Mark(d("M3 9.5H6L10.5 5.5V18.5L6 14.5H3Z"), 1.6f, true), Mark(d("M3 9.5H6L10.5 5.5V18.5L6 14.5H3Z")), Mark(d("M14 9.6Q15.6 12 14 14.4M16.8 7.4Q20 12 16.8 16.6M19.5 5.2Q24 12 19.5 18.8"), 1.7f, true))
    private const val RING = "M12 3A9 9 0 1 1 12 21A9 9 0 1 1 12 3Z"
    val save = Glyph(1f, Mark(d(RING), 1.8f), Mark(d("M12 8V16M8 12H16"), 1.8f, true))
    val saved = Glyph(1f, Mark(d(RING)), Mark(d(RING), 1.8f), Mark(d("M7.8 12.4L10.7 15.2L16.2 9.2"), 2.1f, true, true))
    val down = Glyph(1f, Mark(d("M5 9L12 16L19 9"), 2.2f, true))
    val dots = Glyph(1f, Mark(dot(5f, 12f, 1.9f)), Mark(dot(12f, 12f, 1.9f)), Mark(dot(19f, 12f, 1.9f)))
    val next = Glyph(1f, Mark(d("M3 6H15M3 12H10M3 18H10"), 1.9f, true), Mark(d("M14 11.5L20.5 15.7L14 20Z"), 1.6f, true), Mark(d("M14 11.5L20.5 15.7L14 20Z")))
    val moon = Glyph(1f, Mark(d("M20 14.2A8.3 8.3 0 1 1 9.8 4A6.6 6.6 0 0 0 20 14.2Z")), Mark(d("M20 14.2A8.3 8.3 0 1 1 9.8 4A6.6 6.6 0 0 0 20 14.2Z"), 1.6f, true))
    val share = Glyph(1f, Mark(d("M12 15V3.5M8 7.2L12 3.2L16 7.2M7 11H5.5V20.5H18.5V11H17"), 1.9f, true))
    private const val HEART = "M12 20.3C5.2 15.4 2.8 12 2.8 8.6A4.7 4.7 0 0 1 12 6.9A4.7 4.7 0 0 1 21.2 8.6C21.2 12 18.8 15.4 12 20.3Z"
    val heart = Glyph(0.96f, Mark(d(HEART), 1.9f, true))
    val heartFull = Glyph(0.96f, Mark(d(HEART)), Mark(d(HEART), 1.9f, true))
    val bubble = Glyph(1f, Mark(d("M12 4C7 4 3.2 7.2 3.2 11.4C3.2 13.6 4.2 15.5 5.8 16.8L5 20.4L9 18.5C10 18.7 11 18.8 12 18.8C17 18.8 20.8 15.6 20.8 11.4C20.8 7.2 17 4 12 4Z"), 1.9f, true))
    val plus = Glyph(1f, Mark(d("M12 4.5V19.5M4.5 12H19.5"), 2.1f, true))
    val minus = Glyph(1f, Mark(d(RING), 1.8f), Mark(d("M8 12H16"), 1.8f, true))
    val into = Glyph(1f, Mark(d(RING), 1.8f), Mark(d("M12 7.6V16M8.6 12.8L12 16.2L15.4 12.8"), 1.8f, true))
    val inFull = Glyph(1f, Mark(d(RING)), Mark(d(RING), 1.8f), Mark(d("M12 7.6V16M8.6 12.8L12 16.2L15.4 12.8"), 2f, true, true))
    val arrow = Glyph(1f, Mark(d("M12 4V19M5.5 12.8L12 19.3L18.5 12.8"), 2.6f, true))
    val back = Glyph(1f, Mark(d("M15 5L8 12L15 19"), 2.4f, true))
    val filter = Glyph(1f, Mark(d("M4 7H20M7 12H17M10 17H14"), 2f, true))
    val sort = Glyph(1f, Mark(d("M8 4.5V19M4.5 8L8 4.5L11.5 8M16 19.5V5M12.5 16L16 19.5L19.5 16"), 1.9f, true))
    val pencil = Glyph(1f, Mark(d("M5 19L5.8 15.2L16 5Q17 4 18 5L19 6Q20 7 19 8L8.8 18.2Z"), 1.8f, true))
    val bin = Glyph(1f, Mark(d("M4.5 7H19.5M9 7V4.5H15V7M6.5 7L7.4 19.5H16.6L17.5 7M10 10.5V16M14 10.5V16"), 1.8f, true))
    val note = Glyph(1f, Mark(d("M6 4H18V20H6ZM9 8.5H15M9 12H15M9 15.5H12.5"), 1.8f, true))
    val song = Glyph(1f, Mark(d("M9 17.5V6L19 4V15.5"), 2f, true), Mark(dot(6.6f, 17.5f, 2.6f)), Mark(dot(16.6f, 15.5f, 2.6f)))
    val person = Glyph(1f, Mark(dot(12f, 8.4f, 4f)), Mark(d("M4.5 20.2C4.9 16.2 8 14.2 12 14.2C16 14.2 19.1 16.2 19.5 20.2Z")))
    val tick = Glyph(1f, Mark(d("M5 12.5L10 17.5L19.5 7"), 2.2f, true))
    val close = Glyph(1f, Mark(d("M6 6L18 18M18 6L6 18"), 2f, true))
}

@Composable
fun Icon(glyph: Glyph, size: Dp, color: Color, modifier: Modifier = Modifier) {
    Spacer(
        modifier
            .size(size)
            .then(if (glyph.cut) Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen } else Modifier)
            .drawWithCache {
                val k = this.size.width / 24f
                val strokes = glyph.marks.map { if (it.width > 0f) Stroke(it.width, cap = if (it.round) StrokeCap.Round else StrokeCap.Butt, join = StrokeJoin.Round) else Fill }
                onDrawBehind {
                    withTransform({
                        scale(k, k, Offset.Zero)
                        scale(glyph.scale, glyph.scale, Offset(12f, 12f))
                    }) {
                        glyph.marks.forEachIndexed { i, m -> drawPath(m.path, color, style = strokes[i], blendMode = if (m.clear) BlendMode.Clear else BlendMode.SrcOver) }
                    }
                }
            }
    )
}

// Rounded triangles and bars (src/components/PlayerIcons.tsx): filled, with an outline of the same colour that rounds the corners
private fun Path.triangle(x: Float, y: Float, w: Float, h: Float, left: Boolean) {
    if (left) { moveTo(x + w, y); lineTo(x, y + h / 2); lineTo(x + w, y + h) } else { moveTo(x, y); lineTo(x + w, y + h / 2); lineTo(x, y + h) }
    close()
}

@Composable
private fun Solid(size: Dp, color: Color, round: Float, modifier: Modifier, build: Path.(Float) -> Unit) {
    Spacer(
        modifier.size(size).drawWithCache {
            val s = this.size.width
            val path = Path().apply { build(s) }
            val edge = Stroke(s * round, join = StrokeJoin.Round)
            onDrawBehind {
                drawPath(path, color)
                drawPath(path, color, style = edge)
            }
        }
    )
}

@Composable
fun SkipIcon(back: Boolean, size: Dp, color: Color) = Solid(size, color, 0.12f, Modifier) { s ->
    val p = s * 0.06f + s * 0.03f
    val h = s * 0.74f
    val w = (s - p * 2) / 2
    triangle(p, (s - h) / 2, w, h, back)
    triangle(p + w, (s - h) / 2, w, h, back)
}

@Composable
fun PlayPauseIcon(playing: Boolean, size: Dp, color: Color) {
    val v = animateFloatAsState(if (playing) 1f else 0f, tween(220), label = "play")
    Box(Modifier.size(size)) {
        Solid(size, color, 0.14f, Modifier.graphicsLayer {
            alpha = 1f - v.value
            scaleX = 1f - 0.35f * v.value
            scaleY = scaleX
            rotationZ = -90f * v.value
        }) { s ->
            val p = s * 0.07f + s * 0.03f
            val w = s * 0.78f
            triangle(p + (s - w) / 2 + s * 0.04f, p, w - p * 2, s - p * 2, false)
        }
        Solid(size, color, 0.03f, Modifier.graphicsLayer {
            alpha = v.value
            scaleX = 0.65f + 0.35f * v.value
            scaleY = scaleX
            rotationZ = 90f * (1f - v.value)
        }) { s ->
            val bar = s * 0.26f
            val gap = s * 0.16f
            val x = (s - bar * 2 - gap) / 2
            val corner = androidx.compose.ui.geometry.CornerRadius(bar * 0.38f)
            for (left in floatArrayOf(x, x + bar + gap)) addRoundRect(androidx.compose.ui.geometry.RoundRect(left, s * 0.08f, left + bar, s * 0.92f, corner))
        }
    }
}

/** A small turning arc while something loads. */
@Composable
fun Waiting(size: Dp, color: Color, modifier: Modifier = Modifier) {
    val turn = androidx.compose.animation.core.rememberInfiniteTransition(label = "wait")
        .animateFloat(0f, 360f, androidx.compose.animation.core.infiniteRepeatable(tween(850, easing = androidx.compose.animation.core.LinearEasing)), label = "wait")
    Spacer(modifier.size(size).graphicsLayer { rotationZ = turn.value }.drawWithCache {
        val w = 2.4.dp.toPx()
        val line = Stroke(w, cap = StrokeCap.Round)
        val box = androidx.compose.ui.geometry.Size(this.size.width - w, this.size.height - w)
        onDrawBehind { drawArc(color, 0f, 270f, false, Offset(w / 2, w / 2), box, style = line) }
    })
}

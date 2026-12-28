package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.R
import com.henrywizzrd.zyx.android.keep.Library
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** One of the last seven days. [level]: how much of the best day it had, 1 to 7; 0 = nothing. */
class Day(val name: String, val on: Boolean, val today: Boolean, val level: Int)

// ---- the number (ZYX Lab, Big in src/components/StreakCard.tsx)

private val DIGITS = listOf(
    "01110100011000110001100011000101110", "00100011000010000100001000010001110", "01110100010000100010001000100011111", "01110100010000100110000011000101110", "00010001100101010010111110001000010",
    "11111100001111000001000011000101110", "01110100001000011110100011000101110", "11111000010001000100010000100001000", "01110100011000101110100011000101110", "01110100011000101111000010000101110",
)

/** A disc whose edge goes in and out [n] times by [a], in a box of 100. */
fun cookie(n: Int, a: Float): Path = Path().apply {
    for (i in 0 until 120) {
        val t = i / 120f * 2 * PI.toFloat()
        val r = 50 - a + a * cos(n * t)
        if (i == 0) moveTo(50 + r * sin(t), 50 - r * cos(t)) else lineTo(50 + r * sin(t), 50 - r * cos(t))
    }
    close()
}

/** Draws a picture made in a box of [box] over the whole space. */
private fun DrawScope.boxed(box: Float, draw: DrawScope.() -> Unit) = scale(size.width / box, size.width / box, Offset.Zero) { draw() }

private val TEN = cookie(10, 3f)

@Composable
fun StreakNumber(n: Int) {
    val c = LocalColors.current
    val long = n > 99
    @Composable
    fun big(size: Int, weight: FontWeight, color: Color = c.text, space: Float = 0f) = BasicText(
        "$n", style = TextStyle(color = color, fontSize = size.sp, fontFamily = if (c.paper) ROUND else null, fontWeight = weight, letterSpacing = space.sp, lineHeight = (size * 0.92f).sp, lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)),
    )
    when (c.style) {
        "dot" -> {
            val s = "$n"
            val p = if (s.length > 2) 6.4f else 8.6f
            val off = if (c.dark) Color(0xFF2A2A2A) else Color(0xFFE6E6E3)
            Spacer(Modifier.size(((s.length * 6 - 1) * p).dp, (7 * p).dp).drawBehind {
                val q = p.dp.toPx()
                s.forEachIndexed { k, ch -> DIGITS[ch - '0'].forEachIndexed { i, v -> drawCircle(if (v == '1') c.text else off, q * 0.41f, Offset((k * 6 + i % 5 + 0.5f) * q, (i / 5 + 0.5f) * q)) } }
            })
        }
        "material" -> Box(Modifier.size(96.dp).drawBehind { boxed(100f) { drawPath(TEN, c.accent) } }, Alignment.Center) { big(if (long) 34 else 46, FontWeight.Bold, c.onAccent) }
        "paper" -> big(if (long) 62 else 88, FontWeight.Normal, c.accent)
        "code" -> Row(verticalAlignment = Alignment.Bottom) {
            big(if (long) 54 else 72, FontWeight.Bold)
            Words("d", 20.sp, Modifier.padding(bottom = 6.dp), c.accent, FontWeight.Bold)
        }
        else -> big(if (long) 60 else 84, if (c.minimal) FontWeight.SemiBold else FontWeight.ExtraBold, space = -4f)
    }
}

// ---- one day

private val SOFT = listOf(9 to 3.2f, 4 to 7f, 12 to 2.4f, 5 to 5f, 8 to 4f, 6 to 4f, 10 to 3f).map { cookie(it.first, it.second) }
private val EMPTY = cookie(9, 3.2f)
private val RAMP = listOf(0.16f, 0.24f, 0.34f, 0.46f, 0.6f, 0.78f, 1f)
private val GREYS = listOf(0xD6, 0xC2, 0xA6, 0x82, 0x5C, 0x38, 0x11).map { Color(it, it, it) }
private val LED = listOf(0xFF5CE1F2, 0xFF7FE3D0, 0xFF4FD0B0, 0xFF2FB893, 0xFF23A07C, 0xFF1C8A69, 0xFF1C8A69).map { Color(it) }

@Composable
private fun Mark(d: Day, i: Int) {
    val c = LocalColors.current
    when (c.style) {
        // a stud pressed into the card
        "dot" -> Box(Modifier.size(36.dp).pressed(c, CircleShape), Alignment.Center) {
            if (d.on) Spacer(Modifier.size(22.dp).background(c.text, CircleShape)) else if (d.today) Spacer(Modifier.size(9.dp).background(c.mark, CircleShape))
        }
        "material" -> Spacer(Modifier.size(40.dp).drawBehind {
            boxed(108f) {
                translate(4f, 4f) {
                    if (d.on) {
                        drawPath(SOFT[i], c.tint, if (i % 2 == 1) 0.62f else 1f)
                        drawPath(Path().apply { moveTo(34f, 52f); lineTo(46f, 63.5f); lineTo(68f, 38f) }, c.text, style = Stroke(6.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    } else drawPath(EMPTY, c.accent, if (d.today) 1f else 0.35f, Stroke(5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(11f, 8f))))
                }
            }
        })
        "minimal" -> Spacer(Modifier.padding(horizontal = 2.5.dp).fillMaxWidth().height(44.dp).then(
            if (d.on) Modifier.background(GREYS[if (c.dark) 6 - (i * 0.85f).roundToInt() else i], RoundedCornerShape(12.dp)) else Modifier.border(1.5.dp, if (d.today) c.soft else c.line, RoundedCornerShape(12.dp)),
        ))
        // three rows of lamps, as tall as the day was long
        "code" -> Spacer(Modifier.size(26.dp, 62.dp).drawBehind {
            val u = density
            for (q in 0 until 21) (q / 3).let { y -> drawCircle(if (d.on && y >= 7 - d.level) LED[y] else Color(0xFF22304C), 3 * u, Offset((4 + q % 3 * 9) * u, (4 + y * 9) * u)) }
            if (d.today && !d.on) drawRoundRect(Mint.mint, Offset(u, 52 * u), Size(24 * u, 9 * u), CornerRadius(2 * u))
        })
        else -> Box(
            Modifier.size(38.dp, 54.dp).background(if (d.on) c.accent.copy(alpha = RAMP[i]) else c.fill, RoundedCornerShape(19.dp)).then(if (d.today && !d.on) Modifier.border(2.dp, c.accent, RoundedCornerShape(19.dp)) else Modifier),
            Alignment.Center,
        ) { if (d.on) Icon(Glyphs.tick, 20.dp, if (i > 3) c.onAccent else c.accent) }
    }
}

@Composable
private fun RowScope.Column7(d: Day, i: Int) {
    val c = LocalColors.current
    Column(Modifier.weight(if (d.today) 1.32f else 1f), Arrangement.spacedBy(7.dp), Alignment.CenterHorizontally) {
        Mark(d, i)
        Words(d.name, 12.sp, color = if (d.today) c.text else c.soft, weight = if (d.today) FontWeight.Bold else FontWeight.Medium)
    }
}

/** The last seven days, marked the way the style does it. */
@Composable
fun StreakWeek(days: List<Day>, side: Int) {
    if (LocalColors.current.paper) PaperWeek(days, side)
    else Row(Modifier.padding(top = 18.dp, bottom = 20.dp).fillMaxWidth(), verticalAlignment = Alignment.Bottom) { days.forEachIndexed { i, d -> Column7(d, i) } }
}

/** How full each of the last seven days was, 1 to 7 against the best of them. */
@Composable
fun rememberLevels(): List<Int> {
    val v by produceState(List(7) { 1 }) {
        val h = Library.lastDays(7)
        val top = h.max()
        if (top > 0f) value = h.map { (it / top * 7).roundToInt().coerceAtLeast(1) }
    }
    return v
}

// ---- Paper: the week is a strip of the scene, a boat on the water or a fir on the hill for every day

private const val SW = 367f
private const val SH = 112f
private fun wave(x: Float) = 72 + 5 * sin(x * 0.026f + 1) + 2.25f * sin(x * 0.057f + 2)
private val TILT = listOf(-3f, 2f, -2f, 3f, -2f, 2f, -1f)
private val FIRS = listOf(40, 44, 48, 52, 56, 60, 52)
private val BOAT = lazy { PathParser().parsePathString("M-20 -14L-11 0H11L20 -14L8 -8L0 -26L-8 -8Z").toPath() }
private val FIR = lazy { PathParser().parsePathString("M0 -46L9 -30H5L13 -16H8L16 -3H-16L-8 -16H-13L-5 -30H-9Z").toPath() }
private fun placeOf(d: Day, i: Int) = if (d.today) 329f else 37 + i * 46.5f

@Composable
private fun PaperWeek(days: List<Day>, side: Int) {
    val c = LocalColors.current
    val sea = c.scene == "sea"
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.padding(top = 16.dp, bottom = 18.dp).wide(side.dp).fillMaxWidth().clipToBounds()) {
        val k = maxWidth.value / SW
        Spacer(Modifier.fillMaxWidth().height((SH * k).dp).drawBehind {
            val u = k * density
            fun pic(b: ImageBitmap?, x: Float, y: Float, w: Float, h: Float) {
                if (b != null) drawImage(b, dstOffset = IntOffset((x * u).roundToInt(), (y * u).roundToInt()), dstSize = IntSize((w * u).roundToInt(), (h * u).roundToInt()))
            }
            pic(Pics.now(if (sea) R.drawable.paper_streak_sea_back else R.drawable.paper_streak_forest_back), 0f, 0f, SW, SH)
            days.forEachIndexed { i, d ->
                val x = placeOf(d, i)
                val y = wave(x)
                if (d.on && sea) rotate(TILT[i], Offset(x * u, (y - 10) * u)) { pic(Pics.now(listOf(R.drawable.paper_sea_feed_1, R.drawable.paper_sea_feed_2, R.drawable.paper_sea_feed_3)[i % 3]), x - 25, y - 25, 50f, 30f) }
                else if (d.on) (FIRS[i] * 1.14f).let { h -> pic(Pics.now(R.drawable.paper_streak_fir), x - h * 52 / 132, y + 4 - h * 62 / 66, h * 52 / 66, h) }
                else translate(x * u, (y + if (sea) -1 else 0) * u) {
                    scale(u, u, Offset.Zero) {
                        val path = (if (sea) BOAT else FIR).value
                        val a = if (d.today) 1f else 0.4f
                        drawPath(path, Color(0xFFFFFAEB), 0.55f * a)
                        drawPath(path, if (sea) Color(0xFF7A3B1C) else Color(0xFF174338), a, Stroke(1.8f, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f))))
                    }
                }
            }
            pic(Pics.now(if (sea) R.drawable.paper_streak_sea_front else R.drawable.paper_streak_forest_front), 0f, 0f, SW, SH)
        })
        days.forEachIndexed { i, d -> Words(d.name, 12.sp, Modifier.offset(((placeOf(d, i) - 30) * k).dp, (89 * k).dp).width((60 * k).dp), if (d.today) c.text else c.soft, if (d.today) FontWeight.Bold else FontWeight.Medium, align = TextAlign.Center) }
    }
}

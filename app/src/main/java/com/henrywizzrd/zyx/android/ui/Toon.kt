package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.henrywizzrd.zyx.android.R
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/** What Pop and Cartoon have beside their colours. [line], [lift]: Pop's outline and hard shadow, in dp; [lip]: Cartoon's thick lower edge; [ground]: what lies behind the page. */
@Immutable
class More(val line: Float = 0f, val lift: Float = 0f, val shadow: Color = Color.Transparent, val lip: Color = Color.Transparent, val ground: String = "", val band: Int = 2)

// ---- Pop (ZYX Lab, src/theme/pop.ts)

private val LIME = Color(0xFFD4F25A)
class PopTheme(val id: String, val name: String, val dark: Boolean, val page: Color, val card: Color, val soft: Color, val accent: Color, val mark: Color, val text: Color = if (dark) Color(0xFFF4F4F0) else Color(0xFF111111))

val POPS = listOf(
    PopTheme("paper", "Paper", false, Color(0xFFFBFAF5), Color.White, Color(0xFF5A5A5A), LIME, Color(0xFF4D6600)),
    PopTheme("lilac", "Lilac", false, Color(0xFFA98BF5), Color.White, Color(0xFF33265A), LIME, Color(0xFF111111)),
    PopTheme("lemon", "Lemon", false, Color(0xFFFFD23F), Color.White, Color(0xFF5A4A10), Color(0xFFFF7A59), Color(0xFFA8320F)),
    PopTheme("bubblegum", "Bubblegum", false, Color(0xFFFF9BD0), Color.White, Color(0xFF5E2445), Color(0xFFFFD23F), Color(0xFF111111)),
    PopTheme("sky", "Sky", false, Color(0xFF7CC8F8), Color.White, Color(0xFF173F5C), Color(0xFFFFD23F), Color(0xFF111111)),
    PopTheme("mint", "Mint", false, Color(0xFF6FE3A5), Color.White, Color(0xFF174D31), Color(0xFFA98BF5), Color(0xFF4B2BA8)),
    PopTheme("night", "Night", true, Color(0xFF161618), Color(0xFF222226), Color(0xFFA4A4A0), LIME, LIME),
    PopTheme("grape", "Grape", true, Color(0xFF1E1530), Color(0xFF2C2145), Color(0xFFB2A6D6), Color(0xFFFF9BD0), Color(0xFFFF9BD0), Color(0xFFF4F0FF)),
)

internal fun popColors(theme: String, line: String, lift: String, tinted: Boolean, ground: String): Colors {
    val t = POPS.firstOrNull { it.id == theme } ?: POPS[0]
    val off = if (t.dark) Color(0xFF3A3A40) else Color(0xFFE4E2DA)
    return Colors(
        "pop", t.dark, t.page, t.card, t.card, t.text, t.soft, t.accent, Color(0xFF111111), t.text, t.text.copy(alpha = 0.1f), t.card, t.accent, t.card, off, onChosen = Color(0xFF111111), chosenName = t.mark, knob = t.accent, tonal = off, tint = t.card, round = 24.dp,
        more = More(when (line) { "thin" -> 1.5f; "chunky" -> 3.5f; else -> 2.5f }, when (lift) { "none" -> 0f; "long" -> 7f; else -> 4f }, if (tinted) t.accent else t.text, ground = ground),
    )
}

// ---- Cartoon (cartoon() in src/theme/skin.ts)

val TOONS = listOf("green" to Color(0xFF2FB37F), "blue" to Color(0xFF3FA9FF), "purple" to Color(0xFF8F7BF2), "pink" to Color(0xFFFF5D8F), "red" to Color(0xFFFF5A4E), "orange" to Color(0xFFFF9A3D))
val BANDS = listOf(0xFFFFF8EC to 0xFF2B2620, 0xFFFFEEF2 to 0xFF3A1F2B, 0xFFE2EFFB to 0xFF1C2740, 0xFFE4F6EC to 0xFF1D4638, 0xFFF0EBFC to 0xFF2A2148, 0xFFFFF5D6 to 0xFF3A3018).map { Color(it.first) to Color(it.second) }

internal fun toonColors(dark: Boolean, accent: String, ground: String, band: Int): Colors {
    val a = TOONS.firstOrNull { it.first == accent }?.second ?: TOONS[2].second
    val b = BANDS.getOrElse(band) { BANDS[2] }
    val page = if (ground == "band") (if (dark) b.second else b.first) else if (dark) Color(0xFF1D2440) else Color(0xFFE2EFFB)
    val card = if (dark) Color(0xFF2D3558) else Color.White
    val more = More(lip = if (dark) Color(0xFF161B33) else Color(0x2E3C4664), ground = ground, band = band)
    return Colors(
        "toon", dark, page, card, if (dark) Color(0xFF232A4A) else Color(0xFFEEF3FA), if (dark) Color(0xFFF3F0FF) else Color(0xFF3B3440), if (dark) Color(0xFFA7AECB) else Color(0xFF7D8396), a, Color.White,
        if (dark) Color(0xFF3A4268) else Color(0xFFE3E8F2), if (dark) Color(0x14FFFFFF) else Color(0x143B3440), card, a, card, if (dark) Color(0xFF3A4268) else Color(0xFFEEF3FA), onChosen = Color.White, chosenName = a,
        knob = if (dark) Color(0xFF3F4A78) else Color.White, tonal = if (dark) Color(0xFF3A4268) else Color(0xFFDFE5EF), tint = card, round = 40.dp, more = more,
    )
}

/** The card snow Fable drew, kept as it is: a cap along the top edge and both upper corners with a few drips (snowCapPath() in ToonSnow.tsx). The box is 8 wider than the thing and starts 4 to its left, 12 above it. */
private fun cap(w: Float, k: Float, seed: Int): Path {
    var s0 = max(1L, seed.toLong() % 2147483647L)
    fun rnd(): Float { s0 = s0 * 16807 % 2147483647L; return s0 / 2147483647f }
    val top = 11 - 5 * k
    val low = 14 + 5 * k
    val tipL = 20 + (9 + rnd() * 7) * k
    val tipR = 20 + (9 + rnd() * 7) * k
    val sL = min(30f, tipL - 8)
    val sR = min(30f, tipR - 8)
    return Path().apply {
        moveTo(4f, tipL); cubicTo(1f, tipL, 0f, tipL - 4, 0f, tipL - 8); lineTo(0f, sL); cubicTo(0f, max(top, sL - 13), 9f, top, 22f, top)
        var x = 22f
        while (x < w - 22) {
            val s = min(w - 22 - x, 28 + rnd() * 34)
            val h = (2 + rnd() * 4) * (0.4f + 0.8f * k)
            cubicTo(x + s * 0.25f, top - h, x + s * 0.75f, top - h, x + s, top)
            x += s
        }
        cubicTo(w - 9, top, w, max(top, sR - 13), w, sR); lineTo(w, tipR - 8); cubicTo(w, tipR - 4, w - 1, tipR, w - 4, tipR); cubicTo(w - 9, tipR, w - 9, low + 5, w - 17, low)
        x = w - 17
        while (x > 17) {
            val s = min(x - 17, 20 + rnd() * 28)
            val drip = rnd() < 0.28f
            val a = rnd()
            val b = rnd()
            val h = if (drip) (5 + a * 4) * k else (1.5f + a * 2.5f) * (0.4f + 0.6f * k)
            cubicTo(x - s * 0.2f, low + h, x - s * 0.8f, low + h, x - s, if (x - s <= 17) low else low - 1 + b * 2)
            x -= s
        }
        cubicTo(9f, low + 5, 9f, tipL, 4f, tipL)
        close()
    }
}

/** Snow on top of whatever this is, over its buttons and words; nothing outside Cartoon, and nothing on small things. [depth] 0: by its height. */
fun Modifier.snow(c: Colors, depth: Float = 0f): Modifier = if (!c.toon) this else drawWithCache {
    val w = size.width / density
    val h = size.height / density
    val path = if (w < 70 || h < 46) null else (floor(w) + 8).let { cap(it, if (depth > 0) depth else if (h < 76) 0.75f else if (h > 160) 1.2f else 1f, 300 + (it.toInt() % 997) * 7 + h.toInt() * 13) }
    onDrawWithContent {
        drawContent()
        if (path != null) for ((color, dy) in SNOW) translate(-4 * density, (dy - 12) * density) { scale(density, density, Offset.Zero) { drawPath(path, color) } }
    }
}
private val SNOW = listOf(Color(0x24283C5A) to 3.5f, Color(0xFFCFE6F7) to 2f, Color.White to 0f)

/** Behind every page of Cartoon: the sky or the scene picked, and flakes coming down, lowest of all. */
@Composable
fun ToonGround() {
    val c = LocalColors.current
    Box(Modifier.fillMaxSize().background(c.page)) {
        val picture = when (c.more.ground) { "ice" -> if (c.dark) R.drawable.toon_ice_dark else R.drawable.toon_ice_light; "night" -> if (c.dark) R.drawable.toon_night_dark else R.drawable.toon_night_light; else -> 0 }
        if (picture != 0) Image(painterResource(picture), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        val seen by rememberSeen()
        val at = remember { mutableFloatStateOf(0f) }
        LaunchedEffect(seen) {
            if (!seen || coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
            var last = 0L
            while (true) withFrameNanos { now -> if (now - last > 30_000_000) { last = now; at.floatValue = (now / 1_000_000 % 3_600_000L) / 1000f } }
        }
        Spacer(Modifier.fillMaxSize().drawBehind {
            val t = at.floatValue
            for (i in 0 until 14) {
                val side = 10f + (i * 7) % 12
                val long = 12f + (i * 5) % 9
                val v = (t / long + ((i * 1.9f) % 14) / 14) % 1f
                val x = ((i * 41) % 380) / 380f * size.width + ((i % 5) - 2) * 24 * density * v
                val y = (-30 + v * (size.height / density + 60)) * density
                translate(x, y) { scale(side / 20 * density, side / 20 * density, Offset.Zero) { rotate(v * 360 * long / 7, Offset.Zero) { for (a in 0..2) rotate(a * 60f, Offset.Zero) { drawPath(FLAKE, Color.White, 0.6f, Stroke(1.8f, cap = StrokeCap.Round)) } } } }
            }
        })
    }
}
private val FLAKE = Path().apply { moveTo(0f, -8f); lineTo(0f, 8f); moveTo(-2.5f, -5.5f); lineTo(0f, -3.5f); lineTo(2.5f, -5.5f); moveTo(-2.5f, 5.5f); lineTo(0f, 3.5f); lineTo(2.5f, 5.5f) }

/** Behind every page of Pop: plain, or dots or a grid in a faint ink. */
@Composable
fun PopGround() {
    val c = LocalColors.current
    Spacer(Modifier.fillMaxSize().background(c.page).drawWithCache {
        val ink = c.text.copy(alpha = if (c.more.ground == "dots") 0.18f else 0.09f)
        val step = (if (c.more.ground == "dots") 18 else 22) * density
        onDrawBehind {
            if (c.more.ground == "dots") { var y = step / 2; while (y < size.height) { var x = step / 2; while (x < size.width) { drawCircle(ink, 1.3f * density, Offset(x, y)); x += step }; y += step } }
            else if (c.more.ground == "grid") { var x = step; while (x < size.width) { drawLine(ink, Offset(x, 0f), Offset(x, size.height), density); x += step }; var y = step; while (y < size.height) { drawLine(ink, Offset(0f, y), Offset(size.width, y), density); y += step } }
        }
    })
}

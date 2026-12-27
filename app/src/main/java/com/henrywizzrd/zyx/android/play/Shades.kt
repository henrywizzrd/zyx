package com.henrywizzrd.zyx.android.play

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * The colours the Frame player takes from a cover (ZYX Lab, src/theme/coverGradient.ts and sceneOf() in FramePlayer.tsx).
 * [top] to [end] run down the screen, [side] and [third] glow in from the edges, [ink] is written on [accent].
 */
class Shades(val top: Color, val deep: Color, val end: Color, val side: Color, val third: Color, val accent: Color, val ink: Color) {
    companion object {
        val None = of(listOf(Hsl(240f, 0.13f, 0.23f)), emptyList(), Color(0xFFECEAE4))

        /** The strongest colours of a picture, counted by twelve steps of the colour wheel. */
        fun from(picture: Bitmap): Shades {
            val n = 16
            val px = IntArray(n * n)
            Bitmap.createScaledBitmap(picture, n, n, true).copy(Bitmap.Config.ARGB_8888, false).getPixels(px, 0, n, 0, 0, n, n)
            val bins = Array(12) { FloatArray(4) } // weight, then h, s and l times it
            var grey = 0
            var greyLight = 0f
            for (p in px) {
                val x = Hsl.of(((p shr 16) and 255) / 255f, ((p shr 8) and 255) / 255f, (p and 255) / 255f)
                if (x.s < 0.14f || x.l < 0.08f || x.l > 0.95f) {
                    grey++
                    greyLight += x.l
                    continue
                }
                val b = bins[floor(x.h / 30).toInt().mod(12)]
                val w = 0.4f + x.s
                b[0] += w
                b[1] += x.h * w
                b[2] += x.s * w
                b[3] += x.l * w
            }
            val all = (bins.sumOf { it[0].toDouble() }.toFloat() + grey * 0.4f).takeIf { it > 0f } ?: 1f
            val strong = bins.filter { it[0] > 1.5f }.sortedByDescending { it[0] }.take(4)
            val out = strong.map { Hsl(it[1] / it[0], (it[2] / it[0] * 1.15f).coerceIn(0.35f, 0.75f), (it[3] / it[0]).coerceIn(0.26f, 0.5f)) }.toMutableList()
            // a picture almost without colour gets cool greys instead
            val base = strong.firstOrNull()?.let { it[1] / it[0] } ?: 230f
            val light = if (grey > 0) greyLight / grey else 0.4f
            for (g in listOf(Hsl(base, 0.08f, light.coerceIn(0.3f, 0.46f)), Hsl(base, 0.1f, 0.2f), Hsl((base + 30) % 360, 0.12f, 0.36f), Hsl(base, 0.06f, 0.28f))) if (out.size < 4) out.add(g)
            val best = out.maxBy { it.s }
            val accent = if (best.s < 0.2f) Hsl(best.h, 0.12f, 0.88f) else Hsl(best.h, best.s.coerceIn(0.5f, 0.85f), 0.74f)
            return of(out, strong.map { it[0] / all }, accent.color)
        }

        private fun of(colours: List<Hsl>, share: List<Float>, accent: Color): Shades {
            val (h, s, l) = colours[0]
            fun at(i: Int, turn: Float, rest: Float): Color =
                if (i < share.size) colours[i].tame().color.copy(alpha = (share[i] * 3).coerceIn(0.3f, 0.92f)) else Hsl(h + turn, s, 0.4f).tame().color.copy(alpha = rest)
            val a = Hsl.of(accent.red, accent.green, accent.blue)
            return Shades(
                Hsl(h, s, (l * 1.12f).coerceIn(0.3f, 0.46f)).tame().color,
                Hsl(h, min(s, 0.7f), 0.15f).color,
                Hsl(h, min(s, 0.7f), 0.075f).color,
                at(1, 28f, 0.55f), at(2, -24f, 0.45f),
                accent, Hsl(a.h, a.s * 0.8f, 0.13f).color,
            )
        }
    }
}

private data class Hsl(val h: Float, val s: Float, val l: Float) {
    val color: Color get() = Color.hsl(h.mod(360f), s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))

    /** White words lie on it: a bright yellow or mint is taken down until they read well. */
    fun tame(): Hsl {
        var x = this
        while (x.l > 0.12f && x.color.luminance() > 0.24f) x = x.copy(l = x.l - 0.02f)
        return x
    }

    companion object {
        fun of(r: Float, g: Float, b: Float): Hsl {
            val hi = max(r, max(g, b))
            val lo = min(r, min(g, b))
            val l = (hi + lo) / 2
            val d = hi - lo
            if (d == 0f) return Hsl(0f, 0f, l)
            val h = when (hi) {
                r -> (g - b) / d + if (g < b) 6 else 0
                g -> (b - r) / d + 2
                else -> (r - g) / d + 4
            } * 60
            return Hsl(h, if (l > 0.5f) d / (2 - hi - lo) else d / (hi + lo), l)
        }
    }
}

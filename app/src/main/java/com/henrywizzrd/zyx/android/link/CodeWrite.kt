package com.henrywizzrd.zyx.android.link

import java.text.Normalizer
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** A piece of a row and its colour. */
class Bit(val text: String, val color: Long)

/**
 * A row of the file. [t] when its first letter is typed, [d] how long the typing takes, [lv] how deep it is indented, [w] letters
 * wide, [top] the row its part starts on, [sung] a line of the song (the others are the brackets around it), [fly] only music
 * follows this row: a picture moves between these two times.
 */
class CodeRow(val lv: Int, val bits: List<Bit>, val sung: Boolean, var t: Double, var d: Double, val w: Double) {
    var top = 0
    var fly: Pair<Double, Double>? = null
}

/** Turns a song's timed lines into a source file (ZYX Lab, src/components/codePlayer/write.ts): only names and brackets are added, every sung word stays, in its order. */
object CodeWrite {
    private val C = longArrayOf(0xFF38D39F, 0xFF4DB5FF, 0xFFFFB13D, 0xFFFF6B5E, 0xFF9FE8F5)
    private const val KEY = 0xFFB58CFF
    private const val DOT = 0xFF8A92B8
    private val BR = longArrayOf(0xFFFFD84A, 0xFFD98BFF, 0xFF5CC8FF)
    private val IF = Regex("^(nếu|if|si|wenn|se|jika|kung|если)$", RegexOption.IGNORE_CASE)
    private const val PART_MAX = 8 // lines in one function
    private const val BREAK = 6 // seconds without singing that end a part
    private const val MUSIC = 5 // seconds without singing that are shown as music

    private val GAPS = Regex("[\\s\\-–—/_]+")
    private val ENDS = Regex("^[^\\p{L}\\p{N}\\p{M}]+|[^\\p{L}\\p{N}\\p{M}]+$")
    private val MARKS = Regex("[()\\[\\]{}\"“”;,.!?…]")

    // Chinese, Japanese and Korean letters take a good one and a half
    private fun wide(c: Int) = c in 0x1100..0x11FF || c in 0x2E80..0x9FFF || c in 0xAC00..0xD7AF || c in 0xF900..0xFAFF || c in 0xFF00..0xFF60
    fun cells(s: String): Double = s.codePoints().toArray().sumOf { if (wide(it)) 1.667 else 1.0 }

    private fun up(s: String) = if (s.isEmpty()) s else s.codePointAt(0).let { String(Character.toChars(it)).uppercase(Locale.ROOT) + s.substring(Character.charCount(it)) }
    private fun camel(a: List<String>) = a.mapIndexed { i, x -> if (i > 0) up(x) else x }.joinToString("")
    private fun pairs(a: List<String>) = a.chunked(2).map(::camel)

    fun wordsOf(text: String): List<String> = Normalizer.normalize(text, Normalizer.Form.NFC).lowercase(Locale.ROOT).split(GAPS).map { it.replace(ENDS, "").replace(MARKS, "") }.filter { it.isNotEmpty() }

    fun nameOf(title: String): String {
        val first = title.replace(Regex("[(\\[].*?[)\\]]"), " ").split(Regex("\\s[|\\-–]\\s"))[0]
        val plain = Normalizer.normalize(first, Normalizer.Form.NFD).replace(Regex("[\\u0300-\\u036f]"), "").replace('đ', 'd').replace('Đ', 'D')
        val n = camel(wordsOf(plain.replace(Regex("['’]"), "")).take(4))
        return if (n.isEmpty()) "song" else if (n[0].isDigit()) "_$n" else n
    }

    // how long a line is typed for: over the singing, never stretched over the break behind it
    private fun typing(words: Int, gap: Double) = max(0.35, min(gap * 0.9, max(1.2, words * 0.55)))

    private class Sung(val t: Double, val end: Double, val words: List<String>)
    private class Part(val chorus: Boolean, val lines: List<Sung>)

    private fun split(lines: List<Triple<Double, String, Double?>>): List<Part> {
        val sung = lines.mapIndexed { i, (t, text, until) ->
            val words = wordsOf(text)
            val next = lines.getOrNull(i + 1)?.first ?: (t + 5)
            Sung(t, if (until != null && until != 0.0) max(t + 0.2, min(until, max(next, t + 0.2))) else t + typing(words.size, max(0.2, next - t)), words)
        }.filter { it.words.isNotEmpty() }
        val seen = sung.groupingBy { it.words.joinToString(" ") }.eachCount()
        val back = sung.map { (seen[it.words.joinToString(" ")] ?: 0) > 1 }
        val parts = ArrayList<Part>()
        var cur = ArrayList<Sung>()
        var backs = 0
        fun close() {
            if (cur.isNotEmpty()) parts.add(Part(backs * 2 > cur.size, cur))
            cur = ArrayList()
            backs = 0
        }
        sung.forEachIndexed { i, l ->
            val prev = cur.lastOrNull()
            if (prev != null && (l.t - prev.end >= BREAK || cur.size >= PART_MAX || (cur.size >= 3 && back[i] != back[i - 1]))) close()
            cur.add(l)
            if (back[i]) backs++
        }
        close()
        return parts
    }

    // one line as a call: first.second(third + fourth . fifth + sixth …   chained: .first(second + third …
    private fun call(q: List<String>, k: Int, lv: Int, chained: Boolean = false): Pair<List<Bit>, Long> {
        fun c(i: Int) = C[(i + k) % 5]
        val b = BR[lv % 3]
        val out = ArrayList<Bit>()
        if (chained) {
            out.add(Bit(".", DOT)); out.add(Bit(q[0], c(0)))
        } else {
            out.add(Bit(q[0], c(0)))
            if (q.size > 1) { out.add(Bit(".", DOT)); out.add(Bit(q[1], c(1))) }
        }
        out.add(Bit("(", b))
        pairs(q.drop(if (chained) 1 else 2)).forEachIndexed { i, t ->
            if (i > 0) out.add(Bit(".", DOT))
            out.add(Bit(t, c(i + 2)))
        }
        return out to b
    }

    private class Rows : ArrayList<CodeRow>() {
        fun row(lv: Int, bits: List<Bit>, line: Sung? = null) = add(CodeRow(lv, bits, line != null, line?.t ?: 0.0, if (line != null) line.end - line.t else 0.0, bits.sumOf { cells(it.text) }))
    }

    /** [lines]: when, the words, and when they have been sung where that is known. */
    fun write(title: String, lines: List<Triple<Double, String, Double?>>, duration: Double): List<CodeRow> {
        val parts = split(lines)
        if (parts.isEmpty()) return emptyList()
        val rows = Rows()
        fun end(b: Long) = listOf(Bit(")", b), Bit(";", DOT))
        var verses = 0
        var choruses = 0
        var k = 0
        rows.row(0, listOf(Bit("export async function ", KEY), Bit(nameOf(title), C[1]), Bit("()", BR[0]), Bit(" {", BR[0])))
        for (p in parts) {
            val top = rows.size
            val ls = p.lines
            rows.row(1, listOf(Bit("function ", KEY), Bit(if (p.chorus) "chorus${++choruses}" else "verse${++verses}", C[1]), Bit("()", BR[1]), Bit(" {", BR[1])))
            if (ls.size > 1 && ls[0].words.size > 2 && IF.matches(ls[0].words[0])) {
                val q = ls[0].words
                val rest = if (q.size > 3) listOf(Bit(".", DOT), Bit(camel(q.drop(3)), C[(k + 1) % 5])) else emptyList()
                // the sung word itself is the keyword when it is "if"; any other language keeps its own word
                rows.row(2, listOf(Bit(if (q[0] == "nếu") "if " else "${q[0]} ", KEY), Bit("(", BR[2]), Bit(camel(q.subList(1, 3)), C[k % 5])) + rest + listOf(Bit(")", BR[2]), Bit(" {", BR[2])), ls[0])
                k++
                ls.drop(1).forEachIndexed { i, l ->
                    val (t, b) = call(l.words, k++, 0)
                    rows.row(3, (if (i == ls.size - 2 && ls.size > 2) listOf(Bit("return ", KEY)) else emptyList()) + t + end(b), l)
                }
                rows.row(2, listOf(Bit("}", BR[2])))
            } else for (g in ls.chunked(4)) {
                val (t, b) = call(g[0].words, k++, 2)
                val block = g.size > 2
                rows.row(2, if (block) t + listOf(Bit(if (g[0].words.size > 2) ", " else "", DOT), Bit("() => ", KEY), Bit("{", BR[0])) else t + end(b), g[0])
                if (block) {
                    val (t1, b1) = call(g[1].words, k++, 1)
                    rows.row(3, t1 + Bit(")", b1), g[1])
                    val (t2, b2) = call(g[2].words, k++, 2, true)
                    rows.row(4, t2 + end(b2), g[2])
                    rows.row(2, listOf(Bit("}", BR[0]), Bit(")", BR[2]), Bit(";", DOT)))
                } else if (g.size > 1) {
                    val (t1, b1) = call(g[1].words, k++, 2)
                    rows.row(2, t1 + end(b1), g[1])
                }
                if (g.size > 3) {
                    val (t3, b3) = call(g[3].words, k++, 2)
                    rows.row(2, t3 + end(b3), g[3])
                }
            }
            rows.row(1, listOf(Bit("}", BR[1])))
            for (i in top until rows.size) rows[i].top = top
        }
        rows.row(0, listOf(Bit("}", BR[0])))
        rows.last().top = rows[rows.size - 2].top
        rows[0].top = 0
        // the first part is seen with the line above it
        var i = 1
        while (i < rows.size && rows[i].top == 1) rows[i++].top = 0
        time(rows, duration)
        return rows
    }

    /** A song without timed lyrics: what the app knows about it, typed as the player opens. */
    fun info(title: String, artist: String, duration: Double): List<CodeRow> {
        val rows = Rows()
        var t = 0.2
        fun row(lv: Int, bits: List<Bit>) {
            rows.row(lv, bits)
            rows.last().let { it.t = t; it.d = min(0.5, 0.02 * it.w + 0.06); t += it.d + 0.08 }
        }
        fun cut(s: String) = (if (s.codePointCount(0, s.length) > 24) s.substring(0, s.offsetByCodePoints(0, 23)) + "…" else s).replace('\'', '’')
        fun field(k: String, v: String, c: Long) = row(1, listOf(Bit(k, C[1]), Bit(": ", DOT), Bit(v, c), Bit(",", DOT)))
        row(0, listOf(Bit("const ", KEY), Bit("song", C[4]), Bit(" = ", DOT), Bit("{", BR[0])))
        field("title", "'${cut(title)}'", C[0])
        field("artist", "'${cut(artist)}'", C[0])
        if (duration > 0) field("duration", "${duration.roundToInt()}", C[2])
        row(0, listOf(Bit("}", BR[0]), Bit(";", DOT)))
        row(0, listOf(Bit(" ", DOT)))
        row(0, listOf(Bit("export function ", KEY), Bit(nameOf(title), C[1]), Bit("()", BR[0]), Bit(" {", BR[0])))
        row(1, listOf(Bit("while ", KEY), Bit("(", BR[1]), Bit("song", C[4]), Bit(".", DOT), Bit("isPlaying", C[3]), Bit(")", BR[1]), Bit(" {", BR[1])))
        row(2, listOf(Bit("listen", C[1]), Bit("(", BR[2]), Bit("song", C[4]), Bit(")", BR[2]), Bit(";", DOT)))
        // the song itself: a galaxy until it ends, then the brackets close
        val last = rows.last()
        val from = last.t + last.d + 0.5
        t = max(from + 0.5, if (duration > 0) duration - 0.6 else 1e7)
        last.fly = from to t - 1.6
        row(1, listOf(Bit("}", BR[1])))
        row(0, listOf(Bit("}", BR[0])))
        return rows
    }

    /** The part a row belongs to, as the path above the code shows it: verse1(). */
    fun partAt(rows: List<CodeRow>, i: Int): String {
        for (j in min(i, rows.size - 1) downTo 0) if (rows[j].lv == 1 && rows[j].bits[0].text == "function ") return "${rows[j].bits[1].text}()"
        return ""
    }

    // The brackets have no time of their own: they are typed right before the next sung line, so that a pause is spent on the
    // line that was just sung. In a short pause they share what there is
    private fun time(rows: List<CodeRow>, duration: Double) {
        var i = 0
        while (i < rows.size) {
            if (rows[i].sung) { i++; continue }
            var j = i
            while (j < rows.size && !rows[j].sung) j++
            val from = if (i > 0) rows[i - 1].t + rows[i - 1].d else 0.0
            val to = rows.getOrNull(j)?.t ?: max(from + 0.75 + (j - i) * 0.3, duration - 0.3)
            val each = min(0.3, max(0.0, to - from) / (j - i + 1))
            for (m in i until j) {
                rows[m].t = if (m > 0) to - each * (j - m) else each * 0.4
                rows[m].d = max(0.001, min(each * 0.85, 0.02 * rows[m].w + 0.06))
            }
            i = j
        }
        rows.forEachIndexed { k, r ->
            val end = r.t + r.d
            val next = rows.getOrNull(k + 1)?.t ?: end
            if ((r.sung || k == 0) && next - end >= MUSIC) r.fly = end + 0.5 to next - 1.6
        }
    }
}

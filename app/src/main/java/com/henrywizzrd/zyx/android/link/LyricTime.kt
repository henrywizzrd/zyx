package com.henrywizzrd.zyx.android.link

import androidx.compose.runtime.Immutable
import java.text.Normalizer
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

/**
 * When every line and word of a lyric is sung: the rules of ZYX Lab (src/music/lyricTime.ts), so a lyric edited in one app
 * runs the same in the other. What the listener changed is laid over the lyric that was found. No screen and no storage
 * here (scripts/test/lyrictime.kt).
 */
@Immutable
data class EditLine(val t: Double, val end: Double, val w: List<Double>, val text: String)

/** What one listener changed on one song. [off]: seconds added to every time. [lines]: their own lyric. */
@Immutable
data class LyricEdit(val off: Double = 0.0, val mode: String? = null, val lines: List<EditLine>? = null) {
    val empty get() = off == 0.0 && mode == null && lines == null
}

object LyricTime {
    private val SPACE = Regex("\\s+")
    private val MARKS = Regex("[\\u0300-\\u036f]")
    private val CJK = Regex("[\\u3040-\\u30ff\\u3400-\\u9fff\\uac00-\\ud7af]")
    private val NOT_LETTER = Regex("[^\\p{L}]")
    private val NOT_LATIN = Regex("[^a-z]")
    private val VOWELS = Regex("[aeiouy]+")
    private val QUIET_END = Regex("(?:[^laeiouy]es|[^td]ed|[^laeiouy]e)$")
    private val LRC = Regex("^\\s*((?:\\[\\d+:\\d+(?:\\.\\d+)?\\])+)\\s*(.*)$")
    private val STAMP = Regex("\\[(\\d+):(\\d+(?:\\.\\d+)?)\\]")

    fun r2(x: Double) = round(x * 100) / 100
    fun wordsIn(s: String): List<String> = s.trim().split(SPACE).filter { it.isNotEmpty() }

    /**
     * How long a word takes, in syllables. Vietnamese writes one syllable per word; other Latin text is counted by its
     * vowel groups; Chinese, Japanese and Korean by letters.
     */
    fun syllables(word: String): Int {
        val cjk = CJK.findAll(word).count()
        if (cjk > 0) return cjk
        val s = Normalizer.normalize(word, Normalizer.Form.NFD).replace(MARKS, "").lowercase().replace("đ", "d").replace(NOT_LATIN, "")
        if (s != word.lowercase().replace(NOT_LETTER, "")) return 1 // it has accents: Vietnamese
        return max(1, VOWELS.findAll(s.replace(QUIET_END) { it.value.take(1) }).count())
    }

    private fun weight(text: String) = wordsIn(text).sumOf { syllables(it) }

    /** Seconds per syllable in this song: lines that follow each other closely show it, lines before a rest do not. */
    fun pace(lines: List<Line>): Double {
        val v = ArrayList<Double>()
        for (i in 0 until lines.size - 1) {
            val gap = lines[i + 1].t!! - lines[i].t!!
            val n = weight(lines[i].text)
            if (n >= 2 && gap > 0.4 && gap < 14) v.add(gap / n)
        }
        if (v.size < 3) return 0.34
        v.sort()
        return v[(v.size * 0.4).toInt()].coerceIn(0.13, 0.75)
    }

    /** The words' starts inside one line: longer words take longer, the last one is held a little. */
    fun spread(text: String, from: Double, to: Double): List<Double> {
        val ws = wordsIn(text)
        val size = ws.mapIndexed { i, w -> syllables(w) + 0.35 + if (i == ws.size - 1) 0.6 else 0.0 }
        val all = size.sum().takeIf { it > 0 } ?: 1.0
        var at = 0.0
        return size.map { x -> r2(from + at / all * (to - from)).also { at += x } }
    }

    fun withWords(lines: List<Line>): List<Line> {
        val per = pace(lines.filter { it.t != null && it.text.isNotBlank() })
        return lines.mapIndexed { i, l ->
            val t = l.t
            if (t == null || l.text.isBlank()) return@mapIndexed l
            val n = wordsIn(l.text).size
            val next = lines.getOrNull(i + 1)?.t
            val known = l.w?.takeIf { it.size == n }
            if (known != null && l.end != null) return@mapIndexed l
            val natural = max(0.6, weight(l.text) * per * 1.05)
            val gap = if (next == null) natural else max(0.3, next - t)
            // no real rest before the next line: it is sung nearly up to it. Otherwise at the song's own pace
            val len = if (gap < natural * 1.5) gap * 0.92 else natural
            if (known != null) l.copy(end = r2(max(known[n - 1] + 0.2, min(t + gap, known[n - 1] + 0.6))))
            else l.copy(w = spread(l.text, t, t + len), end = r2(t + len), real = false)
        }
    }

    /** The lyric the players show: what was found, with the listener's own lines and shift laid over it. */
    fun apply(found: Lyrics?, e: LyricEdit?): Lyrics? {
        val own = e?.lines
        val base = when {
            own == null -> found
            own.isEmpty() -> null
            else -> Lyrics(true, own.map { Line(it.t, it.text, it.w, it.end, true) }, null, mine = true)
        } ?: return null
        if (!base.timed) return base
        val off = e?.off ?: 0.0
        val lines = withWords(base.lines)
        return base.copy(
            mode = e?.mode,
            lines = if (off == 0.0) lines else lines.map { l -> if (l.t == null) l else l.copy(t = r2(l.t + off), w = l.w?.map { r2(it + off) }, end = l.end?.let { r2(it + off) }) },
        )
    }

    /** The line being sung at [now], and how many of its words have begun. */
    fun sungAt(lines: List<Line>, now: Double, mode: String?): Pair<Int, Int> {
        var i = -1
        while (i + 1 < lines.size && (lines[i + 1].t ?: Double.MAX_VALUE) <= now) i++
        if (i < 0) return i to 0
        val w = lines[i].w
        if (mode == "line" || w == null) return i to wordsIn(lines[i].text).size
        return i to w.count { it <= now }
    }

    /** Words light up a moment early, because the eye is slower than the ear; less when their times are real. */
    fun leadOf(l: Lyrics?) = if (l?.lines?.any { it.real } == true) 0.08 else 0.2

    fun parseLrc(lrc: String): List<Line> = lrc.split('\n').flatMap { raw ->
        val m = LRC.find(raw.trimEnd('\r')) ?: return@flatMap emptyList()
        STAMP.findAll(m.groupValues[1]).map { Line(it.groupValues[1].toDouble() * 60 + it.groupValues[2].toDouble(), m.groupValues[2].trim()) }.toList()
    }.sortedBy { it.t }

    // ---- the editor's lines

    fun toEdit(l: Lyrics?, duration: Double): List<EditLine> {
        val text = l?.lines?.filter { it.text.isNotBlank() }.orEmpty()
        if (l == null || text.isEmpty()) return emptyList()
        if (!l.timed) return lay(text.map { it.text }, duration)
        val all = withWords(text.filter { it.t != null })
        return all.mapIndexed { i, x ->
            val t = x.t!!
            val end = max(t + 0.2, min(all.getOrNull(i + 1)?.t ?: Double.MAX_VALUE, x.end!!))
            EditLine(r2(t), r2(end), x.w!!.map { r2(min(it, end - 0.05)) }, wordsIn(x.text).joinToString(" "))
        }
    }

    /** Lines without times: over the whole song, each as long as its words. */
    fun lay(texts: List<String>, duration: Double): List<EditLine> {
        val list = texts.map { wordsIn(it).joinToString(" ") }.filter { it.isNotEmpty() }
        val from = min(8.0, duration * 0.05)
        val to = max(from + list.size * 0.6, (if (duration > 0) duration else list.size * 4.0) - min(8.0, duration * 0.05))
        val all = list.sumOf { weight(it) + 1.5 }.takeIf { it > 0 } ?: 1.0
        var at = 0.0
        return list.map { text ->
            val n = weight(text)
            val t = from + at / all * (to - from)
            val end = from + (at + n + 0.8) / all * (to - from)
            at += n + 1.5
            EditLine(r2(t), r2(end), spread(text, t, end), text)
        }
    }

    /** New words for a line: the times stay when the number of words does. */
    fun retext(l: EditLine, text: String): EditLine {
        val ws = wordsIn(text)
        val s = ws.joinToString(" ")
        return if (s.isEmpty() || s == l.text) l else l.copy(text = s, w = if (ws.size == l.w.size) l.w else spread(s, l.t, l.end))
    }

    /** A line moved to [from]..[to]: its words keep their rhythm. */
    fun moved(l: EditLine, from: Double, to: Double): EditLine {
        val k = (to - from) / max(0.01, l.end - l.t)
        return l.copy(t = r2(from), end = r2(to), w = l.w.map { r2(from + (it - l.t) * k) })
    }

    fun split(l: EditLine, now: Double): List<EditLine> {
        val ws = wordsIn(l.text)
        if (ws.size < 2) return listOf(l)
        var k = l.w.indexOfFirst { it >= now }
        if (k < 1 || k >= ws.size) k = ceil(ws.size / 2.0).toInt()
        return listOf(
            EditLine(l.t, r2(max(l.w[k - 1] + 0.05, l.w[k] - 0.02)), l.w.take(k), ws.take(k).joinToString(" ")),
            EditLine(l.w[k], l.end, l.w.drop(k), ws.drop(k).joinToString(" ")),
        )
    }

    /** The shift that a tap at [now] asks for: to the line start nearest to what was found so far; null when none is near. */
    fun shift(lines: List<Line>, now: Double, near: Double): Double? = lines.mapNotNull { l -> l.t?.let { now - it } }.minByOrNull { abs(it - near) }?.takeIf { abs(it) <= 3 }
}

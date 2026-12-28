// kotlinc link/LyricTime.kt with this file: the same checks as ZYX Lab's scripts/test/lyric-time.test.js
import com.henrywizzrd.zyx.android.link.*

private var bad = 0
private fun check(name: String, ok: Boolean) { if (!ok) bad++; println("${if (ok) "ok  " else "FAIL"} $name") }

fun main() {
    val T = LyricTime
    val found = Lyrics(true, listOf(Line(10.0, "one two three four"), Line(12.0, "five six seven eight"), Line(14.0, "one two three four"), Line(16.0, "a long beautiful evening"), Line(40.0, "again")), "X")
    check("syllables", listOf("đường", "mưa", "beautiful", "love", "wanted", "tonight", "夜空", "oh!").map(T::syllables) == listOf(1, 1, 3, 1, 2, 2, 2, 1))
    val l = T.withWords(found.lines)
    check("words go up inside their line", l.withIndex().all { (i, x) -> x.w!!.size == x.text.split(" ").size && x.w!!.zipWithNext().all { (a, b) -> b > a } && (i == l.size - 1 || x.end!! <= l[i + 1].t!!) })
    check("a rest is not sung over", l[3].end!! < 21)
    val a = T.apply(found, LyricEdit(-0.6, "line"))!!
    check("shift and mode", a.lines[0].t == 9.4 && a.lines[0].w!![0] == 9.4 && T.sungAt(a.lines, 9.5, a.mode) == (0 to 4) && T.sungAt(T.apply(found, null)!!.lines, 10.01, null).second == 1)
    val own = LyricEdit(lines = listOf(EditLine(1.0, 2.0, listOf(1.0, 1.5), "my words")))
    check("own lines win", T.apply(null, own)!!.lines[0].text == "my words" && T.apply(found, own)!!.mine && T.apply(null, null) == null && T.apply(found, LyricEdit(lines = emptyList())) == null)
    val e = T.toEdit(found, 60.0)
    val (x, y) = T.split(e[0], e[0].w[2] - 0.01)
    check("split", e.size == 5 && x.text + "|" + y.text == "one two|three four")
    val m = T.moved(e[0], 20.0, 24.0)
    check("move", m.w[0] == 20.0 && m.w[3] < 24)
    check("retext", T.retext(e[0], "uno dos tres cuatro").w == e[0].w && T.retext(e[0], "uno dos").w.size == 2)
    val p = T.toEdit(Lyrics(false, listOf(Line(null, "aa bb"), Line(null, ""), Line(null, "cc")), null), 100.0)
    check("plain words laid out", p.size == 2 && p[0].end <= p[1].t && p[1].end <= 100)
    check("lrc", T.parseLrc("[00:01.50][00:05]hey you\nno\n[00:03.2] b").map { it.t to it.text } == listOf(1.5 to "hey you", 3.2 to "b", 5.0 to "hey you"))
    check("shift by ear", T.shift(found.lines, 12.5, 0.0) == 0.5 && T.shift(found.lines, 30.0, 0.0) == null)
    // numbers to hold against ZYX Lab's own answers
    for (s in listOf("one two three four" to 10.0, "Đêm nay trời mưa rơi" to 3.0, "somewhere beautiful tonight" to 7.0)) println("VAL " + T.spread(s.first, s.second, s.second + 2.7).joinToString(","))
    println("VAL " + l.joinToString(";") { it.w!!.joinToString(",") + "/" + it.end })
    println(if (bad == 0) "all pass" else "$bad failed"); if (bad > 0) kotlin.system.exitProcess(1)
}

package com.henrywizzrd.zyx.android.keep

import androidx.compose.runtime.Immutable
import com.henrywizzrd.zyx.android.link.Song
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** One time a song was played: when, how long, and from which list. */
class Play(val song: Song, val at: Long, val secs: Float, val kind: String, val list: String, val title: String, val thumb: String?) {
    val time: LocalDateTime = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).toLocalDateTime()
    val day: LocalDate get() = time.toLocalDate()
}

@Immutable
class Often(val song: Song, val plays: Int, val secs: Float, val first: Long, val last: Long)

@Immutable
class Loved(val name: String, val secs: Float, val plays: Int, val thumb: String?)

/** What a page of listening numbers shows (ZYX Lab, getListenStats in src/data/db.ts). */
@Immutable
class Stats(val secs: Float, val plays: Int, val songs: Int, val artists: Int, val top: List<Often>, val loved: List<Loved>, val parts: List<Float>, val hours: List<Float>)

/** A day of the Museum: its picture is that of the list played most, else of the song played most. */
@Immutable
class DayHeard(val minutes: Int, val thumb: String?, val list: Listed?, val songs: List<Often>)

@Immutable
class Listed(val kind: String, val id: String, val title: String, val thumb: String?, val plays: Int, val secs: Float = 0f)

private fun often(l: List<Play>) = l.groupBy { it.song.id }.values.map { p -> Often(p.last().song, p.size, p.sumOf { it.secs.toDouble() }.toFloat(), p.minOf { it.at }, p.maxOf { it.at }) }
private fun best(l: List<Play>): String? = l.filter { it.song.thumb != null }.groupBy { it.song.thumb }.maxByOrNull { (_, p) -> p.sumOf { it.secs.toDouble() } }?.key

fun statsOf(l: List<Play>, since: Long, parts: Int, long: Long): Stats {
    val by = FloatArray(parts)
    val hours = FloatArray(24)
    for (p in l) {
        val i = ((p.at - since) / long).toInt()
        if (p.at >= since && i < parts) by[i] += p.secs
        hours[p.time.hour] += p.secs
    }
    return Stats(
        l.sumOf { it.secs.toDouble() }.toFloat(), l.size, l.distinctBy { it.song.id }.size, l.distinctBy { it.song.artist }.size,
        often(l).sortedWith(compareByDescending<Often> { it.plays }.thenByDescending { it.secs }).take(10),
        l.filter { it.song.artist.isNotEmpty() }.groupBy { it.song.artist }.map { (n, p) -> Loved(n, p.sumOf { it.secs.toDouble() }.toFloat(), p.size, best(p)) }.sortedByDescending { it.secs }.take(10), by.toList(), hours.toList(),
    )
}

fun dayOf(l: List<Play>): DayHeard {
    val lists = l.filter { it.kind != "search" && it.kind != "mix" && it.list.isNotEmpty() }.groupBy { it.kind to it.list }.map { (k, p) -> Listed(k.first, k.second, p.last().title, p.lastOrNull { it.thumb != null }?.thumb, p.size) }.sortedByDescending { it.plays }
    val songs = often(l).sortedWith(compareByDescending<Often> { it.plays }.thenByDescending { it.last }).take(30)
    val list = lists.firstOrNull()
    return DayHeard((l.sumOf { it.secs.toDouble() } / 60).toInt(), if (list?.thumb != null && list.plays >= (songs.firstOrNull()?.plays ?: 0)) list.thumb else songs.firstOrNull()?.song?.thumb ?: list?.thumb, list, songs)
}

class Leg(val start: LocalDate, val secs: Float, val artist: String?, val thumb: String?)

/** A year of listening (ZYX Lab, getWrapData in src/data/db.ts). [cut]: how the year is divided, "day", "week" or "month". */
class YearHeard(
    val year: Int, val secs: Float, val plays: Int, val songs: Int, val cut: String, val legs: List<Leg>, val busiest: Int,
    val artists: List<Loved>, val share: Float, val more: List<String>, val artistCount: Int, val days: Int, val weekdays: List<Float>,
    val top: List<Often>, val topHours: List<Int>, val hours: List<Float>, val streak: Int, val lists: List<Listed>, val listShare: Float, val bag: List<String>,
)

/** Enough for a Wrap: an hour and 20 different songs. */
fun enough(l: List<Play>) = l.sumOf { it.secs.toDouble() } >= 3600 && l.distinctBy { it.song.id }.size >= 20

fun yearOf(year: Int, l: List<Play>): YearHeard? {
    if (l.isEmpty()) return null
    fun lead(p: Play) = p.song.artist.substringBefore(',').trim()
    fun loved(p: List<Play>) = p.filter { lead(it).isNotEmpty() }.groupBy { lead(it).lowercase() }.values.map { g -> Loved(lead(g.last()), g.sumOf { it.secs.toDouble() }.toFloat(), g.size, best(g)) }.sortedByDescending { it.secs }
    val first = l.first().day
    val last = l.last().day
    val span = (last.toEpochDay() - first.toEpochDay() + 1).toInt()
    val cut = if (span <= 12) "day" else if ((span + 6) / 7 <= 12) "week" else "month"
    val n = when (cut) { "day" -> span; "week" -> (span + 6) / 7; else -> last.monthValue - first.monthValue + 1 }
    fun leg(p: Play) = when (cut) { "day" -> (p.day.toEpochDay() - first.toEpochDay()).toInt(); "week" -> ((p.day.toEpochDay() - first.toEpochDay()) / 7).toInt(); else -> p.time.monthValue - first.monthValue }
    val by = l.groupBy(::leg)
    val legs = List(n) { i ->
        val p = by[i].orEmpty()
        val a = loved(p).firstOrNull()
        Leg(when (cut) { "day" -> first.plusDays(i.toLong()); "week" -> first.plusDays(i * 7L); else -> LocalDate.of(year, first.monthValue + i, 1) }, p.sumOf { it.secs.toDouble() }.toFloat(), a?.name, a?.thumb)
    }
    val all = loved(l)
    val secs = l.sumOf { it.secs.toDouble() }.toFloat()
    val full = l.filter { it.secs >= 30 }
    val top = often(full).sortedWith(compareByDescending<Often> { it.plays }.thenByDescending { it.secs })
    val hours = FloatArray(24)
    val week = FloatArray(7)
    for (p in l) { hours[p.time.hour] += p.secs; week[p.time.dayOfWeek.value - 1] += p.secs }
    val dates = l.map { it.day.toEpochDay() }.distinct().sorted()
    var run = 1
    var streak = 1
    for (i in 1 until dates.size) { run = if (dates[i] == dates[i - 1] + 1) run + 1 else 1; streak = maxOf(streak, run) }
    val from = full.filter { it.kind == "local" || it.kind == "playlist" || it.kind == "shared" || it.kind == "liked" }
    val lists = from.groupBy { it.kind to it.list }.map { (k, p) -> Listed(k.first, k.second, p.last { it.title.isNotEmpty() || it === p.last() }.title, p.lastOrNull { it.thumb != null }?.thumb ?: best(p), p.size, p.sumOf { it.secs.toDouble() }.toFloat()) }.sortedByDescending { it.plays }.take(3)
    val topHours = IntArray(24)
    top.firstOrNull()?.let { t -> for (p in full) if (p.song.id == t.song.id) topHours[p.time.hour]++ }
    return YearHeard(
        year, secs, full.size, l.distinctBy { it.song.id }.size, cut, legs, legs.indices.maxByOrNull { legs[it].secs } ?: -1, all.take(5), if (secs > 0) all.take(5).sumOf { it.secs.toDouble() }.toFloat() / secs else 0f,
        all.drop(5).take(5).map { it.name }, all.size, dates.size, week.toList(), top.take(3), topHours.toList(), hours.toList(), streak, lists, if (full.isEmpty()) 0f else lists.sumOf { it.plays } / full.size.toFloat(), top.mapNotNull { it.song.thumb }.distinct().take(6),
    )
}

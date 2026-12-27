package com.henrywizzrd.zyx.android.play

import java.time.DayOfWeek
import java.time.LocalDate

/** Days in a row with music (ZYX Lab: src/data/streak.ts). The weekly keep-streak is not in this app yet. */
class Streak(days: Collection<String>, today: LocalDate = LocalDate.now()) {
    private val set = days.toHashSet()
    val today = today.toString() in set
    val now: Int = run {
        var d = if (this.today) today else today.minusDays(1)
        var n = 0
        while (d.toString() in set) {
            n++
            d = d.minusDays(1)
        }
        n
    }
    val best: Int = run {
        var top = 0
        var run = 0
        var last: LocalDate? = null
        for (d in set.map(LocalDate::parse).sorted()) {
            run = if (last?.plusDays(1) == d) run + 1 else 1
            if (run > top) top = run
            last = d
        }
        top
    }

    /** Monday to Sunday of this week: was there music. */
    val week: List<Boolean> = today.with(DayOfWeek.MONDAY).let { monday -> (0L..6L).map { monday.plusDays(it).toString() in set } }

    /** The ring round the picture: the highest one reached. */
    val ring: String? = RINGS.lastOrNull { best >= it.second }?.first
    val next: Pair<String, Int>? = RINGS.firstOrNull { best < it.second }

    companion object {
        val RINGS = listOf("ice" to 3, "neon" to 7, "rainbow" to 14, "gold" to 30, "diamond" to 100)
    }
}

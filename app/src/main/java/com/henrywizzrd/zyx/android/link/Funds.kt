package com.henrywizzrd.zyx.android.link

import androidx.compose.runtime.Immutable
import com.henrywizzrd.zyx.android.keep.Fetched
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.math.roundToInt

/** One sum received. [day] is empty for the first ones, written down without a date. */
@Immutable
data class Gift(val id: String, val day: LocalDate?, val cents: Int, val own: Double?, val currency: String?, val channel: String, val name: String, val note: String?) {
    /** "vn", "kofi", "paypal" or "other": where it came in. */
    val way: String get() = if (channel == "kofi" || channel == "paypal" || channel == "other") channel else "vn"
}

@Immutable
data class Goal(val cents: Int, val vi: String, val en: String)

@Immutable
data class Bill(val paid: LocalDate, val until: LocalDate, val cents: Int)

/** Somebody's gifts added up; [way] null when they came in more than one way. */
@Immutable
data class Giver(val name: String, val cents: Int, val times: Int, val way: String?)

@Immutable
data class Funding(val goals: List<Goal>, val gifts: List<Gift>)

/** What was given and what it pays for (ZYX Lab, src/data/donations.ts). */
object Funds {
    const val SERVER = 2500 // cents a month
    private const val DAY = 26 // a server month runs from the 26th to the 25th
    private val FROM = LocalDate.of(2026, 12, 26)

    /** Server months already paid, newest first: a line is added when a bill is paid, never ahead of it. */
    val BILLS = listOf(Bill(LocalDate.of(2026, 12, 26), LocalDate.of(2027, 1, 25), 2500))

    val all = Fetched("funds", 10 * 60_000L, ::read, { it.goals.isNotEmpty() || it.gifts.isNotEmpty() }) {
        JSONObject().put("goals", JSONArray(Server.ask("donation_milestones?select=*&order=sort.asc"))).put("gifts", JSONArray(Server.ask("donations?select=*&order=received_on.desc.nullslast,id.desc"))).toString()
    }

    private fun read(text: String): Funding {
        val o = JSONObject(text)
        fun cents(r: JSONObject, k: String) = (r.optDouble(k, 0.0) * 100).roundToInt()
        return Funding(
            each(o.optJSONArray("goals")) { Goal(cents(it, "amount_usd"), it.text("title_vi").orEmpty(), it.text("title_en").orEmpty()) },
            each(o.optJSONArray("gifts")) { r ->
                Gift(r.optString("id"), r.text("received_on")?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }, cents(r, "amount_usd"), if (r.isNull("original_amount")) null else r.optDouble("original_amount"), r.text("original_currency"), r.text("channel") ?: "other", r.text("donor_name")?.trim() ?: "Anonymous", r.text("message"))
            },
        )
    }

    private fun monthOf(day: LocalDate) = if (day.dayOfMonth >= DAY) day.withDayOfMonth(DAY) else day.minusMonths(1).withDayOfMonth(DAY)

    /** Cents for the running server month, its last day, and what is left over for the next goal. */
    fun split(gifts: List<Gift>, today: LocalDate = LocalDate.now()): Triple<Int, LocalDate, Int> {
        val month = monthOf(if (today < FROM) FROM else today)
        val (early, late) = gifts.partition { it.day == null || it.day < FROM }
        val by = late.groupBy { monthOf(it.day!!) }.mapValues { (_, l) -> l.sumOf { it.cents } }
        return Triple(minOf(SERVER, by[month] ?: 0), month.plusMonths(1).withDayOfMonth(DAY - 1), early.sumOf { it.cents } + by.values.sumOf { maxOf(0, it - SERVER) })
    }

    /** Who gave most. Those without a name are different people and are not added up as one. */
    fun ranked(gifts: List<Gift>): List<Giver> = gifts.filter { it.name.lowercase() !in setOf("anonymous", "unknown users") }.groupBy { it.name.lowercase() }.values
        .map { l -> Giver(l[0].name, l.sumOf { it.cents }, l.size, l.map { it.way }.distinct().singleOrNull()) }.sortedByDescending { it.cents }
}

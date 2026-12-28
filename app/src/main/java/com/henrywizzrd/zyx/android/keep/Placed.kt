package com.henrywizzrd.zyx.android.keep

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/** One card of My Collection: a song, or a whole list ([source] "liked", "local" or "yt"). [raw] is what ZYX Lab wrote, kept whole. */
@Immutable
class Placed(val song: Song?, val source: String, val album: Boolean, val id: String, val title: String, val sub: String, val thumb: String?, val color: Int?, private val raw: JSONObject) {
    val key = if (song != null) "song:$id" else "list:$source:$id"
    fun json() = raw

    companion object {
        fun of(s: Song) = read(JSONObject().put("kind", "song").put("id", s.id).put("title", s.title).put("artist", s.artist).put("thumb", s.thumb).put("color", "").put("duration", s.seconds))!!
        fun list(source: String, album: Boolean, id: String, title: String, thumb: String?, count: String) =
            read(JSONObject().put("kind", "list").put("source", source).put("listKind", if (album) "album" else "playlist").put("id", id).put("title", title).put("thumb", thumb).put("count", count))!!

        fun read(o: JSONObject?): Placed? {
            val id = o?.optString("id")?.ifEmpty { null } ?: return null
            fun text(k: String) = if (o.isNull(k)) "" else o.optString(k)
            val title = text("title").ifEmpty { "—" }
            val thumb = text("thumb").ifEmpty { null }
            val color = text("color").removePrefix("#").takeIf { it.length == 6 }?.toIntOrNull(16)
            return when (text("kind")) {
                "song" -> Placed(Song(id, title, text("artist"), thumb, o.optDouble("duration", 0.0).let { if (it.isNaN()) 0 else it.toInt() }), "", false, id, title, text("artist"), thumb, color, o)
                "list" -> Placed(null, text("source").ifEmpty { "yt" }, text("listKind") == "album", id, title, text("count"), thumb, null, o)
                else -> null
            }
        }
    }
}

/** A place on the globe's surface, in points; the surface wraps both ways. */
class Spot(val x: Float, val y: Float, val w: Float, val h: Float) {
    val cx = x + w / 2
    val cy = (y + h / 2) % Places.H
}

/**
 * My Collection (ZYX Lab, src/data/collection.ts): 112 fixed places and what stands in them. It starts as the copy the
 * account holds; from the first change made here on, this phone keeps its own and the account's is not written.
 */
object Places {
    private const val U = 30.0
    private const val ROWS = 39.0
    const val W = 1080f
    const val H = 1170f
    const val GAP = 7f

    /** The same numbers as in ZYX Lab, so every card stands where it stood there. */
    val spots: List<Spot> = buildList {
        var seed = 11L
        fun rnd(): Double {
            seed = seed * 16807 % 2147483647
            return seed / 2147483647.0
        }
        var col = 0.0
        for (cw in listOf(6, 3, 4, 2, 6, 3, 2, 4, 6)) {
            val blocks = mutableListOf<Pair<Boolean, Double>>()
            var sum = 0.0
            while (sum < ROWS - 1.2) {
                val split = cw >= 4 && rnd() < (if (cw == 6) 0.6 else 0.3)
                val h = if (split) cw / 2.0 * 1.3 else cw * 1.3
                blocks += split to h
                sum += h
            }
            var y = rnd() * ROWS * U
            for ((split, tall) in blocks) {
                val h = tall * ROWS / sum * U
                val x = col * U
                val w = cw * U
                fun put(px: Double, pw: Double) = add(Spot(px.toFloat(), (y % H).toFloat(), pw.toFloat(), h.toFloat()))
                if (split) {
                    put(x, w / 2)
                    put(x + w / 2, w / 2)
                } else put(x, w)
                y += h
            }
            col += cw
        }
    }

    private const val KEY = "collection.v1"
    private const val OWN = "collection.own"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var own = false
    private var ready = false
    private var waiting: JSONArray? = null

    var slots by mutableStateOf<List<Placed?>>(List(spots.size) { null }); private set
    val count: Int get() = slots.count { it != null }

    private fun of(a: JSONArray) = List(spots.size) { Placed.read(a.optJSONObject(it)) }

    fun open() {
        scope.launch {
            own = Library.remembered(OWN) != null
            Library.remembered(KEY)?.let { runCatching { slots = of(JSONArray(it)) } }
            ready = true
            waiting?.let(::take)
            waiting = null
        }
    }

    /** What the account holds; it does not write over what was placed on this phone. */
    fun take(from: JSONArray) {
        if (!ready) {
            waiting = from
            return
        }
        if (own) return
        slots = of(from)
        Library.remember(KEY, text())
        AppLog.add("ui", "My Collection: $count cards from the account · keep/Placed.kt take()")
    }

    private fun text() = JSONArray().apply { for (p in slots) put(p?.json() ?: JSONObject.NULL) }.toString()

    private fun change(run: MutableList<Placed?>.() -> Unit) {
        slots = slots.toMutableList().apply(run)
        Library.remember(KEY, text())
        if (!own) Library.remember(OWN, "1")
        own = true
    }

    fun where(p: Placed) = slots.indexOfFirst { it?.key == p.key }
    val free: List<Int> get() = slots.indices.filter { slots[it] == null }
    fun put(at: Int, p: Placed) = change { this[at] = p }
    fun takeOut(at: Int) = change { this[at] = null }
    fun swap(a: Int, b: Int) = change { val x = this[a]; this[a] = this[b]; this[b] = x }
}

package com.henrywizzrd.zyx.android.keep

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

/** A song an import did not find: [at] is its place in the original list, [prev] the song that stood before it. */
@Immutable
data class Lost(val title: String, val artists: List<String>, val seconds: Int, val at: Int, val prev: String?) {
    fun want(): JSONObject = JSONObject().put("title", title).put("artists", JSONArray(artists)).put("duration", seconds)
}

@Immutable
data class Missing(val from: String, val name: String, val songs: List<Lost>) {
    fun json(): JSONObject = JSONObject().put("from", from).put("name", name).put("songs", JSONArray(songs.map { it.want().put("at", it.at).put("prev", it.prev ?: JSONObject.NULL) }))
}

fun missingOf(json: String): Map<String, Missing> {
    val o = JSONObject(json)
    return o.keys().asSequence().associateWith { k ->
        val m = o.getJSONObject(k)
        val a = m.getJSONArray("songs")
        Missing(m.optString("from"), m.optString("name"), (0 until a.length()).map { i ->
            val s = a.getJSONObject(i)
            val by = s.optJSONArray("artists") ?: JSONArray()
            Lost(s.optString("title"), (0 until by.length()).map { by.optString(it) }, s.optInt("duration"), s.optInt("at"), if (s.isNull("prev")) null else s.optString("prev"))
        })
    }
}

// The three rules below are ZYX Lab's (src/data/importMissing.ts)

/** Where a found song goes in the list as it is now: right after the song it followed, else near its old place. */
fun placeFor(ids: List<String>, m: Lost, still: List<Lost>): Int {
    val old = (m.at - still.count { it.at < m.at }).coerceIn(0, ids.size)
    if (m.prev == null) return 0
    return ids.indices.filter { ids[it] == m.prev }.map { it + 1 }.minByOrNull { abs(it - old) } ?: old
}

/** The songs that followed the same song now follow the found one. */
fun afterFound(songs: List<Lost>, m: Lost, id: String): List<Lost> = songs.filter { it.at != m.at }.map { x ->
    if (x.at > m.at && x.prev == m.prev && songs.none { it.at > m.at && it.at < x.at && it.prev != m.prev }) x.copy(prev = id) else x
}

fun lostOf(wanted: List<Lost>, got: List<String?>): List<Lost> {
    var prev: String? = null
    val out = ArrayList<Lost>()
    wanted.forEachIndexed { i, w -> if (got[i] != null) prev = got[i] else out.add(w.copy(at = i, prev = prev)) }
    return out
}

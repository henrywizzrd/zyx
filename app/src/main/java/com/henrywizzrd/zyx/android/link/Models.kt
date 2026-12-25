package com.henrywizzrd.zyx.android.link

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class Song(val id: String, val title: String, val artist: String, val thumb: String? = null, val seconds: Int = 0) {
    fun json(): JSONObject = JSONObject().put("id", id).put("title", title).put("artist", artist).put("thumb", thumb).put("duration", seconds)
}

@Immutable
data class Found(val songs: List<Song>, val videos: List<Song>)

/** One line of a song; [at] in ms, null when the words have no times. */
@Immutable
data class Line(val at: Long?, val text: String)

@Immutable
data class Lyrics(val timed: Boolean, val lines: List<Line>, val source: String?)

@Immutable
data class Typing(val words: List<String>, val songs: List<Song>)

private fun JSONObject.text(key: String): String? = if (isNull(key)) null else optString(key).ifEmpty { null }

fun songOf(o: JSONObject): Song? {
    val id = o.text("id") ?: return null
    return Song(id, o.text("title") ?: "—", o.text("artist").orEmpty(), o.text("thumb"), o.optInt("duration", 0))
}

fun songsOf(a: JSONArray?): List<Song> {
    if (a == null) return emptyList()
    val seen = HashSet<String>()
    return (0 until a.length()).mapNotNull { i -> a.optJSONObject(i)?.let(::songOf) }.filter { seen.add(it.id) }
}

/** The same picture at another size (YouTube Music writes the size into the address). */
private val SIZE = Regex("=(w\\d+-h\\d+|s\\d+)")
fun picture(url: String, px: Int): String = SIZE.replace(url, "=w$px-h$px")

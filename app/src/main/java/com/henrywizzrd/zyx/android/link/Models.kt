package com.henrywizzrd.zyx.android.link

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class Song(val id: String, val title: String, val artist: String, val thumb: String? = null, val seconds: Int = 0) {
    fun json(): JSONObject = JSONObject().put("id", id).put("title", title).put("artist", artist).put("thumb", thumb).put("duration", seconds)
}

@Immutable
data class Found(val songs: List<Song>, val videos: List<Song>, val albums: List<Card> = emptyList(), val artists: List<Card> = emptyList(), val top: Card? = null)

/** A picture that leads somewhere: [kind] is "song", "video", "album", "playlist" or "artist". */
@Immutable
data class Card(val kind: String, val id: String, val title: String, val sub: String, val thumb: String?, val song: Song? = null)

@Immutable
data class Row(val title: String, val cards: List<Card>)

@Immutable
data class Genre(val title: String, val params: String, val color: Long)

/** A playlist or an album; [owner] has a page of its own when [ownerId] is known. */
@Immutable
data class Collected(val title: String, val sub: String, val thumb: String?, val songs: List<Song>, val owner: String? = null, val ownerId: String? = null)

@Immutable
data class Artist(val name: String, val thumb: String?, val songs: List<Song>, val rows: List<Row>)

/**
 * One line of a song, in seconds. [t] null when the words have no times; [w] the start of each word, [end] when the line
 * has been sung, [real] when those are not worked out but known.
 */
@Immutable
data class Line(val t: Double?, val text: String, val w: List<Double>? = null, val end: Double? = null, val real: Boolean = false)

/** [mode] "word" or "line", chosen by the listener for this song; [mine] the lines are their own. */
@Immutable
data class Lyrics(val timed: Boolean, val lines: List<Line>, val source: String?, val mode: String? = null, val mine: Boolean = false)

@Immutable
data class Typing(val words: List<String>, val songs: List<Song>)

internal fun JSONObject.text(key: String): String? = if (isNull(key)) null else optString(key).ifEmpty { null }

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

fun cardOf(o: JSONObject): Card? {
    val id = o.text("id") ?: return null
    return Card(o.text("kind") ?: return null, id, o.text("title") ?: "—", o.text("subtitle").orEmpty(), o.text("thumb"), o.optJSONObject("song")?.let(::songOf))
}

fun <T : Any> each(a: JSONArray?, read: (JSONObject) -> T?): List<T> = if (a == null) emptyList() else (0 until a.length()).mapNotNull { a.optJSONObject(it)?.let(read) }
fun cardsOf(a: JSONArray?): List<Card> = each(a, ::cardOf).distinctBy { "${it.kind}:${it.id}" }
fun rowsOf(a: JSONArray?): List<Row> = each(a) { o -> Row(o.text("title").orEmpty(), cardsOf(o.optJSONArray("cards"))).takeIf { it.cards.isNotEmpty() } }
fun collectedOf(o: JSONObject): Collected {
    val by = o.optJSONObject("owner")
    return Collected(o.text("title").orEmpty(), o.text("subtitle").orEmpty(), o.text("thumb"), songsOf(o.optJSONArray("songs")), by?.text("name"), by?.text("id"))
}
fun artistOf(o: JSONObject) = Artist(o.text("name").orEmpty(), o.text("thumb"), songsOf(o.optJSONArray("songs")), rowsOf(o.optJSONArray("shelves")))
fun genresOf(a: JSONArray): List<Genre> = each(a) { it.optJSONArray("items") }.flatMap { items ->
    each(items) { g -> g.text("params")?.let { p -> Genre(g.text("title").orEmpty(), p, colorOf(g.text("color"))) } }
}.distinctBy { it.params }

fun colorOf(hex: String?, or: Long = 0xFF5B3CC4): Long = hex?.removePrefix("#")?.take(6)?.takeIf { it.length == 6 }?.toLongOrNull(16)?.or(0xFF000000) ?: or

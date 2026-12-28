package com.henrywizzrd.zyx.android.link

import com.henrywizzrd.zyx.android.keep.Fetched
import org.json.JSONArray

private const val HOUR = 3_600_000L

/**
 * What Home and Search show from the network. Each list is asked for once and shared by every page that shows it.
 * The weekly songs of a country are the list ZYX's server keeps, the one ZYX Lab falls back to as well
 * (src/data/trending.ts): YouTube Music's own chart page no longer answers with songs.
 */
object Hot {
    private val weeks = HashMap<String, Fetched<List<Song>>>()

    /** This week's most played songs of [country], else of the world. */
    fun week(country: String): Fetched<List<Song>> = weeks.getOrPut(country) {
        Fetched("trending:$country", 6 * HOUR, { songsOf(JSONArray(it)) }, { it.isNotEmpty() }) {
            JSONArray((rows(country).ifEmpty { if (country == "ZZ") emptyList() else rows("ZZ") }).map { it.json() }).toString()
        }
    }

    private val charts = HashMap<String, Fetched<List<Song>>>()

    /** The chart of a "week", "month" or "year" (ZYX Lab, src/data/trending.ts); too few weeks counted yet: the week stands in. */
    fun chart(range: String, country: String): Fetched<List<Song>> = if (range == "week") week(country) else charts.getOrPut("$range:$country") {
        Fetched("trending:$range:$country", 6 * HOUR, { songsOf(JSONArray(it)) }, { it.isNotEmpty() }) {
            fun top(region: String): List<Song> {
                val ask = org.json.JSONObject().put("p_region", region).put("p_days", if (range == "month") 31 else 365).put("p_limit", 50)
                val a = JSONArray(Server.ask("rpc/trending_top", ask.toString()))
                return (0 until a.length()).map { a.getJSONObject(it) }.map { Song(it.getString("video_id"), it.getString("title"), it.text("artist").orEmpty(), it.text("thumb")) }.distinctBy { it.id }
            }
            JSONArray(top(country).ifEmpty { top("ZZ") }.map { it.json() }).toString()
        }
    }

    private fun rows(region: String): List<Song> {
        if (!region.matches(Regex("[A-Z]{2}"))) return emptyList()
        val rows = JSONArray(Server.ask("trending_weekly?select=week_start,video_id,title,artist,thumb&region=eq.$region&order=week_start.desc,rank.asc&limit=100"))
        val latest = rows.optJSONObject(0)?.optString("week_start") ?: return emptyList()
        return (0 until rows.length()).map { rows.getJSONObject(it) }.filter { it.optString("week_start") == latest }.map {
            Song(it.getString("video_id"), it.getString("title"), it.text("artist").orEmpty(), it.text("thumb"))
        }.distinctBy { it.id }.take(50)
    }

    /** YouTube Music's own front page: used for "Recommended" while nothing has been heard yet. */
    val front = Fetched("front", 3 * HOUR, { rowsOf(JSONArray(it)) }, { it.isNotEmpty() }) { Engine.call("home") }
    val explore = Fetched("explore", 6 * HOUR, { rowsOf(JSONArray(it)) }, { it.isNotEmpty() }) { Engine.call("explore") }
    val genres = Fetched("genres", 24 * HOUR, { genresOf(JSONArray(it)) }, { it.isNotEmpty() }) { Engine.call("genres") }

    private val moments = HashMap<String, Fetched<List<Card>>>()

    /** Playlists that fit a part of the day (ZYX Lab, src/components/MomentsSection.tsx). */
    fun moment(day: String, slot: String, country: String, query: String): Fetched<List<Card>> = moments.getOrPut("$day:$slot:$country") {
        Fetched("moment:$day:$slot:$country", 24 * HOUR, { text -> cardsOf(JSONArray(text)).filter { it.thumb != null }.distinctBy { it.title.lowercase() }.take(8) }, { it.isNotEmpty() }) { Engine.call("playlists", query, country) }
    }

    // ---- pages of one list, artist or genre

    private fun <T> few(): LinkedHashMap<String, T> = object : LinkedHashMap<String, T>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, T>) = size > 24
    }

    private val lists = few<Fetched<Collected>>()
    private val artists = few<Fetched<Artist>>()
    private val moods = few<Fetched<List<Row>>>()

    /** [kind]: "playlist" or "album" of YouTube Music, "shared" for a public playlist of a ZYX user. */
    fun list(kind: String, id: String): Fetched<Collected> = lists.getOrPut("$kind:$id") {
        Fetched("list:$kind:$id", HOUR, { collectedOf(org.json.JSONObject(it)) }, { it.songs.isNotEmpty() }) { if (kind == "shared") shared(id) else Engine.call("collection", kind, id, 300) }
    }

    fun artist(id: String): Fetched<Artist> = artists.getOrPut(id) { Fetched("artist:$id", 6 * HOUR, { artistOf(org.json.JSONObject(it)) }, { it.name.isNotEmpty() }) { Engine.call("artist", id) } }
    fun genre(params: String): Fetched<List<Row>> = moods.getOrPut(params) { Fetched("genre:$params", 12 * HOUR, { rowsOf(JSONArray(it)) }, { it.isNotEmpty() }) { Engine.call("genre", params) } }

    private fun shared(id: String): String {
        if (!id.matches(Regex("[0-9a-fA-F-]{36}"))) throw java.io.IOException("not a playlist id")
        val row = JSONArray(Server.ask("shared_playlists?id=eq.$id&select=title,description,cover_url,tracks")).optJSONObject(0) ?: throw Gone()
        val songs = songsOf(row.optJSONArray("tracks"))
        return org.json.JSONObject().put("title", row.optString("title")).put("subtitle", row.text("description").orEmpty())
            .put("thumb", row.text("cover_url")?.takeIf { it.startsWith("http") } ?: songs.firstOrNull()?.thumb).put("songs", row.optJSONArray("tracks") ?: JSONArray()).toString()
    }
}

/** The owner took the playlist back. */
class Gone : java.io.IOException("this playlist is no longer shared")

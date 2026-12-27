package com.henrywizzrd.zyx.android.link

import com.henrywizzrd.zyx.android.keep.Fetched
import com.henrywizzrd.zyx.android.keep.Library
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import java.io.IOException

/**
 * Songs for this listener: what YouTube Music plays after the songs they play most and one they like, put in one order.
 * The points are ZYX Lab's (src/music/recommend.ts).
 */
object Taste {
    private val VERSION = Regex("\\b(live|remix|remixed|sped ?up|slowed|nightcore|karaoke|instrumental|acoustic|cover|8d|lofi|lo-fi|1 hour|reverb)\\b", RegexOption.IGNORE_CASE)
    private fun by(s: Song) = s.artist.substringBefore(',').trim().lowercase()

    val songs = Fetched("taste", 6 * 3_600_000L, { songsOf(JSONArray(it)) }, { it.isNotEmpty() }) { JSONArray(gather().map { it.json() }).toString() }

    /** Is there anything to go by yet. */
    val ready: Boolean get() = Library.favourites.isNotEmpty() || Library.liked.isNotEmpty()

    private class Seen(val song: Song, var hits: Int, var best: Float)

    private suspend fun gather(): List<Song> {
        val seeds = (Library.favourites.take(2).map { it.seed } + Library.liked.take(10).shuffled().take(1) + Library.liked.take(3)).distinctBy { it.id }.take(3)
        if (seeds.isEmpty()) return emptyList()
        val seen = LinkedHashMap<String, Seen>()
        var fault: Exception? = null
        for (seed in seeds) {
            val list = try {
                Engine.upNext(seed.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fault = e
                continue
            }
            val versions = VERSION.containsMatchIn(seed.title)
            list.forEachIndexed { i, s ->
                if (s.id == seed.id || (!versions && VERSION.containsMatchIn(s.title))) return@forEachIndexed
                val rank = 1f - i.toFloat() / list.size
                val was = seen[s.id]
                if (was == null) seen[s.id] = Seen(s, 1, rank)
                else {
                    was.hits++
                    was.best = maxOf(was.best, rank)
                }
            }
        }
        if (seen.isEmpty()) throw fault ?: IOException("nothing came back")
        val most = (Library.favourites.maxOfOrNull { it.plays } ?: 1).toFloat()
        val love = Library.favourites.associate { it.name.lowercase() to it.plays / most }
        val now = System.currentTimeMillis()
        val last = Library.history.associate { it.song.id to it.at }
        val each = HashMap<String, Int>()
        return seen.values.sortedByDescending { c ->
            val days = last[c.song.id]?.let { (now - it) / 86_400_000f } ?: Float.MAX_VALUE
            (c.hits - 1) * 2 + c.best * 1.5f + (love[by(c.song)] ?: 0f) * 2 - (if (days < 3) 3 else if (days < 14) 1 else 0)
        }.map { it.song }.filter { each.merge(by(it), 1, Int::plus)!! <= 2 }.take(30)
    }
}

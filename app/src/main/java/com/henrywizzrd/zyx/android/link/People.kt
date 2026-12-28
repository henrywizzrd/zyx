package com.henrywizzrd.zyx.android.link

import androidx.compose.runtime.Immutable
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.time.Instant

/** Another person's page: how they look, how many follow them, and whether the listener does. */
@Immutable
data class Person(val who: Author, val cover: String?, val wall: Long, val followers: Int, val following: Int, val posts: Int, val followed: Boolean)

/** A playlist somebody shares with everyone. */
@Immutable
data class Shared(val id: String, val title: String, val cover: String?, val count: Int)

/** What somebody hears now; [live]: seen within the last five minutes. */
@Immutable
data class Hears(val song: Song, val live: Boolean)

/** People on ZYX (ZYX Lab, src/data/community.ts and src/data/presence.ts). */
object People {
    private fun rows(json: String) = JSONArray(json).let { a -> (0 until a.length()).map { a.getJSONObject(it) } }

    suspend fun find(name: String): List<Pair<Author, Int>> = withContext(Dispatchers.IO) {
        rows(Server.ask("rpc/search_users", JSONObject().put("q", name.trim()).toString(), Account.key())).map { Feed.author(it, "id") to it.optInt("followers") }
    }

    /** Null: nobody has this id any more. */
    suspend fun card(id: String): Person? = withContext(Dispatchers.IO) {
        rows(Server.ask("rpc/profile_card", JSONObject().put("p_user", id).toString(), Account.key())).firstOrNull()?.let {
            Person(Feed.author(it, "id"), it.text("cover_url")?.takeIf { u -> u.startsWith("http") }, colorOf(it.text("wall_color"), 0xFF3A3F55), it.optInt("followers"), it.optInt("following"), it.optInt("posts"), it.optBoolean("is_following"))
        }
    }

    suspend fun shared(id: String): List<Shared> = withContext(Dispatchers.IO) {
        rows(Server.ask("shared_playlists?user_id=eq.$id&select=id,title,cover_url,tracks&order=updated_at.desc&limit=100", null, Account.key())).map {
            val songs = it.optJSONArray("tracks")
            Shared(it.getString("id"), it.text("title").orEmpty(), it.text("cover_url")?.takeIf { u -> u.startsWith("http") } ?: songs?.optJSONObject(0)?.text("thumb"), songs?.length() ?: 0)
        }
    }

    suspend fun mutual(id: String): Int? = withContext(Dispatchers.IO) { Server.ask("rpc/mutual_count", JSONObject().put("p_user", id).toString(), Account.key()).trim().toIntOrNull() }

    suspend fun hears(id: String): Hears? = withContext(Dispatchers.IO) {
        val o = rows(Server.ask("listening_now?user_id=eq.$id&select=track_id,title,artist,thumb,updated_at", null, Account.key())).firstOrNull() ?: return@withContext null
        val age = System.currentTimeMillis() - (Feed.timeOf(o, "updated_at") ?: 0L)
        if (age > 10 * 60_000L) null else Hears(Song(o.getString("track_id"), o.text("title").orEmpty(), o.text("artist").orEmpty(), o.text("thumb")), age < 5 * 60_000L)
    }

    suspend fun leave(id: String) {
        val me = Account.me ?: throw IOException("not signed in")
        val key = Account.key() ?: throw IOException("not signed in")
        withContext(Dispatchers.IO) { Server.drop("follows?follower=eq.${me.id}&followee=eq.$id", key) }
    }

    // ---- what I hear, for who looks at my page

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    private var sent = ""

    /** Told each time a song starts; written after four seconds, once in four minutes for the same song. */
    fun tell(song: Song?, playing: Boolean, may: Boolean) {
        job?.cancel()
        if (song == null || !playing || !may || Account.me == null) return
        job = scope.launch {
            delay(4000)
            val mark = "${song.id}:${System.currentTimeMillis() / 240_000}"
            if (mark == sent) return@launch
            try {
                val key = Account.key() ?: return@launch
                val row = JSONObject().put("track_id", song.id.take(64)).put("title", song.title.take(200)).put("artist", song.artist.take(200)).put("thumb", song.thumb?.take(600) ?: JSONObject.NULL).put("updated_at", Instant.now().toString())
                Server.put("listening_now", row.toString(), key)
                sent = mark
            } catch (e: IOException) {
                AppLog.add("feed", "listening not told: ${e.message?.take(80)} · link/People.kt tell()")
            }
        }
    }

    /** The switch was turned off: the line goes at once. */
    fun hush() {
        job?.cancel()
        sent = ""
        val me = Account.me ?: return
        scope.launch {
            try {
                Account.key()?.let { Server.drop("listening_now?user_id=eq.${me.id}", it) }
            } catch (e: IOException) {
                AppLog.add("feed", "listening not taken back: ${e.message?.take(80)} · link/People.kt hush()")
            }
        }
    }
}

package com.henrywizzrd.zyx.android.keep

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.link.songOf
import com.henrywizzrd.zyx.android.link.songsOf
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.Executors

@Immutable
data class Heard(val song: Song, val at: Long)

@Immutable
data class Playlist(val id: String, val title: String, val description: String?, val count: Int, val thumb: String?)

/** A song in a list: [position] is its place in the table, [added] when it was put there. */
@Immutable
data class Entry(val song: Song, val position: Int, val added: Long)

/** What was playing when the app was last closed. */
class LastQueue(val songs: List<Song>, val index: Int, val at: Long)

/**
 * The library on this phone. Same tables as ZYX Lab (src/data/db.ts), so a copy saved to an account fits both apps.
 * Everything touches the database on one thread of its own, in the order it was asked; the screen reads the states.
 */
object Library {
    private val work = Executors.newSingleThreadExecutor { Thread(it, "zyx-db") }.asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + work)
    private lateinit var db: SQLiteDatabase

    var liked by mutableStateOf<List<Song>>(emptyList()); private set
    private var likedIds by mutableStateOf<Set<String>>(emptySet())
    var recent by mutableStateOf<List<Song>>(emptyList()); private set
    var history by mutableStateOf<List<Heard>>(emptyList()); private set
    var playlists by mutableStateOf<List<Playlist>>(emptyList()); private set
    var downloaded by mutableStateOf<List<Song>>(emptyList()); private set

    /** Goes up whenever the songs of a playlist change. */
    var turn by mutableIntStateOf(0); private set

    fun open(context: Context) = act("open") {
        db = Store(context).writableDatabase
        move(context)
        readLiked()
        readPlaylists()
        readDownloaded()
        recent = rows("SELECT t.* FROM (SELECT track_id, MAX(played_at) AS at FROM play_history GROUP BY track_id ORDER BY at DESC LIMIT 100) h JOIN tracks t ON t.id = h.track_id ORDER BY h.at DESC") { song(it) }
        history = rows("SELECT t.*, h.played_at FROM play_history h JOIN tracks t ON t.id = h.track_id ORDER BY h.played_at DESC LIMIT 50") { Heard(song(it), it.getLong(it.getColumnIndexOrThrow("played_at"))) }
    }

    // ---- liked songs

    fun likes(song: Song) = song.id in likedIds

    fun toggleLike(song: Song) {
        val on = !likes(song)
        liked = if (on) listOf(song) + liked else liked.filter { it.id != song.id }
        likedIds = if (on) likedIds + song.id else likedIds - song.id
        act("like") {
            if (on) {
                save(song)
                db.insertWithOnConflict("liked", null, values("track_id" to song.id, "liked_at" to System.currentTimeMillis()), SQLiteDatabase.CONFLICT_REPLACE)
            } else db.delete("liked", "track_id = ?", arrayOf(song.id))
        }
    }

    suspend fun likedEntries(): List<Entry> = read(emptyList()) { rows("SELECT t.*, l.liked_at FROM liked l JOIN tracks t ON t.id = l.track_id ORDER BY l.liked_at DESC") { Entry(song(it), it.position, it.getLong(it.getColumnIndexOrThrow("liked_at"))) } }

    /** The order lives in the times: rewritten below the newest one, so a song liked later still lands on top. */
    fun orderLiked(ids: List<String>) = act("order liked") {
        inOne {
            val top = number("SELECT MAX(liked_at) FROM liked") ?: System.currentTimeMillis()
            ids.forEachIndexed { i, id -> db.update("liked", values("liked_at" to top - i), "track_id = ?", arrayOf(id)) }
        }
        readLiked()
    }

    // ---- playlists

    /** Makes a playlist and says its id at once; [first] is put in it. */
    fun create(title: String, first: Song? = null): String {
        val now = System.currentTimeMillis()
        val id = "pl_${now.toString(36)}${(0..3).map { "abcdefghijklmnopqrstuvwxyz0123456789".random() }.joinToString("")}"
        act("new playlist") {
            db.insert("playlists", null, values("id" to id, "title" to title, "is_public" to 1L, "created_at" to now, "updated_at" to now))
            if (first != null) put(id, first)
            readPlaylists()
        }
        return id
    }

    fun rename(id: String, title: String) = change(id, "rename") { db.update("playlists", values("title" to title), "id = ?", arrayOf(id)) }
    fun describe(id: String, text: String) = change(id, "describe") { db.update("playlists", values("description" to text.trim().ifEmpty { null }), "id = ?", arrayOf(id)) }

    fun delete(id: String) = act("delete playlist") {
        inOne {
            db.delete("playlist_tracks", "playlist_id = ?", arrayOf(id))
            db.delete("playlists", "id = ?", arrayOf(id))
        }
        readPlaylists()
    }

    fun add(id: String, song: Song) = change(id, "add") { put(id, song) }
    fun remove(id: String, position: Int) = change(id, "remove") { db.delete("playlist_tracks", "playlist_id = ? AND position = ?", arrayOf(id, "$position")) }

    /** [places]: the old places of the songs, in their new order. */
    fun order(id: String, places: List<Int>) = change(id, "order") {
        // out of the way first: a place can be taken only once
        db.execSQL("UPDATE playlist_tracks SET position = position + 1000000 WHERE playlist_id = ?", arrayOf(id))
        places.forEachIndexed { i, was -> db.execSQL("UPDATE playlist_tracks SET position = ? WHERE playlist_id = ? AND position = ?", arrayOf<Any>(i, id, was + 1_000_000)) }
    }

    suspend fun entries(id: String): List<Entry> = read(emptyList()) {
        rows("SELECT t.*, p.position, p.added_at FROM playlist_tracks p JOIN tracks t ON t.id = p.track_id WHERE p.playlist_id = ? ORDER BY p.position", id) {
            Entry(song(it), it.getInt(it.getColumnIndexOrThrow("position")), it.getLong(it.getColumnIndexOrThrow("added_at")))
        }
    }

    /** The playlists that hold this song already. */
    suspend fun holding(song: Song): Set<String> = read(emptySet()) { rows("SELECT DISTINCT playlist_id FROM playlist_tracks WHERE track_id = ?", song.id) { it.getString(0) }.toSet() }

    /** The playlists with at least one song on the phone. */
    suspend fun withDownloads(): Set<String> = read(emptySet()) { rows("SELECT DISTINCT p.playlist_id FROM playlist_tracks p JOIN downloads d ON d.track_id = p.track_id") { it.getString(0) }.toSet() }

    // ---- downloads (the files are play/Downloads.kt's)

    suspend fun files(): Map<String, String> = read(emptyMap()) { rows("SELECT track_id, file FROM downloads") { it.getString(0) to it.getString(1) }.toMap() }

    fun keepFile(song: Song, file: String) = act("download") {
        save(song)
        db.insertWithOnConflict("downloads", null, values("track_id" to song.id, "file" to file, "downloaded_at" to System.currentTimeMillis()), SQLiteDatabase.CONFLICT_REPLACE)
        readDownloaded()
    }

    fun forgetFiles(ids: Collection<String>) = act("remove download") {
        inOne { ids.forEach { db.delete("downloads", "track_id = ?", arrayOf(it)) } }
        readDownloaded()
    }

    // ---- history

    fun heard(song: Song) {
        val now = System.currentTimeMillis()
        recent = (listOf(song) + recent.filter { it.id != song.id }).take(100)
        history = (listOf(Heard(song, now)) + history).take(50)
        act("history") {
            save(song)
            db.insert("play_history", null, values("track_id" to song.id, "played_at" to now, "ctx_kind" to "search", "ctx_id" to song.id, "ctx_title" to song.title))
        }
    }

    /** How far the last play of a song got. */
    fun listened(id: String, seconds: Long) = act("listened") {
        db.execSQL("UPDATE play_history SET secs = ? WHERE id = (SELECT id FROM play_history WHERE track_id = ? ORDER BY played_at DESC LIMIT 1)", arrayOf<Any>(seconds, id))
    }

    // ---- what was playing

    fun keepQueue(songs: List<Song>, index: Int, ms: Long) = act("queue") {
        // around the song playing; a queue of thousands is not written out at every song
        val from = (index - 50).coerceAtLeast(0)
        val part = songs.drop(from).take(400)
        note("queue", JSONObject().put("songs", JSONArray(part.map { it.json() })).put("index", index - from).toString())
        note("queue.at", "$ms")
    }

    fun keepPlace(ms: Long) = act("place") { note("queue.at", "$ms") }

    suspend fun lastQueue(): LastQueue? = read(null) {
        val o = noted("queue")?.let(::JSONObject) ?: return@read null
        val songs = songsOf(o.optJSONArray("songs"))
        if (songs.isEmpty()) null else LastQueue(songs, o.optInt("index").coerceIn(songs.indices), noted("queue.at")?.toLongOrNull() ?: 0L)
    }

    private fun note(key: String, value: String) {
        db.insertWithOnConflict("kv", null, values("key" to key, "value" to value, "at" to System.currentTimeMillis()), SQLiteDatabase.CONFLICT_REPLACE)
    }

    private fun noted(key: String): String? = rows("SELECT value FROM kv WHERE key = ?", key) { it.getString(0) }.firstOrNull()

    // ---- inside

    private fun act(what: String, run: () -> Unit) {
        scope.launch {
            try {
                run()
            } catch (e: Exception) {
                AppLog.add("error", "library, $what: ${e.message?.take(300)} · keep/Library.kt")
            }
        }
    }

    private suspend fun <T> read(none: T, run: () -> T): T = withContext(work) {
        try {
            run()
        } catch (e: Exception) {
            AppLog.add("error", "library not read: ${e.message?.take(300)} · keep/Library.kt read()")
            none
        }
    }

    private fun change(id: String, what: String, run: () -> Unit) = act(what) {
        inOne {
            run()
            db.update("playlists", values("updated_at" to System.currentTimeMillis()), "id = ?", arrayOf(id))
        }
        readPlaylists()
        turn++
    }

    private fun inOne(run: () -> Unit) {
        db.beginTransaction()
        try {
            run()
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun put(id: String, song: Song) {
        save(song)
        val next = number("SELECT MAX(position) + 1 FROM playlist_tracks WHERE playlist_id = ?", id) ?: 0L
        db.insert("playlist_tracks", null, values("playlist_id" to id, "track_id" to song.id, "position" to next, "added_at" to System.currentTimeMillis()))
    }

    private fun save(s: Song) {
        val had = db.update("tracks", values("title" to s.title, "artist" to s.artist), "id = ?", arrayOf(s.id)) > 0
        if (!had) db.insert("tracks", null, values("id" to s.id, "title" to s.title, "artist" to s.artist, "duration" to s.seconds.toLong(), "thumb" to s.thumb))
        else {
            if (s.seconds > 0) db.update("tracks", values("duration" to s.seconds.toLong()), "id = ?", arrayOf(s.id))
            if (s.thumb != null) db.update("tracks", values("thumb" to s.thumb), "id = ?", arrayOf(s.id))
        }
    }

    private fun readLiked() {
        liked = rows("SELECT t.* FROM liked l JOIN tracks t ON t.id = l.track_id ORDER BY l.liked_at DESC") { song(it) }
        likedIds = liked.mapTo(HashSet()) { it.id }
    }

    private fun readDownloaded() {
        downloaded = rows("SELECT t.* FROM downloads d JOIN tracks t ON t.id = d.track_id ORDER BY d.downloaded_at DESC") { song(it) }
    }

    private fun readPlaylists() {
        playlists = rows(
            """SELECT p.id, p.title, p.description, (SELECT COUNT(*) FROM playlist_tracks x WHERE x.playlist_id = p.id),
               (SELECT t.thumb FROM playlist_tracks x JOIN tracks t ON t.id = x.track_id WHERE x.playlist_id = p.id ORDER BY x.position LIMIT 1)
               FROM playlists p ORDER BY p.updated_at DESC"""
        ) { Playlist(it.getString(0), it.getString(1), it.getString(2), it.getInt(3), it.getString(4)) }
    }

    private fun song(c: Cursor): Song {
        fun at(name: String) = c.getColumnIndexOrThrow(name)
        return Song(c.getString(at("id")), c.getString(at("title")), c.getString(at("artist")), c.getString(at("thumb")), c.getDouble(at("duration")).toInt())
    }

    private fun <T> rows(sql: String, vararg args: String, read: (Cursor) -> T): List<T> = db.rawQuery(sql, args).use { c ->
        val out = ArrayList<T>(c.count)
        while (c.moveToNext()) out.add(read(c))
        out
    }

    private fun number(sql: String, vararg args: String): Long? = db.rawQuery(sql, args).use { if (it.moveToFirst() && !it.isNull(0)) it.getLong(0) else null }

    private fun values(vararg of: Pair<String, Any?>) = ContentValues(of.size).apply {
        for ((k, v) in of) when (v) {
            null -> putNull(k)
            is Long -> put(k, v)
            else -> put(k, v.toString())
        }
    }

    /** The first builds kept likes and history in a settings file: brought over once. */
    private fun move(context: Context) {
        val old = context.getSharedPreferences("kept", Context.MODE_PRIVATE)
        if (!old.contains("liked") && !old.contains("history") && !old.contains("recent")) return
        inOne {
            val now = System.currentTimeMillis()
            runCatching { songsOf(JSONArray(old.getString("liked", "[]"))) }.getOrDefault(emptyList()).forEachIndexed { i, s ->
                save(s)
                db.insertWithOnConflict("liked", null, values("track_id" to s.id, "liked_at" to now - i), SQLiteDatabase.CONFLICT_IGNORE)
            }
            val heard = runCatching { JSONArray(old.getString("history", "[]")) }.getOrDefault(JSONArray())
            for (i in 0 until heard.length()) {
                val o = heard.optJSONObject(i) ?: continue
                val s = songOf(o) ?: continue
                save(s)
                db.insert("play_history", null, values("track_id" to s.id, "played_at" to o.optLong("at", now), "ctx_kind" to "search", "ctx_id" to s.id, "ctx_title" to s.title))
            }
        }
        old.edit().remove("liked").remove("history").remove("recent").apply()
        AppLog.add("app", "likes and history moved into the database · keep/Library.kt move()")
    }

    private class Store(context: Context) : SQLiteOpenHelper(context, "zyx.db", null, 1) {
        override fun onConfigure(db: SQLiteDatabase) {
            db.enableWriteAheadLogging()
        }

        override fun onCreate(db: SQLiteDatabase) {
            for (sql in listOf(
                "CREATE TABLE tracks (id TEXT PRIMARY KEY, title TEXT NOT NULL, artist TEXT NOT NULL, album TEXT, duration REAL NOT NULL DEFAULT 0, thumb TEXT)",
                "CREATE TABLE play_history (id INTEGER PRIMARY KEY AUTOINCREMENT, track_id TEXT NOT NULL, played_at INTEGER NOT NULL, ctx_kind TEXT NOT NULL, ctx_id TEXT NOT NULL, ctx_title TEXT NOT NULL, ctx_thumb TEXT, secs REAL)",
                "CREATE INDEX idx_history_time ON play_history (played_at DESC)",
                "CREATE INDEX idx_history_track ON play_history (track_id, played_at)",
                "CREATE TABLE liked (track_id TEXT PRIMARY KEY, liked_at INTEGER NOT NULL)",
                "CREATE TABLE playlists (id TEXT PRIMARY KEY, title TEXT NOT NULL, is_public INTEGER NOT NULL DEFAULT 1, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL, cover TEXT, description TEXT)",
                "CREATE TABLE playlist_tracks (playlist_id TEXT NOT NULL, track_id TEXT NOT NULL, position INTEGER NOT NULL, added_at INTEGER NOT NULL, PRIMARY KEY (playlist_id, position))",
                "CREATE TABLE kv (key TEXT PRIMARY KEY, value TEXT NOT NULL, at INTEGER NOT NULL)",
                "CREATE TABLE downloads (track_id TEXT PRIMARY KEY, file TEXT NOT NULL, downloaded_at INTEGER NOT NULL)",
                "CREATE TABLE saved (kind TEXT NOT NULL, id TEXT NOT NULL, title TEXT NOT NULL, subtitle TEXT NOT NULL DEFAULT '', thumb TEXT, saved_at INTEGER NOT NULL, PRIMARY KEY (kind, id))",
            )) db.execSQL(sql)
        }

        override fun onUpgrade(db: SQLiteDatabase, from: Int, to: Int) = Unit
    }
}

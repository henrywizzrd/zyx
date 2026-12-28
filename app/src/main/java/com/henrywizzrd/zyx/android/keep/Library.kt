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
data class Playlist(val id: String, val title: String, val description: String?, val count: Int, val thumb: String?, val own: Boolean = false)

/** A song in a list: [position] is its place in the table, [added] when it was put there. */
@Immutable
data class Entry(val song: Song, val position: Int, val added: Long)

/** An artist followed, or an album or playlist of somebody else's kept in the Library. */
@Immutable
data class Saved(val kind: String, val id: String, val title: String, val sub: String, val thumb: String?)

/** What came back from the account. */
@Immutable
data class Brought(val playlists: Int, val liked: Int, val plays: Int, val failed: Boolean = false)

/** An artist and how often they were played lately; [seed] is their most played song. */
@Immutable
data class Favourite(val name: String, val plays: Int, val seed: Song)

/** How often one artist was played on this phone, and their song played most. */
@Immutable
data class Listening(val plays: Int, val song: Song?, val songPlays: Int, val last: Long)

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

    var saved by mutableStateOf<List<Saved>>(emptyList()); private set
    var favourites by mutableStateOf<List<Favourite>>(emptyList()); private set

    /** The days with music on them, as "2026-12-27", newest first; what play/Streak.kt counts. */
    var days by mutableStateOf<List<String>>(emptyList()); private set
    var missing by mutableStateOf<Map<String, Missing>>(emptyMap()); private set

    /** Goes up whenever the songs of a playlist change. */
    var turn by mutableIntStateOf(0); private set

    fun open(context: Context) = act("open") {
        db = Store(context).writableDatabase
        move(context)
        readLiked()
        readPlaylists()
        readDownloaded()
        readSaved()
        missing = noted("missing")?.let(::missingOf).orEmpty()
        readHeard()
    }

    private fun readHeard() {
        recent = rows("SELECT t.* FROM (SELECT track_id, MAX(played_at) AS at FROM play_history GROUP BY track_id ORDER BY at DESC LIMIT 100) h JOIN tracks t ON t.id = h.track_id ORDER BY h.at DESC") { song(it) }
        history = rows("SELECT t.*, h.played_at FROM play_history h JOIN tracks t ON t.id = h.track_id ORDER BY h.played_at DESC LIMIT 50") { Heard(song(it), it.getLong(it.getColumnIndexOrThrow("played_at"))) }
        days = rows("SELECT DISTINCT date(played_at / 1000, 'unixepoch', 'localtime') AS day FROM play_history ORDER BY day DESC LIMIT 400") { it.getString(0) }
        readFavourites()
    }

    private fun readFavourites() { favourites = topOf(8) }

    /** The artists played most in the last 30 days, each with their song played most. */
    suspend fun topArtists(n: Int): List<Favourite> = read(emptyList()) { topOf(n) }

    private fun topOf(n: Int): List<Favourite> {
        val since = "${System.currentTimeMillis() - 30L * 86_400_000}"
        return rows("SELECT t.artist, COUNT(*) AS plays FROM play_history h JOIN tracks t ON t.id = h.track_id WHERE h.played_at >= ? AND t.artist <> '' GROUP BY t.artist ORDER BY plays DESC LIMIT $n", since) { it.getString(0) to it.getInt(1) }.mapNotNull { (name, plays) ->
            rows("SELECT t.*, COUNT(*) AS n FROM play_history h JOIN tracks t ON t.id = h.track_id WHERE t.artist = ? GROUP BY t.id ORDER BY n DESC LIMIT 1", name) { song(it) }.firstOrNull()?.let { Favourite(name.substringBefore(',').trim(), plays, it) }
        }.distinctBy { it.name.lowercase() }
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

    /** A picture of the listener's own as the cover: copied into the app, so it stays when the photo goes. Null: the first song's again. */
    fun cover(context: Context, id: String, from: android.net.Uri?) = change(id, "cover") {
        val dir = java.io.File(context.filesDir, "own-covers").apply { mkdirs() }
        dir.listFiles { f -> f.name.startsWith("$id-") }?.forEach { it.delete() }
        val to = from?.let { uri ->
            java.io.File(dir, "$id-${System.currentTimeMillis()}").also { file -> (context.contentResolver.openInputStream(uri) ?: throw java.io.IOException("picture not readable")).use { i -> file.outputStream().use { i.copyTo(it) } } }
        }
        db.update("playlists", values("cover" to to?.let { "file://${it.path}" }), "id = ?", arrayOf(id))
    }

    fun delete(id: String) = act("delete playlist") {
        inOne {
            db.delete("playlist_tracks", "playlist_id = ?", arrayOf(id))
            db.delete("playlists", "id = ?", arrayOf(id))
        }
        if (id in missing) noteMissing(id, Missing("", "", emptyList()))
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

    // ---- followed and kept

    fun isSaved(kind: String, id: String) = saved.any { it.kind == kind && it.id == id }

    fun keep(what: Saved, on: Boolean) {
        saved = if (on) listOf(what) + saved.filter { it.kind != what.kind || it.id != what.id } else saved.filter { it.kind != what.kind || it.id != what.id }
        act("keep") {
            if (on) db.insertWithOnConflict("saved", null, values("kind" to what.kind, "id" to what.id, "title" to what.title, "subtitle" to what.sub, "thumb" to what.thumb, "saved_at" to System.currentTimeMillis()), SQLiteDatabase.CONFLICT_REPLACE)
            else db.delete("saved", "kind = ? AND id = ?", arrayOf(what.kind, what.id))
        }
    }

    /** A playlist made from another one, with its songs in the same order; says its id at once. */
    fun copy(title: String, about: String?, cover: String?, songs: List<Song>): String {
        val id = create(title)
        change(id, "copy") {
            if (about != null || cover != null) db.update("playlists", values("description" to about, "cover" to cover), "id = ?", arrayOf(id))
            val now = System.currentTimeMillis()
            songs.distinctBy { it.id }.forEach(::save)
            songs.forEachIndexed { i, s -> db.insert("playlist_tracks", null, values("playlist_id" to id, "track_id" to s.id, "position" to i.toLong(), "added_at" to now)) }
        }
        return id
    }

    // ---- songs an import did not find (ZYX Lab: src/data/importMissing.ts)

    fun keepMissing(list: String, what: Missing) = act("missing") { noteMissing(list, what) }
    private fun noteMissing(list: String, what: Missing) {
        missing = if (what.songs.isEmpty()) missing - list else missing + (list to what)
        note("missing", JSONObject().apply { missing.forEach { (k, v) -> put(k, v.json()) } }.toString())
    }

    /** A song found by hand goes to the place it had in the original list. */
    fun putFound(list: String, lost: Lost, song: Song) = change(list, "found") {
        val was = missing[list] ?: return@change
        val m = was.songs.firstOrNull { it.at == lost.at } ?: return@change
        val now = rows("SELECT track_id, position FROM playlist_tracks WHERE playlist_id = ? ORDER BY position", list) { it.getString(0) to it.getLong(1) }
        val at = placeFor(now.map { it.first }, m, was.songs)
        save(song)
        val position = now.getOrNull(at)?.second ?: ((now.lastOrNull()?.second ?: -1L) + 1)
        db.execSQL("UPDATE playlist_tracks SET position = position + 1000000 WHERE playlist_id = ? AND position >= ?", arrayOf<Any>(list, position))
        db.execSQL("UPDATE playlist_tracks SET position = position - 999999 WHERE playlist_id = ? AND position >= 1000000", arrayOf<Any>(list))
        db.insert("playlist_tracks", null, values("playlist_id" to list, "track_id" to song.id, "position" to position, "added_at" to System.currentTimeMillis()))
        noteMissing(list, was.copy(songs = afterFound(was.songs, m, song.id)))
    }

    fun leaveOut(list: String, lost: Lost) = act("leave out") { missing[list]?.let { was -> noteMissing(list, was.copy(songs = was.songs.filter { it.at != lost.at })) } }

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
        val today = java.time.LocalDate.now().toString()
        if (days.firstOrNull() != today) days = listOf(today) + days
        act("history") {
            save(song)
            db.insert("play_history", null, values("track_id" to song.id, "played_at" to now, "ctx_kind" to "search", "ctx_id" to song.id, "ctx_title" to song.title))
            if (favourites.isEmpty()) readFavourites()
        }
    }

    suspend fun listening(artist: String): Listening = read(Listening(0, null, 0, 0L)) {
        val plays = number("SELECT COUNT(*) FROM play_history h JOIN tracks t ON t.id = h.track_id WHERE t.artist = ? OR t.artist LIKE ?", artist, "$artist,%")?.toInt() ?: 0
        val best = rows("SELECT t.*, COUNT(*) AS n, MAX(h.played_at) AS last FROM play_history h JOIN tracks t ON t.id = h.track_id WHERE t.artist = ? OR t.artist LIKE ? GROUP BY t.id ORDER BY n DESC, last DESC LIMIT 1", artist, "$artist,%") {
            Triple(song(it), it.getInt(it.getColumnIndexOrThrow("n")), it.getLong(it.getColumnIndexOrThrow("last")))
        }.firstOrNull()
        Listening(plays, best?.first, best?.second ?: 0, best?.third ?: 0L)
    }

    fun recount() = act("favourites") { readFavourites() }

    /** Hours heard since the first of this month: each play counts as the whole song, like in ZYX Lab. */
    suspend fun hoursThisMonth(): Float = read(0f) {
        val since = java.time.LocalDate.now().withDayOfMonth(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        (number("SELECT CAST(SUM(t.duration) AS INTEGER) FROM play_history h JOIN tracks t ON t.id = h.track_id WHERE h.played_at >= ?", "$since") ?: 0L) / 3600f
    }

    /** Every play between two times, oldest first; a play without its own length counts as the song's, ten minutes at most. */
    suspend fun heard(from: Long, to: Long = Long.MAX_VALUE): List<Play> = read(emptyList()) {
        rows("SELECT t.*, h.played_at, h.ctx_kind, h.ctx_id, h.ctx_title, h.ctx_thumb, COALESCE(h.secs, MIN(CASE WHEN t.duration > 0 THEN t.duration ELSE 180 END, 600)) AS len FROM play_history h JOIN tracks t ON t.id = h.track_id WHERE h.played_at >= ? AND h.played_at < ? ORDER BY h.played_at", "$from", "$to") {
            fun at(k: String) = it.getColumnIndexOrThrow(k)
            Play(song(it), it.getLong(at("played_at")), it.getFloat(at("len")), it.getString(at("ctx_kind")).orEmpty(), it.getString(at("ctx_id")).orEmpty(), it.getString(at("ctx_title")).orEmpty(), it.getString(at("ctx_thumb")))
        }
    }

    /** Minutes heard on each of the last [n] days, today last. */
    suspend fun lastDays(n: Int): List<Float> = read(List(n) { 0f }) {
        val zone = java.time.ZoneId.systemDefault()
        val first = java.time.LocalDate.now().minusDays(n - 1L)
        List(n) { i ->
            val day = first.plusDays(i.toLong())
            fun at(d: java.time.LocalDate) = "${d.atStartOfDay(zone).toInstant().toEpochMilli()}"
            (number("SELECT CAST(SUM(t.duration) AS INTEGER) FROM play_history h JOIN tracks t ON t.id = h.track_id WHERE h.played_at >= ? AND h.played_at < ?", at(day), at(day.plusDays(1))) ?: 0L) / 60f
        }
    }

    // ---- small things other parts keep

    suspend fun remembered(key: String): String? = read(null) { noted(key) }
    fun remember(key: String, value: String) = act("note") { note(key, value) }

    // ---- the copy on the account (ZYX Lab writes it: src/data/db.ts exportLibrary)

    /** Adds what the copy holds and this phone lacks. What is on the phone already stays as it is. */
    suspend fun bring(o: JSONObject): Brought = read(Brought(0, 0, 0, true)) {
        var lists = 0
        var likes = 0
        var plays = 0
        fun each(key: String, run: (JSONArray) -> Unit) {
            val a = o.optJSONArray(key) ?: return
            for (i in 0 until a.length()) a.optJSONArray(i)?.let(run)
        }
        fun JSONArray.text(i: Int): String? = if (isNull(i)) null else optString(i).ifEmpty { null }
        fun into(table: String, vararg of: Pair<String, Any?>) = db.insertWithOnConflict(table, null, values(*of), SQLiteDatabase.CONFLICT_IGNORE) >= 0
        inOne {
            each("tracks") { r -> r.text(0)?.let { into("tracks", "id" to it, "title" to r.text(1).orEmpty(), "artist" to r.text(2).orEmpty(), "album" to r.text(3), "duration" to r.optDouble(4, 0.0), "thumb" to r.text(5)?.takeIf { t -> t.startsWith("http") }) } }
            val new = HashSet<String>()
            each("playlists") { r ->
                val id = r.text(0) ?: return@each
                // a cover that is a file on the other phone shows nothing here
                if (into("playlists", "id" to id, "title" to r.text(1).orEmpty(), "is_public" to r.optLong(2, 1), "created_at" to r.optLong(3), "updated_at" to r.optLong(4), "cover" to r.text(5)?.takeIf { it.startsWith("http") }, "description" to r.text(6))) {
                    lists++
                    new.add(id)
                }
            }
            // only lists that came now are filled: one that was here keeps the songs it has
            each("items") { r -> if (r.text(0) in new && r.text(1) != null) into("playlist_tracks", "playlist_id" to r.text(0), "track_id" to r.text(1), "position" to r.optLong(2), "added_at" to r.optLong(3)) }
            each("liked") { r -> if (r.text(0) != null && into("liked", "track_id" to r.text(0), "liked_at" to r.optLong(1))) likes++ }
            each("saved") { r -> if (r.text(0) != null && r.text(1) != null) into("saved", "kind" to r.text(0), "id" to r.text(1), "title" to r.text(2).orEmpty(), "subtitle" to r.text(3).orEmpty(), "thumb" to r.text(4), "saved_at" to r.optLong(5)) }
            val had = rows("SELECT track_id, played_at FROM play_history") { "${it.getString(0)}@${it.getLong(1)}" }.toHashSet()
            each("history") { r ->
                val id = r.text(0) ?: return@each
                if (had.add("$id@${r.optLong(1)}")) {
                    db.insert("play_history", null, values("track_id" to id, "played_at" to r.optLong(1), "ctx_kind" to (r.text(2) ?: "search"), "ctx_id" to (r.text(3) ?: id), "ctx_title" to r.text(4).orEmpty(), "ctx_thumb" to r.text(5), "secs" to if (r.isNull(6)) null else r.optDouble(6, 0.0)))
                    plays++
                }
            }
        }
        readLiked()
        readPlaylists()
        readSaved()
        readHeard()
        turn++
        Brought(lists, likes, plays)
    }

    private fun readSaved() {
        saved = rows("SELECT kind, id, title, subtitle, thumb FROM saved ORDER BY saved_at DESC") { Saved(it.getString(0), it.getString(1), it.getString(2), it.getString(3), it.getString(4)) }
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
               COALESCE(CASE WHEN p.cover LIKE 'http%' OR p.cover LIKE '%/own-covers/%' THEN p.cover END, (SELECT t.thumb FROM playlist_tracks x JOIN tracks t ON t.id = x.track_id WHERE x.playlist_id = p.id ORDER BY x.position LIMIT 1)), p.cover LIKE '%/own-covers/%'
               FROM playlists p ORDER BY p.updated_at DESC"""
        ) { Playlist(it.getString(0), it.getString(1), it.getString(2), it.getInt(3), it.getString(4), it.getInt(5) == 1) }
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
            is Double -> put(k, v)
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

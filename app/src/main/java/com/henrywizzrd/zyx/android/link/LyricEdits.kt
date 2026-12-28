package com.henrywizzrd.zyx.android.link

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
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
import java.io.File
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * The lyrics a listener changed (ZYX Lab: src/data/lyricEdits.ts): one small file a song, and with an account on the
 * server too, where ZYX Lab keeps them, so they are the same on both apps. Nobody else gets them. Each account has its
 * own on one phone; what a guest changed moves to the account at sign-in.
 */
object LyricEdits {
    private const val GUEST = "guest"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var root: File
    private lateinit var store: SharedPreferences
    private var owner = GUEST
    private val held = HashMap<String, LyricEdit?>()
    private var turn by mutableIntStateOf(0) // goes up at every change: whoever shows an edit reads it again
    private var later: Job? = null
    private var busy = false
    private var again = false

    fun open(context: Context) {
        root = File(context.filesDir, "lyrics")
        store = context.getSharedPreferences("lyric-edits", Context.MODE_PRIVATE)
    }

    private fun file(o: String, id: String) = File(File(root, o), URLEncoder.encode(id, "UTF-8"))
    private fun text(o: String, id: String): String? = runCatching { file(o, id).takeIf { it.exists() }?.readText() }.getOrNull()
    private fun dirty(o: String): Set<String> = store.getStringSet("dirty:$o", null).orEmpty()
    private fun setDirty(o: String, ids: Set<String>) = store.edit().putStringSet("dirty:$o", ids).apply()

    /** Followed by the screen that reads it. */
    fun edit(id: String?, now: Int = turn): LyricEdit? = if (id == null) null else held.getOrPut(id) { text(owner, id)?.let(::read) }

    private fun keep(o: String, id: String, json: String?) {
        val f = file(o, id)
        if (json == null) f.delete()
        else {
            f.parentFile?.mkdirs()
            val part = File(f.path + ".part")
            part.writeText(json)
            part.renameTo(f)
        }
        if (o == owner) held.remove(id)
    }

    /** Null, or an edit that changes nothing: back to the lyric as it was found. */
    fun save(id: String, e: LyricEdit?) {
        val v = e?.takeIf { !it.empty }
        val o = owner
        runCatching { keep(o, id, v?.let(::write)) }.onFailure { AppLog.add("error", "lyric edit not kept: ${it.message} · link/LyricEdits.kt save()") }
        if (o != GUEST) setDirty(o, dirty(o) + id)
        turn++
        AppLog.add("lyrics", "edit saved: ${if (v == null) "removed" else "shift ${v.off} s, mode ${v.mode ?: "default"}, own lines ${v.lines?.size ?: "no"}"} · link/LyricEdits.kt save()")
        later?.cancel()
        later = scope.launch { delay(1500); sync() }
    }

    /** App start, sign-in and sign-out. */
    fun belongsTo(account: String?) {
        val o = account ?: GUEST
        owner = o
        held.clear()
        if (account != null) {
            for (f in File(root, GUEST).listFiles().orEmpty()) {
                if (f.name.endsWith(".part")) continue
                val id = URLDecoder.decode(f.name, "UTF-8")
                runCatching {
                    if (!file(o, id).exists()) {
                        keep(o, id, f.readText())
                        setDirty(o, dirty(o) + id)
                    }
                    f.delete()
                }
            }
            scope.launch { delay(4000); if (owner == o) sync() } // after the app has settled
        }
        turn++
    }

    /** Sends what changed here, then fetches what changed on the account's other phones. */
    private suspend fun sync() {
        val o = owner
        if (o == GUEST) return
        if (busy) { again = true; return }
        busy = true
        try {
            val key = Account.key() ?: return
            var sent = 0
            for (id in dirty(o)) {
                val json = text(o, id)
                withContext(Dispatchers.IO) { Server.ask("rpc/save_lyric_edit", JSONObject().put("p_track", id).put("p_data", json?.let(::JSONObject) ?: JSONObject.NULL).toString(), key) }
                sent++
                if (text(o, id) == json) setDirty(o, dirty(o) - id) // changed again while it was being sent: it stays on the list
            }
            var got = 0
            for (page in 0 until 12) {
                val since = store.getString("since:$o", null)
                val rows = JSONArray(withContext(Dispatchers.IO) { Server.ask("rpc/my_lyric_edits", JSONObject().put("p_since", since ?: JSONObject.NULL).toString(), key) })
                val waiting = dirty(o)
                for (i in 0 until rows.length()) {
                    val r = rows.getJSONObject(i)
                    val id = r.getString("track_id")
                    if (id !in waiting) keep(o, id, r.optJSONObject("data")?.toString())
                }
                got += rows.length()
                if (rows.length() > 0) store.edit().putString("since:$o", rows.getJSONObject(rows.length() - 1).getString("updated_at")).apply()
                if (rows.length() < 200) break
            }
            if (got > 0) turn++
            if (sent + got > 0) AppLog.add("lyrics", "edits synced: $sent sent, $got received · link/LyricEdits.kt sync()")
        } catch (e: java.io.IOException) {
            AppLog.add("lyrics", "edits not synced, tried again later: ${e.message?.take(160)} · link/LyricEdits.kt sync()")
        } catch (e: org.json.JSONException) {
            AppLog.add("lyrics", "edits not read: ${e.message?.take(160)} · link/LyricEdits.kt sync()")
        } finally {
            busy = false
            if (again) {
                again = false
                scope.launch { sync() }
            }
        }
    }

    // ---- the same words as ZYX Lab writes: { off?, mode?, lines?: [{ t, end, w, text }] }

    fun write(e: LyricEdit): String = JSONObject().apply {
        if (e.off != 0.0) put("off", e.off)
        if (e.mode != null) put("mode", e.mode)
        if (e.lines != null) put("lines", JSONArray().also { a -> for (l in e.lines) a.put(JSONObject().put("t", l.t).put("end", l.end).put("w", JSONArray(l.w)).put("text", l.text)) })
    }.toString()

    fun read(text: String): LyricEdit? = runCatching {
        val o = JSONObject(text)
        val lines = o.optJSONArray("lines")?.let { a ->
            (0 until a.length()).map { i ->
                val l = a.getJSONObject(i)
                val w = l.getJSONArray("w")
                EditLine(l.getDouble("t"), l.getDouble("end"), (0 until w.length()).map(w::getDouble), l.getString("text"))
            }
        }
        LyricEdit(o.optDouble("off", 0.0), o.text("mode"), lines).takeIf { !it.empty }
    }.getOrNull()
}

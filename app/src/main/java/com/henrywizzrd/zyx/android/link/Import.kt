package com.henrywizzrd.zyx.android.link

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.keep.Lost
import com.henrywizzrd.zyx.android.keep.Missing
import com.henrywizzrd.zyx.android.keep.lostOf
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.ui.say
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** A link to a list of songs: "shared" (a ZYX user's), "playlist" or "album" (YouTube Music). */
data class ListLink(val kind: String, val id: String)

sealed interface Step {
    data object Idle : Step
    data object Reading : Step
    data class Matching(val from: String, val name: String, val cover: String?, val total: Int, val done: Int) : Step
    data class Done(val from: String, val name: String, val cover: String?, val list: String, val total: Int, val added: Int, val repeats: Int, val whole: Int, val cut: Int?, val waitSec: Int?) : Step
    data class Failed(val text: String) : Step
}

/** Makes a playlist out of a link (ZYX Lab: src/data/importJob.ts). It goes on when the page is left; closing the app ends it. */
object Import {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null
    var step by mutableStateOf<Step>(Step.Idle); private set

    /** The import page is on the screen: no message is needed when it ends. */
    var watched = false

    private val ZYX = Regex("zyx://[^\\s\"'<>]+", RegexOption.IGNORE_CASE)

    /** A ZYX or YouTube Music list anywhere in a text (what people share is the name first, then the link). */
    fun linkIn(text: String): ListLink? {
        for (m in ZYX.findAll(text)) {
            val parts = m.value.trimEnd('.', ',', ';', ':', '!', ')', ']').substring(6).substringBefore('?').substringBefore('#').split('/').filter { it.isNotEmpty() }
            if (parts.size == 2 && parts[0] == "s" && parts[1].matches(Regex("[0-9a-fA-F-]{36}"))) return ListLink("shared", parts[1])
            if (parts.size == 3 && parts[0] == "yt" && (parts[1] == "playlist" || parts[1] == "album")) return ListLink(parts[1], parts[2])
        }
        if (!Regex("(music\\.)?youtube\\.com|youtu\\.be", RegexOption.IGNORE_CASE).containsMatchIn(text)) return null
        Regex("/browse/(MPREb_[A-Za-z0-9_-]+)").find(text)?.let { return ListLink("album", it.groupValues[1]) }
        // RD…: a mix made for one listener, not a list
        return Regex("[?&]list=([A-Za-z0-9_-]{10,})").find(text)?.groupValues?.get(1)?.takeIf { !it.startsWith("RD") }?.let { ListLink("playlist", it) }
    }

    fun clear() {
        if (step !is Step.Reading && step !is Step.Matching) step = Step.Idle
    }

    fun stop() {
        job?.cancel()
        step = Step.Idle
        AppLog.add("import", "stopped by the listener · link/Import.kt stop()")
    }

    fun start(context: Context, text: String) {
        if (step is Step.Reading || step is Step.Matching || text.isBlank()) return
        val app = context.applicationContext
        step = Step.Reading
        job = scope.launch {
            val t0 = System.currentTimeMillis()
            step = try {
                val link = linkIn(text)
                if (link != null) copied(link) else matched(text)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Gone) {
                Step.Failed(say("Playlist này không còn được chia sẻ. Nhờ chủ playlist bật Công khai lại rồi gửi link mới.", "This playlist is no longer shared. Ask its owner to make it public again and send a new link."))
            } catch (e: Exception) {
                AppLog.add("import", "failed: ${e.message?.take(200)} · link/Import.kt start()")
                Step.Failed(if (Net.online) BAD() else say("Đang mất mạng. Kiểm tra mạng rồi thử lại.", "You're offline. Check your connection and try again."))
            }
            (step as? Step.Done)?.let { AppLog.add("import", "${it.from}: ${it.added} of ${it.total} songs after ${(System.currentTimeMillis() - t0) / 1000} s · link/Import.kt start()") }
            if (!watched) Toast.makeText(app, if (step is Step.Done) say("Đã nhập xong playlist", "Your playlist is imported") else say("Chưa nhập được playlist, mở lại trang Nhập để xem", "The import did not work, open Import to see why"), Toast.LENGTH_LONG).show()
        }
    }

    private fun BAD() = say(
        "Không đọc được link này. Hãy dùng link playlist hoặc album công khai của ZYX, Spotify, SoundCloud hoặc YouTube Music.",
        "Couldn't read this link. Use a public playlist or album link from ZYX, Spotify, SoundCloud or YouTube Music.",
    )
    private fun EMPTY() = Step.Failed(say("Playlist này không có bài nào.", "This playlist has no songs."))

    /** The songs are ZYX's already: copied in order. */
    private suspend fun copied(link: ListLink): Step {
        val got: Collected = if (link.kind == "shared") {
            val f = Hot.list("shared", link.id)
            withContext(Dispatchers.IO) { f.now() }
        } else withContext(Dispatchers.Default) { collectedOf(JSONObject(Engine.call("collection", link.kind, link.id, 1000))) }
        if (got.songs.isEmpty()) return EMPTY()
        val zyx = link.kind == "shared"
        val name = got.title.ifEmpty { if (zyx) "ZYX" else "YouTube Music" }
        val about = if (zyx) got.sub.ifEmpty { say("Nhập từ playlist ZYX", "Imported from a ZYX playlist") } else say("Nhập từ YouTube Music", "Imported from YouTube Music")
        val id = Library.copy(name, about, got.thumb, got.songs)
        return Step.Done(if (zyx) "zyx" else "youtube", name, got.thumb, id, got.songs.size, got.songs.size, 0, got.songs.size, null, null)
    }

    /** Spotify or SoundCloud: every song is looked up, three at a time. */
    private suspend fun matched(text: String): Step {
        val answer = withContext(Dispatchers.Default) { Engine.call("importRead", text) }
        if (answer == "null") return Step.Failed(BAD())
        val o = JSONObject(answer)
        val from = o.text("from") ?: "spotify"
        val name = o.text("name") ?: from
        val cover = o.text("cover")
        val a = o.optJSONArray("tracks") ?: JSONArray()
        val wanted = (0 until a.length()).map { i ->
            val t = a.getJSONObject(i)
            val by = t.optJSONArray("artists") ?: JSONArray()
            Lost(t.optString("title"), (0 until by.length()).map { by.optString(it) }, t.optDouble("duration", 0.0).toInt(), i, null)
        }
        if (wanted.isEmpty()) return EMPTY()
        val got = arrayOfNulls<Song>(wanted.size)
        var next = 0
        var done = 0
        step = Step.Matching(from, name, cover, wanted.size, 0)
        coroutineScope {
            repeat(3) {
                launch { // all on the main thread: the counters need no lock, the work is the engine's
                    while (next < wanted.size) {
                        val i = next++
                        val t0 = System.currentTimeMillis()
                        got[i] = try {
                            Engine.call("importMatch", from, wanted[i].want()).takeIf { it != "null" }?.let { songOf(JSONObject(it)) }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            null
                        }
                        done++
                        // about three songs a second: at ten a second YouTube refused every search after the 50th (27/12)
                        kotlinx.coroutines.delay((1000 - (System.currentTimeMillis() - t0)).coerceAtLeast(0))
                        step = Step.Matching(from, name, cover, wanted.size, done)
                    }
                }
            }
        }
        val songs = got.filterNotNull()
        if (songs.isEmpty()) return Step.Failed(say("Chưa tìm được bài nào. Kiểm tra mạng rồi thử lại.", "None of the songs were found. Check your connection and try again."))
        val id = Library.copy(name, if (from == "soundcloud") say("Nhập từ SoundCloud", "Imported from SoundCloud") else say("Nhập từ Spotify", "Imported from Spotify"), null, songs)
        Library.keepMissing(id, Missing(from, name, lostOf(wanted, got.map { it?.id })))
        val cut = o.optJSONObject("cut")
        return Step.Done(from, name, cover, id, wanted.size, songs.size, songs.size - songs.distinctBy { it.id }.size, o.optInt("total", wanted.size), cut?.optInt("at"), cut?.optInt("waitSec")?.takeIf { it > 0 })
    }

    /** The songs closest to one that was not found; [text]: what the listener typed instead. */
    suspend fun closest(lost: Lost, text: String?): List<Song> = withContext(Dispatchers.Default) { songsOf(JSONArray(Engine.call("importFind", lost.want(), text ?: JSONObject.NULL))) }
}

package com.henrywizzrd.zyx.android.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.play.PlaybackService
import org.json.JSONArray
import java.util.Locale

/** The choices this app remembers. Songs, playlists and history are keep/Library.kt's. */
object Kept {
    private lateinit var store: SharedPreferences
    var searched by mutableStateOf<List<String>>(emptyList()); private set
    var autoplay by mutableStateOf(true); private set

    /** The player's look: "classic" or "minimal". */
    var look by mutableStateOf("classic"); private set

    /** Library: how it is laid out ("covers2", "covers3", "columns", "list"), by name or in the listener's own order. */
    var layout by mutableStateOf("covers2"); private set
    var byName by mutableStateOf(false); private set
    var order by mutableStateOf<List<String>>(emptyList()); private set
    var onlyDownloaded by mutableStateOf(false); private set

    /** The question about renewing itself comes once by itself; later it stands in Settings. */
    val leaveAsked: Boolean get() = store.getBoolean("leaveAsked", false)
    fun askedLeave() = store.edit().putBoolean("leaveAsked", true).apply()

    /** Counts and problem logs for the developer (log/Report.kt); no names, no songs one listens to in the counts. */
    var report by mutableStateOf(true); private set

    /** Where the listener is, as "VN": the charts and playlists follow it. Empty: as the phone says. */
    private var picked by mutableStateOf("")
    val country: String get() = picked.ifEmpty { Locale.getDefault().country.takeIf { it.length == 2 } ?: "VN" }

    fun open(context: Context) {
        store = context.getSharedPreferences("kept", Context.MODE_PRIVATE)
        picked = store.getString("country", null).orEmpty()
        autoplay = store.getBoolean("autoplay", true)
        look = store.getString("look", null) ?: "classic"
        layout = store.getString("layout", null) ?: "covers2"
        byName = store.getBoolean("byName", false)
        order = words(store.getString("order", null))
        onlyDownloaded = store.getBoolean("onlyDownloaded", false)
        report = store.getBoolean("report", true)
        searched = words(store.getString("searched", null))
    }

    fun switchAutoplay(on: Boolean) {
        autoplay = on
        store.edit().putBoolean("autoplay", on).apply()
        if (on) PlaybackService.refill?.invoke()
    }

    fun chooseCountry(code: String) {
        picked = code
        store.edit().putString("country", code).apply()
    }

    fun chooseLook(id: String) {
        look = id
        store.edit().putString("look", id).apply()
    }

    fun chooseLayout(id: String) {
        layout = id
        store.edit().putString("layout", id).apply()
    }

    fun sortByName(on: Boolean) {
        byName = on
        store.edit().putBoolean("byName", on).apply()
    }

    fun reorder(keys: List<String>) {
        order = keys
        store.edit().putString("order", JSONArray(keys).toString()).apply()
    }

    fun showDownloaded(on: Boolean) {
        onlyDownloaded = on
        store.edit().putBoolean("onlyDownloaded", on).apply()
    }

    fun switchReport(on: Boolean) {
        report = on
        store.edit().putBoolean("report", on).apply()
    }

    /** How the songs of a list are shown: "own", "new", "old" or "az"; null until chosen. */
    fun sortOf(list: String): String? = store.getString("sort:$list", null)
    fun sort(list: String, by: String) = store.edit().putString("sort:$list", by).apply()

    fun searchedFor(text: String) = keepWords((listOf(text) + searched.filter { !it.equals(text, true) }).take(12))
    fun forget(text: String) = keepWords(searched - text)

    private fun words(json: String?): List<String> = runCatching { JSONArray(json ?: "[]").let { a -> List(a.length()) { a.getString(it) } } }.getOrDefault(emptyList())

    private fun keepWords(list: List<String>) {
        searched = list
        store.edit().putString("searched", JSONArray(list).toString()).apply()
    }
}

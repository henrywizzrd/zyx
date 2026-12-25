package com.henrywizzrd.zyx.android.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.link.songOf
import com.henrywizzrd.zyx.android.link.songsOf
import com.henrywizzrd.zyx.android.play.PlaybackService
import org.json.JSONArray

@Immutable
data class Heard(val song: Song, val at: Long)

/** The few things this first build remembers on the phone. */
object Kept {
    private lateinit var store: SharedPreferences
    var recent by mutableStateOf<List<Song>>(emptyList()); private set
    var searched by mutableStateOf<List<String>>(emptyList()); private set

    var liked by mutableStateOf<List<Song>>(emptyList()); private set
    var history by mutableStateOf<List<Heard>>(emptyList()); private set
    var autoplay by mutableStateOf(true); private set

    /** The player's look: "classic" or "minimal". */
    var look by mutableStateOf("classic"); private set

    fun open(context: Context) {
        store = context.getSharedPreferences("kept", Context.MODE_PRIVATE)
        recent = runCatching { songsOf(JSONArray(store.getString("recent", "[]"))) }.getOrDefault(emptyList())
        liked = runCatching { songsOf(JSONArray(store.getString("liked", "[]"))) }.getOrDefault(emptyList())
        history = runCatching {
            JSONArray(store.getString("history", "[]")).let { a -> (0 until a.length()).mapNotNull { i -> a.getJSONObject(i).let { o -> songOf(o)?.let { Heard(it, o.getLong("at")) } } } }
        }.getOrDefault(emptyList())
        autoplay = store.getBoolean("autoplay", true)
        look = store.getString("look", null) ?: "classic"
        searched = runCatching { JSONArray(store.getString("searched", "[]")).let { a -> List(a.length()) { a.getString(it) } } }.getOrDefault(emptyList())
    }

    fun heard(song: Song) {
        recent = (listOf(song) + recent.filter { it.id != song.id }).take(100)
        history = (listOf(Heard(song, System.currentTimeMillis())) + history).take(50)
        store.edit()
            .putString("recent", JSONArray(recent.map { it.json() }).toString())
            .putString("history", JSONArray(history.map { it.song.json().put("at", it.at) }).toString())
            .apply()
    }

    fun likes(song: Song) = liked.any { it.id == song.id }
    fun toggleLike(song: Song) {
        liked = if (likes(song)) liked.filter { it.id != song.id } else listOf(song) + liked
        store.edit().putString("liked", JSONArray(liked.map { it.json() }).toString()).apply()
    }

    fun switchAutoplay(on: Boolean) {
        autoplay = on
        store.edit().putBoolean("autoplay", on).apply()
        if (on) PlaybackService.refill?.invoke()
    }

    fun chooseLook(id: String) {
        look = id
        store.edit().putString("look", id).apply()
    }

    fun searchedFor(text: String) = words((listOf(text) + searched.filter { !it.equals(text, true) }).take(12))
    fun forget(text: String) = words(searched - text)

    private fun words(list: List<String>) {
        searched = list
        store.edit().putString("searched", JSONArray(list).toString()).apply()
    }
}

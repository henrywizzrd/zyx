package com.henrywizzrd.zyx.android.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.link.songsOf
import org.json.JSONArray

/** The few things this first build remembers on the phone. */
object Kept {
    private lateinit var store: SharedPreferences
    var recent by mutableStateOf<List<Song>>(emptyList()); private set
    var searched by mutableStateOf<List<String>>(emptyList()); private set

    fun open(context: Context) {
        store = context.getSharedPreferences("kept", Context.MODE_PRIVATE)
        recent = runCatching { songsOf(JSONArray(store.getString("recent", "[]"))) }.getOrDefault(emptyList())
        searched = runCatching { JSONArray(store.getString("searched", "[]")).let { a -> List(a.length()) { a.getString(it) } } }.getOrDefault(emptyList())
    }

    fun heard(song: Song) {
        recent = (listOf(song) + recent.filter { it.id != song.id }).take(100)
        store.edit().putString("recent", JSONArray(recent.map { it.json() }).toString()).apply()
    }

    fun searchedFor(text: String) = words((listOf(text) + searched.filter { !it.equals(text, true) }).take(12))
    fun forget(text: String) = words(searched - text)

    private fun words(list: List<String>) {
        searched = list
        store.edit().putString("searched", JSONArray(list).toString()).apply()
    }
}

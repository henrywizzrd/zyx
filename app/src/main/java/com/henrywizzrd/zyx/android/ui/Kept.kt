package com.henrywizzrd.zyx.android.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.PlaybackService
import org.json.JSONArray
import java.util.Locale

/** The choices this app remembers. Songs, playlists and history are keep/Library.kt's. */
object Kept {
    val HOME = listOf("mine", "recent", "moment", "trending", "artists", "foryou", "picks")
    private lateinit var store: SharedPreferences
    var searched by mutableStateOf<List<String>>(emptyList()); private set
    var autoplay by mutableStateOf(true); private set

    /** The dock: "apple", "zyx" or "bar"; names under its tabs; the mini player inside the bar. */
    var dock by mutableStateOf("apple"); private set
    var dockNames by mutableStateOf(true); private set
    var dockMerged by mutableStateOf(false); private set
    fun dockOn(id: String) { dock = id; store.edit().putString("dock", id).apply() }
    fun dockNamesOn(on: Boolean) { dockNames = on; store.edit().putBoolean("dockNames", on).apply() }
    fun dockMergedOn(on: Boolean) { dockMerged = on; store.edit().putBoolean("dockMerged", on).apply() }

    /** The looks of the two widgets, and the app icon: the one asked for and the one the home screen has. */
    var widgetNow by mutableStateOf("match"); private set
    var widgetStreak by mutableStateOf("match"); private set
    var icon by mutableStateOf("Forest"); private set
    var iconWorn by mutableStateOf("Forest"); private set
    fun widgetNowOn(id: String) { widgetNow = id; store.edit().putString("widgetNow", id).apply() }
    fun widgetStreakOn(id: String) { widgetStreak = id; store.edit().putString("widgetStreak", id).apply() }
    fun iconOn(id: String) { icon = id; store.edit().putString("icon", id).apply() }
    fun iconIsWorn(id: String) { iconWorn = id; store.edit().putString("iconWorn", id).apply() }

    /** The first-run questions were answered or passed over. */
    var asked by mutableStateOf(true); private set
    fun nowAsked() { asked = true; store.edit().putBoolean("asked", true).apply() }
    fun askAgain() { asked = false }

    /** The Halo player's background: "album", "dot", "material", "pop", "black" or "white". */
    var halo by mutableStateOf("album"); private set
    fun haloOn(id: String) { halo = id; store.edit().putString("halo", id).apply() }

    /** The player's look: "frame", "classic", "vinyl", "halo", "fireplace", "beach", "minimal", "paper" or "code". */
    var look by mutableStateOf("frame"); private set

    /** Library: how it is laid out ("covers2", "covers3", "columns", "list"), by name or in the listener's own order. */
    var layout by mutableStateOf("covers2"); private set
    var byName by mutableStateOf(false); private set
    var order by mutableStateOf<List<String>>(emptyList()); private set
    var onlyDownloaded by mutableStateOf(false); private set

    /** The question about renewing itself comes once by itself; later it stands in Settings. */
    val leaveAsked: Boolean get() = store.getBoolean("leaveAsked", false)
    fun askedLeave() = store.edit().putBoolean("leaveAsked", true).apply()

    /** "vi" or "en"; empty: as the phone says. */
    var tongue by mutableStateOf(""); private set

    /** The phone answers touches with a small tick. */
    var buzz by mutableStateOf(true); private set

    /** Who looks at my page sees what I hear. */
    var shown by mutableStateOf(true); private set
    fun showHearing(on: Boolean) {
        shown = on
        store.edit().putBoolean("shown", on).apply()
        if (!on) com.henrywizzrd.zyx.android.link.People.hush()
    }

    /** Only in a build for the test phone. */
    fun tryOn(style: String, dark: Boolean, player: String?) {
        put(Wear(style, if (dark) "dark" else "light", dark, dark, dark, popTheme = if (dark) "night" else "paper", toonDark = dark))
        if (player != null) chooseLook(player)
    }

    /** Songs played now leave no trace in the history, the counts and the streak. */
    var paused by mutableStateOf(false); private set

    /** The style of the app and what was picked for it (ui/ThemePage.kt). */
    var wear by mutableStateOf(Wear()); private set
    val accent: String get() = wear.accent
    val seed: String get() = wear.seed

    /** How Search lays out its songs before anything is typed. */
    var searchLook by mutableStateOf(SearchLook()); private set
    fun lookSearch(on: SearchLook) {
        searchLook = on
        store.edit().putString("searchLook", on.text()).apply()
    }

    /** The sections of Home in the listener's order, and those put away. */
    var home by mutableStateOf(HOME); private set
    var away by mutableStateOf<Set<String>>(emptySet()); private set

    /** Days kept with the weekly streak keeper, the ring on the picture, and what the streak card has said already. */
    var frozen by mutableStateOf<List<String>>(emptyList()); private set
    var worn by mutableStateOf<String?>(null); private set
    var ringSeen: String? = null; private set
    var streakShown = ""; private set

    /** Posts of followed people that were looked at. */
    var seen by mutableStateOf<Set<String>>(emptySet()); private set

    /** Counts and problem logs for the developer (log/Report.kt); no names, no songs one listens to in the counts. */
    var report by mutableStateOf(true); private set

    /** Where the listener is, as "VN": the charts and playlists follow it. Empty: as the phone says. */
    private var picked by mutableStateOf("")
    val countryPicked: Boolean get() = picked.isNotEmpty()
    val country: String get() = picked.ifEmpty { Locale.getDefault().country.takeIf { it.length == 2 } ?: "VN" }

    fun open(context: Context) {
        store = context.getSharedPreferences("kept", Context.MODE_PRIVATE)
        Pics.open(context)
        picked = store.getString("country", null).orEmpty()
        autoplay = store.getBoolean("autoplay", true)
        look = store.getString("look", null) ?: "frame"
        halo = store.getString("halo", null) ?: "album"
        dock = store.getString("dock", null) ?: "apple"
        dockNames = store.getBoolean("dockNames", true)
        dockMerged = store.getBoolean("dockMerged", false)
        widgetNow = store.getString("widgetNow", null) ?: "match"
        widgetStreak = store.getString("widgetStreak", null) ?: "match"
        icon = store.getString("icon", null) ?: "Forest"
        iconWorn = store.getString("iconWorn", null) ?: "Forest"
        asked = store.getBoolean("asked", com.henrywizzrd.zyx.android.BuildConfig.TRY_SOUND.isNotEmpty())
        tongue = store.getString("tongue", null).orEmpty()
        buzz = store.getBoolean("buzz", true)
        shown = store.getBoolean("shown", true)
        searchLook = SearchLook.of(store.getString("searchLook", null))
        paused = store.getBoolean("paused", false)
        seen = words(store.getString("seen", null)).toSet()
        wear = Wear(
            store.getString("style", null)?.takeIf { it in Wear.STYLES } ?: "haze", store.getString("shade", null).orEmpty(),
            store.getBoolean("minimalDark", false), store.getBoolean("dotDark", false), store.getBoolean("materialDark", false), store.getString("accent", null) ?: "green", store.getString("seed", null) ?: "green", store.getString("scene", null) ?: "sea",
            store.getString("popTheme", null) ?: "paper", store.getString("popLine", null) ?: "bold", store.getString("popLift", null) ?: "short", store.getBoolean("popTinted", false), store.getString("popGround", null) ?: "plain", store.getBoolean("popFollows", false),
            store.getBoolean("toonDark", false), store.getString("toonAccent", null) ?: "purple", store.getString("toonGround", null) ?: "plain", store.getInt("toonBand", 2),
        )
        frozen = words(store.getString("frozen", null))
        worn = store.getString("worn", null)
        ringSeen = store.getString("ringSeen", null)
        streakShown = store.getString("streakShown", null).orEmpty()
        home = words(store.getString("home", null)).filter { it in HOME }.let { it + (HOME - it.toSet()) }
        away = words(store.getString("away", null)).toSet()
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

    fun saw(posts: List<String>) {
        val all = (posts + seen).distinct().take(400)
        seen = all.toSet()
        store.edit().putString("seen", JSONArray(all).toString()).apply()
    }

    fun freeze(day: String) {
        frozen = (frozen + day).distinct().takeLast(30)
        store.edit().putString("frozen", JSONArray(frozen).toString()).apply()
    }

    fun wear(ring: String?) {
        worn = ring
        store.edit().putString("worn", ring).apply()
    }

    fun sawRing(ring: String) {
        ringSeen = ring
        store.edit().putString("ringSeen", ring).apply()
    }

    fun showedStreak(what: String) {
        streakShown = what
        store.edit().putString("streakShown", what).apply()
    }

    /** Minimal, Paper and Code come with their own player, and give back the one used before them. */
    fun put(on: Wear) {
        val was = wear.style
        wear = on
        store.edit().putString("style", on.style).putString("shade", on.shade).putBoolean("minimalDark", on.minimalDark).putBoolean("dotDark", on.dotDark).putBoolean("materialDark", on.materialDark)
            .putString("accent", on.accent).putString("seed", on.seed).putString("scene", on.scene)
            .putString("popTheme", on.popTheme).putString("popLine", on.popLine).putString("popLift", on.popLift).putBoolean("popTinted", on.popTinted).putString("popGround", on.popGround).putBoolean("popFollows", on.popFollows)
            .putBoolean("toonDark", on.toonDark).putString("toonAccent", on.toonAccent).putString("toonGround", on.toonGround).putInt("toonBand", on.toonBand).apply()
        if (was != on.style) {
            // a style with a player of its own brings it along and takes it away again: Cartoon's is the Fireplace
            fun own(style: String) = if (style == "toon") "fireplace" else style.takeIf { it in Wear.OWN }
            if (own(was) == null) store.edit().putString("before", look).apply()
            val new = own(on.style)
            if (new != null) chooseLook(new)
            else if (look == own(was)) chooseLook(store.getString("before", null)?.takeIf { it !in Wear.OWN } ?: "frame")
            if (was == "paper") Pics.drop()
        }
        AppLog.add("ui", "style ${on.style}, ${on.shade.ifEmpty { "as the phone" }}, ${on.accent}, ${on.seed}, ${on.scene} · ui/Kept.kt put()")
    }

    fun arrangeHome(order: List<String>, off: Set<String>) {
        home = order
        away = off
        store.edit().putString("home", JSONArray(order).toString()).putString("away", JSONArray(off.toList()).toString()).apply()
    }

    fun speak(id: String) {
        tongue = id
        store.edit().putString("tongue", id).apply()
    }

    fun switchBuzz(on: Boolean) {
        buzz = on
        store.edit().putBoolean("buzz", on).apply()
    }

    fun pause(on: Boolean) {
        paused = on
        store.edit().putBoolean("paused", on).apply()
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

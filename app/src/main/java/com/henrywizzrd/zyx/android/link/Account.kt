package com.henrywizzrd.zyx.android.link

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.BuildConfig
import com.henrywizzrd.zyx.android.keep.Brought
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.keep.Places
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom

@Immutable
data class Me(val id: String, val username: String, val email: String, val google: Boolean)

/** How the account looks to others. The pictures are addresses on ZYX's server. */
@Immutable
data class Looks(val name: String, val tag: String, val avatar: String?, val cover: String?, val color: Long, val wall: Long)

/** What came of one step of signing in. */
enum class Answer { Ok, Choose, Wrong, Verify, Taken, EmailTaken, Invalid, None, Google, Soon, Weak, Offline, Server }

/** Taking the library back from the account. */
enum class Bringing { No, Going, Done, Empty, Failed }

/**
 * The ZYX account (ZYX Lab: src/data/auth.ts, profile.ts, backup.ts). The library copy on the server is only ever read
 * here: ZYX Lab is the one that writes it, and a half-filled phone must not write over it.
 */
object Account {
    private const val BACK = "zyx-android://auth-callback"
    private const val MIN_LEFT = 60_000L

    private class Session(val access: String, val refresh: String, val until: Long, val id: String, val email: String, val google: Boolean)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val lock = Mutex()
    private lateinit var app: Context
    private lateinit var kept: SharedPreferences
    @Volatile private var session: Session? = null

    var me by mutableStateOf<Me?>(null); private set
    var looks by mutableStateOf<Looks?>(null); private set

    /** Signed in for the first time with Google: a username still has to be chosen. */
    var choosing by mutableStateOf(false); private set

    /** The browser has been opened for Google and has not come back yet. */
    var waiting by mutableStateOf(false); private set

    /** What Google's answer led to, for the sign-in page to show once. */
    var came by mutableStateOf<Answer?>(null)

    var bringing by mutableStateOf(Bringing.No); private set
    var brought by mutableStateOf<Brought?>(null); private set

    fun open(context: Context) {
        app = context
        kept = context.getSharedPreferences("account", Context.MODE_PRIVATE)
        session = kept.getString("session", null)?.let { runCatching { JSONObject(it) }.getOrNull() }?.let {
            Session(it.optString("access"), it.optString("refresh"), it.optLong("until"), it.optString("id"), it.optString("email"), it.optBoolean("google"))
        }?.takeIf { it.refresh.isNotEmpty() && it.id.isNotEmpty() }
        LyricEdits.belongsTo(session?.id)
        val s = session ?: return
        val name = kept.getString("username", null)
        if (name == null) {
            choosing = true
            return
        }
        me = Me(s.id, name, s.email, s.google)
        looks = kept.getString("looks", null)?.let { runCatching { looksOf(JSONObject(it), name) }.getOrNull() }
        scope.launch {
            readLooks()
            if (!kept.contains("brought:${s.id}")) bring()
        }
    }

    // ---- the session

    /**
     * The key for the next request, made new when it is about to end. Only a plain "this session is over" signs the
     * phone out: a server that is down, over its limit (402) or out of reach says nothing about the session.
     */
    /** The same for the Feed and the like; null for a guest. */
    suspend fun key(): String? = if (me == null) null else token()

    private suspend fun token(): String = lock.withLock {
        val s = session ?: throw IOException("not signed in")
        if (s.until - System.currentTimeMillis() > MIN_LEFT) return s.access
        withContext(Dispatchers.IO) {
            try {
                adopt(JSONObject(Server.auth("token?grant_type=refresh_token", JSONObject().put("refresh_token", s.refresh).toString()))).access
            } catch (e: ServerError) {
                if (e.status == 400 || e.status == 401 || e.status == 403) {
                    AppLog.add("account", "session ended by the server: ${e.status} ${e.code} · link/Account.kt token()")
                    withContext(Dispatchers.Main) { forget() }
                }
                throw e
            }
        }
    }

    private fun adopt(o: JSONObject): Session {
        val user = o.getJSONObject("user")
        val s = Session(
            o.getString("access_token"), o.getString("refresh_token"), System.currentTimeMillis() + o.optLong("expires_in", 3600) * 1000,
            user.getString("id"), user.optString("email"), user.optJSONObject("app_metadata")?.optString("provider") == "google",
        )
        session = s
        val text = JSONObject().put("access", s.access).put("refresh", s.refresh).put("until", s.until).put("id", s.id).put("email", s.email).put("google", s.google).toString()
        kept.edit().putString("session", text).commit() // at once: an old refresh key works only one time
        return s
    }

    private fun forget() {
        session = null
        me = null
        LyricEdits.belongsTo(null)
        looks = null
        follows = null
        collectionOf = null
        choosing = false
        bringing = Bringing.No
        kept.edit().remove("session").remove("username").remove("looks").remove("verifier").apply()
    }

    /** Songs, playlists and downloads stay on the phone. */
    fun signOut() {
        val s = session
        forget()
        AppLog.add("account", "signed out · link/Account.kt signOut()")
        if (s != null) scope.launch(Dispatchers.IO) { runCatching { Server.auth("logout?scope=local", "{}", s.access) } }
    }

    // ---- signing in

    private suspend fun answer(what: String, run: suspend () -> Answer): Answer = withContext(Dispatchers.IO) {
        val out = try {
            run()
        } catch (e: CancellationException) {
            throw e
        } catch (e: ServerError) {
            // no words of the answer in the log: they can hold an address
            AppLog.add("account", "$what: HTTP ${e.status} ${e.code} · link/Account.kt")
            if (e.status == 429) Answer.Soon else Answer.Server
        } catch (e: JSONException) {
            AppLog.add("account", "$what: answer not understood · link/Account.kt")
            Answer.Server
        } catch (e: IOException) {
            Answer.Offline
        }
        AppLog.add("account", "$what: $out · link/Account.kt")
        out
    }

    private fun word(json: String): String? = JSONTokener(json).nextValue() as? String

    /** The address a code was sent to; it stands in the text above the code. */
    var sentTo by mutableStateOf(""); private set

    suspend fun signIn(login: String, password: String): Answer = answer("sign in") {
        val name = login.trim().lowercase()
        val mail = if ('@' in name) name else word(Server.ask("rpc/login_email", JSONObject().put("p_username", name).put("p_password", password).toString())) ?: return@answer Answer.Wrong
        enter(mail, password)
    }

    private suspend fun enter(mail: String, password: String): Answer {
        try {
            adopt(JSONObject(Server.auth("token?grant_type=password", JSONObject().put("email", mail).put("password", password).toString())))
        } catch (e: ServerError) {
            if (e.code == "email_not_confirmed" || "not confirmed" in e.text) {
                runCatching { Server.auth("resend", JSONObject().put("type", "signup").put("email", mail).toString()) }
                sentTo = mail
                return Answer.Verify
            }
            if (e.status == 400 || e.status == 401 || e.status == 403) return Answer.Wrong
            throw e
        }
        return arrive()
    }

    /** Signed in: whose account is it, and does it have a username yet. */
    private suspend fun arrive(): Answer {
        val s = session ?: return Answer.Server
        val name = word(Server.ask("rpc/my_username", "{}", s.access))
        withContext(Dispatchers.Main) {
            if (name == null) choosing = true
            else {
                kept.edit().putString("username", name).apply()
                choosing = false
                me = Me(s.id, name, s.email, s.google)
                LyricEdits.belongsTo(s.id)
            }
        }
        if (name == null) return Answer.Choose
        scope.launch {
            readLooks()
            if (!kept.contains("brought:${s.id}")) bring()
        }
        return Answer.Ok
    }

    suspend fun exists(username: String): Boolean? = withContext(Dispatchers.IO) {
        try {
            Server.ask("rpc/username_exists", JSONObject().put("p_username", username).toString()).trim() == "true"
        } catch (e: IOException) {
            null
        }
    }

    suspend fun signUp(username: String, email: String, password: String): Answer = answer("sign up") {
        val mail = email.trim().lowercase()
        val o = try {
            JSONObject(Server.auth("signup", JSONObject().put("email", mail).put("password", password).put("data", JSONObject().put("username", username)).toString()))
        } catch (e: ServerError) {
            val said = e.text.lowercase()
            if ("already registered" in said || "already been registered" in said || e.code == "user_already_exists") return@answer Answer.EmailTaken
            if ("database error" in said) return@answer Answer.Taken // somebody else was faster with this username
            if (e.code == "weak_password") return@answer Answer.Weak
            throw e
        }
        if (o.has("access_token")) {
            adopt(o)
            return@answer arrive()
        }
        val who = o.optJSONObject("user") ?: o
        if ((who.optJSONArray("identities")?.length() ?: 0) == 0) return@answer Answer.EmailTaken
        sentTo = mail
        Answer.Verify
    }

    suspend fun verify(code: String): Answer = answer("verify") {
        try {
            adopt(JSONObject(Server.auth("verify", JSONObject().put("type", "signup").put("email", sentTo).put("token", code).toString())))
        } catch (e: ServerError) {
            if (e.status == 400 || e.status == 401 || e.status == 403) return@answer Answer.Wrong
            throw e
        }
        arrive()
    }

    suspend fun resend(): Answer = answer("resend") {
        Server.auth("resend", JSONObject().put("type", "signup").put("email", sentTo).toString())
        Answer.Ok
    }

    suspend fun forgot(login: String): Answer = answer("reset, start") {
        val o = JSONObject(Server.function("reset-password", JSONObject().put("action", "start").put("login", login.trim()).toString()))
        when (o.optString("kind")) {
            "sent" -> { sentTo = o.optString("hint"); Answer.Verify }
            "none" -> Answer.None
            "google" -> Answer.Google
            "soon" -> Answer.Soon
            else -> Answer.Server
        }
    }

    suspend fun reset(login: String, code: String, password: String): Answer = answer("reset, finish") {
        val o = JSONObject(Server.function("reset-password", JSONObject().put("action", "finish").put("login", login.trim()).put("code", code).put("password", password).toString()))
        when (o.optString("kind")) {
            "ok" -> null
            "wrong" -> Answer.Wrong
            "weak" -> Answer.Weak
            else -> Answer.Server
        } ?: signIn(o.getString("username"), password)
    }

    /** The first username of an account made with Google. */
    suspend fun choose(username: String): Answer = answer("choose username") {
        when (word(Server.ask("rpc/set_username", JSONObject().put("p_username", username).toString(), token()))) {
            "ok", "already_set" -> arrive()
            "taken" -> Answer.Taken
            "invalid" -> Answer.Invalid
            else -> Answer.Server
        }
    }

    // ---- Google, in the browser

    private fun url64(bytes: ByteArray) = Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)

    fun google(from: Context) {
        val secret = url64(ByteArray(48).also { SecureRandom().nextBytes(it) })
        kept.edit().putString("verifier", secret).commit() // the app may be ended while the browser is open
        val proof = url64(MessageDigest.getInstance("SHA-256").digest(secret.toByteArray(Charsets.US_ASCII)))
        val to = Uri.parse("${Server.HOST}/auth/v1/authorize").buildUpon()
            .appendQueryParameter("provider", "google").appendQueryParameter("redirect_to", BACK)
            .appendQueryParameter("code_challenge", proof).appendQueryParameter("code_challenge_method", "s256").build()
        val open = Intent(Intent.ACTION_VIEW, to)
        // the extra that turns the browser into a sheet over the app; a browser that does not know it opens as usual
        open.putExtras(Bundle().apply { putBinder("android.support.customtabs.extra.SESSION", null) })
        came = null
        waiting = runCatching { from.startActivity(open) }.isSuccess
        if (!waiting) came = Answer.Server
        AppLog.add("account", "Google: browser ${if (waiting) "opened" else "not found"} · link/Account.kt google()")
    }

    /** The browser came back to the app with this address. */
    fun back(link: Uri) {
        if (link.host != "auth-callback") return
        waiting = false
        val code = link.getQueryParameter("code")
        val secret = kept.getString("verifier", null)
        kept.edit().remove("verifier").apply()
        if (code == null || secret == null) {
            AppLog.add("account", "Google: came back without a code: ${link.getQueryParameter("error_code") ?: link.getQueryParameter("error") ?: "?"} · link/Account.kt back()")
            came = Answer.Server
            return
        }
        scope.launch {
            came = answer("Google") {
                adopt(JSONObject(Server.auth("token?grant_type=pkce", JSONObject().put("auth_code", code).put("code_verifier", secret).toString())))
                arrive()
            }
        }
    }

    // ---- the profile

    private fun JSONObject.text(k: String): String? = if (isNull(k)) null else optString(k).ifEmpty { null }
    private fun color(hex: String?, or: Long) = hex?.removePrefix("#")?.takeIf { it.length == 6 }?.toLongOrNull(16)?.or(0xFF000000) ?: or
    private fun looksOf(o: JSONObject, name: String) = Looks(
        o.text("display_name") ?: name, o.text("tag") ?: name, o.text("avatar_url")?.takeIf { it.startsWith("http") }, o.text("cover_url")?.takeIf { it.startsWith("http") },
        color(o.text("avatar_color"), 0xFF8E6CF0), color(o.text("wall_color"), 0xFF3B2E8F),
    )

    private suspend fun readLooks() {
        val who = me ?: return
        try {
            val row = withContext(Dispatchers.IO) { JSONArray(Server.ask("profiles?id=eq.${who.id}&select=display_name,tag,avatar_url,cover_url,avatar_color,wall_color")).optJSONObject(0) } ?: return
            if (me?.id != who.id) return
            looks = looksOf(row, who.username)
            kept.edit().putString("looks", row.toString()).apply()
        } catch (e: IOException) {
            AppLog.add("account", "profile not read: ${e.message?.take(60)} · link/Account.kt readLooks()")
        } catch (e: JSONException) {
            AppLog.add("account", "profile not understood · link/Account.kt readLooks()")
        }
    }

    /** Followers and followed, once the account is read; null for a guest. */
    var follows by mutableStateOf<Pair<Int, Int>?>(null); private set

    suspend fun readFollows() {
        val who = me ?: return
        try {
            val key = token()
            val counts = withContext(Dispatchers.IO) {
                fun count(side: String, other: String) = JSONArray(Server.ask("follows?$side=eq.${who.id}&select=$other&limit=1000", null, key)).length()
                count("followee", "follower") to count("follower", "followee")
            }
            if (me?.id == who.id) follows = counts
        } catch (e: IOException) {
            AppLog.add("account", "follow counts not read: ${e.message?.take(60)} · link/Account.kt readFollows()")
        } catch (e: JSONException) {
            AppLog.add("account", "follow counts not understood · link/Account.kt readFollows()")
        }
    }

    /** Name and tag; two people cannot have the same pair. */
    suspend fun rename(name: String, tag: String): Answer = answer("rename") {
        val who = me ?: return@answer Answer.Server
        val key = token()
        if (Server.ask("rpc/name_tag_free", JSONObject().put("p_name", name).put("p_tag", tag).toString(), key).trim() == "false") return@answer Answer.Taken
        val rows = try {
            JSONArray(Server.change("profiles?id=eq.${who.id}&select=id", JSONObject().put("display_name", name).put("tag", tag).toString(), key))
        } catch (e: ServerError) {
            if (e.code == "23505") return@answer Answer.Taken
            throw e
        }
        if (rows.length() == 0) return@answer Answer.Server
        withContext(Dispatchers.Main) { looks = (looks ?: looksOf(JSONObject(), who.username)).copy(name = name, tag = tag) }
        readLooks()
        Answer.Ok
    }

    /** The friend code, which is also the name one signs in with. */
    suspend fun recode(username: String): Answer = answer("change username") {
        val who = me ?: return@answer Answer.Server
        when (word(Server.ask("rpc/change_username", JSONObject().put("p_username", username).toString(), token()))) {
            "ok", "same" -> {
                withContext(Dispatchers.Main) {
                    me = who.copy(username = username)
                    kept.edit().putString("username", username).apply()
                }
                Answer.Ok
            }
            "taken" -> Answer.Taken
            "invalid" -> Answer.Invalid
            else -> Answer.Server
        }
    }

    /**
     * A new profile picture or cover ([avatar] false), as ZYX Lab saves it (src/data/profile.ts uploadImage()): the file
     * first, then its address in the profile, then the old file goes. Null takes the picture away.
     */
    suspend fun picture(avatar: Boolean, jpeg: ByteArray?, light: Boolean = false): Answer = answer(if (avatar) "avatar" else "cover") {
        val who = me ?: return@answer Answer.Server
        val key = token()
        val old = looks?.let { if (avatar) it.avatar else it.cover }
        val slot = if (avatar) "avatar" else "cover"
        val at = jpeg?.let { Server.upload("profiles", "${who.id}/$slot-${System.currentTimeMillis()}.jpg", it, "image/jpeg", key) }
        val row = JSONObject().put("${slot}_url", at ?: JSONObject.NULL)
        if (!avatar) row.put("cover_tone", if (at == null) JSONObject.NULL else if (light) "light" else "dark")
        if (JSONArray(Server.change("profiles?id=eq.${who.id}&select=id", row.toString(), key)).length() == 0) return@answer Answer.Server
        withContext(Dispatchers.Main) { looks = (looks ?: looksOf(JSONObject(), who.username)).let { if (avatar) it.copy(avatar = at) else it.copy(cover = at) } }
        if (old != null) runCatching { Server.discard("profiles", old, key) }
        readLooks()
        Answer.Ok
    }

    // ---- the library

    /** Adds what the account holds to this phone; nothing on the phone is taken away or written over. */
    fun bring(asked: Boolean = false) {
        val who = me ?: return
        if (bringing == Bringing.Going) return
        val owner = kept.getString("owner", null)
        if (!asked && owner != null && owner != who.id) {
            AppLog.add("account", "library not taken by itself: this phone holds another account's · link/Account.kt bring()")
            return
        }
        bringing = Bringing.Going
        scope.launch {
            bringing = try {
                val t0 = System.currentTimeMillis()
                val copy = withContext(Dispatchers.IO) { copyOf(who.id, token()) }
                if (copy == null) Bringing.Empty
                else {
                    val got = Library.bring(copy)
                    brought = got
                    AppLog.add("account", "library taken back: ${got.playlists} playlists, ${got.liked} liked, ${got.plays} plays after ${System.currentTimeMillis() - t0} ms · link/Account.kt bring()")
                    if (got.failed) Bringing.Failed else Bringing.Done
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("account", "library not taken back: ${(e as? ServerError)?.let { "HTTP ${it.status} ${it.code}" } ?: e.javaClass.simpleName} · link/Account.kt bring()")
                Bringing.Failed
            }
            if (bringing != Bringing.Failed && me?.id == who.id) kept.edit().putLong("brought:${who.id}", System.currentTimeMillis()).putString("owner", who.id).apply()
        }
    }

    /** Emulator builds only: a made-up copy with the odd things real ones hold, taken in twice. */
    fun tryBring() {
        if (BuildConfig.TRY_SOUND.isEmpty()) return
        val day = 86_400_000L
        val now = System.currentTimeMillis()
        val h = "http://10.0.2.2:8123/c"
        val names = listOf("Paper Lanterns" to "Mira Vale", "Low Tide Radio" to "The Harbour Kids", "Green Windows" to "Oto Lane", "Midnight Bakery" to "Suri Moon", "Stone & Signal" to "Kaito Fern", "Red Umbrella" to "Mira Vale", "Salt on the Map" to "Dune Choir", "Blue Kettle" to "Oto Lane", "A Longer Name For A Song That Does Not Fit" to "The Harbour Kids", "Ember Street" to "Suri Moon", "Fernwood" to "Kaito Fern", "Snow in July" to "Dune Choir")
        fun row(vararg x: Any?) = JSONArray().apply { x.forEach { put(it ?: JSONObject.NULL) } }
        fun id(i: Int) = "song%07d".format(i)
        fun each(r: IntRange, make: (Int) -> JSONArray) = JSONArray().apply { r.forEach { put(make(it)) } }
        val copy = JSONObject().put("v", 1).put("theme", JSONObject())
            .put("tracks", each(0..11) { row(id(it), names[it].first, names[it].second, null, 200 + it * 7, "$h/$it.jpg") })
            .put("playlists", each(0..5) { row("pl_$it", listOf("From the account", "Rainy desk", "Night drive", "Kitchen", "Focus", "Long walks")[it], 1, 1, now - it, if (it % 2 == 0) "$h/${it + 3}.jpg" else null, null) })
            .put("items", each(0..29) { row("pl_${it % 6}", id((it * 5) % 12), it, 1) }).put("liked", each(0..4) { row(id(it * 2), now - it) })
            .put("saved", JSONArray().put(row("artist", "UCx", "Mira Vale", "", "$h/2.jpg", 3)).put(row("album", "MPREb_x", "Harbour Lights", "The Harbour Kids", "$h/5.jpg", 2)))
            .put("history", each(0..199) { row(id((it * it + it / 7) % 12), now - it * day / 3 - (it % 9) * 1_700_000L, "search", id(it % 12), names[it % 12].first, null, 150 + it % 60) })
        scope.launch {
            repeat(2) { AppLog.add("account", "made-up library: ${Library.bring(copy)}, ${Library.entries("pl_0").size} songs in the list, ${Library.liked.size} liked, ${Library.saved.size} kept, days ${Library.days} · link/Account.kt tryBring()") }
        }
    }

    private var collectionOf: String? = null

    /** My Collection as ZYX Lab keeps it in the account's copy (src/data/collection.ts), read once each time the app runs. */
    suspend fun readCollection() {
        val who = me ?: return
        if (collectionOf == who.id) return
        try {
            val key = token()
            val list = withContext(Dispatchers.IO) { JSONArray(Server.ask("library_backups?user_id=eq.${who.id}&select=collection:data->collection", null, key)).optJSONObject(0)?.optJSONArray("collection") }
            if (me?.id != who.id) return
            collectionOf = who.id
            if (list != null) Places.take(list)
        } catch (e: IOException) {
            AppLog.add("account", "collection not read: ${e.message?.take(60)} · link/Account.kt readCollection()")
        } catch (e: JSONException) {
            AppLog.add("account", "collection not understood · link/Account.kt readCollection()")
        }
    }

    private fun copyOf(id: String, key: String): JSONObject? {
        JSONArray(Server.ask("library_backups?user_id=eq.$id&select=data", null, key)).optJSONObject(0)?.optJSONObject("data")?.let { return it }
        // no copy yet: at least the playlists the account shares
        val rows = JSONArray(Server.ask("shared_playlists?user_id=eq.$id&select=local_id,title,description,cover_url,tracks,updated_at&limit=200", null, key))
        if (rows.length() == 0) return null
        val tracks = JSONArray()
        val playlists = JSONArray()
        val items = JSONArray()
        val now = System.currentTimeMillis()
        for (i in 0 until rows.length()) {
            val r = rows.getJSONObject(i)
            val list = r.getString("local_id")
            playlists.put(JSONArray().put(list).put(r.optString("title")).put(1).put(now - i).put(now - i).put(r.opt("cover_url")).put(r.opt("description")))
            val songs = r.optJSONArray("tracks") ?: continue
            for (k in 0 until songs.length()) {
                val s = songs.optJSONObject(k) ?: continue
                if (s.isNull("id")) continue
                tracks.put(JSONArray().put(s.getString("id")).put(s.optString("title")).put(s.optString("artist")).put(s.opt("album")).put(s.optDouble("duration", 0.0)).put(s.opt("thumb")))
                items.put(JSONArray().put(list).put(s.getString("id")).put(k).put(now))
            }
        }
        return JSONObject().put("tracks", tracks).put("playlists", playlists).put("items", items)
    }

    /** Whether this account has answered the first-run questions somewhere (ZYX Lab, src/data/about.ts); its country comes along. */
    suspend fun aboutKnown(): Boolean = runCatching {
        withContext(Dispatchers.IO) {
            val row = org.json.JSONTokener(Server.ask("rpc/my_about", "{}", token())).nextValue() as? JSONObject ?: return@withContext null
            row
        }?.also { row -> row.optString("country").takeIf { it.length == 2 }?.let(com.henrywizzrd.zyx.android.ui.Kept::chooseCountry) } != null
    }.getOrDefault(false)

    /** Sends the answers to the signed-in account; a guest's stay on the phone. */
    fun tellAbout(country: String, age: String?, job: String?) {
        if (me == null) return
        scope.launch(Dispatchers.IO) {
            runCatching { Server.ask("rpc/set_about", JSONObject().put("p_country", country).put("p_age_group", age ?: JSONObject.NULL).put("p_occupation", job ?: JSONObject.NULL).put("p_language", com.henrywizzrd.zyx.android.ui.say("vi", "en")).toString(), token()) }
                .onFailure { AppLog.add("error", "first-run answers not sent: ${it.message?.take(120)} · link/Account.kt tellAbout()") }
        }
    }
}

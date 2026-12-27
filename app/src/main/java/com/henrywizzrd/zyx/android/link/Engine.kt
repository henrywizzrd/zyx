package com.henrywizzrd.zyx.android.link

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import com.dokar.quickjs.ModuleContent
import com.dokar.quickjs.ModuleImportType
import com.dokar.quickjs.QuickJs
import com.dokar.quickjs.binding.define
import com.dokar.quickjs.moduleLoader
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

class LinkError(message: String, val unavailable: Boolean) : IOException(message)

/**
 * Runs ZYX Lab's own YouTube Music code (js/src) in QuickJS, on a thread of its own: nothing here can hold up the screen.
 * js/src/main.js never ends; it takes one call after another from [calls] and answers through "done".
 */
object Engine {
    // the parser of the link code goes deep: a normal thread's stack is too small
    private val thread = Executors.newSingleThreadExecutor { Thread(null, it, "zyx-js", 16L * 1024 * 1024) }.asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + thread)
    private val calls = Channel<String>(Channel.UNLIMITED)
    private val waiting = ConcurrentHashMap<String, CompletableDeferred<String>>()
    private val sleepers = ConcurrentHashMap<Long, CompletableDeferred<Unit>>()
    private val requests = ConcurrentHashMap<Long, HttpURLConnection>()
    private val ids = AtomicLong()
    private lateinit var context: Context
    private lateinit var kept: SharedPreferences
    private lateinit var players: File

    fun start(app: Context) {
        context = app
        kept = app.getSharedPreferences("engine", Context.MODE_PRIVATE)
        players = File(app.cacheDir, "youtubei").apply { mkdirs() }
        scope.launch {
            while (true) {
                try {
                    run()
                    AppLog.add("js", "engine ended · link/Engine.kt start()")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    AppLog.add("js", "engine stopped: ${e.message?.take(400)} · link/Engine.kt start()")
                    compiledDir().deleteRecursively()
                }
                val lost = waiting.values.toList()
                waiting.clear()
                lost.forEach { it.completeExceptionally(IOException("The link engine stopped")) }
                delay(1500)
            }
        }
    }

    /** One call to js/src/main.js; the answer is JSON. */
    suspend fun call(name: String, vararg args: Any?): String {
        val id = ids.incrementAndGet().toString()
        val answer = CompletableDeferred<String>()
        waiting[id] = answer
        calls.trySend(JSONObject().put("id", id).put("name", name).put("args", JSONArray(args.toList())).toString())
        try {
            return answer.await()
        } finally {
            waiting.remove(id)
        }
    }

    suspend fun search(text: String, kind: String): Found = withContext(Dispatchers.Default) {
        val o = JSONObject(call("search", text, kind))
        Found(songsOf(o.optJSONArray("songs")), songsOf(o.optJSONArray("videos")), cardsOf(o.optJSONArray("albums")), cardsOf(o.optJSONArray("artists")), o.optJSONObject("top")?.let(::cardOf))
    }

    suspend fun suggest(text: String): Typing = withContext(Dispatchers.Default) {
        val o = JSONObject(call("suggest", text))
        val words = o.optJSONArray("queries")
        val items = o.optJSONArray("items")
        val songs = (0 until (items?.length() ?: 0)).mapNotNull { items?.optJSONObject(it)?.optJSONObject("song")?.let(::songOf) }
        Typing((0 until (words?.length() ?: 0)).mapNotNull { words?.optString(it) }, songs.distinctBy { it.id })
    }

    suspend fun upNext(id: String): List<Song> = withContext(Dispatchers.Default) { songsOf(JSONArray(call("upNext", id))) }

    suspend fun lyrics(song: Song, seconds: Int): Lyrics? = withContext(Dispatchers.Default) {
        val answer = call("lyrics", song.json(), seconds)
        if (answer == "null") return@withContext null
        val o = JSONObject(answer)
        val a = o.getJSONArray("lines")
        val lines = (0 until a.length()).map { i -> a.getJSONObject(i).let { Line(if (it.isNull("t")) null else (it.getDouble("t") * 1000).toLong(), it.optString("text")) } }
        Lyrics(o.optBoolean("synced"), lines, if (o.isNull("source")) null else o.optString("source"))
    }

    suspend fun audio(id: String): String = JSONObject(call("audio", id)).getString("url")

    /** Prepares the link decoder while nothing is asked yet, if a ready-made one exists. */
    fun warm() {
        scope.launch(Dispatchers.Default) {
            val t0 = System.currentTimeMillis()
            runCatching { call("warm") }
                .onSuccess { AppLog.add("js", "link decoder $it after ${System.currentTimeMillis() - t0} ms · link/Engine.kt warm()") }
                .onFailure { AppLog.add("js", "link decoder not ready: ${it.message?.take(200)} · link/Engine.kt warm()") }
        }
    }

    // compiled code is kept until the app is updated (the system empties this folder then)
    private fun compiledDir() = File(context.codeCacheDir, "js-1")

    private suspend fun run() {
        val t0 = System.currentTimeMillis()
        val dir = compiledDir().apply { mkdirs() }
        val loader = moduleLoader {
            load { name, type ->
                if (type != ModuleImportType.Js) return@load null
                val ready = File(dir, name)
                if (ready.exists()) ModuleContent.Bytecode(ready.readBytes())
                else ModuleContent.Source(context.assets.open("js/$name").bufferedReader().use { it.readText() })
            }
            onCompiled { name, bytecode ->
                // written beside and renamed: a half-written file is never read
                val part = File(dir, "$name.part")
                part.writeBytes(bytecode)
                part.renameTo(File(dir, name))
            }
        }
        val js = QuickJs.create(thread, loader)
        try {
            js.maxStackSize = 4L * 1024 * 1024
            js.define("__host") {
                function("log") { a -> AppLog.add(a[0].toString(), a[1].toString()); null }
                function("ready") { _ -> AppLog.add("js", "engine ready after ${System.currentTimeMillis() - t0} ms · link/Engine.kt run()"); null }
                function("zone") { _ -> TimeZone.getDefault().id }
                function("uuid") { _ -> UUID.randomUUID().toString() }
                function("get") { a -> kept.getString(a[0].toString(), null) }
                function("set") { a -> kept.edit().putString(a[0].toString(), a[1].toString()).apply(); null }
                function("fileHas") { a -> file(a[0]).exists() }
                function("fileGet") { a -> file(a[0]).takeIf { it.exists() }?.let { Base64.encodeToString(it.readBytes(), Base64.NO_WRAP) } }
                function("fileSet") { a ->
                    val f = file(a[0])
                    val text = a[1].toString()
                    if (text.isEmpty()) f.delete() else f.writeBytes(Base64.decode(text, Base64.NO_WRAP))
                    null
                }
                function("wake") { a -> sleepers.remove(long(a[0]))?.complete(Unit); null }
                function("cancel") { a -> requests.remove(long(a[0]))?.let { c -> scope.launch(Dispatchers.IO) { runCatching { c.disconnect() } } }; null }
                function("done") { a ->
                    val answer = waiting.remove(a[0].toString())
                    val body = a[2].toString()
                    if (a[1] == true) answer?.complete(body)
                    else {
                        val o = JSONObject(body)
                        answer?.completeExceptionally(LinkError(o.optString("message"), o.optBoolean("unavailable")))
                    }
                    null
                }
                asyncFunction("next") { _ -> calls.receive() }
                asyncFunction("sleep") { a ->
                    val id = long(a[0])
                    val gate = CompletableDeferred<Unit>()
                    sleepers[id] = gate
                    withTimeoutOrNull(long(a[1])) { gate.await() }
                    sleepers.remove(id)
                    null
                }
                asyncFunction("fetch") { a -> fetch(long(a[0]), JSONObject(a[1].toString())) }
            }
            js.evaluate<Any?>("import './main.js';", "entry.js", asModule = true)
        } finally {
            js.close()
        }
    }

    private fun long(v: Any?) = (v as Number).toLong()
    private fun file(key: Any?) = File(players, key.toString().replace(Regex("[^a-zA-Z0-9._-]"), "_"))

    /** Answers "head as JSON, new line, body". Text stays text; what the caller marked as binary comes as base64. */
    private suspend fun fetch(id: Long, ask: JSONObject): String = withContext(Dispatchers.IO) {
        try {
            val c = URL(ask.getString("url")).openConnection() as HttpURLConnection
            requests[id] = c
            c.connectTimeout = 15_000
            c.readTimeout = 20_000
            c.requestMethod = ask.getString("method")
            var binary = false
            val headers = ask.getJSONObject("headers")
            for (k in headers.keys()) when (k) {
                "x-zyx-binary" -> binary = true
                "accept-encoding", "content-length", "host" -> Unit // the system's own: it unpacks gzip by itself
                else -> c.setRequestProperty(k, headers.getString(k))
            }
            if (!ask.isNull("body") && c.requestMethod != "GET") {
                val body = ask.getString("body")
                val bytes = if (ask.optBoolean("binary")) Base64.decode(body, Base64.NO_WRAP) else body.toByteArray()
                c.doOutput = true
                c.setFixedLengthStreamingMode(bytes.size)
                c.outputStream.use { it.write(bytes) }
            }
            val status = c.responseCode
            val bytes = (if (status >= 400) c.errorStream else c.inputStream)?.use { it.readBytes() } ?: ByteArray(0)
            val back = JSONObject()
            for ((k, v) in c.headerFields) if (k != null) back.put(k.lowercase(), v.joinToString(", "))
            val head = JSONObject().put("status", status).put("url", c.url.toString()).put("headers", back).put("binary", binary)
            head.toString() + "\n" + if (binary) Base64.encodeToString(bytes, Base64.NO_WRAP) else String(bytes)
        } catch (e: IOException) {
            JSONObject().put("error", e.toString().take(200)).toString() + "\n"
        } finally {
            requests.remove(id)
        }
    }
}

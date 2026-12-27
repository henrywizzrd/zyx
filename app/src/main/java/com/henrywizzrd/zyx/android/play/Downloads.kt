package com.henrywizzrd.zyx.android.play

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.widget.Toast
import androidx.compose.runtime.mutableStateMapOf
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.henrywizzrd.zyx.android.MainActivity
import com.henrywizzrd.zyx.android.R
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Links
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.ui.say
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min

/**
 * Songs kept in the app's own folder to play without a network, as in ZYX Lab (src/data/downloads.ts). Fetched in
 * pieces, two songs at a time: YouTube refuses a request for a whole file. Called from the main thread.
 */
object Downloads {
    private const val PIECE = 1_500_000L
    private const val AT_ONCE = 2

    private class Refused(val code: Int) : IOException("HTTP $code")

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var app: Context
    private lateinit var dir: File
    private val files = mutableStateMapOf<String, String>()
    private val parts = mutableStateMapOf<String, Float>() // songs asked for: 0 while they wait
    private val covers: MutableSet<String> = ConcurrentHashMap.newKeySet()
    private val waiting = ArrayDeque<Song>()
    private val running = HashMap<String, Job>()
    private var done = 0
    internal var watch: (() -> Unit)? = null

    fun open(context: Context) {
        app = context
        dir = File(context.filesDir, "downloads")
        scope.launch {
            files.putAll(Library.files())
            withContext(Dispatchers.IO) {
                dir.mkdirs()
                dir.listFiles()?.forEach { if (it.name.endsWith(".part")) it.delete() else if (it.name.startsWith("c_")) covers.add(it.name) }
            }
        }
    }

    fun has(id: String) = files.containsKey(id)

    /** 0 to 1 while a song is on its way, null otherwise. */
    fun part(id: String): Float? = parts[id]

    /** Any thread. */
    fun file(id: String): File? = files[id]?.let { File(dir, it) }?.takeIf { it.exists() }

    val busy get() = parts.isNotEmpty()
    internal val left get() = parts.size
    internal val total get() = parts.size + done

    fun add(songs: List<Song>) {
        val more = songs.filter { !has(it.id) && it.id !in parts }.distinctBy { it.id }
        if (more.isEmpty()) return
        if (!busy) done = 0
        for (s in more) {
            parts[s.id] = 0f
            waiting.addLast(s)
        }
        AppLog.add("music", "download: ${more.size} songs asked for · play/Downloads.kt add()")
        // the system lets an app work on after it is left only with a notification
        runCatching { app.startForegroundService(Intent(app, DownloadService::class.java)) }
            .onFailure { AppLog.add("music", "downloading without a notification: ${it.message?.take(120)} · play/Downloads.kt") }
        go()
    }

    fun stop(ids: Collection<String>) {
        val out = ids.toSet()
        waiting.removeAll { it.id in out }
        for (id in out) {
            running.remove(id)?.cancel()
            parts.remove(id)
        }
        go()
    }

    fun remove(ids: Collection<String>) {
        val gone = ids.filter { has(it) }
        if (gone.isEmpty()) return
        val names = gone.mapNotNull { files.remove(it) }
        Library.forgetFiles(gone)
        scope.launch(Dispatchers.IO) { names.forEach { File(dir, it).delete() } }
        AppLog.add("music", "downloads removed: ${gone.size} · play/Downloads.kt remove()")
    }

    private fun go() {
        while (running.size < AT_ONCE) {
            val song = waiting.removeFirstOrNull() ?: break
            running[song.id] = scope.launch { one(song) }
        }
        watch?.invoke()
    }

    private suspend fun one(song: Song) {
        val t0 = System.currentTimeMillis()
        try {
            val name = song.id.replace(Regex("[^a-zA-Z0-9_-]"), "_") + ".mp4"
            val bytes = try {
                fetch(song.id, name)
            } catch (e: Refused) {
                Links.forget(song.id) // the link ran out: once more, with a new one
                fetch(song.id, name)
            }
            files[song.id] = name
            Library.keepFile(song, name)
            done++
            AppLog.add("music", "downloaded ${song.id}, ${bytes / 1000} KB in ${System.currentTimeMillis() - t0} ms · play/Downloads.kt")
            song.thumb?.let { scope.launch { keepCover(it) } }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.add("error", "download of ${song.id} failed: ${e.message?.take(200)} · play/Downloads.kt")
            Toast.makeText(app, say("Không tải được \"${song.title}\"", "Couldn't download \"${song.title}\""), Toast.LENGTH_SHORT).show()
        }
        // not reached when stopped: stop() has cleared this song already
        running.remove(song.id)
        parts.remove(song.id)
        go()
    }

    private suspend fun fetch(id: String, name: String): Long {
        val url = Links.get(id)
        return withContext(Dispatchers.IO) {
            val part = File(dir.apply { mkdirs() }, "$name.part")
            try {
                var at = 0L
                var all = Long.MAX_VALUE
                var told = 0f
                FileOutputStream(part).use { out ->
                    while (at < all) {
                        val (bytes, size) = piece(url, at, min(at + PIECE, all) - 1)
                        ensureActive()
                        if (bytes.isEmpty()) break
                        out.write(bytes)
                        at += bytes.size
                        all = size ?: at
                        val now = at.toFloat() / all
                        if (now - told > 0.04f) {
                            told = now
                            withContext(Dispatchers.Main) { if (id in parts) parts[id] = now }
                        }
                    }
                }
                if (at == 0L || (all != Long.MAX_VALUE && at < all)) throw IOException("the file ended early, $at of $all")
                val to = File(dir, name)
                to.delete()
                if (!part.renameTo(to)) throw IOException("the file could not be put in place")
                at
            } finally {
                part.delete()
            }
        }
    }

    /** One piece and the size of the whole file. A bad connection is tried again; a refusal is not. */
    private suspend fun piece(url: String, from: Long, to: Long): Pair<ByteArray, Long?> {
        var last: IOException? = null
        repeat(4) { turn ->
            if (turn > 0) delay(800L * turn)
            val c = URL(url).openConnection() as HttpURLConnection
            try {
                c.connectTimeout = 15_000
                c.readTimeout = 20_000
                c.setRequestProperty("Range", "bytes=$from-$to")
                when (val code = c.responseCode) {
                    206 -> return c.inputStream.use { it.readBytes() } to c.getHeaderField("Content-Range")?.substringAfterLast('/')?.toLongOrNull()
                    200 -> return c.inputStream.use { it.readBytes() } to null // the whole file at once
                    403, 410 -> throw Refused(code)
                    else -> last = IOException("HTTP $code")
                }
            } catch (e: Refused) {
                throw e
            } catch (e: IOException) {
                last = e
            } finally {
                c.disconnect()
            }
        }
        throw last ?: IOException("no answer")
    }

    // ---- covers of downloaded songs, for when there is no network

    private val SIZE = Regex("=(w\\d+-h\\d+|s\\d+).*$")
    private fun nameOf(url: String) = SIZE.replace(url, "").let { "c_${it.hashCode().toUInt().toString(36)}_${it.length}.jpg" }

    /** What to load for a picture: its address, or the file beside the song while offline. */
    fun picture(url: String, px: Int): Any {
        if (!Net.online) nameOf(url).let { if (it in covers) return File(dir, it) }
        return com.henrywizzrd.zyx.android.link.picture(url, px)
    }

    private suspend fun keepCover(url: String) = withContext(Dispatchers.IO) {
        val name = nameOf(url)
        if (name in covers) return@withContext
        val part = File(dir, "$name.part")
        runCatching {
            val c = URL(com.henrywizzrd.zyx.android.link.picture(url, 1000)).openConnection() as HttpURLConnection
            c.connectTimeout = 15_000
            c.readTimeout = 15_000
            c.inputStream.use { from -> part.outputStream().use { from.copyTo(it) } }
            if (part.length() > 500 && part.renameTo(File(dir, name))) covers.add(name)
        }.onFailure { AppLog.add("music", "cover not kept: ${it.message?.take(120)} · play/Downloads.kt") }
        part.delete()
        Unit
    }
}

/** Keeps the app awake while songs are on their way, and shows how many are left. */
class DownloadService : Service() {
    private var shown = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel(CHANNEL, say("Tải nhạc", "Downloads"), NotificationManager.IMPORTANCE_LOW))
        Downloads.watch = ::show
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // always first: the system stops an app that asks for this and does not show it
        runCatching { ServiceCompat.startForeground(this, ID, note(), if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC else 0) }
            .onFailure { AppLog.add("error", "download notification: ${it.message?.take(200)} · play/Downloads.kt") }
        shown = true
        show()
        return START_NOT_STICKY
    }

    private fun show() {
        if (!shown) return
        if (Downloads.busy) getSystemService(NotificationManager::class.java).notify(ID, note())
        else {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun note(): Notification {
        val open = PendingIntent.getActivity(this, 1, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val total = Downloads.total
        val at = total - Downloads.left
        return NotificationCompat.Builder(this, CHANNEL).setSmallIcon(R.drawable.ic_download).setContentTitle(say("Đang tải nhạc", "Downloading songs"))
            .setContentText("$at / $total").setProgress(total, at, false).setOngoing(true).setSilent(true).setContentIntent(open).build()
    }

    // Android allows six hours a day of this
    override fun onTimeout(startId: Int, fgsType: Int) = stopSelf()

    override fun onDestroy() {
        Downloads.watch = null
        super.onDestroy()
    }

    private companion object {
        const val CHANNEL = "downloads"
        const val ID = 2107
    }
}

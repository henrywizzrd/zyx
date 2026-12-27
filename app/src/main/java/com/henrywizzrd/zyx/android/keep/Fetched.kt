package com.henrywizzrd.zyx.android.keep

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Something a page shows that comes from the network: first what the phone kept of it, then the new one. The work goes
 * on when the page is left, so coming back finds it there.
 */
class Fetched<T : Any>(private val key: String, private val freshMs: Long, private val read: (String) -> T, private val good: (T) -> Boolean = { true }, private val ask: suspend () -> String) {
    var value by mutableStateOf<T?>(null); private set
    var failed by mutableStateOf(false); private set
    private var at = 0L
    private var job: Job? = null

    fun load(again: Boolean = false) {
        if (job?.isActive == true || (!again && value != null && System.currentTimeMillis() - at < freshMs)) return
        failed = false
        job = scope.launch {
            val file = File(dir, key.hashCode().toUInt().toString(36) + "_" + key.length)
            if (value == null) withContext(Dispatchers.IO) { runCatching { if (file.exists()) file.lastModified() to read(file.readText()) else null }.getOrNull() }?.let { (time, kept) ->
                at = time
                value = kept
            }
            if (!again && value != null && System.currentTimeMillis() - at < freshMs) return@launch
            try {
                val got = withContext(Dispatchers.IO) {
                    val text = ask()
                    val out = read(text)
                    if (good(out)) runCatching { File(dir, "${file.name}.part").let { it.writeText(text); it.renameTo(file) } }
                    out
                }
                if (good(got) || value == null) value = got
                at = System.currentTimeMillis()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failed = value == null
                AppLog.add("home", "$key not fetched: ${e.message?.take(160)} · keep/Fetched.kt")
            }
        }
    }

    /** The answer itself, for work that needs it at once; not kept. */
    suspend fun now(): T = read(ask())

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        private lateinit var dir: File

        /** Kept in the cache folder: the system may empty it when the phone is full. */
        fun open(context: Context) {
            dir = File(context.cacheDir, "pages").apply { mkdirs() }
            scope.launch(Dispatchers.IO) {
                val old = System.currentTimeMillis() - 14L * 86_400_000
                dir.listFiles()?.forEach { if (it.lastModified() < old) it.delete() }
            }
        }
    }
}

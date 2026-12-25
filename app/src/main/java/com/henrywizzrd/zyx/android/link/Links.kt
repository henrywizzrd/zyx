package com.henrywizzrd.zyx.android.link

import android.net.Uri
import com.henrywizzrd.zyx.android.BuildConfig
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async

/** Stream links by song, kept in memory until shortly before YouTube lets them run out. */
object Links {
    private class Link(val url: String, val until: Long)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val have = object : LinkedHashMap<String, Link>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Link>) = size > 60
    }
    private val asked = HashMap<String, Deferred<String>>()

    suspend fun get(id: String): String = ask(id).await()

    /** Fetches a link before it is needed. */
    fun ahead(id: String) {
        ask(id)
    }

    fun forget(id: String) = synchronized(this) { have.remove(id); Unit }

    private fun ask(id: String): Deferred<String> = synchronized(this) {
        asked[id] ?: scope.async {
            try {
                val ready = synchronized(this@Links) { have[id]?.takeIf { it.until > System.currentTimeMillis() }?.url }
                ready ?: run {
                    val t0 = System.currentTimeMillis()
                    val url = BuildConfig.TRY_SOUND.ifEmpty { Engine.audio(id) }
                    val ends = Uri.parse(url).getQueryParameter("expire")?.toLongOrNull()?.times(1000) ?: (t0 + 3_600_000)
                    synchronized(this@Links) { have[id] = Link(url, ends - 600_000) }
                    AppLog.add("music", "link of $id after ${System.currentTimeMillis() - t0} ms · link/Links.kt")
                    url
                }
            } finally {
                synchronized(this@Links) { asked.remove(id) }
            }
        }.also { if (!it.isCompleted) asked[id] = it }
    }
}

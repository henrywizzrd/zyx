package com.henrywizzrd.zyx.android.link

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.BuildConfig
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * A newer build of this app on GitHub. Builds are numbered 0.1.<run>; the newest stands on one page that is replaced
 * each time. Until such a page is made there is simply nothing newer.
 */
object Update {
    private const val PAGE = "https://api.github.com/repos/henrywizzrd/zyx/releases/tags/android-native-latest"
    private const val FILES = "https://github.com/henrywizzrd/zyx/releases/download/"

    class Fresh(val name: String, val file: String)

    var fresh by mutableStateOf<Fresh?>(null); private set
    private var asked = 0L

    /** True when the question was answered. */
    suspend fun look(now: Boolean = false): Boolean {
        if (!now && System.currentTimeMillis() - asked < 6 * 3_600_000L) return true
        asked = System.currentTimeMillis()
        return try {
            fresh = withContext(Dispatchers.IO) { ask() }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.add("app", "no answer about a new build: ${e.message?.take(160)} · link/Update.kt")
            false
        }
    }

    private fun ask(): Fresh? {
        val c = URL(PAGE).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 12_000
            c.readTimeout = 12_000
            if (c.responseCode == 404) return null
            if (c.responseCode != 200) throw IOException("HTTP ${c.responseCode}")
            val assets = JSONObject(c.inputStream.bufferedReader().use { it.readText() }).getJSONArray("assets")
            // zyx-android-0.1.<run>-<abi>.apk
            val abi = Build.SUPPORTED_ABIS.firstOrNull { it == "arm64-v8a" || it == "armeabi-v7a" } ?: return null
            for (i in 0 until assets.length()) {
                val o = assets.getJSONObject(i)
                val run = Regex("zyx-android-0\\.1\\.(\\d+)-(.+)\\.apk").matchEntire(o.getString("name")) ?: continue
                val file = o.getString("browser_download_url")
                if (run.groupValues[2] == abi && run.groupValues[1].toInt() > BuildConfig.VERSION_CODE && file.startsWith(FILES)) return Fresh("0.1.${run.groupValues[1]}", file)
            }
            return null
        } finally {
            c.disconnect()
        }
    }

    /** The browser fetches the file; Android then asks whether to install it. */
    fun open(context: Context, to: Fresh) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(to.file)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { AppLog.add("error", "no browser: ${it.message?.take(120)} · link/Update.kt") }
    }
}

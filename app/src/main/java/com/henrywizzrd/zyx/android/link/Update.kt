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
import java.security.MessageDigest
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.pm.PackageInstaller
import android.provider.Settings

/**
 * A newer build of this app on GitHub. Builds are numbered 0.1.<run>; the newest stands on one page that is replaced
 * each time. Until such a page is made there is simply nothing newer.
 *
 * It is fetched while the app is used and put in place when the app is left and no music plays, so the next opening is
 * the new build. Android 12 and later let an app renew itself without a question once "Install unknown apps" is on for
 * it; before that, and on older phones, the phone asks once per build. The system refuses a file signed by anyone else.
 */
object Update {
    private const val PAGE = "https://api.github.com/repos/henrywizzrd/zyx/releases/tags/android-native-latest"
    private const val FILES = "https://github.com/henrywizzrd/zyx/releases/download/"

    class Fresh(val name: String, val file: String, val size: Long, val sum: String?)

    var fresh by mutableStateOf<Fresh?>(null); private set
    private var asked = 0L

    /** True when the question was answered. */
    suspend fun look(now: Boolean = false): Boolean {
        if (com.henrywizzrd.zyx.android.BuildConfig.ASIDE) return true
        if (!now && System.currentTimeMillis() - asked < 30 * 60_000L) return true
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
                if (run.groupValues[2] == abi && run.groupValues[1].toInt() > BuildConfig.VERSION_CODE && file.startsWith(FILES)) return Fresh("0.1.${run.groupValues[1]}", file, o.optLong("size"), o.optString("digest").removePrefix("sha256:").takeIf { it.length == 64 })
            }
            return null
        } finally {
            c.disconnect()
        }
    }

    // ---- fetching and putting in place

    enum class Stage { None, Fetching, Ready, Installing }

    var stage by mutableStateOf(Stage.None); private set
    private var ready: File? = null
    private val one = Mutex()

    /** The phone lets this app renew itself (Settings › Install unknown apps). */
    fun allowed(context: Context) = context.packageManager.canRequestPackageInstalls()

    fun askLeave(context: Context) {
        runCatching { context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { AppLog.add("error", "no settings page for installs: ${it.message?.take(120)} · link/Update.kt") }
    }

    /** Fetches the new build into the cache; true once it lies there whole. */
    suspend fun fetch(context: Context): Boolean = one.withLock {
        val to = fresh ?: return false
        if (ready?.name == "update-${to.name}.apk") return true
        stage = Stage.Fetching
        try {
            ready = withContext(Dispatchers.IO) {
                val file = File(context.cacheDir, "update-${to.name}.apk")
                context.cacheDir.listFiles { f -> f.name.startsWith("update-") && f.name != file.name }?.forEach { it.delete() }
                if (!whole(file, to)) {
                    val c = URL(to.file).openConnection() as HttpURLConnection
                    try {
                        c.connectTimeout = 12_000
                        c.readTimeout = 25_000
                        if (c.responseCode != 200) throw IOException("HTTP ${c.responseCode}")
                        c.inputStream.use { from -> file.outputStream().use { from.copyTo(it) } }
                    } finally {
                        c.disconnect()
                    }
                    if (!whole(file, to)) {
                        file.delete()
                        throw IOException("the file is not whole")
                    }
                }
                file
            }
            stage = Stage.Ready
            AppLog.add("app", "new build ${to.name} is fetched, it goes in when the app is left · link/Update.kt")
            true
        } catch (e: CancellationException) {
            stage = Stage.None
            throw e
        } catch (e: IOException) {
            stage = Stage.None
            AppLog.add("app", "new build not fetched: ${e.message?.take(160)} · link/Update.kt")
            false
        }
    }

    private fun whole(file: File, to: Fresh): Boolean {
        if (!file.exists() || to.size > 0 && file.length() != to.size) return false
        val sum = to.sum ?: return true
        val sha = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { from ->
            val part = ByteArray(64 * 1024)
            while (true) { val n = from.read(part); if (n < 0) break; sha.update(part, 0, n) }
        }
        return sha.digest().joinToString("") { "%02x".format(it) } == sum
    }

    /** Hands the fetched file to the system. [seen]: the listener is looking, so the phone's own question may be shown. */
    suspend fun install(context: Context, seen: Boolean) = one.withLock {
        val file = ready ?: return@withLock
        if (!seen && (Build.VERSION.SDK_INT < 31 || !allowed(context))) return@withLock // the phone would ask, and nobody is there to answer
        stage = Stage.Installing
        try {
            withContext(Dispatchers.IO) {
                val installer = context.packageManager.packageInstaller
                val about = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
                about.setAppPackageName(context.packageName)
                about.setSize(file.length())
                if (Build.VERSION.SDK_INT >= 31) about.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
                val id = installer.createSession(about)
                installer.openSession(id).use { session ->
                    session.openWrite("zyx", 0, file.length()).use { out ->
                        file.inputStream().use { it.copyTo(out) }
                        session.fsync(out)
                    }
                    val back = Intent(context, UpdateAnswer::class.java).putExtra("seen", seen)
                    session.commit(PendingIntent.getBroadcast(context, id, back, PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0).intentSender)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            stage = Stage.Ready
            AppLog.add("error", "new build not handed over: ${e.message?.take(160)} · link/Update.kt install()")
        }
    }

    internal fun answered(status: Int, words: String?) {
        if (status == PackageInstaller.STATUS_SUCCESS) return
        stage = if (ready != null) Stage.Ready else Stage.None
        AppLog.add("app", "new build not put in: $status ${words?.take(160)} · link/Update.kt")
    }
}

/** What the system says about a new build: put in, refused, or it wants to ask first. */
class UpdateAnswer : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            @Suppress("DEPRECATION") val ask = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
            if (ask != null && intent.getBooleanExtra("seen", false)) runCatching { context.startActivity(ask.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            Update.answered(status, "the phone wants to ask first")
        } else Update.answered(status, intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE))
    }
}

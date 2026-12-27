package com.henrywizzrd.zyx.android.log

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.henrywizzrd.zyx.android.BuildConfig
import com.henrywizzrd.zyx.android.link.Server
import com.henrywizzrd.zyx.android.ui.Kept
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Tells the developer how the app is doing, as ZYX Lab does (src/data/deviceReport.ts, src/data/logShare.ts) and through
 * the same doors on the server: counts per day, and the log of a day with a crash or a freeze, or one that was asked for.
 */
object Report {
    private const val EVERY = 30 * 60_000L
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val one = Mutex()
    private lateinit var store: SharedPreferences
    private var last = 0L

    fun open(context: Context) {
        store = context.getSharedPreferences("report", Context.MODE_PRIVATE)
        scope.launch {
            before(context)
            delay(20_000) // not while the app is starting
            send(true)
        }
    }

    /** When the app is left. */
    fun later() {
        scope.launch { send(false) }
    }

    private val id: String
        get() = store.getString("id", null) ?: "${System.currentTimeMillis().toString(36)}-${(1..8).map { "abcdefghijklmnopqrstuvwxyz0123456789".random() }.joinToString("")}".also { store.edit().putString("id", it).apply() }

    private val model = "${Build.MANUFACTURER} ${Build.MODEL}"

    /** Why the app ended last time, in the system's own words. */
    private fun before(context: Context) {
        if (Build.VERSION.SDK_INT < 30) return
        runCatching {
            val seen = store.getLong("exit", 0L)
            val all = context.getSystemService(ActivityManager::class.java).getHistoricalProcessExitReasons(null, 0, 8)
            for (x in all.filter { it.timestamp > seen }.sortedBy { it.timestamp }) {
                val (tag, why) = when (x.reason) {
                    ApplicationExitInfo.REASON_CRASH_NATIVE -> "crash" to "a native crash"
                    ApplicationExitInfo.REASON_ANR -> "crash" to "not answering"
                    ApplicationExitInfo.REASON_CRASH -> "exit" to "a crash, logged above"
                    ApplicationExitInfo.REASON_LOW_MEMORY -> "exit" to "the phone ran out of memory"
                    ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "exit" to "the system: too much work in the background"
                    ApplicationExitInfo.REASON_USER_REQUESTED -> "exit" to "the listener"
                    else -> "exit" to "reason ${x.reason}"
                }
                AppLog.add(tag, "last run ended at ${java.util.Date(x.timestamp)}: $why. ${x.description.orEmpty().take(300)} Memory ${x.pss / 1024} MB, importance ${x.importance} · log/Report.kt before()")
            }
            all.maxOfOrNull { it.timestamp }?.let { store.edit().putLong("exit", it).apply() }
        }
    }

    private fun head(day: String) = "ZYX log · $day\nDevice: $model · android ${Build.VERSION.SDK_INT} · ZYX Android ${BuildConfig.VERSION_NAME} · update ${BuildConfig.COMMIT}\n\n"

    private val hide = listOf(
        Regex("(https?://[^\\s?]*googlevideo\\.com[^\\s?]*)\\?\\S*") to "$1?…",
        Regex("([?&](?:ip|ipbits|sig|signature|lsig|key|token|pot)=)[^&\\s]*", RegexOption.IGNORE_CASE) to "$1•",
        Regex("\\b\\d{1,3}(?:\\.\\d{1,3}){3}\\b") to "•.•.•.•",
        Regex("\\b(?:[0-9a-f]{1,4}:){4,7}[0-9a-f]{1,4}\\b", RegexOption.IGNORE_CASE) to "•:•:•",
    )

    /** One day's log, without addresses of the listener or keys of a stream. */
    fun text(day: String): String = hide.fold(head(day) + AppLog.day(day)) { t, (what, with) -> what.replace(t, with) }

    private val START = Regex("\\[app] first picture after (\\d+) ms")

    private fun count(day: String): JSONObject {
        val lines = AppLog.day(day).lines()
        fun of(tag: String) = lines.count { " [$tag] " in it }
        val starts = lines.mapNotNull { START.find(it)?.groupValues?.get(1)?.toInt() }.sorted()
        return JSONObject().put("day", day).put("sessions", lines.count { "[app] ZYX Android " in it }).put("crashes", of("crash")).put("errors", of("error"))
            .put("freezes", of("freeze")).put("janks", of("frames")).put("memory_warnings", 0)
            .put("startup_ms", starts.getOrNull(starts.size / 2) ?: JSONObject.NULL).put("peak_js_mb", JSONObject.NULL).put("log_lines", lines.size - 1)
    }

    private suspend fun send(now: Boolean) {
        if (BuildConfig.TRY_SOUND.isNotEmpty() || !Kept.report || (!now && System.currentTimeMillis() - last < EVERY) || !one.tryLock()) return
        try {
            last = System.currentTimeMillis()
            val days = AppLog.days().take(7).map(::count).filter { store.getInt("sent:${it.getString("day")}", -1) != it.getInt("log_lines") }
            val p = JSONObject().put("device_id", id).put("model", model).put("os", "android ${Build.VERSION.SDK_INT}").put("app_version", BuildConfig.VERSION_NAME)
                .put("channel", "android-native").put("update_id", BuildConfig.COMMIT).put("days", JSONArray(days))
            val asked = JSONArray(Server.ask("rpc/report_device", JSONObject().put("p", p).toString()).ifBlank { "[]" })
            val edit = store.edit()
            for (d in days) edit.putInt("sent:${d.getString("day")}", d.getInt("log_lines"))
            edit.apply()
            for (d in days) if (d.getInt("crashes") > 0 || d.getInt("freezes") > 0) up("upload_problem_log", d.getString("day"))
            for (i in 0 until asked.length()) up("upload_device_log", asked.getString(i))
        } catch (e: Exception) {
            last = System.currentTimeMillis() - EVERY + 5 * 60_000 // again in five minutes
            AppLog.add("report", "not sent: ${e.message?.take(200)} · log/Report.kt send()")
        } finally {
            one.unlock()
        }
    }

    private fun up(door: String, day: String) {
        Server.ask("rpc/$door", JSONObject().put("p_device", id).put("p_day", day).put("p_content", text(day)).toString())
    }

    enum class Sent { Yes, TooMany, No }

    /** Mails today's log, and yesterday's when today has just begun, to the developer. */
    suspend fun mail(): Sent = withContext(Dispatchers.IO) {
        try {
            val day = AppLog.days().firstOrNull() ?: return@withContext Sent.No
            val n = count(day)
            val more = if (n.getInt("log_lines") < 300) AppLog.days().getOrNull(1)?.let { "\n\n" + text(it) }.orEmpty() else ""
            Server.function(
                "send-log",
                JSONObject().put("device_id", id).put("day", day).put("model", model).put("platform", "android native").put("os", "${Build.VERSION.SDK_INT}")
                    .put("app_version", BuildConfig.VERSION_NAME).put("update_id", BuildConfig.COMMIT).put("crashes", n.getInt("crashes")).put("errors", n.getInt("errors"))
                    .put("log", (text(day) + more).take(700_000)).toString(),
            )
            Sent.Yes
        } catch (e: Exception) {
            AppLog.add("report", "log not mailed: ${e.message?.take(200)} · log/Report.kt mail()")
            if ("429" in e.message.orEmpty()) Sent.TooMany else Sent.No
        }
    }
}

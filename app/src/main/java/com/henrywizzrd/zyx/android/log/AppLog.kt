package com.henrywizzrd.zyx.android.log

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * The log a listener can copy and send. English; every line ends with the place in the code it comes from.
 * One file per day, kept for a week, so what led to a crash is still there after it.
 */
object AppLog {
    private const val KEEP_DAYS = 7
    private const val MOST = 1_500_000L // bytes of one day
    private val writer = Executors.newSingleThreadExecutor { Thread(it, "zyx-log").apply { priority = Thread.MIN_PRIORITY } }
    private val clock = SimpleDateFormat("yyyy-MM-dd MM/dd HH:mm:ss.SSS", Locale.US)
    @Volatile private var dir: File? = null

    fun open(context: Context) {
        dir = File(context.filesDir, "logs").apply { mkdirs() }
        writer.execute { days().drop(KEEP_DAYS).forEach { File(dir, "$it.txt").delete() } }
        val before = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, e ->
            runCatching {
                add("crash", "${thread.name}: ${Log.getStackTraceString(e).take(6000)}")
                writer.submit {}.get(1500, TimeUnit.MILLISECONDS)
            }
            before?.uncaughtException(thread, e)
        }
    }

    fun add(tag: String, text: String) {
        Log.i("zyx", "[$tag] $text")
        val now = Date()
        writer.execute {
            val folder = dir ?: return@execute
            runCatching {
                val at = clock.format(now)
                val file = File(folder, "${at.take(10)}.txt")
                if (file.length() < MOST) file.appendText("${at.drop(11)} [$tag] $text\n")
            }
        }
    }

    /** The days there is a log of, newest first: "2026-12-27". */
    fun days(): List<String> = dir?.list().orEmpty().filter { it.endsWith(".txt") }.map { it.removeSuffix(".txt") }.sortedDescending()

    /** Off the main thread. */
    fun day(name: String): String = writer.submit<String> { File(dir, "$name.txt").takeIf { it.exists() }?.readText().orEmpty() }.get()
}

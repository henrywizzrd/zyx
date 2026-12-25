package com.henrywizzrd.zyx.android.log

import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The log a listener can copy and send. English; every line ends with the place in the code it comes from. */
object AppLog {
    private const val KEEP = 1500
    private val lines = ArrayDeque<String>()
    private val clock = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    fun add(tag: String, text: String) {
        Log.i("zyx", "[$tag] $text")
        synchronized(lines) {
            lines.addLast("${clock.format(Date())} [$tag] $text")
            while (lines.size > KEEP) lines.removeFirst()
        }
    }

    fun text(): String = synchronized(lines) { lines.joinToString("\n") }
}

package com.henrywizzrd.zyx.android.log

import android.app.Activity
import android.os.Handler
import android.os.HandlerThread
import android.view.FrameMetrics
import android.view.Window

/**
 * Counts frames that came too late, per place in the app, from the system's own frame times.
 * Used to compare this app with ZYX Lab on the same phone.
 */
class Stutter(private val activity: Activity) {
    private class Count {
        var frames = 0
        var late = 0
        var worst = 0L
    }

    private val thread = HandlerThread("zyx-frames").apply { start() }
    private val counts = LinkedHashMap<String, Count>()
    private var since = System.nanoTime()

    private val listener = Window.OnFrameMetricsAvailableListener { _, m, dropped ->
        if (m.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 1L) return@OnFrameMetricsAvailableListener
        val took = m.getMetric(FrameMetrics.TOTAL_DURATION)
        val budget = (1_000_000_000L / activity.window.decorView.display?.refreshRate.let { if (it == null || it < 30f) 60f else it }).toLong()
        val c = counts.getOrPut(place) { Count() }
        c.frames += 1 + dropped
        if (took > budget * 3 / 2) c.late++
        if (took > c.worst) c.worst = took
        val now = System.nanoTime()
        if (now - since > 10_000_000_000L) flush(now)
    }

    private fun flush(now: Long) {
        for ((name, c) in counts) {
            if (c.worst > 1_000_000_000L) AppLog.add("freeze", "$name: the screen stood still for ${c.worst / 1_000_000} ms · log/Stutter.kt")
            if (c.late > 0) AppLog.add("frames", "$name: ${c.late} of ${c.frames} frames late, worst ${c.worst / 1_000_000} ms · log/Stutter.kt")
            totalFrames += c.frames
            totalLate += c.late
        }
        counts.clear()
        since = now
    }

    fun start() = activity.window.addOnFrameMetricsAvailableListener(listener, Handler(thread.looper))

    fun stop() {
        runCatching { activity.window.removeOnFrameMetricsAvailableListener(listener) }
        Handler(thread.looper).post { flush(System.nanoTime()) }
    }

    companion object {
        /** Where the listener is right now: search, player, "player opening"... */
        @Volatile var place = "start"
        @Volatile var totalFrames = 0L
        @Volatile var totalLate = 0L
    }
}

package com.henrywizzrd.zyx.android

import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.log.Report
import com.henrywizzrd.zyx.android.log.Stutter
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.ui.Main

class MainActivity : ComponentActivity() {
    private val stutter by lazy { Stutter(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { Main() }
        if (first) window.decorView.post {
            first = false
            AppLog.add("app", "first picture after ${SystemClock.uptimeMillis() - Process.getStartUptimeMillis()} ms · MainActivity.kt")
        }
        window.decorView.postDelayed({ Engine.warm() }, 1500)
    }

    override fun onStart() {
        super.onStart()
        Now.connect(this)
        stutter.start()
    }

    override fun onStop() {
        stutter.stop()
        Now.keepPlace()
        Report.later()
        super.onStop()
    }

    private companion object {
        var first = true
    }
}

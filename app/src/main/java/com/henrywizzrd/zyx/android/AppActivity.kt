package com.henrywizzrd.zyx.android

import com.henrywizzrd.zyx.android.link.Update
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.log.Report
import com.henrywizzrd.zyx.android.log.Stutter
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.ui.Main
import com.henrywizzrd.zyx.android.ui.openLink
import com.henrywizzrd.zyx.android.ui.say
import com.henrywizzrd.zyx.android.ui.toast

class AppActivity : ComponentActivity() {
    private val stutter by lazy { Stutter(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { Main() }
        if (savedInstanceState == null) intent?.data?.let(::opened)
        if (first) window.decorView.post {
            first = false
            AppLog.add("app", "first picture after ${SystemClock.uptimeMillis() - Process.getStartUptimeMillis()} ms · AppActivity.kt")
        }
        window.decorView.postDelayed({ Engine.warm() }, 1500)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.data?.let(::opened)
    }

    /** A zyx:// link tapped somewhere, or the browser coming back from Google. */
    private fun opened(link: Uri) {
        if (BuildConfig.TRY_SOUND.isNotEmpty() && link.host == "try-page") return com.henrywizzrd.zyx.android.ui.Pages.open(com.henrywizzrd.zyx.android.ui.Place(link.lastPathSegment ?: "profile", link.getQueryParameter("id") ?: link.lastPathSegment.orEmpty()))
        if (BuildConfig.TRY_SOUND.isNotEmpty() && link.host == "try-account") { goodbye.launch { Account.signIn("tester", "tester") }; return }
        if (BuildConfig.TRY_SOUND.isNotEmpty() && link.host == "try-wrap") return com.henrywizzrd.zyx.android.ui.Wrap.open(androidx.compose.ui.geometry.Offset(390f, 300f))
        if (BuildConfig.TRY_SOUND.isNotEmpty() && link.host == "try-wear") return com.henrywizzrd.zyx.android.ui.Kept.tryOn(link.lastPathSegment.orEmpty(), link.getQueryParameter("dark") == "1", link.getQueryParameter("look"))
        if (link.scheme == "zyx-android" && link.host == "open") return
        if (link.scheme == "zyx-android" && link.host == "play") return Now.begin()
        if (BuildConfig.TRY_SOUND.isNotEmpty() && link.host == "try-first") return com.henrywizzrd.zyx.android.ui.Kept.askAgain()
        if (BuildConfig.TRY_SOUND.isNotEmpty() && link.host == "try-library") Account.tryBring()
        else if (link.scheme == "zyx-android") Account.back(link) else if (!openLink(link.toString())) toast(say("Link này chưa mở được ở đây", "This link can't be opened here yet"))
    }

    override fun onStart() {
        super.onStart()
        com.henrywizzrd.zyx.android.ui.Front.times++
        com.henrywizzrd.zyx.android.ui.Front.on = true
        going?.cancel()
        Now.connect(this)
        stutter.start()
    }

    override fun onStop() {
        com.henrywizzrd.zyx.android.ui.Front.on = false
        stutter.stop()
        Now.keepPlace()
        // a fetched build goes in now that nobody looks and nothing plays; coming back within three seconds calls it off
        going = goodbye.launch {
            delay(3000)
            if (!Now.playing) Update.install(applicationContext, false)
        }
        Report.later()
        com.henrywizzrd.zyx.android.ui.AppIcons.settle(applicationContext)
        com.henrywizzrd.zyx.android.widget.Widgets.refresh(applicationContext)
        super.onStop()
    }

    private companion object {
        var first = true
        var going: Job? = null
        val goodbye = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    }
}

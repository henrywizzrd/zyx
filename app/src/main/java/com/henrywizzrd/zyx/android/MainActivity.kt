package com.henrywizzrd.zyx.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.log.Stutter
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.ui.Main

class MainActivity : ComponentActivity() {
    private val stutter by lazy { Stutter(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        Now.connect(this)
        setContent { Main() }
        window.decorView.postDelayed({ Engine.warm() }, 1500)
    }

    override fun onStart() {
        super.onStart()
        stutter.start()
    }

    override fun onStop() {
        stutter.stop()
        super.onStop()
    }
}

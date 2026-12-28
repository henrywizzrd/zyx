package com.henrywizzrd.zyx.android.link

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.log.AppLog

/** Whether the phone has a network, told by the system. */
object Net {
    var online by mutableStateOf(true); private set

    fun open(context: Context) {
        val system = context.getSystemService(ConnectivityManager::class.java)
        online = system.activeNetwork != null || com.henrywizzrd.zyx.android.BuildConfig.TRY_SOUND.isNotEmpty()
        runCatching {
            system.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) = turn(true)
                override fun onLost(network: Network) = turn(false)
            })
        }.onFailure { AppLog.add("error", "network not watched: ${it.message} · link/Net.kt") }
    }

    private fun turn(on: Boolean) {
        if (online == on) return
        online = on
        AppLog.add("app", if (on) "online again · link/Net.kt" else "offline: only downloaded songs play · link/Net.kt")
    }
}

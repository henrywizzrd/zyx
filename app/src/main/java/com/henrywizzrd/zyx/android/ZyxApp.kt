package com.henrywizzrd.zyx.android

import android.app.Application
import android.os.Build
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import com.henrywizzrd.zyx.android.keep.Fetched
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.keep.Places
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.link.LyricEdits
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.log.Report
import com.henrywizzrd.zyx.android.play.Downloads
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.ui.Kept

class ZyxApp : Application(), SingletonImageLoader.Factory {
    override fun onCreate() {
        super.onCreate()
        AppLog.open(this)
        AppLog.add("app", "ZYX Android ${BuildConfig.VERSION_NAME} (${BuildConfig.COMMIT}) on ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} · ZyxApp.kt")
        Kept.open(this)
        com.henrywizzrd.zyx.android.ui.Swipe.open(this)
        Library.open(this)
        Places.open()
        Fetched.open(this)
        Net.open(this)
        Downloads.open(this)
        Fx.open(this)
        Engine.start(this)
        LyricEdits.open(this)
        Account.open(this)
        Report.open(this)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader = ImageLoader.Builder(context)
        .apply { if (BuildConfig.TRY_SOUND.isNotEmpty()) components { add(coil3.network.okhttp.OkHttpNetworkFetcherFactory(connectivityChecker = { coil3.network.ConnectivityChecker.ONLINE })) } } // the test phone never says it is online
        .memoryCache { MemoryCache.Builder().maxSizePercent(context, 0.2).build() }
        .diskCache { DiskCache.Builder().directory(cacheDir.resolve("pictures")).maxSizeBytes(120L * 1024 * 1024).build() }
        .build()
}

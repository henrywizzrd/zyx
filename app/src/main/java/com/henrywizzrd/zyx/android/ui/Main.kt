package com.henrywizzrd.zyx.android.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.BuildConfig
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.log.Stutter
import kotlinx.coroutines.delay

/** The open page, for the frame counter. */
object OpenPage {
    var name = "search"
}

@Composable
fun Main() {
    val c = if (isSystemInDarkTheme()) Dark else Light
    // this build has Search and the player; it opens on Search
    var tab by rememberSaveable { mutableStateOf(Tab.Search) }
    LaunchedEffect(tab) {
        OpenPage.name = tab.name.lowercase()
        if (!Sheet.up) Stutter.place = OpenPage.name
    }
    BackHandler(tab != Tab.Search) { tab = Tab.Search }
    CompositionLocalProvider(LocalColors provides c) {
        Box(Modifier.fillMaxSize().background(c.page)) {
            when (tab) {
                Tab.Search -> SearchPage()
                Tab.Settings -> TestPage()
                else -> Box(Modifier.fillMaxSize(), Alignment.Center) { Note(say("${nameOf(tab)} sẽ có ở bản sau", "${nameOf(tab)} comes in a later build")) }
            }
            Dock(tab) { tab = it }
            PlayerSheet()
        }
    }
}

/** What this trial build needs: which build it is, how smooth it ran, and the log to send. */
@Composable
private fun TestPage() {
    val c = LocalColors.current
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    var frames by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            val all = Stutter.totalFrames
            frames = if (all < 100) say("Dùng app một lúc rồi quay lại đây", "Use the app for a while, then come back")
            else say("%.1f%% khung hình trễ (%d trên %d)", "%.1f%% of frames late (%d of %d)").format(Stutter.totalLate * 100f / all, Stutter.totalLate, all)
            delay(2000)
        }
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp).padding(top = 14.dp), Arrangement.spacedBy(12.dp)) {
        Words(nameOf(Tab.Settings), 30.sp, weight = FontWeight.ExtraBold)
        Column(Modifier.fillMaxWidth().background(c.card, RoundedCornerShape(20.dp)).padding(16.dp), Arrangement.spacedBy(6.dp)) {
            Words("ZYX Android ${BuildConfig.VERSION_NAME}", 16.sp, weight = FontWeight.SemiBold)
            Words(BuildConfig.COMMIT, 13.5.sp, color = c.soft)
            Words(frames, 13.5.sp, color = c.soft, lines = 2)
        }
        Box(
            Modifier.fillMaxWidth().tap(null, 0.98f) {
                val board = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                board.setPrimaryClip(ClipData.newPlainText("ZYX log", AppLog.text().takeLast(200_000)))
                copied = true
            }.background(c.card, RoundedCornerShape(20.dp)).height(54.dp).padding(horizontal = 16.dp),
            Alignment.CenterStart,
        ) { Words(if (copied) say("Đã chép nhật ký", "Log copied") else say("Chép nhật ký để gửi", "Copy the log to send"), 16.sp, weight = FontWeight.SemiBold) }
    }
}

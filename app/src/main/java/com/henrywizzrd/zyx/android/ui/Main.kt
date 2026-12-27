package com.henrywizzrd.zyx.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Update
import com.henrywizzrd.zyx.android.log.Stutter
import kotlinx.coroutines.delay

/** The tab on screen; a page may ask for another one. */
object Tabs {
    var at by mutableStateOf(Tab.Home); private set
    fun go(to: Tab) {
        Pages.clear()
        DockState.small = false
        at = to
    }
}

/** The open page, for the frame counter. */
object OpenPage {
    var name = "home"
}

@Composable
fun Main() {
    val c = if (isSystemInDarkTheme()) Dark else Light
    val tab = Tabs.at
    LaunchedEffect(tab, Pages.stack.isEmpty()) {
        if (Pages.stack.isNotEmpty()) return@LaunchedEffect
        OpenPage.name = tab.name.lowercase()
        if (!Sheet.up) Stutter.place = OpenPage.name
    }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        delay(8000)
        Update.look()
        val fresh = Update.fresh ?: return@LaunchedEffect
        if (Popup.body == null) openConfirm(say("Có bản mới ${fresh.name}", "New build ${fresh.name}"), say("Trình duyệt sẽ tải file về, rồi máy hỏi cậu có cài không.", "Your browser downloads the file, then the phone asks whether to install it."), say("Để sau", "Later"), say("Tải bản mới", "Get it"), false) { Update.open(context, fresh) }
    }
    LaunchedEffect(Pages.turn) { if (Pages.turn > 0 && Sheet.up) Sheet.close() }
    // Google came back while the sign-in page was gone (the system had ended the app meanwhile)
    LaunchedEffect(Account.came) { if (Account.came != null && Pages.stack.none { it.kind == "signin" }) Pages.open(Place("signin")) }
    BackHandler(tab != Tab.Home) { Tabs.go(Tab.Home) }
    CompositionLocalProvider(LocalColors provides c) {
        Box(Modifier.fillMaxSize().background(c.page)) {
            // under a page that lies still, the tab keeps its place but is not drawn
            Box(Modifier.fillMaxSize().layout { content, limits ->
                val placed = content.measure(limits)
                layout(placed.width, placed.height) { if (!Pages.still) placed.place(0, 0) }
            }) {
                when (tab) {
                    Tab.Search -> SearchPage()
                    Tab.Settings -> SettingsPage()
                    Tab.Home -> HomePage()
                    Tab.Library -> LibraryPage()
                }
            }
            // the page scrolls away under the clock instead of running through it
            Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(c.page.copy(alpha = 0.92f)))
            PageHost(false)
            Dock(tab, Tabs::go)
            PageHost(true)
            PlayerSheet()
            PopupHost()
        }
    }
}

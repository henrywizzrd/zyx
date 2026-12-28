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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Feed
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

/** How often the app came to the front since it started. */
object Front {
    var times by mutableIntStateOf(0)
    var on by mutableStateOf(false)
}

/** The colours worn now, for what is opened outside the composition. */
object Worn {
    var now: Colors = Wear().colors(true)
}

/** The open page, for the frame counter. */
object OpenPage {
    var name = "home"
}

/** For whoever switched the ticks off. */
private object Still : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

@Composable
fun Main() {
    val phone = isSystemInDarkTheme()
    val c = remember(Kept.wear, phone) { Kept.wear.colors(phone).also { Worn.now = it } }
    val tab = Tabs.at
    LaunchedEffect(tab, Pages.stack.isEmpty()) {
        if (Pages.stack.isNotEmpty()) return@LaunchedEffect
        OpenPage.name = tab.name.lowercase()
        if (!Sheet.up) Stutter.place = OpenPage.name
    }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        delay(8000)
        while (true) {
            Update.look()
            if (Update.fresh != null && Update.fetch(context) && !Popup.up && !Kept.leaveAsked && !Update.allowed(context)) {
                Kept.askedLeave()
                openConfirm(
                    say("Tự cập nhật ZYX?", "Let ZYX renew itself?"),
                    say("Bật quyền cài ứng dụng cho ZYX một lần. Từ đó bản mới tự vào khi bạn thoát app.", "Turn on installing for ZYX once. From then on a new build goes in when you leave the app."),
                    say("Để sau", "Later"), say("Bật quyền", "Turn on"), false,
                ) { Update.askLeave(context) }
            }
            delay(31 * 60_000L)
        }
    }
    StreakWatch(Front.times)
    TurnWatch()
    LaunchedEffect(Account.me) { Feed.countNews() }
    LaunchedEffect(Pages.turn) { if (Pages.turn > 0 && Sheet.up) Sheet.close() }
    // Google came back while the sign-in page was gone (the system had ended the app meanwhile)
    LaunchedEffect(Account.came) { if (Account.came != null && Pages.stack.none { it.kind == "signin" }) Pages.open(Place("signin")) }
    BackHandler(tab != Tab.Home) { Tabs.go(Tab.Home) }
    val touch = LocalHapticFeedback.current
    CompositionLocalProvider(LocalColors provides c, LocalHapticFeedback provides if (Kept.buzz) touch else Still) {
        ToolPush {
            DrawerPush {
                // beside a page that lies still, the tab keeps its place but is not drawn
                Box(Modifier.fillMaxSize().layout { content, limits ->
                    val placed = content.measure(limits)
                    layout(placed.width, placed.height) { if (!Pages.still) placed.place(0, 0) }
                }.aside(c.dark) { tabPushed() }.background(c.page)) {
                    if (c.pictured) Ground()
                    when (tab) {
                        Tab.Search -> SearchPage()
                        Tab.Live -> LivePage()
                        Tab.Home -> HomePage()
                        Tab.Library -> LibraryPage()
                    }
                    // the page scrolls away under the clock instead of running through it
                    // (Paper and Code have a picture there and a veil of their own)
                    if (!c.paper && !c.code) Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(c.page.copy(alpha = 0.92f)))
                }
                PageHost(false)
                Box(Modifier.fillMaxSize().graphicsLayer { translationX = -dockPushed() * size.width }) { Dock(tab, Tabs::go) }
                PageHost(true)
                PlayerSheet()
            }
        }
        FirstRunHost()
        LyricToolHost()
        PopupHost()
        WrapHost()
    }
}

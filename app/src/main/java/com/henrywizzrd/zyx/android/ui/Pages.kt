package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.log.Stutter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * A page over the tabs. Songs: "liked", "downloads", "history", "local" (own playlist, by id), "playlist" and "album" (YouTube
 * Music), "shared" (a ZYX user's), "trending" (by country). Others: "artist", "genre", "import", "missing", "settings", "signin", "news", "theme", "home" (its sections), "collection", "compose".
 */
@Immutable
data class Place(val kind: String, val id: String = kind) {
    // what is known already, shown until the page itself has come
    var title = ""; private set
    var thumb: String? = null; private set
    var color = 0xFF5B3CC4; private set

    /** The song a new post starts with. */
    var song: Song? = null; private set

    fun with(song: Song): Place = apply { this.song = song }

    fun named(title: String, thumb: String?, color: Long = 0xFF5B3CC4): Place = apply {
        this.title = title
        this.thumb = thumb
        this.color = color
    }

    /** Lies over the dock as well. */
    val over get() = kind == "signin" || kind == "compose"
}

/** Pages opened over the four tabs. */
object Pages {
    val stack = mutableStateListOf<Place>()

    /** The top page lies still over everything: what is under it need not be drawn. */
    var still by mutableStateOf(false)
        internal set

    /** Goes up at every page opened: the player, if it is up, slides down to show it. */
    var turn by mutableIntStateOf(0); private set

    fun open(to: Place) {
        turn++
        if (stack.lastOrNull() == to) return
        stack.remove(to)
        still = false
        DockState.small = false // a new page starts at its top
        stack.add(to)
    }

    fun clear() {
        still = false
        stack.clear()
    }
}

@Composable
fun PageHost(over: Boolean) {
    for (place in Pages.stack) if (place.over == over) key(place) { Slid(place, place == Pages.stack.lastOrNull()) }
}

@Composable
private fun Page(place: Place, leave: () -> Unit) = when (place.kind) {
    "artist" -> ArtistPage(place, leave)
    "genre" -> GenrePage(place, leave)
    "playlist", "album", "shared", "trending" -> RemotePage(place, leave)
    "import" -> ImportPage(leave)
    "settings" -> SettingsPage(leave)
    "news" -> NewsPage(leave)
    "theme" -> ThemePage(leave)
    "home" -> HomeEditPage(leave)
    "collection" -> CollectionPage(leave)
    "compose" -> ComposePage(place.song, leave)
    "missing" -> MissingPage(place, leave)
    "signin" -> SignInPage(leave)
    else -> ListPage(place, leave)
}

@Composable
private fun Slid(place: Place, top: Boolean) {
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val x = remember { Animatable(1f) } // 1 = beside the screen
    LaunchedEffect(Unit) {
        x.animateTo(0f, spring(1f, 460f))
        if (Pages.stack.lastOrNull() == place) Pages.still = true
    }
    LaunchedEffect(top) {
        if (!top) return@LaunchedEffect
        OpenPage.name = place.kind
        if (!Sheet.up) Stutter.place = place.kind
        if (x.value == 0f) Pages.still = true // the page over this one has gone
    }
    val leave: () -> Unit = {
        Pages.still = false
        DockState.small = false
        scope.launch {
            x.animateTo(1f, spring(1f, 520f))
            Pages.stack.remove(place)
        }
    }
    // the player and popups lie over a page and close first
    PredictiveBackHandler(top && !Sheet.up && !Popup.up && !Drawer.up) { moves ->
        try {
            Pages.still = false
            moves.collect { x.snapTo(it.progress * 0.25f) }
            leave()
        } catch (e: CancellationException) {
            scope.launch {
                x.animateTo(0f, spring(1f, 460f))
                Pages.still = true
            }
            throw e
        }
    }
    Box(Modifier.fillMaxSize().graphicsLayer { translationX = x.value * size.width }.background(c.page)) {
        if (c.paper || c.code) Ground()
        Page(place, leave)
    }
}

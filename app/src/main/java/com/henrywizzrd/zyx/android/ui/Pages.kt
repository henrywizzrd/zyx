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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import com.henrywizzrd.zyx.android.link.Attached
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.log.Stutter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * A page over the tabs. Songs: "liked", "downloads", "history", "local" (own playlist, by id), "playlist" and "album" (YouTube
 * Music), "shared" (a ZYX user's), "trending" (by country). Others: "artist", "genre", "user" (by id), "support", "statement", "section" (what stands behind a part of Home, by its name), "import", "missing", "settings", "signin", "news", "theme", "home" (its sections), "collection", "compose", "profile" (editing it).
 */
@Immutable
data class Place(val kind: String, val id: String = kind) {
    // what is known already, shown until the page itself has come
    var title = ""; private set
    var thumb: String? = null; private set
    var color = 0xFF5B3CC4; private set

    /** What a new post starts with. */
    var attached: Attached? = null; private set

    fun with(song: Song): Place = with(attach(song))
    fun with(it: Attached): Place = apply { attached = it }

    fun named(title: String, thumb: String?, color: Long = 0xFF5B3CC4): Place = apply {
        this.title = title
        this.thumb = thumb
        this.color = color
    }

    /** How far beside the screen the page still is: 1 = wholly at the right, 0 = in its place. */
    internal val x = Animatable(1f)

    /** Takes the dock's place as well. */
    val over get() = kind == "signin" || kind == "compose" || kind == "profile" || kind == "scan"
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

/** How far what stands before page [i] of the stack has been pushed out at the left: a page never lies over another, they move side by side. */
private fun pushed(i: Int): Float = Pages.stack.getOrNull(i)?.let { 1f - it.x.value } ?: 0f
fun tabPushed(): Float = pushed(0)
fun dockPushed(): Float = Pages.stack.firstOrNull { it.over }?.let { 1f - it.x.value } ?: 0f

/** Moves a screen out at the left by [by] of its width, with round corners and a light shade like the account panel's (ZYX Lab, FadeLayer in src/nav/SwipeBack.tsx). */
fun Modifier.aside(dark: Boolean, by: () -> Float): Modifier = graphicsLayer {
    val v = by()
    translationX = -v * size.width
    val r = 34.dp * (v * size.width / 40.dp.toPx()).coerceIn(0f, 1f)
    shape = RoundedCornerShape(topEnd = r, bottomEnd = r)
    clip = v > 0f
}.drawWithContent {
    drawContent()
    val v = by()
    if (v > 0f) drawRect(Color.Black, alpha = (v * 3).coerceAtMost(1f) * if (dark) 0.28f else 0.12f)
}

@Composable
fun PageHost(over: Boolean) {
    for (place in Pages.stack) if (place.over == over) key(place) { Slid(place, place == Pages.stack.lastOrNull()) }
}

@Composable
private fun Page(place: Place, leave: () -> Unit) = when (place.kind) {
    "artist" -> ArtistPage(place, leave)
    "genre" -> GenrePage(place, leave)
    "user" -> UserPage(place, leave)
    "scan" -> ScanPage(leave)
    "swiped" -> SwipedPage(leave)
    "dock" -> DockPage(leave)
    "widgets" -> WidgetPage(leave)
    "icon" -> IconPage(leave)
    "log" -> LogPage(place.id, leave)
    "stats" -> StatsPage(leave)
    "museum" -> MuseumPage(leave)
    "searchlook" -> SearchLookPage(leave)
    "support" -> SupportPage(leave)
    "statement" -> StatementPage(leave)
    "section" -> SectionPage(place, leave)
    "playlist", "album", "shared", "trending" -> RemotePage(place, leave)
    "import" -> ImportPage(leave)
    "settings" -> SettingsPage(leave)
    "news" -> NewsPage(leave)
    "theme" -> ThemePage(leave)
    "home" -> HomeEditPage(leave)
    "collection" -> CollectionPage(leave)
    "profile" -> ProfilePage(leave)
    "compose" -> ComposePage(place.attached, leave)
    "missing" -> MissingPage(place, leave)
    "signin" -> SignInPage(leave)
    else -> ListPage(place, leave)
}

@Composable
private fun Slid(place: Place, top: Boolean) {
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val x = place.x
    LaunchedEffect(x) { // a page opened again from further back comes in anew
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
    Box(
        Modifier.fillMaxSize().graphicsLayer {
            translationX = x.value * size.width
            clip = true // nothing of a page may reach into the one beside it
        }.aside(c.dark) { pushed(Pages.stack.indexOf(place) + 1) }.background(c.page),
    ) {
        if (c.pictured) Ground()
        Page(place, leave)
    }
}

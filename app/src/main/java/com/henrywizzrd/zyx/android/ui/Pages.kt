package com.henrywizzrd.zyx.android.ui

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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.henrywizzrd.zyx.android.log.Stutter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** A list of songs with a page of its own: "liked", "downloads", or "local" with the playlist's id. */
@Immutable
data class Place(val kind: String, val id: String = kind)

/** Pages opened over the four tabs. */
object Pages {
    val stack = mutableStateListOf<Place>()

    /** The top page lies still over everything: what is under it need not be drawn. */
    var still by mutableStateOf(false)
        internal set

    fun open(to: Place) {
        if (stack.lastOrNull() == to) return
        stack.remove(to)
        still = false
        stack.add(to)
    }

    fun clear() {
        still = false
        stack.clear()
    }
}

@Composable
fun PageHost() {
    for (place in Pages.stack) key(place) { Slid(place, place == Pages.stack.lastOrNull()) }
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
        scope.launch {
            x.animateTo(1f, spring(1f, 520f))
            Pages.stack.remove(place)
        }
    }
    // the player and popups lie over a page and close first
    PredictiveBackHandler(top && !Sheet.up && Popup.body == null) { moves ->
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
    Box(Modifier.fillMaxSize().graphicsLayer { translationX = x.value * size.width }.background(c.page)) { ListPage(place, leave) }
}

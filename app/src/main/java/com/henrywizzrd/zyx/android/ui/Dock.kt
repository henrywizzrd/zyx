package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max

enum class Tab { Home, Library, Live, Search }

// Measures of ZYX Lab's dock (src/components/AppleDock.tsx, AM)
private val SIDE = 20.dp
private val BAR = 62.dp
private val GAP = 10.dp
private val MINI = 52.dp
private val ABOVE = 8.dp

/** The dock shrinks to one row while a page is scrolled down and opens again on the way up. */
object DockState {
    var small by mutableStateOf(false)
    private var run = 0f

    /** Pages hang this on their list. It only listens, the page keeps the whole scroll. */
    val watch = object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            val y = consumed.y
            if (y == 0f) {
                if (available.y > 0f) small = false // at the very top
                return Offset.Zero
            }
            run = if (y > 0 == run > 0) run + y else y
            if (run < -60f) small = true else if (run > 40f) small = false
            return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            run = 0f
            return Velocity.Zero
        }
    }
}

/** What a page leaves free at its end so its last row clears the dock and the mini player. */
@Composable
fun dockSpace(): Dp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().let { dockBottom(it) } + BAR + ABOVE + MINI + 16.dp

private fun dockBottom(system: Dp): Dp = max(14f, system.value - 8f).dp

@Composable
fun BoxScope.Dock(tab: Tab, onTab: (Tab) -> Unit) {
    val c = LocalColors.current
    val touch = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val bottom = dockBottom(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
    if (Kept.dock == "zyx") return DockOne(tab, bottom, onTab)
    if (Kept.dock == "bar") return DockBar(tab, bottom, onTab)
    val small = remember { Animatable(0f) }
    LaunchedEffect(DockState.small) { small.animateTo(if (DockState.small) 1f else 0f, spring(0.9f, 420f)) }
    LaunchedEffect(tab) { DockState.small = false }
    val folded by remember { derivedStateOf { small.value > 0.5f } }
    val bar = if (c.minimal) RoundedCornerShape(24.dp) else c.pill(16.dp) // Minimal: rounded blocks instead of pills; Code: a taskbar

    BoxWithConstraints(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = SIDE, end = SIDE, bottom = bottom).height(BAR + ABOVE + MINI)) {
        val d = LocalDensity.current
        val whole = maxWidth
        val barW = whole - GAP - BAR
        val out = with(d) { (bottom + BAR + 24.dp).toPx() }

        run {
            val drop = with(d) { (BAR + ABOVE - (BAR - MINI) / 2).toPx() }
            val shift = with(d) { ((BAR + GAP) / 2).toPx() }
            // Two pills, each laid out once; they only fade and move
            // and the one that is not seen is not there: its buttons would take the touches of the other
            Mini(false, !folded, Modifier.align(Alignment.TopStart).width(whole).only { small.value < 0.55f }.graphicsLayer {
                alpha = max(0f, 1f - small.value / 0.55f) * miniFade()
                translationX = shift * small.value
                translationY = drop * small.value
            })
            Mini(true, folded, Modifier.align(Alignment.BottomCenter).padding(bottom = (BAR - MINI) / 2).width(whole - (BAR + GAP) * 2).only { small.value > 0.45f }.graphicsLayer {
                alpha = max(0f, (small.value - 0.45f) / 0.55f) * miniFade()
                translationY = -drop * (1f - small.value)
            })
        }

        // The bar
        val tabs = remember { listOf(Tab.Home, Tab.Library, Tab.Live) }
        val cell = (barW - 8.dp) / tabs.size
        val cellPx = with(d) { cell.toPx() }
        val at = tabs.indexOf(tab)
        val pill = remember { Animatable(max(0, at) * cellPx) }
        val held = remember { Animatable(0f) }
        LaunchedEffect(at, cellPx) { if (at >= 0) pill.animateTo(at * cellPx, spring(0.78f, 420f)) }
        val pick by rememberUpdatedState(onTab)

        Box(
            Modifier.align(Alignment.BottomStart).size(barW, BAR).graphicsLayer {
                translationY = out * Sheet.p.value
                alpha = 1f - (Sheet.p.value / 0.7f).coerceAtMost(1f)
            }
        ) {
            Box(Modifier.fillMaxSize().graphicsLayer {
                alpha = max(0f, 1f - small.value / 0.6f)
                scaleX = 1f - (1f - BAR / barW) * 0.45f * small.value
                transformOrigin = TransformOrigin(0f, 0.5f)
            }.floating(c, bar))
            Box(Modifier.size(BAR).graphicsLayer {
                alpha = max(0f, (small.value - 0.35f) / 0.65f)
                scaleX = 1.18f - 0.18f * small.value
                scaleY = scaleX
            }.floating(c, bar), Alignment.Center) { Icon(glyphOf(tabs[max(0, at)]), 28.dp, c.chosenName) }

            Box(Modifier.fillMaxSize().graphicsLayer { alpha = max(0f, 1f - small.value * 2.2f) }) {
                if (at >= 0) Box(
                    Modifier.padding(4.dp).width(cell).fillMaxHeight().graphicsLayer {
                        translationX = pill.value
                        scaleX = 1f + 0.06f * held.value
                        scaleY = 1f + 0.12f * held.value
                    }.pressed(c, if (c.minimal) RoundedCornerShape(20.dp) else c.pill(12.dp), c.chosen)
                )
                Row(Modifier.padding(horizontal = 4.dp).fillMaxHeight()) {
                    for (t in tabs) {
                        val on = t == tab
                        Column(
                            Modifier.mark(c, on).width(cell).fillMaxHeight().clearAndSetSemantics {
                                contentDescription = nameOf(t)
                                selected = on
                                role = Role.Tab
                                onClick { pick(t); true }
                            },
                            Arrangement.Center, Alignment.CenterHorizontally,
                        ) {
                            Icon(glyphOf(t), 26.dp, if (on) c.onChosen else c.text)
                            if (Kept.dockNames) Words(nameOf(t), 10.sp, if (c.code) Modifier.padding(bottom = 6.dp) else Modifier.padding(top = 2.dp), if (on) (if (c.material || c.toon) c.onChosen else c.chosenName) else c.text, FontWeight.SemiBold)
                        }
                    }
                }
            }
            // Touches: a tap chooses; holding and sliding carries the chosen mark along, letting go drops it on the nearest tab
            Box((if (folded) Modifier.size(BAR) else Modifier.fillMaxSize()).pointerInput(cellPx, folded) {
                val pad = 4.dp.toPx()
                fun near(x: Float) = ((x - pad) / cellPx).toInt().coerceIn(0, tabs.size - 1)
                awaitEachGesture {
                    val down = awaitFirstDown()
                    if (folded) {
                        DockState.small = false
                        return@awaitEachGesture
                    }
                    var x = down.position.x
                    val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume(); x = change.position.x }
                    if (drag == null) {
                        // no slide: a tap if the finger went up here
                        if (currentEvent.changes.all { !it.pressed && !it.isConsumed }) pick(tabs[near(x)])
                        return@awaitEachGesture
                    }
                    var over = near(x)
                    scope.launch { held.animateTo(1f, spring(0.7f, 600f)) }
                    horizontalDrag(drag.id) { change ->
                        x = change.position.x
                        change.consume()
                        val to = (x - pad - cellPx / 2).coerceIn(0f, (tabs.size - 1) * cellPx)
                        scope.launch { pill.animateTo(to, spring(0.9f, 1400f)) }
                        if (near(x) != over) {
                            over = near(x)
                            touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        }
                    }
                    scope.launch { held.animateTo(0f, tween(160)) }
                    scope.launch { pill.animateTo(near(x) * cellPx, spring(0.78f, 420f)) }
                    pick(tabs[near(x)])
                }
            })
        }

        // Search stands beside it
        Box(
            Modifier.align(Alignment.BottomEnd).size(BAR).graphicsLayer {
                translationY = out * Sheet.p.value
                alpha = 1f - (Sheet.p.value / 0.7f).coerceAtMost(1f)
            }.tap(nameOf(Tab.Search), 1.08f) { onTab(Tab.Search) }.floating(c, if (c.material) RoundedCornerShape(22.dp) else bar, if (c.material) c.tint else c.float),
            Alignment.Center,
        ) {
            if (tab == Tab.Search) Spacer(Modifier.padding(6.dp).fillMaxSize().pressed(c, if (c.material) RoundedCornerShape(16.dp) else if (c.minimal) RoundedCornerShape(18.dp) else c.pill(12.dp), c.chosen))
            if (c.code) Spacer(Modifier.fillMaxSize().mark(c, tab == Tab.Search))
            Icon(Glyphs.search, 27.dp, if (tab == Tab.Search) c.onChosen else c.text)
        }
    }
}

/** Code: a line under every icon, long and mint under the chosen one. */
private fun Modifier.mark(c: Colors, on: Boolean) = if (!c.code) this else drawBehind {
    val w = (if (on) 20 else 5).dp.toPx()
    val h = 3.dp.toPx()
    drawRoundRect(if (on) Mint.mint else Color(0xFF5D7299), Offset((size.width - w) / 2, size.height - 6.dp.toPx() - h), Size(w, h), CornerRadius(h / 2))
}

internal fun miniFade(): Float = 1f - (Sheet.p.value / 0.12f).coerceIn(0f, 1f)

/** Laid out always, but placed only while [seen]: neither drawn nor touchable otherwise. */
internal fun Modifier.only(seen: () -> Boolean): Modifier = layout { m, k ->
    val p = m.measure(k)
    layout(p.width, p.height) { if (seen()) p.place(0, 0) }
}

private fun DrawScope.line(c: Colors, at: Long) {
    val x = 18.dp.toPx()
    val h = 2.dp.toPx()
    val y = size.height - (if (c.code) 3 else 5).dp.toPx() - if (c.code) h else 0f
    val wide = size.width - 2 * x
    drawRoundRect(c.line, Offset(x, y), Size(wide, h), CornerRadius(h / 2))
    val part = if (Now.lengthMs > 0) (at.toFloat() / Now.lengthMs).coerceIn(0f, 1f) else 0f
    if (part > 0f) drawRoundRect(if (c.code) c.accent else c.text, Offset(x, y), Size(wide * part, h), CornerRadius(h / 2))
}

internal fun glyphOf(t: Tab) = when (t) {
    Tab.Home -> Glyphs.home
    Tab.Library -> Glyphs.library
    Tab.Live -> Glyphs.live
    Tab.Search -> Glyphs.search
}

fun nameOf(t: Tab) = when (t) {
    Tab.Home -> say("Trang chủ", "Home")
    Tab.Library -> say("Thư viện", "Library")
    Tab.Live -> "Live"
    Tab.Search -> say("Tìm kiếm", "Search")
}

/** The mini player: a pill the player grows out of. */
@Composable
internal fun Mini(short: Boolean, live: Boolean, modifier: Modifier) {
    val c = LocalColors.current
    val song = Now.song // nothing chosen yet: the pill stays and says so
    val scope = rememberCoroutineScope()
    val spot = remember { Spot() }
    if (live) LaunchedEffect(Unit) { Sheet.from = spot }
    val timed = c.minimal || c.code
    val at = remember { mutableLongStateOf(0L) } // Minimal and Code: the time of the song as a thin line
    if (live && timed && song != null) LaunchedEffect(Now.playing, song.id) {
        at.longValue = Now.atMs()
        while (Now.playing) { delay(1000); if (!Sheet.up) at.longValue = Now.atMs() }
    }
    Row(
        modifier.height(MINI).onPlaced { spot.pill = it }.then(
            if (live) Modifier.tap(if (song == null) say("Tìm một bài", "Find a song") else say("Mở trình phát", "Open the player"), 1.02f) { Sheet.from = spot; if (Now.song == null) Tabs.go(Tab.Search) else scope.launch { Sheet.open() } } else Modifier
        ).floating(c, if (c.minimal) RoundedCornerShape(20.dp) else c.pill(16.dp)).snow(c, 0.55f).then(if (timed && song != null) Modifier.drawBehind { line(c, at.longValue) } else Modifier).padding(start = 8.dp, end = 6.dp),
        Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp, 36.dp).onPlaced { spot.art = it }.clip(if (c.minimal) RoundedCornerShape(13.dp) else if (c.code) RoundedCornerShape(10.dp) else RoundedCornerShape(18.dp, 8.dp, 8.dp, 18.dp)).background(c.mono(Now.tone))) {
            Now.cover?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, colorFilter = c.picture) }
        }
        Column(Modifier.weight(1f)) {
            Words(song?.title ?: say("Chưa phát bài nào", "Nothing playing"), 15.sp, weight = FontWeight.SemiBold)
            Words(song?.artist ?: say("Tìm một bài ở tab Tìm kiếm", "Find a song in the Search tab"), 13.sp, color = c.soft)
        }
        Box(Modifier.size(38.dp).tap(if (Now.playing) say("Tạm dừng", "Pause") else say("Phát", "Play"), enabled = live) { if (song == null) Tabs.go(Tab.Search) else Now.toggle() }, Alignment.Center) {
            if (c.dot || c.material) Box(Modifier.size(36.dp).background(c.accent, if (c.material) RoundedCornerShape(13.dp) else CircleShape), Alignment.Center) { PlayPauseIcon(Now.playing, 18.dp, c.onAccent) }
            else PlayPauseIcon(Now.playing, 22.dp, c.text)
        }
        Box(Modifier.size(38.dp).tap(say("Bài sau", "Next"), enabled = live) { if (song != null) Now.next() }, Alignment.Center) { SkipIcon(false, 26.dp, c.text) }
    }
}

/** Where a mini player and its cover lie on the screen right now. */
class Spot {
    var pill: LayoutCoordinates? = null
    var art: LayoutCoordinates? = null
}

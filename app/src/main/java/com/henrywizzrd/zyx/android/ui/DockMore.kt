package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private val HIGH = 66.dp

/** It sinks and fades while the player comes up. */
private fun Modifier.sinks(by: Dp) = graphicsLayer { translationY = by.toPx() * Sheet.p.value; alpha = 1f - (Sheet.p.value / 0.7f).coerceAtMost(1f) }

/** ZYX Lab's own dock (src/components/ZyxDock.tsx): one pill holds every tab; the chosen one opens out and its name slides from the glyph. */
@Composable
internal fun BoxScope.DockOne(tab: Tab, bottom: Dp, onTab: (Tab) -> Unit) {
    val c = LocalColors.current
    val shape = if (c.minimal) RoundedCornerShape(24.dp) else c.pill(16.dp)
    Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = bottom), Arrangement.spacedBy(8.dp)) {
        Mini(false, true, Modifier.fillMaxWidth().graphicsLayer { alpha = miniFade() })
        BoxWithConstraints(Modifier.sinks(bottom + HIGH + 24.dp).fillMaxWidth().height(HIGH).floating(c, shape)) {
            val d = LocalDensity.current
            val ruler = rememberTextMeasurer(8)
            val tabs = Tab.entries
            val inner = maxWidth.value - 12
            val names = tabs.map { with(d) { ruler.measure(nameOf(it), TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold), maxLines = 1).size.width.toDp().value } + 4 }
            val wide = min(inner - 48f * (tabs.size - 1), 25 + 8 + names.max() + 36)
            val slim = (inner - wide) / (tabs.size - 1)
            val at by animateFloatAsState(tab.ordinal.toFloat(), spring(0.78f, 420f), label = "dock")
            Spacer(Modifier.padding(6.dp).offset((at * slim).dp).size(wide.dp, HIGH - 12.dp).pressed(c, if (c.minimal) RoundedCornerShape(18.dp) else c.pill(12.dp), c.chosen))
            for (t in tabs) {
                val i = t.ordinal
                val open = (1 - abs(at - i)).coerceIn(0f, 1f)
                val from = max(10f, (wide - 25 - 8 - names[i]) / 2)
                Box(Modifier.offset((6 + i * slim + (wide - slim) * (i - at).coerceIn(0f, 1f)).dp).width((slim + (wide - slim) * open).dp).fillMaxHeight().semantics { selected = t == tab; role = Role.Tab }.tap(nameOf(t), 1f) { onTab(t) }) {
                    Box(Modifier.offset(((from - (slim - 25) / 2) * open).dp).width(slim.dp).fillMaxHeight(), Alignment.Center) { Icon(glyphOf(t), 25.dp, if (t == tab) c.onChosen else c.text) }
                    if (open > 0.05f) Box(Modifier.offset((from + 33 - 14 * (1 - open)).dp).fillMaxHeight().width((names[i] + 4).dp).graphicsLayer { alpha = open * open }, Alignment.CenterStart) { Words(nameOf(t), 15.sp, color = c.onChosen, weight = FontWeight.Bold) }
                }
            }
        }
    }
}

/** The bar (src/components/FloatingDock.tsx): a short block of glass with every tab; the mini player floats above it or, merged, is one more cell in it. */
@Composable
internal fun BoxScope.DockBar(tab: Tab, bottom: Dp, onTab: (Tab) -> Unit) {
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val names = Kept.dockNames
    val merged = Kept.dockMerged
    val cell = if (names) 64.dp else 56.dp
    val high = if (names) 52.dp else 48.dp
    Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = bottom), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        if (!merged) Mini(false, true, Modifier.fillMaxWidth().graphicsLayer { alpha = miniFade() })
        Box(Modifier.sinks(bottom + HIGH + 24.dp).floating(c, RoundedCornerShape(22.dp)).padding(6.dp)) {
            val at by animateFloatAsState(tab.ordinal.toFloat(), spring(0.85f, 420f), label = "bar")
            Spacer(Modifier.offset((cell + 4.dp) * at).size(cell, high).pressed(c, RoundedCornerShape(16.dp), c.chosen))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (t in Tab.entries) Column(Modifier.size(cell, high).semantics { selected = t == tab; role = Role.Tab }.tap(nameOf(t)) { onTab(t) }, Arrangement.Center, Alignment.CenterHorizontally) {
                    val ink = if (t == tab) c.onChosen else c.text
                    Icon(glyphOf(t), if (names) 25.dp else 27.dp, ink)
                    if (names) Words(nameOf(t), 11.sp, Modifier.padding(top = 2.dp), color = if (t == tab && !c.material) c.chosenName else ink, weight = FontWeight.SemiBold)
                }
                if (merged) {
                    val spot = remember { Spot() }
                    LaunchedEffect(Unit) { Sheet.from = spot }
                    Box(Modifier.size(cell, high).onPlaced { spot.pill = it }.tap(say("Mở trình phát", "Open the player")) { if (Now.song == null) onTab(Tab.Search) else { Sheet.from = spot; scope.launch { Sheet.open() } } }, Alignment.Center) {
                        Box(Modifier.size(40.dp).border(1.5.dp, c.line, RoundedCornerShape(12.dp)).padding(3.dp).onPlaced { spot.art = it }.clip(RoundedCornerShape(9.dp)).background(c.wait), Alignment.Center) {
                            Now.cover?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, colorFilter = c.picture) } ?: Icon(Glyphs.note, 18.dp, c.soft)
                        }
                    }
                }
            }
        }
    }
}

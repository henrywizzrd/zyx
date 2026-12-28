package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Hot
import kotlin.math.abs

private fun tall(id: String) = when (id) { "mine", "trending" -> 78; "recent" -> 70; "moment", "foryou" -> 72; "artists" -> 66; else -> 74 }
private const val HID = 48
private const val GAP = 8
private const val TOP = 12
private const val MID = 52

/** Home drawn small: a section is carried by its handle, the eye puts it away; what is put away waits below (ZYX Lab, src/components/HomeMini.tsx). */
@Composable
fun HomeEditPage(onBack: () -> Unit) {
    val c = LocalColors.current
    val touch = LocalHapticFeedback.current
    val shown = Kept.home.filter { it !in Kept.away }
    val off = Kept.home.filter { it in Kept.away }
    var order by remember(shown) { mutableStateOf(shown) }
    var held by remember { mutableStateOf<String?>(null) }
    var pull by remember { mutableFloatStateOf(0f) } // where the held row's top is, in dp
    val pics = remember {
        mapOf(
            "mine" to Library.playlists.map { it.thumb }, "recent" to Library.recent.map { it.thumb }, "trending" to Hot.week(Kept.country).value.orEmpty().map { it.thumb },
            "artists" to Library.favourites.map { Artists.picture(it.name) ?: it.seed.thumb }, "foryou" to Library.favourites.map { it.seed.thumb },
            "picks" to (Hot.front.value.orEmpty() + Hot.explore.value.orEmpty()).flatMap { it.cards }.filter { it.kind == "playlist" || it.kind == "album" }.map { it.thumb },
        )
    }
    fun topOf(list: List<String>, id: String): Int = TOP + list.takeWhile { it != id }.sumOf { tall(it) + GAP }
    fun keep(next: List<String>) = Kept.arrangeHome(next + off, Kept.away)
    val board = TOP * 2 - GAP + shown.sumOf { tall(it) + GAP }
    Column(Modifier.fillMaxSize().nestedScroll(DockState.watch).verticalScroll(rememberScrollState(), enabled = held == null).padding(start = PAGE_SIDE, end = PAGE_SIDE, bottom = dockSpace())) {
        PageHead(say("Chỉnh Home", "Edit Home"), onBack)
        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Words(say("${shown.size} mục trên Home. Kéo để đổi thứ tự.", "${shown.size} sections on Home. Drag to change the order."), 14.sp, Modifier.weight(1f), color = c.soft, lines = 2)
            Box(Modifier.height(44.dp).tap(null, 0.96f) { Kept.arrangeHome(Kept.HOME, emptySet()) }.padding(start = 12.dp), Alignment.Center) { Words(say("Đặt lại", "Reset"), 15.sp, color = c.mark, weight = FontWeight.Bold) }
        }
        Box(Modifier.fillMaxWidth().height((board + if (off.isEmpty()) 0 else MID + off.size * HID).dp)) {
            if (shown.isNotEmpty()) Spacer(Modifier.padding(end = 84.dp).fillMaxWidth().height(board.dp).raised(c, RoundedCornerShape(20.dp)))
            if (off.isNotEmpty()) Words(say("Đang ẩn", "Hidden"), 13.sp, Modifier.padding(start = 12.dp).offset(y = (board + 24).dp), color = c.soft, weight = FontWeight.SemiBold)
            for (id in Kept.HOME) key(id) {
                val away = id in Kept.away
                val lifted = held == id
                val rest = if (away) board + MID + off.indexOf(id) * HID else topOf(order, id)
                val y by animateDpAsState(if (lifted) pull.dp else rest.dp, if (lifted) snap() else tween(240, easing = androidx.compose.animation.core.CubicBezierEasing(0.23f, 1f, 0.32f, 1f)), label = "row")
                val name = partName(id)
                Row(
                    Modifier.zIndex(if (lifted) 2f else 1f).offset(y = y).fillMaxWidth().height((if (away) HID else tall(id)).dp)
                        .then(if (lifted) Modifier.shadow(12.dp, RoundedCornerShape(14.dp)).background(c.float, RoundedCornerShape(14.dp)) else Modifier),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (away) Words(name, 15.sp, Modifier.weight(1f).padding(start = 12.dp), color = c.soft, weight = FontWeight.Medium)
                    else Column(Modifier.weight(1f).padding(horizontal = 12.dp).clipToBounds()) {
                        Words(name, 12.5.sp, Modifier.padding(bottom = 4.dp), weight = FontWeight.SemiBold)
                        Mini(id, pics[id].orEmpty())
                    }
                    Box(Modifier.size(42.dp, 46.dp).semantics { toggleableState = ToggleableState(!away) }.tap(name) { Kept.arrangeHome(order + off, if (away) Kept.away - id else Kept.away + id) }, Alignment.Center) {
                        Icon(if (away) Glyphs.unseen else Glyphs.eye, 21.dp, if (away) c.soft else c.text)
                    }
                    if (!away) {
                        val now by rememberUpdatedState(order)
                        val done by rememberUpdatedState(::keep)
                        fun shift(by: Int): Boolean {
                            val i = order.indexOf(id)
                            if (i + by !in order.indices) return false
                            keep(order.toMutableList().apply { add(i + by, removeAt(i)) })
                            return true
                        }
                        Box(
                            Modifier.size(42.dp, tall(id).dp).semantics {
                                contentDescription = say("Di chuyển $name", "Move $name")
                                customActions = listOf(CustomAccessibilityAction(say("Đưa lên", "Move up")) { shift(-1) }, CustomAccessibilityAction(say("Đưa xuống", "Move down")) { shift(1) })
                            }.pointerInput(id) {
                                detectVerticalDragGestures(
                                    { pull = topOf(now, id).toFloat(); held = id; touch.performHapticFeedback(HapticFeedbackType.LongPress) },
                                    { held = null; done(now) }, { held = null; done(now) },
                                ) { change, by ->
                                    change.consume()
                                    pull += by / density
                                    // the place whose top is nearest to where the row is held
                                    val others = now - id
                                    var top = TOP
                                    var best = abs(pull - TOP)
                                    var n = 0
                                    others.forEachIndexed { i, o ->
                                        top += tall(o) + GAP
                                        if (abs(pull - top) < best) { best = abs(pull - top); n = i + 1 }
                                    }
                                    if (n != now.indexOf(id)) {
                                        order = others.toMutableList().apply { add(n, id) }
                                        touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                    }
                                }
                            }, Alignment.Center,
                        ) { Column(verticalArrangement = Arrangement.spacedBy(5.dp)) { repeat(2) { Spacer(Modifier.size(15.dp, 2.dp).background(c.soft, CircleShape)) } } }
                    }
                }
            }
        }
    }
}

/** One section in its own form, with the pictures Home has now. */
@Composable
private fun Mini(id: String, pics: List<String?>) {
    val c = LocalColors.current
    val block = c.text.copy(alpha = if (c.dark) 0.12f else 0.08f)
    val bar = c.text.copy(alpha = if (c.dark) 0.38f else 0.26f)
    @Composable fun line(w: Int, color: Color = bar) = Spacer(Modifier.size(w.dp, 5.dp).background(color, CircleShape))
    @Composable fun pic(i: Int, side: Dp, round: Dp, m: Modifier = Modifier) = if (pics.getOrNull(i) != null) Cover(pics[i], side, round, m) else Spacer(m.size(side).background(block, RoundedCornerShape(round)))
    @Composable fun row(gap: Int, body: @Composable RowScope.() -> Unit) = Row(horizontalArrangement = Arrangement.spacedBy(gap.dp), verticalAlignment = Alignment.CenterVertically, content = body)
    when (id) {
        "mine", "trending" -> Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            for (r in 0..1) row(if (id == "mine") 5 else 10) {
                for (k in 0..1) Row(
                    Modifier.weight(1f).height(25.dp).then(if (id == "mine") Modifier.background(block, RoundedCornerShape(6.dp)).padding(start = 3.dp) else Modifier), Arrangement.spacedBy(6.dp), Alignment.CenterVertically,
                ) {
                    if (id == "trending") Words("${r * 2 + k + 1}", 11.sp, weight = FontWeight.Bold)
                    pic(r * 2 + k, 19.dp, 4.dp)
                    line(listOf(38, 46, 30, 42)[r * 2 + k])
                }
            }
        }
        "moment" -> row(6) {
            for ((i, g) in listOf(0xFFFFB547 to 0xFFC2410C, 0xFF3D3B8E to 0xFF14123A).withIndex()) Column(
                Modifier.weight(1f).height(46.dp).background(Brush.linearGradient(listOf(c.mono(Color(g.first)), c.mono(Color(g.second)))), RoundedCornerShape(8.dp)).padding(9.dp), Arrangement.spacedBy(6.dp),
            ) { line(if (i == 1) 36 else 44, Color.White); line(if (i == 1) 48 else 28, Color.White.copy(alpha = 0.6f)) }
        }
        "artists" -> row(10) { for (i in 0..4) pic(i, 40.dp, 20.dp) }
        "foryou" -> row(6) {
            Row(Modifier.weight(1f).height(46.dp).background(block, RoundedCornerShape(9.dp)).padding(start = 5.dp), Arrangement.spacedBy(9.dp), Alignment.CenterVertically) {
                pic(0, 36.dp, 6.dp)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { line(78); line(52) }
            }
            pic(1, 46.dp, 9.dp)
        }
        "picks" -> row(6) { for (i in 0..1) pic(i, 48.dp, 9.dp, Modifier.weight(1f)) }
        else -> row(6) { for (i in 0..5) pic(i, 44.dp, 8.dp) }
    }
}

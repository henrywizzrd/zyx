package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Fetched
import com.henrywizzrd.zyx.android.link.Author
import com.henrywizzrd.zyx.android.link.Genre
import com.henrywizzrd.zyx.android.link.Hot
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.link.Taste
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** How the Search page lays out its songs before anything is typed (ZYX Lab, src/components/search/layout.ts). */
@Immutable
data class SearchLook(val kind: String = "shelf", val tab: String = "Taste", val side: Boolean = true, val cols: Int = 3, val names: Boolean = true, val numbers: Boolean = true, val compact: Boolean = false, val songsFirst: Boolean = true) {
    fun text(): String = JSONObject().put("kind", kind).put("tab", tab).put("side", side).put("cols", cols).put("names", names).put("numbers", numbers).put("compact", compact).put("songsFirst", songsFirst).toString()

    companion object {
        val KINDS = listOf("shelf", "wall", "list", "browse")
        fun name(kind: String) = when (kind) { "shelf" -> say("Kệ đĩa", "Shelf"); "wall" -> say("Tường ảnh", "Wall"); "list" -> say("Danh sách", "List"); else -> say("Khám phá", "Browse") }
        fun of(text: String?): SearchLook {
            val o = text?.let { runCatching { JSONObject(it) }.getOrNull() } ?: return SearchLook()
            return SearchLook(
                o.optString("kind").takeIf { it in KINDS } ?: "shelf", o.optString("tab").takeIf { it in listOf("Taste", "Hot", "Recent") } ?: "Taste", o.optBoolean("side", true), if (o.optInt("cols") == 2) 2 else 3,
                o.optBoolean("names", true), o.optBoolean("numbers", true), o.optBoolean("compact"), o.optBoolean("songsFirst", true),
            )
        }
    }
}

private val RAIL = 34.dp

/** The tabs as words turned a quarter, at the left (src/components/search/SearchRail.tsx). */
@Composable
internal fun <T> Rail(items: List<Pair<T, String>>, at: T, onPick: (T) -> Unit) {
    val c = LocalColors.current
    Column(Modifier.width(RAIL), Arrangement.spacedBy(6.dp)) {
        for ((id, name) in items) {
            val on = id == at
            Box(Modifier.width(RAIL).semantics { selected = on; role = Role.Tab }.tap(name, 0.94f) { onPick(id) }.then(if (c.code) Modifier.background(if (on) Mint.mint else Mint.block, RoundedCornerShape(12.dp)) else Modifier), Alignment.Center) {
                Words(
                    name, 13.5.sp,
                    Modifier.layout { m, _ ->
                        val p = m.measure(Constraints())
                        layout(p.height, p.width + 20.dp.roundToPx()) { p.placeWithLayer(-(p.width - p.height) / 2, (p.width + 20.dp.roundToPx() - p.height) / 2) { rotationZ = -90f } }
                    },
                    color = if (on) (if (c.code) Mint.ink else if (c.paper) c.accent else c.text) else c.soft, weight = FontWeight.Bold,
                )
                if (on && !c.code) Spacer(Modifier.align(Alignment.CenterEnd).size(3.dp, 22.dp).background(c.accent, CircleShape))
            }
        }
    }
}

/** Big covers, one swipe at a time; the one that leaves fades, those that wait are smaller and dimmer. */
@Composable
internal fun Stage(songs: List<Song>, why: String?, turn: Any, rail: (@Composable () -> Unit)?, onPlay: (Int) -> Unit) = Row(Modifier.padding(top = if (rail == null) 6.dp else 18.dp, bottom = 22.dp)) {
    val c = LocalColors.current
    val phone = LocalConfiguration.current
    if (rail != null) {
        rail()
        Spacer(Modifier.width(12.dp))
    }
    val w = min(300f, (phone.screenWidthDp - 32 - if (rail == null) 0 else 46) * 0.82f)
    val h = min(w * 1.32f, maxOf(240f, phone.screenHeightDp * 0.5f))
    val list = key(turn) { rememberLazyListState() }
    val step = with(LocalDensity.current) { (w + 12).dp.toPx() }
    // it runs to the edge of the screen at the right
    LazyRow(
        Modifier.weight(1f).layout { m, k ->
            val more = PAGE_SIDE.roundToPx()
            val p = m.measure(k.copy(minWidth = k.maxWidth + more, maxWidth = k.maxWidth + more))
            layout(k.maxWidth, p.height) { p.place(0, 0) }
        }, list, PaddingValues(end = PAGE_SIDE), horizontalArrangement = Arrangement.spacedBy(12.dp), flingBehavior = rememberSnapFlingBehavior(list),
    ) {
        itemsIndexed(songs, { _, s -> s.id }) { i, s ->
            Box(
                Modifier.size(w.dp, h.dp).graphicsLayer {
                    val d = list.firstVisibleItemIndex + list.firstVisibleItemScrollOffset / step - i
                    if (d > 0) {
                        val z = 1f - 0.06f * (d / 0.7f).coerceAtMost(1f)
                        scaleX = z
                        scaleY = z
                        alpha = 1f - (d / 0.65f).coerceAtMost(1f)
                    } else {
                        val v = (-d).coerceAtMost(1f)
                        scaleX = 1f - 0.08f * v
                        scaleY = scaleX
                        alpha = 1f - 0.3f * v
                    }
                }.tap(s.title, 0.97f, onHold = { openSongMenu(s) }) { onPlay(i) }.clip(RoundedCornerShape(28.dp)).background(c.wait),
            ) {
                Picture(s.thumb, 720)
                Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0.4f to Color.Transparent, 1f to Color(0xB8000000))))
                Well(28.dp)
                Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                    if (why != null) Box(Modifier.padding(bottom = 8.dp).background(Color(0x40FFFFFF), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp)) { Words(why, 11.5.sp, color = Color.White, weight = FontWeight.Bold) }
                    Words(s.title, 22.sp, color = Color.White, weight = FontWeight.Bold, lines = 2)
                    Words(s.artist, 14.5.sp, Modifier.padding(top = 2.dp), color = Color(0xD9FFFFFF))
                    val full = c.material || c.paper
                    Box(Modifier.padding(top = 12.dp).size(44.dp).then(if (full) Modifier.background(c.accent, if (c.material) RoundedCornerShape(14.dp) else CircleShape) else Modifier.border(2.dp, Color.White, CircleShape)), Alignment.Center) { Icon(Glyphs.play, 20.dp, if (full) c.onAccent else Color.White) }
                }
            }
        }
    }
}

/** Covers side by side; three in a row: every block of nine opens with one big cover and two small ones beside it. */
internal fun LazyListScope.wall(songs: List<Song>, look: SearchLook, onPlay: (Int) -> Unit) {
    val rows = ArrayList<IntRange>()
    var at = 0
    var k = 0
    while (at < songs.size) {
        val n = if (look.cols == 3) 3 else 2
        rows.add(at until min(at + n, songs.size))
        at += n
        k++
    }
    item("walltop") { Spacer(Modifier.height(6.dp)) }
    itemsIndexed(rows, { _, r -> "w:${songs[r.first].id}" }, { i, _ -> if (look.cols == 3 && i % 3 == 0) "big" else "wall" }) { i, r ->
        BoxWithConstraints(Modifier.padding(bottom = 8.dp).fillMaxWidth()) {
            val side = (maxWidth - 8.dp * (look.cols - 1)) / look.cols
            @Composable fun cell(n: Int, big: Boolean) {
                val s = songs[n]
                val z = if (big) side * 2 + 8.dp else side
                Column(Modifier.width(z).tap("${s.title}, ${s.artist}", 0.97f, onHold = { openSongMenu(s) }) { onPlay(n) }) {
                    Cover(s.thumb, z, if (big) 20.dp else 14.dp, sharp = big)
                    if (look.names) Column(Modifier.height(38.dp).padding(start = 2.dp, end = 2.dp, top = 4.dp)) {
                        Words(s.title, 13.5.sp, weight = FontWeight.Medium)
                        Words(s.artist, 12.sp, color = LocalColors.current.soft)
                    }
                }
            }
            if (look.cols == 3 && i % 3 == 0 && r.count() == 3) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val two: @Composable () -> Unit = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { cell(r.first + 1, false); cell(r.first + 2, false) } }
                if (i % 2 == 1) two()
                cell(r.first, true)
                if (i % 2 == 0) two()
            } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { for (n in r) cell(n, false) }
        }
    }
}

/** For you and Hot under their names, the genres between or before them. */
internal fun LazyListScope.browse(look: SearchLook, week: Fetched<List<Song>>, onHot: () -> Unit, all: Boolean, onAll: () -> Unit) {
    @Composable fun name(text: String, onTap: (() -> Unit)?) = Box(Modifier.padding(top = 16.dp).fillMaxWidth().height(44.dp).then(if (onTap != null) Modifier.tap(null, 0.98f, onClick = onTap) else Modifier), Alignment.CenterStart) { Words(text, 18.sp, weight = FontWeight.SemiBold) }
    val songs = Taste.songs.value.orEmpty()
    fun you() {
        if (Taste.ready && (songs.isNotEmpty() || !Taste.songs.failed)) item("you") {
            Column {
                name(say("Cho bạn", "For you")) { Pages.open(Place("section", "foryou")) }
                if (songs.isEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { repeat(2) { Spacer(Modifier.size(132.dp).background(LocalColors.current.wait, RoundedCornerShape(16.dp))) } }
                else LazyRow(Modifier.wide(), contentPadding = PaddingValues(horizontal = PAGE_SIDE), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(songs.take(6), { _, s -> s.id }) { i, s ->
                        Column(Modifier.width(132.dp).tap("${s.title}, ${s.artist}", 0.97f, onHold = { openSongMenu(s) }) { Now.play(songs, i) }) {
                            Cover(s.thumb, 132.dp, 16.dp)
                            Words(s.title, 14.5.sp, Modifier.padding(top = 7.dp), weight = FontWeight.Medium)
                            Words(s.artist, 13.sp, color = LocalColors.current.soft)
                        }
                    }
                }
            }
        }
    }
    fun genres() {
        val list: List<Genre> = Hot.genres.value ?: return
        item("genres") {
            Row(Modifier.padding(top = 16.dp, bottom = 4.dp).fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
                Words(say("Thể loại", "Genres"), 18.sp, Modifier.weight(1f), weight = FontWeight.SemiBold)
                if (list.size > 6) Box(Modifier.height(44.dp).tap(null, onClick = onAll).padding(start = 12.dp), Alignment.Center) { Words(if (all) say("Thu gọn", "Less") else say("Tất cả", "All"), 15.sp, color = LocalColors.current.soft, weight = FontWeight.Medium) }
            }
        }
        itemsIndexed((if (all) list else list.take(6)).chunked(2), { _, p -> "bg:${p[0].params}" }, { _, _ -> "genres" }) { _, p ->
            Row(Modifier.padding(bottom = 8.dp), Arrangement.spacedBy(8.dp)) { for (g in p) GenreTile(g, Modifier.weight(1f)); if (p.size == 1) Spacer(Modifier.weight(1f)) }
        }
    }
    if (look.songsFirst) { you(); genres() } else { genres(); you() }
    val hot = week.value.orEmpty()
    if (hot.isNotEmpty()) {
        item("hot") { name("Hot", onHot) }
        itemsIndexed(hot.take(5), { _, s -> "bh:${s.id}" }, { _, _ -> "song" }) { i, s -> SongRow(s, i + 1) { Now.play(hot, i) } }
    }
}

/** Somebody on ZYX: a tap opens their page. [followers] below 0: not known. */
@Composable
internal fun PersonRow(who: Author, followers: Int) = Row(Modifier.fillMaxWidth().tap(who.name, 0.98f) { openPerson(who.id) }.padding(vertical = 8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
    val c = LocalColors.current
    PostFace(who, 50.dp)
    Column(Modifier.weight(1f)) {
        Words(who.name, 15.5.sp, weight = FontWeight.SemiBold)
        Words(listOf(if (who.tag.isEmpty()) "" else "#${who.tag}", if (followers < 0) "" else say("$followers người theo dõi", if (followers == 1) "1 follower" else "$followers followers")).filter { it.isNotEmpty() }.joinToString("  "), 13.5.sp, color = c.soft)
    }
    Icon(Glyphs.forward, 16.dp, c.soft)
}

private val WIDE = 122.dp
private val TALL = 205.dp

/** Swipe to a layout, set it up on the drawing, and the button puts it on (ZYX Lab, src/screens/SearchLayoutScreen.tsx). */
@Composable
fun SearchLookPage(onBack: () -> Unit) {
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val touch = LocalHapticFeedback.current
    val now = remember { Kept.searchLook }
    var draft by remember { mutableStateOf(now) }
    val list = rememberLazyListState(SearchLook.KINDS.indexOf(now.kind))
    val step = with(LocalDensity.current) { (WIDE + 16.dp).toPx() }
    fun place() = list.firstVisibleItemIndex + list.firstVisibleItemScrollOffset / step
    val mid by remember { derivedStateOf { place().roundToInt().coerceIn(0, 3) } }
    LaunchedEffect(Unit) { snapshotFlow { mid }.drop(1).collect { touch.performHapticFeedback(HapticFeedbackType.SegmentTick) } }
    val kind = SearchLook.KINDS[mid]
    val pick = draft.copy(kind = kind)
    val same = pick == now
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().nestedScroll(DockState.watch).verticalScroll(rememberScrollState()).padding(horizontal = PAGE_SIDE).padding(bottom = dockSpace() + 66.dp)) {
            PageHead(say("Bố cục tìm kiếm", "Search layout"), onBack)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                LazyRow(Modifier.wide(PAGE_SIDE).height(TALL + 8.dp), list, PaddingValues(horizontal = (maxWidth + PAGE_SIDE * 2 - WIDE) / 2), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically, flingBehavior = rememberSnapFlingBehavior(list)) {
                    itemsIndexed(SearchLook.KINDS) { i, k ->
                        val look = draft.copy(kind = k)
                        Spacer(
                            Modifier.size(WIDE, TALL).graphicsLayer {
                                val far = abs(place() - i).coerceAtMost(1f)
                                alpha = 1f - 0.45f * far
                                scaleX = 1f - 0.13f * far
                                scaleY = scaleX
                            }.semantics { selected = i == mid; role = Role.RadioButton }.tap(SearchLook.name(k), 0.97f) { scope.launch { list.animateScrollToItem(i) } }
                                .clip(RoundedCornerShape(18.dp)).background(if (c.style == "haze" && c.dark) Color(0xFF1A1B1F) else c.card).border(0.7.dp, c.line, RoundedCornerShape(18.dp)).drawBehind { art(look, c) },
                        )
                    }
                }
            }
            Words(SearchLook.name(kind), 19.sp, Modifier.fillMaxWidth().padding(top = 8.dp), weight = FontWeight.SemiBold, align = TextAlign.Center)
            Words(
                when (kind) {
                    "shelf" -> say("Bìa lớn, lướt từng bài", "Big covers, one swipe at a time")
                    "wall" -> say("Một bức tường ảnh bìa", "A wall of covers")
                    "list" -> say("Thấy nhiều bài nhất trên một màn", "The most songs on one screen")
                    else -> say("Bài hát và thể loại cùng một trang", "Songs and genres together")
                }, 14.sp, Modifier.fillMaxWidth(), color = c.soft, lines = 2, align = TextAlign.Center,
            )
            @Composable fun way(name: String, ways: List<Pair<String, String>>, at: String, onPick: (String) -> Unit) {
                Words(name, 14.sp, Modifier.padding(start = 14.dp, top = 18.dp, bottom = 8.dp), color = c.soft, weight = FontWeight.Medium)
                Pick2(ways, at, onPick = onPick)
            }
            if (kind == "shelf") way(say("Vị trí tab", "Tabs"), listOf("side" to say("Bên cạnh", "Side"), "top" to say("Trên đầu", "Top")), if (draft.side) "side" else "top") { draft = draft.copy(side = it == "side") }
            if (kind == "wall") way(say("Số ảnh một hàng", "Covers in a row"), listOf("2" to "2", "3" to "3"), "${draft.cols}") { draft = draft.copy(cols = it.toInt()) }
            if (kind == "browse") way(say("Hiện trước", "Shown first"), listOf("songs" to say("Cho bạn", "For you"), "genres" to say("Thể loại", "Genres")), if (draft.songsFirst) "songs" else "genres") { draft = draft.copy(songsFirst = it == "songs") }
            else way(say("Mở vào", "Opens on"), listOf("Taste" to say("Cho bạn", "For you"), "Hot" to "Hot", "Recent" to say("Gần đây", "Recent")), draft.tab) { draft = draft.copy(tab = it) }
            if (kind == "wall" || kind == "list") Column(Modifier.padding(top = 18.dp).fillMaxWidth().raised(c, RoundedCornerShape(20.dp)).padding(horizontal = 14.dp)) {
                @Composable fun line(name: String, on: Boolean, onSwitch: (Boolean) -> Unit) = Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) { Words(name, 16.sp, Modifier.weight(1f), weight = FontWeight.Medium); Switch(name, on, onSwitch) }
                if (kind == "wall") line(say("Tên bài hát", "Song names"), draft.names) { draft = draft.copy(names = it) }
                else {
                    line(say("Số thứ tự", "Numbers"), draft.numbers) { draft = draft.copy(numbers = it) }
                    line(say("Hàng gọn", "Compact rows"), draft.compact) { draft = draft.copy(compact = it) }
                }
            }
        }
        Stick(if (same) say("Đang dùng", "In use") else if (kind == now.kind) say("Dùng thay đổi này", "Use these changes") else say("Dùng ${SearchLook.name(kind)}", "Use ${SearchLook.name(kind)}"), same) { Kept.lookSearch(pick); onBack() }
    }
}

/** The wide button that stays above the dock. */
@Composable
internal fun androidx.compose.foundation.layout.BoxScope.Stick(text: String, quiet: Boolean, onTap: () -> Unit) {
    val c = LocalColors.current
    Box(
        Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = dockSpace() + 4.dp).fillMaxWidth().height(50.dp).tap(null, 0.98f, !quiet, onClick = onTap)
            .floating(c, if (c.minimal) RoundedCornerShape(16.dp) else c.pill(16.dp), if (quiet) c.float else c.accent), Alignment.Center,
    ) { Words(text, 16.sp, color = if (quiet) c.soft else c.onAccent, weight = FontWeight.Bold) }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.art(l: SearchLook, c: Colors) {
    val u = size.width / 74f
    val pic = if (c.dark) Color(0xFF4A4B53) else Color(0xFFC9CAD1)
    val low = if (c.dark) Color(0xFF33343A) else Color(0xFFE6E7EB)
    val tile = if (c.dark) Color(0xFF6A6B74) else Color(0xFF8F909B)
    val ink = c.text
    fun box(x: Float, y: Float, w: Float, h: Float, r: Float = 4f, k: Color = pic) = drawRoundRect(k, Offset(x * u, y * u), Size(w * u, h * u), CornerRadius(r * u))
    fun tabs() { box(9f, 26f, 13f, 3f, 1.5f, ink); box(26f, 26f, 9f, 3f, 1.5f); box(39f, 26f, 13f, 3f, 1.5f) }
    box(9f, 12f, 56f, 8f, 4f, low)
    when (l.kind) {
        "shelf" -> {
            if (l.side) repeat(3) { box(7f, 30f + it * 17, 3f, 11f, 1.5f, if (it > 0) pic else ink) } else tabs()
            box(if (l.side) 15f else 9f, if (l.side) 28f else 34f, 40f, 48f, 7f)
            box(if (l.side) 59f else 53f, if (l.side) 32f else 38f, 22f, 40f, 6f)
            repeat(2) { box(9f, 90f + it * 16, 11f, 11f, 3f); box(25f, 93f + it * 16, 30f, 4f, 2f) }
        }
        "wall" -> {
            tabs()
            if (l.cols == 2) repeat(6) {
                val x = 9 + (it % 2) * 29.5f
                box(x, 34f + (it / 2) * if (l.names) 33f else 30f, 26.5f, 26.5f, 5f)
                if (l.names) box(x, 63f + (it / 2) * 33, 16f, 2.5f, 1.2f)
            } else {
                val h = if (l.names) 14f else 17f
                val g = if (l.names) 22f else 19.5f
                box(9f, 34f, 36.5f, 36.5f, 5f)
                repeat(2) { box(48f, 34 + it * g, 17f, h); if (l.names) box(48f, 49.5f + it * g, 12f, 2.5f, 1.2f) }
                repeat(9) { val x = 9 + (it % 3) * 19.5f; val y = 34 + (2 + it / 3) * g; box(x, y, 17f, h); if (l.names) box(x, y + 15.5f, 12f, 2.5f, 1.2f) }
            }
        }
        "list" -> {
            tabs()
            val g = if (l.compact) 11.5f else 15.5f
            val z = if (l.compact) 8f else 11f
            val x = if (l.numbers) 16f else 9f
            repeat(if (l.compact) 8 else 6) { if (l.numbers) box(9f, 36 + it * g, 3f, z - 3, 1.5f, ink); box(x, 34 + it * g, z, z, 2.5f); box(x + z + 4, 32 + it * g + z / 2, 28f, 4f, 2f) }
        }
        else -> {
            val s = if (l.songsFirst) 28f else 70f
            val t = if (l.songsFirst) 62f else 28f
            repeat(3) { box(9f + it * 29, s, 26f, 26f, 5f) }
            repeat(4) { box(9f + (it % 2) * 30, t + (it / 2) * 18, 26.5f, 15f, 5f, tile) }
            repeat(2) { box(9f, 104f + it * 14, 10f, 10f, 3f); box(24f, 107f + it * 14, 30f, 4f, 2f) }
        }
    }
}

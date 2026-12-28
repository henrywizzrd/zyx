package com.henrywizzrd.zyx.android.ui

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.shadow
import com.henrywizzrd.zyx.android.link.Account
import coil3.request.ImageRequest
import coil3.compose.AsyncImage
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.key
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Net
import java.text.Collator

@Immutable
private data class Shelved(val key: String, val kind: String, val title: String, val sub: String, val thumb: String?)

private const val NEW = "new"
private val gridState = LazyGridState()

/** Which kind is shown: "playlist", "album", "artist", or "all". */
private var kind by mutableStateOf("playlist")

val LIKED = Color(0xFF5B3CC4)
val ONPHONE = Color(0xFF1F7A5C)
val HEARD = Color(0xFF2F5FA8)

/** The cover of a list; Liked Songs and Downloaded have a colour and a sign of their own. */
@Composable
fun ListCover(thumb: String?, kind: String, size: Dp, round: Dp) {
    if (kind == "artist") return Cover(thumb, size, size / 2)
    if (thumb != null && (kind == "local" || kind == "playlist" || kind == "album")) return Cover(thumb, size, round)
    val c = LocalColors.current
    // Paper: Liked Songs is a pink paper with a red heart
    if (c.paper && kind == "liked") return Box(Modifier.size(size).background(Color(0xFFEBCDC2), RoundedCornerShape(round)), Alignment.Center) {
        Icon(Glyphs.heartFull, size * 0.7f, Color(0xFFCF8E81))
        Icon(Glyphs.heartFull, size * 0.38f, Color(0xFFA24F4F))
    }
    val (back, sign) = when (kind) {
        "liked" -> LIKED to Glyphs.heartFull
        "downloads" -> ONPHONE to Glyphs.arrow
        "history" -> HEARD to Glyphs.song
        else -> c.wait to Glyphs.song
    }
    val grey = c.minimal && back != c.wait
    Box(Modifier.size(size).background(if (grey) c.tonal else back, RoundedCornerShape(round)), Alignment.Center) { Icon(sign, (size * 0.38f), if (grey) c.text else if (back == c.wait) c.soft else Color(0xD9FFFFFF)) }
}

/** A field to search in a page. */
@Composable
fun FindField(text: String, hint: String, onText: (String) -> Unit, modifier: Modifier = Modifier, back: Color = LocalColors.current.card, end: @Composable () -> Unit = {}) {
    val c = LocalColors.current
    val focus = LocalFocusManager.current
    Row(modifier.height(if (c.paper) 46.dp else 40.dp).then(if (c.paper) Modifier.pressed(c, CircleShape, Color(0x33000000)) else if (c.code) Modifier.pressed(c, RoundedCornerShape(12.dp)) else if (c.dot) Modifier.pressed(c, CircleShape) else Modifier.background(back, CircleShape)).padding(start = 14.dp, end = 4.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        Icon(Glyphs.find, 17.dp, c.soft)
        BasicTextField(
            text, onText, Modifier.weight(1f), textStyle = TextStyle(color = c.text, fontSize = 15.sp).face(LocalColors.current), singleLine = true, cursorBrush = SolidColor(c.accent),
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        ) { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (text.isEmpty()) Words(hint, 15.sp, color = c.soft)
                inner()
            }
        }
        if (text.isNotEmpty()) Box(Modifier.size(32.dp).tap(say("Xoá", "Clear")) { onText(""); focus.clearFocus() }, Alignment.Center) { Icon(Glyphs.clear, 18.dp, c.soft) }
        end()
    }
}

private fun kindOf(s: Shelved) = if (s.kind == "album" || s.kind == "artist") s.kind else "playlist"

/** Something of it is on the phone. */
private fun onPhone(s: Shelved, songs: Set<String>, filled: Set<String>) = s.key == "downloads" || (s.key == "liked" && Library.liked.any { it.id in songs }) || s.key.removePrefix("local:") in filled

/** Library: liked, downloaded and the listener's own playlists (ZYX Lab, src/screens/LibraryScreen.tsx). */
@Composable
fun LibraryPage() {
    val c = LocalColors.current
    var find by remember { mutableStateOf("") }
    var filled by remember { mutableStateOf<Set<String>>(emptySet()) }
    val only = Kept.onlyDownloaded || !Net.online
    LaunchedEffect(Library.downloaded, Library.playlists) { filled = Library.withDownloads() }

    val all = buildList {
        add(Shelved("liked", "liked", say("Bài hát đã thích", "Liked Songs"), songCount(Library.liked.size), null))
        if (Library.downloaded.isNotEmpty()) add(Shelved("downloads", "downloads", say("Nhạc đã tải", "Downloaded"), songCount(Library.downloaded.size), null))
        Library.playlists.forEach { add(Shelved("local:${it.id}", "local", it.title, songCount(it.count), it.thumb)) }
        Library.saved.forEach { add(Shelved("${it.kind}:${it.id}", it.kind, it.title, it.sub.ifEmpty { if (it.kind == "artist") say("Nghệ sĩ", "Artist") else "" }, it.thumb)) }
    }
    val real = remember(all, Kept.order, Kept.byName, find, only, filled, kind) {
        // the listener's own order; what is not in it yet stands first
        val place = Kept.order.withIndex().associate { (i, k) -> k to i.toFloat() }
        val own = all.withIndex().sortedBy { (i, s) -> place[s.key] ?: if (s.key == "downloads") (place["liked"] ?: -all.size.toFloat()) + 0.5f else (i - all.size).toFloat() }.map { it.value }
        val phone = Library.downloaded.mapTo(HashSet()) { it.id }
        val seen = own.filter { s -> (kind == "all" || kind == kindOf(s)) && (find.isBlank() || s.title.contains(find.trim(), true)) && (!only || onPhone(s, phone, filled)) }
        if (Kept.byName) seen.sortedWith(compareBy(Collator.getInstance()) { it.title }) else seen
    }
    var shown by remember(real) { mutableStateOf(real) }
    val movable = find.isBlank() && !Kept.byName && !only
    val order = rememberReorder(gridState, { it != NEW && it != "head" && it != "none" && it != "bar" }, { key, over ->
        shown = shown.toMutableList().apply {
            val at = indexOfFirst { it.key == key }
            val to = indexOfFirst { it.key == over }
            if (at >= 0 && to >= 0) add(to, removeAt(at))
        }
    }) { shown.map { it.key }.let { now -> Kept.reorder(now + Kept.order.filter { it !in now }) } }

    val top = tabTop(200f)
    val layout = Kept.layout
    val many = when (layout) { "list" -> 1; "covers3" -> 3; else -> 2 }
    val gap = when (layout) { "list" -> 0.dp; "columns" -> 8.dp; else -> 14.dp }
    if (c.paper) PageScene("lib", { gridState.gone() }, with(LocalDensity.current) { rowDy().toPx() }, { Pages.stack.isEmpty() })
    val ways = {
        val phone = Library.downloaded.mapTo(HashSet()) { it.id }
        val place = Kept.order.withIndex().associate { (i, k) -> k to i }
        openView(all.filter { kind == "all" || kind == kindOf(it) }.sortedBy { place[it.key] ?: -1 }) { onPhone(it, phone, filled) }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = (maxWidth - 32.dp - gap * (many - 1)) / many
        LazyVerticalGrid(
            GridCells.Fixed(many), Modifier.fillMaxSize().nestedScroll(DockState.watch).windowBehind(c.code, gridState, 1), gridState, PaddingValues(16.dp, top, 16.dp, dockSpace()),
            horizontalArrangement = Arrangement.spacedBy(gap), verticalArrangement = Arrangement.spacedBy(if (layout == "list") 4.dp else gap),
        ) {
            item("head", { GridItemSpan(maxLineSpan) }, "head") {
                Column {
                    if (c.paper) PaperProfile() else if (c.code) CodeProfile(produceState(0f, Library.recent) { value = Library.hoursThisMonth() }.value) else Profile()
                    if (!Net.online) Words(say("Không có mạng, chỉ phát được bài đã tải", "Offline, only downloaded songs can play"), 14.sp, Modifier.padding(top = 8.dp), color = c.soft, lines = 2)
                    if (c.code) Row(Modifier.padding(top = 8.dp, bottom = 6.dp), Arrangement.spacedBy(6.dp)) {
                        PathBar(kindName(kind), find, { find = it }, Modifier.weight(1f))
                        for ((k, sign, name) in KINDS()) Square(sign, name, kind == k) { kind = if (kind == k) "all" else k }
                    } else Row(Modifier.padding(top = 14.dp, bottom = if (layout == "list") 6.dp else 2.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                        FindField(find, nameOf(Tab.Search), { find = it }, Modifier.weight(1f)) {
                            Box(Modifier.size(32.dp).tap(say("Kiểu xem", "Library view"), onClick = ways), Alignment.Center) { Icon(Glyphs.filter, 20.dp, if (Kept.byName || Kept.onlyDownloaded) c.accent else c.text) }
                        }
                        for ((k, sign, name) in KINDS()) {
                            val on = kind == k
                            Box(Modifier.size(if (c.paper) 46.dp else 40.dp).semantics { selected = on }.tap(name) { kind = if (on) "all" else k }.then(if (c.paper) Modifier.floating(c, RoundedCornerShape(17.dp), if (on) c.accent else c.float) else if (c.minimal) Modifier.background(if (on) c.tonal else Color.Transparent, RoundedCornerShape(13.dp)) else if (on) Modifier.background(c.accent, CircleShape) else Modifier.raised(c, CircleShape)), Alignment.Center) { Icon(sign, 21.dp, if (on && !c.minimal) c.onAccent else c.text) }
                        }
                    }
                }
            }
            if (c.code) item("bar", { GridItemSpan(maxLineSpan) }, "bar") {
                Column(Modifier.wide(8.dp)) {
                    WinBar(kindName(kind), when (kind) { "album" -> Glyphs.albums; "artist" -> Glyphs.artists; else -> Glyphs.playlists }) {
                        Words(say("${shown.size} mục", "${shown.size} items"), 13.sp, color = c.soft)
                        Box(Modifier.size(30.dp).tap(say("Kiểu xem", "Library view"), onClick = ways), Alignment.Center) { Icon(Glyphs.filter, 20.dp, if (Kept.byName || Kept.onlyDownloaded) c.accent else c.text) }
                    }
                }
            }
            if (shown.isEmpty()) item("none", { GridItemSpan(maxLineSpan) }, "none") { Note(if (find.isNotBlank()) say("Không có kết quả", "No results") else if (kind == "album" && !only) say("Chưa giữ album nào", "No albums kept yet") else if (kind == "artist" && !only) say("Chưa theo dõi nghệ sĩ nào", "You follow no artists yet") else say("Chưa tải bài nào về máy", "Nothing is downloaded yet")) }
            items(shown, { it.key }, contentType = { layout }) { s ->
                Box((if (order.held == s.key) Modifier else Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)).carried(order, s.key)) {
                    Shelf(s, layout, w, Modifier.tap(s.title, 0.97f) { Pages.open(if (s.kind == "liked" || s.kind == "downloads") Place(s.kind) else Place(s.kind, s.key.substringAfter(':')).named(s.title, s.thumb)) }.lifts(order, s.key, movable))
                }
            }
            if (find.isBlank() && !only && (kind == "playlist" || kind == "all")) item(NEW, contentType = layout) {
                Box(Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)) {
                    Shelf(Shelved(NEW, NEW, say("Playlist mới", "New playlist"), say("Tạo mới", "Create"), null), layout, w, Modifier.tap(say("Playlist mới", "New playlist"), 0.97f) { openAddPlaylist() })
                }
            }
        }
        val looks = Account.looks
        TabTop(if (c.code) looks?.let { "${it.name}@zyx" } ?: nameOf(Tab.Library) else looks?.let { "${it.name} #${it.tag}" } ?: Account.me?.username ?: nameOf(Tab.Library), { if (gridState.firstVisibleItemIndex > 0) 100_000 else gridState.firstVisibleItemScrollOffset }, pic = !(c.paper && c.scene == "sea"))
    }
}

private fun KINDS() = listOf(Triple("playlist", Glyphs.playlists, "Playlist"), Triple("album", Glyphs.albums, "Album"), Triple("artist", Glyphs.artists, say("Nghệ sĩ", "Artists")))
private fun kindName(k: String) = KINDS().firstOrNull { it.first == k }?.third ?: nameOf(Tab.Library)

/** Paper: the profile stands where the picture meets the first sheet, without a cover photo. */
@Composable
private fun PaperProfile() {
    val c = LocalColors.current
    val ink = c.ink ?: return
    val s = paperScale()
    val hours by produceState(0f, Library.recent) { value = Library.hoursThisMonth() }
    LaunchedEffect(Account.me, Net.online) { if (Net.online) Account.readFollows() }
    Row(Modifier.fillMaxWidth().height((90 * s).dp)) {
        Box(Modifier.size((86 * s).dp).tap(say("Hồ sơ", "Profile"), 0.95f) { openMe() }.shadow(9.dp, CircleShape).background(ink.card, CircleShape).padding((if (Kept.worn == null) 4 * s else 0f).dp), Alignment.Center) { Avatar(((if (Kept.worn == null) 78 else 86) * s).dp, Kept.worn) }
        Row(Modifier.weight(1f).padding(start = 14.dp, top = (44 * s).dp), Arrangement.SpaceBetween) {
            Column {
                Words(say("${neat(hours)} giờ", "${neat(hours)} hours"), 16.sp, weight = FontWeight.Bold)
                Words(say("tháng này", "this month"), 14.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                for ((n, name) in listOf(Account.follows?.first to say("người theo dõi", "followers"), Account.follows?.second to say("đang theo dõi", "following"))) Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Words(n?.toString() ?: "–", 16.sp, weight = FontWeight.Bold)
                    Words(name, 14.sp)
                }
            }
        }
    }
}

/** How far the grid has been scrolled as long as its first item is there; very far after that. */
fun LazyGridState.gone(): Float = layoutInfo.visibleItemsInfo.firstOrNull()?.let { if (it.index == 0) -it.offset.y.toFloat() else 100_000f } ?: 0f

/** The listener's own cover and picture on top of Library, the hours of this month and who follows whom. */
@Composable
private fun Profile() {
    val c = LocalColors.current
    val context = LocalContext.current
    val looks = Account.looks
    val hours by produceState(0f, Library.recent) { value = Library.hoursThisMonth() }
    LaunchedEffect(Account.me, Net.online) { if (Net.online) Account.readFollows() }
    Box(Modifier.padding(top = 2.dp).fillMaxWidth()) {
        Column {
            Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(28.dp)).background(LocalColors.current.mono(Color(looks?.wall ?: 0xFF3B2E8F)))) {
                if (looks?.cover != null) {
                    AsyncImage(remember(looks.cover) { ImageRequest.Builder(context).data(looks.cover).size(1080).build() }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, colorFilter = LocalColors.current.picture)
                    Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color(0x80000000))))
                }
                val n = Math.round(hours * 10) / 10f
                val shown = if (n % 1f == 0f) "${n.toInt()}" else "$n"
                Words(say("$shown giờ nghe tháng này", "$shown hours this month"), 14.sp, Modifier.align(Alignment.BottomStart).padding(start = 132.dp, end = 14.dp, bottom = 12.dp), color = Color.White, weight = FontWeight.SemiBold)
            }
            Row(Modifier.padding(top = 8.dp, end = 14.dp).fillMaxWidth().height(44.dp), Arrangement.spacedBy(22.dp, Alignment.End)) {
                for ((n, name) in listOf(Account.follows?.first to say("người theo dõi", "followers"), Account.follows?.second to say("đang theo dõi", "following"))) Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Words(n?.toString() ?: "–", 17.sp, weight = FontWeight.ExtraBold)
                    Words(name, 12.sp, color = c.soft)
                }
            }
        }
        Box(Modifier.padding(start = 24.dp, top = 88.dp).size(96.dp).tap(say("Hồ sơ", "Profile"), 0.95f) { openMe() }) { Avatar(96.dp, Kept.worn) }
    }
}

@Composable
private fun Shelf(s: Shelved, layout: String, w: Dp, modifier: Modifier) {
    val c = LocalColors.current
    when (layout) {
        "list" -> Row(modifier.fillMaxWidth().padding(vertical = 6.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Face(s, 56.dp, 12.dp)
            Column(Modifier.weight(1f)) {
                Words(s.title, 16.sp, weight = FontWeight.SemiBold)
                Words(s.sub, 13.sp, color = c.soft)
            }
        }
        "columns" -> Row(modifier.fillMaxWidth().height(62.dp).tile(c, RoundedCornerShape(if (c.code) 13.dp else 18.dp), if (c.code) Mint.block else c.card, s.key.hashCode()).padding(6.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            Face(s, 50.dp, 12.dp)
            Column(Modifier.weight(1f)) {
                Words(s.title, 13.sp, weight = FontWeight.Bold)
                Words(s.sub, 11.5.sp, color = c.soft)
            }
        }
        else -> Column(modifier.fillMaxWidth()) {
            Face(s, w, 16.dp)
            Words(s.title, 14.sp, Modifier.padding(top = 8.dp), weight = FontWeight.Bold)
            Words(s.sub, 12.sp, color = c.soft, weight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Face(s: Shelved, size: Dp, round: Dp) {
    if (s.kind != NEW) return ListCover(s.thumb, s.kind, size, round)
    val c = LocalColors.current
    Box(
        Modifier.size(size).drawBehind {
            val line = 1.5.dp.toPx()
            drawRoundRect(c.soft.copy(alpha = 0.45f), androidx.compose.ui.geometry.Offset(line / 2, line / 2), androidx.compose.ui.geometry.Size(this.size.width - line, this.size.height - line), CornerRadius(round.toPx()), Stroke(line, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))))
        },
        Alignment.Center,
    ) { Icon(Glyphs.plus, if (size > 80.dp) 30.dp else 22.dp, c.text) }
}

private val Ease = androidx.compose.animation.core.CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Library view (ZYX Lab, src/components/LibraryView.tsx): the order, the layout and "downloaded only", with a small copy of
 * the library that rearranges as they are chosen.
 */
private fun openView(items: List<Shelved>, onPhone: (Shelved) -> Boolean) = Popup.open {
    PopTitle(say("Xem thư viện", "Library view"))
    val c = LocalColors.current
    val list = (if (Kept.onlyDownloaded) items.filter(onPhone) else items).let { if (Kept.byName) it.sortedWith(compareBy(Collator.getInstance()) { s -> s.title }) else it }.take(9)
    val pool = remember { LinkedHashSet<String>() }.apply { list.forEach { add(it.key) } }.toList()
    BoxWithConstraints(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp).fillMaxWidth().height(264.dp).clipToBounds().clearAndSetSemantics { }) {
        val way = Kept.layout
        val w = maxWidth
        for (s in pool.mapNotNull { k -> items.firstOrNull { it.key == k } }) key(s.key) {
            val at = list.indexOfFirst { it.key == s.key }
            val i = at.coerceAtLeast(0)
            val n = when (way) { "list" -> 1; "covers3" -> 3; else -> 2 }
            val wide = (w - 10.dp * (n - 1)) / n
            val covers = way == "covers2" || way == "covers3"
            val x by animateDpAsState((wide + 10.dp) * (i % n), tween(420, easing = Ease), label = "x")
            val y by animateDpAsState(when (way) { "list" -> 60.dp * i; "columns" -> 68.dp * (i / 2); else -> (wide + 10.dp) * (i / n) }, tween(420, easing = Ease), label = "y")
            val seen by animateFloatAsState(if (at < 0) 0f else 1f, tween(200), label = "seen")
            Row(
                Modifier.graphicsLayer { translationX = x.toPx(); translationY = y.toPx(); alpha = seen }.width(wide)
                    .then(if (way == "columns") Modifier.background(c.fill, RoundedCornerShape(18.dp)) else Modifier).padding(if (covers) 0.dp else 6.dp),
                Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
            ) {
                ListCover(s.thumb, s.kind, if (covers) wide else 46.dp, if (covers) 18.dp else 13.dp)
                if (!covers) Column(Modifier.weight(1f)) {
                    Words(s.title, 15.sp, weight = FontWeight.SemiBold)
                    Words(s.sub, 13.sp, Modifier.padding(top = 1.dp), color = c.soft)
                }
            }
        }
        if (list.isEmpty()) Words(say("Không có kết quả", "No results"), 15.sp, Modifier.align(Alignment.Center), color = c.soft)
        Spacer(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(64.dp).background(Brush.verticalGradient(listOf(c.sheet.copy(alpha = 0f), c.sheet))))
    }
    Spacer(Modifier.height(4.dp))
    PopWords(listOf(false to say("Của tôi", "My order"), true to "A–Z"), Kept.byName) { Kept.sortByName(it) }
    PopWords(listOf("columns" to say("Ô", "Tiles"), "list" to say("Hàng", "Rows"), "covers2" to say("Bìa to", "Big"), "covers3" to say("Bìa nhỏ", "Small")), Kept.layout) { Kept.chooseLayout(it) }
    PopSwitch(say("Chỉ hiện bài đã tải", "Downloaded only"), Kept.onlyDownloaded) { Kept.showDownloaded(it) }
    Spacer(Modifier.height(14.dp))
}

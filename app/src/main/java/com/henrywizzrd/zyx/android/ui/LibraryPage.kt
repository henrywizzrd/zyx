package com.henrywizzrd.zyx.android.ui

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
import androidx.compose.foundation.background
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
    val (back, sign) = when (kind) {
        "liked" -> LIKED to Glyphs.heartFull
        "downloads" -> ONPHONE to Glyphs.arrow
        "history" -> HEARD to Glyphs.song
        else -> c.wait to Glyphs.song
    }
    Box(Modifier.size(size).background(back, RoundedCornerShape(round)), Alignment.Center) { Icon(sign, (size * 0.38f), if (back == c.wait) c.soft else Color(0xD9FFFFFF)) }
}

/** A field to search in a page. */
@Composable
fun FindField(text: String, hint: String, onText: (String) -> Unit, modifier: Modifier = Modifier, back: Color = LocalColors.current.card, end: @Composable () -> Unit = {}) {
    val c = LocalColors.current
    val focus = LocalFocusManager.current
    Row(modifier.height(40.dp).background(back, CircleShape).padding(start = 14.dp, end = 4.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        Icon(Glyphs.find, 17.dp, c.soft)
        BasicTextField(
            text, onText, Modifier.weight(1f), textStyle = TextStyle(color = c.text, fontSize = 15.sp), singleLine = true, cursorBrush = SolidColor(c.accent),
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
        val seen = own.filter { s ->
            (kind == "all" || kind == (if (s.kind == "album" || s.kind == "artist") s.kind else "playlist")) && (find.isBlank() || s.title.contains(find.trim(), true)) && (!only || s.key == "downloads" || (s.key == "liked" && Library.liked.any { it.id in phone }) || s.key.removePrefix("local:") in filled)
        }
        if (Kept.byName) seen.sortedWith(compareBy(Collator.getInstance()) { it.title }) else seen
    }
    var shown by remember(real) { mutableStateOf(real) }
    val movable = find.isBlank() && !Kept.byName && !only
    val order = rememberReorder(gridState, { it != NEW && it != "head" && it != "none" }, { key, over ->
        shown = shown.toMutableList().apply {
            val at = indexOfFirst { it.key == key }
            val to = indexOfFirst { it.key == over }
            if (at >= 0 && to >= 0) add(to, removeAt(at))
        }
    }) { shown.map { it.key }.let { now -> Kept.reorder(now + Kept.order.filter { it !in now }) } }

    val top = tabTop()
    val layout = Kept.layout
    val many = when (layout) { "list" -> 1; "covers3" -> 3; else -> 2 }
    val gap = when (layout) { "list" -> 0.dp; "columns" -> 8.dp; else -> 14.dp }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = (maxWidth - 32.dp - gap * (many - 1)) / many
        LazyVerticalGrid(
            GridCells.Fixed(many), Modifier.fillMaxSize().nestedScroll(DockState.watch), gridState, PaddingValues(16.dp, top, 16.dp, dockSpace()),
            horizontalArrangement = Arrangement.spacedBy(gap), verticalArrangement = Arrangement.spacedBy(if (layout == "list") 4.dp else gap),
        ) {
            item("head", { GridItemSpan(maxLineSpan) }, "head") {
                Column {
                    Profile()
                    if (!Net.online) Words(say("Không có mạng, chỉ phát được bài đã tải", "Offline, only downloaded songs can play"), 14.sp, Modifier.padding(top = 8.dp), color = c.soft, lines = 2)
                    Row(Modifier.padding(top = 14.dp, bottom = if (layout == "list") 6.dp else 2.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                        FindField(find, nameOf(Tab.Search), { find = it }, Modifier.weight(1f)) {
                            Box(Modifier.size(32.dp).tap(say("Kiểu xem", "Library view")) { openView() }, Alignment.Center) { Icon(Glyphs.filter, 20.dp, if (Kept.byName || Kept.onlyDownloaded) c.accent else c.text) }
                        }
                        for ((k, sign, name) in listOf(Triple("playlist", Glyphs.playlists, "Playlist"), Triple("album", Glyphs.albums, "Album"), Triple("artist", Glyphs.artists, say("Nghệ sĩ", "Artists")))) {
                            val on = kind == k
                            Box(Modifier.size(40.dp).semantics { selected = on }.tap(name) { kind = if (on) "all" else k }.background(if (on) c.accent else c.card, CircleShape), Alignment.Center) { Icon(sign, 21.dp, if (on) c.onAccent else c.text) }
                        }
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
                    Shelf(Shelved(NEW, NEW, say("Playlist mới", "New playlist"), say("Tạo mới", "Create"), null), layout, w, Modifier.tap(say("Playlist mới", "New playlist"), 0.97f) { openNewPlaylist() })
                }
            }
        }
        val looks = Account.looks
        TabTop(looks?.let { "${it.name} #${it.tag}" } ?: Account.me?.username ?: nameOf(Tab.Library), { if (gridState.firstVisibleItemIndex > 0) 100_000 else gridState.firstVisibleItemScrollOffset })
    }
}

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
            Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(28.dp)).background(Color(looks?.wall ?: 0xFF3B2E8F))) {
                if (looks?.cover != null) {
                    AsyncImage(remember(looks.cover) { ImageRequest.Builder(context).data(looks.cover).size(1080).build() }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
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
        Box(Modifier.padding(start = 24.dp, top = 88.dp).size(96.dp).tap(say("Tài khoản", "Account"), 0.95f) { Pages.open(Place("account")) }) { Avatar(96.dp, rememberStreak().ring) }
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
        "columns" -> Row(modifier.fillMaxWidth().height(62.dp).background(c.card, RoundedCornerShape(18.dp)).padding(6.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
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

/** Order, layout and "downloaded only"; the page behind changes as they are chosen. */
private fun openView() = Popup.open {
    val c = LocalColors.current
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp), Arrangement.spacedBy(10.dp)) {
        Title(say("Kiểu xem", "Library view"))
        Words(say("Sắp xếp", "Sort"), 14.sp, color = c.soft, weight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Choice(say("Thứ tự của bạn", "My order"), !Kept.byName, Modifier.weight(1f)) { Kept.sortByName(false) }
            Choice("A–Z", Kept.byName, Modifier.weight(1f)) { Kept.sortByName(true) }
        }
        Words(say("Cách hiện", "Layout"), 14.sp, Modifier.padding(top = 6.dp), color = c.soft, weight = FontWeight.SemiBold)
        for (row in listOf(listOf("covers2" to say("Bìa lớn", "Big covers"), "covers3" to say("Bìa nhỏ", "Small covers")), listOf("columns" to say("Ô", "Tiles"), "list" to say("Danh sách", "List")))) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { for ((id, name) in row) Choice(name, Kept.layout == id, Modifier.weight(1f)) { Kept.chooseLayout(id) } }
        }
        Row(Modifier.padding(top = 6.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val name = say("Chỉ hiện nhạc đã tải", "Downloaded only")
            Words(name, 16.sp, Modifier.weight(1f), weight = FontWeight.Medium)
            Switch(name, Kept.onlyDownloaded) { Kept.showDownloaded(it) }
        }
    }
}

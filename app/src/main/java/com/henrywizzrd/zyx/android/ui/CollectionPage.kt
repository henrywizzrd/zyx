package com.henrywizzrd.zyx.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.keep.Placed
import com.henrywizzrd.zyx.android.keep.Places
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Hot
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val GREY = Color(0xFFA9A6B8)
private val PANE = Color(0xB8282438)
private val TICK = Color(0xFF34C759)

/**
 * My Collection (ZYX Lab, src/screens/MyCollectionScreen.tsx): a globe that fills the screen, covered in cards. "+" opens
 * the Library; an empty card is filled right there; a filled one shows large; holding a list shows its songs; in Edit one
 * item is tapped, then its new place.
 */
@Composable
fun CollectionPage(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val touch = LocalHapticFeedback.current
    val globe = remember { Globe(scope) }
    val picture = remember { GlobePicture(scope, globe) }
    DisposableEffect(Unit) { onDispose { picture.close() } }
    val items = Places.slots
    var editing by remember { mutableStateOf(false) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var target by remember { mutableStateOf<Int?>(null) } // the empty place a tap chose to fill
    var settled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        Account.readCollection()
    }
    LaunchedEffect(items) {
        if (!settled) delay(420) // the page slides in first
        settled = true
        picture.sync(items)
    }
    val tall = LocalConfiguration.current.screenHeightDp

    fun full() = Popup.open(dark = true) { close ->
        Dots()
        PopTitle(say("Đã chạm giới hạn My Collection", "My Collection has reached its limit"), say("Cả ${items.size} chỗ đều có bài. Lấy bớt một bài ra để có chỗ.", "All ${items.size} places are taken. Take something out to make room."), 22.dp)
        PopButtons(Btn(say("Để sau", "Not now")) { close() }, Btn(say("Lấy bớt", "Make room")) { close.then { editing = true } }, top = 24.dp)
    }

    /** The globe stays where it is: a free card right where one looks rises, turns into the song and sinks back. Again takes it out. */
    fun add(p: Placed, close: Close) {
        val has = Places.where(p)
        touch.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (has >= 0) return Places.takeOut(has)
        val free = Places.free
        if (free.isEmpty()) return close.then { full() }
        val at = target?.takeIf { it in free } ?: globe.nearest(free, tall * 0.3f)
        target = null
        picture.wait(at)
        Places.put(at, p)
    }

    fun library() = Popup.open(fixed = true, dark = true, shade = false) { close -> PlaceShelf(target != null, { add(it, close) }) { target = null } }

    fun show(at: Int, p: Placed) = Popup.open(hero = p.thumb != null, dark = true) { close ->
        val sub = if (p.song != null) p.sub else listOf(if (p.album) "Album" else "Playlist", counted(p.sub)).filter { it.isNotEmpty() }.joinToString(", ")
        if (p.thumb != null) {
            PopHero(p.thumb, minOf(320, (tall * 0.38f).toInt()).dp)
            Box(Modifier.lifted(22.dp)) { PopTitle(p.title, sub, 0.dp) }
        } else PopTitle(p.title, sub, 36.dp)
        Spacer(Modifier.height(12.dp))
        PopRow(say("Chuyển sang chỗ khác", "Move to another place")) { close.then { editing = true; picked = at } }
        PopRow(say("Lấy ra khỏi bộ sưu tập", "Take out of My Collection"), danger = true) { close.then { Places.takeOut(at) } }
        PopButtons(null, Btn(if (p.song != null) say("Phát", "Play") else say("Mở", "Open")) { close.then { open(p) } }, top = 12.dp)
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF07060B))) {
        GlobeView(
            globe, if (editing) picked else target, !Sheet.up,
            onTap = { at ->
                val p = Places.slots[at]
                val from = picked
                touch.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                when {
                    editing && from == null -> if (p != null) picked = at
                    editing -> {
                        if (from != null && from != at) {
                            Places.swap(from, at)
                            globe.pop(at)
                        }
                        picked = null
                    }
                    else -> {
                        if (p == null) target = at
                        globe.face(at, if (p == null) tall * 0.24f else 0f) // over the Library sheet
                        scope.launch {
                            delay(if (p == null) 260 else 320)
                            if (!Popup.up) if (p == null) library() else show(at, p)
                        }
                    }
                }
            },
            onHold = { at ->
                val p = Places.slots[at]
                if (!editing && p != null && p.song == null) {
                    touch.performHapticFeedback(HapticFeedbackType.LongPress)
                    globe.face(at)
                    openPlacedList(p)
                }
            },
        )
        val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        Spacer(Modifier.fillMaxWidth().height(top + 150.dp).background(Brush.verticalGradient(listOf(Color(0xEB07060B), Color(0x0007060B)))))
        CompositionLocalProvider(LocalColors provides LocalColors.current.night()) {
            Row(Modifier.padding(start = 16.dp, end = 16.dp, top = top + 8.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Pane(say("Quay lại", "Back"), Modifier.size(40.dp), onTap = onBack) { Icon(Glyphs.back, 22.dp, Color.White) }
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Words("My Collection", 24.sp, color = Color.White, weight = FontWeight.ExtraBold)
                    Words(say("${Places.count} / ${items.size}", "${Places.count} of ${items.size}"), 13.sp, color = GREY)
                }
                Pane(null, Modifier.height(40.dp), editing, { editing = !editing; picked = null; target = null }) {
                    Words(if (editing) say("Xong", "Done") else say("Sửa", "Edit"), 15.sp, Modifier.padding(horizontal = 16.dp), color = if (editing) Color(0xFF111111) else Color.White, weight = FontWeight.SemiBold)
                }
                Spacer(Modifier.width(8.dp))
                Pane(say("Thêm từ Thư viện", "Add from Library"), Modifier.size(40.dp), true, { target = null; library() }) { Icon(Glyphs.plus, 24.dp, Color(0xFF111111)) }
            }
            if (editing) Box(Modifier.align(Alignment.TopCenter).padding(top = top + 70.dp).background(Color(0xC714121E), RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 8.dp)) {
                Words(say("Chạm một mục rồi chạm chỗ mới của nó", "Tap an item, then tap its new place"), 12.sp, color = Color(0xFFD6D3E2), weight = FontWeight.Medium)
            }
        }
    }
    BackHandler(editing && Pages.stack.lastOrNull()?.kind == "collection" && !Popup.up && !Sheet.up && !Drawer.up) {
        editing = false
        picked = null
    }
}

@Composable
private fun Pane(label: String?, modifier: Modifier, on: Boolean = false, onTap: () -> Unit, inside: @Composable () -> Unit) =
    Box(modifier.tap(label, onClick = onTap).background(if (on) Color.White else PANE, CircleShape).border(0.5.dp, Color(0x24FFFFFF), CircleShape), Alignment.Center) { inside() }

/** One dot per place, all lit. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.Dots() = FlowRow(Modifier.padding(top = 46.dp).align(Alignment.CenterHorizontally).width(280.dp), Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally), Arrangement.spacedBy(7.dp)) {
    repeat(Places.spots.size) { Spacer(Modifier.size(13.dp).background(LocalColors.current.accent, CircleShape)) }
}

/** A number of songs as ZYX Lab keeps it, or words as they are. */
private fun counted(s: String) = s.toIntOrNull()?.let(::songCount) ?: s

private fun open(p: Placed) {
    val song = p.song
    when {
        song != null -> Now.play(listOf(song), 0)
        p.source == "liked" -> Pages.open(Place("liked"))
        p.source == "local" -> Pages.open(Place("local", p.id).named(p.title, p.thumb))
        else -> Pages.open(Place(if (p.album) "album" else "playlist", p.id).named(p.title, p.thumb))
    }
}

/** The Library to pick from: a tap opens a list, holding it puts the whole list on the globe; a song's plus turns into a tick. */
@Composable
private fun ColumnScope.PlaceShelf(forPlace: Boolean, onAdd: (Placed) -> Unit, onGone: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val touch = LocalHapticFeedback.current
    DisposableEffect(Unit) { onDispose(onGone) }
    var inside by remember { mutableStateOf<Placed?>(null) }
    BackHandler(inside != null) { inside = null }
    val forThis = remember { forPlace }
    val lists = remember(Library.playlists, Library.saved, Library.liked) {
        buildList {
            add(Placed.list("liked", false, "liked", say("Bài hát đã thích", "Liked Songs"), Library.liked.firstOrNull()?.thumb, "${Library.liked.size}"))
            for (p in Library.playlists) add(Placed.list("local", false, p.id, p.title, p.thumb, "${p.count}"))
            for (s in Library.saved) if (s.kind == "album" || s.kind == "playlist") add(Placed.list("yt", s.kind == "album", s.id, s.title, s.thumb, s.sub))
        }
    }
    val at = inside
    val songs by produceState<List<Song>?>(null, at?.key) { value = null; if (at != null) value = songsOf(at) }
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 26.dp), verticalAlignment = Alignment.CenterVertically) {
        if (at != null) Box(Modifier.size(36.dp).tap(say("Thư viện", "Library")) { inside = null }, Alignment.CenterStart) { Icon(Glyphs.back, 22.dp, c.text) }
        Words(at?.title ?: say("Thư viện", "Library"), 22.sp, Modifier.weight(1f), weight = FontWeight.ExtraBold)
    }
    Words(
        if (at != null) say("${songs?.size ?: 0} bài, bấm + để thêm", "${songs?.size ?: 0} songs, tap + to add one")
        else if (forThis) say("Chọn cho chỗ này. Giữ playlist để thêm cả playlist", "Pick something for this place. Hold a playlist to add it whole")
        else say("Chạm playlist để xem bài, giữ để thêm cả playlist", "Tap a playlist to see its songs, hold to add the whole playlist"),
        13.sp, Modifier.padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 8.dp), color = c.soft, lines = 2,
    )
    LazyColumn(Modifier.fillMaxWidth().height((LocalConfiguration.current.screenHeightDp * 0.56f).dp).padding(horizontal = 20.dp)) {
        if (at == null) items(lists, { it.key }) { p ->
            val has = Places.slots.any { it?.key == p.key }
            Row(
                Modifier.fillMaxWidth().tap(null, 0.98f, onHold = { touch.performHapticFeedback(HapticFeedbackType.LongPress); onAdd(p) }) { if (p.source == "yt") context.toast(say("Giữ để thêm cả mục này", "Hold to add this one")) else inside = p }.padding(vertical = 8.dp),
                Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
            ) {
                ListCover(p.thumb, if (p.source == "yt") "playlist" else p.source, 52.dp, 10.dp)
                Column(Modifier.weight(1f)) {
                    Words(p.title, 16.sp, weight = FontWeight.SemiBold)
                    Words(listOf(if (p.album) "Album" else "Playlist", counted(p.sub), if (has) say("đã có trong Collection", "in Collection") else "").filter { it.isNotEmpty() }.joinToString(", "), 13.sp, color = c.soft)
                }
                if (has) Icon(Glyphs.tick, 20.dp, TICK) else if (p.source != "yt") Icon(Glyphs.forward, 18.dp, c.soft)
            }
        } else {
            val list = songs
            if (list != null && list.isEmpty()) item { Words(say("Chưa có bài nào ở đây", "No songs here yet"), 14.sp, Modifier.fillMaxWidth().padding(40.dp), color = c.soft, align = TextAlign.Center) }
            itemsIndexed(list.orEmpty(), { i, s -> "${s.id}:$i" }) { _, s ->
                val has = Places.slots.any { it?.key == "song:${s.id}" }
                Row(Modifier.fillMaxWidth().tap(null, 0.98f) { onAdd(Placed.of(s)) }.padding(vertical = 8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Cover(s.thumb, 52.dp, 10.dp)
                    Column(Modifier.weight(1f)) {
                        Words(s.title, 16.sp, weight = FontWeight.SemiBold)
                        Words(s.artist, 13.sp, color = c.soft)
                    }
                    Box(Modifier.size(32.dp).background(if (has) TICK else c.fill, CircleShape), Alignment.Center) { Icon(if (has) Glyphs.tick else Glyphs.plus, 18.dp, if (has) Color.White else c.text) }
                }
            }
        }
    }
}

private suspend fun songsOf(p: Placed): List<Song>? = when (p.source) {
    "liked" -> Library.liked
    "local" -> Library.entries(p.id).map { it.song }
    else -> Hot.list(if (p.album) "album" else "playlist", p.id).let { it.load(); it.value?.songs }
}

/** A list held on the globe: its songs in the middle of the screen; a tap plays one with the rest after it. */
private fun openPlacedList(p: Placed) = Popup.card(dark = true) { close ->
    val c = LocalColors.current
    val got by produceState<Pair<Boolean, List<Song>?>>(false to null) { value = true to songsOf(p) }
    val songs = got.second.orEmpty()
    fun play(i: Int) = close.then { Now.play(songs, i) }
    Column(Modifier.widthIn(max = 420.dp).fillMaxWidth(0.94f).heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.68f).dp).clip(RoundedCornerShape(32.dp)).background(c.sheet).padding(start = 12.dp, end = 12.dp, top = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, bottom = 12.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            ListCover(p.thumb, if (p.source == "yt") "playlist" else p.source, 64.dp, 14.dp)
            Column(Modifier.weight(1f)) {
                Words(p.title, 18.sp, weight = FontWeight.SemiBold, lines = 2)
                Words(if (songs.isNotEmpty()) songCount(songs.size) else if (p.album) "Album" else "Playlist", 13.sp, color = c.soft)
            }
            if (songs.isNotEmpty()) Box(Modifier.size(44.dp).tap(say("Phát", "Play")) { play(0) }.background(Color.White, CircleShape), Alignment.Center) { Icon(Glyphs.play, 20.dp, Color(0xFF111111)) }
        }
        when {
            !got.first -> Box(Modifier.fillMaxWidth().padding(28.dp), Alignment.Center) { Waiting(24.dp, c.soft) }
            songs.isEmpty() -> Words(if (got.second == null) say("Không tải được. Thử lại nhé", "Couldn't load this. Please try again") else say("Chưa có bài nào trong mục này", "No songs in here yet"), 14.sp, Modifier.fillMaxWidth().padding(28.dp), color = c.soft, align = TextAlign.Center)
            else -> LazyColumn {
                itemsIndexed(songs, { i, s -> "${s.id}:$i" }) { i, s ->
                    Row(Modifier.fillMaxWidth().tap(null, 0.98f) { play(i) }.padding(horizontal = 4.dp, vertical = 6.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                        Cover(s.thumb, 44.dp, 8.dp)
                        Column(Modifier.weight(1f)) {
                            Words(s.title, 15.sp, color = if (Now.song?.id == s.id) Color(0xFF8BE0A4) else c.text, weight = FontWeight.Medium)
                            Words(s.artist, 12.sp, color = c.soft)
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

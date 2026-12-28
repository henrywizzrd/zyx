package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.henrywizzrd.zyx.android.link.Author
import com.henrywizzrd.zyx.android.link.Feed
import com.henrywizzrd.zyx.android.link.People
import com.henrywizzrd.zyx.android.link.Card
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.link.Found
import com.henrywizzrd.zyx.android.link.Hot
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.link.Taste
import com.henrywizzrd.zyx.android.link.Typing
import com.henrywizzrd.zyx.android.keep.Fetched
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.play.Downloads
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.util.Locale

private enum class Shelf { Taste, Hot, Recent, Genres }
private enum class Kind { all, song, album, artist, youtube, people }

/** Kept outside the page: another tab and back finds it as it was. */
private object Search {
    var text by mutableStateOf("")
    var asked by mutableStateOf<String?>(null) // what was searched; null while typing or before
    var kind by mutableStateOf(Kind.all)
    var shelf by mutableStateOf(Shelf.valueOf(Kept.searchLook.tab))
    var allGenres by mutableStateOf(false)
    var people by mutableStateOf<List<Pair<Author, Int>>?>(null)
    var typing by mutableStateOf<Typing?>(null)
    var found by mutableStateOf<Found?>(null)
    var foundFor: Pair<String, Kind>? = null
    var failed by mutableStateOf(false)
    var turn by mutableStateOf(0) // "try again"
    val list = LazyListState()

    fun ask(q: String) {
        val t = q.trim()
        if (t.isEmpty()) return
        if (openLink(t)) { // a playlist somebody sent: straight to its page
            type("")
            return
        }
        text = t
        asked = t
        Kept.searchedFor(t)
    }

    fun type(t: String) {
        text = t
        asked = null
        if (t.isBlank()) typing = null
    }
}

/** Search, laid out like the List of ZYX Lab (src/components/search/SearchDiscover.tsx). */
@Composable
fun SearchPage() {
    val c = LocalColors.current
    val focus = LocalFocusManager.current
    val s = Search
    var focused by remember { mutableStateOf(false) }
    val look = Kept.searchLook
    LaunchedEffect(look.kind, look.tab) { s.shelf = Shelf.valueOf(look.tab) }

    val week = Hot.week(Kept.country)
    if (look.kind == "browse") LaunchedEffect(week, Net.online) {
        week.load()
        if (Taste.ready) Taste.songs.load()
        Hot.genres.load()
    }
    LaunchedEffect(s.shelf, week, Net.online) {
        when (s.shelf) {
            Shelf.Taste -> if (Taste.ready) Taste.songs.load()
            Shelf.Hot -> week.load()
            Shelf.Genres -> Hot.genres.load()
            Shelf.Recent -> Unit
        }
    }
    LaunchedEffect(s.text, s.asked) {
        if (s.asked != null || s.text.isBlank()) return@LaunchedEffect
        delay(220) // until the finger rests
        try {
            s.typing = Engine.suggest(s.text)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.add("search", "suggestions failed: ${e.message?.take(200)} · ui/SearchPage.kt")
        }
    }
    LaunchedEffect(s.asked, s.kind, s.turn) {
        val q = s.asked ?: return@LaunchedEffect
        if (s.foundFor == q to s.kind && s.found != null) return@LaunchedEffect
        s.found = null
        s.people = null
        s.failed = false
        try {
            if (s.kind == Kind.people) {
                val word = q.lowercase()
                val exact = if (word.startsWith("zyx/") || word.startsWith("@")) Feed.byCode(q) else null
                s.people = listOfNotNull(exact).map { it to -1 } + People.find(word.removePrefix("zyx/").removePrefix("@")).filter { it.first.id != exact?.id }
                return@LaunchedEffect
            }
            s.found = Engine.search(q, s.kind.name)
            s.foundFor = q to s.kind
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            s.failed = true
            AppLog.add("search", "search failed: ${e.message?.take(200)} · ui/SearchPage.kt")
        }
    }

    val top = tabTop()
    val end = dockSpace()
    // Paper: the picture stands over the field while nothing is looked for; it is put away as soon as the field is used
    val free = c.paper && s.asked == null && s.text.isBlank() && !focused
    val shown by animateFloatAsState(if (free) 1f else 0f, tween(260, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)), label = "picture")
    val room = if (c.paper) (tabTop(262f) - top - 2.dp).coerceAtLeast(0.dp) else 0.dp
    if (c.paper) Box(Modifier.fillMaxSize().graphicsLayer { alpha = shown }) { PageScene("search", { s.list.gone() }, with(LocalDensity.current) { rowDy().toPx() }, { free && Pages.stack.isEmpty() }, free) }
    LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch).windowBehind(c.code, s.list, 0), s.list, androidx.compose.foundation.layout.PaddingValues(16.dp, top, 16.dp, end)) {
        item("field", "field") { Box(if (c.code) Modifier.padding(top = 8.dp) else Modifier.padding(top = room * shown)) { Field(focused) { focused = it } } }
        when {
            s.asked != null -> {
                item("kinds", "words") {
                    WordTabs(listOf(Kind.all to say("Tất cả", "All"), Kind.song to say("Bài hát", "Songs"), Kind.album to "Album", Kind.artist to say("Nghệ sĩ", "Artists"), Kind.youtube to "YouTube", Kind.people to say("Người dùng", "People")), s.kind) { s.kind = it }
                }
                val found = s.found
                when {
                    s.failed -> item("failed", "note") { Note(say("Không tải được kết quả. Kiểm tra mạng rồi thử lại", "Couldn't load the results. Check your connection and try again")) { s.turn++ } }
                    s.kind == Kind.people -> {
                        val who = s.people
                        if (who == null) waiting()
                        else if (who.isEmpty()) item("none", "note") { Note(say("Không tìm thấy ai tên \"${s.asked}\"", "Nobody called \"${s.asked}\"")) }
                        else itemsIndexed(who, { _, p -> "p:${p.first.id}" }, { _, _ -> "person" }) { _, p -> PersonRow(p.first, p.second) }
                    }
                    found == null -> waiting()
                    else -> {
                        val all = s.kind == Kind.all
                        val songs = if (s.kind == Kind.youtube) found.videos else found.songs
                        val more = if (s.kind == Kind.song || all) found.videos else emptyList()
                        if (songs.isEmpty() && more.isEmpty() && found.albums.isEmpty() && found.artists.isEmpty()) item("none", "note") { Note(say("Không tìm thấy kết quả cho \"${s.asked}\"", "No results for \"${s.asked}\"")) }
                        val best = found.top?.takeIf { all }
                        if (best != null) item("top", "top") { Best(best) }
                        if (all && songs.isNotEmpty()) item("songs", "head") { Head(say("Bài hát", "Songs")) }
                        rows("s", if (all) songs.filter { it.id != best?.id }.take(5) else songs, false) { list, i -> Now.play(listOf(list[i]), 0) }
                        if (all && found.artists.isNotEmpty()) item("artists", "cards") { Column { Head(say("Nghệ sĩ", "Artists")); CardRow(found.artists, 112.dp) } }
                        if (all && found.albums.isNotEmpty()) item("albums", "cards") { Column { Head("Album"); CardRow(found.albums) } }
                        if (!all) cards(found.albums + found.artists)
                        if (more.isNotEmpty()) {
                            item("from", "head") { Head(say("Từ YouTube", "From YouTube")) }
                            rows("v", if (all) more.take(6) else more, false) { list, i -> Now.play(listOf(list[i]), 0) }
                        }
                    }
                }
            }
            s.text.isNotBlank() -> {
                val typing = s.typing
                if (typing != null) {
                    itemsIndexed(typing.words, key = { _, w -> "w:$w" }, contentType = { _, _ -> "word" }) { _, w -> WordRow(w) { focus.clearFocus(); s.ask(w) } }
                    rows("t", typing.songs, false) { list, i -> focus.clearFocus(); Now.play(listOf(list[i]), 0) }
                }
            }
            focused && Kept.searched.isNotEmpty() -> {
                item("old", "head") { Words(say("Tìm kiếm gần đây", "Recent searches"), 17.sp, Modifier.padding(top = 18.dp, bottom = 4.dp), weight = FontWeight.Bold) }
                itemsIndexed(Kept.searched, key = { _, w -> "o:$w" }, contentType = { _, _ -> "word" }) { _, w -> WordRow(w, { Kept.forget(w) }) { focus.clearFocus(); s.ask(w) } }
            }
            else -> {
                val names = listOf(Shelf.Taste to say("Cho bạn", "For you"), Shelf.Hot to "Hot", Shelf.Recent to say("Gần đây", "Recent"), Shelf.Genres to say("Thể loại", "Genres"))
                if (look.kind == "browse") {
                    browse(look, week, { Pages.open(Place("section", "trending")) }, s.allGenres) { s.allGenres = !s.allGenres }
                    return@LazyColumn
                }
                val songs = when (s.shelf) { Shelf.Hot -> week.value; Shelf.Taste -> Taste.songs.value?.takeIf { Taste.ready }; Shelf.Recent -> Library.recent; else -> null }.orEmpty()
                if (look.kind == "shelf" && s.shelf != Shelf.Genres && songs.isNotEmpty()) {
                    val why = if (s.shelf == Shelf.Taste) say("Hợp gu của bạn", "Fits your taste") else null
                    item("stage", "stage") { if (look.side) Stage(songs.take(6), why, s.shelf, { Rail(names, s.shelf) { s.shelf = it } }) { Now.play(songs, it) } else Column { WordTabs(names, s.shelf) { s.shelf = it }; Stage(songs.take(6), why, s.shelf, null) { Now.play(songs, it) } } }
                    itemsIndexed(songs.drop(6), key = { _, song -> "k:${song.id}" }, contentType = { _, _ -> "song" }) { i, song -> SongRow(song, if (s.shelf == Shelf.Hot) i + 7 else null) { Now.play(songs, i + 6) } }
                    return@LazyColumn
                }
                if (look.kind == "shelf" && look.side) item("shelves", "words") { Row(Modifier.padding(top = 18.dp)) { Rail(names, s.shelf) { s.shelf = it } } }
                else item("shelves", "words") { WordTabs(names, s.shelf) { s.shelf = it } }
                if (look.kind == "wall" && s.shelf != Shelf.Genres && songs.isNotEmpty()) {
                    wall(songs, look) { Now.play(songs, it) }
                    return@LazyColumn
                }
                if (look.kind == "list" && s.shelf != Shelf.Genres && songs.isNotEmpty()) {
                    itemsIndexed(songs, key = { _, song -> "l:${song.id}" }, contentType = { _, _ -> "song" }) { i, song -> SongRow(song, if (look.numbers) i + 1 else null, look.compact) { Now.play(songs, i) } }
                    return@LazyColumn
                }
                when (s.shelf) {
                    Shelf.Hot -> shelf("h", week) { Note(say("Chưa có bảng nhạc hot", "No chart yet")) }
                    Shelf.Taste -> if (Taste.ready) shelf("t", Taste.songs) { Note(say("Chưa có gợi ý nào", "No suggestions yet")) }
                    else item("none", "note") { Note(say("Nghe vài bài rồi quay lại, ZYX sẽ gợi ý bài hợp với bạn", "Play a few songs and come back: ZYX will suggest more like them")) }
                    Shelf.Recent -> if (Library.recent.isEmpty()) item("none", "note") { Note(say("Chưa nghe bài nào", "Nothing here yet")) }
                    else rows("r", Library.recent, true) { list, i -> Now.play(list, i) }
                    Shelf.Genres -> {
                        val genres = Hot.genres.value
                        when {
                            genres != null -> {
                                item("gap", "gap") { Spacer(Modifier.height(8.dp)) }
                                itemsIndexed(genres.chunked(2), { _, pair -> "g:${pair[0].params}" }, { _, _ -> "genres" }) { _, pair ->
                                    Row(Modifier.padding(bottom = 8.dp), Arrangement.spacedBy(8.dp)) {
                                        for (g in pair) GenreTile(g, Modifier.weight(1f))
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                            Hot.genres.failed -> item("failed", "note") { Note(say("Không tải được. Kiểm tra mạng rồi thử lại", "Couldn't load this. Check your connection and try again")) { Hot.genres.load(true) } }
                            else -> waiting()
                        }
                    }
                }
            }
        }
    }
    TabTop(nameOf(Tab.Search), s.list::far, {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (s.asked == null && s.text.isBlank() && !focused) TopButton(when (look.kind) { "shelf" -> Glyphs.shelfSign; "wall" -> Glyphs.gridSign; "list" -> Glyphs.listSign; else -> Glyphs.appsSign }, say("Bố cục tìm kiếm", "Search layout")) { Pages.open(Place("searchlook")) }
            AvatarButton()
        }
    }, pic = free || !c.paper)
}

/** Songs that come from the network: grey while they are on their way. */
private fun LazyListScope.shelf(tag: String, from: Fetched<List<Song>>, none: @Composable () -> Unit) {
    val songs = from.value
    when {
        !songs.isNullOrEmpty() -> rows(tag, songs, true) { list, i -> Now.play(list, i) }
        from.failed -> item("failed", "note") { Note(say("Không tải được. Kiểm tra mạng rồi thử lại", "Couldn't load this. Check your connection and try again")) { from.load(true) } }
        songs == null -> waiting()
        else -> item("none", "note") { none() }
    }
}

/** Albums and artists under each other. */
private fun LazyListScope.cards(cards: List<Card>) = itemsIndexed(cards, { _, card -> "c:${card.kind}:${card.id}" }, { _, _ -> "card" }) { _, card ->
    Row(Modifier.fillMaxWidth().tap(null, 0.98f) { openCard(card) }.padding(vertical = 7.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Cover(card.thumb, 58.dp, if (card.kind == "artist") 29.dp else 13.dp)
        Column(Modifier.weight(1f)) {
            Words(card.title, 15.5.sp, weight = FontWeight.SemiBold)
            Words(card.sub, 13.5.sp, color = LocalColors.current.soft)
        }
    }
}

/** What YouTube Music puts first. */
@Composable
private fun Best(card: Card) {
    val c = LocalColors.current
    val song = card.song
    Row(Modifier.padding(top = 10.dp).fillMaxWidth().tap(null, 0.98f, onHold = song?.let { s -> { openSongMenu(s) } }) { openCard(card) }.raised(c, RoundedCornerShape(22.dp)).padding(12.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        Cover(card.thumb, 84.dp, if (card.kind == "artist") 42.dp else 16.dp)
        Column(Modifier.weight(1f)) {
            Words(say("Kết quả hàng đầu", "Top result"), 12.5.sp, color = c.soft, weight = FontWeight.SemiBold)
            Words(card.title, 18.sp, Modifier.padding(top = 2.dp), weight = FontWeight.Bold, lines = 2)
            Words(card.sub.ifEmpty { song?.artist.orEmpty() }, 13.5.sp, color = c.soft)
        }
    }
}

private fun LazyListScope.rows(tag: String, songs: List<Song>, numbers: Boolean, onPlay: (List<Song>, Int) -> Unit) =
    itemsIndexed(songs, key = { _, song -> "$tag:${song.id}" }, contentType = { _, _ -> "song" }) { i, song -> SongRow(song, if (numbers) i + 1 else null) { onPlay(songs, i) } }

fun LazyListScope.waiting() = items(7, key = { "wait$it" }, contentType = { "wait" }) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Spacer(Modifier.size(54.dp).background(c.wait, RoundedCornerShape(13.dp)))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Spacer(Modifier.size(190.dp, 12.dp).background(c.wait, RoundedCornerShape(6.dp)))
            Spacer(Modifier.size(120.dp, 10.dp).background(c.wait, RoundedCornerShape(5.dp)))
        }
    }
}

/** A small picture; a grey tile until it is there. */
@Composable
fun Cover(url: String?, size: Dp, round: Dp, modifier: Modifier = Modifier, sharp: Boolean = false) {
    val context = LocalContext.current
    val px = with(LocalDensity.current) { size.roundToPx() }
    val ask = remember(url, px, Net.online) { url?.let { ImageRequest.Builder(context).data(Downloads.picture(it, if (px <= 226) 226 else if (sharp) 1080 else 544)).size(px).build() } }
    Box(modifier.size(size).clip(RoundedCornerShape(round)).background(LocalColors.current.wait)) {
        if (ask != null) AsyncImage(ask, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, colorFilter = LocalColors.current.picture)
    }
}

@Composable
fun SongRow(song: Song, number: Int?, compact: Boolean = false, onPlay: () -> Unit) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().tap(null, 0.98f, onHold = { openSongMenu(song) }, onClick = onPlay).padding(vertical = if (compact) 3.dp else 7.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        if (number != null) Box(Modifier.width(24.dp), Alignment.Center) { Words("$number", 15.sp, color = c.soft, weight = FontWeight.Bold) }
        Cover(song.thumb, if (compact) 42.dp else 54.dp, if (compact) 10.dp else 13.dp, Modifier.rimmed(c, if (compact) 10.dp else 13.dp))
        Column(Modifier.weight(1f)) {
            Words(song.title, 15.5.sp, color = if (Now.song?.id == song.id) c.mark else c.text, weight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                DownloadMark(song.id)
                Words(song.artist, 13.5.sp, color = c.soft)
            }
        }
        if (c.code && Now.song?.id == song.id) PlayingBars()
        Box(Modifier.size(44.dp).tap(say("Thêm về bài này", "More about this song")) { openSongMenu(song) }, Alignment.Center) { Icon(Glyphs.dots, 20.dp, c.soft) }
    }
}

@Composable
private fun Field(focused: Boolean, onFocus: (Boolean) -> Unit) {
    val c = LocalColors.current
    val focus = LocalFocusManager.current
    val keys = LocalSoftwareKeyboardController.current
    val s = Search
    val shape = RoundedCornerShape(if (c.code) 21.dp else 16.dp)
    Row(
        Modifier.fillMaxWidth().height(48.dp).pressed(c, shape).border(if (c.code) 1.dp else 1.4.dp, if (c.code) (if (focused) Mint.mint else Mint.green) else if (focused) c.accent else c.accent.copy(alpha = 0.53f), shape).padding(horizontal = 14.dp),
        Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
    ) {
        if (c.code) {
            Icon(Glyphs.globe, 19.dp, Mint.mint)
            Mono("zyx://", 14f, color = Mint.mint)
        } else Icon(Glyphs.find, 20.dp, c.text)
        BasicTextField(
            s.text, s::type, Modifier.weight(1f).onFocusChanged { onFocus(it.isFocused) },
            textStyle = TextStyle(color = c.text, fontSize = 15.sp, fontWeight = FontWeight.Medium).face(LocalColors.current),
            singleLine = true, cursorBrush = SolidColor(c.accent),
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keys?.hide(); focus.clearFocus(); s.ask(s.text) }),
        ) { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (s.text.isEmpty() && c.code) Mono(say("tìm kiếm", "search"), 14f, color = c.soft)
                else if (s.text.isEmpty()) Words(say("Bạn muốn nghe gì?", "What do you want to listen to?"), 15.sp, color = c.soft, weight = FontWeight.Medium)
                inner()
            }
        }
        if (s.text.isNotEmpty()) Box(Modifier.size(32.dp).tap(say("Xoá", "Clear")) { s.type("") }, Alignment.Center) { Icon(Glyphs.close, 18.dp, c.text) }
    }
}

@Composable
internal fun <T> WordTabs(tabs: List<Pair<T, String>>, at: T, onPick: (T) -> Unit) {
    val c = LocalColors.current
    Row(Modifier.wide().padding(top = 10.dp).horizontalScroll(rememberScrollState()).padding(horizontal = PAGE_SIDE - 4.dp), Arrangement.spacedBy(8.dp)) {
        for ((t, name) in tabs) Box(Modifier.height(44.dp).semantics { selected = t == at }.tap(null) { onPick(t) }.padding(horizontal = 4.dp), Alignment.Center) {
            Words(name, 17.sp, color = if (t == at) c.text else c.soft, weight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun WordRow(text: String, onRemove: (() -> Unit)? = null, onPick: () -> Unit) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().height(46.dp).tap(null, 0.98f, onClick = onPick), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        Icon(Glyphs.find, 17.dp, c.soft)
        Words(text, 15.5.sp, Modifier.weight(1f), weight = FontWeight.Medium)
        if (onRemove != null) Box(Modifier.size(40.dp).tap(say("Xoá", "Remove"), onClick = onRemove), Alignment.Center) { Icon(Glyphs.close, 15.dp, c.soft) }
    }
}

@Composable
fun Note(text: String, onAgain: (() -> Unit)? = null) {
    val c = LocalColors.current
    Column(Modifier.fillMaxWidth().padding(vertical = 40.dp, horizontal = 20.dp), Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
        Words(text, 14.5.sp, color = c.soft, lines = 3)
        if (onAgain != null) Box(Modifier.tap(null, onClick = onAgain).background(c.accent, RoundedCornerShape(22.dp)).height(44.dp).padding(horizontal = 22.dp), Alignment.Center) {
            Words(say("Thử lại", "Try again"), 14.5.sp, color = c.onAccent, weight = FontWeight.Bold)
        }
    }
}

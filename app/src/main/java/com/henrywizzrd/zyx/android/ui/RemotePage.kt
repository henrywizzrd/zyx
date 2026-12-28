package com.henrywizzrd.zyx.android.ui

import androidx.compose.ui.platform.LocalDensity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.Attached
import com.henrywizzrd.zyx.android.keep.Fetched
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.keep.Saved
import com.henrywizzrd.zyx.android.link.Artist
import com.henrywizzrd.zyx.android.link.Card
import com.henrywizzrd.zyx.android.link.Collected
import com.henrywizzrd.zyx.android.link.Genre
import com.henrywizzrd.zyx.android.link.Hot
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.link.Row as Shelf
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.play.Downloads
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Play and Shuffle side by side. */
@Composable
fun PlayPair(songs: List<Song>, modifier: Modifier = Modifier) = Row(modifier, Arrangement.spacedBy(8.dp)) {
    val c = LocalColors.current
    val on = songs.isNotEmpty()
    Row(
        Modifier.weight(1f).height(48.dp).graphicsLayer { alpha = if (on) 1f else 0.4f }.tap(null, 0.96f, on) { Now.play(songs, 0) }.background(c.accent, c.pill()),
        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
    ) {
        PlayPauseIcon(false, 17.dp, c.onAccent)
        Words(say("Phát", "Play"), 16.sp, color = c.onAccent, weight = FontWeight.SemiBold)
    }
    Row(
        Modifier.weight(1f).height(48.dp).graphicsLayer { alpha = if (on) 1f else 0.4f }.tap(null, 0.96f, on) { Now.play(songs.shuffled(), 0) }.outlined(c),
        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
    ) {
        Icon(Glyphs.shuffle, 20.dp, c.text)
        Words(say("Trộn bài", "Shuffle"), 16.sp, weight = FontWeight.SemiBold)
    }
}

/** The colours of a picture, faint behind the top of a page, moving away with it. */
@Composable
fun Glow(thumb: String?, height: Dp, list: LazyListState) {
    val c = LocalColors.current
    val glow by produceState<ImageBitmap?>(null, thumb) { value = thumb?.let { Now.soft(it) } }
    Box(Modifier.fillMaxWidth().height(height).graphicsLayer { translationY = if (list.firstVisibleItemIndex > 0) -size.height else -list.firstVisibleItemScrollOffset.toFloat() }) {
        glow?.let { Image(it, null, Modifier.fillMaxSize().graphicsLayer { alpha = 0.55f }, contentScale = ContentScale.Crop, colorFilter = LocalColors.current.picture) }
        Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.page.copy(alpha = 0f), 0.45f to c.page.copy(alpha = 0.25f), 1f to c.page)))
    }
}

@Composable
internal fun top() = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

@Composable
private fun Failed(onAgain: () -> Unit) = Note(if (Net.online) say("Không tải được. Thử lại nhé", "Couldn't load this. Please try again") else say("Đang mất mạng", "You're offline"), onAgain)

/** The page of a playlist or album that is not the listener's own (ZYX Lab, src/screens/CollectionScreen.tsx). */
@Composable
fun RemotePage(place: Place, onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val charts = place.kind == "trending"
    val source = remember(place) { if (charts) null else Hot.list(place.kind, place.id) }
    val week = if (charts) Hot.week(place.id) else null
    LaunchedEffect(place, Net.online) { source?.load(); week?.load() }
    val got: Collected? = source?.value ?: week?.value?.let { Collected("", "", it.firstOrNull()?.thumb, it) }
    val title = if (charts) say("Top bài hát tuần này", "Top songs this week") else got?.title?.ifEmpty { null } ?: place.title
    val thumb = got?.thumb ?: place.thumb
    val songs = got?.songs.orEmpty()
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val side = (maxWidth * 0.56f).coerceAtMost(240.dp)
        val dy = with(LocalDensity.current) { listDy().toPx() }
        if (c.paper) PageScene("list", { list.gone() }, dy, { Pages.stack.lastOrNull() == place }) { HungCover { Cover(thumb, it, 0.dp) } }
        else if (!c.code) Glow(thumb, top() + 64.dp + side + 120.dp, list)
        LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch).windowBehind(c.code, list, 0), list, PaddingValues(PAGE_SIDE, 0.dp, PAGE_SIDE, dockSpace())) {
            item("head", "head") {
                Column(Modifier.fillMaxWidth().padding(top = listTop()), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!c.paper) Box(if (c.code) Modifier.padding(top = 16.dp) else Modifier.shadow(18.dp, RoundedCornerShape(14.dp)).background(c.sunk)) { Cover(thumb, if (c.code) side * 0.8f else side, 14.dp) }
                    Words(title, 26.sp, Modifier.padding(top = if (c.paper) 0.dp else 22.dp, start = 8.dp, end = 8.dp), weight = FontWeight.SemiBold, lines = 2, align = TextAlign.Center)
                    val by = got?.owner
                    if (by != null) Words(by, 15.sp, Modifier.padding(top = 6.dp).then(got?.ownerId?.takeIf { it.startsWith("UC") }?.let { id -> Modifier.tap(null) { Pages.open(Place("artist", id).named(by, null)) } } ?: Modifier), weight = FontWeight.Medium)
                    got?.sub?.takeIf { it.isNotEmpty() }?.let { Words(it, 14.sp, Modifier.padding(top = 6.dp, start = 12.dp, end = 12.dp), color = c.soft, lines = 3, align = TextAlign.Center) }
                    Row(Modifier.padding(top = 20.dp, bottom = 10.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                        PlayPair(songs, Modifier.weight(1f))
                        val left = songs.filter { !Downloads.has(it.id) }
                        val coming = left.any { Downloads.part(it.id) != null }
                        Tool(
                            if (coming) Glyphs.close else if (left.isEmpty() && songs.isNotEmpty()) Glyphs.inFull else Glyphs.into,
                            if (coming) say("Dừng tải", "Stop downloading") else if (left.isEmpty()) say("Đã tải hết", "All downloaded") else say("Tải cả danh sách", "Download all"),
                            if (left.isEmpty() && songs.isNotEmpty()) Color(0xFF1DB954) else c.text,
                        ) {
                            when {
                                left.isEmpty() -> Unit
                                coming -> { Downloads.stop(left.map { it.id }); context.toast(say("Đã dừng tải", "Download stopped")) }
                                !Net.online -> context.toast(say("Đang mất mạng, chưa tải được", "You're offline, can't download now"))
                                else -> { Downloads.add(left); context.toast(say("Đang tải ${left.size} bài…", "Downloading ${songCount(left.size)}…")) }
                            }
                        }
                    }
                }
            }
            when {
                songs.isNotEmpty() -> itemsIndexed(songs, { _, s -> s.id }, { _, _ -> "song" }) { i, s -> SongRow(s, if (charts) i + 1 else null) { Now.play(songs, i) } }
                source?.failed == true || week?.failed == true -> item("failed") { Failed { source?.load(true); week?.load(true) } }
                got != null -> item("none") { Note(say("Danh sách này không có bài nào", "There are no songs in this list")) }
                else -> waiting()
            }
        }
        val more: @Composable RowScope.() -> Unit = {
            if (!charts) {
                if (place.kind != "shared") {
                    val kept = Library.isSaved(place.kind, place.id)
                    TopButton(if (kept) Glyphs.saved else Glyphs.save, if (kept) say("Bỏ khỏi Thư viện", "Remove from Library") else say("Giữ trong Thư viện", "Keep in Library")) {
                        Library.keep(Saved(place.kind, place.id, title, got?.owner ?: got?.sub.orEmpty(), thumb), !kept)
                        context.toast(if (kept) say("Đã bỏ khỏi Thư viện", "Removed from Library") else say("Đã giữ trong Thư viện", "Kept in Library"))
                    }
                }
                TopButton(Glyphs.dots, say("Thêm", "More")) { if (got != null) openRemoteMenu(place, title, got) }
            }
        }
        if (c.code) TopPath(if (place.kind == "album") "album" else "playlist", title, { list.far() }, onBack, more)
        else {
            ClockShade(true) { list.far() }
            Row(Modifier.fillMaxWidth().padding(top = top() + 6.dp, start = PAGE_SIDE, end = PAGE_SIDE), Arrangement.spacedBy(8.dp)) {
                TopButton(Glyphs.back, say("Quay lại", "Back"), onBack)
                Spacer(Modifier.weight(1f))
                more()
            }
        }
    }
}

private fun openRemoteMenu(place: Place, title: String, got: Collected) = Popup.open(hero = (got.thumb ?: place.thumb) != null) { close ->
    val context = LocalContext.current
    val thumb = got.thumb ?: place.thumb
    val sub = got.owner ?: got.sub
    if (thumb != null) {
        PopHero(thumb)
        Box(Modifier.lifted(18.dp)) { PopTitle(title, sub, 0.dp) }
    } else PopTitle(title, sub)
    Spacer(Modifier.height(12.dp))
    if (place.kind != "shared") {
        val kept = Library.isSaved(place.kind, place.id)
        PopRow(if (kept) say("Xoá khỏi Thư viện", "Remove from Your Library") else say("Thêm vào Thư viện", "Add to Your Library"), on = kept) {
            Library.keep(Saved(place.kind, place.id, title, sub, thumb), !kept)
            context.toast(if (kept) say("Đã xoá khỏi Thư viện", "Removed from Your Library") else say("Đã lưu vào Thư viện", "Saved to Your Library"))
            close()
        }
    }
    if (got.songs.isNotEmpty()) {
        PopRow(say("Thêm tất cả vào hàng đợi", "Add all to queue")) { Now.addAll(got.songs); context.toast(say("Đã thêm vào hàng đợi", "Added to queue")); close() }
        PopRow(say("Chép thành playlist của tôi", "Copy to a playlist of mine")) { close.then { Pages.open(Place("local", Library.copy(title, null, got.thumb, got.songs))) } }
    }
    PopRow(say("Chia sẻ", "Share")) {
        val web = when (place.kind) { "album" -> "https://music.youtube.com/browse/${place.id}\n"; "playlist" -> "https://music.youtube.com/playlist?list=${place.id}\n"; else -> "" }
        close.then { context.shareText("$title\n$web" + if (place.kind == "shared") "zyx://s/${place.id}" else say("Mở trong ZYX: ", "In ZYX: ") + "zyx://yt/${place.kind}/${place.id}") }
    }
    PopRow(say("Đăng lên hồ sơ", "Post to profile")) { close.then { if (mayAct()) Pages.open(Place("compose").with(Attached(if (place.kind == "shared") "playlist" else place.kind, place.id, title, sub.orEmpty(), thumb, null, if (place.kind == "shared") "shared" else "yt", null))) } }
    val by = got.ownerId
    if (by != null) PopRow(say("Xem nghệ sĩ", "Go to artist"), got.owner) { close.then { Pages.open(Place("artist", by).named(got.owner.orEmpty(), null)) } }
    Spacer(Modifier.height(16.dp))
}

/** An artist's three dots: their picture as a round face. */
private fun openArtistMenu(id: String, name: String, thumb: String?) = Popup.open(hero = thumb != null) { close ->
    val context = LocalContext.current
    if (thumb != null) {
        PopHero(thumb, 150.dp)
        Column(Modifier.fillMaxWidth().lifted(76.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Cover(thumb, 96.dp, 48.dp)
            PopTitle(name, say("Nghệ sĩ", "Artist"), 12.dp)
        }
    } else PopTitle(name, say("Nghệ sĩ", "Artist"))
    Spacer(Modifier.height(12.dp))
    val follows = Library.isSaved("artist", id)
    PopRow(if (follows) say("Bỏ theo dõi", "Unfollow") else say("Theo dõi", "Follow")) { Library.keep(Saved("artist", id, name, "", thumb), !follows); close() }
    PopRow(say("Chia sẻ", "Share")) { close.then { context.shareText("$name\nhttps://music.youtube.com/channel/$id") } }
    PopRow(say("Đăng lên hồ sơ", "Post to profile")) { close.then { if (mayAct()) Pages.open(Place("compose").with(Attached("artist", id, name, "", thumb, null, "yt", null))) } }
    Spacer(Modifier.height(16.dp))
}

/** An artist: picture, their songs, albums, singles and videos (ZYX Lab, src/screens/ArtistScreen.tsx). */
@Composable
fun ArtistPage(place: Place, onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val source = remember(place) { Hot.artist(place.id) }
    LaunchedEffect(place, Net.online) { source.load() }
    val a: Artist? = source.value
    val name = a?.name?.ifEmpty { null } ?: place.title
    val thumb = a?.thumb ?: place.thumb
    val mine by produceState<com.henrywizzrd.zyx.android.keep.Listening?>(null, name, Library.recent) { value = if (name.isEmpty()) null else Library.listening(name) }
    val list = rememberLazyListState()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val full = maxWidth
        val tall = full * 1.05f
        LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch), list, PaddingValues(PAGE_SIDE, 0.dp, PAGE_SIDE, dockSpace())) {
            item("photo", "photo") {
                Box(Modifier.wide().height(tall)) {
                    Cover(thumb, full, 0.dp, Modifier.fillMaxSize().graphicsLayer { translationY = if (list.firstVisibleItemIndex == 0) list.firstVisibleItemScrollOffset * 0.4f else 0f }, true)
                    Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color(0x59000000), 0.25f to Color.Transparent, 0.55f to c.page.copy(alpha = 0.1f), 1f to c.page)))
                    Column(Modifier.align(Alignment.BottomStart).padding(horizontal = PAGE_SIDE)) {
                        Words(name, 36.sp, weight = FontWeight.ExtraBold, lines = 2)
                        Words(if ((mine?.plays ?: 0) > 0) say("Bạn đã nghe ${mine!!.plays} lần", "You played them ${mine!!.plays} times") else say("Nghệ sĩ", "Artist"), 14.sp, Modifier.padding(top = 2.dp), color = c.soft)
                    }
                }
            }
            item("acts", "acts") {
                val songs = a?.songs.orEmpty()
                Row(Modifier.padding(top = 14.dp, bottom = 6.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                    val on = songs.isNotEmpty()
                    Row(Modifier.weight(1f).height(46.dp).graphicsLayer { alpha = if (on) 1f else 0.4f }.tap(null, 0.96f, on) { Now.play(songs, 0) }.background(c.accent, c.pill()), Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
                        PlayPauseIcon(false, 16.dp, c.onAccent)
                        Words(say("Phát", "Play"), 15.5.sp, color = c.onAccent, weight = FontWeight.SemiBold)
                    }
                    val follows = Library.isSaved("artist", place.id)
                    Row(Modifier.weight(1.2f).height(46.dp).tap(null, 0.96f) { Library.keep(Saved("artist", place.id, name, "", thumb), !follows) }.then(if (follows) Modifier.background(c.chosen, c.pill()) else Modifier.outlined(c)), Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
                        if (follows) Icon(Glyphs.tick, 16.dp, c.accent)
                        Words(if (follows) say("Đang theo dõi", "Following") else say("Theo dõi", "Follow"), 15.5.sp, weight = FontWeight.SemiBold)
                    }
                    Tool(Glyphs.shuffle, say("Trộn bài", "Shuffle"), c.text) { if (on) Now.play(songs.shuffled(), 0) }
                }
            }
            val best = mine?.song
            if (best != null && (mine?.songPlays ?: 0) > 1) item("best", "best") {
                Row(Modifier.padding(top = 10.dp).fillMaxWidth().tap(null, 0.98f, onHold = { openSongMenu(best) }) { Now.play(listOf(best), 0) }.raised(c, RoundedCornerShape(20.dp)).padding(10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Cover(best.thumb, 52.dp, 13.dp)
                    Column(Modifier.weight(1f)) {
                        Words(say("Bạn nghe nhiều nhất", "Your most played"), 12.sp, color = c.soft, weight = FontWeight.SemiBold)
                        Words(best.title, 15.5.sp, weight = FontWeight.Bold)
                        Words(say("${mine!!.songPlays} lần", "${mine!!.songPlays} times"), 12.5.sp, color = c.soft)
                    }
                    Box(Modifier.padding(end = 4.dp).size(36.dp).background(c.accent, c.pill()), Alignment.Center) { PlayPauseIcon(false, 14.dp, c.onAccent) }
                }
            }
            when {
                a != null -> {
                    if (a.songs.isNotEmpty()) item("songs", "head") { Head(say("Bài nổi bật", "Top songs")) }
                    itemsIndexed(a.songs, { _, s -> s.id }, { _, _ -> "song" }) { i, s -> SongRow(s, i + 1) { Now.play(a.songs, i) } }
                    itemsIndexed(a.rows, { i, r -> "$i:${r.title}" }, { _, _ -> "shelf" }) { _, r -> Shelves(listOf(r), true) }
                }
                source.failed -> item("failed") { Failed { source.load(true) } }
                else -> waiting()
            }
        }
        ClockShade { list.far() }
        Row(Modifier.fillMaxWidth().padding(top = top() + 6.dp, start = PAGE_SIDE, end = PAGE_SIDE), Arrangement.SpaceBetween) {
            TopButton(Glyphs.back, say("Quay lại", "Back"), onBack)
            TopButton(Glyphs.dots, say("Thêm", "More")) { openArtistMenu(place.id, name, thumb) }
        }
    }
}

/** A genre or mood: its colour at the top, then YouTube Music's playlists for it (ZYX Lab, src/screens/GenreScreen.tsx). */
@Composable
fun GenrePage(place: Place, onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val source = remember(place) { Hot.genre(place.id) }
    LaunchedEffect(place, Net.online) { source.load() }
    val list = rememberLazyListState()
    var starting by remember { mutableStateOf(false) }
    val rows = source.value
    val first: Card? = rows?.firstNotNullOfOrNull { r: Shelf -> r.cards.firstOrNull { it.kind == "playlist" || it.kind == "album" } }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch), list, PaddingValues(PAGE_SIDE, 0.dp, PAGE_SIDE, dockSpace())) {
            item("head", "head") {
                Box(Modifier.wide().height(top() + 190.dp).background(Brush.verticalGradient(0f to Color(place.color), 0.5f to Color(place.color).copy(alpha = 0.67f), 1f to Color(place.color).copy(alpha = 0f)))) {
                    Row(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = PAGE_SIDE, vertical = 8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                        Words(place.title, 36.sp, Modifier.weight(1f), weight = FontWeight.Black, lines = 2)
                        Box(Modifier.size(56.dp).graphicsLayer { alpha = if (first != null && !starting) 1f else 0.4f }.tap(say("Trộn bài", "Shuffle"), enabled = first != null && !starting) {
                            starting = true
                            val from = Hot.list(first!!.kind, first.id)
                            scope.launch {
                                try {
                                    val songs = withContext(Dispatchers.IO) { from.now() }.songs
                                    if (songs.isNotEmpty()) Now.play(songs.shuffled(), 0)
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    context.toast(say("Không tải được", "Couldn't load this"))
                                }
                                starting = false
                            }
                        }.background(c.accent, c.pill()), Alignment.Center) { Icon(Glyphs.shuffle, 26.dp, c.onAccent) }
                    }
                }
            }
            when {
                rows != null -> itemsIndexed(rows, { i, r -> "$i:${r.title}" }, { _, _ -> "shelf" }) { _, r -> Shelves(listOf(r)) }
                source.failed -> item("failed") { Failed { source.load(true) } }
                else -> items(3, { it }) { Column { Head("…"); WaitRow() } }
            }
        }
        ClockShade { list.far() }
        Box(Modifier.padding(top = top() + 6.dp, start = PAGE_SIDE)) { TopButton(Glyphs.back, say("Quay lại", "Back"), onBack) }
    }
}

@Composable
fun GenreTile(genre: Genre, modifier: Modifier) {
    val color = Color(genre.color)
    Box(modifier.height(64.dp).tap(genre.title, 0.97f) { Pages.open(Place("genre", genre.params).named(genre.title, null, genre.color)) }.background(Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.72f).compositeOver(Color.Black))), RoundedCornerShape(16.dp)).padding(horizontal = 14.dp), Alignment.CenterStart) {
        Words(genre.title, 15.sp, color = if (color.luminance() > 0.6f) Color(0xFF141518) else Color.White, weight = FontWeight.Bold, lines = 2)
    }
}

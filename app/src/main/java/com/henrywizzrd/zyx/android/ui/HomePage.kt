package com.henrywizzrd.zyx.android.ui

import com.henrywizzrd.zyx.android.keep.Saved
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.draw.clipToBounds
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
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.henrywizzrd.zyx.android.keep.Favourite
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Card
import com.henrywizzrd.zyx.android.link.Hot
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.util.Calendar
import java.util.Locale

private object Home {
    var feed by mutableStateOf(false)
    val songList = LazyListState()
    val feedList = LazyListState()
}

/** Home: Song and Feed under one switch; the sections and their order are ZYX Lab's Default (src/screens/HomeScreen.tsx). */
@Composable
fun HomePage() {
    val scope = rememberCoroutineScope()
    val h = Home
    LaunchedEffect(h.feed) {
        OpenPage.name = if (h.feed) "feed" else "home"
        if (h.feed && Posts.list == null) Posts.load(true)
        if (h.feed) Posts.people()
    }
    val week = Hot.week(Kept.country)
    val slot = rememberSlot()
    val moment = remember(slot, Kept.country) { momentOf(slot, Kept.country) }
    val new = Library.favourites.isEmpty() // nothing heard lately: YouTube Music's own front page stands in
    LaunchedEffect(week, moment, new, Net.online) {
        week.load()
        moment.load()
        delay(400) // what stands higher first
        Hot.front.load()
        Hot.explore.load()
    }
    LaunchedEffect(Unit) { Library.recount() }
    LaunchedEffect(Library.favourites, Net.online) {
        if (!Net.online) return@LaunchedEffect
        delay(4000) // one at a time, after Home has settled
        for (f in Library.favourites) try {
            Artists.find(f.name)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // without a page their song's picture stands in
        }
    }
    val c = LocalColors.current
    val at = if (h.feed) h.feedList else h.songList
    if (c.paper) HomeScene(at, with(LocalDensity.current) { rowDy().toPx() }, !h.feed) { Pages.stack.isEmpty() }
    val tall = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp - tabTop(HOME_BODY) - dockSpace() + 40.dp
    LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch), at, PaddingValues(PAGE_SIDE, tabTop(HOME_BODY), PAGE_SIDE, dockSpace())) {
        if (h.feed && Swipe.on) {
            item("cards") { FeedSwipe(tall, Pages.stack.isEmpty() && Tabs.at == Tab.Home && !Sheet.up && Front.on) }
            return@LazyColumn
        }
        if (h.feed) {
            feed(Posts.list, Posts.failed) { scope.launch { Posts.load(true) } }
            return@LazyColumn
        }
        if (!Net.online) item("phone") { OnPhone() }
        item("wrap") { WrapBar() }
        val hot = week.value
        val front = Hot.front.value
        var parts = 0
        fun part(id: String, glyph: Glyph, content: @Composable () -> Unit) {
            val first = parts++ == 0
            item(id) { Part(id, glyph, first, content) }
        }
        for (id in Kept.home) if (id !in Kept.away) when (id) {
            "mine" -> {
                part("mine", Glyphs.playlists) { Mine() }
            }
            "recent" -> {
                if (Library.recent.isNotEmpty()) part("recent", Glyphs.time) {
                    Column {
                        Head(say("Nghe gần đây", "Recently played")) { openRecent() }
                        if (c.code) RecentRows(Library.recent.take(20)) else RecentCards(Library.recent.take(20))
                    }
                }
            }
            "moment" -> {
                val fits = moment.value
                if (fits == null && !moment.failed || !fits.isNullOrEmpty()) part("moment", Glyphs.moon) {
                    Column {
                        Head(say("Dành cho lúc này", "For right now"))
                        Words(slot.title(), 14.sp, Modifier.padding(bottom = 12.dp), color = LocalColors.current.soft, weight = FontWeight.SemiBold)
                        if (fits == null) WaitRow(150.dp, 170.dp)
                        else LazyRow(Modifier.wide(), contentPadding = PaddingValues(horizontal = PAGE_SIDE), horizontalArrangement = Arrangement.spacedBy(12.dp)) { items(fits, { it.id }) { Moment(it) } }
                    }
                }
            }
            "trending" -> {
                if (hot == null && !week.failed || !hot.isNullOrEmpty()) part("trending", Glyphs.globe) {
                    Column {
                        Head("Trending") { Pages.open(Place("section", "trending")) }
                        if (hot == null) WaitRow(210.dp, 270.dp) else TopCards(hot)
                    }
                }
            }
            "artists" -> {
                if (!new) part("artists", Glyphs.person) {
                    Column {
                        Head(say("Nghệ sĩ bạn nghe nhiều", "Top artists")) { Pages.open(Place("section", "artists")) }
                        LazyRow(Modifier.wide(), contentPadding = PaddingValues(horizontal = PAGE_SIDE), horizontalArrangement = Arrangement.spacedBy(14.dp)) { items(Library.favourites, { it.name }) { ArtistCard(it) } }
                    }
                }
            }
            "foryou" -> {
                if (!new) part("foryou", Glyphs.song) {
                    Column {
                        Head(say("Gợi ý cho bạn", "Recommended for you")) { Pages.open(Place("section", "foryou")) }
                        Mixes(Library.favourites.take(6))
                    }
                } else {
                    val songs = front.orEmpty().flatMap { it.cards }.mapNotNull { it.song }.distinctBy { it.id }.take(12)
                    if (songs.isNotEmpty()) part("foryou", Glyphs.song) {
                        Column {
                            Head(say("Gợi ý cho bạn", "Recommended for you"))
                            RecentCards(songs)
                        }
                    }
                }
            }
            "picks" -> {
                val picks = (front.orEmpty() + Hot.explore.value.orEmpty()).flatMap { it.cards }.filter { it.kind == "playlist" || it.kind == "album" }.distinctBy { it.id }.take(12)
                if (picks.isNotEmpty()) part("picks", Glyphs.albums) {
                    Column {
                        Head("Playlist picks") { Pages.open(Place("section", "picks")) }
                        CardRow(picks, 170.dp, 24.dp, true)
                    }
                }
            }
        }
    }
    TabTop("", { (if (h.feed) h.feedList else h.songList).far() }, { AvatarButton() }) {
        SongFeed(h.feed) { feed ->
            if (feed && h.feed) scope.launch { h.feedList.scrollToItem(0); Posts.load(true) } // tapped again: the newest posts
            h.feed = feed
        }
    }
}

/** The songs played last as a row of large cards; the one in front plays. */
private fun openRecent() {
    val songs = Library.recent.take(30)
    if (songs.isEmpty()) return
    openDeck(say("Nghe gần đây", "Recently played"), say("${songs.size} bài nghe gần đây", "${songs.size} played lately"), say("Vuốt qua lại, chạm thẻ giữa để phát", "Swipe either way, tap the front card to play it"), songs.map { s -> Face(s.id, s.title, s.artist, s.thumb, live = { Now.song?.id == s.id }) }) { Now.play(songs, it) }
}

/** Without a network: the songs on this phone come first (ZYX Lab, Downloaded in src/screens/HomeScreen.tsx). */
@Composable
private fun OnPhone() {
    val c = LocalColors.current
    val songs = Library.downloaded
    Column(Modifier.padding(bottom = 30.dp)) {
        CompositionLocalProvider(LocalGap provides 0.dp) { Head(say("Đã tải về máy", "Downloaded")) }
        if (songs.isEmpty()) Words(say("Không có mạng, và chưa có bài nào tải về máy", "You're offline, and no songs are downloaded yet"), 14.sp, color = c.soft, lines = 2)
        songs.take(5).forEachIndexed { i, s -> SongRow(s, null) { Now.play(songs, i) } }
        if (songs.size > 5) Box(Modifier.fillMaxWidth().height(44.dp).tap(null, 0.97f) { Pages.open(Place("downloads")) }, Alignment.Center) { Words(say("Xem tất cả (${songs.size})", "See all (${songs.size})"), 14.sp, color = c.mark, weight = FontWeight.Bold) }
    }
}

/** A section of Home as the style wants it: Code opens a window for it, Paper lays it on a sheet of its own. */
@Composable
private fun Part(id: String, glyph: Glyph, first: Boolean, content: @Composable () -> Unit) {
    val c = LocalColors.current
    when {
        c.code && id == "mine" -> Box(Modifier.padding(top = if (first) 0.dp else 6.dp)) { content() }
        c.code -> Section(glyph, first, content)
        c.paper -> CompositionLocalProvider(LocalGap provides if (first) 0.dp else PAPER_GAP) { Box(if (id == "mine" && !first) Modifier.padding(top = PAPER_GAP) else Modifier) { content() } }
        else -> content()
    }
}

/** Song and Feed: the chosen one shows its name, the other only its mark; scrolled down only the chosen one is left (ZYX Lab, src/components/HomeSwitcher.tsx). */
@Composable
private fun SongFeed(feed: Boolean, onPick: (Boolean) -> Unit) {
    val c = LocalColors.current
    val d = LocalDensity.current
    val ruler = rememberTextMeasurer()
    val names = remember(ruler, d, c.style) { listOf("Song", "Feed").map { with(d) { ruler.measure(it, TextStyle(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold).face(c), softWrap = false).size.width.toDp() } + 53.dp } }
    val small = DockState.small
    val ease = remember { tween<Dp>(240, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)) }
    val first by animateDpAsState(if (!feed) names[0] else if (small) 0.dp else 46.dp, ease, label = "song")
    val second by animateDpAsState(if (feed) names[1] else if (small) 0.dp else 46.dp, ease, label = "feed")
    val x by animateDpAsState(if (feed && !small) 46.dp else 0.dp, ease, label = "mark")
    val ink = c.ink // Paper: a piece of cream paper on the picture
    val track = when (c.style) {
        "minimal", "material" -> Modifier // no track: only the chosen side has a block (Material: both sides)
        "dot" -> Modifier.pressed(c, CircleShape)
        "paper" -> Modifier.shadow(6.dp, CircleShape).background(ink!!.card, CircleShape)
        "code" -> Modifier.floating(c, RoundedCornerShape(16.dp))
        else -> Modifier.shadow(8.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.25f), spotColor = Color.Black.copy(alpha = 0.25f)).background(c.float, CircleShape)
    }
    val mark = if (c.minimal) RoundedCornerShape(14.dp) else if (c.material || c.code) RoundedCornerShape(12.dp) else CircleShape
    Box(track.height(52.dp).padding(5.dp)) {
        Spacer(Modifier.offset { androidx.compose.ui.unit.IntOffset(x.roundToPx(), 0) }.width(if (feed) second else first).fillMaxHeight().then(if (ink != null) Modifier.background(ink.well, mark) else Modifier.raised(c, mark, if (c.style == "haze") c.chosen else c.knob)))
        Row {
            for ((v, name) in listOf(false to "Song", true to "Feed")) {
                val on = v == feed
                Box(
                    Modifier.width(if (v) second else first).fillMaxHeight().then(if (c.material && !on) Modifier.padding(horizontal = 2.dp).background(c.card, mark) else Modifier).clipToBounds().semantics { selected = on }.tap(name, 0.96f) { if (small) DockState.small = false else onPick(v) },
                    Alignment.Center,
                ) {
                    Row(Modifier.wrapContentWidth(unbounded = true), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
                        Icon(if (v) Glyphs.feed else Glyphs.songs, 22.dp, ink?.ink ?: if (on) c.text else c.soft)
                        if (on) Words(name, 15.sp, color = ink?.ink ?: c.text, weight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

/** Liked Songs and the newest playlists, two in a row; the last box makes a new one or leads to the rest. */
@Composable
private fun Mine() {
    val c = LocalColors.current
    class Box6(val name: String, val sub: String, val face: @Composable () -> Unit, val open: () -> Unit)
    val lists = Library.playlists
    if (c.code) return HomeDesk(
        listOf(Desk(say("Bài hát đã thích", "Liked Songs"), { Pages.open(Place("liked")) }) { ListCover(null, "liked", it, 12.dp) }) + lists.map { p -> Desk(p.title, { Pages.open(Place("local", p.id)) }) { ListCover(p.thumb, "local", it, 12.dp) } },
        { Tabs.go(Tab.Library) }, { openNewPlaylist() },
    )
    val boxes = buildList {
        add(Box6(say("Bài hát đã thích", "Liked Songs"), songCount(Library.liked.size), { ListCover(null, "liked", 50.dp, 12.dp) }) { Pages.open(Place("liked")) })
        lists.take(4).forEach { p -> add(Box6(p.title, songCount(p.count), { ListCover(p.thumb, "local", 50.dp, 12.dp) }) { Pages.open(Place("local", p.id)) }) }
        if (lists.size > 4) add(Box6(say("Tất cả playlist", "All playlists"), say("+${lists.size - 4} nữa", "+${lists.size - 4} more"), { Sign(Glyphs.dots, if (c.style == "haze") c.chosen else c.tonal, c.text) }) { Tabs.go(Tab.Library) })
        else add(Box6(say("Tạo playlist", "Create playlist"), say("Tạo mới", "Create"), { Sign(Glyphs.plus, c.accent, c.onAccent) }) { openNewPlaylist() })
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        boxes.chunked(2).forEachIndexed { r, pair -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEachIndexed { i, b -> Row(Modifier.weight(1f).height(62.dp).tap(b.name, 0.97f, onClick = b.open).then(if (c.minimal) Modifier else Modifier.tile(c, RoundedCornerShape(18.dp), tone = r * 2 + i).padding(6.dp)), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                b.face()
                Column(Modifier.weight(1f)) {
                    Words(b.name, 13.sp, weight = FontWeight.Bold)
                    Words(b.sub, 11.5.sp, color = c.soft)
                }
            } }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        } }
    }
}

@Composable
private fun Sign(glyph: Glyph, back: Color, color: Color) = Box(Modifier.size(50.dp).background(back, RoundedCornerShape(12.dp)), Alignment.Center) { Icon(glyph, 22.dp, color) }

/** What was heard last: a tall cover with the name under it (kit/RecentCard.tsx). */
@Composable
private fun RecentCards(songs: List<Song>) {
    val c = LocalColors.current
    LazyRow(Modifier.wide(), contentPadding = PaddingValues(horizontal = PAGE_SIDE), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        itemsIndexed(songs, { _, s -> s.id }) { i, s ->
            Column(Modifier.width(if (c.dot) 148.dp else 132.dp).tap(null, 0.96f, onHold = { openSongMenu(s) }) { Now.play(songs, i) }.tray(c, 22.dp)) {
                Cover(s.thumb, 150.dp, 22.dp, Modifier.width(132.dp))
                Words(s.title, 13.sp, Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp), color = if (Now.song?.id == s.id) c.mark else c.text, weight = FontWeight.Bold)
                Words(s.artist, 11.sp, Modifier.padding(horizontal = 4.dp), color = c.soft)
            }
        }
    }
}

/** The first ten of the chart as tall pictures with the words on them (kit/MediaCard.tsx). A tap plays on through the whole chart. */
@Composable
private fun TopCards(songs: List<Song>) {
    val context = LocalContext.current
    LazyRow(Modifier.wide(), contentPadding = PaddingValues(horizontal = PAGE_SIDE), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        itemsIndexed(songs.take(10), { _, s -> s.id }) { i, s ->
            Box(Modifier.size(210.dp, 270.dp).tap(null, 0.97f, onHold = { openSongMenu(s) }) { Now.play(songs, i) }) {
                Cover(s.thumb, 270.dp, 26.dp, Modifier.width(210.dp))
                Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0.4f to Color.Transparent, 1f to Color(0xAD000000)), RoundedCornerShape(26.dp)))
                Well(26.dp)
                Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Words("#${i + 1}", 11.sp, color = Color(0xD9FFFFFF), weight = FontWeight.SemiBold)
                        if (Now.song?.id == s.id) Icon(Glyphs.playing, 13.dp, Color(0xD9FFFFFF))
                    }
                    Words(s.title, 19.sp, Modifier.padding(top = 2.dp), color = Color.White, weight = FontWeight.ExtraBold, lines = 2)
                    Words(s.artist, 13.sp, Modifier.padding(top = 3.dp).tap(null) { openArtist(context, s.artist) }, color = Color(0xCCFFFFFF), weight = FontWeight.Medium)
                }
            }
        }
    }
}

/** A big portrait with Follow and their mix (kit/ArtistCard.tsx). */
@Composable
private fun ArtistCard(f: Favourite) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val id = Artists.id(f.name)
    val follows = id != null && Library.isSaved("artist", id)
    val picture = Artists.picture(f.name) ?: f.seed.thumb
    Box(Modifier.size(262.dp, 340.dp).tap(f.name, 0.97f) { openArtist(context, f.name) }) {
        Cover(picture, 340.dp, 30.dp, Modifier.width(262.dp))
        Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0.35f to Color.Transparent, 0.6f to Color(0x59000000), 1f to Color(0xC7000000)), RoundedCornerShape(30.dp)))
        Well(30.dp)
        Column(Modifier.align(Alignment.BottomCenter).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Words(f.name, 26.sp, color = Color.White, weight = FontWeight.Bold)
            Words(say("${f.plays} lượt nghe trong 30 ngày", if (f.plays == 1) "1 play in 30 days" else "${f.plays} plays in 30 days"), 13.sp, Modifier.padding(top = 2.dp), color = Color(0xB8FFFFFF))
            Row(Modifier.padding(top = 14.dp), Arrangement.spacedBy(8.dp)) {
                val shape = CircleShape
                Box(Modifier.weight(1f).height(46.dp).tap(null, 0.97f) {
                    scope.launch {
                        val found = try { Artists.find(f.name) } catch (e: CancellationException) { throw e } catch (e: Exception) { null }
                        if (found == null) context.toast(say("Chưa tìm được trang của ${f.name}", "No page found for ${f.name}"))
                        else Library.keep(Saved("artist", found.first, f.name, "", found.second), !Library.isSaved("artist", found.first))
                    }
                }.then(if (follows) Modifier.background(Color(0x29FFFFFF), shape).border(1.dp, Color(0x66FFFFFF), shape) else Modifier.background(Color.White, shape)), Alignment.Center) {
                    Words(if (follows) say("Đang theo dõi", "Following") else say("Theo dõi", "Follow"), 15.sp, color = if (follows) Color.White else Color(0xFF111111), weight = FontWeight.Bold)
                }
                Box(Modifier.size(46.dp).tap(say("Mix ${f.name}", "${f.name} mix")) { Now.play(listOf(f.seed), 0) }.background(Color(0x40FFFFFF), shape).border(1.dp, Color(0x4DFFFFFF), shape), Alignment.Center) { Icon(Glyphs.play, 18.dp, Color.White) }
            }
        }
    }
}

/** One big card for each artist played most: a tap plays their song and goes on with songs like it. */
@Composable
private fun Mixes(list: List<Favourite>) {
    val c = LocalColors.current
    val context = LocalContext.current
    val pages = rememberPagerState { list.size }
    Column {
        HorizontalPager(pages, Modifier.wide(), PaddingValues(horizontal = PAGE_SIDE), pageSpacing = 12.dp, key = { list.getOrNull(it)?.name ?: it }) { i ->
            val f = list.getOrNull(i) ?: return@HorizontalPager
            Box(Modifier.fillMaxWidth().height(300.dp).tap(say("Mix ${f.name}", "${f.name} mix"), 0.98f) { Now.play(listOf(f.seed), 0) }.clip(RoundedCornerShape(28.dp)).background(c.card)) {
                f.seed.thumb?.let { url -> AsyncImage(remember(url) { ImageRequest.Builder(context).data(com.henrywizzrd.zyx.android.play.Downloads.picture(url, 544)).build() }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, colorFilter = LocalColors.current.picture) }
                Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color(0x8C000000), 0.5f to Color(0x1A000000), 1f to Color(0x8C000000))))
                Well(28.dp)
                Column(Modifier.fillMaxWidth().padding(20.dp, 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Words(say("Mix ${f.name}", "${f.name} mix"), 24.sp, color = Color.White, weight = FontWeight.ExtraBold, lines = 2, align = TextAlign.Center)
                    Words(say("Vì bạn hay nghe ${f.name}", "Because you play ${f.name}"), 13.sp, Modifier.padding(top = 6.dp), color = Color(0xD9FFFFFF), align = TextAlign.Center)
                }
                Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp).height(34.dp).background(Color(0xEBFFFFFF), CircleShape).padding(horizontal = 18.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
                    Icon(Glyphs.play, 13.dp, Color(0xFF111111))
                    Words(say("Phát", "Play"), 13.sp, color = Color(0xFF111111), weight = FontWeight.ExtraBold)
                }
            }
        }
        if (list.size > 1) Row(Modifier.fillMaxWidth().padding(top = 10.dp), Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
            for (i in list.indices) Spacer(Modifier.size(if (i == pages.currentPage) 16.dp else 6.dp, 6.dp).background(c.text.copy(alpha = if (i == pages.currentPage) 0.9f else 0.3f), CircleShape))
        }
    }
}

@Composable
private fun Moment(card: Card) = Box(Modifier.size(150.dp, 170.dp).tap(card.title, 0.96f) { openCard(card) }) {
    Cover(card.thumb, 170.dp, 20.dp, Modifier.width(150.dp))
    Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0.35f to Color.Transparent, 1f to Color(0xC7000000)), RoundedCornerShape(20.dp)))
    Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
        Words(card.title, 15.sp, color = Color.White, weight = FontWeight.ExtraBold, lines = 2)
        if (card.sub.isNotEmpty()) Words(card.sub, 11.5.sp, color = Color(0xCCFFFFFF))
    }
}

// ---- a part of the day (ZYX Lab, src/components/MomentsSection.tsx: the day of somebody who works)

private enum class PartOfDay(val from: Double, val titleVi: String, val titleEn: String, val vi: String, val en: String) {
    Wake(5.0, "Thức dậy", "Waking up", "playlist nhạc buổi sáng nhẹ nhàng", "soft morning music playlist"),
    Before(6.5, "Trước giờ làm", "Before work", "playlist nhạc trước giờ đi làm", "getting ready for work music playlist"),
    Work(8.0, "Giờ làm việc", "At work", "playlist nhạc làm việc văn phòng tập trung", "office focus music playlist"),
    Lunch(11.5, "Nghỉ trưa", "Lunch break", "playlist nhạc chill giờ nghỉ trưa", "chill lunch break music playlist"),
    Afternoon(13.5, "Buổi chiều", "Afternoon", "playlist lofi làm việc buổi chiều", "lofi afternoon work playlist"),
    WayHome(17.5, "Trên đường về", "On the way home", "playlist nhạc tan làm đi đường", "drive home music playlist"),
    Evening(19.0, "Buổi tối thư giãn", "Evening unwind", "playlist nhạc thư giãn buổi tối", "evening unwind music playlist"),
    Sleep(22.5, "Trước khi ngủ", "Before sleep", "playlist nhạc dễ ngủ", "sleep relaxing music playlist");

    fun title() = say(titleVi, titleEn)
}

private fun slotNow(): PartOfDay = LocalTime.now().let { it.hour + it.minute / 60.0 }.let { h -> PartOfDay.entries.lastOrNull { h >= it.from } ?: PartOfDay.Sleep }

/** Home stays for days: the clock is looked at again each minute it is on screen. */
@Composable
private fun rememberSlot(): PartOfDay {
    val slot by produceState(slotNow()) { while (true) { value = slotNow(); delay(60_000) } }
    return slot
}

private fun momentOf(slot: PartOfDay, country: String): com.henrywizzrd.zyx.android.keep.Fetched<List<Card>> {
    // Vietnam in Vietnamese, where English is spoken in English, anywhere else in English with the country's name
    val ask = when (country) {
        "VN" -> slot.vi
        "US", "GB", "AU", "CA", "NZ", "IE" -> slot.en
        else -> "${slot.en} ${Locale.Builder().setRegion(country).build().getDisplayCountry(Locale.ENGLISH)}"
    }
    return Hot.moment(LocalDate.now().toString(), slot.name, country, ask)
}

package com.henrywizzrd.zyx.android.ui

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
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch), if (h.feed) h.feedList else h.songList, PaddingValues(PAGE_SIDE, top + 10.dp, PAGE_SIDE, dockSpace())) {
        item("switch") {
            Box(Modifier.fillMaxWidth().padding(bottom = 16.dp), Alignment.Center) {
                SongFeed(h.feed) { feed ->
                    if (feed && h.feed) scope.launch { h.feedList.scrollToItem(0); Posts.load(true) } // tapped again: the newest posts
                    h.feed = feed
                }
                AvatarButton(Modifier.align(Alignment.CenterEnd))
            }
        }
        if (h.feed) {
            feed(Posts.list, Posts.failed) { scope.launch { Posts.load(true) } }
            return@LazyColumn
        }
        item("hello") { Words(hello(), 30.sp, Modifier.padding(bottom = 14.dp), weight = FontWeight.ExtraBold) }
        item("mine") { Mine() }
        if (Library.recent.isNotEmpty()) item("recent") {
            Column {
                Head(say("Nghe gần đây", "Recently played")) { Pages.open(Place("history")) }
                SongCards(Library.recent.take(20), false)
            }
        }
        val fits = moment.value
        if (fits == null && !moment.failed || !fits.isNullOrEmpty()) item("moment") {
            Column {
                Head(say("Hợp lúc này", "For right now"))
                Words(slot.title(), 14.sp, Modifier.padding(bottom = 12.dp), color = LocalColors.current.soft, weight = FontWeight.SemiBold)
                if (fits == null) WaitRow(150.dp, 170.dp)
                else LazyRow(Modifier.wide(), contentPadding = PaddingValues(horizontal = PAGE_SIDE), horizontalArrangement = Arrangement.spacedBy(12.dp)) { items(fits, { it.id }) { Moment(it) } }
            }
        }
        val hot = week.value
        if (hot == null && !week.failed || !hot.isNullOrEmpty()) item("trending") {
            Column {
                Head(say("Thịnh hành", "Trending")) { Pages.open(Place("trending", Kept.country)) }
                if (hot == null) WaitRow() else SongCards(hot.take(10), true, hot)
            }
        }
        if (!new) item("artists") {
            Column {
                Head(say("Nghệ sĩ bạn nghe nhiều", "Top artists"))
                LazyRow(Modifier.wide(), contentPadding = PaddingValues(horizontal = PAGE_SIDE), horizontalArrangement = Arrangement.spacedBy(14.dp)) { items(Library.favourites, { it.name }) { ArtistCard(it) } }
            }
        }
        val front = Hot.front.value
        if (!new) item("foryou") {
            Column {
                Head(say("Gợi ý cho bạn", "Recommended for you"))
                Mixes(Library.favourites.take(6))
            }
        } else {
            val songs = front.orEmpty().flatMap { it.cards }.mapNotNull { it.song }.distinctBy { it.id }.take(12)
            if (songs.isNotEmpty()) item("foryou") {
                Column {
                    Head(say("Gợi ý cho bạn", "Recommended for you"))
                    SongCards(songs, false)
                }
            }
        }
        val picks = (front.orEmpty() + Hot.explore.value.orEmpty()).flatMap { it.cards }.filter { it.kind == "playlist" || it.kind == "album" }.distinctBy { it.id }.take(12)
        if (picks.isNotEmpty()) item("picks") {
            Column {
                Head(say("Playlist chọn sẵn", "Playlist picks"))
                CardRow(picks, 150.dp)
            }
        }
        if (!Net.online && hot == null) item("offline") { Words(say("Không có mạng, chỉ phát được bài đã tải", "Offline, only downloaded songs can play"), 14.sp, Modifier.padding(top = 24.dp), color = LocalColors.current.soft, lines = 2) }
    }
}

private fun hello() = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 4..10 -> say("Chào buổi sáng", "Good morning")
    in 11..13 -> say("Chào buổi trưa", "Good afternoon")
    in 14..17 -> say("Chào buổi chiều", "Good afternoon")
    else -> say("Chào buổi tối", "Good evening")
}

@Composable
private fun SongFeed(feed: Boolean, onPick: (Boolean) -> Unit) {
    val c = LocalColors.current
    val x by animateDpAsState(if (feed) 100.dp else 0.dp, spring(0.8f, 500f), label = "switch")
    Box(Modifier.size(210.dp, 52.dp).background(if (c.dark) c.card else Color.White, CircleShape).padding(5.dp)) {
        Spacer(Modifier.offset { androidx.compose.ui.unit.IntOffset(x.roundToPx(), 0) }.width(100.dp).fillMaxHeight().background(c.chosen, CircleShape))
        Row {
            for ((v, name) in listOf(false to "Song", true to "Feed")) Box(Modifier.width(100.dp).fillMaxHeight().semantics { selected = v == feed }.tap(null, 0.96f) { onPick(v) }, Alignment.Center) {
                Words(name, 16.sp, color = if (v == feed) c.text else c.soft, weight = FontWeight.Bold)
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
    val boxes = buildList {
        add(Box6(say("Bài hát đã thích", "Liked Songs"), songCount(Library.liked.size), { ListCover(null, "liked", 48.dp, 12.dp) }) { Pages.open(Place("liked")) })
        lists.take(4).forEach { p -> add(Box6(p.title, songCount(p.count), { ListCover(p.thumb, "local", 48.dp, 12.dp) }) { Pages.open(Place("local", p.id)) }) }
        if (lists.size > 4) add(Box6(say("Tất cả playlist", "All playlists"), say("Thêm ${lists.size - 4}", "${lists.size - 4} more"), { Sign(Glyphs.dots, c.chosen, c.text) }) { Tabs.go(Tab.Library) })
        else add(Box6(say("Playlist mới", "New playlist"), say("Tạo mới", "Create"), { Sign(Glyphs.plus, c.accent, c.onAccent) }) { openNewPlaylist() })
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (pair in boxes.chunked(2)) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (b in pair) Row(Modifier.weight(1f).height(62.dp).tap(b.name, 0.97f, onClick = b.open).background(c.card, RoundedCornerShape(18.dp)).padding(7.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                b.face()
                Column(Modifier.weight(1f)) {
                    Words(b.name, 13.5.sp, weight = FontWeight.Bold)
                    Words(b.sub, 11.5.sp, color = c.soft)
                }
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun Sign(glyph: Glyph, back: Color, color: Color) = Box(Modifier.size(48.dp).background(back, RoundedCornerShape(12.dp)), Alignment.Center) { Icon(glyph, 22.dp, color) }

/** Songs side by side; [numbers]: their place in the chart. A tap plays on through [all]. */
@Composable
private fun SongCards(songs: List<Song>, numbers: Boolean, all: List<Song> = songs) {
    val c = LocalColors.current
    LazyRow(Modifier.wide(), contentPadding = PaddingValues(horizontal = PAGE_SIDE), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        itemsIndexed(songs, { _, s -> s.id }) { i, s ->
            Column(Modifier.width(128.dp).tap(null, 0.96f, onHold = { openSongMenu(s) }) { Now.play(all, i) }) {
                Box {
                    Cover(s.thumb, 128.dp, 18.dp)
                    if (numbers) Box(Modifier.padding(8.dp).background(Color(0x99000000), RoundedCornerShape(9.dp)).padding(horizontal = 7.dp, vertical = 2.dp)) { Words("${i + 1}", 12.5.sp, color = Color.White, weight = FontWeight.Bold) }
                }
                Words(s.title, 14.5.sp, Modifier.padding(top = 8.dp), color = if (Now.song?.id == s.id) c.accent else c.text, weight = FontWeight.SemiBold)
                Words(s.artist, 13.sp, color = c.soft)
            }
        }
    }
}

@Composable
private fun ArtistCard(f: Favourite) {
    val c = LocalColors.current
    val context = LocalContext.current
    Column(Modifier.width(112.dp).tap(f.name, 0.96f) { openArtist(context, f.name) }, horizontalAlignment = Alignment.CenterHorizontally) {
        Cover(Artists.picture(f.name) ?: f.seed.thumb, 112.dp, 56.dp)
        Words(f.name, 14.sp, Modifier.padding(top = 8.dp), weight = FontWeight.SemiBold)
        Words(say("${f.plays} lượt nghe", if (f.plays == 1) "1 play" else "${f.plays} plays"), 12.5.sp, color = c.soft)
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
            Box(Modifier.fillMaxWidth().height(230.dp).tap(say("Mix ${f.name}", "${f.name} mix"), 0.98f) { Now.play(listOf(f.seed), 0) }.clip(RoundedCornerShape(26.dp)).background(c.card)) {
                f.seed.thumb?.let { url -> AsyncImage(remember(url) { ImageRequest.Builder(context).data(com.henrywizzrd.zyx.android.play.Downloads.picture(url, 544)).build() }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color(0x8C000000), 0.5f to Color(0x1A000000), 1f to Color(0x8C000000))))
                Column(Modifier.fillMaxWidth().padding(20.dp, 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Words(say("Mix ${f.name}", "${f.name} mix"), 24.sp, color = Color.White, weight = FontWeight.ExtraBold, lines = 2, align = TextAlign.Center)
                    Words(say("Vì bạn hay nghe ${f.name}", "Because you play ${f.name}"), 13.sp, Modifier.padding(top = 6.dp), color = Color(0xD9FFFFFF), align = TextAlign.Center)
                }
                Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp).height(36.dp).background(Color(0xEBFFFFFF), CircleShape).padding(horizontal = 18.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
                    PlayPauseIcon(false, 12.dp, Color(0xFF111111))
                    Words(say("Phát", "Play"), 13.5.sp, color = Color(0xFF111111), weight = FontWeight.Bold)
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

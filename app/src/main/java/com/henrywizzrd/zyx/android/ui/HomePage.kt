package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.Hot
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

private fun songs(n: Int) = if (n == 1) "1 song" else "$n songs"

private object Home {
    var feed by mutableStateOf(false)
    var hot by mutableStateOf<List<Song>?>(null)
    val songList = LazyListState()
    val feedList = LazyListState()
}

/** Home: Song and Feed under one switch, as in ZYX Lab. */
@Composable
fun HomePage(onLiked: () -> Unit) {
    val scope = rememberCoroutineScope()
    val h = Home
    LaunchedEffect(h.feed) {
        OpenPage.name = if (h.feed) "feed" else "home"
        if (h.feed && Posts.list == null) Posts.load(true)
    }
    LaunchedEffect(Unit) {
        if (h.hot != null) return@LaunchedEffect
        try {
            h.hot = Hot.load(Locale.getDefault().country.ifEmpty { "VN" })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.add("home", "trending failed: ${e.message?.take(200)} · ui/HomePage.kt")
        }
    }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch), if (h.feed) h.feedList else h.songList, PaddingValues(16.dp, top + 10.dp, 16.dp, dockSpace())) {
        item("switch") {
            Box(Modifier.fillMaxWidth().padding(bottom = 16.dp), Alignment.Center) {
                SongFeed(h.feed) { feed ->
                    if (feed && h.feed) scope.launch { h.feedList.scrollToItem(0); Posts.load(true) } // tapped again: the newest posts
                    h.feed = feed
                }
            }
        }
        if (h.feed) {
            feed(Posts.list, Posts.failed) { scope.launch { Posts.load(true) } }
            return@LazyColumn
        }
        item("hello") { Words(hello(), 30.sp, Modifier.padding(bottom = 14.dp), weight = FontWeight.ExtraBold) }
        item("liked") { LikedTile(onLiked) }
        if (Kept.recent.isNotEmpty()) item("recent") {
            Column {
                Head(say("Nghe gần đây", "Recently played"))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(Kept.recent.take(20), key = { _, s -> s.id }) { i, s ->
                        Column(Modifier.width(128.dp).tap(null, 0.96f, onHold = { openSongMenu(s) }) { Now.play(Kept.recent, i) }) {
                            Cover(s.thumb, 128.dp, 18.dp)
                            Words(s.title, 14.5.sp, Modifier.padding(top = 8.dp), color = if (Now.song?.id == s.id) LocalColors.current.accent else LocalColors.current.text, weight = FontWeight.SemiBold)
                            Words(s.artist, 13.sp, color = LocalColors.current.soft)
                        }
                    }
                }
            }
        }
        val hot = h.hot
        if (!hot.isNullOrEmpty()) {
            item("trending") { Head(say("Top bài hát tuần này", "Top songs this week")) }
            itemsIndexed(hot.take(20), key = { _, s -> "h:${s.id}" }, contentType = { _, _ -> "song" }) { i, s -> SongRow(s, i + 1) { Now.play(hot, i) } }
        }
    }
}

private fun hello() = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 4..10 -> say("Chào buổi sáng", "Good morning")
    in 11..13 -> say("Chào buổi trưa", "Good afternoon")
    in 14..17 -> say("Chào buổi chiều", "Good afternoon")
    else -> say("Chào buổi tối", "Good evening")
}

@Composable
private fun Head(text: String) = Words(text, 20.sp, Modifier.padding(top = 22.dp, bottom = 10.dp), weight = FontWeight.Bold)

@Composable
private fun SongFeed(feed: Boolean, onPick: (Boolean) -> Unit) {
    val c = LocalColors.current
    val x by animateDpAsState(if (feed) 105.dp else 0.dp, spring(0.8f, 500f), label = "switch")
    Box(Modifier.size(220.dp, 52.dp).background(if (c.dark) c.card else Color.White, CircleShape).padding(5.dp)) {
        Spacer(Modifier.offset { androidx.compose.ui.unit.IntOffset(x.roundToPx(), 0) }.width(105.dp).fillMaxHeight().background(c.chosen, CircleShape))
        Row {
            for ((v, name) in listOf(false to "Song", true to "Feed")) Box(Modifier.width(105.dp).fillMaxHeight().semantics { selected = v == feed }.tap(null, 0.96f) { onPick(v) }, Alignment.Center) {
                Words(name, 16.sp, color = if (v == feed) c.text else c.soft, weight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LikedTile(onTap: () -> Unit) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().tap(null, 0.98f, onClick = onTap).background(c.card, RoundedCornerShape(20.dp)).padding(10.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        Heart(56, 14)
        Column(Modifier.weight(1f)) {
            Words(say("Bài hát đã thích", "Liked Songs"), 16.sp, weight = FontWeight.Bold)
            Words(say("${Kept.liked.size} bài", songs(Kept.liked.size)), 13.5.sp, color = c.soft)
        }
    }
}

@Composable
private fun Heart(size: Int, round: Int) = Box(Modifier.size(size.dp).background(Color(0xFF5B3CC4), RoundedCornerShape(round.dp)), Alignment.Center) { Icon(Glyphs.heartFull, (size * 0.42f).dp, Color(0xD9FFFFFF)) }

/** Library: until playlists arrive, the songs liked on this phone. */
@Composable
fun LibraryPage() {
    val c = LocalColors.current
    val liked = Kept.liked
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch), contentPadding = PaddingValues(16.dp, top + 14.dp, 16.dp, dockSpace())) {
        item("title") { Words(nameOf(Tab.Library), 30.sp, Modifier.padding(bottom = 14.dp), weight = FontWeight.ExtraBold) }
        item("liked") {
            Row(Modifier.fillMaxWidth().background(c.card, RoundedCornerShape(24.dp)).padding(14.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                Heart(76, 18)
                Column(Modifier.weight(1f)) {
                    Words(say("Bài hát đã thích", "Liked Songs"), 18.sp, weight = FontWeight.Bold, lines = 2)
                    Words(say("${liked.size} bài", songs(liked.size)), 14.sp, color = c.soft)
                }
                if (liked.isNotEmpty()) Box(Modifier.size(52.dp).tap(say("Phát", "Play")) { Now.play(liked, 0) }.background(c.accent, CircleShape), Alignment.Center) { PlayPauseIcon(false, 22.dp, if (c.dark) Color.Black else Color.White) }
            }
        }
        if (liked.isEmpty()) item("none") { Note(say("Bấm dấu cộng trong trình phát để lưu bài vào đây", "Tap the plus in the player to keep a song here")) }
        itemsIndexed(liked, key = { _, s -> s.id }, contentType = { _, _ -> "song" }) { i, s -> SongRow(s, null) { Now.play(liked, i) } }
    }
}

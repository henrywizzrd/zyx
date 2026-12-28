package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Attached
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.link.Feed
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val MOST = 500

/** A new post: words, and one song, playlist, album or artist with them (ZYX Lab, src/components/PostComposer.tsx). */
@Composable
fun ComposePage(from: Attached?, onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var song by remember { mutableStateOf(from) }
    var picking by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val can = !busy && (text.isNotBlank() || song != null)
    androidx.activity.compose.BackHandler(picking) { picking = false }
    LaunchedEffect(picking) { if (!picking) { delay(350); runCatching { focus.requestFocus() } } }
    fun post() {
        busy = true
        scope.launch {
            try {
                Feed.publish(text, song)
                context.toast(say("Đã đăng", "Posted"))
                onBack()
                Posts.load(true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("feed", "post not sent: ${e.message?.take(160)} · ui/ComposePage.kt")
                context.toast(say("Có lỗi, thử lại sau nhé", "Something went wrong, try again later"))
            }
            busy = false
        }
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.height(44.dp).tap(null) { if (picking) picking = false else onBack() }, Alignment.Center) { Words(if (picking) say("Quay lại", "Back") else say("Huỷ", "Cancel"), 16.sp) }
            Words(if (picking) say("Đính kèm", "Attach") else say("Bài mới", "New post"), 16.sp, Modifier.weight(1f), weight = FontWeight.ExtraBold, align = androidx.compose.ui.text.style.TextAlign.Center)
            if (!picking) Box(Modifier.height(34.dp).graphicsLayer { alpha = if (can) 1f else 0.35f }.tap(null, enabled = can) { post() }.background(c.accent, CircleShape).padding(horizontal = 16.dp), Alignment.Center) {
                if (busy) Waiting(16.dp, c.onAccent) else Words(say("Đăng", "Post"), 14.5.sp, color = c.onAccent, weight = FontWeight.ExtraBold)
            } else Spacer(Modifier.width(50.dp))
        }
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(c.line))
        if (picking) Choose { song = it; picking = false }
        else {
            Row(Modifier.weight(1f).padding(16.dp), Arrangement.spacedBy(12.dp)) {
                Avatar(42.dp, null)
                Column(Modifier.weight(1f)) {
                    Words(Account.looks?.name ?: Account.me?.username.orEmpty(), 15.sp, weight = FontWeight.Bold)
                    BasicTextField(
                        text, { text = it.take(MOST) }, Modifier.weight(1f, false).fillMaxWidth().padding(top = 4.dp).heightIn(min = 80.dp).focusRequester(focus),
                        textStyle = TextStyle(color = c.text, fontSize = 16.sp, lineHeight = 22.sp).face(LocalColors.current), cursorBrush = SolidColor(c.accent), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    ) { inner -> Box { if (text.isEmpty()) Words(say("Bạn đang nghĩ gì về âm nhạc hôm nay?", "What's on your mind about music today?"), 16.sp, color = c.soft, lines = 2); inner() } }
                    val s = song
                    if (s == null) Row(Modifier.padding(top = 10.dp).height(40.dp).tap(null) { picking = true }.pressed(c, CircleShape).padding(horizontal = 14.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                        Icon(Glyphs.song, 16.dp, c.text)
                        Words(say("Đính kèm nhạc", "Attach music"), 14.5.sp, weight = FontWeight.SemiBold)
                    } else Row(Modifier.padding(top = 10.dp).fillMaxWidth().border(1.dp, c.line, RoundedCornerShape(14.dp)).padding(10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                        Shown(s, 52.dp)
                        Column(Modifier.weight(1f)) {
                            Words(s.title, 15.sp, weight = FontWeight.Bold)
                            Words(nameOfKind(s.kind) + if (s.sub.isEmpty()) "" else ", ${s.sub}", 12.sp, color = c.soft)
                        }
                        Box(Modifier.size(40.dp).tap(say("Bỏ đính kèm", "Remove the attachment")) { song = null }, Alignment.Center) { Icon(Glyphs.clear, 22.dp, c.soft) }
                    }
                }
            }
            val left = MOST - text.length
            Words("$left", 13.sp, Modifier.align(Alignment.End).padding(16.dp, 10.dp), color = if (left < 50) RED else c.soft, weight = FontWeight.SemiBold)
        }
    }
}

fun attach(s: Song) = Attached("song", s.id, s.title, s.artist, s.thumb, s, "yt", null)

private fun nameOfKind(kind: String) = when (kind) { "song" -> say("Bài hát", "Song"); "album" -> "Album"; "artist" -> say("Nghệ sĩ", "Artist"); else -> "Playlist" }

@Composable
private fun Shown(a: Attached, side: androidx.compose.ui.unit.Dp) {
    if (a.thumb == null && a.kind == "playlist") ListCover(null, if (a.source == "liked") "liked" else "local", side, 10.dp)
    else Cover(a.thumb, side, if (a.kind == "artist") side / 2 else 10.dp)
}

/** From Library (lists, albums, artists, then songs) or from a search of YouTube Music. */
@Composable
private fun Choose(onPick: (Attached) -> Unit) {
    val c = LocalColors.current
    var from by remember { mutableStateOf("library") }
    var find by remember(from) { mutableStateOf("") }
    var online by remember { mutableStateOf<List<Attached>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    val words = find.trim()
    LaunchedEffect(words, from) {
        online = emptyList()
        busy = false
        if (words.length < 2 || from == "library") return@LaunchedEffect
        delay(400)
        busy = true
        try {
            val got = Engine.search(words, "all")
            fun card(k: com.henrywizzrd.zyx.android.link.Card) = Attached(k.kind, k.id, k.title, k.sub, k.thumb, null, "yt", null)
            online = got.songs.take(12).map(::attach) + got.albums.map(::card) + got.artists.map(::card)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.add("feed", "nothing to attach: ${e.message?.take(120)} · ui/ComposePage.kt")
        }
        busy = false
    }
    val me = Account.me?.id
    val lists = remember(Library.playlists, Library.saved) {
        listOf(Attached("playlist", "liked", say("Bài hát đã thích", "Liked Songs"), songCount(Library.liked.size), null, null, "liked", null)) +
            Library.playlists.map { Attached("playlist", it.id, it.title, songCount(it.count), it.thumb, null, "local", me) } +
            Library.saved.filter { it.kind == "playlist" || it.kind == "album" || it.kind == "artist" }.map { Attached(it.kind, it.id, it.title, it.sub, it.thumb, null, "yt", null) }
    }
    val songs = remember(Library.recent, Library.liked) { (Library.recent + Library.liked).distinctBy { it.id }.map(::attach) }
    fun fits(a: Attached) = words.isEmpty() || a.title.contains(words, true) || a.sub.contains(words, true)
    Column(Modifier.padding(horizontal = 16.dp)) {
        Pick2(listOf("library" to say("Thư viện", "Library"), "search" to say("Tìm kiếm", "Search")), from, Modifier.padding(top = 12.dp)) { from = it }
        FindField(find, if (from == "library") say("Lọc trong Thư viện", "Filter your library") else say("Tìm bài hát, album, nghệ sĩ", "Songs, albums, artists"), { find = it }, Modifier.padding(vertical = 12.dp).fillMaxWidth())
        LazyColumn(Modifier.fillMaxSize()) {
            fun rows(tag: String, list: List<Attached>) = items(list, { "$tag:${it.source}:${it.kind}:${it.id}" }) { a ->
                Row(Modifier.fillMaxWidth().tap(null, 0.98f) { onPick(a) }.padding(vertical = 7.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Shown(a, 48.dp)
                    Column(Modifier.weight(1f)) {
                        Words(a.title, 15.sp, weight = FontWeight.SemiBold)
                        Words(nameOfKind(a.kind) + if (a.sub.isEmpty()) "" else ", ${a.sub}", 13.sp, color = c.soft)
                    }
                    Icon(Glyphs.plus, 18.dp, c.soft)
                }
            }
            if (from == "library") {
                rows("l", lists.filter(::fits))
                if (songs.any(::fits)) item("songs") { Words(say("Bài hát của bạn", "Your songs"), 15.sp, Modifier.padding(top = 18.dp, bottom = 4.dp), weight = FontWeight.Bold) }
                rows("s", songs.filter(::fits).take(if (words.isEmpty()) 30 else 60))
            } else {
                rows("o", online)
                if (busy) item("busy") { Box(Modifier.fillMaxWidth().padding(20.dp), Alignment.Center) { Waiting(24.dp, c.soft) } }
                else if (online.isEmpty()) item("hint") { Note(if (words.length < 2) say("Gõ tên bài hát, album hoặc nghệ sĩ", "Type a song, album or artist") else say("Không có kết quả", "No results")) }
            }
        }
    }
}

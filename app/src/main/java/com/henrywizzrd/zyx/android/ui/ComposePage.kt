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
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.link.Feed
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val MOST = 500

/** A new post: words, and one song with them (ZYX Lab, src/components/PostComposer.tsx). */
@Composable
fun ComposePage(from: Song?, onBack: () -> Unit) {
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
        if (picking) Songs { song = it; picking = false }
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
                        Cover(s.thumb, 52.dp, 8.dp)
                        Column(Modifier.weight(1f)) {
                            Words(s.title, 15.sp, weight = FontWeight.Bold)
                            Words(s.artist, 12.sp, color = c.soft)
                        }
                        Box(Modifier.size(40.dp).tap(say("Bỏ bài hát", "Remove the song")) { song = null }, Alignment.Center) { Icon(Glyphs.clear, 22.dp, c.soft) }
                    }
                }
            }
            val left = MOST - text.length
            Words("$left", 13.sp, Modifier.align(Alignment.End).padding(16.dp, 10.dp), color = if (left < 50) RED else c.soft, weight = FontWeight.SemiBold)
        }
    }
}

/** The songs of this phone first, then what YouTube Music finds for the same words. */
@Composable
private fun Songs(onPick: (Song) -> Unit) {
    val c = LocalColors.current
    var find by remember { mutableStateOf("") }
    var online by remember { mutableStateOf<List<Song>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    val words = find.trim()
    LaunchedEffect(words) {
        online = emptyList()
        busy = false
        if (words.length < 2) return@LaunchedEffect
        delay(450)
        busy = true
        try {
            online = Engine.search(words, "song").songs
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.add("feed", "no songs to attach: ${e.message?.take(120)} · ui/ComposePage.kt")
        }
        busy = false
    }
    val mine = (Library.recent + Library.liked).distinctBy { it.id }.filter { words.isEmpty() || it.title.contains(words, true) || it.artist.contains(words, true) }.take(if (words.isEmpty()) 30 else 8)
    val have = mine.mapTo(HashSet()) { it.id }
    Column(Modifier.padding(horizontal = 16.dp)) {
        FindField(find, say("Tìm bài hát", "Search for a song"), { find = it }, Modifier.padding(vertical = 12.dp).fillMaxWidth())
        LazyColumn(Modifier.fillMaxSize()) {
            items(mine + online.filter { it.id !in have }, { it.id }) { s ->
                Row(Modifier.fillMaxWidth().tap(null, 0.98f) { onPick(s) }.padding(vertical = 7.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Cover(s.thumb, 48.dp, 10.dp)
                    Column(Modifier.weight(1f)) {
                        Words(s.title, 15.sp, weight = FontWeight.SemiBold)
                        Words(s.artist, 13.sp, color = c.soft)
                    }
                }
            }
            if (busy) item("busy") { Box(Modifier.fillMaxWidth().padding(20.dp), Alignment.Center) { Waiting(24.dp, c.soft) } }
        }
    }
}

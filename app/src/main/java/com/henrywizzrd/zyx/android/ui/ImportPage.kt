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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.keep.Lost
import com.henrywizzrd.zyx.android.link.Import
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.link.Step
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private fun nameOf(from: String) = when (from) { "spotify" -> "Spotify"; "soundcloud" -> "SoundCloud"; "youtube" -> "YouTube Music"; else -> "ZYX" }

/** A playlist from a link (ZYX Lab, src/screens/ImportScreen.tsx). */
@Composable
fun ImportPage(onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    var link by remember { mutableStateOf("") }
    DisposableEffect(Unit) {
        Import.watched = true
        onDispose {
            Import.watched = false
            Import.clear() // a result that has been seen is not shown again
        }
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = PAGE_SIDE).padding(bottom = dockSpace())) {
        Box(Modifier.padding(top = 6.dp, bottom = 18.dp)) { TopButton(Glyphs.back, say("Quay lại", "Back"), onBack) }
        Words(say("Nhập playlist", "Import a playlist"), 30.sp, Modifier.padding(bottom = 16.dp), weight = FontWeight.ExtraBold, lines = 2)
        when (val s = Import.step) {
            is Step.Idle, is Step.Failed -> {
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                    TextBox(link, { link = it }, say("Link playlist hoặc album", "Playlist or album link"), Modifier.weight(1f), keys = KeyboardType.Uri, last = true) { Import.start(context, link) }
                    Box(Modifier.height(54.dp).tap(null) {
                        val text = (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()?.trim().orEmpty()
                        if (text.isEmpty()) context.toast(say("Chưa có gì để dán", "Nothing to paste")) else link = text.take(2000)
                    }.border(1.dp, c.soft.copy(alpha = 0.4f), RoundedCornerShape(17.dp)).padding(horizontal = 18.dp), Alignment.Center) { Words(say("Dán", "Paste"), 15.5.sp, weight = FontWeight.SemiBold) }
                }
                if (s is Step.Failed) Words(s.text, 14.5.sp, Modifier.padding(top = 12.dp, start = 4.dp), color = RED, weight = FontWeight.Medium, lines = 5)
                Words(say("Link phải để công khai. Playlist mới giữ đúng thứ tự bài.", "The link has to be public. Your new playlist keeps the same order."), 14.sp, Modifier.padding(top = 12.dp, start = 4.dp), color = c.soft, lines = 3)
                Big(say("Nhập playlist", "Import playlist"), Modifier.padding(top = 18.dp).graphicsLayer { alpha = if (link.isBlank()) 0.5f else 1f }) { Import.start(context, link) }
                Head(say("Nhập được từ", "Works with"))
                Column(Modifier.fillMaxWidth().raised(c, RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 6.dp)) {
                    for ((name, how) in listOf("ZYX" to true, "YouTube Music" to true, "Spotify" to false, "SoundCloud" to false)) Row(Modifier.height(44.dp), verticalAlignment = Alignment.CenterVertically) {
                        Words(name, 15.5.sp, Modifier.weight(1f), weight = FontWeight.SemiBold)
                        Words(if (how) say("Đúng bài", "Same songs") else say("Bài khớp nhất", "Closest match"), 14.sp, color = c.soft)
                    }
                }
                Words(say("Bài chỉ có trên SoundCloud có thể không tìm thấy.", "Songs that exist only on SoundCloud may not be found."), 13.5.sp, Modifier.padding(top = 10.dp, start = 4.dp), color = c.soft, lines = 2)
            }
            is Step.Reading -> {
                Words(say("Đang đọc playlist…", "Reading the playlist…"), 17.sp, Modifier.padding(vertical = 30.dp), weight = FontWeight.SemiBold)
                Big(say("Dừng", "Stop"), filled = false) { Import.stop() }
            }
            is Step.Matching -> {
                Named(s.name, s.cover, "${nameOf(s.from)}, ${songCount(s.total)}")
                Box(Modifier.padding(top = 22.dp).fillMaxWidth().height(8.dp).clip(CircleShape).background(c.wait)) {
                    Spacer(Modifier.fillMaxHeight().fillMaxWidth(s.done.toFloat() / s.total).background(c.accent, CircleShape))
                }
                Words(say("Đã dò ${s.done}/${s.total} bài", "${s.done} of ${s.total} songs checked"), 15.sp, Modifier.padding(top = 12.dp), weight = FontWeight.SemiBold)
                Words(say("Bạn có thể rời trang này, miễn là app còn mở. ZYX sẽ báo khi xong.", "You can leave this page while ZYX stays open. It tells you when it is done."), 14.sp, Modifier.padding(top = 4.dp, bottom = 20.dp), color = c.soft, lines = 3)
                Big(say("Dừng", "Stop"), filled = false) { Import.stop() }
            }
            is Step.Done -> {
                Named(s.name, s.cover, "${nameOf(s.from)}, ${songCount(s.whole)}")
                Words(say("Đã thêm ${s.added}/${s.total} bài", "${s.added} of ${s.total} songs added"), 18.sp, Modifier.padding(top = 20.dp), weight = FontWeight.Bold)
                if (s.repeats > 0) Words(say("${s.repeats} bài lặp lại (vẫn giữ trong playlist)", "${s.repeats} repeats (kept in the playlist)"), 14.sp, Modifier.padding(top = 4.dp), color = c.soft)
                val hours = s.waitSec?.let { (it + 3599) / 3600 }
                val short = when {
                    s.cut != null -> say("Spotify chỉ cho đọc ${s.cut} bài đầu lúc này.", "Spotify only let ZYX read the first ${s.cut} songs right now.") + " " + if (hours != null) say("Thử lại sau khoảng $hours giờ.", "Try again in about $hours hours.") else say("Hãy thử lại sau.", "Try again later.")
                    s.whole > s.total -> say("${nameOf(s.from)} chỉ cho đọc ${s.total}/${s.whole} bài của playlist này", "${nameOf(s.from)} only shared ${s.total}/${s.whole} songs of this playlist")
                    else -> null
                }
                if (short != null) Words(short, 14.sp, Modifier.padding(top = 6.dp), color = c.soft, lines = 3)
                val lost = Library.missing[s.list]?.songs?.size ?: 0
                if (lost > 0) MissingLine(s.list, lost, Modifier.padding(top = 16.dp))
                Big(say("Mở playlist", "Open playlist"), Modifier.padding(top = 20.dp)) { Pages.open(Place("local", s.list)) }
                Big(say("Nhập playlist khác", "Import another"), Modifier.padding(top = 10.dp), filled = false) { link = ""; Import.clear() }
            }
        }
    }
}

@Composable
private fun Named(name: String, cover: String?, sub: String) = Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
    Cover(cover, 76.dp, 16.dp)
    Column(Modifier.weight(1f)) {
        Words(name, 18.sp, weight = FontWeight.Bold, lines = 2)
        Words(sub, 14.sp, Modifier.padding(top = 2.dp), color = LocalColors.current.soft)
    }
}

/** "n songs not found", leading to the page where they can be looked for. */
@Composable
fun MissingLine(list: String, n: Int, modifier: Modifier = Modifier) {
    val c = LocalColors.current
    Row(modifier.fillMaxWidth().tap(null, 0.98f) { Pages.open(Place("missing", list)) }.raised(c, RoundedCornerShape(18.dp)).padding(16.dp, 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Words(say("Chưa tìm thấy $n bài", "Songs not found: $n"), 15.5.sp, weight = FontWeight.SemiBold)
            Words(say("Tìm ngay hoặc để sau, danh sách được giữ lại", "Find them now or later, the list is kept"), 13.sp, color = c.soft, lines = 2)
        }
        Icon(Glyphs.back, 15.dp, c.soft, Modifier.graphicsLayer { rotationZ = 180f })
    }
}

/** The songs an import did not find. */
@Composable
fun MissingPage(place: Place, onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val what = Library.missing[place.id]
    LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch).statusBarsPadding(), contentPadding = PaddingValues(PAGE_SIDE, 6.dp, PAGE_SIDE, dockSpace())) {
        item("head") {
            Column {
                TopButton(Glyphs.back, say("Quay lại", "Back"), onBack)
                Words(say("Chưa tìm thấy", "Not found"), 30.sp, Modifier.padding(top = 18.dp), weight = FontWeight.ExtraBold)
                if (what != null) {
                    Words(say("Từ ${what.name}. Bài bạn chọn sẽ về đúng vị trí cũ trong playlist.", "From ${what.name}. Songs you pick go back to their own place in the playlist."), 14.5.sp, Modifier.padding(top = 6.dp), color = c.soft, lines = 3)
                    Box(Modifier.height(44.dp).tap(null) {
                        (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("ZYX", what.songs.joinToString("\n") { listOf(it.title, it.artists.joinToString(", ")).filter(String::isNotEmpty).joinToString(" - ") }))
                        context.toast(say("Đã chép danh sách", "List copied"))
                    }, Alignment.Center) { Words(say("Chép danh sách", "Copy this list"), 14.5.sp, color = c.mark, weight = FontWeight.SemiBold) }
                } else Note(say("Không còn bài nào phải tìm", "Nothing left to find"))
            }
        }
        items(what?.songs.orEmpty(), { it.at }) { lost ->
            Row(Modifier.animateItem().fillMaxWidth().padding(vertical = 8.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Words(lost.title, 15.5.sp, weight = FontWeight.SemiBold)
                    Words(lost.artists.joinToString(", "), 13.5.sp, color = c.soft)
                }
                Box(Modifier.height(38.dp).tap(null) { openFind(place.id, lost) }.background(c.accent, CircleShape).padding(horizontal = 18.dp), Alignment.Center) { Words(say("Tìm", "Find"), 14.5.sp, color = c.onAccent, weight = FontWeight.Bold) }
                Box(Modifier.size(38.dp).tap(say("Bỏ bài này", "Leave it out")) { Library.leaveOut(place.id, lost) }, Alignment.Center) { Icon(Glyphs.close, 16.dp, c.soft) }
            }
        }
    }
}

private fun clock(s: Int) = "%d:%02d".format(s / 60, s % 60)

/**
 * Finds one missing song (ZYX Lab, src/components/FindSongSheet.tsx): the closest ones first, or the words typed instead. A tap
 * on a picture plays it right here while the music waits; "Add" puts it in its own place in the playlist.
 */
private fun openFind(list: String, lost: Lost) = Popup.open { close ->
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf(TextFieldValue((listOf(lost.title) + lost.artists.take(1)).joinToString(" "))) }
    var got by remember { mutableStateOf<List<Song>?>(null) }
    var failed by remember { mutableStateOf(false) }
    val preview = remember { com.henrywizzrd.zyx.android.play.Preview(context.applicationContext) }
    DisposableEffect(Unit) { onDispose { preview.stop() } }
    LaunchedEffect(preview.playing) { while (preview.playing) { preview.tick(); kotlinx.coroutines.delay(300) } }
    fun look(own: String?) {
        got = null
        failed = false
        scope.launch {
            try {
                got = Import.closest(lost, own)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failed = true
            }
        }
    }
    LaunchedEffect(Unit) { look(null) }
    PopTitle(lost.title, lost.artists.joinToString(", "), 36.dp)
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp).height(48.dp).background(c.fill, CircleShape).padding(horizontal = 16.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
        Icon(Glyphs.find, 18.dp, c.soft)
        BasicTextField(text, { text = it }, Modifier.weight(1f), textStyle = TextStyle(color = c.text, fontSize = 16.sp).face(LocalColors.current), singleLine = true, cursorBrush = SolidColor(c.accent), keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { if (text.text.isNotBlank()) look(text.text.trim()) }))
    }
    val songs = got
    Column(Modifier.fillMaxWidth().heightIn(min = 216.dp).padding(horizontal = 20.dp), if (songs.isNullOrEmpty()) Arrangement.Center else Arrangement.Top, Alignment.CenterHorizontally) {
        when {
            failed -> Words(say("Chưa tìm được. Kiểm tra mạng rồi thử lại.", "The search did not work. Check your connection and try again."), 15.sp, color = c.soft, lines = 3, align = TextAlign.Center)
            songs == null -> Waiting(24.dp, c.soft)
            songs.isEmpty() -> Words(say("Không có bài nào khớp. Thử gõ cách khác.", "No songs match. Try other words."), 15.sp, color = c.soft, lines = 3, align = TextAlign.Center)
            else -> for (s in songs) Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                val mine = preview.id == s.id
                Box(Modifier.size(58.dp).tap(if (mine && preview.playing) say("Dừng ${s.title}", "Pause ${s.title}") else say("Nghe thử ${s.title}", "Play ${s.title}")) { scope.launch { preview.hear(s.id) } }, Alignment.Center) {
                    Cover(s.thumb, 58.dp, 12.dp)
                    Spacer(Modifier.fillMaxSize().background(Color(0x57000000), RoundedCornerShape(12.dp)))
                    if (mine && preview.loading) Waiting(22.dp, Color.White) else PlayPauseIcon(mine && preview.playing, 19.dp, Color.White)
                }
                Column(Modifier.weight(1f)) {
                    Words(s.title, 16.sp, weight = FontWeight.Medium)
                    val at = clock((preview.atMs / 1000).toInt())
                    Words(
                        when {
                            preview.bad == s.id -> say("Bài này không phát được", "This one does not play")
                            mine && !preview.loading -> if (s.seconds > 0) say("$at / ${clock(s.seconds)}", "$at of ${clock(s.seconds)}") else at
                            else -> listOfNotNull(s.artist.ifEmpty { null }, if (s.seconds > 0) clock(s.seconds) else null).joinToString(", ")
                        }, 14.sp, Modifier.padding(top = 1.dp), color = if (preview.bad == s.id) c.danger else c.soft,
                    )
                }
                Box(Modifier.height(44.dp).tap(say("Thêm ${s.title}", "Add ${s.title}")) {
                    Library.putFound(list, lost, s)
                    context.toast(say("Đã thêm vào playlist", "Added to the playlist"))
                    close()
                }.background(c.fill, CircleShape).padding(horizontal = 16.dp), Alignment.Center) { Words(say("Thêm", "Add"), 15.sp, weight = FontWeight.SemiBold) }
            }
        }
    }
    PopButtons(Btn(say("Bỏ bài này", "Leave it out")) { Library.leaveOut(list, lost); close() }, null, top = 14.dp)
}

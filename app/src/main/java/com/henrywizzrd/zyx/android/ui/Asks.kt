package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.play.Downloads
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.launch

val RED = Color(0xFFE5484D)

fun songCount(n: Int) = say("$n bài", if (n == 1) "1 song" else "$n songs")

/** The first of several artists. */
fun mainArtist(names: String) = names.split(Regex(",|&| feat\\.? | ft\\.? | x | và ", RegexOption.IGNORE_CASE)).first().trim()

/** What can be done with a song: the three dots in the player, or holding a song in a list (ZYX Lab, src/components/ActionSheet.tsx). */
fun openSongMenu(song: Song, onRemove: (() -> Unit)? = null) = Popup.open(hero = song.thumb != null) { close ->
    val context = LocalContext.current
    var next by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf(false) }
    if (song.thumb != null) {
        PopHero(song.thumb)
        Box(Modifier.lifted(18.dp)) { PopTitle(song.title, song.artist, 0.dp) }
    } else PopTitle(song.title, song.artist)
    Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 24.dp, bottom = 16.dp)) {
        val liked = Library.likes(song)
        val part = Downloads.part(song.id)
        val has = Downloads.has(song.id)
        Quick(Glyphs.next, if (next) say("Sẽ phát tiếp", "Up next") else say("Phát tiếp theo", "Play next"), next) { if (!next) { next = true; Now.playNext(song) } }
        Quick(Glyphs.list, if (last) say("Đã xếp hàng", "In queue") else say("Thêm vào hàng đợi", "Add to queue"), last) { if (!last) { last = true; Now.addLast(song) } }
        Quick(if (liked) Glyphs.heartFull else Glyphs.heart, if (liked) say("Đã thích", "Liked") else say("Thích", "Like"), liked) { Library.toggleLike(song) }
        Quick(if (has) Glyphs.inFull else Glyphs.into, if (has) say("Đã tải", "Downloaded") else if (part != null) say("Đang tải về...", "Downloading...") else say("Tải về", "Download"), has, part != null) {
            when {
                has -> Downloads.remove(listOf(song.id))
                part != null -> Downloads.stop(listOf(song.id))
                Net.online -> Downloads.add(listOf(song))
                else -> context.toast(say("Đang mất mạng, chưa tải được", "You're offline, can't download now"))
            }
        }
    }
    val holding by produceState<Set<String>>(emptySet(), Library.playlists) { value = Library.holding(song) }
    PopRow(say("Thêm vào playlist", "Add to playlist"), Library.playlists.filter { it.id in holding }.joinToString(", ") { it.title }) { openAddTo(song) }
    LyricRows(song, close)
    if (song.artist.isNotBlank()) PopRow(say("Xem nghệ sĩ", "Go to artist"), mainArtist(song.artist)) { close.then { openArtist(context.applicationContext, mainArtist(song.artist)) } }
    PopRow(say("Chia sẻ", "Share")) { close.then { context.shareText("${song.title} - ${song.artist}\nhttps://music.youtube.com/watch?v=${song.id}") } }
    PopRow(say("Đăng lên hồ sơ", "Post to profile")) { close.then { if (mayAct()) Pages.open(Place("compose").with(song)) } }
    if (onRemove != null) PopRow(say("Xoá khỏi playlist", "Remove from playlist"), danger = true) { onRemove(); close() }
    Spacer(Modifier.height(16.dp))
}

/** A field of a popup: 52 high, in the quiet colour. */
@Composable
fun PopField(value: TextFieldValue, onValue: (TextFieldValue) -> Unit, name: String, modifier: Modifier = Modifier, hint: String = "", action: ImeAction = ImeAction.Done, sentences: Boolean = false, tall: Dp = 52.dp, long: Boolean = false, end: @Composable () -> Unit = {}, onDone: () -> Unit = {}) {
    val c = LocalColors.current
    Row(modifier.fillMaxWidth().heightIn(min = tall).background(c.fill, RoundedCornerShape(26.dp)).padding(horizontal = 22.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
        BasicTextField(
            value, onValue, Modifier.weight(1f).padding(vertical = if (long) 14.dp else 0.dp).semantics { contentDescription = name },
            textStyle = TextStyle(color = c.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold).face(LocalColors.current), singleLine = !long, maxLines = if (long) 5 else 1, cursorBrush = SolidColor(c.accent),
            keyboardOptions = KeyboardOptions(capitalization = if (sentences) KeyboardCapitalization.Sentences else KeyboardCapitalization.None, autoCorrectEnabled = sentences, imeAction = action),
            keyboardActions = KeyboardActions(onDone = { onDone() }, onSearch = { onDone() }),
        ) { inner -> Box(contentAlignment = Alignment.CenterStart) { if (value.text.isEmpty()) Words(hint, 17.sp, color = c.soft, weight = FontWeight.Medium); inner() } }
        end()
    }
}

/** The playlist a question is about: its cover, and its name as it is typed. */
class About(val cover: String?, val sub: String)

/** Asks for a few words: the name of a playlist, what it is about. */
fun openInput(title: String, was: String, yes: String, long: Boolean = false, hint: String = "", about: About? = null, onYes: (String) -> Unit) = Popup.open { close ->
    var text by remember { mutableStateOf(TextFieldValue(was, TextRange(was.length))) }
    val focus = remember { FocusRequester() }
    val send = { close.then { onYes(text.text.trim()) } }
    LaunchedEffect(Unit) { focus.requestFocus() }
    if (about != null) Row(Modifier.fillMaxWidth().padding(start = 26.dp, end = 26.dp, top = 42.dp, bottom = 24.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Piece(about.cover, 92.dp, 0, 20.dp)
        Column(Modifier.weight(1f)) {
            Words(text.text.ifEmpty { title }, 22.sp, weight = FontWeight.SemiBold, lines = 2)
            Words(about.sub, 15.sp, Modifier.padding(top = 4.dp), color = LocalColors.current.soft)
        }
    } else {
        PopTitle(title)
        Spacer(Modifier.height(20.dp))
    }
    PopField(text, { if (it.text.length <= if (long) 300 else 80) text = it }, title, Modifier.padding(horizontal = 20.dp).focusRequester(focus), hint, if (long) ImeAction.Default else ImeAction.Done, true, long = long, onDone = send)
    PopButtons(Btn(say("Huỷ", "Cancel")) { close() }, Btn(yes, run = send), top = 14.dp)
}

/** A question: what it is about in the middle, then two buttons. */
fun openConfirm(title: String, sub: String?, no: String, yes: String, danger: Boolean = true, covers: List<String?> = emptyList(), onYes: () -> Unit) = Popup.open { close ->
    PopCovers(covers)
    PopTitle(title, sub, if (covers.any { it != null }) 22.dp else 36.dp)
    PopButtons(Btn(no) { close() }, Btn(yes) { close.then(onYes) }, danger, 24.dp)
}

private fun newName() = say("Playlist mới ${Library.playlists.size + 1}", "New playlist ${Library.playlists.size + 1}")

/** Names a new playlist, makes it and opens it. */
fun openNewPlaylist() = openInput(say("Playlist mới", "New playlist"), "", say("Tạo", "Create"), hint = say("Đặt tên cho playlist", "Give your playlist a name")) { Pages.open(Place("local", Library.create(it.ifEmpty(::newName)))) }

/** The "+" of Library: an empty playlist, or one brought over from another service. */
fun openAddPlaylist() = Popup.open { close ->
    val c = LocalColors.current
    val covers = Library.playlists.mapNotNull { it.thumb }.distinct()
    Row(Modifier.fillMaxWidth().clipToBounds().padding(top = 44.dp).wrapContentWidth(unbounded = true), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        for (i in 0..4) if (i == 2) Box(Modifier.size(116.dp).background(c.accent, RoundedCornerShape(22.dp)), Alignment.Center) { Icon(Glyphs.plus, 52.dp, c.onAccent) }
        else Piece(if (covers.isEmpty()) null else covers[(if (i > 2) i - 1 else i) % covers.size], 96.dp, i, 18.dp)
    }
    PopTitle(say("Thêm playlist", "Add a playlist"), say("Tạo playlist trống, hoặc đưa playlist từ Spotify, YouTube Music, SoundCloud sang.", "Start an empty one, or bring your playlists from Spotify, YouTube Music or SoundCloud."), 22.dp)
    PopButtons(Btn(say("Nhập", "Import")) { close.then { Pages.open(Place("import")) } }, Btn(say("Playlist mới", "New playlist")) { openNewPlaylist() }, top = 24.dp)
}

/** Which playlists hold a song: a tap puts it in, a second one takes it out again. */
fun openAddTo(song: Song) = Popup.open { close ->
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var holding by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(Library.playlists) { holding = Library.holding(song) }
    PopTitle(say("Thêm vào playlist", "Add to playlist"), "${song.title}, ${song.artist}", 34.dp)
    BoxWithConstraints(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 24.dp)) {
        val cell = (maxWidth - 24.dp) / 3
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Library.playlists.withIndex().chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for ((i, p) in row) {
                        val has = p.id in holding
                        Column(Modifier.width(cell).tap(p.title, 0.96f) {
                            if (has) scope.launch { Library.entries(p.id).firstOrNull { it.song.id == song.id }?.let { Library.remove(p.id, it.position) } } else Library.add(p.id, song)
                            holding = if (has) holding - p.id else holding + p.id
                        }) {
                            Box {
                                Piece(p.thumb, cell, i, 18.dp)
                                if (has) Box(Modifier.size(cell).background(Color(0x80000000), RoundedCornerShape(18.dp)), Alignment.Center) { Icon(Glyphs.tick, 36.dp, Color.White) }
                            }
                            Words(p.title, 14.sp, Modifier.padding(top = 7.dp), weight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
    PopButtons(
        Btn(say("Playlist mới", "New playlist")) {
            openInput(say("Playlist mới", "New playlist"), "", say("Tạo", "Create"), hint = say("Đặt tên cho playlist", "Give your playlist a name")) {
                val name = it.ifEmpty(::newName)
                Library.create(name, song)
                context.toast(say("Đã thêm vào $name", "Added to $name"))
            }
        },
        Btn(say("Xong", "Done")) { close() },
    )
}

/** One of a few ways, the chosen one with a tick. */
fun <T> openChoice(title: String, ways: List<Pair<T, String>>, at: T, sub: String? = null, onPick: (T) -> Unit) = Popup.open { close ->
    PopTitle(title, sub)
    Spacer(Modifier.height(12.dp))
    for ((way, name) in ways) PopRow(name, on = way == at) { onPick(way); close() }
    Spacer(Modifier.height(16.dp))
}

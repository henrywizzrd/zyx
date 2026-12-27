package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Song

val RED = Color(0xFFE5484D)

fun songCount(n: Int) = say("$n bài", if (n == 1) "1 song" else "$n songs")

/** Two buttons side by side at the end of a popup. */
@Composable
private fun Answers(no: String, yes: String, danger: Boolean, onNo: () -> Unit, onYes: () -> Unit) {
    val c = LocalColors.current
    Row(Modifier.padding(top = 20.dp).fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
        Box(Modifier.weight(1f).height(50.dp).tap(null, 0.97f, onClick = onNo).background(c.chosen, RoundedCornerShape(25.dp)), Alignment.Center) { Words(no, 15.5.sp, weight = FontWeight.SemiBold) }
        Box(Modifier.weight(1f).height(50.dp).tap(null, 0.97f, onClick = onYes).background(if (danger) RED else c.accent, RoundedCornerShape(25.dp)), Alignment.Center) {
            Words(yes, 15.5.sp, color = if (danger) Color.White else c.onAccent, weight = FontWeight.SemiBold)
        }
    }
}

/** Asks for a few words: the name of a playlist, what it is about. */
fun openInput(title: String, was: String, yes: String, long: Boolean = false, onYes: (String) -> Unit) = Popup.open { close ->
    val c = LocalColors.current
    var text by remember { mutableStateOf(TextFieldValue(was, TextRange(0, was.length))) }
    val focus = remember { FocusRequester() }
    fun send() {
        if (!long && text.text.isBlank()) return
        onYes(text.text.trim())
        close()
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
        Words(title, 21.sp, weight = FontWeight.ExtraBold)
        BasicTextField(
            text, { if (it.text.length <= if (long) 300 else 80) text = it },
            Modifier.padding(top = 16.dp).fillMaxWidth().background(c.chosen, RoundedCornerShape(16.dp)).padding(16.dp, 14.dp).focusRequester(focus),
            textStyle = TextStyle(color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Medium), singleLine = !long, maxLines = if (long) 5 else 1, cursorBrush = SolidColor(c.accent),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = if (long) ImeAction.Default else ImeAction.Done), keyboardActions = KeyboardActions(onDone = { send() }),
        )
        Answers(say("Huỷ", "Cancel"), yes, false, close, ::send)
    }
}

fun openConfirm(title: String, sub: String, no: String, yes: String, danger: Boolean = true, onYes: () -> Unit) = Popup.open { close ->
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
        Words(title, 21.sp, weight = FontWeight.ExtraBold, lines = 2)
        Words(sub, 15.sp, Modifier.padding(top = 6.dp), color = LocalColors.current.soft, lines = 3)
        Answers(no, yes, danger, close) { onYes(); close() }
    }
}

private fun newName() = say("Playlist mới ${Library.playlists.size + 1}", "New playlist ${Library.playlists.size + 1}")

/** Names a new playlist, makes it and opens it. */
fun openNewPlaylist() = openInput(say("Playlist mới", "New playlist"), newName(), say("Tạo", "Create")) { Pages.open(Place("local", Library.create(it))) }

/** Which playlist a song goes into; one that has it already says so. */
fun openAddTo(songs: List<Song>) = Popup.open { close ->
    val c = LocalColors.current
    val context = LocalContext.current
    val song = songs.first()
    var holding by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(Unit) { holding = Library.holding(song) }
    Column(Modifier.padding(horizontal = 16.dp)) {
        Words(say("Thêm vào playlist", "Add to playlist"), 21.sp, Modifier.padding(bottom = 8.dp), weight = FontWeight.ExtraBold)
        LazyColumn(Modifier.heightIn(max = 420.dp).padding(bottom = 12.dp)) {
            item("new") {
                Row(Modifier.fillMaxWidth().tap(null, 0.98f) {
                    openInput(say("Playlist mới", "New playlist"), newName(), say("Tạo", "Create")) { name ->
                        Library.create(name, song)
                        context.toast(say("Đã thêm vào $name", "Added to $name"))
                    }
                }.padding(vertical = 7.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).background(c.chosen, RoundedCornerShape(13.dp)), Alignment.Center) { Icon(Glyphs.plus, 22.dp, c.text) }
                    Words(say("Playlist mới", "New playlist"), 16.sp, weight = FontWeight.SemiBold)
                }
            }
            items(Library.playlists, { it.id }) { p ->
                val has = p.id in holding
                Row(Modifier.fillMaxWidth().tap(null, 0.98f) {
                    if (has) context.toast(say("Bài này đã có trong ${p.title}", "Already in ${p.title}"))
                    else {
                        Library.add(p.id, song)
                        context.toast(say("Đã thêm vào ${p.title}", "Added to ${p.title}"))
                        close()
                    }
                }.padding(vertical = 7.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    ListCover(p.thumb, "local", 52.dp, 13.dp)
                    Column(Modifier.weight(1f)) {
                        Words(p.title, 16.sp, weight = FontWeight.SemiBold)
                        Words(songCount(p.count), 13.5.sp, color = c.soft)
                    }
                    if (has) Icon(Glyphs.saved, 22.dp, c.accent) else Spacer(Modifier.size(22.dp))
                }
            }
        }
    }
}

/** One of a few ways, the chosen one with a tick. */
fun <T> openChoice(title: String, ways: List<Pair<T, String>>, at: T, onPick: (T) -> Unit) = Popup.open { close ->
    val c = LocalColors.current
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 14.dp)) {
        Words(title, 21.sp, Modifier.padding(bottom = 6.dp), weight = FontWeight.ExtraBold)
        for ((way, name) in ways) Row(Modifier.fillMaxWidth().height(52.dp).tap(null, 0.98f) { onPick(way); close() }, verticalAlignment = Alignment.CenterVertically) {
            Words(name, 16.sp, Modifier.weight(1f), color = if (way == at) c.accent else c.text, weight = FontWeight.Medium)
            if (way == at) Icon(Glyphs.tick, 22.dp, c.accent)
        }
    }
}

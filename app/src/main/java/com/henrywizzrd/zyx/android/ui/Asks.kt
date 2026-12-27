package com.henrywizzrd.zyx.android.ui

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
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
import androidx.compose.foundation.lazy.grid.items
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
        Box(Modifier.weight(1f).height(52.dp).tap(null, 0.97f, onClick = onNo).background(c.chosen, RoundedCornerShape(26.dp)), Alignment.Center) { Words(no, 16.sp, weight = FontWeight.SemiBold) }
        Box(Modifier.weight(1f).height(52.dp).tap(null, 0.97f, onClick = onYes).background(if (danger) RED else c.accent, RoundedCornerShape(26.dp)), Alignment.Center) {
            Words(yes, 16.sp, color = if (danger) Color.White else c.onAccent, weight = FontWeight.SemiBold)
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
        Title(title)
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
        Title(title)
        Words(sub, 15.sp, Modifier.fillMaxWidth().padding(horizontal = 14.dp), color = LocalColors.current.soft, lines = 3, align = TextAlign.Center)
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
        Title(say("Thêm vào playlist", "Add to playlist"))
        // three covers in a row; a tick lies over a playlist that has the song already
        LazyVerticalGrid(GridCells.Fixed(3), Modifier.heightIn(max = 420.dp).padding(horizontal = 8.dp), contentPadding = PaddingValues(top = 10.dp, bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(Library.playlists, { it.id }) { p ->
                val has = p.id in holding
                Column(Modifier.tap(p.title, 0.96f) {
                    if (has) context.toast(say("Bài này đã có trong ${p.title}", "Already in ${p.title}"))
                    else {
                        Library.add(p.id, song)
                        holding = holding + p.id
                        context.toast(say("Đã thêm vào ${p.title}", "Added to ${p.title}"))
                    }
                }) {
                    BoxWithConstraints {
                        ListCover(p.thumb, "local", maxWidth, 18.dp)
                        if (has) Box(Modifier.size(maxWidth).background(Color(0x80000000), RoundedCornerShape(18.dp)), Alignment.Center) { Icon(Glyphs.tick, 36.dp, Color.White) }
                    }
                    Words(p.title, 14.sp, Modifier.padding(top = 7.dp), weight = FontWeight.Medium)
                }
            }
        }
        Row(Modifier.padding(bottom = 16.dp).fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).height(52.dp).tap(null, 0.97f) {
                openInput(say("Playlist mới", "New playlist"), newName(), say("Tạo", "Create")) { name ->
                    Library.create(name, song)
                    context.toast(say("Đã thêm vào $name", "Added to $name"))
                }
            }.background(c.chosen, RoundedCornerShape(26.dp)), Alignment.Center) { Words(say("Playlist mới", "New playlist"), 16.sp, weight = FontWeight.SemiBold) }
            Box(Modifier.weight(1f).height(52.dp).tap(null, 0.97f, onClick = close).background(c.accent, RoundedCornerShape(26.dp)), Alignment.Center) { Words(say("Xong", "Done"), 16.sp, color = c.onAccent, weight = FontWeight.SemiBold) }
        }
    }
}

/** One of a few ways, the chosen one with a tick. */
fun <T> openChoice(title: String, ways: List<Pair<T, String>>, at: T, onPick: (T) -> Unit) = Popup.open { close ->
    val c = LocalColors.current
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 14.dp)) {
        Title(title)
        for ((way, name) in ways) Row(Modifier.fillMaxWidth().height(50.dp).tap(null, 0.98f) { onPick(way); close() }.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Words(name, 16.sp, Modifier.weight(1f), weight = if (way == at) FontWeight.SemiBold else FontWeight.Medium)
            if (way == at) Icon(Glyphs.tick, 22.dp, c.text)
        }
    }
}

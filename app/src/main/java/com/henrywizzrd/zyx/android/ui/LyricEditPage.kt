package com.henrywizzrd.zyx.android.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.henrywizzrd.zyx.android.link.EditLine
import com.henrywizzrd.zyx.android.link.LyricEdit
import com.henrywizzrd.zyx.android.link.LyricEdits
import com.henrywizzrd.zyx.android.link.LyricTime
import com.henrywizzrd.zyx.android.link.LyricTime.r2
import com.henrywizzrd.zyx.android.link.LyricTime.wordsIn
import com.henrywizzrd.zyx.android.link.Lyrics
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.play.Downloads
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min

private const val HAND = 0.08 // a finger comes down this long after the ear hears it
private const val STEPS = 60 // undo

/** One line tapped along: held from [t] to [end], or its words one by one. */
private class Taken(val t: Double, val end: Double? = null, val w: List<Double>? = null)
private class Rec(val words: Boolean, val texts: List<String>, val got: List<Taken> = emptyList(), val done: Int = 0, val down: Boolean = false) {
    /** Which line and which word comes n-th. */
    val order: List<Pair<Int, Int>> by lazy(LazyThreadSafetyMode.NONE) { texts.flatMapIndexed { i, s -> wordsIn(s).indices.map { i to it } } }
    val total get() = if (words) order.size else texts.size
    fun with(got: List<Taken>, done: Int, down: Boolean = false) = Rec(words, texts, got, done, down)

    /** The lines tapped so far; the one being held grows with the song. */
    fun lines(now: Double): List<EditLine> = got.mapIndexed { i, g ->
        val next = got.getOrNull(i + 1)?.t ?: Double.MAX_VALUE
        if (g.w != null) {
            val last = g.w.last()
            EditLine(g.t, r2(min(next, min(last + 0.7, max(last + 0.3, now)))), g.w, wordsIn(texts[i]).take(g.w.size).joinToString(" "))
        } else {
            val end = r2(min(next, g.end ?: max(g.t + 0.2, now)))
            EditLine(g.t, end, LyricTime.spread(texts[i], g.t, end), texts[i])
        }
    }
}

private class Typed(val value: TextFieldValue)
private class Tool(val glyph: Glyph, val label: String, val danger: Boolean = false, val run: () -> Unit)

/**
 * Edit lyrics (ZYX Lab: src/screens/LyricEditScreen.tsx), in the way of a video editor. At the top how the line looks when
 * it is sung; under it play, undo and redo; then the time line and one row of tools, for the song or for the picked line.
 * Tap along: the song plays and a pad is held for as long as a line is sung, or tapped at every word. Nothing is kept
 * before Save.
 */
@Composable
fun LyricEditPage(song: Song, ready: Boolean, back: Array<(() -> Unit)?>, onClose: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val touch = LocalHapticFeedback.current
    val clock = rememberSongClock(song)
    val found = rememberFound(song, true)
    val was = remember { LyricEdits.edit(song.id) }
    var past by remember { mutableStateOf<List<List<EditLine>>>(emptyList()) } // every state of the lines, for undo
    var step by remember { mutableIntStateOf(0) }
    val lines = past.getOrNull(step)
    val all = lines.orEmpty()
    var original by remember { mutableStateOf<List<EditLine>?>(null) }
    val changed = lines != null && lines !== original
    var sel by remember { mutableIntStateOf(-1) }
    var typing by remember { mutableStateOf<Typed?>(null) }
    var listing by remember { mutableStateOf(false) }
    var rec by remember { mutableStateOf<Rec?>(null) }

    // the lyric as it runs now, the shift from Lyrics timing worked in
    LaunchedEffect(ready, found.ready) {
        if (lines != null || !ready || (!found.ready && was?.lines == null)) return@LaunchedEffect
        val from = LyricTime.apply(found.words, was)
        val first = LyricTime.toEdit(from, clock.duration)
        original = first
        past = listOf(first)
        step = 0
        if (first.isNotEmpty() && from?.timed == false) context.toast(say("Lời này chưa có giờ, bấm Canh theo nhạc", "These have no times yet. Use Tap along"))
    }
    fun put(next: List<EditLine>) {
        if (next === past.getOrNull(step)) return
        past = (past.take(step + 1) + listOf(next)).takeLast(STEPS)
        step = past.size - 1
    }

    fun stopRec() {
        clock.play(false)
        rec = null
    }
    fun endTyping() {
        val t = typing?.value?.text.orEmpty()
        val l = all.getOrNull(sel)
        if (l != null && t.isNotBlank()) LyricTime.retext(l, t).let { next -> if (next !== l) put(all.mapIndexed { i, x -> if (i == sel) next else x }) }
        typing = null
    }
    fun leave() {
        if (!changed) return onClose()
        clock.play(false)
        openConfirm(say("Bỏ thay đổi?", "Discard changes?"), say("Những gì cậu vừa sửa chưa được lưu.", "What you changed is not saved."), say("Sửa tiếp", "Keep editing"), say("Bỏ", "Discard"), onYes = onClose)
    }
    SideEffect {
        back[0] = {
            when {
                typing != null -> endTyping()
                listing -> listing = false
                rec != null -> stopRec()
                sel >= 0 -> sel = -1
                else -> leave()
            }
        }
    }
    DisposableEffect(Unit) { onDispose { back[0] = null } }

    // ---- the picked line and the free room around the playhead
    fun addLine() {
        val now = clock.now()
        val i = all.indexOfLast { it.t <= now }
        val from = max(now, all.getOrNull(i)?.end ?: 0.0)
        val to = min(all.getOrNull(i + 1)?.t ?: clock.duration, from + 2)
        if (to - from < 0.6) return context.toast(say("Chỗ này không đủ trống", "No room here"))
        val text = say("Câu mới", "New line")
        put(all.take(i + 1) + EditLine(r2(from), r2(to), LyricTime.spread(text, from, to), text) + all.drop(i + 1))
        sel = i + 1
        clock.play(false)
        clock.seek(from + 0.01)
        typing = Typed(TextFieldValue(""))
    }
    fun type(l: EditLine) {
        clock.play(false)
        typing = Typed(TextFieldValue(l.text, TextRange(l.text.length)))
    }
    fun split() {
        val two = LyricTime.split(all[sel], clock.now())
        if (two.size < 2) context.toast(say("Câu này chỉ có một chữ", "This line has one word")) else put(all.take(sel) + two + all.drop(sel + 1))
    }
    fun join() {
        val a = all[sel]
        val b = all.getOrNull(sel + 1) ?: return context.toast(say("Đây là câu cuối", "This is the last line"))
        put(all.take(sel) + EditLine(a.t, b.end, a.w + b.w, "${a.text} ${b.text}") + all.drop(sel + 2))
    }
    fun twice() {
        val l = all[sel]
        val long = l.end - l.t
        val from = l.end + 0.05
        if ((all.getOrNull(sel + 1)?.t ?: clock.duration) - from < long) return context.toast(say("Phía sau không đủ trống", "No room after it"))
        put(all.take(sel + 1) + LyricTime.moved(l, from, from + long) + all.drop(sel + 1))
        sel++
    }
    fun paste() {
        val raw = (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
        val lrc = LyricTime.parseLrc(raw).filter { it.text.isNotEmpty() }
        val next = if (lrc.size > 1) LyricTime.toEdit(Lyrics(true, LyricTime.withWords(lrc), null), clock.duration) else LyricTime.lay(raw.split('\n').map { it.trim() }.filter { it.isNotEmpty() }.take(400), clock.duration)
        if (next.isEmpty()) return context.toast(say("Chưa có gì để dán", "Nothing to paste"))
        put(next)
        sel = -1
        listing = false
        context.toast(if (lrc.size > 1) say("Đã dán ${next.size} câu có sẵn giờ", "${next.size} timed lines pasted") else say("Đã dán ${next.size} câu, giờ canh theo nhạc", "${next.size} lines pasted. Now tap along"))
    }
    fun asFound() = openConfirm(say("Về lại lời gốc?", "Back to the original?"), say("Lời cậu sửa cho bài này sẽ bị xoá.", "Your lyrics for this song will be deleted."), say("Huỷ", "Cancel"), say("Về lời gốc", "Use original")) {
        LyricEdits.save(song.id, was?.mode?.let { LyricEdit(mode = it) })
        onClose()
    }

    // ---- tap along
    fun startRec(words: Boolean, texts: List<String>) {
        if (texts.isEmpty()) return context.toast(say("Chưa có câu nào. Thêm câu hoặc dán lời để bắt đầu.", "No lines yet. Add a line or paste the lyrics."))
        sel = -1
        clock.play(false)
        clock.seek(0.0)
        rec = Rec(words, texts)
    }
    fun finish() {
        val r = rec ?: return
        clock.play(false)
        rec = null
        if (r.got.isEmpty()) return
        val got = r.lines(clock.now()).toMutableList()
        got[got.size - 1] = LyricTime.retext(got.last(), r.texts[got.size - 1]) // stopped in the middle of a line
        // what was not reached goes over the rest of the song, in order
        val from = got.last().end + 0.2
        val left = r.texts.drop(got.size)
        val room = max(left.size * 0.7, clock.duration - from - 1)
        put(got + left.mapIndexed { i, text ->
            val a = from + i.toDouble() / left.size * room
            val b = a + room / left.size * 0.85
            EditLine(r2(a), r2(b), LyricTime.spread(text, a, b), text)
        })
        clock.seek(max(0.0, got[0].t - 0.6))
        context.toast(say("Xong, bấm phát để nghe thử", "Done. Press play to hear it"))
    }
    fun down() {
        val r = rec ?: return
        if (!clock.playing) return clock.play(true)
        if (r.done >= r.total) return
        val last = r.got.lastOrNull()
        val at = r2(max((last?.w?.last() ?: last?.end ?: 0.0) + 0.02, clock.now() - HAND))
        touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
        if (!r.words) { rec = r.with(r.got + Taken(at), r.done, true); return }
        val i = r.order[r.done].first
        rec = r.with(if (i < r.got.size) r.got.dropLast(1) + Taken(r.got[i].t, w = r.got[i].w.orEmpty() + at) else r.got + Taken(at, w = listOf(at)), r.done + 1)
    }
    fun up() {
        val r = rec?.takeIf { it.down } ?: return
        val g = r.got.last()
        rec = r.with(r.got.dropLast(1) + Taken(g.t, r2(max(g.t + 0.3, clock.now() - 0.04))), r.done + 1)
    }
    fun stepBack() {
        val r = rec?.takeIf { it.done > 0 && it.got.isNotEmpty() } ?: return
        val g = r.got.last()
        val got = if (g.w != null && g.w.size > 1) r.got.dropLast(1) + Taken(g.t, w = g.w.dropLast(1)) else r.got.dropLast(1)
        rec = r.with(got, r.done - 1)
        clock.seek(max(0.0, (got.lastOrNull()?.let { it.w?.last() ?: it.end ?: it.t } ?: 0.0) - 0.8))
    }
    val over = rec?.let { it.done >= it.total } == true
    LaunchedEffect(over) { if (over) { delay(700); finish() } }

    // ---- the line being sung, read a dozen times a second
    val drawn = { rec?.lines(clock.pos.doubleValue) ?: all }
    var at by remember { mutableIntStateOf(-1) }
    var sung by remember { mutableIntStateOf(0) }
    var said by remember { mutableStateOf<String?>(null) }
    var tenths by remember { mutableIntStateOf(0) }
    LaunchedEffect(lines, rec != null) {
        while (true) {
            val now = clock.pos.doubleValue + 0.05
            val shown = rec?.lines(now) ?: all
            val i = shown.indexOfLast { it.t <= now }
            val l = shown.getOrNull(i)?.takeIf { now < it.end + 0.35 }
            at = if (l != null) i else -1
            sung = l?.w?.count { it <= now } ?: 0
            said = l?.text
            tenths = (clock.pos.doubleValue * 10 + 0.01).toInt()
            if (rec != null && clock.playing && clock.duration > 3 && now > clock.duration - 0.8) finish()
            delay(60)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().imePadding()) {
            val r = rec
            ToolHead(say("Sửa lời", "Edit lyrics"), say("Lưu", "Save"), lines != null && r == null, { if (rec != null) stopRec() else leave() }) {
                // an empty list is "no lyrics here", chosen on purpose; untouched lines are not turned into a copy of their own
                if (changed) LyricEdits.save(song.id, LyricEdit(0.0, was?.mode, all))
                onClose()
            }
            Box(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF17181B))
                    .tap(null, 0.99f, r == null && at >= 0) { all.getOrNull(at)?.let { sel = at; type(it) } },
                Alignment.Center,
            ) {
                if (song.thumb != null) AsyncImage(remember(song.thumb) { ImageRequest.Builder(context).data(Downloads.picture(song.thumb, 544)).build() }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Spacer(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.58f)))
                val none = lines != null && all.isEmpty() && r == null
                Box(Modifier.padding(horizontal = 20.dp).border(1.5.dp, if (sel >= 0 && sel == at) Color.White.copy(alpha = 0.8f) else Color.Transparent, RoundedCornerShape(10.dp)).padding(14.dp, 8.dp)) {
                    if (none) Words(say("Chưa có câu nào. Thêm câu hoặc dán lời để bắt đầu.", "No lines yet. Add a line or paste the lyrics."), 17.sp, color = Color.White, weight = FontWeight.Bold, lines = 3, align = TextAlign.Center)
                    else Sung(said ?: "♪", if (said == null) 0 else sung, Color.White, Color.White.copy(alpha = 0.45f), 26.sp, 34.sp)
                }
            }
            Row(Modifier.fillMaxWidth().padding(18.dp, 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f)) {
                    Words("${clockOf(tenths / 10.0)}.${tenths % 10}", 13.sp, weight = FontWeight.SemiBold)
                    Words("  /  ${clockOf(clock.duration)}", 13.sp, color = c.soft)
                }
                PlayKey(clock)
                Row(Modifier.weight(1f), Arrangement.End) {
                    for (d in intArrayOf(-1, 1)) {
                        val can = r == null && past.getOrNull(step + d) != null
                        Box(Modifier.size(44.dp, 48.dp).graphicsLayer { alpha = if (can) 1f else 0.3f }.tap(if (d < 0) say("Hoàn tác", "Undo") else say("Làm lại", "Redo"), enabled = can) { step += d; sel = min(sel, past[step].size - 1) }, Alignment.Center) { Icon(if (d < 0) Glyphs.undo else Glyphs.redo, 23.dp, c.text) }
                    }
                }
            }
            LyricTimeline(clock, drawn, if (r != null) -1 else sel, r != null || lines == null, onPick = { i ->
                sel = i
                val l = all.getOrNull(i)
                if (l != null) {
                    touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    val now = clock.now()
                    if (!clock.playing && (now < l.t || now > l.end)) clock.seek(l.t + 0.01)
                }
            }) { kind, a, b, word ->
                val l = all.getOrNull(sel)
                if (l != null) {
                    val next = if (kind == Pull.Word) l.copy(t = if (word == 0) r2(a) else l.t, w = l.w.mapIndexed { i, x -> if (i == word) r2(a) else x }) else LyricTime.moved(l, a, b)
                    put(all.mapIndexed { i, x -> if (i == sel) next else x })
                }
            }
            if (r != null) Column(Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    PickOne(listOf("line" to say("Từng câu", "By line"), "word" to say("Từng chữ", "By word")), if (r.words) "word" else "line") { startRec(it == "word", r.texts) }
                    Words("${min(r.done + 1, r.total)} / ${r.total}", 13.sp, color = c.soft)
                    Small(say("Lùi lại", "Step back"), r.done > 0) { stepBack() }
                    Small(if (r.done > 0) say("Xong", "Done") else say("Thôi", "Cancel")) { if (r.done > 0) finish() else stopRec() }
                }
                val next = if (over) "" else if (r.words) r.order[r.done].let { (i, j) -> wordsIn(r.texts[i])[j] } else r.texts[r.done]
                Column(
                    Modifier.padding(top = 10.dp).fillMaxWidth().height(132.dp).semantics { role = Role.Button; contentDescription = next }
                        .pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume(); down(); do { val e = awaitPointerEvent() } while (e.changes.any { it.pressed }); up() } }
                        .background(c.accent.copy(alpha = if (r.down) 0.72f else 1f), RoundedCornerShape(24.dp)).padding(horizontal = 18.dp),
                    Arrangement.Center, Alignment.CenterHorizontally,
                ) {
                    val on = clock.playing
                    Words(if (on) next else if (r.done > 0) say("Tiếp tục", "Go on") else say("Bắt đầu", "Start"), 21.sp, color = c.onAccent, weight = FontWeight.Bold, lines = 2, align = TextAlign.Center)
                    Words(
                        when {
                            !on -> if (r.done > 0) next else say("nhạc chạy từ đầu bài", "the song plays from the start")
                            r.words -> say("chạm khi chữ này vang lên", "tap when you hear this word")
                            r.down -> say("thả tay khi hát hết câu", "let go when it has been sung")
                            else -> say("giữ khi câu này bắt đầu", "hold when this line starts")
                        }, 14.sp, Modifier.padding(top = 3.dp), color = c.onAccent.copy(alpha = 0.75f),
                    )
                }
            } else if (typing != null) Row(Modifier.fillMaxWidth().padding(16.dp, 12.dp), Arrangement.spacedBy(10.dp)) {
                val focus = remember { FocusRequester() }
                LaunchedEffect(Unit) { focus.requestFocus() }
                Field(typing?.value ?: TextFieldValue(""), { if (it.text.length <= 300) typing = Typed(it) }, Modifier.weight(1f).focusRequester(focus)) { endTyping() }
                Box(Modifier.size(50.dp).tap(say("Xong", "Done")) { endTyping() }.background(c.accent, RoundedCornerShape(14.dp)), Alignment.Center) { Icon(Glyphs.tick, 24.dp, c.onAccent) }
            } else Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 6.dp, end = 6.dp, bottom = 6.dp).height(78.dp), verticalAlignment = Alignment.CenterVertically) {
                val l = all.getOrNull(sel)
                if (l != null) Box(Modifier.size(38.dp, 54.dp).tap(say("Bỏ chọn", "Deselect")) { sel = -1 }.background(c.fill, RoundedCornerShape(12.dp)), Alignment.Center) { Icon(Glyphs.back, 20.dp, c.text) }
                val tools = if (l != null) listOf(
                    Tool(Glyphs.letters, say("Sửa chữ", "Edit text")) { type(l) },
                    Tool(Glyphs.cut, say("Tách", "Split")) { split() },
                    Tool(Glyphs.merge, say("Gộp", "Join")) { join() },
                    Tool(Glyphs.twice, say("Nhân đôi", "Duplicate")) { twice() },
                    Tool(Glyphs.play, say("Nghe câu", "Hear line")) { clock.seek(max(0.0, l.t - 0.4)); clock.play(true) },
                    Tool(Glyphs.bin, say("Xoá", "Delete"), true) { put(all.filterIndexed { i, _ -> i != sel }); sel = -1 },
                ) else listOfNotNull(
                    Tool(Glyphs.plus, say("Thêm câu", "Add line")) { addLine() },
                    Tool(Glyphs.list, say("Tất cả câu", "All lines")) { clock.play(false); listing = true },
                    Tool(Glyphs.hand, say("Canh theo nhạc", "Tap along")) { startRec(false, all.map { it.text }) },
                    Tool(Glyphs.board, say("Dán lời", "Paste")) { paste() },
                    if (was?.lines != null) Tool(Glyphs.fresh, say("Lời gốc", "Original")) { asFound() } else null,
                )
                for (t in tools) Column(Modifier.weight(1f).fillMaxHeight().graphicsLayer { alpha = if (lines != null) 1f else 0.4f }.tap(t.label, enabled = lines != null, onClick = t.run), Arrangement.spacedBy(5.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
                    Icon(t.glyph, 23.dp, if (t.danger) c.danger else c.text)
                    Words(t.label, 12.sp, color = if (t.danger) c.danger else c.text, weight = FontWeight.Medium, align = TextAlign.Center)
                }
            }
        }
        if (listing) AllLines(all, { next -> if (next !== all) { put(next); sel = -1 }; listing = false }, ::paste) { clock.seek(it) }
    }
}

@Composable
private fun Field(value: TextFieldValue, onValue: (TextFieldValue) -> Unit, modifier: Modifier, onDone: () -> Unit) {
    val c = LocalColors.current
    val hint = say("Gõ lời của câu", "Type the line")
    BasicTextField(
        value, onValue, modifier.height(50.dp).semantics { contentDescription = hint }, textStyle = TextStyle(color = c.text, fontSize = 17.sp).face(LocalColors.current), singleLine = true, cursorBrush = SolidColor(c.accent),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { onDone() }),
    ) { inner -> Box(Modifier.background(c.fill, RoundedCornerShape(14.dp)).padding(horizontal = 16.dp), Alignment.CenterStart) { if (value.text.isEmpty()) Words(hint, 17.sp, color = c.soft); inner() } }
}

@Composable
private fun Small(label: String, on: Boolean = true, onTap: () -> Unit) = Box(Modifier.height(44.dp).graphicsLayer { alpha = if (on) 1f else 0.35f }.tap(null, enabled = on, onClick = onTap).padding(horizontal = 6.dp), Alignment.Center) { Words(label, 14.sp, weight = FontWeight.SemiBold) }

private class Entry(val line: EditLine, val key: Int, text: String) { var text by mutableStateOf(text) }

/** Every line as text, to correct a whole lyric quickly. */
@Composable
private fun AllLines(lines: List<EditLine>, onDone: (List<EditLine>) -> Unit, onPaste: () -> Unit, onGo: (Double) -> Unit) {
    val c = LocalColors.current
    val rows = remember { mutableStateListOf<Entry>().apply { lines.forEachIndexed { i, l -> add(Entry(l, i, l.text)) } } }
    fun done() {
        val next = rows.filter { it.text.isNotBlank() }.map { LyricTime.retext(it.line, it.text) }
        onDone(if (next.size == lines.size && next.indices.all { next[it] === lines[it] }) lines else next)
    }
    Column(Modifier.fillMaxSize().background(c.sheet).pointerInput(Unit) { detectTapGestures { } }.imePadding()) {
        ToolHead(say("Tất cả câu", "All lines"), say("Xong", "Done"), true, ::done, ::done)
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 24.dp)) {
            itemsIndexed(rows, key = { _, e -> e.key }) { i, e ->
                Column {
                    Row(Modifier.fillMaxWidth().heightIn(min = 54.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(52.dp, 44.dp).tap(null) { onGo(e.line.t) }, Alignment.CenterStart) { Words(clockOf(e.line.t), 13.sp, color = c.soft) }
                        BasicTextField(e.text, { if (it.length <= 300) e.text = it }, Modifier.weight(1f).padding(vertical = 12.dp).semantics { contentDescription = "${i + 1}" }, textStyle = TextStyle(color = c.text, fontSize = 17.sp).face(LocalColors.current), cursorBrush = SolidColor(c.accent), singleLine = true)
                        Box(Modifier.size(44.dp).tap("${say("Xoá", "Delete")} ${i + 1}") { rows.remove(e) }, Alignment.Center) { Icon(Glyphs.close, 20.dp, c.soft) }
                    }
                    Spacer(Modifier.fillMaxWidth().height(0.7.dp).background(c.text.copy(alpha = 0.18f)))
                }
            }
        }
        Box(Modifier.navigationBarsPadding().padding(16.dp, 8.dp, 16.dp, 12.dp).fillMaxWidth().height(50.dp).tap(null, 0.98f, onClick = onPaste).background(c.fill, RoundedCornerShape(14.dp)), Alignment.Center) { Words(say("Dán lời", "Paste"), 16.sp, weight = FontWeight.SemiBold) }
    }
}

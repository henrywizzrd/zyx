package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.CodeWrite
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Repeat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt

private const val HEAD = 76f // the files (48) and the path (28)
private const val PANEL = 304f
private const val STAY = 4500L // the terminal leaves this long after the last touch while a song plays
private val Out = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
private val G = Color(0xFF38D39F)
private val D = Color(0xFF7C8296)
private val Y = Color(0xFFFFB13D)
private val B = Color(0xFF4DB5FF)
private val W = Color(0xFFE8E9EE)
private val DARK = Color(0xFF0A0C11)
private val EDGE = Color(0xFF1C202B)

/**
 * The Code player of ZYX Lab (src/screens/CodePlayer.tsx, upright): the song is a file open in a code editor. On top the open
 * files, this song and those round it in the queue, and the path; the lyrics type themselves on a curved old television; a tap
 * brings up a terminal with the controls as commands, the queue and the audio modes. It leaves by itself while a song plays.
 */
@Composable
fun CodePlayer() = BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF050507))) {
    val song = Now.song ?: return@BoxWithConstraints
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val found = rememberLyrics(song, Sheet.up)
    val words = found.words
    val shown by remember { derivedStateOf { Sheet.p.value > 0f } }
    val long = Now.lengthMs / 1000.0
    val rows = remember(song.id, found.ready, words, long > 0) {
        if (!found.ready) return@remember emptyList()
        val sung = if (words?.timed != true) emptyList() else CodeWrite.write(
            song.title,
            words.lines.filter { it.t != null && it.text.isNotBlank() }.map { l -> Triple(l.t!!, l.text, if (words.mode == "line") l.t + 0.25 else if (l.real) l.end else null) }, long,
        )
        sung.ifEmpty { CodeWrite.info(song.title, song.artist, long) }
    }
    val plain = words?.takeIf { !it.timed }
    var part by remember(rows) { mutableStateOf("") }

    var up by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf("term") }
    var touch by remember { mutableIntStateOf(0) } // counts touches: each one keeps the terminal a little longer
    var held by remember { mutableStateOf(false) }
    fun wake() { up = true; touch++ }
    fun hide() { up = false; tab = "term" }
    LaunchedEffect(up, Now.playing, tab, touch, held) {
        if (!up || !Now.playing || tab != "term" || held) return@LaunchedEffect
        delay(STAY)
        hide()
    }
    LaunchedEffect(shown) { if (!shown) hide() }

    // the television takes what the files and the terminal leave
    val head = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    val foot = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value
    val top = head + HEAD
    val w = maxWidth.value
    val h = maxHeight.value
    val open = remember { Animatable(0f) }
    LaunchedEffect(up) { open.animateTo(if (up) 1f else 0f, tween(380, easing = Out)) }
    val area = { Rect(Offset(0f, top), Size(w, max(80f, h - top - foot - PANEL * open.value))) }

    // the flying cover lands on the file's own picture
    SideEffect {
        val u = density.density
        val x = 46 + 10 + if (Now.index > 0) 28 else 0
        Sheet.landing = { Rect(Offset(x * u, (head + 9) * u), Size(30 * u, 30 * u)) to 4 * u }
    }

    if (rows.isNotEmpty() && plain == null) CodeStage(rows, shown, area) { part = CodeWrite.partAt(rows, it) }
    Box(Modifier.padding(top = top.dp).fillMaxSize().tap(say("Hiện hoặc ẩn terminal", "Show or hide the terminal"), 1f) { if (up) hide() else wake() })
    if (plain != null) Column(
        Modifier.padding(top = top.dp).fillMaxWidth().height((h - top - if (up) PANEL + foot else 0f).dp).verticalScroll(rememberScrollState()).tap(say("Hiện hoặc ẩn terminal", "Show or hide the terminal"), 1f) { if (up) hide() else wake() }.padding(20.dp).padding(bottom = foot.dp + 4.dp),
    ) {
        Term("// " + say("Bài này chưa có lời chạy theo nhạc", "No timed lyrics for this song"), D)
        for (l in plain.lines) Term(l.text.ifBlank { " " }, W, Modifier.padding(top = 8.dp), 9)
    }

    Column(Modifier.fillMaxWidth().background(DARK).padding(top = head.dp)) {
        Files { scope.launch { Sheet.close() } }
        BasicText(buildAnnotatedString {
            append(song.artist)
            withStyle(SpanStyle(Color(0xFF5A6176))) { append("  ›  ") }
            withStyle(SpanStyle(Color(0xFFC9CCD8))) { append(song.title) }
            if (part.isNotEmpty() && plain == null) {
                withStyle(SpanStyle(Color(0xFF5A6176))) { append("  ›  ") }
                withStyle(SpanStyle(Color(0xFFF2B84B))) { append(part) }
            }
        }, Modifier.height(28.dp).padding(horizontal = 14.dp).wrapContentHeight(), TextStyle(Color(0xFF868B9C), 12.sp, FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }

    val tall = (PANEL + foot).dp
    Column(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(tall).only { open.value > 0f }.graphicsLayer { translationY = (1 - open.value) * (size.height + 4.dp.toPx()) }.background(Color(0xFF0C0E14))
            .drawBehind { drawRect(Color(0xFF242836), size = Size(size.width, 1.dp.toPx())) }.pointerInput(Unit) { awaitEachGesture { awaitFirstDown(false); touch++ } }.padding(bottom = foot.dp)
            .then(if (up) Modifier else Modifier.clearAndSetSemantics { }),
    ) { Terminal(tab, { tab = it; wake() }, ::hide) { held = it } }
}

/** The open files: the song before, this one, and the next few. */
@Composable
private fun Files(onClose: () -> Unit) = Row(Modifier.fillMaxWidth().height(48.dp).background(Color(0xFF12151D))) {
    Box(Modifier.size(46.dp, 48.dp).tap(say("Thu nhỏ player", "Minimise the player"), onClick = onClose), Alignment.Center) { Icon(Glyphs.down, 20.dp, Color(0xFFC9CCD8)) }
    Spacer(Modifier.width(1.dp).fillMaxHeight().background(EDGE))
    val from = max(0, Now.index - 1)
    val list = Now.queue.drop(from).take(8)
    val state = rememberLazyListState()
    val u = LocalDensity.current
    // this song's file comes to the left edge, with a little of the one before it still showing
    LaunchedEffect(Now.index, Now.queue.size) { if (Now.index > 0) state.animateScrollToItem(Now.index - from, with(u) { -28.dp.roundToPx() }) else state.scrollToItem(0) }
    LazyRow(Modifier.weight(1f).fillMaxHeight(), state) {
        itemsIndexed(list) { i, s ->
            val on = from + i == Now.index
            Row(
                Modifier.fillMaxHeight().semantics { selected = on }.tap("${s.title}, ${s.artist}", 1f, !on) { Now.jump(from + i) }.background(if (on) DARK else Color.Transparent)
                    .drawBehind { drawRect(EDGE, Offset(size.width - 1, 0f), Size(1f, size.height)); if (on) drawRect(CURSOR[0], size = Size(size.width, 2.dp.toPx())) }.padding(start = 10.dp, end = 14.dp),
                Arrangement.spacedBy(9.dp), Alignment.CenterVertically,
            ) {
                Cover(s.thumb, 30.dp, 4.dp, Modifier.graphicsLayer { alpha = if (on) 1f else 0.55f })
                Row {
                    BasicText(s.title, Modifier.widthIn(max = 190.dp), TextStyle(if (on) Color(0xFFF1F2F6) else Color(0xFF868B9C), 13.5.sp, FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    BasicText(".ts", style = TextStyle(Color(0xFF6C7285), 13.5.sp, FontWeight.Medium))
                }
            }
        }
    }
}

@Composable
private fun Term(text: String, color: Color = W, modifier: Modifier = Modifier, lines: Int = 1) = BasicText(text, modifier, TextStyle(color, 13.5.sp, fontFamily = MONO, lineHeight = if (lines > 1) 22.sp else 18.sp), maxLines = lines, overflow = TextOverflow.Ellipsis)

@Composable
private fun Rich(text: AnnotatedString, modifier: Modifier = Modifier) = BasicText(text, modifier, TextStyle(W, 13.5.sp, fontFamily = MONO), maxLines = 1, overflow = TextOverflow.Ellipsis)

private fun prompt(more: AnnotatedString.Builder.() -> Unit) = buildAnnotatedString {
    withStyle(SpanStyle(G)) { append("zyx ") }
    withStyle(SpanStyle(B)) { append("~/lyrics ") }
    withStyle(SpanStyle(D)) { append("$\u00a0") }
    more()
}

private fun minutesOf(s: Int) = "${s / 60}:${"%02d".format(s % 60)}"
private val MODES = listOf("off", "8d", "hall", "water", "epic")

@Composable
private fun ColumnScope.Terminal(tab: String, onTab: (String) -> Unit, onHide: () -> Unit, onHeld: (Boolean) -> Unit) {
    val song = Now.song ?: return
    // the last command types itself behind the prompt
    var said by remember { mutableStateOf("") }
    var typed by remember { mutableIntStateOf(0) }
    LaunchedEffect(said) { while (typed < said.length) { delay(28); typed++ } }
    fun answer(s: String) { typed = 0; said = s }
    val after = Now.queue.drop(Now.index + 1)
    Row(Modifier.fillMaxWidth().height(44.dp).padding(start = 10.dp, end = 6.dp)) {
        for ((id, name) in listOf("term" to "TERMINAL", "queue" to "QUEUE", "audio" to "AUDIO")) Row(
            Modifier.fillMaxHeight().semantics { selected = tab == id }.tap(name) { onTab(id) }.drawBehind { if (tab == id) drawRect(B, Offset(0f, size.height - 1.5.dp.toPx()), Size(size.width, 1.5.dp.toPx())) }.padding(horizontal = 9.dp),
            Arrangement.spacedBy(5.dp), Alignment.CenterVertically,
        ) {
            BasicText(name, style = TextStyle(if (tab == id) W else D, 12.sp, FontWeight.Medium))
            if (id == "queue" && after.isNotEmpty()) BasicText("${after.size}", Modifier.background(Color(0xFF2A2F40), RoundedCornerShape(8.dp)).padding(horizontal = 6.dp, vertical = 1.dp), TextStyle(Color(0xFFC9CCD8), 11.sp))
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(44.dp).tap(say("Ẩn terminal", "Hide the terminal"), onClick = onHide), Alignment.Center) { Icon(Glyphs.close, 14.dp, D) }
    }
    if (tab == "term") Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        val name = song.title
        Row(Modifier.height(26.dp), verticalAlignment = Alignment.CenterVertically) { Rich(remember(name) { prompt { append("play "); withStyle(SpanStyle(Y)) { append("\"$name\"") } } }) }
        Row(Modifier.height(24.dp), verticalAlignment = Alignment.CenterVertically) { Term((if (Now.playing) "playing" else "paused") + "  ${song.artist}" + if (Fx.mode != "off") "  audio=${if (Fx.mode == "8d") "8D" else Fx.mode}" else "", D) }
        TimeBlocks(onHeld)
        @Composable
        fun cmd(label: String, says: String, color: Color, run: () -> Unit) = Box(Modifier.height(44.dp).tap(label) { run(); answer(says) }, Alignment.Center) { Term(label, color) }
        val likes = Library.likes(song)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            cmd("prev", "prev", Y) { Now.previous() }
            cmd(if (Now.playing) "pause" else "play ", if (Now.playing) "pause" else "play", W) { Now.toggle() }
            cmd("next", "next", Y) { Now.next() }
            cmd(if (likes) "unlike" else "like", if (likes) "unlike" else "like", if (likes) W else Y) { Library.toggleLike(song) }
            cmd("more", "more", D) { openSongMenu(song) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            @Composable
            fun flag(name: String, value: String, on: Boolean, says: String, run: () -> Unit) = Box(Modifier.height(44.dp).tap(name) { run(); answer(says) }, Alignment.Center) {
                Rich(buildAnnotatedString { withStyle(SpanStyle(D)) { append("--$name=") }; withStyle(SpanStyle(if (on) G else W)) { append(value) } })
            }
            flag("shuffle", if (Now.shuffle) "on" else "off", Now.shuffle, "set shuffle ${if (Now.shuffle) "off" else "on"}") { Now.toggleShuffle() }
            flag("loop", when (Now.repeat) { Repeat.Off -> "off"; Repeat.One -> "one"; else -> "all" }, Now.repeat != Repeat.Off, "set loop") { Now.turnRepeat() }
        }
        Row(Modifier.height(30.dp), verticalAlignment = Alignment.CenterVertically) {
            Rich(prompt { append(said.take(typed)) })
            Caret()
        }
    } else LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 10.dp)) {
        item { Row(Modifier.height(26.dp), verticalAlignment = Alignment.CenterVertically) { Rich(prompt { append(if (tab == "queue") "queue --list" else "audio --modes") }) } }
        if (tab == "queue") itemsIndexed(after.take(30)) { i, s ->
            Row(Modifier.fillMaxWidth().height(44.dp).tap("${s.title}, ${s.artist}", 0.98f) { Now.jump(Now.index + 1 + i); onTab("term"); answer("play \"${s.title}\"") }, Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                Term("${i + 1}", D, Modifier.width(22.dp))
                Rich(buildAnnotatedString { append(s.title); withStyle(SpanStyle(D)) { append(" // ${s.artist}") } }, Modifier.weight(1f))
                if (s.seconds > 0) Term(minutesOf(s.seconds), D)
            }
        } else {
            itemsIndexed(MODES) { _, m ->
                val on = Fx.mode == m
                Row(Modifier.fillMaxWidth().height(44.dp).semantics { selected = on }.tap(m, 0.98f) { Fx.choose(m) }, Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                    Term(if (on) "*" else " ", G, Modifier.width(12.dp))
                    Term(if (m == "8d") "8D" else m, if (on) G else W)
                }
            }
            item { Row(Modifier.fillMaxWidth().height(44.dp).tap(say("Chế độ âm thanh", "Audio mode"), 0.98f) { openSound() }, verticalAlignment = Alignment.CenterVertically) { Spacer(Modifier.width(22.dp)); Term("audio --more", B) } }
        }
    }
}

@Composable
private fun Caret() {
    val v by rememberInfiniteTransition(label = "caret").animateFloat(0f, 2f, infiniteRepeatable(tween(1100, easing = { it }), RepeatMode.Restart), label = "caret")
    Spacer(Modifier.size(8.dp, 16.dp).graphicsLayer { alpha = if (v < 1f) 1f else 0f }.background(Color(0xFFC9CCD8)))
}

private const val BLOCKS = 30

/** The time as thirty blocks: held, it follows the finger. */
@Composable
private fun TimeBlocks(onHeld: (Boolean) -> Unit) {
    var at by remember { mutableLongStateOf(0L) }
    var held by remember { mutableFloatStateOf(-1f) }
    var wait by remember { mutableLongStateOf(0L) } // after a jump the old time is still reported for a moment
    val shown by remember { derivedStateOf { Sheet.p.value > 0f } }
    LaunchedEffect(Now.song?.id, Now.playing, shown) {
        while (shown) {
            if (System.currentTimeMillis() > wait) at = Now.atMs()
            if (!Now.playing) break
            delay(250)
        }
    }
    fun part() = if (held >= 0f) held else if (Now.lengthMs > 0) (at.toFloat() / Now.lengthMs).coerceIn(0f, 1f) else 0f
    fun seek(to: Float) {
        held = -1f
        at = (to * Now.lengthMs).toLong()
        wait = System.currentTimeMillis() + 700
        Now.seek(to)
    }
    val second by remember { derivedStateOf { (part() * Now.lengthMs / 1000).toInt() } }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Term(minutesOf(second))
        Spacer(
            Modifier.weight(1f).height(44.dp).padding(horizontal = 12.dp).semantics {
                contentDescription = say("Thời gian", "Time")
                progressBarRangeInfo = ProgressBarRangeInfo(part(), 0f..1f)
                setProgress { seek(it.coerceIn(0f, 1f)); true }
            }.pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    if (Now.lengthMs <= 0) return@awaitEachGesture
                    fun near(x: Float) = (x / size.width).coerceIn(0f, 1f)
                    onHeld(true)
                    held = near(down.position.x)
                    val start = awaitTouchSlopOrCancellation(down.id) { c, _ -> c.consume() }
                    if (start != null) drag(start.id) { c -> held = near(c.position.x); c.consume() }
                    seek(held)
                    onHeld(false)
                }
            }.drawBehind {
                val gap = 2.dp.toPx()
                val one = (size.width - gap * (BLOCKS - 1)) / BLOCKS
                val tall = 14.dp.toPx()
                val n = (part() * BLOCKS).roundToInt()
                for (i in 0 until BLOCKS) drawRect(if (i < n) Color(0xFFFFD84A) else Color(0xFF1E2331), Offset(i * (one + gap), (size.height - tall) / 2), Size(one, tall))
            },
        )
        Term(minutesOf((Now.lengthMs / 1000).toInt()), D)
    }
}

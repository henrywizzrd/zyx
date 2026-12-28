package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.link.Line
import com.henrywizzrd.zyx.android.link.LyricEdits
import com.henrywizzrd.zyx.android.link.LyricTime
import com.henrywizzrd.zyx.android.link.Lyrics
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/** Words already looked up, for as long as the app runs. */
private object Found {
    private val have = object : LinkedHashMap<String, Lyrics?>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Lyrics?>) = size > 40
    }

    fun has(id: String) = have.containsKey(id)
    fun of(id: String) = have[id]
    fun keep(id: String, l: Lyrics?) {
        have[id] = l
    }
}

private const val GAP = 10.0 // seconds: this long without words is a stretch of music

/** Marks an introduction and long gaps as music: a line without words. [length] in seconds. */
private fun withMusic(l: Lyrics, length: Double): List<Line> {
    if (!l.timed) return l.lines
    val from = l.lines.filter { it.t != null }.sortedBy { it.t }
    val out = ArrayList<Line>()
    if (from.isNotEmpty() && from[0].t!! >= 4) out.add(Line(0.0, ""))
    from.forEachIndexed { i, line ->
        if (line.text.isBlank()) {
            if (out.lastOrNull()?.text != "") out.add(Line(line.t, ""))
            return@forEachIndexed
        }
        out.add(line)
        val start = line.t ?: return@forEachIndexed
        val next = from.getOrNull(i + 1)?.t ?: length.takeIf { it > 0 } ?: return@forEachIndexed
        if (from.getOrNull(i + 1)?.text?.isBlank() == true || next - start < GAP) return@forEachIndexed
        val sung = if (line.real && line.end != null) line.end + 0.4 else start + (line.text.length * 0.18).coerceIn(3.0, 6.0)
        if (next - sung >= GAP / 2) out.add(Line(sung, ""))
    }
    return out
}

/** The words of a song: [ready] once the search has ended, [words] null when there are none. */
class LyricsState {
    var ready by mutableStateOf(false)
    var words by mutableStateOf<Lyrics?>(null)
}

/** The words every player shows: what the listener changed lies over what was found. Their own lines need no search. */
@Composable
fun rememberLyrics(song: Song, on: Boolean): LyricsState {
    val edit = LyricEdits.edit(song.id)
    val found = rememberFound(song, on && edit?.lines == null)
    return remember(found, found.ready, found.words, edit) {
        LyricsState().apply {
            ready = found.ready || edit?.lines != null
            words = LyricTime.apply(found.words, edit)
        }
    }
}

/** Looks the words up while [on]; as they were found. */
@Composable
fun rememberFound(song: Song, on: Boolean): LyricsState {
    val state = remember(song.id) { LyricsState().apply { ready = Found.has(song.id); words = Found.of(song.id) } }
    LaunchedEffect(state, on) {
        if (!on || Found.has(song.id)) return@LaunchedEffect
        state.ready = false
        delay(600) // a burst of Next looks up only the song it ends on
        var waited = 0
        while (Now.loading && waited < 4000) { // the true length finds the right version
            delay(200)
            waited += 200
        }
        val t0 = System.currentTimeMillis()
        try {
            // the emulator is refused by the lyric servers: invented lines stand in for them there
            val l = if (com.henrywizzrd.zyx.android.BuildConfig.TRY_SOUND.isNotEmpty()) Lyrics(true, (0 until 40).map { com.henrywizzrd.zyx.android.link.Line(it * 5.0, listOf("A lantern on the water", "drifts slowly out of sight", "and every light along the shore goes quiet for the night", "I count the boats, I count the stars", "one more, and then goodbye")[it % 5]) }, "try")
            else Engine.lyrics(song, (Now.lengthMs / 1000).toInt())
            Found.keep(song.id, l)
            state.words = l
            AppLog.add("lyrics", "${if (l == null) "none" else "${l.lines.size} lines, ${if (l.timed) "timed" else "plain"}, ${l.source}"} after ${System.currentTimeMillis() - t0} ms · ui/LyricsPanel.kt")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.add("lyrics", "failed: ${e.message?.take(200)} · ui/LyricsPanel.kt")
        }
        state.ready = true
    }
    return state
}

@Composable
fun LyricsPanel(song: Song, modifier: Modifier = Modifier, ink: Color = Color.White) = LyricsBody(rememberLyrics(song, true), modifier, ink)

/** [middle] is how far down the sung line stands, [fade] how much of the top melts away. */
@Composable
fun LyricsBody(state: LyricsState, modifier: Modifier = Modifier, ink: Color = Color.White, size: TextUnit = 28.sp, middle: Float = 0.4f, fade: Float = 0.12f) {
    Box(modifier, Alignment.Center) {
        val l = state.words
        when {
            !state.ready -> Waiting(30.dp, ink)
            l == null -> Words(say("Chưa tìm thấy lời cho bài này.", "No lyrics found for this song."), 16.sp, color = ink.copy(alpha = 0.6f))
            else -> Lines(remember(l, Now.lengthMs > 0) { withMusic(l, Now.lengthMs / 1000.0) }, l, ink, size, middle, fade)
        }
    }
}

@Composable
private fun Lines(rows: List<Line>, l: Lyrics, ink: Color, size: TextUnit, focus: Float, fade: Float) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val middle = with(LocalDensity.current) { (maxHeight * (if (l.timed) focus else fade)).toPx() }
    val first = if (l.timed) 0 else 1 // a note stands above plain words
    val lead = remember(l) { LyricTime.leadOf(l) } // a line lights up a little early: the eye is slower than the ear
    fun time() = Now.atMs() / 1000.0 + lead
    fun lineAt(now: Double) = rows.indexOfLast { (it.t ?: Double.MAX_VALUE) <= now }
    var at by remember(rows) { mutableIntStateOf(if (l.timed) lineAt(time()) else -1) }
    val byWord = l.timed && l.mode == "word"
    var sung by remember(rows) { mutableIntStateOf(0) } // words of the line that have begun
    val list = remember(rows) { LazyListState((at + first).coerceAtLeast(0)) }
    val touched by list.interactionSource.collectIsDraggedAsState()
    var looking by remember(rows) { mutableStateOf(false) } // the listener scrolls by hand: the page stops following
    LaunchedEffect(touched) {
        if (touched) looking = true
        else if (looking) {
            while (list.isScrollInProgress) delay(100)
            delay(1500)
            looking = false
        }
    }
    if (l.timed) LaunchedEffect(rows, byWord) {
        while (true) {
            if (Sheet.up) {
                val now = time()
                at = lineAt(now)
                if (byWord) sung = rows.getOrNull(at)?.w?.count { it <= now } ?: 0
            }
            delay(if (Sheet.up) 80 else 500)
        }
    }
    var placed by remember(rows) { mutableStateOf(false) }
    LaunchedEffect(at, looking, rows) {
        if (at < 0 || looking) return@LaunchedEffect
        val seen = { list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == at + first } }
        if (seen() == null) list.scrollToItem(at + first)
        val item = seen() ?: return@LaunchedEffect
        // offsets are counted from below the padding above the first line, which is where the sung line belongs
        val by = item.offset + item.size / 2f
        if (placed) list.animateScrollBy(by, tween(420)) else list.scrollBy(by)
        placed = true
    }
    LazyColumn(
        Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
            drawContent()
            drawRect(Brush.verticalGradient(0f to Color.Transparent, fade to Color.Black, 0.86f to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
        },
        list, PaddingValues(top = with(LocalDensity.current) { middle.toDp() }, bottom = maxHeight * 0.5f),
    ) {
        if (!l.timed) item("plain") { Words(say("Bài này chỉ có lời thường, chưa có lời chạy theo nhạc.", "Only plain lyrics for this song, not timed ones."), 13.sp, Modifier.padding(bottom = 12.dp), color = ink.copy(alpha = 0.55f), lines = 2) }
        itemsIndexed(rows) { i, row ->
            val far = i - at
            val light = animateFloatAsState(
                when {
                    !l.timed || far == 0 -> 1f
                    looking -> 0.55f
                    far in -1..1 -> 0.34f
                    else -> 0.2f
                }, tween(300), label = "line",
            )
            Box(Modifier.fillMaxWidth().tap(null, 0.98f, enabled = row.t != null) { row.t?.let { looking = false; Now.seekTo((it * 1000).toLong().coerceAtLeast(0)); at = i } }.padding(vertical = 7.dp).graphicsLayer { alpha = light.value }) {
                if (byWord && far == 0 && row.text.isNotBlank()) Sung(row.text, sung, ink, ink.copy(alpha = 0.36f), size, size * 1.3f, weight = FontWeight.ExtraBold, align = TextAlign.Start)
                else Words(row.text.ifBlank { if (l.timed) "♪  ♪  ♪" else " " }, size, color = ink, weight = FontWeight.ExtraBold, lines = 6)
            }
        }
        if (l.mine || l.source != null) item("from") { Words(if (l.source == null || l.mine) say("Lời cậu tự sửa", "Your own lyrics") else say("Nguồn lời: ", "Lyrics: ") + l.source.removePrefix("Source: "), 12.sp, Modifier.padding(top = 24.dp), color = ink.copy(alpha = 0.45f), lines = 2) }
    }
}

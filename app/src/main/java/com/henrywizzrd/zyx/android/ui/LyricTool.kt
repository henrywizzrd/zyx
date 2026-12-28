package com.henrywizzrd.zyx.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.LyricTime
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

/**
 * The two lyric tools of a song's menu (ZYX Lab: src/components/lyrics/host.tsx). Each is a screen of its own, not a
 * layer: it comes in from the right while the whole app, the player too, leaves to the left. Back runs the same move
 * the other way.
 */
object LyricTool {
    class Open(val kind: String, val song: Song, val dark: Boolean)

    var at by mutableStateOf<Open?>(null); private set
    internal val x = Animatable(0f) // 1 = the tool fills the screen
    internal var still by mutableStateOf(false)

    fun open(kind: String, song: Song, dark: Boolean) {
        AppLog.add("ui", "lyric tool: open $kind · ui/LyricTool.kt open()")
        at = Open(kind, song, dark)
    }

    internal fun turn(kind: String) { at?.let { at = Open(kind, it.song, it.dark) } }
    internal fun gone() { at = null }
}

/** The app, which a lyric tool pushes away; once it is away it is not drawn. */
@Composable
fun ToolPush(app: @Composable () -> Unit) = Box(
    Modifier.fillMaxSize().layout { content, limits ->
        val p = content.measure(limits)
        layout(p.width, p.height) { if (!LyricTool.still) p.placeWithLayer(0, 0) { translationX = -LyricTool.x.value * p.width } }
    },
) { app() }

@Composable
fun LyricToolHost() {
    val tool = LyricTool.at ?: return
    val c = if (tool.dark) LocalColors.current.night() else LocalColors.current
    val scope = rememberCoroutineScope()
    var ready by remember { mutableStateOf(false) }
    var leaving by remember { mutableStateOf(false) }
    val back = remember { arrayOf<(() -> Unit)?>(null) } // what Back means inside a tool, if not leaving it
    DisposableEffect(Unit) {
        Now.stay(true)
        onDispose { Now.stay(false) }
    }
    LaunchedEffect(Unit) {
        LyricTool.x.animateTo(1f, spring(1f, 380f))
        LyricTool.still = true
        ready = true
    }
    val close: () -> Unit = {
        if (!leaving) {
            leaving = true
            LyricTool.still = false
            scope.launch {
                LyricTool.x.animateTo(0f, spring(1f, 420f))
                LyricTool.gone()
            }
        }
    }
    BackHandler(!Popup.up) { back[0]?.invoke() ?: close() }
    CompositionLocalProvider(LocalColors provides c) {
        Box(Modifier.fillMaxSize().graphicsLayer { translationX = (1f - LyricTool.x.value) * size.width }.background(c.sheet).pointerInput(Unit) { detectTapGestures { } }) {
            key(tool.kind) {
                if (tool.kind == "time") LyricTimePage(tool.song, ready, close) else LyricEditPage(tool.song, ready, back, close)
            }
        }
    }
}

/**
 * The song's time for the lyric tools, in seconds. [pos] moves at every frame and is read only while drawing; the player's
 * own time comes in steps, so it runs by itself and is pulled gently towards it.
 */
@Stable
class SongClock(val song: Song) {
    private val here get() = Now.song?.id == song.id
    private var rest = 0.0
    private var known = song.seconds.toDouble()
    val pos = mutableDoubleStateOf(if (Now.song?.id == song.id) Now.atMs() / 1000.0 else 0.0)

    /** A finger moves the time line, or it still rolls after one. */
    var held by mutableStateOf(false)
    var roll: Job? = null
    val playing get() = here && Now.playing
    val duration: Double get() { if (here && Now.lengthMs > 0) known = Now.lengthMs / 1000.0; return known }

    fun now(): Double = if (held) pos.doubleValue else if (here) Now.atMs() / 1000.0 else rest

    fun seek(s: Double) {
        roll?.cancel()
        roll = null
        val t = s.coerceIn(0.0, if (duration > 0.6) duration - 0.6 else maxOf(s, 0.0))
        rest = t
        held = false
        pos.doubleValue = t
        if (here) Now.seekTo((t * 1000).toLong())
    }

    fun toggle() {
        if (!here) return Now.play(listOf(song), 0) // another song came on meanwhile
        if (held) seek(pos.doubleValue)
        if (!Now.playing && duration > 0 && now() >= duration - 0.7) seek(0.0)
        Now.toggle()
    }

    fun play(want: Boolean) { if (want != playing) if (want) toggle() else Now.pause() }

    internal suspend fun run() {
        if (!playing) {
            if (!held) pos.doubleValue = now()
            return
        }
        var last = 0L
        while (true) withFrameNanos { at ->
            val dt = if (last == 0L) 0.0 else ((at - last) / 1e9).coerceAtMost(0.06)
            last = at
            if (held) return@withFrameNanos
            val real = now()
            val t = pos.doubleValue + dt * Fx.speed
            pos.doubleValue = if (abs(real - t) > 0.35) real else t + (real - t) * 0.1
            if (duration > 3 && real > duration - 0.65) Now.pause()
        }
    }
}

@Composable
fun rememberSongClock(song: Song): SongClock {
    val clock = remember(song.id) { SongClock(song) }
    LaunchedEffect(clock, clock.playing) { clock.run() }
    return clock
}

internal fun signed(v: Double): String = (if (v > 0) "+" else if (v < 0) "−" else "") + String.format(Locale.US, "%.1f", abs(v)).replace(".", say(",", "."))
internal fun clockOf(s: Double): String = s.coerceAtLeast(0.0).toInt().let { "${it / 60}:${(it % 60).toString().padStart(2, '0')}" }

// ---- what both tools are built from (ZYX Lab: src/components/lyrics/parts.tsx)

@Composable
internal fun ToolHead(title: String, save: String, enabled: Boolean, onBack: () -> Unit, onSave: () -> Unit) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().statusBarsPadding().height(52.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(68.dp, 48.dp).tap(say("Đóng", "Close"), onClick = onBack).padding(start = 6.dp), Alignment.CenterStart) { Icon(Glyphs.back, 26.dp, c.text) }
        Words(title, 17.sp, Modifier.weight(1f).semantics { heading() }, weight = FontWeight.SemiBold, align = TextAlign.Center)
        Box(
            Modifier.padding(end = 8.dp).height(38.dp).widthIn(min = 60.dp).graphicsLayer { alpha = if (enabled) 1f else 0.4f }.tap(save, 0.96f, enabled, onClick = onSave)
                .background(c.accent, RoundedCornerShape(14.dp)).padding(horizontal = 15.dp),
            Alignment.Center,
        ) { Words(save, 15.sp, color = c.onAccent, weight = FontWeight.SemiBold) }
    }
}

@Composable
internal fun PickOne(ways: List<Pair<String, String>>, at: String, onPick: (String) -> Unit) {
    val c = LocalColors.current
    Row(Modifier.background(c.fill, RoundedCornerShape(14.dp)).padding(3.dp)) {
        for ((way, name) in ways) {
            val on = way == at
            Box(
                Modifier.height(36.dp).tap(null, 0.96f) { onPick(way) }.semantics { selected = on; role = Role.RadioButton }
                    .background(if (on) c.accent else Color.Transparent, RoundedCornerShape(11.dp)).padding(horizontal = 15.dp),
                Alignment.Center,
            ) { Words(name, 14.sp, color = if (on) c.onAccent else c.soft, weight = FontWeight.SemiBold) }
        }
    }
}

@Composable
internal fun PlayKey(clock: SongClock) {
    val on = clock.playing
    Box(Modifier.size(52.dp, 48.dp).tap(if (on) say("Dừng", "Pause") else say("Phát", "Play")) { clock.toggle() }, Alignment.Center) { PlayPauseIcon(on, 26.dp, LocalColors.current.text) }
}

/** A line of which [n] words have been sung. */
@Composable
internal fun Sung(text: String, n: Int, ink: Color, rest: Color, size: TextUnit, line: TextUnit, modifier: Modifier = Modifier, weight: FontWeight = FontWeight.Bold, align: TextAlign = TextAlign.Center) {
    val words = remember(text) { LyricTime.wordsIn(text) }
    val shown = remember(words, n, rest) {
        buildAnnotatedString {
            append(words.take(n).joinToString(" "))
            if (n < words.size) withStyle(SpanStyle(color = rest)) { append((if (n > 0) " " else "") + words.drop(n).joinToString(" ")) }
        }
    }
    BasicText(shown, modifier, TextStyle(color = ink, fontSize = size, lineHeight = line, fontWeight = weight, textAlign = align))
}

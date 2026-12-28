package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Line
import com.henrywizzrd.zyx.android.link.LyricTime
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Repeat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val Move = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
private val Slide = CubicBezierEasing(0.4f, 0.1f, 0.2f, 1f)
private val CUT = androidx.compose.ui.graphics.Shadow(Color(0x80000000), Offset(0f, 2.5f), 4f)

/** A block that lies a little above the sheets. */
private fun Modifier.block(shape: androidx.compose.ui.graphics.Shape, color: Color) = dropShadow(shape, Shadow(10.dp, Color.Black.copy(alpha = 0.4f), offset = DpOffset(0.dp, 6.dp))).dropShadow(shape, Shadow(1.dp, Color.Black.copy(alpha = 0.33f), offset = DpOffset(0.dp, 1.dp))).background(color, shape)
private fun Modifier.round(P: Ink) = size(44.dp).dropShadow(CircleShape, Shadow(6.dp, Color.Black.copy(alpha = 0.38f), offset = DpOffset(0.dp, 3.dp))).background(P.card, CircleShape)

/**
 * The Paper player of ZYX Lab (src/screens/PaperPlayer.tsx, upright): the cover hangs in a box of cut paper, below it the name,
 * a time line that is a wave with the boat riding on it (a hill and a bird in the forest) and three lines of the lyrics; the
 * buttons stand in a column at the right with the volume at the edge. Tapping the lyrics opens them, every line on a sheet of
 * its own. One value does it, lp: 0 = player, 1 = lyrics. Sizes are the mock's (368 wide) times s, placed from the bottom.
 */
@Composable
fun PaperPlayer() = BoxWithConstraints(Modifier.fillMaxSize()) {
    val song = Now.song ?: return@BoxWithConstraints
    val scene = Kept.wear.scene
    val P = inkOf(scene)
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val shown by remember { derivedStateOf { Sheet.p.value > 0f } }
    val still by remember { derivedStateOf { Sheet.p.value == 1f } }
    val t = rememberPaperClock(still)
    val found = rememberLyrics(song, Sheet.up)
    var full by remember { mutableStateOf(false) }
    var queueOpen by remember { mutableStateOf(false) }
    val lp = remember { Animatable(0f) }
    val wordsSeen by remember { derivedStateOf { lp.value > 0f } }
    fun open(on: Boolean) {
        full = on
        scope.launch { lp.animateTo(if (on) 1f else 0f, tween(620, easing = Move)) }
    }
    val none = found.ready && found.words == null
    LaunchedEffect(none) { if (none && full) open(false) }
    LaunchedEffect(Sheet.up, shown) {
        if (Sheet.up) return@LaunchedEffect
        queueOpen = false
        if (!shown) { full = false; lp.snapTo(0f) }
    }
    rememberPics(MARKS).value

    // ---- layout
    val w = maxWidth.value
    val h = maxHeight.value
    val s = w / PAPER_W
    val head = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    val foot = max(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value + 8, 20 * s)
    val up = h - 776 * s - foot // how far everything below the picture stands from its place in the mock
    val headTop = max(head + 4, 26f)
    val side = 28 * s
    val coverEnd = 330 * s + up
    val big = min(224 * s, coverEnd - headTop - 44 - 12)
    val coverY = coverEnd - big
    val small = 50 * s
    val rim = 10 * s
    val u = density.density
    val lift = { lp.value * (105 * s + max(0f, up)) * u }

    SideEffect {
        val from = Rect(Offset(((w - big) / 2 + rim) * u, (coverY + rim) * u), Size((big - 2 * rim) * u, (big - 2 * rim) * u))
        val k = small / big
        val to = Rect(Offset((side + rim * k) * u, (headTop - 2 + rim * k) * u), Size((small - 2 * rim * k) * u, (small - 2 * rim * k) * u))
        Sheet.landing = { androidx.compose.ui.geometry.lerp(from, to, lp.value) to 0f }
    }

    Spacer(Modifier.fillMaxSize().background(P.land[4]))
    PaperLayers(scene, "play", up * u, t, { 0f }, lift, hung = {
        val shape = RoundedCornerShape(5.dp)
        Box(
            Modifier.offset(((w - big) / 2).dp, coverY.dp).size(big.dp).graphicsLayer {
                val v = lp.value
                scaleX = 1 + (small / big - 1) * v
                scaleY = scaleX
                translationX = ((side + small / 2 - w / 2) * v + sin(t.floatValue * 0.8f + 1) * 3 * s * (1 - v)) * u
                translationY = ((headTop + small / 2 - 2 - (coverY + big / 2)) * v + sin(t.floatValue * 1.15f + 1.7f) * 3 * s * (1 - v)) * u
            }.dropShadow(shape, Shadow(22.dp, Color.Black.copy(alpha = 0.5f), offset = DpOffset(0.dp, 14.dp))).dropShadow(shape, Shadow(3.dp, Color.Black.copy(alpha = 0.33f), offset = DpOffset(0.dp, 3.dp)))
                .background(Color(0xFFFBF6EA), shape).padding(rim.dp).background(P.dock).drawBehind { Now.cover?.let { drawCover(it, Rect(0f, 0f, size.width, size.height)) } }.sunkIn(9.dp, 0.42f)
                .then(if (full) Modifier.tap(say("Trở lại ảnh bìa", "Back to the cover"), 1f) { open(false) } else Modifier),
            Alignment.Center,
        ) { if (song.thumb == null) Icon(Glyphs.song, 52.dp, P.unsung) }
    }) { time -> for (l in playLands(scene)) land(l, s * u, (l.y * s + up) * u, size.height, time) }

    // ---- the lyric
    val l = found.words
    val lines = remember(l) { if (l?.timed == true) l.lines.filter { it.t != null && it.text.isNotBlank() } else emptyList() }
    val lead = remember(l) { LyricTime.leadOf(l) }
    var at by remember(lines) { mutableStateOf(-1 to 0) }
    LaunchedEffect(lines, Sheet.up) { while (Sheet.up && lines.isNotEmpty()) { at = LyricTime.sungAt(lines, Now.atMs() / 1000.0 + lead, l?.mode); delay(80) } }
    val i = min(at.first, lines.lastIndex)
    val n = at.second

    if (wordsSeen) Box(Modifier.fillMaxSize().graphicsLayer { translationY = (1 - lp.value) * (h - 150 * s) * u }.then(if (full) Modifier else Modifier.clearAndSetSemantics { })) {
        if (lines.isNotEmpty()) LyricSheets(lines, i, n, w, h, s, up, P)
        else if (l != null) {
            val under = remember(w) { Wave(2, w) }
            Spacer(Modifier.offset(y = (236 * s + up).dp).fillMaxSize().drawBehind { with(under) { sheet(P.deep[2], h) } })
            LyricsBody(found, Modifier.offset(side.dp, (270 * s + up).dp).size((w - side - 104 * s).dp, (356 * s).dp), P.unsung, 17.sp, 0.4f, 0.06f)
        }
        val low = remember(w) { Wave(7, w) }
        Spacer(Modifier.offset(y = (614 * s + up).dp).fillMaxSize().drawBehind { with(low) { sheet(P.land[5], h) } })
    }

    // ---- the row on top
    val early = Modifier.graphicsLayer { alpha = 1 - (lp.value / 0.35f).coerceIn(0f, 1f) }
    val late = Modifier.graphicsLayer { alpha = ((lp.value - 0.65f) / 0.35f).coerceIn(0f, 1f) }
    Box(Modifier.offset(y = headTop.dp).padding(horizontal = (26 * s).dp).fillMaxWidth().height(52.dp)) {
        if (!full) Box(Modifier.align(Alignment.CenterStart).then(early).tap(say("Đóng trình phát", "Close the player")) { scope.launch { Sheet.close() } }.round(P), Alignment.Center) { Icon(Glyphs.down, 24.dp, P.ink) }
        if (wordsSeen) Column(Modifier.align(Alignment.CenterStart).padding(start = (small + 14 * s).dp, end = 56.dp).then(late).then(if (full) Modifier.tap(null, 1f) { open(false) } else Modifier.clearAndSetSemantics { })) {
            Words(song.title, 17.sp, color = P.ink, weight = FontWeight.Bold)
            Words(song.artist, 13.5.sp, color = P.ink)
        }
        if (!full) Box(Modifier.align(Alignment.CenterEnd).then(early).tap(say("Thêm về bài này", "More about this song")) { openSongMenu(song) }.round(P), Alignment.Center) { Icon(Glyphs.dots, 23.dp, P.ink) }
        else Box(Modifier.align(Alignment.CenterEnd).then(late).tap(say("Trở lại ảnh bìa", "Back to the cover")) { open(false) }.round(P), Alignment.Center) { Icon(Glyphs.shrink, 20.dp, P.ink) }
    }

    // ---- the name and the three lines
    val ruler = rememberTextMeasurer(4)
    val long = remember(song.title, w) { ruler.measure(song.title, TextStyle(fontSize = (23 * s).sp, fontWeight = FontWeight.ExtraBold), softWrap = false, maxLines = 1).size.width / u > 196 * s }
    if (!full) {
        Row(Modifier.offset(side.dp, (428 * s + up).dp).size((246 * s).dp, (80 * s).dp).then(early), verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Words(song.title, ((if (long) 18 else 23) * s).sp, color = P.light, weight = FontWeight.ExtraBold, lines = if (long) 2 else 1)
                Words(song.artist, (15.5f * s).sp, color = P.light.copy(alpha = 0.86f))
            }
            val liked = Library.likes(song)
            Box(Modifier.size(44.dp).tap(if (liked) say("Bỏ thích", "Unlike") else say("Thích", "Like")) { Library.toggleLike(song) }, Alignment.Center) { Icon(if (liked) Glyphs.heartFull else Glyphs.heart, 26.dp, if (liked) Color(0xFFEC8A63) else P.light) }
        }
        Column(Modifier.offset(side.dp, (610 * s + up).dp).size((240 * s).dp, (98 * s).dp).then(early).then(if (l != null) Modifier.tap(say("Mở lời bài hát", "Open the lyrics"), 1f) { open(true) } else Modifier), Arrangement.Center) {
            @Composable
            fun beside(text: String) = BasicText(text.ifEmpty { " " }, style = TextStyle(P.unsung, (14 * s).sp, fontFamily = ROUND, lineHeight = (20 * s).sp, shadow = CUT), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (lines.isNotEmpty()) {
                val now = lines[max(0, i)].text
                beside(if (i > 0) lines[i - 1].text else "")
                val part = remember(now, n) { partOf(now, n) }
                BasicText(part, Modifier.padding(vertical = (3 * s).dp), TextStyle(if (i >= 0) P.sung else P.unsung, (16.5f * s).sp, fontFamily = ROUND, lineHeight = (22 * s).sp, shadow = CUT), maxLines = 2, overflow = TextOverflow.Ellipsis)
                beside(lines.getOrNull(max(0, i) + 1)?.text.orEmpty())
            } else l?.lines?.filter { it.text.isNotBlank() }?.take(3)?.forEach { beside(it.text) }
        }
    }

    Column(Modifier.offset(side.dp, (531 * s + up).dp).width((240 * s).dp).graphicsLayer { translationY = lp.value * 94 * s * u }) { TimeLine(P, s, t) }

    // ---- the buttons and the volume
    Volume(P, s, Modifier.offset((w - 37 * s).dp, (446 * s + up).dp))
    Column(Modifier.offset((w - 94 * s).dp, (446 * s + up).dp).size((58 * s).dp, (262 * s).dp), Arrangement.SpaceBetween, Alignment.CenterHorizontally) {
        @Composable
        fun key(label: String, on: Boolean, onTap: () -> Unit, face: @Composable () -> Unit) = Box(Modifier.size((50 * s).dp, (44 * s).dp).tap(label, onClick = onTap).block(RoundedCornerShape((15 * s).dp), if (on) P.sung else P.dock), Alignment.Center) { face() }
        key(say("Trộn bài", "Shuffle"), Now.shuffle, { Now.toggleShuffle() }) { Icon(Glyphs.shuffle, 21.dp, if (Now.shuffle) P.past else P.light) }
        key(say("Bài trước", "Previous"), false, { Now.previous() }) { SkipIcon(true, 23.dp, P.light) }
        Box(Modifier.size((58 * s).dp).tap(if (Now.playing) say("Tạm dừng", "Pause") else say("Phát", "Play")) { Now.toggle() }.block(RoundedCornerShape((19 * s).dp), P.card), Alignment.Center) { if (Now.loading) Waiting(26.dp, P.ink) else PlayPauseIcon(Now.playing, 28.dp, P.ink) }
        key(say("Bài sau", "Next"), false, { Now.next() }) { SkipIcon(false, 23.dp, P.light) }
        val on = Now.repeat != Repeat.Off
        key(say("Lặp lại", "Repeat"), on, { Now.turnRepeat() }) {
            Icon(Glyphs.repeat, 21.dp, if (on) P.past else P.light)
            if (Now.repeat == Repeat.One) Words("1", 8.sp, color = P.past, weight = FontWeight.Black)
        }
    }
    Row(Modifier.align(Alignment.BottomCenter).padding(bottom = foot.dp).height((52 * s).dp).block(CircleShape, P.dock).padding(horizontal = (9 * s).dp)) {
        @Composable
        fun one(label: String, onTap: () -> Unit, face: @Composable () -> Unit) = Box(Modifier.size((54 * s).dp, (52 * s).dp).tap(label, onClick = onTap), Alignment.Center) { face() }
        one(if (full) say("Trở lại ảnh bìa", "Back to the cover") else say("Lời bài hát", "Lyrics"), { if (l != null) open(!full) }) { Icon(Glyphs.lyrics, 24.dp, if (none) Color(0x59FFFFFF) else if (full) P.glow else P.light) }
        one(say("Chế độ âm thanh", "Audio mode"), { openSound() }) { Icon(Glyphs.headphones, 24.dp, if (Fx.on || Fx.sleepAt > 0 || Fx.sleepAtEnd) P.glow else P.light) }
        one(say("Hàng đợi", "Queue"), { queueOpen = true }) { Icon(Glyphs.queue, 24.dp, P.light) }
    }
    QueuePanel(queueOpen) { queueOpen = false }
}

/** A long line is read in parts of about two rows: the one being sung. */
private fun partOf(line: String, n: Int): String {
    val count = max(1, (line.length + 43) / 44)
    val out = ArrayList<String>()
    var a = ""
    for (w in LyricTime.wordsIn(line)) {
        if (a.isNotEmpty() && a.length + 1 + w.length > line.length / count + 3 && out.size < count - 1) { out.add(a); a = w } else a = if (a.isEmpty()) w else "$a $w"
    }
    out.add(a)
    var c = 0
    var q = 0
    while (q < out.size - 1) { c += LyricTime.wordsIn(out[q]).size; if (c < n) q++ else break }
    return out[q]
}

// ---- the lyric on sheets, deeper and darker downwards

@Composable
private fun LyricSheets(lines: List<Line>, i: Int, n: Int, w: Float, h: Float, s: Float, up: Float, P: Ink) {
    val cur = max(0, i)
    fun sizeOf(x: String) = (if (x.length <= 34) 31 else if (x.length <= 58) 26 else if (x.length <= 90) 22 else 18) * s
    val size = sizeOf(lines[cur].text)
    val ruler = rememberTextMeasurer(8)
    val u = LocalDensity.current
    val rows = remember(cur, lines, w) { ruler.measure(lines[cur].text, TextStyle(fontSize = size.sp, fontFamily = ROUND), constraints = Constraints(maxWidth = with(u) { (w - 62 * s).dp.roundToPx() })).lineCount }
    val tall = max(104 * s, rows * size * 1.24f + 44)
    fun topOf(d: Int) = (if (d < -1) 222 else if (d < 0) 240 else 300) * s + up + if (d > 0) tall + (d - 1) * 66 * s else 0f
    val ground = remember(w) { Wave(2, w) }
    Spacer(Modifier.offset(y = (218 * s + up).dp).fillMaxSize().drawBehind { with(ground) { sheet(P.deep[0], h) } })
    for (k in max(0, cur - 2)..min(lines.lastIndex, cur + 6)) key(k) {
        val d = k - cur
        LyricSheet(lines[k], k, d, topOf(d), w, h, s, P, if (d < 0) 999 else if (d == 0 && i >= 0) n else 0, sizeOf(lines[k].text))
    }
}

/** One line on its sheet. [at]: how many lines from the one being sung. */
@Composable
private fun LyricSheet(line: Line, i: Int, at: Int, top: Float, w: Float, h: Float, s: Float, P: Ink, n: Int, size: Float) {
    val y = remember { Animatable(top) }
    val big = remember { Animatable(if (at == 0) 1f else 0f) }
    val seen = remember { Animatable(if (at < -1) 0f else 1f) } // two sheets back it is covered: its letters must not look out above
    val color = P.deep[(at + 1).coerceIn(0, P.deep.lastIndex)]
    val paper = remember { androidx.compose.animation.Animatable(color) }
    LaunchedEffect(top) { y.animateTo(top, tween(800, easing = Slide)) }
    LaunchedEffect(at == 0) { big.animateTo(if (at == 0) 1f else 0f, tween(420)) }
    LaunchedEffect(at < -1) { seen.animateTo(if (at < -1) 0f else 1f, tween(300)) }
    LaunchedEffect(color) { paper.animateTo(color, tween(700)) }
    val wave = remember(i, w) { Wave(i, w) }
    val words = remember(line.text) { LyricTime.wordsIn(line.text) }
    Box(Modifier.fillMaxWidth().height(h.dp).graphicsLayer { translationY = y.value.dp.toPx() }) {
        Spacer(Modifier.fillMaxSize().drawBehind { with(wave) { sheet(paper.value, h) } })
        Box(Modifier.padding(start = (28 * s).dp, top = 28.dp, end = ((if (at == 0) 34 else 100) * s).dp).fillMaxWidth().tap(line.text, 1f) { line.t?.let { Now.seekTo((it * 1000).toLong() + 50) } }) {
            BasicText(line.text, Modifier.graphicsLayer { alpha = (1 - big.value) * seen.value }, TextStyle(if (at < 0) P.past else P.unsung, (18 * s).sp, fontFamily = ROUND, lineHeight = (25 * s).sp, shadow = if (at < 0) null else CUT), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (at == 0 || at == -1) BasicText(
                buildAnnotatedString {
                    withStyle(SpanStyle(P.sung)) { append(words.take(n).joinToString(" ")) }
                    if (n < words.size) append((if (n > 0) " " else "") + words.drop(n).joinToString(" "))
                },
                Modifier.graphicsLayer { alpha = big.value; scaleX = 0.8f + 0.2f * big.value; scaleY = scaleX; transformOrigin = TransformOrigin(0f, 0f) }, TextStyle(P.unsung, size.sp, fontFamily = ROUND, lineHeight = (size * 1.24f).sp, shadow = CUT),
            )
        }
    }
}

// ---- the time line: a strip of paper that thins out to nothing at both ends

private const val LINE = 240f
private const val FROM = 20f
private const val LONG = 200f
private fun sm(v: Float) = sin(v.coerceIn(0f, 1f) * 1.571f)
private fun env(x: Float) = sm(x / 38) * sm((LINE - x) / 38)
private fun swell(x: Float, t: Float, sea: Boolean, p: Float) = if (sea) sin(x * 0.075f + t * 1.5f + p) * 3.2f + sin(x * 0.033f - t + p) * 1.8f else sin(x * 0.05f + 1 + p) * 3.4f + sin(x * 0.11f + p) * 1.2f
private fun crest(x: Float, t: Float, sea: Boolean) = 35 - (8 + swell(x, t, sea, 0f)) * env(x)

/** 0 the whole line, 1 what has played, 2 the wave before the boat. */
private fun Path.strip(to: Float, t: Float, sea: Boolean, kind: Int) {
    rewind()
    val n = kotlin.math.ceil(to / 6).toInt()
    fun x(i: Int) = min(to, i * 6f)
    for (i in 0..n) {
        val x = x(i)
        val y = if (kind == 2) 35 + (3.2f - swell(x, t, sea, 1.3f) * 0.45f) * env(x) else 35 + (crest(x, t, sea) - 35) * if (kind == 1) sm((to - x) / 30) else 1f
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    for (i in n downTo 0) {
        val x = x(i)
        val low = 7 * env(x) + swell(x, t, sea, 2f) * 0.25f * env(x)
        lineTo(x, if (kind == 2) 36 + low + 1.8f * env(x) else 35 + (if (kind == 1) low - 1 else low) * if (kind == 1) sm((to - x) / 30) else 1f)
    }
    close()
}

@Composable
private fun TimeLine(P: Ink, s: Float, t: FloatState) {
    val touch = LocalHapticFeedback.current
    var at by remember { mutableLongStateOf(0L) }
    var held by remember { mutableFloatStateOf(-1f) }
    var wait by remember { mutableLongStateOf(0L) } // after a jump the old time is still reported for a moment
    val shown by remember { derivedStateOf { Sheet.p.value > 0f } }
    LaunchedEffect(Now.song?.id, Now.playing, shown) {
        while (shown) {
            if (System.currentTimeMillis() > wait) at = Now.atMs()
            if (!Now.playing) break
            delay(100)
        }
    }
    fun part() = if (held >= 0f) held else if (Now.lengthMs > 0) (at.toFloat() / Now.lengthMs).coerceIn(0f, 1f) else 0f
    fun seek(to: Float) {
        held = -1f
        at = (to * Now.lengthMs).toLong()
        wait = System.currentTimeMillis() + 700
        Now.seek(to)
    }
    val sea = P.scene == "sea"
    val paths = remember { List(3) { Path() } }
    val marks by rememberPics(MARKS)
    Spacer(
        Modifier.size((LINE * s).dp, (58 * s).dp).semantics {
            contentDescription = say("Thời gian", "Time")
            progressBarRangeInfo = ProgressBarRangeInfo(part(), 0f..1f)
            setProgress { seek(it.coerceIn(0f, 1f)); true }
        }.pointerInput(s) {
            fun near(x: Float) = ((x / (s * density) - FROM) / LONG).coerceIn(0f, 1f)
            awaitEachGesture {
                val down = awaitFirstDown()
                if (Now.lengthMs <= 0) return@awaitEachGesture
                val start = awaitHorizontalTouchSlopOrCancellation(down.id) { c, _ -> c.consume() }
                if (start == null) {
                    if (currentEvent.changes.all { !it.pressed && !it.isConsumed }) seek(near(down.position.x))
                    return@awaitEachGesture
                }
                touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                held = near(start.position.x)
                if (horizontalDrag(start.id) { c -> held = near(c.position.x); c.consume() }) seek(held) else held = -1f
            }
        }.drawBehind {
            val time = t.floatValue
            val x = FROM + part() * LONG
            scale(s * density, s * density, Offset.Zero) {
                paths[0].strip(LINE, time, sea, 0)
                paths[1].strip(x + 16, time, sea, 1)
                paths[2].strip(LINE, time, sea, 2)
                drawPath(paths[0], P.bar[0])
                drawPath(paths[1], P.bar[1])
            }
            if (marks) {
                val k = s * density
                val tilt = if (sea) ((crest(x + 12, time, sea) - crest(x - 12, time, sea)) * 1.3f).coerceIn(-7f, 7f) else -4 + sin(time * 1.6f) * 3
                translate((x - 25) * k, (crest(x, time, sea) + (if (sea) 5f else -5 - sin(time * 3) * 2) - 52) * k) { rotate(tilt, Offset(25 * k, 48.2f * 0.95f * k)) { mark(P.scene, 50 * k, time) } }
            }
            scale(s * density, s * density, Offset.Zero) { drawPath(paths[2], P.bar[2]) }
        },
    )
    val second by remember { derivedStateOf { (part() * Now.lengthMs / 1000).toInt() } }
    val whole = (Now.lengthMs / 1000).toInt()
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        Words(clock(second * 1000L), 13.sp, color = P.light.copy(alpha = 0.88f))
        Words(if (Now.failed) say("Không phát được", "Couldn't play") else "-" + clock(max(0, whole - second) * 1000L), 13.sp, color = P.light.copy(alpha = 0.88f))
    }
}

/** At the edge; it moves with the finger from where it is. */
@Composable
private fun Volume(P: Ink, s: Float, modifier: Modifier) {
    val touch = LocalHapticFeedback.current
    var level by remember { mutableFloatStateOf(Now.volume) }
    val shown by remember { derivedStateOf { Sheet.p.value > 0f } }
    LaunchedEffect(shown) { if (shown) level = Now.volume }
    Column(modifier.size((32 * s).dp, (262 * s).dp).semantics {
        contentDescription = say("Âm lượng", "Volume")
        progressBarRangeInfo = ProgressBarRangeInfo(level, 0f..1f)
        setProgress { level = it.coerceIn(0f, 1f); Now.volume = level; true }
    }.pointerInput(s) {
        awaitEachGesture {
            val down = awaitFirstDown()
            val start = awaitVerticalTouchSlopOrCancellation(down.id) { c, _ -> c.consume() } ?: return@awaitEachGesture
            val from = level
            verticalDrag(start.id) { c ->
                val to = (from - (c.position.y - start.position.y) / (236 * s * density)).coerceIn(0f, 1f)
                if (to != level) {
                    if (to == 0f || to == 1f) touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    level = to
                    Now.volume = to
                }
                c.consume()
            }
        }
    }, Arrangement.SpaceBetween, Alignment.CenterHorizontally) {
        Spacer(Modifier.size((10 * s).dp, (236 * s).dp).drawBehind {
            val r = CornerRadius(size.width / 2)
            drawRoundRect(Color(0x66000000), cornerRadius = r)
            val y = size.height * (1 - level)
            drawRoundRect(P.sung, Offset(0f, min(y, size.height - size.width)), Size(size.width, max(size.width, size.height - y)), r, alpha = if (level > 0) 1f else 0f)
        })
        Icon(if (level == 0f) Glyphs.quiet else Glyphs.loud, (16 * s).dp, P.light)
    }
}

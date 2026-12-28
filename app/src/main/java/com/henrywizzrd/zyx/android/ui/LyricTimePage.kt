package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.LyricEdit
import com.henrywizzrd.zyx.android.link.LyricEdits
import com.henrywizzrd.zyx.android.link.LyricTime
import com.henrywizzrd.zyx.android.link.Song
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private const val MOST = 5f // seconds either way
private val STEP = 110.dp // to a second on the ruler
private const val HAND = 0.1 // a finger comes down this long after the ear hears it

/**
 * Lyrics timing (ZYX Lab: src/screens/LyricTimeScreen.tsx). The song plays, its words run large in the middle, and a ruler
 * under them moves all of them earlier or later, 0.1 s a step. A tap at the start of a few lines works the shift out.
 * Nothing is kept before Save.
 */
@Composable
fun LyricTimePage(song: Song, ready: Boolean, onClose: () -> Unit) {
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val touch = LocalHapticFeedback.current
    val clock = rememberSongClock(song)
    val found = rememberFound(song, true)
    val was = remember { LyricEdits.edit(song.id) }
    val lyrics = remember(found.words) { LyricTime.apply(found.words, was?.lines?.let { LyricEdit(lines = it) }) }
    val lines = remember(lyrics) { if (lyrics?.timed == true) lyrics.lines.filter { it.t != null && it.text.isNotBlank() } else emptyList() }
    val lead = remember(lyrics) { LyricTime.leadOf(lyrics) }
    var mode by remember { mutableStateOf(was?.mode ?: "line") }
    var picked by remember { mutableStateOf(false) } // the way the words run was picked here: otherwise the player keeps its own
    val slide = remember { Animatable((was?.off ?: 0.0).toFloat()) }
    var off by remember { mutableDoubleStateOf(was?.off ?: 0.0) }
    fun go(v: Double) = scope.launch { slide.animateTo((v * 10).roundToInt().div(10f).coerceIn(-MOST, MOST), tween(180)) }
    LaunchedEffect(Unit) {
        snapshotFlow { (slide.value * 10).roundToInt() }.collect { if (it / 10.0 != off) { off = it / 10.0; touch.performHapticFeedback(HapticFeedbackType.SegmentTick) } }
    }
    LaunchedEffect(ready, lines.isNotEmpty()) { if (ready && lines.isNotEmpty()) clock.play(true) }
    var at by remember { mutableStateOf(-1 to 0) }
    LaunchedEffect(lines, mode) {
        while (true) {
            at = LyricTime.sungAt(lines, clock.now() + lead - off, mode)
            delay(60)
        }
    }
    var ears by remember { mutableStateOf<List<Double>>(emptyList()) }
    var far by remember { mutableStateOf(false) }
    fun catch() {
        if (!clock.playing) return clock.play(true)
        val d = LyricTime.shift(lines, clock.now() - HAND, if (ears.isEmpty()) 0.0 else off)
        far = d == null
        if (d == null) return
        ears = (ears + d).takeLast(7)
        go(ears.sorted()[ears.size / 2])
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val small = maxHeight < 720.dp
        Column(Modifier.fillMaxSize().navigationBarsPadding().padding(bottom = 10.dp)) {
            ToolHead(say("Canh giờ lời", "Lyrics timing"), say("Lưu", "Save"), lines.isNotEmpty(), onClose) {
                LyricEdits.save(song.id, LyricEdit(off, if (picked) mode else was?.mode, was?.lines))
                onClose()
            }
            if (lines.isEmpty()) {
                Column(Modifier.weight(1f).fillMaxWidth(), Arrangement.Center, Alignment.CenterHorizontally) {
                    if (!found.ready && was?.lines == null) Waiting(30.dp, c.text)
                    else {
                        Words(if (lyrics != null) say("Bài này chỉ có lời thường. Canh giờ cho từng câu ở màn Sửa lời.", "This song only has plain lyrics. Time its lines in Edit lyrics.") else say("Chưa tìm thấy lời cho bài này. Cậu có thể tự thêm.", "No lyrics found for this song. You can add them."), 18.sp, Modifier.padding(horizontal = 40.dp).padding(bottom = 24.dp), weight = FontWeight.Medium, lines = 5, align = TextAlign.Center)
                        PopButtons(null, Btn(say("Sửa lời", "Edit lyrics")) { LyricTool.turn("edit") })
                    }
                }
                return@Column
            }
            Box(Modifier.fillMaxWidth().padding(top = 4.dp), Alignment.Center) { PickOne(listOf("word" to say("Từng chữ", "Word by word"), "line" to say("Cả câu", "Whole line")), mode) { picked = true; mode = it } }
            Column(Modifier.weight(1f).fillMaxWidth().clipToBounds().padding(horizontal = 28.dp), Arrangement.spacedBy(16.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
                val (i, n) = at
                val faint = c.text.copy(alpha = 0.36f)
                if (!small) Words(lines.getOrNull(i - 1)?.text ?: " ", 18.sp, color = faint, weight = FontWeight.SemiBold, lines = 2, align = TextAlign.Center)
                Box(Modifier.heightIn(min = if (small) 68.dp else 84.dp), Alignment.Center) { Sung(if (i < 0) "♪" else lines[i].text, if (i < 0) 0 else n, c.text, faint, if (small) 26.sp else 32.sp, if (small) 34.sp else 41.sp) }
                if (!small) Words(lines.getOrNull(i + 1)?.text ?: " ", 18.sp, color = faint, weight = FontWeight.SemiBold, lines = 2, align = TextAlign.Center)
            }
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
                Words(signed(off), if (small) 42.sp else 54.sp, Modifier.alignByBaseline(), weight = FontWeight.SemiBold)
                Words(say("giây", "s"), 17.sp, Modifier.alignByBaseline(), color = c.soft)
            }
            Words(if (off < 0) say("lời đến sớm hơn bản gốc", "lyrics come earlier") else if (off > 0) say("lời đến muộn hơn bản gốc", "lyrics come later") else say("đúng như bản gốc", "as found"), 14.sp, Modifier.fillMaxWidth(), color = c.soft, align = TextAlign.Center)
            Ruler(slide, Modifier.padding(top = if (small) 4.dp else 12.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), Arrangement.SpaceBetween) {
                Nudge(say("Sớm hơn", "Earlier"), Glyphs.back, null) { go(off - 0.1) }
                Nudge(say("Về 0", "Reset"), null, null) { ears = emptyList(); far = false; go(0.0) }
                Nudge(say("Muộn hơn", "Later"), null, Glyphs.forward) { go(off + 0.1) }
            }
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = if (small) 6.dp else 14.dp).background(c.fill, RoundedCornerShape(24.dp)).padding(16.dp, if (small) 12.dp else 16.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Words(if (ears.isEmpty()) say("Bắt theo tai", "Catch it by ear") else say("Đã bắt ${ears.size} câu", "${ears.size} caught"), 16.sp, weight = FontWeight.SemiBold)
                    Words(
                        when {
                            far -> say("Chỗ này chưa có câu nào, chờ câu tiếp theo", "No line near here. Wait for the next one")
                            ears.isEmpty() -> say("Chạm đúng lúc mỗi câu bắt đầu hát, app tự tính ra độ lệch", "Tap right when a line starts. The app works out the shift")
                            ears.size < 3 -> say("Chạm thêm ${3 - ears.size} câu nữa cho chắc", "Tap ${3 - ears.size} more to be sure")
                            else -> say("Đủ rồi, nghe thử xem khớp chưa", "That is enough. Listen if it fits")
                        }, 13.sp, Modifier.padding(top = 2.dp), color = c.soft, lines = 3,
                    )
                }
                // the time counts from the finger coming down
                var down by remember { mutableStateOf(false) }
                Box(
                    Modifier.size(96.dp, 64.dp).semantics { role = Role.Button; contentDescription = say("Chạm", "Tap"); onClick { catch(); true } }
                        .pointerInput(lines) { awaitEachGesture { awaitFirstDown().consume(); down = true; catch(); do { val e = awaitPointerEvent() } while (e.changes.any { it.pressed }); down = false } }
                        .background(c.accent.copy(alpha = if (down) 0.7f else 1f), RoundedCornerShape(18.dp)),
                    Alignment.Center,
                ) { Words(say("Chạm", "Tap"), 17.sp, color = c.onAccent, weight = FontWeight.Bold) }
            }
            Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 22.dp, top = 10.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                PlayKey(clock)
                SongBar(clock, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Nudge(label: String, before: Glyph?, after: Glyph?, onTap: () -> Unit) {
    val c = LocalColors.current
    Row(Modifier.height(44.dp).widthIn(min = 64.dp).tap(label, onClick = onTap).padding(horizontal = 8.dp), Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
        if (before != null) Icon(before, 17.dp, c.text)
        Words(label, 14.sp, weight = FontWeight.SemiBold)
        if (after != null) Icon(after, 17.dp, c.text)
    }
}

@Composable
private fun Ruler(slide: Animatable<Float, *>, modifier: Modifier) {
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val measure = rememberTextMeasurer()
    val names = remember(c) { (-MOST.toInt()..MOST.toInt()).map { measure.measure(if (it > 0) "+$it" else if (it < 0) "−${-it}" else "0", TextStyle(color = c.soft, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)) } }
    Spacer(
        modifier.fillMaxWidth().height(74.dp).clipToBounds().pointerInput(Unit) {
            val speed = VelocityTracker()
            val step = STEP.toPx()
            fun end() {
                val v = speed.calculateVelocity().x
                scope.launch { slide.animateTo((((slide.value - v / step / 12) * 10).roundToInt() / 10f).coerceIn(-MOST, MOST), tween(260)) }
            }
            detectHorizontalDragGestures(onDragStart = { speed.resetTracking() }, onDragEnd = ::end, onDragCancel = ::end) { change, dx ->
                speed.addPointerInputChange(change)
                change.consume()
                scope.launch { slide.snapTo((slide.value - dx / step).coerceIn(-MOST, MOST)) }
            }
        }.drawBehind {
            val step = STEP.toPx()
            val mid = size.width / 2
            val v = slide.value
            val half = mid / step
            for (i in ceil((v - half) * 10).toInt().coerceAtLeast(-(MOST * 10).toInt())..floor((v + half) * 10).toInt().coerceAtMost((MOST * 10).toInt())) {
                val x = mid + (i / 10f - v) * step
                val whole = i % 10 == 0
                val fifth = i % 5 == 0
                drawRoundRect(if (whole) c.text else c.text.copy(alpha = if (fifth) 0.6f else 0.34f), Offset(x - 1.dp.toPx(), (if (whole) 8 else if (fifth) 14 else 18).dp.toPx()), Size(2.dp.toPx(), (if (whole) 30 else if (fifth) 20 else 14).dp.toPx()), CornerRadius(1.dp.toPx()))
                if (whole) names[i / 10 + MOST.toInt()].let { drawText(it, topLeft = Offset(x - it.size.width / 2f, 50.dp.toPx())) }
            }
            val w = 80.dp.toPx()
            val none = c.sheet.copy(alpha = 0f)
            drawRect(Brush.horizontalGradient(listOf(c.sheet, none), 0f, w), size = Size(w, size.height))
            drawRect(Brush.horizontalGradient(listOf(none, c.sheet), size.width - w, size.width), Offset(size.width - w, 0f), Size(w, size.height))
            drawRoundRect(c.accent, Offset(mid - 2.dp.toPx(), 0f), Size(4.dp.toPx(), 42.dp.toPx()), CornerRadius(2.dp.toPx()))
        },
    )
}

/** Where the song is; drag or tap to go elsewhere. */
@Composable
private fun SongBar(clock: SongClock, modifier: Modifier) {
    val c = LocalColors.current
    Spacer(
        modifier.height(44.dp).pointerInput(clock) {
            awaitEachGesture {
                val first = awaitFirstDown()
                fun to(x: Float) { clock.pos.doubleValue = (x / size.width).coerceIn(0f, 1f) * clock.duration }
                clock.held = true
                to(first.position.x)
                while (true) {
                    val e = awaitPointerEvent().changes.firstOrNull { it.id == first.id } ?: break
                    e.consume()
                    if (!e.pressed) break
                    to(e.position.x)
                }
                clock.seek(clock.pos.doubleValue)
            }
        }.drawBehind {
            val h = 6.dp.toPx()
            val y = (size.height - h) / 2
            val part = (clock.pos.doubleValue / clock.duration.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
            drawRoundRect(c.text.copy(alpha = 0.18f), Offset(0f, y), Size(size.width, h), CornerRadius(h / 2))
            if (part * size.width > 1f) drawRoundRect(c.text, Offset(0f, y), Size((size.width * part).coerceAtLeast(h), h), CornerRadius(h / 2))
        },
    )
}

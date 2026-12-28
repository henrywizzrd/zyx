package com.henrywizzrd.zyx.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.launch
import java.util.Calendar

private val ROW = 58.dp

/** The queue: opens to half the screen, pulled up it fills it (ZYX Lab, src/components/QueueSheet.tsx). */
@Composable
fun QueuePanel(open: Boolean, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var there by remember { mutableStateOf(false) } // built on first use, taken down when it has slid away
    if (open) there = true
    if (!there) return
    val c = LocalColors.current.night()
    CompositionLocalProvider(LocalColors provides c) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val d = LocalDensity.current
            val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp
            val tall = maxHeight - top - 8.dp
            val gone = with(d) { (tall + 40.dp).toPx() }
            val half = with(d) { (tall * 0.42f).toPx() }
            val y = remember { Animatable(gone) } // 0 = full, half, gone
            LaunchedEffect(open) {
                if (open) y.animateTo(half, spring(0.95f, 300f)) else {
                    y.animateTo(gone, spring(1f, 380f))
                    there = false
                }
            }
            BackHandler(open) { onClose() }
            val shut by rememberUpdatedState(onClose)
            fun settle(speed: Float) {
                val v = speed / d.density
                val at = y.value
                when {
                    v < -500 -> scope.launch { y.animateTo(0f, spring(0.95f, 300f), speed) }
                    v > 500 -> if (at < half * 0.6f) scope.launch { y.animateTo(half, spring(0.95f, 300f), speed) } else shut()
                    at < half / 2 -> scope.launch { y.animateTo(0f, spring(0.95f, 300f)) }
                    at < half + (gone - half) * 0.3f -> scope.launch { y.animateTo(half, spring(0.95f, 300f)) }
                    else -> shut()
                }
            }
            // The list and the panel share the finger: up opens the panel first, down closes it once the list is at its top
            val share = remember {
                object : NestedScrollConnection {
                    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                        if (source != NestedScrollSource.UserInput || available.y >= 0f || y.value <= 0f) return Offset.Zero
                        val to = (y.value + available.y).coerceAtLeast(0f)
                        val used = to - y.value
                        scope.launch { y.snapTo(to) }
                        return Offset(0f, used)
                    }

                    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                        if (source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
                        val to = (y.value + available.y).coerceAtMost(gone)
                        scope.launch { y.snapTo(to) }
                        return Offset(0f, available.y)
                    }

                    override suspend fun onPreFling(available: Velocity): Velocity {
                        if (y.value <= 0f || y.value == half) return Velocity.Zero
                        settle(available.y)
                        return available
                    }
                }
            }
            Spacer(Modifier.fillMaxSize().graphicsLayer { alpha = 0.35f * (1f - y.value / gone).coerceIn(0f, 1f) }.background(Color.Black).pointerInput(Unit) { detectTapGestures { shut() } })
            Column(
                Modifier.align(Alignment.BottomCenter).padding(horizontal = 8.dp).padding(bottom = 8.dp).fillMaxWidth().height(tall)
                    .graphicsLayer { translationY = y.value }
                    .clip(RoundedCornerShape(32.dp)).background(Color(0xFF1B1C20)).nestedScroll(share)
            ) {
                var history by remember { mutableStateOf(false) }
                Column(Modifier.fillMaxWidth().pointerInput(Unit) {
                    val speed = VelocityTracker()
                    detectVerticalDragGestures(
                        onDragStart = { speed.resetTracking() },
                        onDragEnd = { settle(speed.calculateVelocity().y) },
                    ) { change, dy ->
                        speed.addPointerInputChange(change)
                        change.consume()
                        scope.launch { y.snapTo((y.value + dy).coerceIn(0f, gone)) }
                    }
                }.padding(horizontal = 16.dp).padding(bottom = 8.dp)) {
                    Spacer(Modifier.padding(top = 8.dp, bottom = 10.dp).size(44.dp, 5.dp).background(Color(0x4DFFFFFF), CircleShape).align(Alignment.CenterHorizontally))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Words(say("Hàng đợi", "Queue"), 26.sp, Modifier.weight(1f), weight = FontWeight.ExtraBold)
                        val auto = say("Tự phát", "Autoplay")
                        Words(auto, 14.sp, Modifier.padding(end = 10.dp), color = c.soft, weight = FontWeight.Bold)
                        Switch(auto, Kept.autoplay) { Kept.switchAutoplay(it) }
                    }
                    Row(Modifier.padding(top = 12.dp).fillMaxWidth().background(Color(0x47000000), RoundedCornerShape(20.dp)).padding(3.dp)) {
                        for ((id, name) in listOf(false to say("Tiếp theo", "Next up"), true to say("Lịch sử", "History"))) Box(
                            Modifier.weight(1f).height(34.dp).tap(null, 0.98f) { history = id }.background(if (history == id) Color(0x38FFFFFF) else Color.Transparent, CircleShape),
                            Alignment.Center,
                        ) { Words(name, 13.sp, color = if (history == id) c.text else c.soft, weight = FontWeight.Bold) }
                    }
                }
                if (history) Heard() else Coming()
            }
        }
    }
}

private val TILE = Color(0x12FFFFFF)

@Composable
private fun Playing(song: Song) {
    val c = LocalColors.current
    Row(Modifier.padding(bottom = 10.dp).fillMaxWidth().background(TILE, RoundedCornerShape(26.dp)).padding(10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Cover(song.thumb, 58.dp, 18.dp)
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Glyphs.bars, 10.dp, c.soft)
                Words(say("Đang phát", "Now playing"), 11.sp, color = c.soft, weight = FontWeight.ExtraBold)
            }
            Words(song.title, 16.sp, weight = FontWeight.ExtraBold)
            Words(song.artist, 12.5.sp, color = c.soft)
        }
    }
}

private class Slot(val key: String, val song: Song, val at: Int)

@Composable
private fun Coming() {
    val c = LocalColors.current
    val touch = LocalHapticFeedback.current
    val step = with(LocalDensity.current) { ROW.toPx() }
    val queue = Now.queue
    val from = Now.index + 1
    // the same song can stand in the queue twice: its key also says which one it is
    val real = remember(queue, from) {
        val seen = HashMap<String, Int>()
        queue.drop(from).mapIndexed { i, s -> Slot("${s.id}#${seen.merge(s.id, 1, Int::plus)}", s, from + i) }
    }
    var shown by remember(real) { mutableStateOf(real) }
    val current by rememberUpdatedState(real)
    var held by remember { mutableStateOf<String?>(null) }
    var pull by remember { mutableFloatStateOf(0f) }
    val list = rememberLazyListState()
    LazyColumn(Modifier.fillMaxSize(), list, bottomRoom()) {
        Now.song?.let { item("now") { Playing(it) } }
        if (shown.isEmpty()) item("none") { Note(if (Kept.autoplay) say("Hết hàng đợi. Bài liên quan sẽ được thêm tự động.", "End of queue. Related songs will be added automatically.") else say("Hết hàng đợi.", "End of queue.")) }
        if (shown.isNotEmpty()) item("head") { Words(say("Tiếp theo", "Next up"), 12.sp, Modifier.fillMaxWidth().background(TILE, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)).padding(start = 18.dp, top = 12.dp, bottom = 4.dp), color = c.soft, weight = FontWeight.SemiBold) }
        itemsIndexed(shown, key = { _, s -> s.key }, contentType = { _, _ -> "song" }) { i, slot ->
            val up = held == slot.key
            // one tile behind all the songs: the last one rounds its foot
            val foot = if (i == shown.lastIndex) 26.dp else 0.dp
            Row(
                Modifier.fillMaxWidth().height(ROW).zIndex(if (up) 1f else 0f)
                    .then(if (up) Modifier else Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null))
                    .graphicsLayer {
                        if (held == slot.key) {
                            translationY = pull
                            scaleX = 1.02f
                            scaleY = 1.02f
                        }
                    }
                    .background(if (up) Color(0xFF2E3038) else TILE, if (up) RoundedCornerShape(14.dp) else RoundedCornerShape(bottomStart = foot, bottomEnd = foot))
                    .tap(null, 0.98f) { Now.jump(slot.at) }
                    // inside the tap: a song lifted and put back does not start to play
                    .pointerInput(slot.key) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { held = slot.key; pull = 0f; touch.performHapticFeedback(HapticFeedbackType.LongPress) },
                            onDragEnd = {
                                val to = shown.indexOfFirst { it.key == slot.key }
                                val was = current.indexOfFirst { it.key == slot.key }
                                held = null
                                pull = 0f
                                if (to >= 0 && was >= 0 && to != was) Now.move(current[was].at, current[to].at)
                            },
                            onDragCancel = { held = null; pull = 0f; shown = current },
                        ) { change, by ->
                            change.consume()
                            pull += by.y
                            val at = shown.indexOfFirst { it.key == slot.key }
                            val to = if (pull > step / 2 && at < shown.lastIndex) at + 1 else if (pull < -step / 2 && at > 0) at - 1 else at
                            if (to != at && at >= 0) {
                                shown = shown.toMutableList().apply { add(to, removeAt(at)) }
                                pull -= (to - at) * step
                                touch.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            }
                        }
                    }
                    .padding(start = 10.dp, end = 8.dp),
                Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
            ) {
                Cover(slot.song.thumb, 46.dp, 12.dp)
                Column(Modifier.weight(1f)) {
                    Words(slot.song.title, 14.5.sp, weight = FontWeight.Bold)
                    Words(slot.song.artist, 12.sp, color = c.soft)
                }
                Box(Modifier.size(46.dp).tap(say("Bỏ khỏi hàng chờ", "Remove from queue")) { Now.remove(slot.at) }.background(Color(0x1FFFFFFF), RoundedCornerShape(14.dp)), Alignment.Center) { Icon(Glyphs.close, 17.dp, c.text) }
            }
        }
        if (shown.size > 1) item("tip") { Words(say("Nhấn giữ một bài để kéo đổi thứ tự.", "Hold a song to drag it to another place."), 12.sp, Modifier.padding(8.dp, 12.dp), color = c.soft, lines = 2) }
    }
}

@Composable
private fun Heard() {
    val c = LocalColors.current
    val list = Library.history
    LazyColumn(Modifier.fillMaxSize(), contentPadding = bottomRoom()) {
        if (list.isEmpty()) item("none") { Note(say("Chưa nghe bài nào", "Nothing played yet")) }
        itemsIndexed(list, key = { _, h -> h.at }) { i, h ->
            val day = dayOf(h.at)
            if (i == 0 || dayOf(list[i - 1].at) != day) Words(day, 12.sp, Modifier.padding(start = 8.dp, top = 8.dp, bottom = 4.dp), color = c.soft, weight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth().height(ROW).tap(null, 0.98f) { Now.play(listOf(h.song), 0) }.padding(horizontal = 8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Cover(h.song.thumb, 46.dp, 12.dp)
                Column(Modifier.weight(1f)) {
                    Words(h.song.title, 14.5.sp, weight = FontWeight.Bold)
                    Words(h.song.artist, 12.sp, color = c.soft)
                }
                Words(ago(h.at), 12.sp, color = c.soft)
            }
        }
    }
}

@Composable
private fun bottomRoom() = PaddingValues(10.dp, 4.dp, 10.dp, WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 40.dp)

private fun dayOf(at: Long): String {
    fun start(t: Long) = Calendar.getInstance().apply { timeInMillis = t; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
    val days = Math.round((start(System.currentTimeMillis()) - start(at)) / 86_400_000.0)
    if (days <= 0L) return say("Hôm nay", "Today")
    if (days == 1L) return say("Hôm qua", "Yesterday")
    return Calendar.getInstance().apply { timeInMillis = at }.let { "${it.get(Calendar.DAY_OF_MONTH)}/${it.get(Calendar.MONTH) + 1}" }
}

/** "5m", "3h", "2d", then the date. */
fun ago(at: Long): String {
    val s = (System.currentTimeMillis() - at) / 1000
    return when {
        s < 60 -> say("Vừa xong", "now")
        s < 3600 -> "${s / 60}" + say(" phút", "m")
        s < 86_400 -> "${s / 3600}" + say(" giờ", "h")
        s < 7 * 86_400 -> "${s / 86_400}" + say(" ngày", "d")
        else -> Calendar.getInstance().apply { timeInMillis = at }.let { "${it.get(Calendar.DAY_OF_MONTH)}/${it.get(Calendar.MONTH) + 1}" }
    }
}

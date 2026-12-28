package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Repeat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val White = Color.White
private val Soft = Color(0xA6FFFFFF)

/** Stays as it was left when the player is closed and opened again. */
private var wordsOpen by mutableStateOf(false)
private val On = Color(0xFF1ED760)
private val Settle = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

fun clock(ms: Long): String = (ms.coerceAtLeast(0) / 1000).let { "${it / 60}:${(it % 60).toString().padStart(2, '0')}" }

/** The Classic player of ZYX Lab (src/screens/NowPlayingScreen.tsx, upright). */
@Composable
fun ClassicPlayer() {
    val scope = rememberCoroutineScope()
    val song = Now.song ?: return
    // the next song slides in from its side
    val swap = remember { Animatable(1f) }
    LaunchedEffect(song.id) {
        if (!Sheet.up) return@LaunchedEffect
        swap.snapTo(0f)
        swap.animateTo(1f, tween(320, easing = Settle))
    }

    var queueOpen by remember { mutableStateOf(false) }
    LaunchedEffect(Sheet.up) { if (!Sheet.up) queueOpen = false }
    // 0 the cover, 1 the words; both are laid out, one fades into the other
    val words = animateFloatAsState(if (wordsOpen) 1f else 0f, tween(300, easing = Settle), label = "words")
    val wordsSeen by remember { derivedStateOf { words.value > 0f } }

    Box(Modifier.fillMaxSize().drawBehind {
        val haze = Now.haze
        if (haze != null) drawCover(haze, Rect(0f, 0f, size.width, size.height)) else drawRect(Now.tone)
    }) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Column(Modifier.fillMaxSize()) {
                    // The cover runs edge to edge and melts into the background at its foot
                    Spacer(
                        Modifier.weight(1f).fillMaxWidth().onSizeChanged { Sheet.landing = { Rect(0f, 0f, it.width.toFloat(), it.height.toFloat()) to 0f } }
                            .graphicsLayer {
                                compositingStrategy = CompositingStrategy.Offscreen
                                val v = swap.value
                                alpha = (0.2f + 0.8f * v) * (1f - words.value)
                                translationX = 60.dp.toPx() * Now.side * (1f - v)
                                scaleX = 0.96f + 0.04f * v
                                scaleY = scaleX
                            }
                            .drawWithCache {
                                val foot = Brush.verticalGradient(0f to Color.Black, 0.72f to Color.Black, 1f to Color.Transparent)
                                val head = Brush.verticalGradient(listOf(Color(0x59000000), Color.Transparent), endY = 100.dp.toPx())
                                onDrawBehind {
                                    Now.cover?.let { drawCover(it, Rect(0f, 0f, size.width, size.height)) }
                                    drawRect(head, size = Size(size.width, 100.dp.toPx()))
                                    drawRect(foot, blendMode = BlendMode.DstIn)
                                }
                            }
                    )
                    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 4.dp).graphicsLayer { alpha = 1f - words.value }, Arrangement.spacedBy(4.dp), Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).graphicsLayer {
                            val v = swap.value
                            alpha = 0.2f + 0.8f * v
                            translationX = 36.dp.toPx() * Now.side * (1f - v)
                        }) {
                            Words(song.title, 24.sp, color = White, weight = FontWeight.ExtraBold)
                            Words(song.artist, 18.sp, color = Soft, weight = FontWeight.Medium)
                        }
                        Save(song, !wordsOpen)
                        More(song, !wordsOpen)
                    }
                }
                if (wordsSeen) Column(Modifier.fillMaxSize().graphicsLayer { alpha = words.value }.padding(horizontal = 24.dp).statusBarsPadding().padding(top = 34.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                        Cover(song.thumb, 52.dp, 8.dp)
                        Column(Modifier.weight(1f)) {
                            Words(song.title, 17.sp, color = White, weight = FontWeight.Bold)
                            Words(song.artist, 14.sp, color = Soft, weight = FontWeight.Medium)
                        }
                        Save(song, wordsOpen)
                        More(song, wordsOpen)
                    }
                    LyricsPanel(song, Modifier.weight(1f).fillMaxWidth())
                }
                Box(
                    Modifier.align(Alignment.TopCenter).statusBarsPadding().tap(say("Đóng trình phát", "Close the player")) { scope.launch { Sheet.close() } }.padding(horizontal = 24.dp, vertical = 12.dp)
                ) { Spacer(Modifier.size(40.dp, 5.dp).background(Soft, CircleShape)) }
            }

            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).navigationBarsPadding().padding(bottom = 8.dp)) {
                Spacer(Modifier.height(20.dp))
                Time()
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Side({ Now.toggleShuffle() }, say("Trộn bài", "Shuffle")) { Icon(Glyphs.shuffle, 26.dp, if (Now.shuffle) On else White) }
                    Side({ Now.previous() }, say("Bài trước", "Previous"), 52) { SkipIcon(true, 31.dp, White) }
                    Box(Modifier.size(66.dp).tap(if (Now.playing) say("Tạm dừng", "Pause") else say("Phát", "Play"), 0.88f) { Now.toggle() }, Alignment.Center) {
                        if (Now.loading) Waiting(34.dp, White) else PlayPauseIcon(Now.playing, 38.dp, White)
                    }
                    Side({ Now.next() }, say("Bài sau", "Next"), 52) { SkipIcon(false, 31.dp, White) }
                    Side({ Now.turnRepeat() }, say("Lặp lại", "Repeat")) {
                        val on = Now.repeat != Repeat.Off
                        Icon(Glyphs.repeat, 24.dp, if (on) On else White)
                        if (Now.repeat == Repeat.One) Words("1", 9.sp, color = On, weight = FontWeight.Black)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Loudness()
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Spacer(Modifier.width(40.dp))
                    Box(Modifier.size(52.dp, 44.dp), Alignment.Center) { Box(Modifier.size(44.dp).tap(say("Lời bài hát", "Lyrics"), 0.88f) { wordsOpen = !wordsOpen }, Alignment.Center) { Icon(Glyphs.lyrics, 24.dp, if (wordsOpen) On else Soft) } }
                    Box(Modifier.size(66.dp, 44.dp), Alignment.Center) { Box(Modifier.size(44.dp).tap(say("Chế độ âm thanh", "Audio mode"), 0.88f) { openSound() }, Alignment.Center) { Icon(Glyphs.headphones, 24.dp, if (Fx.on) On else Soft) } }
                    Box(Modifier.size(52.dp, 44.dp), Alignment.Center) { Box(Modifier.size(44.dp).tap(say("Hàng đợi", "Queue"), 0.88f) { queueOpen = true }, Alignment.Center) { Icon(Glyphs.queue, 24.dp, Soft) } }
                    Box(Modifier.size(40.dp, 44.dp), Alignment.Center) { if (Fx.sleepAt > 0 || Fx.sleepAtEnd) Icon(Glyphs.moon, 18.dp, On) }
                }
            }
        }
        QueuePanel(queueOpen) { queueOpen = false }
    }
}

@Composable
private fun Save(song: Song, live: Boolean) {
    val on = Library.likes(song)
    Box(Modifier.size(44.dp).tap(if (on) say("Bỏ thích", "Unlike") else say("Thích", "Like"), 0.8f, live) { Library.toggleLike(song) }, Alignment.Center) { Icon(if (on) Glyphs.saved else Glyphs.save, 29.dp, if (on) On else White) }
}

@Composable
private fun More(song: Song, live: Boolean) {
    Box(Modifier.size(40.dp, 44.dp).tap(say("Thêm về bài này", "More about this song"), 0.88f, live) { openSongMenu(song) }, Alignment.Center) { Icon(Glyphs.dots, 24.dp, White) }
}

@Composable
private fun Side(onTap: () -> Unit, label: String, width: Int = 40, content: @Composable () -> Unit) {
    Box(Modifier.size(width.dp, 48.dp).tap(label, 0.88f, onClick = onTap), Alignment.Center) { content() }
}

/** The time bar. Its clock runs only while the player is on the screen; each tick redraws the bar, each second the two texts. */
@Composable
fun Time(ink: Color = Color(0xE6FFFFFF), track: Color = Color(0x38FFFFFF), soft: Color = Color(0x8CFFFFFF), whole: Boolean = false) {
    var at by remember { mutableLongStateOf(0L) }
    var held by remember { mutableFloatStateOf(-1f) }
    var wait by remember { mutableLongStateOf(0L) } // after a jump the old time is still reported for a moment
    val shown by remember { derivedStateOf { Sheet.p.value > 0f } }
    val length = Now.lengthMs
    LaunchedEffect(Now.song?.id, Now.playing, shown) {
        while (shown) {
            if (System.currentTimeMillis() > wait) at = Now.atMs()
            if (!Now.playing) break
            delay(200)
        }
    }
    val second by remember { derivedStateOf { (if (held >= 0f) (held * Now.lengthMs).toLong() else at) / 1000 } }
    Column {
        Slide(
            say("Thời gian", "Time"),
            value = { if (Now.lengthMs > 0) at.toFloat() / Now.lengthMs else 0f },
            onMove = { held = it },
            onDone = {
                held = -1f
                at = (it * Now.lengthMs).toLong()
                wait = System.currentTimeMillis() + 700
                Now.seek(it)
            },
            fill = ink, track = track,
        )
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Words(clock(second * 1000), 12.sp, color = soft, weight = FontWeight.SemiBold)
            Words(
                if (Now.failed) say("Không phát được", "Couldn't play") else if (whole) clock(length) else "-" + clock(length - second * 1000),
                12.sp, color = if (Now.failed) (if (whole) ink else Color(0xFFFF8A80)) else soft, weight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun Loudness(ink: Color = Color(0xE6FFFFFF), track: Color = Color(0x38FFFFFF), soft: Color = Soft, knob: Boolean = false) {
    var level by remember { mutableFloatStateOf(Now.volume) }
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
        Icon(Glyphs.quiet, 18.dp, soft)
        Slide(say("Âm lượng", "Volume"), { level }, { level = it; Now.volume = it }, { level = it; Now.volume = it }, Modifier.weight(1f), ink, track, if (knob) 4.dp else 6.dp, knob)
        Icon(Glyphs.loud, 18.dp, soft)
    }
}

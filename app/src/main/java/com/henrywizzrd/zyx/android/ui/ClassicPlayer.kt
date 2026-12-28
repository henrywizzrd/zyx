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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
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

/**
 * The colours of the Classic player (ZYX Lab, playerSkin() in src/screens/NowPlayingScreen.tsx). [flat]: the ground in the styles
 * without blur; Dot and Material go light with their own switch. [block]: Material's buttons are solid shapes.
 */
private class Skin(val flat: Color?, val key: Color, val onKey: Color, val block: Color?, val fill: Color, val track: Color, val ink: Color, val soft: Color, val dots: Color?) {
    val on get() = if (ink == Color.White) Color(0xFF1ED760) else Color(0xFF12833A)
}

private val NIGHT = Skin(null, Color.White, Color.Black, null, Color(0xE6FFFFFF), Color(0x38FFFFFF), Color.White, Color(0xA6FFFFFF), null)

private fun skinOf(c: Colors): Skin = when {
    c.style == "haze" -> NIGHT
    c.material -> Skin(c.page, c.accent, c.onAccent, c.tonal, c.accent, c.sunk, c.text, c.soft, null)
    c.dot && !c.dark -> Skin(c.page, c.text, c.page, null, c.text, c.sunk, c.text, c.soft, c.mark)
    c.pop -> Skin(c.page, c.accent, c.onAccent, null, c.text, c.text.copy(alpha = 0.18f), c.text, c.soft, null)
    c.toon -> Skin(Color(0xFF26305A), c.accent, Color.White, null, c.accent, Color(0x33FFFFFF), Color.White, Color(0xFFC9D0EE), null)
    else -> Skin(Color(0xFF0A0A0A), Color(0xFFF2F2EE), Color(0xFF0A0A0A), null, Color(0xE6FFFFFF), Color(0x38FFFFFF), Color.White, Color(0xA6FFFFFF), if (c.dot) c.mark else null)
}
private val LocalSkin = staticCompositionLocalOf { NIGHT }

/** Stays as it was left when the player is closed and opened again. */
private var wordsOpen by mutableStateOf(false)
private val Settle = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

fun clock(ms: Long): String = (ms.coerceAtLeast(0) / 1000).let { "${it / 60}:${(it % 60).toString().padStart(2, '0')}" }

/** The Classic player of ZYX Lab (src/screens/NowPlayingScreen.tsx, upright). */
@Composable
fun ClassicPlayer() {
    val c = LocalColors.current
    // the words are written for a dark player: over a light one they take its ink
    CompositionLocalProvider(LocalSkin provides remember(c) { skinOf(c) }) { Classic() }
}

@Composable
private fun Classic() {
    val k = LocalSkin.current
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
        if (k.flat != null) drawRect(k.flat) else if (haze != null) drawCover(haze, Rect(0f, 0f, size.width, size.height)) else drawRect(Now.tone)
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
                            Words(song.title, 24.sp, color = k.ink, weight = FontWeight.ExtraBold)
                            Words(song.artist, 18.sp, color = k.soft, weight = FontWeight.Medium)
                        }
                        Save(song, !wordsOpen)
                        More(song, !wordsOpen)
                    }
                }
                if (wordsSeen) Column(Modifier.fillMaxSize().graphicsLayer { alpha = words.value }.padding(horizontal = 24.dp).statusBarsPadding().padding(top = 34.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                        Cover(song.thumb, 52.dp, 8.dp)
                        Column(Modifier.weight(1f)) {
                            Words(song.title, 17.sp, color = k.ink, weight = FontWeight.Bold)
                            Words(song.artist, 14.sp, color = k.soft, weight = FontWeight.Medium)
                        }
                        Save(song, wordsOpen)
                        More(song, wordsOpen)
                    }
                    LyricsPanel(song, Modifier.weight(1f).fillMaxWidth(), LocalSkin.current.ink)
                }
                Box(
                    Modifier.align(Alignment.TopCenter).statusBarsPadding().tap(say("Đóng trình phát", "Close the player")) { scope.launch { Sheet.close() } }.padding(horizontal = 24.dp, vertical = 12.dp)
                ) { Spacer(Modifier.size(40.dp, 5.dp).background(k.soft, CircleShape)) }
            }

            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).navigationBarsPadding().padding(bottom = 8.dp)) {
                Spacer(Modifier.height(20.dp))
                Time(k.fill, k.track, k.soft, dots = k.dots)
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Side({ Now.toggleShuffle() }, say("Trộn bài", "Shuffle")) { Icon(Glyphs.shuffle, 26.dp, if (Now.shuffle) k.on else k.ink) }
                    Side({ Now.previous() }, say("Bài trước", "Previous"), 52) { SkipIcon(true, 31.dp, k.ink) }
                    val face = if (k.block != null) k.onKey else k.ink
                    Box(Modifier.size(if (k.block != null) 99.dp else 66.dp, 66.dp).tap(if (Now.playing) say("Tạm dừng", "Pause") else say("Phát", "Play"), 0.88f) { Now.toggle() }.then(if (k.block != null) Modifier.background(k.key, RoundedCornerShape(24.dp)) else Modifier), Alignment.Center) {
                        if (Now.loading) Waiting(34.dp, face) else PlayPauseIcon(Now.playing, if (k.block != null) 32.dp else 38.dp, face)
                    }
                    Side({ Now.next() }, say("Bài sau", "Next"), 52) { SkipIcon(false, 31.dp, k.ink) }
                    Side({ Now.turnRepeat() }, say("Lặp lại", "Repeat")) {
                        val on = Now.repeat != Repeat.Off
                        Icon(Glyphs.repeat, 24.dp, if (on) k.on else k.ink)
                        if (Now.repeat == Repeat.One) Words("1", 9.sp, color = k.on, weight = FontWeight.Black)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Loudness(k.fill, k.track, k.soft)
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Spacer(Modifier.width(40.dp))
                    Box(Modifier.size(52.dp, 44.dp), Alignment.Center) { Box(Modifier.size(44.dp).tap(say("Lời bài hát", "Lyrics"), 0.88f) { wordsOpen = !wordsOpen }, Alignment.Center) { Icon(Glyphs.lyrics, 24.dp, if (wordsOpen) k.on else k.soft) } }
                    Box(Modifier.size(66.dp, 44.dp), Alignment.Center) { Box(Modifier.size(44.dp).tap(say("Chế độ âm thanh", "Audio mode"), 0.88f) { openSound() }, Alignment.Center) { Icon(Glyphs.headphones, 24.dp, if (Fx.on) k.on else k.soft) } }
                    Box(Modifier.size(52.dp, 44.dp), Alignment.Center) { Box(Modifier.size(44.dp).tap(say("Hàng đợi", "Queue"), 0.88f) { queueOpen = true }, Alignment.Center) { Icon(Glyphs.queue, 24.dp, k.soft) } }
                    Box(Modifier.size(40.dp, 44.dp), Alignment.Center) { if (Fx.sleepAt > 0 || Fx.sleepAtEnd) Icon(Glyphs.moon, 18.dp, k.on) }
                }
            }
        }
        QueuePanel(queueOpen) { queueOpen = false }
    }
}

@Composable
private fun Save(song: Song, live: Boolean) {
    val k = LocalSkin.current
    val on = Library.likes(song)
    Box(Modifier.size(44.dp).tap(if (on) say("Bỏ thích", "Unlike") else say("Thích", "Like"), 0.8f, live) { Library.toggleLike(song) }, Alignment.Center) { Icon(if (on) Glyphs.saved else Glyphs.save, 29.dp, if (on) k.on else k.ink) }
}

@Composable
private fun More(song: Song, live: Boolean) {
    val k = LocalSkin.current
    Box(Modifier.size(40.dp, 44.dp).tap(say("Thêm về bài này", "More about this song"), 0.88f, live) { openSongMenu(song) }, Alignment.Center) { Icon(Glyphs.dots, 24.dp, k.ink) }
}

@Composable
private fun Side(onTap: () -> Unit, label: String, width: Int = 40, content: @Composable () -> Unit) {
    val block = LocalSkin.current.block
    Box(Modifier.size(width.dp, if (block != null) 52.dp else 48.dp).tap(label, 0.88f, onClick = onTap).then(if (block != null) Modifier.background(block, RoundedCornerShape(16.dp)) else Modifier), Alignment.Center) { content() }
}

/** The time bar. Its clock runs only while the player is on the screen; each tick redraws the bar, each second the two texts. */
@Composable
fun Time(ink: Color = Color(0xE6FFFFFF), track: Color = Color(0x38FFFFFF), soft: Color = Color(0x8CFFFFFF), whole: Boolean = false, dots: Color? = null) {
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
            fill = ink, track = track, dots = dots,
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
fun Loudness(ink: Color = Color(0xE6FFFFFF), track: Color = Color(0x38FFFFFF), soft: Color = Color(0xA6FFFFFF), knob: Boolean = false) {
    var level by remember { mutableFloatStateOf(Now.volume) }
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
        Icon(Glyphs.quiet, 18.dp, soft)
        Slide(say("Âm lượng", "Volume"), { level }, { level = it; Now.volume = it }, { level = it; Now.volume = it }, Modifier.weight(1f), ink, track, if (knob) 4.dp else 6.dp, knob)
        Icon(Glyphs.loud, 18.dp, soft)
    }
}

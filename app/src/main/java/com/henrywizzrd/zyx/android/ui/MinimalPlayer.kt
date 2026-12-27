package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Repeat
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/** Black, white and one grey. */
class Plain(val page: Color, val ink: Color, val soft: Color, val tile: Color, val track: Color, val off: Color)

private val PlainLight = Plain(Color.White, Color(0xFF111111), Color(0xFF6B6B6B), Color(0xFFD2D2D2), Color(0xFFDEDEDE), Color(0xFF8C8C8C))
private val PlainDark = Plain(Color.Black, Color.White, Color(0xFFA6A6A6), Color(0xFF3A3A3A), Color(0xFF333333), Color(0xFF7E7E7E))
fun plain(dark: Boolean) = if (dark) PlainDark else PlainLight

/** Black and white with a little more contrast than a flat grey; [v] 0 leaves the colours as they are. */
fun grey(v: Float): ColorFilter {
    fun mix(own: Float, all: Float) = own + (all * 1.16f - own) * v
    val lift = -12.75f * v
    val r = 0.2126f
    val g = 0.7152f
    val b = 0.0722f
    return ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                mix(1f, r), mix(0f, g), mix(0f, b), 0f, lift,
                mix(0f, r), mix(1f, g), mix(0f, b), 0f, lift,
                mix(0f, r), mix(0f, g), mix(1f, b), 0f, lift,
                0f, 0f, 0f, 1f, 0f,
            )
        )
    )
}

private val Grey = grey(1f)
private val Move = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
private const val SIDE = 45f // the cover, the time and the volume share these margins
private const val SMALL = 76f // the cover in the corner
private const val CORNER = 26f

/**
 * The Minimal player of ZYX Lab (src/screens/MinimalPlayer.tsx, upright). For the lyrics the cover shrinks into the top
 * left corner with the names beside it and the words take the middle. One value does it all: lp, 0 = player, 1 = lyrics.
 */
@Composable
fun MinimalPlayer() = BoxWithConstraints(Modifier.fillMaxSize()) {
    val song = Now.song ?: return@BoxWithConstraints
    val pal = plain(LocalColors.current.dark)
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val shown by remember { derivedStateOf { Sheet.p.value > 0f } }
    val found = rememberLyrics(song, Sheet.up)
    var full by remember { mutableStateOf(false) }
    var queueOpen by remember { mutableStateOf(false) }
    val lp = remember { Animatable(0f) }
    val wordsSeen by remember { derivedStateOf { lp.value > 0f } }
    fun open(on: Boolean) {
        full = on
        scope.launch { lp.animateTo(if (on) 1f else 0f, tween(520, easing = Move)) }
    }

    // the next song has no lyrics: back to the cover. The player was closed: the cover is back when it opens again
    val none = found.ready && found.words == null
    LaunchedEffect(none) { if (none && full) open(false) }
    LaunchedEffect(Sheet.up, shown) {
        if (Sheet.up) return@LaunchedEffect
        queueOpen = false
        if (!shown) {
            full = false
            lp.snapTo(0f)
        }
    }

    // ---- everything under the cover is placed from the bottom, the cover takes what is left above it
    val w = maxWidth.value
    val h = maxHeight.value
    val head = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    val foot = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value
    val k = ((h - head - foot) / 760f).coerceIn(0.84f, 1.1f)
    val play = 76f * k
    val headTop = head + 4
    val iconsTop = h - max(foot + 6, 14f) - 48
    val volTop = iconsTop - 12 * k - 32
    val rowTop = volTop - 14 * k - play
    val timeTop = rowTop - 14 * k - 48
    val ruler = rememberTextMeasurer(2)
    val long = remember(song.title, w) { ruler.measure(song.title, TextStyle(fontSize = 25.sp, fontWeight = FontWeight.SemiBold), softWrap = false, maxLines = 1).size.width > with(density) { (w - 56).dp.toPx() } }
    val nameTop = timeTop - 16 * k - (if (long) 50 else 32) - 24
    val roomTop = headTop + 52
    val room = nameTop - 18 * k - roomTop
    val side = min(w - SIDE * 2, room)
    val coverX = (w - side) / 2
    val coverY = roomTop + (room - side) / 2
    val wordsTop = roomTop + SMALL + 16

    // where the flying cover of the opening player lands
    SideEffect {
        val u = density.density
        val big = Rect(Offset(coverX * u, coverY * u), Size(side * u, side * u))
        val small = Rect(Offset(CORNER * u, roomTop * u), Size(SMALL * u, SMALL * u))
        Sheet.landing = { lerp(big, small, lp.value) to (side * 0.147f + (16f - side * 0.147f) * lp.value) * u }
    }

    Row(Modifier.offset(14.dp, headTop.dp).padding(end = 28.dp).fillMaxWidth(), Arrangement.SpaceBetween) {
        Press(say("Đóng trình phát", "Close the player"), { scope.launch { Sheet.close() } }) { Icon(Glyphs.down, 25.dp, pal.ink) }
        Press(say("Thêm về bài này", "More about this song"), { openSongMenu(song) }) { Icon(Glyphs.dots, 24.dp, pal.ink) }
    }

    Box(
        Modifier.offset(coverX.dp, coverY.dp).size(side.dp).graphicsLayer {
            val v = lp.value
            val s = 1f + (SMALL / side - 1f) * v
            scaleX = s
            scaleY = s
            translationX = (CORNER + SMALL / 2 - (coverX + side / 2)).dp.toPx() * v
            translationY = (roomTop + SMALL / 2 - (coverY + side / 2)).dp.toPx() * v
            shape = RoundedCornerShape((side * 0.147f + (16f * side / SMALL - side * 0.147f) * v).dp)
            clip = true
        }.drawBehind {
            drawRect(pal.tile)
            Now.cover?.let { drawCover(it, Rect(0f, 0f, size.width, size.height), tint = Grey) }
        }.then(if (full) Modifier.tap(say("Trở lại ảnh bìa", "Back to the cover"), 1f) { open(false) } else Modifier)
    )

    Column(Modifier.offset(y = nameTop.dp).padding(horizontal = 28.dp).fillMaxWidth().graphicsLayer { alpha = 1f - (lp.value / 0.35f).coerceIn(0f, 1f) }) {
        Words(song.title, if (long) 19.sp else 25.sp, Modifier.fillMaxWidth(), color = pal.ink, weight = FontWeight.SemiBold, lines = if (long) 2 else 1, align = TextAlign.Center)
        Words(song.artist, 16.sp, Modifier.fillMaxWidth(), color = pal.soft, align = TextAlign.Center)
    }

    if (wordsSeen) {
        // the names ride in beside the cover once it is small enough, so the two never cross
        Column(
            Modifier.offset((CORNER + SMALL + 14).dp, roomTop.dp).size((w - CORNER - SMALL - 14 - 24).dp, SMALL.dp).graphicsLayer {
                alpha = ((lp.value - 0.7f) / 0.3f).coerceIn(0f, 1f)
                translationX = 24.dp.toPx() * (1f - lp.value)
            }.then(if (full) Modifier else Modifier.clearAndSetSemantics {}),
            Arrangement.Center,
        ) {
            Words(song.title, 19.sp, color = pal.ink, weight = FontWeight.SemiBold, lines = 2)
            Words(song.artist, 15.sp, Modifier.padding(top = 2.dp), color = pal.soft)
        }
        LyricsBody(
            found,
            Modifier.offset(28.dp, wordsTop.dp).size((w - 52).dp, (timeTop - 12 - wordsTop).dp).graphicsLayer {
                alpha = ((lp.value - 0.4f) / 0.55f).coerceIn(0f, 1f)
                translationY = 26.dp.toPx() * (1f - lp.value)
            },
            pal.ink, 26.sp, 0.5f, 0.1f,
        )
    }

    Box(Modifier.offset(y = timeTop.dp).padding(horizontal = SIDE.dp)) { Time(pal.ink, pal.track, pal.soft, whole = true) }
    Row(Modifier.offset(y = rowTop.dp).padding(horizontal = (SIDE - 12).dp).fillMaxWidth().height(play.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Press(say("Trộn bài", "Shuffle"), { Now.toggleShuffle() }) { Icon(Glyphs.shuffle, 25.dp, if (Now.shuffle) pal.ink else pal.off) }
        Press(say("Bài trước", "Previous"), { Now.previous() }) { SkipIcon(true, 29.dp, pal.ink) }
        Box(Modifier.size(play.dp).tap(if (Now.playing) say("Tạm dừng", "Pause") else say("Phát", "Play")) { Now.toggle() }.background(pal.tile, RoundedCornerShape((play * 0.32f).dp)), Alignment.Center) {
            if (Now.loading) Waiting(28.dp, pal.ink) else PlayPauseIcon(Now.playing, 28.dp, pal.ink)
        }
        Press(say("Bài sau", "Next"), { Now.next() }) { SkipIcon(false, 29.dp, pal.ink) }
        Press(say("Lặp lại", "Repeat"), { Now.turnRepeat() }) {
            Icon(Glyphs.repeat, 24.dp, if (Now.repeat != Repeat.Off) pal.ink else pal.off)
            if (Now.repeat == Repeat.One) Words("1", 9.sp, color = pal.ink, weight = FontWeight.Black)
        }
    }
    Box(Modifier.offset(y = volTop.dp).padding(horizontal = SIDE.dp)) { Loudness(pal.ink, pal.track, pal.ink, knob = true) }
    Row(Modifier.offset(y = iconsTop.dp).padding(horizontal = (SIDE - 12).dp).fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Press(if (full) say("Trở lại ảnh bìa", "Back to the cover") else say("Lời bài hát", "Lyrics"), { if (!none) open(!full) }) { Icon(Glyphs.lyrics, 24.dp, if (none) pal.track else if (full) pal.ink else pal.soft) }
        val liked = Library.likes(song)
        Press(if (liked) say("Bỏ thích", "Unlike") else say("Thích", "Like"), { Library.toggleLike(song) }) { Icon(if (liked) Glyphs.heartFull else Glyphs.heart, 25.dp, pal.ink) }
        Press(say("Chế độ âm thanh", "Audio mode"), { openSound() }) {
            Icon(Glyphs.headphones, 24.dp, pal.ink)
            if (Fx.on || Fx.sleepAt > 0 || Fx.sleepAtEnd) Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp).size(4.dp).background(pal.ink, CircleShape))
        }
        Press(say("Hàng đợi", "Queue"), { queueOpen = true }) { Icon(Glyphs.queue, 24.dp, pal.ink) }
    }
    QueuePanel(queueOpen) { queueOpen = false }
}

@Composable
private fun Press(label: String, onTap: () -> Unit, content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) =
    Box(Modifier.size(48.dp).tap(label, 0.88f, onClick = onTap), Alignment.Center, content = content)

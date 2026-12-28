package com.henrywizzrd.zyx.android.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Repeat
import kotlinx.coroutines.launch
import kotlin.math.min

/** The looks that may be turned on their side, as in ZYX Lab (src/player/looks.ts). With any other the player stays upright. */
private val TURNS = setOf("classic", "vinyl", "frame", "minimal", "code")

/** While such a player is fully open the phone may turn it; everywhere else ZYX stays upright. Sideways the phone's own bars go. */
@Composable
fun TurnWatch() {
    val activity = LocalContext.current as? Activity ?: return
    val view = LocalView.current
    val may = Sheet.up && Kept.look in TURNS && !PlayerPick.open
    DisposableEffect(may) {
        activity.requestedOrientation = if (may) ActivityInfo.SCREEN_ORIENTATION_FULL_USER else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        onDispose { }
    }
    val lying = androidx.compose.ui.platform.LocalConfiguration.current.let { it.screenWidthDp > it.screenHeightDp }
    LaunchedEffect(lying) {
        WindowCompat.getInsetsController(activity.window, view).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (lying) hide(WindowInsetsCompat.Type.systemBars()) else show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

/** The player on its side: the cover at the left, or a turning record; the words and every button at the right. It wears the chosen look's colours. */
@Composable
fun SidePlayer(look: String) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val song = Now.song ?: return@BoxWithConstraints
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val plain = look == "minimal"
    val ink = if (plain) (if (c.dark) Color.White else Color(0xFF111111)) else Color.White
    val soft = ink.copy(alpha = 0.64f)
    val back = if (plain) (if (c.dark) Color.Black else Color.White) else if (look == "code") Color(0xFF0B0C10) else Color.Transparent
    val accent = if (plain) ink else if (look == "code") Mint.mint else Now.shades.accent
    val onAccent = if (plain) (if (c.dark) Color.Black else Color.White) else if (look == "code") Color(0xFF0B0C10) else Now.shades.ink
    val round = look == "vinyl"
    val found = rememberLyrics(song, Sheet.up)
    var queue by remember { mutableStateOf(false) }
    LaunchedEffect(Sheet.up) { if (!Sheet.up) queue = false }
    val turn = remember { mutableFloatStateOf(0f) }
    if (round) LaunchedEffect(Sheet.up, Now.playing) { var last = 0L; while (Sheet.up && Now.playing) withFrameNanos { n -> if (last != 0L) turn.floatValue = (turn.floatValue + 18 * min(0.05f, (n - last) / 1e9f)) % 360; last = n } }
    var spot by remember { mutableStateOf(Rect.Zero) }
    val side = min(maxHeight.value * 0.78f, maxWidth.value * 0.4f).dp
    val corner = if (round) side / 2 else if (plain) 6.dp else if (look == "code") 10.dp else 28.dp
    val px = androidx.compose.ui.platform.LocalDensity.current.density
    SideEffect { Sheet.landing = { spot to corner.value * px } }

    Box(Modifier.fillMaxSize().drawBehind {
        if (back != Color.Transparent) return@drawBehind drawRect(back)
        drawRect(Brush.linearGradient(listOf(Now.shades.top, Now.shades.deep, Now.shades.end), Offset.Zero, Offset(size.width, size.height)))
        drawRect(Brush.radialGradient(listOf(Now.shades.side, Now.shades.side.copy(alpha = 0f)), Offset(size.width, size.height * 0.2f), size.width * 0.6f))
    }.windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.navigationBars)).padding(horizontal = 24.dp, vertical = 14.dp)) {
        Row(Modifier.fillMaxSize(), Arrangement.spacedBy(34.dp), Alignment.CenterVertically) {
            Box(Modifier.size(side).onGloballyPositioned { if (Sheet.p.value == 1f || spot == Rect.Zero) spot = it.boundsInRoot() }.graphicsLayer { if (round) rotationZ = turn.floatValue }.clip(if (round) CircleShape else RoundedCornerShape(corner)).drawBehind {
                drawRect(Color(0xFF26272D))
                Now.cover?.let { if (round) drawCover(it, Rect(0f, 0f, size.width, size.height)) else drawCover(it, Rect(0f, 0f, size.width, size.height), 1f, c.picture.takeIf { plain }) }
                if (round) { drawCircle(Color(0xFF0B0B0C), size.width / 2 - 13 * density / 2, style = androidx.compose.ui.graphics.drawscope.Stroke(13 * density)); drawCircle(Color(0xFF6D6862), 9 * density); drawCircle(Color(0xFF050505), 4 * density) }
            })
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Words(song.title, 22.sp, color = ink, weight = FontWeight.Bold)
                        Words(song.artist, 15.sp, color = soft, weight = FontWeight.Medium)
                    }
                    val liked = Library.likes(song)
                    Small(if (liked) say("Bỏ thích", "Unlike") else say("Thích", "Like"), { Library.toggleLike(song) }) { Icon(if (liked) Glyphs.heartFull else Glyphs.heart, 24.dp, ink) }
                    Small(say("Thêm về bài này", "More about this song"), { openSongMenu(song) }) { Icon(Glyphs.dots, 22.dp, ink) }
                    Small(say("Đóng trình phát", "Close the player"), { scope.launch { Sheet.close() } }) { Icon(Glyphs.down, 24.dp, ink) }
                }
                LyricsBody(found, Modifier.weight(1f).fillMaxWidth(), ink, 21.sp, 0.42f, 0.16f)
                Time(ink, ink.copy(alpha = 0.2f), soft)
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Small(say("Trộn bài", "Shuffle"), { Now.toggleShuffle() }) { Icon(Glyphs.shuffle, 21.dp, if (Now.shuffle) accent else soft) }
                    Small(say("Bài trước", "Previous"), { Now.previous() }) { SkipIcon(true, 27.dp, ink) }
                    Box(Modifier.size(56.dp).tap(if (Now.playing) say("Tạm dừng", "Pause") else say("Phát", "Play")) { Now.toggle() }.background(accent, if (look == "code") RoundedCornerShape(14.dp) else CircleShape), Alignment.Center) { if (Now.loading) Waiting(24.dp, onAccent) else PlayPauseIcon(Now.playing, 26.dp, onAccent) }
                    Small(say("Bài sau", "Next"), { Now.next() }) { SkipIcon(false, 27.dp, ink) }
                    Small(say("Lặp lại", "Repeat"), { Now.turnRepeat() }) { val i = if (Now.repeat != Repeat.Off) accent else soft; Icon(Glyphs.repeat, 21.dp, i); if (Now.repeat == Repeat.One) Words("1", 8.sp, color = i, weight = FontWeight.Black) }
                    Small(say("Chế độ âm thanh", "Audio mode"), { openSound() }) { Icon(Glyphs.headphones, 22.dp, if (Fx.on) accent else soft) }
                    Small(say("Hàng đợi", "Queue"), { queue = true }) { Icon(Glyphs.queue, 22.dp, soft) }
                }
            }
        }
    }
    QueuePanel(queue) { queue = false }
    Spacer(Modifier)
}

@Composable
private fun Small(name: String, onTap: () -> Unit, sign: @Composable () -> Unit) = Box(Modifier.size(44.dp).tap(name, 0.9f, onClick = onTap), Alignment.Center) { sign() }

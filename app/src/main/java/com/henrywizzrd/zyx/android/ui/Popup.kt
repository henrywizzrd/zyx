package com.henrywizzrd.zyx.android.ui

import coil3.request.ImageRequest
import coil3.compose.AsyncImage
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.play.Downloads
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.launch

fun Context.toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()

/** One popup at a time, over everything. Opened from the player it is dark, like the player. */
object Popup {
    internal var body by mutableStateOf<(@Composable (close: () -> Unit) -> Unit)?>(null)
        private set

    /** A picture fills the top of the sheet, the grip lies on it. */
    internal var picture by mutableStateOf(false)
        private set

    fun open(withPicture: Boolean = false, content: @Composable (close: () -> Unit) -> Unit) {
        picture = withPicture
        body = content
    }

    /** Only the popup that asked is taken away: another may have been opened while it slid out. */
    internal fun clear(which: Any) {
        if (body === which) body = null
    }
}

@Composable
fun PopupHost() {
    val body = Popup.body ?: return
    val scope = rememberCoroutineScope()
    val down = remember(body) { Animatable(1f) } // 1 = below the screen, 0 = open
    val dark = remember(body) { Sheet.up }
    val c = if (dark) Dark else LocalColors.current
    LaunchedEffect(body) { down.animateTo(0f, spring(0.95f, 380f)) }
    val close: () -> Unit = {
        scope.launch {
            down.animateTo(1f, spring(1f, 520f))
            Popup.clear(body)
        }
    }
    BackHandler { close() }
    CompositionLocalProvider(LocalColors provides c) {
        Box(Modifier.fillMaxSize(), Alignment.BottomCenter) {
            Spacer(Modifier.fillMaxSize().graphicsLayer { alpha = 0.45f * (1f - down.value).coerceIn(0f, 1f) }.background(Color.Black).pointerInput(body) { detectTapGestures { close() } })
            Box(
                Modifier.padding(8.dp).fillMaxWidth().imePadding()
                    .graphicsLayer { translationY = down.value * (size.height + 120.dp.toPx()) }
                    .clip(RoundedCornerShape(if (Popup.picture) 46.dp else 40.dp)).background(if (c.dark) SHEET else c.card)
                    .pointerInput(body) {
                        val speed = VelocityTracker()
                        detectVerticalDragGestures(
                            onDragStart = { speed.resetTracking() },
                            onDragEnd = { if (speed.calculateVelocity().y > 600.dp.toPx() || down.value > 0.3f) close() else scope.launch { down.animateTo(0f, spring(0.95f, 380f)) } },
                        ) { change, dy ->
                            speed.addPointerInputChange(change)
                            change.consume()
                            scope.launch { down.snapTo((down.value + dy / size.height).coerceIn(0f, 1f)) }
                        }
                    }
                    .navigationBarsPadding()
            ) {
                Column(Modifier.padding(top = if (Popup.picture) 0.dp else 24.dp)) { body(close) }
                Spacer(Modifier.align(Alignment.TopCenter).padding(top = 9.dp).size(38.dp, 5.dp).background(if (Popup.picture) Color(0x99FFFFFF) else c.soft.copy(alpha = 0.4f), CircleShape))
            }
        }
    }
}

private val SHEET = Color(0xFF1B1C20)

/** The name of a popup, in the middle. */
@Composable
fun Title(text: String) = Words(text, 20.sp, Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 6.dp, bottom = 10.dp), weight = FontWeight.SemiBold, lines = 2, align = TextAlign.Center)

/** What can be done with a song: the three dots in the player, or holding a song in a list (ZYX Lab, src/components/ActionSheet.tsx). */
fun openSongMenu(song: Song, onRemove: (() -> Unit)? = null) = Popup.open(song.thumb != null) { close ->
    val c = LocalColors.current
    val context = LocalContext.current
    val sheet = if (c.dark) SHEET else c.card
    var next by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf(false) }
    Column(Modifier.padding(bottom = 14.dp)) {
        if (song.thumb != null) Box(Modifier.fillMaxWidth().height(190.dp)) {
            AsyncImage(remember(song.thumb) { ImageRequest.Builder(context).data(Downloads.picture(song.thumb, 544)).build() }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0.38f to sheet.copy(alpha = 0f), 0.76f to sheet.copy(alpha = 0.74f), 1f to sheet)))
        }
        // the words lie on the foot of the picture
        Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp).then(if (song.thumb != null) Modifier.layout { m, k -> m.measure(k).let { p -> val up = 18.dp.roundToPx(); layout(p.width, p.height - up) { p.place(0, -up) } } } else Modifier), horizontalAlignment = Alignment.CenterHorizontally) {
            Words(song.title, 20.sp, weight = FontWeight.SemiBold, lines = 2, align = TextAlign.Center)
            Words(song.artist, 15.sp, Modifier.padding(top = 4.dp), color = c.soft, align = TextAlign.Center)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(top = 24.dp, bottom = 16.dp)) {
            val liked = Library.likes(song)
            val part = Downloads.part(song.id)
            val has = Downloads.has(song.id)
            Quick(Glyphs.next, if (next) say("Sẽ phát tiếp", "Up next") else say("Phát tiếp theo", "Play next"), next) { if (!next) { next = true; Now.playNext(song) } }
            Quick(Glyphs.list, if (last) say("Đã vào hàng đợi", "In the queue") else say("Thêm vào hàng đợi", "Add to queue"), last) { if (!last) { last = true; Now.addLast(song) } }
            Quick(if (liked) Glyphs.heartFull else Glyphs.heart, if (liked) say("Đã thích", "Liked") else say("Thích", "Like"), liked) { Library.toggleLike(song) }
            Quick(if (has) Glyphs.inFull else Glyphs.into, if (has) say("Đã tải", "Downloaded") else if (part != null) say("Đang tải", "Downloading") else say("Tải về", "Download"), has, part != null) {
                when {
                    has -> Downloads.remove(listOf(song.id))
                    part != null -> Downloads.stop(listOf(song.id))
                    Net.online -> Downloads.add(listOf(song))
                    else -> context.toast(say("Đang mất mạng, chưa tải được", "You're offline, can't download now"))
                }
            }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Act(say("Thêm vào playlist", "Add to playlist")) { openAddTo(listOf(song)) }
            if (song.artist.isNotBlank()) Act(say("Xem nghệ sĩ", "Go to artist"), value = song.artist.substringBefore(',')) { openArtist(context.applicationContext, song.artist); close() }
            Act(say("Chia sẻ", "Share")) { context.shareText("${song.title} - ${song.artist}\nhttps://music.youtube.com/watch?v=${song.id}"); close() }
            if (onRemove != null) Act(say("Xoá khỏi playlist", "Remove from playlist"), if (c.dark) Color(0xFFFF7A74) else Color(0xFFC62F38)) { onRemove(); close() }
        }
    }
}

/** One of the four things done most: it stays open and says what it did. */
@Composable
private fun RowScope.Quick(glyph: Glyph, label: String, on: Boolean, busy: Boolean = false, onTap: () -> Unit) {
    val c = LocalColors.current
    val ink = if (on) c.accent else c.text
    Column(Modifier.weight(1f).tap(label, onClick = onTap).padding(horizontal = 2.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        Box(Modifier.height(28.dp), Alignment.Center) { if (busy) Waiting(22.dp, ink) else Icon(glyph, 26.dp, ink) }
        Words(label, 12.sp, color = ink, weight = if (on) FontWeight.SemiBold else FontWeight.Medium, lines = 2, align = TextAlign.Center)
    }
}

@Composable
fun Act(label: String, color: Color = LocalColors.current.text, value: String = "", onTap: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(50.dp).tap(null, 0.98f, onClick = onTap).padding(horizontal = 10.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Words(label, 16.sp, color = color, weight = FontWeight.Medium)
        if (value.isNotEmpty()) Words(value, 15.sp, Modifier.weight(1f), color = LocalColors.current.soft, align = TextAlign.End)
    }
}

package com.henrywizzrd.zyx.android.ui

import android.content.Context
import android.content.Intent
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

    fun open(content: @Composable (close: () -> Unit) -> Unit) {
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
            Column(
                Modifier.padding(8.dp).fillMaxWidth().imePadding()
                    .graphicsLayer { translationY = down.value * (size.height + 120.dp.toPx()) }
                    .clip(RoundedCornerShape(32.dp)).background(if (c.dark) Color(0xFF1E1F23) else c.card)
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
                Spacer(Modifier.padding(top = 8.dp, bottom = 12.dp).size(44.dp, 5.dp).background(c.soft.copy(alpha = 0.4f), CircleShape).align(Alignment.CenterHorizontally))
                body(close)
            }
        }
    }
}

/** What can be done with a song: the three dots in the player, or holding a song in a list. */
fun openSongMenu(song: Song, onRemove: (() -> Unit)? = null) = Popup.open { close ->
    val c = LocalColors.current
    val context = LocalContext.current
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 14.dp)) {
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Cover(song.thumb, 54.dp, 13.dp)
            Column(Modifier.weight(1f)) {
                Words(song.title, 16.sp, weight = FontWeight.Bold)
                Words(song.artist, 13.5.sp, color = c.soft)
            }
        }
        val liked = Library.likes(song)
        Act(if (liked) Glyphs.saved else Glyphs.save, if (liked) say("Bỏ thích", "Unlike") else say("Thích", "Like")) { Library.toggleLike(song); close() }
        Act(Glyphs.next, say("Phát tiếp theo", "Play next")) { Now.playNext(song); context.toast(say("Sẽ phát ngay sau bài này", "Plays after this song")); close() }
        Act(Glyphs.queue, say("Thêm vào hàng đợi", "Add to queue")) { Now.addLast(song); context.toast(say("Đã thêm vào hàng đợi", "Added to the queue")); close() }
        Act(Glyphs.plus, say("Thêm vào playlist", "Add to playlist")) { openAddTo(listOf(song)) }
        val part = Downloads.part(song.id)
        when {
            Downloads.has(song.id) -> Act(Glyphs.inFull, say("Đã tải về (bấm để xoá)", "Downloaded (tap to remove)")) { Downloads.remove(listOf(song.id)); close() }
            part != null -> Act(Glyphs.close, say("Dừng tải", "Stop downloading")) { Downloads.stop(listOf(song.id)); close() }
            else -> Act(Glyphs.into, say("Tải về", "Download")) {
                if (Net.online) Downloads.add(listOf(song)) else context.toast(say("Đang mất mạng, chưa tải được", "You're offline, can't download now"))
                close()
            }
        }
        if (onRemove != null) Act(Glyphs.minus, say("Xoá khỏi playlist", "Remove from playlist")) { onRemove(); close() }
        if (song.artist.isNotBlank()) Act(Glyphs.person, say("Tới trang nghệ sĩ", "Go to artist")) { openArtist(context.applicationContext, song.artist); close() }
        Act(Glyphs.share, say("Chia sẻ", "Share")) {
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "${song.title} · ${song.artist}\nhttps://music.youtube.com/watch?v=${song.id}")
            context.startActivity(Intent.createChooser(send, null))
            close()
        }
    }
}

@Composable
fun Act(glyph: Glyph, label: String, color: Color = LocalColors.current.text, onTap: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(52.dp).tap(null, 0.98f, onClick = onTap), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Icon(glyph, 23.dp, color)
        Words(label, 16.sp, color = color, weight = FontWeight.Medium)
    }
}

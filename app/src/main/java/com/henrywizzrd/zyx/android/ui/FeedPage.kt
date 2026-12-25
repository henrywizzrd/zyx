package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.Attached
import com.henrywizzrd.zyx.android.link.Author
import com.henrywizzrd.zyx.android.link.Comment
import com.henrywizzrd.zyx.android.link.Feed
import com.henrywizzrd.zyx.android.link.Post
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException

/** The posts, kept while the app runs. */
object Posts {
    var list by mutableStateOf<List<Post>?>(null); private set
    var failed by mutableStateOf(false); private set
    private var busy = false
    private var ended = false

    suspend fun load(fresh: Boolean) {
        if (busy || (!fresh && ended)) return
        busy = true
        failed = false
        try {
            val have = if (fresh) emptyList() else list.orEmpty()
            val more = Feed.posts(have.minOfOrNull { it.itemAt })
            ended = more.size < Feed.PAGE
            val seen = have.mapTo(HashSet()) { it.key }
            list = have + more.filter { seen.add(it.key) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            failed = list == null
            AppLog.add("feed", "posts failed: ${e.message?.take(200)} · ui/FeedPage.kt")
        } finally {
            busy = false
        }
    }
}

/** The rows of the Feed, for the list of Home. */
fun LazyListScope.feed(posts: List<Post>?, failed: Boolean, onAgain: () -> Unit) {
    if (failed) {
        item("failed") { Note(say("Không tải được. Kiểm tra mạng rồi thử lại", "Couldn't load this. Check your connection and try again"), onAgain) }
        return
    }
    if (posts == null) {
        items(4, key = { "w$it" }) { Spacer(Modifier.padding(bottom = 14.dp).fillMaxWidth().height(170.dp).background(LocalColors.current.wait, RoundedCornerShape(18.dp))) }
        return
    }
    if (posts.isEmpty()) item("none") { Note(say("Chưa có bài đăng nào", "No posts yet")) }
    items(posts, key = { it.key }, contentType = { "post" }) { PostCard(it) }
    item("end") { LaunchedEffect(posts.size) { Posts.load(false) } }
}

/** A post is a ticket: the body, a dashed line with a notch at each end, and a stub (src/components/TicketPost.tsx). */
@Composable
private fun PostCard(post: Post) {
    val c = LocalColors.current
    val context = LocalContext.current
    val signIn = { context.toast(say("Bản này chưa có đăng nhập nên chỉ xem được", "No sign-in in this build yet, so posts are read only")) }
    val open = { post.attached?.let { openAttached(it) { t -> context.toast(t) } } ?: openComments(post) }
    Column(Modifier.padding(bottom = 14.dp)) {
        if (post.repostedBy != null) Row(Modifier.padding(start = 24.dp, bottom = 6.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
            Icon(Glyphs.repeat, 14.dp, c.soft)
            Words(say("${post.repostedBy} đã đăng lại", "${post.repostedBy} reposted"), 13.sp, color = c.soft, weight = FontWeight.SemiBold)
        }
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).ticket(c.card, c.accent.copy(alpha = if (c.dark) 0.22f else 0.16f), c.line)) {
            Column(Modifier.weight(1f).tap(null, 0.99f) { openComments(post) }.padding(14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Face(post.author, 38.dp)
                    Words(post.author.name, 15.sp, Modifier.weight(1f, false), weight = FontWeight.ExtraBold)
                    if (post.author.tag.isNotEmpty()) Words("#${post.author.tag}", 14.sp, color = c.soft)
                    Words("· ${ago(post.at)}", 13.sp, color = c.soft)
                }
                if (post.text.isNotBlank()) Words(post.text, 15.sp, Modifier.padding(top = 8.dp), lines = 12)
                post.attached?.let { a ->
                    Row(
                        Modifier.padding(top = 10.dp).fillMaxWidth().tap(null, 0.98f) { openAttached(a) { t -> context.toast(t) } }.border(1.dp, c.line, RoundedCornerShape(14.dp)).padding(10.dp),
                        Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
                    ) {
                        if (a.liked && a.thumb == null) Box(Modifier.size(52.dp).background(Color(0xFF5B3CC4), RoundedCornerShape(8.dp)), Alignment.Center) { Icon(Glyphs.heartFull, 22.dp, Color(0xD9FFFFFF)) }
                        else Cover(a.thumb, 52.dp, if (a.kind == "artist") 26.dp else 8.dp)
                        Column(Modifier.weight(1f)) {
                            Words(a.title, 15.sp, color = if (a.song != null && Now.song?.id == a.song.id) c.accent else c.text, weight = FontWeight.Bold)
                            Words(listOf(kindName(a.kind), a.sub).filter { it.isNotBlank() }.joinToString(" • "), 12.sp, color = c.soft)
                        }
                    }
                }
                Row(Modifier.padding(top = 8.dp), Arrangement.spacedBy(18.dp), Alignment.CenterVertically) {
                    Count(Glyphs.heart, post.likes, say("Thích", "Like"), signIn)
                    Count(Glyphs.bubble, post.comments, say("Bình luận", "Comments")) { openComments(post) }
                    Count(Glyphs.repeat, post.reposts, say("Đăng lại", "Repost"), signIn)
                }
            }
            Box(Modifier.width(64.dp).fillMaxHeight(), Alignment.Center) {
                Box(Modifier.size(44.dp).tap(post.attached?.title ?: say("Bình luận", "Comments")) { open() }.background(if (c.dark) Color(0x2EFFFFFF) else Color(0xCCFFFFFF), RoundedCornerShape(13.dp)), Alignment.Center) {
                    if (post.attached?.song != null) PlayPauseIcon(Now.playing && Now.song?.id == post.attached.song.id, 19.dp, c.text) else Icon(if (post.attached != null) Glyphs.library else Glyphs.bubble, 20.dp, c.text)
                }
            }
        }
    }
}

private fun kindName(kind: String) = when (kind) {
    "song" -> say("Bài hát", "Song")
    "album" -> "Album"
    "artist" -> say("Nghệ sĩ", "Artist")
    else -> "Playlist"
}

private fun openAttached(a: Attached, onSay: (String) -> Unit) {
    val song = a.song
    if (song == null) onSay(say("Trang ${kindName(a.kind).lowercase()} sẽ có ở bản sau", "This page comes in a later build"))
    else if (Now.song?.id == song.id) Now.toggle()
    else Now.play(listOf(song), 0)
}

@Composable
private fun Count(glyph: Glyph, n: Int, label: String, onTap: () -> Unit) {
    val c = LocalColors.current
    Row(Modifier.height(44.dp).tap("$label, $n", 0.9f, onClick = onTap), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
        Icon(glyph, 21.dp, c.soft)
        if (n > 0) Words("$n", 13.5.sp, color = c.soft, weight = FontWeight.SemiBold)
    }
}

@Composable
private fun Face(who: Author, size: Dp) {
    if (who.avatar != null) Cover(who.avatar, size, size / 2)
    else Box(Modifier.size(size).clip(CircleShape).background(Color(who.color)), Alignment.Center) { Words(who.name.take(1).uppercase(), 15.sp, color = Color.White, weight = FontWeight.ExtraBold) }
}

/** The outline of the ticket with its two notches, the stub in its own colour, the dashed tear line. */
private fun Modifier.ticket(body: Color, stub: Color, line: Color) = drawWithCache {
    val r = 18.dp.toPx()
    val n = 11.dp.toPx()
    val x = size.width - 64.dp.toPx()
    val w = size.width
    val h = size.height
    val shape = Path().apply {
        moveTo(r, 0f)
        lineTo(x - n, 0f)
        arcTo(Rect(Offset(x, 0f), n), 180f, -180f, false)
        lineTo(w - r, 0f)
        arcTo(Rect(w - 2 * r, 0f, w, 2 * r), -90f, 90f, false)
        lineTo(w, h - r)
        arcTo(Rect(w - 2 * r, h - 2 * r, w, h), 0f, 90f, false)
        lineTo(x + n, h)
        arcTo(Rect(Offset(x, h), n), 0f, -180f, false)
        lineTo(r, h)
        arcTo(Rect(0f, h - 2 * r, 2 * r, h), 90f, 90f, false)
        lineTo(0f, r)
        arcTo(Rect(0f, 0f, 2 * r, 2 * r), 180f, 90f, false)
        close()
    }
    val right = Path().apply { addRect(Rect(x, 0f, w, h)) }
    val side = Path().apply { op(shape, right, androidx.compose.ui.graphics.PathOperation.Intersect) }
    val edge = Stroke(1.dp.toPx())
    val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))
    onDrawBehind {
        drawPath(shape, body)
        drawPath(side, stub)
        drawPath(shape, line, style = edge)
        drawLine(line, Offset(x, n + 5.dp.toPx()), Offset(x, h - n - 5.dp.toPx()), 1.dp.toPx(), pathEffect = dash)
    }
}

private fun openComments(post: Post) = Popup.open {
    val c = LocalColors.current
    var list by remember { mutableStateOf<List<Comment>?>(if (post.comments == 0) emptyList() else null) }
    var failed by remember { mutableStateOf(false) }
    var turn by remember { mutableStateOf(0) }
    LaunchedEffect(turn) {
        if (list != null) return@LaunchedEffect
        failed = false
        try {
            list = Feed.comments(post.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            failed = true
            AppLog.add("feed", "comments failed: ${e.message?.take(200)} · ui/FeedPage.kt")
        }
    }
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 14.dp)) {
        Words(say("Bình luận", "Comments"), 22.sp, weight = FontWeight.ExtraBold)
        val now = list
        when {
            failed -> Note(say("Không tải được. Kiểm tra mạng rồi thử lại", "Couldn't load this. Check your connection and try again")) { turn++ }
            now == null -> Box(Modifier.fillMaxWidth().height(120.dp), Alignment.Center) { Waiting(26.dp, c.soft) }
            now.isEmpty() -> Note(say("Chưa có bình luận nào", "No comments yet"))
            else -> LazyColumn(Modifier.heightIn(max = 460.dp)) {
                items(now, key = { it.id }) { m ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), Arrangement.spacedBy(10.dp)) {
                        Face(m.author, 34.dp)
                        Column(Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Words(m.author.name, 14.sp, Modifier.weight(1f, false), weight = FontWeight.Bold)
                                Words(ago(m.at), 12.5.sp, color = c.soft)
                            }
                            Words(m.text, 15.sp, Modifier.padding(top = 2.dp), lines = 20)
                        }
                    }
                }
            }
        }
    }
}

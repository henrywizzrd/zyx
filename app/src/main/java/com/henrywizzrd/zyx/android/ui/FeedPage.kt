package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Attached
import com.henrywizzrd.zyx.android.link.Author
import com.henrywizzrd.zyx.android.link.Comment
import com.henrywizzrd.zyx.android.link.Feed
import com.henrywizzrd.zyx.android.link.Post
import com.henrywizzrd.zyx.android.link.Poster
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Downloads
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private val HEART = Color(0xFFE5484D)

/** The posts, kept while the app runs. */
object Posts {
    var list by mutableStateOf<List<Post>?>(null); private set
    var failed by mutableStateOf(false); private set
    var followed by mutableStateOf<List<Poster>>(emptyList()); private set
    private val changed = mutableStateMapOf<String, Post>() // what the listener did since a post was read
    private val threads = mutableStateMapOf<String, List<Comment>>()
    private val covers = mutableStateMapOf<String, Pair<String, String?>>()
    private val asked = HashSet<String>()
    private val work = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var busy = false
    private var ended = false
    private var peopleAt = 0L
    private var whose: String? = null

    fun now(p: Post): Post = changed[p.id]?.let { p.copy(liked = it.liked, likes = it.likes, reposted = it.reposted, reposts = it.reposts, comments = it.comments) } ?: p

    suspend fun load(fresh: Boolean) {
        if (busy || (!fresh && ended)) return
        busy = true
        failed = false
        try {
            val have = if (fresh) emptyList() else list.orEmpty()
            val more = Feed.posts(have.minOfOrNull { it.itemAt })
            ended = more.size < Feed.PAGE
            val seen = have.mapTo(HashSet()) { it.key }
            if (fresh) changed.clear()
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

    /** Whom the listener follows and what they posted today; looked up again after ten minutes. */
    suspend fun people() {
        val me = Account.me?.id
        if (me == whose && System.currentTimeMillis() - peopleAt < 600_000) return
        peopleAt = System.currentTimeMillis()
        whose = me
        try {
            followed = if (me == null) emptyList() else Feed.followed()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.add("feed", "people not read: ${e.message?.take(120)} · ui/FeedPage.kt")
        }
    }

    /** Shows the change at once and takes it back when the server does not have it. */
    private fun act(p: Post, next: Post, tell: (String) -> Unit, run: suspend () -> Unit) {
        val was = now(p)
        changed[p.id] = next
        work.launch {
            try {
                run()
            } catch (e: Exception) {
                changed[p.id] = was
                AppLog.add("feed", "not sent: ${e.message?.take(120)} · ui/FeedPage.kt")
                tell(say("Có lỗi, thử lại sau nhé", "Something went wrong, try again later"))
            }
        }
    }

    fun like(post: Post, tell: (String) -> Unit) {
        val p = now(post)
        if (!mayAct()) return
        act(p, p.copy(liked = !p.liked, likes = (p.likes + if (p.liked) -1 else 1).coerceAtLeast(0)), tell) { Feed.like(p.id, !p.liked) }
    }

    fun repost(post: Post, tell: (String) -> Unit) {
        val p = now(post)
        if (!mayAct()) return
        act(p, p.copy(reposted = !p.reposted, reposts = (p.reposts + if (p.reposted) -1 else 1).coerceAtLeast(0)), tell) { Feed.repost(p.id, !p.reposted) }
        if (!p.reposted) tell(say("Đã đăng lại", "Reposted"))
    }

    // ---- comments

    fun comments(post: Post): List<Comment>? = threads[post.id]

    suspend fun readComments(post: Post, again: Boolean = false) {
        if (!again && threads.containsKey(post.id)) return
        threads[post.id] = Feed.comments(post.id)
    }

    suspend fun answer(post: Post, text: String, to: String?) {
        Feed.comment(post.id, text, to)
        val p = now(post)
        changed[p.id] = p.copy(comments = p.comments + 1)
        readComments(post, true)
    }

    fun likeComment(post: Post, c: Comment, tell: (String) -> Unit) {
        if (!mayAct()) return
        fun put(x: Comment) { threads[post.id] = threads[post.id].orEmpty().map { if (it.id == c.id) x else it } }
        put(c.copy(liked = !c.liked, likes = (c.likes + if (c.liked) -1 else 1).coerceAtLeast(0)))
        work.launch {
            try {
                Feed.likeComment(c.id, !c.liked)
            } catch (e: Exception) {
                put(c)
                tell(say("Có lỗi, thử lại sau nhé", "Something went wrong, try again later"))
            }
        }
    }

    // ---- playlists that live on somebody's phone: the public copy has the cover and the songs

    fun copyOf(a: Attached): Pair<String, String?>? = covers["${a.owner}:${a.id}"]

    suspend fun findCopy(a: Attached): Pair<String, String?>? {
        val key = "${a.owner}:${a.id}"
        covers[key]?.let { return it }
        if (a.owner == null || !asked.add(key)) return null
        return try {
            Feed.sharedCopy(a.owner, a.id)?.also { covers[key] = it }
        } catch (e: CancellationException) {
            asked.remove(key)
            throw e
        } catch (e: Exception) {
            asked.remove(key)
            null
        }
    }
}

/** Liking, answering and posting need an account: a guest is led to signing in. */
fun mayAct(): Boolean {
    if (Account.me != null) return true
    openConfirm(say("Đăng nhập nhé?", "Sign in?"), say("Đăng nhập tài khoản ZYX để thích, bình luận, đăng bài và theo dõi.", "Sign in with a ZYX account to like, comment, post and follow."), say("Để sau", "Later"), say("Đăng nhập", "Sign in"), false) { Pages.open(Place("signin")) }
    return false
}

/** The rows of the Feed, for the list of Home. */
fun LazyListScope.feed(posts: List<Post>?, failed: Boolean, onAgain: () -> Unit) {
    item("new") { NewHere() }
    if (failed) {
        item("failed") { Note(say("Không tải được. Kiểm tra mạng rồi thử lại", "Couldn't load this. Check your connection and try again"), onAgain) }
        return
    }
    if (posts == null) {
        items(3, key = { "w$it" }) { Spacer(Modifier.padding(bottom = 18.dp).fillMaxWidth().height(340.dp).background(LocalColors.current.wait, RoundedCornerShape(36.dp))) }
        return
    }
    if (posts.isEmpty()) item("none") { Note(say("Chưa có bài đăng nào", "No posts yet")) }
    items(posts, key = { it.key }, contentType = { if (it.attached?.thumb != null) "cover" else "words" }) { PostCard(it) }
    item("end") { LaunchedEffect(posts.size) { Posts.load(false) } }
}

/** "What's new?" with the Post button, then whom the listener follows (src/components/feed/FollowRow.tsx). */
@Composable
private fun NewHere() {
    val c = LocalColors.current
    Column(Modifier.padding(bottom = 18.dp)) {
        Row(
            Modifier.fillMaxWidth().height(50.dp).tap(say("Đăng bài", "New post"), 0.98f) { if (mayAct()) Pages.open(Place("compose")) }.background(c.sunk, RoundedCornerShape(25.dp)).padding(8.dp),
            Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
        ) {
            Avatar(34.dp, null)
            Words(say("Có gì mới?", "What's new?"), 14.sp, Modifier.weight(1f), color = c.soft, weight = FontWeight.SemiBold)
            Box(Modifier.height(32.dp).background(if (c.dark) c.line else c.card, CircleShape).padding(horizontal = 14.dp), Alignment.Center) { Words(say("Đăng", "Post"), 13.sp, weight = FontWeight.Bold) }
        }
        val people = Posts.followed
        if (people.isNotEmpty()) {
            Words(say("Mới từ người bạn theo dõi", "New from people you follow"), 18.sp, Modifier.padding(start = 2.dp, top = 18.dp, bottom = 10.dp), weight = FontWeight.Bold)
            LazyRow(Modifier.wide(), contentPadding = PaddingValues(horizontal = PAGE_SIDE), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(people, { it.who.id }) { p ->
                    val fresh = p.posts.any { it.id !in Kept.seen }
                    Column(Modifier.width(64.dp).tap(p.who.name, 0.95f) { Kept.saw(p.posts.map { it.id }); openPoster(p) }, Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
                        Box(Modifier.size(64.dp, 84.dp).then(if (fresh) Modifier.background(HEART, RoundedCornerShape(20.dp)) else Modifier.border(1.dp, c.line, RoundedCornerShape(20.dp))).padding(3.dp).clip(RoundedCornerShape(17.dp)).background(Color(p.who.color)), Alignment.Center) {
                            Words(p.who.name.take(1).uppercase(), 22.sp, color = Color.White, weight = FontWeight.ExtraBold)
                            Picture(p.who.avatar, 300)
                        }
                        Words(p.who.name, 11.5.sp, Modifier.graphicsLayer { alpha = if (fresh) 1f else 0.6f }, weight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

private fun openPoster(p: Poster) = Popup.open {
    Column(Modifier.padding(horizontal = 12.dp)) {
        Words(p.who.name, 18.sp, Modifier.padding(start = 6.dp, top = 6.dp, bottom = 12.dp), weight = FontWeight.ExtraBold)
        LazyColumn(Modifier.heightIn(max = 560.dp)) { items(p.posts, { it.id }) { PostCard(it) } }
    }
}

@Composable
private fun Picture(url: String?, px: Int) {
    val context = LocalContext.current
    if (url != null) AsyncImage(remember(url) { ImageRequest.Builder(context).data(Downloads.picture(url, px)).build() }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
}

/** The picture of a post with its bottom left corner cut out for the four actions. */
private val Notch = GenericShape { size, _ ->
    val u = size.height / 254f
    val w = size.width
    val h = size.height
    val out = 26 * u
    val r = 22 * u
    val cw = 176 * u
    val ch = 52 * u
    moveTo(0f, out)
    arcTo(Rect(0f, 0f, 2 * out, 2 * out), 180f, 90f, false)
    lineTo(w - out, 0f)
    arcTo(Rect(w - 2 * out, 0f, w, 2 * out), -90f, 90f, false)
    lineTo(w, h - out)
    arcTo(Rect(w - 2 * out, h - 2 * out, w, h), 0f, 90f, false)
    lineTo(cw + r, h)
    arcTo(Rect(cw, h - 2 * r, cw + 2 * r, h), 90f, 90f, false)
    lineTo(cw, h - ch + r)
    arcTo(Rect(cw - 2 * r, h - ch, cw, h - ch + 2 * r), 0f, -90f, false)
    lineTo(r, h - ch)
    arcTo(Rect(0f, h - ch - 2 * r, 2 * r, h - ch), 90f, 90f, false)
    close()
}
private val Shade = Brush.verticalGradient(0f to Color(0x73000000), 0.35f to Color.Transparent, 1f to Color(0x40000000))
private val Lifted = Shadow(Color(0x66000000), blurRadius = 6f)

/** A post as ZYX Lab shows it (src/components/feed/LoopPost.tsx): the cover with its author on it, the actions in the notch, then the words and the comments. */
@Composable
private fun PostCard(from: Post) {
    val c = LocalColors.current
    val context = LocalContext.current
    val touch = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val post = Posts.now(from)
    val a = post.attached
    val tell: (String) -> Unit = { context.toast(it) }
    if (a != null && a.thumb == null && a.source == "local") LaunchedEffect(a.owner, a.id) { Posts.findCopy(a) }
    val cover = a?.thumb ?: a?.let { Posts.copyOf(it)?.second }
    val beat = remember { Animatable(1f) }
    val burst = remember { Animatable(0f) }
    fun like() {
        if (!post.liked && Account.me != null) scope.launch { beat.animateTo(1.25f, tween(120)); beat.animateTo(1f, spring(0.5f, 500f)) }
        touch.performHapticFeedback(HapticFeedbackType.ContextClick)
        Posts.like(post, tell)
    }
    fun open() { if (a != null) scope.launch { openAttached(a, tell) } }

    Column(Modifier.padding(bottom = 18.dp).fillMaxWidth().background(c.card, RoundedCornerShape(36.dp)).padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 14.dp)) {
        if (post.repostedBy != null) Row(Modifier.padding(start = 6.dp, bottom = 6.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
            Icon(Glyphs.again, 13.dp, c.soft)
            Words(say("${post.repostedBy} đã đăng lại", "${post.repostedBy} reposted"), 12.5.sp, color = c.soft, weight = FontWeight.SemiBold)
        }
        if (cover != null && a != null) {
            Box(Modifier.fillMaxWidth().height(254.dp)) {
                Box(Modifier.fillMaxSize().clip(Notch).background(c.sunk).semantics { contentDescription = a.title; onClick { open(); true } }.pointerInput(post.id, post.liked) {
                    // one tap opens what the post shares, two like it
                    detectTapGestures(onDoubleTap = {
                        if (!post.liked) like()
                        if (Account.me != null) scope.launch {
                            burst.snapTo(0f)
                            burst.animateTo(0f, keyframes { durationMillis = 750; 0.7f at 0; 1.08f at 200; 1f at 330; 1f at 560; 0f at 750 })
                        }
                    }) { open() }
                }) {
                    Picture(cover, 1000)
                    Spacer(Modifier.fillMaxSize().background(Shade))
                    Row(Modifier.padding(12.dp).fillMaxWidth(), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).background(c.accent, CircleShape).padding(2.dp).background(Color.White, CircleShape).padding(2.dp), Alignment.Center) { Face(post.author, 32.dp) }
                        Column(Modifier.weight(1f)) {
                            Lit(post.author.name, 14, FontWeight.Bold)
                            Lit("♪ ${a.title}" + if (a.sub.isNotBlank()) " — ${a.sub}" else "", 11, FontWeight.Medium)
                        }
                    }
                    if (post.likes > 0) Row(Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 12.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
                        Icon(Glyphs.heartFull, 13.dp, Color.White)
                        Lit(say("${post.likes} lượt thích", "${post.likes} liked"), 12, FontWeight.SemiBold)
                    }
                    Icon(Glyphs.loved, 96.dp, Color.White, Modifier.align(Alignment.Center).graphicsLayer { val v = burst.value; alpha = (v * 1.6f).coerceIn(0f, 1f); scaleX = v.coerceAtLeast(0.7f); scaleY = scaleX })
                }
                Row(Modifier.align(Alignment.BottomStart).size(176.dp, 52.dp), Arrangement.Center, Alignment.CenterVertically) { Actions(post, { beat.value }, ::like, tell) }
            }
            Column(Modifier.padding(start = 4.dp, end = 4.dp, top = 10.dp)) {
                By(post)
                if (post.text.isNotBlank()) Words(post.text, 14.5.sp, Modifier.padding(top = 3.dp), lines = 14)
            }
        } else Column(Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Face(post.author, 34.dp)
                By(post)
            }
            if (post.text.isNotBlank()) Words(post.text, 17.sp, Modifier.padding(top = 10.dp), lines = 16)
            if (a != null) Words("♪ ${a.title}", 13.sp, Modifier.padding(top = 4.dp).tap(null, 0.98f) { open() }.padding(vertical = 6.dp), color = c.accent, weight = FontWeight.Bold)
            Row(Modifier.padding(top = 4.dp).height(44.dp).offset(x = (-8).dp), verticalAlignment = Alignment.CenterVertically) { Actions(post, { beat.value }, ::like, tell) }
        }
        Under(post, tell)
    }
}

/** White words on a picture. */
@Composable
private fun Lit(text: String, size: Int, weight: FontWeight) =
    androidx.compose.foundation.text.BasicText(text, style = TextStyle(color = Color.White, fontSize = size.sp, fontWeight = weight, shadow = Lifted), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)

@Composable
private fun By(post: Post) = Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
    Words(post.author.name, 14.sp, Modifier.weight(1f, false), weight = FontWeight.Bold)
    Words("· ${ago(post.at)}", 12.sp, color = LocalColors.current.soft, weight = FontWeight.Medium)
}

@Composable
private fun Actions(post: Post, beat: () -> Float, onLike: () -> Unit, tell: (String) -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val turn = remember { Animatable(0f) }
    val mine = post.author.id == Account.me?.id
    @Composable
    fun Do(label: String, glyph: Glyph, color: Color, live: Boolean = true, shape: Modifier = Modifier, onTap: () -> Unit) =
        Box(Modifier.size(40.dp, 44.dp).tap(label, 0.86f, live, onClick = onTap), Alignment.Center) { Icon(glyph, 23.dp, color, shape) }
    Do(if (post.liked) say("Bỏ thích", "Unlike") else say("Thích", "Like"), if (post.liked) Glyphs.loved else Glyphs.love, if (post.liked) HEART else c.text, shape = Modifier.graphicsLayer { scaleX = beat(); scaleY = scaleX }, onTap = onLike)
    Do(say("Bình luận", "Comments"), Glyphs.talk, c.text) { openTalk(post) }
    Do(say("Đăng lại", "Repost"), Glyphs.again, if (post.reposted) c.accent else if (mine) c.text.copy(alpha = 0.35f) else c.text, !mine, Modifier.graphicsLayer { rotationZ = turn.value * 180f }) {
        if (Account.me != null) scope.launch { turn.animateTo(if (post.reposted) 0f else 1f, tween(420)) }
        Posts.repost(post, tell)
    }
    Do(say("Chia sẻ", "Share"), Glyphs.plane, c.text) {
        val a = post.attached
        context.shareText(listOf(post.text, if (a != null) "♪ ${a.title}" + (if (a.sub.isNotBlank()) " — ${a.sub}" else "") + (a.song?.let { "\nhttps://music.youtube.com/watch?v=${it.id}" } ?: "") else "").filter { it.isNotBlank() }.joinToString("\n"))
    }
}

/** Song: plays, or pauses when it is the one playing. Anything else opens its page. */
private suspend fun openAttached(a: Attached, tell: (String) -> Unit) {
    val song = a.song
    val shut = { tell(say("Playlist này đang để riêng tư", "This playlist is private")) }
    when {
        song != null -> if (Now.song?.id == song.id) Now.toggle() else Now.play(listOf(song), 0)
        a.source == "liked" -> shut()
        a.source == "shared" -> Pages.open(Place("shared", a.id).named(a.title, a.thumb))
        a.source == "local" -> Posts.findCopy(a)?.let { Pages.open(Place("shared", it.first).named(a.title, it.second)) } ?: shut()
        a.id.isNotEmpty() -> Pages.open(Place(a.kind, a.id).named(a.title, a.thumb))
    }
}

@Composable
private fun Face(who: Author, size: Dp) {
    if (who.avatar != null) Cover(who.avatar, size, size / 2)
    else Box(Modifier.size(size).clip(CircleShape).background(Color(who.color)), Alignment.Center) { Words(who.name.take(1).uppercase(), (size.value * 0.42f).sp, color = Color.White, weight = FontWeight.ExtraBold) }
}

// ---- comments (src/components/feed/InlineComments.tsx)

/** Threads with the best liked comment first; an answer stands under what it answers. */
private fun ordered(list: List<Comment>): List<Pair<Comment, Int>> {
    val known = list.mapTo(HashSet()) { it.id }
    val kids = list.filter { it.parent in known }.groupBy { it.parent }
    fun best(c: Comment): Int = maxOf(c.likes, kids[c.id].orEmpty().maxOfOrNull(::best) ?: 0)
    val out = ArrayList<Pair<Comment, Int>>()
    fun put(c: Comment, deep: Int) {
        out += c to deep
        kids[c.id].orEmpty().sortedBy { it.at }.forEach { put(it, deep + 1) }
    }
    list.filter { it.parent !in known }.sortedWith(compareByDescending<Comment>(::best).thenByDescending { it.at }).forEach { put(it, 0) }
    return out
}

/** Under a post: the place to answer, and the first two comments. */
@Composable
private fun Under(post: Post, tell: (String) -> Unit) {
    val c = LocalColors.current
    if (post.comments > 0) LaunchedEffect(post.id) {
        try {
            Posts.readComments(post)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.add("feed", "comments failed: ${e.message?.take(120)} · ui/FeedPage.kt")
        }
    }
    Column(Modifier.padding(horizontal = 4.dp).padding(top = 10.dp)) {
        Box(Modifier.fillMaxWidth().height(40.dp).tap(null, 0.99f) { openTalk(post, true) }.background(c.sunk, CircleShape).padding(horizontal = 14.dp), Alignment.CenterStart) { Words(say("Viết bình luận…", "Add a comment…"), 14.sp, color = c.soft) }
        val list = Posts.comments(post).orEmpty()
        val rows = remember(list) { ordered(list) }
        for ((m, deep) in rows.take(2)) Said(m, deep, { Posts.likeComment(post, m, tell) }) { openTalk(post, true, m) }
        if (rows.size > 2) Words(say("Xem tất cả (${rows.size})", "Show all (${rows.size})"), 13.sp, Modifier.padding(start = 34.dp, top = 4.dp).tap(null) { openTalk(post) }.padding(vertical = 8.dp), color = c.accent, weight = FontWeight.Bold)
    }
}

@Composable
private fun Said(m: Comment, deep: Int, onLike: () -> Unit, onAnswer: () -> Unit) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().padding(start = if (deep == 0) 0.dp else (14 + (minOf(deep, 3) - 1) * 22).dp, top = 10.dp), Arrangement.spacedBy(8.dp)) {
        Face(m.author, 26.dp)
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Words(m.author.name, 13.sp, Modifier.weight(1f, false), weight = FontWeight.Bold)
                Words("· ${ago(m.at)}", 12.sp, color = c.soft, weight = FontWeight.Medium)
            }
            Words(m.text, 14.sp, Modifier.padding(top = 2.dp), lines = 20)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.height(32.dp).tap(say("Thích bình luận", "Like the comment"), 0.9f, onClick = onLike).padding(end = 14.dp), Arrangement.spacedBy(4.dp), Alignment.CenterVertically) {
                    Icon(if (m.liked) Glyphs.heartFull else Glyphs.heart, 14.dp, if (m.liked) HEART else c.soft)
                    if (m.likes > 0) Words("${m.likes}", 12.sp, color = c.soft, weight = FontWeight.Bold)
                }
                Box(Modifier.height(32.dp).tap(null, 0.94f, onClick = onAnswer), Alignment.Center) { Words(say("Trả lời", "Reply"), 12.sp, color = c.soft, weight = FontWeight.Bold) }
            }
        }
    }
}

/** Every comment of a post, and the place to write one; [writing] brings the keyboard up at once. */
private fun openTalk(from: Post, writing: Boolean = false, answering: Comment? = null) = Popup.open {
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val post = Posts.now(from)
    var failed by remember { mutableStateOf(false) }
    var turn by remember { mutableIntStateOf(0) }
    var to by remember { mutableStateOf(answering) }
    var text by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(turn) {
        failed = false
        try {
            Posts.readComments(from)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            failed = true
            AppLog.add("feed", "comments failed: ${e.message?.take(200)} · ui/FeedPage.kt")
        }
    }
    LaunchedEffect(Unit) { if (writing && Account.me != null) focus.requestFocus() }
    fun send() {
        if (text.isBlank() || sending || !mayAct()) return
        sending = true
        scope.launch {
            try {
                Posts.answer(from, text, to?.id)
                text = ""
                to = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("feed", "comment not sent: ${e.message?.take(120)} · ui/FeedPage.kt")
                context.toast(say("Có lỗi, thử lại sau nhé", "Something went wrong, try again later"))
            }
            sending = false
        }
    }
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 14.dp)) {
        Title(if (post.comments > 0) say("${post.comments} bình luận", if (post.comments == 1) "1 comment" else "${post.comments} comments") else say("Bình luận", "Comments"))
        val list = Posts.comments(from)
        when {
            failed -> Note(say("Không tải được. Kiểm tra mạng rồi thử lại", "Couldn't load this. Check your connection and try again")) { turn++ }
            list == null -> Box(Modifier.fillMaxWidth().height(120.dp), Alignment.Center) { Waiting(26.dp, c.soft) }
            list.isEmpty() -> Note(say("Chưa có bình luận", "No comments yet"))
            else -> LazyColumn(Modifier.heightIn(max = 380.dp)) { items(ordered(list), { it.first.id }) { (m, deep) -> Said(m, deep, { Posts.likeComment(from, m) { t -> context.toast(t) } }) { to = m; if (mayAct()) focus.requestFocus() } } }
        }
        to?.let { m ->
            Row(Modifier.padding(top = 10.dp).tap(say("Bỏ trả lời", "Stop replying")) { to = null }.background(c.sunk, RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 6.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                Words(say("Trả lời ${m.author.name}", "Replying to ${m.author.name}"), 12.sp, color = c.soft, weight = FontWeight.SemiBold)
                Icon(Glyphs.close, 13.dp, c.soft)
            }
        }
        Row(Modifier.padding(top = 10.dp).fillMaxWidth().heightIn(min = 46.dp).background(c.sunk, RoundedCornerShape(23.dp)).padding(start = 16.dp, end = 8.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            BasicTextField(
                text, { text = it.take(500) }, Modifier.weight(1f).padding(vertical = 10.dp).focusRequester(focus), textStyle = TextStyle(color = c.text, fontSize = 15.sp), maxLines = 4, cursorBrush = SolidColor(c.accent),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send), keyboardActions = KeyboardActions(onSend = { send() }),
            ) { inner -> Box(contentAlignment = Alignment.CenterStart) { if (text.isEmpty()) Words(say("Viết bình luận…", "Add a comment…"), 15.sp, color = c.soft); inner() } }
            if (text.isNotBlank()) Box(Modifier.size(32.dp).tap(say("Gửi", "Send")) { send() }.background(c.accent, CircleShape), Alignment.Center) { if (sending) Waiting(16.dp, c.onAccent) else Icon(Glyphs.arrow, 17.dp, c.onAccent, Modifier.graphicsLayer { rotationZ = 180f }) }
        }
    }
}

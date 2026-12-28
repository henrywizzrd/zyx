package com.henrywizzrd.zyx.android.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Attached
import com.henrywizzrd.zyx.android.link.Author
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.link.Feed
import com.henrywizzrd.zyx.android.link.Hot
import com.henrywizzrd.zyx.android.link.Post
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.link.songOf
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Preview
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

/** A card of the pile: a post, or a song of the week's chart once every new post was seen. */
class Pick(val key: String, val post: Post?, val hot: Song?) {
    val music get() = hot != null || post?.attached != null
}

/** A card that went: [way] is "like", "skip" or "text". */
class Went(val pick: Pick, val at: Long, val way: String)

/** What the phone remembers of the Feed as cards (ZYX Lab, src/data/feedSwipe.ts). */
object Swipe {
    private lateinit var store: SharedPreferences
    var on by mutableStateOf(false); private set
    var auto by mutableStateOf(true); private set
    var invited by mutableStateOf(false); private set
    var went by mutableStateOf<List<Went>>(emptyList()); private set
    private var seen = HashSet<String>()
    private var whose: String? = null
    private val songs = HashMap<String, Song?>()

    fun open(context: Context) {
        store = context.getSharedPreferences("swipe", Context.MODE_PRIVATE)
        on = store.getBoolean("on", false)
        auto = store.getBoolean("auto", true)
        invited = store.getBoolean("invited", false)
    }

    fun show(cards: Boolean) { on = cards; answer(); store.edit().putBoolean("on", cards).apply() }
    fun playAlone(yes: Boolean) { auto = yes; store.edit().putBoolean("auto", yes).apply() }
    fun answer() { invited = true; store.edit().putBoolean("invited", true).apply() }

    private fun book() {
        val who = Account.me?.id ?: "guest"
        if (who == whose) return
        whose = who
        seen = HashSet<String>().apply { runCatching { JSONArray(store.getString("seen:$who", "[]")).let { a -> for (i in 0 until a.length()) add(a.getString(i)) } } }
        went = runCatching {
            val a = JSONArray(store.getString("went:$who", "[]"))
            (0 until a.length()).map { a.getJSONObject(it) }.map { o -> Went(Pick(o.getString("key"), o.optJSONObject("post")?.let(Feed::of), o.optJSONObject("hot")?.let(::songOf)), o.getLong("at"), o.getString("way")) }
        }.getOrDefault(emptyList())
    }

    fun history(): List<Went> { book(); return went }
    fun saw(key: String): Boolean { book(); return key in seen }

    fun mark(p: Pick, way: String) {
        book()
        seen.add(p.key)
        went = (listOf(Went(p, System.currentTimeMillis(), way)) + went.filter { it.pick.key != p.key }).take(100)
        val list = JSONArray()
        for (w in went) list.put(JSONObject().put("key", w.pick.key).put("at", w.at).put("way", w.way).put("post", w.pick.post?.let(Feed::json) ?: JSONObject.NULL).put("hot", w.pick.hot?.json() ?: JSONObject.NULL))
        store.edit().putString("seen:$whose", JSONArray(seen.toList().takeLast(3000)).toString()).putString("went:$whose", list.toString()).apply()
    }

    /** The song a card plays: its own, or the first of the list or artist it shares. Null: nothing to play. */
    suspend fun songOf(p: Pick): Song? {
        p.hot?.let { return it }
        val a = p.post?.attached ?: return null
        a.song?.let { return it }
        val key = "${a.source}:${a.kind}:${a.id}"
        if (songs.containsKey(key)) return songs[key]
        val s = when {
            a.kind == "song" -> Song(a.id, a.title, a.sub, a.thumb)
            a.kind == "artist" -> Hot.artist(a.id).let { it.load(); it.value?.songs?.firstOrNull() }
            a.source == "liked" -> null
            a.source == "shared" -> Feed.firstOf(a.id)
            a.source == "local" -> Posts.findCopy(a)?.let { Feed.firstOf(it.first) }
            else -> Hot.list(a.kind, a.id).let { it.load(); it.value?.songs?.firstOrNull() }
        }
        songs[key] = s
        return s
    }
}

private const val PER = 40
private const val ENOUGH = 8

/** The cards in order; kept while the app runs. Own posts and those already seen are left out. */
private class CardPile(val everyone: Boolean) {
    var list by mutableStateOf<List<Pick>>(emptyList()); private set
    var at by mutableIntStateOf(0)
    var done by mutableStateOf(false); private set
    var failed by mutableStateOf(false); private set
    var loading by mutableStateOf(true); private set
    private var before: Long? = null
    private var people: Set<String>? = null
    private var busy = false
    private val keys = HashSet<String>()

    private fun score(p: Post) = (1 + p.likes + 2 * p.comments + 1.5 * p.reposts) / (((System.currentTimeMillis() - p.itemAt).coerceAtLeast(0) / 3_600_000.0) + 2).pow(1.2)

    suspend fun more() {
        if (busy) return
        busy = true
        failed = false
        try {
            if (!everyone && people == null) people = Feed.following()
            val got = ArrayList<Pick>()
            var end = !everyone && people.isNullOrEmpty()
            var turn = 0
            while (turn++ < 6 && got.size < ENOUGH && !end) {
                val l = Feed.page(before, PER)
                end = l.size < PER
                before = l.minOfOrNull { it.itemAt } ?: before
                for (p in l.filter { p -> p.author.id != Account.me?.id && (p.text.isNotBlank() || p.attached != null) && p.attached?.source != "liked" && !Swipe.saw(p.id) && (everyone || p.author.id in people.orEmpty()) }.sortedByDescending(::score))
                    if (keys.add(p.id)) got.add(Pick(p.id, p.copy(repostedBy = null), null))
            }
            list = list + got
            done = end
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            failed = true
            AppLog.add("feed", "cards failed: ${e.message?.take(160)} · ui/FeedSwipe.kt")
        } finally {
            busy = false
            loading = false
        }
    }

    fun add(songs: List<Song>) { list = list + songs.map { Pick("hot:${it.id}", null, it) }.filter { keys.add(it.key) } }
}

private object Piles {
    var everyone by mutableStateOf(true)
    var all by mutableStateOf(CardPile(true))
    var mine by mutableStateOf(CardPile(false))
    val now get() = if (everyone) all else mine
    fun fresh() { if (everyone) all = CardPile(true) else mine = CardPile(false) }
}

private val OUT = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

/** The options of the Feed: a list or cards, songs by themselves, what was swiped (FeedOptions in SwipeFeed.tsx). */
fun openFeedOptions() = Popup.open { close ->
    val c = LocalColors.current
    PopTitle("Feed")
    Row(Modifier.padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 8.dp), Arrangement.spacedBy(10.dp)) {
        for (cards in listOf(false, true)) {
            val on = Swipe.on == cards
            val name = if (cards) say("Lướt thẻ", "Swipe") else say("Danh sách", "List")
            val bar = c.text.copy(alpha = if (c.dark) 0.24f else 0.16f)
            val shape = RoundedCornerShape(if (c.code) 14.dp else 20.dp)
            Column(Modifier.weight(1f).height(132.dp).semantics { selected = on }.tap(name, 0.97f) { Swipe.show(cards) }.background(c.fill, shape).border(2.dp, if (on) c.accent else Color.Transparent, shape).padding(vertical = 14.dp), Arrangement.SpaceBetween, Alignment.CenterHorizontally) {
                if (!cards) Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { repeat(3) { Spacer(Modifier.size(80.dp, 18.dp).background(bar, RoundedCornerShape(5.dp))) } }
                else Box(Modifier.size(80.dp, 66.dp), Alignment.Center) {
                    Spacer(Modifier.size(50.dp, 64.dp).background(bar, RoundedCornerShape(10.dp)))
                    Spacer(Modifier.offset(x = 11.dp).graphicsLayer { rotationZ = 9f }.size(50.dp, 64.dp).background(if (on) c.accent else c.soft, RoundedCornerShape(10.dp)))
                }
                Words(name, 15.sp, weight = if (on) FontWeight.Bold else FontWeight.Medium)
            }
        }
    }
    PopSwitch(say("Tự phát nhạc", "Autoplay songs"), Swipe.auto) { Swipe.playAlone(it) }
    Words(if (Swipe.auto) say("Nhạc đang nghe dừng chờ khi vào Feed và phát tiếp khi bạn rời đi", "Your music waits while you are in Feed and goes on when you leave") else say("Nhạc đang nghe vẫn chạy, thẻ chỉ phát khi bạn bấm nút", "Your music keeps playing, a card plays only when you press its button"), 14.sp, Modifier.padding(horizontal = 26.dp).padding(bottom = 6.dp), color = c.soft, lines = 3)
    PopRow(say("Lịch sử lướt", "Swipe history")) { close.then { Pages.open(Place("swiped")) } }
    Spacer(Modifier.height(14.dp))
}

/** The one line of the list about the cards, until it is answered. */
@Composable
fun SwipeInvite() {
    val c = LocalColors.current
    if (Swipe.invited || Swipe.on) return
    Row(Modifier.padding(bottom = 18.dp).fillMaxWidth().height(58.dp).raised(c, RoundedCornerShape(if (c.code) 14.dp else 22.dp)).padding(start = 16.dp, end = 6.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        Words(say("Lướt từng bài đăng, tới đâu nghe tới đó", "Swipe through posts and hear each song as you go"), 14.sp, Modifier.weight(1f), lines = 2)
        Box(Modifier.height(38.dp).tap(null, 0.96f) { Swipe.show(true) }.background(c.accent, c.pill(13.dp)).padding(horizontal = 14.dp), Alignment.Center) { Words(say("Thử", "Try it"), 14.sp, color = c.onAccent, weight = FontWeight.Bold) }
        Box(Modifier.size(32.dp, 38.dp).tap(say("Đóng", "Close")) { Swipe.answer() }, Alignment.Center) { Icon(Glyphs.close, 16.dp, c.soft) }
    }
}

@Composable
internal fun Knob(glyph: Glyph, side: Dp, label: String, grow: () -> Float = { 0f }, onTap: () -> Unit) {
    val c = LocalColors.current
    val shape = if (c.code) RoundedCornerShape(14.dp) else CircleShape
    Box(Modifier.size(side).graphicsLayer { val g = 1f + 0.14f * grow(); scaleX = g; scaleY = g }.tap(label, 0.9f, onClick = onTap).raised(c, shape), Alignment.Center) {
        Icon(glyph, side * 0.42f, c.text)
        Box(Modifier.size(side).graphicsLayer { alpha = grow() }.background(c.accent, shape), Alignment.Center) { Icon(glyph, side * 0.42f, c.onAccent) }
    }
}

/** The Feed as a pile of cards: right is a heart, left is skip (SwipeFeed.tsx). [front]: nothing lies over it. */
@Composable
fun FeedSwipe(tall: Dp, front: Boolean) {
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pile = Piles.now
    val cards = pile.list.filter { it.music }
    val cur = cards.getOrNull(pile.at)
    val next = cards.getOrNull(pile.at + 1)
    val sound = remember { Preview(context.applicationContext) }
    var notice by remember { mutableStateOf<Pick?>(null) }
    val pull = remember { Animatable(0f) } // -1 to 1: how far the top card is pulled
    val week = Hot.week(Kept.country)
    DisposableEffect(Unit) { onDispose { sound.stop() } }
    LaunchedEffect(pile, pile.at, pile.list.size, pile.done) { if (!pile.done && !pile.failed && cards.size - pile.at < 5) pile.more() }
    LaunchedEffect(pile.done) { if (pile.done) week.load() }
    // the sound follows the card in front, and leaves with the page
    var song by remember(cur?.key) { mutableStateOf<Song?>(null) }
    LaunchedEffect(cur?.key, front, Swipe.auto) {
        if (cur == null || !front) return@LaunchedEffect sound.stop() // the queue goes on
        val s = try { Swipe.songOf(cur) } catch (e: CancellationException) { throw e } catch (e: Exception) { null }
        song = s
        if (s == null) return@LaunchedEffect sound.still()
        if (sound.id != null && sound.id != s.id) sound.still()
        if (Swipe.auto) { delay(260); sound.hear(s.id, false) }
    }
    LaunchedEffect(sound.id) { while (sound.id != null) { sound.tick(); delay(500) } }
    LaunchedEffect(Now.playing) { if (Now.playing) sound.letGo() } // the main player was started by hand
    // posts of words come as a notice when their turn is there
    LaunchedEffect(front, notice, pile.at, pile.list) {
        if (!front || notice != null) return@LaunchedEffect
        val stop = if (cur != null) pile.list.indexOf(cur) + 1 else if (pile.done) pile.list.size else 0
        val n = pile.list.take(stop).firstOrNull { !it.music && !Swipe.saw(it.key) } ?: return@LaunchedEffect
        delay(900)
        Swipe.mark(n, "text")
        notice = n
    }
    val tell: (String) -> Unit = { context.toast(it) }
    fun gone(p: Pick, way: String) {
        Swipe.mark(p, way)
        pile.at++
        if (way != "like") return
        if (p.post != null) { if (!Posts.now(p.post).liked && Account.me != null) Posts.like(p.post, tell) else if (Account.me == null) mayAct() }
        else if (p.hot != null) { if (!Library.likes(p.hot)) Library.toggleLike(p.hot); tell(say("Đã thêm vào Bài hát đã thích", "Added to Liked Songs")) }
    }
    var fling by remember { mutableStateOf<String?>(null) }

    Column {
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp).height(44.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            Row(Modifier.weight(1f).padding(start = 4.dp), Arrangement.spacedBy(18.dp)) {
                for (all in listOf(false, true)) Box(Modifier.height(44.dp).semantics { selected = Piles.everyone == all }.tap(null) { if (Piles.everyone != all) { notice = null; Piles.everyone = all } }, Alignment.Center) {
                    Words(if (all) say("Mọi người", "Everyone") else say("Đang theo dõi", "Following"), 18.sp, color = if (Piles.everyone == all) c.text else c.soft, weight = FontWeight.SemiBold)
                }
            }
            Knob(Glyphs.filter, 42.dp, say("Tuỳ chỉnh Feed", "Feed options")) { openFeedOptions() }
            Knob(Glyphs.plus, 42.dp, say("Đăng bài", "New post")) { if (mayAct()) Pages.open(Place("compose")) }
        }
        val h = (tall - 52.dp - 78.dp).coerceAtLeast(300.dp)
        Box(Modifier.fillMaxWidth().height(h)) {
            if (cur != null) for ((k, p) in listOfNotNull(cur, next).withIndex()) key(p.key) {
                SwipeCard(p, k == 0, pull, if (k == 0) fling else null, if (k == 0) song else null, sound, Modifier.zIndex(if (k == 0) 2f else 1f)) { way -> fling = null; gone(p, way) }
            } else if (pile.loading || (!pile.done && !pile.failed)) Box(Modifier.fillMaxSize(), Alignment.Center) { Waiting(28.dp, c.soft) }
            else End(week.value.orEmpty().filter { !Swipe.saw("hot:${it.id}") }, pile.failed, { Piles.fresh() }) { pile.add(it) }
            notice?.let { n -> key(n.key) { Notice(n.post!!, Modifier.zIndex(3f)) { notice = null } } }
        }
        if (cur != null) Row(Modifier.fillMaxWidth().padding(top = 16.dp).height(60.dp), Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
            Knob(Glyphs.close, 58.dp, say("Bỏ qua", "Skip"), { (-pull.value).coerceIn(0f, 1f) }) { fling = "skip" }
            Knob(Glyphs.talk, 46.dp, say("Bình luận", "Comments")) { cur.post?.let { openTalk(it) } }
            Knob(Glyphs.plane, 46.dp, say("Chia sẻ", "Share")) {
                val title = cur.post?.attached?.title ?: cur.hot?.title.orEmpty()
                val by = cur.post?.attached?.sub ?: cur.hot?.artist.orEmpty()
                context.shareText(listOf(cur.post?.text.orEmpty(), if (by.isEmpty()) title else "$title, $by").filter { it.isNotBlank() }.joinToString("\n"))
            }
            Knob(Glyphs.heartFull, 58.dp, say("Thích", "Like"), { pull.value.coerceIn(0f, 1f) }) { fling = "like" }
        }
    }
}

/** What every card is made of: solid, because another one lies under it. */
@Composable
private fun Modifier.sheet(): Modifier {
    val c = LocalColors.current
    val shape = RoundedCornerShape(if (c.code) 14.dp else if (c.dot) 24.dp else 28.dp)
    val solid = if (c.style == "haze" && c.dark) Color(0xFF1D1E23) else if (c.minimal) (if (c.dark) Color(0xFF161616) else Color.White) else c.card
    return if (c.paper || c.code || c.dot) raised(c, shape, solid) else shadow(12.dp, shape, ambientColor = Color.Black.copy(alpha = 0.35f), spotColor = Color.Black.copy(alpha = 0.35f)).background(solid, shape).border(1.dp, c.line, shape)
}

@Composable
private fun SwipeCard(p: Pick, top: Boolean, pull: Animatable<Float, *>, fling: String?, song: Song?, sound: Preview, modifier: Modifier, onGone: (String) -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val touch = LocalHapticFeedback.current
    val x = remember { Animatable(0f) }
    val y = remember { Animatable(0f) }
    var wide by remember { mutableStateOf(1f) }
    var left by remember { mutableStateOf(false) }
    val gone by rememberUpdatedState(onGone)
    fun away(dir: Int, v: Float) {
        if (left) return
        left = true
        scope.launch { pull.animateTo(0f, tween(260, easing = OUT)) }
        scope.launch {
            x.animateTo(dir * wide * 1.35f, tween((((wide * 1.35f - abs(x.value)) / maxOf(1200f, abs(v))) * 1000).toInt().coerceIn(150, 280), easing = OUT))
            gone(if (dir > 0) "like" else "skip")
        }
    }
    LaunchedEffect(fling) { if (fling != null) { pull.snapTo(if (fling == "like") 1f else -1f); away(if (fling == "like") 1 else -1, 0f) } }
    val post = p.post?.let(Posts::now)
    val a = post?.attached
    if (a != null && a.thumb == null && a.source == "local") LaunchedEffect(a.owner, a.id) { Posts.findCopy(a) }
    val cover = a?.thumb ?: a?.let { Posts.copyOf(it)?.second } ?: p.hot?.thumb ?: song?.thumb
    val title = a?.title ?: p.hot?.title.orEmpty()
    val sub = a?.sub?.ifEmpty { null } ?: p.hot?.artist.orEmpty()
    val single = p.hot != null || a?.kind == "song"
    val tell: (String) -> Unit = { context.toast(it) }
    fun press() { scope.launch { if (single) song?.let { sound.hear(it.id) } else if (a != null) openAttached(a, tell) } }
    Column(
        modifier.fillMaxSize().graphicsLayer {
            wide = size.width.coerceAtLeast(1f)
            val behind = if (top) 0f else 1f - abs(pull.value).coerceAtMost(1f) * 0.9f
            translationX = x.value
            translationY = y.value + behind * 22.dp.toPx()
            rotationZ = x.value / size.width * 11f
            scaleX = 1f - behind * 0.05f
            scaleY = scaleX
        }.then(if (!top) Modifier else Modifier.semantics {
            customActions = listOf(CustomAccessibilityAction(say("Thích", "Like")) { away(1, 0f); true }, CustomAccessibilityAction(say("Bỏ qua", "Skip")) { away(-1, 0f); true })
        }.pointerInput(p.key) {
            val speed = VelocityTracker()
            var ticked = false
            fun back(v: Float) {
                scope.launch { x.animateTo(0f, spring(0.8f, 380f), v) }
                scope.launch { y.animateTo(0f, spring(1f, 380f)) }
                scope.launch { pull.animateTo(0f, tween(180, easing = OUT)) }
            }
            detectHorizontalDragGestures({ speed.resetTracking(); ticked = false }, {
                val v = speed.calculateVelocity().x
                if (abs(x.value) > wide * 0.32f || abs(v) > 750.dp.toPx() / 1f && v * x.value > 0) away(if (x.value > 0) 1 else -1, v) else back(v)
            }, { back(0f) }) { change, by ->
                if (left) return@detectHorizontalDragGestures
                speed.addPointerInputChange(change)
                change.consume()
                scope.launch {
                    x.snapTo(x.value + by)
                    val k = (x.value / (wide * 0.32f)).coerceIn(-1f, 1f)
                    pull.snapTo(k)
                    if (abs(k) >= 1f && !ticked) { ticked = true; touch.performHapticFeedback(HapticFeedbackType.SegmentTick) } else if (abs(k) < 1f) ticked = false
                }
            }
        }).sheet().padding(12.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 2.dp, bottom = 10.dp).height(40.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            if (post != null) Box(Modifier.tap(post.author.name, 0.95f) { openPerson(post.author.id) }) { PostFace(post.author, 38.dp) }
            else Box(Modifier.size(38.dp).background(c.fill, CircleShape), Alignment.Center) { Icon(Glyphs.flame, 19.dp, c.text) }
            Column(Modifier.weight(1f)) {
                Words(post?.author?.name ?: say("Đang hot", "Hot right now"), 15.5.sp, weight = FontWeight.SemiBold)
                Words(if (post != null) ago(post.at) else say("Bảng xếp hạng tuần này", "This week's chart"), 13.sp, color = c.soft)
            }
            if (song != null) Box(Modifier.size(36.dp).tap(say("Tuỳ chọn bài hát", "Song options")) { openSongMenu(song) }, Alignment.Center) { Icon(Glyphs.dots, 20.dp, c.soft) }
        }
        Box(Modifier.fillMaxWidth().weight(1f).tap(title, 0.985f) { press() }.clip(RoundedCornerShape(if (c.code) 8.dp else 18.dp)).background(c.mono(Color(0xFF30343C)))) { Picture(cover, 900) }
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 11.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Words(title, 19.sp, weight = FontWeight.SemiBold)
                Words(sub, 14.sp, color = c.soft)
            }
            val mine = top && song != null && sound.id == song.id
            Box(Modifier.size(42.dp).tap(if (mine && sound.playing) say("Dừng", "Pause") else say("Phát", "Play"), 0.9f, song != null) { scope.launch { song?.let { sound.hear(it.id) } } }.graphicsLayer { alpha = if (song == null && top) 0.4f else 1f }.background(c.accent, c.pill(13.dp)), Alignment.Center) {
                if (mine && sound.loading) Waiting(18.dp, c.onAccent) else Icon(if (mine && sound.bad != null) Glyphs.repeat else if (mine && sound.playing) Glyphs.rest else Glyphs.play, 20.dp, c.onAccent)
            }
        }
        val mine = top && song != null && sound.id == song.id && sound.longMs > 0
        Column(Modifier.padding(horizontal = 4.dp).graphicsLayer { alpha = if (mine) 1f else 0.35f }) {
            Slide(say("Tua", "Seek"), { if (mine) (sound.atMs / sound.longMs.toFloat()).coerceIn(0f, 1f) else 0f }, {}, { if (mine) sound.seek(it) }, fill = c.accent, track = c.text.copy(alpha = 0.14f), thick = 5.dp)
            Row(Modifier.fillMaxWidth().height(16.dp), Arrangement.SpaceBetween) {
                fun clock(ms: Long) = "%d:%02d".format(ms / 60000, ms / 1000 % 60)
                if (mine) { Words(clock(sound.atMs), 12.sp, color = c.soft); Words(clock(sound.longMs), 12.sp, color = c.soft) }
            }
        }
        if (!post?.text.isNullOrBlank()) Words(post!!.text.trim(), 15.sp, Modifier.padding(horizontal = 4.dp).padding(top = 5.dp), lines = 2)
    }
}

/** A post of words: drops in, stays a few seconds, can be pushed up or opened. */
@Composable
private fun Notice(post: Post, modifier: Modifier, onLeave: () -> Unit) {
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val y = remember { Animatable(-150f) }
    var out by remember { mutableStateOf(false) }
    fun leave() { if (!out) { out = true; scope.launch { y.animateTo(-170f, tween(200, easing = OUT)); onLeave() } } }
    LaunchedEffect(Unit) { y.animateTo(0f, spring(0.82f, 260f)); delay(6500); leave() }
    Row(
        modifier.fillMaxWidth().offset { IntOffset(0, (y.value * density).roundToInt()) }.graphicsLayer { alpha = ((y.value + 150f) / 90f).coerceIn(0f, 1f) }
            .pointerInput(Unit) { detectVerticalDragGestures(onDragEnd = { if (y.value < -24) leave() else scope.launch { y.animateTo(0f, spring(1f, 380f)) } }) { ch, by -> ch.consume(); scope.launch { y.snapTo((y.value + by / density).coerceAtMost(12f)) } } }
            .tap("${post.author.name}. ${post.text}", 0.98f) { leave(); openTalk(post) }.sheet().padding(14.dp), Arrangement.spacedBy(12.dp),
    ) {
        PostFace(post.author, 42.dp)
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { Words(post.author.name, 15.5.sp, Modifier.weight(1f, false), weight = FontWeight.Bold); Words(ago(post.at), 13.sp, color = c.soft) }
            Words(post.text.trim(), 15.sp, Modifier.padding(top = 2.dp), lines = 3)
        }
    }
}

/** Nothing new left: on with the week's chart, or a post of one's own. */
@Composable
private fun End(songs: List<Song>, failed: Boolean, onAgain: () -> Unit, onGo: (List<Song>) -> Unit) {
    val c = LocalColors.current
    Column(Modifier.fillMaxSize().sheet().padding(20.dp), Arrangement.SpaceBetween) {
        Column {
            Words(if (failed) say("Không tải được Feed", "Feed didn't load") else say("Bạn đã xem hết bài mới", "All caught up"), 23.sp, weight = FontWeight.SemiBold, lines = 2)
            Words(if (failed) say("Kiểm tra mạng rồi thử lại", "Check your connection and try again") else if (songs.isNotEmpty()) say("Tiếp theo là nhạc hot tuần này", "Next up: hot songs this week") else say("Quay lại sau khi có người đăng bài", "Come back when someone posts"), 15.sp, Modifier.padding(top = 5.dp), color = c.soft, lines = 2)
        }
        if (!failed && songs.isNotEmpty()) Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)) {
            for (s in songs.take(2)) Column(Modifier.width(130.dp)) {
                Cover(s.thumb, 130.dp, 18.dp)
                Words(s.title, 14.5.sp, Modifier.padding(top = 7.dp), weight = FontWeight.SemiBold)
                Words(s.artist, 13.sp, color = c.soft)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (failed) Big(say("Thử lại", "Try again"), Modifier.weight(1f), onTap = onAgain)
            else {
                Big(say("Đăng bài", "Share a song"), Modifier.weight(1f), filled = songs.isEmpty()) { if (mayAct()) Pages.open(Place("compose")) }
                if (songs.isNotEmpty()) Big(say("Lướt tiếp", "Keep swiping"), Modifier.weight(1f)) { onGo(songs) }
            }
        }
    }
}

/** The cards that went, newest first (src/screens/FeedHistoryScreen.tsx). */
@Composable
fun SwipedPage(onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    var filter by remember { mutableStateOf("all") }
    val all = remember(Swipe.went) { Swipe.history() }
    fun liked(w: Went) = w.pick.post?.let { Posts.now(it).liked } ?: w.pick.hot?.let { Library.likes(it) } ?: false
    val rows = all.filter { filter == "all" || if (filter == "like") liked(it) else !liked(it) && it.way != "text" }
    LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch), contentPadding = PaddingValues(PAGE_SIDE, 0.dp, PAGE_SIDE, dockSpace())) {
        item("head") {
            Column(Modifier.padding(bottom = 10.dp)) {
                PageHead(say("Lịch sử lướt", "Swipe history"), onBack)
                Pick2(listOf("all" to say("Tất cả", "All"), "like" to say("Đã thả tim", "Liked"), "skip" to say("Đã bỏ qua", "Skipped")), filter) { filter = it }
            }
        }
        if (rows.isEmpty()) item("none") { Note(when (filter) { "all" -> say("Bài bạn lướt qua sẽ nằm ở đây", "Posts you swipe will show up here"); "like" -> say("Chưa có bài nào được thả tim", "No liked posts yet"); else -> say("Chưa có bài nào bị bỏ qua", "No skipped posts yet") }) }
        items(rows, { it.pick.key }) { w ->
            val post = w.pick.post
            val hot = w.pick.hot
            val a = post?.attached
            val name = post?.author?.name ?: say("Đang hot", "Hot right now")
            val on = liked(w)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).tap(null, 0.98f) { if (post != null) openTalk(post) else if (hot != null) Now.play(listOf(hot), 0) }.padding(vertical = 8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    val pic = a?.thumb ?: a?.let { Posts.copyOf(it)?.second } ?: hot?.thumb
                    if (pic != null || post == null) Cover(pic, 58.dp, 13.dp) else Box(Modifier.width(58.dp), Alignment.Center) { PostFace(post.author, 50.dp) }
                    Column(Modifier.weight(1f)) {
                        Words(a?.title ?: hot?.title ?: post?.text.orEmpty(), 16.sp, weight = FontWeight.SemiBold)
                        Words(if (a != null && !post.text.isBlank()) "$name: ${post.text}" else name, 14.sp, color = c.soft)
                        Words(ago(w.at), 12.5.sp, color = c.soft)
                    }
                }
                Box(Modifier.size(44.dp).tap(say("Thích", "Like")) { if (post != null) Posts.like(post) { context.toast(it) } else if (hot != null) Library.toggleLike(hot) }, Alignment.Center) { Icon(if (on) Glyphs.heartFull else Glyphs.heart, 23.dp, if (on) c.mono(Color(0xFFE5484D)) else c.soft) }
            }
        }
    }
}

package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Feed
import com.henrywizzrd.zyx.android.link.Hears
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.link.People
import com.henrywizzrd.zyx.android.link.Person
import com.henrywizzrd.zyx.android.link.Post
import com.henrywizzrd.zyx.android.link.Shared
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** The page of somebody on ZYX, the listener's own too (ZYX Lab, src/screens/UserScreen.tsx): a card, then what they posted, posted again and share. */
@Composable
fun UserPage(place: Place, onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val id = place.id
    val own = Account.me?.id == id
    var who by remember { mutableStateOf<Person?>(null) }
    var gone by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var turn by remember { mutableIntStateOf(0) }
    var tab by remember { mutableStateOf("posts") }
    var posts by remember { mutableStateOf<List<Post>?>(null) }
    var again by remember { mutableStateOf<List<Post>?>(null) }
    var lists by remember { mutableStateOf<List<Shared>?>(null) }
    var mutual by remember { mutableStateOf<Int?>(null) }
    var hears by remember { mutableStateOf<Hears?>(null) }
    suspend fun tried(what: String, run: suspend () -> Unit): Boolean = try {
        run()
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppLog.add("feed", "$what of a person failed: ${e.message?.take(120)} · ui/UserPage.kt")
        false
    }
    LaunchedEffect(turn, Net.online, Account.me) {
        failed = false
        if (!tried("card") { People.card(id).let { who = it; gone = it == null } }) failed = who == null
        if (who != null && !own) tried("friends") { mutual = People.mutual(id) }
    }
    LaunchedEffect(Unit) { while (true) { tried("song") { hears = People.hears(id) }; delay(60_000) } }
    LaunchedEffect(tab, turn, Net.online, Pages.stack.lastOrNull() == place) {
        when (tab) {
            "posts" -> if (!tried("posts") { posts = Feed.of(id) }) posts = posts ?: emptyList()
            "again" -> if (!tried("reposts") { again = Feed.of(id, true) }) again = again ?: emptyList()
            else -> if (!tried("playlists") { lists = People.shared(id) }) lists = lists ?: emptyList()
        }
    }
    val list = rememberLazyListState()
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch), list, PaddingValues(PAGE_SIDE, top() + 62.dp, PAGE_SIDE, dockSpace())) {
            val p = who
            if (p == null) {
                item("wait") {
                    if (gone) Note(say("Không tìm thấy người này", "This person can't be found")) else if (failed) Note(say("Không tải được. Kiểm tra mạng rồi thử lại", "Couldn't load this. Check your connection and try again")) { turn++ }
                    else Box(Modifier.fillMaxWidth().padding(top = 60.dp), Alignment.Center) { Waiting(28.dp, c.soft) }
                }
                return@LazyColumn
            }
            item("card") {
                Hero(p, own, mutual, hears, {
                    if (!mayAct()) return@Hero
                    val was = p
                    val on = !p.followed
                    who = p.copy(followed = on, followers = (p.followers + if (on) 1 else -1).coerceAtLeast(0))
                    scope.launch {
                        if (!tried("follow") { if (on) Feed.follow(id) else People.leave(id) }) {
                            who = was
                            context.toast(say("Có lỗi, thử lại sau nhé", "Something went wrong, try again later"))
                        } else launch { tried("friends") { mutual = People.mutual(id) } }
                    }
                }, {
                    val s = hears?.song
                    if (s != null) Now.play(listOf(s), 0) else context.toast(say("Người này đang không nghe nhạc", "They're not listening right now"))
                }) { context.shareText(say("${p.who.name} trên ZYX: zyx://u/$id", "${p.who.name} on ZYX: zyx://u/$id")) }
            }
            if (own) item("new") {
                Row(Modifier.padding(top = 14.dp).fillMaxWidth().height(50.dp).tap(say("Đăng bài", "New post"), 0.98f) { Pages.open(Place("compose")) }.pressed(c, RoundedCornerShape(if (c.code) 14.dp else 25.dp)).padding(8.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                    Avatar(34.dp, null)
                    Words(say("Có gì mới?", "What's new?"), 14.sp, Modifier.weight(1f), color = c.soft, weight = FontWeight.SemiBold)
                    Icon(Glyphs.pencil, 18.dp, c.soft, Modifier.padding(end = 8.dp))
                }
            }
            item("tabs") { Pick2(listOf("posts" to say("Bài đăng", "Posts"), "again" to say("Đăng lại", "Reposts"), "lists" to "Playlist"), tab, Modifier.padding(top = 18.dp, bottom = 14.dp)) { tab = it } }
            if (tab == "lists") {
                val l = lists
                if (l == null) item("lw") { Wait() } else if (l.isEmpty()) item("ln") { Note(say("Chưa chia sẻ playlist nào", "No shared playlists yet")) }
                else items(l.chunked(2), { it[0].id }) { pair ->
                    Row(Modifier.padding(bottom = 16.dp), Arrangement.spacedBy(14.dp)) {
                        for (s in pair) Column(Modifier.weight(1f).tap(s.title, 0.97f) { Pages.open(Place("shared", s.id).named(s.title, s.cover)) }.tray(c, 16.dp)) {
                            Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)).background(c.wait)) { Picture(s.cover, 544) }
                            Words(s.title, 14.sp, Modifier.padding(top = 8.dp), weight = FontWeight.Bold)
                            Words(songCount(s.count), 12.5.sp, color = c.soft)
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                val l = if (tab == "posts") posts else again
                if (l == null) item("pw") { Wait() }
                else if (l.none { it.id !in Posts.gone }) item("pn") { Note(if (tab == "posts") say("Chưa có bài đăng nào", "No posts yet") else say("Chưa đăng lại bài nào", "No reposts yet")) }
                else items(l, { "$tab:${it.id}" }) { PostCard(if (tab == "again") it.copy(repostedBy = null) else it) }
            }
        }
        ClockShade { list.far() }
        Box(Modifier.padding(top = top() + 6.dp, start = PAGE_SIDE)) { TopButton(Glyphs.back, say("Quay lại", "Back"), onBack) }
    }
}

@Composable
private fun Wait() = Box(Modifier.fillMaxWidth().padding(top = 30.dp), Alignment.Center) { Waiting(26.dp, LocalColors.current.soft) }

private const val CUT_W = 196f
private const val CUT_H = 60f

/** The card with its bottom right corner cut out for the two counts (ZYX Lab, src/components/kit/notch.ts). */
private fun cutCard(u: Float) = GenericShape { s, _ ->
    val o = 32 * u
    val r = 22 * u
    val x = s.width - CUT_W * u
    val y = s.height - CUT_H * u
    moveTo(0f, o)
    arcTo(Rect(0f, 0f, 2 * o, 2 * o), 180f, 90f, false)
    lineTo(s.width - o, 0f)
    arcTo(Rect(s.width - 2 * o, 0f, s.width, 2 * o), -90f, 90f, false)
    lineTo(s.width, y - r)
    arcTo(Rect(s.width - 2 * r, y - 2 * r, s.width, y), 0f, 90f, false)
    lineTo(x + r, y)
    arcTo(Rect(x, y, x + 2 * r, y + 2 * r), -90f, -90f, false)
    lineTo(x, s.height - r)
    arcTo(Rect(x - 2 * r, s.height - 2 * r, x, s.height), 0f, 90f, false)
    lineTo(o, s.height)
    arcTo(Rect(0f, s.height - 2 * o, 2 * o, s.height), 90f, 90f, false)
    close()
}

/** Cover, picture, name and what they hear; the counts lie in the cut corner (ZYX Lab, src/components/kit/ProfileHeroCard.tsx). */
@Composable
private fun Hero(p: Person, own: Boolean, mutual: Int?, hears: Hears?, onFollow: () -> Unit, onJoin: () -> Unit, onShare: () -> Unit) {
    val c = LocalColors.current
    val d = LocalDensity.current.density
    Box(Modifier.fillMaxWidth()) {
        Box(Modifier.matchParentSize().clip(remember(d) { cutCard(d) }).background(c.mono(Color(p.wall)))) {
            Picture(p.cover, 1080)
            Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Transparent, 0.4f to Color(0x2E000000), 1f to Color(0x9E000000))))
        }
        Column(Modifier.fillMaxWidth().padding(top = 96.dp)) {
            Column(Modifier.padding(horizontal = 18.dp)) {
                Box {
                    Box(Modifier.size(96.dp).background(Color(0xE6FFFFFF), CircleShape).padding(3.dp)) { PostFace(p.who, 90.dp) }
                    if (hears?.live == true) Spacer(Modifier.align(Alignment.BottomEnd).padding(4.dp).size(20.dp).background(Color.White, CircleShape).padding(3.dp).background(Color(0xFF35C75A), CircleShape))
                }
                Row(Modifier.padding(top = 10.dp), Arrangement.spacedBy(6.dp), Alignment.Bottom) {
                    Words(p.who.name, 26.sp, Modifier.weight(1f, false), color = Color.White, weight = FontWeight.ExtraBold)
                    if (p.who.tag.isNotEmpty()) Words("#${p.who.tag}", 16.sp, Modifier.padding(bottom = 3.dp), color = Color(0xB3FFFFFF), weight = FontWeight.SemiBold)
                }
                if (hears != null) Words(say("Đang nghe ${hears.song.title}, ${hears.song.artist}", "Listening to ${hears.song.title}, ${hears.song.artist}"), 13.sp, color = Color(0xE6FFFFFF), weight = FontWeight.Medium)
                Words(if (own || mutual == null) say("${p.posts} bài đăng", if (p.posts == 1) "1 post" else "${p.posts} posts") else say("$mutual bạn chung", if (mutual == 1) "1 mutual" else "$mutual mutuals"), 13.sp, Modifier.padding(top = 2.dp), color = Color(0xB3FFFFFF))
                Row(Modifier.padding(top = 14.dp, bottom = 16.dp).fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                    if (own) Do(say("Chia sẻ hồ sơ", "Share profile"), true, Glyphs.share, Modifier.weight(1f), onShare)
                    else {
                        Do(if (p.followed) say("Đang theo dõi", "Following") else say("Theo dõi", "Follow"), !p.followed, if (p.followed) Glyphs.tick else Glyphs.plus, Modifier.weight(1f), onFollow)
                        for ((g, name, run) in listOf(Triple(Glyphs.headphones, say("Nghe cùng", "Listen together"), onJoin), Triple(Glyphs.share, say("Chia sẻ hồ sơ", "Share profile"), onShare)))
                            Box(Modifier.size(46.dp).tap(name, onClick = run).background(Color(0x40FFFFFF), CircleShape).border(1.dp, Color(0x4DFFFFFF), CircleShape), Alignment.Center) { Icon(g, 20.dp, Color.White) }
                    }
                }
            }
            Row(Modifier.align(Alignment.End).size(CUT_W.dp, CUT_H.dp).padding(start = 12.dp, top = 8.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                for ((n, name) in listOf(p.followers to say("theo dõi", "followers"), p.following to say("đang theo", "following"))) Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Words("$n", 17.sp, weight = FontWeight.ExtraBold, align = TextAlign.Center)
                    Words(name, 11.5.sp, color = c.soft, align = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun Do(text: String, filled: Boolean, glyph: Glyph, modifier: Modifier, onTap: () -> Unit) {
    Row(modifier.height(46.dp).tap(text, 0.97f, onClick = onTap).then(if (filled) Modifier.background(Color.White, CircleShape) else Modifier.background(Color(0x29FFFFFF), CircleShape).border(1.dp, Color(0x66FFFFFF), CircleShape)), Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
        val ink = if (filled) Color(0xFF111111) else Color.White
        Icon(glyph, 17.dp, ink)
        Words(text, 15.sp, color = ink, weight = FontWeight.Bold)
    }
}

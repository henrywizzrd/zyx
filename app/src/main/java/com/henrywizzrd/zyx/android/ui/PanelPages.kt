package com.henrywizzrd.zyx.android.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.google.zxing.qrcode.encoder.Encoder
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Author
import com.henrywizzrd.zyx.android.link.Card
import com.henrywizzrd.zyx.android.link.Feed
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
private fun Portrait(who: Author?, size: Dp) {
    if (who?.avatar != null) Cover(who.avatar, size, size / 2)
    else Box(Modifier.size(size).clip(CircleShape).background(Color(who?.color ?: 0xFF8E6CF0)), Alignment.Center) { Words(who?.name.orEmpty().take(1).uppercase(), (size.value * 0.42f).sp, color = Color.White, weight = FontWeight.ExtraBold) }
}

/** The way back and the name of a page. */
@Composable
private fun PageHead(name: String, onBack: () -> Unit) = Column(Modifier.statusBarsPadding().padding(top = 6.dp, bottom = 14.dp)) {
    TopButton(Glyphs.back, say("Quay lại", "Back"), onBack)
    Words(name, 30.sp, Modifier.padding(top = 14.dp), weight = FontWeight.Bold)
}

/** Follows, reposts and comments (ZYX Lab, src/screens/NotificationsScreen.tsx); opening the page marks them read. */
@Composable
fun NewsPage(onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var list by remember { mutableStateOf<List<Feed.News>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var turn by remember { mutableIntStateOf(0) }
    LaunchedEffect(turn) {
        failed = false
        try {
            list = Feed.news()
            Feed.readAll()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            failed = list == null
            AppLog.add("feed", "notifications failed: ${e.message?.take(160)} · ui/PanelPages.kt")
        }
    }
    LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch), contentPadding = PaddingValues(PAGE_SIDE, 0.dp, PAGE_SIDE, dockSpace())) {
        item("head") { PageHead(say("Thông báo", "Notifications"), onBack) }
        val now = list
        if (failed) item("failed") { Note(say("Không tải được thông báo", "Couldn't load notifications")) { turn++ } }
        else if (now == null) item("wait") { Box(Modifier.fillMaxWidth().height(160.dp), Alignment.Center) { Waiting(26.dp, c.soft) } }
        else if (now.isEmpty()) item("none") { Note(say("Khi có người theo dõi, đăng lại hay bình luận, bạn sẽ thấy ở đây.", "Follows, reposts and comments show up here.")) }
        else items(now, { it.id }) { n ->
            val name = n.who?.name ?: "ZYX"
            var followed by remember(n.id) { mutableStateOf(n.followed) }
            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Box {
                    Portrait(n.who, 44.dp)
                    if (!n.read) Spacer(Modifier.align(Alignment.TopEnd).size(11.dp).background(c.page, CircleShape).padding(2.dp).background(Color(0xFFFF453A), CircleShape))
                }
                Column(Modifier.weight(1f)) {
                    Words(
                        when (n.kind) {
                            "follow" -> say("$name bắt đầu theo dõi bạn", "$name started following you")
                            "repost" -> say("$name đã đăng lại bài của bạn", "$name reposted your post")
                            "comment" -> if (n.text != null) say("$name bình luận: “${n.text}”", "$name commented: “${n.text}”") else say("$name đã bình luận bài của bạn", "$name commented on your post")
                            "live" -> say("$name đã mở phòng live", "$name went live")
                            else -> n.text ?: "ZYX"
                        }, 15.sp, weight = FontWeight.Medium, lines = 3,
                    )
                    Words(ago(n.at), 12.5.sp, Modifier.padding(top = 2.dp), color = c.soft)
                }
                if (n.kind == "follow" && !followed && n.who != null) Box(Modifier.height(36.dp).tap(null) {
                    followed = true
                    scope.launch {
                        try {
                            Feed.follow(n.who.id)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            followed = false
                            context.toast(say("Có lỗi, thử lại sau nhé", "Something went wrong, try again later"))
                        }
                    }
                }.background(c.accent, CircleShape).padding(horizontal = 14.dp), Alignment.Center) { Words(say("Theo dõi lại", "Follow back"), 13.sp, color = c.onAccent, weight = FontWeight.Bold) }
            }
        }
    }
}

/** A code another phone reads; the finder squares and dots are plain blocks. */
@Composable
private fun Code(text: String, side: Dp) {
    val matrix = remember(text) { Encoder.encode(text, ErrorCorrectionLevel.M).matrix }
    Spacer(Modifier.size(side).drawWithCache {
        val u = size.width / matrix.width
        val dots = Path()
        for (y in 0 until matrix.height) for (x in 0 until matrix.width) if (matrix.get(x, y).toInt() == 1) dots.addRect(Rect(Offset(x * u, y * u), Size(u + 0.4f, u + 0.4f)))
        onDrawBehind { drawPath(dots, Color(0xFF111111)) }
    })
}

/** My QR code, the friend code under it and a place for a friend's (ZYX Lab, src/components/QrSheet.tsx). */
fun openMyCode() = Popup.open { close ->
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val me = Account.me ?: return@open
    val code = "zyx/${me.username}"
    var copied by remember { mutableStateOf(false) }
    var entry by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    var found by remember { mutableStateOf<Author?>(null) }
    var added by remember { mutableStateOf(false) }
    val lost = say("Chưa tìm được. Kiểm tra mạng rồi thử lại.", "Couldn't look that up. Check your connection and try again.")
    fun work(run: suspend () -> Unit) {
        if (busy) return
        busy = true
        note = null
        scope.launch {
            try {
                run()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                note = lost
            }
            busy = false
        }
    }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 14.dp, bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val f = found
        if (f == null) {
            Box(Modifier.background(Color.White, RoundedCornerShape(34.dp)).then(if (c.dark) Modifier else Modifier.background(c.sunk, RoundedCornerShape(34.dp)).padding(1.dp).background(Color.White, RoundedCornerShape(33.dp))).padding(24.dp)) { Code("zyx://u/${me.id}", 196.dp) }
            Column(Modifier.padding(top = 18.dp).tap(code, 0.98f) {
                (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("ZYX", code))
                copied = true
            }, horizontalAlignment = Alignment.CenterHorizontally) {
                Words(code, 20.sp, weight = FontWeight.SemiBold)
                Words(note ?: if (copied) say("Đã chép mã", "Code copied") else say("Bạn bè quét mã này, hoặc nhập mã bên dưới, để kết bạn", "A friend scans this, or enters the code below, to add you"), 14.sp, Modifier.padding(top = 4.dp), color = c.soft, lines = 2, align = TextAlign.Center)
            }
            Row(Modifier.padding(top = 16.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                TextBox(entry, { entry = it.take(60) }, say("Nhập mã của bạn bè", "Enter a friend's code"), Modifier.weight(1f), last = true) {}
                Box(Modifier.size(76.dp, 54.dp).tap(null, enabled = entry.isNotBlank()) {
                    work {
                        val who = Feed.byCode(entry)
                        if (who == null) note = say("Không có ai dùng mã này.", "Nobody uses this code.") else { found = who; added = who.id == me.id }
                    }
                }.background(if (entry.isNotBlank()) c.accent else c.chosen, RoundedCornerShape(17.dp)), Alignment.Center) { if (busy) Waiting(18.dp, c.onAccent) else Words(say("Tìm", "Find"), 15.sp, color = if (entry.isNotBlank()) c.onAccent else c.soft, weight = FontWeight.SemiBold) }
            }
            Big(say("Chia sẻ", "Share"), Modifier.padding(top = 12.dp), glyph = Glyphs.share) { context.shareText(say("Nghe nhạc cùng mình trên ZYX. Mã của mình: $code", "Listen with me on ZYX. My code: $code")); close() }
        } else {
            Portrait(f, 112.dp)
            Words(if (f.tag.isNotEmpty()) "${f.name} #${f.tag}" else f.name, 20.sp, Modifier.padding(top = 16.dp), weight = FontWeight.SemiBold, align = TextAlign.Center)
            val word = note ?: if (added && f.id != me.id) say("Đã theo dõi. Khi họ theo dõi lại, hai bạn là bạn bè.", "Following. When they follow you back, you are friends.") else null
            if (word != null) Words(word, 14.sp, Modifier.padding(top = 4.dp), color = c.soft, lines = 2, align = TextAlign.Center)
            if (!added) Big(say("Kết bạn", "Add friend"), Modifier.padding(top = 18.dp), busy = busy) { work { Feed.follow(f.id); added = true } }
            Big(say("Quay lại", "Back"), Modifier.padding(top = 10.dp), filled = false) { found = null; entry = ""; note = null }
        }
    }
}

/** Where ZYX can be supported (ZYX Lab, src/screens/SupportScreen.tsx); both open in the browser. */
fun openSupport() = Popup.open { close ->
    val context = LocalContext.current
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
        Title(say("Ủng hộ ZYX", "Support ZYX"))
        Words(say("Tiền ủng hộ dùng để trả máy chủ. ZYX luôn miễn phí.", "Donations pay for the server. ZYX stays free."), 15.sp, Modifier.fillMaxWidth().padding(horizontal = 14.dp), color = LocalColors.current.soft, lines = 3, align = TextAlign.Center)
        for ((name, url) in listOf("Ko-fi" to "https://ko-fi.com/henrywizzrd", "PayPal" to "https://paypal.me/Tysonneee")) Big(name, Modifier.padding(top = 12.dp), filled = name == "Ko-fi") {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }.onFailure { context.toast(url) }
            close()
        }
    }
}

private fun partName(id: String) = when (id) {
    "mine" -> say("Playlist của bạn", "Your playlists")
    "recent" -> say("Nghe gần đây", "Recently played")
    "moment" -> say("Dành cho lúc này", "For right now")
    "trending" -> "Trending"
    "artists" -> say("Nghệ sĩ bạn nghe nhiều", "Top artists")
    "foryou" -> say("Gợi ý cho bạn", "Recommended for you")
    else -> "Playlist picks"
}

/** Which sections Home shows, and in which order. */
@Composable
fun HomeEditPage(onBack: () -> Unit) {
    val c = LocalColors.current
    val order = Kept.home
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = PAGE_SIDE, end = PAGE_SIDE, bottom = dockSpace())) {
        PageHead(say("Chỉnh Home", "Edit Home"), onBack)
        Column(Modifier.fillMaxWidth().background(c.card, RoundedCornerShape(20.dp)).padding(horizontal = 14.dp)) {
            order.forEachIndexed { i, id ->
                fun move(to: Int) = Kept.arrangeHome(order.toMutableList().apply { add(to, removeAt(i)) }, Kept.away)
                if (i > 0) Spacer(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                val on = id !in Kept.away
                Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                    Words(partName(id), 16.sp, Modifier.weight(1f).graphicsLayer { alpha = if (on) 1f else 0.5f }, weight = FontWeight.Medium)
                    for (up in listOf(true, false)) {
                        val can = if (up) i > 0 else i < order.lastIndex
                        Box(Modifier.size(40.dp, 44.dp).tap(if (up) say("Đưa lên", "Move up") else say("Đưa xuống", "Move down"), 0.88f, can) { move(if (up) i - 1 else i + 1) }, Alignment.Center) { Icon(Glyphs.arrow, 19.dp, if (can) c.soft else c.line, Modifier.graphicsLayer { rotationZ = if (up) 180f else 0f }) }
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(partName(id), on) { Kept.arrangeHome(order, if (it) Kept.away - id else Kept.away + id) }
                }
            }
        }
        Big(say("Đặt lại", "Reset"), Modifier.padding(top = 16.dp), filled = false) { Kept.arrangeHome(Kept.HOME, emptySet()) }
    }
}

/** What the account keeps in My Collection, as plain cards; the globe of ZYX Lab comes with its own batch. */
@Composable
fun CollectionPage(onBack: () -> Unit) {
    val c = LocalColors.current
    val list = Account.collection
    LaunchedEffect(Unit) { Account.readCollection() }
    LazyVerticalGrid(GridCells.Fixed(2), Modifier.fillMaxSize().nestedScroll(DockState.watch), contentPadding = PaddingValues(PAGE_SIDE, 0.dp, PAGE_SIDE, dockSpace()), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item("head", { GridItemSpan(maxLineSpan) }) { PageHead("My Collection", onBack) }
        if (list.isEmpty()) item("none", { GridItemSpan(maxLineSpan) }) { Note(say("Chưa có gì ở đây. Bộ sưu tập bạn xếp trong ZYX Lab sẽ hiện ở đây sau khi đăng nhập.", "Nothing here yet. What you placed in ZYX Lab shows up here once you sign in.")) }
        items(list.indices.toList(), { it }) { i ->
            val x = list[i]
            Column(Modifier.tap(x.title, 0.97f) { openPlaced(x) }) {
                BoxWithConstraints { if (x.kind == "liked" || x.kind == "local") ListCover(x.thumb, x.kind, maxWidth, 20.dp) else Cover(x.thumb, maxWidth, 20.dp) }
                Words(x.title, 14.5.sp, Modifier.padding(top = 8.dp), weight = FontWeight.Bold)
                if (x.sub.isNotEmpty()) Words(x.sub, 12.5.sp, color = c.soft)
            }
        }
    }
}

private fun openPlaced(x: Card) {
    val song = x.song
    when {
        song != null -> Now.play(listOf(song), 0)
        x.kind == "liked" -> Pages.open(Place("liked"))
        x.kind == "local" -> Pages.open(Place("local", x.id))
        else -> Pages.open(Place(x.kind, x.id).named(x.title, x.thumb))
    }
}

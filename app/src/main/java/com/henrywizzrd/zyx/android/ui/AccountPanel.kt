package com.henrywizzrd.zyx.android.ui

import androidx.compose.ui.graphics.compositeOver
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import com.henrywizzrd.zyx.android.link.Feed
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Answer
import com.henrywizzrd.zyx.android.link.Bringing
import com.henrywizzrd.zyx.android.link.Import
import com.henrywizzrd.zyx.android.link.Step
import kotlinx.coroutines.launch
import java.util.Locale

/** The account panel: opened, the whole app is pushed to the left and keeps a strip with round corners (ZYX Lab, DrawerPush in src/components/AccountDrawer.tsx). */
object Drawer {
    var up by mutableStateOf(false)
    internal val x = Animatable(0f).apply { updateBounds(0f, 1f) } // 0 = closed, 1 = open

    /** Closes, then goes on: pages open under it. */
    fun then(go: () -> Unit) {
        up = false
        go()
    }
}

@Composable
fun DrawerPush(app: @Composable BoxScope.() -> Unit) = BoxWithConstraints(Modifier.fillMaxSize().background(LocalColors.current.card)) {
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val wide = minOf(330.dp, maxWidth * 0.84f)
    val seen by remember { derivedStateOf { Drawer.x.value > 0f } }
    LaunchedEffect(Drawer.up) { Drawer.x.animateTo(if (Drawer.up) 1f else 0f, spring(1f, 380f)) }
    // a pull to the right closes it, wherever it starts
    val pull = Modifier.pointerInput(Unit) {
        val speed = VelocityTracker()
        fun end() {
            val v = speed.calculateVelocity().x
            Drawer.up = !(v > 700.dp.toPx() || Drawer.x.value < 0.7f)
            scope.launch { Drawer.x.animateTo(if (Drawer.up) 1f else 0f, spring(1f, 380f)) }
        }
        detectHorizontalDragGestures(onDragStart = { speed.resetTracking() }, onDragEnd = { end() }, onDragCancel = { end() }) { change, by ->
            speed.addPointerInputChange(change)
            change.consume()
            scope.launch { Drawer.x.snapTo(Drawer.x.value - by / wide.toPx()) }
        }
    }
    if (seen) Box(Modifier.align(Alignment.CenterEnd).width(wide).fillMaxHeight().graphicsLayer { translationX = (1f - Drawer.x.value) * size.width }.then(pull)) { AccountPanel() }
    Box(
        Modifier.fillMaxSize().graphicsLayer {
            val v = Drawer.x.value
            translationX = -v * wide.toPx()
            val r = 34.dp * (v * 6f).coerceAtMost(1f)
            shape = RoundedCornerShape(topEnd = r, bottomEnd = r)
            clip = v > 0f
        }.background(c.page),
    ) {
        app()
        if (seen) Spacer(Modifier.fillMaxSize().graphicsLayer { alpha = Drawer.x.value }.background(Color.Black.copy(alpha = if (c.dark) 0.28f else 0.12f)).then(pull).pointerInput(Unit) { detectTapGestures { Drawer.up = false } })
    }
    BackHandler(Drawer.up && Popup.body == null) { Drawer.up = false }
}

/** What the panel holds: the order and the drawings of ZYX Lab (src/components/AccountDrawer.tsx, drawer/visuals.tsx). */
@Composable
private fun AccountPanel() {
    val c = LocalColors.current
    val me = Account.me
    val s = rememberStreak()
    LaunchedEffect(me) {
        Feed.countNews()
        Account.readCollection()
    }
    BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        val room = maxHeight
        // the two rows of tiles share what the rest leaves
        val row = ((room.value - 36 - 58 - 48 - 100 - 58 - 3 * 42 - 72) / 2).coerceIn(80f, 120f)
        val k = ((row - 58) / 52).coerceIn(0.4f, 1f)
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = room).padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 14.dp), Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Box(Modifier.tap(say("Xem hồ sơ", "View profile")) { Drawer.then { Tabs.go(Tab.Library) } }) { Avatar(58.dp, s.ring) }
                    Column(Modifier.weight(1f)) {
                        val looks = Account.looks
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Words(looks?.name ?: me?.username ?: say("Khách", "Guest"), 20.sp, Modifier.weight(1f, false), weight = FontWeight.Bold)
                            if (looks != null) Words("#${looks.tag}", 14.sp, color = c.soft, weight = FontWeight.Medium)
                        }
                        Row(Modifier.padding(top = 3.dp), Arrangement.spacedBy(14.dp)) {
                            if (me != null) Words(say("Xem hồ sơ", "View profile"), 14.sp, Modifier.tap(null) { Drawer.then { Tabs.go(Tab.Library) } }, color = c.soft)
                            else Words(say("Đăng nhập", "Sign in"), 14.sp, Modifier.tap(null) { Drawer.then { Pages.open(Place("signin")) } }, color = c.accent, weight = FontWeight.SemiBold)
                            Words(say("Chuỗi ${s.now} ngày", "${s.now}-day streak"), 14.sp, Modifier.tap(null) { openStreak() })
                        }
                    }
                }
                Row(Modifier.padding(bottom = 10.dp), Arrangement.spacedBy(10.dp)) {
                    Mini(Glyphs.bell, say("Thông báo", "Notifications"), Feed.unread > 0) { Drawer.then { if (mayAct()) Pages.open(Place("news")) } }
                    Mini(Glyphs.qr, say("Mã QR của tôi", "My QR code"), false) { if (me == null) Drawer.then { mayAct() } else openMyCode() }
                }
            }
            val held = Account.collection.size
            Column(Modifier.padding(bottom = 10.dp).fillMaxWidth().tap("My Collection", 0.98f) { Drawer.then { Pages.open(Place("collection")) } }.background(faint(c), RoundedCornerShape(22.dp)).padding(horizontal = 14.dp, vertical = 13.dp), Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Words("My Collection", 15.sp, Modifier.weight(1f), weight = FontWeight.SemiBold)
                    Words(say("$held / $PLACES chỗ", "$held of $PLACES places"), 13.sp, color = c.soft)
                }
                // one dot per place, lit when it holds something
                Spacer(Modifier.fillMaxWidth().height(44.dp).drawBehind {
                    val step = size.width / 28
                    for (i in 0 until PLACES) drawCircle(if (i < held) c.text else c.text.copy(alpha = 0.2f), (if (i < held) 3.4.dp else 2.6.dp).toPx(), Offset((i % 28 + 0.5f) * step, (i / 28 + 0.5f) * 11.dp.toPx()))
                })
            }
            Column(Modifier.padding(bottom = 10.dp), Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Tile(say("Giao diện", "Theme"), if (c.dark) say("Mặc định, tối", "Default, dark") else say("Mặc định, sáng", "Default, light"), row.dp, { ThemePicture(k) }) { openShades() }
                    val heard = Library.recent
                    Tile(say("Lịch sử", "History"), heard.firstOrNull()?.title ?: say("Những gì bạn đã nghe", "What you played"), row.dp, { HistoryPicture(k, heard.mapNotNull { it.thumb }.distinct().take(3)) }) { Drawer.then { Pages.open(Place("history")) } }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val step = Import.step
                    Tile(say("Nhập playlist", "Import"), if (step is Step.Matching) "${step.done}/${step.total}" else say("Từ ứng dụng khác", "From other apps"), row.dp, { ImportPicture(k) }) { Drawer.then { Pages.open(Place("import")) } }
                    val n = Kept.home.count { it !in Kept.away }
                    Tile(say("Chỉnh Home", "Edit Home"), say("Đang hiện $n mục", "$n sections shown"), row.dp, { HomePicture(k) }) { Drawer.then { Pages.open(Place("home")) } }
                }
            }
            Row(Modifier.padding(bottom = 10.dp).fillMaxWidth().height(60.dp).tap(say("Ủng hộ ZYX", "Support ZYX"), 0.98f) { openSupport() }.background(c.accent, RoundedCornerShape(20.dp)).padding(horizontal = 14.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Icon(Glyphs.heart, 22.dp, c.onAccent)
                Column {
                    Words(say("Ủng hộ ZYX", "Support ZYX"), 15.sp, color = c.onAccent, weight = FontWeight.SemiBold)
                    Words(say("Giúp ZYX chạy tiếp", "Keep ZYX going"), 12.sp, color = c.onAccent)
                }
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                Line(say("Quốc gia", "Country"), countryName(Kept.country)) { openCountries() }
                Row(Modifier.fillMaxWidth().height(42.dp), Arrangement.spacedBy(18.dp), Alignment.CenterVertically) {
                    Words(say("Ngôn ngữ", "Language"), 15.sp, Modifier.weight(1f), weight = FontWeight.Medium)
                    for ((id, name) in listOf("vi" to "Tiếng Việt", "en" to "English")) {
                        val on = say("vi", "en") == id
                        Box(Modifier.fillMaxHeight().tap(name, 0.96f) { Kept.speak(id) }.drawBehind { if (on) drawRoundRect(c.accent, Offset(0f, size.height - 9.dp.toPx()), Size(size.width, 2.dp.toPx()), CornerRadius(1.dp.toPx())) }, Alignment.Center) {
                            Words(name, 15.sp, color = if (on) c.text else c.soft, weight = if (on) FontWeight.SemiBold else FontWeight.Normal)
                        }
                    }
                }
                Line(say("Cài đặt", "Settings"), "") { Drawer.then { Pages.open(Place("settings")) } }
            }
        }
    }
}

private const val PLACES = 112
private fun faint(c: Colors) = c.text.copy(alpha = if (c.dark) 0.08f else 0.055f)

@Composable
private fun RowScope.Mini(glyph: Glyph, name: String, alert: Boolean, onTap: () -> Unit) {
    val c = LocalColors.current
    Box(Modifier.weight(1f).height(46.dp).tap(name, 0.97f, onClick = onTap).background(faint(c), RoundedCornerShape(22.dp)).padding(horizontal = 12.dp)) {
        Row(Modifier.fillMaxSize(), Arrangement.spacedBy(7.dp), Alignment.CenterVertically) {
            Icon(glyph, 18.dp, c.text)
            Words(name, 13.sp, weight = FontWeight.SemiBold)
        }
        if (alert) Spacer(Modifier.align(Alignment.TopEnd).padding(top = 9.dp).size(7.dp).background(Color(0xFFFF453A), CircleShape))
    }
}

@Composable
private fun RowScope.Tile(name: String, sub: String, tall: Dp, picture: @Composable () -> Unit, onTap: () -> Unit) {
    val c = LocalColors.current
    Column(Modifier.weight(1f).height(tall).tap("$name, $sub", 0.97f, onClick = onTap).background(faint(c), RoundedCornerShape(22.dp)).padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 11.dp)) {
        Box(Modifier.weight(1f), Alignment.TopStart) { picture() }
        Words(name, 15.sp, weight = FontWeight.SemiBold)
        Words(sub, 12.sp, color = c.soft)
    }
}

/** The app as it looks now on a small screen, two more behind it. */
@Composable
private fun ThemePicture(k: Float) {
    val c = LocalColors.current
    val card = if (c.dark) Color(0xFF3A3B42) else Color(0xFFD9DADF)
    Spacer(Modifier.size(62.dp * k, 52.dp * k).drawBehind {
        val u = size.width / 62f
        fun box(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color) = drawRoundRect(color, Offset(x * u, y * u), Size(w * u, h * u), CornerRadius(r * u))
        box(30f, 8f, 30f, 38f, 6f, c.text.copy(alpha = 0.17f))
        box(16f, 4f, 34f, 45f, 7f, c.text.copy(alpha = 0.32f))
        box(0f, 0f, 40f, 52f, 9f, c.text)
        box(2f, 2f, 36f, 48f, 7f, c.page)
        box(7f, 8f, 17f, 4f, 2f, c.text)
        box(7f, 16f, 12f, 12f, 3f, card)
        box(21f, 16f, 12f, 12f, 3f, card)
        box(7f, 31f, 26f, 5f, 2.5f, card)
        box(7f, 40f, 26f, 6f, 3f, c.accent)
    })
}

/** The last three covers, the newest in front. */
@Composable
private fun HistoryPicture(k: Float, covers: List<String>) {
    val c = LocalColors.current
    val s = 52.dp * k
    val step = 30.dp * k
    Box { for (i in 2 downTo 0) Box(Modifier.padding(start = step * i).then(if (i < 2) Modifier.background(faint(c).compositeOver(c.card), RoundedCornerShape(12.dp * k)).padding(end = 3.dp) else Modifier)) {
        val at = covers.getOrNull(i)
        if (at != null) Cover(at, s, 10.dp * k) else Spacer(Modifier.size(s).background(c.text.copy(alpha = if (i == 1) 0.32f else 0.17f), RoundedCornerShape(10.dp * k)))
    } }
}

/** A short list, as a playlist from another app. */
@Composable
private fun ImportPicture(k: Float) {
    val c = LocalColors.current
    Column(verticalArrangement = Arrangement.spacedBy(5.dp * k)) {
        listOf(52, 38, 46).forEachIndexed { i, w ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp * k), verticalAlignment = Alignment.CenterVertically) {
                val at = Library.playlists.getOrNull(i)?.thumb
                if (at != null) Cover(at, 14.dp * k, 3.dp) else Spacer(Modifier.size(14.dp * k).background(c.text.copy(alpha = 0.32f), RoundedCornerShape(3.dp)))
                Spacer(Modifier.size(w.dp * k, 5.dp * k).background(c.text.copy(alpha = 0.32f), CircleShape))
            }
        }
    }
}

/** Home, with one section being moved. */
@Composable
private fun HomePicture(k: Float) {
    val c = LocalColors.current
    Spacer(Modifier.size(70.dp * k, 52.dp * k).drawBehind {
        val u = size.width / 70f
        fun box(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color) = drawRoundRect(color, Offset(x * u, y * u), Size(w * u, h * u), CornerRadius(r * u))
        val m = c.text.copy(alpha = 0.32f)
        box(0f, 0f, 66f, 10f, 3f, m)
        box(0f, 14f, 31f, 16f, 4f, m)
        rotate(5f, Offset(52 * u, 19 * u)) { box(37f, 11f, 31f, 16f, 4f, c.accent) }
        for (x in listOf(0f, 23f, 46f)) box(x, 34f, 20f, 18f, 4f, m)
    })
}

fun openShades() = openChoice(say("Giao diện", "Theme"), listOf("" to say("Theo điện thoại", "As the phone"), "light" to say("Sáng", "Light"), "dark" to say("Tối", "Dark")), Kept.shade) { Kept.shadeIn(it) }

fun askSignOut() = openConfirm(say("Đăng xuất?", "Sign out?"), say("Bài hát, playlist và nhạc đã tải vẫn ở lại máy này.", "Songs, playlists and downloads stay on this phone."), say("Ở lại", "Stay"), say("Đăng xuất", "Sign out")) { Account.signOut() }

private fun days(n: Int) = say("$n ngày", if (n == 1) "1 day" else "$n days")

@Composable
private fun Line(name: String, value: String, onTap: () -> Unit) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().height(42.dp).tap(null, 0.98f, onClick = onTap), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Words(name, 15.sp, Modifier.weight(1f), weight = FontWeight.Medium)
        if (value.isNotEmpty()) Words(value, 14.5.sp, color = c.soft) else Icon(Glyphs.forward, 16.dp, c.soft)
    }
}

@Composable
private fun Week(week: List<Boolean>, modifier: Modifier) {
    val c = LocalColors.current
    Row(modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        val names = if (say("vi", "en") == "vi") listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN") else listOf("M", "T", "W", "T", "F", "S", "S")
        week.forEachIndexed { i, on ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(28.dp).background(if (on) Color(0xFFFF9500) else c.wait, CircleShape), Alignment.Center) { if (on) Icon(Glyphs.tick, 15.dp, Color.White) }
                Words(names[i], 11.5.sp, Modifier.padding(top = 5.dp), color = c.soft)
            }
        }
    }
}

private fun ringName(id: String) = when (id) {
    "ice" -> say("Băng", "Ice")
    "neon" -> "Neon"
    "rainbow" -> say("Cầu vồng", "Rainbow")
    "gold" -> say("Vàng", "Gold")
    else -> say("Kim cương", "Diamond")
}

private fun openStreak() = Popup.open {
    val c = LocalColors.current
    val s = rememberStreak()
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 18.dp)) {
        Words(days(s.now), 30.sp, weight = FontWeight.ExtraBold)
        Words(
            when {
                s.today -> say("Hôm nay đã tính rồi", "Today counts already")
                s.now > 0 -> say("Nghe một bài hôm nay để giữ chuỗi", "Play a song today to keep it going")
                else -> say("Nghe một bài để bắt đầu chuỗi mới", "Play a song to start a new streak")
            }, 15.sp, Modifier.padding(top = 2.dp), color = c.soft,
        )
        Week(s.week, Modifier.padding(top = 18.dp))
        Row(Modifier.padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Words(say("Dài nhất", "Longest"), 15.sp, Modifier.weight(1f), color = c.soft)
            Words(days(s.best), 15.sp, weight = FontWeight.SemiBold)
        }
        Words(say("Viền ảnh đại diện", "Rings for your picture"), 15.sp, Modifier.padding(top = 18.dp, bottom = 10.dp), weight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            for ((id, need) in com.henrywizzrd.zyx.android.play.Streak.RINGS) Column(Modifier.graphicsLayer { alpha = if (s.best >= need) 1f else 0.35f }, horizontalAlignment = Alignment.CenterHorizontally) {
                Avatar(50.dp, id)
                Words(ringName(id), 11.5.sp, Modifier.padding(top = 6.dp), weight = FontWeight.Medium)
                Words(days(need), 11.sp, color = c.soft)
            }
        }
    }
}

fun openCountries() = Popup.open { close ->
    val c = LocalColors.current
    var find by remember { mutableStateOf("") }
    val all = remember { Locale.getISOCountries().map { it to countryName(it) }.sortedWith(compareBy(java.text.Collator.getInstance()) { it.second }) }
    val shown = remember(find) { all.filter { find.isBlank() || it.second.contains(find.trim(), true) || it.first.equals(find.trim(), true) } }
    Column(Modifier.padding(horizontal = 16.dp)) {
        Title(say("Bạn nghe nhạc ở đâu?", "Where are you listening?"))
        Words(say("Dùng cho bảng xếp hạng và playlist gợi ý.", "Used for the charts and suggested playlists."), 14.sp, Modifier.fillMaxWidth().padding(bottom = 12.dp), color = c.soft, align = TextAlign.Center)
        FindField(find, say("Tìm quốc gia", "Search a country"), { find = it }, Modifier.fillMaxWidth(), c.wait)
        LazyColumn(Modifier.padding(top = 6.dp, bottom = 10.dp).height(360.dp)) {
            items(shown, { it.first }) { (code, name) ->
                Row(Modifier.fillMaxWidth().height(48.dp).tap(null, 0.98f) { Kept.chooseCountry(code); close() }, verticalAlignment = Alignment.CenterVertically) {
                    Words(name, 16.sp, Modifier.weight(1f), color = if (code == Kept.country) c.accent else c.text, weight = FontWeight.Medium)
                    if (code == Kept.country) Icon(Glyphs.tick, 20.dp, c.accent)
                }
            }
        }
    }
}

fun openNames() = Popup.open { close ->
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val was = Account.looks
    var name by remember { mutableStateOf(was?.name ?: Account.me?.username.orEmpty()) }
    var tag by remember { mutableStateOf(was?.tag ?: Account.me?.username.orEmpty()) }
    var fault by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
        Title(say("Tên hiển thị và tag", "Name and tag"))
        TextBox(name, { name = it.take(30); fault = null }, say("Tên", "Name"), Modifier.padding(top = 16.dp))
        TextBox(tag, { t -> tag = t.filter { it.isLetterOrDigit() || it == '_' || it == '.' }.take(20); fault = null }, "Tag", Modifier.padding(top = 10.dp))
        fault?.let { Words(it, 14.sp, Modifier.padding(top = 10.dp), color = RED, lines = 2) }
        Big(say("Lưu", "Save"), Modifier.padding(top = 16.dp), busy = busy) {
            if (name.isBlank() || tag.isBlank()) {
                fault = say("Tên và tag không được để trống", "Name and tag can't be empty")
                return@Big
            }
            busy = true
            scope.launch {
                val a = Account.rename(name.trim(), tag.trim())
                busy = false
                if (a == Answer.Ok) {
                    context.toast(say("Đã lưu", "Saved"))
                    close()
                } else fault = if (a == Answer.Taken) say("Đã có người dùng tên và tag này, đổi tag khác nhé", "Someone already has this name and tag, try another tag") else faultOf(a)
            }
        }
    }
}

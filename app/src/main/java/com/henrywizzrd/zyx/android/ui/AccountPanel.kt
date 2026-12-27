package com.henrywizzrd.zyx.android.ui

import androidx.compose.ui.graphics.compositeOver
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

/** The panel behind the picture at the top right (ZYX Lab, src/components/AccountDrawer.tsx). */
@Composable
fun AccountPanel(close: () -> Unit) {
    val c = LocalColors.current
    val me = Account.me
    val s = rememberStreak()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().navigationBarsPadding().padding(16.dp, 18.dp), Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            Avatar(58.dp, s.ring)
            Column(Modifier.weight(1f)) {
                val looks = Account.looks
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Words(looks?.name ?: me?.username ?: say("Khách", "Guest"), 20.sp, Modifier.weight(1f, false), weight = FontWeight.Bold)
                    if (looks != null) Words("#${looks.tag}", 14.sp, color = c.soft, weight = FontWeight.Medium)
                }
                Row(Modifier.padding(top = 3.dp), Arrangement.spacedBy(14.dp)) {
                    Words(if (me != null) say("Xem hồ sơ", "View profile") else say("Chưa đăng nhập", "Not signed in"), 14.sp, if (me != null) Modifier.tap(null) { close(); Tabs.go(Tab.Library) } else Modifier, color = c.soft)
                    Words(say("Chuỗi ${s.now} ngày", "${s.now} day streak"), 14.sp, Modifier.tap(null) { openStreak() })
                }
            }
        }
        if (me == null) Column(Modifier.fillMaxWidth().background(c.wait, RoundedCornerShape(22.dp)).padding(16.dp)) {
            Words(say("Playlist, bài đã thích và chuỗi ngày nghe đi theo tài khoản của bạn.", "Your playlists, likes and streak follow your account."), 14.5.sp, color = c.soft, lines = 3)
            Big(say("Đăng nhập", "Sign in"), Modifier.padding(top = 14.dp)) { close(); Pages.open(Place("signin")) }
        }

        // the streak: this week, and how far to the next ring
        Column(Modifier.fillMaxWidth().tap(null, 0.98f) { openStreak() }.background(c.wait, RoundedCornerShape(22.dp)).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Words(say("Chuỗi ngày nghe", "Listening streak"), 15.sp, Modifier.weight(1f), weight = FontWeight.SemiBold)
                Words(days(s.now), 15.sp, weight = FontWeight.Bold)
            }
            Week(s.week, Modifier.padding(top = 12.dp))
        }

        val heard = Library.recent
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val covers = heard.mapNotNull { it.thumb }.distinct().take(3)
            Tile(say("Lịch sử", "History"), heard.firstOrNull()?.title ?: say("Những gì bạn đã nghe", "What you have played"), Modifier.weight(1f), {
                // three covers, each lying over the next
                Box { for (i in 2 downTo 0) Box(Modifier.padding(start = 30.dp * i).background(if (i < 2) tile(c) else Color.Transparent, RoundedCornerShape(12.dp)).padding(end = if (i < 2) 3.dp else 0.dp)) {
                    val at = covers.getOrNull(i)
                    if (at != null) Cover(at, 50.dp, 10.dp) else Spacer(Modifier.size(50.dp).background(c.text.copy(alpha = if (i == 1) 0.32f else 0.17f), RoundedCornerShape(10.dp)))
                } }
            }) { close(); Pages.open(Place("history")) }
            val step = Import.step
            Tile(say("Nhập playlist", "Import"), if (step is Step.Matching) "${step.done}/${step.total}" else say("Từ ứng dụng khác", "From other apps"), Modifier.weight(1f), {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(52.dp, 38.dp, 46.dp).forEachIndexed { i, w ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            val at = Library.playlists.getOrNull(i)?.thumb
                            if (at != null) Cover(at, 14.dp, 3.dp) else Spacer(Modifier.size(14.dp).background(c.text.copy(alpha = 0.32f), RoundedCornerShape(3.dp)))
                            Spacer(Modifier.size(w, 5.dp).background(c.text.copy(alpha = 0.32f), CircleShape))
                        }
                    }
                }
            }) { close(); Pages.open(Place("import")) }
        }

        Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            Line(say("Quốc gia", "Country"), Locale.Builder().setRegion(Kept.country).build().displayCountry) { openCountries() }
            if (me != null) {
                Line(say("Tên hiển thị và tag", "Name and tag"), "") { openNames() }
                Line(
                    say("Lấy lại thư viện", "Get the library back"),
                    when (Account.bringing) {
                        Bringing.Going -> say("Đang lấy…", "Working…")
                        Bringing.Failed -> say("Chưa được, thử lại", "Failed, try again")
                        Bringing.Empty -> say("Chưa có bản sao", "No copy yet")
                        Bringing.Done -> say("Đã xong", "Done")
                        Bringing.No -> ""
                    },
                ) { Account.bring(true) }
            }
            Line(nameOf(Tab.Settings), "") { close(); Tabs.go(Tab.Settings) }
        }
        val got = Account.brought
        if (me != null && got != null && Account.bringing == Bringing.Done) Words(
            say("Đã thêm ${got.playlists} playlist, ${got.liked} bài thích và ${got.plays} lượt nghe.", "Added ${got.playlists} playlists, ${got.liked} liked songs and ${got.plays} plays."),
            13.sp, Modifier.padding(horizontal = 6.dp), color = c.soft, lines = 2,
        )
        if (me != null) {
            Words(
                say("Bản thử này chỉ đọc thư viện từ tài khoản. Playlist tạo ở đây chưa được lưu lên.", "This trial build only reads your account's library. Playlists made here are not saved to it yet."),
                13.sp, Modifier.padding(horizontal = 6.dp), color = c.soft, lines = 3,
            )
            Box(Modifier.fillMaxWidth().height(48.dp).tap(null, 0.98f) {
                askSignOut()
            }, Alignment.Center) { Words(say("Đăng xuất", "Sign out"), 15.5.sp, color = RED, weight = FontWeight.SemiBold) }
        }
    }
}

fun askSignOut() = openConfirm(say("Đăng xuất?", "Sign out?"), say("Bài hát, playlist và nhạc đã tải vẫn ở lại máy này.", "Songs, playlists and downloads stay on this phone."), say("Ở lại", "Stay"), say("Đăng xuất", "Sign out")) { Account.signOut() }

private fun days(n: Int) = say("$n ngày", if (n == 1) "1 day" else "$n days")

/** The tiles' colour with nothing shining through, for what covers something else on them. */
private fun tile(c: Colors) = c.wait.compositeOver(c.card)

@Composable
private fun Tile(name: String, sub: String, modifier: Modifier, picture: @Composable () -> Unit, onTap: () -> Unit) {
    val c = LocalColors.current
    Column(modifier.height(120.dp).tap(name, 0.97f, onClick = onTap).background(c.wait, RoundedCornerShape(22.dp)).padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 11.dp)) {
        Box(Modifier.weight(1f), Alignment.TopStart) { picture() }
        Words(name, 15.sp, weight = FontWeight.SemiBold)
        Words(sub, 12.sp, color = c.soft)
    }
}

@Composable
private fun Line(name: String, value: String, onTap: () -> Unit) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().height(48.dp).tap(null, 0.98f, onClick = onTap), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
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
    val all = remember { Locale.getISOCountries().map { it to Locale.Builder().setRegion(it).build().displayCountry }.sortedWith(compareBy(java.text.Collator.getInstance()) { it.second }) }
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

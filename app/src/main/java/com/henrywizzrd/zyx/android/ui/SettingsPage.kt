package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.platform.LocalDensity
import java.util.Locale
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Bringing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.BuildConfig
import com.henrywizzrd.zyx.android.link.Update
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.log.Report
import com.henrywizzrd.zyx.android.log.Stutter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Settings (ZYX Lab, src/screens/SettingsScreen.tsx), with the rows this app can already do. */
@Composable
fun SettingsPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var frames by remember { mutableStateOf("") }
    var looked by remember { mutableStateOf<String?>(null) }
    var mailed by remember { mutableStateOf<String?>(null) }
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            val all = Stutter.totalFrames
            frames = if (all < 100) say("Dùng app một lúc rồi quay lại đây", "Use the app for a while, then come back")
            else say("%.1f%% khung hình trễ (%d trên %d)", "%.1f%% of frames late (%d of %d)").format(Stutter.totalLate * 100f / all, Stutter.totalLate, all)
            delay(2000)
        }
    }
    val scroll = rememberScrollState()
    val c = LocalColors.current
    val ink = c.ink
    val bar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val s = paperScale()
    // Paper: the page's name lies on the picture, the profile on the first sheet under it
    val dy = bar + 14.dp - (HOME_TOP * s).dp
    if (ink != null) PageScene("search", { scroll.value.toFloat() }, with(LocalDensity.current) { dy.toPx() }, { Pages.stack.lastOrNull()?.kind == "settings" })
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().nestedScroll(DockState.watch).verticalScroll(scroll).statusBarsPadding().padding(horizontal = 16.dp).padding(top = 6.dp, bottom = dockSpace())) {
            if (ink != null) Row(Modifier.height((240 * s).dp + dy - bar - 6.dp), Arrangement.spacedBy(12.dp)) {
                TopButton(Glyphs.back, say("Quay lại", "Back"), onBack)
                Words(say("Cài đặt", "Settings"), 26.sp, Modifier.padding(top = 4.dp), ink.deepInk, FontWeight.SemiBold)
            } else if (c.code) Row(Modifier.padding(bottom = 14.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                TopButton(Glyphs.back, say("Quay lại", "Back"), onBack)
                Words(say("Cài đặt", "Settings"), 26.sp, weight = FontWeight.SemiBold)
            } else {
            Box(Modifier.padding(bottom = 14.dp)) { TopButton(Glyphs.back, say("Quay lại", "Back"), onBack) }
            Words(say("Cài đặt", "Settings"), 30.sp, Modifier.padding(bottom = 14.dp), weight = FontWeight.Bold)
            }
            Me()
            Looks()
            Group(say("Chung", "General")) {
                Line(Glyphs.language, say("Ngôn ngữ", "Language"), first = true, end = { Tongues() })
                val ticks = say("Rung khi chạm", "Haptics")
                Line(Glyphs.phone, ticks, end = { Switch(ticks, Kept.buzz) { Kept.switchBuzz(it) } })
                Line(Glyphs.download, say("Nhập playlist", "Import playlists")) { Pages.open(Place("import")) }
                Line(Glyphs.calendar, say("Bảo tàng của bạn", "Your Museum")) { Pages.open(Place("museum")) }
                Line(Glyphs.stats, say("Thống kê nghe nhạc", "Listening stats")) { Pages.open(Place("stats")) }
                Line(Glyphs.time, say("Lịch sử nghe", "Listening history")) { Pages.open(Place("history")) }
                Line(Glyphs.globe, say("Quốc gia", "Country"), countryName(Kept.country)) { openCountries() }
            }
            Group(null) {
                val docks = mapOf("apple" to "Apple", "zyx" to "ZYX", "bar" to say("Thanh", "Bar"))
                Line(Glyphs.phone, "Dock", docks[Kept.dock].orEmpty(), first = true) { Pages.open(Place("dock")) }
                Line(Glyphs.spark, say("Icon app", "App icon")) { Pages.open(Place("icon")) }
                Line(Glyphs.home, say("Widget màn hình chính", "Home screen widgets")) { Pages.open(Place("widgets")) }
            }
            Group(say("Riêng tư", "Privacy"), say("Khi không lưu lịch sử, bài bạn nghe không vào Nghe gần đây, thống kê và chuỗi ngày. Báo cáo gồm kiểu máy, số lần lỗi và nhật ký của ngày app bị văng hoặc bị đứng.", "While history is paused, songs you play stay out of Recently played, the counts and your streak. Reports hold the phone model, counts, and the log of a day the app crashed or froze.")) {
                val name = say("Gửi dữ liệu chẩn đoán", "Send diagnostics")
                val quiet = say("Không lưu lịch sử nghe", "Pause listening history")
                Line(Glyphs.unseen, quiet, first = true, end = { Switch(quiet, Kept.paused) { Kept.pause(it) } })
                val hearing = say("Cho xem bài đang nghe", "Show what I'm playing")
                Line(Glyphs.live, hearing, end = { Switch(hearing, Kept.shown) { Kept.showHearing(it) } })
                Line(Glyphs.bug, name, end = { Switch(name, Kept.report) { Kept.switchReport(it) } })
            }
            Group(say("Cập nhật", "Updates"), "ZYX Android ${BuildConfig.VERSION_NAME}, ${BuildConfig.COMMIT}. $frames") {
                val fresh = Update.fresh
                if (fresh != null) Line(
                    Glyphs.update, say("Cập nhật lên ${fresh.name}", "Update to ${fresh.name}"),
                    when (Update.stage) { Update.Stage.Fetching -> say("Đang tải", "Fetching"); Update.Stage.Installing -> say("Đang cài", "Installing"); else -> "" }, first = true,
                ) { scope.launch { if (Update.fetch(context)) Update.install(context, true) } }
                else Line(Glyphs.update, say("Kiểm tra bản mới", "Check for updates"), looked ?: BuildConfig.VERSION_NAME, first = true) {
                    looked = say("Đang tìm…", "Looking…")
                    scope.launch {
                        val answered = Update.look(true)
                        looked = if (Update.fresh != null) null else if (answered) say("Đã mới nhất", "Up to date") else say("Thử lại sau nhé", "Try again later")
                    }
                }
            }
            Group(null) {
                if (!Update.allowed(context)) Line(Glyphs.download, say("Cho ZYX tự cập nhật", "Let ZYX renew itself"), first = true) { Update.askLeave(context) }
                Line(Glyphs.mail, say("Gửi nhật ký hôm nay", "Send today's log"), mailed.orEmpty(), first = Update.allowed(context)) {
                    mailed = say("Đang gửi…", "Sending…")
                    scope.launch {
                        mailed = when (Report.mail()) {
                            Report.Sent.Yes -> say("Đã gửi", "Sent")
                            Report.Sent.TooMany -> say("Mai gửi tiếp nhé", "Again tomorrow")
                            Report.Sent.No -> say("Chưa gửi được", "Not sent")
                        }
                    }
                }
                Line(Glyphs.bug, say("Xem nhật ký", "Read the log")) { Pages.open(Place("log")) }
                Line(Glyphs.copy, say("Chép nhật ký hôm nay", "Copy today's log"), if (copied) say("Đã chép", "Copied") else "") {
                    scope.launch {
                        val text = withContext(Dispatchers.IO) { AppLog.days().firstOrNull()?.let(Report::text).orEmpty().takeLast(200_000) }
                        (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("ZYX log", text))
                        copied = true
                    }
                }
            }
            if (Account.me != null) Group(say("Tài khoản", "Account"), say("Bản thử này chỉ đọc thư viện từ tài khoản. Playlist tạo ở đây chưa được lưu lên.", "This trial build only reads your account's library. Playlists made here are not saved to it yet.")) {
                Line(
                    Glyphs.cloud, say("Lấy lại thư viện", "Get the library back"),
                    when (Account.bringing) {
                        Bringing.Going -> say("Đang lấy…", "Working…")
                        Bringing.Failed -> say("Chưa được, thử lại", "Failed, try again")
                        Bringing.Empty -> say("Chưa có bản sao", "No copy yet")
                        Bringing.Done -> say("Đã xong", "Done")
                        Bringing.No -> ""
                    }, first = true,
                ) { Account.bring(true) }
            }
            if (Account.me != null) Group(null) { Line(Glyphs.leave, say("Đăng xuất", "Sign out"), first = true, color = RED) { askSignOut() } }
        }
        ClockShade(true) { scroll.value }
    }
}

/** Who is signed in; a tap opens Library, where the profile is. */
@Composable
private fun Me() {
    val c = LocalColors.current
    val looks = Account.looks
    val me = Account.me
    val s = rememberStreak()
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Row(Modifier.weight(1f).tap(null, 0.98f) { Tabs.go(Tab.Library) }, Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Avatar(52.dp, Kept.worn)
            Column(Modifier.weight(1f)) {
                Words(looks?.name ?: me?.username ?: say("Khách", "Guest"), 18.sp, weight = FontWeight.SemiBold)
                val streak = if (s.now > 0) say("chuỗi ${s.now} ngày", "${s.now} day streak") else ""
                Words(listOf(if (looks != null) "#${looks.tag}" else if (me == null) say("Đang dùng chế độ Khách", "Using guest mode") else "", streak).filter { it.isNotEmpty() }.joinToString(", "), 14.sp, Modifier.padding(top = 2.dp), color = c.soft)
            }
        }
        Row(Modifier.height(44.dp).tap(null) { if (me == null) Pages.open(Place("signin")) else Pages.open(Place("profile")) }, Arrangement.spacedBy(4.dp), Alignment.CenterVertically) {
            Words(if (me == null) say("Đăng nhập", "Sign in") else say("Sửa hồ sơ", "Edit profile"), 15.sp, color = c.soft)
            Icon(Glyphs.forward, 16.dp, c.soft)
        }
    }
}

/** Appearance: a small drawing of the app, and beside it what can be changed (src/components/SettingsLook.tsx). */
@Composable
private fun Looks() {
    val c = LocalColors.current
    val looks = PlayerLooks.all.map { it to PlayerLooks.name(it) }
    Group(say("Giao diện", "Appearance")) {
        Row(Modifier.block(c).padding(vertical = 14.dp), Arrangement.spacedBy(16.dp)) {
            Spacer(Modifier.size(88.dp, 158.dp).drawBehind {
                val u = size.width / 88f
                fun bar(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color) = drawRoundRect(color, Offset(x * u, y * u), Size(w * u, h * u), CornerRadius(r * u))
                bar(0f, 0f, 88f, 158f, 16f, c.page)
                bar(10f, 10f, 68f, 70f, 8f, c.chosen)
                bar(10f, 91f, 44f, 5f, 2.5f, c.text)
                bar(10f, 100f, 28f, 3.5f, 1.7f, c.soft)
                bar(8f, 117f, 72f, 12f, 6f, c.line)
                bar(8f, 134f, 55f, 14f, 7f, c.line)
                bar(66f, 134f, 14f, 14f, 7f, c.line)
                drawRoundRect(c.line, cornerRadius = CornerRadius(16f * u), style = Stroke(1.dp.toPx()))
            })
            Column(Modifier.weight(1f).height(158.dp), Arrangement.Center) {
                Pick(say("Giao diện", "Theme"), c.called()) { Pages.open(Place("theme")) }
                Spacer(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                Pick("Player", PlayerLooks.name(Kept.look)) { openChoice("Player", looks, Kept.look) { Kept.chooseLook(it) } }
            }
        }
    }
}

@Composable
private fun Pick(name: String, value: String, onTap: (() -> Unit)?) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().height(44.dp).then(if (onTap != null) Modifier.tap(null, 0.98f, onClick = onTap) else Modifier), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
        Words(name, 16.sp, Modifier.weight(1f), weight = FontWeight.Medium)
        Words(value, 15.sp, color = c.soft)
        if (onTap != null) Icon(Glyphs.forward, 16.dp, c.soft)
    }
}

private val SIGNS: Map<String, Glyph>
    get() = mapOf(say("Riêng tư", "Privacy") to Glyphs.unseen, say("Cập nhật", "Updates") to Glyphs.update, say("Tài khoản", "Account") to Glyphs.person)

/** A name, a card of rows, and under it what they mean (src/components/SettingsUI.tsx). */
@Composable
internal fun Group(name: String?, foot: String = "", content: @Composable ColumnScope.() -> Unit) {
    val c = LocalColors.current
    if (c.code) return Column(Modifier.padding(top = 12.dp).wide(8.dp).fillMaxWidth().window().padding(horizontal = 14.dp).padding(top = if (name == null) 2.dp else 0.dp, bottom = if (foot.isBlank()) 2.dp else 12.dp)) {
        if (name != null) WinBar(name, SIGNS[name] ?: Glyphs.settings, Modifier.wide(14.dp))
        content()
        if (foot.isNotBlank()) Words(foot, 13.sp, Modifier.padding(top = 4.dp), color = c.soft, lines = 8)
    }
    Column(Modifier.padding(top = if (name == null) 14.dp else 26.dp)) {
        if (name != null) Words(name, 14.sp, Modifier.padding(start = 14.dp, bottom = 8.dp), color = c.soft, weight = FontWeight.Medium)
        // Material: every row is a block of its own, the group's outer corners are cut large
        if (c.material) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)), Arrangement.spacedBy(3.dp), content = content)
        else Column(Modifier.fillMaxWidth().raised(c, RoundedCornerShape(20.dp), tone = name?.length ?: 1).padding(horizontal = 14.dp), content = content)
        if (foot.isNotBlank()) Words(foot, 13.sp, Modifier.padding(horizontal = 14.dp).padding(top = 8.dp), color = c.soft, lines = 8)
    }
}

private fun Modifier.block(c: Colors): Modifier = if (c.material) background(c.card, RoundedCornerShape(6.dp)).padding(horizontal = 14.dp) else this

/** The two languages side by side; a tap switches. */
@Composable
private fun Tongues() {
    val c = LocalColors.current
    val now = say("vi", "en")
    Row(Modifier.pressed(c, RoundedCornerShape(11.dp)).padding(3.dp)) {
        for ((id, name) in listOf("vi" to "Tiếng Việt", "en" to "English")) Box(
            Modifier.height(32.dp).tap(name, 0.96f) { Kept.speak(id) }.then(if (id == now) Modifier.raised(c, RoundedCornerShape(9.dp), if (c.style != "haze") c.knob else if (c.dark) c.line else c.card) else Modifier).padding(horizontal = 11.dp),
            Alignment.Center,
        ) { Words(name, 14.sp, color = if (id == now) c.text else c.soft, weight = if (id == now) FontWeight.SemiBold else FontWeight.Medium) }
    }
}

@Composable
internal fun Line(glyph: Glyph, name: String, value: String = "", first: Boolean = false, color: Color = LocalColors.current.text, end: (@Composable () -> Unit)? = null, onTap: (() -> Unit)? = null) {
    val c = LocalColors.current
    if (!first && !c.material) Spacer(Modifier.fillMaxWidth().height(1.dp).background(c.line))
    Row(Modifier.fillMaxWidth().block(c).height(52.dp).then(if (onTap != null) Modifier.tap(null, 0.98f, onClick = onTap) else Modifier), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Box(Modifier.size(24.dp), Alignment.Center) { Icon(glyph, 20.dp, if (color == RED) RED else c.soft) }
        Words(name, 16.sp, Modifier.weight(1f), color = color, weight = FontWeight.Medium)
        if (value.isNotEmpty()) Words(value, 15.sp, color = c.soft)
        if (end != null) end() else if (color != RED) Icon(Glyphs.forward, 16.dp, c.soft)
    }
}

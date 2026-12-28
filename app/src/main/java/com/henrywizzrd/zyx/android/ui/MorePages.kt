package com.henrywizzrd.zyx.android.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.R
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.widget.NowWidget
import com.henrywizzrd.zyx.android.widget.StreakWidget
import com.henrywizzrd.zyx.android.widget.Widgets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
private fun Sub(name: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) = Column(Modifier.fillMaxSize().nestedScroll(DockState.watch).verticalScroll(rememberScrollState()).padding(start = PAGE_SIDE, end = PAGE_SIDE, bottom = dockSpace())) {
    PageHead(name, onBack)
    content()
}

/** Settings, Dock (ZYX Lab, src/screens/DockSettingsScreen.tsx). */
@Composable
fun DockPage(onBack: () -> Unit) = Sub("Dock", onBack) {
    val looks = listOf("apple" to "Apple", "zyx" to "ZYX", "bar" to say("Thanh", "Bar"))
    Group(say("Kiểu dock", "Style")) {
        for ((i, l) in looks.withIndex()) Line(Glyphs.phone, l.second, first = i == 0, end = { if (Kept.dock == l.first) Icon(Glyphs.tick, 20.dp, LocalColors.current.accent) }) { Kept.dockOn(l.first) }
    }
    if (Kept.dock != "zyx") Group(say("Hiển thị", "Shown")) {
        val names = say("Tên các mục", "Tab names")
        val merge = say("Gộp trình phát thu nhỏ", "Merge the mini player")
        Line(Glyphs.lyrics, names, first = true, end = { Switch(names, Kept.dockNames) { Kept.dockNamesOn(it) } })
        if (Kept.dock == "bar") Line(Glyphs.queue, merge, end = { Switch(merge, Kept.dockMerged) { Kept.dockMergedOn(it) } })
    }
}

/** Settings, Home screen widgets: the look of each, and a way to put it on the home screen. */
@Composable
fun WidgetPage(onBack: () -> Unit) = Sub(say("Widget màn hình chính", "Home screen widgets"), onBack) {
    val context = LocalContext.current
    val looks = Widgets.LOOKS.map { it to Widgets.nameOf(it) }
    fun put(of: Class<*>) { if (!Widgets.pin(context, of)) context.toast(say("Giữ màn hình chính rồi chọn Widget, tìm ZYX", "Hold the home screen, choose Widgets, find ZYX")) }
    Group(say("Đang phát", "Now playing")) {
        Sample(250.dp, 122.dp, Kept.widgetNow) { Widgets.nowViews(context, it) }
        Line(Glyphs.settings, say("Kiểu", "Look"), Widgets.nameOf(Kept.widgetNow), first = true) { openChoice(say("Đang phát", "Now playing"), looks, Kept.widgetNow) { Kept.widgetNowOn(it); Widgets.refresh(context) } }
        Line(Glyphs.phone, say("Đặt lên màn hình chính", "Put on the home screen")) { put(NowWidget::class.java) }
    }
    Group(say("Chuỗi ngày nghe", "Listening streak")) {
        Sample(150.dp, 132.dp, Kept.widgetStreak) { Widgets.streakViews(context, it) }
        Line(Glyphs.settings, say("Kiểu", "Look"), Widgets.nameOf(Kept.widgetStreak), first = true) { openChoice(say("Chuỗi ngày nghe", "Listening streak"), looks, Kept.widgetStreak) { Kept.widgetStreakOn(it); Widgets.refresh(context) } }
        Line(Glyphs.phone, say("Đặt lên màn hình chính", "Put on the home screen")) { put(StreakWidget::class.java) }
    }
}

/** The widget itself, as the home screen will draw it. */
@Composable
private fun Sample(w: androidx.compose.ui.unit.Dp, h: androidx.compose.ui.unit.Dp, look: String, make: suspend (String) -> android.widget.RemoteViews) {
    val song = com.henrywizzrd.zyx.android.play.Now.song?.id
    val views by produceState<android.widget.RemoteViews?>(null, look, song, com.henrywizzrd.zyx.android.play.Now.playing, Kept.wear) { value = make(look) }
    Box(Modifier.fillMaxWidth().padding(vertical = 14.dp), Alignment.Center) {
        val v = views
        if (v == null) Spacer(Modifier.size(w, h)) else androidx.compose.ui.viewinterop.AndroidView({ android.widget.FrameLayout(it) }, Modifier.size(w, h)) { box -> box.removeAllViews(); box.addView(v.apply(box.context, box)) }
    }
}

/** Every icon the app can wear. They are launcher entries of the manifest; one is open at a time. */
object AppIcons {
    class One(val id: String, val name: String, val look: Int, val by: String? = null)
    val paper get() = listOf(One("Forest", say("Rừng", "Forest"), R.drawable.look_paper_forest), One("Sea", say("Biển", "Sea"), R.drawable.look_paper_sea))
    val words = listOf(
        One("ZxalTeal", "Teal", R.drawable.look_zxal_teal), One("ZxalIndigo", "Indigo", R.drawable.look_zxal_indigo), One("ZxalViolet", "Violet", R.drawable.look_zxal_violet), One("ZxalRose", "Rose", R.drawable.look_zxal_rose), One("ZxalEmber", "Ember", R.drawable.look_zxal_ember), One("ZxalMoss", "Moss", R.drawable.look_zxal_moss),
        One("ZyxTeal", "Teal", R.drawable.look_zyx_teal), One("ZyxIndigo", "Indigo", R.drawable.look_zyx_indigo), One("ZyxViolet", "Violet", R.drawable.look_zyx_violet), One("ZyxRose", "Rose", R.drawable.look_zyx_rose), One("ZyxEmber", "Ember", R.drawable.look_zyx_ember), One("ZyxMoss", "Moss", R.drawable.look_zyx_moss),
    )
    val special = listOf(One("ZxalChristmas", "Christmas", R.drawable.look_zxal_christmas), One("Rain", "Rainy glass", R.drawable.look_z4nex_rain, "z4nex"))
    val colours = listOf(
        One("Blue", "Blue", R.drawable.look_blue), One("Aurora", "Aurora", R.drawable.look_aurora), One("Berry", "Berry", R.drawable.look_berry), One("Coral", "Coral", R.drawable.look_coral), One("Cyan", "Cyan", R.drawable.look_cyan), One("Electric", "Electric", R.drawable.look_electric), One("Indigo", "Indigo", R.drawable.look_indigo),
        One("Lavender", "Lavender", R.drawable.look_lavender), One("Lime", "Lime", R.drawable.look_lime), One("Midnight", "Midnight", R.drawable.look_midnight), One("Mint", "Mint", R.drawable.look_mint), One("Ocean", "Ocean", R.drawable.look_ocean), One("Orange", "Orange", R.drawable.look_orange), One("Pink", "Pink", R.drawable.look_pink),
        One("Prism", "Prism", R.drawable.look_prism), One("Purple", "Purple", R.drawable.look_purple), One("Sunset", "Sunset", R.drawable.look_sunset), One("Teal", "Teal", R.drawable.look_teal), One("Violet", "Violet", R.drawable.look_violet), One("Yellow", "Yellow", R.drawable.look_yellow), One("Spring", "Spring", R.drawable.look_spring),
        One("Summer", "Summer", R.drawable.look_summer), One("Autumn", "Autumn", R.drawable.look_autumn), One("Winter", "Winter", R.drawable.look_winter), One("Halloween", "Halloween", R.drawable.look_halloween), One("Christmas", "Christmas", R.drawable.look_christmas),
    )
    private val all get() = paper + words + special + colours
    private const val HOME = "com.henrywizzrd.zyx.android"
    private fun door(context: Context, id: String) = ComponentName(context.packageName, if (id == "Forest") "$HOME.MainActivity" else "$HOME.icon.$id")

    /**
     * Turning the entry off that the app was opened from closes its screen on some phones, so the change waits until the
     * listener has left (called from AppActivity.onStop). The new one goes on before the old ones go off.
     */
    fun settle(context: Context) {
        val want = Kept.icon
        if (want == Kept.iconWorn) return
        runCatching {
            val pm = context.packageManager
            pm.setComponentEnabledSetting(door(context, want), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
            for (o in all) if (o.id != want && (o.id == Kept.iconWorn || o.id == "Forest")) pm.setComponentEnabledSetting(door(context, o.id), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
            Kept.iconIsWorn(want)
            AppLog.add("ui", "app icon changed: $want · ui/MorePages.kt AppIcons.settle()")
        }.onFailure { AppLog.add("error", "app icon not changed ($want): ${it.message?.take(160)} · ui/MorePages.kt AppIcons.settle()") }
    }
}

@Composable
fun IconPage(onBack: () -> Unit) = Sub(say("Icon app", "App icon"), onBack) {
    if (Kept.icon != Kept.iconWorn) Words(say("Icon mới sẽ hiện khi bạn thoát ra màn hình chính.", "The new icon shows once you leave the app."), 14.sp, Modifier.padding(bottom = 8.dp), color = LocalColors.current.soft, lines = 3)
    Icons(say("Giấy", "Paper"), AppIcons.paper)
    Icons("ZX / AL", AppIcons.words.take(6))
    Icons("ZY / X", AppIcons.words.drop(6))
    Icons(say("Mùa và cộng tác", "Seasonal and partners"), AppIcons.special)
    Icons(say("Bộ sưu tập", "Collection"), AppIcons.colours)
}

@Composable
private fun Icons(name: String, of: List<AppIcons.One>) {
    val c = LocalColors.current
    Words(name, 14.sp, Modifier.padding(start = 6.dp, top = 18.dp, bottom = 10.dp), color = c.soft, weight = FontWeight.Medium)
    for (row in of.chunked(4)) Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), Arrangement.spacedBy(10.dp)) {
        for (o in row) {
            val on = Kept.icon == o.id
            Column(Modifier.weight(1f).semantics { selected = on }.tap(o.name) { Kept.iconOn(o.id) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(70.dp).border(2.5.dp, if (on) c.accent else Color.Transparent, RoundedCornerShape(20.dp)).padding(5.dp)) {
                    Image(painterResource(o.look), null, Modifier.fillMaxSize().clip(RoundedCornerShape(15.dp)))
                    if (on) Box(Modifier.align(Alignment.BottomEnd).size(20.dp).background(c.accent, CircleShape), Alignment.Center) { Icon(Glyphs.tick, 13.dp, c.onAccent) }
                }
                Words(o.name, 12.5.sp, Modifier.padding(top = 4.dp), color = if (on) c.text else c.soft, weight = FontWeight.Medium, align = TextAlign.Center)
                if (o.by != null) Words("by ${o.by}", 11.sp, color = c.soft)
            }
        }
        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
    }
}

private class DayLog(val day: String, val lines: Int, val crashes: Int, val errors: Int)
private fun dayName(d: String): String { val at = LocalDate.parse(d); val now = LocalDate.now(); return if (at == now) say("Hôm nay", "Today") else if (at == now.minusDays(1)) say("Hôm qua", "Yesterday") else at.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) }
private val CRASH = Color(0xFFE5484D)
private val FAULT = Color(0xFFF5A524)

/** Settings, Log: the days there is a log of (ZYX Lab, src/screens/LogOverview.tsx); [day] opens one. */
@Composable
fun LogPage(day: String, onBack: () -> Unit) {
    val c = LocalColors.current
    if (day.length == 10) return OneDay(day, onBack)
    val days by produceState<List<DayLog>?>(null) {
        value = withContext(Dispatchers.IO) { AppLog.days().map { d -> val rows = AppLog.day(d).lines(); DayLog(d, rows.count { it.isNotBlank() }, rows.count { "[crash]" in it }, rows.count { "[error]" in it }) } }
    }
    Sub(say("Nhật ký", "Log"), onBack) {
        Words(say("Những gì app đã làm trong 7 ngày qua, chỉ nằm trong máy này cho tới khi bạn gửi.", "What the app did in the last 7 days. It stays on this phone until you send it."), 14.sp, Modifier.padding(bottom = 12.dp), color = c.soft, lines = 4)
        for (d in days.orEmpty()) Row(Modifier.padding(bottom = 10.dp).fillMaxWidth().tap(null, 0.98f) { Pages.open(Place("log", d.day)) }.raised(c, RoundedCornerShape(18.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Words(dayName(d.day), 16.sp, weight = FontWeight.Bold)
                Row(Modifier.padding(top = 6.dp), Arrangement.spacedBy(6.dp)) {
                    if (d.crashes > 0) Badge(say("${d.crashes} lần văng", "${d.crashes} crashes"), CRASH)
                    if (d.errors > 0) Badge(say("${d.errors} lỗi", "${d.errors} errors"), FAULT)
                    Badge(say("${d.lines} dòng", "${d.lines} lines"), c.soft)
                }
            }
            Icon(Glyphs.forward, 18.dp, c.soft)
        }
    }
}

@Composable
private fun Badge(text: String, color: Color) = Box(Modifier.border(1.dp, color.copy(alpha = 0.6f), CircleShape).padding(horizontal = 9.dp, vertical = 3.dp)) { Words(text, 12.sp, color = color, weight = FontWeight.SemiBold) }

private class LogRow(val at: String, val tag: String, val text: String)

@Composable
private fun OneDay(day: String, onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val all by produceState<List<LogRow>?>(null, day) {
        value = withContext(Dispatchers.IO) {
            val out = ArrayList<LogRow>()
            for (l in AppLog.day(day).lines()) {
                val m = ROW.find(l)
                if (m != null) out += LogRow(m.groupValues[1], m.groupValues[2], m.groupValues[3]) else if (l.isNotBlank() && out.isNotEmpty()) out[out.size - 1] = out.last().let { LogRow(it.at, it.tag, it.text + "\n" + l) }
            }
            out.reversed()
        }
    }
    var tag by remember { mutableStateOf("") }
    val tags = remember(all) { all.orEmpty().groupingBy { it.tag }.eachCount().toList().sortedByDescending { it.second } }
    val rows = remember(all, tag) { all.orEmpty().filter { tag.isEmpty() || it.tag == tag } }
    LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch).padding(horizontal = PAGE_SIDE), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = dockSpace())) {
        item {
            PageHead(dayName(day), onBack)
            Row(Modifier.padding(bottom = 12.dp), Arrangement.spacedBy(8.dp)) {
                fun text() = all.orEmpty().asReversed().joinToString("\n") { "${it.at} [${it.tag}] ${it.text}" }.takeLast(200_000)
                Chip(say("Chép", "Copy"), false) { (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("ZYX log", text())); context.toast(say("Đã chép nhật ký", "Log copied")) }
                Chip(say("Gửi đi", "Share"), false) { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text().takeLast(90_000)), null)) }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(bottom = 10.dp), Arrangement.spacedBy(8.dp)) {
                Chip("${say("Tất cả", "All")} ${all?.size ?: ""}", tag.isEmpty()) { tag = "" }
                for ((t, n) in tags) Chip("$t $n", tag == t) { tag = t }
            }
        }
        items(rows) { r ->
            Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Words(r.at.takeLast(12), 12.sp, color = c.soft)
                    Words(r.tag, 12.sp, color = when (r.tag) { "crash" -> CRASH; "error" -> FAULT; else -> c.accent }, weight = FontWeight.Bold)
                }
                Words(r.text, 13.5.sp, Modifier.padding(top = 2.dp), lines = 40)
            }
            Spacer(Modifier.fillMaxWidth().height(1.dp).background(c.line))
        }
    }
}
private val ROW = Regex("^(\\S+ \\S+) \\[(\\w+)] (.*)$")

@Composable
private fun Chip(text: String, on: Boolean, onTap: () -> Unit) {
    val c = LocalColors.current
    Box(Modifier.height(36.dp).tap(null, 0.96f, onClick = onTap).then(if (on) Modifier.background(c.accent, CircleShape) else Modifier.raised(c, CircleShape)).padding(horizontal = 14.dp), Alignment.Center) { Words(text, 14.sp, color = if (on) c.onAccent else c.text, weight = FontWeight.SemiBold) }
}

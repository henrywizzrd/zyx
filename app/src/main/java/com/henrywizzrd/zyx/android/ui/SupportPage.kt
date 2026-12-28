package com.henrywizzrd.zyx.android.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.R
import com.henrywizzrd.zyx.android.link.Funding
import com.henrywizzrd.zyx.android.link.Funds
import com.henrywizzrd.zyx.android.link.Gift
import com.henrywizzrd.zyx.android.link.Giver
import com.henrywizzrd.zyx.android.link.Net
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun usd(cents: Int, whole: Boolean = true) = if (whole && cents % 100 == 0) "$${cents / 100}" else "$" + "%.2f".format(Locale.US, cents / 100f)
private fun day(d: LocalDate) = say("${d.dayOfMonth}/${d.monthValue}", d.format(DateTimeFormatter.ofPattern("MMM d", Locale.US)))
private fun wayName(w: String?) = when (w) { "vn" -> say("Trong nước", "Vietnam"); "kofi" -> "Ko-fi"; "paypal" -> "PayPal"; else -> "" }

/** A choice of two or three over the whole width. */
@Composable
fun Pick2(names: List<Pair<String, String>>, now: String, modifier: Modifier = Modifier, onPick: (String) -> Unit) {
    val c = LocalColors.current
    val outer = if (c.code || c.minimal) 13.dp else 20.dp
    Row(modifier.fillMaxWidth().pressed(c, RoundedCornerShape(outer)).padding(3.dp)) {
        for ((id, name) in names) {
            val on = id == now
            Box(Modifier.weight(1f).height(38.dp).semantics { selected = on }.tap(name, 0.97f) { onPick(id) }.then(if (on) Modifier.raised(c, RoundedCornerShape(outer - 3.dp), if (c.style != "haze") c.knob else if (c.dark) c.line else c.card) else Modifier), Alignment.Center) {
                Words(name, 14.sp, color = if (on) c.text else c.soft, weight = if (on) FontWeight.Bold else FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun Block(content: @Composable ColumnScope.() -> Unit) = LocalColors.current.let { c -> Column(Modifier.padding(top = 14.dp).fillMaxWidth().raised(c, RoundedCornerShape(if (c.code) 14.dp else 20.dp)).padding(horizontal = 14.dp), content = content) }

@Composable
private fun Line() = Spacer(Modifier.fillMaxWidth().height(1.dp).background(LocalColors.current.line))

/** Support ZYX (ZYX Lab, src/screens/SupportScreen.tsx): where to give, how far the server is paid, who gave most. */
@Composable
fun SupportPage(onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    var way by remember { mutableStateOf(say("vn", "world")) }
    var bank by remember { mutableIntStateOf(0) }
    LaunchedEffect(Net.online) { Funds.all.load() }
    Column(Modifier.fillMaxSize().nestedScroll(DockState.watch).verticalScroll(rememberScrollState()).padding(start = PAGE_SIDE, end = PAGE_SIDE, bottom = dockSpace())) {
        PageHead(say("Ủng hộ ZYX", "Support ZYX"), onBack)
        Words(say("ZYX miễn phí và không có quảng cáo. Tiền ủng hộ trả cho server trước, bao nhiêu cũng quý.", "ZYX is free and has no ads. Donations pay for the server first. Any amount helps, and it is always optional."), 15.sp, Modifier.padding(bottom = 16.dp), color = c.soft, lines = 4)
        Pick2(listOf("vn" to say("Trong nước", "Vietnam"), "world" to say("Nước ngoài", "Worldwide")), way) { way = it }
        Block {
            if (way == "vn") {
                val banks = listOf("Vietcombank" to R.drawable.qr_vcb, "Techcombank" to R.drawable.qr_tcb, "MoMo" to R.drawable.qr_momo)
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    banks.forEachIndexed { i, (name, _) ->
                        Column(Modifier.height(48.dp).semantics { selected = i == bank }.tap(name, 0.97f) { bank = i }, Arrangement.Center, Alignment.CenterHorizontally) {
                            Words(name, 15.sp, color = if (i == bank) c.text else c.soft, weight = FontWeight.SemiBold)
                            Spacer(Modifier.padding(top = 5.dp).width(28.dp).height(2.dp).background(if (i == bank) c.text else Color.Transparent, CircleShape))
                        }
                    }
                }
                Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp).background(Color.White, RoundedCornerShape(18.dp)).padding(6.dp)) { Image(painterResource(banks[bank].second), say("Mã QR ${banks[bank].first}", "${banks[bank].first} QR code"), Modifier.size(208.dp)) }
                Words(say("Quét bằng app ngân hàng hoặc MoMo. Đang dùng chính máy này thì chụp màn hình, rồi mở ảnh trong app ngân hàng.", "Scan it with a Vietnamese banking app or MoMo. On this phone, take a screenshot and open it in your banking app."), 13.sp, Modifier.padding(horizontal = 8.dp).padding(top = 12.dp, bottom = 14.dp), color = c.soft, lines = 4, align = TextAlign.Center)
            } else listOf(Triple("Ko-fi", "ko-fi.com/henrywizzrd", "https://ko-fi.com/henrywizzrd"), Triple("PayPal", "paypal.me/Tysonneee", "https://paypal.me/Tysonneee")).forEachIndexed { i, (name, sub, url) ->
                if (i > 0) Line()
                Row(Modifier.fillMaxWidth().height(62.dp).tap(name, 0.98f) { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }.onFailure { context.toast(url) } }, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Words(name, 16.sp, weight = FontWeight.SemiBold)
                        Words(sub, 13.sp, color = c.soft)
                    }
                    Icon(Glyphs.forward, 16.dp, c.soft)
                }
            }
        }
        val f = Funds.all.value
        if (f == null) {
            if (Funds.all.failed) Again() else Box(Modifier.fillMaxWidth().padding(top = 28.dp), Alignment.Center) { Waiting(26.dp, c.soft) }
            return@Column
        }
        val (server, until, store) = remember(f) { Funds.split(f.gifts) }
        Block {
            Bar(say("Server tháng này", "Server this month"), server, Funds.SERVER, c.accent, if (server >= Funds.SERVER) say("Đã đủ, server chạy tới hết ngày ${day(until)}.", "Covered. The server runs until ${day(until)}.") else say("Trả cho server tới hết ngày ${day(until)}.", "Pays for the server until ${day(until)}."))
            (f.goals.firstOrNull { store < it.cents } ?: f.goals.lastOrNull())?.let {
                Line()
                Bar(say(it.vi, it.en), store, it.cents, c.text, say("Tiền dư sau khi đủ server sẽ dồn vào đây.", "What is left after the server is paid goes here."))
            }
        }
        Row(Modifier.padding(top = 20.dp, start = 2.dp).fillMaxWidth().height(44.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Words(say("Góp nhiều nhất", "Top donors"), 18.sp, weight = FontWeight.SemiBold)
            Box(Modifier.fillMaxHeight().tap(null, 0.96f) { Pages.open(Place("statement")) }.padding(horizontal = 6.dp), Alignment.Center) { Words(say("Sao kê", "Statement"), 15.sp, color = c.mark, weight = FontWeight.SemiBold) }
        }
        val top = remember(f) { Funds.ranked(f.gifts).take(3) }
        Column(Modifier.padding(top = 2.dp).fillMaxWidth().raised(c, RoundedCornerShape(if (c.code) 14.dp else 20.dp), tone = 1).padding(horizontal = 14.dp)) {
            if (top.isEmpty()) None()
            top.forEachIndexed { i, g -> if (i > 0) Line(); Place3(g, i + 1) }
        }
    }
}

@Composable
private fun None() = Box(Modifier.height(56.dp), Alignment.CenterStart) { Words(say("Chưa có khoản ủng hộ nào", "No donations yet"), 15.sp, color = LocalColors.current.soft) }

@Composable
private fun Again() = Block { Row(Modifier.fillMaxWidth().height(56.dp).tap(null, 0.98f) { Funds.all.load(true) }, verticalAlignment = Alignment.CenterVertically) { Words(say("Không tải được. Chạm để thử lại", "Couldn't load. Tap to retry"), 15.sp, weight = FontWeight.Medium) } }

@Composable
private fun Bar(title: String, now: Int, of: Int, color: Color, foot: String) {
    val c = LocalColors.current
    val part = (now / of.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
    Column(Modifier.padding(vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Words(title, 16.sp, Modifier.weight(1f), weight = FontWeight.SemiBold)
            Words(usd(now), 15.sp, weight = FontWeight.SemiBold)
            Words(" / ${usd(of)}", 15.sp, color = c.soft)
        }
        Box(Modifier.padding(top = 10.dp).fillMaxWidth().height(6.dp).semantics { progressBarRangeInfo = ProgressBarRangeInfo(part, 0f..1f) }.background(if (c.dot) c.sunk else c.line, CircleShape)) { if (part > 0f) Spacer(Modifier.fillMaxWidth(part).fillMaxHeight().background(color, CircleShape)) }
        Words(foot, 13.sp, Modifier.padding(top = 8.dp), color = c.soft, lines = 2)
    }
}

@Composable
private fun Place3(g: Giver, place: Int) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().height(60.dp), verticalAlignment = Alignment.CenterVertically) {
        Words("$place", if (place <= 3) 20.sp else 15.sp, Modifier.width(34.dp), if (place <= 3) c.text else c.soft, if (place <= 3) FontWeight.Bold else FontWeight.Medium)
        Column(Modifier.weight(1f)) {
            Words(g.name, 16.sp, weight = FontWeight.SemiBold)
            Words(listOf(wayName(g.way), say("${g.times} lần", if (g.times == 1) "1 donation" else "${g.times} donations")).filter { it.isNotEmpty() }.joinToString(", "), 13.sp, color = c.soft)
        }
        Words(usd(g.cents, false), 15.sp, weight = FontWeight.SemiBold)
    }
}

/** Every sum received and every server bill, by day (ZYX Lab, src/screens/StatementScreen.tsx). */
@Composable
fun StatementPage(onBack: () -> Unit) {
    val c = LocalColors.current
    var way by remember { mutableStateOf("all") }
    var most by remember { mutableStateOf(false) }
    var shown by remember { mutableIntStateOf(60) }
    LaunchedEffect(Net.online) { Funds.all.load() }
    val f: Funding? = Funds.all.value
    Column(Modifier.fillMaxSize().nestedScroll(DockState.watch).verticalScroll(rememberScrollState()).padding(start = PAGE_SIDE, end = PAGE_SIDE, bottom = dockSpace())) {
        PageHead(say("Sao kê", "Statement"), onBack)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            for ((id, name) in listOf("all" to say("Tất cả", "All"), "vn" to say("Trong nước", "Vietnam"), "kofi" to "Ko-fi", "paypal" to "PayPal")) Column(Modifier.height(44.dp).semantics { selected = id == way }.tap(name, 0.97f) { way = id; shown = 60 }, Arrangement.Center) {
                Words(name + " ${f?.gifts?.count { id == "all" || it.way == id } ?: 0}", 15.sp, color = if (id == way) c.text else c.soft, weight = FontWeight.SemiBold)
                Spacer(Modifier.padding(top = 6.dp).width(24.dp).height(2.dp).background(if (id == way) c.text else Color.Transparent, CircleShape))
            }
        }
        if (f == null) {
            if (Funds.all.failed) Again() else Box(Modifier.fillMaxWidth().padding(top = 28.dp), Alignment.Center) { Waiting(26.dp, c.soft) }
            return@Column
        }
        val list = remember(f, way) { f.gifts.filter { way == "all" || it.way == way } }
        Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 14.dp), Arrangement.SpaceBetween, Alignment.Bottom) {
            Words(usd(list.sumOf { it.cents }, false), 32.sp, weight = FontWeight.Bold)
            Words(say("đã nhận từ ${list.size} khoản", if (list.size == 1) "from 1 donation" else "from ${list.size} donations"), 14.sp, Modifier.padding(bottom = 6.dp), color = c.soft)
        }
        Pick2(listOf("new" to say("Mới nhất", "Latest"), "most" to say("Góp nhiều nhất", "Top donors")), if (most) "most" else "new") { most = it == "most"; shown = 60 }
        Block {
            if (most) {
                val r = remember(list) { Funds.ranked(list) }
                if (r.isEmpty()) None()
                r.take(shown).forEachIndexed { i, g -> if (i > 0) Line(); Place3(g, i + 1) }
                if (r.size > shown) All { shown = r.size }
            } else {
                // the bills stand among the gifts by their day
                val lines = remember(list) { (list.map { it.day to (it as Any) } + if (way == "all") Funds.BILLS.map { it.paid to (it as Any) } else emptyList()).sortedByDescending { it.first ?: LocalDate.MIN } }
                if (lines.isEmpty()) None()
                lines.take(shown).forEachIndexed { i, (at, x) ->
                    if (i > 0) Line()
                    Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Words(at?.let(::day).orEmpty(), 13.sp, Modifier.width(say("44", "52").toInt().dp), color = c.soft)
                        Column(Modifier.weight(1f).padding(end = 10.dp)) {
                            if (x is Gift) {
                                Words(x.name, 16.sp, weight = FontWeight.SemiBold)
                                val from = when (x.channel) { "vietqr" -> "Vietcombank"; "paypal" -> "PayPal"; "kofi" -> "Ko-fi"; else -> say("Khác", "Other") }
                                Words((if (x.currency == "VND" && x.own != null) "%,d đ, ".format(if (say("v", "e") == "v") Locale.GERMANY else Locale.US, x.own.toLong()) else "") + from + if (x.note != null) "\n“${x.note}”" else "", 13.sp, color = c.soft, lines = 4)
                            } else if (x is com.henrywizzrd.zyx.android.link.Bill) {
                                Words(say("Server, gói Supabase Pro", "Server, Supabase Pro"), 16.sp, weight = FontWeight.SemiBold)
                                Words(say("Henry trả trước, dùng tới ${day(x.until)}", "Paid by Henry, until ${day(x.until)}"), 13.sp, color = c.soft)
                            }
                        }
                        if (x is Gift) Words("+" + usd(x.cents, false), 15.sp, color = if (c.dark) Color(0xFF5CD39A) else Color(0xFF14804A), weight = FontWeight.SemiBold)
                        else if (x is com.henrywizzrd.zyx.android.link.Bill) Words("-" + usd(x.cents, false), 15.sp, weight = FontWeight.SemiBold)
                    }
                }
                if (lines.size > shown) All { shown = lines.size }
            }
        }
    }
}

@Composable
private fun All(onTap: () -> Unit) = Box(Modifier.fillMaxWidth().height(52.dp).tap(null, 0.98f, onClick = onTap), Alignment.CenterStart) { Words(say("Xem tất cả", "Show all"), 15.sp, color = LocalColors.current.mark, weight = FontWeight.SemiBold) }

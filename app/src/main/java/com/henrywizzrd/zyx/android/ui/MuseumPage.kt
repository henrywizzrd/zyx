package com.henrywizzrd.zyx.android.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.DayHeard
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.keep.dayOf
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

/** What the listener put on a day: the picture they picked and a line of words. */
private object Days {
    val pics = mutableStateMapOf<String, String>()
    val words = mutableStateMapOf<String, String>()
    private var read = false
    fun open(context: Context) {
        if (read) return
        read = true
        for ((k, v) in context.getSharedPreferences("museum", Context.MODE_PRIVATE).all) if (v is String) if (k.startsWith("p:")) pics[k.drop(2)] = v else words[k.drop(2)] = v
    }
    fun pic(context: Context, day: LocalDate, url: String?) { if (url != null) { pics["$day"] = url; context.getSharedPreferences("museum", Context.MODE_PRIVATE).edit().putString("p:$day", url).apply() } }
    fun say(context: Context, day: LocalDate, text: String) { if (text.isEmpty()) words.remove("$day") else words["$day"] = text; context.getSharedPreferences("museum", Context.MODE_PRIVATE).edit().apply { if (text.isEmpty()) remove("w:$day") else putString("w:$day", text) }.apply() }
}

/** A calendar of what was heard, a cover for every day (ZYX Lab, src/screens/MuseumScreen.tsx). */
@Composable
fun MuseumPage(onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val app = context.applicationContext
    val scope = rememberCoroutineScope()
    remember { Days.open(app) }
    val today = remember { LocalDate.now() }
    var month by remember { mutableStateOf(today.withDayOfMonth(1)) }
    fun ms(d: LocalDate) = d.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val days by produceState<Map<LocalDate, DayHeard>>(emptyMap(), month, Library.recent) { value = Library.heard(ms(month), ms(month.plusMonths(1))).groupBy { it.day }.mapValues { dayOf(it.value) } }
    val board by produceState<DayHeard?>(null, Library.recent) { value = dayOf(Library.heard(ms(today))) }
    var photoFor by remember { mutableStateOf<LocalDate?>(null) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        val day = photoFor
        if (uri != null && day != null) scope.launch {
            val file = withContext(Dispatchers.IO) { runCatching {
                val dir = File(app.filesDir, "museum").apply { mkdirs() }
                dir.listFiles { f -> f.name.startsWith("$day-") }?.forEach { it.delete() }
                File(dir, "$day-${System.currentTimeMillis()}").also { to -> app.contentResolver.openInputStream(uri)!!.use { i -> to.outputStream().use(i::copyTo) } }
            }.getOrNull() }
            if (file == null) context.toast(say("Không mở được ảnh này", "Couldn't open this picture")) else Days.pic(app, day, "file://${file.path}")
        }
    }
    fun show(day: LocalDate, d: DayHeard) {
        val list = d.list
        val faces = listOfNotNull(list?.let { Face("list", it.title, say("Nghe ${it.plays} lần trong ngày", if (it.plays == 1) "Played once that day" else "Played ${it.plays} times that day"), it.thumb ?: d.songs.firstOrNull()?.song?.thumb) }) +
            d.songs.map { o -> Face(o.song.id, o.song.title, o.song.artist + say(", ${o.plays} lần", if (o.plays == 1) ", 1 play" else ", ${o.plays} plays"), o.song.thumb) { Now.song?.id == o.song.id } }
        openDeck(
            day.format(DateTimeFormatter.ofPattern(say("EEEE, d MMMM", "EEEE, MMMM d"), tongue())).replaceFirstChar { it.uppercase() }, listOfNotNull(Days.words["$day"], say("${d.minutes} phút", "${d.minutes} min")).joinToString(", "),
            say("Vuốt qua lại, chạm thẻ giữa để phát", "Swipe either way, tap the front card to play"), faces,
            foot = { close ->
                Row(Modifier.padding(top = 18.dp), Arrangement.spacedBy(10.dp)) {
                    for ((g, name, run) in listOf(
                        Triple(Glyphs.imageSign, say("Dùng ảnh của tôi", "Use my photo")) { close(); photoFor = day; runCatching { pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }; Unit },
                        Triple(Glyphs.letters, say("Chú thích", "Caption")) { close(); openInput(say("Chú thích", "Caption"), Days.words["$day"].orEmpty(), say("Lưu", "Save"), hint = say("Một dòng cho ngày này", "One line for this day")) { Days.say(app, day, it.trim().take(80)) } },
                    )) Row(Modifier.height(40.dp).tap(name, 0.96f, onClick = run).background(Color(0x24FFFFFF), CircleShape).padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                        Icon(g, 16.dp, Color.White)
                        Words(name, 13.sp, color = Color.White, weight = FontWeight.Bold)
                    }
                }
            },
        ) { i ->
            Days.pic(app, day, faces[i].thumb)
            val at = i - if (list != null) 1 else 0
            if (at >= 0) Now.play(d.songs.map { it.song }, at) else if (list != null) Pages.open(Place(if (list.kind == "liked") "liked" else list.kind, if (list.kind == "liked") "liked" else list.id).named(list.title, list.thumb))
        }
    }
    Column(Modifier.fillMaxSize().nestedScroll(DockState.watch).verticalScroll(rememberScrollState()).padding(start = PAGE_SIDE, end = PAGE_SIDE, bottom = dockSpace())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { PageHead(say("Bảo tàng của bạn", "Your Museum"), onBack) }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).tap(say("Tháng trước", "Previous month")) { month = month.minusMonths(1) }, Alignment.Center) { Icon(Glyphs.back, 20.dp, c.text) }
            Words((if (say("v", "e") == "v") "Tháng ${month.monthValue}" else month.month.getDisplayName(TextStyle.FULL, tongue())) + if (month.year == today.year) "" else " ${month.year}", 19.sp, Modifier.padding(horizontal = 14.dp), weight = FontWeight.SemiBold)
            val may = month < today.withDayOfMonth(1)
            Box(Modifier.size(44.dp).graphicsLayer { alpha = if (may) 1f else 0.3f }.tap(say("Tháng sau", "Next month"), 0.9f, may) { month = month.plusMonths(1) }, Alignment.Center) { Icon(Glyphs.forward, 20.dp, c.text) }
        }
        Row(Modifier.padding(top = 12.dp, bottom = 6.dp).fillMaxWidth(), Arrangement.spacedBy(6.dp)) {
            for (i in 1L..7L) Words(java.time.DayOfWeek.of(i.toInt()).getDisplayName(TextStyle.SHORT, tongue()), 11.sp, Modifier.weight(1f), color = c.soft, weight = FontWeight.Bold, align = TextAlign.Center)
        }
        val lead = month.dayOfWeek.value - 1
        val cells = List(lead) { null } + List(month.lengthOfMonth()) { month.plusDays(it.toLong()) }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (week in cells.chunked(7)) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0..6) {
                    val d = week.getOrNull(i)
                    if (d == null) { Spacer(Modifier.weight(1f).height(58.dp)); continue }
                    val info = days[d]
                    val pic = if (info == null) null else Days.pics["$d"] ?: info.thumb
                    val round = RoundedCornerShape(if (c.code) 8.dp else 12.dp)
                    Box(
                        Modifier.weight(1f).height(58.dp).graphicsLayer { alpha = if (d > today) 0.35f else 1f }.tap("$d", 0.94f, info != null) { info?.let { show(d, it) } }
                            .then(if (info != null && c.dot) Modifier.pressed(c, round) else if (info != null) Modifier.background(c.wait, round) else Modifier).then(if (d == today && pic == null) Modifier.border(1.5.dp, c.accent, round) else Modifier).clip(round),
                    ) {
                        if (pic != null) { Picture(pic, 226); Well(12.dp) }
                        Column(Modifier.align(Alignment.BottomEnd).padding(3.dp).then(if (pic != null) Modifier.background(Color(0x7A000000), RoundedCornerShape(6.dp)) else Modifier).padding(horizontal = 4.dp, vertical = 1.dp), horizontalAlignment = Alignment.End) {
                            val ink = if (pic != null) Color.White else c.text
                            if (info != null) Words(if (info.minutes >= 60) "${info.minutes / 60}h" + if (info.minutes % 60 > 0) "%02d".format(info.minutes % 60) else "" else "${info.minutes}′", 8.sp, color = ink, weight = FontWeight.Bold)
                            Words("${d.dayOfMonth}", 11.sp, color = ink.copy(alpha = if (info != null) 1f else 0.45f), weight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
        Row(Modifier.padding(top = 14.dp).fillMaxWidth(), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            Words(say("Chạm một ngày để xem bạn đã nghe gì", "Tap a day to see what you played"), 13.sp, Modifier.weight(1f), color = c.soft, lines = 2)
            Column(horizontalAlignment = Alignment.End) {
                Words(say("Tháng này", "This month"), 11.sp, color = c.soft, weight = FontWeight.SemiBold)
                Words(say("${neat(days.values.sumOf { it.minutes } / 60f)} giờ", "${neat(days.values.sumOf { it.minutes } / 60f)} h"), 13.sp, weight = FontWeight.Bold)
            }
        }
        Column(Modifier.padding(top = 16.dp).fillMaxWidth().raised(c, RoundedCornerShape(if (c.code) 14.dp else 28.dp)).padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Words(say("Bảng hôm nay", "Today's board"), 17.sp, weight = FontWeight.SemiBold)
                val streak = rememberStreak().now
                if (streak > 1) Box(Modifier.background(c.accent, c.pill(10.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) { Words(say("$streak ngày liên tiếp", "$streak-day streak"), 12.sp, color = c.onAccent, weight = FontWeight.Bold) }
            }
            val b = board
            val list = b?.list
            val song = b?.songs?.firstOrNull()
            if (b == null || (list == null && song == null)) Words(say("Hôm nay bạn chưa nghe bài nào.", "Nothing played yet today."), 14.sp, Modifier.padding(top = 12.dp), color = c.soft)
            else Box(Modifier.padding(top = 12.dp).fillMaxWidth().height(168.dp).tap(list?.title ?: song!!.song.title, 0.98f) { show(today, b) }.clip(RoundedCornerShape(if (c.code) 8.dp else 20.dp)).background(c.wait)) {
                Picture(list?.thumb ?: song?.song?.thumb, 900)
                Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0.3f to Color.Transparent, 1f to Color(0xB8000000))))
                Well(20.dp)
                Row(Modifier.align(Alignment.BottomStart).padding(start = 14.dp, end = 12.dp, bottom = 12.dp), Arrangement.spacedBy(12.dp), Alignment.Bottom) {
                    Column(Modifier.weight(1f)) {
                        Words(say("Nghe nhiều nhất hôm nay, ${list?.plays ?: song!!.plays} lần", "Most played today, ${list?.plays ?: song!!.plays} times") + say(", ${b.minutes} phút", ", ${b.minutes} min"), 11.5.sp, color = Color(0xD9FFFFFF), weight = FontWeight.SemiBold)
                        Words(list?.title ?: song!!.song.title, 17.sp, Modifier.padding(top = 2.dp), color = Color.White, weight = FontWeight.Bold)
                        Words(if (list != null) "Playlist" else song!!.song.artist, 12.sp, color = Color(0xBFFFFFFF))
                    }
                    Box(Modifier.size(40.dp).background(c.accent, CircleShape), Alignment.Center) { Icon(Glyphs.play, 15.dp, c.onAccent) }
                }
            }
        }
    }
}

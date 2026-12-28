package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.keep.Stats
import com.henrywizzrd.zyx.android.keep.statsOf
import com.henrywizzrd.zyx.android.play.Now
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

internal fun tongue(): Locale = if (say("v", "e") == "v") Locale.forLanguageTag("vi") else Locale.US
internal fun many(n: Number): String = "%,d".format(if (say("v", "e") == "v") Locale.GERMANY else Locale.US, n.toLong())
private const val DAY = 86_400_000L

/** What was heard in a week, a month or a year (ZYX Lab, src/screens/StatsScreen.tsx). */
@Composable
fun StatsPage(onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    var span by remember { mutableStateOf("week") }
    val parts = when (span) { "week" -> 7; "month" -> 30; else -> 12 }
    val long = if (span == "year") 365 * DAY / 12 else DAY
    val since = remember(span) { LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - parts * long }
    val s by produceState<Stats?>(null, span, Library.recent) { value = statsOf(Library.heard(since), since, parts, long) }
    Column(Modifier.fillMaxSize().nestedScroll(DockState.watch).verticalScroll(rememberScrollState()).padding(start = PAGE_SIDE, end = PAGE_SIDE, bottom = dockSpace())) {
        PageHead(say("Thống kê nghe nhạc", "Listening stats"), onBack)
        Pick2(listOf("week" to say("Tuần", "Week"), "month" to say("Tháng", "Month"), "year" to say("Năm", "Year")), span) { span = it }
        val now = s ?: return@Column
        if (now.plays == 0) { Note(say("Chưa có gì để thống kê. Nghe vài bài rồi quay lại đây nhé.", "Nothing to show yet. Play a few songs and come back.")); return@Column }
        Card {
            Words(when (span) { "week" -> say("7 ngày qua bạn đã nghe", "In the last 7 days you listened to"); "month" -> say("30 ngày qua bạn đã nghe", "In the last 30 days you listened to"); else -> say("12 tháng qua bạn đã nghe", "In the last 12 months you listened to") }, 14.sp, color = c.soft, weight = FontWeight.SemiBold)
            Row(Modifier.padding(top = 2.dp), Arrangement.spacedBy(6.dp), Alignment.Bottom) {
                Words(many((now.secs / 60).toInt()), 44.sp, weight = FontWeight.ExtraBold)
                Words(say("phút", "minutes"), 20.sp, Modifier.padding(bottom = 7.dp), color = c.soft, weight = FontWeight.Bold)
            }
            Words(say("${many(now.plays)} lượt nghe, ${many(now.songs)} bài, ${many(now.artists)} nghệ sĩ", "${many(now.plays)} plays, ${many(now.songs)} songs, ${many(now.artists)} artists"), 13.sp, Modifier.padding(top = 4.dp), color = c.soft)
            Bars(now.parts, 120.dp, if (span == "month") 2.dp else 5.dp, 4.dp, now.parts.lastIndex, 0.75f) { i ->
                val d = Instant.ofEpochMilli(since + i * long + if (span == "year") long / 2 else 0).atZone(ZoneId.systemDefault())
                when (span) { "week" -> d.dayOfWeek.getDisplayName(TextStyle.SHORT, tongue()); "month" -> if (i % 5 == 4) "${d.dayOfMonth}" else ""; else -> "${d.monthValue}" }
            }
        }
        val peak = now.hours.indices.maxByOrNull { now.hours[it] } ?: 0
        Card {
            Words(say("Giờ hay nghe", "When you listen"), 17.sp, weight = FontWeight.ExtraBold)
            Words(say("Nghe nhiều nhất khoảng %02d:00".format(peak), "Most listening around %02d:00".format(peak)), 13.sp, Modifier.padding(top = 2.dp), color = c.soft)
            Bars(now.hours, 64.dp, 2.dp, 2.dp, peak, 0.55f, null)
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), Arrangement.SpaceBetween) { for (x in listOf("0h", "6h", "12h", "18h", "24h")) Words(x, 10.sp, color = c.soft, weight = FontWeight.SemiBold) }
        }
        Card {
            Words(say("Bài nghe nhiều nhất", "Top songs"), 17.sp, Modifier.padding(bottom = 6.dp), weight = FontWeight.ExtraBold)
            now.top.take(5).forEachIndexed { i, o ->
                Row(Modifier.fillMaxWidth().tap(null, 0.98f, onHold = { openSongMenu(o.song) }) { Now.play(now.top.map { it.song }, i) }.padding(vertical = 6.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                    Words("${i + 1}", 15.sp, Modifier.width(18.dp), if (i == 0) c.mark else c.soft, FontWeight.ExtraBold, align = TextAlign.Center)
                    Cover(o.song.thumb, 44.dp, 8.dp)
                    Column(Modifier.weight(1f)) {
                        Words(o.song.title, 15.sp, weight = FontWeight.Bold)
                        Words(o.song.artist, 13.sp, color = c.soft)
                    }
                    Words(say("${o.plays} lượt", if (o.plays == 1) "1 play" else "${o.plays} plays"), 12.sp, color = c.soft, weight = FontWeight.SemiBold)
                }
            }
        }
        if (now.loved.isNotEmpty()) Card {
            Words(say("Nghệ sĩ nghe nhiều nhất", "Top artists"), 17.sp, Modifier.padding(bottom = 10.dp), weight = FontWeight.ExtraBold)
            LazyRow(contentPadding = PaddingValues(0.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(now.loved.take(8), { it.name }) { a ->
                    Column(Modifier.width(84.dp).tap(a.name, 0.96f) { openArtist(context, mainArtist(a.name)) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(if (a === now.loved[0]) Modifier.border(2.dp, c.accent, CircleShape) else Modifier) { Cover(Artists.picture(a.name) ?: a.thumb, 72.dp, 36.dp) }
                        Words(a.name, 13.sp, Modifier.padding(top = 6.dp), weight = FontWeight.Bold)
                        Words("${many((a.secs / 60).toInt())} ${say("phút", "min")}", 11.sp, color = c.soft)
                    }
                }
            }
        }
    }
}

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) = LocalColors.current.let { c -> Column(Modifier.padding(top = 14.dp).fillMaxWidth().raised(c, RoundedCornerShape(if (c.code) 14.dp else 22.dp)).padding(16.dp), content = content) }

@Composable
private fun Bars(of: List<Float>, tall: Dp, round: Dp, gap: Dp, lit: Int, dim: Float, name: ((Int) -> String)?) {
    val c = LocalColors.current
    val most = of.max().coerceAtLeast(1f)
    Row(Modifier.padding(top = 16.dp).fillMaxWidth().height(tall).semantics { contentDescription = of.joinToString(", ") { "${(it / 60).toInt()}" } }, Arrangement.spacedBy(gap), Alignment.Bottom) {
        of.forEachIndexed { i, v ->
            Column(Modifier.weight(1f).fillMaxHeight(), Arrangement.Bottom, Alignment.CenterHorizontally) {
                Box(Modifier.weight(1f).fillMaxWidth(), Alignment.BottomCenter) { if (v > 0) Spacer(Modifier.fillMaxWidth().fillMaxHeight((v / most).coerceAtLeast(0.04f)).background(c.accent.copy(alpha = if (i == lit) 1f else dim), RoundedCornerShape(round))) }
                if (name != null) Words(name(i), 10.sp, Modifier.padding(top = 4.dp), color = c.soft, weight = FontWeight.SemiBold)
            }
        }
    }
}

package com.henrywizzrd.zyx.android.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Streak
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

fun ringName(id: String) = when (id) {
    "ice" -> say("Băng", "Ice")
    "neon" -> "Neon"
    "rainbow" -> say("Cầu vồng", "Rainbow")
    "gold" -> say("Vàng", "Gold")
    else -> say("Kim cương", "Diamond")
}

private val RAMP = listOf(0.16f, 0.24f, 0.34f, 0.46f, 0.6f, 0.78f, 1f)

private fun dayName(d: LocalDate) = when (d.dayOfWeek) {
    DayOfWeek.MONDAY -> say("T2", "Mon")
    DayOfWeek.TUESDAY -> say("T3", "Tue")
    DayOfWeek.WEDNESDAY -> say("T4", "Wed")
    DayOfWeek.THURSDAY -> say("T5", "Thu")
    DayOfWeek.FRIDAY -> say("T6", "Fri")
    DayOfWeek.SATURDAY -> say("T7", "Sat")
    else -> say("CN", "Sun")
}

/**
 * The streak card of ZYX Lab (src/components/StreakCard.tsx, Default style): the number of days, the last seven days and one
 * thing to do. [why]: "unlock" (a new ring), "risk" (evening, nothing played yet), "hello" (first look of the day) or "look".
 */
fun openStreak(why: String = "look", ring: String? = null) = Popup.card { close ->
    val c = LocalColors.current
    val s = rememberStreak()
    val today = LocalDate.now()
    val days = if (ring != null) Streak.RINGS.first { it.first == ring }.second else s.now
    val set = Library.days.toSet() + Kept.frozen
    Column(Modifier.widthIn(max = 400.dp).padding(horizontal = 6.dp).fillMaxWidth().background(c.sheet, RoundedCornerShape(if (c.code) 16.dp else if (c.paper) 30.dp else 40.dp)).then(if (c.code) Modifier.border(1.dp, Color(0xFF23907F), RoundedCornerShape(16.dp)) else Modifier).verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            val big = if (days > 99) 60f else 84f
            BasicText("$days", style = TextStyle(color = if (c.paper) c.accent else c.text, fontSize = big.sp, fontFamily = if (c.paper) ROUND else null, fontWeight = if (c.paper) FontWeight.Normal else FontWeight.ExtraBold, letterSpacing = (-4).sp, lineHeight = (big * 0.92f).sp, lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)))
            Column(Modifier.weight(1f)) {
                Words(say("ngày liên tiếp", "day streak"), 20.sp, weight = FontWeight.Bold)
                Words(
                    when {
                        ring != null -> say("Đã mở khoá viền ${ringName(ring)}", "You unlocked the ${ringName(ring)} border")
                        why == "risk" -> say("Chuỗi mất lúc 0 giờ nếu hôm nay chưa nghe", "Nothing played today, it ends at midnight")
                        s.today -> say("Hôm nay đã tính rồi", "Today counts already")
                        s.now > 0 -> say("Nghe một bài để giữ chuỗi", "Play a song to keep it going")
                        else -> say("Nghe một bài để bắt đầu chuỗi mới", "Play a song to start a new streak")
                    }, 14.sp, Modifier.padding(top = 4.dp), color = c.soft, lines = 2,
                )
            }
        }
        Row(Modifier.padding(top = 18.dp, bottom = 20.dp).fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            for (i in 0..6) {
                val day = today.minusDays(6L - i)
                val now = i == 6
                val on = day.toString() in set
                Column(Modifier.weight(if (now) 1.32f else 1f), Arrangement.spacedBy(7.dp), Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(38.dp, 54.dp).background(if (on) c.accent.copy(alpha = RAMP[i]) else c.fill, RoundedCornerShape(19.dp)).then(if (now && !on) Modifier.border(2.dp, c.accent, RoundedCornerShape(19.dp)) else Modifier),
                        Alignment.Center,
                    ) { if (on) Icon(Glyphs.tick, 20.dp, if (i > 3) c.onAccent else c.accent) }
                    Words(if (now) say("Hôm nay", "Today") else dayName(day), 12.sp, color = if (now) c.text else c.soft, weight = if (now) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
        val song = Now.song
        if (ring != null) Row(Modifier.fillMaxWidth().background(c.fill, RoundedCornerShape(24.dp)).padding(10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Box(Modifier.size(52.dp), Alignment.Center) { Avatar(46.dp, ring) }
            Words(ringName(ring), 16.sp, Modifier.weight(1f), weight = FontWeight.Bold)
            Box(Modifier.height(46.dp).tap(null, 0.96f) { Kept.wear(ring); close() }.background(c.accent, CircleShape).padding(horizontal = 18.dp), Alignment.Center) { Words(say("Đeo viền", "Wear it"), 15.sp, color = c.onAccent, weight = FontWeight.Bold) }
        } else if (song != null) Row(Modifier.fillMaxWidth().tap(say("Nghe tiếp", "Keep listening") + ": ${song.title}, ${song.artist}", 0.98f) { if (!Now.playing) Now.toggle(); close() }.background(c.fill, RoundedCornerShape(24.dp)).padding(10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Cover(song.thumb, 52.dp, 14.dp)
            Column(Modifier.weight(1f)) {
                Words(song.title, 16.sp, weight = FontWeight.Bold)
                Words(song.artist, 13.sp, Modifier.padding(top = 2.dp), color = c.soft)
            }
            Box(Modifier.size(48.dp).background(c.accent, CircleShape), Alignment.Center) { PlayPauseIcon(false, 18.dp, c.onAccent) }
        } else Box(Modifier.fillMaxWidth().height(50.dp).tap(null, 0.98f) { close.then { Tabs.go(Tab.Search) } }.background(c.accent, CircleShape), Alignment.Center) { Words(say("Tìm một bài để nghe", "Find a song to play"), 16.sp, color = c.onAccent, weight = FontWeight.Bold) }
        Row(Modifier.fillMaxWidth().padding(top = 5.dp), Arrangement.Center) {
            if (why == "risk" && freezeLeft()) Quiet(say("Dùng lượt giữ chuỗi (còn 1)", "Use my streak keeper (1 left)")) { Kept.freeze(today.toString()); close() }
            Quiet(if (why == "look") say("Đóng", "Close") else say("Để sau", "Later")) { close() }
        }
    }
}

@Composable
private fun Quiet(text: String, onTap: () -> Unit) = Box(Modifier.tap(null, 0.96f, onClick = onTap).padding(horizontal = 14.dp, vertical = 11.dp)) { Words(text, 14.5.sp, color = LocalColors.current.soft, weight = FontWeight.SemiBold) }

/** One day a week can be kept without music; it comes back every Monday. */
private fun freezeLeft(): Boolean {
    val monday = LocalDate.now().with(DayOfWeek.MONDAY)
    return Kept.frozen.none { runCatching { !LocalDate.parse(it).isBefore(monday) }.getOrDefault(false) }
}

/** Looks whether there is something to say each time the app comes to the front (ZYX Lab, src/components/AlexMessage.tsx). */
@Composable
fun StreakWatch(front: Int) {
    val s = rememberStreak()
    LaunchedEffect(front) {
        delay(if (front <= 1) 1800 else 800)
        val seen = Kept.ringSeen
        if (seen == null) { // rings earned before this card existed are simply worn
            Kept.sawRing(s.ring ?: "none")
            s.ring?.let(Kept::wear)
            return@LaunchedEffect
        }
        if (Popup.up || Sheet.up) return@LaunchedEffect
        val today = LocalDate.now().toString()
        val done = Kept.streakShown.let { if (it.startsWith(today)) it else today }
        val hour = LocalTime.now().hour
        val ring = s.ring
        val why = when {
            ring != null && ring != seen -> "unlock"
            s.now > 0 && !s.today && hour >= 18 && "risk" !in done -> "risk"
            s.now > 0 && !s.today && hour >= 5 && "hello" !in done && "risk" !in done -> "hello"
            else -> return@LaunchedEffect
        }
        if (why == "unlock") Kept.sawRing(ring!!) else Kept.showedStreak("$done,$why")
        AppLog.add("ui", "streak card: $why, ${s.now} days · ui/StreakCard.kt StreakWatch()")
        openStreak(why, if (why == "unlock") ring else null)
    }
}

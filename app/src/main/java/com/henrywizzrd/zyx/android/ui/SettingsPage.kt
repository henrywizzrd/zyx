package com.henrywizzrd.zyx.android.ui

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

/** Settings of the trial builds: the player's look, new builds, and what the developer needs to find a fault. */
@Composable
fun SettingsPage() {
    val c = LocalColors.current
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
    Column(Modifier.fillMaxSize().nestedScroll(DockState.watch).verticalScroll(rememberScrollState()).statusBarsPadding().padding(16.dp, 14.dp).padding(bottom = dockSpace()), Arrangement.spacedBy(12.dp)) {
        Words(nameOf(Tab.Settings), 30.sp, weight = FontWeight.ExtraBold)
        Card {
            Words(say("Kiểu trình phát", "Player look"), 16.sp, Modifier.padding(bottom = 6.dp), weight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for ((id, name) in listOf("classic" to say("Mặc định", "Classic"), "minimal" to say("Tối giản", "Minimal"))) Choice(name, Kept.look == id, Modifier.weight(1f)) { Kept.chooseLook(id) }
            }
        }
        Card {
            Words("ZYX Android ${BuildConfig.VERSION_NAME}", 16.sp, weight = FontWeight.SemiBold)
            Words(BuildConfig.COMMIT, 13.5.sp, color = c.soft)
            Words(frames, 13.5.sp, color = c.soft, lines = 2)
        }
        val fresh = Update.fresh
        if (fresh != null) Line(say("Tải bản mới ${fresh.name}", "Get the new build ${fresh.name}"), null) { Update.open(context, fresh) }
        else Line(say("Tìm bản mới", "Look for a new build"), looked) {
            looked = say("Đang tìm…", "Looking…")
            scope.launch {
                val answered = Update.look(true)
                looked = if (Update.fresh != null) null else if (answered) say("Chưa có bản nào mới hơn", "There is nothing newer yet") else say("Không hỏi được, thử lại sau nhé", "No answer, try again later")
            }
        }
        Card {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val name = say("Tự báo lỗi cho nhà phát triển", "Report faults to the developer")
                Column(Modifier.weight(1f)) {
                    Words(name, 16.sp, weight = FontWeight.SemiBold, lines = 2)
                    Words(say("Kiểu máy, số lần lỗi và nhật ký của ngày bị văng hoặc bị đứng", "Phone model, counts, and the log of a day the app crashed or froze"), 13.5.sp, color = c.soft, lines = 3)
                }
                Switch(name, Kept.report) { Kept.switchReport(it) }
            }
        }
        Line(say("Gửi nhật ký hôm nay", "Send today's log"), mailed) {
            mailed = say("Đang gửi…", "Sending…")
            scope.launch {
                mailed = when (Report.mail()) {
                    Report.Sent.Yes -> say("Đã gửi, cảm ơn cậu!", "Sent, thank you!")
                    Report.Sent.TooMany -> say("Hôm nay gửi đủ rồi, mai gửi tiếp nhé", "Enough for today, please send again tomorrow")
                    Report.Sent.No -> say("Chưa gửi được, thử lại sau nhé", "Not sent, try again later")
                }
            }
        }
        Line(if (copied) say("Đã chép nhật ký", "Log copied") else say("Chép nhật ký hôm nay", "Copy today's log"), null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) { AppLog.days().firstOrNull()?.let(Report::text).orEmpty().takeLast(200_000) }
                (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("ZYX log", text))
                copied = true
            }
        }
    }
}

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxWidth().background(LocalColors.current.card, RoundedCornerShape(20.dp)).padding(16.dp), Arrangement.spacedBy(6.dp), content = content)

@Composable
private fun Line(name: String, sub: String?, onTap: () -> Unit) {
    val c = LocalColors.current
    Box(Modifier.fillMaxWidth().tap(null, 0.98f, onClick = onTap).background(c.card, RoundedCornerShape(20.dp)).padding(16.dp, 0.dp).height(if (sub == null) 54.dp else 70.dp), Alignment.CenterStart) {
        Column {
            Words(name, 16.sp, weight = FontWeight.SemiBold)
            if (sub != null) Words(sub, 13.5.sp, color = c.soft)
        }
    }
}

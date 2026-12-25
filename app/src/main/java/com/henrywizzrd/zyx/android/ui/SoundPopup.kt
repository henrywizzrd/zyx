package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.play.Fx
import kotlinx.coroutines.delay
import java.util.Locale

/** Audio mode: the headphones in the player. */
fun openSound() = Popup.open {
    val c = LocalColors.current
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp), Arrangement.spacedBy(10.dp)) {
        Words(say("Chế độ âm thanh", "Audio mode"), 22.sp, Modifier.padding(start = 4.dp, bottom = 2.dp), weight = FontWeight.ExtraBold)
        Block {
            Line("8D", say("Tiếng xoay quanh bạn, nên đeo tai nghe", "Sound moves around you, best with headphones"), Fx.showAround) { Fx.switchAround(it) }
        }
        Block {
            Line(say("Tiếng vang", "Reverb"), listOf(say("Phòng thu", "Studio"), say("Phòng", "Room"), say("Nhà thờ", "Church"), say("Thánh đường", "Cathedral"))[(Fx.showRoom * 3.99f).toInt().coerceIn(0, 3)], Fx.showReverb) { Fx.switchReverb(it) }
            if (Fx.showReverb) Slide(say("Độ rộng của phòng", "Room size"), { Fx.showRoom }, { Fx.chooseRoom(it) }, { Fx.chooseRoom(it) }, fill = c.accent, track = rail(c))
        }
        Block {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Words(say("Tốc độ", "Speed"), 16.sp, weight = FontWeight.SemiBold)
                Words(String.format(Locale.US, "%.2fx", Fx.speed), 16.sp, color = if (Fx.speed == 1f) c.soft else c.accent, weight = FontWeight.Bold)
            }
            Slide(say("Tốc độ", "Speed"), { (Fx.speed - 0.5f) / 1.5f }, { Fx.changeSpeed(0.5f + it * 1.5f) }, { Fx.changeSpeed(0.5f + it * 1.5f) }, fill = c.accent, track = rail(c))
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), Arrangement.spacedBy(8.dp)) {
                for ((v, name) in listOf(0.85f to "Slowed", 1f to say("Gốc", "Normal"), 1.15f to "Sped up", 1.25f to "Nightcore")) Choice(name, Fx.speed == v, Modifier.weight(1f)) { Fx.changeSpeed(v) }
            }
        }
        Block {
            var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
            LaunchedEffect(Fx.sleepAt) {
                while (Fx.sleepAt > 0) {
                    now = System.currentTimeMillis()
                    delay(5000)
                }
            }
            val left = ((Fx.sleepAt - now + 59_999) / 60_000).coerceAtLeast(1)
            val set = Fx.sleepAt > 0 || Fx.sleepAtEnd
            Row(Modifier.fillMaxWidth().height(28.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Words(say("Hẹn giờ tắt nhạc", "Sleep timer"), 16.sp, weight = FontWeight.SemiBold)
                Words(if (Fx.sleepAt > 0) say("còn $left phút", "$left min left") else if (Fx.sleepAtEnd) say("hết bài này", "song end") else say("đang tắt", "off"), 14.sp, color = if (set) c.accent else c.soft, weight = FontWeight.SemiBold)
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), Arrangement.spacedBy(8.dp)) {
                for (m in listOf(15, 30, 60)) Choice(say("$m phút", "$m min"), false, Modifier.weight(1f)) { Fx.sleepIn(m) }
                Choice(say("Hết bài", "Song end"), Fx.sleepAtEnd, Modifier.weight(1f)) { Fx.sleepAtSongEnd() }
            }
            if (set) Choice(say("Tắt hẹn giờ", "Turn off"), false, Modifier.fillMaxWidth().padding(top = 8.dp)) { Fx.wake() }
        }
    }
}

/** The empty part of a bar or a switch: seen on every card. */
private fun rail(c: Colors) = if (c.dark) Color(0x33FFFFFF) else Color(0x26141518)

@Composable
private fun Block(content: @Composable ColumnScope.() -> Unit) {
    val c = LocalColors.current
    Column(Modifier.fillMaxWidth().background(if (c.dark) Color(0x12FFFFFF) else c.page, RoundedCornerShape(24.dp)).padding(16.dp, 12.dp), content = content)
}

@Composable
private fun Line(title: String, note: String, on: Boolean, onSwitch: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Words(title, 16.sp, weight = FontWeight.SemiBold)
            Words(note, 13.sp, color = LocalColors.current.soft, lines = 2)
        }
        Switch(title, on, onSwitch)
    }
}

@Composable
fun Choice(name: String, on: Boolean, modifier: Modifier, onTap: () -> Unit) {
    val c = LocalColors.current
    Box(modifier.height(44.dp).tap(null, 0.95f, onClick = onTap).background(if (on) c.accent else c.chosen, RoundedCornerShape(14.dp)), Alignment.Center) {
        Words(name, 13.sp, color = if (on) (if (c.dark) Color.Black else Color.White) else c.text, weight = FontWeight.SemiBold)
    }
}

@Composable
fun Switch(label: String, on: Boolean, onSwitch: (Boolean) -> Unit) {
    val c = LocalColors.current
    val v = animateFloatAsState(if (on) 1f else 0f, tween(180), label = "switch")
    Box(
        Modifier.semantics { contentDescription = label }.toggleable(on, role = Role.Switch, interactionSource = null, indication = null, onValueChange = onSwitch)
            .padding(vertical = 8.dp).size(50.dp, 30.dp).background(if (on) c.accent else rail(c), CircleShape),
    ) {
        Spacer(Modifier.padding(3.dp).size(24.dp).graphicsLayer { translationX = 20.dp.toPx() * v.value }.background(Color.White, CircleShape))
    }
}

package com.henrywizzrd.zyx.android.ui

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Live is closed while the listening rooms are rebuilt (ZYX Lab, src/screens/LiveTabScreen.tsx): a sign, nothing is asked for. */
@Composable
fun LivePage() = Box(Modifier.fillMaxSize()) {
    val c = LocalColors.current
    if (c.paper) return@Box Hanging()
    // Code: the sign stands in a window
    if (c.code) Spacer(Modifier.fillMaxSize().drawBehind { win(Offset(8.dp.toPx(), size.height * 0.26f), Size(size.width - 16.dp.toPx(), size.height * 0.48f), true) })
    Column(Modifier.fillMaxSize().padding(horizontal = 28.dp).padding(top = tabTop(), bottom = dockSpace()), Arrangement.Center, Alignment.CenterHorizontally) {
        Box(Modifier.size(240.dp, 126.dp).drawBehind {
            val u = 1.dp.toPx()
            drawRoundRect(Color(0xFFA86D3F), Offset(0f, 6 * u), Size(240 * u, 120 * u), CornerRadius(22 * u))
            drawRoundRect(Color(0xFFC9874F), Offset.Zero, Size(240 * u, 120 * u), CornerRadius(22 * u))
            for (y in listOf(34, 66, 98)) drawLine(Color(0xFFB97A45), Offset(16 * u, y * u), Offset(224 * u, y * u), 3 * u, StrokeCap.Round)
        }.padding(bottom = 6.dp), Alignment.Center) { Words("CLOSED", 44.sp, color = Color(0xFFFFF6E6), weight = FontWeight.Black) }
        Words(say("Live đang tạm đóng", "Live is closed for now"), 22.sp, Modifier.padding(top = 40.dp), weight = FontWeight.Black, align = TextAlign.Center, lines = 2)
        Words(
            say("Phòng nghe chung đang được làm lại. Chúng sẽ quay lại trong một bản cập nhật sau.", "We're rebuilding listening rooms. They'll be back in a later update."),
            15.sp, Modifier.padding(top = 8.dp), color = c.soft, align = TextAlign.Center, lines = 4,
        )
    }
    TabTop(nameOf(Tab.Live), { 0 }, { AvatarButton() })
}

/** Paper: the sign hangs in the picture, over the sea or before the waterfall. */
@Composable
private fun BoxScope.Hanging() {
    val c = LocalColors.current
    val s = paperScale()
    PageScene("live", { 0f }, with(LocalDensity.current) { rowDy().toPx() }, { Pages.stack.isEmpty() }) { HungSign() }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // a short phone: still above the mini player
        Column(Modifier.offset(y = minOf((474 * s).dp + rowDy(), maxHeight - dockSpace() - 92.dp)).padding(horizontal = 34.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Words(say("Live đang tạm đóng", "Live is closed for now"), 21.sp, weight = FontWeight.ExtraBold, align = TextAlign.Center)
            Words(say("Phòng nghe chung đang được làm lại. Chúng sẽ quay lại trong một bản cập nhật sau.", "We're rebuilding listening rooms. They'll be back in a later update."), 15.sp, Modifier.padding(top = 6.dp), color = c.soft, align = TextAlign.Center, lines = 4)
        }
    }
    TabTop(nameOf(Tab.Live), { 0 }, { AvatarButton() })
}

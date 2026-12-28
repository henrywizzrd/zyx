package com.henrywizzrd.zyx.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** The player looks, in the order of ZYX Lab (src/player/looks.ts): how each is called and what it is. */
object PlayerLooks {
    val all = listOf("classic", "vinyl", "halo", "beach", "fireplace", "frame", "minimal", "code", "paper")
    fun of(id: String) = if (id in all) id else "frame"
    fun name(id: String) = when (id) {
        "classic" -> say("Mặc định", "Classic"); "vinyl" -> say("Đĩa than", "Vinyl"); "halo" -> "Halo"; "beach" -> say("Bãi biển", "Beach"); "fireplace" -> say("Lò sưởi", "Fireplace")
        "minimal" -> say("Tối giản", "Minimal"); "code" -> "Code"; "paper" -> say("Giấy", "Paper"); else -> say("Khung vuông", "Frame")
    }
    fun hint(id: String) = when (id) {
        "classic" -> say("Ảnh bìa lớn, nút ở giữa", "A large cover, buttons in the middle")
        "vinyl" -> say("Đĩa than quay ở góc, thanh thời gian cong theo đĩa", "A record turning in the corner, the time along its edge")
        "halo" -> say("Thời gian là một vòng quanh ảnh bìa", "The time as a ring round the cover")
        "beach" -> say("Ảnh bìa vùi trong cát, lời nổi trên mặt biển", "The cover half buried in sand, lyrics afloat on the sea")
        "fireplace" -> say("Căn phòng ấm, lời bay lên theo khói", "A warm room, lyrics rise with the smoke")
        "minimal" -> say("Đen, trắng và một màu xám", "Black, white and one grey")
        "code" -> say("Bài hát là một file code, lời tự gõ ra", "The song is a file, its lyrics type themselves")
        "paper" -> say("Sóng giấy nhiều lớp, thuyền chạy trên thanh thời gian", "Cut paper waves, a boat on the time line")
        else -> say("Thời gian chạy quanh ảnh bìa, lời luôn hiện bên dưới", "The time runs round the cover, lyrics always below")
    }
}

/** Every look with light letters over a dark player, but these. */
internal fun lightPlayer(look: String, dark: Boolean) = look == "paper" || look == "beach" || look == "minimal" && !dark || look == "halo" && Kept.halo in listOf("white", "pop") || look == "halo" && Kept.halo == "dot" && !Kept.wear.dotDark || look == "halo" && Kept.halo == "material" && !Kept.wear.colors(dark).dark

@Composable
fun PlayerOf(look: String) = if (androidx.compose.ui.platform.LocalConfiguration.current.let { it.screenWidthDp > it.screenHeightDp }) SidePlayer(look) else when (look) {
    "minimal" -> MinimalPlayer(); "classic" -> ClassicPlayer(); "paper" -> PaperPlayer(); "code" -> CodePlayer()
    "vinyl" -> VinylPlayer(); "halo" -> HaloPlayer(); "beach" -> BeachPlayer(); "fireplace" -> FirePlayer(); else -> FramePlayer()
}

/** Holding the open player still: it steps back, and the other looks stand beside it, each playing the same song. */
object PlayerPick { var open by mutableStateOf(false) }

/** Watches for a finger that rests on the player. Anything that handles the touch, or moves, calls it off. */
@Composable
fun Modifier.holdToPick(on: Boolean): Modifier {
    val touch = LocalHapticFeedback.current
    return if (!on) this else pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = true, pass = PointerEventPass.Main)
            val ended = withTimeoutOrNull(500) {
                while (true) {
                    val e = awaitPointerEvent(PointerEventPass.Main)
                    val c = e.changes.first()
                    if (e.changes.size > 1 || !c.pressed || c.isConsumed || (c.position - down.position).getDistance() > viewConfiguration.touchSlop) return@withTimeoutOrNull true
                }
                @Suppress("UNREACHABLE_CODE") true
            }
            if (ended == null) {
                touch.performHapticFeedback(HapticFeedbackType.LongPress)
                AppLog.add("ui", "player picker opened · ui/PlayerPick.kt holdToPick()")
                PlayerPick.open = true
                while (true) { val e = awaitPointerEvent(PointerEventPass.Initial); e.changes.forEach { it.consume() }; if (e.changes.none { it.pressed }) break }
            }
        }
    }
}

@Composable
fun PlayerPicker() = BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black).drawBehind {
    Now.haze?.let { drawCover(it, Rect(0f, 0f, size.width, size.height)) }
    drawRect(Color(0x99000000))
}.pointerInput(Unit) { detectTapGestures { } }) {
    val scope = rememberCoroutineScope()
    val from = remember { PlayerLooks.all.indexOf(PlayerLooks.of(Kept.look)) }
    val pages = rememberPagerState(from) { PlayerLooks.all.size }
    val out = remember { Animatable(0f) }
    LaunchedEffect(Unit) { out.animateTo(1f, tween(360, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) }
    fun leave(take: String?) = scope.launch {
        if (take != null && take != Kept.look) { AppLog.add("ui", "player look: ${Kept.look} -> $take · ui/PlayerPick.kt PlayerPicker()"); Kept.chooseLook(take) }
        out.animateTo(0f, tween(260, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)))
        PlayerPick.open = false
    }
    BackHandler { leave(null) }
    val z = 0.62f
    val w = maxWidth
    val h = maxHeight
    val foot = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    HorizontalPager(pages, Modifier.fillMaxSize().padding(bottom = 86.dp), pageSize = PageSize.Fixed(w * z), pageSpacing = 14.dp, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = w * (1 - z) / 2), key = { PlayerLooks.all[it] }) { i ->
        val look = PlayerLooks.all[i]
        Box(Modifier.fillMaxSize().clearAndSetSemantics { contentDescription = PlayerLooks.name(look) }, Alignment.Center) {
            Box(Modifier.requiredSize(w, h).graphicsLayer {
                val v = out.value
                val mine = i == pages.currentPage
                scaleX = if (mine) 1 + (z - 1) * v else z
                scaleY = scaleX
                translationY = if (mine) 43.dp.toPx() * (1 - v) else 0f
                alpha = if (mine) 1f else v
                shape = RoundedCornerShape(if (v == 0f) 0.dp else 44.dp)
                clip = true
            }.background(Color.Black)) {
                PlayerOf(look)
                Spacer(Modifier.fillMaxSize().pointerInput(look) { detectTapGestures { if (i == pages.currentPage) leave(look) else scope.launch { pages.animateScrollToPage(i) } } })
            }
        }
    }
    Column(Modifier.align(Alignment.BottomCenter).padding(bottom = foot + 18.dp).fillMaxWidth().graphicsLayer { alpha = out.value }, Arrangement.spacedBy(3.dp), Alignment.CenterHorizontally) {
        val look = PlayerLooks.all[pages.currentPage]
        Words(PlayerLooks.name(look), 19.sp, color = Color.White, weight = FontWeight.Bold)
        Words(PlayerLooks.hint(look), 13.5.sp, Modifier.padding(horizontal = 28.dp), color = Color(0xB3FFFFFF), align = TextAlign.Center, lines = 2)
        Row(Modifier.padding(top = 8.dp), Arrangement.spacedBy(6.dp)) { for (i in PlayerLooks.all.indices) Spacer(Modifier.size(if (i == pages.currentPage) 16.dp else 6.dp, 6.dp).background(if (i == pages.currentPage) Color.White else Color(0x59FFFFFF), CircleShape)) }
    }
}

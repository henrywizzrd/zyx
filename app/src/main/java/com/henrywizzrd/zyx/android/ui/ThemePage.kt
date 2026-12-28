package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val WIDE = 96.dp
private val TALL = 207.dp
private val GAP = 10.dp

/**
 * The theme page (ZYX Lab: src/screens/ThemeStudioScreen.tsx): swipe to a style and what it lets one pick is right there. It
 * changes a copy and the small drawings, not the app; the button puts the style and everything picked for it on in one go.
 */
@Composable
fun ThemePage(onBack: () -> Unit) {
    val c = LocalColors.current
    val phone = isSystemInDarkTheme()
    val scope = rememberCoroutineScope()
    val touch = LocalHapticFeedback.current
    var draft by remember { mutableStateOf(Kept.wear) }
    val now = Wear.STYLES.indexOf(Kept.wear.style).coerceAtLeast(0)
    val list = rememberLazyListState(now)
    val step = with(LocalDensity.current) { (WIDE + GAP).toPx() }
    fun place() = list.firstVisibleItemIndex + list.firstVisibleItemScrollOffset / step
    val mid by remember { derivedStateOf { place().roundToInt().coerceIn(0, Wear.STYLES.size - 1) } }
    LaunchedEffect(Unit) { snapshotFlow { mid }.drop(1).collect { touch.performHapticFeedback(HapticFeedbackType.SegmentTick) } }
    val style = Wear.STYLES[mid]
    val pick = draft.copy(style = style)
    val inUse = mid == now
    val changed = inUse && pick != Kept.wear

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().nestedScroll(DockState.watch).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = dockSpace() + 66.dp)) {
            PageHead(say("Giao diện", "Theme"), onBack)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val room = maxWidth
                LazyRow(
                    // the shelf runs over the page's sides to the edges of the screen
                    Modifier.wide(16.dp).height(TALL + 8.dp), list, PaddingValues(horizontal = (room + 32.dp - WIDE) / 2), horizontalArrangement = Arrangement.spacedBy(GAP), verticalAlignment = Alignment.CenterVertically,
                    flingBehavior = rememberSnapFlingBehavior(list),
                ) {
                    itemsIndexed(Wear.STYLES) { i, s ->
                        val look = remember(draft, s, phone) { draft.copy(style = s).colors(phone) }
                        Box(
                            Modifier.size(WIDE, TALL).graphicsLayer {
                                val far = abs(place() - i).coerceAtMost(1f)
                                alpha = 1f - 0.45f * far
                                scaleX = 1f - 0.13f * far
                                scaleY = scaleX
                            }.semantics { selected = i == mid; role = Role.RadioButton }.tap(Wear.name(s), 0.97f) { scope.launch { list.animateScrollToItem(i) } }
                                .clip(RoundedCornerShape(14.dp)).border(0.7.dp, c.line, RoundedCornerShape(14.dp)),
                        ) { if (look.paper) PaperArt(look.scene, Modifier.fillMaxSize()) else if (look.code) Spacer(Modifier.fillMaxSize().drawBehind { codeArt() }) else Drawing(look) }
                    }
                }
            }
            Words(Wear.name(style), 19.sp, Modifier.fillMaxWidth().padding(top = 6.dp), weight = FontWeight.SemiBold, align = TextAlign.Center)
            Words(
                when (style) {
                    "paper" -> say("Tranh giấy xếp lớp, mỗi lớp tự chuyển động", "A box of cut paper, every layer moving on its own")
                    "code" -> say("Màn hình máy Linux: mỗi mục một cửa sổ, bản đồ trôi phía sau", "A Linux desktop: every section a window, a map drifting behind")
                    "minimal" -> say("Đen, trắng và một màu xám, ảnh cũng vậy", "Black, white and one grey, pictures too")
                    "dot" -> say("Chữ chấm, đen trắng với một màu đỏ", "Dot lettering, black and white with one red")
                    "material" -> say("Khối mềm, mọi màu lấy từ một màu bạn chọn", "Soft shapes, every colour grown from the one you pick")
                    "pop" -> say("Viền đậm, bóng cứng, màu sắc tươi", "Thick outlines, hard shadows, bright colours")
                    "toon" -> say("Thẻ hoạt hình phủ tuyết, chữ tròn đậm", "Cartoon cards with snow on them, round heavy letters")
                    else -> say("Thẻ phẳng gọn, màu nút theo ý bạn", "Flat cards, buttons in the colour you like")
                }, 14.sp, Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 12.dp), color = c.soft, lines = 2, align = TextAlign.Center,
            )
            val shades = listOf("light" to say("Sáng", "Light"), "dark" to say("Tối", "Dark"))
            fun side(dark: Boolean) = if (dark) "dark" else "light"
            when (style) {
                "code" -> Unit
                "paper" -> Sides(listOf("sea" to say("Biển", "Sea"), "forest" to say("Rừng", "Forest")), draft.scene) { draft = draft.copy(scene = it) }
                "pop" -> {
                    Swatches(POPS.map { Triple(it.id, it.name, Brush.linearGradient(0f to it.page, 0.5f to it.page, 0.5f to it.accent, 1f to it.accent)) }, if (draft.popFollows) "" else draft.popTheme) { draft = draft.copy(popTheme = it, popFollows = false) }
                    Named(say("Viền", "Outline")); Sides(listOf("thin" to say("Mảnh", "Thin"), "bold" to say("Đậm", "Bold"), "chunky" to say("Rất đậm", "Chunky")), draft.popLine) { draft = draft.copy(popLine = it) }
                    Named(say("Bóng", "Shadow")); Sides(listOf("none" to say("Không", "None"), "short" to say("Ngắn", "Short"), "long" to say("Dài", "Long")), draft.popLift) { draft = draft.copy(popLift = it) }
                    Named(say("Màu bóng", "Shadow colour")); Sides(listOf("ink" to say("Mực", "Ink"), "accent" to say("Màu nút", "Button colour")), if (draft.popTinted) "accent" else "ink") { draft = draft.copy(popTinted = it == "accent") }
                    Named(say("Nền", "Background")); Sides(listOf("plain" to say("Trơn", "Plain"), "dots" to say("Chấm", "Dots"), "grid" to say("Ô lưới", "Grid")), draft.popGround) { draft = draft.copy(popGround = it) }
                    Row(Modifier.padding(top = 18.dp).fillMaxWidth().raised(c, RoundedCornerShape(20.dp)).padding(horizontal = 14.dp).height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                        val name = say("Theo sáng tối của máy", "Follow the phone's light and dark")
                        Words(name, 16.sp, Modifier.weight(1f), weight = FontWeight.Medium)
                        Switch(name, draft.popFollows) { draft = draft.copy(popFollows = it) }
                    }
                }
                "toon" -> {
                    Sides(shades, side(draft.toonDark)) { draft = draft.copy(toonDark = it == "dark") }
                    Named(say("Nền", "Background")); Sides(listOf("plain" to say("Trơn", "Plain"), "ice" to say("Băng", "Ice"), "night" to say("Đêm", "Night"), "band" to say("Màu", "Colour")), draft.toonGround) { draft = draft.copy(toonGround = it) }
                    if (draft.toonGround == "band") { Spacer(Modifier.height(12.dp)); Swatches(BANDS.mapIndexed { i, b -> Triple("$i", say("Màu nền ${i + 1}", "Background ${i + 1}"), SolidColor(if (draft.toonDark) b.second else b.first)) }, "${draft.toonBand}") { draft = draft.copy(toonBand = it.toInt()) } }
                    Named(say("Màu nút", "Button colour")); Swatches(TOONS.map { Triple(it.first, it.first, SolidColor(it.second)) }, draft.toonAccent) { draft = draft.copy(toonAccent = it) }
                }
                "minimal" -> Sides(shades, side(draft.minimalDark)) { draft = draft.copy(minimalDark = it == "dark") }
                "dot" -> Sides(shades, side(draft.dotDark)) { draft = draft.copy(dotDark = it == "dark") }
                "material" -> {
                    Sides(shades, side(draft.materialDark)) { draft = draft.copy(materialDark = it == "dark") }
                    Dots(draft.seed, true) { draft = draft.copy(seed = it) }
                }
                else -> {
                    Sides(listOf("" to say("Theo hệ thống", "System")) + shades, draft.shade) { draft = draft.copy(shade = it) }
                    Dots(draft.accent, pick.isDark(phone)) { draft = draft.copy(accent = it) }
                }
            }
        }
        val quiet = inUse && !changed
        Box(
            Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = dockSpace() + 4.dp).fillMaxWidth().height(50.dp)
                .tap(null, 0.98f, !quiet) { Kept.put(pick); draft = pick }
                .floating(c, if (c.minimal) RoundedCornerShape(16.dp) else c.pill(16.dp), if (quiet) c.float else c.accent),
            Alignment.Center,
        ) {
            Words(if (!inUse) say("Dùng ${Wear.name(style)}", "Use ${Wear.name(style)}") else if (changed) say("Dùng thay đổi này", "Use these changes") else say("Đang dùng", "In use"), 16.sp, color = if (quiet) c.soft else c.onAccent, weight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Named(text: String) = Words(text, 14.sp, Modifier.padding(start = 14.dp, top = 18.dp, bottom = 8.dp), color = LocalColors.current.soft, weight = FontWeight.Medium)

/** Round colours in one row. */
@Composable
private fun Swatches(all: List<Triple<String, String, Brush>>, at: String, onPick: (String) -> Unit) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().raised(c, RoundedCornerShape(20.dp)).padding(6.dp)) {
        for ((id, name, fill) in all) Box(Modifier.weight(1f).height(42.dp).semantics { selected = id == at; role = Role.RadioButton }.tap(name, 0.9f) { onPick(id) }, Alignment.Center) {
            Box(Modifier.size(38.dp).then(if (id == at) Modifier.border(2.5.dp, c.text, CircleShape) else Modifier), Alignment.Center) { Spacer(Modifier.size(28.dp).background(fill, CircleShape).border(1.dp, c.line, CircleShape)) }
        }
    }
}

/** Light, dark or as the phone says, side by side. */
@Composable
private fun Sides(ways: List<Pair<String, String>>, at: String, onPick: (String) -> Unit) {
    val c = LocalColors.current
    val round = RoundedCornerShape(if (c.minimal) 12.dp else 16.dp)
    Row(Modifier.fillMaxWidth().pressed(c, RoundedCornerShape(if (c.minimal) 14.dp else 19.dp)).padding(3.dp)) {
        for ((way, name) in ways) {
            val on = way == at
            Box(Modifier.weight(1f).height(38.dp).semantics { selected = on; role = Role.RadioButton }.tap(null, 0.97f) { onPick(way) }.then(if (on) Modifier.raised(c, round, if (c.style != "haze") c.knob else if (c.dark) Color(0xFF3A3B42) else Color.White) else Modifier), Alignment.Center) {
                Words(name, 15.sp, color = if (on) c.text else c.soft, weight = if (on) FontWeight.SemiBold else FontWeight.Medium)
            }
        }
    }
}

/** The colours, seven in a row on one card. */
@Composable
private fun Dots(at: String, dark: Boolean, onPick: (String) -> Unit) {
    val c = LocalColors.current
    Words(say("Màu nút", "Button colour"), 14.sp, Modifier.padding(start = 14.dp, top = 22.dp, bottom = 8.dp), color = c.soft, weight = FontWeight.Medium)
    Column(Modifier.fillMaxWidth().raised(c, RoundedCornerShape(20.dp)).padding(8.dp, 6.dp)) {
        for (row in ACCENTS.chunked(7)) Row {
            for (a in row) Box(Modifier.weight(1f).height(42.dp).semantics { selected = a.id == at; role = Role.RadioButton }.tap(a.name, 0.9f) { onPick(a.id) }, Alignment.Center) {
                Box(Modifier.size(38.dp).then(if (a.id == at) Modifier.border(2.5.dp, c.text, CircleShape) else Modifier), Alignment.Center) { Spacer(Modifier.size(28.dp).background(if (dark) a.dark else a.light, CircleShape).border(0.7.dp, c.line, CircleShape)) }
            }
        }
    }
}

/** A page of the app in one style, reduced to blocks (ZYX Lab: src/components/LookArt.tsx). */
@Composable
private fun Drawing(c: Colors) = Spacer(Modifier.fillMaxSize().drawBehind {
    val u = size.width / 100f
    val tall = size.height / u
    fun bar(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color) = drawRoundRect(color, Offset(x * u, y * u), Size(w * u, h * u), CornerRadius(r * u))
    fun box(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color) {
        if (c.pop) { bar(x + 2, y + 2, w, h, r, c.more.shadow); bar(x, y, w, h, r, c.text); return bar(x + 1, y + 1, w - 2, h - 2, r - 1, color) }
        if (c.toon) bar(x, y + 2, w, h, r, c.more.lip)
        if (c.style == "haze" || c.dot) bar(x, y + 1, w, h, r, Color.Black.copy(alpha = if (c.dark) 0.4f else 0.09f))
        bar(x, y, w, h, r, color)
    }
    val chrome = if (c.style == "haze") (if (c.dark) Color(0xFF26272D) else Color.White) else c.float
    val card = if (c.style == "haze" && c.dark) Color(0xFF24252B) else c.card
    drawRect(c.page)
    box(11f, 20f, 78f, 78f, 9f, if (c.minimal) (if (c.dark) Color(0xFF4A4A4A) else Color(0xFFCDCDCD)) else if (c.dot) (if (c.dark) Color(0xFF3E3E3C) else Color(0xFFC6C6C1)) else c.accent)
    bar(11f, 110f, 50f, 5.5f, 2.7f, c.text)
    bar(11f, 120f, 32f, 4f, 2f, c.text.copy(alpha = 0.36f))
    box(11f, 135f, 36f, 20f, 5f, card)
    box(53f, 135f, 36f, 20f, 5f, card)
    val dock = tall - 27
    box(9f, dock - 19, 82f, 13f, 6.5f, chrome)
    box(9f, dock, 63f, 15f, 7.5f, chrome)
    box(76f, dock, 15f, 15f, 7.5f, chrome)
})

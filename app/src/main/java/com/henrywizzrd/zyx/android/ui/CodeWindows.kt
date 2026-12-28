package com.henrywizzrd.zyx.android.ui

import android.graphics.BitmapShader
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.henrywizzrd.zyx.android.R
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.play.Now
import kotlin.coroutines.coroutineContext
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// The windows of the Code style (ZYX Lab: src/components/codeui): dark blocks with a thin edge whose title bar says where you
// are as a path. The one a page is about has an edge that runs from mint over green to sky.

private val RISE = arrayOf(0f to Mint.mint, 0.45f to Mint.green, 1f to Mint.sky)
private val NOT = Regex("[^\\p{L}\\p{N}]+")

/** "Recently played" → recently-played. */
fun slug(s: String): String = s.trim().lowercase().replace(NOT, "-").trim('-')

fun DrawScope.win(at: Offset, size: Size, on: Boolean, r: Dp = 14.dp) {
    val round = CornerRadius(r.toPx())
    drawRoundRect(Mint.win, at, size, round)
    val w = (if (on) 1.5.dp else 1.dp).toPx()
    val from = Offset(at.x + w / 2, at.y + w / 2)
    val box = Size(size.width - w, size.height - w)
    if (on) drawRoundRect(Brush.linearGradient(*RISE, start = at, end = Offset(at.x + size.width, at.y + size.height)), from, box, CornerRadius(round.x - w / 2), style = Stroke(w))
    else drawRoundRect(Mint.edge, from, box, CornerRadius(round.x - w / 2), style = Stroke(w))
}

fun Modifier.window(on: Boolean = false, r: Dp = 14.dp): Modifier = drawBehind { win(Offset.Zero, size, on, r) }

@Composable
fun Mono(text: String, size: Float = 13.5f, modifier: Modifier = Modifier, color: Color = Mint.text) = BasicText(text, modifier, TextStyle(color = color, fontSize = size.sp, fontFamily = MONO), maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
fun Path(name: String, size: Float = 14f, modifier: Modifier = Modifier, dir: String? = null) = BasicText(
    remember(name, dir) {
        buildAnnotatedString {
            withStyle(SpanStyle(Mint.green)) { append("~/") }
            if (dir != null) {
                withStyle(SpanStyle(Color(0xFFB9C8DF))) { append(slug(dir)) }
                withStyle(SpanStyle(Mint.green)) { append("/") }
            }
            append(slug(name))
        }
    }, modifier.semantics { heading(); contentDescription = name }, TextStyle(color = Mint.text, fontSize = size.sp, fontFamily = MONO), maxLines = 1, overflow = TextOverflow.Ellipsis,
)

@Composable
fun WinBar(name: String, glyph: Glyph?, modifier: Modifier = Modifier, onTap: (() -> Unit)? = null, right: @Composable RowScope.() -> Unit = {}) = Row(modifier.fillMaxWidth().height(42.dp).padding(horizontal = 13.dp), Arrangement.spacedBy(9.dp), Alignment.CenterVertically) {
    Row(Modifier.weight(1f).fillMaxHeight().then(if (onTap != null) Modifier.tap(name, 0.98f, onClick = onTap) else Modifier), Arrangement.spacedBy(9.dp), Alignment.CenterVertically) {
        if (glyph != null) Icon(glyph, 18.dp, Mint.mint)
        Path(name)
    }
    right()
}

/** What stands in the title bar of the window round a section; null outside of one. */
val LocalSection = staticCompositionLocalOf<Glyph?> { null }

/** A section of a page as a window of its own, a little wider than the page's margins. */
@Composable
fun Section(glyph: Glyph, first: Boolean, content: @Composable () -> Unit) = CompositionLocalProvider(LocalSection provides glyph) {
    Box(Modifier.padding(top = if (first) 0.dp else 6.dp).wide(8.dp).window().padding(start = 8.dp, end = 8.dp, bottom = 14.dp).fillMaxWidth()) { content() }
}

@Composable
fun Square(glyph: Glyph, label: String, on: Boolean, size: Dp = 42.dp, onTap: () -> Unit) = Box(
    Modifier.size(size).semantics { selected = on }.tap(label, onClick = onTap).background(if (on) Mint.mint else Mint.block, RoundedCornerShape(12.dp)).then(if (on) Modifier else Modifier.border(1.dp, Mint.blockEdge, RoundedCornerShape(12.dp))), Alignment.Center,
) { Icon(glyph, size * 0.48f, if (on) Mint.ink else Mint.text) }

/** A small graph made of dots, the way a system monitor in a terminal draws one. [v]: 0..1 per column. */
@Composable
fun DotGraph(v: List<Float>, rows: Int, modifier: Modifier) = Spacer(modifier.height((rows * 7).dp).drawBehind {
    val step = size.width / v.size
    val rise = 7.dp.toPx()
    val r = min(step, rise) * 0.33f
    v.forEachIndexed { i, h ->
        val full = if (h > 0) max(1, (h * rows).roundToInt()) else 0
        for (k in 0 until rows) {
            val t = k / rows.toFloat()
            drawCircle(if (k >= full) Color(0xFF24344F) else if (t < 0.4f) Mint.green else if (t < 0.75f) Mint.mint else Mint.sky, r, Offset(i * step + step / 2, (rows - 1 - k) * rise + rise / 2))
        }
    }
})

/** The four bars beside the song that plays; they stand still. */
@Composable
fun PlayingBars() = Row(Modifier.height(14.dp), Arrangement.spacedBy(1.5.dp), Alignment.Bottom) { for (h in listOf(9, 13, 7, 11)) Spacer(Modifier.size(3.dp, h.dp).background(Mint.mint, RoundedCornerShape(1.dp))) }

/** Where you are, on top of a page opened from another one: back, the path, more. */
@Composable
fun TopPath(dir: String, name: String, y: () -> Int, onBack: () -> Unit, more: @Composable RowScope.() -> Unit = {}) {
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 6.dp
    CodeEdge(top + 44.dp + 22.dp, y)
    Row(Modifier.fillMaxWidth().padding(top = top, start = 16.dp, end = 16.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
        TopButton(Glyphs.back, say("Quay lại", "Back"), onBack)
        Box(Modifier.weight(1f).height(44.dp).window(r = 16.dp).padding(horizontal = 12.dp), Alignment.Center) { Path(name, 13.5f, dir = dir) }
        more()
    }
}

/** The map goes on under what stays on top; a short veil only where the phone's clock is. */
@Composable
fun CodeEdge(tall: Dp, y: () -> Int) = Spacer(Modifier.fillMaxWidth().height(tall).graphicsLayer { alpha = (y() / 24.dp.toPx()).coerceIn(0f, 1f) }.background(Brush.verticalGradient(0f to Color(0xF20A1322), 0.62f to Color(0xD90A1322), 1f to Color(0x000A1322))))

// ---- one window round the rows of a long list: it is drawn behind the list, from its first item to its last

private fun DrawScope.behind(top: Float?, end: Float?) {
    val r = 40.dp.toPx()
    val a = top ?: -r
    val b = end ?: (size.height + r)
    if (b > a) win(Offset(8.dp.toPx(), a), Size(size.width - 16.dp.toPx(), b - a), true)
}

/** From item [from] to the last one, which has [foot] below it. */
fun Modifier.windowBehind(on: Boolean, list: LazyListState, from: Int, foot: Dp = 14.dp): Modifier = if (!on) this else drawBehind {
    val l = list.layoutInfo
    val shown = l.visibleItemsInfo
    val pad = -l.viewportStartOffset
    val one = shown.firstOrNull { it.index == from }
    val last = shown.lastOrNull()
    if (last == null || last.index < from) return@drawBehind
    behind(one?.let { (it.offset + pad).toFloat() }, if (last.index == l.totalItemsCount - 1) (last.offset + last.size + pad).toFloat() + foot.toPx() else null)
}

fun Modifier.windowBehind(on: Boolean, grid: LazyGridState, from: Int, foot: Dp = 14.dp): Modifier = if (!on) this else drawBehind {
    val l = grid.layoutInfo
    val shown = l.visibleItemsInfo
    val pad = -l.viewportStartOffset
    val one = shown.firstOrNull { it.index == from }
    val last = shown.lastOrNull()
    if (last == null || last.index < from) return@drawBehind
    behind(one?.let { (it.offset.y + pad).toFloat() }, if (last.index == l.totalItemsCount - 1) shown.maxOf { it.offset.y + it.size.height } + pad + foot.toPx() else null)
}

// ---- the map

private const val ROUND_TRIP = 16f // seconds

private object MapTime {
    val at = mutableFloatStateOf(5.4f) // the starting picture is the one of the approved stills
}

/** The contour map behind every page: it drifts all the time, but rests while the player covers it. */
@Composable
fun MapGround() {
    if (Build.VERSION.SDK_INT < 33) return Spacer(Modifier.fillMaxSize().background(Color(0xFF0B1C2A)))
    val seen by rememberSeen()
    LaunchedEffect(seen) {
        if (!seen || coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
        var was = 0L
        var due = 0f
        // one clock for every copy: the one inside a page that is being pushed lines up with the one behind it
        while (true) withFrameNanos { now ->
            if (was != 0L) due += min(0.1f, (now - was) / 1e9f)
            was = now
            if (due >= 1 / 20f) {
                MapTime.at.floatValue = (now / 1_000_000 % (ROUND_TRIP * 1000).toLong()) / 1000f
                due = 0f
            }
        }
    }
    MapPicture()
}

@RequiresApi(33)
@Composable
private fun MapPicture() {
    val res = LocalResources.current
    val shader = remember {
        val b = android.graphics.BitmapFactory.decodeResource(res, R.drawable.code_map, android.graphics.BitmapFactory.Options().apply { inScaled = false })
        shaderOf("map", CODE_MAP)?.apply { setInputBuffer("map", BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply { filterMode = BitmapShader.FILTER_MODE_LINEAR }) }
    }
    if (shader == null) return Spacer(Modifier.fillMaxSize().background(Color(0xFF0B1C2A)))
    Spacer(Modifier.fillMaxSize().drawBehind {
        shader.setFloatUniform("size", size.width / density, size.height / density)
        shader.setFloatUniform("px", density)
        shader.setFloatUniform("turn", (MapTime.at.floatValue / ROUND_TRIP * 2 * PI).toFloat())
        drawRect(ShaderBrush(shader))
    })
}

/** What lies behind a page: its colour, the sheets of paper, or the map. */
@Composable
fun Ground() {
    val c = LocalColors.current
    when (c.style) {
        "paper" -> PaperGround(c.scene)
        "code" -> MapGround()
        "pop" -> PopGround()
        "toon" -> ToonGround()
        else -> Spacer(Modifier.fillMaxSize().background(c.page))
    }
}

// ---- Home (ZYX Lab: src/components/codeui/HomeWins.tsx)

class Desk(val name: String, val open: () -> Unit, val face: @Composable (Dp) -> Unit)

/** The listener's lists and the hours of this month side by side. */
@Composable
fun HomeDesk(all: List<Desk>, onMore: () -> Unit, onNew: () -> Unit) = BoxWithConstraints(Modifier.wide(8.dp).fillMaxWidth()) {
    val hours by produceState(0f, Library.recent) { value = Library.hoursThisMonth() }
    val days by produceState(List(13) { 0f }, Library.recent) { value = Library.lastDays(13).let { d -> val top = max(30f, d.max()); d.map { it / top } } }
    val right = max(132f, maxWidth.value * 0.392f).dp
    val left = maxWidth - right - 6.dp
    val cell = (left - 46.dp) / 3
    val tall = 42.dp + cell * 2 + 56.dp
    val shown = all.take(6)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(Modifier.size(left, tall).window(true)) {
            WinBar(say("playlist", "playlists"), Glyphs.playlists, onTap = onMore)
            Column(Modifier.padding(start = 13.dp, end = 13.dp, top = 2.dp), Arrangement.spacedBy(10.dp)) {
                for (row in (shown.map { it as Desk? } + List(max(0, 6 - shown.size)) { null }).chunked(3).mapIndexed { r, l -> r to l }) Row(Modifier.height(cell), Arrangement.spacedBy(10.dp)) {
                    row.second.forEachIndexed { i, d ->
                        if (d != null) Box(Modifier.size(cell).tap(d.name, onClick = d.open).clip(RoundedCornerShape(12.dp))) { d.face(cell) }
                        else if (row.first * 3 + i == shown.size) Box(Modifier.size(cell).tap(say("Tạo playlist", "Create playlist"), onClick = onNew).dashed(12.dp), Alignment.Center) { Icon(Glyphs.plus, 24.dp, Mint.mint) }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth().height(44.dp).tap(null, 0.98f, onClick = onMore).padding(horizontal = 14.dp), Alignment.CenterStart) {
                Words(if (all.size > 6) say("${shown[0].name} và ${all.size - 1} playlist nữa", "${shown[0].name} and ${all.size - 1} more") else say("${all.size} mục", "${all.size} items"), 13.sp, color = Mint.dim)
            }
        }
        Column(Modifier.size(right, tall).window()) {
            WinBar(say("giờ nghe", "hours"), Glyphs.time)
            Column(Modifier.padding(horizontal = 14.dp).weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Words(neat(hours), 38.sp, weight = FontWeight.SemiBold)
                    Mono("h", 16f, Modifier.padding(start = 3.dp, bottom = 8.dp), Mint.mint)
                }
                Words(say("tháng này", "this month"), 13.sp, color = Mint.dim)
                Spacer(Modifier.weight(1f))
                DotGraph(days, ((tall.value - 142) / 7).toInt().coerceIn(4, 10), Modifier.padding(bottom = 14.dp).fillMaxWidth())
            }
        }
    }
}

fun neat(h: Float): String = if (h >= 10) "${h.roundToInt()}" else (Math.round(h * 10) / 10f).let { if (it % 1f == 0f) "${it.toInt()}" else "$it" }

fun Modifier.dashed(r: Dp, color: Color = Color(0xFF3B5480)): Modifier = drawBehind {
    val w = 1.5.dp.toPx()
    drawRoundRect(color, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(r.toPx()), Stroke(w, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))))
}

/** What was played last, as rows. */
@Composable
fun RecentRows(songs: List<Song>) = Column {
    for (s in songs.take(4)) Row(Modifier.fillMaxWidth().tap(null, 0.98f, onHold = { openSongMenu(s) }) { Now.play(songs, songs.indexOf(s)) }.padding(horizontal = 7.dp, vertical = 7.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Cover(s.thumb, 42.dp, 10.dp)
        Column(Modifier.weight(1f)) {
            Words(s.title, 15.sp, weight = FontWeight.SemiBold)
            Words(s.artist, 13.sp, color = Mint.dim)
        }
        if (s.seconds > 0) Mono("${s.seconds / 60}:${"%02d".format(s.seconds % 60)}", 12.5f, color = Mint.dim)
    }
}

// ---- Library (ZYX Lab: src/components/codeui/LibraryWins.tsx)

@Composable
fun CodeProfile(hours: Float) = Box(Modifier.padding(top = 10.dp, bottom = 14.dp).fillMaxWidth()) {
    val looks = Account.looks
    val context = LocalContext.current
    Column {
        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(*RISE), RoundedCornerShape(16.dp)).padding(1.5.dp)) {
            Box(Modifier.fillMaxWidth().aspectRatio(1074f / 456f).clip(RoundedCornerShape(14.5.dp)).background(Mint.win)) {
                if (looks?.cover != null) AsyncImage(remember(looks.cover) { ImageRequest.Builder(context).data(looks.cover).size(1080).build() }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Image(painterResource(R.drawable.code_banner), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0.5f to Color(0x000C1220), 0.9f to Color(0xE60C1220))))
                Words(say("${neat(hours)} giờ nghe tháng này", "${neat(hours)} hours this month"), 14.5.sp, Modifier.align(Alignment.BottomStart).padding(start = 134.dp, end = 14.dp, bottom = 12.dp), weight = FontWeight.SemiBold)
            }
        }
        Row(Modifier.padding(top = 8.dp).align(Alignment.End).height(34.dp).window(r = 16.dp).padding(horizontal = 14.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            for ((n, name) in listOf(Account.follows?.first to say("người theo dõi", "followers"), Account.follows?.second to say("đang theo dõi", "following"))) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Words(n?.toString() ?: "–", 13.sp, weight = FontWeight.SemiBold)
                Words(name, 13.sp, color = Mint.dim)
            }
        }
    }
    Box(Modifier.align(Alignment.BottomStart).padding(start = 21.dp).size(100.dp).tap(say("Hồ sơ", "Profile"), 0.95f) { openMe() }.background(Brush.linearGradient(listOf(Mint.mint, Mint.sky)), CircleShape).padding(3.dp).background(Mint.field, CircleShape).padding(3.dp)) { Avatar(88.dp, null) }
}

/** ~/zyx › playlists; a tap turns it into the search field. */
@Composable
fun PathBar(at: String, find: String, onFind: (String) -> Unit, modifier: Modifier) {
    var open by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    if (open || find.isNotEmpty()) {
        val focus = remember { FocusRequester() }
        val keys = LocalFocusManager.current
        LaunchedEffect(Unit) { focus.requestFocus() }
        Row(modifier.height(42.dp).background(Mint.field, shape).border(1.dp, Mint.green, shape).padding(start = 13.dp, end = 8.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            Mono("/", 14f, color = Mint.mint)
            BasicTextField(find, onFind, Modifier.weight(1f).focusRequester(focus), textStyle = TextStyle(color = Mint.text, fontSize = 14.sp, fontFamily = MONO), singleLine = true, cursorBrush = SolidColor(Mint.mint), keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { keys.clearFocus() })) { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (find.isEmpty()) Mono(nameOf(Tab.Search), 14f, color = Mint.dim)
                    inner()
                }
            }
            Box(Modifier.size(28.dp).tap(say("Đóng", "Close")) { onFind(""); open = false; keys.clearFocus() }, Alignment.Center) { Icon(Glyphs.close, 15.dp, Mint.dim) }
        }
    } else Row(modifier.height(42.dp).tap(nameOf(Tab.Search), 0.98f) { open = true }.clip(shape).background(Mint.field).border(1.dp, Mint.blockEdge, shape), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.fillMaxHeight().arrow(Mint.mint, 0.dp).padding(start = 13.dp, end = 2.dp), Alignment.Center) { Mono("~/zyx", color = Mint.ink) }
        Box(Modifier.fillMaxHeight().arrow(Mint.on, 13.dp).padding(start = 18.dp), Alignment.Center) { Mono(slug(at), 13f, color = Mint.onInk) }
        Spacer(Modifier.weight(1f))
        Icon(Glyphs.find, 17.dp, Mint.dim)
        Spacer(Modifier.width(12.dp))
    }
}

/** One step of a terminal's prompt: a block that ends in a point, [into] the notch of the one before. */
private fun Modifier.arrow(color: Color, into: Dp) = drawWithCache {
    val tip = 13.dp.toPx()
    val n = into.toPx()
    val p = Path().apply {
        moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width + tip, size.height / 2); lineTo(size.width, size.height); lineTo(0f, size.height)
        if (n > 0) lineTo(n, size.height / 2)
        close()
    }
    onDrawBehind { drawPath(p, color) }
}

/** The drawing of the theme page (ZYX Lab: CodeArt in src/components/LookArt.tsx). */
fun DrawScope.codeArt() {
    val u = size.width / 100f
    val tall = size.height / u
    fun box(x: Float, y: Float, w: Float, h: Float, on: Boolean = false) {
        drawRoundRect(Mint.win, Offset(x * u, y * u), Size(w * u, h * u), CornerRadius(5 * u))
        drawRoundRect(if (on) Mint.mint else Mint.edge, Offset(x * u, y * u), Size(w * u, h * u), CornerRadius(5 * u), Stroke((if (on) 1.2f else 0.8f) * u))
    }
    fun bit(x: Float, y: Float, w: Float, h: Float, c: Color, r: Float = 1.6f) = drawRoundRect(c, Offset(x * u, y * u), Size(w * u, h * u), CornerRadius(r * u))
    fun ring(x: Float, y: Float, a: Float, b: Float, c: Color, al: Float) = drawOval(c, Offset((x - a) * u, (y - b) * u), Size(2 * a * u, 2 * b * u), al, Stroke(0.7f * u))
    drawRect(Color(0xFF0B1C2A))
    listOf(14f, 24f, 34f, 44f, 54f, 64f).forEachIndexed { i, r -> ring(82f, tall * 0.6f, r, r * 1.25f, if (i % 3 == 0) Mint.mint else Mint.green, if (i % 3 == 0) 0.8f else 0.45f) }
    for (r in listOf(10f, 20f, 30f, 40f)) ring(6f, 4f, r * 1.4f, r, Mint.green, 0.5f)
    box(5f, 20f, 55f, 54f, true)
    box(63f, 20f, 32f, 54f)
    bit(10f, 25f, 18f, 3f, Mint.mint)
    listOf(Color(0xFF5B3CC4), Mint.sky, Color(0xFFE0905F), Mint.green, Color(0xFF3A6EA5), Color(0xFFC9708A)).forEachIndexed { i, c -> bit(10f + i % 3 * 16, 33f + i / 3 * 16, 13f, 13f, c, 3f) }
    bit(68f, 25f, 13f, 3f, Mint.mint)
    listOf(9f, 14f, 7f, 18f, 12f, 20f).forEachIndexed { i, h -> bit(68f + i * 4, 68 - h, 2.6f, h, if (i > 3) Mint.sky else Mint.green, 1f) }
    val list = tall - 132
    box(5f, 78f, 90f, list)
    for (i in 0 until max(1, floor((list - 6) / 13).toInt())) {
        bit(10f, 83f + i * 13, 9f, 9f, Color(0xFF24365C), 2.4f)
        bit(23f, 85f + i * 13, 34f - i * 5, 3f, Mint.text)
        bit(23f, 89.6f + i * 13, 20f, 2.2f, Color(0xFF5D7299))
    }
    box(9f, tall - 46, 82f, 14f)
    bit(13f, tall - 42.5f, 7f, 7f, Color(0xFF24365C), 2f)
    bit(24f, tall - 40.5f, 26f, 3f, Mint.text)
    box(9f, tall - 27, 63f, 15f)
    bit(11f, tall - 25, 18f, 11f, Mint.on, 3.5f)
    bit(17f, tall - 22, 6f, 5f, Mint.mint)
    bit(37f, tall - 22, 6f, 5f, Mint.sky)
    bit(57f, tall - 22, 6f, 5f, Color(0xFFFF6B6B))
    box(76f, tall - 27, 15f, 15f)
    drawCircle(Mint.sky, 3.4f * u, Offset(83.5f * u, (tall - 19.5f) * u))
}

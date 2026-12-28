package com.henrywizzrd.zyx.android.ui

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.henrywizzrd.zyx.android.play.Downloads
import kotlinx.coroutines.launch

fun Context.toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()

// ---- the material of a popup (ZYX Lab: usePopLook in src/components/kit/Popup.tsx, Default style)
val DANGER = Color(0xFFD63A42)
internal val EaseSheet = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
private val Side = 26.dp // of the rows

/** Closes the popup, then runs what is given: another window or page never opens over one that is still closing. */
fun interface Close {
    fun then(next: (() -> Unit)?)
    operator fun invoke() = then(null)
}

internal enum class Form { Sheet, Card, Panels }

/** One popup at a time, over everything. Opened from the player it is dark, like the player. */
object Popup {
    internal class Page(val kind: Form, val hero: Boolean, val fixed: Boolean, val round: Dp, val back: Color?, val dark: Boolean, val shade: Boolean, val content: @Composable BoxScope.(Close) -> Unit)

    internal var page by mutableStateOf<Page?>(null)
        private set
    val up: Boolean get() = page != null

    /** [dark]: over a page that is always dark. [shade] false: what is behind stays bright. [hero]: a picture fills the top and the grip lies on it. [fixed]: the content scrolls by itself (a long list). */
    fun open(hero: Boolean = false, fixed: Boolean = false, round: Dp = 46.dp, back: Color? = null, dark: Boolean = false, shade: Boolean = true, content: @Composable ColumnScope.(Close) -> Unit) {
        page = Page(Form.Sheet, hero, fixed, round, back, dark, shade) { close -> Column(Modifier.fillMaxWidth()) { content(close) } }
    }

    /** A card in the middle of the screen. */
    fun card(dark: Boolean = false, content: @Composable (Close) -> Unit) {
        page = Page(Form.Card, false, true, 40.dp, null, dark, true) { content(it) }
    }

    /** Panels that lay themselves out over the dimmed page. */
    fun panels(content: @Composable BoxScope.(Close) -> Unit) {
        page = Page(Form.Panels, false, true, 46.dp, null, false, true, content)
    }

    /** Only the popup that asked is taken away: another may have been opened while it slid out. */
    internal fun clear(which: Page) {
        if (page === which) page = null
    }
}

@Composable
fun PopupHost() {
    if (Popup.page != null) PopupWindow()
}

@Composable
private fun PopupWindow() {
    val page = Popup.page ?: return
    val scope = rememberCoroutineScope()
    val away = remember { Animatable(1f) } // 1 = gone, 0 = open; a second popup opened from the first takes its place without leaving
    val dark = remember { Sheet.up } || page.dark
    val c = LocalColors.current.let { if (dark) it.night() else it }
    LaunchedEffect(page) { away.animateTo(0f, if (page.kind == Form.Sheet) spring(0.93f, 260f) else tween(220, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f))) }
    val close = remember(page) {
        Close { next ->
            if (Popup.page === page) scope.launch {
                away.animateTo(1f, tween(if (page.kind == Form.Sheet) 220 else 160, easing = EaseSheet))
                Popup.clear(page)
                next?.invoke()
            }
        }
    }
    BackHandler { close() }
    CompositionLocalProvider(LocalColors provides c) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val shade = if (!page.shade) 0f else when (page.kind) {
                Form.Sheet -> if (c.dark) 0.5f else 0.28f
                Form.Card -> 0.45f
                Form.Panels -> if (c.dark) 0.62f else 0.42f
            }
            Spacer(Modifier.fillMaxSize().graphicsLayer { alpha = shade * (1f - away.value).coerceIn(0f, 1f) }.background(Color.Black).pointerInput(page) { detectTapGestures { close() } })
            when (page.kind) {
                Form.Sheet -> key(Form.Sheet) { SheetFrame(page, away, close, maxHeight, maxWidth) }
                Form.Card -> Box(
                    Modifier.align(Alignment.Center).padding(16.dp).graphicsLayer {
                        alpha = 1f - away.value
                        scaleX = 1f - 0.04f * away.value
                        scaleY = scaleX
                    },
                ) { page.content(this, close) }
                Form.Panels -> Box(
                    Modifier.fillMaxSize().graphicsLayer {
                        val on = 1f - away.value
                        alpha = (on * 1.4f).coerceIn(0f, 1f)
                        translationY = away.value * 40.dp.toPx()
                        scaleX = 0.94f + 0.06f * on
                        scaleY = scaleX
                    },
                ) { page.content(this, close) }
            }
        }
    }
}

@Composable
private fun BoxScope.SheetFrame(page: Popup.Page, away: Animatable<Float, AnimationVector1D>, close: Close, tall: Dp, wide: Dp) {
    val c = LocalColors.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val nav = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val keys = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val under = if (keys > nav) keys + 8.dp else if (nav > 40.dp) nav + 4.dp else maxOf(8.dp, nav - 26.dp)
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var h by remember { mutableStateOf(1f) }
    val far = with(density) { 60.dp.toPx() }
    fun move(dy: Float) = scope.launch { away.snapTo((away.value + (if (dy < 0 && away.value <= 0f) dy * 0.15f else dy) / (h + far)).coerceIn(-0.04f, 1f)) }
    fun end(speed: Float) {
        if (away.value * (h + far) > with(density) { 90.dp.toPx() } || (away.value > 0f && speed > with(density) { 900.dp.toPx() })) close()
        else scope.launch { away.animateTo(0f, spring(0.93f, 260f)) }
    }
    // the content is at its top and is pulled further down: the sheet comes along
    val pull = remember(page) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || available.y >= 0f || away.value <= 0f) return Offset.Zero
                move(available.y)
                return Offset(0f, available.y)
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
                move(available.y)
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (away.value <= 0f) return Velocity.Zero
                end(available.y)
                return available
            }
        }
    }
    Box(
        Modifier.align(Alignment.BottomCenter).padding(start = 8.dp, end = 8.dp, bottom = under)
            .then(if (wide > tall) Modifier.width(minOf(wide - 32.dp, 520.dp)) else Modifier.fillMaxWidth())
            .heightIn(max = (tall - top - under - 12.dp).coerceAtLeast(200.dp))
            .onSizeChanged { h = it.height.toFloat() }
            .graphicsLayer { translationY = away.value * (size.height + under.toPx() + far) }
            .clip(RoundedCornerShape(if (page.round == 46.dp) c.round else page.round)).background(page.back ?: c.sheet)
            .nestedScroll(pull)
            .pointerInput(page) {
                val speed = VelocityTracker()
                detectVerticalDragGestures(onDragStart = { speed.resetTracking() }, onDragEnd = { end(speed.calculateVelocity().y) }, onDragCancel = { end(0f) }) { change, dy ->
                    speed.addPointerInputChange(change)
                    change.consume()
                    move(dy)
                }
            }
            .pointerInput(Unit) { detectTapGestures { } }, // a tap between the rows does not fall through to the shade
    ) {
        key(page) {
            val seen = remember { Animatable(if (away.value > 0.5f) 1f else 0f) }
            LaunchedEffect(Unit) { seen.animateTo(1f, tween(160)) }
            Box(Modifier.graphicsLayer { alpha = seen.value }.then(if (page.fixed) Modifier else Modifier.verticalScroll(rememberScrollState()))) { page.content(this, close) }
        }
        Spacer(Modifier.align(Alignment.TopCenter).padding(top = 9.dp).size(38.dp, 5.dp).background(if (page.hero) Color(0x8CFFFFFF) else c.text.copy(alpha = 0.24f), CircleShape))
    }
}

// ---- the parts

/** The name of a popup, in the middle; [top] is the room above it. */
@Composable
fun PopTitle(title: String, sub: String? = null, top: Dp = 32.dp, lines: Int = 2) = Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp).padding(top = top), horizontalAlignment = Alignment.CenterHorizontally) {
    Words(title, 20.sp, Modifier.semantics { heading() }, weight = FontWeight.SemiBold, lines = lines, align = TextAlign.Center)
    if (!sub.isNullOrEmpty()) Words(sub, 15.sp, Modifier.padding(top = 4.dp), color = LocalColors.current.soft, lines = 3, align = TextAlign.Center)
}

class Btn(val label: String, val on: Boolean = true, val busy: Boolean = false, val run: () -> Unit)

/** At most two buttons at the end of a popup: the quiet one, then the one that does it. */
@Composable
fun PopButtons(quiet: Btn?, main: Btn?, danger: Boolean = false, top: Dp = 0.dp) {
    val c = LocalColors.current
    @Composable
    fun RowScope.One(b: Btn, strong: Boolean) = Box(
        Modifier.weight(1f).height(52.dp).graphicsLayer { alpha = if (b.on) 1f else 0.45f }.tap(b.label, 0.97f, b.on && !b.busy, onClick = b.run)
            .background(if (!strong) c.fill else if (danger) DANGER else c.accent, RoundedCornerShape(26.dp)).padding(horizontal = 12.dp),
        Alignment.Center,
    ) {
        val ink = if (!strong) c.text else if (danger) Color.White else c.onAccent
        if (b.busy) Waiting(18.dp, ink) else Words(b.label, 16.sp, color = ink, weight = FontWeight.SemiBold)
    }
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = top, bottom = 20.dp), Arrangement.spacedBy(10.dp)) {
        if (quiet != null) One(quiet, false)
        if (main != null) One(main, true)
    }
}

/** A plain row: what it does, and at the right what it stands at now, or a tick. */
@Composable
fun PopRow(label: String, value: String? = null, on: Boolean = false, danger: Boolean = false, busy: Boolean = false, centre: Boolean = false, onTap: () -> Unit) {
    val c = LocalColors.current
    Row(
        Modifier.fillMaxWidth().height(50.dp).semantics { selected = on }.tap(null, 0.98f, !busy, onClick = onTap).padding(horizontal = Side),
        if (centre) Arrangement.Center else Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
    ) {
        Words(label, 16.sp, if (centre) Modifier else if (value.isNullOrEmpty() || on) Modifier.weight(1f) else Modifier, color = (if (danger) c.danger else c.text).let { if (busy) it.copy(alpha = 0.5f) else it }, weight = if (on) FontWeight.SemiBold else FontWeight.Medium)
        if (on) Icon(Glyphs.tick, 20.dp, c.text)
        else if (!value.isNullOrEmpty()) Words(value, 15.sp, Modifier.weight(1f), color = c.soft, align = TextAlign.End)
    }
}

@Composable
fun PopSwitch(label: String, on: Boolean, onSwitch: (Boolean) -> Unit) {
    val c = LocalColors.current
    val x = animateFloatAsState(if (on) 1f else 0f, tween(180), label = "switch")
    Row(Modifier.fillMaxWidth().height(50.dp).toggleable(on, interactionSource = null, indication = null, role = Role.Switch, onValueChange = onSwitch).padding(horizontal = Side), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Words(label, 16.sp, Modifier.weight(1f), weight = FontWeight.Medium)
        val off = c.soft.copy(alpha = 0.35f)
        Spacer(Modifier.size(46.dp, 28.dp).drawBehind {
            drawRoundRect(if (on) c.accent else off, cornerRadius = CornerRadius(size.height / 2))
            drawCircle(if (on) c.onAccent else Color.White, 11.dp.toPx(), Offset(14.dp.toPx() + 18.dp.toPx() * x.value, size.height / 2))
        })
    }
}

/** A choice as words side by side: the chosen one is bolder with a short line under it. */
@Composable
fun <T> PopWords(ways: List<Pair<T, String>>, at: T?, modifier: Modifier = Modifier, onPick: (T) -> Unit) {
    val c = LocalColors.current
    Row(modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
        for ((way, name) in ways) {
            val on = way == at
            Box(Modifier.weight(name.length.coerceAtLeast(4).toFloat()).height(52.dp).semantics { selected = on }.tap(null, 0.96f) { onPick(way) }, Alignment.Center) {
                Words(name, 16.sp, color = if (on) c.text else c.soft, weight = if (on) FontWeight.SemiBold else FontWeight.Medium)
                if (on) Spacer(Modifier.align(Alignment.BottomCenter).padding(bottom = 7.dp).size(22.dp, 3.dp).background(c.accent, CircleShape))
            }
        }
    }
}

/** A picture across the top of the sheet that melts into it. */
@Composable
fun PopHero(url: String?, tall: Dp = 190.dp, plain: Color? = null) {
    val c = LocalColors.current
    val context = LocalContext.current
    Box(Modifier.fillMaxWidth().height(tall).background(plain ?: c.fill)) {
        if (url != null) AsyncImage(remember(url) { ImageRequest.Builder(context).data(Downloads.picture(url, 800)).build() }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, colorFilter = c.picture)
        Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0.38f to c.sheet.copy(alpha = 0f), 0.76f to c.sheet.copy(alpha = 0.69f), 1f to c.sheet)))
    }
}

/** Lifts what follows a picture onto its foot. */
fun Modifier.lifted(by: Dp): Modifier = layout { m, k ->
    val p = m.measure(k)
    val up = by.roundToPx()
    layout(p.width, (p.height - up).coerceAtLeast(0)) { p.place(0, -up) }
}

private val PATCH = listOf(Color(0xFF7A2E4B), Color(0xFF3F5A55), Color(0xFF274B5A), Color(0xFF7A5A2A), Color(0xFF453A6B), Color(0xFF2F5D4A))

/** A cover, or a coloured piece in its place. */
@Composable
fun Piece(url: String?, size: Dp, i: Int, round: Dp = 14.dp) = Box(Modifier.size(size).background(PATCH[i % PATCH.size], RoundedCornerShape(round))) { if (url != null) Cover(url, size, round) }

/** What is about to go: two rows of covers that fade out at the sides. */
@Composable
fun PopCovers(urls: List<String?>) {
    val c = LocalColors.current
    val list = urls.filterNotNull().distinct()
    if (list.isEmpty()) return
    Column(
        Modifier.padding(top = 40.dp).fillMaxWidth().clipToBounds().drawWithContent {
            drawContent()
            val w = 80.dp.toPx()
            drawRect(Brush.horizontalGradient(listOf(c.sheet, c.sheet.copy(alpha = 0f)), 0f, w), size = Size(w, size.height))
            drawRect(Brush.horizontalGradient(listOf(c.sheet.copy(alpha = 0f), c.sheet), size.width - w, size.width), Offset(size.width - w, 0f), Size(w, size.height))
        },
        Arrangement.spacedBy(10.dp), Alignment.CenterHorizontally,
    ) {
        for (row in 0 until if (list.size < 4) 1 else 2) Row(Modifier.wrapContentWidth(unbounded = true).offset(x = if (row == 1) 36.dp else (-20).dp), Arrangement.spacedBy(10.dp)) {
            for (i in row * 5 until row * 5 + 5) Piece(list[i % list.size], 84.dp, i)
        }
    }
}

/** Somebody's picture, or their first letter. */
@Composable
fun PopFace(url: String?, name: String, color: Color, size: Dp) {
    if (url != null) Cover(url, size, size / 2)
    else Box(Modifier.size(size).background(color, CircleShape), Alignment.Center) { Words(name.take(1).uppercase(), (size.value * 0.4f).sp, color = Color.White, weight = FontWeight.Bold) }
}

/** One of the four things done most in the song menu: it stays open and says what it did. */
@Composable
fun RowScope.Quick(glyph: Glyph, label: String, on: Boolean, busy: Boolean = false, onTap: () -> Unit) {
    val c = LocalColors.current
    val ink = if (on) c.accent else c.text
    Column(Modifier.weight(1f).tap(label, onClick = onTap).padding(horizontal = 2.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        Box(Modifier.height(28.dp), Alignment.Center) { if (busy) Waiting(22.dp, ink) else Icon(glyph, 26.dp, ink) }
        Words(label, 12.sp, color = ink, weight = if (on) FontWeight.SemiBold else FontWeight.Medium, lines = 2, align = TextAlign.Center)
    }
}

package com.henrywizzrd.zyx.android.ui

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.henrywizzrd.zyx.android.R
import androidx.compose.ui.res.painterResource
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import android.content.Intent
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Card
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.link.Import
import com.henrywizzrd.zyx.android.link.Row as Shelf
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Streak
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject

/** Opens the page a zyx:// or YouTube Music list link leads to; false when it is not one. */
fun openLink(text: String): Boolean {
    val link = Import.linkIn(text) ?: return false
    Pages.open(Place(link.kind, link.id))
    return true
}

fun openCard(card: Card) {
    val song = card.song
    when {
        song != null -> Now.play(listOf(song), 0)
        card.kind == "album" || card.kind == "playlist" || card.kind == "artist" -> Pages.open(Place(card.kind, card.id).named(card.title, card.thumb))
    }
}

fun Context.shareText(text: String) = startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null))

/** Where an artist's page is, by name: looked up once, then kept. */
object Artists {
    private val known = mutableStateMapOf<String, Pair<String, String?>>()
    fun picture(name: String): String? = known[name.lowercase()]?.second
    fun id(name: String): String? = known[name.lowercase()]?.first

    suspend fun find(name: String): Pair<String, String?>? {
        val key = name.lowercase()
        known[key]?.let { return it }
        Library.remembered("artist:$key")?.let { runCatching { JSONObject(it) }.getOrNull() }?.let { o ->
            return (o.getString("id") to if (o.isNull("thumb")) null else o.getString("thumb")).also { known[key] = it }
        }
        // small channels are often missing from the artists alone but stand in the general search
        val a = Engine.search(name, "artist").artists.firstOrNull() ?: Engine.search(name, "all").artists.firstOrNull()
            ?: name.substringBefore(" & ").takeIf { it != name }?.let { Engine.search(it, "artist").artists.firstOrNull() } ?: return null
        Library.remember("artist:$key", JSONObject().put("id", a.id).put("thumb", a.thumb ?: JSONObject.NULL).toString())
        return (a.id to a.thumb).also { known[key] = it }
    }
}

private val finding = CoroutineScope(SupervisorJob() + Dispatchers.Main)

/** The page of the first name in an artist line; the search goes on when the menu it was asked from is gone. */
fun openArtist(context: Context, artists: String) {
    val name = artists.substringBefore(',').trim()
    if (name.isEmpty()) return
    finding.launch {
        val found = try {
            Artists.find(name)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        if (found == null) context.toast(say("Chưa tìm được trang của $name", "No page found for $name"))
        else Pages.open(Place("artist", found.first).named(name, found.second))
    }
}

// ---- pictures

private fun ringOf(id: String?): List<Color>? = when (id) {
    "ice" -> listOf(Color(0xFFE0F7FF), Color(0xFF7FD3FF), Color(0xFF3A8DFF))
    "neon" -> listOf(Color(0xFFF0B8FF), Color(0xFFB44CFF), Color(0xFF6A2BFF))
    "rainbow" -> listOf(Color(0xFFFF5F6D), Color(0xFFFFC371), Color(0xFF5BE37D), Color(0xFF3FA9FF), Color(0xFFB44CFF))
    "gold" -> listOf(Color(0xFFFFF3B0), Color(0xFFFFC83D), Color(0xFFC9871A))
    "diamond" -> listOf(Color.White, Color(0xFFB9F2FF), Color(0xFFE7C6FF), Color.White)
    else -> null
}

/** The listener's picture in the ring their streak has earned (ZYX Lab, src/components/StreakAvatar.tsx). */
@Composable
fun Avatar(size: Dp, ring: String?, modifier: Modifier = Modifier) {
    val c = LocalColors.current
    val context = LocalContext.current
    val who = Account.looks
    val w = maxOf(2.5f, size.value * 0.07f).dp
    val colors = ringOf(ring)
    Box(modifier.size(size).then(if (colors != null) Modifier.background(Brush.linearGradient(colors), CircleShape) else Modifier.border(1.5.dp, c.text.copy(alpha = 0.35f), CircleShape)), Alignment.Center) {
        if (colors != null) Spacer(Modifier.size(size - w * 2).background(c.page, CircleShape))
        val inner = size - w * 2 - 2.dp
        Box(Modifier.size(inner).clip(CircleShape).background(c.mono(Color(who?.color ?: 0xFF8E6CF0))), Alignment.Center) {
            val name = who?.name ?: Account.me?.username
            if (name != null) Words(name.take(1).uppercase(), (inner.value * 0.42f).sp, color = Color.White, weight = FontWeight.ExtraBold)
            else Icon(Glyphs.person, inner * 0.6f, Color.White)
            if (who?.avatar != null) AsyncImage(remember(who.avatar) { ImageRequest.Builder(context).data(who.avatar).size(300).build() }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, colorFilter = LocalColors.current.picture)
        }
    }
}

@Composable
fun rememberStreak(): Streak = remember(Library.days, Kept.frozen) { Streak(Library.days + Kept.frozen) }

/** At the top right of every tab: opens the account panel. */
@Composable
fun AvatarButton(modifier: Modifier = Modifier) {
    val c = LocalColors.current
    val s = rememberStreak()
    Box(modifier.size(44.dp).tap(say("Tài khoản", "Account")) { Drawer.up = true }) {
        Avatar(44.dp, Kept.worn)
        val ink = c.ink
        if (s.now > 0) Box(
            Modifier.align(Alignment.BottomCenter).offset(y = 6.dp).height(18.dp).background(ink?.card ?: c.page, RoundedCornerShape(9.dp)).border(1.5.dp, if (s.today) Color(0xFFFF9500) else c.soft, RoundedCornerShape(9.dp)).padding(horizontal = 5.dp),
            Alignment.Center,
        ) { Words("🔥${s.now}", 10.5.sp, color = ink?.ink ?: c.text, weight = FontWeight.ExtraBold) }
    }
}

/** A quiet button: a thin line round it; Paper and Code have a block. */
fun Modifier.outlined(c: Colors, square: Dp = 14.dp): Modifier = when {
    c.paper -> floating(c, CircleShape)
    c.code -> background(Mint.block, RoundedCornerShape(square)).border(1.dp, Mint.blockEdge, RoundedCornerShape(square))
    else -> border(1.dp, c.soft.copy(alpha = 0.4f), CircleShape)
}

/** From the clock to the row on top of a tab, and that row's height. */
private val TOP_GAP = 12.dp
private val TOP_ROW = 52.dp

/** How far down the first thing of a tab starts, under the row that stays on top. */
@Composable
fun tabTop(paper: Float = 0f): Dp = if (paper > 0 && LocalColors.current.paper) (paper * paperScale()).dp + rowDy() else WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + TOP_GAP + TOP_ROW + 12.dp

/** How far a tab's header row stands under the one of the paper mock. */
@Composable
fun rowDy(): Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + TOP_GAP + 2.dp - (HOME_TOP * paperScale()).dp

/** The ZX AL lettering, the tab's name in the middle and something at the right; it stays while the page scrolls under it (ZYX Lab, src/components/TabHeader.tsx). */
@Composable
fun TabTop(title: String, y: () -> Int, right: @Composable () -> Unit = {}, pic: Boolean = true, center: (@Composable () -> Unit)? = null) {
    val c = LocalColors.current
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + TOP_GAP
    if (c.code) CodeEdge(top + TOP_ROW + 22.dp, y)
    else Spacer(
        Modifier.fillMaxWidth().height(top + TOP_ROW + 22.dp).graphicsLayer { alpha = (if (pic && c.paper) (y() - 150.dp.toPx()) / 60.dp.toPx() else y() / 24.dp.toPx()).coerceIn(0f, 1f) }
            .background(Brush.verticalGradient(0f to c.page, 0.7f to c.page, 1f to c.page.copy(alpha = 0f)))
    )
    val d = LocalDensity.current.density
    Box(Modifier.padding(top = top, start = PAGE_SIDE, end = PAGE_SIDE).fillMaxWidth().height(TOP_ROW)) {
        Image(painterResource(R.drawable.zxal_mark), "ZYX", Modifier.align(Alignment.CenterStart).size(44.dp))
        Box(Modifier.align(Alignment.Center).padding(horizontal = 56.dp)) { 
            val ink = c.ink?.deepInk.takeIf { pic }
            when {
                center != null -> center()
                title.isEmpty() -> Unit
                c.code -> Box(Modifier.height(42.dp).window(r = 16.dp).padding(horizontal = 18.dp), Alignment.Center) { Words(title, 17.sp, weight = FontWeight.SemiBold) }
                // on a light sky, until the dark sheets have come up under it
                ink != null -> {
                    fun far() = (y() / d - 120) / 40
                    Words(title, 20.sp, Modifier.graphicsLayer { alpha = (1 - far()).coerceIn(0f, 1f) }, ink, FontWeight.ExtraBold)
                    Words(title, 20.sp, Modifier.graphicsLayer { alpha = far().coerceIn(0f, 1f) }.clearAndSetSemantics { }, weight = FontWeight.ExtraBold)
                }
                else -> Words(title, 20.sp, weight = FontWeight.ExtraBold)
            }
        }
        Box(Modifier.align(Alignment.CenterEnd)) { right() }
    }
}

/** Keeps a page from running through the clock once its top has scrolled away; [y] says how far, in pixels. */
@Composable
fun ClockShade(pic: Boolean = false, y: () -> Int) {
    val c = LocalColors.current
    val from = if (pic && c.paper) 220 else 60 // on a picture: once the dark sheets are up there
    Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).graphicsLayer { alpha = ((y() - from.dp.toPx()) / 120.dp.toPx()).coerceIn(0f, 0.94f) }.background(c.page))
}

fun LazyListState.far() = if (firstVisibleItemIndex > 0) 100_000 else firstVisibleItemScrollOffset

// ---- rows of cards

val PAGE_SIDE = 16.dp

/** A row that runs from edge to edge of the screen inside a page with side margins. */
fun Modifier.wide(): Modifier = layout { content, limits ->
    val more = PAGE_SIDE.roundToPx() * 2
    val placed = content.measure(limits.copy(minWidth = limits.maxWidth + more, maxWidth = limits.maxWidth + more))
    layout(limits.maxWidth, placed.height) { placed.place(-more / 2, 0) }
}

/** An artist is round, everything else a rounded square. */
@Composable
fun CardTile(card: Card, size: Dp = 132.dp, corner: Dp = 16.dp, trays: Boolean = false) {
    val c = LocalColors.current
    val round = card.kind == "artist"
    val tray = trays && c.dot && !round // Dot: the cover gives the room the tray takes
    Column(Modifier.width(size).tap(card.title, 0.96f, onHold = card.song?.let { s -> { openSongMenu(s) } }) { openCard(card) }.then(if (tray) Modifier.tray(c, corner) else Modifier), horizontalAlignment = if (round) Alignment.CenterHorizontally else Alignment.Start) {
        Cover(card.thumb, if (tray) size - TRAY * 2 else size, if (round) size / 2 else corner)
        Words(card.title, 14.sp, Modifier.padding(top = 8.dp), weight = FontWeight.Bold)
        if (card.sub.isNotEmpty()) Words(card.sub, 12.sp, color = c.soft)
    }
}

@Composable
fun CardRow(cards: List<Card>, size: Dp = 132.dp, corner: Dp = 16.dp, trays: Boolean = false) = LazyRow(Modifier.wide(), contentPadding = PaddingValues(horizontal = PAGE_SIDE), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
    items(cards, { "${it.kind}:${it.id}" }) { CardTile(it, size, corner, trays) }
}

/** Room above a section; Paper needs more, a sheet's edge lies in it. */
val LocalGap = compositionLocalOf { 30.dp }

@Composable
fun Head(text: String, onTap: (() -> Unit)? = null) = if (LocalColors.current.code) {
    val glyph = LocalSection.current
    WinBar(text, glyph, if (glyph == null) Modifier.padding(top = 12.dp).wide(13.dp) else Modifier.padding(bottom = 4.dp).wide(8.dp), onTap)
} else Words(text, 20.sp, Modifier.padding(top = LocalGap.current, bottom = 12.dp).then(if (onTap != null) Modifier.tap(null, 0.97f, onClick = onTap) else Modifier), weight = FontWeight.ExtraBold)

/** Shelves of YouTube Music, one under the other. */
@Composable
fun Shelves(rows: List<Shelf>, trays: Boolean = false) = Column { for (r in rows) { if (r.title.isNotEmpty()) Head(r.title) else Spacer(Modifier.height(16.dp)); CardRow(r.cards, trays = trays) } }

/** Grey boxes while a row is on its way. */
@Composable
fun WaitRow(size: Dp = 132.dp, tall: Dp = size) = Row(Modifier.wide().padding(horizontal = PAGE_SIDE), Arrangement.spacedBy(12.dp)) {
    repeat(2) { Spacer(Modifier.size(size, tall).background(LocalColors.current.wait, RoundedCornerShape(16.dp))) }
    Spacer(Modifier.weight(1f).height(tall).background(LocalColors.current.wait, RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)))
}

/** The big button of a page; [busy] shows it is at work and takes no second tap. */
@Composable
fun Big(text: String, modifier: Modifier = Modifier, filled: Boolean = true, busy: Boolean = false, glyph: Glyph? = null, onTap: () -> Unit) {
    val c = LocalColors.current
    Row(
        modifier.fillMaxWidth().height(52.dp).graphicsLayer { alpha = if (busy) 0.6f else 1f }.tap(null, 0.98f, !busy, onClick = onTap)
            .then(if (filled) Modifier.background(c.accent, c.pill()) else Modifier.outlined(c)).padding(horizontal = 18.dp),
        Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
    ) {
        if (glyph != null) Icon(glyph, 20.dp, if (filled) c.onAccent else c.text)
        Words(text, 16.sp, color = if (filled) c.onAccent else c.text, weight = FontWeight.SemiBold)
    }
}

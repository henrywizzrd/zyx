package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Favourite
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.keep.Saved
import com.henrywizzrd.zyx.android.link.Card
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.link.Hot
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** One thing of a section; [song]: a tap plays instead of leading away. */
private class Thing(val key: String, val title: String, val sub: String, val thumb: String?, val song: Boolean = false, val live: () -> Boolean = { false }, val open: () -> Unit)
private class Tip(val key: String, val title: String, val sub: String, val why: String, val thumb: String?, val plays: Boolean, val round: Boolean = false, val open: () -> Unit)
private class Press(val label: String, val glyph: Glyph?, val run: () -> Unit)

/** What a "See all" page shows. [tips]: null while they are looked for. */
private class Model(
    val title: String, val intro: String, val sticker: String, val under: String, val main: Press, val second: Press, val grid: String, val more: String,
    val tipTitle: String, val tipIntro: String, val things: List<Thing>, val tips: List<Tip>?, val round: Boolean = false, val waits: Boolean = false, val failed: Boolean = false, val again: () -> Unit = {},
)

/** The page behind a section of Home (ZYX Lab, src/screens/SectionScreen.tsx): the first one large, seven more, the rest as a deck, then what else may fit. */
@Composable
fun SectionPage(place: Place, onBack: () -> Unit) {
    val c = LocalColors.current
    var range by remember { mutableStateOf("week") }
    val m = when (place.id) {
        "trending" -> trending(range)
        "artists" -> artists()
        "foryou" -> forYou()
        else -> picks()
    }
    val list = rememberLazyListState()
    var shown by remember { mutableIntStateOf(6) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize().nestedScroll(DockState.watch), list, PaddingValues(PAGE_SIDE, top() + 66.dp, PAGE_SIDE, dockSpace())) {
            item("intro") {
                if (place.id == "trending") Row(Modifier.padding(bottom = 16.dp).fillMaxWidth(), Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
                    for ((id, name) in listOf("week" to say("Tuần", "Week"), "month" to say("Tháng", "Month"), "year" to say("Năm", "Year"))) {
                        val on = id == range
                        Box(Modifier.height(34.dp).semantics { selected = on }.tap(name, 0.95f) { range = id }.then(if (on) Modifier.background(c.accent, c.pill(11.dp)) else Modifier.raised(c, c.pill(11.dp))).padding(horizontal = 16.dp), Alignment.Center) {
                            Words(name, 12.5.sp, color = if (on) c.onAccent else c.text, weight = FontWeight.Bold)
                        }
                    }
                } else Words(m.intro, 12.5.sp, Modifier.padding(start = 2.dp, bottom = 12.dp), color = c.soft)
            }
            if (m.things.isEmpty()) {
                item("none") {
                    if (m.waits) Box(Modifier.fillMaxWidth().padding(top = 60.dp), Alignment.Center) { Waiting(30.dp, c.soft) }
                    else if (m.failed) Note(if (Net.online) say("Không tải được. Thử lại nhé", "Couldn't load this. Please try again") else say("Đang mất mạng", "You're offline"), m.again)
                    else Note(say("Chưa có gì ở đây. Nghe thêm vài bài rồi quay lại nhé.", "Nothing here yet. Play a few songs and come back."))
                }
                return@LazyColumn
            }
            item("hero") { Hero(m) }
            val rest = m.things.drop(8)
            if (m.things.size > 1) item("grid") {
                Column {
                    Words(m.grid, 19.sp, Modifier.padding(start = 2.dp, top = 22.dp, bottom = 12.dp), weight = FontWeight.Bold)
                    val cells = m.things.drop(1).take(7)
                    val count = cells.size + if (rest.isEmpty()) 0 else 1
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (r in 0 until (count + 1) / 2) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            for (i in r * 2..r * 2 + 1) if (i < cells.size) Tile(cells[i], i + 2) else if (i < count) More(m, rest) else Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            val tips = m.tips
            if (tips == null) item("tips") { Box(Modifier.fillMaxWidth().padding(top = 26.dp), Alignment.Center) { Waiting(26.dp, c.soft) } }
            else if (tips.isNotEmpty()) item("tips") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Words(m.tipTitle, 19.sp, Modifier.padding(start = 2.dp, top = 26.dp, bottom = 4.dp), weight = FontWeight.Bold)
                        Words(m.tipIntro, 12.5.sp, Modifier.padding(start = 2.dp, bottom = 2.dp), color = c.soft)
                    }
                    for (t in tips.take(shown)) TipRow(t)
                    Row(Modifier.padding(top = 4.dp).fillMaxWidth(), Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                        if (shown < tips.size) Pill(say("Xem thêm", "Show more")) { shown += 6 }
                        if (shown > 6) Pill(say("Thu gọn", "Show less")) { shown = 6 }
                    }
                }
            }
        }
        Spacer(Modifier.fillMaxWidth().height(top() + 90.dp).background(Brush.verticalGradient(0f to c.page, 0.6f to c.page.copy(alpha = 0.8f), 1f to c.page.copy(alpha = 0f))))
        Row(Modifier.fillMaxWidth().padding(top = top() + 6.dp, start = PAGE_SIDE, end = PAGE_SIDE), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            TopButton(Glyphs.back, say("Quay lại", "Back"), onBack)
            Words(m.title, 26.sp, Modifier.weight(1f), weight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun Pill(text: String, onTap: () -> Unit) {
    val c = LocalColors.current
    Box(Modifier.height(36.dp).tap(null, 0.95f, onClick = onTap).raised(c, c.pill(12.dp)).padding(horizontal = 18.dp), Alignment.Center) { Words(text, 12.5.sp, weight = FontWeight.Bold) }
}

@Composable
private fun Hero(m: Model) {
    val first = m.things[0]
    Box(Modifier.fillMaxWidth().height(360.dp).tap(first.title, 0.98f, onClick = first.open).clip(RoundedCornerShape(32.dp)).background(LocalColors.current.wait)) {
        Picture(first.thumb, 900)
        Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color(0x8C000000), 0.45f to Color(0x0D000000), 1f to Color(0x99000000))))
        Box(Modifier.padding(14.dp).height(30.dp).graphicsLayer { rotationZ = -4f }.background(Color(0xFFFFE45C), CircleShape).padding(horizontal = 12.dp), Alignment.Center) { Words(m.sticker, 12.sp, color = Color(0xFF1B1B1B), weight = FontWeight.ExtraBold) }
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 58.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Words(first.title, 30.sp, color = Color.White, weight = FontWeight.ExtraBold, lines = 2, align = TextAlign.Center)
            Words(m.under, 13.5.sp, Modifier.padding(top = 8.dp), color = Color(0xD9FFFFFF))
        }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 62.dp), Arrangement.spacedBy(8.dp)) {
            for (t in m.things.drop(1).take(4)) Box(Modifier.weight(1f).height(84.dp).clip(RoundedCornerShape(if (m.round) 42.dp else 16.dp)).background(Color(0x1FFFFFFF))) { Picture(t.thumb, 226) }
        }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp), Arrangement.spacedBy(8.dp)) {
            Row(Modifier.weight(1f).height(40.dp).tap(null, 0.97f, onClick = m.main.run).background(Color(0xEBFFFFFF), CircleShape), Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
                m.main.glyph?.let { Icon(it, 14.dp, Color(0xFF111111)) }
                Words(m.main.label, 14.sp, color = Color(0xFF111111), weight = FontWeight.ExtraBold)
            }
            Row(Modifier.height(40.dp).tap(null, 0.97f, onClick = m.second.run).background(Color(0x73141418), CircleShape).padding(horizontal = 14.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
                m.second.glyph?.let { Icon(it, 13.dp, Color.White) }
                Words(m.second.label, 13.sp, color = Color.White, weight = FontWeight.Bold)
            }
        }
        Well(32.dp)
    }
}

@Composable
private fun RowScope.Tile(t: Thing, rank: Int) = Box(Modifier.weight(1f).height(220.dp).tap(t.title, 0.97f, onClick = t.open).clip(RoundedCornerShape(24.dp)).background(LocalColors.current.wait)) {
    Picture(t.thumb, 544)
    Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0.4f to Color.Transparent, 1f to Color(0xA6000000))))
    Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Words("#$rank", 11.sp, color = Color(0xD9FFFFFF), weight = FontWeight.Bold)
            Words(t.sub, 11.sp, color = Color(0xD9FFFFFF))
        }
        Words(t.title, 16.sp, color = Color.White, weight = FontWeight.ExtraBold, lines = 2)
    }
    Well(24.dp)
}

@Composable
private fun RowScope.More(m: Model, rest: List<Thing>) {
    val c = LocalColors.current
    Column(
        Modifier.weight(1f).height(220.dp).tap(m.more, 0.97f) {
            openDeck(m.more, say("Từ #9 trở đi", "From #9 on"), if (rest[0].song) say("Vuốt qua lại, chạm thẻ giữa để phát", "Swipe either way, tap the front card to play it") else say("Vuốt qua lại, chạm thẻ giữa để mở", "Swipe either way, tap the front card to open it"), rest.mapIndexed { i, t -> Face(t.key, t.title, t.sub, t.thumb, i + 9, m.round, t.live) }, true, rest[0].song) { rest[it].open() }
        }.background(c.text.copy(alpha = 0.05f), RoundedCornerShape(24.dp)).border(1.5.dp, c.line, RoundedCornerShape(24.dp)),
        Arrangement.spacedBy(10.dp, Alignment.CenterVertically), Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) { rest.take(3).forEachIndexed { i, t -> Cover(t.thumb, 46.dp, if (m.round) 23.dp else 14.dp, Modifier.graphicsLayer { rotationZ = (i - 1) * 8f }) } }
        Icon(Glyphs.dots, 28.dp, c.text)
        Words(m.more, 12.5.sp, color = c.text.copy(alpha = 0.75f), weight = FontWeight.Bold)
    }
}

@Composable
private fun TipRow(t: Tip) {
    val c = LocalColors.current
    Row(Modifier.fillMaxWidth().tap(t.title, 0.98f, onClick = t.open).tile(c, RoundedCornerShape(20.dp), tone = t.key.hashCode()).padding(8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Cover(t.thumb, 58.dp, if (t.round) 29.dp else 14.dp)
        Column(Modifier.weight(1f)) {
            Words(t.title, 15.sp, weight = FontWeight.Bold)
            Words(t.sub, 12.sp, color = c.soft)
            Words(t.why, 11.sp, Modifier.padding(top = 3.dp), color = c.mark, weight = FontWeight.Bold)
        }
        Box(Modifier.size(38.dp).background(c.accent, c.pill(12.dp)), Alignment.Center) { Icon(if (t.plays) Glyphs.play else Glyphs.forward, 15.dp, c.onAccent) }
    }
}

// ---- the four sections

/** Runs [ask] again when [key] changes; null until it has answered, an empty list when it cannot. */
@Composable
private fun <T> rememberTips(key: Any?, ready: Boolean = true, ask: suspend () -> List<T>): List<T>? {
    val v by produceState<List<T>?>(null, key, ready, Net.online) {
        if (!ready) return@produceState
        value = try { ask() } catch (e: CancellationException) { throw e } catch (e: Exception) { emptyList() }
    }
    return v
}

@Composable
private fun rememberTop(): List<Favourite>? {
    val v by produceState<List<Favourite>?>(null, Library.turn) { value = Library.topArtists(60) }
    return v
}

private fun because(name: String) = say("Vì bạn hay nghe $name", "Because you play $name")
private fun mix(name: String) = say("Mix $name", "$name mix")
private fun plays(n: Int) = say("$n lượt nghe trong 30 ngày", if (n == 1) "1 play in 30 days" else "$n plays in 30 days")
private fun kindName(c: Card) = if (c.kind == "album") "Album" else "Playlist"

@Composable
private fun trending(range: String): Model {
    val chart = remember(range, Kept.country) { Hot.chart(range, Kept.country) }
    LaunchedEffect(chart, Net.online) { chart.load() }
    val songs = chart.value.orEmpty()
    val top = rememberTop()
    val found = rememberTips(top?.take(3)?.map { it.seed.id }, top != null) {
        top!!.take(3).flatMap { a -> runCatching { Engine.upNext(a.seed.id) }.getOrDefault(emptyList()).drop(1).take(6).map { it to a.name } }.distinctBy { it.first.id }
    }
    val tips = found?.filter { f -> songs.none { it.id == f.first.id } }?.take(18)
    val all = tips.orEmpty().map { it.first }
    return Model(
        "Trending", "", "#1 " + when (range) { "week" -> say("TUẦN NÀY", "THIS WEEK"); "month" -> say("THÁNG NÀY", "THIS MONTH"); else -> say("NĂM NAY", "THIS YEAR") }, songs.firstOrNull()?.artist.orEmpty(),
        Press(say("Phát #1", "Play #1"), Glyphs.play) { songs.firstOrNull()?.let { Now.play(listOf(it), 0) } }, Press(say("Phát top ${songs.size}", "Play top ${songs.size}"), Glyphs.play) { if (songs.isNotEmpty()) Now.play(songs, 0) },
        say("Cũng đang hot", "Also trending"), say("Thêm bài trending", "More trending"), say("Có thể bạn thích", "You might like"), say("Từ những nghệ sĩ bạn hay nghe", "From the artists you play most"),
        songs.mapIndexed { i, s -> Thing(s.id, s.title, s.artist, s.thumb, true, { Now.song?.id == s.id }) { Now.play(songs, i) } },
        tips?.mapIndexed { i, (s, by) -> Tip(s.id, s.title, s.artist, because(by), s.thumb, true) { Now.play(all, i) } }, waits = chart.value == null && !chart.failed, failed = chart.failed, again = { chart.load(true) },
    )
}

@Composable
private fun artists(): Model {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val top = rememberTop()
    val names = top.orEmpty().map { it.name }
    LaunchedEffect(names, Net.online) {
        if (!Net.online) return@LaunchedEffect
        for (n in names.take(12)) { runCatching { Artists.find(n) }.onFailure { if (it is CancellationException) throw it }; delay(150) }
    }
    val ids = names.take(3).mapNotNull { Artists.id(it) }
    val tips = rememberTips(ids, top != null && (top.isEmpty() || ids.size == minOf(3, names.size))) {
        names.take(3).flatMap { n -> Artists.id(n)?.let { id -> runCatching { Hot.artist(id).now() }.getOrNull() }?.rows.orEmpty().flatMap { it.cards }.filter { it.kind == "artist" }.take(6).map { it to n } }
            .filter { (card, _) -> names.none { it.equals(card.title, true) } }.distinctBy { it.first.id }.take(18)
    }
    val first = top?.firstOrNull()
    val id = first?.let { Artists.id(it.name) }
    val follows = id != null && Library.isSaved("artist", id)
    return Model(
        say("Nghệ sĩ bạn nghe nhiều", "Top artists"), say("Những nghệ sĩ bạn nghe nhiều nhất trong 30 ngày qua", "Who you played most in the last 30 days"), say("NGHỆ SĨ SỐ 1 CỦA BẠN", "YOUR #1 ARTIST"), first?.let { plays(it.plays) }.orEmpty(),
        Press(if (follows) say("Đang theo dõi", "Following") else say("Theo dõi", "Follow"), null) {
            if (first != null) scope.launch { runCatching { Artists.find(first.name) }.getOrNull()?.let { Library.keep(Saved("artist", it.first, first.name, "", it.second), !Library.isSaved("artist", it.first)) } }
        },
        Press(say("Phát mix", "Play mix"), Glyphs.play) { first?.let { Now.play(listOf(it.seed), 0) } },
        say("Cũng trong top của bạn", "Also in your top"), say("Thêm nghệ sĩ", "More artists"), say("Nghệ sĩ có thể bạn thích", "Artists you might like"), say("Gần với những nghệ sĩ bạn nghe nhiều", "Close to the artists you play most"),
        top.orEmpty().map { a -> Thing(a.name, a.name, plays(a.plays), Artists.picture(a.name) ?: a.seed.thumb) { openArtist(context, a.name) } },
        tips?.map { (card, by) -> Tip(card.id, card.title, say("Nghệ sĩ", "Artist"), say("Fan của $by cũng nghe", "Fans of $by play them"), card.thumb, false, true) { openCard(card) } }, true, waits = top == null,
    )
}

@Composable
private fun forYou(): Model {
    val context = LocalContext.current
    val top = rememberTop()
    LaunchedEffect(Net.online) { Hot.front.load() }
    val first = top?.firstOrNull()
    val names = top.orEmpty().map { it.name.lowercase() }
    val tips = if (Hot.front.value == null && !Hot.front.failed) null else Hot.front.value.orEmpty().flatMap { it.cards }.mapNotNull { it.song }.filter { it.artist.substringBefore(',').trim().lowercase() !in names }.distinctBy(Song::id).take(18)
    return Model(
        say("Gợi ý cho bạn", "Recommended for you"), say("Mix làm từ những gì bạn nghe", "Mixes made from what you play"), say("LÀM RIÊNG CHO BẠN", "MADE FOR YOU"), first?.let { because(it.name) }.orEmpty(),
        Press(say("Phát mix", "Play mix"), Glyphs.play) { first?.let { Now.play(listOf(it.seed), 0) } }, Press(say("Trang nghệ sĩ", "Artist page"), null) { first?.let { openArtist(context, it.name) } },
        say("Thêm mix cho bạn", "More mixes for you"), say("Thêm mix", "More mixes"), say("Thử mix mới", "New mixes to try"), say("Gợi ý từ YouTube Music, chạm để bắt đầu mix từ bài đó", "Picked by YouTube Music; tap one to start a mix from it"),
        top.orEmpty().map { a -> Thing(a.name, mix(a.name), because(a.name), a.seed.thumb, true, { Now.song?.id == a.seed.id }) { Now.play(listOf(a.seed), 0) } },
        tips?.map { s -> Tip(s.id, mix(s.title), s.artist, say("YouTube Music gợi ý", "Picked by YouTube Music"), s.thumb, true) { Now.play(listOf(s), 0) } }, waits = top == null,
    )
}

@Composable
private fun picks(): Model {
    LaunchedEffect(Net.online) { Hot.front.load(); Hot.explore.load() }
    fun lists(rows: List<com.henrywizzrd.zyx.android.link.Row>?) = rows.orEmpty().flatMap { r -> r.cards.filter { it.kind == "playlist" || it.kind == "album" }.map { it to r.title } }.distinctBy { it.first.id }
    val main = lists(Hot.front.value).map { it.first }
    val tips = if (Hot.explore.value == null && !Hot.explore.failed) null else lists(Hot.explore.value).filter { t -> main.none { it.id == t.first.id } }.take(18)
    val first = main.firstOrNull()
    val kept = first != null && Library.isSaved(first.kind, first.id)
    return Model(
        "Playlist picks", say("Playlist và album chọn cho bạn", "Playlists and albums picked for you"), say("LỰA CHỌN HÀNG ĐẦU", "TOP PICK"), first?.sub.orEmpty(),
        Press(say("Mở", "Open"), null) { first?.let(::openCard) }, Press(if (kept) say("Đã lưu", "Saved") else say("Lưu", "Save"), if (kept) Glyphs.heartFull else Glyphs.heart) { first?.let { Library.keep(Saved(it.kind, it.id, it.title, it.sub, it.thumb), !kept) } },
        say("Thêm lựa chọn", "More picks"), say("Thêm lựa chọn", "More picks"), say("Khám phá thêm", "More to explore"), say("Từ trang Khám phá của YouTube Music", "From YouTube Music Explore"),
        main.map { card -> Thing(card.id, card.title, card.sub.ifEmpty { kindName(card) }, card.thumb) { openCard(card) } },
        tips?.map { (card, shelf) -> Tip(card.id, card.title, card.sub.ifEmpty { kindName(card) }, shelf, card.thumb, false) { openCard(card) } }, waits = Hot.front.value == null && !Hot.front.failed, failed = Hot.front.failed, again = { Hot.front.load(true) },
    )
}

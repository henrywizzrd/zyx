package com.henrywizzrd.zyx.android.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Entry
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.play.Downloads
import com.henrywizzrd.zyx.android.play.Now
import java.text.Collator
import kotlin.math.roundToInt

/** The mark before the artist: green once the song is on the phone, a ring filling up while it comes. */
@Composable
fun DownloadMark(id: String) {
    if (Downloads.has(id)) return Box(Modifier.size(14.dp).background(Color(0xFF1DB954), CircleShape), Alignment.Center) { Icon(Glyphs.arrow, 10.dp, Color.Black) }
    if (Downloads.part(id) == null) return
    val back = LocalColors.current.line
    Spacer(Modifier.size(14.dp).drawBehind {
        val w = 2.dp.toPx()
        drawCircle(back, (size.minDimension - w) / 2, style = Stroke(w))
        drawArc(Color(0xFF1DB954), -90f, 360f * (Downloads.part(id) ?: 1f).coerceAtLeast(0.04f), false, Offset(w / 2, w / 2), androidx.compose.ui.geometry.Size(size.width - w, size.height - w), style = Stroke(w, cap = StrokeCap.Round))
    })
}

private class Lined(val key: String, val entry: Entry)

private fun sorted(list: List<Entry>, by: String, newestFirst: Boolean): List<Entry> = when {
    by == "az" -> list.sortedWith(compareBy(Collator.getInstance()) { it.song.title })
    newestFirst -> if (by == "old") list.reversed() else list
    by == "own" -> list
    else -> list.sortedWith(compareBy({ it.added }, { it.position })).let { if (by == "new") it.reversed() else it }
}

private fun lasting(seconds: Int): String = (seconds / 60f).roundToInt().let { m ->
    if (m >= 60) say("${m / 60} giờ ${m % 60} phút", "${m / 60} hr ${m % 60} min") else say("$m phút", "$m min")
}

/** The page of a list (ZYX Lab, src/screens/CollectionScreen.tsx): cover, play and shuffle, then the songs. */
@Composable
fun ListPage(place: Place, onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val local = place.kind == "local"
    val list = if (local) Library.playlists.firstOrNull { it.id == place.id } else null
    val title = when (place.kind) {
        "liked" -> say("Bài hát đã thích", "Liked Songs")
        "downloads" -> say("Nhạc đã tải", "Downloaded")
        else -> list?.title.orEmpty()
    }
    fun atOnce(songs: List<Song>) = songs.mapIndexed { i, s -> Entry(s, i, 0L) }
    var all by remember { mutableStateOf(when (place.kind) { "liked" -> atOnce(Library.liked); "downloads" -> atOnce(Library.downloaded); else -> null }) }
    LaunchedEffect(if (local) Library.turn else if (place.kind == "liked") Library.liked else Library.downloaded) {
        all = when (place.kind) { "liked" -> atOnce(Library.liked); "downloads" -> atOnce(Library.downloaded); else -> Library.entries(place.id) }
    }

    val newestFirst = !local
    val ways = listOf("own" to say("Thứ tự của bạn", "My order"), "new" to say("Mới thêm trước", "Newest first"), "old" to say("Cũ thêm trước", "Oldest first"), "az" to say("Tên A–Z", "Title A–Z")).let { if (newestFirst) it.drop(1) else it }
    val name = "${place.kind}:${place.id}"
    var way by remember { mutableStateOf(Kept.sortOf(name)?.takeIf { k -> ways.any { it.first == k } } ?: ways[0].first) }
    var find by remember { mutableStateOf("") }
    val only = (Kept.onlyDownloaded || !Net.online) && place.kind != "downloads"
    val real = remember(all, way, find, only, Library.downloaded) {
        val q = find.trim()
        val seen = HashMap<String, Int>()
        sorted(all.orEmpty(), way, newestFirst)
            .filter { (!only || Downloads.has(it.song.id)) && (q.isEmpty() || it.song.title.contains(q, true) || it.song.artist.contains(q, true)) }
            .map { Lined("s:${it.song.id}#${seen.merge(it.song.id, 1, Int::plus)}", it) }
    }
    var shown by remember(real) { mutableStateOf(real) }
    val songs = shown.map { it.entry.song }
    val movable = place.kind != "downloads" && way == ways[0].first && find.isBlank() && !only
    val grid = rememberLazyGridState()
    val order = rememberReorder(grid, { it.startsWith("s:") }, { key, over ->
        shown = shown.toMutableList().apply {
            val at = indexOfFirst { it.key == key }
            val to = indexOfFirst { it.key == over }
            if (at >= 0 && to >= 0) add(to, removeAt(at))
        }
    }) { if (shown !== real) { if (local) Library.order(place.id, shown.map { it.entry.position }) else Library.orderLiked(shown.map { it.entry.song.id }) } }

    val thumb = if (local) list?.thumb else null
    val glow by produceState<ImageBitmap?>(null, thumb) { value = thumb?.let { Now.soft(it) } }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val side = (maxWidth * 0.56f).coerceAtMost(240.dp)
        // the cover's own colours, faint behind it, moving away with the page
        Box(Modifier.fillMaxWidth().height(top + 64.dp + side + 120.dp).graphicsLayer {
            translationY = if (grid.firstVisibleItemIndex > 0) -size.height else -grid.firstVisibleItemScrollOffset.toFloat()
        }) {
            val soft = glow
            if (soft != null) Image(soft, null, Modifier.fillMaxSize().graphicsLayer { alpha = 0.55f }, contentScale = ContentScale.Crop)
            else if (!local) Spacer(Modifier.fillMaxSize().graphicsLayer { alpha = 0.4f }.background(if (place.kind == "liked") LIKED else ONPHONE))
            Spacer(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.page.copy(alpha = 0f), 0.45f to c.page.copy(alpha = 0.25f), 1f to c.page)))
        }
        LazyVerticalGrid(GridCells.Fixed(1), Modifier.fillMaxSize().nestedScroll(DockState.watch), grid, PaddingValues(16.dp, 0.dp, 16.dp, dockSpace())) {
            item("head", contentType = "head") {
                Column(Modifier.padding(top = top + 64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.shadow(18.dp, RoundedCornerShape(14.dp)).background(c.sunk)) { ListCover(thumb, place.kind, side, 14.dp) }
                    Words(title, 28.sp, Modifier.padding(top = 22.dp, start = 8.dp, end = 8.dp), weight = FontWeight.SemiBold, lines = 2, align = TextAlign.Center)
                    list?.description?.let { Words(it, 14.sp, Modifier.padding(top = 8.dp, start = 12.dp, end = 12.dp), color = c.soft, lines = 3, align = TextAlign.Center) }
                    Row(Modifier.padding(top = 20.dp), Arrangement.spacedBy(8.dp)) {
                        val on = songs.isNotEmpty()
                        Row(
                            Modifier.weight(1f).height(48.dp).graphicsLayer { alpha = if (on) 1f else 0.4f }.tap(null, 0.96f, on) { Now.play(songs, 0) }.background(c.accent, CircleShape),
                            Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
                        ) {
                            PlayPauseIcon(false, 17.dp, c.onAccent)
                            Words(say("Phát", "Play"), 16.sp, color = c.onAccent, weight = FontWeight.SemiBold)
                        }
                        Row(
                            Modifier.weight(1f).height(48.dp).graphicsLayer { alpha = if (on) 1f else 0.4f }.tap(null, 0.96f, on) { Now.play(songs.shuffled(), 0) }.border(1.dp, c.soft.copy(alpha = 0.4f), CircleShape),
                            Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
                        ) {
                            Icon(Glyphs.shuffle, 20.dp, c.text)
                            Words(say("Trộn bài", "Shuffle"), 16.sp, weight = FontWeight.SemiBold)
                        }
                    }
                    Row(Modifier.padding(top = 12.dp, bottom = 8.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                        FindField(find, say("Tìm trong danh sách", "Search in this list"), { find = it }, Modifier.weight(1f))
                        Tool(Glyphs.sort, say("Sắp xếp", "Sort"), if (way != ways[0].first) c.accent else c.text) { openChoice(say("Sắp xếp", "Sort"), ways, way) { way = it; Kept.sort(name, it) } }
                        val every = all.orEmpty().map { it.song }
                        val left = every.filter { !Downloads.has(it.id) }
                        val coming = left.any { Downloads.part(it.id) != null }
                        Tool(
                            if (coming) Glyphs.close else if (left.isEmpty() && every.isNotEmpty()) Glyphs.inFull else Glyphs.into,
                            if (coming) say("Dừng tải", "Stop downloading") else if (left.isEmpty()) say("Đã tải hết", "All downloaded") else say("Tải cả danh sách", "Download all"),
                            if (left.isEmpty() && every.isNotEmpty()) Color(0xFF1DB954) else c.text,
                        ) {
                            when {
                                every.isEmpty() -> Unit
                                coming -> { Downloads.stop(left.map { it.id }); context.toast(say("Đã dừng tải", "Download stopped")) }
                                left.isEmpty() -> openConfirm(say("Xoá bản tải?", "Remove downloads?"), say("${every.size} bài sẽ rời khỏi máy. Vẫn nghe online được.", "${songCount(every.size)} will leave this phone. You can still play them online."), say("Giữ lại", "Keep them"), say("Xoá", "Remove")) { Downloads.remove(every.map { it.id }) }
                                !Net.online -> context.toast(say("Đang mất mạng, chưa tải được", "You're offline, can't download now"))
                                else -> { Downloads.add(left); context.toast(say("Đang tải ${left.size} bài…", "Downloading ${songCount(left.size)}…")) }
                            }
                        }
                    }
                    if (only) Row(Modifier.padding(bottom = 6.dp), Arrangement.spacedBy(8.dp)) {
                        Words(if (Net.online) say("Chỉ hiện bài đã tải", "Showing downloaded songs only") else say("Không có mạng, chỉ phát được bài đã tải", "Offline, only downloaded songs can play"), 13.sp, color = c.soft)
                        if (Net.online) Words(say("Hiện tất cả", "Show all"), 13.sp, Modifier.tap(null) { Kept.showDownloaded(false) }, color = c.accent, weight = FontWeight.Bold)
                    }
                    if (all != null && shown.isEmpty()) Note(
                        when {
                            find.isNotBlank() -> say("Không có kết quả", "No results")
                            only && all.orEmpty().isNotEmpty() -> say("Chưa tải bài nào trong danh sách này", "None of these songs is downloaded")
                            place.kind == "liked" -> say("Bấm dấu cộng trong trình phát để lưu bài vào đây", "Tap the plus in the player to keep a song here")
                            place.kind == "downloads" -> say("Chưa có bài nào. Bấm ••• ở một bài rồi chọn Tải về", "Nothing yet. Tap ••• on a song, then Download")
                            else -> say("Playlist này chưa có bài nào. Bấm ••• ở một bài rồi chọn Thêm vào playlist", "No songs yet. Tap ••• on a song, then Add to playlist")
                        }
                    )
                }
            }
            items(shown, { it.key }, contentType = { "song" }) { r ->
                val song = r.entry.song
                val up = order.held == r.key
                Box((if (up) Modifier else Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)).carried(order, r.key)) {
                    val hold: (() -> Unit)? = if (movable) null else ({ openSongMenu(song) })
                    Row(
                        Modifier.fillMaxWidth().tap(null, 0.98f, onHold = hold) { Now.play(songs, shown.indexOf(r)) }.lifts(order, r.key, movable)
                            .background(if (up) c.card else Color.Transparent, RoundedCornerShape(14.dp))
                            .drawBehind { if (!up) drawRect(c.line, Offset(0f, size.height - 1f), androidx.compose.ui.geometry.Size(size.width, 1f)) }
                            .padding(vertical = 11.dp),
                        Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
                    ) {
                        Cover(song.thumb, 48.dp, 10.dp)
                        Column(Modifier.weight(1f)) {
                            Words(song.title, 16.5.sp, color = if (Now.song?.id == song.id) c.accent else c.text, weight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                DownloadMark(song.id)
                                Words(song.artist, 14.sp, color = c.soft)
                            }
                        }
                        val likes = Library.likes(song)
                        Box(Modifier.size(34.dp, 44.dp).tap(if (likes) say("Bỏ thích", "Unlike") else say("Thích", "Like"), 0.8f) { Library.toggleLike(song) }, Alignment.Center) { Icon(if (likes) Glyphs.heartFull else Glyphs.heart, 21.dp, if (likes) c.accent else c.soft) }
                        Box(Modifier.size(34.dp, 44.dp).tap(say("Thêm về bài này", "More about this song")) { openSongMenu(song, if (local) ({ Library.remove(place.id, r.entry.position) }) else null) }, Alignment.Center) { Icon(Glyphs.dots, 20.dp, c.soft) }
                    }
                }
            }
            if (shown.isNotEmpty()) item("end", contentType = "end") {
                val time = songs.sumOf { it.seconds }
                Words(songCount(songs.size) + if (time > 0) " • ${lasting(time)}" else "", 14.sp, Modifier.padding(top = 18.dp), color = c.soft)
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = top + 6.dp, start = 16.dp, end = 16.dp), Arrangement.SpaceBetween) {
            TopButton(Glyphs.back, say("Quay lại", "Back"), onBack)
            if (place.kind != "downloads") TopButton(Glyphs.dots, say("Thêm", "More")) { openListMenu(place, title, list?.description.orEmpty(), songs, onBack) }
        }
    }
}

@Composable
private fun TopButton(glyph: Glyph, label: String, onTap: () -> Unit) =
    Box(Modifier.size(42.dp).tap(label, onClick = onTap).background(Color(0x66141518), CircleShape), Alignment.Center) { Icon(glyph, 22.dp, Color.White) }

@Composable
private fun Tool(glyph: Glyph, label: String, color: Color, onTap: () -> Unit) {
    val c = LocalColors.current
    Box(Modifier.size(42.dp).tap(label, onClick = onTap).border(1.dp, c.soft.copy(alpha = 0.4f), CircleShape), Alignment.Center) { Icon(glyph, 20.dp, color) }
}

/** What can be done with a whole list. */
private fun openListMenu(place: Place, title: String, about: String, songs: List<Song>, onGone: () -> Unit) = Popup.open { close ->
    val context = LocalContext.current
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 14.dp)) {
        Words(title, 21.sp, Modifier.padding(bottom = 6.dp), weight = FontWeight.ExtraBold)
        if (songs.isNotEmpty()) Act(Glyphs.queue, say("Thêm cả danh sách vào hàng đợi", "Add all to queue")) {
            Now.addAll(songs)
            context.toast(say("Đã thêm vào hàng đợi", "Added to the queue"))
            close()
        }
        if (place.kind == "local") {
            Act(Glyphs.pencil, say("Đổi tên", "Rename")) { openInput(say("Đổi tên playlist", "Rename playlist"), title, say("Lưu", "Save")) { Library.rename(place.id, it) } }
            Act(Glyphs.note, if (about.isEmpty()) say("Thêm mô tả", "Add a description") else say("Sửa mô tả", "Edit the description")) { openInput(say("Mô tả playlist", "Playlist description"), about, say("Lưu", "Save"), true) { Library.describe(place.id, it) } }
            Act(Glyphs.bin, say("Xoá playlist", "Delete playlist"), RED) {
                openConfirm(say("Xoá $title?", "Delete $title?"), say("${songs.size} bài, sẽ bị xoá khỏi máy này.", "${songCount(songs.size)}, removed from this device."), say("Giữ lại", "Keep it"), say("Xoá", "Delete")) {
                    Library.delete(place.id)
                    onGone()
                }
            }
        }
    }
}

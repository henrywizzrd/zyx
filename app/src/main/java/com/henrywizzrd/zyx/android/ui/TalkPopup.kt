package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Comment
import com.henrywizzrd.zyx.android.link.Post
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val GAP = 12f
private const val PAD = 12f
private const val HEAD = 46f // the lower panel's title row
private const val LEAST = 230f // the lower panel is never shorter than this when there is more to read

/**
 * The comments of a post (ZYX Lab, src/components/feed/TalkPopup.tsx): the post on top, its comments in a panel under it. Few
 * comments: both stand in the middle, as tall as they are. Many: they fill the screen, and pulling the lower one up folds the
 * post into a row. While something is typed the post is folded as well.
 */
internal fun openTalk(from: Post, writing: Boolean = false, answering: Comment? = null) = Popup.panels { close -> Talk(from, writing, answering, close) }

@Composable
private fun Talk(from: Post, writing: Boolean, answering: Comment?, close: Close) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val c = LocalColors.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val post = Posts.now(from)
    val a = post.attached
    var failed by remember { mutableStateOf(false) }
    var turn by remember { mutableIntStateOf(0) }
    var to by remember { mutableStateOf(answering) }
    var text by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(turn) {
        failed = false
        try {
            Posts.readComments(from)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            failed = true
            AppLog.add("feed", "comments failed: ${e.message?.take(200)} · ui/TalkPopup.kt")
        }
    }
    LaunchedEffect(Unit) { if (writing && Account.me != null) { delay(250); runCatching { focus.requestFocus() } } }
    fun send() {
        if (text.isBlank() || sending || !mayAct()) return
        sending = true
        scope.launch {
            try {
                Posts.answer(from, text, to?.id)
                text = ""
                to = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("feed", "comment not sent: ${e.message?.take(120)} · ui/TalkPopup.kt")
                context.toast(say("Có lỗi, thử lại sau nhé", "Something went wrong, try again later"))
            }
            sending = false
        }
    }

    // ---- how the room is shared (numbers in dp)
    val keys = WindowInsets.ime.asPaddingValues().calculateBottomPadding().value
    val nav = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value + 8f
    val typing = keys > nav + 40f
    val bottom = if (typing) keys + 8f else if (nav > 40f) nav + 4f else maxOf(12f, nav - 14f)
    val room = (maxHeight.value - top - bottom).coerceAtLeast(200f)
    val list = Posts.comments(from)
    val rows = remember(list) { ordered(list.orEmpty()) }
    val waiting = list == null && !failed && post.comments > 0
    var fullH by remember { mutableFloatStateOf(0f) }
    var smallH by remember { mutableFloatStateOf(70f) }
    var listH by remember { mutableFloatStateOf(0f) }
    var barH by remember { mutableFloatStateOf(70f) }
    var rest by remember { mutableFloatStateOf(150f) } // of the post, without its picture
    val cover = a?.thumb ?: a?.let { Posts.copyOf(it)?.second }
    val picture = if (cover == null) 0f else minOf((maxWidth.value - 48f) * 0.72f, room * 0.3f, room - GAP - LEAST - rest).coerceAtLeast(56f)
    val words = if (waiting) 150f else if (rows.isNotEmpty()) listH else 72f
    val natural = (if (rows.isNotEmpty()) HEAD else 12f) + words + barH
    val few = !typing && fullH + GAP + natural <= room
    val openH = maxOf(LEAST, room - fullH - GAP)
    val tallH = room - smallH - GAP
    val canPull = !few
    val up = remember { Animatable(0f) } // 0 = the post is open, 1 = folded into a row
    val away = remember { Animatable(0f) } // the whole popup pulled down to close, in dp
    var isUp by remember { mutableStateOf(false) }
    val fold = if (typing) 1f else if (few) 0f else up.value
    val span = (tallH - openH).coerceAtLeast(1f)
    fun settle(on: Boolean) {
        isUp = on
        scope.launch { up.animateTo(if (on) 1f else 0f, spring(0.9f, 300f)) }
    }
    fun pull(simple: Boolean) = Modifier.pointerInput(simple, canPull, typing, span) {
        if (typing) return@pointerInput
        val speed = VelocityTracker()
        var sum = 0f
        var start = 0f
        detectVerticalDragGestures(
            onDragStart = { speed.resetTracking(); sum = 0f; start = up.value },
            onDragEnd = {
                val v = speed.calculateVelocity().y / density.density
                if (away.value > 90f || away.value > 8f && v > 900f) close()
                else {
                    scope.launch { away.animateTo(0f, spring(0.9f, 300f)) }
                    if (!simple && canPull) settle(if (v < -500f) true else if (v > 500f) false else up.value > 0.5f)
                }
            },
        ) { change, dy ->
            speed.addPointerInputChange(change)
            change.consume()
            sum += dy / density.density
            scope.launch {
                if (simple || !canPull) away.snapTo(if (sum < 0) sum * 0.12f else sum)
                else {
                    val p = start - sum / span
                    up.snapTo(p.coerceIn(0f, 1f))
                    away.snapTo(if (p < 0) -p * span else 0f)
                }
            }
        }
    }
    // pulled past the top of the comments: back to the open post
    val back = remember(canPull) {
        object : NestedScrollConnection {
            var past = 0f
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                past = if (available.y > 0 && source == NestedScrollSource.UserInput) past + available.y else 0f
                if (past > 46 * density.density && canPull && isUp) { past = 0f; settle(false) }
                return Offset.Zero
            }
        }
    }

    @Composable
    fun Names(big: Boolean) = Row(Modifier.fillMaxWidth().padding(horizontal = if (big) 4.dp else 0.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        if (!big) { if (cover != null) Cover(cover, 46.dp, 13.dp) else PostFace(post.author, 46.dp) }
        Column(Modifier.weight(1f)) {
            Words(a?.title ?: post.author.name, if (big) 19.sp else 16.sp, weight = FontWeight.SemiBold)
            Words(a?.sub?.ifEmpty { null } ?: if (a == null) post.text else "", if (big) 14.sp else 13.5.sp, color = c.soft)
        }
        val song = a?.song
        if (song != null) {
            val on = Now.song?.id == song.id
            Box(Modifier.size(46.dp).tap(if (on && Now.playing) say("Dừng", "Pause") else say("Phát", "Play")) { if (on) Now.toggle() else Now.play(listOf(song), 0) }.background(c.accent, CircleShape), Alignment.Center) { PlayPauseIcon(on && Now.playing, 17.dp, c.onAccent) }
        }
    }

    Column(
        Modifier.padding(start = 12.dp, end = 12.dp, top = top.dp).fillMaxWidth().height(room.dp).graphicsLayer { translationY = away.value.dp.toPx() },
        Arrangement.spacedBy(GAP.dp, Alignment.CenterVertically),
    ) {
        Box(
            Modifier.fillMaxWidth().then(if (fullH > 0f) Modifier.height((fullH + (smallH - fullH) * fold).dp) else Modifier).clip(RoundedCornerShape(46.dp)).background(c.sheet)
                .pointerInput(Unit) { detectTapGestures { } }.then(pull(true)),
        ) {
            Column(
                Modifier.wrapContentHeight(Alignment.Top, unbounded = true).graphicsLayer { alpha = (1f - fold / 0.55f).coerceIn(0f, 1f) }
                    .onSizeChanged { fullH = it.height / density.density; rest = fullH - picture }.padding(PAD.dp),
            ) {
                Row(Modifier.padding(start = 2.dp, bottom = 10.dp).height(40.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                    PostFace(post.author, 38.dp)
                    Column(Modifier.weight(1f)) {
                        Words(post.author.name, 15.5.sp, weight = FontWeight.SemiBold)
                        Words(ago(post.at), 13.sp, color = c.soft)
                    }
                }
                if (cover != null) Box(Modifier.padding(bottom = 10.dp).fillMaxWidth().height(picture.dp).clip(RoundedCornerShape(30.dp)).background(c.fill)) { Picture(cover, 900) }
                if (a != null) Names(true)
                if (post.text.isNotBlank()) Words(post.text.trim(), 15.sp, Modifier.padding(start = 4.dp, end = 4.dp, top = 5.dp, bottom = 4.dp), lines = 3)
            }
            if (fold > 0.45f) Box(Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true).graphicsLayer { alpha = ((fold - 0.45f) / 0.55f).coerceIn(0f, 1f) }.onSizeChanged { smallH = it.height / density.density }.padding(PAD.dp)) { Names(false) }
        }
        Column(Modifier.fillMaxWidth().height((if (few) natural else openH + (tallH - openH) * fold).dp).clip(RoundedCornerShape(46.dp)).background(c.sheet).pointerInput(Unit) { detectTapGestures { } }) {
            Box(Modifier.fillMaxWidth().height(if (rows.isNotEmpty()) HEAD.dp else 12.dp).then(pull(false))) {
                if (canPull) Spacer(Modifier.align(Alignment.TopCenter).padding(top = 9.dp).size(38.dp, 5.dp).background(c.text.copy(alpha = 0.24f), CircleShape))
                if (rows.isNotEmpty()) Words(say("${rows.size} bình luận", if (rows.size == 1) "1 comment" else "${rows.size} comments"), 16.sp, Modifier.align(Alignment.BottomStart).padding(horizontal = 18.dp), weight = FontWeight.SemiBold)
            }
            Box(Modifier.fillMaxWidth().weight(1f).then(if (!isUp && !few) pull(false) else Modifier)) {
                when {
                    failed -> Column(Modifier.align(Alignment.Center).tap(null) { turn++ }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Words(say("Không tải được. Kiểm tra mạng rồi thử lại", "Couldn't load this. Check your connection and try again"), 14.sp, Modifier.padding(horizontal = 18.dp), color = c.soft, lines = 2)
                    }
                    waiting -> Waiting(26.dp, c.soft, Modifier.align(Alignment.Center))
                    rows.isEmpty() -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Words(say("Chưa có bình luận", "No comments yet"), 16.sp, weight = FontWeight.SemiBold)
                        Words(say("Bài này gợi bạn nhớ tới điều gì?", "What does this song remind you of?"), 14.sp, color = c.soft)
                    }
                    else -> Box(Modifier.fillMaxSize().nestedScroll(back).verticalScroll(rememberScrollState(), enabled = typing || isUp)) {
                        Column(Modifier.fillMaxWidth().onSizeChanged { listH = it.height / density.density }.padding(start = 18.dp, end = 18.dp, bottom = 8.dp)) {
                            for ((m, deep) in rows) key(m.id) { Said(m, deep, { Posts.likeComment(from, m) { t -> context.toast(t) } }) { to = m; if (mayAct()) runCatching { focus.requestFocus() } } }
                        }
                    }
                }
                if (rows.isNotEmpty() && !few) Spacer(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(30.dp).background(Brush.verticalGradient(listOf(c.sheet.copy(alpha = 0f), c.sheet))))
            }
            Column(Modifier.fillMaxWidth().onSizeChanged { barH = it.height / density.density }.padding(start = PAD.dp, end = PAD.dp, top = 6.dp, bottom = PAD.dp)) {
                to?.let { m ->
                    Row(Modifier.padding(bottom = 6.dp).tap(say("Bỏ trả lời", "Stop replying")) { to = null }.background(c.fill, RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 5.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                        Words(say("Trả lời ${m.author.name}", "Replying to ${m.author.name}"), 12.sp, color = c.soft, weight = FontWeight.SemiBold)
                        Icon(Glyphs.close, 13.dp, c.soft)
                    }
                }
                Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).background(c.fill, RoundedCornerShape(23.dp)).padding(start = 14.dp, end = 8.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                    BasicTextField(
                        text, { text = it.take(500) }, Modifier.weight(1f).padding(vertical = 8.dp).focusRequester(focus), textStyle = TextStyle(color = c.text, fontSize = 14.sp).face(LocalColors.current), maxLines = 4, cursorBrush = SolidColor(c.accent),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send), keyboardActions = KeyboardActions(onSend = { send() }),
                    ) { inner -> Box(contentAlignment = Alignment.CenterStart) { if (text.isEmpty()) Words(say("Viết bình luận…", "Add a comment…"), 14.sp, color = c.soft); inner() } }
                    if (text.isNotBlank()) Box(Modifier.size(30.dp).tap(say("Gửi", "Send")) { send() }.background(c.accent, CircleShape), Alignment.Center) { if (sending) Waiting(16.dp, c.onAccent) else Icon(Glyphs.arrow, 16.dp, c.onAccent, Modifier.graphicsLayer { rotationZ = 180f }) }
                }
            }
        }
    }
}

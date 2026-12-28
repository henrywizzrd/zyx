package com.henrywizzrd.zyx.android.ui

import androidx.compose.ui.graphics.Color
import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.log.Stutter
import com.henrywizzrd.zyx.android.play.Now
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.roundToInt

/** How far the player is open: 0 the mini player, 1 the whole screen. Read while drawing only. */
object Sheet {
    val p = Animatable(0f).apply { updateBounds(0f, 1f) }
    var up by mutableStateOf(false)
        private set
    var from: Spot? = null
    /** A finger holds the player. */
    internal var pulled by mutableStateOf(false)
    internal var pill = Rect.Zero
    internal var art = Rect.Zero
    /** Where the open player shows the cover, and its corner; each look sets its own. */
    internal var landing: () -> Pair<Rect, Float> = { Rect.Zero to 0f }

    suspend fun open() {
        measure()
        up = true
        p.animateTo(1f, spring(0.9f, 260f))
    }

    suspend fun close(speed: Float = 0f) {
        measure()
        up = false
        p.animateTo(0f, spring(1f, 300f), speed)
    }

    /** The mini player may have moved while the player was open. */
    internal fun measure() {
        bounds(from?.pill)?.let { pill = it }
        bounds(from?.art)?.let { art = it }
    }

    private fun bounds(at: LayoutCoordinates?): Rect? = at?.takeIf { it.isAttached }?.boundsInRoot()?.takeIf { it.width > 1f }
}

private class Window(val box: Rect, val r: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = Outline.Rounded(RoundRect(box, CornerRadius(r)))
}

/**
 * The player grows out of the mini player and sinks back into it. The player is laid out once at full size; opening and
 * closing only move, scale and clip its layer, and one picture, the cover, flies on its own.
 */
@Composable
fun PlayerSheet() {
    BarLetters()
    if (Now.song == null) return
    val scope = rememberCoroutineScope()
    val shown by remember { derivedStateOf { Sheet.p.value > 0f } }
    val edge = remember { Path() }
    // a move that was cut short (a page opened meanwhile, its caller gone) must not leave the player half way over the dock
    LaunchedEffect(Unit) {
        snapshotFlow { Triple(Sheet.up, Sheet.p.isRunning, Sheet.p.value) }.collectLatest { (up, runs, at) ->
            if (runs || Sheet.pulled || at == (if (up) 1f else 0f)) return@collectLatest
            delay(250)
            AppLog.add("ui", "player stood still at ${(at * 100).toInt()}%, finished · ui/Sheet.kt PlayerSheet()")
            scope.launch { if (up) Sheet.open() else Sheet.close() }
        }
    }
    BackHandler(Sheet.up) { scope.launch { Sheet.close() } }
    LaunchedEffect(Sheet.up) { if (!Sheet.up) PlayerPick.open = false }
    LaunchedEffect(Sheet.up, shown) { Stutter.place = if (Sheet.up) "player" else if (shown) "player closing" else OpenPage.name }

    val c0 = LocalColors.current
    val dark = c0.dark
    val look = Kept.look
    val minimal = look == "minimal"
    val page = plain(dark).page

    Box(
        Modifier
            .fillMaxSize()
            .layout { content, limits ->
                val placed = content.measure(limits)
                // closed: measured and ready, but neither drawn nor touchable
                layout(placed.width, placed.height) { if (shown) placed.place(0, 0) }
            }
            .graphicsLayer {
                val v = Sheet.p.value
                clip = v < 1f
                val full = Rect(0f, 0f, size.width, size.height)
                shape = Window(lerp(Sheet.pill, full, v), Sheet.pill.height / 2 * (1f - v) + 28.dp.toPx() * v * (1f - v))
            }
            .drawBehind { drawRect(if (minimal) page else if (look == "paper") inkOf(Kept.wear.scene).land[4] else if (look == "code") Color(0xFF050507) else Now.tone, alpha = (Sheet.p.value / 0.08f).coerceAtMost(1f)) }
            .pointerInput(Unit) {
                val speed = VelocityTracker()
                var pulled = 0f
                fun end() {
                    Sheet.pulled = false
                    val v = speed.calculateVelocity().y
                    val shut = v > 700.dp.toPx() || (v > -200.dp.toPx() && Sheet.p.value < 0.74f)
                    scope.launch { if (shut) Sheet.close(-v / size.height) else Sheet.open() }
                }
                detectVerticalDragGestures(
                    onDragStart = { speed.resetTracking(); pulled = 0f; Sheet.pulled = true; Sheet.measure() },
                    onDragEnd = { end() },
                    onDragCancel = { end() },
                ) { change, dy ->
                    speed.addPointerInputChange(change)
                    pulled = (pulled + dy).coerceAtLeast(0f)
                    change.consume()
                    val to = 1f - pulled / size.height
                    scope.launch { Sheet.p.snapTo(to) }
                }
            }
    ) {
        Box(Modifier.fillMaxSize().graphicsLayer {
            val v = Sheet.p.value
            val box = lerp(Sheet.pill, Rect(0f, 0f, size.width, size.height), v)
            transformOrigin = TransformOrigin(0f, 0f)
            scaleX = box.width / size.width
            scaleY = scaleX
            translationX = box.left
            translationY = box.top
            alpha = ((v - 0.1f) / 0.35f).coerceIn(0f, 1f)
        }) { Box(Modifier.fillMaxSize().holdToPick(Sheet.up)) { if (PlayerPick.open) PlayerPicker() else PlayerOf(Kept.look) } }

        Spacer(Modifier.fillMaxSize().drawBehind {
            val v = Sheet.p.value
            val cover = Now.cover
            if (cover == null || v <= 0f || v >= 1f) return@drawBehind
            val (to, round) = Sheet.landing()
            val at = lerp(Sheet.art, to, v)
            edge.rewind()
            edge.addRoundRect(RoundRect(at, CornerRadius(10.dp.toPx() * (1f - v) + round * v)))
            clipPath(edge) { drawCover(cover, at, 1f - ((v - 0.72f) / 0.28f).coerceIn(0f, 1f), if (minimal) grey(v) else null) }
        })
    }
}

/** Dark or light letters for the phone's own bars; also while nothing plays. */
@Composable
private fun BarLetters() {
    // the clock and battery of the phone: white over the player, as the theme says elsewhere
    val view = LocalView.current
    val c0 = LocalColors.current
    val dark = c0.dark
    val look = Kept.look
    val minimal = look == "minimal"
    // Paper: the clock lies on the cream frame of a picture, until the dark sheets come up under it
    val night = !Sheet.up && Pages.stack.lastOrNull()?.kind == "collection" // always a dark room
    val light = !night && LyricTool.at?.dark != true && if (Sheet.up) !PlayerPick.open && lightPlayer(look, dark) else !dark || BarInk.dark
    val low = !night && LyricTool.at?.dark != true && !dark && (!Sheet.up || minimal || look == "classic" && (c0.dot || c0.material))
    LaunchedEffect(light, low) {
        (view.context as? Activity)?.window?.let { WindowCompat.getInsetsController(it, view) }?.apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = low
        }
    }
}

/** Fills [to] with the middle of the picture. */
fun DrawScope.drawCover(image: ImageBitmap, to: Rect, alpha: Float = 1f, tint: ColorFilter? = null) {
    if (to.width < 1f || to.height < 1f) return
    val k = min(image.width / to.width, image.height / to.height)
    val w = (to.width * k).roundToInt().coerceIn(1, image.width)
    val h = (to.height * k).roundToInt().coerceIn(1, image.height)
    drawImage(
        image,
        IntOffset((image.width - w) / 2, (image.height - h) / 2), IntSize(w, h),
        IntOffset(to.left.roundToInt(), to.top.roundToInt()), IntSize(to.width.roundToInt(), to.height.roundToInt()),
        alpha = alpha, colorFilter = tint, filterQuality = FilterQuality.Medium,
    )
}

package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** One card of the deck. [rank]: "#9" before the name. */
class Face(val key: String, val title: String, val sub: String, val thumb: String?, val rank: Int? = null, val round: Boolean = false, val live: () -> Boolean = { false })

private const val STEP = 296f // a card and the gap beside it

/**
 * Covers side by side over the dimmed page (ZYX Lab, src/components/kit/CardDeck.tsx). Three or more go round without an end
 * unless [ends]; a tap on the card in front picks it, on one beside it brings that to the front, anywhere else closes.
 */
fun openDeck(title: String, meta: String, hint: String, faces: List<Face>, ends: Boolean = false, stays: Boolean = true, foot: (@Composable (() -> Unit) -> Unit)? = null, onPick: (Int) -> Unit) = Popup.panels { close ->
    val scope = rememberCoroutineScope()
    val pos = remember { Animatable(0f) }
    val n = faces.size
    val loop = !ends && n >= 3
    val front by remember { derivedStateOf { pos.value.roundToInt() } }
    fun go(to: Int, speed: Float = 0f) { scope.launch { pos.animateTo((if (loop) to else to.coerceIn(0, n - 1)).toFloat(), spring(0.85f, 380f), speed) } }
    Column(
        Modifier.fillMaxSize().background(Color(0x9908080C)).pointerInput(Unit) { detectTapGestures { close() } }.pointerInput(n) {
            val speed = VelocityTracker()
            var from = 0
            fun end() {
                val v = -speed.calculateVelocity().x / (STEP * density)
                go((pos.value + v * 0.12f).roundToInt().coerceIn(from - 3, from + 3), v)
            }
            detectHorizontalDragGestures(onDragStart = { speed.resetTracking(); from = pos.value.roundToInt() }, onDragEnd = { end() }, onDragCancel = { end() }) { change, dx ->
                speed.addPointerInputChange(change)
                change.consume()
                val by = -dx / (STEP * density)
                val past = !loop && (pos.value + by < 0f || pos.value + by > n - 1)
                scope.launch { pos.snapTo(pos.value + if (past) by * 0.3f else by) }
            }
        },
        Arrangement.Center, Alignment.CenterHorizontally,
    ) {
        Words(title, 17.sp, color = Color.White, weight = FontWeight.Bold)
        Words(meta, 12.5.sp, Modifier.padding(top = 4.dp), color = Color(0x99FFFFFF))
        Box(Modifier.padding(top = 24.dp).fillMaxWidth().height(400.dp), Alignment.BottomCenter) {
            val side = if (loop) min(2, (n - 1) / 2) else 2
            for (s in front - side..front + side) {
                if (!loop && s !in 0 until n) continue
                val at = s.mod(n)
                key(s) {
                    Card(faces[at], Modifier.zIndex(10f - abs(s - front)).graphicsLayer {
                        val k = s - pos.value
                        val a = abs(k)
                        alpha = if (a <= 1) 1 - a * 0.35f else (0.65f - (a - 1) * 0.65f).coerceAtLeast(0f)
                        translationX = k * STEP * density
                        scaleX = 1 - min(a, 1f) * 0.08f
                        scaleY = scaleX
                    }) { if (s == front) { onPick(at); if (!stays) close() } else go(s) }
                }
            }
        }
        if (n in 2..12) Row(Modifier.padding(top = 20.dp), Arrangement.spacedBy(6.dp)) {
            for (i in 0 until n) Spacer(Modifier.size(if (i == front.mod(n)) 16.dp else 6.dp, 6.dp).background(Color.White.copy(alpha = if (i == front.mod(n)) 0.9f else 0.3f), CircleShape))
        } else if (n > 12) Words("${front.mod(n) + 1} / $n", 12.sp, Modifier.padding(top = 18.dp), color = Color(0x8CFFFFFF))
        Words(hint, 12.sp, Modifier.padding(top = 10.dp), color = Color(0x8CFFFFFF))
        foot?.invoke { close() }
    }
}

@Composable
private fun Card(f: Face, modifier: Modifier, onTap: () -> Unit) {
    val round = RoundedCornerShape(36.dp)
    val live = f.live()
    Column(modifier.width(280.dp).tap(f.title, 0.97f, onClick = onTap).background(Color(0xE62A2A30), round).border(1.dp, Color(0x4DFFFFFF), round).padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 18.dp)) {
        Cover(f.thumb, 248.dp, if (f.round) 124.dp else 22.dp, sharp = true)
        Row(Modifier.padding(top = 14.dp), Arrangement.spacedBy(8.dp)) {
            if (f.rank != null) Words("#${f.rank}", 19.sp, color = Color(0x8CFFFFFF), weight = FontWeight.Medium)
            Words(f.title, 19.sp, color = Color.White, weight = FontWeight.Bold)
        }
        Words(if (live) say("Đang phát", "Now playing") else f.sub, 14.sp, Modifier.padding(top = 2.dp), color = if (live) Color(0xFF7CE0A3) else Color(0x99FFFFFF), weight = if (live) FontWeight.SemiBold else FontWeight.Normal, align = TextAlign.Start)
    }
}

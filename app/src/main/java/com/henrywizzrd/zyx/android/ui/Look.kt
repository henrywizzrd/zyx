package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import java.util.Locale

/** The Default style of ZYX Lab (src/theme/skin.ts haze()). */
@Immutable
class Colors(val dark: Boolean, val page: Color, val card: Color, val sunk: Color, val text: Color, val soft: Color, val accent: Color, val line: Color, val wait: Color, val float: Color, val chosen: Color)

/** What is written on the accent colour. */
val Colors.onAccent: Color get() = if (dark) Color.Black else Color.White

val Dark = Colors(true, Color(0xFF0C0D0F), Color(0xFF1A1B1F), Color(0xFF222328), Color(0xFFF4F4F6), Color(0xFFA3A4AB), Color(0xFF1DB954), Color(0xFF2B2C32), Color(0x14FFFFFF), Color(0xF51E1F23), Color(0x24FFFFFF))
val Light = Colors(false, Color(0xFFF4F4F6), Color(0xFFFFFFFF), Color(0xFFE6E7EB), Color(0xFF141518), Color(0xFF62646B), Color(0xFF12833A), Color(0xFFDFE0E5), Color(0x14141518), Color(0xF5F8F8FA), Color(0x1A141518))
val LocalColors = staticCompositionLocalOf { Dark }

/** As chosen in Settings; until then Vietnamese on a Vietnamese phone, English on any other. */
fun say(vi: String, en: String): String = if (Kept.tongue.ifEmpty { Locale.getDefault().language } == "vi") vi else en

fun countryName(code: String): String = Locale.Builder().setRegion(code).build().getDisplayCountry(if (Kept.tongue.isEmpty()) Locale.getDefault() else Locale.forLanguageTag(Kept.tongue))

@Composable
fun Words(text: String, size: TextUnit, modifier: Modifier = Modifier, color: Color = LocalColors.current.text, weight: FontWeight = FontWeight.Normal, lines: Int = 1, align: TextAlign = TextAlign.Unspecified) {
    val style = remember(size, color, weight, align) { TextStyle(textAlign = align, color = color, fontSize = size, fontWeight = weight, lineHeight = if (size.value > 0) (size.value * 1.3f).sp else TextUnit.Unspecified) }
    BasicText(text, modifier, style, maxLines = lines, overflow = TextOverflow.Ellipsis)
}

/** A button: gives way a little under the finger. Only the layer changes, nothing is laid out again. */
fun Modifier.tap(label: String?, shrink: Float = 0.92f, enabled: Boolean = true, onHold: (() -> Unit)? = null, onClick: () -> Unit): Modifier = composed {
    val touch = remember { MutableInteractionSource() }
    val down = touch.collectIsPressedAsState()
    val size = animateFloatAsState(if (down.value) shrink else 1f, tween(if (down.value) 80 else 170), label = "tap")
    graphicsLayer {
        scaleX = size.value
        scaleY = size.value
    }
        .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier)
        .combinedClickable(interactionSource = touch, indication = null, enabled = enabled, role = Role.Button, onLongClick = onHold, onClick = onClick)
}

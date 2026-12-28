package com.henrywizzrd.zyx.android.ui

import androidx.compose.ui.graphics.lerp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.R
import java.util.Locale

/**
 * What a style of ZYX Lab gives the app (src/theme/skin.ts). [style]: "haze" (Default), "minimal", "dot", "material", "paper" ([scene] "sea" or "forest") or "code".
 * [page] the ground, [card] what lies on it, [sunk] fields, [float] the dock and the mini player, [chosen] the mark under the
 * chosen tab with [onChosen] for its icon and [chosenName] for its name, [knob] the chosen side of a switch, [tonal] a quiet
 * button, [tint] a surface that leads, [sheet] and [fill] a popup and its quiet button.
 */
@Immutable
class Colors(
    val style: String, val dark: Boolean, val page: Color, val card: Color, val sunk: Color, val text: Color, val soft: Color, val accent: Color, val onAccent: Color, val line: Color,
    val wait: Color, val float: Color, val chosen: Color, val sheet: Color, val fill: Color, val onChosen: Color = accent, val chosenName: Color = accent, val knob: Color = chosen,
    val tonal: Color = fill, val tint: Color = float, val round: Dp = 46.dp, val scene: String = "sea", val more: More = More(),
) {
    val danger: Color get() = if (paper) Color(0xFFFF9A86) else if (code) Color(0xFFFF6B6B) else if (dark) Color(0xFFFF7A74) else Color(0xFFC62F38)
    /** Words and signs in the accent: red in Dot, whose buttons are black. */
    val mark: Color get() = chosenName
    val minimal get() = style == "minimal"
    val dot get() = style == "dot"
    val material get() = style == "material"
    val paper get() = style == "paper"
    val code get() = style == "code"
    val pop get() = style == "pop"
    val toon get() = style == "toon"

    /** Something is drawn behind the pages. */
    val pictured get() = paper || code || pop || toon

    /** The colours of the picture, in Paper only. */
    val ink: Ink? get() = if (paper) inkOf(scene) else null

    /** The shape of a small round button or a pill: Code has square-ish blocks. */
    fun pill(square: Dp = 14.dp): Shape = if (code || pop) RoundedCornerShape(square) else CircleShape

    /** Minimal takes the colour out of every picture. */
    val picture: ColorFilter? get() = if (minimal) GREY else null

    /** A picture's or a person's own colour, as the grey of the same lightness in Minimal. */
    fun mono(c: Color): Color = if (!minimal) c else (c.red * 0.299f + c.green * 0.587f + c.blue * 0.114f).let { Color(it, it, it) }
}

private val GREY = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })

private fun haze(dark: Boolean, a: Accent) =
    if (dark) Colors("haze", true, Color(0xFF0C0D0F), Color(0xFF1A1B1F), Color(0xFF222328), Color(0xFFF4F4F6), Color(0xFFA3A4AB), a.dark, a.onDark, Color(0xFF2B2C32), Color(0x14FFFFFF), Color(0xFF1E1F23), Color(0x24FFFFFF), Color(0xFF1B1C20), Color(0xFF2C2D33))
    else Colors("haze", false, Color(0xFFF4F4F6), Color.White, Color(0xFFE6E7EB), Color(0xFF141518), Color(0xFF62646B), a.light, a.onLight, Color(0xFFDFE0E5), Color(0x14141518), Color(0xFFF8F8FA), Color(0x1A141518), Color.White, Color(0xFFEFEFF2))

private val MINIMAL = listOf(
    Colors("minimal", false, Color.White, Color(0xFFEFEFEF), Color(0xFFEDEDED), Color(0xFF111111), Color(0xFF6B6B6B), Color(0xFF111111), Color.White, Color(0xFFDEDEDE), Color(0x12111111), Color(0xFFE6E6E6), Color(0xFFCDCDCD), Color.White, Color(0xFFE6E6E6), knob = Color(0xFFD2D2D2), tonal = Color(0xFFD2D2D2)),
    Colors("minimal", true, Color.Black, Color(0xFF1C1C1C), Color(0xFF1C1C1C), Color.White, Color(0xFFA6A6A6), Color.White, Color(0xFF111111), Color(0xFF333333), Color(0x17FFFFFF), Color(0xFF232323), Color(0xFF3E3E3E), Color(0xFF1A1A1A), Color(0xFF303030), knob = Color(0xFF3A3A3A), tonal = Color(0xFF3A3A3A)),
)
private val DOT = listOf(
    Colors("dot", false, Color(0xFFECECEA), Color(0xFFFBFBFA), Color(0xFFDFDFDC), Color(0xFF0E0E0E), Color(0xFF6F6F6A), Color(0xFF0E0E0E), Color(0xFFF4F4F2), Color(0xFFD4D4D0), Color(0x140E0E0E), Color(0xFFFBFBFA), Color(0xFFDFDFDC), Color(0xFFFBFBFA), Color(0xFFDFDFDC), Color(0xFF0E0E0E), Color(0xFFD42E24), Color(0xFFFBFBFA), Color(0xFFFBFBFA), round = 40.dp),
    Colors("dot", true, Color(0xFF0A0A0A), Color(0xFF1A1A1A), Color(0xFF030303), Color(0xFFF2F2EE), Color(0xFF8C8C87), Color(0xFFF2F2EE), Color(0xFF0A0A0A), Color(0xFF262626), Color(0x14F2F2EE), Color(0xFF1C1C1C), Color(0xFF030303), Color(0xFF1C1C1C), Color(0xFF2B2B2B), Color(0xFFF2F2EE), Color(0xFFFF453A), Color(0xFF242424), Color(0xFF1A1A1A), round = 40.dp),
)

private fun material(dark: Boolean, a: Accent) = { i: Int -> a.tone(dark, i) }.let { t ->
    Colors("material", dark, t(0), t(1), t(2), t(4), t(5), t(6), t(7), t(8), if (dark) Color(0x14FFFFFF) else Color(0x14000000), t(3), t(6), t(3), t(9), t(7), t(6), t(9), t(9), t(10), 34.dp)
}

/** Code: a dark Linux desktop. */
object Mint {
    val mint = Color(0xFF82DCCC)
    val green = Color(0xFF00AA84)
    val sky = Color(0xFF01CCFF)
    val win = Color(0xFF111826)
    val edge = Color(0xFF2B3C5C)
    val block = Color(0xFF182545)
    val blockEdge = Color(0xFF2F4265)
    val field = Color(0xFF0F1728)
    val on = Color(0xFF04463F)
    val onInk = Color(0xFFD9FFF6)
    val ink = Color(0xFF06231F)
    val dim = Color(0xFF9DB0CC)
    val text = Color(0xFFF1F7FA)
}

private val CODE = Colors(
    "code", true, Color(0xFF0B1624), Mint.win, Mint.field, Mint.text, Mint.dim, Mint.mint, Mint.ink, Mint.edge, Color(0x299DB0CC), Mint.win, Mint.on, Mint.win, Mint.block, Mint.mint, Mint.mint, Mint.on, Mint.block, Mint.win, 22.dp,
)

private fun paper(scene: String) = inkOf(scene).let { P ->
    Colors("paper", true, P.land[4], P.tones[0], P.field, P.light, P.dim, P.sung, P.past, P.land[0], Color(0x24FFFAF0), P.dock, Color(0x45000000), P.land[2], P.land[0], P.glow, P.glow, P.deep[1], P.land[0], P.tones[0], 30.dp, scene)
}

/** A popup over the player, which is always dark: the style's own dark sheet, with the colours the light theme has. */
fun Colors.night(): Colors {
    if (dark) return this
    val base = haze(true, accentOf(Kept.accent))
    val ink = Color(0xFFF4F4F4)
    return when (style) {
        "haze" -> base
        "material" -> accentOf(Kept.seed).tone(true, 1).let { Colors("material", true, base.page, it, base.sunk, base.text, base.soft, accent, onAccent, base.line, base.wait, it, base.chosen, it, Color(0xFF34343A), round = 34.dp) }
        else -> (if (minimal) Color(0xFF1C1C1C) else Color(0xFF161616)).let { Colors(style, true, Color.Black, it, Color(0xFF2A2A2A), base.text, base.soft, ink, Color(0xFF111111), Color(0xFF333333), base.wait, it, Color(0xFF3A3A3A), it, Color(0xFF2E2E2E), round = round) }
    }
}

val LocalColors = staticCompositionLocalOf { haze(true, ACCENTS[0]) }

/** Everything the theme page lets one pick. The page changes a copy, the button puts it on in one go. */
@Immutable
data class Wear(val style: String = "haze", val shade: String = "", val minimalDark: Boolean = false, val dotDark: Boolean = false, val materialDark: Boolean = false, val accent: String = "green", val seed: String = "green", val scene: String = "sea",
    val popTheme: String = "paper", val popLine: String = "bold", val popLift: String = "short", val popTinted: Boolean = false, val popGround: String = "plain", val popFollows: Boolean = false,
    val toonDark: Boolean = false, val toonAccent: String = "purple", val toonGround: String = "plain", val toonBand: Int = 2,
) {
    fun isDark(phone: Boolean) = when (style) {
        "pop" -> if (popFollows) phone else popTheme == "night" || popTheme == "grape"
        "toon" -> toonDark
        "paper", "code" -> true
        "minimal" -> minimalDark
        "dot" -> dotDark
        "material" -> materialDark
        else -> if (shade.isEmpty()) phone else shade == "dark"
    }

    fun colors(phone: Boolean): Colors = isDark(phone).let { dark ->
        when (style) {
            "minimal" -> MINIMAL[if (dark) 1 else 0]
            "dot" -> DOT[if (dark) 1 else 0]
            "material" -> material(dark, accentOf(seed))
            "paper" -> paper(scene)
            "code" -> CODE
            "pop" -> popColors(if (popFollows) (if (phone) "night" else "paper") else popTheme, popLine, popLift, popTinted, popGround)
            "toon" -> toonColors(dark, toonAccent, toonGround, toonBand)
            else -> haze(dark, accentOf(accent))
        }
    }

    companion object {
        val STYLES = listOf("haze", "paper", "code", "pop", "toon", "minimal", "dot", "material")

        /** Styles that come with a player of their own. */
        val OWN = setOf("minimal", "paper", "code")
        fun name(style: String) = when (style) {
            "minimal" -> say("Tối giản", "Minimal")
            "dot" -> "Dot"
            "material" -> "Material"
            "paper" -> say("Giấy", "Paper")
            "code" -> "Code"
            "pop" -> "Pop"
            "toon" -> say("Hoạt hình", "Cartoon")
            else -> say("Mặc định", "Default")
        }
    }
}

/** "Default, dark": the style in use, for the tiles that lead to the theme page. */
fun Colors.called(): String = Wear.name(style) + if (paper) (if (scene == "sea") say(", biển", ", sea") else say(", rừng", ", forest")) else if (code) "" else if (dark) say(", tối", ", dark") else say(", sáng", ", light")

// ---- surfaces

/** A plain card. Dot raises it: a light upper edge and a soft shadow. Paper pastes one, [tone] says which of its papers; Code opens a window. */
fun Modifier.raised(c: Colors, shape: Shape, color: Color = c.card, tone: Int = 0): Modifier = when {
    c.paper -> card(c, shape, color, tone)
    c.code -> background(color, shape).border(1.dp, if (color == c.card) Mint.edge else Mint.blockEdge, shape)
    c.pop -> hard(c, shape).background(color, shape).border(c.more.line.dp, c.text, shape)
    c.toon -> dropShadow(shape, Shadow(0.dp, c.more.lip, offset = DpOffset(0.dp, 6.dp))).background(color, shape).then(if (color == c.card && shape !== CircleShape) Modifier.snow(c) else Modifier)
    !c.dot -> background(color, shape)
    c.dark -> dropShadow(shape, Shadow(16.dp, Color.Black.copy(alpha = 0.7f), offset = DpOffset(0.dp, 8.dp))).background(color, shape).border(1.dp, EDGE_DARK, shape)
    else -> dropShadow(shape, Shadow(16.dp, Color.Black.copy(alpha = 0.09f), offset = DpOffset(0.dp, 8.dp))).dropShadow(shape, Shadow(2.dp, Color.Black.copy(alpha = 0.07f), offset = DpOffset(0.dp, 1.dp))).background(color, shape).border(1.dp, EDGE_LIGHT, shape)
}

/** Pop: a hard shadow of one colour. */
private fun Modifier.hard(c: Colors, shape: Shape): Modifier = if (c.more.lift == 0f) this else dropShadow(shape, Shadow(0.dp, c.more.shadow, offset = DpOffset(c.more.lift.dp, c.more.lift.dp)))

/** One coloured paper with two more waves of itself pasted on: a picture without a colour of its own over the card's (ZYX Lab, src/components/paper/Card.tsx). */
private fun Modifier.card(c: Colors, shape: Shape, color: Color, tone: Int): Modifier {
    val own = color == c.card && shape !== CircleShape
    val back = if (own) inkOf(c.scene).tones[tone.mod(4)] else color
    return dropShadow(shape, Shadow(9.dp, Color.Black.copy(alpha = 0.36f), offset = DpOffset(0.dp, 5.dp))).dropShadow(shape, Shadow(1.dp, Color.Black.copy(alpha = 0.4f), offset = DpOffset(0.dp, 1.dp)))
        .background(back, shape).then(
            if (!own) Modifier else Modifier.drawWithCache {
                val edge = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
                onDrawBehind {
                    val picture = Pics.now(R.drawable.paper_card) ?: return@onDrawBehind
                    clipPath(edge) { scale(if (tone.mod(2) == 1) -1f else 1f, 1f) { drawImage(picture, dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())) } }
                }
            },
        ).border(1.dp, Color(0x66FFFAF0), shape)
}

/** A field or a track. Dot and Paper press it into the page. */
fun Modifier.pressed(c: Colors, shape: Shape, color: Color = c.sunk): Modifier = background(color, shape).then(
    when {
        c.dot -> Modifier.innerShadow(shape, Shadow(if (c.dark) 6.dp else 5.dp, Color.Black.copy(alpha = if (c.dark) 1f else 0.14f), offset = DpOffset(0.dp, 2.dp)))
            .innerShadow(shape, Shadow(0.dp, Color.White.copy(alpha = if (c.dark) 0.07f else 0.9f), offset = DpOffset(0.dp, (-1).dp)))
        c.paper -> Modifier.innerShadow(shape, Shadow(7.dp, Color.Black.copy(alpha = 0.45f), offset = DpOffset(0.dp, 3.dp)))
        c.code && color == c.sunk -> Modifier.border(1.dp, Mint.blockEdge, shape)
        c.pop -> Modifier.border(minOf(c.more.line, 2.5f).dp, c.text, shape)
        c.toon && color == c.sunk -> Modifier.innerShadow(shape, Shadow(0.dp, if (c.dark) Color(0x40000000) else Color(0x143C4664), offset = DpOffset(0.dp, 3.dp)))
        else -> Modifier
    },
)

/** A card that holds things in a page. Dot presses it into the page, every other style raises it (ZYX Lab, dotSunk() in src/components/kit/pill.ts). */
fun Modifier.tile(c: Colors, shape: Shape, color: Color = c.card, tone: Int = 0): Modifier = if (c.dot) pressed(c, shape) else raised(c, shape, color, tone)

/** Room around the cover in a tray. */
val TRAY = 8.dp

/** Dot: a cover and the words under it lie together in one tray pressed into the page (ZYX Lab, coverTray() in src/components/kit/pill.ts). Nothing in the other styles. */
fun Modifier.tray(c: Colors, round: Dp): Modifier = if (c.dot) pressed(c, RoundedCornerShape(round + TRAY)).padding(start = TRAY, end = TRAY, top = TRAY, bottom = TRAY + 3.dp) else this

/** Dot: the edge of a picture that is itself pressed into the page. Lies over the picture (ZYX Lab, coverWell()). */
@Composable
fun BoxScope.Well(round: Dp) {
    val c = LocalColors.current
    if (!c.dot) return
    val shape = RoundedCornerShape(round)
    Spacer(Modifier.matchParentSize().innerShadow(shape, Shadow(if (c.dark) 8.dp else 7.dp, Color.Black.copy(alpha = if (c.dark) 0.85f else 0.38f), offset = DpOffset(0.dp, 3.dp))).innerShadow(shape, Shadow(0.dp, Color.White.copy(alpha = if (c.dark) 0.1f else 0.6f), offset = DpOffset(0.dp, (-1).dp))))
}

/** What floats over the page: the dock, the mini player, the search button. */
fun Modifier.floating(c: Colors, shape: Shape, color: Color = c.float): Modifier = when {
    c.minimal -> background(color, shape)
    c.dot -> raised(c, shape, color)
    c.pop -> raised(c, shape, color)
    c.toon -> dropShadow(shape, Shadow(0.dp, if (color == c.accent) lerp(color, Color.Black, 0.2f) else c.more.lip, offset = DpOffset(0.dp, 6.dp))).background(color, shape)
    c.paper -> dropShadow(shape, Shadow(18.dp, Color.Black.copy(alpha = 0.45f), offset = DpOffset(0.dp, 9.dp))).dropShadow(shape, Shadow(2.dp, Color.Black.copy(alpha = 0.27f), offset = DpOffset(0.dp, 2.dp))).background(color, shape).border(1.dp, EDGE_PAPER, shape)
    c.code -> dropShadow(shape, Shadow(22.dp, Color(0x8C030810), offset = DpOffset(0.dp, 10.dp))).background(color, shape).border(1.dp, if (color == c.float) Color(0xFF344B72) else color, shape)
    else -> shadow(if (c.material) 6.dp else 10.dp, shape, clip = false, ambientColor = Color.Black.copy(alpha = 0.35f), spotColor = Color.Black.copy(alpha = 0.35f)).background(color, shape)
}

private val EDGE_PAPER = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.2f), Color.Transparent), endY = 30f)
private val EDGE_DARK = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent), endY = 60f)
private val EDGE_LIGHT = Brush.verticalGradient(listOf(Color.White, Color.White.copy(alpha = 0f)), endY = 60f)

// ---- the typeface of a style (ZYX Lab: src/components/T.tsx)
private val DOTS = FontFamily(Font(R.font.zyxdot_regular, FontWeight.Normal), Font(R.font.zyxdot_bold, FontWeight.Bold))
private val SANS = FontFamily(Font(R.font.zyxmat_regular, FontWeight.Normal), Font(R.font.zyxmat_medium, FontWeight.Medium))
private val LIN = FontFamily(Font(R.font.zyxlin_regular, FontWeight.Normal), Font(R.font.zyxlin_bold, FontWeight.Bold))
/** The code letters, for paths and numbers of the Code style. */
val MONO = FontFamily(Font(R.font.zyxcode))
/** The round letters of the Paper player's words. */
val ROUND = FontFamily(Font(R.font.zyxpaper))
private val TOON = FontFamily(Font(R.font.zyxtoon_bold, FontWeight.Normal), Font(R.font.zyxtoon_black, FontWeight.Bold))
private const val DOT_SCALE = 1.18f // the dot letters are drawn small and narrow for their size

fun TextStyle.face(c: Colors, text: String? = null): TextStyle {
    val w = (fontWeight ?: FontWeight.Normal).weight
    // a lone sign: the styles' faces do not have it
    if (text != null && c.style != "haze" && c.style != "paper" && c.style != "pop" && text.none { it.isLetterOrDigit() }) return this
    return when (c.style) {
        "minimal" -> if (w >= 700) copy(fontWeight = FontWeight.SemiBold) else this
        "dot" -> copy(fontFamily = DOTS, fontWeight = if (w >= 600) FontWeight.Bold else FontWeight.Normal, fontSize = fontSize * DOT_SCALE, letterSpacing = 0.2.sp)
        "code" -> copy(fontFamily = LIN, fontWeight = if (w >= 500) FontWeight.Bold else FontWeight.Normal)
        "toon" -> copy(fontFamily = TOON, fontWeight = if (w >= 600) FontWeight.Bold else FontWeight.Normal)
        "material" -> copy(fontFamily = SANS, fontWeight = if (w >= 600) FontWeight.Medium else FontWeight.Normal)
        else -> this
    }
}

/** As chosen in Settings; until then Vietnamese on a Vietnamese phone, English on any other. */
fun say(vi: String, en: String): String = if (Kept.tongue.ifEmpty { Locale.getDefault().language } == "vi") vi else en

fun countryName(code: String): String = Locale.Builder().setRegion(code).build().getDisplayCountry(if (Kept.tongue.isEmpty()) Locale.getDefault() else Locale.forLanguageTag(Kept.tongue))

@Composable
fun Words(text: String, size: TextUnit, modifier: Modifier = Modifier, color: Color = LocalColors.current.text, weight: FontWeight = FontWeight.Normal, lines: Int = 1, align: TextAlign = TextAlign.Unspecified) {
    val c = LocalColors.current
    val style = remember(size, color, weight, align, c.style, text) { TextStyle(textAlign = align, color = color, fontSize = size, fontWeight = weight, lineHeight = if (size.value > 0) (size.value * 1.3f).sp else TextUnit.Unspecified).face(c, text) }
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

/** Runs over the page's side padding on both sides. */
fun Modifier.wide(by: Dp): Modifier = layout { m, k ->
    val more = by.roundToPx()
    val p = m.measure(k.copy(minWidth = k.maxWidth + 2 * more, maxWidth = k.maxWidth + 2 * more))
    layout(k.maxWidth, p.height) { p.place(-more, 0) }
}

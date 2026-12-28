package com.henrywizzrd.zyx.android.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.media3.common.Player
import com.henrywizzrd.zyx.android.AppActivity
import com.henrywizzrd.zyx.android.R
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.play.Downloads
import com.henrywizzrd.zyx.android.play.Fx
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.songOf
import com.henrywizzrd.zyx.android.ui.Kept
import com.henrywizzrd.zyx.android.play.Streak
import com.henrywizzrd.zyx.android.ui.Wear
import com.henrywizzrd.zyx.android.ui.say
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * The two home screen widgets of ZYX Lab (src/widgets): what is playing, and the listening streak. Each takes the app's own
 * look or one of its styles, picked in Settings.
 */
object Widgets {
    val LOOKS = listOf("match", "haze", "pop", "minimal", "dot", "material", "toon", "code", "paper")
    fun nameOf(id: String) = when (id) { "match" -> say("Theo app", "Match app"); "haze" -> say("Mặc định", "Default"); "pop" -> "Pop"; "minimal" -> "Minimal"; "dot" -> "Dot"; "material" -> "Material"; "toon" -> "Cartoon"; "code" -> "Code"; else -> say("Giấy", "Paper") }

    private class Ink(val bg: Int, val edge: Int, val line: Float, val text: Int, val sub: Int, val key: Int, val onKey: Int, val on: Int, val off: Int, val art: Float, val grey: Boolean, val round: Int, val dot: Int)

    private fun inkOf(context: Context, id: String): Ink {
        val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        val w = Kept.wear
        val wear = if (id == "match") w else w.copy(style = id, dotDark = night, materialDark = night, minimalDark = night, toonDark = night, shade = "")
        val c = wear.colors(night)
        val bg = (if (c.minimal || c.paper) c.page else c.sheet).compositeOver(c.page).copy(alpha = 1f)
        fun flat(x: Color) = x.compositeOver(bg).toArgb()
        val pop = c.style == "pop"
        return Ink(
            bg.toArgb(), if (pop) flat(c.text) else if (c.code) 0xFF23907F.toInt() else bg.toArgb(), if (pop) 2.5f else if (c.code) 1.5f else 0f, flat(c.text), flat(c.soft), flat(c.accent), flat(c.onAccent), flat(c.accent), if (pop) 0xFFE4E2DA.toInt() else flat(c.line),
            if (c.minimal) 6f else if (c.dot) 12f else if (c.code) 9f else if (c.toon) 20f else 18f, c.minimal, if (c.code) R.drawable.round_12 else R.drawable.round_22, if (c.code) R.drawable.round_4 else R.drawable.round_7,
        )
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var drawing: Job? = null
    private var shownThumb: String? = null
    private var shownArt: Bitmap? = null

    private fun ids(context: Context, of: Class<*>): IntArray = runCatching { AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, of)) }.getOrDefault(IntArray(0))

    /** Something they show has changed. Draws nothing when no widget is on a home screen. */
    fun refresh(from: Context) {
        val context = from.applicationContext
        drawing?.cancel()
        drawing = scope.launch {
            delay(120) // a new song says so several times in a row
            runCatching { now(context); streak(context) }.onFailure { AppLog.add("error", "widget not drawn: ${it.message?.take(160)} · widget/Widgets.kt refresh()") }
        }
    }

    private fun dress(v: RemoteViews, context: Context, i: Ink) {
        val px = context.resources.displayMetrics.density
        v.setInt(R.id.edge, "setColorFilter", i.edge)
        v.setInt(R.id.back, "setColorFilter", i.bg)
        val line = (i.line * px).toInt()
        v.setViewPadding(R.id.inner, line, line, line, line)
    }

    private fun open(context: Context, path: String, code: Int): PendingIntent = PendingIntent.getActivity(
        context, code, Intent(context, AppActivity::class.java).setAction(Intent.ACTION_VIEW).setData(Uri.parse("zyx-android://$path")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun press(context: Context, act: String, code: Int): PendingIntent =
        PendingIntent.getBroadcast(context, code, Intent(context, NowWidget::class.java).setAction(act), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    private suspend fun now(context: Context) {
        val ids = ids(context, NowWidget::class.java)
        if (ids.isNotEmpty()) AppWidgetManager.getInstance(context).updateAppWidget(ids, nowViews(context, Kept.widgetNow))
    }

    internal suspend fun nowViews(context: Context, look: String): RemoteViews {
        val p = Fx.player
        val song: Song? = p?.currentMediaItem?.let(::songOf) ?: Library.lastQueue()?.let { q -> q.songs.getOrNull(q.index) }
        val playing = p != null && p.playWhenReady && p.playbackState != Player.STATE_IDLE && p.playbackState != Player.STATE_ENDED
        val i = inkOf(context, look)
        val v = RemoteViews(context.packageName, R.layout.widget_now)
        dress(v, context, i)
        v.setTextViewText(R.id.label, if (song == null) "ZYX" else if (playing) say("Đang phát", "Now playing") else say("Đang dừng", "Paused"))
        v.setTextViewText(R.id.title, song?.title ?: say("Chưa có bài nào", "Nothing playing"))
        v.setTextViewText(R.id.artist, song?.artist ?: say("Chạm để mở ZYX", "Tap to open ZYX"))
        v.setTextColor(R.id.label, i.sub); v.setTextColor(R.id.title, i.text); v.setTextColor(R.id.artist, i.sub)
        v.setViewVisibility(R.id.keys, if (song == null) View.GONE else View.VISIBLE)
        v.setImageViewResource(R.id.key, i.round)
        v.setInt(R.id.key, "setColorFilter", i.key)
        v.setImageViewResource(R.id.sign, if (playing) R.drawable.widget_pause else R.drawable.widget_play)
        v.setInt(R.id.sign, "setColorFilter", i.onKey)
        v.setInt(R.id.prev, "setColorFilter", i.text)
        v.setInt(R.id.next, "setColorFilter", i.text)
        v.setContentDescription(R.id.main, if (playing) say("Tạm dừng", "Pause") else say("Phát", "Play"))
        v.setContentDescription(R.id.prev, say("Bài trước", "Previous"))
        v.setContentDescription(R.id.next, say("Bài sau", "Next"))
        v.setOnClickPendingIntent(android.R.id.background, open(context, "open", 21))
        // while the player is alive it takes the press itself; when it is gone the press opens the app and plays
        val alive = p != null
        v.setOnClickPendingIntent(R.id.main, if (alive) press(context, TOGGLE, 22) else open(context, "play", 23))
        v.setOnClickPendingIntent(R.id.prev, if (alive) press(context, PREVIOUS, 24) else open(context, "play", 23))
        v.setOnClickPendingIntent(R.id.next, if (alive) press(context, NEXT, 25) else open(context, "play", 23))
        if (song?.thumb != shownThumb || shownArt == null) {
            shownArt = song?.thumb?.let { runCatching { Now.bitmap(context, Downloads.picture(it, 300), 300) }.getOrNull() }
            shownThumb = if (shownArt == null) null else song?.thumb
        }
        v.setImageViewBitmap(R.id.art, rounded(shownArt, i, context.resources.displayMetrics.density))
        return v
    }

    /** The cover, cut square with this look's corners. */
    private fun rounded(from: Bitmap?, i: Ink, px: Float): Bitmap {
        val s = (92 * px).toInt().coerceAtMost(368)
        val out = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val pen = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        if (from == null) pen.color = i.off else {
            val z = s / minOf(from.width, from.height).toFloat()
            pen.shader = BitmapShader(from, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply { setLocalMatrix(Matrix().apply { postScale(z, z); postTranslate((s - from.width * z) / 2, (s - from.height * z) / 2) }) }
            if (i.grey) pen.colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
        }
        val r = i.art / 92 * s
        Canvas(out).drawRoundRect(RectF(0f, 0f, s.toFloat(), s.toFloat()), r, r, pen)
        return out
    }

    private fun streak(context: Context) {
        val ids = ids(context, StreakWidget::class.java)
        if (ids.isNotEmpty()) AppWidgetManager.getInstance(context).updateAppWidget(ids, streakViews(context, Kept.widgetStreak))
    }

    internal fun streakViews(context: Context, look: String): RemoteViews {
        val days = Library.days + Kept.frozen
        val i = inkOf(context, look)
        val v = RemoteViews(context.packageName, R.layout.widget_streak)
        dress(v, context, i)
        v.setTextViewText(R.id.days, Streak(days).now.toString())
        v.setTextViewText(R.id.label, say("ngày liên tiếp", "days in a row"))
        v.setTextColor(R.id.days, i.text); v.setTextColor(R.id.label, i.sub)
        val monday = LocalDate.now().let { it.minusDays(it.dayOfWeek.value - 1L) }
        val letters = say("2,3,4,5,6,7,C", "M,T,W,T,F,S,S").split(",")
        val set = days.toHashSet()
        for ((k, id) in listOf(R.id.dot0, R.id.dot1, R.id.dot2, R.id.dot3, R.id.dot4, R.id.dot5, R.id.dot6).withIndex()) { v.setImageViewResource(id, i.dot); v.setInt(id, "setColorFilter", if (monday.plusDays(k.toLong()).toString() in set) i.on else i.off) }
        for ((k, id) in listOf(R.id.day0, R.id.day1, R.id.day2, R.id.day3, R.id.day4, R.id.day5, R.id.day6).withIndex()) { v.setTextViewText(id, letters[k]); v.setTextColor(id, i.sub) }
        v.setOnClickPendingIntent(android.R.id.background, open(context, "open", 21))
        return v
    }

    const val TOGGLE = "zyx.widget.toggle"
    const val PREVIOUS = "zyx.widget.previous"
    const val NEXT = "zyx.widget.next"

    /** Asks the phone to put one on the home screen. */
    fun pin(context: Context, of: Class<*>): Boolean = runCatching { AppWidgetManager.getInstance(context).run { isRequestPinAppWidgetSupported && requestPinAppWidget(ComponentName(context, of), null, null) } }.getOrDefault(false)
}

class NowWidget : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        val p = Fx.player
        when (intent.action) {
            Widgets.TOGGLE, Widgets.PREVIOUS, Widgets.NEXT -> {
                AppLog.add("ui", "widget pressed: ${intent.action?.substringAfterLast('.')} · widget/Widgets.kt NowWidget")
                if (p != null) {
                    when (intent.action) {
                        Widgets.TOGGLE -> if (p.playWhenReady && p.playbackState != Player.STATE_IDLE) { p.pause(); return Widgets.refresh(context) }
                        Widgets.PREVIOUS -> if (p.currentPosition > 3000 || !p.hasPreviousMediaItem()) p.seekTo(0) else p.seekToPreviousMediaItem()
                        else -> p.seekToNextMediaItem()
                    }
                    if (p.playbackState == Player.STATE_IDLE) p.prepare()
                    p.play()
                }
                Widgets.refresh(context)
            }
            else -> super.onReceive(context, intent)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = Widgets.refresh(context)
}

class StreakWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = Widgets.refresh(context)
}

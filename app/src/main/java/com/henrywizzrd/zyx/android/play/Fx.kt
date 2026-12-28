package com.henrywizzrd.zyx.android.play

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The equalizer: two layouts, each with ready-made shapes and one of the listener's own (ZYX Lab, src/player/fxEngine.ts). */
class Eq(val on: Boolean, val advanced: Boolean, val simple: String, val fine: String, val ownSimple: List<Float>, val ownFine: List<Float>) {
    val preset get() = if (advanced) fine else simple
    val gains: List<Float> get() = when (preset) {
        "custom" -> if (advanced) ownFine else ownSimple
        else -> READY.getValue(preset)[if (advanced) 1 else 0]
    }

    fun copy(on: Boolean = this.on, advanced: Boolean = this.advanced, preset: String? = null, own: List<Float>? = null): Eq = Eq(
        on, advanced, if (preset != null && !advanced) preset else simple, if (preset != null && advanced) preset else fine,
        if (own != null && !advanced) own else ownSimple, if (own != null && advanced) own else ownFine,
    )

    companion object {
        const val MOST = 12f
        val PRESETS = listOf("flat", "bass", "vocal", "custom")
        private fun of(vararg v: Int) = v.map { it.toFloat() }
        private val READY = mapOf(
            "flat" to listOf(of(0, 0, 0, 0, 0, 0), of(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
            "bass" to listOf(of(6, 4, 1, 0, 0, 0), of(7, 6, 4, 2, 0, 0, 0, 0, 0, 0)),
            "vocal" to listOf(of(-2, -1, 1, 3, 3, 1), of(-2, -2, -1, 0, 2, 3, 3, 2, 1, 0)),
        )
        val None = Eq(false, false, "flat", "flat", List(6) { 0f }, List(10) { 0f })
    }
}

/** Audio mode: what the tape deck sets. The screen changes these; the player and [Space] follow. */
@OptIn(UnstableApi::class)
object Fx {
    /** "off", "8d", "epic", "hall" or "water". The last two are heard alone. */
    var mode by mutableStateOf("off"); private set
    var reverb by mutableStateOf(false); private set
    var size by mutableFloatStateOf(0.62f); private set
    var music by mutableFloatStateOf(0.22f); private set
    var voice by mutableFloatStateOf(0.85f); private set
    var echo by mutableFloatStateOf(0.5f); private set
    var depth by mutableFloatStateOf(WATER); private set
    var epic by mutableStateOf("cinema"); private set
    var echoes by mutableIntStateOf(8); private set
    var eq by mutableStateOf(Eq.None); private set
    var speed by mutableFloatStateOf(1f); private set

    /** Seconds two songs overlap; 0 = off. */
    var crossfade by mutableFloatStateOf(0f); private set

    /** When the music stops, in system time; 0 = no timer. */
    var sleepAt by mutableLongStateOf(0L); private set
    var sleepAtEnd by mutableStateOf(false); private set
    val alone get() = mode == "hall" || mode == "water"
    val on get() = mode != "off" || reverb || speed != 1f || eq.on

    /** Crossfade rests while the sound is changed in any way. */
    val plain get() = !on

    /** For the sound thread. */
    @Volatile internal var want = Want("off", false, 0.62f, 0.22f, 0.85f, 0.5f, WATER, "cinema", 8, false, FloatArray(10)); private set
    @Volatile internal var restedSize = 0.62f; private set
    @Volatile private var asleep = 1f // the last half minute of the timer
    /** Seconds the next song takes to come in; [Space] takes it up and puts it back to 0. */
    @Volatile internal var rise = 0f
    internal val level get() = asleep

    private const val WATER = 0.45f
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var store: SharedPreferences
    private var timer: Job? = null
    private var later: Job? = null
    private var rest: Job? = null
    private var before = "off" // what was on when Hall or Underwater took over: it comes back after

    internal fun later(run: () -> Unit) {
        scope.launch(Dispatchers.Default) {
            try {
                run()
            } catch (e: Exception) {
                AppLog.add("error", "sound chain not made: $e · play/Fx.kt later()")
            }
        }
    }

    /** The player of the service, set while it lives. */
    var player: ExoPlayer? = null
        set(value) {
            field = value
            value?.playbackParameters = PlaybackParameters(heardSpeed, heardSpeed)
            value?.pauseAtEndOfMediaItems = sleepAtEnd
        }
    private val heardSpeed get() = if (alone) 1f else speed

    fun open(context: Context) {
        store = context.getSharedPreferences("sound", Context.MODE_PRIVATE)
        fun part(key: String, or: Float) = store.getFloat(key, or).takeIf { it in 0f..1f } ?: or
        mode = store.getString("mode", null)?.takeIf { it in listOf("off", "8d", "epic", "hall", "water") } ?: if (store.getBoolean("around", false)) "8d" else "off"
        reverb = store.getBoolean("reverb", false)
        size = part("room", 0.62f)
        music = part("music", 0.22f)
        voice = part("voice", 0.85f)
        echo = part("echo", 0.5f)
        depth = part("depth", WATER)
        epic = store.getString("epic", null)?.takeIf { it == "epic" } ?: "cinema"
        echoes = store.getInt("echoes", 8).takeIf { it in 8..10 } ?: 8
        fun own(key: String, n: Int) = store.getString(key, null)?.split(",")?.mapNotNull { it.toFloatOrNull() }?.takeIf { l -> l.size == n && l.all { it in -Eq.MOST..Eq.MOST } } ?: List(n) { 0f }
        fun pre(key: String) = store.getString(key, null)?.takeIf { it in Eq.PRESETS } ?: "flat"
        eq = Eq(store.getBoolean("eq", false), store.getBoolean("eqFine", false), pre("eqSimple"), pre("eqFinePreset"), own("eqOwnSimple", 6), own("eqOwnFine", 10))
        speed = store.getFloat("speed", 1f)
        crossfade = store.getFloat("crossfade", 0f)
        restedSize = size
        tell()
    }

    /** Hands the settings to the sound thread and keeps them once the finger rests. */
    private fun changed(what: String) {
        tell()
        rest?.cancel()
        rest = scope.launch {
            delay(300)
            restedSize = size
            store.edit().putString("mode", mode).putBoolean("reverb", reverb).putFloat("room", size).putFloat("music", music).putFloat("voice", voice).putFloat("echo", echo).putFloat("depth", depth)
                .putString("epic", epic).putInt("echoes", echoes).putBoolean("eq", eq.on).putBoolean("eqFine", eq.advanced).putString("eqSimple", eq.simple).putString("eqFinePreset", eq.fine)
                .putString("eqOwnSimple", eq.ownSimple.joinToString(",")).putString("eqOwnFine", eq.ownFine.joinToString(",")).apply()
            AppLog.add("sound", "$what · mode $mode, reverb ${if (reverb) "%.2f".format(size) else "off"}, eq ${if (eq.on) eq.preset else "off"} · play/Fx.kt")
        }
    }

    private fun tell() {
        val g = FloatArray(10)
        if (eq.on) eq.gains.forEachIndexed { i, v -> g[i] = v }
        want = Want(mode, reverb, size, music, voice, echo, depth, epic, echoes, eq.advanced, g)
    }

    fun choose(to: String) {
        if (mode == to) return
        val was = heardSpeed
        mode = to
        changed("mode")
        if (heardSpeed != was) player?.playbackParameters = PlaybackParameters(heardSpeed, heardSpeed)
    }

    /** Hall and Underwater: on alone, and off again to what was there before. */
    fun solo(which: String) {
        if (mode == which) return choose(before)
        if (!alone) before = mode
        choose(which)
    }

    fun switchReverb(v: Boolean) { reverb = v; changed("reverb") }
    fun chooseRoom(v: Float) { size = v.coerceIn(0f, 1f); changed("room") }

    /** [which]: 0 the music, 1 the voice, 2 the room. */
    fun hall(which: Int, v: Float) {
        val x = (v.coerceIn(0f, 1f) * 20).roundToInt() / 20f
        when (which) { 0 -> music = x; 1 -> voice = x; else -> echo = x }
        changed("hall")
    }

    fun resetHall() { music = 0.2f; voice = 0.85f; echo = 0.5f; changed("hall") }
    fun dive(v: Float) { depth = v.coerceIn(0f, 1f); changed("depth") }
    fun resetDepth() = dive(WATER)
    fun chooseEpic(v: String) { epic = v; changed("epic") }
    fun chooseEchoes(n: Int) { echoes = n; changed("echoes") }
    fun switchEq(v: Boolean) { eq = eq.copy(on = v); changed("equalizer") }
    fun eqKind(advanced: Boolean) { eq = eq.copy(advanced = advanced); changed("equalizer") }
    fun eqPreset(v: String) { eq = eq.copy(preset = v); changed("equalizer") }

    /** A band moved by hand: from there on it is the listener's own shape. */
    fun eqBand(i: Int, db: Float) {
        val g = eq.gains.toMutableList()
        if (g[i] == db) return
        g[i] = db
        eq = eq.copy(preset = "custom", own = g)
        changed("equalizer")
    }

    /** The pitch goes with it, like the slowed and sped up versions. Sliding: the player changes once the finger rests. */
    fun changeSpeed(v: Float) {
        speed = (v.coerceIn(0.5f, 2f) * 20f).roundToInt() / 20f
        store.edit().putFloat("speed", speed).apply()
        later?.cancel()
        later = scope.launch {
            delay(150)
            player?.playbackParameters = PlaybackParameters(heardSpeed, heardSpeed)
            AppLog.add("sound", "speed $speed · play/Fx.kt")
        }
    }

    fun overlap(seconds: Float) {
        crossfade = (seconds.coerceIn(0f, 6f) * 2).roundToInt() / 2f
        store.edit().putFloat("crossfade", crossfade).apply()
        AppLog.add("sound", "crossfade $crossfade s · play/Fx.kt")
    }

    // ---- the sleep timer

    fun sleepIn(minutes: Int) {
        wake()
        val end = System.currentTimeMillis() + minutes * 60_000L
        sleepAt = end
        timer = scope.launch {
            while (true) {
                val left = end - System.currentTimeMillis()
                if (left <= 0) break
                asleep = (left / 30_000f).coerceAtMost(1f) // half a minute out, so the silence does not come as a jolt
                delay(if (left > 31_000) minOf(left - 30_000, 20_000L) else 200)
            }
            if (player?.isPlaying == true) {
                player?.pause()
                AppLog.add("sound", "sleep timer stopped the music · play/Fx.kt")
            }
            asleep = 1f
            sleepAt = 0L
        }
    }

    fun sleepAtSongEnd() {
        wake()
        sleepAtEnd = true
        player?.pauseAtEndOfMediaItems = true
    }

    fun wake() {
        timer?.cancel()
        timer = null
        asleep = 1f
        sleepAt = 0L
        sleepAtEnd = false
        player?.pauseAtEndOfMediaItems = false
    }
}

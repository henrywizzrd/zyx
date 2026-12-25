package com.henrywizzrd.zyx.android.play

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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

/** Audio mode: 8D, Reverb, speed and the sleep timer. The screen changes these; the player and [Space] follow. */
@OptIn(UnstableApi::class)
object Fx {
    // read on the player's thread, shown on the screen
    @Volatile var around = false; private set
    @Volatile var reverb = false; private set
    @Volatile var room = 0.6f; private set

    var showAround by mutableStateOf(false); private set
    var showReverb by mutableStateOf(false); private set
    var showRoom by mutableFloatStateOf(0.6f); private set
    var speed by mutableFloatStateOf(1f); private set
    /** When the music stops, in system time; 0 = no timer. */
    var sleepAt by mutableLongStateOf(0L); private set
    var sleepAtEnd by mutableStateOf(false); private set
    val on get() = showAround || showReverb || speed != 1f

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var store: SharedPreferences
    private var timer: Job? = null
    private var later: Job? = null

    /** The player of the service, set while it lives. */
    var player: ExoPlayer? = null
        set(value) {
            field = value
            value?.playbackParameters = PlaybackParameters(speed, speed)
            value?.pauseAtEndOfMediaItems = sleepAtEnd
        }

    fun open(context: Context) {
        store = context.getSharedPreferences("sound", Context.MODE_PRIVATE)
        switchAround(store.getBoolean("around", false))
        switchReverb(store.getBoolean("reverb", false))
        chooseRoom(store.getFloat("room", 0.6f))
        speed = store.getFloat("speed", 1f)
    }

    fun switchAround(v: Boolean) {
        around = v
        showAround = v
        store.edit().putBoolean("around", v).apply()
    }

    fun switchReverb(v: Boolean) {
        reverb = v
        showReverb = v
        store.edit().putBoolean("reverb", v).apply()
    }

    fun chooseRoom(v: Float) {
        room = v
        showRoom = v
        store.edit().putFloat("room", v).apply()
    }

    /** The pitch goes with it, like the slowed and sped up versions. Sliding: the player changes once the finger rests. */
    fun changeSpeed(v: Float) {
        speed = (v.coerceIn(0.5f, 2f) * 20f).let { Math.round(it) } / 20f
        store.edit().putFloat("speed", speed).apply()
        later?.cancel()
        later = scope.launch {
            delay(150)
            player?.playbackParameters = PlaybackParameters(speed, speed)
            AppLog.add("sound", "speed $speed · play/Fx.kt")
        }
    }

    fun sleepIn(minutes: Int) {
        wake()
        sleepAt = System.currentTimeMillis() + minutes * 60_000L
        timer = scope.launch {
            delay(minutes * 60_000L)
            val p = player
            // four seconds out, so the silence does not come as a jolt
            val loud = p?.volume ?: 1f
            for (i in 19 downTo 0) {
                p?.volume = loud * i / 20f
                delay(200)
            }
            p?.pause()
            p?.volume = loud
            sleepAt = 0L
            AppLog.add("sound", "sleep timer stopped the music · play/Fx.kt")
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
        sleepAt = 0L
        sleepAtEnd = false
        player?.pauseAtEndOfMediaItems = false
    }
}

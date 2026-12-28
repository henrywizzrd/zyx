package com.henrywizzrd.zyx.android.play

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

/**
 * Crossfade. One player cannot play two songs, so a second, silent one picks up the end of the song shortly before it is
 * needed and is brought into step; then it carries the song out while the main player goes on to the next one and [Space]
 * lets that in. Only with the original sound, like ZYX Lab.
 */
@OptIn(UnstableApi::class)
class Blend(private val main: ExoPlayer, scope: CoroutineScope, private val make: () -> ExoPlayer) {
    private var tail: ExoPlayer? = null
    private var song: String? = null // whose end the second player holds
    private var from = 0L
    private var turned = 0L

    init {
        scope.launch {
            try {
                while (isActive) delay(step())
            } finally {
                tail?.release()
            }
        }
    }

    private fun drop() {
        if (song == null) return
        song = null
        tail?.stop()
    }

    private fun wanted() = Fx.crossfade > 0 && Fx.plain && !Fx.sleepAtEnd && Fx.sleepAt == 0L && main.isPlaying && main.repeatMode != Player.REPEAT_MODE_ONE && main.hasNextMediaItem() && main.duration != C.TIME_UNSET && main.duration >= 30_000

    /** Looks once and says when to look again. */
    private suspend fun step(): Long {
        val id = main.currentMediaItem?.mediaId
        if (song != null && song != id) drop()
        if (!wanted()) {
            drop()
            return 700
        }
        val over = (Fx.crossfade * 1000).toLong()
        val at = main.currentPosition
        val left = main.duration - at
        val t = tail
        if (song == null) {
            if (left < over + 3000 || left > over + 12_000) return 700
            val p = t ?: make().also { tail = it }
            from = main.duration - over - 2000
            p.volume = 0f
            p.playWhenReady = false
            p.setMediaItem(main.currentMediaItem!!, from)
            p.prepare()
            song = id
            return 100
        }
        if (t == null || t.playbackState == Player.STATE_IDLE) return 700 // it could not load: the songs simply follow each other
        if (at < from - 200) { // moved back by hand
            drop()
            return 300
        }
        if (!t.playWhenReady) {
            if (at < from) return minOf(100, from - at)
            if (t.playbackState != Player.STATE_READY) { // too late to be in step
                drop()
                return 5000
            }
            t.play()
            return 100
        }
        if (left > over + 40) {
            val off = main.currentPosition - t.currentPosition
            val now = System.currentTimeMillis()
            if (t.isPlaying && now - turned > 200) {
                turned = now
                val speed = if (abs(off) < 12) 1f else 1f + (off / 500f).coerceIn(-0.4f, 0.4f)
                if (abs(speed - t.playbackParameters.speed) > 0.01f) t.playbackParameters = PlaybackParameters(speed)
            }
            return minOf(60, left - over)
        }
        carry(t, over)
        return 500
    }

    private suspend fun carry(t: ExoPlayer, over: Long) {
        val off = main.currentPosition - t.currentPosition
        t.playbackParameters = PlaybackParameters.DEFAULT
        t.volume = main.volume
        Fx.rise = over / 1000f
        main.seekToNextMediaItem()
        AppLog.add("sound", "crossfade ${over / 1000f} s, the second player was $off ms off · play/Blend.kt")
        val id = main.currentMediaItem?.mediaId
        val start = System.currentTimeMillis()
        while (true) {
            val x = (System.currentTimeMillis() - start) / over.toFloat()
            if (x >= 1f || !main.playWhenReady || main.currentMediaItem?.mediaId != id) break
            t.volume = main.volume * cos(x * PI.toFloat() / 2)
            delay(30)
        }
        song = null
        t.stop()
    }
}

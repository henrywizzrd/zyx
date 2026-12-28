package com.henrywizzrd.zyx.android.play

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer

/**
 * Audio mode, worked out on the sound itself on the player's own thread. Always in the way, so switching never cuts the
 * music; with nothing on it hands the sound on untouched. A new chain is made on another thread and faded in over the old one.
 */
@OptIn(UnstableApi::class)
class Space : BaseAudioProcessor() {
    private class Made(val key: String, val rate: Int, val chain: Chain?)

    private var rate = 44_100
    private var now = Made("", 44_100, null)
    private var old: Made? = null
    private var fade = 1f
    @Volatile private var made: Made? = null
    @Volatile private var asked = ""
    private var equal = Equal(44_100)
    private var level = 1f
    private var rising = 0f // samples of a song coming in over the one before, and how many of them went by
    private var risen = 0f
    private val l = FloatArray(STEP)
    private val r = FloatArray(STEP)
    private val ol = FloatArray(STEP)
    private val or = FloatArray(STEP)

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT || inputAudioFormat.channelCount != 2) return AudioProcessor.AudioFormat.NOT_SET
        if (inputAudioFormat.sampleRate != rate) {
            rate = inputAudioFormat.sampleRate
            now = Made("", rate, null)
            old = null
            made = null
            asked = ""
            equal = Equal(rate)
        }
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val size = inputBuffer.remaining()
        if (size == 0) return
        val out = replaceOutputBuffer(size)
        val w = Fx.want
        if (w.key != asked) {
            asked = w.key
            made = null
            if (w.key.isEmpty()) made = Made("", rate, null)
            else if (w.key != now.key) {
                val at = rate
                Fx.later { chainFor(w, at).let { c -> if (asked == w.key) made = Made(w.key, at, c) } }
            } else made = now
        }
        if (old == null) made?.let {
            made = null
            if (it !== now && it.rate == rate) {
                old = now
                now = it
                fade = 0f
            }
        }
        val loud = Fx.level
        if (Fx.rise > 0f) {
            rising = Fx.rise * rate
            risen = 0f
            Fx.rise = 0f
        }
        if (now.chain == null && old == null && (w.flat || w.alone) && !equal.busy && level == 1f && loud == 1f && rising == 0f) {
            out.put(inputBuffer)
            out.flip()
            return
        }
        while (inputBuffer.remaining() >= 4) {
            val n = minOf(STEP, inputBuffer.remaining() / 4)
            for (i in 0 until n) {
                l[i] = inputBuffer.short / 32768f
                r[i] = inputBuffer.short / 32768f
            }
            equal.run(l, r, n, w)
            val was = old
            if (was != null) {
                l.copyInto(ol)
                r.copyInto(or)
                was.chain?.run(ol, or, n, w)
            }
            now.chain?.run(l, r, n, w)
            if (was != null) {
                fade = (fade + n / (rate * 0.8f)).coerceAtMost(1f)
                for (i in 0 until n) {
                    l[i] = l[i] * fade + ol[i] * (1 - fade)
                    r[i] = r[i] * fade + or[i] * (1 - fade)
                }
                if (fade >= 1f) old = null
            }
            if (rising > 0f) {
                for (i in 0 until n) {
                    val g = kotlin.math.sin((risen / rising).coerceAtMost(1f) * kotlin.math.PI.toFloat() / 2)
                    l[i] *= g
                    r[i] *= g
                    risen++
                }
                if (risen >= rising) rising = 0f
            }
            val step = (loud - level) / (n * 4)
            for (i in 0 until n) {
                level += step
                out.putShort((bend(l[i] * level) * 32767f).toInt().coerceIn(-32768, 32767).toShort())
                out.putShort((bend(r[i] * level) * 32767f).toInt().coerceIn(-32768, 32767).toShort())
            }
            if (kotlin.math.abs(loud - level) < 0.001f) level = loud
        }
        inputBuffer.position(inputBuffer.limit())
        out.flip()
    }
}

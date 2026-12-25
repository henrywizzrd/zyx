package com.henrywizzrd.zyx.android.play

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * 8D and Reverb, worked out on the sound itself on the player's own thread. Always in the way, so switching never cuts
 * the music; with both off it hands the sound on untouched. The 8D numbers are ZYX Lab's (src/player/fxEngine.ts).
 */
@OptIn(UnstableApi::class)
class Space : BaseAudioProcessor() {
    private var rate = 44_100
    private var turn = 0.0
    private var around = 0f // how much of the 8D is in the sound, 0..1
    private var room = 0f // the same for the reverb
    private var lowL = 0f
    private var lowR = 0f
    private var tail = Tail(44_100)

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT || inputAudioFormat.channelCount != 2) return AudioProcessor.AudioFormat.NOT_SET
        if (inputAudioFormat.sampleRate != rate) {
            rate = inputAudioFormat.sampleRate
            tail = Tail(rate)
        }
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val size = inputBuffer.remaining()
        if (size == 0) return
        val out = replaceOutputBuffer(size)
        val wantAround = if (Fx.around) 1f else 0f
        val wantRoom = if (Fx.reverb) 1f else 0f
        if (around == 0f && room == 0f && wantAround == 0f && wantRoom == 0f) {
            out.put(inputBuffer)
            out.flip()
            return
        }
        val aStep = 1f / (rate * if (wantAround > around) 2.5f else 0.4f)
        val rStep = 1f / (rate * 0.4f)
        val low = 1f - exp(-2f * PI.toFloat() * 3800f / rate)
        val spin = 2 * PI / (9.0 * rate)
        val keep = tail.keepFor(Fx.room)
        var gl = 1f
        var gr = 0f
        var p = 0f
        var front = 1f
        var back = 0f
        var n = 0
        while (inputBuffer.remaining() >= 4) {
            val l = inputBuffer.short / 32768f
            val r = inputBuffer.short / 32768f
            around = toward(around, wantAround, aStep)
            room = toward(room, wantRoom, rStep)
            var x = l
            var y = r
            if (around > 0f) {
                if (n and 31 == 0) { // the place in the circle changes slowly: once in 32 samples is enough
                    p = 0.9f * around * sin(turn).toFloat()
                    val a = (if (p <= 0f) p + 1f else p) * (PI.toFloat() / 2f)
                    gl = cos(a)
                    gr = sin(a)
                    val c = cos(turn).toFloat()
                    front = 0.42f + 0.4f * c
                    back = 0.32f - 0.3f * c
                    turn = (turn + spin * 32) % (2 * PI)
                }
                val sl = if (p <= 0f) l + r * gl else l * gl
                val sr = if (p <= 0f) r * gr else r + l * gr
                lowL += low * (sl - lowL)
                lowR += low * (sr - lowR)
                x = l + (sl * front + lowL * back - l) * around
                y = r + (sr * front + lowR * back - r) * around
            }
            n++
            if (room > 0f) {
                tail.feed((x + y) * 0.015f, keep)
                x = x * (1f - 0.12f * room) + tail.left * 2.6f * room
                y = y * (1f - 0.12f * room) + tail.right * 2.6f * room
            }
            out.putShort(soft(x))
            out.putShort(soft(y))
        }
        inputBuffer.position(inputBuffer.limit())
        out.flip()
    }

    private fun toward(v: Float, to: Float, step: Float): Float = if (v < to) minOf(to, v + step) else if (v > to) maxOf(to, v - step) else v

    /** Loud places bend instead of breaking. */
    private fun soft(v: Float): Short {
        val a = abs(v)
        val s = if (a <= 0.85f) v else (0.85f + 0.15f * tanh((a - 0.85f) / 0.15f)) * if (v < 0) -1f else 1f
        return (s * 32767f).toInt().coerceIn(-32768, 32767).toShort()
    }

    /** The room: eight echoes side by side, then four that smear them (the classic Schroeder-Moorer layout). */
    private class Tail(rate: Int) {
        private val k = rate / 44_100f
        private val combs = intArrayOf(1116, 1188, 1277, 1356, 1422, 1491, 1557, 1617)
        private val passes = intArrayOf(556, 441, 341, 225)
        private val cl = Array(8) { FloatArray((combs[it] * k).toInt()) }
        private val cr = Array(8) { FloatArray(((combs[it] + 23) * k).toInt()) }
        private val pl = Array(4) { FloatArray((passes[it] * k).toInt()) }
        private val pr = Array(4) { FloatArray(((passes[it] + 23) * k).toInt()) }
        private val at = IntArray(24)
        private val dull = FloatArray(16)
        var left = 0f
        var right = 0f

        /** Room size 0..1 → 0.5 to 4.5 seconds until the echo is gone, as in ZYX Lab. */
        fun keepFor(size: Float): Float = 10f.pow(-3f * (1356f / 44_100f) / (0.5f * 9f.pow(size)))

        fun feed(v: Float, keep: Float) {
            left = side(v, keep, cl, pl, 0, 0)
            right = side(v, keep, cr, pr, 12, 8)
        }

        private fun side(v: Float, keep: Float, comb: Array<FloatArray>, pass: Array<FloatArray>, i0: Int, d0: Int): Float {
            var sum = 0f
            for (i in 0 until 8) {
                val b = comb[i]
                val j = at[i0 + i]
                val o = b[j]
                dull[d0 + i] += 0.72f * (o - dull[d0 + i])
                b[j] = v + dull[d0 + i] * keep
                at[i0 + i] = if (j + 1 == b.size) 0 else j + 1
                sum += o
            }
            for (i in 0 until 4) {
                val b = pass[i]
                val j = at[i0 + 8 + i]
                val o = b[j]
                b[j] = sum + o * 0.5f
                sum = o - sum
                at[i0 + 8 + i] = if (j + 1 == b.size) 0 else j + 1
            }
            return sum
        }
    }
}

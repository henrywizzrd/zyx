package com.henrywizzrd.zyx.android.play

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh
import kotlin.random.Random

/** The parts sound chains are made of. They behave like the Web Audio nodes ZYX Lab uses, so its numbers can be taken over as they are. */
internal const val STEP = 64 // samples worked on at a time; levels glide from step to step

/** One filter for one channel. The Q of lowpass and highpass is in dB, as in Web Audio. */
internal class Biquad(private val rate: Int) {
    enum class Type { Low, High, Peak, LowShelf, HighShelf }

    private var b0 = 1f
    private var b1 = 0f
    private var b2 = 0f
    private var a1 = 0f
    private var a2 = 0f
    private var z1 = 0f
    private var z2 = 0f

    fun set(type: Type, f: Float, q: Float = 0.7071f, db: Float = 0f): Biquad {
        val w = 2 * PI * min(f, rate * 0.49f) / rate
        val c = cos(w)
        val s = sin(w)
        val a = 10.0.pow(db / 40.0)
        val n: DoubleArray // b0 b1 b2 a0 a1 a2
        when (type) {
            Type.Low, Type.High -> {
                val al = s / (2 * 10.0.pow(q / 20.0))
                val b = if (type == Type.Low) (1 - c) / 2 else (1 + c) / 2
                n = doubleArrayOf(b, if (type == Type.Low) 2 * b else -2 * b, b, 1 + al, -2 * c, 1 - al)
            }
            Type.Peak -> {
                val al = s / (2 * q)
                n = doubleArrayOf(1 + al * a, -2 * c, 1 - al * a, 1 + al / a, -2 * c, 1 - al / a)
            }
            else -> {
                val k = s * sqrt(2.0) * sqrt(a) // 2 * sqrt(a) * alpha at slope 1
                val d = if (type == Type.LowShelf) 1.0 else -1.0
                n = doubleArrayOf(
                    a * ((a + 1) - d * (a - 1) * c + k), d * 2 * a * ((a - 1) - d * (a + 1) * c), a * ((a + 1) - d * (a - 1) * c - k),
                    (a + 1) + d * (a - 1) * c + k, -d * 2 * ((a - 1) + d * (a + 1) * c), (a + 1) + d * (a - 1) * c - k,
                )
            }
        }
        b0 = (n[0] / n[3]).toFloat()
        b1 = (n[1] / n[3]).toFloat()
        b2 = (n[2] / n[3]).toFloat()
        a1 = (n[4] / n[3]).toFloat()
        a2 = (n[5] / n[3]).toFloat()
        return this
    }

    fun run(x: FloatArray, n: Int, to: FloatArray = x) {
        var p = z1
        var q = z2
        for (i in 0 until n) {
            val v = x[i]
            val o = b0 * v + p
            p = b1 * v - a1 * o + q
            q = b2 * v - a2 * o
            to[i] = o
        }
        z1 = if (abs(p) < 1e-20f) 0f else p
        z2 = if (abs(q) < 1e-20f) 0f else q
    }
}

/** What went in some time ago. The wait is never shorter than one step. */
internal class Wait(rate: Int, most: Float) {
    private val buf = FloatArray((rate * most).toInt() + STEP * 2)
    private val rate = rate.toFloat()
    private var at = 0

    fun run(x: FloatArray, to: FloatArray, n: Int, seconds: Float) {
        val back = (seconds * rate).toInt().coerceIn(n, buf.size - STEP)
        var r = at - back
        if (r < 0) r += buf.size
        var w = at
        for (i in 0 until n) {
            buf[w] = x[i]
            to[i] = buf[r]
            if (++w == buf.size) w = 0
            if (++r == buf.size) r = 0
        }
        at = w
    }
}

/** A level that glides to where it is wanted, as setTargetAtTime does. */
internal class Level(rate: Int, seconds: Float, private var now: Float) {
    private val k = 1f - exp(-STEP / (rate * seconds))
    fun to(v: Float): Float {
        now += (v - now) * k
        return now
    }
}

/** The echo of a room, left and right different: what a convolver gets. */
internal class Echo(val left: FloatArray, val right: FloatArray)

internal object Rooms {
    /** ZYX Lab, makeImpulse: noise that fades and darkens, with a few early echoes. */
    fun small(rate: Int, seconds: Float, early: Float, damp: Float): Echo {
        val len = floor(rate * seconds).toInt()
        fun side() = FloatArray(len).also { d ->
            var lp = 0f
            for (i in 0 until len) {
                val t = i / (rate * seconds)
                lp += max(0.04f, 1 - damp * t) * (Random.nextFloat() * 2 - 1 - lp)
                d[i] = lp * exp(-6.9f * t)
            }
            for (k in 0 until 9) {
                val at = (rate * (0.008f + Random.nextFloat() * 0.075f)).toInt()
                if (at < len) d[at] += (if (Random.nextBoolean()) early else -early) * (1 - k / 10f)
            }
        }
        return Echo(side(), side())
    }

    /** ZYX Lab, roomImpulse: the tail of a big room, up to 4.5 seconds of sound. */
    fun big(rate: Int, seconds: Float): Echo {
        val len = floor(rate * seconds * 0.75f).toInt()
        fun side() = FloatArray(len).also { d ->
            var lp = 0f
            for (i in 0 until len) {
                val t = i / (rate * seconds)
                lp += (if (t < 0.96f) 1 - 0.92f * t else 0.1f) * (Random.nextFloat() * 2 - 1 - lp)
                d[i] = lp * exp(-6.9f * t) * (if (i > len * 0.9f) (len - i) / (len * 0.1f) else 1f)
            }
            val wall = 0.03f + 0.02f * seconds
            for (k in 0 until 9) d[(rate * (0.006f + Random.nextFloat() * wall)).toInt().coerceAtMost(len - 1)] += (if (Random.nextBoolean()) 0.35f else -0.35f) * (1 - k / 10f)
        }
        return Echo(side(), side())
    }
}

/**
 * Puts the sound into a room (a convolver): the echo is cut in blocks and worked out with one FFT per block for both sides
 * together, so a six second hall costs little. What comes out is [LATE] samples late; the caller takes that off the wait
 * before the room. Levelled like the convolver of ZYX Lab.
 */
internal class Room(echo: Echo, private val rate: Int) {
    private val n = 2 * LATE
    private val half = LATE + 1
    private val parts = (echo.left.size + LATE - 1) / LATE
    private val lr = Array(parts) { FloatArray(half) }
    private val li = Array(parts) { FloatArray(half) }
    private val rr = Array(parts) { FloatArray(half) }
    private val ri = Array(parts) { FloatArray(half) }
    private val xlr = Array(parts) { FloatArray(half) }
    private val xli = Array(parts) { FloatArray(half) }
    private val xrr = Array(parts) { FloatArray(half) }
    private val xri = Array(parts) { FloatArray(half) }
    private val inL = FloatArray(n)
    private val inR = FloatArray(n)
    private val outL = FloatArray(LATE)
    private val outR = FloatArray(LATE)
    private val re = FloatArray(n)
    private val im = FloatArray(n)
    private val al = FloatArray(half)
    private val ali = FloatArray(half)
    private val ar = FloatArray(half)
    private val ari = FloatArray(half)
    private var at = 0
    private var newest = 0

    init {
        var power = 0.0
        for (v in echo.left) power += v * v
        for (v in echo.right) power += v * v
        val level = (10.0.pow(-58 * 0.05) / max(sqrt(power / (2.0 * echo.left.size)), 0.000125)).toFloat()
        for (p in 0 until parts) {
            re.fill(0f)
            im.fill(0f)
            for (i in 0 until min(LATE, echo.left.size - p * LATE)) {
                re[i] = echo.left[p * LATE + i] * level
                im[i] = echo.right[p * LATE + i] * level
            }
            Fft.run(re, im)
            part(lr[p], li[p], rr[p], ri[p])
        }
    }

    /** One FFT held two real sounds, one in each part: takes them apart. */
    private fun part(ar: FloatArray, ai: FloatArray, br: FloatArray, bi: FloatArray) {
        for (k in 0 until half) {
            val j = (n - k) and (n - 1)
            ar[k] = (re[k] + re[j]) * 0.5f
            ai[k] = (im[k] - im[j]) * 0.5f
            br[k] = (im[k] + im[j]) * 0.5f
            bi[k] = (re[j] - re[k]) * 0.5f
        }
    }

    fun run(l: FloatArray, r: FloatArray, count: Int) {
        for (i in 0 until count) {
            inL[LATE + at] = l[i]
            inR[LATE + at] = r[i]
            l[i] = outL[at]
            r[i] = outR[at]
            if (++at == LATE) {
                at = 0
                block()
            }
        }
    }

    private fun block() {
        inL.copyInto(re)
        inR.copyInto(im)
        Fft.run(re, im)
        newest = if (newest == 0) parts - 1 else newest - 1
        part(xlr[newest], xli[newest], xrr[newest], xri[newest])
        al.fill(0f)
        ali.fill(0f)
        ar.fill(0f)
        ari.fill(0f)
        for (p in 0 until parts) {
            val x = (newest + p) % parts
            add(xlr[x], xli[x], lr[p], li[p], al, ali)
            add(xrr[x], xri[x], rr[p], ri[p], ar, ari)
        }
        // both sides back in one go: left as the real part, right as the imaginary one. Swapped in and out, the same FFT goes backwards
        for (k in 0 until half) {
            re[k] = ali[k] + ar[k]
            im[k] = al[k] - ari[k]
        }
        for (k in 1 until LATE) {
            re[n - k] = -ali[k] + ar[k]
            im[n - k] = al[k] + ari[k]
        }
        Fft.run(re, im)
        val s = 1f / n
        for (i in 0 until LATE) {
            outL[i] = im[LATE + i] * s
            outR[i] = re[LATE + i] * s
        }
        inL.copyInto(inL, 0, LATE, n)
        inR.copyInto(inR, 0, LATE, n)
    }

    private fun add(ar: FloatArray, ai: FloatArray, br: FloatArray, bi: FloatArray, or: FloatArray, oi: FloatArray) {
        for (k in 0 until half) {
            or[k] += ar[k] * br[k] - ai[k] * bi[k]
            oi[k] += ar[k] * bi[k] + ai[k] * br[k]
        }
    }

    val late get() = LATE.toFloat() / rate

    companion object {
        const val LATE = 1024
    }
}

/** A plain FFT of 2 * Room.LATE points. */
internal object Fft {
    private const val N = 2 * Room.LATE
    private val c = FloatArray(N / 2) { cos(2 * PI * it / N).toFloat() }
    private val s = FloatArray(N / 2) { -sin(2 * PI * it / N).toFloat() }
    private val swap = IntArray(N) { i -> Integer.reverse(i) ushr (32 - Integer.numberOfTrailingZeros(N)) }

    fun run(re: FloatArray, im: FloatArray) {
        for (i in 0 until N) {
            val j = swap[i]
            if (j > i) {
                val a = re[i]; re[i] = re[j]; re[j] = a
                val b = im[i]; im[i] = im[j]; im[j] = b
            }
        }
        var size = 2
        while (size <= N) {
            val h = size / 2
            val step = N / size
            var from = 0
            while (from < N) {
                var t = 0
                for (i in from until from + h) {
                    val wr = c[t]
                    val wi = s[t]
                    val xr = re[i + h] * wr - im[i + h] * wi
                    val xi = re[i + h] * wi + im[i + h] * wr
                    re[i + h] = re[i] - xr
                    im[i + h] = im[i] - xi
                    re[i] += xr
                    im[i] += xi
                    t += step
                }
                from += size
            }
            size *= 2
        }
    }
}

/** Loud places bend instead of breaking. */
internal fun bend(v: Float): Float {
    val a = abs(v)
    return if (a <= 0.85f) v else (0.85f + 0.14925f * tanh((a - 0.85f) / 0.15f)) * if (v < 0) -1f else 1f
}

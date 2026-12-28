// Checks the sound chains without a phone: kotlinc Dsp.kt Chains.kt sound.kt, then run SoundKt
package com.henrywizzrd.zyx.android.play

import kotlin.math.*

object Fx {
    var restedSize = 0.62f
    fun later(run: () -> Unit) = run()
}

private const val RATE = 44_100
private fun want(mode: String, reverb: Boolean = false, size: Float = 0.62f, depth: Float = 0.45f, epic: String = "cinema", echoes: Int = 8, eq: FloatArray = FloatArray(10), fine: Boolean = false) =
    Want(mode, reverb, size, 0.22f, 0.85f, 0.5f, depth, epic, echoes, fine, eq)

/** Ten seconds like a loud song: a voice in the middle, a band at the sides, bass and beats. */
private fun song(): Pair<FloatArray, FloatArray> {
    val rnd = java.util.Random(7)
    val n = RATE * 10
    val l = FloatArray(n)
    val r = FloatArray(n)
    var pl = 0f
    var pr = 0f
    for (i in 0 until n) {
        val t = i / RATE.toDouble()
        val v = 0.25 * sin(2 * PI * 330 * t) * (0.6 + 0.4 * sin(2 * PI * 0.7 * t)) + 0.1 * sin(2 * PI * 990 * t) + 0.05 * sin(2 * PI * 2970 * t)
        val b = 0.3 * sin(2 * PI * 70 * t) + 0.5 * exp(-(t % 0.5) * 18) * sin(2 * PI * 55 * t)
        pl = 0.95f * pl + 0.05f * rnd.nextGaussian().toFloat()
        pr = 0.95f * pr + 0.05f * rnd.nextGaussian().toFloat()
        l[i] = (v + b + pl * 0.9).toFloat().coerceIn(-0.98f, 0.98f)
        r[i] = (v + b + pr * 0.9).toFloat().coerceIn(-0.98f, 0.98f)
    }
    return l to r
}

private fun rms(a: FloatArray, from: Int = RATE * 3) = sqrt((from until a.size).sumOf { a[it].toDouble() * a[it] } / (a.size - from))

fun main() {
    // the room against the plain sum it stands for
    val rnd = java.util.Random(3)
    val e = Echo(FloatArray(3000) { rnd.nextGaussian().toFloat() }, FloatArray(3000) { rnd.nextGaussian().toFloat() })
    val level = 10.0.pow(-2.9) / sqrt((e.left.sumOf { it.toDouble() * it } + e.right.sumOf { it.toDouble() * it }) / 6000)
    val room = Room(e, RATE)
    val xl = FloatArray(8192) { rnd.nextGaussian().toFloat() }
    val xr = FloatArray(8192) { rnd.nextGaussian().toFloat() }
    val ol = xl.copyOf()
    val or = xr.copyOf()
    for (p in 0 until 8192 step STEP) {
        val a = ol.copyOfRange(p, p + STEP)
        val b = or.copyOfRange(p, p + STEP)
        room.run(a, b, STEP)
        a.copyInto(ol, p)
        b.copyInto(or, p)
    }
    var worst = 0.0
    for (i in listOf(1100, 2048, 3333, 5000, 8191)) {
        val j = i - Room.LATE
        var sl = 0.0
        var sr = 0.0
        for (k in 0..min(j, 2999)) { sl += xl[j - k] * e.left[k]; sr += xr[j - k] * e.right[k] }
        worst = max(worst, max(abs(sl * level - ol[i]), abs(sr * level - or[i])))
    }
    println("room against the plain sum: off by %.6f at most".format(worst))
    check(worst < 1e-3)

    // the filters at a few places
    fun gain(f: Biquad, hz: Double): Double {
        val x = FloatArray(RATE) { sin(2 * PI * hz * it / RATE).toFloat() }
        f.run(x, x.size)
        return 20 * log10(rms(x, RATE / 2) * sqrt(2.0))
    }
    val checks = listOf(
        Triple("lowpass 1000 at 100", gain(Biquad(RATE).set(Biquad.Type.Low, 1000f), 100.0), 0.0),
        Triple("lowpass 1000 at 1000", gain(Biquad(RATE).set(Biquad.Type.Low, 1000f), 1000.0), 0.7),
        Triple("highpass 1000 at 8000", gain(Biquad(RATE).set(Biquad.Type.High, 1000f), 8000.0), 0.0),
        Triple("peak 1000 +6 at 1000", gain(Biquad(RATE).set(Biquad.Type.Peak, 1000f, 1f, 6f), 1000.0), 6.0),
        Triple("low shelf 110 +2 at 30", gain(Biquad(RATE).set(Biquad.Type.LowShelf, 110f, db = 2f), 30.0), 2.0),
        Triple("low shelf 110 +2 at 5000", gain(Biquad(RATE).set(Biquad.Type.LowShelf, 110f, db = 2f), 5000.0), 0.0),
        Triple("high shelf 4500 +3 at 16000", gain(Biquad(RATE).set(Biquad.Type.HighShelf, 4500f, db = 3f), 16000.0), 3.0),
        Triple("high shelf 4500 +3 at 200", gain(Biquad(RATE).set(Biquad.Type.HighShelf, 4500f, db = 3f), 200.0), 0.0),
    )
    for ((name, got, wanted) in checks) {
        println("%-30s %6.2f dB, wanted %.1f".format(name, got, wanted))
        check(abs(got - wanted) < 0.25) { name }
    }

    val (l, r) = song()
    val loud = rms(l)
    println("song: level %.3f, peak %.2f".format(loud, l.maxOf { abs(it) }))
    val all = listOf(
        "reverb studio" to want("off", true, 0.08f), "reverb church" to want("off", true, 0.62f), "reverb cathedral" to want("off", true, 0.95f), "8d" to want("8d"), "8d + reverb" to want("8d", true), "hall" to want("hall"),
        "water top" to want("water", depth = 0f), "water" to want("water"), "water deep" to want("water", depth = 1f),
        "cinema 8" to want("epic"), "cinema 9" to want("epic", echoes = 9), "cinema 10" to want("epic", echoes = 10), "grand hall" to want("epic", epic = "epic"),
    )
    for ((name, w) in all) {
        Fx.restedSize = w.size
        val t0 = System.nanoTime()
        val c = chainFor(w, RATE)!!
        val made = (System.nanoTime() - t0) / 1e6
        val a = l.copyOf()
        val b = r.copyOf()
        val x = FloatArray(STEP)
        val y = FloatArray(STEP)
        val t1 = System.nanoTime()
        var long = 0L
        for (p in 0 until a.size - STEP step STEP) {
            val s = System.nanoTime()
            a.copyInto(x, 0, p, p + STEP)
            b.copyInto(y, 0, p, p + STEP)
            c.run(x, y, STEP, w)
            x.copyInto(a, p)
            y.copyInto(b, p)
            if (p > RATE * 5) long = max(long, System.nanoTime() - s)
        }
        val cost = (System.nanoTime() - t1) / 1e9 / 10 * 100
        check(a.all { it.isFinite() } && b.all { it.isFinite() }) { name }
        println("%-17s level %+5.1f dB, peak %.2f, made in %4.0f ms, takes %4.1f %% of the time, longest step %.1f ms".format(name, 20 * log10((rms(a) + rms(b)) / 2 / loud), max(a.maxOf { abs(it) }, b.maxOf { abs(it) }), made, cost, long / 1e6))
    }

    // the equalizer: flat again leaves the sound as it was
    val eq = Equal(RATE)
    val up = want("off", eq = floatArrayOf(6f, 4f, 1f, 0f, 0f, 0f, 0f, 0f, 0f, 0f))
    val x = FloatArray(STEP)
    val y = FloatArray(STEP)
    for (i in 0 until 2000) { l.copyInto(x, 0, i * STEP, (i + 1) * STEP); r.copyInto(y, 0, i * STEP, (i + 1) * STEP); eq.run(x, y, STEP, up) }
    check(eq.busy)
    for (i in 2000 until 4000) { l.copyInto(x, 0, i * STEP, (i + 1) * STEP); r.copyInto(y, 0, i * STEP, (i + 1) * STEP); eq.run(x, y, STEP, want("off")) }
    check(!eq.busy)
    println("equalizer: comes to rest")
}

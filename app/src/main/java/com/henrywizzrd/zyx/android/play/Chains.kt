package com.henrywizzrd.zyx.android.play

import com.henrywizzrd.zyx.android.play.Biquad.Type
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/** What the listener has set, as the sound thread reads it: one unchanging copy per change. */
internal class Want(
    val mode: String, val reverb: Boolean, val size: Float, val music: Float, val voice: Float, val echo: Float, val depth: Float,
    val epic: String, val echoes: Int, val eqAdvanced: Boolean, val eq: FloatArray,
) {
    val alone = mode == "hall" || mode == "water"
    private val room = reverb && !alone && mode != "epic"

    /** Which chain it takes; the rest only moves levels inside one. The room's length counts once the finger rests ([Fx.restedSize]). */
    val key = when (mode) {
        "epic" -> "epic $epic" + if (epic == "cinema") " $echoes" else ""
        "off" -> if (room) "room" else ""
        else -> if (room) "$mode room" else mode
    }
    val flat = eq.all { it == 0f }
}

/** A way the sound goes; works in place on [STEP] samples of both sides. */
internal interface Chain {
    fun run(l: FloatArray, r: FloatArray, n: Int, w: Want)
}

private fun dB(x: Float) = 10f.pow(x / 20f)

/** ZYX Lab: buildChain and epicChain in src/player/fxEngine.ts and epicChain.ts. Takes a moment: never call it on the sound thread. */
internal fun chainFor(w: Want, rate: Int): Chain? {
    val mode: Chain? = when (w.mode) {
        "8d" -> Eight(rate)
        "hall" -> Hall(rate, w)
        "water" -> Water(rate, w)
        "epic" -> Epic(rate, doseOf(w.epic, w.echoes))
        else -> null
    }
    if (!w.reverb || w.alone || w.mode == "epic") return mode
    val room = Reverb(rate, w)
    return if (mode == null) room else object : Chain {
        override fun run(l: FloatArray, r: FloatArray, n: Int, w: Want) {
            room.run(l, r, n, w)
            mode.run(l, r, n, w)
        }
    }
}

fun roomSeconds(size: Float) = 0.5f * 9f.pow(size)

private class Reverb(private val rate: Int, w: Want) : Chain {
    private class Tail(val sec: Float, val room: Room)

    private fun secOf(size: Float) = Math.round(roomSeconds(size) * 10) / 10f
    private var tail = secOf(w.size).let { Tail(it, Room(Rooms.big(rate, it), rate)) }
    private var old: Tail? = null
    private var fade = 1f
    @Volatile private var next: Tail? = null
    @Volatile private var asked = tail.sec
    private val waitL = Wait(rate, 0.1f)
    private val waitR = Wait(rate, 0.1f)
    private val toneL = Biquad(rate)
    private val toneR = Biquad(rate)
    private val thinL = Biquad(rate).set(Type.High, 170f)
    private val thinR = Biquad(rate).set(Type.High, 170f)
    private val bassL = Biquad(rate)
    private val bassR = Biquad(rate)
    private val dry = Level(rate, 0.06f, dryOf(w.size))
    private val wet = Level(rate, 0.06f, wetOf(w.size))
    private val a = Level(rate, 0.06f, w.size)
    private val pl = FloatArray(STEP)
    private val pr = FloatArray(STEP)
    private val ol = FloatArray(STEP)
    private val or = FloatArray(STEP)
    private var shaped = -1f

    private fun dryOf(a: Float) = (0.9f - 0.36f * a) * (1 - 0.2f * a)
    private fun wetOf(a: Float) = (0.6f + 0.9f * a) * (1 - 0.2f * a)

    override fun run(l: FloatArray, r: FloatArray, n: Int, w: Want) {
        val sec = secOf(Fx.restedSize)
        if (sec != asked) { // another length is another room, faded in over the old one
            asked = sec
            Fx.later { Tail(sec, Room(Rooms.big(rate, sec), rate)).let { if (sec == asked) next = it } }
        }
        if (old == null) next?.let { old = tail; tail = it; next = null; fade = 0f }
        val size = a.to(w.size)
        if (kotlin.math.abs(size - shaped) > 0.002f) {
            shaped = size
            toneL.set(Type.Low, 7600 - 2800 * size)
            toneR.set(Type.Low, 7600 - 2800 * size)
            bassL.set(Type.LowShelf, 110f, db = 2 * size * size)
            bassR.set(Type.LowShelf, 110f, db = 2 * size * size)
        }
        val before = 0.012f + 0.036f * size - tail.room.late // the room itself is that late already
        waitL.run(l, pl, n, before)
        waitR.run(r, pr, n, before)
        old?.let { o ->
            pl.copyInto(ol)
            pr.copyInto(or)
            o.room.run(ol, or, n)
        }
        tail.room.run(pl, pr, n)
        if (old != null) {
            fade = (fade + n / (rate * 0.5f)).coerceAtMost(1f)
            for (i in 0 until n) {
                pl[i] = pl[i] * fade + ol[i] * (1 - fade)
                pr[i] = pr[i] * fade + or[i] * (1 - fade)
            }
            if (fade >= 1f) old = null
        }
        toneL.run(pl, n)
        toneR.run(pr, n)
        thinL.run(pl, n)
        thinR.run(pr, n)
        val d = dry.to(dryOf(w.size))
        val v = wet.to(wetOf(w.size))
        for (i in 0 until n) {
            l[i] = l[i] * d + pl[i] * v
            r[i] = r[i] * d + pr[i] * v
        }
        bassL.run(l, n)
        bassR.run(r, n)
    }
}

/** Round the head once in nine seconds; behind it the sound is duller and softer. A little of a small room. */
private class Eight(private val rate: Int) : Chain {
    private var turn = 0.0
    private var grow = 0f // the circle opens in two and a half seconds
    private val dullL = Biquad(rate).set(Type.Low, 3800f, 0.6f)
    private val dullR = Biquad(rate).set(Type.Low, 3800f, 0.6f)
    private val room = Room(Rooms.small(rate, 0.8f, 0.3f, 0.75f), rate)
    private val bl = FloatArray(STEP)
    private val br = FloatArray(STEP)

    override fun run(l: FloatArray, r: FloatArray, n: Int, w: Want) {
        grow = (grow + n / (rate * 2.5f)).coerceAtMost(1f)
        val p = 0.9f * grow * sin(turn).toFloat()
        val c = cos(turn).toFloat()
        turn = (turn + 2 * PI * n / (9.0 * rate)) % (2 * PI)
        val a = (if (p <= 0f) p + 1f else p) * (PI.toFloat() / 2f)
        val gl = cos(a)
        val gr = sin(a)
        for (i in 0 until n) {
            val x = l[i]
            val y = r[i]
            l[i] = if (p <= 0f) x + y * gl else x * gl
            r[i] = if (p <= 0f) y * gr else y + x * gr
        }
        dullL.run(l, n, bl)
        dullR.run(r, n, br)
        val front = 0.42f + 0.4f * c
        val back = 0.32f - 0.3f * c
        for (i in 0 until n) {
            l[i] = l[i] * front + bl[i] * back
            r[i] = r[i] * front + br[i] * back
            bl[i] = l[i]
            br[i] = r[i]
        }
        room.run(bl, br, n)
        for (i in 0 until n) {
            l[i] += bl[i] * 0.12f
            r[i] += br[i] * 0.12f
        }
    }
}

/** The singer close in front, the band behind, in a room: works on the middle and the sides of the stereo picture. */
private class Hall(rate: Int, w: Want) : Chain {
    private val high = Array(2) { Biquad(rate).set(Type.High, 160f) }
    private val low = Array(2) { Biquad(rate).set(Type.Low, 160f) }
    private val presence = Biquad(rate).set(Type.Peak, 2800f, 0.9f, 2.5f)
    private val far = Biquad(rate).set(Type.HighShelf, 6000f, db = -3f)
    private val waitL = Wait(rate, 0.1f)
    private val waitR = Wait(rate, 0.1f)
    private val room = Room(Rooms.small(rate, 2.1f, 0.7f, 0.9f), rate)
    private val toneL = Biquad(rate).set(Type.Low, 6200f)
    private val toneR = Biquad(rate).set(Type.Low, 6200f)
    private fun vg(w: Want) = dB(-4 + 10 * w.voice)
    private fun mg(w: Want) = dB(-12 + 14 * w.music)
    private val voice = Level(rate, 0.04f, vg(w))
    private val music = Level(rate, 0.04f, mg(w))
    private val wet = Level(rate, 0.04f, 0.9f * w.echo)
    private val dry = Level(rate, 0.04f, 0.85f / max(1f, max(vg(w), mg(w))))
    private val mid = FloatArray(STEP)
    private val side = FloatArray(STEP)
    private val bass = FloatArray(STEP)
    private val sl = FloatArray(STEP)
    private val sr = FloatArray(STEP)

    override fun run(l: FloatArray, r: FloatArray, n: Int, w: Want) {
        val v = voice.to(vg(w))
        val m = music.to(mg(w))
        val e = wet.to(0.9f * w.echo)
        val d = dry.to(0.85f / max(1f, max(vg(w), mg(w))))
        for (i in 0 until n) {
            mid[i] = (l[i] + r[i]) * 0.5f
            side[i] = (l[i] - r[i]) * 0.5f
        }
        low[0].run(mid, n, bass)
        low[1].run(bass, n)
        for (f in high) f.run(mid, n)
        presence.run(mid, n)
        far.run(side, n)
        for (i in 0 until n) {
            val x = mid[i] * v
            val s = side[i] * m * 0.85f
            sl[i] = x * 0.4f + s
            sr[i] = x * 0.4f - s
            val c = x + bass[i] * m
            l[i] = (c + s) * d
            r[i] = (c - s) * d
        }
        waitL.run(sl, sl, n, 0.022f - room.late)
        waitR.run(sr, sr, n, 0.022f - room.late)
        room.run(sl, sr, n)
        toneL.run(sl, n)
        toneR.run(sr, n)
        for (i in 0 until n) {
            l[i] += sl[i] * e
            r[i] += sr[i] * e
        }
    }
}

/** Under water: the high notes go, more the deeper it is, in a slow swell. */
private class Water(private val rate: Int, w: Want) : Chain {
    private val a = Array(2) { Biquad(rate) }
    private val b = Array(2) { Biquad(rate) }
    private val body = Array(2) { Biquad(rate) }
    private val deep = Level(rate, 0.06f, w.depth)
    private var set = -1f
    private var turn = 0.0
    private val room = Room(Rooms.small(rate, 0.8f, 0.3f, 0.75f), rate)
    private val wl = FloatArray(STEP)
    private val wr = FloatArray(STEP)

    override fun run(l: FloatArray, r: FloatArray, n: Int, w: Want) {
        val d = deep.to(w.depth)
        if (kotlin.math.abs(d - set) > 0.001f) {
            set = d
            val f = 2600f * 0.1f.pow(d)
            for (i in 0..1) {
                a[i].set(Type.Low, f, 0.9f)
                b[i].set(Type.Low, f * 1.6f, 0.55f)
                body[i].set(Type.Peak, 220f, 0.8f, 1 + 3 * d)
            }
        }
        turn = (turn + 2 * PI * n / (6.0 * rate)) % (2 * PI)
        val g = 0.57f - 0.19f * d + (0.02f + 0.02f * d) * sin(turn).toFloat()
        for ((i, x) in arrayOf(l, r).withIndex()) {
            a[i].run(x, n)
            b[i].run(x, n)
            body[i].run(x, n)
        }
        for (i in 0 until n) {
            l[i] *= g
            r[i] *= g
            wl[i] = l[i]
            wr[i] = r[i]
        }
        room.run(wl, wr, n)
        val e = 0.1f + 0.16f * d
        for (i in 0 until n) {
            l[i] += wl[i] * e
            r[i] += wr[i] * e
        }
    }
}

private class Walls(val gap: Float, val times: Int, val fall: Float, val amp: Float)
private class Dose(val out: Float, val voice: Float, val side: Float, val behind: Float, val hall: Float, val send: Float, val sec: Float, val low: Float, val bite: Float, val echo: Walls? = null)

private fun doseOf(size: String, echoes: Int) = when {
    size == "epic" -> Dose(0.54f, 1.2f, 1.85f, 0.7f, 0.8f, 0.4f, 4f, 1.2f, 0.28f)
    echoes == 8 -> Dose(0.51f, 1f, 1.55f, 0.5f, 1.15f, 0.62f, 4.6f, 0.98f, 0.16f, Walls(0.27f, 8, 0.8f, 0.62f))
    echoes == 9 -> Dose(0.38f, 1f, 1.55f, 0.5f, 1.6f, 0.78f, 5.4f, 0.98f, 0.16f, Walls(0.31f, 9, 0.855f, 0.78f))
    else -> Dose(0.31f, 1f, 1.55f, 0.5f, 2f, 0.9f, 6f, 0.98f, 0.16f, Walls(0.35f, 10, 0.89f, 0.9f))
}

/** The singer in the middle, the band around, in a cinema (words thrown from wall to wall) or a grand hall. */
private class Epic(private val rate: Int, private val d: Dose) : Chain {
    private val high = Array(2) { Biquad(rate).set(Type.High, 150f) }
    private val low = Array(2) { Biquad(rate).set(Type.Low, 150f) }
    private val clear = Biquad(rate).set(Type.Peak, 3000f, 0.8f, 2f)
    private val biteHigh = Biquad(rate).set(Type.High, 90f)
    private val biteLow = Biquad(rate).set(Type.Low, 420f)
    private val thin = Biquad(rate).set(Type.High, 120f)
    private val dull = Biquad(rate).set(Type.Low, 4200f)
    private val behindL = Wait(rate, 0.05f)
    private val behindR = Wait(rate, 0.05f)
    private val preL = Wait(rate, 0.1f)
    private val preR = Wait(rate, 0.1f)
    private val room = Room(Rooms.big(rate, d.sec), rate)
    private val clean = Array(2) { Biquad(rate).set(Type.High, 200f) }
    private val soft = Array(2) { Biquad(rate).set(Type.Low, 6800f) }
    private val air = Array(2) { Biquad(rate).set(Type.HighShelf, 4500f, db = 3f) }
    private val far = d.echo?.let { e -> Array(e.times) { Wait(rate, e.gap * 1.1f) } }
    private val wall = d.echo?.let { e -> Array(e.times) { Biquad(rate).set(Type.Low, 5200f) } }
    private var hall = 0f // the hall opens in 0.6 seconds
    private val mid = FloatArray(STEP)
    private val side = FloatArray(STEP)
    private val bass = FloatArray(STEP)
    private val bite = FloatArray(STEP)
    private val back = FloatArray(STEP)
    private val bl = FloatArray(STEP)
    private val br = FloatArray(STEP)
    private val sl = FloatArray(STEP)
    private val sr = FloatArray(STEP)
    private val word = FloatArray(STEP)

    override fun run(l: FloatArray, r: FloatArray, n: Int, w: Want) {
        for (i in 0 until n) {
            mid[i] = (l[i] + r[i]) * 0.5f
            side[i] = (l[i] - r[i]) * 0.5f
        }
        low[0].run(mid, n, bass)
        low[1].run(bass, n)
        for (f in high) f.run(mid, n)
        for (i in 0 until n) {
            val x = (bass[i] * 2.2f).coerceIn(-1f, 1f) * 1.6f
            bite[i] = tanh(x + 0.35f * x * x) * 0.6f
        }
        biteHigh.run(bite, n)
        biteLow.run(bite, n)
        thin.run(side, n)
        dull.run(side, n, back)
        behindL.run(back, bl, n, 0.013f)
        behindR.run(back, br, n, 0.019f)
        mid.copyInto(word)
        for (i in 0 until n) {
            sl[i] = mid[i] * d.send + side[i] * d.side
            sr[i] = mid[i] * d.send - side[i] * d.side
        }
        clear.run(mid, n)
        for (i in 0 until n) {
            val c = mid[i] * d.voice + bass[i] * d.low + bite[i] * d.bite
            l[i] = c + side[i] * d.side + br[i] * d.behind
            r[i] = c - side[i] * d.side + bl[i] * d.behind
        }
        val e = d.echo
        if (e != null) {
            var amp = e.amp
            for (k in 0 until e.times) {
                far!![k].run(word, word, n, e.gap * if (k % 2 == 1) 0.93f else 1.06f)
                wall!![k].run(word, n)
                val near = if (k % 2 == 0) l else r
                val other = if (k % 2 == 0) r else l
                val send = if (k % 2 == 0) sl else sr
                for (i in 0 until n) {
                    near[i] += word[i] * amp
                    other[i] += word[i] * amp * 0.35f
                    send[i] += word[i] * amp
                }
                amp *= e.fall
            }
        }
        preL.run(sl, sl, n, 0.04f - room.late)
        preR.run(sr, sr, n, 0.04f - room.late)
        room.run(sl, sr, n)
        clean[0].run(sl, n)
        clean[1].run(sr, n)
        soft[0].run(sl, n)
        soft[1].run(sr, n)
        air[0].run(l, n)
        air[1].run(r, n)
        hall = (hall + n / (rate * 0.6f)).coerceAtMost(1f)
        val h = d.hall * hall
        for (i in 0 until n) {
            l[i] = (l[i] + sl[i] * h) * d.out
            r[i] = (r[i] + sr[i] * h) * d.out
        }
    }
}

/** Up to ten bands; levels glide, and the whole comes down by the highest one so nothing breaks. */
internal class Equal(private val rate: Int) {
    private val now = FloatArray(10)
    private val l = Array(10) { Biquad(rate) }
    private val r = Array(10) { Biquad(rate) }
    private val pre = Level(rate, 0.03f, 1f)
    private val k = 1f - kotlin.math.exp(-STEP / (rate * 0.03f))
    private var advanced: Boolean? = null

    /** False once all bands lie flat again. */
    var busy = false; private set

    fun run(x: FloatArray, y: FloatArray, n: Int, w: Want) {
        val off = w.flat || w.alone
        if (off && !busy) return
        busy = true
        val freqs = if (w.eqAdvanced) ADVANCED else SIMPLE
        val q = if (w.eqAdvanced) 1.4f else 0.9f
        val all = advanced != w.eqAdvanced
        advanced = w.eqAdvanced
        var peak = 0f
        var moving = false
        for (i in 0 until 10) {
            val to = if (off || i >= freqs.size) 0f else w.eq[i]
            peak = max(peak, to)
            val was = now[i]
            now[i] = if (kotlin.math.abs(to - was) < 0.02f) to else was + (to - was) * k
            if (now[i] != 0f) moving = true
            if (i < freqs.size) {
                if (all || now[i] != was) {
                    l[i].set(Type.Peak, freqs[i], q, now[i])
                    r[i].set(Type.Peak, freqs[i], q, now[i])
                }
                if (now[i] != 0f || was != 0f) {
                    l[i].run(x, n)
                    r[i].run(y, n)
                }
            }
        }
        val g = pre.to(dB(-peak))
        for (i in 0 until n) {
            x[i] *= g
            y[i] *= g
        }
        if (off && !moving && g > 0.999f) busy = false
    }

    companion object {
        val SIMPLE = floatArrayOf(60f, 150f, 400f, 1000f, 2400f, 15000f)
        val ADVANCED = floatArrayOf(31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f)
    }
}

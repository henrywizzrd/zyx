package com.henrywizzrd.zyx.android.play

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.link.picture
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.ui.Kept
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

fun itemOf(song: Song): MediaItem = MediaItem.Builder()
    .setMediaId(song.id)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(song.title)
            .setArtist(song.artist)
            .setArtworkUri(song.thumb?.let { Uri.parse(picture(it, 544)) })
            .setExtras(Bundle().apply { putInt("seconds", song.seconds); putString("thumb", song.thumb) })
            .build()
    )
    .build()

private fun songOf(item: MediaItem): Song {
    val m = item.mediaMetadata
    return Song(item.mediaId, m.title?.toString() ?: "—", m.artist?.toString().orEmpty(), m.extras?.getString("thumb"), m.extras?.getInt("seconds") ?: 0)
}

enum class Repeat { Off, All, One }

/** What is playing, for the screen. The player itself lives in PlaybackService. */
object Now {
    var song by mutableStateOf<Song?>(null); private set
    var playing by mutableStateOf(false); private set
    var loading by mutableStateOf(false); private set
    var failed by mutableStateOf(false); private set
    var shuffle by mutableStateOf(false); private set
    var repeat by mutableStateOf(Repeat.Off); private set
    var lengthMs by mutableLongStateOf(0L); private set
    /** Which side the next song comes in from: 1 right, -1 left. */
    var side by mutableIntStateOf(1); private set
    var cover by mutableStateOf<ImageBitmap?>(null); private set
    /** The cover as a few soft patches of colour, darkened: the background of the Classic player. */
    var haze by mutableStateOf<ImageBitmap?>(null); private set
    var tone by mutableStateOf(Color(0xFF26272D)); private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var app: Context
    private var player: MediaController? = null
    private var early: (() -> Unit)? = null // asked before the player was there
    private var art: Job? = null

    fun connect(context: Context) {
        app = context.applicationContext
        if (player != null) return
        val token = SessionToken(app, ComponentName(app, PlaybackService::class.java))
        val job = MediaController.Builder(app, token).buildAsync()
        job.addListener({
            runCatching { job.get() }
                .onSuccess {
                    player = it
                    it.addListener(Watch)
                    read(it)
                    early?.invoke()
                    early = null
                }
                .onFailure { e -> AppLog.add("music", "player not reachable: ${e.message} · play/Now.kt connect()") }
        }, app.mainExecutor)
    }

    fun play(list: List<Song>, at: Int) {
        val p = player
        if (p == null) {
            early = { play(list, at) }
            return
        }
        side = 1
        failed = false
        p.shuffleModeEnabled = false
        p.setMediaItems(list.map(::itemOf), at, 0L)
        p.prepare()
        p.play()
        Kept.heard(list[at])
    }

    fun toggle() = with { if (it.playWhenReady && it.playbackState != Player.STATE_IDLE) it.pause() else { if (it.playbackState == Player.STATE_IDLE) it.prepare(); it.play() } }
    fun next() = with { side = 1; it.seekToNextMediaItem(); it.play() }

    /** Back to the start of the song; within its first 3 seconds, to the song before. */
    fun previous() = with {
        if (it.currentPosition > 3000 || !it.hasPreviousMediaItem()) it.seekTo(0) else { side = -1; it.seekToPreviousMediaItem() }
        it.play()
    }

    fun seek(part: Float) = with { it.seekTo((part * lengthMs).toLong()) }
    fun toggleShuffle() = with { it.shuffleModeEnabled = !it.shuffleModeEnabled }
    fun turnRepeat() = with {
        it.repeatMode = when (repeat) {
            Repeat.Off -> Player.REPEAT_MODE_ALL
            Repeat.All -> Player.REPEAT_MODE_ONE
            Repeat.One -> Player.REPEAT_MODE_OFF
        }
    }

    var volume: Float
        get() = player?.volume ?: 1f
        set(v) = with { it.volume = v }

    /** Milliseconds into the song. Asked for by whoever draws the time; nothing is redrawn because of it otherwise. */
    fun atMs(): Long = player?.currentPosition?.coerceAtLeast(0) ?: 0L

    private inline fun with(work: (MediaController) -> Unit) {
        player?.let(work)
    }

    private object Watch : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = read(player)
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) side = 1
        }
    }

    private fun read(p: Player) {
        val item = p.currentMediaItem
        val now = item?.let(::songOf)
        if (now != song) {
            song = now
            paint(now)
        }
        playing = p.playWhenReady && p.playbackState != Player.STATE_ENDED && p.playerError == null
        loading = p.playWhenReady && p.playbackState == Player.STATE_BUFFERING
        failed = p.playerError != null && p.playbackState == Player.STATE_IDLE
        shuffle = p.shuffleModeEnabled
        repeat = when (p.repeatMode) {
            Player.REPEAT_MODE_ALL -> Repeat.All
            Player.REPEAT_MODE_ONE -> Repeat.One
            else -> Repeat.Off
        }
        lengthMs = if (p.duration != C.TIME_UNSET && p.duration > 0) p.duration else (now?.seconds ?: 0) * 1000L
    }

    private fun paint(song: Song?) {
        art?.cancel()
        val thumb = song?.thumb
        if (thumb == null) {
            cover = null
            haze = null
            return
        }
        art = scope.launch {
            val small = bitmap(picture(thumb, 120), 48, false)
            if (small != null) {
                val soft = withContext(Dispatchers.Default) { soften(small) }
                haze = soft.first.asImageBitmap()
                tone = Color(soft.second)
            }
            cover = bitmap(picture(thumb, 1000), 1000, true)?.asImageBitmap()
        }
    }

    private suspend fun bitmap(url: String, px: Int, hardware: Boolean): Bitmap? {
        val ask = ImageRequest.Builder(app).data(url).size(px).allowHardware(hardware).build()
        return (SingletonImageLoader.get(app).execute(ask) as? SuccessResult)?.image?.toBitmap()
    }

    /** 32 x 32 points, blurred three times and darkened once; stretched over the screen this costs one picture. */
    private fun soften(from: Bitmap): Pair<Bitmap, Int> {
        val n = 32
        val r = 5
        val px = IntArray(n * n)
        Bitmap.createScaledBitmap(from, n, n, true).copy(Bitmap.Config.ARGB_8888, false).getPixels(px, 0, n, 0, 0, n, n)
        var a = Array(3) { c -> FloatArray(n * n) { i -> ((px[i] shr (16 - 8 * c)) and 255).toFloat() } }
        repeat(3) {
            a = Array(3) { c -> pass(pass(a[c], n, r, true), n, r, false) }
        }
        val sum = FloatArray(3)
        for (i in px.indices) {
            var v = 0xFF
            for (c in 0..2) {
                val x = a[c][i] * 0.68f
                sum[c] += x
                v = (v shl 8) or x.toInt().coerceIn(0, 255)
            }
            px[i] = v
        }
        val mean = (0xFF shl 24) or ((sum[0] / px.size).toInt() shl 16) or ((sum[1] / px.size).toInt() shl 8) or (sum[2] / px.size).toInt()
        return Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888) to mean
    }

    private fun pass(v: FloatArray, n: Int, r: Int, across: Boolean): FloatArray {
        val out = FloatArray(v.size)
        for (y in 0 until n) for (x in 0 until n) {
            var s = 0f
            for (d in -r..r) {
                val k = ((if (across) x else y) + d).coerceIn(0, n - 1)
                s += if (across) v[y * n + k] else v[k * n + x]
            }
            out[y * n + x] = s / (2 * r + 1)
        }
        return out
    }
}

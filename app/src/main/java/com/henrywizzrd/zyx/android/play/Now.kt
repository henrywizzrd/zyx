package com.henrywizzrd.zyx.android.play

import com.henrywizzrd.zyx.android.link.People
import com.henrywizzrd.zyx.android.ui.Kept
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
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
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.link.picture
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.ui.say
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

internal fun songOf(item: MediaItem): Song {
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
    /** The colours of the Frame player. */
    var shades by mutableStateOf(Shades.None); private set

    /** The whole queue in playing order, and the place of the song playing. */
    var queue by mutableStateOf<List<Song>>(emptyList()); private set
    var index by mutableIntStateOf(0); private set
    private var order: List<String>? = null // the order before Shuffle, to go back to

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var app: Context
    private var player: MediaController? = null
    private var early: (() -> Unit)? = null // asked before the player was there
    private var art: Job? = null
    private var joining = false

    fun connect(context: Context) {
        app = context.applicationContext
        if (player != null || joining) return
        joining = true
        val token = SessionToken(app, ComponentName(app, PlaybackService::class.java))
        val job = MediaController.Builder(app, token).setListener(Gone).buildAsync()
        job.addListener({
            runCatching { job.get() }
                .onSuccess {
                    scope.launch {
                        bringBack(it)
                        joining = false
                        player = it
                        it.addListener(Watch)
                        line(it)
                        read(it)
                        early?.invoke()
                        early = null
                    }
                }
                .onFailure { e -> joining = false; AppLog.add("error", "player not reachable: ${e.message} · play/Now.kt connect()") }
        }, app.mainExecutor)
    }

    /** The songs of last time, paused where they were; no link is asked for until play is pressed. */
    private suspend fun bringBack(to: MediaController) {
        if (to.mediaItemCount > 0) return
        val last = Library.lastQueue() ?: return
        if (to.mediaItemCount == 0) to.setMediaItems(last.songs.map(::itemOf), last.index, last.at)
    }

    /** The system ended the player while the app was away: it is started again when it is needed. */
    private object Gone : MediaController.Listener {
        override fun onDisconnected(controller: MediaController) {
            if (player !== controller) return
            player = null
            playing = false
            loading = false
            AppLog.add("music", "player ended by the system · play/Now.kt onDisconnected()")
        }
    }

    fun keepPlace() {
        player?.let { if (it.mediaItemCount > 0) Library.keepPlace(it.currentPosition) }
    }

    fun play(list: List<Song>, at: Int) {
        if (Net.online) return start(list, at)
        // no network: the songs that are on the phone, from the one asked for on
        val can = list.filter { Downloads.has(it.id) }
        val from = list.drop(at).firstOrNull { Downloads.has(it.id) }?.let(can::indexOf) ?: 0
        if (can.isEmpty()) Toast.makeText(app, say("Không có mạng. Chỉ phát được bài đã tải", "You're offline. Only downloaded songs can play"), Toast.LENGTH_SHORT).show()
        else start(can, from)
    }

    private fun start(list: List<Song>, at: Int) = with { p ->
        side = 1
        failed = false
        shuffle = false
        order = null
        p.setMediaItems(list.map(::itemOf), at, 0L)
        p.prepare()
        p.play()
    }

    private fun start(p: MediaController) {
        if (p.playbackState == Player.STATE_IDLE) p.prepare() // after a failure, or a queue brought back
        p.play()
    }

    fun toggle() = with { if (it.playWhenReady && it.playbackState != Player.STATE_IDLE) it.pause() else start(it) }
    fun next() = with { side = 1; it.seekToNextMediaItem(); start(it) }

    /** Back to the start of the song; within its first 3 seconds, to the song before. */
    fun previous() = with {
        if (it.currentPosition > 3000 || !it.hasPreviousMediaItem()) it.seekTo(0) else { side = -1; it.seekToPreviousMediaItem() }
        start(it)
    }

    fun seekTo(ms: Long) = with { it.seekTo(ms) }
    fun pause() = with { it.pause() }

    /** While a lyric tool is open the song does not move on to the next one. */
    fun stay(on: Boolean) = with {
        if (on) {
            before = it.repeatMode
            it.repeatMode = Player.REPEAT_MODE_ONE
        } else before?.let { was -> it.repeatMode = was; before = null }
    }
    private var before: Int? = null

    fun seek(part: Float) = with { it.seekTo((part * lengthMs).toLong()) }

    /** The songs still to come are really put in another order, so the queue on the screen is the one that plays. */
    fun toggleShuffle() = with { p ->
        val from = p.currentMediaItemIndex + 1
        val coming = (from until p.mediaItemCount).map(p::getMediaItemAt)
        shuffle = !shuffle
        val next = if (shuffle) {
            order = coming.map { it.mediaId }
            coming.shuffled()
        } else {
            val was = order.orEmpty()
            order = null
            coming.sortedBy { item -> was.indexOf(item.mediaId).let { if (it < 0) Int.MAX_VALUE else it } }
        }
        if (coming.size > 1) {
            p.removeMediaItems(from, p.mediaItemCount)
            p.addMediaItems(from, next)
        }
    }

    fun jump(at: Int) = with { side = if (at < index) -1 else 1; it.seekTo(at, 0L); start(it) }
    fun remove(at: Int) = with { it.removeMediaItem(at) }
    fun move(from: Int, to: Int) = with { if (from != to) it.moveMediaItem(from, to) }
    fun playNext(song: Song) = with { if (it.mediaItemCount == 0) play(listOf(song), 0) else it.addMediaItem(it.currentMediaItemIndex + 1, itemOf(song)) }
    fun addLast(song: Song) = with { if (it.mediaItemCount == 0) play(listOf(song), 0) else it.addMediaItem(itemOf(song)) }
    fun addAll(songs: List<Song>) = with { if (it.mediaItemCount == 0) play(songs, 0) else it.addMediaItems(songs.map(::itemOf)) }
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

    private fun with(work: (MediaController) -> Unit) {
        val p = player
        if (p != null) return work(p)
        early = { player?.let(work) }
        if (::app.isInitialized) connect(app)
    }

    private object Watch : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            if (events.contains(Player.EVENT_TIMELINE_CHANGED)) line(player)
            read(player)
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO || Fx.rise > 0f) side = 1
        }
    }

    private fun line(p: Player) {
        queue = (0 until p.mediaItemCount).map { songOf(p.getMediaItemAt(it)) }
    }

    private var told: Pair<String?, Boolean>? = null
    private fun read(p: Player) {
        index = p.currentMediaItemIndex
        val item = p.currentMediaItem
        val now = item?.let(::songOf)
        if (now != song) {
            song = now
            paint(now)
        }
        playing = p.playWhenReady && p.playbackState != Player.STATE_ENDED && p.playerError == null
        loading = p.playWhenReady && p.playbackState == Player.STATE_BUFFERING
        val state = now?.id to playing
        if (state != told) {
            told = state
            People.tell(now, playing, Kept.shown && !Kept.paused)
        }
        failed = p.playerError != null && p.playbackState == Player.STATE_IDLE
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
            shades = Shades.None
            return
        }
        art = scope.launch {
            val small = bitmap(Downloads.picture(thumb, 120), 48, false)
            if (small != null) {
                val soft = withContext(Dispatchers.Default) { soften(small) }
                haze = soft.first.asImageBitmap()
                tone = Color(soft.second)
                shades = withContext(Dispatchers.Default) { Shades.from(small) }
            }
            cover = bitmap(Downloads.picture(thumb, 1000), 1000, true)?.asImageBitmap()
        }
    }

    /** Any picture, the right way up, about [px] points large. */
    internal suspend fun bitmap(context: Context, from: Any, px: Int): Bitmap? =
        (SingletonImageLoader.get(context).execute(ImageRequest.Builder(context).data(from).size(px).allowHardware(false).build()) as? SuccessResult)?.image?.toBitmap()

    /** Starts the song that is there, for a press on the widget while the player was gone. */
    fun begin() = with { if (!it.playWhenReady || it.playbackState == Player.STATE_IDLE) start(it) }

    internal suspend fun bitmap(from: Any, px: Int, hardware: Boolean): Bitmap? {
        val ask = ImageRequest.Builder(app).data(from).size(px).allowHardware(hardware).build()
        return (SingletonImageLoader.get(app).execute(ask) as? SuccessResult)?.image?.toBitmap()
    }

    /** A cover as soft patches of its colours, for behind a page. */
    suspend fun soft(thumb: String): ImageBitmap? = bitmap(Downloads.picture(thumb, 120), 48, false)?.let { small -> withContext(Dispatchers.Default) { soften(small).first.asImageBitmap() } }

    /** 32 x 32 points, blurred three times and darkened once; stretched over the screen this costs one picture. */
    internal fun soften(from: Bitmap): Pair<Bitmap, Int> {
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

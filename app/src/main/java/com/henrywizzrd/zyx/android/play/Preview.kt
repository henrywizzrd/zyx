package com.henrywizzrd.zyx.android.play

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.henrywizzrd.zyx.android.link.Links
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CancellationException

/** Plays one song beside the queue, in the popup that asks for it; what was playing waits and goes on afterwards (ZYX Lab, src/music/previewPlayer.ts). */
class Preview(private val context: Context) {
    private var player: ExoPlayer? = null
    private var held = false
    var id by mutableStateOf<String?>(null); private set
    var loading by mutableStateOf(false); private set
    var playing by mutableStateOf(false); private set
    var bad by mutableStateOf<String?>(null); private set
    var atMs by mutableLongStateOf(0L); private set

    suspend fun hear(song: String) {
        bad = null
        if (id == song && !loading) {
            player?.let { if (it.isPlaying) it.pause() else it.play() }
            return
        }
        if (Now.playing) {
            held = true
            Now.toggle()
        }
        player?.stop()
        id = song
        loading = true
        atMs = 0
        try {
            val file = Downloads.file(song)
            val from = if (file != null) Uri.fromFile(file) else Uri.parse(Links.get(song))
            if (id != song) return
            val p = player ?: ExoPlayer.Builder(context).build().also { it.addListener(Watch); player = it }
            p.setMediaItem(MediaItem.fromUri(from))
            p.prepare()
            p.play()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (id == song) fail(song, e)
        }
    }

    fun tick() {
        player?.let { if (it.isPlaying) atMs = it.currentPosition }
    }

    fun stop() {
        player?.release()
        player = null
        id = null
        playing = false
        loading = false
        if (held && !Now.playing) Now.toggle()
        held = false
    }

    private fun fail(song: String, e: Exception) {
        AppLog.add("music", "preview of $song failed: ${e.message?.take(160)} · play/Preview.kt")
        id = null
        loading = false
        playing = false
        bad = song
    }

    private val Watch = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            playing = isPlaying
            if (isPlaying) loading = false
        }

        override fun onPlaybackStateChanged(state: Int) {
            if (state == Player.STATE_ENDED) id = null
        }

        override fun onPlayerError(error: PlaybackException) {
            id?.let { fail(it, error) }
        }
    }
}

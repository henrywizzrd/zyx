package com.henrywizzrd.zyx.android.play

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.henrywizzrd.zyx.android.AppActivity
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Engine
import com.henrywizzrd.zyx.android.link.LinkError
import com.henrywizzrd.zyx.android.link.Links
import com.henrywizzrd.zyx.android.link.Net
import com.henrywizzrd.zyx.android.log.AppLog
import com.henrywizzrd.zyx.android.ui.Kept
import com.henrywizzrd.zyx.android.widget.Widgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.IOException

/** Plays the music, also while the app is closed, and feeds the notification and the lock screen. */
@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var session: MediaSession? = null
    private var again: String? = null // the song already tried a second time with a new link
    private var radio: Job? = null
    private var radioFor: String? = null

    override fun onCreate() {
        super.onCreate()
        val http = DefaultHttpDataSource.Factory().setConnectTimeoutMs(15_000).setReadTimeoutMs(15_000).setAllowCrossProtocolRedirects(true)
        // The queue holds song ids. The link is looked up when the player opens the song, on the player's loading thread
        val source = ResolvingDataSource.Factory(DefaultDataSource.Factory(this, http)) { spec ->
            if (spec.uri.scheme != SCHEME) return@Factory spec
            val id = spec.uri.lastPathSegment ?: throw IOException("No song id")
            Downloads.file(id)?.let { return@Factory spec.withUri(Uri.fromFile(it)) }
            val url = try {
                runBlocking { Links.get(id) }
            } catch (e: InterruptedException) {
                throw java.io.InterruptedIOException()
            } catch (e: IOException) {
                throw e
            } catch (e: Exception) {
                throw IOException(e.message, e)
            }
            spec.withUri(Uri.parse(url))
        }
        val sound = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(context: Context, enableFloatOutput: Boolean, enableAudioOutputPlaybackParams: Boolean): AudioSink =
                DefaultAudioSink.Builder(context).setAudioProcessors(arrayOf<AudioProcessor>(Space())).build()
        }
        val music = AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build()
        val player = ExoPlayer.Builder(this, sound)
            .setMediaSourceFactory(DefaultMediaSourceFactory(source).setLoadErrorHandlingPolicy(Patience))
            .setAudioAttributes(music, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
        // the file holds a picture too: never decode it
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true).build()
        val watch = Watch(player)
        player.addListener(watch)
        refill = { radioFor = null; watch.refill() }
        Fx.player = player
        Blend(player, scope) {
            ExoPlayer.Builder(this).setMediaSourceFactory(DefaultMediaSourceFactory(source).setLoadErrorHandlingPolicy(Patience)).setAudioAttributes(music, false).build()
                .also { it.trackSelectionParameters = it.trackSelectionParameters.buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true).build() }
        }
        val open = PendingIntent.getActivity(this, 0, Intent(this, AppActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        session = MediaSession.Builder(this, player).setSessionActivity(open).setCallback(Fill).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onDestroy() {
        scope.cancel()
        refill = null
        Fx.player = null
        Widgets.refresh(this)
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }

    /** A song sent by the screen arrives without its address: put it back. */
    private object Fill : MediaSession.Callback {
        override fun onAddMediaItems(mediaSession: MediaSession, controller: MediaSession.ControllerInfo, mediaItems: List<MediaItem>): ListenableFuture<List<MediaItem>> =
            Futures.immediateFuture(mediaItems.map(::playable))
    }

    /** YouTube's "no" is final: the link code has already tried every way with a new session. Only a bad network is tried again. */
    private object Patience : DefaultLoadErrorHandlingPolicy() {
        override fun getRetryDelayMsFor(info: LoadErrorHandlingPolicy.LoadErrorInfo): Long =
            if (refusal(info.exception) != null) C.TIME_UNSET else super.getRetryDelayMsFor(info)
    }

    private inner class Watch(private val player: ExoPlayer) : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            if (events.containsAny(Player.EVENT_MEDIA_ITEM_TRANSITION, Player.EVENT_PLAY_WHEN_READY_CHANGED, Player.EVENT_PLAYBACK_STATE_CHANGED)) Widgets.refresh(this@PlaybackService)
        }

        private var counted = false // this play is in the history

        private fun count() {
            val item = player.currentMediaItem ?: return
            if (counted) return
            counted = true
            if (!Kept.paused) Library.heard(songOf(item))
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) count() else Library.keepPlace(player.currentPosition)
        }

        override fun onPositionDiscontinuity(oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int) {
            val id = oldPosition.mediaItem?.mediaId ?: return
            if (reason == Player.DISCONTINUITY_REASON_AUTO_TRANSITION || oldPosition.mediaItemIndex != newPosition.mediaItemIndex) Library.listened(id, oldPosition.positionMs / 1000)
        }

        override fun onTimelineChanged(timeline: Timeline, reason: Int) {
            if (reason == Player.TIMELINE_CHANGE_REASON_PLAYLIST_CHANGED) keep()
        }

        private fun keep() {
            if (player.mediaItemCount == 0) return
            Library.keepQueue((0 until player.mediaItemCount).map { songOf(player.getMediaItemAt(it)) }, player.currentMediaItemIndex, player.currentPosition.coerceAtLeast(0))
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            counted = false
            val id = mediaItem?.mediaId ?: return
            AppLog.add("music", "song $id, reason $reason · play/PlaybackService.kt")
            if (player.isPlaying) count()
            if (reason != Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED) keep()
            if (Fx.sleepAtEnd && reason == Player.MEDIA_ITEM_TRANSITION_REASON_SEEK) Fx.wake() // moved on by hand
            refill()
        }

        fun refill() {
            if (player.playbackState == Player.STATE_IDLE) return // a queue brought back: nothing is asked for yet
            val id = player.currentMediaItem?.mediaId ?: return
            if (player.currentMediaItemIndex >= player.mediaItemCount - 1 && Kept.autoplay) addRadio(id) else ahead()
        }

        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            if (reason == Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM) Fx.wake()
        }

        override fun onPlaybackStateChanged(state: Int) {
            if (state == Player.STATE_READY) {
                again = null
                refill()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val id = player.currentMediaItem?.mediaId ?: return
            AppLog.add("music", "song $id failed: ${error.errorCodeName} ${error.cause?.message?.take(300)} · play/PlaybackService.kt")
            if (!Net.online && Downloads.file(id) == null) {
                // no network: on with the next song that is on the phone
                val next = (player.currentMediaItemIndex + 1 until player.mediaItemCount).firstOrNull { Downloads.file(player.getMediaItemAt(it).mediaId) != null } ?: return
                player.seekTo(next, 0L)
                player.prepare()
                return
            }
            Links.forget(id)
            val no = refusal(error)
            if (no != null) {
                // gone from YouTube: go on with the next song. Any other refusal would meet the next song too
                if (no.unavailable && player.hasNextMediaItem()) {
                    player.seekToNextMediaItem()
                    player.prepare()
                }
                return
            }
            if (again == id) return
            again = id
            player.prepare() // once more, with a new link
        }

        private fun ahead() {
            if (player.playbackState != Player.STATE_READY) return // one song at a time while links are hard to get
            val next = player.nextMediaItemIndex
            val id = if (next != C.INDEX_UNSET) player.getMediaItemAt(next).mediaId else return
            if (!Downloads.has(id)) Links.ahead(id)
        }

        /** The last song of the queue: go on with songs like it. */
        private fun addRadio(id: String) {
            if (radioFor == id || !Net.online) return
            radioFor = id
            radio?.cancel()
            radio = scope.launch {
                runCatching { Engine.upNext(id) }
                    .onSuccess { songs ->
                        if (player.currentMediaItem?.mediaId != id) return@onSuccess
                        val have = (0 until player.mediaItemCount).map { player.getMediaItemAt(it).mediaId }.toSet()
                        val more = songs.filter { it.id !in have }.take(25)
                        player.addMediaItems(more.map { playable(itemOf(it)) })
                        AppLog.add("music", "radio: ${more.size} songs added · play/PlaybackService.kt")
                        ahead()
                    }
                    .onFailure { radioFor = null; AppLog.add("music", "radio failed: ${it.message?.take(200)} · play/PlaybackService.kt") }
            }
        }
    }

    companion object {
        const val SCHEME = "zyx"

        /** Asks for more songs like the last one, when Autoplay is switched on at the end of the queue. */
        var refill: (() -> Unit)? = null
            private set

        private fun refusal(e: Throwable?): LinkError? = generateSequence(e) { it.cause }.filterIsInstance<LinkError>().firstOrNull()
        private fun playable(item: MediaItem): MediaItem = item.buildUpon().setUri("$SCHEME://song/${item.mediaId}").build()
    }
}

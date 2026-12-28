package com.henrywizzrd.zyx.android.ui

import androidx.compose.runtime.Composable
import com.henrywizzrd.zyx.android.link.LyricEdits
import com.henrywizzrd.zyx.android.link.Song
import com.henrywizzrd.zyx.android.play.Now

/** The two lyric tools in a song's menu, offered on the song that is on (ZYX Lab: ActionSheet.tsx). */
@Composable
fun LyricRows(song: Song, close: Close) {
    if (Now.song?.id != song.id) return
    val edit = LyricEdits.edit(song.id)
    fun go(kind: String) {
        val dark = Sheet.up
        close.then { LyricTool.open(kind, song, dark) }
    }
    PopRow(say("Sửa lời", "Edit lyrics"), if (edit?.lines != null) say("Đã sửa", "Edited") else null) { go("edit") }
    PopRow(say("Canh giờ lời", "Lyrics timing"), edit?.off?.takeIf { it != 0.0 }?.let { "${signed(it)} ${say("giây", "s")}" }) { go("time") }
}

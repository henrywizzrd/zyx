package com.henrywizzrd.zyx.android.play

import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.TransferListener
import com.henrywizzrd.zyx.android.log.AppLog
import java.io.IOException
import kotlin.math.min

/**
 * Reads a song in pieces, each asked for with its first and last byte.
 * YouTube's music server answers 403 when the whole file is asked for at once (seen in ZYX Lab too: src/data/rangeDownload.ts).
 */
@OptIn(UnstableApi::class)
class Pieces(private val http: HttpDataSource) : DataSource {
    class Factory(private val http: HttpDataSource.Factory) : DataSource.Factory {
        override fun createDataSource(): DataSource = Pieces(http.createDataSource())
    }

    private var spec: DataSpec? = null
    private var at = 0L // the next byte to read
    private var end = UNKNOWN // the byte after the last one wanted
    private var pieceEnd = 0L

    override fun addTransferListener(listener: TransferListener) = http.addTransferListener(listener)

    override fun open(dataSpec: DataSpec): Long {
        spec = dataSpec
        at = dataSpec.position
        end = if (dataSpec.length == C.LENGTH_UNSET.toLong()) UNKNOWN else at + dataSpec.length
        piece()
        return if (end == UNKNOWN) C.LENGTH_UNSET.toLong() else end - at
    }

    private fun piece() {
        val whole = spec ?: throw IOException("Not open")
        pieceEnd = if (end == UNKNOWN) at + SIZE else min(at + SIZE, end)
        try {
            http.open(whole.buildUpon().setPosition(at).setLength(pieceEnd - at).build())
        } catch (e: HttpDataSource.InvalidResponseCodeException) {
            AppLog.add("music", "bytes $at-${pieceEnd - 1} refused: HTTP ${e.responseCode} · play/Pieces.kt piece()")
            throw e
        }
        // "Content-Range: bytes 0-999999/4012345": the size of the whole file
        val size = http.responseHeaders.entries.firstOrNull { it.key.equals("Content-Range", ignoreCase = true) }
            ?.value?.firstOrNull()?.substringAfter('/', "")?.toLongOrNull() ?: return
        end = if (end == UNKNOWN) size else min(end, size)
        pieceEnd = min(pieceEnd, end)
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (at >= end) return C.RESULT_END_OF_INPUT
        if (at >= pieceEnd) {
            http.close()
            piece()
        }
        val n = http.read(buffer, offset, min(length.toLong(), pieceEnd - at).toInt())
        if (n == C.RESULT_END_OF_INPUT) {
            if (end == UNKNOWN) return n // a server that does not say the size: this was the last piece
            throw IOException("The connection ended at byte $at of $end")
        }
        at += n
        return n
    }

    override fun getUri(): Uri? = http.uri

    override fun getResponseHeaders(): Map<String, List<String>> = http.responseHeaders

    override fun close() {
        spec = null
        http.close()
    }

    private companion object {
        const val SIZE = 1_000_000L // about a minute of music
        const val UNKNOWN = Long.MAX_VALUE
    }
}

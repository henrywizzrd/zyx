package com.henrywizzrd.zyx.android.link

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.OffsetDateTime
import kotlin.math.pow

@Immutable
data class Author(val name: String, val tag: String, val avatar: String?, val color: Long)

/** What a post carries: a song plays, a list or an artist has no page in this app yet. */
@Immutable
data class Attached(val kind: String, val title: String, val sub: String, val thumb: String?, val song: Song?, val liked: Boolean)

@Immutable
data class Post(val id: String, val text: String, val attached: Attached?, val at: Long, val itemAt: Long, val likes: Int, val comments: Int, val reposts: Int, val repostedBy: String?, val author: Author) {
    val key get() = "$id:${repostedBy.orEmpty()}"
}

@Immutable
data class Comment(val id: String, val text: String, val at: Long, val author: Author)

/** Posts of everyone, read only (ZYX Lab: src/data/community.ts, src/components/FeedList.tsx). */
object Feed {
    const val PAGE = 20

    private fun JSONObject.text(k: String): String? = if (isNull(k)) null else optString(k).ifEmpty { null }
    private fun JSONObject.time(k: String): Long? = text(k)?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.recoverCatching { _ -> Instant.parse(it) }.getOrNull()?.toEpochMilli() }
    private fun web(url: String?) = url?.takeIf { it.startsWith("http") } // a path on somebody else's phone shows nothing here
    private fun color(hex: String?): Long = hex?.removePrefix("#")?.takeIf { it.length == 6 }?.toLongOrNull(16)?.or(0xFF000000) ?: 0xFF8E6CF0
    private fun author(o: JSONObject) = Author(o.text("display_name") ?: "ZYX", o.text("tag").orEmpty(), web(o.text("avatar_url")), color(o.text("avatar_color")))

    private fun attached(o: JSONObject): Attached {
        val kind = o.text("kind") ?: "playlist"
        val song = if (kind == "song") o.optJSONObject("track")?.let(::songOf)?.let { it.copy(thumb = web(it.thumb)) } else null
        return Attached(kind, o.text("title").orEmpty(), o.text("subtitle").orEmpty(), web(o.text("thumb")) ?: song?.thumb, song, o.text("source") == "liked")
    }

    suspend fun posts(before: Long? = null): List<Post> = withContext(Dispatchers.IO) {
        val ask = JSONObject().put("p_user", JSONObject.NULL).put("p_before", before?.let { Instant.ofEpochMilli(it).toString() } ?: JSONObject.NULL).put("p_limit", PAGE)
        val rows = JSONArray(Server.ask("rpc/post_rows", ask.toString()))
        val list = (0 until rows.length()).map { rows.getJSONObject(it) }.map { o ->
            val at = o.time("created_at") ?: 0L
            Post(
                o.getString("id"), o.text("body").orEmpty(), o.optJSONObject("attach")?.let(::attached), at, o.time("item_time") ?: at,
                o.optInt("likes"), o.optInt("comments"), o.optInt("reposts"), if (o.isNull("reposter_id")) null else o.text("reposter_name") ?: "ZYX", author(o),
            )
        }
        // posts people reacted to first, softened by age
        val now = System.currentTimeMillis()
        list.sortedByDescending { p -> (1 + p.likes + 2 * p.comments + 1.5 * p.reposts) / (((now - p.itemAt).coerceAtLeast(0) / 3_600_000.0) + 2).pow(1.2) }
    }

    suspend fun comments(post: String): List<Comment> = withContext(Dispatchers.IO) {
        val rows = JSONArray(Server.ask("rpc/comment_rows", JSONObject().put("p_post", post).toString()))
        (0 until rows.length()).map { rows.getJSONObject(it) }.map { Comment(it.getString("id"), it.text("body").orEmpty(), it.time("created_at") ?: 0L, author(it)) }
    }
}

package com.henrywizzrd.zyx.android.link

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.io.IOException
import java.net.URLEncoder
import java.time.Instant
import java.time.OffsetDateTime
import kotlin.math.pow

@Immutable
data class Author(val id: String, val name: String, val tag: String, val avatar: String?, val color: Long)

/** What a post carries. [source] says where it lives: "yt", "shared" (a public ZYX playlist), "local" (a phone of [owner]) or "liked". */
@Immutable
data class Attached(val kind: String, val id: String, val title: String, val sub: String, val thumb: String?, val song: Song?, val source: String, val owner: String?)

@Immutable
data class Post(
    val id: String, val text: String, val attached: Attached?, val at: Long, val itemAt: Long, val likes: Int, val comments: Int, val reposts: Int, val repostedBy: String?, val author: Author,
    val liked: Boolean = false, val reposted: Boolean = false,
) {
    val key get() = "$id:${repostedBy.orEmpty()}"
}

@Immutable
data class Comment(val id: String, val text: String, val at: Long, val author: Author, val parent: String? = null, val likes: Int = 0, val liked: Boolean = false)

/** Somebody the listener follows, with what they posted in the last 24 hours. */
@Immutable
data class Poster(val who: Author, val posts: List<Post>)

/** The posts of ZYX (ZYX Lab: src/data/community.ts). Everyone may read; the rest is for who is signed in. */
object Feed {
    const val PAGE = 20

    private fun JSONObject.time(k: String): Long? = text(k)?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.recoverCatching { _ -> Instant.parse(it) }.getOrNull()?.toEpochMilli() }
    private fun web(url: String?) = url?.takeIf { it.startsWith("http") } // a path on somebody else's phone shows nothing here
    private fun color(hex: String?): Long = hex?.removePrefix("#")?.takeIf { it.length == 6 }?.toLongOrNull(16)?.or(0xFF000000) ?: 0xFF8E6CF0
    internal fun timeOf(o: JSONObject, k: String): Long? = o.time(k)
    internal fun author(o: JSONObject, id: String = "user_id") = Author(o.text(id).orEmpty(), o.text("display_name") ?: "ZYX", o.text("tag").orEmpty(), web(o.text("avatar_url")), color(o.text("avatar_color")))
    private fun rows(json: String) = JSONArray(json).let { a -> (0 until a.length()).map { a.getJSONObject(it) } }

    private fun attached(o: JSONObject): Attached {
        val kind = o.text("kind") ?: "playlist"
        val song = if (kind == "song") o.optJSONObject("track")?.let(::songOf)?.let { it.copy(thumb = web(it.thumb)) } else null
        return Attached(kind, o.text("id").orEmpty(), o.text("title").orEmpty(), o.text("subtitle").orEmpty(), web(o.text("thumb")) ?: song?.thumb, song, o.text("source") ?: "yt", o.text("ownerId"))
    }

    private fun post(o: JSONObject): Post {
        val at = o.time("created_at") ?: 0L
        return Post(
            o.getString("id"), o.text("body").orEmpty(), o.optJSONObject("attach")?.let(::attached), at, o.time("item_time") ?: at,
            o.optInt("likes"), o.optInt("comments"), o.optInt("reposts"), if (o.isNull("reposter_id")) null else o.text("reposter_name") ?: "ZYX", author(o),
            o.optBoolean("liked"), o.optBoolean("reposted"),
        )
    }

    /** A post as [post] reads it, for what stays on the phone. */
    fun json(p: Post): JSONObject = JSONObject().put("id", p.id).put("body", p.text).put("created_at", Instant.ofEpochMilli(p.at).toString()).put("item_time", Instant.ofEpochMilli(p.itemAt).toString())
        .put("likes", p.likes).put("comments", p.comments).put("reposts", p.reposts).put("liked", p.liked).put("reposted", p.reposted).put("reposter_id", JSONObject.NULL)
        .put("user_id", p.author.id).put("display_name", p.author.name).put("tag", p.author.tag).put("avatar_url", p.author.avatar ?: JSONObject.NULL).put("avatar_color", "#%06X".format(p.author.color and 0xFFFFFF))
        .put("attach", p.attached?.let { a -> JSONObject().put("kind", a.kind).put("id", a.id).put("title", a.title).put("subtitle", a.sub).put("thumb", a.thumb ?: JSONObject.NULL).put("source", a.source).put("ownerId", a.owner ?: JSONObject.NULL).put("track", a.song?.json() ?: JSONObject.NULL) } ?: JSONObject.NULL)
    fun of(o: JSONObject): Post = post(o)

    /** A page of everyone's posts as the server has them, newest first; whoever is in [who] only, when it is given. */
    suspend fun page(before: Long?, limit: Int): List<Post> = withContext(Dispatchers.IO) { read(null, before, limit, Account.key()) }

    /** Ids of those the listener follows. */
    suspend fun following(): Set<String> = withContext(Dispatchers.IO) {
        val me = Account.me ?: return@withContext emptySet()
        rows(Server.ask("follows?follower=eq.${me.id}&select=followee&limit=300", null, Account.key())).mapTo(HashSet()) { it.getString("followee") }
    }

    /** The first song of a playlist somebody shares. */
    suspend fun firstOf(shared: String): Song? = withContext(Dispatchers.IO) { rows(Server.ask("shared_playlists?id=eq.$shared&select=tracks")).firstOrNull()?.let { songsOf(it.optJSONArray("tracks")).firstOrNull() } }

    private fun read(user: String?, before: Long?, limit: Int, key: String?, again: Boolean = false): List<Post> {
        val ask = JSONObject().put("p_user", user ?: JSONObject.NULL).put("p_before", before?.let { Instant.ofEpochMilli(it).toString() } ?: JSONObject.NULL).put("p_limit", limit)
        if (again) ask.put("p_mode", "reposts")
        return rows(Server.ask("rpc/post_rows", ask.toString(), key)).map(::post)
    }

    suspend fun posts(before: Long? = null): List<Post> = withContext(Dispatchers.IO) {
        // posts people reacted to first, softened by age
        val now = System.currentTimeMillis()
        read(null, before, PAGE, Account.key()).sortedByDescending { p -> (1 + p.likes + 2 * p.comments + 1.5 * p.reposts) / (((now - p.itemAt).coerceAtLeast(0) / 3_600_000.0) + 2).pow(1.2) }
    }

    /** What one person posted, or ([again]) posted of others. */
    suspend fun of(user: String, again: Boolean = false): List<Post> = withContext(Dispatchers.IO) { read(user, null, 30, Account.key(), again) }

    /** Takes a post of one's own away. */
    suspend fun remove(post: String) {
        val key = Account.key() ?: throw IOException("not signed in")
        withContext(Dispatchers.IO) { Server.drop("posts?id=eq.$post", key) }
    }

    suspend fun followed(): List<Poster> = withContext(Dispatchers.IO) {
        val me = Account.me ?: return@withContext emptyList()
        val key = Account.key()
        val since = System.currentTimeMillis() - 86_400_000L
        val ids = rows(Server.ask("follows?follower=eq.${me.id}&select=followee&order=created_at.desc&limit=30", null, key)).map { it.getString("followee") }
        coroutineScope {
            ids.map { id -> async { runCatching { read(id, null, 8, key) }.getOrDefault(emptyList()).filter { it.repostedBy == null && it.at >= since } } }.awaitAll()
        }.filter { it.isNotEmpty() }.map { Poster(it[0].author, it) }.sortedByDescending { it.posts[0].at }
    }

    /** The public copy of a playlist that lives on somebody's phone: its id and cover. */
    suspend fun sharedCopy(owner: String, local: String): Pair<String, String?>? = withContext(Dispatchers.IO) {
        rows(Server.ask("shared_playlists?user_id=eq.$owner&local_id=eq.${URLEncoder.encode(local, "UTF-8")}&select=id,cover_url&limit=1")).firstOrNull()?.let { it.getString("id") to web(it.text("cover_url")) }
    }

    suspend fun like(post: String, on: Boolean) = mark("post_likes", "post_id", post, on)
    suspend fun repost(post: String, on: Boolean) = mark("reposts", "post_id", post, on)
    suspend fun likeComment(id: String, on: Boolean) = mark("comment_likes", "comment_id", id, on)

    private suspend fun mark(table: String, column: String, id: String, on: Boolean) {
        val me = Account.me ?: throw IOException("not signed in")
        val key = Account.key() ?: throw IOException("not signed in")
        withContext(Dispatchers.IO) { if (on) Server.insert(table, JSONObject().put(column, id).toString(), key) else Server.drop("$table?$column=eq.$id&user_id=eq.${me.id}", key) }
    }

    suspend fun publish(text: String, it: Attached?) {
        val key = Account.key() ?: throw IOException("not signed in")
        val with = it?.let { a ->
            JSONObject().put("kind", a.kind).put("id", a.id).put("title", a.title).put("subtitle", a.sub).put("thumb", web(a.thumb)).put("source", a.source).apply {
                if (a.owner != null) put("ownerId", a.owner)
                if (a.song != null) put("track", a.song.json().put("color", "#5B3CC4"))
            }
        }
        val row = JSONObject().put("body", text.trim().take(500)).put("attach", with ?: JSONObject.NULL).put("created_at", Instant.now().toString())
        withContext(Dispatchers.IO) { Server.insert("posts", row.toString(), key) }
    }

    /** The comments of a post, each with what it answers and who likes it. */
    suspend fun comments(post: String): List<Comment> = withContext(Dispatchers.IO) {
        val key = Account.key()
        val list = rows(Server.ask("rpc/comment_rows", JSONObject().put("p_post", post).toString(), key)).map { Comment(it.getString("id"), it.text("body").orEmpty(), it.time("created_at") ?: 0L, author(it)) }
        if (list.isEmpty()) return@withContext list
        val ids = list.joinToString(",") { it.id }
        val parents = rows(Server.ask("post_comments?id=in.($ids)&select=id,parent_id", null, key)).associate { it.getString("id") to it.text("parent_id") }
        val likes = rows(Server.ask("comment_likes?comment_id=in.($ids)&select=comment_id,user_id", null, key)).groupBy({ it.getString("comment_id") }, { it.getString("user_id") })
        list.map { c -> c.copy(parent = parents[c.id], likes = likes[c.id]?.size ?: 0, liked = Account.me?.id in likes[c.id].orEmpty()) }
    }

    suspend fun comment(post: String, text: String, to: String?) {
        val key = Account.key() ?: throw IOException("not signed in")
        withContext(Dispatchers.IO) { Server.insert("post_comments", JSONObject().put("post_id", post).put("body", text.trim().take(500)).apply { if (to != null) put("parent_id", to) }.toString(), key) }
    }

    // ---- people

    /** Who stands behind a friend code: "zyx/name", "@name", the bare name or a zyx://u/ link. */
    suspend fun byCode(code: String): Author? = withContext(Dispatchers.IO) {
        val raw = code.trim()
        val key = Account.key()
        val id = Regex("^zyx://u/([0-9a-fA-F-]{36})").find(raw)?.groupValues?.get(1) ?: run {
            val name = raw.lowercase().removePrefix("zyx/").removePrefix("@")
            if (!Regex("[a-z0-9_.]{3,20}").matches(name)) return@withContext null
            JSONTokener(Server.ask("rpc/user_by_username", JSONObject().put("p_username", name).toString(), key)).nextValue() as? String
        } ?: return@withContext null
        rows(Server.ask("rpc/profile_card", JSONObject().put("p_user", id).toString(), key)).firstOrNull()?.let { author(it, "id") }
    }

    suspend fun follow(id: String) {
        val key = Account.key() ?: throw IOException("not signed in")
        withContext(Dispatchers.IO) { Server.insert("follows", JSONObject().put("followee", id).toString(), key) }
    }

    // ---- what happened to me (ZYX Lab: src/data/notifications.ts)

    @Immutable
    data class News(val id: String, val kind: String, val at: Long, val read: Boolean, val who: Author?, val text: String?, val followed: Boolean)

    var unread by mutableIntStateOf(0); private set

    suspend fun countNews() {
        val key = try { Account.key() } catch (e: IOException) { return }
        if (key == null) {
            unread = 0
            return
        }
        try {
            unread = withContext(Dispatchers.IO) { rows(Server.ask("notifications?read_at=is.null&select=id&limit=100", null, key)).size }
        } catch (e: IOException) {
            AppLog.add("feed", "unread not counted: ${e.message?.take(60)} · link/Feed.kt countNews()")
        }
    }

    suspend fun news(): List<News> = withContext(Dispatchers.IO) {
        val me = Account.me ?: return@withContext emptyList()
        val key = Account.key()
        val list = rows(Server.ask("notifications?select=*&order=created_at.desc&limit=60", null, key))
        val ids = list.mapNotNull { it.text("actor_id") }.distinct().joinToString(",")
        if (ids.isEmpty()) return@withContext emptyList()
        val people = rows(Server.ask("profiles?id=in.($ids)&select=id,display_name,tag,avatar_url,avatar_color", null, key)).associate { it.getString("id") to author(it, "id") }
        val followed = rows(Server.ask("follows?follower=eq.${me.id}&followee=in.($ids)&select=followee", null, key)).mapTo(HashSet()) { it.getString("followee") }
        list.map { News(it.optString("id"), it.optString("kind"), it.time("created_at") ?: 0L, !it.isNull("read_at"), people[it.text("actor_id")], it.text("body"), it.text("actor_id") in followed) }
    }

    suspend fun readAll() {
        val key = Account.key() ?: return
        unread = 0
        withContext(Dispatchers.IO) { Server.ask("rpc/read_notifications", JSONObject().put("p_id", JSONObject.NULL).toString(), key) }
    }
}

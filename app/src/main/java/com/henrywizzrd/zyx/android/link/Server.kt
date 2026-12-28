package com.henrywizzrd.zyx.android.link

import com.henrywizzrd.zyx.android.BuildConfig
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** The server answered, but with a refusal. */
class ServerError(val status: Int, val text: String) : IOException("HTTP $status ${text.take(160)}") {
    /** The short name of the refusal, when there is one: safe to write in the log. */
    val code: String get() = runCatching { JSONObject(text).let { o -> o.optString("error_code").ifEmpty { o.optString("code") } } }.getOrDefault("")
}

/**
 * ZYX's own server. The key is the public one every copy of ZYX carries; what may be read or changed is decided by the
 * rules in the database, not by hiding the key. With a [token] the server knows whose request it is.
 */
object Server {
    /** A build for the test phone talks to a made-up server on the machine beside it, never to the real one. */
    val HOST = if (BuildConfig.TRY_SOUND.isEmpty()) "https://ykekybcmliysyvqfyytx.supabase.co" else "http://10.0.2.2:8123"
    private const val KEY = "sb_publishable_WsvPSq1B93IpX_wMdnXKyA_ZiQ2vkqT"

    /** GET, or POST when there is a [body]. Call it off the main thread. */
    fun ask(path: String, body: String? = null, token: String? = null): String = call("$HOST/rest/v1/$path", body, token)

    /** Changes the rows [path] picks out and says how many there were. */
    fun change(path: String, body: String, token: String): String = call("$HOST/rest/v1/$path", body, token, "PATCH")

    /** Adds a row; the [select]ed parts of it come back. A row that is there already is not a fault. */
    fun insert(table: String, row: String, token: String, select: String? = null): String =
        try {
            call("$HOST/rest/v1/$table" + if (select != null) "?select=$select" else "", row, token, back = select != null)
        } catch (e: ServerError) {
            if (e.code == "23505") "" else throw e
        }

    /** Adds a row, or changes the one with the same key. */
    fun put(table: String, row: String, token: String): String = call("$HOST/rest/v1/$table", row, token, prefer = "resolution=merge-duplicates")

    /** Takes away the rows [path] picks out. */
    fun drop(path: String, token: String): String = call("$HOST/rest/v1/$path", null, token, "DELETE")

    /** Puts a file into a [store] everybody may read from, and says where it stands. */
    fun upload(store: String, path: String, bytes: ByteArray, type: String, token: String): String {
        val c = URL("$HOST/storage/v1/object/$store/$path").openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 12_000
            c.readTimeout = 60_000
            c.requestMethod = "POST"
            c.setRequestProperty("apikey", KEY)
            c.setRequestProperty("Authorization", "Bearer $token")
            c.setRequestProperty("Content-Type", type)
            c.setRequestProperty("x-upsert", "true")
            c.doOutput = true
            c.setFixedLengthStreamingMode(bytes.size)
            c.outputStream.use { it.write(bytes) }
            val status = c.responseCode
            if (status !in 200..299) throw ServerError(status, c.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty())
            return "$HOST/storage/v1/object/public/$store/$path"
        } finally {
            c.disconnect()
        }
    }

    /** Takes a file [upload] put there away again; an address from anywhere else is left alone. */
    fun discard(store: String, address: String, token: String) {
        val path = address.substringAfter("$HOST/storage/v1/object/public/$store/", "").substringBefore('?')
        if (path.isNotEmpty()) call("$HOST/storage/v1/object/$store/$path", null, token, "DELETE")
    }

    fun function(name: String, body: String): String = call("$HOST/functions/v1/$name", body)
    fun auth(path: String, body: String, token: String? = null): String = call("$HOST/auth/v1/$path", body, token)

    private fun call(address: String, body: String?, token: String? = null, method: String = "POST", back: Boolean = false, prefer: String? = null): String {
        val c = URL(address).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 12_000
            c.readTimeout = 25_000
            c.setRequestProperty("apikey", KEY)
            if (token != null) c.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                c.requestMethod = method
                c.setRequestProperty("Content-Type", "application/json")
                if (method == "PATCH" || back) c.setRequestProperty("Prefer", "return=representation") else if (prefer != null) c.setRequestProperty("Prefer", prefer)
                c.doOutput = true
                c.outputStream.use { it.write(body.toByteArray()) }
            } else if (method == "DELETE") c.requestMethod = method
            val status = c.responseCode
            if (status !in 200..299) throw ServerError(status, c.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty())
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }
}

package com.henrywizzrd.zyx.android.link

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * ZYX's own server, read without an account. The key is the public one every copy of ZYX carries; what it may read is
 * decided by the rules in the database, not by hiding the key.
 */
object Server {
    private const val HOST = "https://ykekybcmliysyvqfyytx.supabase.co"
    private const val KEY = "sb_publishable_WsvPSq1B93IpX_wMdnXKyA_ZiQ2vkqT"

    /** GET, or POST when there is a [body]. Call it off the main thread. */
    fun ask(path: String, body: String? = null): String = call("$HOST/rest/v1/$path", body)

    fun function(name: String, body: String): String = call("$HOST/functions/v1/$name", body)

    private fun call(address: String, body: String?): String {
        val c = URL(address).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 12_000
            c.readTimeout = 25_000
            c.setRequestProperty("apikey", KEY)
            if (body != null) {
                c.requestMethod = "POST"
                c.setRequestProperty("Content-Type", "application/json")
                c.doOutput = true
                c.outputStream.use { it.write(body.toByteArray()) }
            }
            if (c.responseCode !in 200..299) throw IOException("HTTP ${c.responseCode} ${c.errorStream?.bufferedReader()?.use { it.readText().take(160) }.orEmpty()}")
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }
}

package com.henrywizzrd.zyx.android.link

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * This week's most played songs of a country, else of the world: the list ZYX's server keeps, the one ZYX Lab falls back
 * to as well (src/data/trending.ts). YouTube Music's own chart page no longer answers with songs.
 * The key is the public one every copy of ZYX carries; the table can only be read with it.
 */
object Hot {
    private const val TABLE = "https://ykekybcmliysyvqfyytx.supabase.co/rest/v1/trending_weekly"
    private const val KEY = "sb_publishable_WsvPSq1B93IpX_wMdnXKyA_ZiQ2vkqT"

    suspend fun load(country: String): List<Song> = withContext(Dispatchers.IO) {
        week(country).ifEmpty { if (country == "ZZ") emptyList() else week("ZZ") }
    }

    private fun week(region: String): List<Song> {
        if (!region.matches(Regex("[A-Z]{2}"))) return emptyList()
        val c = URL("$TABLE?select=week_start,video_id,title,artist,thumb&region=eq.$region&order=week_start.desc,rank.asc&limit=100").openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 12_000
            c.readTimeout = 12_000
            c.setRequestProperty("apikey", KEY)
            if (c.responseCode != 200) throw IOException("HTTP ${c.responseCode}")
            val rows = JSONArray(c.inputStream.bufferedReader().use { it.readText() })
            val latest = rows.optJSONObject(0)?.optString("week_start") ?: return emptyList()
            return (0 until rows.length()).map { rows.getJSONObject(it) }.filter { it.optString("week_start") == latest }.map {
                Song(it.getString("video_id"), it.getString("title"), if (it.isNull("artist")) "" else it.optString("artist"), if (it.isNull("thumb")) null else it.optString("thumb"))
            }.distinctBy { it.id }.take(50)
        } finally {
            c.disconnect()
        }
    }
}

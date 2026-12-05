package com.novatv.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Anahtarsız, HTTPS: ipwho.is (yaklaşık konum) + Open-Meteo (hava durumu). */
class WeatherRepository {
    private var cache: Pair<Long, WeatherInfo>? = null

    suspend fun get(): WeatherInfo? = withContext(Dispatchers.IO) {
        val cached = cache
        if (cached != null && System.currentTimeMillis() - cached.first < 30 * 60_000L) {
            return@withContext cached.second
        }
        try {
            val geo = JSONObject(fetch("https://ipwho.is/"))
            if (!geo.optBoolean("success", false)) return@withContext null
            val lat = geo.getDouble("latitude")
            val lon = geo.getDouble("longitude")
            val city = geo.optString("city", "")
            val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code,is_day&timezone=auto"
            val current = JSONObject(fetch(url)).getJSONObject("current")
            val info = WeatherInfo(
                city = city,
                tempC = Math.round(current.getDouble("temperature_2m")).toInt(),
                label = describe(current.getInt("weather_code")),
                isDay = current.optInt("is_day", 1) == 1
            )
            cache = Pair(System.currentTimeMillis(), info)
            info
        } catch (e: Exception) {
            null
        }
    }

    private fun fetch(address: String): String {
        val conn = URL(address).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun describe(code: Int): String = when (code) {
        0 -> "Açık"
        1 -> "Çoğunlukla açık"
        2 -> "Parçalı bulutlu"
        3 -> "Kapalı"
        45, 48 -> "Sisli"
        in 51..57 -> "Çiseleme"
        in 61..67 -> "Yağmurlu"
        in 71..77 -> "Karlı"
        in 80..82 -> "Sağanak yağmur"
        85, 86 -> "Kar sağanağı"
        in 95..99 -> "Gök gürültülü fırtına"
        else -> "—"
    }
}

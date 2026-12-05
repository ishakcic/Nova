package com.novatv.launcher.data

import android.content.Context
import com.novatv.launcher.Graph

/** Launcher düzeni: satır sırası, kart boyutu, widget seçimi, tema. */
object LauncherPrefs {
    private val prefs get() = Graph.app.getSharedPreferences("nova", Context.MODE_PRIVATE)

    val defaultRows = listOf("fav", "widgets", "apps")
    val widgetNames: List<Pair<String, String>> = listOf(
        "weather" to "Hava durumu",
        "nowplaying" to "Şimdi çalıyor",
        "storage" to "Sistem ve depolama",
        "network" to "Ağ hızı",
        "hotspot" to "Hotspot",
        "device" to "Cihaz bilgisi"
    )
    private val defaultWidgets = listOf("weather", "nowplaying", "storage", "network", "hotspot")

    fun rows(): List<String> {
        val saved = prefs.getString("rows", null)?.split(",")?.filter { it in defaultRows }.orEmpty()
        return if (saved.size == defaultRows.size && saved.toSet().size == defaultRows.size) saved else defaultRows
    }

    fun saveRows(list: List<String>) {
        prefs.edit().putString("rows", list.joinToString(",")).apply()
    }

    /** 0 küçük, 1 orta, 2 büyük */
    fun size(row: String): Int = prefs.getInt("size_$row", 1)

    fun saveSize(row: String, value: Int) {
        prefs.edit().putInt("size_$row", value).apply()
    }

    fun widgets(): List<String> {
        val saved = prefs.getString("widgets", null) ?: return defaultWidgets
        val valid = widgetNames.map { it.first }.toSet()
        return saved.split(",").filter { it in valid }
    }

    fun saveWidgets(list: List<String>) {
        prefs.edit().putString("widgets", list.joinToString(",")).apply()
    }

    fun theme(): String = prefs.getString("theme", "sky") ?: "sky"

    fun saveTheme(id: String) {
        prefs.edit().putString("theme", id).apply()
    }
}

package com.novatv.launcher.data

import android.content.Intent

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val leanback: Boolean
)

data class SystemSnapshot(
    val connected: Boolean = false,
    val transport: String = "Bağlı değil",
    val ssid: String? = null,
    val linkMbps: Int = 0,
    val rssi: Int = 0,
    val rxMbps: Float = 0f,
    val txMbps: Float = 0f,
    val storageTotal: Long = 0L,
    val storageFree: Long = 0L,
    val ramTotal: Long = 0L,
    val ramFree: Long = 0L,
    val volume: Int = 0,
    val volumeMax: Int = 15,
    val muted: Boolean = false
)

data class BtDevice(val name: String, val kind: String)

enum class InputKind { TUNER, HDMI, OTHER }

data class TvInput(
    val id: String,
    val label: String,
    val kind: InputKind,
    val setupIntent: Intent?
)

data class TvChannel(
    val id: Long,
    val number: String,
    val name: String,
    val inputId: String,
    val typeLabel: String
)

data class TvProgram(
    val title: String,
    val description: String?,
    val startMs: Long,
    val endMs: Long
)

data class ChannelsResult(val channels: List<TvChannel>, val error: String?)

data class WeatherInfo(
    val city: String,
    val tempC: Int,
    val label: String,
    val isDay: Boolean
)

data class NotifItem(
    val key: String,
    val app: String,
    val title: String,
    val text: String,
    val time: Long
)

sealed interface HotspotState {
    data object Off : HotspotState
    data object Starting : HotspotState
    data class On(val ssid: String, val password: String) : HotspotState
    data class Error(val message: String) : HotspotState
}

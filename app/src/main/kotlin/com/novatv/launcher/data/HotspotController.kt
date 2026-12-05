package com.novatv.launcher.data

import android.Manifest
import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Gerçek Wi-Fi hotspot: WifiManager.startLocalOnlyHotspot.
 * Not: Android, üçüncü taraf uygulamalara yalnızca "yerel" hotspot izni verir
 * (internet paylaşmaz). İnternet paylaşımı için sistem ayarları açılmalıdır.
 */
class HotspotController(private val context: Context) {
    private val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private var reservation: WifiManager.LocalOnlyHotspotReservation? = null
    private val _state = MutableStateFlow<HotspotState>(HotspotState.Off)
    val state: StateFlow<HotspotState> = _state.asStateFlow()

    fun toggle() {
        when (_state.value) {
            is HotspotState.On -> stop()
            HotspotState.Starting -> Unit
            else -> start()
        }
    }

    fun start() {
        if (reservation != null) return
        val manager = wifi
        if (manager == null) {
            _state.value = HotspotState.Error("Bu cihazda Wi-Fi donanımı yok.")
            return
        }
        if (!context.hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
            _state.value = HotspotState.Error("Konum izni verilmedi. Ayarlar > Uygulamalar > NovaTV > İzinler.")
            return
        }
        if (Build.VERSION.SDK_INT >= 33 && !context.hasPermission(Manifest.permission.NEARBY_WIFI_DEVICES)) {
            _state.value = HotspotState.Error("Yakındaki Wi-Fi aygıtları izni verilmedi.")
            return
        }
        _state.value = HotspotState.Starting
        try {
            manager.startLocalOnlyHotspot(object : WifiManager.LocalOnlyHotspotCallback() {
                override fun onStarted(res: WifiManager.LocalOnlyHotspotReservation) {
                    reservation = res
                    val (ssid, pass) = credentials(res)
                    _state.value = HotspotState.On(ssid, pass)
                }

                override fun onStopped() {
                    reservation = null
                    _state.value = HotspotState.Off
                }

                override fun onFailed(reason: Int) {
                    reservation = null
                    _state.value = HotspotState.Error(reasonText(reason))
                }
            }, Handler(Looper.getMainLooper()))
        } catch (e: SecurityException) {
            _state.value = HotspotState.Error("İzin reddedildi: ${e.message}")
        } catch (e: IllegalStateException) {
            _state.value = HotspotState.Error("Hotspot başlatılamadı: ${e.message}")
        }
    }

    fun stop() {
        reservation?.close()
        reservation = null
        _state.value = HotspotState.Off
    }

    @Suppress("DEPRECATION")
    private fun credentials(res: WifiManager.LocalOnlyHotspotReservation): Pair<String, String> {
        if (Build.VERSION.SDK_INT >= 30) {
            val cfg = res.softApConfiguration
            return Pair(cfg.ssid ?: "—", cfg.passphrase ?: "—")
        }
        val cfg = res.wifiConfiguration
        return Pair(cfg?.SSID?.removeSurrounding("\"") ?: "—", cfg?.preSharedKey?.removeSurrounding("\"") ?: "—")
    }

    private fun reasonText(reason: Int): String = when (reason) {
        WifiManager.LocalOnlyHotspotCallback.ERROR_NO_CHANNEL ->
            "Uygun kanal bulunamadı."
        WifiManager.LocalOnlyHotspotCallback.ERROR_INCOMPATIBLE_MODE ->
            "Bu cihaz Wi-Fi'ye bağlıyken hotspot açamıyor. Ethernet kullanın veya Wi-Fi bağlantısını kesin."
        WifiManager.LocalOnlyHotspotCallback.ERROR_TETHERING_DISALLOWED ->
            "Bu cihazda hotspot sistem tarafından engellenmiş."
        else -> "Hotspot açılamadı. Konum servisinin açık olduğundan emin olun."
    }
}

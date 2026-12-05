package com.novatv.launcher.data

import android.Manifest
import android.app.ActivityManager
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

fun Context.hasPermission(permission: String): Boolean =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

class SystemRepository(private val context: Context) {
    private val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val cm = context.getSystemService(ConnectivityManager::class.java)
    private val audio = context.getSystemService(AudioManager::class.java)
    private val am = context.getSystemService(ActivityManager::class.java)

    private var lastRx = -1L
    private var lastTx = -1L
    private var lastTime = 0L

    /** Saniyede bir gerçek ağ/depolama/ses durumu üretir. */
    fun snapshots(): Flow<SystemSnapshot> = flow {
        while (true) {
            emit(snapshot())
            delay(1000)
        }
    }.flowOn(Dispatchers.Default)

    private fun snapshot(): SystemSnapshot {
        val network = cm?.activeNetwork
        val caps = network?.let { cm?.getNetworkCapabilities(it) }
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isEthernet = caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
        val connected = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

        var ssid: String? = null
        var link = 0
        var rssi = 0
        if (isWifi) {
            @Suppress("DEPRECATION")
            val info = wifi?.connectionInfo
            if (info != null) {
                ssid = info.ssid?.removeSurrounding("\"")?.takeIf { it.isNotBlank() && it != "<unknown ssid>" }
                link = info.linkSpeed
                rssi = info.rssi
            }
        }
        val transport = when {
            !connected -> "Bağlı değil"
            isWifi -> "Wi-Fi"
            isEthernet -> "Ethernet"
            else -> "Bağlı"
        }

        val now = SystemClock.elapsedRealtime()
        val rx = TrafficStats.getTotalRxBytes()
        val tx = TrafficStats.getTotalTxBytes()
        var rxMbps = 0f
        var txMbps = 0f
        if (lastRx >= 0 && rx >= 0 && tx >= 0 && now > lastTime) {
            val seconds = (now - lastTime) / 1000f
            rxMbps = ((rx - lastRx) * 8f / 1_000_000f / seconds).coerceAtLeast(0f)
            txMbps = ((tx - lastTx) * 8f / 1_000_000f / seconds).coerceAtLeast(0f)
        }
        lastRx = rx
        lastTx = tx
        lastTime = now

        val stat = StatFs(Environment.getDataDirectory().path)
        val mem = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(mem)

        return SystemSnapshot(
            connected = connected,
            transport = transport,
            ssid = ssid,
            linkMbps = link,
            rssi = rssi,
            rxMbps = rxMbps,
            txMbps = txMbps,
            storageTotal = stat.totalBytes,
            storageFree = stat.availableBytes,
            ramTotal = mem.totalMem,
            ramFree = mem.availMem,
            volume = audio?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0,
            volumeMax = audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15,
            muted = audio?.isStreamMute(AudioManager.STREAM_MUSIC) ?: false
        )
    }

    /** (seviye, en yüksek, sessiz mi) */
    fun volumeInfo(): Triple<Int, Int, Boolean> = Triple(
        audio?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0,
        audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15,
        audio?.isStreamMute(AudioManager.STREAM_MUSIC) ?: false
    )

    fun adjustVolume(delta: Int) {
        try {
            audio?.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                if (delta > 0) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER,
                0
            )
        } catch (e: SecurityException) {
            // Sabit ses çıkışlı cihazlarda (ör. AVR'ye giden HDMI) sistem reddedebilir.
        }
    }

    fun toggleMute() {
        try {
            audio?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, 0)
        } catch (e: SecurityException) {
            // Yukarıdakiyle aynı neden.
        }
    }

    /** Eşleşmiş Bluetooth aygıtları; izin yoksa boş liste döner. */
    fun pairedBluetooth(): List<BtDevice> {
        if (Build.VERSION.SDK_INT >= 31 && !context.hasPermission(Manifest.permission.BLUETOOTH_CONNECT)) {
            return emptyList()
        }
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return emptyList()
        return try {
            adapter.bondedDevices.orEmpty().map { d ->
                val kind = when (d.bluetoothClass?.majorDeviceClass) {
                    BluetoothClass.Device.Major.AUDIO_VIDEO -> "Ses"
                    BluetoothClass.Device.Major.PERIPHERAL -> "Kumanda / Klavye / Oyun kolu"
                    BluetoothClass.Device.Major.PHONE -> "Telefon"
                    BluetoothClass.Device.Major.COMPUTER -> "Bilgisayar"
                    else -> "Aygıt"
                }
                BtDevice(d.name ?: d.address, kind)
            }
        } catch (e: SecurityException) {
            emptyList()
        }
    }
}

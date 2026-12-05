package com.novatv.launcher.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

typealias IntentFactory = () -> Intent

data class SettingShortcut(
    val id: String,
    val title: String,
    val subtitle: String,
    val section: String,
    val icon: ImageVector,
    val attempts: List<IntentFactory>
)

private fun action(name: String): IntentFactory = { Intent(name) }
private fun component(pkg: String, cls: String): IntentFactory = { Intent().setClassName(pkg, cls) }

/** Sırayla dener; ilk açılan hedef kazanır. Cihaz üreticilerine göre ayar ekranları farklıdır. */
fun Context.startFirst(attempts: List<IntentFactory>): Boolean {
    for (make in attempts) {
        try {
            startActivity(make().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return true
        } catch (e: Exception) {
            continue
        }
    }
    return false
}

fun Context.openShortcut(shortcut: SettingShortcut) {
    val ok = startFirst(shortcut.attempts) || startFirst(listOf(action("android.settings.SETTINGS")))
    if (!ok) Toast.makeText(this, "${shortcut.title} bu cihazda açılamadı", Toast.LENGTH_SHORT).show()
}

private fun launchPackage(context: Context, pkg: String): IntentFactory = {
    context.packageManager.getLeanbackLaunchIntentForPackage(pkg)
        ?: context.packageManager.getLaunchIntentForPackage(pkg)
        ?: throw IllegalStateException("yok")
}

/** TV'nin kendi Canlı TV uygulaması (kanal listesi / uydu taraması orada çalışır). */
fun Context.openSystemLiveTv(): Boolean = startFirst(
    listOf(
        { Intent(Intent.ACTION_VIEW, Uri.parse("content://android.media.tv/channel")) },
        launchPackage(this, "com.google.android.tv"),
        launchPackage(this, "com.android.tv"),
        launchPackage(this, "com.mediatek.wwtv.tvcenter"),
        launchPackage(this, "com.sony.dtv.tvx"),
        launchPackage(this, "com.tcl.tv"),
        launchPackage(this, "com.android.tv.settings")
    )
)

fun Context.openTvSetup(input: TvInput?): Boolean {
    val list = ArrayList<IntentFactory>()
    input?.setupIntent?.let { intent -> list.add { Intent(intent) } }
    list.add(action("android.media.tv.action.SETUP_INPUTS"))
    list.add(action("android.media.tv.action.SETTINGS"))
    return startFirst(list)
}

object Shortcuts {
    private const val NET = "Ağ ve bağlantı"
    private const val DEV = "Cihaz"
    private const val TV = "TV ve kanallar"
    private const val APPS = "Uygulamalar ve depolama"
    private const val ACC = "Erişilebilirlik ve gizlilik"
    private const val ADV = "Gelişmiş"

    val all: List<SettingShortcut> = listOf(
        SettingShortcut("wifi", "Wi-Fi", "Ağlara bağlan", NET, Icons.Filled.Wifi, listOf(
            action("android.settings.WIFI_SETTINGS"),
            component("com.android.tv.settings", "com.android.tv.settings.connectivity.NetworkActivity")
        )),
        SettingShortcut("network", "Ağ ve internet", "Ethernet, kablosuz", NET, Icons.Filled.Router, listOf(
            action("android.settings.WIRELESS_SETTINGS"),
            action("android.settings.WIFI_SETTINGS")
        )),
        SettingShortcut("hotspot", "Hotspot ve paylaşım", "İnternet paylaşımı (sistem)", NET, Icons.Filled.WifiTethering, listOf(
            component("com.android.settings", "com.android.settings.TetherSettings"),
            component("com.android.settings", "com.android.settings.Settings\$TetherSettingsActivity"),
            action("android.settings.WIRELESS_SETTINGS")
        )),
        SettingShortcut("bluetooth", "Bluetooth", "Kumanda, kulaklık, oyun kolu", NET, Icons.Filled.Bluetooth, listOf(
            action("android.settings.BLUETOOTH_SETTINGS"),
            component("com.android.tv.settings", "com.android.tv.settings.accessories.AddAccessoryActivity")
        )),
        SettingShortcut("cast", "Yayınlama", "Ekran yansıtma", NET, Icons.Filled.Cast, listOf(
            action("android.settings.CAST_SETTINGS")
        )),
        SettingShortcut("vpn", "VPN", "Sanal özel ağ", NET, Icons.Filled.VpnKey, listOf(
            action("android.settings.VPN_SETTINGS")
        )),
        SettingShortcut("location", "Konum", "Konum servisleri", NET, Icons.Filled.LocationOn, listOf(
            action("android.settings.LOCATION_SOURCE_SETTINGS")
        )),

        SettingShortcut("display", "Ekran", "Çözünürlük, HDR, ekran modu", DEV, Icons.Filled.Brightness6, listOf(
            action("android.settings.DISPLAY_SETTINGS"),
            component("com.android.tv.settings", "com.android.tv.settings.device.display.DisplayActivity")
        )),
        SettingShortcut("sound", "Ses", "Çıkış, sistem sesleri", DEV, Icons.Filled.VolumeUp, listOf(
            action("android.settings.SOUND_SETTINGS"),
            component("com.android.tv.settings", "com.android.tv.settings.device.sound.SoundActivity")
        )),
        SettingShortcut("date", "Tarih ve saat", "Saat dilimi, 24 saat", DEV, Icons.Filled.Schedule, listOf(
            action("android.settings.DATE_SETTINGS")
        )),
        SettingShortcut("language", "Dil", "Sistem dili", DEV, Icons.Filled.Language, listOf(
            action("android.settings.LOCALE_SETTINGS")
        )),
        SettingShortcut("keyboard", "Klavye", "Giriş yöntemi", DEV, Icons.Filled.Keyboard, listOf(
            action("android.settings.INPUT_METHOD_SETTINGS"),
            action("android.settings.HARD_KEYBOARD_SETTINGS")
        )),
        SettingShortcut("screensaver", "Ekran koruyucu", "Ambient / Daydream", DEV, Icons.Filled.Wallpaper, listOf(
            action("android.settings.DREAM_SETTINGS")
        )),
        SettingShortcut("homeapp", "Ana ekran uygulaması", "Varsayılan launcher", DEV, Icons.Filled.Home, listOf(
            action("android.settings.HOME_SETTINGS"),
            action("android.settings.MANAGE_DEFAULT_APPS_SETTINGS")
        )),
        SettingShortcut("about", "Cihaz bilgisi", "Model, sürüm, güncelleme", DEV, Icons.Filled.Info, listOf(
            action("android.settings.DEVICE_INFO_SETTINGS"),
            action("android.settings.SETTINGS")
        )),

        SettingShortcut("tvsetup", "Kanal ve uydu kurulumu", "Tarama, anten/uydu ayarı", TV, Icons.Filled.LiveTv, listOf(
            action("android.media.tv.action.SETUP_INPUTS"),
            action("android.media.tv.action.SETTINGS")
        )),
        SettingShortcut("tvsettings", "TV girişleri", "Giriş etiketleri, ebeveyn kilidi", TV, Icons.Filled.SettingsInputHdmi, listOf(
            action("android.media.tv.action.SETTINGS"),
            action("android.settings.SETTINGS")
        )),
        SettingShortcut("captions", "Altyazı", "Altyazı stili", TV, Icons.Filled.ClosedCaption, listOf(
            action("android.settings.CAPTIONING_SETTINGS")
        )),

        SettingShortcut("apps", "Uygulamalar", "Yüklü uygulamalar", APPS, Icons.Filled.Apps, listOf(
            action("android.settings.MANAGE_ALL_APPLICATIONS_SETTINGS"),
            action("android.settings.APPLICATION_SETTINGS")
        )),
        SettingShortcut("defaultapps", "Varsayılan uygulamalar", "Açılış uygulamaları", APPS, Icons.Filled.Star, listOf(
            action("android.settings.MANAGE_DEFAULT_APPS_SETTINGS")
        )),
        SettingShortcut("storage", "Depolama", "Dahili ve USB", APPS, Icons.Filled.Storage, listOf(
            action("android.settings.INTERNAL_STORAGE_SETTINGS"),
            action("android.settings.MEMORY_CARD_SETTINGS")
        )),
        SettingShortcut("notiflistener", "Bildirim erişimi", "NovaTV'ye bildirim izni ver", APPS, Icons.Filled.Notifications, listOf(
            action("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
        )),
        SettingShortcut("accounts", "Hesaplar", "Google hesabı, eşitleme", APPS, Icons.Filled.Person, listOf(
            action("android.settings.SYNC_SETTINGS"),
            action("android.settings.ADD_ACCOUNT_SETTINGS")
        )),

        SettingShortcut("accessibility", "Erişilebilirlik", "Ekran okuyucu, kontrast", ACC, Icons.Filled.Accessibility, listOf(
            action("android.settings.ACCESSIBILITY_SETTINGS")
        )),
        SettingShortcut("voice", "Sesli giriş", "Ses tanıma", ACC, Icons.Filled.Mic, listOf(
            action("android.settings.VOICE_INPUT_SETTINGS")
        )),
        SettingShortcut("privacy", "Gizlilik", "İzinler, reklam kimliği", ACC, Icons.Filled.Lock, listOf(
            action("android.settings.PRIVACY_SETTINGS")
        )),
        SettingShortcut("security", "Güvenlik", "Bilinmeyen kaynaklar", ACC, Icons.Filled.Security, listOf(
            action("android.settings.SECURITY_SETTINGS")
        )),

        SettingShortcut("developer", "Geliştirici seçenekleri", "USB/ADB hata ayıklama", ADV, Icons.Filled.Code, listOf(
            action("android.settings.APPLICATION_DEVELOPMENT_SETTINGS")
        )),
        SettingShortcut("allsettings", "Android TV ayarları", "Sistemin ana ayar ekranı", ADV, Icons.Filled.Settings, listOf(
            component("com.android.tv.settings", "com.android.tv.settings.MainSettings"),
            action("android.settings.SETTINGS")
        ))
    )

    fun byId(id: String): SettingShortcut = all.first { it.id == id }
    val sections: List<String> = listOf(NET, DEV, TV, APPS, ACC, ADV)
}

package com.novatv.launcher.ui.panels

import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import com.novatv.launcher.data.DropServer
import com.novatv.launcher.data.LauncherPrefs
import com.novatv.launcher.ui.theme.NovaThemes
import com.novatv.launcher.ui.theme.ThemeState
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsInputHdmi
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novatv.launcher.Graph
import com.novatv.launcher.data.AppEntry
import com.novatv.launcher.data.HotspotState
import com.novatv.launcher.data.InputKind
import com.novatv.launcher.data.NotificationStore
import com.novatv.launcher.data.SettingShortcut
import com.novatv.launcher.data.Shortcuts
import com.novatv.launcher.data.SystemSnapshot
import com.novatv.launcher.data.TvChannel
import com.novatv.launcher.data.TvInput
import com.novatv.launcher.data.openSystemLiveTv
import com.novatv.launcher.data.openTvSetup
import com.novatv.launcher.ui.components.FocusBox
import com.novatv.launcher.ui.components.NText
import com.novatv.launcher.ui.components.PanelButton
import com.novatv.launcher.ui.components.PillButton
import com.novatv.launcher.ui.components.ProgressLine
import com.novatv.launcher.ui.components.glass
import com.novatv.launcher.ui.theme.NovaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SidePanel(
    onDismiss: () -> Unit,
    width: Dp = 460.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)), contentAlignment = Alignment.CenterEnd) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(width)
                    .background(Color(0xF2101826))
                    .padding(28.dp),
                content = content
            )
        }
    }
}

@Composable
internal fun PanelHeader(title: String, onClose: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        NText(title, modifier = Modifier.weight(1f), size = 24.sp, weight = FontWeight.Bold)
        PillButton(icon = Icons.Filled.Close, onClick = onClose)
    }
}

@Composable
internal fun SectionLabel(text: String) {
    NText(
        text = text.uppercase(Locale("tr", "TR")),
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
        size = 12.sp,
        color = NovaColors.TextDim,
        weight = FontWeight.SemiBold
    )
}

/** Hızlı ayarlar: gerçek ağ durumu, hotspot, ses ve sistem ayar kısayolları. */
@Composable
fun QuickSettingsPanel(
    snapshot: SystemSnapshot,
    onShortcut: (SettingShortcut) -> Unit,
    onAllSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val hotspot by Graph.hotspot.state.collectAsStateWithLifecycle()
    val bluetooth by produceState(emptyList<com.novatv.launcher.data.BtDevice>()) {
        value = withContext(Dispatchers.IO) { Graph.system.pairedBluetooth() }
    }
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(150)
        runCatching { first.requestFocus() }
    }

    SidePanel(onDismiss = onDismiss) {
        PanelHeader("Hızlı ayarlar", onDismiss)
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            SectionLabel("Ağ")
            Column(Modifier.fillMaxWidth().glass().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                NText(
                    snapshot.ssid ?: snapshot.transport,
                    size = 20.sp,
                    weight = FontWeight.Bold,
                    color = if (snapshot.connected) NovaColors.Text else NovaColors.Bad
                )
                val detail = buildString {
                    append(snapshot.transport)
                    if (snapshot.linkMbps > 0) append(" • ${snapshot.linkMbps} Mbps")
                    if (snapshot.rssi != 0) append(" • ${snapshot.rssi} dBm")
                }
                NText(detail, size = 13.sp, color = NovaColors.TextDim)
                NText(
                    "↓ ${"%.1f".format(Locale.US, snapshot.rxMbps)} Mbps   ↑ ${"%.1f".format(Locale.US, snapshot.txMbps)} Mbps",
                    size = 14.sp,
                    color = NovaColors.Accent
                )
            }
            Box(Modifier.padding(top = 8.dp)) {
                PanelButton(
                    title = "Wi-Fi ağını değiştir",
                    icon = Icons.Filled.Wifi,
                    focusRequester = first,
                    onClick = { onShortcut(Shortcuts.byId("wifi")) }
                )
            }

            SectionLabel("Hotspot")
            val hs = hotspot
            PanelButton(
                title = if (hs is HotspotState.On) "Hotspot'u kapat" else "Hotspot'u aç",
                subtitle = when (hs) {
                    is HotspotState.On -> "Açık • yerel ağ paylaşımı"
                    HotspotState.Starting -> "Açılıyor…"
                    is HotspotState.Error -> "Hata"
                    HotspotState.Off -> "Kapalı"
                },
                icon = Icons.Filled.WifiTethering,
                onClick = { Graph.hotspot.toggle() }
            )
            if (hs is HotspotState.On) {
                Column(Modifier.padding(top = 8.dp).fillMaxWidth().glass().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    NText("Ağ adı", size = 12.sp, color = NovaColors.TextDim)
                    NText(hs.ssid, size = 18.sp, weight = FontWeight.Bold)
                    NText("Şifre", size = 12.sp, color = NovaColors.TextDim)
                    NText(hs.password, size = 18.sp, weight = FontWeight.Bold, color = NovaColors.Good)
                    NText(
                        "Not: Android, uygulamalara yalnızca yerel hotspot izni verir (internet paylaşmaz).",
                        size = 11.sp,
                        color = NovaColors.TextDim,
                        maxLines = 3
                    )
                }
            }
            if (hs is HotspotState.Error) {
                NText(hs.message, modifier = Modifier.padding(top = 8.dp), size = 12.sp, color = NovaColors.Bad, maxLines = 4)
            }
            Box(Modifier.padding(top = 8.dp)) {
                PanelButton(
                    title = "İnternet paylaşan hotspot (sistem)",
                    subtitle = "Sistem ayarlarını aç",
                    icon = Icons.Filled.Settings,
                    onClick = { onShortcut(Shortcuts.byId("hotspot")) }
                )
            }

            SectionLabel("Ses")
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PillButton(icon = Icons.Filled.Remove, onClick = { Graph.system.adjustVolume(-1) })
                Column(Modifier.weight(1f)) {
                    ProgressLine(
                        progress = if (snapshot.muted) 0f else snapshot.volume / snapshot.volumeMax.coerceAtLeast(1).toFloat(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    NText(
                        if (snapshot.muted) "Sessiz" else "${snapshot.volume} / ${snapshot.volumeMax}",
                        modifier = Modifier.padding(top = 6.dp),
                        size = 12.sp,
                        color = NovaColors.TextDim
                    )
                }
                PillButton(icon = Icons.Filled.Add, onClick = { Graph.system.adjustVolume(1) })
                PillButton(
                    icon = if (snapshot.muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                    onClick = { Graph.system.toggleMute() }
                )
            }

            SectionLabel("Tema")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NovaThemes.all.forEach { theme ->
                    FocusBox(
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        focusScale = 1.12f,
                        onClick = { ThemeState.set(theme) }
                    ) { _ ->
                        Box(
                            Modifier.fillMaxSize().background(Brush.linearGradient(listOf(theme.accent, Color(0xFF0F172A)))),
                            contentAlignment = Alignment.Center
                        ) {
                            if (ThemeState.current.id == theme.id) {
                                Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }
            NText(ThemeState.current.label, modifier = Modifier.padding(top = 6.dp), size = 12.sp, color = NovaColors.TextDim)

            SectionLabel("Bluetooth")
            if (bluetooth.isEmpty()) {
                NText("Eşleşmiş aygıt yok veya izin verilmedi", size = 13.sp, color = NovaColors.TextDim)
            } else {
                bluetooth.take(5).forEach { d ->
                    Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Bluetooth, null, tint = NovaColors.Accent, modifier = Modifier.size(18.dp))
                        NText(d.name, size = 14.sp)
                        NText(d.kind, size = 12.sp, color = NovaColors.TextDim)
                    }
                }
            }
            Box(Modifier.padding(top = 8.dp)) {
                PanelButton(
                    title = "Bluetooth ayarları",
                    icon = Icons.Filled.Bluetooth,
                    onClick = { onShortcut(Shortcuts.byId("bluetooth")) }
                )
            }

            SectionLabel("Sistem")
            PanelButton(
                title = "Tüm Android TV ayarları",
                subtitle = "Tüm ayar ekranlarına eriş",
                icon = Icons.Filled.Settings,
                onClick = onAllSettings
            )
        }
    }
}

@Composable
fun NotificationsPanel(onShortcut: (SettingShortcut) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val items by NotificationStore.items.collectAsStateWithLifecycle()
    val enabled = remember(items) {
        NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
    }
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(150)
        runCatching { first.requestFocus() }
    }

    SidePanel(onDismiss = onDismiss) {
        PanelHeader("Bildirimler", onDismiss)
        if (!enabled) {
            NText(
                "Gerçek bildirimleri göstermek için NovaTV'ye bildirim erişimi vermelisiniz.",
                size = 14.sp,
                color = NovaColors.TextDim,
                maxLines = 4
            )
            Box(Modifier.padding(top = 12.dp)) {
                PanelButton(
                    title = "Bildirim erişimini aç",
                    icon = Icons.Filled.Notifications,
                    focusRequester = first,
                    onClick = { onShortcut(Shortcuts.byId("notiflistener")) }
                )
            }
            NText(
                "Bu ekran cihazınızda yoksa bilgisayardan şunu çalıştırın:\nadb shell cmd notification allow_listener com.novatv.launcher/com.novatv.launcher.data.NovaNotificationListener",
                modifier = Modifier.padding(top = 12.dp),
                size = 11.sp,
                color = NovaColors.TextDim,
                maxLines = 6
            )
        } else if (items.isEmpty()) {
            NText("Yeni bildirim yok", size = 15.sp, color = NovaColors.TextDim)
        } else {
            PanelButton(
                title = "Tümünü temizle",
                icon = Icons.Filled.Delete,
                focusRequester = first,
                onClick = { NotificationStore.service?.cancelAllNotifications() }
            )
            LazyColumn(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items, key = { it.key }) { n ->
                    FocusBox(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        focusScale = 1.02f,
                        onClick = { NotificationStore.service?.cancelNotification(n.key) }
                    ) { focused ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(if (focused) Color.White else NovaColors.Glass)
                                .padding(14.dp)
                        ) {
                            val ink = if (focused) NovaColors.Ink else NovaColors.Text
                            val dim = if (focused) NovaColors.Ink.copy(alpha = 0.7f) else NovaColors.TextDim
                            val time = SimpleDateFormat("HH:mm", Locale("tr", "TR")).format(Date(n.time))
                            NText("${n.app} • $time", size = 11.sp, color = dim)
                            NText(n.title, size = 15.sp, weight = FontWeight.SemiBold, color = ink)
                            if (n.text.isNotEmpty()) NText(n.text, size = 13.sp, color = dim, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InputsPanel(
    inputs: List<TvInput>,
    onLiveTv: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(150)
        runCatching { first.requestFocus() }
    }
    SidePanel(onDismiss = onDismiss, width = 440.dp) {
        PanelHeader("Kaynaklar", onDismiss)
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PanelButton(
                title = "Canlı TV (uydu / anten)",
                subtitle = "Son izlenen kanal",
                icon = Icons.Filled.LiveTv,
                focusRequester = first,
                onClick = { onDismiss(); onLiveTv(null) }
            )
            if (inputs.isEmpty()) {
                NText("Bu cihazda TV girişi bulunamadı.", size = 13.sp, color = NovaColors.TextDim)
            }
            inputs.forEach { input ->
                PanelButton(
                    title = input.label,
                    subtitle = when (input.kind) {
                        InputKind.TUNER -> "Tuner (uydu / anten / kablo)"
                        InputKind.HDMI -> "HDMI girişi"
                        InputKind.OTHER -> "Giriş"
                    },
                    icon = if (input.kind == InputKind.HDMI) Icons.Filled.SettingsInputHdmi else Icons.Filled.Tv,
                    onClick = { onDismiss(); onLiveTv(input.id) }
                )
                if (input.kind == InputKind.TUNER) {
                    PanelButton(
                        title = "${input.label} • kanal / uydu taraması",
                        subtitle = "TV'nin kendi kurulum sihirbazı",
                        icon = Icons.Filled.Settings,
                        onClick = {
                            if (!context.openTvSetup(input)) {
                                Toast.makeText(context, "Kurulum ekranı açılamadı", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
            PanelButton(
                title = "Sistem Canlı TV uygulamasını aç",
                subtitle = "Yedek yöntem",
                icon = Icons.Filled.PlayArrow,
                onClick = {
                    if (!context.openSystemLiveTv()) {
                        Toast.makeText(context, "Sistem TV uygulaması bulunamadı", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
}

@Composable
fun AppMenuDialog(
    app: AppEntry,
    isFavorite: Boolean,
    onLaunch: () -> Unit,
    onToggleFavorite: () -> Unit,
    onMove: (Int) -> Unit,
    onInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit
) {
    val center = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(150)
        runCatching { center.requestFocus() }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NText(app.label, size = 24.sp, weight = FontWeight.Bold)
                NText(app.packageName, size = 12.sp, color = NovaColors.TextDim)
            }
            RadialButton(Icons.Filled.Star, if (isFavorite) "Favoriden çıkar" else "Favori", 104.dp, 0.dp, 0.dp, center, true, onToggleFavorite)
            RadialButton(Icons.Filled.Delete, "Kaldır", 84.dp, 0.dp, (-128).dp, null, false, onUninstall)
            RadialButton(Icons.Filled.Info, "Bilgi / durdur", 84.dp, (-140).dp, 0.dp, null, false, onInfo)
            RadialButton(Icons.Filled.PlayArrow, "Aç", 84.dp, 140.dp, 0.dp, null, false, onLaunch)
            if (isFavorite) {
                RadialButton(Icons.Filled.ArrowBack, "Sola taşı", 72.dp, (-96).dp, 112.dp, null, false) { onMove(-1) }
                RadialButton(Icons.Filled.ArrowForward, "Sağa taşı", 72.dp, 96.dp, 112.dp, null, false) { onMove(1) }
            }
            NText(
                "Durdur, dondur ve veriyi temizle seçenekleri 'Bilgi' ekranındadır",
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 36.dp),
                size = 12.sp,
                color = NovaColors.TextDim
            )
        }
    }
}

@Composable
private fun BoxScope.RadialButton(
    icon: ImageVector,
    label: String,
    size: Dp,
    x: Dp,
    y: Dp,
    focusRequester: FocusRequester?,
    primary: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.align(Alignment.Center).offset(x = x, y = y),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FocusBox(
            modifier = Modifier.size(size),
            shape = CircleShape,
            focusScale = 1.12f,
            focusRequester = focusRequester,
            onClick = onClick
        ) { focused ->
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        when {
                            focused -> Color.White
                            primary -> NovaColors.Accent.copy(alpha = 0.45f)
                            else -> Color(0xFF1B2638)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = if (focused) NovaColors.Ink else Color.White, modifier = Modifier.size(size * 0.38f))
            }
        }
        NText(label, modifier = Modifier.padding(top = 6.dp), size = 12.sp, color = NovaColors.Text)
    }
}

@Composable
fun WidgetPickerPanel(widgets: List<String>, onToggle: (String) -> Unit, onDismiss: () -> Unit) {
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(150)
        runCatching { first.requestFocus() }
    }
    SidePanel(onDismiss = onDismiss) {
        PanelHeader("Widgetler", onDismiss)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LauncherPrefs.widgetNames.forEachIndexed { i, (id, name) ->
                val on = widgets.contains(id)
                PanelButton(
                    title = name,
                    trailing = if (on) "Ekli ✓" else "Ekle",
                    icon = if (on) Icons.Filled.Check else Icons.Filled.Add,
                    focusRequester = if (i == 0) first else null,
                    onClick = { onToggle(id) }
                )
            }
        }
    }
}

private fun qrBitmap(text: String, size: Int): Bitmap {
    val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size, mapOf(EncodeHintType.MARGIN to 1))
    val pixels = IntArray(size * size)
    for (y in 0 until size) {
        for (x in 0 until size) {
            pixels[y * size + x] = if (matrix.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        }
    }
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
    return bitmap
}

/** Telefondan TV'ye: QR okut, link / APK gönder. */
@Composable
fun QrDropDialog(onPickApk: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var url by remember { mutableStateOf<String?>(null) }
    var failed by remember { mutableStateOf(false) }
    val log by DropServer.log.collectAsStateWithLifecycle()
    val first = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        val started = withContext(Dispatchers.IO) { DropServer.start(context) }
        url = started
        failed = started == null
        delay(150)
        runCatching { first.requestFocus() }
    }
    DisposableEffect(Unit) {
        onDispose { DropServer.stop() }
    }
    val qr = remember(url) { url?.let { qrBitmap(it, 512).asImageBitmap() } }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier
                    .width(760.dp)
                    .background(Color(0xF2101826), RoundedCornerShape(28.dp))
                    .padding(28.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                Box(
                    modifier = Modifier.size(250.dp).background(Color.White, RoundedCornerShape(18.dp)).padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (qr != null) {
                        Image(bitmap = qr, contentDescription = "QR kod", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                    } else {
                        NText(if (failed) "Ağ yok" else "Hazırlanıyor…", size = 16.sp, color = NovaColors.Ink)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NText("Telefondan TV'ye gönder", size = 24.sp, weight = FontWeight.Bold)
                    NText(
                        "Telefonunuz TV ile aynı Wi-Fi ağında olsun, kamerayla QR kodu okutun. Açılan sayfadan link veya APK gönderebilirsiniz.",
                        size = 13.sp,
                        color = NovaColors.TextDim,
                        maxLines = 4
                    )
                    NText(url ?: "—", size = 13.sp, color = NovaColors.Accent, maxLines = 2)
                    log.forEach { line -> NText(line, size = 12.sp, color = NovaColors.Good, maxLines = 2) }
                    PanelButton(
                        title = "APK dosyası seç (USB / depolama)",
                        icon = Icons.Filled.PhoneAndroid,
                        focusRequester = first,
                        onClick = onPickApk
                    )
                    PanelButton(title = "Kapat", icon = Icons.Filled.Close, onClick = onDismiss)
                }
            }
        }
    }
}

private sealed interface SearchHit {
    val title: String
    val subtitle: String

    data class App(val app: AppEntry) : SearchHit {
        override val title get() = app.label
        override val subtitle get() = "Uygulama"
    }

    data class Setting(val shortcut: SettingShortcut) : SearchHit {
        override val title get() = shortcut.title
        override val subtitle get() = "Ayar • ${shortcut.subtitle}"
    }

    data class Channel(val channel: TvChannel) : SearchHit {
        override val title get() = "${channel.number}  ${channel.name}"
        override val subtitle get() = "Kanal • ${channel.typeLabel}"
    }
}

@Composable
fun SearchOverlay(
    apps: List<AppEntry>,
    onApp: (AppEntry) -> Unit,
    onShortcut: (SettingShortcut) -> Unit,
    onChannel: (TvChannel) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val channels by produceState(emptyList<TvChannel>()) {
        value = withContext(Dispatchers.IO) { Graph.tv.channels().channels }
    }
    val field = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(200)
        runCatching { field.requestFocus() }
    }
    val speech = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (spoken != null) query = spoken
    }

    val hits = remember(query, apps, channels) {
        val q = query.trim().lowercase(Locale("tr", "TR"))
        if (q.isEmpty()) {
            emptyList<SearchHit>()
        } else {
            val a: List<SearchHit> = apps.filter { it.label.lowercase(Locale("tr", "TR")).contains(q) }.take(8).map { SearchHit.App(it) }
            val s: List<SearchHit> = Shortcuts.all.filter {
                (it.title + " " + it.subtitle).lowercase(Locale("tr", "TR")).contains(q)
            }.take(6).map { SearchHit.Setting(it) }
            val c: List<SearchHit> = channels.filter { it.name.lowercase(Locale("tr", "TR")).contains(q) || it.number == q }.take(10)
                .map { SearchHit.Channel(it) }
            a + s + c
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .padding(top = 48.dp)
                    .width(720.dp)
                    .background(Color(0xF2101826), RoundedCornerShape(28.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PillButton(
                        icon = Icons.Filled.Mic,
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
                            }
                            try {
                                speech.launch(intent)
                            } catch (e: ActivityNotFoundException) {
                                Toast.makeText(context, "Bu cihazda sesli arama yok", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .glass(RoundedCornerShape(50))
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Search, null, tint = NovaColors.TextDim, modifier = Modifier.size(20.dp))
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = NovaColors.Text, fontSize = 20.sp),
                            cursorBrush = SolidColor(NovaColors.Accent),
                            modifier = Modifier.weight(1f).focusRequesterCompat(field),
                            decorationBox = { inner ->
                                Box {
                                    if (query.isEmpty()) NText("Uygulama, kanal veya ayar ara…", size = 20.sp, color = NovaColors.TextDim)
                                    inner()
                                }
                            }
                        )
                    }
                }
                if (query.isNotBlank() && hits.isEmpty()) {
                    NText("Sonuç bulunamadı", size = 14.sp, color = NovaColors.TextDim)
                }
                LazyColumn(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(hits) { hit ->
                        PanelButton(
                            title = hit.title,
                            subtitle = hit.subtitle,
                            icon = when (hit) {
                                is SearchHit.App -> Icons.Filled.Apps
                                is SearchHit.Setting -> Icons.Filled.Settings
                                is SearchHit.Channel -> Icons.Filled.LiveTv
                            },
                            onClick = {
                                onDismiss()
                                when (hit) {
                                    is SearchHit.App -> onApp(hit.app)
                                    is SearchHit.Setting -> onShortcut(hit.shortcut)
                                    is SearchHit.Channel -> onChannel(hit.channel)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.focusRequesterCompat(requester: FocusRequester): Modifier =
    this.then(Modifier.focusRequester(requester))

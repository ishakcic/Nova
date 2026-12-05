package com.novatv.launcher.ui.home

import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsInputHdmi
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novatv.launcher.Graph
import com.novatv.launcher.data.AppEntry
import com.novatv.launcher.data.HotspotState
import com.novatv.launcher.data.MediaWatcher
import com.novatv.launcher.data.SettingShortcut
import com.novatv.launcher.data.Shortcuts
import com.novatv.launcher.ui.components.AppImage
import com.novatv.launcher.ui.components.FocusBox
import com.novatv.launcher.ui.components.MiniPill
import com.novatv.launcher.ui.components.NText
import com.novatv.launcher.ui.components.PillButton
import com.novatv.launcher.ui.components.glass
import com.novatv.launcher.ui.components.rememberAppBanner
import com.novatv.launcher.ui.components.rememberAppIcon
import com.novatv.launcher.ui.components.rememberNow
import com.novatv.launcher.ui.theme.NovaColors
import com.novatv.launcher.ui.theme.ThemeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface Overlay {
    data object QuickSettings : Overlay
    data object Notifications : Overlay
    data object Search : Overlay
    data object Inputs : Overlay
    data object QrDrop : Overlay
    data object WidgetPicker : Overlay
    data class AppMenu(val app: AppEntry) : Overlay
}

private fun cardWidth(size: Int): Dp = when (size) {
    0 -> 148.dp
    2 -> 244.dp
    else -> 196.dp
}

private fun cardHeight(size: Int): Dp = when (size) {
    0 -> 84.dp
    2 -> 137.dp
    else -> 110.dp
}

private fun sizeName(size: Int): String = when (size) {
    0 -> "Küçük"
    2 -> "Büyük"
    else -> "Orta"
}

@Composable
fun HomeScreen(
    vm: HomeViewModel,
    listState: LazyListState,
    onLiveTv: (String?) -> Unit,
    onAllSettings: () -> Unit,
    onOverlay: (Overlay) -> Unit,
    onShortcut: (SettingShortcut) -> Unit,
    onLaunch: (AppEntry) -> Unit,
    onPickApk: () -> Unit
) {
    val favs by vm.favorites.collectAsStateWithLifecycle()
    val apps by vm.allApps.collectAsStateWithLifecycle()
    val snap by vm.snapshot.collectAsStateWithLifecycle()
    val weather by vm.weather.collectAsStateWithLifecycle()
    val notifCount by vm.notificationCount.collectAsStateWithLifecycle()
    val hotspot by Graph.hotspot.state.collectAsStateWithLifecycle()
    val rows by vm.rows.collectAsStateWithLifecycle()
    val sizes by vm.sizes.collectAsStateWithLifecycle()
    val widgets by vm.widgets.collectAsStateWithLifecycle()
    val nowPlaying by vm.nowPlaying.collectAsStateWithLifecycle()

    var hero by remember { mutableStateOf<Pair<String, String>?>(null) }
    var tint by remember { mutableStateOf<Color?>(null) }
    val animTint by animateColorAsState(tint ?: ThemeState.current.glow, tween(700), label = "tint")
    val scope = rememberCoroutineScope()
    val firstFocus = remember { FocusRequester() }
    val nowMs by rememberNow(60_000L)

    LaunchedEffect(Unit) {
        delay(350)
        runCatching { firstFocus.requestFocus() }
        vm.refreshInputs()
    }

    fun focusApp(app: AppEntry, row: String) {
        hero = app.label to row
        scope.launch {
            val color = try {
                withContext(Dispatchers.Default) { Graph.icons.tint(app) }
            } catch (e: Exception) {
                null
            }
            if (color != null) tint = color
        }
    }

    fun focusInfo(title: String, sub: String, color: Color?) {
        hero = title to sub
        tint = color
    }

    Box(Modifier.fillMaxSize().background(NovaColors.Bg)) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(
                    listOf(animTint.copy(alpha = 0.40f), Color.Transparent),
                    center = Offset(1500f, 0f),
                    radius = 1600f
                )
            )
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(
                    listOf(animTint.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(0f, 1300f),
                    radius = 1400f
                )
            )
        )

        Column(Modifier.fillMaxSize()) {
            TopBar(
                connected = snap.connected,
                transport = snap.transport,
                ssid = snap.ssid,
                hotspotOn = hotspot is HotspotState.On,
                notifCount = notifCount,
                onLiveTv = { onLiveTv(null) },
                onInputs = { onOverlay(Overlay.Inputs) },
                onSearch = { onOverlay(Overlay.Search) },
                onQr = { onOverlay(Overlay.QrDrop) },
                onNetwork = { onOverlay(Overlay.QuickSettings) },
                onNotifications = { onOverlay(Overlay.Notifications) },
                onSettings = { onOverlay(Overlay.QuickSettings) }
            )

            val greeting = remember(nowMs / 60_000L) { greetingFor(nowMs) }
            val dateText = remember(nowMs / 3_600_000L) {
                SimpleDateFormat("d MMMM yyyy, EEEE", Locale("tr", "TR")).format(Date(nowMs))
            }
            Crossfade(
                targetState = hero,
                label = "hero",
                modifier = Modifier.padding(horizontal = 48.dp).height(78.dp)
            ) { h ->
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                    NText(h?.first ?: greeting, size = 32.sp, weight = FontWeight.Bold)
                    NText(h?.second ?: dateText, size = 15.sp, color = NovaColors.TextDim)
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 56.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(rows, key = { it }) { rowId ->
                    val size = sizes[rowId] ?: 1
                    val w = cardWidth(size)
                    val h = cardHeight(size)
                    val isFirstRow = rows.firstOrNull() == rowId
                    when (rowId) {
                        "fav" -> Section(
                            title = "Favoriler",
                            size = size,
                            onSize = { vm.cycleSize(rowId) },
                            onUp = { vm.moveRow(rowId, -1) },
                            onDown = { vm.moveRow(rowId, 1) }
                        ) {
                            if (favs.isEmpty()) {
                                item(key = "fav-empty") {
                                    InfoCard(
                                        icon = Icons.Filled.Info,
                                        title = "Henüz favori yok",
                                        subtitle = "Uygulamaya basılı tutun",
                                        w = w,
                                        h = h,
                                        focusRequester = if (isFirstRow) firstFocus else null,
                                        onFocus = { focusInfo("Favoriler", "Bir uygulamaya basılı tutup favorilere ekleyin", null) },
                                        onClick = { }
                                    )
                                }
                            }
                            itemsIndexed(favs, key = { _, a -> a.packageName }) { i, app ->
                                AppCard(
                                    app = app,
                                    w = w,
                                    h = h,
                                    focusRequester = if (isFirstRow && i == 0) firstFocus else null,
                                    onFocus = { focusApp(app, "Favoriler") },
                                    onClick = { onLaunch(app) },
                                    onLong = { onOverlay(Overlay.AppMenu(app)) }
                                )
                            }
                        }

                        "widgets" -> Section(
                            title = "Widgetler",
                            size = size,
                            onSize = { vm.cycleSize(rowId) },
                            onUp = { vm.moveRow(rowId, -1) },
                            onDown = { vm.moveRow(rowId, 1) }
                        ) {
                            itemsIndexed(widgets, key = { _, id -> id }) { i, id ->
                                val fr = if (isFirstRow && i == 0) firstFocus else null
                                val ww = w + 40.dp
                                when (id) {
                                    "weather" -> {
                                        val wi = weather
                                        WidgetCard(
                                            icon = Icons.Filled.Cloud,
                                            title = if (wi != null && wi.city.isNotEmpty()) "Hava • ${wi.city}" else "Hava durumu",
                                            value = if (wi != null) "${wi.tempC}°C" else "—",
                                            sub = wi?.label ?: "İnternet bekleniyor",
                                            tint = Color(0xFFFBBF24),
                                            w = ww, h = h, focusRequester = fr,
                                            onFocus = { focusInfo("Hava durumu", wi?.label ?: "Veri alınamadı", Color(0xFFFBBF24)) },
                                            onClick = { }
                                        )
                                    }
                                    "nowplaying" -> {
                                        val np = nowPlaying
                                        val npSub = if (np == null) {
                                            "Bildirim erişimi gerekir"
                                        } else if (np.artist.isNotEmpty()) {
                                            np.artist
                                        } else if (np.playing) {
                                            "Çalıyor"
                                        } else {
                                            "Duraklatıldı"
                                        }
                                        WidgetCard(
                                            icon = Icons.Filled.MusicNote,
                                            title = "Şimdi çalıyor",
                                            value = np?.title ?: "Çalan yok",
                                            sub = npSub,
                                            tint = Color(0xFFF472B6),
                                            w = ww, h = h, focusRequester = fr,
                                            trailing = { Equalizer(np?.playing == true, Color(0xFFF472B6)) },
                                            onFocus = { focusInfo("Şimdi çalıyor", "Tıklayınca oynat / duraklat", Color(0xFFF472B6)) },
                                            onClick = {
                                                if (np != null) MediaWatcher.toggle(np.playing) else onOverlay(Overlay.Notifications)
                                            }
                                        )
                                    }
                                    "storage" -> {
                                        val used = (snap.storageTotal - snap.storageFree).coerceAtLeast(0L)
                                        WidgetCard(
                                            icon = Icons.Filled.Storage,
                                            title = "Sistem ve depolama",
                                            value = "${gb(used)} / ${gb(snap.storageTotal)} GB",
                                            sub = "RAM ${gb(snap.ramFree)} GB boş / ${gb(snap.ramTotal)} GB",
                                            tint = Color(0xFF38BDF8),
                                            w = ww, h = h, focusRequester = fr,
                                            onFocus = { focusInfo("Depolama ve bellek", "Gerçek zamanlı kullanım", Color(0xFF38BDF8)) },
                                            onClick = { onShortcut(Shortcuts.byId("storage")) }
                                        )
                                    }
                                    "network" -> {
                                        val linkText = if (snap.linkMbps > 0) " • ${snap.linkMbps} Mbps bağlantı" else ""
                                        WidgetCard(
                                            icon = Icons.Filled.Speed,
                                            title = snap.ssid ?: snap.transport,
                                            value = "↓ ${fmt(snap.rxMbps)} Mbps",
                                            sub = "↑ ${fmt(snap.txMbps)} Mbps$linkText",
                                            tint = Color(0xFF818CF8),
                                            w = ww, h = h, focusRequester = fr,
                                            onFocus = { focusInfo("Ağ trafiği", "Anlık indirme / yükleme hızı", Color(0xFF818CF8)) },
                                            onClick = { onOverlay(Overlay.QuickSettings) }
                                        )
                                    }
                                    "hotspot" -> {
                                        val state = hotspot
                                        val value: String
                                        val sub: String
                                        when (state) {
                                            is HotspotState.On -> { value = state.ssid; sub = "Şifre: ${state.password}" }
                                            HotspotState.Starting -> { value = "Açılıyor…"; sub = "Lütfen bekleyin" }
                                            is HotspotState.Error -> { value = "Kapalı"; sub = "Başlatılamadı • ayrıntı ayarlarda" }
                                            HotspotState.Off -> { value = "Kapalı"; sub = "Açmak için tıklayın" }
                                        }
                                        WidgetCard(
                                            icon = Icons.Filled.WifiTethering,
                                            title = "Hotspot",
                                            value = value,
                                            sub = sub,
                                            tint = if (state is HotspotState.On) NovaColors.Good else Color(0xFF94A3B8),
                                            w = ww, h = h, focusRequester = fr,
                                            onFocus = { focusInfo("Hotspot", "Tıklayınca aç / kapat", Color(0xFF34D399)) },
                                            onClick = { Graph.hotspot.toggle() }
                                        )
                                    }
                                    else -> {
                                        WidgetCard(
                                            icon = Icons.Filled.Info,
                                            title = "Cihaz",
                                            value = Build.MODEL,
                                            sub = "Android ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}",
                                            tint = Color(0xFF2DD4BF),
                                            w = ww, h = h, focusRequester = fr,
                                            onFocus = { focusInfo("Cihaz bilgisi", Build.MANUFACTURER, Color(0xFF2DD4BF)) },
                                            onClick = { onShortcut(Shortcuts.byId("about")) }
                                        )
                                    }
                                }
                            }
                            item(key = "widget-add") {
                                InfoCard(
                                    icon = Icons.Filled.Add,
                                    title = "Widget ekle / çıkar",
                                    subtitle = "Kartları seç",
                                    w = w,
                                    h = h,
                                    focusRequester = if (isFirstRow && widgets.isEmpty()) firstFocus else null,
                                    onFocus = { focusInfo("Widget seçici", "Gösterilecek kartları seçin", null) },
                                    onClick = { onOverlay(Overlay.WidgetPicker) }
                                )
                            }
                        }

                        else -> Section(
                            title = "Tüm uygulamalar",
                            size = size,
                            onSize = { vm.cycleSize(rowId) },
                            onUp = { vm.moveRow(rowId, -1) },
                            onDown = { vm.moveRow(rowId, 1) }
                        ) {
                            itemsIndexed(apps, key = { _, a -> a.packageName }) { i, app ->
                                AppCard(
                                    app = app,
                                    w = w,
                                    h = h,
                                    focusRequester = if (isFirstRow && i == 0) firstFocus else null,
                                    onFocus = { focusApp(app, "Uygulama") },
                                    onClick = { onLaunch(app) },
                                    onLong = { onOverlay(Overlay.AppMenu(app)) }
                                )
                            }
                            item(key = "apk-install") {
                                InfoCard(
                                    icon = Icons.Filled.Add,
                                    title = "APK kur",
                                    subtitle = "USB veya depolamadan",
                                    w = w,
                                    h = h,
                                    onFocus = { focusInfo("APK kur", "Dosya seçin veya telefondan gönderin", null) },
                                    onClick = onPickApk
                                )
                            }
                            item(key = "all-settings") {
                                InfoCard(
                                    icon = Icons.Filled.Settings,
                                    title = "Tüm ayarlar",
                                    subtitle = "Android TV ayarları",
                                    w = w,
                                    h = h,
                                    onFocus = { focusInfo("Tüm ayarlar", "Android TV'nin tüm ayar ekranlarına erişin", null) },
                                    onClick = onAllSettings
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBar(
    connected: Boolean,
    transport: String,
    ssid: String?,
    hotspotOn: Boolean,
    notifCount: Int,
    onLiveTv: () -> Unit,
    onInputs: () -> Unit,
    onSearch: () -> Unit,
    onQr: () -> Unit,
    onNetwork: () -> Unit,
    onNotifications: () -> Unit,
    onSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LivePill(onLiveTv)
            PillButton(icon = Icons.Filled.SettingsInputHdmi, label = "HDMI", onClick = onInputs)
            PillButton(icon = Icons.Filled.Search, onClick = onSearch)
            PillButton(icon = Icons.Filled.PhoneAndroid, onClick = onQr)
        }

        ClockPill()

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
        ) {
            if (hotspotOn) {
                PillButton(icon = Icons.Filled.WifiTethering, label = "Hotspot", iconTint = NovaColors.Good, onClick = onSettings)
            }
            val icon: ImageVector = when {
                !connected -> Icons.Filled.WifiOff
                transport == "Ethernet" -> Icons.Filled.Router
                else -> Icons.Filled.Wifi
            }
            PillButton(
                icon = icon,
                label = if (!connected) "Bağlı değil" else (ssid ?: transport),
                iconTint = if (connected) NovaColors.Good else NovaColors.Bad,
                onClick = onNetwork
            )
            PillButton(icon = Icons.Filled.Notifications, badge = notifCount, onClick = onNotifications)
            PillButton(icon = Icons.Filled.Settings, onClick = onSettings)
        }
    }
}

@Composable
private fun LivePill(onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "live")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dot"
    )
    FocusBox(
        modifier = Modifier.height(44.dp),
        shape = RoundedCornerShape(50),
        focusScale = 1.08f,
        onClick = onClick
    ) { focused ->
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .background(if (focused) Color.White else NovaColors.Glass)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(Modifier.size(10.dp).background(NovaColors.Bad.copy(alpha = alpha), CircleShape))
            NText("Canlı TV", size = 14.sp, weight = FontWeight.Medium, color = if (focused) NovaColors.Ink else NovaColors.Text)
        }
    }
}

@Composable
private fun ClockPill() {
    val now by rememberNow(5_000L)
    val time = remember(now / 5_000L) { SimpleDateFormat("HH:mm", Locale("tr", "TR")).format(Date(now)) }
    val date = remember(now / 3_600_000L) { SimpleDateFormat("d MMM EEE", Locale("tr", "TR")).format(Date(now)) }
    Row(
        modifier = Modifier.glass(RoundedCornerShape(50)).padding(horizontal = 22.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NText(date, size = 14.sp, color = NovaColors.TextDim)
        Box(Modifier.size(4.dp).background(Color.White.copy(alpha = 0.3f), CircleShape))
        NText(time, size = 18.sp, weight = FontWeight.Bold)
    }
}

@Composable
private fun Section(
    title: String,
    size: Int,
    onSize: () -> Unit,
    onUp: () -> Unit,
    onDown: () -> Unit,
    content: LazyListScope.() -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NText(
                text = title.uppercase(Locale("tr", "TR")),
                modifier = Modifier.weight(1f),
                size = 13.sp,
                color = NovaColors.TextDim,
                weight = FontWeight.SemiBold
            )
            MiniPill(label = "Boyut: ${sizeName(size)}", onClick = onSize)
            MiniPill(icon = Icons.Filled.KeyboardArrowUp, onClick = onUp)
            MiniPill(icon = Icons.Filled.KeyboardArrowDown, onClick = onDown)
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 48.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

@Composable
private fun AppCard(
    app: AppEntry,
    w: Dp,
    h: Dp,
    focusRequester: FocusRequester?,
    onFocus: () -> Unit,
    onClick: () -> Unit,
    onLong: () -> Unit
) {
    FocusBox(
        modifier = Modifier.size(w, h),
        focusRequester = focusRequester,
        onFocus = onFocus,
        onLongClick = onLong,
        onClick = onClick
    ) { focused ->
        val banner = rememberAppBanner(app)
        if (banner != null) {
            AppImage(banner, Modifier.fillMaxSize(), crop = true)
        } else {
            val icon = rememberAppIcon(app)
            Box(
                Modifier.fillMaxSize().background(
                    Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A)))
                )
            )
            AppImage(icon, Modifier.align(Alignment.TopStart).padding(14.dp).size(h * 0.48f))
            NText(
                text = app.label,
                modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
                size = 14.sp,
                weight = FontWeight.SemiBold
            )
        }
        if (!focused) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.16f)))
    }
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    w: Dp,
    h: Dp,
    focusRequester: FocusRequester? = null,
    onFocus: () -> Unit,
    onClick: () -> Unit
) {
    FocusBox(
        modifier = Modifier.size(w, h),
        focusRequester = focusRequester,
        onFocus = onFocus,
        onClick = onClick
    ) { focused ->
        Box(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(
                    if (focused) listOf(NovaColors.Accent.copy(alpha = 0.55f), Color(0xFF1E293B))
                    else listOf(Color(0xFF1E293B), Color(0xFF111A29))
                )
            )
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.align(Alignment.TopStart).padding(14.dp).size(28.dp)
        )
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            NText(title, size = 15.sp, weight = FontWeight.Bold)
            NText(subtitle, size = 11.sp, color = Color.White.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun WidgetCard(
    icon: ImageVector,
    title: String,
    value: String,
    sub: String,
    tint: Color,
    w: Dp,
    h: Dp,
    focusRequester: FocusRequester?,
    onFocus: () -> Unit,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    FocusBox(
        modifier = Modifier.size(w, h),
        focusRequester = focusRequester,
        onFocus = onFocus,
        onClick = onClick
    ) { focused ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(if (focused) Color(0xFF1B2638) else Color(0xFF111A29))
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
                NText(title, modifier = Modifier.weight(1f), size = 12.sp, color = NovaColors.TextDim)
                if (trailing != null) trailing()
            }
            NText(value, size = 20.sp, weight = FontWeight.Bold)
            NText(sub, size = 12.sp, color = NovaColors.TextDim)
        }
    }
}

@Composable
private fun Equalizer(playing: Boolean, color: Color) {
    val transition = rememberInfiniteTransition(label = "eq")
    val a by transition.animateFloat(0.3f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "a")
    val b by transition.animateFloat(0.3f, 1f, infiniteRepeatable(tween(560), RepeatMode.Reverse), label = "b")
    val c by transition.animateFloat(0.3f, 1f, infiniteRepeatable(tween(350), RepeatMode.Reverse), label = "c")
    Canvas(Modifier.size(width = 18.dp, height = 14.dp)) {
        val barWidth = size.width / 5f
        val heights = if (playing) listOf(a, b, c) else listOf(0.3f, 0.3f, 0.3f)
        heights.forEachIndexed { i, fraction ->
            drawRect(
                color = color,
                topLeft = Offset(i * barWidth * 2f, size.height * (1f - fraction)),
                size = Size(barWidth, size.height * fraction)
            )
        }
    }
}

private fun greetingFor(nowMs: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
    return when (cal.get(Calendar.HOUR_OF_DAY)) {
        in 0..5 -> "İyi geceler"
        in 6..11 -> "Günaydın"
        in 12..17 -> "İyi günler"
        else -> "İyi akşamlar"
    }
}

private fun gb(bytes: Long): String = String.format(Locale.US, "%.1f", bytes / 1_000_000_000.0)

private fun fmt(value: Float): String = String.format(Locale.US, "%.1f", value)

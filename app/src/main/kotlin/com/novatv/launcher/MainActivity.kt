package com.novatv.launcher

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.graphics.Typeface
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.File
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import android.view.KeyEvent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.novatv.launcher.data.ApkInstaller
import com.novatv.launcher.data.NotifItem
import com.novatv.launcher.data.NotificationStore
import com.novatv.launcher.ui.panels.HeadsUpCard
import com.novatv.launcher.ui.panels.QrDropDialog
import com.novatv.launcher.ui.panels.VolumePill
import com.novatv.launcher.ui.panels.VolumeState
import com.novatv.launcher.ui.panels.WidgetPickerPanel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novatv.launcher.data.AppEntry
import com.novatv.launcher.data.SettingShortcut
import com.novatv.launcher.data.openShortcut
import com.novatv.launcher.ui.home.HomeScreen
import com.novatv.launcher.ui.home.HomeViewModel
import com.novatv.launcher.ui.home.Overlay
import com.novatv.launcher.ui.livetv.LiveTvScreen
import com.novatv.launcher.ui.livetv.LiveTvViewModel
import com.novatv.launcher.ui.panels.AppMenuDialog
import com.novatv.launcher.ui.panels.InputsPanel
import com.novatv.launcher.ui.panels.NotificationsPanel
import com.novatv.launcher.ui.panels.QuickSettingsPanel
import com.novatv.launcher.ui.panels.SearchOverlay
import com.novatv.launcher.ui.settings.AllSettingsScreen
import com.novatv.launcher.ui.SafeHome
import com.novatv.launcher.ui.theme.NovaTheme

private sealed interface Screen {
    data object Home : Screen
    data class LiveTv(val inputId: String?) : Screen
    data object AllSettings : Screen
}

class MainActivity : ComponentActivity() {
    private val homeSignal = mutableIntStateOf(0)

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("nova", MODE_PRIVATE)
        val safeMode = prefs.getInt("crash_count", 0) >= 1
        val lastTrace = try {
            File(filesDir, "crash_last.txt").takeIf { it.exists() }?.readText().orEmpty()
        } catch (e: Exception) {
            ""
        }
        File(filesDir, "crash.txt").delete()
        if (safeMode) {
            setContent {
                NovaTheme {
                    SafeHome(
                        trace = lastTrace,
                        onRetry = {
                            prefs.edit().putInt("crash_count", 0).apply()
                            recreate()
                        },
                        onLaunch = { app ->
                            if (!Graph.apps.launch(app)) {
                                Toast.makeText(this, "${app.label} açılamadı", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
            return
        }
        // HOME tuşu: launcher zaten açıkken ana ekrana dön.
        addOnNewIntentListener { homeSignal.intValue++ }
        requestPermissionsOnce()
        setContent {
            NovaTheme {
                NovaRoot(homeSignal.intValue, onRequestPermissions = { requestPermissions(force = true) })
            }
        }
    }

    /** Önceki açılışta çökme olduysa, Compose'a girmeden hatayı düz View ile gösterir. */
    /** Ses tuşlarını launcher yakalar ve yatay ses çubuğunu gösterir. */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        if (code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN || code == KeyEvent.KEYCODE_VOLUME_MUTE) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (code) {
                    KeyEvent.KEYCODE_VOLUME_UP -> Graph.system.adjustVolume(1)
                    KeyEvent.KEYCODE_VOLUME_DOWN -> Graph.system.adjustVolume(-1)
                    else -> Graph.system.toggleMute()
                }
                VolumeState.show()
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    private fun showCrashReport(report: String) {
        val title = TextView(this).apply {
            text = "NovaTV önceki açılışta çöktü — bu ekranın fotoğrafını gönderin"
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(48, 32, 48, 16)
        }
        val body = TextView(this).apply {
            text = report
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(0xFFFCA5A5.toInt())
            setPadding(48, 8, 48, 8)
        }
        val scroll = ScrollView(this).apply {
            isFocusable = true
            addView(body)
        }
        val button = Button(this).apply {
            text = "Yine de başlat"
            setOnClickListener { recreate() }
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF05070D.toInt())
            addView(title)
            addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(button)
        }
        setContentView(root)
        scroll.requestFocus()
    }

    private fun requestPermissionsOnce() {
        val prefs = getSharedPreferences("nova", MODE_PRIVATE)
        if (prefs.getBoolean("permissions_asked", false)) return
        prefs.edit().putBoolean("permissions_asked", true).apply()
        requestPermissions(force = false)
    }

    private fun requestPermissions(force: Boolean) {
        val wanted = buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.NEARBY_WIFI_DEVICES)
            if (Build.VERSION.SDK_INT >= 31) add(Manifest.permission.BLUETOOTH_CONNECT)
            add("com.android.providers.tv.permission.READ_EPG_DATA")
        }.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (wanted.isNotEmpty()) {
            try {
                permissionLauncher.launch(wanted.toTypedArray())
            } catch (e: Exception) {
                Toast.makeText(this, "Bu cihazda izin penceresi yok", Toast.LENGTH_SHORT).show()
            }
        } else if (force) {
            Toast.makeText(this, "Gerekli izinler zaten verilmiş", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
private fun NovaRoot(homeSignal: Int, onRequestPermissions: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val homeVm: HomeViewModel = viewModel()
    val liveVm: LiveTvViewModel = viewModel()
    val listState = rememberLazyListState()
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var overlay by remember { mutableStateOf<Overlay?>(null) }

    LaunchedEffect(homeSignal) {
        if (homeSignal > 0) {
            screen = Screen.Home
            overlay = null
        }
    }

    LaunchedEffect(Unit) {
        delay(6_000)
        context.getSharedPreferences("nova", android.content.Context.MODE_PRIVATE).edit().putInt("crash_count", 0).apply()
    }

    val startApp: (AppEntry) -> Unit = { app ->
        if (!Graph.apps.launch(app)) {
            Toast.makeText(context, "${app.label} açılamadı", Toast.LENGTH_SHORT).show()
        }
    }
    val openSetting: (SettingShortcut) -> Unit = { shortcut -> context.openShortcut(shortcut) }

    val apkPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val file = withContext(Dispatchers.IO) {
                    try {
                        val target = File(ApkInstaller.apkDir(context), "secilen.apk")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            target.outputStream().use { out -> input.copyTo(out) }
                        }
                        target
                    } catch (e: Exception) {
                        null
                    }
                }
                if (file == null || !ApkInstaller.install(context, file)) {
                    Toast.makeText(context, "APK kurulamadı", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    val pickApk: () -> Unit = {
        try {
            apkPicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream"))
        } catch (e: Exception) {
            Toast.makeText(context, "Bu cihazda dosya seçici bulunamadı", Toast.LENGTH_SHORT).show()
        }
    }

    // Yeni bildirimde üstte yüzen kart (Heads-Up).
    val notifs by NotificationStore.items.collectAsStateWithLifecycle()
    val startedAt = remember { System.currentTimeMillis() }
    var lastCount by remember { mutableIntStateOf(notifs.size) }
    var heads by remember { mutableStateOf<NotifItem?>(null) }
    LaunchedEffect(notifs) {
        if (notifs.size > lastCount) {
            val newest = notifs.firstOrNull()
            if (newest != null && newest.time >= startedAt - 1_000L) heads = newest
        }
        lastCount = notifs.size
    }
    LaunchedEffect(heads) {
        if (heads != null) {
            delay(4_500)
            heads = null
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (val s = screen) {
            Screen.Home -> HomeScreen(
                vm = homeVm,
                listState = listState,
                onLiveTv = { screen = Screen.LiveTv(it) },
                onAllSettings = { screen = Screen.AllSettings },
                onOverlay = { overlay = it },
                onShortcut = openSetting,
                onLaunch = startApp,
                onPickApk = pickApk
            )
            is Screen.LiveTv -> LiveTvScreen(
                vm = liveVm,
                initialInputId = s.inputId,
                onExit = { screen = Screen.Home },
                onRequestPermissions = onRequestPermissions
            )
            Screen.AllSettings -> AllSettingsScreen(
                onShortcut = openSetting,
                onBack = { screen = Screen.Home }
            )
        }
        VolumePill(Modifier.align(Alignment.TopCenter))
        val card = heads
        if (card != null) HeadsUpCard(card, Modifier.align(Alignment.TopEnd))
    }

    val snapshot by homeVm.snapshot.collectAsStateWithLifecycle()
    val inputs by homeVm.inputs.collectAsStateWithLifecycle()
    val apps by homeVm.allApps.collectAsStateWithLifecycle()
    val widgets by homeVm.widgets.collectAsStateWithLifecycle()

    when (val o = overlay) {
        null -> Unit
        Overlay.QuickSettings -> QuickSettingsPanel(
            snapshot = snapshot,
            onShortcut = openSetting,
            onAllSettings = { overlay = null; screen = Screen.AllSettings },
            onDismiss = { overlay = null }
        )
        Overlay.Notifications -> NotificationsPanel(
            onShortcut = openSetting,
            onDismiss = { overlay = null }
        )
        Overlay.Inputs -> InputsPanel(
            inputs = inputs,
            onLiveTv = { overlay = null; screen = Screen.LiveTv(it) },
            onDismiss = { overlay = null }
        )
        Overlay.Search -> SearchOverlay(
            apps = apps,
            onApp = startApp,
            onShortcut = openSetting,
            onChannel = { ch ->
                liveVm.select(ch)
                screen = Screen.LiveTv(null)
            },
            onDismiss = { overlay = null }
        )
        Overlay.QrDrop -> QrDropDialog(
            onPickApk = { overlay = null; pickApk() },
            onDismiss = { overlay = null }
        )
        Overlay.WidgetPicker -> WidgetPickerPanel(
            widgets = widgets,
            onToggle = { homeVm.toggleWidget(it) },
            onDismiss = { overlay = null }
        )
        is Overlay.AppMenu -> {
            val favorites by homeVm.favorites.collectAsStateWithLifecycle()
            val isFavorite = favorites.any { it.packageName == o.app.packageName }
            AppMenuDialog(
                app = o.app,
                isFavorite = isFavorite,
                onLaunch = { overlay = null; startApp(o.app) },
                onToggleFavorite = { homeVm.toggleFavorite(o.app.packageName); overlay = null },
                onMove = { homeVm.moveFavorite(o.app.packageName, it) },
                onInfo = { overlay = null; Graph.apps.openAppInfo(o.app.packageName) },
                onUninstall = { overlay = null; Graph.apps.uninstall(o.app.packageName) },
                onDismiss = { overlay = null }
            )
        }
    }
}

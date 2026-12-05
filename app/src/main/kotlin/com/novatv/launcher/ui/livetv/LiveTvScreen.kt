package com.novatv.launcher.ui.livetv

import android.media.tv.TvContract
import android.media.tv.TvInputManager
import android.media.tv.TvTrackInfo
import android.media.tv.TvView
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsInputHdmi
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.novatv.launcher.Graph
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novatv.launcher.data.InputKind
import com.novatv.launcher.data.TvChannel
import com.novatv.launcher.data.TvProgram
import com.novatv.launcher.data.openSystemLiveTv
import com.novatv.launcher.data.openTvSetup
import com.novatv.launcher.ui.components.FocusBox
import com.novatv.launcher.ui.components.NText
import com.novatv.launcher.ui.components.PanelButton
import com.novatv.launcher.ui.components.PillButton
import com.novatv.launcher.ui.components.ProgressLine
import com.novatv.launcher.ui.panels.InputsPanel
import com.novatv.launcher.ui.theme.NovaColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.view.KeyEvent as AKeyEvent

private enum class Panel { None, Channels, Tracks }

@Composable
fun LiveTvScreen(
    vm: LiveTvViewModel,
    initialInputId: String?,
    onExit: () -> Unit,
    onRequestPermissions: () -> Unit
) {
    val context = LocalContext.current
    val channels by vm.channels.collectAsStateWithLifecycle()
    val inputs by vm.inputs.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val current by vm.current.collectAsStateWithLifecycle()
    val passthrough by vm.passthrough.collectAsStateWithLifecycle()
    val programs by vm.programs.collectAsStateWithLifecycle()

    var tvView by remember { mutableStateOf<TvView?>(null) }
    var videoReady by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Kanal ayarlanıyor…") }
    var audioTracks by remember { mutableStateOf<List<TvTrackInfo>>(emptyList()) }
    var subTracks by remember { mutableStateOf<List<TvTrackInfo>>(emptyList()) }
    var selectedAudio by remember { mutableStateOf<String?>(null) }
    var selectedSub by remember { mutableStateOf<String?>(null) }
    var panel by remember { mutableStateOf(Panel.None) }
    var showSources by remember { mutableStateOf(false) }
    var banner by remember { mutableStateOf(false) }
    var numberBuffer by remember { mutableStateOf("") }
    val rootFocus = remember { FocusRequester() }

    val playable = current != null || passthrough != null

    LaunchedEffect(initialInputId) { vm.load(initialInputId) }

    // Seçili kanal / HDMI değişince TvView'i ayarla.
    LaunchedEffect(tvView, current, passthrough) {
        val view = tvView ?: return@LaunchedEffect
        val ch = current
        val pass = passthrough
        videoReady = false
        statusText = "Kanal ayarlanıyor…"
        audioTracks = emptyList()
        subTracks = emptyList()
        try {
            when {
                pass != null -> view.tune(pass.id, TvContract.buildChannelUriForPassthroughInput(pass.id))
                ch != null -> view.tune(ch.inputId, TvContract.buildChannelUri(ch.id))
            }
        } catch (e: Exception) {
            statusText = "Yayın açılamadı: ${e.message}"
        }
    }

    DisposableEffect(tvView) {
        onDispose { tvView?.reset() }
    }

    LaunchedEffect(current?.id, passthrough?.id) {
        if (current != null || passthrough != null) {
            banner = true
            delay(5_000)
            banner = false
        }
    }

    LaunchedEffect(numberBuffer) {
        if (numberBuffer.isNotEmpty()) {
            delay(1_600)
            if (!vm.jumpToNumber(numberBuffer)) {
                Toast.makeText(context, "Kanal ${numberBuffer} yok", Toast.LENGTH_SHORT).show()
            }
            numberBuffer = ""
        }
    }

    LaunchedEffect(panel, playable, loading) {
        if (panel == Panel.None && playable) runCatching { rootFocus.requestFocus() }
    }

    BackHandler {
        if (panel != Panel.None) panel = Panel.None else onExit()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown || panel != Panel.None || !playable) {
                    return@onKeyEvent false
                }
                val code = event.nativeKeyEvent.keyCode
                when (code) {
                    AKeyEvent.KEYCODE_DPAD_UP, AKeyEvent.KEYCODE_CHANNEL_UP -> { vm.step(1); true }
                    AKeyEvent.KEYCODE_DPAD_DOWN, AKeyEvent.KEYCODE_CHANNEL_DOWN -> { vm.step(-1); true }
                    AKeyEvent.KEYCODE_DPAD_CENTER, AKeyEvent.KEYCODE_ENTER,
                    AKeyEvent.KEYCODE_NUMPAD_ENTER, AKeyEvent.KEYCODE_DPAD_LEFT, AKeyEvent.KEYCODE_GUIDE -> {
                        panel = Panel.Channels; true
                    }
                    AKeyEvent.KEYCODE_DPAD_RIGHT -> { panel = Panel.Tracks; true }
                    AKeyEvent.KEYCODE_INFO, AKeyEvent.KEYCODE_MENU -> { banner = true; true }
                    in AKeyEvent.KEYCODE_0..AKeyEvent.KEYCODE_9 -> {
                        numberBuffer += (code - AKeyEvent.KEYCODE_0).toString(); true
                    }
                    else -> false
                }
            }
            .focusRequester(rootFocus)
            .focusable()
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val view = TvView(ctx)
                view.keepScreenOn = true
                view.setCallback(object : TvView.TvInputCallback() {
                    override fun onVideoAvailable(inputId: String) {
                        videoReady = true
                    }

                    override fun onVideoUnavailable(inputId: String, reason: Int) {
                        videoReady = false
                        statusText = when (reason) {
                            TvInputManager.VIDEO_UNAVAILABLE_REASON_TUNING -> "Kanal ayarlanıyor…"
                            TvInputManager.VIDEO_UNAVAILABLE_REASON_WEAK_SIGNAL -> "Zayıf sinyal — anten / LNB kablosunu kontrol edin"
                            TvInputManager.VIDEO_UNAVAILABLE_REASON_BUFFERING -> "Arabelleğe alınıyor…"
                            TvInputManager.VIDEO_UNAVAILABLE_REASON_AUDIO_ONLY -> "Yalnızca ses yayını"
                            else -> "Yayın alınamıyor"
                        }
                    }

                    override fun onConnectionFailed(inputId: String) {
                        videoReady = false
                        statusText = "Kaynağa bağlanılamadı"
                    }

                    override fun onTracksChanged(inputId: String, tracks: List<TvTrackInfo>) {
                        audioTracks = tracks.filter { it.type == TvTrackInfo.TYPE_AUDIO }
                        subTracks = tracks.filter { it.type == TvTrackInfo.TYPE_SUBTITLE }
                        selectedAudio = view.getSelectedTrack(TvTrackInfo.TYPE_AUDIO)
                        selectedSub = view.getSelectedTrack(TvTrackInfo.TYPE_SUBTITLE)
                    }

                    override fun onTrackSelected(inputId: String, type: Int, trackId: String?) {
                        if (type == TvTrackInfo.TYPE_AUDIO) selectedAudio = trackId
                        if (type == TvTrackInfo.TYPE_SUBTITLE) selectedSub = trackId
                    }
                })
                view
            },
            update = { view -> if (tvView !== view) tvView = view }
        )

        if (loading) {
            CenterStatus("Kanallar yükleniyor…")
        } else if (playable && !videoReady && panel == Panel.None) {
            CenterStatus(statusText)
        }

        if (numberBuffer.isNotEmpty()) {
            NText(
                text = numberBuffer,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(48.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                size = 48.sp,
                weight = FontWeight.Bold,
                color = NovaColors.Accent
            )
        }

        AnimatedVisibility(
            visible = banner && panel == Panel.None && playable,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(300)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            InfoBanner(
                channel = current,
                inputLabel = passthrough?.label,
                programs = programs
            )
        }

        if (!loading && !playable) {
            EmptyState(
                message = error ?: "Kanal bulunamadı. Uydu / anten taraması yapılmamış olabilir.",
                onSetup = {
                    val tuner = inputs.firstOrNull { it.kind == InputKind.TUNER }
                    if (!context.openTvSetup(tuner)) {
                        Toast.makeText(context, "Kurulum ekranı açılamadı", Toast.LENGTH_SHORT).show()
                    }
                },
                onPermission = onRequestPermissions,
                onSystemTv = {
                    if (!context.openSystemLiveTv()) {
                        Toast.makeText(context, "Sistem TV uygulaması bulunamadı", Toast.LENGTH_SHORT).show()
                    }
                },
                onRetry = { vm.load(initialInputId) },
                onBack = onExit
            )
        }

        when (panel) {
            Panel.Channels -> ChannelPanel(
                modifier = Modifier.align(Alignment.CenterStart),
                channels = channels,
                currentId = current?.id,
                onSelect = { vm.select(it); panel = Panel.None },
                onSources = { showSources = true },
                onClose = { panel = Panel.None }
            )
            Panel.Tracks -> TracksPanel(
                modifier = Modifier.align(Alignment.CenterEnd),
                audio = audioTracks,
                subtitles = subTracks,
                selectedAudio = selectedAudio,
                selectedSub = selectedSub,
                onAudio = { id -> tvView?.selectTrack(TvTrackInfo.TYPE_AUDIO, id) },
                onSubtitle = { id ->
                    tvView?.setCaptionEnabled(id != null)
                    tvView?.selectTrack(TvTrackInfo.TYPE_SUBTITLE, id)
                },
                onClose = { panel = Panel.None }
            )
            Panel.None -> Unit
        }
    }

    if (showSources) {
        InputsPanel(
            inputs = inputs,
            onLiveTv = { id ->
                showSources = false
                panel = Panel.None
                vm.load(id)
            },
            onDismiss = { showSources = false }
        )
    }
}

@Composable
private fun CenterStatus(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        NText(
            text = text,
            modifier = Modifier
                .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(50))
                .padding(horizontal = 28.dp, vertical = 14.dp),
            size = 18.sp,
            weight = FontWeight.Medium
        )
    }
}

private val timeFormat get() = SimpleDateFormat("HH:mm", Locale("tr", "TR"))

@Composable
private fun InfoBanner(channel: TvChannel?, inputLabel: String?, programs: List<TvProgram>) {
    val now = System.currentTimeMillis()
    val currentProgram = programs.firstOrNull { now in it.startMs..it.endMs } ?: programs.firstOrNull()
    val nextProgram = programs.firstOrNull { currentProgram != null && it.startMs >= currentProgram.endMs }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))))
            .padding(horizontal = 56.dp, vertical = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        NText(
            text = channel?.number ?: "HDMI",
            size = 44.sp,
            weight = FontWeight.Bold,
            color = NovaColors.Accent
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NText(channel?.name ?: inputLabel ?: "Kaynak", size = 26.sp, weight = FontWeight.Bold)
                if (channel != null) {
                    NText(
                        channel.typeLabel,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                        size = 12.sp
                    )
                }
            }
            if (currentProgram != null) {
                NText(
                    "${timeFormat.format(Date(currentProgram.startMs))} – ${timeFormat.format(Date(currentProgram.endMs))}  ${currentProgram.title}",
                    size = 16.sp
                )
                val total = (currentProgram.endMs - currentProgram.startMs).coerceAtLeast(1L)
                ProgressLine(
                    progress = ((now - currentProgram.startMs).toFloat() / total),
                    modifier = Modifier.fillMaxWidth(0.5f)
                )
                if (nextProgram != null) {
                    NText(
                        "Sırada: ${timeFormat.format(Date(nextProgram.startMs))}  ${nextProgram.title}",
                        size = 13.sp,
                        color = NovaColors.TextDim
                    )
                }
            } else if (channel != null) {
                NText("Program bilgisi yok", size = 14.sp, color = NovaColors.TextDim)
            }
        }
        NText(
            "▲▼ kanal    OK liste    ▶ ses / altyazı    0-9 kanal no",
            size = 12.sp,
            color = NovaColors.TextDim
        )
    }
}

@Composable
private fun EmptyState(
    message: String,
    onSetup: () -> Unit,
    onPermission: () -> Unit,
    onSystemTv: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(200)
        runCatching { first.requestFocus() }
    }
    Box(Modifier.fillMaxSize().background(Color(0xFF05070D)), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.width(560.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Filled.LiveTv, null, tint = NovaColors.Accent, modifier = Modifier.size(44.dp))
            NText("Canlı TV kanalları açılamadı", size = 26.sp, weight = FontWeight.Bold)
            NText(message, size = 14.sp, color = NovaColors.TextDim, maxLines = 4)
            NText(
                "Uydu kanalları için TV'nizin kendi tuner'ı (DVB-S) Android TV girişi olarak kurulmuş olmalıdır. " +
                    "Önce kanal / uydu taraması yapın, sonra kanal okuma izni verin.",
                size = 12.sp,
                color = NovaColors.TextDim,
                maxLines = 4
            )
            Box(Modifier.size(6.dp))
            PanelButton(title = "Kanal / uydu taramasını başlat", icon = Icons.Filled.Settings, focusRequester = first, onClick = onSetup)
            PanelButton(title = "Kanal okuma iznini iste", icon = Icons.Filled.PlayArrow, onClick = onPermission)
            PanelButton(title = "Sistem Canlı TV uygulamasını aç", icon = Icons.Filled.LiveTv, onClick = onSystemTv)
            PanelButton(title = "Yeniden dene", icon = Icons.Filled.Refresh, onClick = onRetry)
            PanelButton(title = "Geri", icon = Icons.Filled.ArrowBack, onClick = onBack)
        }
    }
}

@Composable
private fun ChannelPanel(
    modifier: Modifier,
    channels: List<TvChannel>,
    currentId: Long?,
    onSelect: (TvChannel) -> Unit,
    onSources: () -> Unit,
    onClose: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var type by remember { mutableStateOf<String?>(null) }
    val types = remember(channels) { channels.map { it.typeLabel }.distinct() }
    val filtered = remember(channels, query, type) {
        val q = query.trim().lowercase(Locale("tr", "TR"))
        channels.filter { ch ->
            (type == null || ch.typeLabel == type) &&
                (q.isEmpty() || ch.name.lowercase(Locale("tr", "TR")).contains(q) || ch.number.startsWith(q))
        }
    }
    val currentIndex = filtered.indexOfFirst { it.id == currentId }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (currentIndex - 3).coerceAtLeast(0))
    val currentFocus = remember { FocusRequester() }
    val fallbackFocus = remember { FocusRequester() }
    val searchFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(250)
        val ok = runCatching { if (currentIndex >= 0) currentFocus.requestFocus() else fallbackFocus.requestFocus() }
        if (ok.isFailure) runCatching { fallbackFocus.requestFocus() }
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(440.dp)
            .background(Brush.horizontalGradient(listOf(Color(0xF2080C14), Color(0xE6080C14))))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NText("Kanallar", modifier = Modifier.weight(1f), size = 24.sp, weight = FontWeight.Bold)
            PillButton(icon = Icons.Filled.SettingsInputHdmi, focusRequester = fallbackFocus, onClick = onSources)
            PillButton(icon = Icons.Filled.Close, onClick = onClose)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NovaColors.Glass, RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.Search, null, tint = NovaColors.TextDim, modifier = Modifier.size(18.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(color = NovaColors.Text, fontSize = 16.sp),
                cursorBrush = SolidColor(NovaColors.Accent),
                modifier = Modifier.weight(1f).focusRequester(searchFocus),
                decorationBox = { inner ->
                    Box {
                        if (query.isEmpty()) NText("Kanal adı veya numarası", size = 16.sp, color = NovaColors.TextDim)
                        inner()
                    }
                }
            )
        }
        if (types.size > 1) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillButton(label = if (type == null) "● Tümü" else "Tümü", onClick = { type = null })
                types.forEach { t ->
                    PillButton(label = if (type == t) "● $t" else t, onClick = { type = if (type == t) null else t })
                }
            }
        }
        NText("${filtered.size} kanal", size = 12.sp, color = NovaColors.TextDim)
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filtered, key = { it.id }) { ch ->
                val isCurrent = ch.id == currentId
                FocusBox(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    focusScale = 1.02f,
                    focusRequester = if (isCurrent) currentFocus else null,
                    onClick = { onSelect(ch) }
                ) { focused ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                when {
                                    focused -> Color.White
                                    isCurrent -> NovaColors.Accent.copy(alpha = 0.22f)
                                    else -> NovaColors.Glass
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val ink = if (focused) NovaColors.Ink else NovaColors.Text
                        NText(ch.number, modifier = Modifier.width(48.dp), size = 15.sp, weight = FontWeight.Bold, color = if (focused) NovaColors.Ink else NovaColors.Accent)
                        val program by produceState<TvProgram?>(null, ch.id) {
                            value = withContext(Dispatchers.IO) {
                                val now = System.currentTimeMillis()
                                Graph.tv.programs(ch.id).firstOrNull { now in it.startMs..it.endMs }
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            NText(ch.name, size = 16.sp, color = ink)
                            val p = program
                            if (p != null) {
                                NText(p.title, size = 12.sp, color = if (focused) NovaColors.Ink.copy(alpha = 0.7f) else NovaColors.TextDim)
                                val total = (p.endMs - p.startMs).coerceAtLeast(1L)
                                ProgressLine(
                                    progress = (System.currentTimeMillis() - p.startMs).toFloat() / total,
                                    modifier = Modifier.fillMaxWidth(0.8f)
                                )
                            }
                        }
                        NText(ch.typeLabel, size = 11.sp, color = if (focused) NovaColors.Ink.copy(alpha = 0.7f) else NovaColors.TextDim)
                        if (isCurrent) Icon(Icons.Filled.PlayArrow, null, tint = if (focused) NovaColors.Ink else NovaColors.Accent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

private fun trackLabel(track: TvTrackInfo, index: Int): String {
    val description = track.description?.toString()?.takeIf { it.isNotBlank() }
    if (description != null) return description
    val code = track.language
    if (!code.isNullOrBlank()) {
        val name = Locale(code).getDisplayLanguage(Locale("tr", "TR"))
        if (name.isNotBlank()) return name.replaceFirstChar { it.uppercase(Locale("tr", "TR")) }
    }
    return "Parça ${index + 1}"
}

@Composable
private fun TracksPanel(
    modifier: Modifier,
    audio: List<TvTrackInfo>,
    subtitles: List<TvTrackInfo>,
    selectedAudio: String?,
    selectedSub: String?,
    onAudio: (String) -> Unit,
    onSubtitle: (String?) -> Unit,
    onClose: () -> Unit
) {
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(200)
        runCatching { first.requestFocus() }
    }
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(420.dp)
            .background(Color(0xF2080C14))
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NText("Ses ve altyazı", modifier = Modifier.weight(1f), size = 24.sp, weight = FontWeight.Bold)
            PillButton(icon = Icons.Filled.Close, focusRequester = first, onClick = onClose)
        }
        NText("SES", size = 12.sp, color = NovaColors.TextDim, weight = FontWeight.SemiBold)
        if (audio.isEmpty()) {
            NText("Bu yayında seçilebilir ses parçası bildirilmedi", size = 13.sp, color = NovaColors.TextDim, maxLines = 2)
        }
        audio.forEachIndexed { i, t ->
            PanelButton(
                title = trackLabel(t, i),
                trailing = if (t.id == selectedAudio) "✓" else null,
                onClick = { onAudio(t.id) }
            )
        }
        NText("ALTYAZI", modifier = Modifier.padding(top = 12.dp), size = 12.sp, color = NovaColors.TextDim, weight = FontWeight.SemiBold)
        PanelButton(
            title = "Kapalı",
            icon = Icons.Filled.ClosedCaption,
            trailing = if (selectedSub == null) "✓" else null,
            onClick = { onSubtitle(null) }
        )
        subtitles.forEachIndexed { i, t ->
            PanelButton(
                title = trackLabel(t, i),
                trailing = if (t.id == selectedSub) "✓" else null,
                onClick = { onSubtitle(t.id) }
            )
        }
    }
}

@Suppress("unused")
private fun passthroughUri(inputId: String): Uri = TvContract.buildChannelUriForPassthroughInput(inputId)

package com.novatv.launcher.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novatv.launcher.DiagActivity
import com.novatv.launcher.Graph
import com.novatv.launcher.data.AppEntry
import com.novatv.launcher.data.openShortcut
import com.novatv.launcher.data.Shortcuts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Güvenli mod: ana ekran çökerse açılır. Yalnızca düz Compose bileşenleri kullanır.
 * Uygulamalar çalışır, çökme nedeni üstte görünür.
 */
@Composable
fun SafeHome(trace: String, onRetry: () -> Unit, onLaunch: (AppEntry) -> Unit) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    val first = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) {
            try {
                Graph.apps.loadApps()
            } catch (e: Exception) {
                emptyList()
            }
        }
        delay(300)
        runCatching { first.requestFocus() }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF05070D)).padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("NovaTV güvenli mod", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(
            "Ana ekran önceki açılışta çöktü. Aşağıdaki hata metninin fotoğrafını gönderin; uygulamalarınız yine de çalışır.",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp
        )
        if (trace.isNotBlank()) {
            Text(
                text = trace.lines().take(14).joinToString("\n"),
                color = Color(0xFFFCA5A5),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 14,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SafeButton("Normal modu dene", Modifier.focusRequester(first), onRetry)
            SafeButton("Tüm ayarlar", Modifier) { context.openShortcut(Shortcuts.byId("allsettings")) }
            SafeButton("Tanı ekranı", Modifier) { openDiag(context) }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(170.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                SafeButton(app.label, Modifier) { onLaunch(app) }
            }
        }
    }
}

private fun openDiag(context: Context) {
    try {
        context.startActivity(Intent(context, DiagActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        // tanı ekranı açılamadı
    }
}

@Composable
private fun SafeButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .background(if (focused) Color.White else Color(0xFF1E293B), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = label,
            color = if (focused) Color(0xFF0B1220) else Color.White,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

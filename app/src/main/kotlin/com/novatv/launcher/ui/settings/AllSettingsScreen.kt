package com.novatv.launcher.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novatv.launcher.data.SettingShortcut
import com.novatv.launcher.data.Shortcuts
import com.novatv.launcher.ui.components.FocusBox
import com.novatv.launcher.ui.components.NText
import com.novatv.launcher.ui.components.PillButton
import com.novatv.launcher.ui.theme.NovaColors
import kotlinx.coroutines.delay

/** Android TV'nin tüm ayar ekranlarına tek yerden erişim. */
@Composable
fun AllSettingsScreen(onShortcut: (SettingShortcut) -> Unit, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(250)
        runCatching { first.requestFocus() }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0B1220), NovaColors.Bg)))
            .padding(horizontal = 48.dp, vertical = 24.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            PillButton(icon = Icons.Filled.ArrowBack, label = "Geri", onClick = onBack)
            Column(Modifier.padding(start = 20.dp)) {
                NText("Tüm ayarlar", size = 30.sp, weight = FontWeight.Bold)
                NText("Android TV sistem ayarlarına doğrudan kısayollar", size = 14.sp, color = NovaColors.TextDim)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            var isFirst = true
            Shortcuts.sections.forEach { section ->
                item(span = { GridItemSpan(maxLineSpan) }, key = "h-$section") {
                    NText(
                        section.uppercase(java.util.Locale("tr", "TR")),
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
                        size = 13.sp,
                        color = NovaColors.Accent,
                        weight = FontWeight.SemiBold
                    )
                }
                val inSection = Shortcuts.all.filter { it.section == section }
                inSection.forEach { s ->
                    val requester = if (isFirst) first else null
                    isFirst = false
                    item(key = s.id) {
                        SettingTile(s, requester) { onShortcut(s) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingTile(shortcut: SettingShortcut, focusRequester: FocusRequester?, onClick: () -> Unit) {
    FocusBox(
        modifier = Modifier.fillMaxWidth().height(96.dp),
        shape = RoundedCornerShape(16.dp),
        focusScale = 1.05f,
        focusRequester = focusRequester,
        onClick = onClick
    ) { focused ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(if (focused) Color.White else Color(0xFF111A29))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = shortcut.icon,
                contentDescription = null,
                tint = if (focused) NovaColors.Ink else NovaColors.Accent,
                modifier = Modifier.size(30.dp)
            )
            Column(Modifier.weight(1f)) {
                NText(shortcut.title, size = 15.sp, weight = FontWeight.SemiBold, color = if (focused) NovaColors.Ink else NovaColors.Text)
                NText(shortcut.subtitle, size = 11.sp, maxLines = 2, color = if (focused) NovaColors.Ink.copy(alpha = 0.7f) else NovaColors.TextDim)
            }
        }
    }
}

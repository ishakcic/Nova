package com.novatv.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.novatv.launcher.data.LauncherPrefs

class NovaThemeDef(val id: String, val label: String, val accent: Color, val glow: Color)

object NovaThemes {
    val all = listOf(
        NovaThemeDef("sky", "Okyanus", Color(0xFF38BDF8), Color(0xFF0EA5E9)),
        NovaThemeDef("emerald", "Zümrüt", Color(0xFF34D399), Color(0xFF10B981)),
        NovaThemeDef("purple", "Nebula", Color(0xFFC084FC), Color(0xFF9333EA)),
        NovaThemeDef("amber", "Altın", Color(0xFFFBBF24), Color(0xFFF59E0B))
    )

    fun byId(id: String): NovaThemeDef = all.firstOrNull { it.id == id } ?: all[0]
}

object ThemeState {
    var current by mutableStateOf(NovaThemes.byId(LauncherPrefs.theme()))
        private set

    fun set(theme: NovaThemeDef) {
        current = theme
        LauncherPrefs.saveTheme(theme.id)
    }
}

object NovaColors {
    val Bg = Color(0xFF05070D)
    val Panel = Color(0xFF0E1522)
    val Accent: Color get() = ThemeState.current.accent
    val Text = Color(0xFFF8FAFC)
    val TextDim = Color(0xFF94A3B8)
    val Ink = Color(0xFF0B1220)
    val Glass = Color.White.copy(alpha = 0.08f)
    val GlassBorder = Color.White.copy(alpha = 0.12f)
    val Good = Color(0xFF34D399)
    val Bad = Color(0xFFFB7185)
}

@Composable
fun NovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = NovaColors.Accent,
            background = NovaColors.Bg,
            surface = NovaColors.Panel,
            onSurface = NovaColors.Text,
            onBackground = NovaColors.Text
        ),
        content = content
    )
}

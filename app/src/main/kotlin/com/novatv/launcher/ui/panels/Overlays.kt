package com.novatv.launcher.ui.panels

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novatv.launcher.Graph
import com.novatv.launcher.data.NotifItem
import com.novatv.launcher.ui.components.NText
import com.novatv.launcher.ui.components.ProgressLine
import com.novatv.launcher.ui.theme.NovaColors
import kotlinx.coroutines.delay

/** Ses tuşlarına basılınca üstte beliren yatay ses çubuğunun durumu. */
object VolumeState {
    var visible by mutableStateOf(false)
    var level by mutableIntStateOf(0)
    var max by mutableIntStateOf(15)
    var muted by mutableStateOf(false)
    var tick by mutableIntStateOf(0)

    fun show() {
        val info = Graph.system.volumeInfo()
        level = info.first
        max = info.second
        muted = info.third
        tick++
    }
}

@Composable
fun VolumePill(modifier: Modifier = Modifier) {
    LaunchedEffect(VolumeState.tick) {
        if (VolumeState.tick > 0) {
            VolumeState.visible = true
            delay(2_200)
            VolumeState.visible = false
        }
    }
    AnimatedVisibility(
        visible = VolumeState.visible,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut(),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .padding(top = 24.dp)
                .background(Color(0xF2101826), RoundedCornerShape(50))
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = if (VolumeState.muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                contentDescription = null,
                tint = NovaColors.Accent,
                modifier = Modifier.size(24.dp)
            )
            ProgressLine(
                progress = if (VolumeState.muted) 0f else VolumeState.level / VolumeState.max.coerceAtLeast(1).toFloat(),
                modifier = Modifier.width(240.dp)
            )
            NText(
                if (VolumeState.muted) "Sessiz" else "${VolumeState.level}",
                size = 16.sp,
                weight = FontWeight.Bold
            )
        }
    }
}

/** Yeni bildirim geldiğinde üstte yüzen kart. */
@Composable
fun HeadsUpCard(item: NotifItem, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .padding(top = 24.dp, end = 48.dp)
            .width(420.dp)
            .background(Color(0xF2101826), RoundedCornerShape(20.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Notifications, null, tint = NovaColors.Accent, modifier = Modifier.size(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            NText(item.app, size = 11.sp, color = NovaColors.TextDim)
            NText(item.title.ifEmpty { item.text }, size = 15.sp, weight = FontWeight.SemiBold)
            if (item.title.isNotEmpty() && item.text.isNotEmpty()) {
                NText(item.text, size = 13.sp, color = NovaColors.TextDim, maxLines = 2)
            }
        }
    }
}

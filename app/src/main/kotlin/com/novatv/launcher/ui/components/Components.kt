@file:OptIn(ExperimentalFoundationApi::class)

package com.novatv.launcher.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.novatv.launcher.Graph
import com.novatv.launcher.data.AppEntry
import com.novatv.launcher.ui.theme.NovaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** D-pad ile odaklanabilen, odakta büyüyen/parlayan temel yüzey. */
@Composable
fun FocusBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    focusScale: Float = 1.07f,
    focusRequester: FocusRequester? = null,
    onFocus: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
    content: @Composable BoxScope.(focused: Boolean) -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) focusScale else 1f, tween(180), label = "scale")
    val ring by animateFloatAsState(if (focused) 1f else 0f, tween(180), label = "ring")
    val elevation by animateDpAsState(if (focused) 24.dp else 0.dp, tween(180), label = "elevation")
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .zIndex(if (focused) 1f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(elevation, shape, clip = false)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { state ->
                focused = state.isFocused
                if (state.isFocused) onFocus()
            }
            .clip(shape)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onLongClick = onLongClick,
                onClick = onClick
            )
            .border(2.5.dp, Color.White.copy(alpha = ring), shape)
    ) { content(focused) }
}

@Composable
fun NText(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 14.sp,
    color: Color = NovaColors.Text,
    weight: FontWeight = FontWeight.Normal,
    maxLines: Int = 1
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = size,
        fontWeight = weight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}

/** Üst çubuktaki yuvarlak hap düğme. Odakta beyaza döner. */
@Composable
fun PillButton(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    label: String? = null,
    badge: Int = 0,
    iconTint: Color = NovaColors.Accent,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    FocusBox(
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(50),
        focusScale = 1.08f,
        focusRequester = focusRequester,
        onClick = onClick
    ) { focused ->
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .background(if (focused) Color.White else NovaColors.Glass)
                .padding(horizontal = if (label == null) 13.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(icon, null, tint = if (focused) NovaColors.Ink else iconTint, modifier = Modifier.size(20.dp))
            }
            if (label != null) {
                NText(label, size = 14.sp, weight = FontWeight.Medium, color = if (focused) NovaColors.Ink else NovaColors.Text)
            }
            if (badge > 0) {
                Box(
                    modifier = Modifier.size(20.dp).clip(CircleShape).background(NovaColors.Accent),
                    contentAlignment = Alignment.Center
                ) {
                    NText(if (badge > 9) "9+" else badge.toString(), size = 11.sp, color = NovaColors.Ink, weight = FontWeight.Bold)
                }
            }
        }
    }
}

/** Panellerde tam genişlikte satır düğmesi. */
@Composable
fun PanelButton(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailing: String? = null,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    FocusBox(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        focusScale = 1.02f,
        focusRequester = focusRequester,
        onClick = onClick
    ) { focused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (focused) Color.White else NovaColors.Glass)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (icon != null) {
                Icon(icon, null, tint = if (focused) NovaColors.Ink else NovaColors.Accent, modifier = Modifier.size(22.dp))
            }
            Box(Modifier.weight(1f)) {
                androidx.compose.foundation.layout.Column {
                    NText(title, size = 15.sp, weight = FontWeight.Medium, color = if (focused) NovaColors.Ink else NovaColors.Text)
                    if (subtitle != null) {
                        NText(subtitle, size = 12.sp, color = if (focused) NovaColors.Ink.copy(alpha = 0.7f) else NovaColors.TextDim)
                    }
                }
            }
            if (trailing != null) {
                NText(trailing, size = 13.sp, color = if (focused) NovaColors.Ink else NovaColors.TextDim)
            }
        }
    }
}

fun Modifier.glass(shape: Shape = RoundedCornerShape(18.dp)): Modifier =
    this.background(NovaColors.Glass, shape).border(1.dp, NovaColors.GlassBorder, shape)

@Composable
fun ProgressLine(progress: Float, modifier: Modifier = Modifier, color: Color = NovaColors.Accent) {
    Box(modifier.height(4.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.18f))) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(progress.coerceIn(0f, 1f)).background(color))
    }
}

@Composable
fun rememberAppBanner(app: AppEntry): ImageBitmap? {
    val state = produceState<ImageBitmap?>(null, app.packageName) {
        value = withContext(Dispatchers.IO) { Graph.icons.banner(app) }
    }
    return state.value
}

@Composable
fun rememberAppIcon(app: AppEntry): ImageBitmap? {
    val state = produceState<ImageBitmap?>(null, app.packageName) {
        value = withContext(Dispatchers.IO) { Graph.icons.icon(app) }
    }
    return state.value
}

@Composable
fun AppImage(bitmap: ImageBitmap?, modifier: Modifier = Modifier, crop: Boolean = false) {
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier = modifier,
            contentScale = if (crop) ContentScale.Crop else ContentScale.Fit
        )
    } else {
        Box(modifier)
    }
}

/** Her [intervalMs] ms'de güncellenen "şimdi" zamanı. */
@Composable
fun rememberNow(intervalMs: Long = 10_000L): State<Long> =
    produceState(System.currentTimeMillis()) {
        while (true) {
            value = System.currentTimeMillis()
            delay(intervalMs)
        }
    }

/** Satır başlığındaki küçük düzenleme düğmesi. */
@Composable
fun MiniPill(
    label: String? = null,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    FocusBox(
        modifier = Modifier.height(30.dp),
        shape = RoundedCornerShape(50),
        focusScale = 1.08f,
        onClick = onClick
    ) { focused ->
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .background(if (focused) Color.White else Color.White.copy(alpha = 0.07f))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val ink = if (focused) NovaColors.Ink else NovaColors.TextDim
            if (icon != null) Icon(icon, null, tint = ink, modifier = Modifier.size(16.dp))
            if (label != null) NText(label, size = 12.sp, color = ink, weight = FontWeight.Medium)
        }
    }
}

package com.saish.nirva.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.saish.nirva.ui.theme.*

@Composable
fun NirvaHeader(online: Boolean?, status: String, error: String?, thinking: Boolean) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Text("nirva.", style = MaterialTheme.typography.titleLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(status, style = MaterialTheme.typography.labelMedium, color = SecondaryText,
                        modifier = Modifier.weight(1f, fill = false).semantics { liveRegion = LiveRegionMode.Polite })
                    if (thinking) ThinkingDots()
                }
            }
            Crossfade(online, animationSpec = tween(140), label = "Connectivity") { connected ->
                if (connected != null) Row(
                    Modifier.background(if (connected) OnlineBackground else OfflineBackground, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (connected) Spacer(Modifier.size(7.dp).background(OnlineIndicator, CircleShape))
                    else NirvaMark(Mark.Offline, Modifier.size(14.dp))
                    Text(if (connected) "Online" else "Offline", style = MaterialTheme.typography.labelMedium,
                        color = if (connected) OnlineIndicator else Accent)
                }
            }
        }
        if (error != null) Text(error, Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider(color = Border)
    }
}

@Composable
private fun ThinkingDots() {
    val phase = rememberInfiniteTransition(label = "Thinking").animateFloat(
        initialValue = 0f, targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(960, easing = LinearEasing)), label = "Dots")
    Canvas(Modifier.padding(start = 6.dp).size(16.dp, 8.dp)) {
        for (i in 0..2) drawCircle(Accent, 1.5.dp.toPx(),
            Offset(size.width * (i + .5f) / 3f, size.height / 2),
            alpha = if (i == phase.value.toInt()) 1f else .35f)
    }
}

package com.acenxn.apti.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.acenxn.apti.domain.model.TopicStats
import androidx.compose.ui.platform.LocalLocale

@Composable
fun StatsPanel(stats: List<TopicStats>, focus: String? = null) {
    val locale = LocalLocale.current.platformLocale
    val count = stats.sumOf { it.attempts }
    fun average(value: (TopicStats) -> Double, format: String): String =
        if (count == 0L) "—" else String.format(locale, format,
            stats.sumOf { value(it) * it.attempts } / count)

    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Metric("Accuracy", average({ it.accuracyPercent }, "%.0f%%"))
                Metric("Avg. time", average({ it.averageSeconds }, "%.1f s"))
                Metric("Answered", count.toString())
            }
            if (count > 0) {
                val accuracy = stats.sumOf { it.accuracyPercent * it.attempts }.toFloat() / (count * 100f)
                val fill = remember { Animatable(0f) }
                LaunchedEffect(accuracy) { fill.animateTo(accuracy, tween(600)) }
                LinearProgressIndicator(progress = { fill.value }, Modifier.fillMaxWidth().height(8.dp))
            }
            if (count == 0L || focus != null) {
                if (count == 0L) HorizontalDivider()
                Text(if (count == 0L) "Practice to see your accuracy and speed."
                    else "Slowest topic · $focus", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun RowScope.Metric(label: String, value: String) {
    Column(Modifier.weight(1f)) {
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

package com.acenxn.apti.ui.practice.engines

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.acenxn.apti.domain.model.*
import kotlin.math.abs

@Composable
fun SpeedDuel(duel: SpeedDuelQuestion, answer: (Comparison) -> Unit) {
    val submit by rememberUpdatedState(answer)
    Text("Tap a card or swipe toward the larger value. Swipe up for equal.",
        textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Column(Modifier.testTag("duel").pointerInput(duel) {
        var travel = Offset.Zero
        val threshold = 42.dp.toPx()
        detectDragGestures(
            onDragStart = { travel = Offset.Zero },
            onDragEnd = {
                val (x, y) = travel
                when {
                    abs(x) >= threshold && abs(x) > abs(y) ->
                        submit(if (x < 0) Comparison.LEFT else Comparison.RIGHT)
                    y <= -threshold -> submit(Comparison.EQUAL)
                }
            }
        ) { change, delta ->
            change.consume()
            travel += delta
        }
    }, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DuelCard("← Left", duel.left) { submit(Comparison.LEFT) }
            DuelCard("Right →", duel.right) { submit(Comparison.RIGHT) }
        }
        Button(onClick = { submit(Comparison.EQUAL) }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text("Equal", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun RowScope.DuelCard(label: String, expression: String, tap: () -> Unit) {
    Surface(onClick = tap, shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.weight(1f).heightIn(min = 154.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceEvenly) {
            Text(expression, Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center)
            Text(label, Modifier.fillMaxWidth(), style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center)
        }
    }
}

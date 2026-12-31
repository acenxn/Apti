package com.acenxn.apti.ui.practice.engines

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import com.acenxn.apti.ui.components.*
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
    var pull by remember(duel) { mutableStateOf(Offset.Zero) }
    val up = animateFloatAsState((-pull.y).coerceIn(0f, 1f), spring(.65f, 680f))
    Text("Tap a card or swipe toward the larger value. Swipe up for equal.",
        textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Column(Modifier.testTag("duel").pointerInput(duel) {
        var travel = Offset.Zero
        val threshold = 42.dp.toPx()
        detectDragGestures(
            onDragStart = { travel = Offset.Zero },
            onDragEnd = {
                pull = Offset.Zero
                val (x, y) = travel
                when {
                    abs(x) >= threshold && abs(x) > abs(y) ->
                        submit(if (x < 0) Comparison.LEFT else Comparison.RIGHT)
                    y <= -threshold -> submit(Comparison.EQUAL)
                }
            },
            onDragCancel = { pull = Offset.Zero }
        ) { change, delta ->
            change.consume()
            travel += delta
            pull = travel / threshold
        }
    }, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DuelCard(true, duel.left, -pull.x) { submit(Comparison.LEFT) }
            DuelCard(false, duel.right, pull.x) { submit(Comparison.RIGHT) }
        }
        Button(onClick = { submit(Comparison.EQUAL) }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .graphicsLayer { translationY = -up.value * 10.dp.toPx() }) {
            Text("Equal", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun RowScope.DuelCard(left: Boolean, expression: String, pull: Float, tap: () -> Unit) {
    val strength = animateFloatAsState(pull.coerceIn(0f, 1f), spring(.6f, 680f))
    PlayTile(onClick = tap, color = if (left) Color(0xFFB8EFFF) else Color(0xFFFFD7A1), contentColor = night,
        modifier = Modifier.weight(1f).heightIn(min = 154.dp).graphicsLayer {
            rotationZ = strength.value * if (left) -4f else 4f
            translationY = -strength.value * 10.dp.toPx()
        }) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceEvenly) {
            Text(expression, Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center)
            Text(if (left) "← Left" else "Right →", Modifier.fillMaxWidth(), style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center)
        }
    }
}

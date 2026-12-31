package com.acenxn.apti.ui.learn

import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import com.acenxn.apti.ui.home.MathCards
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import com.acenxn.apti.ui.practice.engines.*

@Composable
fun TrickScreen(trick: Trick, progress: LessonProgress?, advanceStep: (Int) -> Unit, onCheck: () -> Unit, back: () -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(if (progress?.check == null) (progress?.steps ?: 0).coerceAtMost(trick.steps.lastIndex) else 0) }
    val haptic = LocalHapticFeedback.current
    val count = trick.steps.size
    PlayLayout("Learn trick", back, indicator = {
        LinearProgressIndicator(progress = { (index + 1f) / count },
            modifier = Modifier.fillMaxWidth().height(8.dp))
    }) {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(violetSky)) {
            Sky(Modifier.matchParentSize())
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(trick.title, Modifier.weight(1f), color = Color.White, style = MaterialTheme.typography.headlineSmall)
                MathCards(if (trick.topicId == "percent") "%" else "x²", Modifier.size(104.dp))
            }
        }
        AnimatedContent(index, transitionSpec = {
            (slideInHorizontally { it / 5 } + fadeIn()) togetherWith fadeOut()
        }) { position ->
            val step = trick.steps[position]
            var wrong by rememberSaveable { mutableStateOf(false) }
            fun advance(correct: Boolean) {
                if (position != index) return
                haptic.performHapticFeedback(if (correct) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
                wrong = !correct
                if (correct) {
                    advanceStep(position + 1)
                    if (position == count - 1) onCheck() else index++
                }
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Step ${position+1} of $count", color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge)
                Text(step.instruction, style = MaterialTheme.typography.titleLarge)
                if (wrong) Text("Not quite. Try again.", color = MaterialTheme.colorScheme.error)
                when (step) {
                    is TrickStep.Highlight -> Row(
                        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(28.dp))
                            .padding(vertical = 26.dp),
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        step.tokens.forEachIndexed { i, token ->
                            if (i in step.indices) Button(onClick = { advance(true) }) {
                                Text(token, style = MaterialTheme.typography.headlineLarge)
                            } else Text(token, Modifier.padding(6.dp), style = MaterialTheme.typography.headlineLarge)
                        }
                    }
                    is TrickStep.TapChoice -> ChoiceButtons(step.choice, ::advance)
                    is TrickStep.Multiply -> {
                        Text("${step.left} × ${step.right}", style = MaterialTheme.typography.headlineSmall)
                        val answer = step.answer.toString()
                        KeypadSprint(KeypadQuestion(listOf(answer), answer.length, false, step.answer < 0)) {
                            advance(true)
                        }
                    }
                    is TrickStep.Combine -> Combine(step, position == count - 1) { advance(true) }
                }
            }
        }
    }
}

@Composable
private fun Combine(step: TrickStep.Combine, last: Boolean, next: () -> Unit) {
    var joined by rememberSaveable { mutableStateOf(false) }
    val gap by animateDpAsState(if (joined) 0.dp else 12.dp)
    val haptic = LocalHapticFeedback.current
    Surface(onClick = {
        joined = true
        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
    }, enabled = !joined, shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer) {
        Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(gap)) {
            step.pieces.forEachIndexed { i, piece ->
                val hidden = !joined && piece.trimStart().startsWith("=")
                Text(if (hidden) " = ?" else piece, style = MaterialTheme.typography.headlineSmall,
                    color = if (i == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
            }
        }
    }
    AnimatedVisibility(joined) {
        Button(onClick = next) { Text(if (last) "Start timed check" else "Continue") }
    }
}

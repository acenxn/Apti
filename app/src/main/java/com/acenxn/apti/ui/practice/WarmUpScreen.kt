package com.acenxn.apti.ui.practice

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import com.acenxn.apti.ui.practice.engines.KeypadSprint

@Composable
fun WarmUpScreen(model: WarmUpViewModel, back: () -> Unit) {
    val round by model.round.collectAsStateWithLifecycle()
    val position = round.answers.size
    val haptic = LocalHapticFeedback.current
    fun exit() {
        model.leave()
        back()
    }
    BackHandler { exit() }
    if (round.status != SessionStatus.ACTIVE) {
        Summary(round, back)
        return
    }
    val question = model.questions[position]
    fun submit(correct: Boolean) {
        model.answer(position, correct)
        haptic.performHapticFeedback(if (correct) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
    }
    PlayLayout("Warm-up · ${position + 1} of 10", ::exit, "Back to dashboard", indicator = {
        Countdown(model.start, DRILL_MS, false, 0L) { submit(false) }
    }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(10) { slot ->
                val color = when (round.answers.getOrNull(slot)?.outcome) {
                    Outcome.CORRECT -> MaterialTheme.colorScheme.primary
                    Outcome.INCORRECT, Outcome.TIMEOUT -> MaterialTheme.colorScheme.error
                    null -> MaterialTheme.colorScheme.outlineVariant
                }
                Spacer(Modifier.weight(1f).height(6.dp).background(color, RoundedCornerShape(4.dp)))
            }
        }
        key(position) {
            Prompt(question.prompt)
            KeypadSprint(question.payload as KeypadQuestion, { submit(false) }) { submit(true) }
        }
    }
}

@Composable
private fun Summary(round: SessionResult, back: () -> Unit) {
    var review by rememberSaveable { mutableIntStateOf(-1) }
    val correct = round.answers.count { it.outcome == Outcome.CORRECT }
    PlayLayout("Daily warm-up", back, "Back to dashboard", indicator = {}) {
        Prompt(when (round.status) {
            SessionStatus.COMPLETED -> "Warm-up complete"
            SessionStatus.EXPIRED -> "Time’s up"
            else -> "Warm-up ended"
        })
        Box {
            Text("$correct / 10 correct", style = MaterialTheme.typography.headlineLarge)
            if (correct > 0) Burst(Modifier.matchParentSize())
        }
        Text("${round.answers.sumOf { it.elapsedMs } / 1000}s elapsed · Tap a question to review")
        round.answers.forEachIndexed { i, answer ->
            Surface(onClick = { review = i }, color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(answer.question.prompt, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(when (answer.outcome) {
                        Outcome.CORRECT -> "✓ Correct"
                        Outcome.INCORRECT -> "Missed"
                        Outcome.TIMEOUT -> "Timed out"
                    }, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Button(onClick = back) { Text("Back to dashboard") }
    }
    round.answers.getOrNull(review)?.let {
        SolutionSheet(it.question, it.outcome, it.elapsedMs, retry = null, done = { review = -1 })
    }
}

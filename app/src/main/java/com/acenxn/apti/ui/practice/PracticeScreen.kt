package com.acenxn.apti.ui.practice

import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import com.acenxn.apti.ui.practice.engines.*
import com.acenxn.apti.ui.topic.label
import kotlinx.coroutines.delay

@Composable
fun GeneratedPractice(skill: String, save: (Answer) -> Unit, back: () -> Unit) {
    var seed by rememberSaveable { mutableLongStateOf(kotlin.random.Random.nextLong()) }
    fun generate(value: Long) = SpeedMath.generate(skill, kotlin.random.Random(value))
    key(seed) {
        val question = remember { generate(seed) }
        PracticeScreen(question, false, save, next = {
            var next = seed + 1
            while (generate(next).id == question.id) next++
            seed = next
        }, back = back)
    }
}

@Composable
fun PracticeScreen(question: Question, check: Boolean, save: (Answer) -> Unit,
                   next: (() -> Unit)? = null, pattern: WordPattern? = null, back: () -> Unit) {
    var attempt by rememberSaveable { mutableIntStateOf(0) }
    key(question.id, attempt) {
        Round(question, check, save, next, pattern, retry = { attempt++ }, back = back)
    }
}

@Composable
private fun Round(q: Question, check: Boolean, save: (Answer) -> Unit, next: (() -> Unit)?, pattern: WordPattern?, retry: () -> Unit, back: () -> Unit) {
    val limit = q.timeLimitSeconds * 1000L
    val start = rememberSaveable { SystemClock.elapsedRealtime() }
    var outcome by rememberSaveable { mutableStateOf<Outcome?>(null) }
    var elapsed by rememberSaveable { mutableLongStateOf(0) }
    var missed by rememberSaveable { mutableStateOf(false) }
    var hint by rememberSaveable { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    // Resolve a tap and the countdown against the same monotonic deadline.
    fun respond(correct: Boolean, terminal: Boolean) {
        if (outcome != null) return
        elapsed = (SystemClock.elapsedRealtime() - start).coerceIn(0L, limit)
        hint = !terminal && !correct
        if (hint) missed = true
        outcome = when {
            elapsed >= limit -> Outcome.TIMEOUT
            !terminal -> null
            correct && !missed -> Outcome.CORRECT
            else -> Outcome.INCORRECT
        }
        outcome?.let { save(Answer(q, it, elapsed)) }
        haptic.performHapticFeedback(if (!correct || outcome == Outcome.TIMEOUT)
            HapticFeedbackType.Reject else HapticFeedbackType.Confirm)
    }

    PlayLayout(if (check) "Quick check" else q.engine.label(), back, indicator = {
        Countdown(start, limit, outcome != null, elapsed) { respond(false, true) }
    }) {
        Prompt(q.prompt)
        if (hint) Text("Not quite. Try again.", color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        when (val p = q.payload) {
            is KeypadQuestion -> KeypadSprint(p, checkPrefix = pattern == null) { respond(true, true) }
            is MatchPairQuestion -> MatchPairs(p, ::respond)
            is StepBuilderQuestion -> StepBuilder(p, ::respond)
            is SpeedDuelQuestion -> SpeedDuel(p) { respond(it == p.correct, true) }
        }
        if (outcome == null) TextButton(onClick = { respond(false, true) }) { Text("Show solution") }
    }
    outcome?.let { SolutionSheet(q, it, elapsed, retry, back, next, pattern) }
}

@Composable
internal fun Countdown(start: Long, limit: Long, finished: Boolean, elapsed: Long, expire: () -> Unit) {
    var remaining by remember { mutableLongStateOf(limit) }
    val onExpire by rememberUpdatedState(expire)
    LaunchedEffect(finished) {
        if (!finished) {
            while (true) {
                remaining = (start + limit - SystemClock.elapsedRealtime()).coerceIn(0L, limit)
                if (remaining == 0L) {
                    onExpire()
                    break
                }
                delay(minOf(100L, remaining))
            }
        }
    }
    val time = if (finished) limit - elapsed else remaining
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LinearProgressIndicator(progress = { time.toFloat() / limit },
            modifier = Modifier.weight(1f).height(8.dp),
            color = if (time <= 3000L) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        Text("${(time + 999) / 1000}s", style = MaterialTheme.typography.titleMedium)
    }
}

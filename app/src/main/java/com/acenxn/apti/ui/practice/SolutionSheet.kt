package com.acenxn.apti.ui.practice

import androidx.compose.animation.*
import com.acenxn.apti.ui.components.Burst
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.acenxn.apti.domain.model.*
import androidx.compose.ui.platform.LocalLocale

@Composable
internal fun SolutionSheet(q: Question, outcome: Outcome, elapsed: Long, retry: (() -> Unit)?, done: () -> Unit, next: (() -> Unit)? = null,
                           pattern: WordPattern? = null) {
    Dialog(onDismissRequest = done, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        var visible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { visible = true }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.matchParentSize().clickable(onClickLabel = "Close solution", onClick = done))
            AnimatedVisibility(visible, enter = slideInVertically { it }) {
                Surface(Modifier.widthIn(max = 720.dp).fillMaxWidth().wrapContentHeight(),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer) {
                    SolutionContent(q, outcome, elapsed, retry, done, next, pattern)
                }
            }
        }
    }
}

@Composable
private fun SolutionContent(q: Question, outcome: Outcome, elapsed: Long, retry: (() -> Unit)?, done: () -> Unit, next: (() -> Unit)? = null,
                           pattern: WordPattern? = null) {
    var shortcut by rememberSaveable { mutableStateOf(true) }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
        .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        val title = when (outcome) {
            Outcome.CORRECT -> "Correct!"
            Outcome.INCORRECT -> "Review the answer"
            Outcome.TIMEOUT -> "Time’s up"
        }
        Box {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            if (outcome == Outcome.CORRECT) Burst(Modifier.matchParentSize())
        }
        Text(String.format(LocalLocale.current.platformLocale, "Your time · %.1f s", elapsed / 1000.0),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        pattern?.let {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(it.title, style = MaterialTheme.typography.titleMedium)
                    Text(it.clue, style = MaterialTheme.typography.bodyMedium)
                    Text(it.formula, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
        Text("Answer · ${q.answer()}", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(true, false).forEach { fast ->
                FilterChip(selected = shortcut == fast, onClick = { shortcut = fast },
                    label = { Text(if (fast) "Shortcut" else "Traditional") })
            }
        }
        AnimatedContent(shortcut) { fast ->
            val method = if (fast) q.solution.shortcut else q.solution.traditional
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Estimated time · ${method.estimatedSeconds} s",
                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                method.steps.forEachIndexed { i, line ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("${i+1}.", color = MaterialTheme.colorScheme.primary)
                        Text(line)
                    }
                }
            }
        }
        if (next != null) Button(onClick = next, modifier = Modifier.fillMaxWidth()) { Text("Next question") }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (retry != null) OutlinedButton(onClick = retry, modifier = Modifier.weight(1f)) { Text("Try again") }
            Button(onClick = done, modifier = Modifier.weight(1f)) { Text("Done") }
        }
    }
}

private fun Question.answer(): String = when (val p = payload) {
    is KeypadQuestion -> p.acceptedAnswers.first()
    is MatchPairQuestion -> p.pairs.joinToString("   ·   ") { "${it.left} = ${it.right}" }
    is StepBuilderQuestion -> p.blanks.joinToString("  →  ") { it.choice.options[it.choice.correctIndex] }
    is SpeedDuelQuestion -> when (p.correct) {
        Comparison.LEFT -> "${p.left} > ${p.right}"
        Comparison.RIGHT -> "${p.left} < ${p.right}"
        Comparison.EQUAL -> "${p.left} = ${p.right}"
    }
}

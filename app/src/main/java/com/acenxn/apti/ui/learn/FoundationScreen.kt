package com.acenxn.apti.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.PlayLayout
import com.acenxn.apti.ui.home.*
import com.acenxn.apti.ui.practice.engines.KeypadSprint
import kotlin.random.Random

@Composable
internal fun FoundationScreen(initial: Operation?, records: Map<String, LessonProgress>, advance: (Technique, Int) -> Unit,
                              exit: () -> Unit) {
    var course by rememberSaveable { mutableStateOf(initial) }
    var selected by rememberSaveable { mutableStateOf<Technique?>(null) }
    val back = {
        when {
            selected != null -> selected = null
            course != null && initial == null -> course = null
            else -> exit()
        }
    }
    BackHandler(onBack = back)
    val op = course
    val lesson = selected
    fun steps(t: Technique) = records[t.id]?.steps ?: 0
    fun completed(t: Technique) = steps(t) == Technique.STAGES
    key(op, lesson) {
        if (lesson != null) {
            Workshop(lesson, steps(lesson), back, { advance(lesson, it) }, { selected = it })
        } else {
            val lessons = op?.lessons ?: Technique.entries
            val done = lessons.count(::completed)
            PlayLayout(op?.title ?: "Mental math", back, if (op == null) "Back to dashboard" else if (initial == null) "All courses" else "Back to lesson",
                { LinearProgressIndicator({ done.toFloat() / lessons.size }, Modifier.fillMaxWidth()) }) {
                Row(Modifier.fillMaxWidth().background(gradient, RoundedCornerShape(24.dp)).padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("$done of ${lessons.size} complete", color = mint, style = MaterialTheme.typography.labelLarge)
                        Text(if (op == null) "Start small" else "Take your time",
                            style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        Text(if (op == null) "Pick an operation. Practise without a timer."
                             else "Watch one, try one together, then solve two on your own.",
                            style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                    MathCards(op?.sign ?: "+", Modifier.size(88.dp))
                }
                if (op == null) {
                    Operation.entries.forEach { item ->
                        val next = item.lessons.firstOrNull { !completed(it) }
                        LinkCard(item.title, "${item.lessons.count(::completed)}/${item.lessons.size} · ${next?.title ?: "Review shortcuts"}",
                            { Badge(item.sign, next == null) }) { course = item }
                    }
                } else {
                    val next = lessons.firstOrNull { !completed(it) }
                    lessons.forEach { t ->
                        val caption = when {
                            completed(t) -> "Completed · Review"
                            steps(t) > 0 -> "Resume · Step ${steps(t) + 1} of ${Technique.STAGES}"
                            else -> t.examples().first().problem.expression
                        }
                        LinkCard(t.title, caption, { Badge(t.level.toString(), t == next) }) { selected = t }
                    }
                }
            }
        }
    }
}

@Composable
private fun Workshop(t: Technique, saved: Int, back: () -> Unit, advance: (Int) -> Unit,
                     open: (Technique) -> Unit) {
    var stage by rememberSaveable { mutableIntStateOf(if (saved in 1 until Technique.STAGES) saved else 0) }
    var seed by rememberSaveable { mutableLongStateOf(0L) }
    val examples = remember(t, seed) { t.examples(seed) }
    val example = examples[stage]
    val (problem, first, second) = example
    val feedback = LocalHapticFeedback.current
    val labels = listOf("Worked example", "Try together", "Your turn", "Challenge")
    key(stage, seed) {
        var revealed by rememberSaveable { mutableStateOf(false) }
        var hint by rememberSaveable { mutableStateOf(false) }
        var solved by rememberSaveable { mutableStateOf(false) }
        val guided = stage == 1
        val demo = stage == 0
        val last = stage == examples.lastIndex
        PlayLayout(t.title, back, "Back to course", {
            LinearProgressIndicator({ (stage + if (solved) 1f else 0f) / examples.size }, Modifier.fillMaxWidth())
        }) {
            Column(Modifier.fillMaxWidth().background(gradient, RoundedCornerShape(24.dp)).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${stage + 1} / ${examples.size}   ·   ${labels[stage]}", color = mint,
                    style = MaterialTheme.typography.labelLarge)
                AnimatedContent(solved || (demo && revealed)) { correct ->
                    Text(if (correct) problem.equation else problem.expression,
                        color = Color.White, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                }
                if (demo && (t == Technique.TEN || t == Technique.HUNDRED)) {
                    TenFrame(revealed, problem.a)
                }
            }

            if (demo || solved || hint) {
                Text(if (demo) t.rule else if (solved) "Correct! Here’s the shortcut." else "Hint",
                    style = MaterialTheme.typography.titleMedium)
                Text(t.explain(example), Modifier.fillMaxWidth())
            }
            AnimatedVisibility(demo || revealed || solved || hint) {
                Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer) {
                    Column(Modifier.padding(16.dp).animateContentSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (guided && !revealed) first.expression else first.equation,
                            style = MaterialTheme.typography.titleLarge)
                        if (solved || revealed || (!guided && hint)) {
                            Text(if (solved || demo) second.equation else second.expression + " = ?",
                                style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                }
            }
            if (demo) {
                Button(onClick = {
                    if (revealed) {
                        advance(1)
                        stage++
                    } else {
                        feedback.performHapticFeedback(HapticFeedbackType.Confirm)
                        revealed = true
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (revealed) "Try together" else "Show the next step")
                }
            } else if (solved) {
                val next = t.operation.lessons.getOrNull(t.level)
                Button(onClick = {
                    if (!last) stage++ else if (next != null) open(next) else back()
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (!last) "Next problem" else if (next != null) "Next shortcut" else "Back to course")
                }
                if (last) OutlinedButton(onClick = {
                    do { seed = Random.nextLong() } while (t.examples(seed)[stage].problem == problem)
                }) { Text("More practice") }
            } else if (guided && !revealed) {
                Text(t.guide, style = MaterialTheme.typography.titleMedium)
                val choices = remember(first) {
                    val value = first.value
                    listOf(if (value > 1) value - 1 else 3, value, value + 1).shuffled(Random(problem.a))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    choices.forEach { choice ->
                        FilledTonalButton(onClick = {
                            revealed = choice == first.value
                            hint = !revealed
                            feedback.performHapticFeedback(if (revealed) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
                        }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(8.dp)) { Text("$choice") }
                    }
                }
            } else {
                if (!guided) TextButton(onClick = { hint = !hint }) {
                    Text(if (hint) "Hide hint" else "Show hint")
                }
                KeypadSprint(KeypadQuestion(listOf(problem.value.toString()), 6, false, false), checkPrefix = guided) {
                    feedback.performHapticFeedback(HapticFeedbackType.Confirm)
                    solved = true
                    advance(stage + 1)
                }
            }
        }
    }
}

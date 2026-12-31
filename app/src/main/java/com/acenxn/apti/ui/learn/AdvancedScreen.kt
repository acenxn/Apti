package com.acenxn.apti.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import com.acenxn.apti.ui.practice.PracticeScreen
import com.acenxn.apti.ui.practice.engines.KeypadSprint
import kotlin.random.Random

@Composable
internal fun AdvancedScreen(records: Map<String, LessonProgress>, advance: (SpeedLesson, Int) -> Unit,
                            save: (SpeedLesson, Answer) -> Unit, exit: () -> Unit) {
    var course by rememberSaveable { mutableStateOf<SpeedCourse?>(null) }
    var lesson by rememberSaveable { mutableStateOf<SpeedLesson?>(null) }
    fun back() {
        when {
            lesson != null -> lesson = null
            course != null -> course = null
            else -> exit()
        }
    }
    BackHandler { back() }
    val group = course
    val selected = lesson
    fun steps(item: SpeedLesson) = records[item.id]?.steps ?: 0
    fun complete(item: SpeedLesson) = steps(item) == SpeedLesson.COMPLETE
    key(group, selected) {
        if (selected != null) {
            SpeedWorkshop(selected, steps(selected), { advance(selected, it) }, { save(selected, it) }, ::back)
        } else {
            val lessons = group?.lessons ?: SpeedLesson.entries
            val done = lessons.count(::complete)
            PlayLayout(group?.title ?: "Advanced speed math", ::back,
                if (group == null) "Back" else "All speed courses", {
                    LinearProgressIndicator({ done.toFloat() / lessons.size }, Modifier.fillMaxWidth())
                }) {
                Row(Modifier.fillMaxWidth().background(gradient, RoundedCornerShape(24.dp)).padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("$done of ${lessons.size} complete", style = MaterialTheme.typography.labelLarge, color = mint)
                        Text("Spot the pattern", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        Text("Learn at your pace, then try one question in 60 seconds.",
                            style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                    MathCards(group?.symbol ?: "%", Modifier.size(82.dp))
                }
                if (group == null) {
                    SpeedCourse.entries.forEach { item ->
                        val next = item.lessons.firstOrNull { !complete(it) }
                        LinkCard(item.title, "${item.lessons.count(::complete)}/${item.lessons.size} · ${next?.title ?: "Review"}",
                            { Badge(item.symbol, next == null) }) { course = item }
                    }
                } else {
                    group.lessons.forEachIndexed { index, item ->
                        val subtitle = when (steps(item)) {
                            1 -> "Resume guided practice"
                            2 -> "Ready for the check"
                            SpeedLesson.COMPLETE -> "Completed · Review"
                            else -> item.example(0).question.prompt
                        }
                        LinkCard(item.title, subtitle, { Badge("${index + 1}", complete(item)) }) { lesson = item }
                    }
                }
            }
        }
    }
}

private enum class Stage { EXAMPLE, GUIDED, READY, CHECK }

@Composable
private fun SpeedWorkshop(lesson: SpeedLesson, saved: Int, advance: (Int) -> Unit,
                          save: (Answer) -> Unit, back: () -> Unit) {
    var stage by rememberSaveable {
        mutableStateOf(when (saved) {
            1 -> Stage.GUIDED
            2 -> Stage.READY
            else -> Stage.EXAMPLE
        })
    }
    var seed by rememberSaveable { mutableLongStateOf(Random.nextLong()) }
    if (stage == Stage.CHECK) {
        key(seed) {
            val check = remember { lesson.check(seed).question }
            PracticeScreen(check, true, save, next = {
                var nextSeed = seed + 1
                while (lesson.check(nextSeed).question.id == check.id) nextSeed++
                seed = nextSeed
            }, back = back)
        }
        return
    }
    val haptic = LocalHapticFeedback.current
    val progress by animateFloatAsState(stage.ordinal / 3f)
    key(stage) {
        PlayLayout(lesson.title, back, "Back to speed course", {
            LinearProgressIndicator({ progress }, Modifier.fillMaxWidth())
        }) {
            if (stage == Stage.READY) {
                MathCards(lesson.course.symbol, Modifier.size(112.dp))
                Text("Ready for a fresh problem?", style = MaterialTheme.typography.headlineSmall)
                Text(lesson.cue)
                Text("You have 60 seconds. A correct answer completes this lesson. Only timed attempts count towards your speed stats.")
                Button({ stage = Stage.CHECK }, Modifier.fillMaxWidth()) { Text("Start 60-second check") }
                OutlinedButton({ stage = Stage.EXAMPLE }, Modifier.fillMaxWidth()) { Text("Review example") }
                return@PlayLayout
            }
            val demo = stage == Stage.EXAMPLE
            val example = remember { lesson.example(if (demo) 0 else 1) }
            val q = example.question
            val lines = q.solution.shortcut.steps
            var step by rememberSaveable { mutableIntStateOf(0) }
            var missed by rememberSaveable { mutableIntStateOf(-1) }
            Column(Modifier.fillMaxWidth().background(gradient, RoundedCornerShape(24.dp)).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (demo) "Worked example" else "Guided practice", color = mint,
                    style = MaterialTheme.typography.labelLarge)
                Text(q.prompt, style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center, color = Color.White)
                if (lesson == SpeedLesson.EIGHTHS) {
                    Eighths(q.prompt.substringBefore("/").toInt(), step > 0)
                }
                AnimatedVisibility(step == 2) {
                    val unit = if (lesson == SpeedLesson.EIGHTHS || lesson == SpeedLesson.SCALE) "%" else ""
                    Text("= ${example.answer}$unit", style = MaterialTheme.typography.headlineLarge, color = mint)
                }
            }
            if (demo || missed >= 0) Text(lesson.cue, style = MaterialTheme.typography.titleMedium)
            if (step > 0) {
                Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer) {
                    Column(Modifier.padding(16.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        lines.take(step).forEach { Text(it) }
                    }
                }
            }
            if (demo || step == 2) {
                Button(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    if (step < 2) step++ else {
                        if (demo) advance(1)
                        stage = if (demo) Stage.GUIDED else Stage.READY
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(when {
                        step == 0 -> "Show first step"
                        step == 1 -> "Reveal answer"
                        demo -> "Try with guidance"
                        else -> "Continue to check"
                    })
                }
            } else if (step == 0) {
                Text(example.instruction, style = MaterialTheme.typography.titleLarge)
                if (missed >= 0) Text("Try again using the rule above.", color = MaterialTheme.colorScheme.error)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    example.choice.options.forEachIndexed { index, option ->
                        FilledTonalButton(onClick = {
                            if (index == example.choice.correctIndex) {
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                missed = -1
                                step = 1
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.Reject)
                                missed = index
                            }
                        }, enabled = missed != index, modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(8.dp)) { Text(option) }
                    }
                }
            } else {
                var help by rememberSaveable { mutableStateOf(false) }
                if (help) Text(lines.last()) else TextButton({ help = true }) { Text("Walk me through it") }
                Text("Enter the final answer", style = MaterialTheme.typography.titleMedium)
                KeypadSprint(q.payload as KeypadQuestion) {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    step = 2
                    advance(2)
                }
            }
        }
    }
}

@Composable
private fun Eighths(numerator: Int, groupPairs: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(8) { i ->
            val color by animateColorAsState(
                when {
                    i >= numerator -> Color.White.copy(alpha = .18f)
                    groupPairs && i == numerator - 1 && numerator % 2 == 1 -> Color(0xFFFFC66A)
                    else -> mint
                }, tween(300)
            )
            Box(Modifier.weight(1f).height(28.dp).background(color, RoundedCornerShape(6.dp)))
            if (i % 2 == 1 && i < 7) AnimatedVisibility(groupPairs) { Spacer(Modifier.width(4.dp)) }
        }
    }
    Text(if (groupPairs) "Each pair is 25% of the whole" else "$numerator of 8 equal parts",
        style = MaterialTheme.typography.labelLarge, color = Color.White)
}

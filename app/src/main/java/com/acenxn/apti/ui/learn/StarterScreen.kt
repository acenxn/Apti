package com.acenxn.apti.ui.learn

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import com.acenxn.apti.ui.home.*

@Composable
fun StarterScreen(lesson: Starter, saved: Int, advance: (Int) -> Unit,
                  openCourse: (Operation) -> Unit, percentages: () -> Unit, back: () -> Unit) {
    val total = lesson.steps.size
    var index by rememberSaveable { mutableIntStateOf(if (saved in 0 until total) saved else 0) }
    val fill by animateFloatAsState(index.toFloat() / total)
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    PlayLayout(lesson.title, back, "Back to path", indicator = {
        LinearProgressIndicator(progress = { fill }, modifier = Modifier.fillMaxWidth().height(8.dp))
    }) {
        AnimatedContent(index, transitionSpec = {
            (slideInHorizontally { it / 5 } + fadeIn()) togetherWith fadeOut()
        }) { position ->
            val step = lesson.steps.getOrNull(position)
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (step == null) {
                    Box(Modifier.fillMaxWidth().background(gradient, RoundedCornerShape(26.dp)),
                        contentAlignment = Alignment.Center) {
                        Planet(Modifier.size(150.dp), happy = true)
                        Burst(Modifier.size(150.dp))
                    }
                    Text("Lesson complete", style = MaterialTheme.typography.headlineSmall)
                    Text(lesson.takeaway, style = MaterialTheme.typography.titleMedium)
                    if (lesson.id == "intro-reverse") {
                        OutlinedButton(percentages, Modifier.fillMaxWidth()) { Text("Percentage mastery") }
                    }
                    Operation.entries.find { it.sign == lesson.symbol }?.let { operation ->
                        OutlinedButton({ openCourse(operation) }, Modifier.fillMaxWidth()) {
                            Text("Practise ${operation.title.lowercase()}")
                        }
                    }
                    Button(back, Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text("Back to path") }
                } else {
                    var miss by rememberSaveable { mutableIntStateOf(-1) }
                    Text("Step ${position + 1} of $total  ·  Untimed", color = colors.primary,
                        style = MaterialTheme.typography.labelLarge)
                    Column(Modifier.fillMaxWidth().background(gradient, RoundedCornerShape(24.dp)).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        val reverse = lesson.id == "intro-reverse"
                        val expression = buildAnnotatedString {
                            if (reverse && position == 0) {
                                withStyle(SpanStyle(color = mint)) { append("After a 20% increase") }
                                append(step.expression.substringAfter("increase"))
                            } else append(step.expression)
                        }
                        Text(expression, color = Color.White, style = if (step.expression.length < 18)
                            MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleLarge)
                        if (lesson.id == "intro-add" && position in 0..1) TenFrame(position == 1)
                        if (reverse && position in 1..3) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(6) { n ->
                                    Spacer(Modifier.weight(1f).height(16.dp).background(
                                        if (n < 5) mint else Color(0xFFFFC66A), RoundedCornerShape(4.dp)))
                                }
                            }
                            Text("Original 100%   +   Increase 20%", color = Color.White,
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text(step.instruction, Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleLarge)
                    AnimatedVisibility(miss >= 0) {
                        Text(step.hint, Modifier.fillMaxWidth().background(colors.primaryContainer, RoundedCornerShape(18.dp))
                            .padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite }, color = colors.onPrimaryContainer)
                    }
                    step.options.forEachIndexed { i, option ->
                        val wrong = miss == i
                        val tint by animateColorAsState(if (wrong) colors.errorContainer else colors.surfaceContainer)
                        Surface(onClick = {
                            if (position == index) {
                                if (i == step.answer) {
                                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                    index++
                                    advance(index)
                                } else {
                                    miss = i
                                    haptic.performHapticFeedback(HapticFeedbackType.Reject)
                                }
                            }
                        }, color = tint, shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, if (wrong) colors.error else colors.outlineVariant)) {
                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                Text(option, style = MaterialTheme.typography.titleMedium,
                                    color = if (wrong) colors.onErrorContainer else colors.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TenFrame(filled: Boolean, start: Int = 48) {
    val motion = remember { Animatable(0f) }
    LaunchedEffect(filled) {
        if (filled) motion.animateTo(1f, tween(600, delayMillis = 150))
    }
    Canvas(Modifier.fillMaxWidth().height(38.dp)) {
        val gap = size.width / 10
        val radius = minOf(gap * .36f, 8.dp.toPx())
        repeat(10) { i ->
            val center = androidx.compose.ui.geometry.Offset((i + .5f) * gap, radius)
            drawCircle(if (i < start % 10) mint else Color.White.copy(alpha = .22f), radius, center)
            if (filled && i >= start % 10) {
                val dy = (size.height - 2 * radius) * (1 - motion.value)
                drawCircle(Color(0xFFFFC66A), radius, center.copy(y = center.y + dy))
            }
        }
    }
    val gap = 10 - start % 10
    Text(if (filled) "$start + $gap = ${start + gap}" else if (start < 10) "$gap to reach 10"
        else "${start - start % 10} + ${start % 10} = $start", color = Color.White,
        style = MaterialTheme.typography.labelLarge)
}

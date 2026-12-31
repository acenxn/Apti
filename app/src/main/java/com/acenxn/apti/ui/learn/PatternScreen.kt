package com.acenxn.apti.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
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
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import com.acenxn.apti.ui.home.*
import com.acenxn.apti.ui.practice.PracticeScreen
import com.acenxn.apti.ui.practice.engines.KeypadSprint
import kotlin.random.Random

private enum class Page { LIST, EXAMPLE, GUIDED, READY, CHECK, MIXED }

@Composable
internal fun PatternScreen(records: Map<String, LessonProgress>, advance: (WordPattern, Int) -> Unit,
                           save: (WordPattern?, Answer) -> Unit, subject: Subject? = null,
                           title: String = "Percentage mastery", stats: TopicStats? = null, exit: () -> Unit) {
    val patterns: List<WordPattern> = remember(subject) { subject?.patterns ?: PercentPattern.entries }
    var page by rememberSaveable { mutableStateOf(Page.LIST) }
    var selected by rememberSaveable { mutableStateOf(patterns.first()) }
    var variant by rememberSaveable { mutableIntStateOf(2) }
    val listScroll = rememberScrollState()
    fun startRound(mixed: Boolean) {
        if (mixed) selected = patterns.random()
        variant = Random.nextInt(2, selected.count)
        page = if (mixed) Page.MIXED else Page.CHECK
    }
    fun back() {
        if (page == Page.LIST) exit() else page = Page.LIST
    }
    BackHandler { back() }
    key(page, selected) {
        when (page) {
            Page.LIST -> {
                val done = patterns.count { records[it.id]?.steps == it.completionStep }
                PlayLayout(title, ::back, if (subject == null) "Leave percentage mastery" else "Back to home", {
                    LinearProgressIndicator({ done.toFloat() / patterns.size }, Modifier.fillMaxWidth())
                }, scrollState = listScroll) {
                    Column(Modifier.fillMaxWidth().background(gradient, RoundedCornerShape(24.dp)).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("$done of ${patterns.size} patterns complete", color = mint, style = MaterialTheme.typography.labelLarge)
                        Text(subject?.heading ?: "What counts as 100%?", color = Color.White, style = MaterialTheme.typography.headlineSmall)
                        Text(if (subject == null) "Find the base, choose the calculation, then try a one-minute check."
                             else "Spot the clue, choose a formula and try a one-minute check.", color = Color.White)
                    }
                    OutlinedButton({
                        startRound(true)
                    }, Modifier.fillMaxWidth()) { Text("Mixed practice · 60 s each") }
                    patterns.forEachIndexed { index, pattern ->
                        val steps = records[pattern.id]?.steps ?: 0
                        val caption = when (steps) {
                            1 -> "Resume guided problem"
                            2 -> "Ready for the check"
                            pattern.completionStep -> "Completed · Review"
                            else -> pattern.clue
                        }
                        LinkCard(pattern.title, caption, { Badge("${index+1}", steps == pattern.completionStep) }) {
                            selected = pattern
                            page = when (steps) {
                                1 -> Page.GUIDED
                                2 -> Page.READY
                                else -> Page.EXAMPLE
                            }
                        }
                    }
                    if (subject != null) StatsPanel(listOfNotNull(stats))
                }
            }
            Page.EXAMPLE, Page.GUIDED -> {
                val demo = page == Page.EXAMPLE
                PatternCoach(selected, demo, ::back) {
                    advance(selected, if (demo) 1 else 2)
                    page = if (demo) Page.GUIDED else Page.READY
                }
            }
            Page.READY -> PlayLayout(selected.title, ::back, "Back to patterns", {}) {
                MathCards(if (subject == null) "%" else "✓", Modifier.size(112.dp))
                Text("Try it on your own", style = MaterialTheme.typography.headlineSmall)
                Text(selected.clue)
                Text("You have 60 seconds. Enter just the number. A correct check completes this pattern and timed answers count towards your topic stats.")
                Button({
                    startRound(false)
                }, Modifier.fillMaxWidth()) { Text("Start 60-second check") }
                OutlinedButton({ page = Page.EXAMPLE }, Modifier.fillMaxWidth()) { Text("Review the method") }
            }
            Page.CHECK, Page.MIXED -> key(variant) {
                val mixed = page == Page.MIXED
                val pattern = selected
                val question = remember { pattern.problem(variant).question }
                PracticeScreen(question, !mixed, { save(if (mixed) null else pattern, it) },
                    pattern = pattern, next = {
                        if (mixed) selected = patterns.filterNot { it == pattern }.random()
                        variant = (2 until selected.count).filterNot { it == variant }.random()
                    }, back = ::back)
            }
        }
    }
}

@Composable
private fun PatternCoach(pattern: WordPattern, demo: Boolean, back: () -> Unit, finish: () -> Unit) {
    val problem = remember { pattern.problem(if (demo) 0 else 1) }
    val q = problem.question
    val feedback = LocalHapticFeedback.current
    var step by rememberSaveable { mutableIntStateOf(0) }
    val fill by animateFloatAsState((step + if (demo) 0 else 3) / 7f)
    key(step) {
        PlayLayout(pattern.title, back, "Back to patterns", {
            LinearProgressIndicator({ fill }, Modifier.fillMaxWidth())
        }) {
            Column(Modifier.fillMaxWidth().background(gradient, RoundedCornerShape(24.dp)).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (demo) "Learn the pattern" else "Your turn · Untimed", color = mint,
                    style = MaterialTheme.typography.labelLarge)
                Text(q.prompt, color = Color.White, style = MaterialTheme.typography.titleMedium)
                if (step == 3) ComparisonChart(problem.bars)
            }
            when (step) {
                0, 1 -> {
                    val base = step == 0
                    val choice = if (base) problem.base else problem.setup
                    var miss by rememberSaveable { mutableIntStateOf(-1) }
                    if (!base) Text(problem.baseHint)
                    Text(if (!base) "Which calculation answers the question?"
                        else problem.ask, style = MaterialTheme.typography.titleLarge)
                    if (miss >= 0) {
                        Text(if (base) problem.baseHint else problem.setupHint,
                            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            color = MaterialTheme.colorScheme.primary)
                    }
                    choice.options.forEachIndexed { i, option ->
                        FilledTonalButton({
                            if (i == choice.correctIndex) {
                                feedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                step++
                            } else {
                                feedback.performHapticFeedback(HapticFeedbackType.Reject)
                                miss = i
                            }
                        }, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = i != miss) {
                            Text(option, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                2 -> {
                    Text(pattern.formula, style = MaterialTheme.typography.titleMedium)
                    Text(problem.setupHint)
                    Text(problem.setup.options[problem.setup.correctIndex], style = MaterialTheme.typography.titleLarge)
                    if (demo) {
                        Button({ step++ }, Modifier.fillMaxWidth()) { Text("See the shortcut") }
                    } else {
                        var help by rememberSaveable { mutableStateOf(false) }
                        if (help) Text(q.solution.shortcut.steps.joinToString(" "))
                        else TextButton({ help = true }) { Text("Show me how") }
                        KeypadSprint(q.payload as KeypadQuestion, checkPrefix = false) {
                            feedback.performHapticFeedback(HapticFeedbackType.Confirm)
                            step++
                        }
                    }
                }
                else -> {
                    var traditional by rememberSaveable { mutableStateOf(false) }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(!traditional, { traditional = false }, { Text("Shortcut") })
                        FilterChip(traditional, { traditional = true }, { Text("Traditional") })
                    }
                    AnimatedContent(traditional) { long ->
                        val method = if (long) q.solution.traditional else q.solution.shortcut
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            method.steps.forEach { Text(it) }
                        }
                    }
                    Button(finish, Modifier.fillMaxWidth()) {
                        Text(if (demo) "Try a new problem" else "Continue to check")
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonChart(bars: ComparisonBars) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val amount by animateFloatAsState(if (visible) 1f else 0f, tween(520))
    val max = maxOf(bars.a, bars.b)
    @Composable fun bar(label: String, value: Int, color: Color) {
        Text(label, color = Color.White, style = MaterialTheme.typography.labelLarge)
        Box(Modifier.fillMaxWidth().height(10.dp).background(Color.White.copy(alpha = .15f), RoundedCornerShape(50))) {
            Spacer(Modifier.fillMaxHeight().fillMaxWidth(amount * value / max).background(color, RoundedCornerShape(50)))
        }
    }
    bar(bars.first, bars.a, mint)
    bar(bars.second, bars.b, Color(0xFFFFC66A))
}

package com.acenxn.apti.ui.topic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*

@Composable
fun TopicScreen(topic: Topic, bank: ContentBank, stats: TopicStats?,
                advanced: () -> Unit, percentages: () -> Unit,
                lessons: Map<String, LessonProgress>, generate: (String) -> Unit,
                learn: (String) -> Unit, play: (String) -> Unit, back: () -> Unit) {
    Column {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back, modifier = Modifier.semantics { contentDescription = "Back to home" }) {
                Arrow(back = true)
            }
            Text("Topic overview", style = MaterialTheme.typography.titleMedium)
        }
        LazyColumn(contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    TopicMark(topic.id)
                    Text(topic.title, style = MaterialTheme.typography.headlineLarge)
                }
            }
            item { StatsPanel(listOfNotNull(stats)) }
            if (topic.id == "percent") item {
                OutlinedButton(percentages, Modifier.fillMaxWidth()) { Text("Percentage mastery") }
            }
            if (topic.id == "speed") item {
                OutlinedButton(advanced, Modifier.fillMaxWidth()) { Text("Advanced speed math") }
            }
            item { Text("Syllabus", style = MaterialTheme.typography.titleLarge) }
            items(topic.subtopics, key = { it.id }) { sub ->
                SubtopicCard(sub, bank.tricks.filter { it.subtopicId == sub.id },
                    bank.practice.filter { it.subtopicId == sub.id }, lessons, generate, learn, play)
            }
        }
    }
}

@Composable
private fun SubtopicCard(sub: Subtopic, tricks: List<Trick>, practice: List<Question>,
                         lessons: Map<String, LessonProgress>, generate: (String) -> Unit,
                         learn: (String) -> Unit, play: (String) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(sub.title, style = MaterialTheme.typography.titleMedium)
            val unlimited = sub.id in SpeedMath.skills
            if (tricks.isEmpty() && practice.isEmpty() && !unlimited) {
                Text("Lessons and questions coming soon.", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                for (trick in tricks) {
                    Text(trick.title, color = MaterialTheme.colorScheme.primary)
                    Text("${trick.steps.size} steps · 1 timed check", style = MaterialTheme.typography.bodySmall)
                    val progress = lessons[trick.id]
                    if (progress?.check != null) {
                        Text(if (progress.check == Outcome.CORRECT) "✓ Check passed" else "Check needs review")
                    }
                    Button(onClick = { learn(trick.id) }) {
                        Text(when {
                            progress == null -> "Learn trick"
                            progress.check != null -> "Review trick"
                            else -> "Continue lesson"
                        })
                    }
                }
                if (unlimited) {
                    OutlinedButton(onClick = { generate(sub.id) }) { Text("Unlimited practice") }
                }
                if (practice.isNotEmpty()) {
                    FilledTonalButton(onClick = { expanded = !expanded }) {
                        Text(if (expanded) "Hide practice" else "Choose practice")
                    }
                    AnimatedVisibility(expanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            for (q in practice) {
                                HorizontalDivider()
                                Text(q.preview())
                                FilledTonalButton(onClick = { play(q.id) }) {
                                    Text(q.engine.label())
                                    Text("  ·  ${q.timeLimitSeconds}s  →")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun Engine.label() = when (this) {
    Engine.KEYPAD -> "Keypad sprint"
    Engine.MATCH_PAIR -> "Match the pair"
    Engine.STEP_BUILDER -> "Step builder"
    Engine.SPEED_DUEL -> "Speed duel"
}

private fun Question.preview() = when (val p = payload) {
    is SpeedDuelQuestion -> "$prompt\n${p.left}  vs  ${p.right}"
    is MatchPairQuestion -> "$prompt\n" + p.pairs.joinToString("  ·  ") { it.left }
    else -> prompt
}

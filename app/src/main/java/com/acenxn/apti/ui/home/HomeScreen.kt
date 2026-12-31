package com.acenxn.apti.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.acenxn.apti.R
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import com.acenxn.apti.ui.visual.VisualEntry

@Composable
fun HomeScreen(bank: ContentBank, progress: DashboardProgress, focus: Focus,
               visuals: () -> Unit, best: Int, challenge: (Boolean) -> Unit, arcade: (String) -> Unit,
               change: (Focus) -> Unit, start: () -> Unit, openTopic: (String) -> Unit,
               openCourses: () -> Unit, openAdvanced: () -> Unit, percentages: () -> Unit,
               openLesson: (PathItem) -> Unit, generate: (String) -> Unit) {
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var rules by rememberSaveable { mutableStateOf(false) }
    val feedback = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val path = remember(focus, bank) { bank.path(focus) }
    val remaining = path.filterNot { it.complete(progress.lessons[it.id]) }
    val next = remaining.firstOrNull()
    val count = path.size - remaining.size
    val stats = progress.topics
    val slowestId = stats.maxByOrNull { it.averageSeconds }?.topicId
    val slowest = bank.topics.find { it.id == slowestId }
    val holder = rememberSaveableStateHolder()
    val mastery: @Composable () -> Unit = {
        val done = PercentPattern.entries.count { progress.lessons[it.id]?.steps == it.completionStep }
        LinkCard("Percentage mastery", "$done of ${PercentPattern.entries.size} patterns · Word problems",
            { Badge("%", focus == Focus.PATTERNS) }, percentages)
    }
    val aptitude: @Composable () -> Unit = {
        var expanded by rememberSaveable { mutableStateOf(false) }
        val done = Aptitude.entries.count { progress.lessons[it.id]?.steps == it.completionStep }
        Surface(shape = RoundedCornerShape(22.dp), color = colors.surfaceContainer) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Aptitude practice", style = MaterialTheme.typography.titleMedium)
                Text("$done of ${Aptitude.entries.size} patterns complete", style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator({ done.toFloat() / Aptitude.entries.size }, Modifier.fillMaxWidth())
                OutlinedButton({ expanded = !expanded }, Modifier.fillMaxWidth()) {
                    Text(if (expanded) "Hide topics" else "Choose a topic")
                }
                AnimatedVisibility(expanded) {
                    Column {
                        bank.topics.forEach { topic ->
                            val subject = Subject.forTopic(topic.id) ?: return@forEach
                            val completed = subject.patterns.count { progress.lessons[it.id]?.steps == it.completionStep }
                            TextButton({ openTopic(topic.id) }, Modifier.fillMaxWidth()) {
                                Text(topic.title, Modifier.weight(1f))
                                Text("$completed / ${subject.patterns.size}")
                            }
                        }
                    }
                }
            }
        }
    }
    val advanced: @Composable () -> Unit = {
        val done = SpeedLesson.entries.count { progress.lessons[it.id]?.steps == SpeedLesson.COMPLETE }
        LinkCard("Advanced speed math", "$done of ${SpeedLesson.entries.size} shortcuts · 60 s checks",
            { Badge("x²") }, openAdvanced)
    }
    val courses: @Composable () -> Unit = {
        val done = Technique.entries.count { progress.lessons[it.id]?.steps == Technique.STAGES }
        LinkCard("Mental math", "4 courses · $done of ${Technique.entries.size} shortcuts complete",
            { Badge("±", true) }, openCourses)
    }

    BackHandler(editing || tab != Tab.Home) {
        if (editing) editing = false else tab = Tab.Home
    }
    if (editing) {
        Welcome(focus) { change(it); editing = false; tab = Tab.Home }
        return
    }
    Column(Modifier.fillMaxSize()) {
        AnimatedContent(tab, modifier = Modifier.weight(1f), transitionSpec = {
            val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
            (fadeIn() + slideInHorizontally { it * direction / 8 }) togetherWith fadeOut()
        }) { page ->
            holder.SaveableStateProvider(page.name) {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (page == Tab.Home) {
                                Image(painterResource(R.drawable.ic_apti), null,
                                    Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)))
                                Spacer(Modifier.width(10.dp))
                            }
                            Text(if (page == Tab.Home) "Apti" else page.name, Modifier.weight(1f),
                                style = MaterialTheme.typography.headlineLarge)
                            Surface(shape = RoundedCornerShape(50), color = Color(0xFFFFE8CC),
                                contentColor = Color(0xFF8A3904)) {
                                Text("${progress.streak}-day streak", Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    if (page == Tab.Home) {
                        item {
                            ContinueCard(next, progress.lessons[next?.id], count, path.size, focus, { editing = true }) {
                                if (next == null) tab = Tab.Train else openLesson(next)
                            }
                        }
                    }
                    if (page == Tab.Home || page == Tab.Learn) {
                        item { VisualEntry(progress.lessons, visuals) }
                    }
                    if (page == Tab.Home || page == Tab.Train) {
                        item { WarmUp(progress.completedToday, start) { rules = true } }
                        item { Heading(if (page == Tab.Home) "Quick play" else "Challenges") }
                        item { Games(best, challenge) }
                    }
                    if (page == Tab.Home) item { courses() }
                    if (page == Tab.Learn) {
                        item { PathMeter(count, path.size, focus) { editing = true } }
                        items(path, key = { it.id }) { lesson ->
                            val record = progress.lessons[lesson.id]
                            val caption = when {
                                lesson.complete(record) -> "Completed · Review"
                                record?.check != null -> "Try the check again"
                                record != null -> "In progress"
                                lesson.starter != null -> "${lesson.starter.steps.size} steps · Untimed"
                                else -> "Lesson + timed check"
                            }
                            LinkCard(lesson.title, caption, { Badge(if (lesson.complete(record)) "✓" else lesson.symbol, lesson == next) }) { openLesson(lesson) }
                        }
                        item { Heading("Skill courses") }
                        item { courses() }
                    }
                    if (page == Tab.Train) {
                        item { Heading("Unlimited practice") }
                        val skills = bank.topics.flatMap { it.subtopics }.filter { it.id in SpeedMath.skills }
                        items(skills.chunked(2)) { group ->
                            Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                group.forEach { sub ->
                                    PlayTile({ generate(sub.id) }, Modifier.weight(1f).fillMaxHeight()) {
                                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            val label = when (sub.id) {
                                                "fraction-to-percent" -> "Fractions to %"
                                                "fast-multiplication" -> "Multiply fast"
                                                else -> sub.title
                                            }
                                            Text(label, style = MaterialTheme.typography.titleMedium)
                                            Text("30 s per question", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                        item { Heading("Arcade") }
                        item { Arcade(bank, arcade) }
                    }
                    if (page == Tab.Home || page == Tab.Learn) {
                        item { advanced() }
                        item { mastery() }
                    }
                    if (page == Tab.Home) item { aptitude() }
                    if (page == Tab.Learn || page == Tab.Train) {
                        item { Heading(if (page == Tab.Learn) "Guided courses" else "Practice by topic") }
                        items(bank.topics) { topic ->
                            val patterns = Subject.forTopic(topic.id)?.patterns
                            val n = bank.practice.count { it.topicId == topic.id }
                            LinkCard(topic.title, when {
                                topic.id == "speed" -> "Unlimited practice"
                                patterns != null -> {
                                    val done = patterns.count { progress.lessons[it.id]?.steps == it.completionStep }
                                    "$done of ${patterns.size} patterns · 60 s checks"
                                }
                                else -> "$n practice questions"
                            }, { TopicMark(topic.id) }) { openTopic(topic.id) }
                        }
                    }
                    if (page == Tab.Progress) {
                        item { PathMeter(count, path.size, focus) { editing = true } }
                        item { Heading("Speed stats") }
                        item { StatsPanel(stats, slowest?.title) }
                        item { PersonalBests(progress.bestStreak, best) }
                        item { Heading("By topic") }
                        items(stats) { stat ->
                            val topic = bank.topics.find { it.id == stat.topicId }
                            Text(topic?.title ?: stat.topicId, style = MaterialTheme.typography.titleMedium)
                            StatsPanel(listOf(stat))
                            if (topic != null) TextButton(onClick = { openTopic(topic.id) }) { Text("Practice ${topic.title}") }
                        }
                        if (stats.isEmpty()) item {
                            Text("Untimed lessons don’t affect your speed stats.", color = colors.onSurfaceVariant)
                            Button(onClick = { tab = Tab.Train }) { Text("Explore practice") }
                        }
                        item { Heading("Course progress") }
                        item { VisualEntry(progress.lessons, visuals) }
                        item { courses() }
                        item { advanced() }
                        item { mastery() }
                        item { aptitude() }
                    }
                }
            }
        }
        NavigationBar(containerColor = colors.surfaceContainer, windowInsets = WindowInsets(0)) {
            Tab.entries.forEach { entry ->
                NavigationBarItem(selected = tab == entry, onClick = {
                    feedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                    tab = entry
                }, icon = { TabIcon(entry) }, label = { Text(entry.name) })
            }
        }
    }
    if (rules) AlertDialog(onDismissRequest = { rules = false },
        title = { Text("Daily warm-up") },
        text = { Text("Finish 10 mixed speed math questions in two minutes to earn a streak day. Any score counts, once per day.\n\nCorrect answers submit automatically. Review the solutions after the drill.") },
        confirmButton = { TextButton(onClick = { rules = false; openTopic("speed") }) { Text("Explore Speed Math") } },
        dismissButton = { TextButton(onClick = { rules = false }) { Text("Close") } })
}

@Composable
private fun Heading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp))
}

@Composable
private fun ContinueCard(next: PathItem?, record: LessonProgress?, completed: Int, total: Int,
                         focus: Focus, change: () -> Unit, open: () -> Unit) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(gradient)) {
        Sky(Modifier.matchParentSize())
        Column(Modifier.padding(horizontal = 19.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (next == null) "PATH COMPLETE" else "TODAY’S LESSON",
                        style = MaterialTheme.typography.labelLarge, color = mint)
                    Text(next?.title ?: "Ready to play", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                }
                Planet(Modifier.size(99.dp), next == null)
            }
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(total) { i ->
                    Spacer(Modifier.weight(1f).height(6.dp).background(when {
                        i < completed -> mint
                        i == completed -> gold
                        else -> Color.White.copy(.23f)
                    }, RoundedCornerShape(50)))
                }
            }
            Text(focus.title + " first  ·  $completed of $total complete", Modifier.padding(vertical = 8.dp),
                style = MaterialTheme.typography.bodySmall, color = Color.White)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(open, Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(mint, indigo)) {
                    Text(if (next == null) "Explore games" else if (record != null) "Continue" else "Start lesson")
                    Spacer(Modifier.width(8.dp))
                    Arrow()
                }
                TextButton(change) { Text("Change focus", color = Color.White) }
            }
        }
    }
}

@Composable
internal fun LinkCard(title: String, subtitle: String, icon: @Composable () -> Unit, open: () -> Unit) {
    PlayTile(onClick = open) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            icon()
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Arrow()
        }
    }
}

@Composable
private fun WarmUp(done: Boolean, start: () -> Unit, onRules: () -> Unit) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(54.dp).background(gradient, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    Stopwatch(Modifier.size(46.dp))
                }
                Column {
                    Text(if (done) "Warm-up complete" else "Daily warm-up", style = MaterialTheme.typography.titleLarge)
                    Text("10 questions · 2 min", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(start, Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 8.dp)) { Text(if (done) "Play again" else "Start warm-up") }
                TextButton(onRules, Modifier.weight(1f)) { Text("How it works") }
            }
        }
    }
}

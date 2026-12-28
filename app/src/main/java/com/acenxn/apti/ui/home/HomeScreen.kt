package com.acenxn.apti.ui.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.acenxn.apti.R
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*

@Composable
fun HomeScreen(bank: ContentBank, stats: List<TopicStats>, streak: Int, done: Boolean,
               best: Int, start: () -> Unit, openTopic: (String) -> Unit) {
    var showRules by rememberSaveable { mutableStateOf(false) }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(146.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ic_apti), null,
                    Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)))
                Spacer(Modifier.width(10.dp))
                Text("Apti", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text("$streak-day streak", Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { WarmUp(done, start) { showRules = true } }
        item(span = { GridItemSpan(maxLineSpan) }) { Heading("Speed stats") }
        item(span = { GridItemSpan(maxLineSpan) }) {
            val slowest = stats.maxByOrNull { it.averageSeconds }
            StatsPanel(stats, bank.topics.find { it.id == slowest?.topicId }?.title)
        }
        item(span = { GridItemSpan(maxLineSpan) }) { Heading("Explore topics") }
        items(bank.topics, key = { it.id }) { topic ->
            val n = bank.practice.count { it.topicId == topic.id }
            Surface(onClick = { openTopic(topic.id) }, shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        TopicMark(topic.id)
                        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
                            Arrow()
                        }
                    }
                    Text(topic.title, style = MaterialTheme.typography.titleMedium)
                    Text(if (topic.id == "speed") "Unlimited practice" else when (n) {
                        0 -> "Syllabus only"
                        1 -> "1 question"
                        else -> "$n questions"
                    }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    if (showRules) {
        AlertDialog(onDismissRequest = { showRules = false },
            title = { Text("Daily warm-up") },
            text = { Text("Finish 10 mixed speed math questions in two minutes to earn a streak day. Any score counts, once per day.\n\nCorrect answers submit automatically. You can also submit your current digits and move on.\n\nBest streak · $best days") },
            confirmButton = { TextButton(onClick = { showRules = false; openTopic("speed") }) {
                Text("Explore Speed Math")
            } },
            dismissButton = { TextButton(onClick = { showRules = false }) { Text("Close") } })
    }
}

@Composable
private fun Heading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp))
}

@Composable
private fun WarmUp(done: Boolean, start: () -> Unit, onRules: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(
        Brush.linearGradient(listOf(Color(0xFF2339B1), Color(0xFF3F61EB)))
    ).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (done) "WARM-UP COMPLETE" else "DAILY WARM-UP", color = Color(0xFF9EFFE6),
                style = MaterialTheme.typography.labelLarge)
            Text("2 minutes", color = Color.White, style = MaterialTheme.typography.headlineLarge)
            Text("10 mixed questions", color = Color.White, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Button(onClick = start, colors = ButtonDefaults.buttonColors(
                containerColor = Color.White, contentColor = Color(0xFF203DAB))) {
                Text(if (done) "Play again" else "Start warm-up")
            }
            TextButton(onClick = onRules) {
                Text("How it works", color = Color.White)
            }
        }
        Stopwatch(Modifier.widthIn(max = 330.dp).fillMaxWidth(.32f).aspectRatio(1f))
    }
}

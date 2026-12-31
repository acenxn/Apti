package com.acenxn.apti.ui.practice.engines

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import com.acenxn.apti.ui.components.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.acenxn.apti.domain.model.*
import kotlin.random.Random

@Composable
fun ChoiceButtons(choice: Choice, onPick: (Boolean) -> Unit) {
    choice.options.forEachIndexed { index, text ->
        FilledTonalButton(onClick = { onPick(index == choice.correctIndex) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun StepBuilder(question: StepBuilderQuestion, onStep: (Boolean, Boolean) -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    question.blanks.take(index).forEach {
        Text("✓  ${it.prompt}   ${it.choice.options[it.choice.correctIndex]}",
            color = MaterialTheme.colorScheme.primary)
    }
    key(index) {
        val blank = question.blanks[index]
        Text("Step ${index + 1} of ${question.blanks.size}", style = MaterialTheme.typography.labelLarge)
        Text("${blank.prompt}   ____", style = MaterialTheme.typography.titleLarge)
        val current = index
        ChoiceButtons(blank.choice) { correct ->
            if (current == index) {
                val last = index == question.blanks.lastIndex
                if (correct && !last) index++
                onStep(correct, correct && last)
            }
        }
    }
}

@Composable
fun MatchPairs(question: MatchPairQuestion, onStep: (Boolean, Boolean) -> Unit) {
    val pairs = question.pairs
    val seed = rememberSaveable { Random.nextInt() }
    val right = remember(pairs, seed) {
        pairs.shuffled(Random(seed)).let { if (it == pairs) it.drop(1) + it.first() else it }
    }
    var matched by rememberSaveable { mutableStateOf(listOf<String>()) }
    var leftId by rememberSaveable { mutableStateOf<String?>(null) }
    var rightId by rememberSaveable { mutableStateOf<String?>(null) }
    fun pick(id: String, left: Boolean) {
        if (id in matched) return
        if (left) leftId = if (leftId == id) null else id
        else rightId = if (rightId == id) null else id
        if (leftId != null && rightId != null) {
            val correct = leftId == rightId
            leftId = null
            rightId = null
            if (correct) matched = matched + id
            onStep(correct, matched.size == pairs.size)
        }
    }
    Text("Pair one card from each side  ·  ${matched.size}/${pairs.size}")
    pairs.forEachIndexed { i, pair ->
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            PairTile(pair.left, pair.id in matched, leftId == pair.id) { pick(pair.id, true) }
            val other = right[i]
            PairTile(other.right, other.id in matched, rightId == other.id) { pick(other.id, false) }
        }
    }
}

@Composable
private fun RowScope.PairTile(text: String, matched: Boolean, picked: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val tint by animateColorAsState(when {
        matched -> ice
        picked -> colors.primary
        else -> colors.surfaceContainer
    })
    val zoom = animateFloatAsState(if (picked) 1.06f else if (matched) .94f else 1f, spring(.5f, 480f))
    Surface(onClick = onClick, enabled = !matched, color = tint,
        contentColor = if (picked) colors.onPrimary else if (matched) night else colors.onSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.weight(1f).heightIn(min = 76.dp).graphicsLayer { scaleX = zoom.value; scaleY = scaleX }.semantics { selected = picked }) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(matched) { done ->
                Text(if (done) "✓  $text" else text, textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

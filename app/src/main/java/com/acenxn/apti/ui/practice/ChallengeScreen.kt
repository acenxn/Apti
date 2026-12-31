package com.acenxn.apti.ui.practice

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import com.acenxn.apti.ui.practice.engines.KeypadSprint
import kotlinx.coroutines.delay

@Composable
internal fun ChallengeScreen(model: ChallengeModel, best: Int, back: () -> Unit) {
    val s by model.run.collectAsStateWithLifecycle()
    val exam = model.exam
    val haptic = LocalHapticFeedback.current
    val title = if (exam) "Placement run" else "Star Dash"
    val active = s.stage == Stage.PLAY || s.stage == Stage.FEEDBACK
    val seconds = (s.left+999)/1000
    val stage = s.stage
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { model.pause() }
    LaunchedEffect(stage) {
        if (active || stage == Stage.COUNTDOWN) while (true) {
            model.tick()
            delay(50)
        }
    }
    BackHandler(!exam && (active || stage == Stage.COUNTDOWN)) { model.pause() }
    if (exam && active) {
        var leaving by rememberSaveable { mutableStateOf(false) }
        BackHandler { leaving = true }
        if (leaving) AlertDialog(onDismissRequest = { leaving = false },
            title = { Text("End this run?") },
            text = { Text("The timer is running. Your attempts so far will stay in Progress.") },
            confirmButton = { TextButton(back) { Text("End run") } },
            dismissButton = { TextButton({ leaving = false }) { Text("Keep playing") } })
        val position = s.position
        val q = model.paper[position].question
        key(position) {
            PlayLayout("Placement · ${position+1} of ${model.paper.size}", { leaving = true }, "End run", {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator({ s.left/60_000f }, Modifier.weight(1f))
                    Text("  ${seconds}s", style = MaterialTheme.typography.titleMedium)
                }
            }) {
                Prompt(q.prompt)
                KeypadSprint(q.payload as KeypadQuestion, { model.answer(position, false) }) {
                    model.answer(position, true)
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                }
                TextButton({ model.answer(position, false) }) { Text("Skip question") }
            }
        }
        return
    }

    Box(Modifier.fillMaxSize().background(deepSky)) {
        Sky(Modifier.matchParentSize())
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            val scroll = rememberScrollState()
            LaunchedEffect(stage) {
                if (stage != Stage.PLAY && stage != Stage.FEEDBACK) scroll.scrollTo(0)
            }
            Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)) {
                when (stage) {
                    Stage.INTRO -> {
                        Text(if (exam) "APTITUDE  /  MOCK TEST" else "SPEED  /  ARCADE",
                            color = ice, style = MaterialTheme.typography.labelLarge)
                        Planet(Modifier.size(175.dp))
                        Text(title, style = MaterialTheme.typography.displaySmall)
                        Text(if (exam) "6 topics  ·  60 seconds each" else "60 seconds  ·  Best $best pts",
                            style = MaterialTheme.typography.titleMedium, color = gold)
                        Text(if (exam) "Solve one word problem per topic. Enter just the number. Skips count as misses. Review solutions at the end."
                            else "Is the equation true? Tap Yes or No. Each hit earns 10 points. Chain hits for up to 10 extra points each.",
                            textAlign = TextAlign.Center)
                        if (!exam) Text("12 × 4 = 48    →    Yes", style = MaterialTheme.typography.headlineSmall)
                        Action(if (exam) "Start mock test" else "Play Star Dash", model::start)
                        TextButton(back) { Text("Back", color = Color.White) }
                    }
                    Stage.COUNTDOWN -> {
                        Text("Get ready", style = MaterialTheme.typography.headlineSmall)
                        AnimatedContent(seconds, transitionSpec = {
                            (scaleIn(initialScale = .45f) + fadeIn()) togetherWith (scaleOut(targetScale = 1.5f) + fadeOut())
                        }) { Text("$it", style = MaterialTheme.typography.displayLarge, color = ice) }
                    }
                    Stage.PLAY, Stage.FEEDBACK -> {
                        val position = s.position
                        val eq = remember(s.seed, position) { Challenges.equation(s.seed, position) }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            AnimatedContent(s.score, Modifier.weight(1f), transitionSpec = {
                                (fadeIn() + scaleIn(initialScale = .8f)) togetherWith fadeOut()
                            }) { Text("$it pts", style = MaterialTheme.typography.headlineSmall) }
                            Text("${seconds}s", color = if (seconds < 10) gold else ice, style = MaterialTheme.typography.titleLarge)
                            TextButton(model::pause) { Text("Pause", color = Color.White) }
                        }
                        LinearProgressIndicator({ s.left/60_000f }, Modifier.fillMaxWidth().height(8.dp), color = ice,
                            trackColor = Color.White.copy(.2f))
                        Box(contentAlignment = Alignment.Center) {
                            Planet(Modifier.size(160.dp), s.combo > 0)
                            if (stage == Stage.FEEDBACK && s.earned > 0) Burst(Modifier.size(160.dp))
                        }
                        Text(if (s.combo > 1) "×${s.combo} combo" else "True or false?",
                            color = gold, style = MaterialTheme.typography.titleLarge)
                        val lift = remember(position) { Animatable(1f) }
                        LaunchedEffect(position) { lift.animateTo(0f, tween(160)) }
                        Text(eq.text, Modifier.graphicsLayer {
                            translationY = 10.dp.toPx() * lift.value
                            alpha = 1f - .4f * lift.value
                        }, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                        Text(when {
                            stage != Stage.FEEDBACK -> " "
                            s.earned > 0 && !eq.valid -> "${eq.expression} = ${eq.value}   +${s.earned} pts"
                            s.earned > 0 -> "Correct!  +${s.earned}"
                            else -> "${eq.expression} = ${eq.value}"
                        }, color = if (s.earned > 0) ice else Color(0xFFFFDEB2), style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(false, true).forEach { yes ->
                                Button({
                                    val hit = eq.valid == yes
                                    model.answer(position, hit)
                                    haptic.performHapticFeedback(if (hit) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
                                }, Modifier.weight(1f).heightIn(min = 74.dp), enabled = stage == Stage.PLAY,
                                    shape = RoundedCornerShape(26.dp),
                                    colors = ButtonDefaults.buttonColors(if (yes) ice else Color(0xFFFFB5BC), night,
                                        disabledContainerColor = Color.White.copy(.2f), disabledContentColor = Color.White)) {
                                    Text(if (yes) "Yes" else "No", style = MaterialTheme.typography.headlineSmall)
                                }
                            }
                        }
                    }
                    Stage.PAUSE -> {
                        Text("Paused", style = MaterialTheme.typography.headlineLarge)
                        Text("${s.score} points  ·  ${seconds}s left")
                        Action("Resume", model::resume)
                        TextButton(model::start) { Text("Restart", color = Color.White) }
                        TextButton(back) { Text("Quit", color = Color.White) }
                    }
                    Stage.RESULT -> {
                        var review by rememberSaveable { mutableIntStateOf(-1) }
                        Box(contentAlignment = Alignment.Center) {
                            Planet(Modifier.size(110.dp), true)
                            if (s.correct > 0) Burst(Modifier.size(128.dp))
                        }
                        Text(if (exam) "${s.correct} / ${model.paper.size} correct" else "${s.score} points",
                            style = MaterialTheme.typography.headlineLarge)
                        Text(if (exam) "Tap any problem to review both methods" else
                            "${s.correct} correct  ·  Best combo ×${s.bestCombo}", color = ice)
                        Action("Play again", model::start)
                        TextButton(back) { Text("Done", color = Color.White) }
                        if (exam) model.paper.forEachIndexed { i, problem ->
                            val missed = i in s.misses
                            Surface({ review = i }, shape = RoundedCornerShape(18.dp),
                                color = Color.White.copy(.13f), contentColor = Color.White) {
                                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(if (missed) "Review" else "Correct", color = if (missed) gold else ice)
                                    Text(problem.question.prompt)
                                }
                            }
                        } else if (s.misses.isNotEmpty()) {
                            Text("Corrections", style = MaterialTheme.typography.titleMedium)
                            s.misses.forEach { index ->
                                val eq = Challenges.equation(s.seed, index)
                                Text("${eq.expression} = ${eq.value}", style = MaterialTheme.typography.titleLarge)
                            }
                        }
                        if (exam && review >= 0) {
                            val i = review
                            val outcome = when {
                                s.durations[i] == 60_000L -> Outcome.TIMEOUT
                                i in s.misses -> Outcome.INCORRECT
                                else -> Outcome.CORRECT
                            }
                            SolutionSheet(model.paper[i].question, outcome, s.durations[i],
                                retry = null, done = { review = -1 }, pattern = model.paper[i].pattern)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Action(label: String, click: () -> Unit) {
    Button(click, Modifier.fillMaxWidth().heightIn(min = 58.dp),
        colors = ButtonDefaults.buttonColors(ice, night)) {
        Text(label, style = MaterialTheme.typography.titleLarge)
    }
}

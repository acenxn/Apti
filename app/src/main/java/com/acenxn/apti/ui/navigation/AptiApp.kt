package com.acenxn.apti.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import androidx.navigation.toRoute
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.AptiViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.createSavedStateHandle
import com.acenxn.apti.ui.practice.WarmUpScreen
import com.acenxn.apti.ui.practice.WarmUpViewModel
import com.acenxn.apti.ui.home.HomeScreen
import com.acenxn.apti.ui.topic.TopicScreen
import com.acenxn.apti.ui.learn.TrickScreen
import com.acenxn.apti.ui.practice.PracticeScreen
import com.acenxn.apti.ui.practice.GeneratedPractice
import kotlinx.serialization.Serializable

@Serializable internal data class Lesson(val id: String)
@Serializable internal data class Practice(val id: String)
@Serializable internal object WarmUp
@Serializable internal data class Generated(val skill: String)
@Serializable internal object Home
@Serializable internal data class Detail(val id: String)

@Composable
fun AptiApp(model: AptiViewModel) {
    val result by model.bank.collectAsStateWithLifecycle()
    val progress by model.dashboard.collectAsStateWithLifecycle()
    val failed by model.saveFailed.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize()) {
        Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.Center) {
            val loaded = result?.getOrNull()
            when {
                result?.isFailure == true -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Couldn’t load the offline lessons.")
                    Button(onClick = model::load) { Text("Retry") }
                }
                loaded == null -> CircularProgressIndicator()
                else -> AptiGraph(loaded, progress, model)
            }
            if (failed) Snackbar(Modifier.align(Alignment.BottomCenter),
                action = { TextButton(onClick = model::retrySave) { Text("Retry") } }) {
                Text("Progress couldn’t be saved.")
            }
        }
    }
}

@Composable
private fun AptiGraph(bank: ContentBank, progress: DashboardProgress, model: AptiViewModel) {
    val stats = progress.topics
    val nav = rememberNavController()
    val feedback = LocalHapticFeedback.current
    NavHost(navController = nav, startDestination = Home,
        modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
        composable<Home> {
            HomeScreen(bank, stats, progress.streak, progress.completedToday, progress.bestStreak,
                start = { nav.navigate(WarmUp) { launchSingleTop = true } }) { id ->
                feedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                nav.navigate(Detail(id)) { launchSingleTop = true }
            }
        }
        composable<Detail> { entry ->
            val id = entry.toRoute<Detail>().id
            val topic = bank.topics.find { it.id == id }
            if (topic == null) {
                Button(onClick = { nav.popBackStack() }) { Text("Topic unavailable · Back to home") }
            } else {
                TopicScreen(topic, bank, stats.find { it.topicId == id },
                    lessons = progress.lessons,
                    generate = { nav.navigate(Generated(it)) { launchSingleTop = true } },
                    learn = { nav.navigate(Lesson(it)) { launchSingleTop = true } },
                    play = { nav.navigate(Practice(it)) { launchSingleTop = true } }
                ) { nav.popBackStack() }
            }
        }

        composable<Lesson> { entry ->
            val id = entry.toRoute<Lesson>().id
            val trick = bank.tricks.find { it.id == id }
            if (trick == null) LaunchedEffect(id) { nav.popBackStack() }
            else TrickScreen(trick, progress.lessons[id], { model.advance(trick, it) }, onCheck = {
                nav.navigate(Practice(trick.timedCheckQuestionId)) {
                    popUpTo<Lesson> { inclusive = true }
                    launchSingleTop = true
                }
            }) { nav.popBackStack() }
        }
        composable<Practice> { entry ->
            val id = entry.toRoute<Practice>().id
            val question = bank.questions.find { it.id == id }
            if (question == null) LaunchedEffect(id) { nav.popBackStack() }
            else {
                val trick = bank.tricks.find { it.timedCheckQuestionId == id }
                PracticeScreen(question, trick != null, { model.answered(it, trick) }) { nav.popBackStack() }
            }
        }
        composable<Generated> { entry ->
            val skill = entry.toRoute<Generated>().skill
            GeneratedPractice(skill, { model.answered(it, null) }) { nav.popBackStack() }
        }
        composable<WarmUp> {
            val drill = viewModel { WarmUpViewModel(createSavedStateHandle(), model::save) }
            WarmUpScreen(drill) { nav.popBackStack() }
        }
    }
}

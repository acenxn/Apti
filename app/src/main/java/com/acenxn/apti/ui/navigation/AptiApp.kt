package com.acenxn.apti.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.acenxn.apti.ui.visual.VisualScreen
import com.acenxn.apti.ui.home.Welcome
import com.acenxn.apti.ui.learn.StarterScreen
import com.acenxn.apti.ui.learn.FoundationScreen
import com.acenxn.apti.ui.learn.AdvancedScreen
import com.acenxn.apti.ui.learn.PatternScreen
import com.acenxn.apti.ui.topic.TopicScreen
import com.acenxn.apti.ui.learn.TrickScreen
import com.acenxn.apti.ui.practice.PracticeScreen
import com.acenxn.apti.ui.practice.ChallengeModel
import com.acenxn.apti.ui.practice.ChallengeScreen
import com.acenxn.apti.ui.practice.GeneratedPractice
import kotlinx.serialization.Serializable

@Serializable internal data class Lesson(val id: String)
@Serializable internal data class Practice(val id: String)
@Serializable internal object WarmUp
@Serializable internal data class Generated(val skill: String)
@Serializable internal object Visuals
@Serializable internal object Home
@Serializable internal data class Challenge(val exam: Boolean)
@Serializable internal object Advanced
@Serializable internal object Percentages
@Serializable internal data class Foundation(val course: String? = null)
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
    val percentages = { nav.navigate(Percentages) { launchSingleTop = true } }
    val best by model.dashBest.collectAsStateWithLifecycle()
    val focus by model.focus.collectAsStateWithLifecycle()
    NavHost(navController = nav, startDestination = Home,
        enterTransition = { fadeIn(tween(210)) + slideInHorizontally(tween(290)) { it / 6 } },
        exitTransition = { fadeOut(tween(145)) + scaleOut(tween(215), targetScale = .96f) },
        popEnterTransition = { fadeIn(tween(185)) + scaleIn(tween(235), initialScale = .96f) },
        popExitTransition = { fadeOut(tween(155)) + slideOutHorizontally(tween(250)) { it / 6 } },
        modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
        composable<Home> {
            val selected = focus
            if (selected == null) Welcome(null, model::choose)
            else HomeScreen(bank, progress, selected, change = model::choose,
                visuals = { nav.navigate(Visuals) { launchSingleTop = true } },
                best = best, challenge = { nav.navigate(Challenge(it)) { launchSingleTop = true } },
                arcade = { nav.navigate(Practice(it)) { launchSingleTop = true } },
                openCourses = { nav.navigate(Foundation()) { launchSingleTop = true } },
                openAdvanced = { nav.navigate(Advanced) { launchSingleTop = true } },
                percentages = percentages,
                start = { nav.navigate(WarmUp) { launchSingleTop = true } },
                openTopic = { nav.navigate(Detail(it)) { launchSingleTop = true } },
                openLesson = { nav.navigate(Lesson(it.id)) { launchSingleTop = true } },
                generate = { nav.navigate(Generated(it)) { launchSingleTop = true } })
        }
        composable<Visuals> {
            VisualScreen(progress.lessons, model::advance) { nav.popBackStack() }
        }
        composable<Challenge> { entry ->
            val exam = entry.toRoute<Challenge>().exam
            val game = viewModel { ChallengeModel(exam, createSavedStateHandle(), { model.answered(it, null) }, model::saveBest) }
            ChallengeScreen(game, best) { nav.popBackStack() }
        }
        composable<Percentages> {
            PatternScreen(progress.lessons, model::advance, { pattern, answer ->
                model.answered(answer, null, pattern)
            }) { nav.popBackStack() }
        }
        composable<Advanced> {
            AdvancedScreen(progress.lessons, model::advance, { lesson, answer ->
                model.answered(answer, null, lesson)
            }) { nav.popBackStack() }
        }
        composable<Foundation> { entry ->
            val name = entry.toRoute<Foundation>().course
            FoundationScreen(Operation.entries.find { it.name == name }, progress.lessons, model::advance) { nav.popBackStack() }
        }
        composable<Detail> { entry ->
            val id = entry.toRoute<Detail>().id
            val topic = bank.topics.find { it.id == id }
            val subject = Subject.forTopic(id)
            if (topic == null) {
                Button(onClick = { nav.popBackStack() }) { Text("Topic unavailable · Back to home") }
            } else if (subject != null) {
                PatternScreen(progress.lessons, model::advance, { pattern, answer ->
                    model.answered(answer, null, pattern)
                }, subject, topic.title, stats.find { it.topicId == id }) { nav.popBackStack() }
            } else {
                TopicScreen(topic, bank, stats.find { it.topicId == id },
                    lessons = progress.lessons,
                    advanced = { nav.navigate(Advanced) { launchSingleTop = true } },
                    percentages = percentages,
                    generate = { nav.navigate(Generated(it)) { launchSingleTop = true } },
                    learn = { nav.navigate(Lesson(it)) { launchSingleTop = true } },
                    play = { nav.navigate(Practice(it)) { launchSingleTop = true } }
                ) { nav.popBackStack() }
            }
        }

        composable<Lesson> { entry ->
            val id = entry.toRoute<Lesson>().id
            val trick = bank.tricks.find { it.id == id }
            val starter = bank.path(Focus.BASICS).find { it.id == id }?.starter
            if (starter != null) {
                StarterScreen(starter, progress.lessons[id]?.steps ?: 0,
                    { model.advance(starter, it) }, { course ->
                        nav.navigate(Foundation(course.name)) { launchSingleTop = true }
                    }, percentages) { nav.popBackStack() }
            } else if (trick == null) LaunchedEffect(id) { nav.popBackStack() }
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

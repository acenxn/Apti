package com.acenxn.apti

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.acenxn.apti.data.local.entity.*
import com.acenxn.apti.domain.model.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DashboardTest {
    @Test fun visualAdditionPlaysRetriesAndPersists() {
        onboard()
        tap("Visual shortcuts")
        tap("Addition")
        tap("Bridge to ten")
        tap("Next move  →")
        tap("Your turn  →")
        val lesson = VisualLibrary.speed.first()
        val question = lesson.round(1)
        val wrong = question.first.options(lesson.id.hashCode()+7).first { it!=question.first.value }
        tap(wrong.toString())
        ui.onNodeWithText("Next move  →").assertDoesNotExist()
        tap("↻  Replay")
        tap(question.first.value.toString())
        tap("Next move  →")
        tap(question.last.value.toString())
        tap("Done")
        val db = (ui.activity.application as AptiApplication).container.database
        ui.waitUntil(10000) { runBlocking { db.tricks().get(lesson.id)?.completedSteps == 2 } }
        check(runBlocking { db.attempts().slowestFirst().first().isEmpty() })
    }

    @Test @Config(qualifiers = "w320dp-h640dp-night-mdpi")
    fun visualAptitudeWorksOnCompactScreens() {
        onboard()
        tap("Visual shortcuts")
        tap("Aptitude")
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Motion & work"))
        tap("Motion & work")
        tap("Problems on Trains")
        fun choose(label: String) = ui.onNodeWithText(label).performScrollTo().performClick()
        choose("Next move  →")
        choose("Your turn  →")
        choose("90 m")
        choose("Next move  →")
        choose("9 s")
        choose("Play again")
        ui.onNodeWithText("80 m + 40 m   •   10 m/s").assertExists()
    }

    @Test fun launchesOfflineEntryPoint() {
        awaitText("Build my path")
        ui.runOnIdle {
            org.junit.Assert.assertTrue(ui.activity.application is AptiApplication)
            org.junit.Assert.assertTrue(ui.activity.window.decorView.isAttachedToWindow)
        }
    }

    private fun advanceSeconds(seconds: Long) {
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofSeconds(seconds))
        ui.mainClock.advanceTimeBy(160)
    }

    @Test fun starDashPausesAndFinishes() {
        onboard()
        tap("Star Dash")
        tap("Play Star Dash")
        advanceSeconds(4)
        ui.onNodeWithText("Yes").assertIsDisplayed()
        tap("Yes")
        tap("Pause")
        tap("Resume")
        advanceSeconds(61)
        ui.onNodeWithText("Play again").assertIsDisplayed()
        tap("Done")
    }

    @Test fun placementOffersSolutionsAfterLastQuestion() {
        onboard()
        tap("Placement run")
        tap("Start mock test")
        advanceSeconds(4)
        ui.onNodeWithContentDescription("End run").performClick()
        tap("Keep playing")
        repeat(6) { ui.onNodeWithText("Skip question").performScrollTo().performClick() }
        ui.onNodeWithText("0 / 6 correct").assertIsDisplayed()
        ui.onAllNodesWithText("Review")[0].performScrollTo().performClick()
        ui.onNodeWithText("Shortcut").assertExists()
        ui.onNodeWithText("Traditional").assertExists()
        tap("Traditional")
        ui.onNode(hasText("Done") and hasAnyAncestor(isDialog())).performClick()
        tap("Done")
        val db = (ui.activity.application as AptiApplication).container.database
        ui.waitUntil(10_000) {
            runBlocking { db.attempts().slowestFirst().first().count { it.attempts == 1L } == 6 }
        }
    }

    @Test fun homeAptitudeSummaryOpensTopic() {
        onboard()
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Choose a topic"))
        tap("Choose a topic")
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Averages"))
        tap("Averages")
        ui.onNodeWithText("Think in totals").assertIsDisplayed()
    }

    @Test fun workCheckResumesAndRecordsOnlyTimedAnswers() {
        onboard()
        tap("Train")
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Time & Work"))
        tap("Time & Work")
        ui.onNodeWithText("0 of 5 patterns complete").assertIsDisplayed()
        fun choose(text: String) = ui.onNodeWithText(text).performScrollTo().performClick()
        val pattern = Aptitude.TEAM
        choose(pattern.title)
        choose("Days needed alone")
        ui.onNodeWithText(pattern.problem(0).baseHint).assertExists()
        choose("Work done per day")
        choose("18 ÷ 3")
        choose("See the shortcut")
        ui.onNodeWithText("Together · 6 days").assertIsDisplayed()
        tap("Traditional")
        ui.onNodeWithText(pattern.formula).assertExists()
        choose("Try a new problem")
        ui.onNodeWithContentDescription("Back to patterns").performClick()
        awaitText("Resume guided problem")
        choose(pattern.title)
        choose("Work done per day")
        choose("24 ÷ 3")
        fun enter(value: String) = value.forEach {
            ui.onNode(hasText(it.toString()) and hasClickAction()).performScrollTo().performClick()
        }
        enter("8")
        choose("Continue to check")
        choose("Start 60-second check")
        val prompt = ui.onNodeWithText("paint a house", substring = true)
            .fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text].single().text
        val problem = (2 until pattern.count).map { pattern.problem(it) }.single { it.question.prompt == prompt }
        enter(problem.answer)
        ui.onNodeWithText("Correct!").assertExists()
        ui.onNodeWithText(pattern.title).assertExists()
        tap("Done")
        awaitText("1 of 5 patterns complete")
        val db = (ui.activity.application as AptiApplication).container.database
        runBlocking {
            val stats = db.attempts().slowestFirst().first().single()
            check(stats.topicId == "work" && stats.attempts == 1L && stats.accuracyPercent == 100.0)
        }
    }

    @Test fun otherAptitudeTopicsHaveMixedPractice() {
        onboard()
        tap("Learn")
        listOf("Ratio & Proportion", "Averages", "Time/Speed/Distance").forEach { title ->
            ui.onNode(hasScrollAction()).performScrollToNode(hasText(title))
            tap(title)
            tap("Mixed practice · 60 s each")
            ui.onNodeWithText("Show solution").performScrollTo().performClick()
            tap("Next question")
            ui.onNodeWithContentDescription("Back to topic").performClick()
            ui.onNodeWithText("0 of 5 patterns complete").assertExists()
            ui.onNodeWithContentDescription("Back to home").performClick()
        }
    }

    @Test fun percentageCourseTeachesReverseDiscountAndSavesCheck() {
        onboard()
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Percentage mastery"))
        tap("Percentage mastery")
        ui.onNodeWithText("What counts as 100%?").assertIsDisplayed()
        fun choose(text: String) = ui.onNodeWithText(text).performScrollTo().performClick()
        val pattern = PercentPattern.MARKED
        choose(pattern.title)
        choose("Final price")
        ui.onNodeWithText(pattern.problem(0).baseHint).assertIsDisplayed()
        choose("Original price")
        choose("400 × 120 ÷ 100")
        ui.onNodeWithText(pattern.problem(0).setupHint).assertExists()
        choose("400 × 100 ÷ 80")
        choose("See the shortcut")
        ui.onNodeWithText("Original ₹500  ·  100%").assertIsDisplayed()
        tap("Traditional")
        ui.onNodeWithText(pattern.formula).assertExists()
        choose("Try a new problem")
        ui.onNodeWithContentDescription("Back to patterns").performClick()
        awaitText("Resume guided problem")
        choose(pattern.title)
        choose("Original price")
        choose("450 × 100 ÷ 75")
        fun enter(value: String) = value.forEach {
            ui.onNode(hasText(it.toString()) and hasClickAction()).performScrollTo().performClick()
        }
        enter("600")
        choose("Continue to check")
        choose("Start 60-second check")
        val prompt = ui.onNodeWithText("marked price", substring = true)
            .fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text].single().text
        val problem = (2 until PercentPattern.COUNT).map { pattern.problem(it) }.single { it.question.prompt == prompt }
        enter(problem.answer)
        ui.onNodeWithText("Correct!").assertExists()
        tap("Done")
        awaitText("1 of 10 patterns complete")
        val db = (ui.activity.application as AptiApplication).container.database
        runBlocking {
            val stats = db.attempts().slowestFirst().first().single()
            check(stats.topicId == "percent" && stats.attempts == 1L && stats.accuracyPercent == 100.0)
        }
    }

    @Test @Config(qualifiers = "w320dp-h640dp-night-mdpi")
    fun percentageMixedPracticeOnSmallScreen() {
        onboard()
        tap("Learn")
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Percentages"))
        tap("Percentages")
        ui.onNodeWithText("Percentage mastery").performScrollTo().performClick()
        tap("Mixed practice · 60 s each")
        ui.onNodeWithText("Show solution").performScrollTo().performClick()
        ui.onNodeWithText("Traditional").performScrollTo().performClick()
        ui.onNodeWithText("Next question").performScrollTo().performClick()
        ui.onNodeWithContentDescription("Back to topic").performClick()
        ui.onNodeWithText("0 of 10 patterns complete").assertExists()
    }

    @Test fun advancedPercentagePracticeAndCheck() {
        onboard()
        val lesson = SpeedLesson.EIGHTHS
        val guided = lesson.example(1)
        fun enter(value: String) = value.forEach {
            ui.onNode(hasText(it.toString()) and hasClickAction()).performScrollTo().performClick()
        }
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Advanced speed math"))
        tap("Advanced speed math")
        ui.onNodeWithText("Fractions and percentages").assertIsDisplayed()
        tap("Fractions and percentages")
        tap(lesson.title)
        tap("Show first step")
        tap("Reveal answer")
        ui.onNodeWithText("= 37.5%").assertIsDisplayed()
        tap("Try with guidance")
        tap("1")
        ui.onNodeWithText("Try again using the rule above.").assertIsDisplayed()
        tap("2")
        enter(guided.answer)
        tap("Continue to check")
        ui.onNodeWithContentDescription("Back to speed course").performClick()
        awaitText("Ready for the check")
        tap(lesson.title)
        tap("Start 60-second check")
        ui.onNodeWithText("Show solution").performScrollTo().performClick()
        tap("Done")
        ui.onNodeWithText("Ready for the check").assertExists()
        tap(lesson.title)
        tap("Start 60-second check")
        val prompt = ui.onNodeWithText("/8 as a percent", substring = true)
            .fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text].single().text
        val check = (2 until lesson.variants).map { lesson.example(it) }.single { it.question.prompt == prompt }
        enter(check.answer)
        ui.onNodeWithText("Correct!").assertExists()
        tap("Traditional")
        ui.onNodeWithText("Estimated time · 45 s").assertExists()
        tap("Next question")
        ui.onNodeWithText(prompt).assertDoesNotExist()
        ui.onNodeWithContentDescription("Back to topic").performClick()
        awaitText("Completed · Review")
        val db = (ui.activity.application as AptiApplication).container.database
        runBlocking {
            check(db.tricks().get(lesson.id)?.completedSteps == SpeedLesson.COMPLETE)
            val stats = db.attempts().slowestFirst().first().single()
            check(stats.topicId == "speed" && stats.attempts == 2L && stats.accuracyPercent == 50.0)
        }
    }
    @Test @Config(qualifiers = "w320dp-h640dp-night-mdpi")
    fun divisionWorksOnCompactScreens() {
        onboard()
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Mental math"))
        tap("Mental math")
        ui.onNodeWithText("Division").performScrollTo().performClick()
        ui.onNodeWithText("Divide by 25").performScrollTo().performClick()
        ui.onNodeWithText("Show the next step").performScrollTo().performClick()
        ui.onNodeWithText("Try together").performScrollTo().performClick()
        val problem = Technique.SCALE.examples()[1]
        ui.onNodeWithText(problem.first.value.toString()).performScrollTo().performClick()
        problem.problem.value.toString().forEach {
            ui.onNode(hasText(it.toString()) and hasClickAction()).performScrollTo().performClick()
        }
        ui.onNodeWithText("Next problem").performScrollTo().assertIsDisplayed()
    }

    @Test fun mentalMathResumesAndKeepsPracticeUntimed() {
        val problems = Technique.TEN.examples()
        onboard()
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Mental math"))
        tap("Mental math")
        ui.waitForIdle()
        tap("Addition")
        tap("Bridge to ten")
        tap("Show the next step")
        ui.onNodeWithText(problems.first().second.equation).assertIsDisplayed()
        tap("Try together")
        ui.onNodeWithContentDescription("Back to course").performClick()
        awaitText("Resume · Step 2 of 4")
        tap("Bridge to ten")
        val intermediate = problems[1].first.value
        tap((intermediate + 1).toString())
        ui.onNodeWithText("Hint").assertIsDisplayed()
        tap(intermediate.toString())
        for (index in 1..3) {
            val (problem, first) = problems[index]
            if (index == 2) {
                tap("Show hint")
                ui.onNodeWithText(first.equation).assertIsDisplayed()
                tap("Hide hint")
            }
            problem.value.toString().forEach {
                ui.onNode(hasText(it.toString()) and hasClickAction()).performScrollTo().performClick()
            }
            ui.onNodeWithText(problem.equation).assertExists()
            if (index < 3) tap("Next problem")
        }
        tap("More practice")
        ui.onNodeWithText(problems.last().problem.expression).assertDoesNotExist()
        ui.onNodeWithContentDescription("Back to course").performClick()
        awaitText("Completed · Review")
        ui.onNodeWithContentDescription("All courses").performClick()
        ui.onNodeWithContentDescription("Back to dashboard").performClick()
        awaitText("4 courses · 1 of 16 shortcuts complete")
        tap("Progress")
        ui.onNodeWithText("Practice to see your accuracy and speed.").assertIsDisplayed()
    }
    @Test fun trainStartsGeneratedPractice() {
        onboard()
        tap("Train")
        tap("Cubes")
        ui.onNodeWithText("³", substring = true).assertIsDisplayed()
    }

    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun tap(label: String) = ui.onNodeWithText(label).performClick()

    private fun onboard() {
        awaitText("Build my path")
        tap("Build my path")
    }

    private fun awaitText(text: String) {
        ui.waitUntil(10000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun warmUpAndPreview() {
        onboard()
        awaitText("How it works")
        ui.onNodeWithText("0-day streak").assertIsDisplayed()
        ui.onNodeWithText("How it works").performClick()
        ui.onNodeWithText("Explore Speed Math").performClick()
        ui.onNodeWithText("Squares").assertIsDisplayed()
        ui.onNodeWithText("Square 35 in two moves").assertIsDisplayed()
        ui.onAllNodesWithText("Choose practice")[0].performClick()
        ui.onNodeWithText("Keypad sprint").assertIsDisplayed()
        ui.onNodeWithContentDescription("Back to home").performClick()
        tap("Progress")
        ui.onNodeWithText("Speed stats").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w320dp-h640dp-night-mdpi")
    fun compactDarkSyllabus() {
        onboard()
        awaitText("How it works")
        tap("Progress")
        ui.onNodeWithText("Practice to see your accuracy and speed.").assertIsDisplayed()
        tap("Learn")
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Profit & Loss"))
        ui.onNodeWithText("Profit & Loss").performClick()
        ui.onNodeWithText("Profit margin").performScrollTo().performClick()
        ui.onNodeWithText("Selling price").performScrollTo().performClick()
        ui.onNodeWithText(Aptitude.MARGIN.problem(0).baseHint).assertExists()
    }

    @Test fun updatesWeightedStats() {
        onboard()
        tap("Progress")
        awaitText("Speed stats")
        val db = (ui.activity.application as AptiApplication).container.database
        runBlocking {
            db.sessions().start(PracticeSessionEntity("test", Mode.PRACTICE, 0, 3))
            repeat(3) { i ->
                db.record(QuestionAttemptEntity("test", i, "q$i",
                    if (i == 0) "percent" else "speed", Engine.KEYPAD,
                    if (i == 0) Outcome.TIMEOUT else Outcome.CORRECT,
                    if (i == 0) 4000 else 1000, 7000))
            }
        }
        awaitText("Slowest topic · Percentages")
        ui.onNodeWithText("67%").assertIsDisplayed()
        ui.onNodeWithText("2.0 s").assertIsDisplayed()
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Practice Percentages"))
        tap("Practice Percentages")
        ui.onNodeWithText("4.0 s").assertIsDisplayed()
        ui.onNodeWithText("0%").assertIsDisplayed()
    }

    @Test fun startsUntimedAndResumesAfterLeaving() {
        awaitText("Build my path")
        tap("Build my path")
        tap("Start lesson")
        tap("8")
        ui.onNodeWithText("Count up from 48 to 50.").assertIsDisplayed()
        tap("2")
        ui.onNodeWithContentDescription("Back to path").performClick()
        awaitText("Continue")
        tap("Continue")
        ui.onNodeWithText("50 + (17 − 2)").assertIsDisplayed()
        tap("15")
        tap("65")
        tap("65")
        tap("Practise addition")
        ui.onNodeWithText("Bridge to ten").assertIsDisplayed()
        ui.onNodeWithContentDescription("Back to lesson").performClick()
        tap("Back to path")
        awaitText("Mental arithmetic first  ·  1 of 7 complete")
        tap("Learn")
        ui.onNodeWithText("Completed · Review").assertIsDisplayed()
    }

    @Test fun reversePercentagePathAndFocusChange() {
        awaitText("Build my path")
        tap("Word problems")
        tap("Build my path")
        tap("Start lesson")
        tap("Final price")
        tap("120%")
        tap("600 × 100 ÷ 120")
        tap("₹500")
        tap("₹600")
        tap("Back to path")
        awaitText("Word problems first  ·  1 of 7 complete")
        tap("Change focus")
        tap("Calculation speed")
        tap("Save my path")
        awaitText("Calculation speed first  ·  1 of 7 complete")
        tap("Start lesson")
        ui.onNodeWithText("Learn trick").assertIsDisplayed()
    }

    @Test fun guidedArithmeticTransfersToNewExamples() {
        onboard()
        tap("Learn")
        val cases = mapOf(
            "Round and give back" to listOf("30", "53", "54", "34"),
            "Multiply by 25" to listOf("A quarter", "12", "1200", "900"),
            "Divide by 5" to listOf("170", "17", "29")
        )
        for ((title, answers) in cases) {
            tap(title)
            answers.forEach { tap(it) }
            ui.onNodeWithText("Lesson complete").assertIsDisplayed()
            tap("Back to path")
        }
        awaitText("Mental arithmetic first  ·  3 of 7 complete")
        tap("Progress")
        ui.onNodeWithText("Practice to see your accuracy and speed.").assertIsDisplayed()
    }
}

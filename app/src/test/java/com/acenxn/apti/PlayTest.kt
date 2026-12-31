package com.acenxn.apti

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PlayTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @org.junit.Before fun onboard() {
        waitForText("Build my path")
        tap("Build my path")
    }

    private fun tap(label: String) {
        ui.onNodeWithText(label).performClick()
    }

    private fun topic(label: String) {
        if (label != "Start warm-up") {
            tap("Learn")
            ui.onNode(hasScrollAction()).performScrollToNode(hasText(label))
        }
        ui.waitUntil(10000) { ui.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty() }
        tap(label)
    }

    private fun practice(engine: String, name: String = "Percentages") {
        topic(name)
        ui.onAllNodesWithText("Choose practice")[0].performClick()
        ui.onNodeWithText(engine).performScrollTo().performClick()
    }

    @Test fun squareLessonAndTimedCheck() {
        topic("Speed Math")
        tap("Learn trick")
        tap("5")
        tap("50")
        ui.onNodeWithText("Not quite. Try again.").assertIsDisplayed()
        tap("25")
        tap("1")
        tap("2")
        tap("12")
        ui.onNodeWithText("Start timed check").assertIsDisplayed()
        tap("Start timed check")
        ui.onNodeWithText("45²").assertIsDisplayed()
        listOf("2","0","2","5").forEach(::tap)
        ui.onNodeWithText("Correct!").assertIsDisplayed()
        ui.onNodeWithText("Estimated time · 8 s").assertIsDisplayed()
        tap("Traditional")
        ui.onNodeWithText("Estimated time · 45 s").assertIsDisplayed()
        tap("Done")
        ui.onNodeWithText("Squares").assertIsDisplayed()
        waitForText("✓ Check passed")
    }

    @Test fun keypadEditingAndRetry() {
        practice("Keypad sprint")
        tap("4")
        ui.onNodeWithContentDescription("Delete digit").performClick()
        tap("8")
        ui.onNodeWithText("Correct!").assertIsDisplayed()
        tap("Try again")
        ui.onNodeWithText("?").assertIsDisplayed()
        tap("Show solution")
        ui.onNodeWithText("Answer · 8").assertIsDisplayed()
    }

    @Test fun matchesInEitherDirectionAndRemembersMistakes() {
        practice("Match the pair")
        tap("1/4")
        tap("50%")
        ui.onNodeWithText("Not quite. Try again.").assertIsDisplayed()
        tap("1/4")
        tap("25%")
        tap("50%")
        tap("1/2")
        tap("12.5%")
        tap("1/8")
        ui.onNodeWithText("Review the answer").assertIsDisplayed()
    }

    @Test fun buildsShortcut() {
        practice("Step builder")
        tap("3/4")
        tap("800 ÷ 4 × 3")
        ui.onNodeWithText("Correct!").assertIsDisplayed()
    }

    @Test fun swipeAndTapDuel() {
        practice("Speed duel")
        ui.onNodeWithTag("duel").performTouchInput { swipeUp() }
        ui.onNodeWithText("Correct!").assertIsDisplayed()
        tap("Try again")
        tap("18% of 50")
        ui.onNodeWithText("Review the answer").assertIsDisplayed()
        tap("Try again")
        tap("Equal")
        ui.onNodeWithText("Correct!").assertIsDisplayed()
    }

    @Test fun expiresAtDeadline() {
        practice("Speed duel")
        ui.onNodeWithText("Equal").assertIsDisplayed()
        ShadowSystemClock.advanceBy(Duration.ofSeconds(11))
        ui.mainClock.advanceTimeBy(200)
        ui.onNodeWithText("Time’s up").assertIsDisplayed()
    }

    @Test fun percentLessonAndCheck() {
        topic("Percentages")
        tap("Learn trick")
        tap("25%")
        tap("1/4")
        tap("80")
        ui.onNodeWithText(" = 20").assertIsDisplayed()
        tap("Start timed check")
        tap("3")
        tap("0")
        ui.onNodeWithText("Correct!").assertIsDisplayed()
    }

    @Test fun horizontalDuel() {
        topic("Speed Math")
        ui.onAllNodesWithText("Choose practice")[1].performScrollTo().performClick()
        ui.onNodeWithText("Speed duel").performScrollTo().performClick()
        ui.onNodeWithTag("duel").performTouchInput { swipeLeft() }
        ui.onNodeWithText("Review the answer").assertIsDisplayed()
        tap("Try again")
        ui.onNodeWithTag("duel").performTouchInput { swipeRight() }
        ui.onNodeWithText("Correct!").assertIsDisplayed()
    }

    private fun waitForText(text: String) {
        ui.waitUntil(10000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun warmUpRecordsAllTenSlotsAndAwardsCredit() {
        waitForText("Start warm-up")
        tap("Start warm-up")
        repeat(10) { i ->
            ui.onNodeWithText("Warm-up · ${i + 1} of 10").assertIsDisplayed()
            ShadowSystemClock.advanceBy(Duration.ofSeconds(6))
            if (i % 4 == 2) {
                tap("0")
                tap("Submit answer")
            } else {
                val text = ui.onNode(hasText("²", true) or hasText("³", true) or
                    hasText(" × ", true) or hasText("as a percent", true)).fetchSemanticsNode()
                    .config[androidx.compose.ui.semantics.SemanticsProperties.Text].single().text
                val numbers = Regex("[0-9]+").findAll(text).map { it.value.toInt() }.toList()
                val n = numbers.first()
                val answer = when {
                    '²' in text -> n*n
                    '³' in text -> n*n*n
                    '×' in text -> n*numbers.last()
                    else -> n*100/numbers.last()
                }
                answer.toString().forEach { ui.onNode(hasText(it.toString()) and hasClickAction()).performClick() }
            }
        }
        ui.onNodeWithText("Warm-up complete").assertIsDisplayed()
        ui.onNodeWithText("8 / 10 correct").assertIsDisplayed()
        ui.onAllNodesWithText("Missed")[0].performClick()
        tap("Traditional")
        ui.onNodeWithText("Estimated time · 45 s").assertIsDisplayed()
        tap("Done")
        ui.onNodeWithText("Back to dashboard").performScrollTo().performClick()
        waitForText("1-day streak")
        ui.onNodeWithText("Play again").assertIsDisplayed()
        tap("Progress")
        waitForText("80%")
        ui.onAllNodesWithText("10")[0].assertIsDisplayed()
    }

    @Test fun expiredDrillHasNoCredit() {
        topic("Start warm-up")
        ui.onNodeWithText("Warm-up · 1 of 10").assertIsDisplayed()
        ShadowSystemClock.advanceBy(Duration.ofSeconds(121))
        ui.mainClock.advanceTimeBy(200)
        ui.onNodeWithText("Time’s up").assertIsDisplayed()
        tap("Back to dashboard")
        tap("Progress")
        waitForText("1")
        ui.onNodeWithText("0-day streak").assertIsDisplayed()
    }

    @Test fun endlessPracticeRecordsTheFirstAndServesAnother() {
        topic("Speed Math")
        ui.onAllNodesWithText("Unlimited practice")[0].performClick()
        val prompt = ui.onNodeWithText("²", substring = true).fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsProperties.Text].single().text
        val n = prompt.dropLast(1).toInt()
        (n * n).toString().forEach { ui.onNode(hasText(it.toString()) and hasClickAction()).performClick() }
        tap("Next question")
        ui.onNodeWithText(prompt).assertDoesNotExist()
        ui.onNodeWithText("²", substring = true).assertIsDisplayed()
        ui.onNodeWithContentDescription("Back to topic").performClick()
        waitForText("100%")
    }
}

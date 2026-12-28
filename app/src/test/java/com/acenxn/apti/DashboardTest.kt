package com.acenxn.apti

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.acenxn.apti.data.local.entity.*
import com.acenxn.apti.domain.model.*
import kotlinx.coroutines.runBlocking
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
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun awaitText(text: String) {
        ui.waitUntil(10000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun warmUpAndPreview() {
        awaitText("How it works")
        ui.onNodeWithText("0-day streak").assertIsDisplayed()
        ui.onNodeWithText("How it works").performClick()
        ui.onNodeWithText("Explore Speed Math").performClick()
        ui.onNodeWithText("Squares").assertIsDisplayed()
        ui.onNodeWithText("Square 35 in two moves").assertIsDisplayed()
        ui.onAllNodesWithText("Choose practice")[0].performClick()
        ui.onNodeWithText("Keypad sprint").assertIsDisplayed()
        ui.onNodeWithContentDescription("Back to home").performClick()
        ui.onNodeWithText("Speed stats").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w320dp-h640dp-night-mdpi")
    fun compactDarkSyllabus() {
        awaitText("How it works")
        ui.onNodeWithText("Practice to see your accuracy and speed.").assertIsDisplayed()
        ui.onNode(hasScrollAction()).performScrollToNode(hasText("Profit & Loss"))
        ui.onNodeWithText("Profit & Loss").performClick()
        ui.onNodeWithText("Profit Margin").assertIsDisplayed()
        ui.onNodeWithText("Lessons and questions coming soon.").assertIsDisplayed()
    }

    @Test fun updatesWeightedStats() {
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
        ui.onNodeWithText("Percentages").performClick()
        ui.onNodeWithText("4.0 s").assertIsDisplayed()
        ui.onNodeWithText("0%").assertIsDisplayed()
    }
}

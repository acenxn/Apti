package com.acenxn.apti

import androidx.lifecycle.SavedStateHandle
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.practice.ChallengeModel
import com.acenxn.apti.ui.practice.Stage
import org.junit.Assert.*
import org.junit.Test

class ChallengeTest {
    private var now = 0L
    private val state = SavedStateHandle()
    private val answers = mutableListOf<Answer>()
    private val scores = mutableListOf<Int>()
    private fun model(exam: Boolean) = ChallengeModel(exam, state, { answers.add(it) }, { scores.add(it) }) { now }

    @Test fun generatedEquationsUseExactArithmetic() {
        val truth = mutableSetOf<Boolean>()
        val operations = mutableSetOf<String>()
        repeat(1000) { i ->
            val eq = Challenges.equation(42L, i)
            val (a, op, b) = eq.expression.split(" ")
            operations += op
            truth += eq.valid
            val value = when (op) {
                "+" -> a.toInt() + b.toInt()
                "−" -> a.toInt() - b.toInt()
                "×" -> a.toInt() * b.toInt()
                "÷" -> {
                    assertEquals(0, a.toInt() % b.toInt())
                    a.toInt() / b.toInt()
                }
                else -> b.toInt() * a.removeSuffix("%").toInt() / 100
            }
            assertEquals(value, eq.value)
            assertEquals(value == eq.shown, eq.valid)
        }
        assertEquals(5, operations.size)
        assertEquals(setOf(false, true), truth)
    }

    @Test fun dashRejectsEarlyDuplicateStaleAndLateTaps() {
        val game = model(false)
        game.start()
        game.answer(0, true)
        assertEquals(0, game.run.value.score)
        now = 3000
        game.tick()
        repeat(7) { i ->
            game.answer(i, true)
            game.answer(i, true)
            assertEquals(Stage.FEEDBACK, game.run.value.stage)
            now += 650
            game.tick()
            game.answer(i, true)
        }
        assertEquals(110, game.run.value.score)
        game.answer(7, false)
        assertEquals(0, game.run.value.combo)
        assertEquals(7, game.run.value.bestCombo)
        now += 650
        game.tick()
        now = 63000
        game.answer(8, true)
        game.tick()
        assertEquals(listOf(110), scores)
        assertTrue(answers.isEmpty())
        game.start()
        assertEquals(0, game.run.value.score)
        assertTrue(game.run.value.misses.isEmpty())
    }

    @Test fun pausedGameRestoresTheNextQuestionAndKeepsRemainingTime() {
        val game = model(false)
        game.start()
        now = 3000
        game.tick()
        now += 5000
        game.answer(0, true)
        game.pause()
        now += 100_000
        val restored = model(false)
        assertEquals(game.run.value, restored.run.value)
        restored.resume()
        assertEquals(1, restored.run.value.position)
        now += 54_999
        restored.tick()
        assertEquals(1L, restored.run.value.left)
        now++
        restored.tick()
        assertEquals(listOf(10), scores)
    }

    @Test fun placementCountsEveryTopicOnceAndRestoresReview() {
        val game = model(true)
        game.start()
        assertEquals(6, game.paper.size)
        assertEquals(6, game.paper.map { it.question.topicId }.toSet().size)
        now = 3000
        game.tick()
        game.pause()
        now += 7100
        game.answer(0, true)
        game.answer(0, false)
        now += 60_000
        game.answer(1, true)
        val restored = model(true)
        assertEquals(game.paper, restored.paper)
        now += 61_000
        restored.tick()
        for (i in 3..5) restored.answer(i, false)
        val end = restored.run.value
        assertEquals(Stage.RESULT, end.stage)
        assertEquals(1, end.correct)
        assertEquals(listOf(1,2,3,4,5), end.misses)
        assertEquals(6, answers.size)
        assertEquals(listOf(Outcome.CORRECT, Outcome.TIMEOUT, Outcome.TIMEOUT, Outcome.INCORRECT),
            answers.take(4).map { it.outcome })
        assertEquals(answers.map { it.elapsedMs }, end.durations)
        assertEquals(listOf(7100L, 60_000L, 60_000L), end.durations.take(3))
        assertEquals(end, model(true).run.value)
        assertTrue(scores.isEmpty())
    }
}

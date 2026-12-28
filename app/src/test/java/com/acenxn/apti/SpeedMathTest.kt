package com.acenxn.apti

import androidx.lifecycle.SavedStateHandle
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.practice.WarmUpViewModel
import org.junit.Assert.*
import org.junit.Test

class SpeedMathTest {
    @Test fun mixedDrillsHaveUniqueQuestionsAndExactSolutions() {
        repeat(250) { seed ->
            val questions = SpeedMath.warmUp(seed.toLong())
            assertEquals(10, questions.distinctBy { it.id }.size)
            assertEquals(SpeedMath.skills.toSet(), questions.map { it.subtopicId }.toSet())
            questions.forEach { q ->
                val nums = Regex("[0-9]+").findAll(q.prompt).map { it.value.toInt() }.toList()
                val n = nums.first()
                val expected = when (q.subtopicId) {
                    "squares" -> n*n
                    "cubes" -> n*n*n
                    "fast-multiplication" -> n*nums.last()
                    else -> {
                        assertEquals(0, n*100 % nums.last())
                        n*100/nums.last()
                    }
                }
                val keypad = q.payload as KeypadQuestion
                assertEquals(listOf(expected.toString()), keypad.acceptedAnswers)
                assertEquals(2, q.solution.shortcut.steps.size)
                assertTrue(q.solution.traditional.steps.last().contains(expected.toString()))
            }
        }
    }

    @Test fun restoredSessionIgnoresDoubleTapAndKeepsDeadline() {
        val handle = SavedStateHandle()
        val snapshots = mutableListOf<SessionResult>()
        var time = 100L
        val first = WarmUpViewModel(handle, snapshots::add) { time }
        time += 4500
        first.answer(0, true)
        first.answer(0, false)
        assertEquals(1, snapshots.size)
        val restored = WarmUpViewModel(handle, snapshots::add) { time }
        assertEquals(first.questions, restored.questions)
        time += 120000
        restored.answer(1, true)
        val final = snapshots.last()
        assertEquals(SessionStatus.EXPIRED, final.status)
        assertEquals(Outcome.TIMEOUT, final.answers.last().outcome)
        assertEquals(120000L, final.answers.sumOf { it.elapsedMs })
        restored.leave()
        assertEquals(2, snapshots.size)
    }

    @Test fun earlyExitKeepsOnlyAnsweredQuestions() {
        val snapshots = mutableListOf<SessionResult>()
        var time = 2000L
        val drill = WarmUpViewModel(SavedStateHandle(), snapshots::add) { time }
        time += 1300
        drill.answer(0, false)
        time += 500
        drill.leave()
        drill.answer(1, true)
        assertEquals(SessionStatus.ABANDONED, snapshots.last().status)
        assertEquals(1300L, snapshots.last().answers.single().elapsedMs)
    }
}

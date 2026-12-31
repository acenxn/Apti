package com.acenxn.apti

import com.acenxn.apti.domain.model.*
import com.acenxn.apti.domain.model.Aptitude.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class AptitudeTest {
    @Test fun everyPatternHasUniqueSolvableStories() {
        val ids = mutableSetOf<String>()
        val prompts = mutableSetOf<String>()
        for (subject in Subject.entries) {
            assertEquals(5, subject.patterns.size)
            for (pattern in subject.patterns) repeat(pattern.count) { index ->
                val problem = pattern.problem(index)
                val q = problem.question
                val story = q.prompt
                assertTrue(q.id, ids.add(q.id))
                assertTrue(story, prompts.add(story))
                assertEquals(subject.topicId, q.topicId)
                assertEquals(subject.skill, q.subtopicId)
                assertEquals(60, q.timeLimitSeconds)
                assertEquals(2, q.solution.shortcut.steps.size)
                assertEquals(problem, pattern.problem(index))
                assertTrue(problem.bars.a > 0 && problem.bars.b > 0)
                val expected = solve(pattern, story)
                assertEquals(story, expected, problem.answer.toDouble(), 0.00001)
                for (choice in listOf(problem.base, problem.setup)) {
                    assertEquals(story, 3, choice.options.distinct().size)
                    assertTrue(choice.correctIndex in choice.options.indices)
                }
                problem.setup.options.forEachIndexed { i, expression ->
                    assertEquals("$story · $expression", i == problem.setup.correctIndex,
                        abs(evaluate(expression) - expected) < 0.00001)
                }
            }
        }
        assertEquals(800, ids.size)
    }

    private fun solve(pattern: Aptitude, story: String): Double {
        val values = Regex("[0-9]+").findAll(story).map { it.value.toDouble() }.toList()
        val (a,b) = values
        val c = values.getOrNull(2) ?: 0.0
        return when (pattern) {
            GAIN -> (b-a)*100/a
            LOSS -> (a-b)*100/a
            MARGIN -> (b-a)*100/b
            SELL -> a + a*b/100
            COST -> a/(1-b/100)
            SPLIT -> c*b/(a+b)
            GAP -> c*b/(b-a)
            SCALE -> c*b/a
            UNIT -> b*c/a
            INVERSE, CREW -> a*b/c
            CENTER -> values.average()
            MISSING -> a*b-values.last()
            JOIN -> (a*b+c)/(a+1)
            SWAP -> c + a*(values.last()-b)
            WEIGHTED -> (a*b+c*values.last())/(a+c)
            TEAM -> 1/(1/a+1/b)
            LEFT -> (a-b)/2
            SOLO -> 1/(1/a-1/b)
            DRAIN -> 1/(1/a-1/b)
            DISTANCE -> a*b
            SPEED, TIME -> a/b
            MEET -> a/(b+c)
            TRAIN -> (a+b)*3.6/c
        }
    }

    private fun evaluate(expression: String): Double {
        val simple = Regex("[(]([^()]+)[)]").replace(expression) { evaluate(it.groupValues[1]).toString() }
        val tokens = simple.split(" ")
        var total = 0.0
        var value = tokens.first().toDouble()
        for (i in 1 until tokens.size step 2) {
            val right = tokens[i+1].toDouble()
            when (tokens[i]) {
                "×" -> value *= right
                "÷" -> value /= right
                "+", "−" -> {
                    total += value
                    value = if (tokens[i] == "+") right else -right
                }
                else -> error(expression)
            }
        }
        return total+value
    }
}

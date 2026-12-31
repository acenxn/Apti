package com.acenxn.apti

import com.acenxn.apti.domain.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class PercentageTest {
    @Test fun everyStoryHasOneCorrectCalculation() {
        val ids = mutableSetOf<String>()
        val prompts = mutableSetOf<String>()
        for (pattern in PercentPattern.entries) repeat(PercentPattern.COUNT) { index ->
            val example = pattern.problem(index)
            val q = example.question
            assertEquals(example, pattern.problem(index))
            assertTrue(ids.add(q.id))
            assertTrue(prompts.add(q.prompt))
            assertEquals("percent", q.topicId)
            assertEquals(60, q.timeLimitSeconds)
            assertEquals(2, q.solution.shortcut.steps.size)
            val numbers = Regex("[0-9]+").findAll(q.prompt).map { it.value.toDouble() }.toList()
            val (a, b) = numbers
            val expected = when (pattern) {
                PercentPattern.PART -> a*b/100
                PercentPattern.RATE -> minOf(a,b)/maxOf(a,b)*100
                PercentPattern.WHOLE -> a*100/b
                PercentPattern.RISE -> a + a*b/100
                PercentPattern.SALE -> a - a*b/100
                PercentPattern.CHANGE -> abs(a-b)*100/a
                PercentPattern.ORIGINAL -> b/(1+a/100)
                PercentPattern.MARKED -> b/(1-a/100)
                PercentPattern.COMPARE -> (b-a)*100/b
                PercentPattern.SUCCESSIVE -> numbers.last()*(1+a/100)*(1-b/100)
            }
            assertEquals(q.prompt, expected, example.answer.toDouble(), 0.00001)
            for (choice in listOf(example.base, example.setup)) {
                assertEquals(3, choice.options.distinct().size)
                assertTrue(choice.correctIndex in choice.options.indices)
            }
            example.setup.options.forEachIndexed { i, expression ->
                val correct = abs(evaluate(expression) - expected) < 0.00001
                assertEquals("${q.prompt} · $expression", i == example.setup.correctIndex, correct)
            }
        }
    }

    // Setups use left-to-right products and quotients, with differences grouped first.
    private fun evaluate(expression: String): Double {
        val tokens = expression.replace("(", "").replace(")", "").split(" ")
        var value = tokens.first().toDouble()
        for (i in 1 until tokens.size step 2) {
            val right = tokens[i+1].toDouble()
            value = when (tokens[i]) {
                "×" -> value * right
                "÷" -> value / right
                "+" -> value + right
                "−" -> value - right
                else -> error(expression)
            }
        }
        return value
    }
}

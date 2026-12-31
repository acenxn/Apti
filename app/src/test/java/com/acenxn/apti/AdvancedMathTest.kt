package com.acenxn.apti

import com.acenxn.apti.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class AdvancedMathTest {
    @Test fun allPromptsAreSolvableWithTheProvidedKeypad() {
        val ids = mutableSetOf<String>()
        assertEquals(SpeedMath.skills, SpeedCourse.entries.map { it.skill })
        for (lesson in SpeedLesson.entries) {
            val prompts = mutableSetOf<String>()
            repeat(lesson.variants) { index ->
                val example = lesson.example(index)
                val q = example.question
                val p = q.prompt
                assertTrue(ids.add(q.id))
                assertTrue(prompts.add(p))
                val expected = when {
                    p.endsWith("²") -> p.dropLast(1).toDouble().let { it * it }
                    p.endsWith("³") -> p.dropLast(1).toDouble().let { it * it * it }
                    " × " in p -> p.substringBefore(" × ").toDouble() * p.substringAfter(" × ").toDouble()
                    "/" in p -> 100 * p.substringBefore("/").toDouble() / p.substringAfter("/").substringBefore(" ").toDouble()
                    else -> p.substringBefore("%").toDouble() * p.substringAfter("of ").toDouble() / 100
                }
                assertEquals(p, expected, example.answer.toDouble(), 0.0)
                val keypad = q.payload as KeypadQuestion
                assertEquals('.' in example.answer, keypad.allowDecimal)
                assertTrue(example.answer.length <= keypad.maxDigits)
                assertEquals(3, example.choice.options.distinct().size)
                assertTrue(example.choice.correctIndex in example.choice.options.indices)
                assertEquals(60, q.timeLimitSeconds)
                assertEquals(2, q.solution.shortcut.steps.size)
                assertTrue(q.solution.traditional.steps.isNotEmpty())
            }
        }
    }

    @Test fun checksUseFreshProblemsAndSurviveRestoration() {
        SpeedLesson.entries.forEach { lesson ->
            val training = setOf(lesson.example(0).question.id, lesson.example(1).question.id)
            val ids = (0L..99L).map { seed ->
                val check = lesson.check(seed)
                assertEquals(check, lesson.check(seed))
                check.question.id
            }
            assertTrue(ids.none { it in training })
            assertTrue(ids.distinct().size > 1)
        }
    }
}

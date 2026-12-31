package com.acenxn.apti

import com.acenxn.apti.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class MentalMathTest {
    @Test fun lessonsHaveStableDistinctExamplesAndIds() {
        assertEquals(16, Technique.entries.map { it.id }.distinct().size)
        Operation.entries.forEach { op ->
            assertEquals(listOf(1, 2, 3, 4), op.lessons.map { it.level })
            op.lessons.forEach { assertEquals(it.examples(), it.examples()) }
        }
    }

    @Test fun shortcutsAgreeWithDirectArithmetic() {
        Technique.entries.forEach { lesson ->
            repeat(500) { seed ->
                val problems = lesson.examples(seed.toLong())
                assertEquals(4, problems.distinctBy { it.problem }.size)
                for (example in problems) {
                    val (question, first, second) = example
                    assertEquals(lesson.operation, question.op)
                    assertEquals(first.value, second.a)
                    assertTrue(lesson.explain(example).isNotBlank())
                    for (step in listOf(question, first, second)) {
                        assertTrue(step.value > 0)
                        when (step.op) {
                            Operation.ADD -> assertEquals(step.a, step.value - step.b)
                            Operation.SUB -> assertEquals(step.a, step.value + step.b)
                            Operation.MUL -> assertEquals(step.a * step.b, step.value)
                            Operation.DIV -> assertEquals(step.a, step.value * step.b)
                        }
                    }
                    assertEquals(question.value, second.value)
                }
            }
        }
    }
}

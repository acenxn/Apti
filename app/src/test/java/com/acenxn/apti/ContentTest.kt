package com.acenxn.apti

import com.acenxn.apti.data.content.ContentLoader
import com.acenxn.apti.domain.model.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class ContentTest {
    private val json = File("src/main/assets/content/sample_bank.json").readText()

    @Test fun coversBothTopicsAndEveryEngine() {
        val bank = ContentLoader.parse(json)
        assertEquals(7, bank.topics.size)
        assertEquals(10, bank.questions.size)
        for (topic in listOf("speed", "percent")) {
            val practice = bank.practice.filter { it.topicId == topic }
            assertEquals(Engine.entries.toSet(), practice.map { it.engine }.toSet())
            val trick = bank.tricks.single { it.topicId == topic }
            assertTrue(bank.questions.single { it.id == trick.timedCheckQuestionId }.timeLimitSeconds > 0)
        }
        val steps = bank.tricks.first().steps
        assertEquals(12L, (steps[2] as TrickStep.Multiply).answer)
        assertEquals("1225", (steps[3] as TrickStep.Combine).result)
    }

    private fun rejects(original: String, replacement: String) {
        val invalid = json.replaceFirst(original, replacement)
        assertNotEquals(json, invalid)
        val failure = assertThrows(IllegalArgumentException::class.java) { ContentLoader.parse(invalid) }
        assertFalse(failure.message.isNullOrBlank())
    }

    @Test fun rejectsInvalidReferencesAndVersions() {
        rejects("speed-check", "missing")
        rejects("speed-digits", "speed-check")
        rejects("\"schemaVersion\": 1", "\"schemaVersion\": 2")
    }

    @Test fun rejectsInvalidPayloads() {
        rejects("keypad", "unknown")
        rejects("\"2025\"", "\"2e3\"")
        rejects("\"correctIndex\": 1", "\"correctIndex\": 9")
        rejects("\"solution\"", "\"omitted\"")
        rejects("\"RIGHT\"", "\"UP\"")
        rejects("\"timeLimitSeconds\": 30", "\"timeLimitSeconds\": 0")
    }
}

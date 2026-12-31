package com.acenxn.apti

import com.acenxn.apti.domain.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class VisualMathTest {
    @Test fun coversEveryTopicWithPlayableDistinctRounds() {
        assertEquals(35, VisualTopic.entries.size)
        assertEquals(VisualTopic.entries.toSet(), VisualLibrary.aptitude.map { it.topic }.toSet())
        assertEquals(Technique.entries.toSet(), VisualLibrary.speed.map { it.technique }.toSet())
        assertEquals(58, VisualLibrary.all.map { it.id }.toSet().size)
        for (lesson in VisualLibrary.all) {
            val demo = lesson.round(0)
            assertNotEquals(lesson.id, demo, lesson.round(1))
            repeat(10) { i ->
                val round = lesson.round(i)
                listOf(round.first, round.last).forEach { move ->
                    val values = move.options(lesson.id.hashCode()+i)
                    assertTrue(move.value in values)
                    assertEquals(3, values.map(move::display).distinct().size)
                    assertTrue(move.value > 0)
                }
            }
        }
    }

    @Test fun arithmeticGamesMatchTheOriginalExpression() {
        VisualLibrary.speed.forEach { lesson ->
            repeat(20) { i ->
                val puzzle = lesson.round(i)
                val (a,op,b) = puzzle.question.split(" ")
                assertEquals(lesson.technique!!.operation.sign,op)
                assertEquals(lesson.technique.operation.calculate(a.toInt(),b.toInt()), puzzle.last.value)
            }
        }
    }

    @Test fun aptitudeAnswersFollowTheModel() {
        for (lesson in VisualLibrary.aptitude) repeat(5) { index ->
            val n = index + 2
            val alt = lesson.alternate
            val round = lesson.round(index)
            val expected = when (lesson.topic!!) {
                VisualTopic.NUMBERS -> (740+n)%9
                VisualTopic.NUMBER_PROBLEMS -> (20*n+16)/2
                VisualTopic.FACTORS -> if(alt) 6*n else n
                VisualTopic.DECIMALS -> 2*n
                VisualTopic.SIMPLIFY -> (n+5)*11
                VisualTopic.ROOTS -> n+1
                VisualTopic.INDICES -> if(alt) 4*(1 shl n) else n
                VisualTopic.LOG -> n
                VisualTopic.PERCENT -> 20*n
                VisualTopic.RATIO -> 2*n
                VisualTopic.MEAN -> (9*n+10*n+11*n)/3
                VisualTopic.AGES -> n+4+n+1
                VisualTopic.MIX -> n
                VisualTopic.CHAIN -> 8*n
                VisualTopic.TRAIN -> 30*n/10
                VisualTopic.SPEED -> 50*n
                VisualTopic.WORK -> 3*n*6*n/(9*n)
                VisualTopic.PIPE -> n
                VisualTopic.BOATS -> n+1
                VisualTopic.RACE -> 10*n
                VisualTopic.INTEREST -> 20*n
                VisualTopic.COMPOUND -> 21*n
                VisualTopic.PROFIT -> if(alt) 40*n else 60*n
                VisualTopic.PARTNER -> 20*n
                VisualTopic.SHARES -> 10*n
                VisualTopic.DISCOUNT -> 10*n
                VisualTopic.BANK -> 20*n
                VisualTopic.AREA -> n*n
                VisualTopic.VOLUME -> if(alt) 6*n*n else n*n*n
                VisualTopic.HEIGHT -> 10*n+2
                VisualTopic.WEEK -> n+1
                VisualTopic.CLOCK -> abs(30*n-165)
                VisualTopic.PAIRS -> n*(n+1)/(if(alt) 2 else 1)
                VisualTopic.CHANCE -> {
                    val balls = round.picture as Picture.Chance
                    val fraction = round.last.display(round.last.value).split("/")
                    assertEquals(balls.hits*fraction[1].toInt(),balls.total*fraction[0].toInt())
                    round.last.value
                }
                VisualTopic.SERIES -> if(alt) 5*n+3 else 3*n+4
            }
            assertEquals(lesson.id, expected, round.last.value)
        }
    }
}

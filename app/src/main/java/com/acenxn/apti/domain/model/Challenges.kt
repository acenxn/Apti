package com.acenxn.apti.domain.model

import kotlin.random.Random

data class Equation(val expression: String, val value: Int, val shown: Int) {
    val valid get() = shown == value
    val text get() = "$expression = $shown"
}

data class PlacementItem(val pattern: WordPattern, val question: Question)

object Challenges {
    fun equation(seed: Long, position: Int): Equation {
        val random = Random(seed + position)
        val a = random.nextInt(12, 45 + minOf(45, position * 3))
        val b = random.nextInt(3, 13)
        val (expression, value) = when (random.nextInt(if (position < 4) 3 else 5)) {
            0 -> "$a + $b" to a + b
            1 -> "$a − $b" to a - b
            2 -> "${a%9 + 3} × $b" to (a%9 + 3)*b
            3 -> "${a*b} ÷ $b" to a
            else -> "25% of ${4*a}" to a
        }
        val delta = if (random.nextBoolean()) 0 else listOf(-1, 1, 2, 5, 10).random(random)
        return Equation(expression, value, value + delta)
    }

    fun placement(seed: Long): List<PlacementItem> {
        val random = Random(seed)
        val groups = Subject.entries.map { it.patterns } + listOf(PercentPattern.entries)
        return groups.shuffled(random).map {
            val pattern = it.random(random)
            PlacementItem(pattern, pattern.problem(random.nextInt(2, pattern.count)).question)
        }
    }
}

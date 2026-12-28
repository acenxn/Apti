package com.acenxn.apti.domain.model

import kotlin.random.Random

object SpeedMath {
    val skills = listOf("squares", "cubes", "fast-multiplication", "fraction-to-percent")

    fun warmUp(seed: Long): List<Question> {
        val random = Random(seed)
        val used = mutableSetOf<String>()
        return (skills + skills + skills.shuffled(random).take(2)).shuffled(random).map { skill ->
            val question = generateSequence { generate(skill, random) }.first { used.add(it.id) }
            question
        }
    }

    fun generate(skill: String, random: Random = Random.Default): Question {
        fun problem(prompt: String, answer: Int, first: String, second: String,
                    vararg traditional: String) = Question(
            "generated/$skill/$prompt", "speed", skill, Difficulty.EASY, 30, prompt,
            KeypadQuestion(listOf(answer.toString()), 6, false, false),
            Solution(Method(8, listOf(first, second)), Method(45, traditional.toList()))
        )
        return when (skill) {
            "squares" -> {
                val n = random.nextInt(11, 60)
                val base = n / 10 * 10
                val d = n - base
                problem("$n²", n*n,
                    "Shift $d from one factor to the other. $base × ${n+d} = ${base*(n+d)}.",
                    "Add the shift squared. ${base*(n+d)} + ${d*d} = ${n*n}.",
                    "$n × ($base + $d) = $n × $base + $n × $d.",
                    "${n*base} + ${n*d} = ${n*n}.")
            }
            "cubes" -> {
                val n = random.nextInt(3, 16)
                val square = n*n
                val delta = n-10
                val sign = if (delta < 0) "−" else "+"
                problem("$n³", square*n,
                    "Square $n to get $square. Multiply by 10 to get ${square*10}.",
                    "Adjust for $n instead of 10. ${square*10} $sign ${kotlin.math.abs(delta)*square} = ${square*n}.",
                    "$n × $n = $square.", "$square × $n = ${square*n}.")
            }
            "fast-multiplication" -> {
                val a = random.nextInt(12, 91)
                val b = listOf(9, 19, 29, 39, 49).random(random)
                problem("$a × $b", a*b,
                    "Round $b up to ${b+1}. $a × ${b+1} = ${a*(b+1)}.",
                    "Subtract one group of $a. ${a*(b+1)} − $a = ${a*b}.",
                    "$a × $b = $a × ${b-9} + $a × 9.", "${a*(b-9)} + ${a*9} = ${a*b}.")
            }
            "fraction-to-percent" -> {
                val d = listOf(4, 5, 10, 20, 25, 50).random(random)
                val n = random.nextInt(1, d)
                val percent = n * 100 / d
                problem("$n/$d as a percent", percent,
                    "Scale the denominator to 100. $d × ${100/d} = 100.",
                    "Scale the numerator too. $n × ${100/d} = $percent, so the answer is $percent%.",
                    "Divide $n by $d to get ${n.toDouble()/d}.", "Multiply by 100 to get $percent%.")
            }
            else -> error("Unknown speed math skill: $skill")
        }
    }
}

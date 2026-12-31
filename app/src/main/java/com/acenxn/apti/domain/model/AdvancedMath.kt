package com.acenxn.apti.domain.model

import kotlin.random.Random

enum class SpeedCourse(val title: String, val symbol: String, val skill: String) {
    SQUARES("Squares", "x²", "squares"),
    CUBES("Cubes", "x³", "cubes"),
    PRODUCTS("Fast multiplication", "×", "fast-multiplication"),
    PERCENT("Fractions and percentages", "%", "fraction-to-percent");

    val lessons get() = SpeedLesson.entries.filter { it.course == this }
}

data class SpeedExample(val question: Question, val instruction: String, val choice: Choice) {
    val answer get() = (question.payload as KeypadQuestion).acceptedAnswers.single()
}

enum class SpeedLesson(val course: SpeedCourse, val title: String, val cue: String, val variants: Int) : CheckedLesson {
    FIVE(SpeedCourse.SQUARES, "Last digit 5",
        "Keep 25 for the last two digits. Multiply the remaining part by the next whole number.", 9),
    SHIFT(SpeedCourse.SQUARES, "Balance around a ten",
        "Move a few units from one factor to the other to reach a round ten. This loses the shift squared, so add it back.", 24),
    HUNDRED(SpeedCourse.SQUARES, "Just below 100",
        "Find the gap to 100. Subtract it once more, multiply by 100, then add the gap squared.", 9),
    DOUBLE(SpeedCourse.CUBES, "Cube an even number",
        "If you know the cube of half the number, double all three factors. The cube grows by 2 × 2 × 2 = 8.", 8),
    TEN(SpeedCourse.CUBES, "Cube a multiple of ten",
        "Each factor ends in zero. Cube the part before the zero, then put back three zeros.", 8),
    NEAR(SpeedCourse.CUBES, "Cube near 10",
        "A cube is a square times the same number. Take ten copies of the square, then adjust the number of copies.", 6),
    ROUND(SpeedCourse.PRODUCTS, "One less than a ten",
        "When one factor ends in 9, round it up. Subtract one copy of the other factor.", 80),
    BALANCE(SpeedCourse.PRODUCTS, "Halve and double",
        "An even number paired with 15, 35 or 45 is a clue. Halve the even number and double its partner to keep the product unchanged.", 90),
    MIRROR(SpeedCourse.PRODUCTS, "Equal gaps",
        "When two numbers sit equally far from a round ten, square the middle and subtract the gap squared.", 40),
    SCALE(SpeedCourse.PERCENT, "Make the denominator 100",
        "Percent means out of 100. If the denominator divides 100, multiply both parts of the fraction by the same factor.", 24),
    EIGHTHS(SpeedCourse.PERCENT, "Eighths in your head",
        "One quarter is 25%, so half a quarter is 12.5%. Count the pairs of eighths and add 12.5% for a leftover eighth.", 7),
    OF(SpeedCourse.PERCENT, "Find a percent of a number",
        "The word ‘of’ points to the starting amount. Change a familiar percentage to a fraction, divide into equal parts, then count the parts you need.", 64);

    override val completionStep get() = COMPLETE
    override val id get() = "advanced-${name.lowercase()}"

    companion object {
        const val COMPLETE = 3
    }

    // Keep the demonstration and guided exercise stable. Reserve all other values for checks.
    fun check(seed: Long): SpeedExample = example(Random(seed).nextInt(2, variants))

    fun example(index: Int): SpeedExample {
        require(index in 0 until variants)
        fun build(prompt: String, answer: String, ask: String, intermediate: Int,
                  first: String, second: String, traditional: List<String>): SpeedExample {
            val options = listOf(intermediate, intermediate + 1, if (intermediate > 1) intermediate - 1 else 3)
                .shuffled(Random(index + ordinal)).map { it.toString() }
            val q = Question("$id/$index", "speed", course.skill, Difficulty.MEDIUM, 60, prompt,
                KeypadQuestion(listOf(answer), 7, '.' in answer, false),
                Solution(Method(8, listOf(first, second)), Method(45, traditional)))
            return SpeedExample(q, ask, Choice(options, options.indexOf(intermediate.toString())))
        }
        fun square(n: Int, ask: String, value: Int, first: String, second: String): SpeedExample {
            val tens = n / 10 * 10
            val ones = n % 10
            return build("$n²", (n*n).toString(), ask, value, first, second, listOf(
                "$n × ($tens + $ones) = ${n*tens} + ${n*ones}.", "Add to get ${n*n}."))
        }
        fun cube(n: Int, ask: String, value: Int, first: String, second: String) =
            build("$n³", (n*n*n).toString(), ask, value, first, second,
                listOf("$n × $n = ${n*n}.", "${n*n} × $n = ${n*n*n}."))
        fun product(a: Int, b: Int, ask: String, value: Int, first: String, second: String) =
            build("$a × $b", (a*b).toString(), ask, value, first, second,
                listOf("Split $b into ${b-b%10} and ${b%10}.",
                    "$a × ${b-b%10} + $a × ${b%10} = ${a*(b-b%10)} + ${a*(b%10)} = ${a*b}."))
        return when (this) {
            FIVE -> {
                val a = index + 1
                val n = a*10 + 5
                square(n, "Which number goes before 25?", a*(a+1),
                    "Drop the 5. Multiply $a × ${a+1} = ${a*(a+1)}.",
                    "Write 25 after ${a*(a+1)} to get ${n*n}.")
            }
            SHIFT, HUNDRED -> {
                val d = if (this == SHIFT) index % 3 + 1 else index + 1
                val base = if (this == SHIFT) (index/3 + 2)*10 else 100
                val n = if (this == SHIFT) base + d else base - d
                val other = 2*n - base
                square(n, "Move $d to turn one $n into $base. What does the other factor become?", other,
                    "Balance the two factors. $base × $other = ${base*other}.",
                    "Restore the lost $d². ${base*other} + ${d*d} = ${n*n}.")
            }
            DOUBLE, TEN -> {
                val a = index + 2
                val scale = if (this == DOUBLE) 2 else 10
                val n = a*scale
                val factor = scale*scale*scale
                cube(n, "What is $a³ before scaling?", a*a*a,
                    "$n = $a × $scale. Start with $a³ = ${a*a*a}.",
                    "Multiply by $scale³ = $factor. ${a*a*a} × $factor = ${n*n*n}.")
            }
            NEAR -> {
                val n = listOf(9, 11, 8, 12, 7, 13)[index]
                val s = n*n
                val delta = kotlin.math.abs(n-10)
                cube(n, "How much is one copy of $n²?", s,
                    "$n² = $s. Ten copies give ${s*10}.",
                    "Adjust by $delta × $s. ${s*10} ${if (n < 10) "−" else "+"} ${delta*s} = ${n*s}.")
            }
            ROUND -> {
                val a = 12 + index
                val b = 19 + index%5*10
                product(a, b, "What is $a × ${b+1}?", a*(b+1),
                    "Use ${b+1} groups of $a to get ${a*(b+1)}.",
                    "Remove one group. ${a*(b+1)} − $a = ${a*b}.")
            }
            BALANCE -> {
                val a = 22 + index/3*2
                val b = listOf(15,35,45)[index%3]
                product(a, b, "If you halve $a, what must $b become?", b*2,
                    "Halve $a to ${a/2} and double $b to ${b*2}.",
                    "Multiply ${a/2} × ${b*2} = ${a*b}.")
            }
            MIRROR -> {
                val mid = 20 + index/5*10
                val d = index%5 + 1
                product(mid-d, mid+d, "Which number is halfway between the factors?", mid,
                    "Both are $d from $mid. Square $mid to get ${mid*mid}.",
                    "Subtract $d². ${mid*mid} − ${d*d} = ${mid*mid-d*d}.")
            }
            SCALE, EIGHTHS -> {
                val d = if (this == SCALE) listOf(10,20,25,50)[index%4] else 8
                val n = if (this == SCALE) index/4 + 3 else listOf(3,5,1,2,4,6,7)[index]
                val value = (n*100.0/d).toString().removeSuffix(".0")
                val scale = this == SCALE
                val pairs = n/2
                build("$n/$d as a percent", value,
                    if (scale) "Multiply $d by what to reach 100?" else "How many whole pairs of eighths are there?",
                    if (scale) 100/d else pairs,
                    if (scale) "$d × ${100/d} = 100. Use that factor above the line too."
                    else if (pairs == 1) "One pair makes a quarter, or 25%."
                    else "Count the pairs. $pairs × 25% = ${pairs*25}%.",
                    if (scale) "$n × ${100/d} = $value, so the answer is $value%."
                    else if (n%2 == 1) "One eighth remains. ${pairs*25}% + 12.5% = $value%."
                    else "No eighths remain. The answer is $value%.",
                    listOf("$n ÷ $d = ${n.toDouble()/d}.", "Multiply by 100 to get $value%."))
            }
            OF -> {
                val (n,d) = listOf(1 to 4, 1 to 8, 3 to 4, 1 to 5, 2 to 5, 3 to 5, 3 to 8, 5 to 8)[index%8]
                val part = 12 + index/8*7 + index%8
                val amount = part*d
                val percent = (100.0*n/d).toString().removeSuffix(".0")
                build("$percent% of $amount", (part*n).toString(),
                    "$percent% means $n/$d. How much is one of the $d parts?", part,
                    "$percent% = $n/$d. Divide $amount by $d to get $part.",
                    "Take ${if (n == 1) "one part" else "$n parts"}. $n × $part = ${n*part}.",
                    listOf("Multiply $amount by $percent to get ${part*n*100}.",
                        "Divide ${part*n*100} by 100 to get ${part*n}."))
            }
        }
    }
}

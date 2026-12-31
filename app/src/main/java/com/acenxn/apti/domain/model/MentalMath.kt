package com.acenxn.apti.domain.model

import kotlin.random.Random

enum class Operation(val title: String, val sign: String) {
    ADD("Addition", "+"), SUB("Subtraction", "−"), MUL("Multiplication", "×"), DIV("Division", "÷");

    fun calculate(a: Int, b: Int): Int = when (this) {
        ADD -> a + b
        SUB -> a - b
        MUL -> a * b
        DIV -> {
            require(b > 0 && a % b == 0)
            a / b
        }
    }

    val lessons get() = Technique.entries.filter { it.operation == this }
}

data class Calculation(val a: Int, val op: Operation, val b: Int) {
    val expression = "$a ${op.sign} $b"
    val value = op.calculate(a, b)
    val equation = "$expression = $value"
}

data class WorkedProblem(val problem: Calculation, val first: Calculation, val second: Calculation) {
    init {
        require(first.value == second.a && second.value == problem.value)
    }
}

enum class Technique(val operation: Operation, val title: String, val rule: String, val guide: String) {
    TEN(Operation.ADD, "Bridge to ten", "Fill the gap to 10 with part of the other number. Add what remains.",
        "How much is left of the second number after making 10?"),
    TENS(Operation.ADD, "Add tens first", "Split the second number into tens and ones. Add the tens first.",
        "Add just the tens. Where do you land?"),
    ROUND_UP(Operation.ADD, "Add a little extra", "For a number just below a multiple of ten, round it up. Take back the extra.",
        "What do you get if you round the second number up to the next ten and add?"),
    HUNDRED(Operation.ADD, "Bridge to a hundred", "Move enough from the second number to make the next hundred. Add the rest.",
        "Move just enough to reach the next hundred. What is the new first number?"),

    GAP(Operation.SUB, "Count up instead", "When the numbers are close, count up from the smaller number to the next ten, then to the larger number.",
        "How far is the smaller number from the next ten?"),
    TAKE_TENS(Operation.SUB, "Take away tens", "Break the amount you subtract into tens and ones. Take away the tens, then the ones.",
        "Subtract only the tens. What remains?"),
    GIVE_BACK(Operation.SUB, "Give back the extra", "Round the amount you subtract up to a ten. Add back what you took away in excess.",
        "Subtract the rounded amount first. What remains?"),
    COMPLEMENT(Operation.SUB, "Subtract from 1000", "Subtract the hundreds first. Then subtract the last two digits together.",
        "Take only the hundreds away from 1000. What remains?"),

    FOUR(Operation.MUL, "Double twice", "Four groups are two pairs of groups. Double the number, then double again.",
        "What is twice the first number?"),
    FIVE(Operation.MUL, "Multiply by 5", "Five is half of ten. Multiply by 10, then halve.",
        "Multiply the first number by 10. What do you get?"),
    ELEVEN(Operation.MUL, "Multiply by 11", "Think of eleven copies as ten copies plus one more.",
        "How much are ten copies?"),
    QUARTER(Operation.MUL, "Multiply by 25", "25 is a quarter of 100. Divide by 4, then multiply by 100.",
        "What is a quarter of the first number?"),

    HALVE(Operation.DIV, "Halve twice", "Dividing by 4 is dividing by 2 twice.",
        "What is half of the starting number?"),
    DOUBLE(Operation.DIV, "Divide by 5", "Double both numbers to turn division by 5 into division by 10.",
        "What is double the starting number?"),
    FACTORS(Operation.DIV, "Divide by 6", "Because 6 = 2 × 3, halve the number first, then divide by 3.",
        "What is half of the starting number?"),
    SCALE(Operation.DIV, "Divide by 25", "Multiply both numbers by 4. The divisor becomes 100, so the last step is easy.",
        "What do you get when you multiply the starting number by 4?");

    companion object { const val STAGES = 4 }

    val id get() = "foundation-${name.lowercase()}"
    val level get() = operation.lessons.indexOf(this) + 1

    // The four course examples are stable across restarts. Extra rounds use fresh seeds.
    fun examples(seed: Long = 0): List<WorkedProblem> {
        val random = Random(seed)
        val result = mutableListOf<WorkedProblem>()
        repeat(STAGES) { stage ->
            var candidate: WorkedProblem
            do {
                candidate = generate(random, stage == STAGES - 1)
            } while (result.any { it.problem == candidate.problem })
            result += candidate
        }
        return result
    }

    private fun generate(r: Random, challenge: Boolean): WorkedProblem {
        val high = if (challenge) 100 else 10
        val tens = r.nextInt(2, high) * 10
        val near = r.nextInt(1, 4)
        val ones = r.nextInt(1, 10)
        val n = if (challenge) r.nextInt(51, 100) else r.nextInt(3, 26)
        fun build(a: Int, b: Int, first: Calculation, op: Operation, last: Int) =
            WorkedProblem(Calculation(a, operation, b), first, Calculation(first.value, op, last))
        fun plus(a: Int, b: Int) = Calculation(a, Operation.ADD, b)
        fun minus(a: Int, b: Int) = Calculation(a, Operation.SUB, b)
        fun times(a: Int, b: Int) = Calculation(a, Operation.MUL, b)
        fun over(a: Int, b: Int) = Calculation(a, Operation.DIV, b)
        return when (this) {
            TEN -> {
                val gap = r.nextInt(1, 6)
                val b = r.nextInt(gap + 1, 10) + if (challenge) 20 else 0
                build(10 - gap, b, minus(b, gap), Operation.ADD, 10)
            }
            TENS -> {
                val b = r.nextInt(1, 8)*10 + ones
                val a = tens + r.nextInt(1, 10)
                build(a, b, plus(a, b-ones), Operation.ADD, ones)
            }
            ROUND_UP -> {
                val b = r.nextInt(2, 10)*10 - near
                val a = tens + ones
                build(a, b, plus(a, b+near), Operation.SUB, near)
            }
            HUNDRED -> {
                val base = if (challenge) r.nextInt(3, 10)*100 else 100
                val b = r.nextInt(2, 9)*10 + ones
                build(base-near, b, plus(base-near, near), Operation.ADD, b-near)
            }
            GAP -> build(tens+ones, tens-near, minus(tens, tens-near), Operation.ADD, ones)
            TAKE_TENS -> {
                val b = r.nextInt(1, 6)*10 + ones
                val a = tens + b - ones + r.nextInt(1,10)
                build(a, b, minus(a, b-ones), Operation.SUB, ones)
            }
            GIVE_BACK -> {
                val b = r.nextInt(2, 9)*10 - near
                val a = tens + b + near + ones
                build(a, b, minus(a, b+near), Operation.ADD, near)
            }
            COMPLEMENT -> {
                val b = r.nextInt(1, 10)*100 + if (challenge) r.nextInt(51, 100) else r.nextInt(1, 50)
                build(1000, b, minus(1000, b-b%100), Operation.SUB, b%100)
            }
            FOUR -> build(n, 4, times(n, 2), Operation.MUL, 2)
            FIVE -> build(n, 5, times(n, 10), Operation.DIV, 2)
            ELEVEN -> build(n, 11, times(n, 10), Operation.ADD, n)
            QUARTER -> build(n*4, 25, over(n*4, 4), Operation.MUL, 100)
            HALVE -> build(n*4, 4, over(n*4, 2), Operation.DIV, 2)
            DOUBLE -> build(n*5, 5, times(n*5, 2), Operation.DIV, 10)
            FACTORS -> build(n*6, 6, over(n*6, 2), Operation.DIV, 3)
            SCALE -> build(n*25, 25, times(n*25, 4), Operation.DIV, 100)
        }
    }
}

// Explain the transformation with the actual numbers before showing the arithmetic.
fun Technique.explain(example: WorkedProblem): String {
    val (problem, first, second) = example
    val (a, _, b) = problem
    return when (this) {
        Technique.TEN -> "Move ${first.b} from $b to $a to make 10. How much of $b is left?"
        Technique.HUNDRED -> "Move ${first.b} from $b to $a. That leaves ${second.b} to add after reaching ${first.value}."
        Technique.GAP -> "Count from $b to ${first.a}, then another ${second.b} to $a. Add the two jumps."
        Technique.TENS, Technique.TAKE_TENS, Technique.COMPLEMENT ->
            "Split $b into ${first.b} and ${second.b}. Start with ${first.b}."
        Technique.ROUND_UP -> "Use ${first.b} instead of $b. That adds ${second.b} too much, so subtract ${second.b}."
        Technique.GIVE_BACK -> "Taking away ${first.b} instead of $b removes ${second.b} too much. Give ${second.b} back."
        Technique.DOUBLE, Technique.SCALE -> "Multiply both sides of the division by ${first.b}. Now divide by ${second.b} instead of $b."
        Technique.FOUR -> "Double $a for two groups. Double again for four groups."
        Technique.FIVE -> "Ten groups of $a are twice what you need. Halve the result."
        Technique.ELEVEN -> "Take ten groups of $a, then add one more $a."
        Technique.QUARTER -> "Four 25s make 100. Find how many groups of four fit in $a."
        Technique.HALVE -> "Split $a into two equal groups. Split each group in half again."
        Technique.FACTORS -> "Split $a in half. Divide each half into three to get six equal shares."
    }
}

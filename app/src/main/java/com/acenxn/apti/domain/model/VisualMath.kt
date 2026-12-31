package com.acenxn.apti.domain.model

import kotlin.random.Random

internal val weekdays = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")

/** Each illustrated move is also a playable blank, with optional non-numeric choices. */
data class Move(val calculation: String, val value: Int, val unit: String = "",
                val labels: Map<Int,String> = emptyMap()) {
    fun display(answer: Int): String = labels[answer] ?: if (unit=="₹") "₹$answer" else "$answer$unit"
    fun options(seed: Int): List<Int> {
        if (labels.isNotEmpty()) return labels.keys.shuffled(Random(seed))
        val step = when {
            value >= 1000 -> 100
            value >= 100 -> 10
            else -> 1
        }
        val offset = if (value > 2 * step) Random(seed).nextInt(3) else if (value > step) 1 else 0
        return List(3) { value + (it - offset) * step }.shuffled(Random(seed + 17))
    }
}

data class VisualRound(val question: String, val first: Move, val last: Move, val picture: Picture)

sealed interface Picture {
    data class Transfer(val left: Int, val right: Int) : Picture
    data class Jumps(val start: Int, val via: Int, val end: Int, val gap: Boolean = false) : Picture
    data class Rows(val initial: String, val middle: String, val final: String) : Picture
    data class Factors(val size: Int, val commonMultiple: Boolean) : Picture
    data class Groups(val number: Int, val multiplier: Int) : Picture
    data class Split(val total: Int, val groups: Int, val perGroup: Int) : Picture
    data class Parts(val whole: String, val count: Int, val take: Int, val label: String, val extra: Int = 0) : Picture
    data class Route(val first: Int, val second: Int, val speed: Int, val kind: Vehicle) : Picture
    data class Tank(val capacity: Int, val left: Int, val right: Int) : Picture
    data class Steps(val base: Int, val increase: Int, val compound: Boolean) : Picture
    data class Ages(val young: Int, val old: Int, val years: Int) : Picture
    data class Week(val days: Int) : Picture
    data class Clock(val hour: Int) : Picture
    data class Mean(val centre: Int, val gap: Int) : Picture
    data class Shape(val side: Int, val height: Int, val kind: Geometry) : Picture
    data class Pairs(val count: Int, val ordered: Boolean) : Picture
    data class Blend(val low: Int, val goal: Int, val high: Int) : Picture
    data class Chance(val hits: Int, val total: Int) : Picture
    data class Sequence(val start: Int, val step: Int, val odd: Boolean) : Picture
}

enum class Geometry { TRIANGLE, RECTANGLE, CUBE, FACES, SQUARE }
enum class Vehicle { TRAIN, BUS, BOAT, RACE }

fun Technique.visualRound(example: WorkedProblem): VisualRound {
    val (q, a, b) = example
    val initial = q.expression
    val art = when (this) {
        Technique.TEN -> Picture.Transfer(q.a, q.b)
        Technique.HUNDRED -> Picture.Rows(initial, "${q.a} + ${a.b} + ${b.b}", "${a.value} + ${b.b}")
        Technique.GAP -> Picture.Jumps(q.b, a.a, q.a, gap=true)
        Technique.TENS, Technique.TAKE_TENS, Technique.GIVE_BACK,
        Technique.COMPLEMENT, Technique.ROUND_UP -> Picture.Jumps(q.a, a.value, b.value)
        Technique.FOUR, Technique.FIVE, Technique.ELEVEN, Technique.QUARTER -> Picture.Groups(q.a,q.b)
        Technique.HALVE, Technique.FACTORS -> Picture.Split(q.a, 2, b.b)
        Technique.DOUBLE, Technique.SCALE -> Picture.Rows(initial,
            "(${q.a} × ${a.b}) ÷ (${q.b} × ${a.b})", "${a.value} ÷ ${b.b}")
    }
    return VisualRound(initial, Move(a.expression, a.value), Move(b.expression, b.value), art)
}

enum class Family(val title: String, val icon: String) {
    NUMBERS("Numbers & powers", "x²"),
    PARTS("Ratios & mixtures", "%"),
    TRAVEL("Motion & work", "→"),
    MONEY("Money", "₹"),
    SPACE("Space & time", "◷"),
    LOGIC("Counting & patterns", "?")
}

enum class VisualTopic(val family: Family, val title: String, val symbol: String) {
    NUMBERS(Family.NUMBERS, "Numbers", "9"),
    NUMBER_PROBLEMS(Family.NUMBERS, "Problems on Numbers", "±"),
    FACTORS(Family.NUMBERS, "Problems on H.C.F and L.C.M", "∩"),
    DECIMALS(Family.NUMBERS, "Decimal Fraction", ".5"),
    SIMPLIFY(Family.NUMBERS, "Simplification", "×"),
    ROOTS(Family.NUMBERS, "Square Root and Cube Root", "√"),
    INDICES(Family.NUMBERS, "Surds and Indices", "x²"),
    LOG(Family.NUMBERS, "Logarithm", "log"),
    PERCENT(Family.PARTS, "Percentage", "%"),
    RATIO(Family.PARTS, "Ratio and Proportion", "∶"),
    MEAN(Family.PARTS, "Average", "μ"),
    AGES(Family.PARTS, "Problems on Ages", "+"),
    MIX(Family.PARTS, "Alligation or Mixture", "∪"),
    CHAIN(Family.PARTS, "Chain Rule", "×"),
    TRAIN(Family.TRAVEL, "Problems on Trains", "→"),
    SPEED(Family.TRAVEL, "Time and Distance", "v"),
    WORK(Family.TRAVEL, "Time and Work", "÷"),
    PIPE(Family.TRAVEL, "Pipes and Cistern", "+"),
    BOATS(Family.TRAVEL, "Boats and Streams", "≈"),
    RACE(Family.TRAVEL, "Races and Games", "⚑"),
    INTEREST(Family.MONEY, "Simple Interest", "%"),
    COMPOUND(Family.MONEY, "Compound Interest", "²"),
    PROFIT(Family.MONEY, "Profit and Loss", "₹"),
    PARTNER(Family.MONEY, "Partnership", "∶"),
    SHARES(Family.MONEY, "Stocks and Shares", "₹"),
    DISCOUNT(Family.MONEY, "True Discount", "−"),
    BANK(Family.MONEY, "Banker's Discount", "%"),
    AREA(Family.SPACE, "Area", "▧"),
    VOLUME(Family.SPACE, "Volume and Surface Area", "³"),
    HEIGHT(Family.SPACE, "Height and Distance", "△"),
    WEEK(Family.SPACE, "Calendar", "7"),
    CLOCK(Family.SPACE, "Clock", "◷"),
    PAIRS(Family.LOGIC, "Permutation and Combination", "!"),
    CHANCE(Family.LOGIC, "Probability", "½"),
    SERIES(Family.LOGIC, "Odd Man Out and Series", "…")
}

/** A distinct card for each technique when a heading covers two methods. */
data class VisualLesson(val title: String, val symbol: String, val technique: Technique? = null,
                        val topic: VisualTopic? = null, val alternate: Boolean = false) {
    init { require((technique == null) != (topic == null)) }
    val id = "visual-" + (technique?.let { "math-${it.name}" } ?: "apt-${topic!!.name}") +
        if (alternate) "-alt" else ""

    fun round(index: Int): VisualRound {
        require(index >= 0)
        val t = technique
        if (t == null) return topic!!.round(index % 5, alternate)
        if (t == Technique.TEN) {
            val a = listOf(8, 7, 9, 6, 8)[index % 5]
            val b = listOf(6, 5, 7, 8, 9)[index % 5]
            val keep = b - (10 - a)
            return VisualRound("$a + $b", Move("$b − ${10-a}", keep), Move("10 + $keep", 10+keep), Picture.Transfer(a,b))
        }
        return t.visualRound(t.examples((index / 3).toLong())[index % 3])
    }
}

object VisualLibrary {
    val speed = Technique.entries.map { VisualLesson(it.title, it.operation.sign, technique = it) }
    val aptitude = VisualTopic.entries.flatMap { topic ->
        val names = when (topic) {
            VisualTopic.FACTORS -> listOf("H.C.F", "L.C.M")
            VisualTopic.ROOTS -> listOf("Square root", "Cube root")
            VisualTopic.INDICES -> listOf("Surds", "Indices")
            VisualTopic.VOLUME -> listOf("Volume", "Surface area")
            VisualTopic.PAIRS -> listOf("Permutation", "Combination")
            VisualTopic.SERIES -> listOf("Odd man out", "Series")
            VisualTopic.PROFIT -> listOf("Profit", "Loss")
            else -> listOf(topic.title)
        }
        names.mapIndexed { i, title -> VisualLesson(title, topic.symbol, topic = topic, alternate = i == 1) }
    }
    val all = speed + aptitude
}

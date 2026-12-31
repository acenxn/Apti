package com.acenxn.apti.domain.model

import kotlin.random.Random

enum class PercentPattern(override val title: String, override val clue: String) : WordPattern {
    PART("Find the part", "A percentage of a known total"),
    RATE("Find the percentage", "How many out of the total?"),
    WHOLE("Find the whole", "One part and its percentage are known"),
    RISE("After an increase", "The starting amount is given"),
    SALE("After a discount", "Find what you pay, not the saving"),
    CHANGE("Measure the change", "Compare the difference with the start"),
    ORIGINAL("Before a rise", "The final amount includes the increase"),
    MARKED("Before a discount", "The sale price is already reduced"),
    COMPARE("Compare two amounts", "Which amount comes after ‘than’?"),
    SUCCESSIVE("Two changes in a row", "The second change has a new base");

    override val formula get() = when (this) {
        PART -> "Part = whole × rate ÷ 100"
        RATE -> "Rate = part ÷ whole × 100"
        WHOLE -> "Whole = part × 100 ÷ rate"
        RISE -> "Final = original × (100 + rate) ÷ 100"
        SALE -> "Final = original × (100 − rate) ÷ 100"
        CHANGE -> "Change % = difference ÷ start × 100"
        ORIGINAL -> "Original = final × 100 ÷ (100 + rate)"
        MARKED -> "Original = final × 100 ÷ (100 − rate)"
        COMPARE -> "Less % = gap ÷ reference × 100"
        SUCCESSIVE -> "Final = raised price × (100 − rate) ÷ 100"
    }

    override val id get() = "percent-pattern-${name.lowercase()}"
    override val count get() = COUNT

    companion object {
        const val COUNT = 64
    }

    override fun problem(index: Int): WordProblem {
        require(index in 0 until COUNT)
        val random = Random(ordinal * COUNT + index)
        val alt = index % 2 == 1
        val band = (index / 2 + index % 2) % 4
        val total = (5 + index / 8 * 2 + if (alt) 1 else 0) * 100
        val rate = when (this) {
            SUCCESSIVE -> listOf(20, 10, 30, 40)
            COMPARE -> listOf(20, 25, 40, 50)
            else -> listOf(20, 25, 10, 40)
        }[band]
        val part = total / 100 * rate
        val up = total + part
        val down = total - part
        val share = when (rate) {
            10 -> "$total ÷ 10"
            20 -> "$total ÷ 5"
            25 -> "$total ÷ 4"
            else -> "$total ÷ 5 × 2"
        }
        fun choices(correct: String, wrong: String, other: String): Choice {
            val list = listOf(correct, wrong, other).shuffled(random)
            return Choice(list, list.indexOf(correct))
        }
        fun build(story: String, answer: Int, base: Choice, setup: Choice, why: String, rule: String,
                  reference: String, comparison: String, percent: Int, fast: String, finish: String,
                  long: String, unit: String = ""): WordProblem {
            val question = Question("$id/$index", "percent", "percent-of-a-number", Difficulty.MEDIUM, 60,
                story, KeypadQuestion(listOf(answer.toString()), 6, false, false),
                Solution(Method(8, listOf(fast, finish)), Method(45, listOf(why, formula, long, "Answer = $answer$unit."))))
            val ask = if (this == SUCCESSIVE) "What is 100% for the second change?" else "Which quantity is 100%?"
            return WordProblem(question, ask, base, setup, why, rule,
                ComparisonBars("$reference  ·  100%", 100, "$comparison  ·  $percent%", percent))
        }
        val group = if (alt) "tickets" else "seats"
        val fraction = choices("All $group", "Sold $group", "Unsold $group")
        val wholeHint = "All $group together make 100%. The sold $group are just one part."
        val money = if (alt) "a jacket" else "a watch"
        val priceBase = choices("Original price", "Final price", "Amount saved")
        val riseBase = choices("Starting amount", "Final amount", "Increase alone")
        val startHint = "The percentage change is measured from the amount before the change."
        val before = "Original ₹$total"
        val count = "All $total"
        val sold = "Sold $part"
        val small = "₹$down"
        val large = "₹$up"
        val unitValue = total / 100
        return when (this) {
            PART -> build(if (alt) "A theatre sold $rate% of its $total tickets. How many tickets were sold?"
                else "A hall has $total seats. If $rate% are sold, how many seats were sold?",
                part, fraction, choices("$total × $rate ÷ 100", "$total × 100 ÷ $rate", "$total − $rate"),
                wholeHint, "For a part, multiply the whole by the rate divided by 100.",
                count, sold, rate, "$rate% of $total is $share.", "That gives $part sold $group.",
                "1% is $total ÷ 100 = $unitValue. Multiply by $rate.")
            RATE -> build(if (alt) "Of $total tickets printed, $part sold. What percentage sold?"
                else "$part out of $total seats sold. What percentage of seats sold?",
                rate, fraction, choices("$part ÷ $total × 100", "$total ÷ $part × 100", "$part ÷ $down × 100"),
                wholeHint, "Divide the part by the whole, then multiply by 100.",
                count, sold, rate, "1% of $total is $unitValue.", "$part ÷ $unitValue = $rate%.",
                "The sold fraction is $part/$total. Multiply this by 100.", "%")
            WHOLE -> build(if (alt) "$part tickets have sold, which is $rate% of the stock. How many tickets were printed?"
                else "A venue sold $part seats, or $rate% of its capacity. How many seats are there?",
                total, fraction, choices("$part × 100 ÷ $rate", "$part × $rate ÷ 100", "$part + $rate"),
                wholeHint, "Divide by the known percentage to find 1%, then multiply by 100.",
                count, sold, rate, "$rate% is $part, so 1% is $part ÷ $rate = $unitValue.",
                "100% is $unitValue × 100 = $total.", "If the capacity is x, then $rate × x = $part × 100. Divide by $rate.")
            RISE -> build(if (alt) "A monthly fee of ₹$total rises by $rate%. What is the new fee in rupees?"
                else "A shop raises a ₹$total price by $rate%. What is the new price in rupees?",
                up, riseBase, choices("$total × ${100+rate} ÷ 100", "$total × $rate ÷ 100", "$total × 100 ÷ ${100+rate}"),
                startHint, "Keep the original 100% and add the increase. Multiply by ${100+rate}/100.",
                before, large, 100+rate, "Find the extra $rate%. $share = $part.", "₹$total + ₹$part = ₹$up.",
                "The increased amount is $total × ${100+rate}/100.")
            SALE -> build("The price of $money is ₹$total. After $rate% off, how much do you pay in rupees?",
                down, priceBase, choices("$total × ${100-rate} ÷ 100", "$total × $rate ÷ 100", "$total × 100 ÷ ${100-rate}"),
                startHint, "A discount removes $rate%. Multiply by the remaining ${100-rate}/100.",
                before, small, 100-rate, "The saving is $share = ₹$part.", "Pay ₹$total − ₹$part = ₹$down.",
                "The remaining price is $total × ${100-rate}/100.")
            CHANGE -> {
                val final = if (alt) down else up
                val difference = if (alt) "$total − $down" else "$up − $total"
                build(if (alt) "A club shrank from $total members to $down. What was the percentage decrease?"
                    else "Enrolment grew from $total to $up. What was the percentage increase?",
                    rate, choices("Initial count", "Final count", "Difference"),
                    choices("($difference) ÷ $total × 100", "($difference) ÷ $final × 100", "$final ÷ $total × 100"),
                    startHint, "Divide the size of the change by the starting count, then multiply by 100.",
                    "Start $total", "End $final", if (alt) 100-rate else 100+rate,
                    "The change is $part. Each 1% of $total is $unitValue.", "$part ÷ $unitValue = $rate%.",
                    "($difference) ÷ $total × 100 = $part × 100 ÷ $total.", "%")
            }
            ORIGINAL, MARKED -> {
                val increase = this == ORIGINAL
                val final = if (increase) up else down
                val percent = if (increase) 100+rate else 100-rate
                val opposite = 200 - percent
                build(if (increase) "After a $rate% increase, $money costs ₹$final. What was the original price in rupees?"
                    else "After $rate% off, $money costs ₹$final. Find the marked price in rupees.",
                    total, if (increase) riseBase else priceBase,
                    choices("$final × 100 ÷ $percent", "$final × $opposite ÷ 100", "$final × $percent ÷ 100"),
                    "₹$final is the price after the change. The unknown original price is 100%.",
                    "The final price represents $percent%. Divide it by $percent and scale to 100%.",
                    before, "Paid ₹$final", percent,
                    "$percent% is ₹$final. Divide by $percent to get ₹$unitValue per 1%.",
                    "Multiply by 100 to recover ₹$total.", "Let x be the original price. $percent × x = $final × 100. Divide by $percent.")
            }
            COMPARE -> {
                val a = if (alt) "Mira" else "Ravi"
                val b = if (alt) "Asha" else "Dev"
                build("$a earns ₹$down and $b earns ₹$total. By what percent does $a earn less than $b?",
                    rate, choices("$b’s earnings", "$a’s earnings", "The pay gap"),
                    choices("$part ÷ $total × 100", "$part ÷ $down × 100", "$total ÷ $down × 100"),
                    "The person after ‘than’ is the reference. Here that is $b.",
                    "Divide the pay gap by $b’s earnings, then multiply by 100.",
                    "$b ₹$total", "$a ₹$down", 100-rate,
                    "The gap is ₹$part. 1% of $b’s pay is ₹$unitValue.", "The gap is $part ÷ $unitValue = $rate%.",
                    "($total − $down) × 100 ÷ $total = $part × 100 ÷ $total.", "%")
            }
            SUCCESSIVE -> {
                val loss = rate*rate/100
                val end = total / 100 * (100-loss)
                build("The price of $money rises $rate%, then falls $rate%. The original was ₹$total. What is the final price in rupees?",
                    end, choices("Price after the rise", "Original price", "Size of the rise"),
                    choices("$up × ${100-rate} ÷ 100", "$up − $part", "$total × ${100-rate} ÷ 100"),
                    "The rise takes the price to ₹$up. That is the new 100% for the fall.",
                    "Apply the remaining ${100-rate}% to ₹$up. The second change uses the higher base.",
                    "After rise ₹$up", "Final ₹$end", 100-rate,
                    "Equal rises and falls lose $rate × $rate ÷ 100 = $loss% overall.",
                    "Subtract ${total-end} from $total to get ₹$end.",
                    "$total × ${100+rate}/100 = $up. Then $up × ${100-rate}/100 = $end.")
            }
        }
    }
}

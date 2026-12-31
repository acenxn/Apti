package com.acenxn.apti.domain.model

internal fun Exercise.trade(): WordProblem {
    val rate = listOf(20, 25, 10, 40)[index % 4]
    val amount = n * 100
    val change = n * rate
    val cost = if (pattern == Aptitude.MARGIN) amount - change else amount
    val sale = when (pattern) {
        Aptitude.LOSS, Aptitude.COST -> cost - change
        Aptitude.MARGIN -> amount
        else -> cost + change
    }
    val bars = ComparisonBars("Cost ₹$cost", cost, "Sold for ₹$sale", sale)
    val item = if (index % 2 == 0) "bag" else "lamp"
    return when (pattern) {
        Aptitude.SELL -> build("A shop buys a $item for ₹$cost. What selling price in rupees gives a $rate% profit on cost?",
            sale, " rupees", "What does the customer pay?",
            choice("Cost plus profit", "Only the profit", "Cost minus profit"),
            "The shop recovers its cost and earns an extra $rate% of that cost.",
            choice("$cost × ${100+rate} ÷ 100", "$cost × $rate ÷ 100", "$cost × ${100-rate} ÷ 100"),
            "Keep the full 100% and add $rate%.",
            "One percent is ₹$n. The profit is $n × $rate = ₹$change.",
            "Add it to the cost. ₹$cost + ₹$change = ₹$sale.",
            "Multiply $cost by ${100+rate} to get ${sale*100}, then divide by 100.", bars)
        Aptitude.COST -> build("A $item sells for ₹$sale at a $rate% loss. What was its cost in rupees?",
            cost, " rupees", "What percentage of cost was recovered?",
            choice("${100-rate}%", "$rate%", "${100+rate}%"),
            "A loss reduces the original 100% by $rate percentage points.",
            choice("$sale × 100 ÷ ${100-rate}", "$sale × ${100+rate} ÷ 100", "$sale × ${100-rate} ÷ 100"),
            "The known price is only ${100-rate}% of the cost. Scale it back to 100%.",
            "Divide ₹$sale by ${100-rate} to get ₹$n per 1%.",
            "Multiply by 100 to recover ₹$cost.",
            "Let cost be x. Then ${100-rate} × x = ${sale*100}. Divide by ${100-rate}.", bars)
        else -> {
            val margin = pattern == Aptitude.MARGIN
            val loss = pattern == Aptitude.LOSS
            val term = if (loss) "loss" else "profit"
            val ask = if (margin) "What is the profit margin as a percentage of sales?" else "What is the $term percentage on cost?"
            val base = if (margin) "Selling price" else "Cost price"
            val other = if (margin) sale - change else sale
            val diff = if (loss) "$cost − $sale" else "$sale − $cost"
            build("A trader buys a $item for ₹$cost and sells it for ₹$sale. $ask",
                rate, "%", "Which amount is the denominator?",
                choice(base, if (margin) "Cost price" else "Selling price", "Difference in prices"),
                if (margin) "Margin uses sales as its base. Markup uses cost." else "The percentage is measured against the original cost.",
                choice("$change ÷ $amount × 100", "$change ÷ $other × 100", "$other ÷ $amount × 100"),
                "Use the $term of ₹$change as the numerator and ₹$amount as the base.",
                "The $term is ₹$change. Each 1% of ₹$amount is ₹$n.",
                "Count the ones. $change ÷ $n = $rate%.",
                "($diff) × 100 ÷ $amount = ${change*100} ÷ $amount.", bars)
        }
    }
}

internal fun Exercise.ratios(): WordProblem {
    val a = 2 + index % 3
    val b = a + 3
    val first = n*a
    val second = n*b
    val sum = first+second
    val gap = second-first
    return when (pattern) {
        Aptitude.SPLIT, Aptitude.GAP -> {
            val split = pattern == Aptitude.SPLIT
            val known = if (split) sum else gap
            val parts = if (split) a+b else b-a
            val evidence = if (split) "They have $sum cards altogether." else "Ben has $gap more cards than Ana."
            build("Ana and Ben have cards in the ratio $a to $b. $evidence How many does Ben have?",
                second, " cards", "How many ratio parts does $known represent?",
                choice("$parts", if (split) "${b-a}" else "${a+b}", "$b"),
                if (split) "Together means add the parts. $a + $b = $parts." else "More than means compare the parts. $b − $a = $parts.",
                choice("$known ÷ $parts × $b", "$known ÷ $parts × $a", "$known × $parts ÷ $b"),
                "Find one part first. Ben has $b parts.",
                "$known ÷ $parts gives $n cards per part.", "Ben has $b × $n = $second cards.",
                "Let one part be x. Then ${if (split) "$a + $b" else "$b − $a"} parts give $parts × x = $known. Solve for x and multiply by $b.",
                ComparisonBars("Ana · $first cards", first, "Ben · $second cards", second))
        }
        Aptitude.SCALE -> build("A drink uses syrup and water in the ratio $a to $b. For $first ml of syrup, how many ml of water are needed?",
            second, " ml", "Which parts correspond to the syrup?",
            choice("$a parts", "$b parts", "${a+b} parts"), "Syrup is listed first. Its $a parts measure $first ml.",
            choice("$first ÷ $a × $b", "$first ÷ $b × $a", "$first ÷ ${a+b} × $b"),
            "Scale from the $a known parts to the $b requested parts.",
            "One part is $first ÷ $a = $n ml.", "Water needs $b × $n = $second ml.",
            "Cross multiply $a/$b = $first/x. This gives $a × x = ${first*b}. Divide by $a.",
            ComparisonBars("Syrup · $first ml", first, "Water · $second ml", second))
        Aptitude.UNIT -> build("$a notebooks cost ₹$first. At the same price each, what do $b notebooks cost in rupees?",
            second, " rupees", "What stays the same?",
            choice("Price per notebook", "Total cost", "Number of notebooks"), "Each notebook has the same price, so more notebooks cost more.",
            choice("$first ÷ $a × $b", "$first ÷ $b × $a", "$first + $b"),
            "Divide by the old count for a unit price, then multiply by the new count.",
            "The extra three notebooks cost 3 × $n = ₹${3*n}.", "Add ₹$first to get ₹$second.",
            "Set $first/$a = x/$b. Multiply both sides by $b and simplify.",
            ComparisonBars("$a notebooks · ₹$first", first, "$b notebooks · ₹$second", second))
        Aptitude.INVERSE -> build("$a identical machines finish an order in $second hours. How many hours do $b machines need at the same rate?",
            first, " hours", "What happens to the time with more machines?",
            choice("It decreases", "It increases", "It stays fixed"), "Each extra machine takes a share of the same fixed order.",
            choice("$second × $a ÷ $b", "$second × $b ÷ $a", "$second ÷ $b"),
            "The number of machines times hours stays constant.",
            "Cancel $b against $second hours to get $n.", "Multiply by $a for $first hours.",
            "The job takes $a × $second = ${a*second} machine-hours. Divide by $b.",
            ComparisonBars("$a machines · $second h", second, "$b machines · $first h", first))
        else -> error("Expected a ratio problem")
    }
}

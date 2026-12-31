package com.acenxn.apti.domain.model

internal fun Exercise.means(): WordProblem {
    val m = n + 35
    val size = 4 + index%4
    val total = m*size
    val high = m + 2*size
    val low = m - 2
    val raised = m + 2
    return when (pattern) {
        Aptitude.CENTER -> build("Five scores are ${m-6}, ${m-3}, $m, ${m+3} and ${m+6}. What is their mean?",
            m, " points", "What makes the middle score useful?",
            choice("Equal gaps", "Five scores alone", "All scores are even"),
            "Each gap is three. Scores equally far from the centre balance each other.",
            choice("(${m-6} + ${m+6}) ÷ 2", "(${m-6} + ${m+6}) ÷ 5", "(${m+6} − ${m-6}) ÷ 2"),
            "Average the two ends. The same balance holds for the inner pair.",
            "Pair the scores from the outside in. Each pair totals ${2*m}.", "They balance at $m, the middle score.",
            "Add all five scores for ${5*m} and divide by 5.",
            ComparisonBars("Lowest · ${m-6}", m-6, "Highest · ${m+6}", m+6))
        Aptitude.MISSING -> {
            val known = total-high
            build("A player averages $m runs across $size innings. The first ${size-1} total $known runs. How many runs came in the last innings?",
                high, " runs", "What does the mean times the count give?",
                choice("Total runs", "Last score", "First score"), "Every innings contributes to the full total.",
                choice("$m × $size − $known", "$m × ${size-1} − $known", "$known ÷ ${size-1}"),
                "Multiply by all $size innings, then subtract the runs already counted.",
                "The first ${size-1} are ${2*size} runs short of their share of the mean.",
                "The last score must cover the gap. $m + ${2*size} = $high.",
                "The full total is $total runs. Subtract $known.",
                ComparisonBars("Mean · $m runs", m, "Last · $high runs", high))
        }
        Aptitude.JOIN -> {
            val extra = m + 2*(size+1)
            build("$size people have an average age of $m years. Someone aged $extra joins. What is the new average age?",
                raised, " years", "How many people share the new total?",
                choice("${size+1}", "$size", "2"), "Keep all $size people and count the newcomer too.",
                choice("($total + $extra) ÷ ${size+1}", "($total + $extra) ÷ $size", "($m + $extra) ÷ 2"),
                "The original group contributes $size × $m = $total years.",
                "The newcomer is ${extra-m} years above the old mean. Spread that across ${size+1} people.",
                "Each gains 2 years in the average. $m + 2 = $raised.",
                "The new total is $total + $extra = ${total+extra}. Divide by ${size+1}.",
                ComparisonBars("Old mean · $m years", m, "New mean · $raised years", raised))
        }
        Aptitude.SWAP -> build("A team of $size has an average score of $m. Replacing a score of $m raises the mean to $raised. What is the replacement score?",
            high, " points", "How much does the total rise?",
            choice("${size*2}", "2", "$size"), "A rise of 2 per score increases the total by 2 × $size.",
            choice("$m + ${size*2}", "$m + 2", "$m − ${size*2}"),
            "Only one score changed. Add the entire gain to the outgoing score.",
            "The mean rose by 2, so one score must gain ${2*size}.", "$m + ${2*size} = $high.",
            "The totals are $total and ${raised*size}. Subtract the old total from the new one and add $m.",
            ComparisonBars("Old score · $m", m, "New score · $high", high))
        Aptitude.WEIGHTED -> {
            val upper = m+4
            val left = low*size*2
            val right = upper*size
            build("${size*2} students average $low marks and another $size average $upper. What is the combined mean?",
                m, " marks", "Which group has more weight?",
                choice("First group", "Second group", "Equal weight"), "The first group has twice as many students.",
                choice("($left + $right) ÷ ${size*3}", "($low + $upper) ÷ 2", "($left + $right) ÷ ${size*2}"),
                "Weight each mean by its group size. The two totals are $left and $right.",
                "The smaller group has one third of the students. Move one third of the 6-mark gap up from $low.",
                "$low + 2 = $m marks.",
                "Add $left and $right to get ${left+right}. Divide by all ${size*3} students.",
                ComparisonBars("First group · $low", low, "Second group · $upper", upper))
        }
        else -> error("Expected an average problem")
    }
}

internal fun Exercise.work(): WordProblem {
    val n = if (pattern == Aptitude.DRAIN) 2 * this.n else this.n
    // One unit per day for Ben. Choosing a multiple of both rates keeps all durations integral.
    val rate = if (pattern == Aptitude.DRAIN) 2 else 2 + index / 8
    val joint = rate + 1
    val a = joint*n
    val b = a*rate
    val both = rate*n
    val workerBars = ComparisonBars("First alone · $a days", a, "Together · $both days", both)
    return when (pattern) {
        Aptitude.TEAM -> build("Ana can paint a house in $a days and Ben in $b days. At constant rates, how many days do they need together?",
            both, " days", "What can you add when they work together?",
            choice("Work done per day", "Days needed alone", "Hours in a day"),
            "Treat the house as $b units. Ana paints $rate units daily and Ben paints 1.",
            choice("$b ÷ $joint", "$a + $b", "($a + $b) ÷ 2"),
            "Together they paint $joint units a day. Divide the whole job by this rate.",
            "Use $b units for the job. Their daily rates add to $rate + 1 = $joint.",
            "$b ÷ $joint = $both days.", "The combined daily fraction is 1/$a + 1/$b = $joint/$b. Take its reciprocal.", workerBars)
        Aptitude.CREW -> {
            val workers = 3 + index%5
            val days = n*2
            build("$workers equally productive workers finish a wall in $days days. How many days would ${2*workers} workers take?",
                n, " days", "What stays constant?",
                choice("Total worker-days", "Days taken", "Crew size"), "Each worker contributes one worker-day each day.",
                choice("$workers × $days ÷ ${2*workers}", "$days × 2", "$days ÷ ${2*workers}"),
                "Multiply the old crew by its time, then divide by the new crew.",
                "The crew doubles, so the time halves.", "$days ÷ 2 = $n days.",
                "The job requires ${workers*days} worker-days. Divide by ${2*workers}.",
                ComparisonBars("$workers workers · $days days", days, "${2*workers} workers · $n days", n))
        }
        Aptitude.LEFT -> {
            val solo = n*4
            build("Two workers can each do a job alone in $solo days. One starts alone for ${2*n} days. How many more days do they need together?",
                n, " days", "How much of the job is left?",
                choice("One half", "One quarter", "The whole job"), "The first worker worked for half the solo time.",
                choice("${2*n} ÷ 2", "$solo ÷ 2", "${2*n} + $n"),
                "Only half the work remains and now two people share it.",
                "Half a job with twice the workers takes a quarter of the solo time.", "$solo ÷ 4 = $n more days.",
                "Each does 1/$solo per day. Divide the remaining half by 2/$solo. The first ${2*n} days are excluded.",
                ComparisonBars("Working alone · ${2*n} days", 2*n, "Together · $n days", n))
        }
        Aptitude.SOLO -> build("Ana and Ben finish a job together in $both days. Ana alone takes $a days. How many days would Ben take alone?",
            b, " days", "How can you isolate Ben’s output?",
            choice("Subtract Ana’s rate", "Subtract the times", "Add the times"), "Subtract daily outputs using a common job size of $b units.",
            choice("$b ÷ ($joint − $rate)", "$a − $both", "$a + $both"),
            "They do $joint units daily together and Ana does $rate. Divide the job by Ben’s rate.",
            "Ben contributes $joint − $rate = 1 unit daily.", "At 1 unit per day, $b units take $b days.",
            "Ben’s rate is 1/$both − 1/$a = 1/$b of the job per day.",
            ComparisonBars("Ana · $a days", a, "Ben · $b days", b))
        Aptitude.DRAIN -> build("An inlet fills an empty tank in $n hours. A drain empties a full tank in $a hours. At constant rates, how many hours to fill it with both open?",
            3*n/2, " hours", "How does the drain affect the rate?",
            choice("Subtract its flow", "Add its flow", "Ignore the drain"), "The drain removes water, so its flow opposes the inlet.",
            choice("$a ÷ (3 − 1)", "$a ÷ (3 + 1)", "$a − $n"),
            "Use $a units of capacity. The inlet adds 3 units per hour and the drain removes 1.",
            "The net flow is 3 − 1 = 2 units per hour.", "Divide $a by 2 to get ${a/2} hours.",
            "The net hourly rate is 1/$n − 1/$a = 2/$a. Take its reciprocal.",
            ComparisonBars("Inlet only · $n h", n, "With drain · ${a/2} h", a/2))
        else -> error("Expected a work problem")
    }
}

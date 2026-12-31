package com.acenxn.apti.domain.model

import com.acenxn.apti.domain.model.Picture.*

/** Five small, exact examples per shortcut. The board and both blanks share the same quantities. */
internal fun VisualTopic.round(index: Int, alternate: Boolean): VisualRound {
    val n = index + 2
    val x = 10 * n
    fun tiles(question: String, middle: String, last: String, first: Move, second: Move) =
        VisualRound(question, first, second, Rows(question, middle, last))
    return when (this) {
        VisualTopic.NUMBERS -> {
            val number = 740 + n
            tiles("$number mod 9", "7 + 4 + $n", "${11+n} − 9 × ${(11+n)/9}",
                Move("7 + 4 + $n", 11+n), Move("${11+n} mod 9", (11+n)%9))
        }
        VisualTopic.NUMBER_PROBLEMS -> {
            val sum = 2*x + 8
            tiles("A + B = $sum    A − B = 8", "$sum + 8 = 2A", "A = ${sum+8} ÷ 2",
                Move("$sum + 8", sum+8), Move("A = ${sum+8} ÷ 2", x+8))
        }
        VisualTopic.FACTORS -> {
            val small = 2*n
            val big = 3*n
            if (!alternate) VisualRound("HCF ($small, $big)",
                Move("$big − $small", n), Move("HCF ($small, $big)", n), Factors(n,false))
            else VisualRound("LCM ($small, $big)",
                Move("HCF ($small, $big)", n), Move("$small × $big ÷ $n", 6*n), Factors(n,true))
        }
        VisualTopic.DECIMALS -> {
            val a = n*6
            val digits = "${a/10}.${a%10}"
            tiles("$digits ÷ 0.3", "($digits × 10) ÷ (0.3 × 10)", "$a ÷ 3",
                Move("$digits × 10", a), Move("$a ÷ 3", 2*n))
        }
        VisualTopic.SIMPLIFY -> {
            val multiple = n*(n+5)
            tiles("$multiple × 11 ÷ $n", "($multiple ÷ $n) × 11", "${n+5} × 11",
                Move("$multiple ÷ $n", n+5), Move("${n+5} × 11", (n+5)*11))
        }
        VisualTopic.ROOTS -> {
            val side = n + 1
            val square = side*side
            if (!alternate) VisualRound("√$square", Move("$side × $side", square), Move("√$square", side),
                Shape(side, side, Geometry.SQUARE))
            else VisualRound("∛${square*side}", Move("$side × $side", square), Move("∛${square*side}", side),
                Shape(side, side, Geometry.CUBE))
        }
        VisualTopic.INDICES -> {
            val square = n*n
            if (!alternate) tiles("√${2*square}", "√($square × 2)", "√$square × √2",
                Move("${2*square} ÷ 2", square), Move("√${2*square}", n, "√2"))
            else tiles("2² × 2${power(n)}", "2⁽²⁺${power(n)}⁾", "2${power(n+2)}",
                Move("2 + $n", n+2), Move("2${power(n+2)}", 1 shl (n+2)))
        }
        VisualTopic.LOG -> {
            val p = 1 shl n
            tiles("log₂ $p", "$p = " + List(n) { "2" }.joinToString(" × "), "$p = 2${power(n)}",
                Move("$p ÷ 2", p/2), Move("log₂ $p", n))
        }
        VisualTopic.PERCENT -> {
            val amount = n*80
            VisualRound("25% × $amount", Move("100 ÷ 25", 4), Move("$amount ÷ 4", amount/4),
                Parts("$amount  •  100%", 4, 1, "25%"))
        }
        VisualTopic.RATIO -> VisualRound("A ∶ B = 2 ∶ 3     A + B = ${5*n}",
            Move("${5*n} ÷ (2 + 3)", n), Move("A = 2 × $n", 2*n), Parts("${5*n}", 5, 2, "A"))
        VisualTopic.MEAN -> VisualRound("μ ( ${x-n}, $x, ${x+n} )", Move("${x+n} − $x", n),
            Move("${x-n} + $n", x), Mean(x,n))
        VisualTopic.AGES -> VisualRound("A = $n y   B = ${n+4} y   +${n+1} y",
            Move("A = $n + ${n+1}", 2*n+1, " y"), Move("B = ${2*n+1} + 4", 2*n+5, " y"),
            Ages(n, n+4, n+1))
        VisualTopic.MIX -> {
            val goal = 10+x
            VisualRound("10%    ${goal+10}% → $goal%", Move("${goal+10} − $goal", 10),
                Move("10 ∶ ($goal − 10)", n, labels = (n-1..n+1).associateWith { "1 ∶ $it" }), Blend(10, goal, goal+10))
        }
        VisualTopic.CHAIN -> tiles("2 × 3 h → ${6*n} kg", "1 × 1 h → ? kg", "4 × 2 h → ? kg",
            Move("${6*n} ÷ (2 × 3)", n, " kg"), Move("4 × 2 × $n", 8*n, " kg"))
        VisualTopic.TRAIN -> VisualRound("${2*x} m + $x m   •   10 m/s",
            Move("${2*x} + $x", 3*x, " m"), Move("${3*x} ÷ 10", 3*n, " s"),
            Route(2*x,x,10,Vehicle.TRAIN))
        VisualTopic.SPEED -> VisualRound("${18*n} km/h   •   10 s", Move("${18*n} ÷ 18 × 5", 5*n, " m/s"),
            Move("${5*n} × 10", 50*n, " m"), Route(50*n,10,5*n,Vehicle.BUS))
        VisualTopic.WORK -> VisualRound("A = ${3*n} d     B = ${6*n} d",
            Move("2 + 1", 3, " /d"), Move("${6*n} ÷ 3", 2*n, " d"), Tank(6*n,2,1))
        VisualTopic.PIPE -> VisualRound("${4*n} L   •   +6 L/h   −2 L/h",
            Move("6 − 2", 4, " L/h"), Move("${4*n} ÷ 4", n, " h"), Tank(4*n,6,-2))
        VisualTopic.BOATS -> VisualRound("${n+4} km/h →   2 km/h ←",
            Move("${n+4} − 2", n+2, " km/h"), Move("${(n+1)*(n+2)} ÷ ${n+2}", n+1, " h"),
            Route((n+1)*(n+2),2,n+4,Vehicle.BOAT))
        VisualTopic.RACE -> VisualRound("100 m    A ∶ B = 10 ∶ ${10-n}",
            Move("100 × ${10-n} ÷ 10", 100-x, " m"), Move("100 − ${100-x}", x, " m"),
            Route(100,100-x,10,Vehicle.RACE))
        VisualTopic.INTEREST, VisualTopic.COMPOUND -> {
            val compound = this == VisualTopic.COMPOUND
            val principal = n*100
            val second = if (compound) x+n else x
            VisualRound("₹$principal   •   10%/y   •   2 y",
                Move("$principal ÷ 10", x, "₹"), Move("$x + $second", x+second, "₹"),
                Steps(principal,x,compound))
        }
        VisualTopic.PROFIT -> {
            val sign = if (alternate) "−" else "+"
            VisualRound("₹${5*x}   $sign 20%", Move("${5*x} ÷ 5", x, "₹"),
                Move("${5*x} $sign $x", if (alternate) 4*x else 6*x, "₹"),
                Parts("₹${5*x}   •   100%", 5, if (alternate) 4 else 6, "20%", if (alternate) -1 else 1))
        }
        VisualTopic.PARTNER -> VisualRound("₹100 × 2 y    ₹300 × 1 y",
            Move("${5*x} ÷ (2 + 3)", x, "₹"), Move("A = 2 × $x", 2*x, "₹"),
            Parts("₹${5*x}   •   200 ∶ 300", 5,2,"A"))
        VisualTopic.SHARES -> tiles("₹100   •   10%   •   × $n", "₹100 ÷ 10", "₹10 × $n",
            Move("100 ÷ 10", 10, "₹"), Move("10 × $n", x, "₹"))
        VisualTopic.DISCOUNT -> VisualRound("₹${11*x}   •   10%   •   1 y",
            Move("${11*x} × 10 ÷ 11", 10*x, "₹"), Move("${11*x} − ${10*x}", x, "₹"),
            Parts("₹${11*x}   •   110%", 11,1,"10%"))
        VisualTopic.BANK -> VisualRound("₹${10*x}   •   10%/y   •   2 y",
            Move("${10*x} ÷ 10", x, "₹"), Move("$x × 2", 2*x, "₹"),
            Parts("₹${10*x}   •   100%", 10,2,"20%"))
        VisualTopic.AREA -> VisualRound("△   ${2*n} × $n", Move("${2*n} × $n", 2*n*n),
            Move("${2*n*n} ÷ 2", n*n), Shape(2*n,n,Geometry.RECTANGLE))
        VisualTopic.VOLUME -> VisualRound("a = $n cm", Move("$n × $n", n*n, " cm²"),
            if (alternate) Move("6 × ${n*n}", 6*n*n, " cm²") else Move("${n*n} × $n", n*n*n, " cm³"),
            Shape(n,n,if (alternate) Geometry.FACES else Geometry.CUBE))
        VisualTopic.HEIGHT -> VisualRound("45°    $x m    + 2 m", Move("tan 45° × $x", x, " m"),
            Move("$x + 2", x+2, " m"), Shape(x,2,Geometry.TRIANGLE))
        VisualTopic.WEEK -> VisualRound("Mon + ${14+n} d", Move("${14+n} − 2 × 7", n, " d"),
            Move("Mon + $n", n+1, labels = listOf(n-1,n,n+1).associate { it+1 to weekdays[it % 7] }), Week(14+n))
        VisualTopic.CLOCK -> VisualRound("0$n:00  →  0$n:30", Move("30 × ½", 15, "°"),
            Move("|180 − (${30*n} + 15)|", kotlin.math.abs(180-30*n-15), "°"), Clock(n))
        VisualTopic.PAIRS -> {
            val count = n+1
            VisualRound(if (alternate) "AB = BA   •   $count C 2" else "AB ≠ BA   •   $count P 2",
                Move("$count − 1", n), if (alternate) Move("$count × $n ÷ 2", count*n/2)
                    else Move("$count × $n", count*n), Pairs(count, !alternate))
        }
        VisualTopic.CHANCE -> {
            val hits = listOf(2,3,4,2,4)[index]
            val total = listOf(6,6,6,8,8)[index]
            val fraction = listOf("1/3","1/2","2/3","1/4","1/2")[index]
            val choices = (listOf(fraction) + listOf("1/4","1/2","2/3").filterNot { it==fraction })
                .take(3).mapIndexed { i, text -> (i+1) to text }.toMap()
            VisualRound("P(★)", Move("$hits + ${total-hits}", total),
                Move("$hits / $total", 1, labels=choices), Chance(hits,total))
        }
        VisualTopic.SERIES -> {
            val odd = !alternate
            val start = n+3
            val numbers = List(5) { i -> when {
                i == 4 && !odd -> "?"
                i == 2 && odd -> "${start+2*n+1}"
                else -> "${start+i*n}"
            } }
            VisualRound(numbers.joinToString("   "), Move("${start+n} − $start", n),
                if (odd) Move("Odd", start+2*n+1,
                    labels = listOf(start+n,start+2*n+1,start+3*n).associateWith { it.toString() })
                else Move("${start+3*n} + $n", start+4*n), Sequence(start,n,odd))
        }
    }
}

private fun power(number: Int) = "⁰¹²³⁴⁵⁶⁷⁸⁹"[number]

package com.acenxn.apti.domain.model

enum class Focus(val title: String, val description: String, val symbol: String) {
    BASICS("Mental arithmetic", "Add, subtract, multiply and divide in your head", "+"),
    PATTERNS("Word problems", "Spot the clues and choose the right formula", "%"),
    SPEED("Calculation speed", "Learn shortcuts and build up to timed drills", "x²")
}

data class GuidedStep(
    val expression: String,
    val instruction: String,
    val options: List<String>,
    val answer: Int,
    val hint: String
)

data class Starter(val id: String, val title: String, val symbol: String, val steps: List<GuidedStep>,
                   val takeaway: String)

private val addition = Starter("intro-add", "Make a round number", "+", listOf(
    GuidedStep("48 + 17", "First, get 48 to 50. How much do you need to move from 17?",
        listOf("1", "2", "8"), 1, "Count up from 48 to 50."),
    GuidedStep("50 + (17 − 2)", "You moved 2 to the left. What’s left of 17?",
        listOf("15", "17", "19"), 0, "Split 17 into 2 and the amount left over."),
    GuidedStep("50 + 15", "Now add the round number and the remainder.",
        listOf("55", "63", "65"), 2, "Add 10 to 50, then add 5."),
    GuidedStep("39 + 26", "Your turn. Move 1 from 26 to 39. What’s the sum?",
        listOf("64", "66", "65"), 2, "40 + 25 gives the same sum.")
), "39 + 26 = 40 + 25 = 65. Move a little from one number to the other to make a ten.")

private val subtraction = Starter("intro-subtract", "Round and give back", "−", listOf(
    GuidedStep("83 − 29", "Which round number is just above 29?",
        listOf("20", "30", "40"), 1, "Go one step past 29."),
    GuidedStep("83 − 30", "Take away three tens. What remains?",
        listOf("53", "63", "54"), 0, "8 tens minus 3 tens leaves 5 tens."),
    GuidedStep("53 + ?", "You took away 1 too many. What is 83 − 29?",
        listOf("52", "53", "54"), 2, "Give 1 back to 53."),
    GuidedStep("72 − 38", "Your turn. Subtract 40 and give back 2.",
        listOf("30", "34", "36"), 1, "72 minus 40 is 32. You still need to add 2.")
), "72 − 38 = 72 − 40 + 2 = 34. Give back the extra amount you subtracted.")

private val multiply = Starter("intro-multiply", "Multiply by 25", "×", listOf(
    GuidedStep("48 × 25", "Which fraction of 100 is 25?",
        listOf("Half", "A quarter", "A fifth"), 1, "Four lots of 25 make 100."),
    GuidedStep("48 × (100 ÷ 4)", "Divide 48 by 4 first. What do you get?",
        listOf("12", "14", "16"), 0, "Halve 48 to get 24, then halve it again."),
    GuidedStep("12 × 100", "Now multiply by 100.",
        listOf("120", "1200", "12000"), 1, "Move the digits two places to the left."),
    GuidedStep("36 × 25", "Your turn. Find a quarter of 36 and multiply by 100.",
        listOf("600", "800", "900"), 2, "Half of 36 is 18. Half of 18 is 9.")
), "36 × 25 = 9 × 100 = 900. For ×25, halve twice and multiply by 100.")

private val divide = Starter("intro-divide", "Divide by 5", "÷", listOf(
    GuidedStep("85 ÷ 5", "Double both numbers so you can divide by 10. What is double 85?",
        listOf("160", "165", "170"), 2, "Double 80 and double 5, then add them."),
    GuidedStep("170 ÷ 10", "Move the decimal point one place left.",
        listOf("17", "34", "85"), 0, "How many tens make 170?"),
    GuidedStep("145 ÷ 5", "Your turn. Double 145 and divide by 10.",
        listOf("19", "29", "39"), 1, "145 + 145 gives 290.")
), "145 ÷ 5 = 290 ÷ 10 = 29. Doubling both numbers keeps the quotient the same.")

private val reverse = Starter("intro-reverse", "Find the original price", "%", listOf(
    GuidedStep("After a 20% increase, a bag costs ₹600. What was its original price?",
        "What does ₹600 represent?", listOf("Original price", "Amount added", "Final price"), 2,
        "The word “after” tells you ₹600 is the price following the increase."),
    GuidedStep("Original = 100%", "The price went up by 20%. What percentage does ₹600 represent?",
        listOf("80%", "120%", "20%"), 1, "Start with 100% and add 20 percentage points."),
    GuidedStep("120% = ₹600", "We want 100%. Which calculation works?",
        listOf("600 × 100 ÷ 120", "600 − 20", "600 × 0.8"), 0,
        "Divide by 120 to find 1%, then multiply by 100. The 20% was based on the original price."),
    GuidedStep("₹600 ÷ 12 × 10", "Cancel a zero from 100 and 120. What was the original price?",
        listOf("₹480", "₹500", "₹580"), 1, "600 divided by 12 is 50. Multiply that by 10."),
    GuidedStep("After a 25% rise, a fee is ₹750.", "Your turn. What was the fee before the rise?",
        listOf("₹600", "₹625", "₹700"), 0, "125% is five quarters. Divide 750 by 5 and multiply by 4.")
), "₹750 × 100 ÷ 125 = ₹600. When the final value follows a rise of r%, multiply it by 100 ÷ (100 + r).")

data class PathItem(val id: String, val title: String, val symbol: String, val starter: Starter? = null) {
    constructor(lesson: Starter) : this(lesson.id, lesson.title, lesson.symbol, lesson)

    fun complete(progress: LessonProgress?) = if (starter != null)
        progress?.steps == starter.steps.size else progress?.check == Outcome.CORRECT
}

fun ContentBank.path(focus: Focus): List<PathItem> {
    val basics = listOf(addition, subtraction, multiply, divide).map(::PathItem)
    val pattern = listOf(PathItem(reverse))
    val lessons = tricks.map { PathItem(it.id, it.title, if (it.topicId == "speed") "x²" else "%") }
    return when (focus) {
        Focus.BASICS -> basics + lessons + pattern
        Focus.PATTERNS -> pattern + lessons.sortedBy { it.symbol != "%" } + basics
        Focus.SPEED -> lessons + basics + pattern
    }
}

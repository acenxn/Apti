package com.acenxn.apti.domain.model

import kotlin.random.Random

enum class Subject(val topicId: String, val skill: String, val heading: String) {
    PROFIT("profit", "profit-margin", "Cost or selling price?"),
    RATIO("ratio", "equivalent-ratios", "What does one part mean?"),
    MEAN("averages", "arithmetic-mean", "Think in totals"),
    WORK("work", "work-rates", "How much gets done each day?"),
    TRAVEL("motion", "constant-speed", "Which distances and speeds count?");

    val patterns get() = Aptitude.entries.filter { it.subject == this }
    companion object {
        fun forTopic(id: String) = entries.find { it.topicId == id }
    }
}

enum class Aptitude(val subject: Subject, override val title: String, override val clue: String,
                    override val formula: String) : WordPattern {
    GAIN(Subject.PROFIT, "Profit on cost", "Selling above cost", "Profit % = gain ÷ cost × 100"),
    LOSS(Subject.PROFIT, "Loss on cost", "Selling below cost", "Loss % = loss ÷ cost × 100"),
    MARGIN(Subject.PROFIT, "Profit margin", "Profit as a share of sales", "Margin % = gain ÷ selling price × 100"),
    SELL(Subject.PROFIT, "Set the selling price", "Add a markup to cost", "Price = cost × (100 + markup %) ÷ 100"),
    COST(Subject.PROFIT, "Recover the cost", "Work backwards from a loss", "Cost = selling price × 100 ÷ (100 − loss %)"),

    SPLIT(Subject.RATIO, "Divide a total", "Both shares together are known", "Share = total ÷ sum of parts × requested parts"),
    GAP(Subject.RATIO, "Use the difference", "One person gets more", "Share = gap ÷ difference in parts × requested parts"),
    SCALE(Subject.RATIO, "Scale a recipe", "One ingredient is known", "Needed = known amount ÷ known parts × wanted parts"),
    UNIT(Subject.RATIO, "Direct proportion", "More items at the same unit price", "Cost = known cost ÷ known count × new count"),
    INVERSE(Subject.RATIO, "Inverse proportion", "Same order, more machines", "New time = old time × old count ÷ new count"),

    CENTER(Subject.MEAN, "Evenly spaced values", "Equal gaps around a centre", "Mean = (first + last) ÷ 2"),
    MISSING(Subject.MEAN, "Missing score", "One result is hidden", "Missing = mean × count − known total"),
    JOIN(Subject.MEAN, "A new member", "One person joins the group", "New mean = (old total + new value) ÷ new count"),
    SWAP(Subject.MEAN, "Replace a value", "Same group size, different total", "New value = old value + count × rise in mean"),
    WEIGHTED(Subject.MEAN, "Combine two groups", "Unequal groups have different weights", "Mean = sum of group totals ÷ total count"),

    TEAM(Subject.WORK, "Work together", "Both workers start together", "Days = product of solo times ÷ sum of solo times"),
    CREW(Subject.WORK, "Change the crew", "A fixed job with identical workers", "Days = total worker-days ÷ new crew size"),
    LEFT(Subject.WORK, "Work left over", "Someone starts before help arrives", "Days left = remaining work ÷ joint daily output"),
    SOLO(Subject.WORK, "Find a solo time", "Joint time and one solo time are known", "Solo rate = joint rate − known rate"),
    DRAIN(Subject.WORK, "A leaking tank", "One pipe works against another", "Fill time = capacity ÷ (inflow − outflow)"),

    DISTANCE(Subject.TRAVEL, "Find the distance", "Speed and duration are given", "Distance = speed × time"),
    SPEED(Subject.TRAVEL, "Find the speed", "Distance per hour", "Speed = distance ÷ time"),
    TIME(Subject.TRAVEL, "Find travel time", "How long will it take?", "Time = distance ÷ speed"),
    MEET(Subject.TRAVEL, "Moving towards each other", "Both vehicles close the gap", "Time = gap ÷ sum of speeds"),
    TRAIN(Subject.TRAVEL, "Pass a platform", "The entire train must clear it", "Seconds = (train length + platform length) ÷ speed in m/s");

    override val id get() = "aptitude-${name.lowercase()}"
    override val count get() = 32

    override fun problem(index: Int): WordProblem {
        require(index in 0 until count)
        val builder = Exercise(this, index)
        return when (subject) {
            Subject.PROFIT -> builder.trade()
            Subject.RATIO -> builder.ratios()
            Subject.MEAN -> builder.means()
            Subject.WORK -> builder.work()
            Subject.TRAVEL -> builder.motion()
        }
    }
}

internal class Exercise(val pattern: Aptitude, val index: Int) {
    val n = index + 3
    val random = Random(pattern.ordinal * pattern.count + index)
    fun choice(correct: String, wrong: String, other: String): Choice {
        val options = listOf(correct, wrong, other).shuffled(random)
        return Choice(options, options.indexOf(correct))
    }

    fun build(story: String, answer: Int, unit: String, ask: String, recognition: Choice,
              reason: String, setup: Choice, hint: String, shortcut: String, finish: String,
              traditional: String, bars: ComparisonBars): WordProblem {
        val question = Question("${pattern.id}/$index", pattern.subject.topicId, pattern.subject.skill,
            Difficulty.MEDIUM, 60, story, KeypadQuestion(listOf(answer.toString()), 7, false, false),
            Solution(Method(8, listOf(shortcut, finish)),
                Method(45, listOf(reason, pattern.formula, traditional, "Answer = $answer$unit."))))
        return WordProblem(question, ask, recognition, setup, reason, hint, bars)
    }
}

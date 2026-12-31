package com.acenxn.apti.domain.model

interface WordPattern : CheckedLesson {
    val title: String
    val clue: String
    val formula: String
    val count: Int
    override val completionStep get() = 3
    fun problem(index: Int): WordProblem
}

data class ComparisonBars(val first: String, val a: Int, val second: String, val b: Int)

data class WordProblem(
    val question: Question,
    val ask: String,
    val base: Choice,
    val setup: Choice,
    val baseHint: String,
    val setupHint: String,
    val bars: ComparisonBars
) {
    val answer get() = (question.payload as KeypadQuestion).acceptedAnswers.single()
}

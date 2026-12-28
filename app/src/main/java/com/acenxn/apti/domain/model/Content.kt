package com.acenxn.apti.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable data class Subtopic(val id: String, val title: String)
@Serializable data class Topic(val id: String, val title: String, val subtopics: List<Subtopic>)
@Serializable data class Method(val estimatedSeconds: Int, val steps: List<String>)
@Serializable data class Solution(val shortcut: Method, val traditional: Method)
@Serializable enum class Difficulty { EASY, MEDIUM, HARD }

@Serializable
data class Trick(
    val id: String,
    val topicId: String,
    val subtopicId: String,
    val title: String,
    val steps: List<TrickStep>,
    val timedCheckQuestionId: String
)

@Serializable
sealed interface TrickStep {
    val instruction: String

    @Serializable @SerialName("highlight")
    data class Highlight(override val instruction: String, val tokens: List<String>,
                         val indices: List<Int>) : TrickStep

    @Serializable @SerialName("tap_choice")
    data class TapChoice(override val instruction: String, val choice: Choice) : TrickStep

    @Serializable @SerialName("multiply")
    data class Multiply(override val instruction: String, val left: Int, val right: Int) : TrickStep {
        val answer: Long get() = left.toLong() * right
    }

    @Serializable @SerialName("combine")
    data class Combine(override val instruction: String, val pieces: List<String>) : TrickStep {
        val result: String get() = pieces.joinToString("")
    }
}

@Serializable data class Choice(val options: List<String>, val correctIndex: Int)
@Serializable data class PairItem(val id: String, val left: String, val right: String)
@Serializable data class Blank(val prompt: String, val choice: Choice)
@Serializable enum class Comparison { LEFT, RIGHT, EQUAL }

@Serializable
data class Question(
    val id: String,
    val topicId: String,
    val subtopicId: String,
    val difficulty: Difficulty,
    val timeLimitSeconds: Int,
    val prompt: String,
    val payload: QuestionPayload,
    val solution: Solution
) {
    val engine: Engine get() = when (payload) {
        is KeypadQuestion -> Engine.KEYPAD
        is MatchPairQuestion -> Engine.MATCH_PAIR
        is StepBuilderQuestion -> Engine.STEP_BUILDER
        is SpeedDuelQuestion -> Engine.SPEED_DUEL
    }
}

@Serializable sealed interface QuestionPayload

@Serializable @SerialName("keypad")
data class KeypadQuestion(
    val acceptedAnswers: List<String>,
    val maxDigits: Int,
    val allowDecimal: Boolean,
    val allowNegative: Boolean
) : QuestionPayload

@Serializable @SerialName("match_pair")
data class MatchPairQuestion(val pairs: List<PairItem>) : QuestionPayload

@Serializable @SerialName("step_builder")
data class StepBuilderQuestion(val blanks: List<Blank>) : QuestionPayload

@Serializable @SerialName("speed_duel")
data class SpeedDuelQuestion(val left: String, val right: String, val correct: Comparison) : QuestionPayload

data class ContentBank(val topics: List<Topic>, val tricks: List<Trick>, val questions: List<Question>) {
    val checks = tricks.map { it.timedCheckQuestionId }.toSet()
    val practice = questions.filterNot { it.id in checks }
}

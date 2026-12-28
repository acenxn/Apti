package com.acenxn.apti.data.content

import com.acenxn.apti.data.content.dto.BankDto
import com.acenxn.apti.domain.model.*

private val decimal = Regex("-?(0|[1-9][0-9]*)([.][0-9]+)?")

private fun List<String>.valid(min: Int = 1) = size >= min && none(String::isBlank)
private fun List<String>.unique(min: Int = 1) = valid(min) && distinct().size == size
private fun Choice.valid() = options.unique(2) && correctIndex in options.indices
private fun Method.valid() = estimatedSeconds > 0 && steps.valid()

internal fun validate(bank: BankDto) {
    require(bank.schemaVersion == 1) { "Unsupported schemaVersion ${bank.schemaVersion}" }
    require(bank.contentVersion > 0) { "Invalid contentVersion" }
    val topics = bank.topics.associateBy { it.id }
    val questions = bank.questions.associateBy { it.id }
    val ids = bank.topics.map { it.id } + bank.tricks.map { it.id } +
        bank.questions.map { it.id } + bank.topics.flatMap { t -> t.subtopics.map { it.id } }
    require(ids.unique()) { "Duplicate or blank content ID" }
    require(topics.isNotEmpty() && questions.isNotEmpty()) { "Missing topics or questions" }
    for (topic in bank.topics) {
        require(topic.title.isNotBlank() && topic.subtopics.isNotEmpty() &&
            topic.subtopics.all { it.title.isNotBlank() }) { "Invalid topic ${topic.id}" }
    }
    for (q in bank.questions) {
        require(topics[q.topicId]?.subtopics?.any { it.id == q.subtopicId } == true) {
            "${q.id}: unknown topic or subtopic"
        }
        require(q.prompt.isNotBlank() && q.timeLimitSeconds > 0) { "${q.id}: invalid prompt or timer" }
        require(q.solution.shortcut.valid() && q.solution.shortcut.steps.size == 2 &&
            q.solution.traditional.valid()) { "${q.id}: invalid solution" }
        val valid = when (val p = q.payload) {
            is KeypadQuestion -> p.acceptedAnswers.unique() && p.acceptedAnswers.all {
                decimal.matches(it) && it.count(Char::isDigit) <= p.maxDigits &&
                    (p.allowDecimal || '.' !in it) && (p.allowNegative || '-' !in it)
            }
            is MatchPairQuestion -> p.pairs.map { it.id }.unique(2) &&
                p.pairs.map { it.left }.unique() && p.pairs.map { it.right }.unique()
            is StepBuilderQuestion -> p.blanks.size in 2..3 &&
                p.blanks.all { it.prompt.isNotBlank() && it.choice.valid() }
            is SpeedDuelQuestion -> p.left.isNotBlank() && p.right.isNotBlank()
        }
        require(valid) { "${q.id}: invalid ${q.engine} payload" }
    }
    for (t in bank.tricks) {
        val check = questions[t.timedCheckQuestionId]
        require(check?.topicId == t.topicId && check.subtopicId == t.subtopicId) {
            "${t.id}: missing or unrelated timed check"
        }
        require(t.title.isNotBlank() && t.steps.size in 3..4) { "${t.id}: expected title and 3–4 steps" }
        t.steps.forEachIndexed { i, step ->
            val valid = when (step) {
                is TrickStep.Highlight -> step.tokens.valid() && step.indices.isNotEmpty() &&
                    step.indices.all { it in step.tokens.indices }
                is TrickStep.TapChoice -> step.choice.valid()
                is TrickStep.Multiply -> true
                is TrickStep.Combine -> step.pieces.valid(2)
            }
            require(step.instruction.isNotBlank() && valid) { "${t.id}: invalid step $i" }
        }
    }
}

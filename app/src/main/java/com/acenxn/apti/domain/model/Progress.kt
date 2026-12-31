package com.acenxn.apti.domain.model

enum class Engine { KEYPAD, MATCH_PAIR, STEP_BUILDER, SPEED_DUEL }
enum class Mode { PRACTICE, CHECK, WARM_UP }
enum class SessionStatus { ACTIVE, COMPLETED, EXPIRED, ABANDONED }
enum class Outcome { CORRECT, INCORRECT, TIMEOUT }

data class TopicStats(
    val topicId: String,
    val attempts: Long,
    val accuracyPercent: Double,
    val averageSeconds: Double
)

data class DashboardProgress(
    val topics: List<TopicStats> = emptyList(),
    val streak: Int = 0,
    val completedToday: Boolean = false,
    val lessons: Map<String, LessonProgress> = emptyMap(),
    val bestStreak: Int = 0
)

data class LessonProgress(val steps: Int, val check: Outcome?)

data class Answer(val question: Question, val outcome: Outcome, val elapsedMs: Long)

interface CheckedLesson {
    val id: String
    val completionStep: Int
}

data class SessionResult(
    val id: String,
    val mode: Mode,
    val startMs: Long,
    val answers: List<Answer>,
    val status: SessionStatus,
    val trick: Trick? = null,
    val checkedLesson: CheckedLesson? = null
)

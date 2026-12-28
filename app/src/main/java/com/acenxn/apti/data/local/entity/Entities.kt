package com.acenxn.apti.data.local.entity

import androidx.room.*
import com.acenxn.apti.domain.model.*
import java.time.LocalDate

@Entity(tableName = "sessions")
data class PracticeSessionEntity(
    @PrimaryKey val id: String,
    val mode: Mode,
    val startedMs: Long,
    val questionCount: Int,
    val endedMs: Long? = null,
    val status: SessionStatus = SessionStatus.ACTIVE
) {
    init {
        require(questionCount > 0 && (mode != Mode.WARM_UP || questionCount == 10))
        require((endedMs == null) == (status == SessionStatus.ACTIVE))
        require(endedMs == null || endedMs >= startedMs)
    }
}

@Entity(
    tableName = "attempts",
    primaryKeys = ["sessionId", "position"],
    indices = [Index("topicId")],
    foreignKeys = [ForeignKey(
        entity = PracticeSessionEntity::class,
        parentColumns = ["id"], childColumns = ["sessionId"]
    )]
)
data class QuestionAttemptEntity(
    val sessionId: String,
    val position: Int,
    val questionId: String,
    val topicId: String,
    val engine: Engine,
    val outcome: Outcome,
    val elapsedMs: Long,
    val recordedMs: Long
) {
    init { require(position >= 0 && elapsedMs >= 0) }
}

@Entity(tableName = "trick_progress")
data class TrickProgressEntity(
    @PrimaryKey val trickId: String,
    val completedSteps: Int,
    val completed: Boolean,
    val lastCheck: Outcome?,
    val lastPracticedMs: Long
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val day: LocalDate,
    val score: Int,
    val durationMs: Long
)

@Entity(tableName = "progress")
data class UserProgressEntity(
    @PrimaryKey val profileId: Int = 1,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastDay: LocalDate? = null
) {
    fun streakOn(today: LocalDate): Int =
        if (lastDay == null || lastDay.isBefore(today.minusDays(1))) 0 else currentStreak
}

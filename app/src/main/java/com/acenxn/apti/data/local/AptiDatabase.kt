package com.acenxn.apti.data.local

import androidx.room.*
import com.acenxn.apti.data.local.converter.DateConverter
import com.acenxn.apti.data.local.dao.*
import com.acenxn.apti.data.local.entity.*
import com.acenxn.apti.domain.model.*
import java.time.Instant
import java.time.ZoneId

@Database(
    entities = [PracticeSessionEntity::class, QuestionAttemptEntity::class,
        TrickProgressEntity::class, DailyActivityEntity::class, UserProgressEntity::class],
    version = 1, exportSchema = true
)
@TypeConverters(DateConverter::class)
abstract class AptiDatabase : RoomDatabase() {
    abstract fun attempts(): AttemptDao
    abstract fun sessions(): SessionDao
    abstract fun tricks(): TrickProgressDao
    abstract fun days(): DailyActivityDao
    abstract fun progress(): UserProgressDao

    suspend fun record(attempt: QuestionAttemptEntity) = withTransaction {
        val session = requireNotNull(sessions().get(attempt.sessionId))
        require(session.status == SessionStatus.ACTIVE && attempt.position < session.questionCount)
        attempts().insert(attempt)
    }

    suspend fun finish(
        id: String,
        endMs: Long,
        status: SessionStatus,
        zone: ZoneId = ZoneId.systemDefault()
    ) = withTransaction {
        val session = requireNotNull(sessions().get(id))
        require(session.status == SessionStatus.ACTIVE && status != SessionStatus.ACTIVE)
        val answers = attempts().forSession(id)
        val duration = endMs - session.startedMs
        val warmUp = session.mode == Mode.WARM_UP
        if (status == SessionStatus.COMPLETED) {
            require(answers.size == session.questionCount)
            require(!warmUp || duration <= 120_000)
        }
        sessions().update(session.copy(endedMs = endMs, status = status))
        if (!warmUp || status != SessionStatus.COMPLETED) return@withTransaction

        val day = Instant.ofEpochMilli(endMs).atZone(zone).toLocalDate()
        val old = progress().get() ?: UserProgressEntity()
        // Ignore repeat completions and clock rollbacks.
        if (old.lastDay != null && !day.isAfter(old.lastDay)) return@withTransaction
        val streak = old.streakOn(day) + 1
        days().insert(DailyActivityEntity(day, answers.count { it.outcome == Outcome.CORRECT }, duration))
        progress().save(old.copy(currentStreak = streak,
            longestStreak = maxOf(streak, old.longestStreak), lastDay = day))
    }
}

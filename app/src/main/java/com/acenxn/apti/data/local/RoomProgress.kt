package com.acenxn.apti.data.local

import androidx.room.withTransaction
import com.acenxn.apti.data.local.entity.*
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.domain.repository.ProgressRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import java.time.LocalDate

private val localDay = flow {
    while (true) {
        emit(LocalDate.now())
        delay(60_000)
    }
}.distinctUntilChanged()

class RoomProgress(private val db: AptiDatabase) : ProgressRepository {
    override val dashboard = combine(
        db.attempts().slowestFirst(), db.progress().observe(), db.tricks().all(), localDay
    ) { stats, user, lessons, today ->
        DashboardProgress(stats, user?.streakOn(today) ?: 0, user?.lastDay == today,
            lessons.associate { it.trickId to LessonProgress(it.completedSteps, it.lastCheck) },
            user?.longestStreak ?: 0)
    }

    override suspend fun advance(id: String, steps: Int, completed: Boolean) = db.withTransaction {
        val previous = db.tricks().get(id)
        if (steps > (previous?.completedSteps ?: 0)) {
            db.tricks().save(TrickProgressEntity(id, steps, completed, null, System.currentTimeMillis()))
        }
    }

    // Each snapshot can safely be retried. Only append new slots to an open drill.
    override suspend fun save(result: SessionResult) = db.withTransaction {
        val old = db.sessions().get(result.id)
        if (old != null && old.status != SessionStatus.ACTIVE) return@withTransaction
        if (old == null) {
            db.sessions().start(PracticeSessionEntity(result.id, result.mode, result.startMs,
                if (result.mode == Mode.WARM_UP) 10 else 1))
        }
        val recorded = db.attempts().forSession(result.id).size
        var time = result.startMs
        result.answers.forEachIndexed { position, answer ->
            time += answer.elapsedMs
            val q = answer.question
            if (position >= recorded) db.record(QuestionAttemptEntity(result.id, position,
                q.id, q.topicId, q.engine, answer.outcome, answer.elapsedMs, time))
        }
        if (result.status != SessionStatus.ACTIVE) db.finish(result.id, time, result.status)
        result.checkedLesson?.let { lesson ->
            if (result.answers.single().outcome == Outcome.CORRECT) {
                advance(lesson.id, lesson.completionStep, true)
            }
        }
        result.trick?.let { trick ->
            db.tricks().save(TrickProgressEntity(trick.id, trick.steps.size, true,
                result.answers.single().outcome, time))
        }
        Unit
    }
}

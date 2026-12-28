package com.acenxn.apti.data.local.dao

import androidx.room.*
import com.acenxn.apti.data.local.entity.*
import com.acenxn.apti.domain.model.TopicStats
import kotlinx.coroutines.flow.Flow

@Dao
interface AttemptDao {
    @Insert suspend fun insert(attempt: QuestionAttemptEntity)

    @Query("SELECT * FROM attempts WHERE sessionId = :id ORDER BY position")
    suspend fun forSession(id: String): List<QuestionAttemptEntity>

    @Query("""
        SELECT topicId, COUNT(*) AS attempts,
               AVG(CASE WHEN outcome = 'CORRECT' THEN 100.0 ELSE 0.0 END) AS accuracyPercent,
               AVG(elapsedMs) / 1000.0 AS averageSeconds
        FROM attempts GROUP BY topicId ORDER BY averageSeconds DESC, topicId
    """)
    fun slowestFirst(): Flow<List<TopicStats>>
}

@Dao
interface SessionDao {
    @Insert suspend fun start(session: PracticeSessionEntity)
    @Update suspend fun update(session: PracticeSessionEntity)
    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun get(id: String): PracticeSessionEntity?
    @Query("SELECT * FROM sessions ORDER BY startedMs DESC")
    fun history(): Flow<List<PracticeSessionEntity>>
}

@Dao
interface TrickProgressDao {
    @Query("SELECT * FROM trick_progress")
    fun all(): Flow<List<TrickProgressEntity>>
    @Query("SELECT * FROM trick_progress WHERE trickId = :id")
    suspend fun get(id: String): TrickProgressEntity?
    @Upsert suspend fun save(progress: TrickProgressEntity)
    @Query("SELECT * FROM trick_progress WHERE trickId = :id")
    fun observe(id: String): Flow<TrickProgressEntity?>
}

@Dao
interface DailyActivityDao {
    @Insert suspend fun insert(activity: DailyActivityEntity)
    @Query("SELECT * FROM daily_activity ORDER BY day DESC")
    fun calendar(): Flow<List<DailyActivityEntity>>
}

@Dao
interface UserProgressDao {
    @Upsert suspend fun save(progress: UserProgressEntity)
    @Query("SELECT * FROM progress WHERE profileId = 1")
    fun observe(): Flow<UserProgressEntity?>
    @Query("SELECT * FROM progress WHERE profileId = 1")
    suspend fun get(): UserProgressEntity?
}

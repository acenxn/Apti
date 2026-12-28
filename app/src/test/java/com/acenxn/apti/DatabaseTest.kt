package com.acenxn.apti

import androidx.room.Room
import com.acenxn.apti.data.content.ContentLoader
import com.acenxn.apti.data.local.AptiDatabase
import com.acenxn.apti.data.local.RoomProgress
import com.acenxn.apti.data.local.entity.*
import com.acenxn.apti.domain.model.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.Config
import java.time.ZoneOffset

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DatabaseTest {
    private val app get() = RuntimeEnvironment.getApplication()
    private lateinit var db: AptiDatabase

    @Before fun open() {
        db = Room.inMemoryDatabaseBuilder(app, AptiDatabase::class.java).build()
    }

    @After fun close() = db.close()

    @Test fun launchesOfflineEntryPoint() {
        Robolectric.buildActivity(MainActivity::class.java).use { controller ->
            val activity = controller.setup().get()
            assertTrue(activity.application is AptiApplication)
            assertTrue(activity.window.decorView.isAttachedToWindow)
        }
    }

    @Test fun trickProgressSurvivesReopening() = runBlocking {
        val name = "progress-test.db"
        suspend fun withFile(block: suspend (AptiDatabase) -> Unit) {
            val file = Room.databaseBuilder(app, AptiDatabase::class.java, name).build()
            try { block(file) } finally { file.close() }
        }
        val saved = TrickProgressEntity("speed-lesson", 4, true, Outcome.CORRECT, 2000)
        try {
            withFile { it.tricks().save(saved) }
            withFile { assertEquals(saved, it.tricks().observe(saved.trickId).first()) }
        } finally {
            app.deleteDatabase(name)
        }
    }

    @Test fun packagedAssetsLoad() = runBlocking {
        val bank = ContentLoader(app.assets).load()
        assertEquals(8, bank.practice.size)
        assertEquals(2, bank.checks.size)
    }

    @Test fun statisticsAndIncompleteSession() = runBlocking {
        assertTrue(db.attempts().slowestFirst().first().isEmpty())
        db.sessions().start(PracticeSessionEntity("s", Mode.PRACTICE, 0, 4))
        listOf(Outcome.CORRECT, Outcome.TIMEOUT, Outcome.INCORRECT).forEachIndexed { i, result ->
            db.record(QuestionAttemptEntity("s", i, "q$i", if (i < 2) "speed" else "percent",
                Engine.KEYPAD, result, listOf(1500L, 4000L, 1000L)[i], 7000))
        }
        db.finish("s", 8000, SessionStatus.ABANDONED)
        assertEquals(listOf(TopicStats("speed", 2, 50.0, 2.75), TopicStats("percent", 1, 0.0, 1.0)),
            db.attempts().slowestFirst().first())
    }

    private suspend fun warm(id: String, day: Int, count: Int = 10, duration: Long = 120000) {
        val start = day * 86400000L
        db.sessions().start(PracticeSessionEntity(id, Mode.WARM_UP, start, 10))
        repeat(count) {
            db.record(QuestionAttemptEntity(id, it, "q$it", "speed", Engine.KEYPAD,
                Outcome.INCORRECT, 1000, start + (it + 1) * 1000))
        }
        db.finish(id, start + duration, SessionStatus.COMPLETED, ZoneOffset.UTC)
    }

    @Test fun streakIgnoresRepeatsAndResetsAfterGap() = runBlocking {
        warm("a", 1)
        warm("b", 1)
        warm("c", 2)
        assertEquals(2, db.progress().get()!!.currentStreak)
        warm("d", 4)
        assertEquals(3, db.days().calendar().first().size)
        assertEquals(1, db.progress().get()!!.currentStreak)
        assertEquals(2, db.progress().get()!!.longestStreak)
    }

    @Test fun rejectsLateAndIncompleteCompletions() = runBlocking {
        assertTrue(runCatching { warm("late", 1, duration = 120001) }.exceptionOrNull() is IllegalArgumentException)
        assertTrue(runCatching { warm("partial", 2, count = 9) }.exceptionOrNull() is IllegalArgumentException)
        assertEquals(SessionStatus.ACTIVE, db.sessions().get("late")!!.status)
        db.finish("late", 86400000L + 120001, SessionStatus.EXPIRED)
        assertNull(db.progress().get())
    }

    @Test fun repositoryReopensWithoutDuplicatingDrillOrCheck() = runBlocking {
        val name = "dashboard-test.db"
        val bank = ContentLoader(app.assets).load()
        val trick = bank.tricks.first()
        val check = bank.questions.single { it.id == trick.timedCheckQuestionId }
        val answers = SpeedMath.warmUp(1).map { Answer(it, Outcome.CORRECT, 1000) }
        val end = System.currentTimeMillis()
        val drill = SessionResult("warm", Mode.WARM_UP, end - 10000, answers, SessionStatus.COMPLETED)
        suspend fun withFile(block: suspend (RoomProgress) -> Unit) {
            val file = Room.databaseBuilder(app, AptiDatabase::class.java, name).build()
            try { block(RoomProgress(file)) } finally { file.close() }
        }
        try {
            withFile { repository ->
                repository.advance(trick, 2)
                repository.save(SessionResult("check", Mode.CHECK, end - 2000,
                    listOf(Answer(check, Outcome.INCORRECT, 2000)), SessionStatus.COMPLETED, trick))
                repository.save(drill.copy(answers = answers.take(3), status = SessionStatus.ACTIVE))
                repository.save(drill)
            }
            withFile { repository ->
                repository.save(drill)
                val state = repository.dashboard.first()
                assertEquals(11L, state.topics.single().attempts)
                assertEquals(12000.0 / 11000, state.topics.single().averageSeconds, 0.001)
                assertEquals(1000.0 / 11, state.topics.single().accuracyPercent, 0.001)
                assertEquals(1, state.streak)
                assertTrue(state.completedToday)
                assertEquals(LessonProgress(4, Outcome.INCORRECT), state.lessons[trick.id])
            }
        } finally {
            app.deleteDatabase(name)
        }
    }
}

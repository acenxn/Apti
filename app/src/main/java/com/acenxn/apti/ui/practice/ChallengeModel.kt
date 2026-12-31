package com.acenxn.apti.ui.practice

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.acenxn.apti.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

enum class Stage { INTRO, COUNTDOWN, PLAY, FEEDBACK, PAUSE, RESULT }

data class Run(
    val seed: Long,
    val stage: Stage = Stage.INTRO,
    val left: Long = 60_000,
    val position: Int = 0,
    val score: Int = 0,
    val combo: Int = 0,
    val bestCombo: Int = 0,
    val correct: Int = 0,
    val earned: Int = 0,
    val misses: List<Int> = emptyList(),
    val durations: List<Long> = emptyList()
)

class ChallengeModel(
    val exam: Boolean,
    private val saved: SavedStateHandle,
    private val saveAnswer: (Answer) -> Unit,
    private val saveBest: (Int) -> Unit,
    private val now: () -> Long = SystemClock::elapsedRealtime
) : ViewModel() {
    private var deadline = saved.get<Long>("deadline") ?: 0L
    private val state = MutableStateFlow(Run(
        saved.get<Long>("seed") ?: Random.nextLong(), saved["stage"] ?: Stage.INTRO,
        saved["left"] ?: 60_000L, saved["index"] ?: 0, saved["score"] ?: 0,
        saved["combo"] ?: 0, saved["peak"] ?: 0, saved["correct"] ?: 0,
        saved["earned"] ?: 0, saved.get<IntArray>("misses")?.toList().orEmpty(),
        saved.get<LongArray>("durations")?.toList().orEmpty()))
    val run = state.asStateFlow()
    var paper: List<PlacementItem> = if (exam) Challenges.placement(state.value.seed) else emptyList()
        private set

    private fun set(s: Run) {
        saved["deadline"] = deadline
        saved["seed"] = s.seed
        saved["stage"] = s.stage
        saved["left"] = s.left
        saved["index"] = s.position
        saved["score"] = s.score
        saved["combo"] = s.combo
        saved["peak"] = s.bestCombo
        saved["correct"] = s.correct
        saved["earned"] = s.earned
        saved["misses"] = s.misses.toIntArray()
        saved["durations"] = s.durations.toLongArray()
        state.value = s
    }

    fun start() {
        val seed = Random.nextLong()
        if (exam) paper = Challenges.placement(seed)
        deadline = now()+3000
        set(Run(seed, Stage.COUNTDOWN, 3000))
    }

    fun tick() {
        val s = state.value
        val left = deadline - now()
        if (s.stage != Stage.PLAY && s.stage != Stage.COUNTDOWN && s.stage != Stage.FEEDBACK) return
        if (left <= 0) {
            if (s.stage == Stage.COUNTDOWN) {
                deadline = now()+60_000
                set(s.copy(stage = Stage.PLAY, left = 60_000))
            } else if (exam) answer(s.position, false)
            else finish(s)
        } else if (s.stage == Stage.FEEDBACK && left <= s.left - 650) {
            set(s.copy(stage = Stage.PLAY, position = s.position+1, left = left))
        } else if (s.stage != Stage.FEEDBACK) state.value = s.copy(left = left)
    }

    fun answer(position: Int, correct: Boolean) {
        val s = state.value
        if (s.stage != Stage.PLAY || s.position != position) return
        val time = now()
        val left = (deadline-time).coerceIn(0,60_000)
        if (left == 0L && !exam) return finish(s)
        val hit = correct && left > 0
        val combo = if (hit) s.combo+1 else 0
        val points = if (!hit) 0 else if (exam) 1 else 10 + 2*minOf(5, s.combo)
        val next = s.copy(score = s.score + points, combo = combo,
            bestCombo = maxOf(s.bestCombo, combo), correct = s.correct + if (hit) 1 else 0,
            misses = if (hit) s.misses else s.misses + position, earned = points, left = left)
        if (exam) {
            val outcome = when {
                left == 0L -> Outcome.TIMEOUT
                hit -> Outcome.CORRECT
                else -> Outcome.INCORRECT
            }
            saveAnswer(Answer(paper[position].question, outcome, 60_000-left))
            val result = next.copy(durations = s.durations + (60_000 - left))
            if (position == paper.lastIndex) finish(result)
            else {
                deadline = time + 60_000
                set(result.copy(position = position+1, left = 60_000))
            }
        } else set(next.copy(stage = Stage.FEEDBACK))
    }

    private fun finish(s: Run) {
        set(s.copy(stage = Stage.RESULT, left = 0))
        if (!exam) saveBest(s.score)
    }

    fun pause() {
        val s = state.value
        if (exam || s.stage !in listOf(Stage.PLAY, Stage.FEEDBACK, Stage.COUNTDOWN)) return
        val left = deadline-now()
        if (s.stage != Stage.COUNTDOWN && left <= 0) return finish(s)
        set(s.copy(stage = Stage.PAUSE, left = if (s.stage == Stage.COUNTDOWN) 60_000 else left,
            position = if (s.stage == Stage.FEEDBACK) s.position+1 else s.position))
    }

    fun resume() {
        val s = state.value
        if (s.stage != Stage.PAUSE) return
        deadline = now()+s.left
        set(s.copy(stage = Stage.PLAY))
    }
}

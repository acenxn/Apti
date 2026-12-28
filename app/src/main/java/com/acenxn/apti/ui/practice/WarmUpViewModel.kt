package com.acenxn.apti.ui.practice

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.acenxn.apti.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

const val DRILL_MS = 120_000L

class WarmUpViewModel(
    private val saved: SavedStateHandle,
    private val save: (SessionResult) -> Unit,
    private val now: () -> Long = SystemClock::elapsedRealtime
) : ViewModel() {
    val start = saved.get<Long>("start") ?: now().also { saved["start"] = it }
    private val id = saved.get<String>("id") ?: UUID.randomUUID().toString().also { saved["id"] = it }
    private val wallStart = saved.get<Long>("wall") ?: System.currentTimeMillis().also { saved["wall"] = it }
    val questions = SpeedMath.warmUp(UUID.fromString(id).leastSignificantBits)
    private val initial = saved.get<LongArray>("times") ?: longArrayOf()
    private val outcomes = saved.get<IntArray>("scores") ?: intArrayOf()
    private val state = MutableStateFlow(SessionResult(id, Mode.WARM_UP, wallStart,
        initial.mapIndexed { i, ms -> Answer(questions[i], Outcome.entries[outcomes[i]], ms) },
        saved.get<SessionStatus>("status") ?: SessionStatus.ACTIVE))
    val round = state.asStateFlow()

    fun answer(position: Int, correct: Boolean) {
        val previous = state.value
        if (previous.status != SessionStatus.ACTIVE || previous.answers.size != position) return
        val elapsed = (now() - start).coerceIn(0, DRILL_MS)
        val outcome = when {
            elapsed >= DRILL_MS -> Outcome.TIMEOUT
            correct -> Outcome.CORRECT
            else -> Outcome.INCORRECT
        }
        val answer = Answer(questions[position], outcome,
            elapsed - previous.answers.sumOf { it.elapsedMs })
        val status = when {
            outcome == Outcome.TIMEOUT -> SessionStatus.EXPIRED
            position == questions.lastIndex -> SessionStatus.COMPLETED
            else -> SessionStatus.ACTIVE
        }
        update(previous.copy(answers = previous.answers + answer, status = status))
    }

    fun leave() {
        val current = state.value
        if (current.status == SessionStatus.ACTIVE) {
            if (now() - start >= DRILL_MS) answer(current.answers.size, false)
            else update(current.copy(status = SessionStatus.ABANDONED))
        }
    }

    private fun update(result: SessionResult) {
        saved["times"] = result.answers.map { it.elapsedMs }.toLongArray()
        saved["scores"] = result.answers.map { it.outcome.ordinal }.toIntArray()
        saved["status"] = result.status
        state.value = result
        save(result)
    }
}

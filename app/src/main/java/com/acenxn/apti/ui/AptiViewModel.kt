package com.acenxn.apti.ui

import androidx.core.content.edit
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.domain.repository.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import java.util.UUID

class AptiViewModel(
    private val content: ContentRepository,
    private val progress: ProgressRepository,
    private val preferences: SharedPreferences
) : ViewModel() {
    private val best = MutableStateFlow(preferences.getInt("dashBest", 0))
    val dashBest = best.asStateFlow()

    fun saveBest(points: Int) {
        if (points <= best.value) return
        best.value = points
        preferences.edit { putInt("dashBest", points) }
    }

    private val selected = MutableStateFlow(Focus.entries.find { it.name == preferences.getString("focus", null) })
    val focus = selected.asStateFlow()

    fun choose(value: Focus) {
        preferences.edit { putString("focus", value.name) }
        selected.value = value
    }

    fun advance(lesson: VisualLesson, steps: Int) {
        writes.trySend { progress.advance(lesson.id, steps, steps == 2) }
    }

    fun advance(lesson: CheckedLesson, steps: Int) {
        writes.trySend { progress.advance(lesson.id, steps, false) }
    }

    fun advance(technique: Technique, steps: Int) {
        writes.trySend { progress.advance(technique.id, steps, steps == Technique.STAGES) }
    }

    fun advance(starter: Starter, steps: Int) {
        writes.trySend { progress.advance(starter.id, steps, steps == starter.steps.size) }
    }

    val dashboard = progress.dashboard.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardProgress())
    private val loading = MutableStateFlow<Result<ContentBank>?>(null)
    val bank = loading.asStateFlow()
    private val failed = MutableStateFlow(false)
    val saveFailed = failed.asStateFlow()
    private val writes = Channel<suspend () -> Unit>(Channel.UNLIMITED)
    private val retries = Channel<Unit>(Channel.CONFLATED)

    init {
        load()
        // Keep writes ordered even when the learner immediately leaves a question.
        viewModelScope.launch {
            for (write in writes) {
                while (true) {
                    try {
                        write()
                        failed.value = false
                        break
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        failed.value = true
                        retries.receive()
                    }
                }
            }
        }
    }

    fun load() {
        loading.value = null
        viewModelScope.launch {
            loading.value = try {
                Result.success(content.load())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun retrySave() { retries.trySend(Unit) }
    fun advance(trick: Trick, steps: Int) { writes.trySend { progress.advance(trick, steps) } }
    fun save(result: SessionResult) { writes.trySend { progress.save(result) } }

    fun answered(answer: Answer, trick: Trick?, checkedLesson: CheckedLesson? = null) {
        save(SessionResult(UUID.randomUUID().toString(),
            if (trick == null && checkedLesson == null) Mode.PRACTICE else Mode.CHECK,
            System.currentTimeMillis() - answer.elapsedMs, listOf(answer),
            if (answer.outcome == Outcome.TIMEOUT) SessionStatus.EXPIRED else SessionStatus.COMPLETED,
            trick, checkedLesson))
    }
}

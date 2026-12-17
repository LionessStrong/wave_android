package com.poetmari.wave.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.poetmari.wave.data.AppSettings
import com.poetmari.wave.data.FlagHistory
import com.poetmari.wave.data.FlagItem
import com.poetmari.wave.data.QuizEngine
import com.poetmari.wave.data.QuizMode
import com.poetmari.wave.data.QuizQuestion
import com.poetmari.wave.data.QuizResult
import com.poetmari.wave.data.QuizScope
import com.poetmari.wave.data.QuizStats
import com.poetmari.wave.data.WaveRepository
import com.poetmari.wave.data.WaveState
import com.poetmari.wave.util.FeedbackManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveQuizUiState(
    val mode: QuizMode = QuizMode.MC,
    val scopeLabel: String = "All Flags",
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionId: String? = null,
    val typedAnswer: String = "",
    val isAnswered: Boolean = false,
    val isLastCorrect: Boolean = false,
    val feedbackText: String = "",
    val showExpandedPrompt: Boolean = false,
    val hintLevel: Int = 0,
    val correctCount: Int = 0,
    val roundStreak: Int = 0,
    val bestRoundStreak: Int = 0,
    val missedFlagIds: List<String> = emptyList(),
    val startTimeMs: Long = 0L,
    val isFinished: Boolean = false,
    val result: QuizResult? = null
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)
    val inProgress: Boolean
        get() = questions.isNotEmpty() && !isFinished
}

class WaveViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = WaveRepository(application)
    val feedback = FeedbackManager(application)

    val allFlags: List<FlagItem> = repo.flags

    val state: StateFlow<WaveState> = repo.stateFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WaveState()
    )

    private val _quizState = MutableStateFlow(ActiveQuizUiState())
    val quizState: StateFlow<ActiveQuizUiState> = _quizState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var autoAdvanceJob: Job? = null

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private fun updateState(transform: (WaveState) -> WaveState) {
        viewModelScope.launch {
            val next = transform(state.value)
            repo.saveState(next)
        }
    }

    fun toggleBookmark(flagId: String) {
        updateState { cur ->
            val set = cur.bookmarks.toMutableSet()
            if (!set.add(flagId)) set.remove(flagId)
            cur.copy(bookmarks = set.toList())
        }
    }

    fun toggleManualMastered(flagId: String) {
        updateState { cur ->
            val manual = cur.manualMastered.toMutableSet()
            val mastered = cur.mastered.toMutableSet()
            if (flagId in mastered) {
                mastered.remove(flagId)
                manual.remove(flagId)
            } else {
                mastered.add(flagId)
                manual.add(flagId)
            }
            cur.copy(mastered = mastered.toList(), manualMastered = manual.toList())
        }
    }

    fun saveMemoryTip(flagId: String, tip: String) {
        updateState { cur ->
            val notes = cur.notes.toMutableMap()
            val trimmed = tip.trim()
            if (trimmed.isEmpty()) notes.remove(flagId) else notes[flagId] = trimmed
            cur.copy(notes = notes)
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        updateState { cur -> cur.copy(settings = transform(cur.settings)) }
    }

    fun toggleAutoNext() {
        updateSettings { it.copy(autoAdvanceCorrect = !it.autoAdvanceCorrect) }
    }

    fun exportJson(): String = repo.exportStateJson(state.value)

    fun importJson(raw: String): Boolean {
        val parsed = repo.parseImportedState(raw)
        return parsed.fold(
            onSuccess = { imported ->
                viewModelScope.launch {
                    repo.saveState(imported)
                    _statusMessage.value = "Progress backup imported."
                }
                true
            },
            onFailure = {
                _statusMessage.value = "Could not import backup JSON."
                false
            }
        )
    }

    fun resetProgress() {
        viewModelScope.launch {
            repo.resetAllProgress(state.value.settings)
            _statusMessage.value = "All progress reset."
        }
    }

    fun startQuiz(mode: QuizMode, scope: QuizScope, questionCount: Int): Boolean {
        autoAdvanceJob?.cancel()
        val curState = state.value
        val pool = QuizEngine.filterPool(allFlags, curState, scope)
        if (pool.isEmpty()) {
            _statusMessage.value = "No flags available for '${scope.label}'."
            return false
        }
        val questions = QuizEngine.generateQuestions(
            pool = pool,
            allFlags = allFlags,
            mode = mode,
            count = questionCount,
            notes = curState.notes
        )
        if (questions.isEmpty()) {
            _statusMessage.value = "Could not generate quiz questions."
            return false
        }
        _quizState.value = ActiveQuizUiState(
            mode = mode,
            scopeLabel = scope.label,
            questions = questions,
            currentIndex = 0,
            startTimeMs = System.currentTimeMillis()
        )
        return true
    }

    fun startMissedFlagsQuiz(flagIds: List<String>, mode: QuizMode = QuizMode.MC): Boolean {
        autoAdvanceJob?.cancel()
        val idSet = flagIds.toSet()
        val pool = allFlags.filter { it.id in idSet }
        if (pool.isEmpty()) {
            _statusMessage.value = "No missed flags to review."
            return false
        }
        val questions = QuizEngine.generateQuestions(
            pool = pool,
            allFlags = allFlags,
            mode = mode,
            count = pool.size,
            notes = state.value.notes
        )
        _quizState.value = ActiveQuizUiState(
            mode = mode,
            scopeLabel = "Missed Flags Review",
            questions = questions,
            currentIndex = 0,
            startTimeMs = System.currentTimeMillis()
        )
        return true
    }

    fun updateTypedAnswer(text: String) {
        _quizState.value = _quizState.value.copy(typedAnswer = text)
    }

    fun toggleExpandedPrompt() {
        _quizState.value = _quizState.value.copy(showExpandedPrompt = !_quizState.value.showExpandedPrompt)
    }

    fun revealNextHint() {
        val cur = _quizState.value
        if (cur.hintLevel < 2) {
            _quizState.value = cur.copy(hintLevel = cur.hintLevel + 1)
        }
    }

    fun submitOption(optionId: String) {
        val cur = _quizState.value
        val q = cur.currentQuestion ?: return
        if (cur.isAnswered) return
        val isCorrect = optionId == q.correctOptionId
        recordAnswer(q, isCorrect, selectedOptionId = optionId)
    }

    fun submitTypedAnswer() {
        val cur = _quizState.value
        val q = cur.currentQuestion ?: return
        if (cur.isAnswered) return
        val isCorrect = QuizEngine.matchesTypeAnswer(q.flag, cur.typedAnswer)
        recordAnswer(q, isCorrect, selectedOptionId = null)
    }

    private fun recordAnswer(q: QuizQuestion, isCorrect: Boolean, selectedOptionId: String?) {
        val cur = _quizState.value
        val settings = state.value.settings
        val flag = q.flag

        feedback.playTone(settings.audio, if (isCorrect) "correct" else "incorrect")
        feedback.triggerHaptic(settings.haptics, if (isCorrect) "correct" else "incorrect")

        val newRoundStreak = if (isCorrect) cur.roundStreak + 1 else 0
        val newBestRound = maxOf(cur.bestRoundStreak, newRoundStreak)
        val newMissed = if (isCorrect) cur.missedFlagIds else (cur.missedFlagIds + flag.id).distinct()

        // Persist global history, auto-mastery rule (1+ correct answer = mastered), and achievements
        updateState { s ->
            val histMap = s.history.toMutableMap()
            val prev = histMap[flag.id] ?: FlagHistory()
            val updatedHist = prev.copy(
                lastSeen = System.currentTimeMillis(),
                correct = prev.correct + if (isCorrect) 1 else 0,
                wrong = prev.wrong + if (isCorrect) 0 else 1
            )
            histMap[flag.id] = updatedHist

            val mastered = s.mastered.toMutableSet()
            val manual = s.manualMastered.toSet()
            if (isCorrect || updatedHist.correct >= 1) {
                mastered.add(flag.id)
            } else if (flag.id !in manual) {
                mastered.remove(flag.id)
            }

            val missed = s.missed.toMutableSet()
            if (isCorrect) missed.remove(flag.id) else missed.add(flag.id)

            val newStreak = if (isCorrect) s.streak + 1 else 0
            val newBestStreak = maxOf(s.bestStreak, newStreak)
            val newTotalAnswered = s.totalAnswered + 1
            val newTotalCorrect = s.totalCorrect + if (isCorrect) 1 else 0

            val correctIds = s.quizStats.correctIds.toMutableSet()
            if (isCorrect) correctIds.add(flag.id)
            val lookAlikeCorrect = s.quizStats.lookAlikeCorrect +
                if (isCorrect && flag.trickyGroup.isNotBlank()) 1 else 0
            val bestEndless = if (cur.mode == QuizMode.ENDLESS) maxOf(s.quizStats.bestEndless, newRoundStreak) else s.quizStats.bestEndless

            val achievements = s.achievements.toMutableSet()
            if (newTotalCorrect >= 10) achievements.add("first-10")
            if (newStreak >= 15) achievements.add("streak-15")
            if (lookAlikeCorrect >= 10) achievements.add("lookalike-10")

            val byContinent = allFlags.groupBy { it.continent }
            if (byContinent.any { (_, list) -> list.isNotEmpty() && list.all { it.id in mastered } }) {
                achievements.add("continent-100")
            }
            if (allFlags.isNotEmpty() && allFlags.all { it.id in mastered }) {
                achievements.add("world-100")
            }

            s.copy(
                mastered = mastered.toList(),
                missed = missed.toList(),
                history = histMap,
                achievements = achievements.toList(),
                quizStats = QuizStats(
                    correctIds = correctIds.toList(),
                    lookAlikeCorrect = lookAlikeCorrect,
                    fiveStarRounds = s.quizStats.fiveStarRounds,
                    continentPerfects = s.quizStats.continentPerfects,
                    bestEndless = bestEndless
                ),
                totalAnswered = newTotalAnswered,
                totalCorrect = newTotalCorrect,
                streak = newStreak,
                bestStreak = newBestStreak
            )
        }

        _quizState.value = cur.copy(
            selectedOptionId = selectedOptionId,
            isAnswered = true,
            isLastCorrect = isCorrect,
            feedbackText = (if (isCorrect) "Correct! " else "Not quite. ") + q.explanation,
            correctCount = cur.correctCount + if (isCorrect) 1 else 0,
            roundStreak = newRoundStreak,
            bestRoundStreak = newBestRound,
            missedFlagIds = newMissed
        )

        if (isCorrect && settings.autoAdvanceCorrect && cur.mode != QuizMode.ENDLESS) {
            autoAdvanceJob?.cancel()
            autoAdvanceJob = viewModelScope.launch {
                delay(1150L)
                nextQuestion()
            }
        }
    }

    fun nextQuestion() {
        autoAdvanceJob?.cancel()
        val cur = _quizState.value
        if (cur.isFinished) return

        // Endless ends on first mistake
        if (cur.mode == QuizMode.ENDLESS && cur.isAnswered && !cur.isLastCorrect) {
            finishQuiz(cur.currentIndex + 1)
            return
        }

        if (cur.currentIndex + 1 >= cur.questions.size) {
            finishQuiz(cur.questions.size)
        } else {
            _quizState.value = cur.copy(
                currentIndex = cur.currentIndex + 1,
                selectedOptionId = null,
                typedAnswer = "",
                isAnswered = false,
                isLastCorrect = false,
                feedbackText = "",
                showExpandedPrompt = false,
                hintLevel = 0
            )
        }
    }

    private fun finishQuiz(totalAnswered: Int) {
        val cur = _quizState.value
        val elapsedSec = ((System.currentTimeMillis() - cur.startTimeMs) / 1000L).coerceAtLeast(1L)
        val result = QuizResult(
            mode = cur.mode,
            scopeLabel = cur.scopeLabel,
            totalQuestions = totalAnswered,
            correctCount = cur.correctCount,
            missedFlagIds = cur.missedFlagIds,
            elapsedSeconds = elapsedSec,
            bestStreakInRound = cur.bestRoundStreak
        )
        val settings = state.value.settings
        if (result.isPerfect) {
            feedback.playTone(settings.audio, "fanfare")
            feedback.triggerHaptic(settings.haptics, "fanfare")
            if (result.totalQuestions >= 5) {
                updateState { s ->
                    s.copy(
                        achievements = (s.achievements + "five-star").distinct(),
                        quizStats = s.quizStats.copy(fiveStarRounds = s.quizStats.fiveStarRounds + 1)
                    )
                }
            }
        } else {
            feedback.playTone(settings.audio, "finish")
            feedback.triggerHaptic(settings.haptics, "finish")
        }
        _quizState.value = cur.copy(isFinished = true, result = result)
    }

    fun abandonQuiz() {
        autoAdvanceJob?.cancel()
        _quizState.value = ActiveQuizUiState()
    }

    override fun onCleared() {
        super.onCleared()
        autoAdvanceJob?.cancel()
        feedback.release()
    }
}

package com.example.game

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(
    private val repository: GameStatsRepository,
    private val secretGenerator: () -> Int = {
        Random.nextInt(GameConstants.MIN_NUMBER, GameConstants.MAX_NUMBER + 1)
    },
    private val clockMs: () -> Long = { SystemClock.elapsedRealtime() },
) : ViewModel() {

    private val soundEffects = SoundEffects()
    private val _uiState = MutableStateFlow(GameUiState(secretNumber = secretGenerator()))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var lastUrgentSecondTicked: Int = -1

    init {
        viewModelScope.launch {
            repository.preferencesFlow.collect { persisted ->
                _uiState.update { state ->
                    state.copy(
                        stats = persisted.stats,
                        soundEnabled = persisted.soundEnabled,
                        language = persisted.language,
                    )
                }
            }
        }
    }

    fun onDigitPressed(digit: Int) {
        val state = _uiState.value
        if (!state.phase.isActive) return
        if (digit !in 0..9) return

        val current = state.currentInput
        val next = when {
            current.isEmpty() && digit == 0 -> return // Disallow leading zero
            current.length >= 3 -> return
            else -> current + digit.toString()
        }

        val parsed = next.toIntOrNull()
        if (parsed != null && parsed > GameConstants.MAX_NUMBER) {
            triggerInvalidFeedback()
            return
        }

        if (state.soundEnabled) soundEffects.playKeyTap()

        val shouldStartTimer = state.phase == GamePhase.READY
        _uiState.update {
            it.copy(
                currentInput = next,
                phase = if (shouldStartTimer) GamePhase.PLAYING else it.phase,
                feedback = if (it.feedback is FeedbackEvent.InvalidRange || it.feedback is FeedbackEvent.DuplicateGuess) {
                    FeedbackEvent.Idle
                } else {
                    it.feedback
                },
            )
        }
        if (shouldStartTimer) startTimer()
    }

    fun onBackspace() {
        val state = _uiState.value
        if (!state.phase.isActive || state.currentInput.isEmpty()) return
        if (state.soundEnabled) soundEffects.playKeyTap()
        _uiState.update { it.copy(currentInput = it.currentInput.dropLast(1)) }
    }

    fun onClearInput() {
        val state = _uiState.value
        if (!state.phase.isActive || state.currentInput.isEmpty()) return
        if (state.soundEnabled) soundEffects.playKeyTap()
        _uiState.update { it.copy(currentInput = "") }
    }

    fun onSubmitGuess() {
        val state = _uiState.value
        if (!state.phase.isActive) return

        val value = state.currentInput.toIntOrNull()
        if (value == null || value !in GameConstants.MIN_NUMBER..GameConstants.MAX_NUMBER) {
            triggerInvalidFeedback()
            return
        }

        if (state.guesses.any { it.value == value }) {
            if (state.soundEnabled) soundEffects.playInvalid()
            _uiState.update {
                it.copy(
                    currentInput = "",
                    feedback = FeedbackEvent.DuplicateGuess(value),
                    shakeTrigger = it.shakeTrigger + 1,
                )
            }
            return
        }

        val shouldStartTimer = state.phase == GamePhase.READY
        if (shouldStartTimer) {
            _uiState.update { it.copy(phase = GamePhase.PLAYING) }
            startTimer()
        }

        val secret = state.secretNumber
        val direction = when {
            value < secret -> GuessDirection.TOO_LOW
            value > secret -> GuessDirection.TOO_HIGH
            else -> GuessDirection.EXACT
        }
        val proximity = calculateProximity(value, secret)
        val entry = GuessEntry(
            attemptNumber = state.guesses.size + 1,
            value = value,
            direction = direction,
            proximity = proximity,
        )
        val updatedGuesses = state.guesses + entry

        when (direction) {
            GuessDirection.EXACT -> {
                stopTimer()
                val timeUsed = _uiState.value.secondsElapsed.coerceAtLeast(1)
                if (state.soundEnabled) soundEffects.playWin()
                _uiState.update {
                    it.copy(
                        guesses = updatedGuesses,
                        currentInput = "",
                        phase = GamePhase.WON,
                        feedback = FeedbackEvent.Hint(value, direction, proximity),
                        minBound = secret,
                        maxBound = secret,
                        pulseTrigger = it.pulseTrigger + 1,
                    )
                }
                viewModelScope.launch {
                    val isNewBest = repository.recordWin(updatedGuesses.size, timeUsed)
                    if (isNewBest) {
                        _uiState.update { it.copy(isNewBest = true) }
                    }
                }
            }

            GuessDirection.TOO_LOW, GuessDirection.TOO_HIGH -> {
                val nextMin = if (direction == GuessDirection.TOO_LOW) {
                    maxOf(state.minBound, (value + 1).coerceAtMost(GameConstants.MAX_NUMBER))
                } else {
                    state.minBound
                }
                val nextMax = if (direction == GuessDirection.TOO_HIGH) {
                    minOf(state.maxBound, (value - 1).coerceAtLeast(GameConstants.MIN_NUMBER))
                } else {
                    state.maxBound
                }

                if (updatedGuesses.size >= GameConstants.MAX_ATTEMPTS) {
                    stopTimer()
                    if (state.soundEnabled) soundEffects.playLoss()
                    _uiState.update {
                        it.copy(
                            guesses = updatedGuesses,
                            currentInput = "",
                            phase = GamePhase.LOST_ATTEMPTS,
                            minBound = nextMin,
                            maxBound = nextMax,
                            feedback = FeedbackEvent.Hint(value, direction, proximity),
                            shakeTrigger = it.shakeTrigger + 1,
                        )
                    }
                    viewModelScope.launch { repository.recordLoss() }
                } else {
                    if (state.soundEnabled) {
                        if (direction == GuessDirection.TOO_LOW) soundEffects.playHintHigher()
                        else soundEffects.playHintLower()
                    }
                    _uiState.update {
                        it.copy(
                            guesses = updatedGuesses,
                            currentInput = "",
                            minBound = nextMin,
                            maxBound = nextMax,
                            feedback = FeedbackEvent.Hint(value, direction, proximity),
                            pulseTrigger = it.pulseTrigger + 1,
                        )
                    }
                }
            }
        }
    }

    fun onNewGame() {
        stopTimer()
        lastUrgentSecondTicked = -1
        _uiState.update { state ->
            state.copy(
                secretNumber = secretGenerator(),
                currentInput = "",
                guesses = emptyList(),
                phase = GamePhase.READY,
                timeRemainingMs = GameConstants.TIME_LIMIT_MS,
                minBound = GameConstants.MIN_NUMBER,
                maxBound = GameConstants.MAX_NUMBER,
                feedback = FeedbackEvent.Idle,
                isNewBest = false,
            )
        }
    }

    fun onToggleSound() {
        val next = !_uiState.value.soundEnabled
        _uiState.update { it.copy(soundEnabled = next) }
        viewModelScope.launch { repository.setSoundEnabled(next) }
    }

    fun onToggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.HINGLISH) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.HINGLISH
        }
        _uiState.update { it.copy(language = next) }
        viewModelScope.launch { repository.setLanguage(next) }
    }

    fun onSetRulesSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showRulesSheet = visible) }
    }

    fun onResetStats() {
        viewModelScope.launch { repository.resetStats() }
    }

    private fun triggerInvalidFeedback() {
        if (_uiState.value.soundEnabled) soundEffects.playInvalid()
        _uiState.update {
            it.copy(
                feedback = FeedbackEvent.InvalidRange,
                shakeTrigger = it.shakeTrigger + 1,
            )
        }
    }

    private fun startTimer() {
        stopTimer()
        val endTimeMs = clockMs() + _uiState.value.timeRemainingMs
        timerJob = viewModelScope.launch {
            while (true) {
                val remaining = (endTimeMs - clockMs()).coerceAtLeast(0L)
                val sec = ((remaining + 999L) / 1000L).toInt()
                if (remaining <= 0L) {
                    handleTimeout()
                    break
                }
                if (sec <= GameConstants.URGENT_THRESHOLD_SECONDS && sec != lastUrgentSecondTicked) {
                    lastUrgentSecondTicked = sec
                    if (_uiState.value.soundEnabled) soundEffects.playUrgentTick()
                }
                _uiState.update { it.copy(timeRemainingMs = remaining) }
                delay(50L)
            }
        }
    }

    private fun handleTimeout() {
        val state = _uiState.value
        if (!state.phase.isActive) return
        if (state.soundEnabled) soundEffects.playLoss()
        _uiState.update {
            it.copy(
                timeRemainingMs = 0L,
                phase = GamePhase.LOST_TIME,
                shakeTrigger = it.shakeTrigger + 1,
            )
        }
        viewModelScope.launch { repository.recordLoss() }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        stopTimer()
        soundEffects.release()
        super.onCleared()
    }

    class Factory(private val repository: GameStatsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(repository) as T
        }
    }
}

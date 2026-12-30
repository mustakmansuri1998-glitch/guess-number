package com.example.game

object GameConstants {
    const val MIN_NUMBER = 1
    const val MAX_NUMBER = 100
    const val MAX_ATTEMPTS = 7
    const val TIME_LIMIT_SECONDS = 60
    const val TIME_LIMIT_MS = TIME_LIMIT_SECONDS * 1000L
    const val URGENT_THRESHOLD_SECONDS = 10
}

enum class AppLanguage(val code: String) {
    HINGLISH("hi"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == ENGLISH.code) ENGLISH else HINGLISH
    }
}

enum class GuessDirection {
    TOO_LOW,
    TOO_HIGH,
    EXACT,
}

enum class Proximity {
    BURNING, // <= 5
    HOT,     // <= 10
    WARM,    // <= 20
    COLD,    // > 20
    EXACT,   // 0
}

enum class GamePhase {
    READY,
    PLAYING,
    WON,
    LOST_ATTEMPTS,
    LOST_TIME;

    val isFinished: Boolean
        get() = this == WON || this == LOST_ATTEMPTS || this == LOST_TIME

    val isActive: Boolean
        get() = this == READY || this == PLAYING
}

sealed interface FeedbackEvent {
    data object Idle : FeedbackEvent
    data object InvalidRange : FeedbackEvent
    data class DuplicateGuess(val value: Int) : FeedbackEvent
    data class Hint(val value: Int, val direction: GuessDirection, val proximity: Proximity) : FeedbackEvent
}

data class GuessEntry(
    val attemptNumber: Int,
    val value: Int,
    val direction: GuessDirection,
    val proximity: Proximity,
)

data class GameStats(
    val gamesPlayed: Int = 0,
    val gamesWon: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val bestAttempts: Int = 0,
    val bestTimeSeconds: Int = 0,
) {
    val hasBestRecord: Boolean get() = bestAttempts > 0
}

data class GameUiState(
    val secretNumber: Int = 50,
    val currentInput: String = "",
    val guesses: List<GuessEntry> = emptyList(),
    val phase: GamePhase = GamePhase.READY,
    val timeRemainingMs: Long = GameConstants.TIME_LIMIT_MS,
    val minBound: Int = GameConstants.MIN_NUMBER,
    val maxBound: Int = GameConstants.MAX_NUMBER,
    val feedback: FeedbackEvent = FeedbackEvent.Idle,
    val shakeTrigger: Int = 0,
    val pulseTrigger: Int = 0,
    val stats: GameStats = GameStats(),
    val isNewBest: Boolean = false,
    val soundEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.HINGLISH,
    val showRulesSheet: Boolean = false,
) {
    val attemptsUsed: Int get() = guesses.size
    val attemptsRemaining: Int get() = (GameConstants.MAX_ATTEMPTS - guesses.size).coerceAtLeast(0)
    val secondsRemaining: Int get() = ((timeRemainingMs + 999L) / 1000L).toInt().coerceIn(0, GameConstants.TIME_LIMIT_SECONDS)
    val secondsElapsed: Int get() = (GameConstants.TIME_LIMIT_SECONDS - secondsRemaining).coerceIn(0, GameConstants.TIME_LIMIT_SECONDS)
    val timerProgress: Float get() = (timeRemainingMs.toFloat() / GameConstants.TIME_LIMIT_MS.toFloat()).coerceIn(0f, 1f)
    val isUrgent: Boolean get() = phase == GamePhase.PLAYING && secondsRemaining <= GameConstants.URGENT_THRESHOLD_SECONDS
    val midpointSuggestion: Int get() = (minBound + maxBound) / 2
    val canSubmit: Boolean get() = phase.isActive && currentInput.isNotEmpty()
}

fun calculateProximity(guess: Int, secret: Int): Proximity {
    val diff = kotlin.math.abs(guess - secret)
    return when {
        diff == 0 -> Proximity.EXACT
        diff <= 5 -> Proximity.BURNING
        diff <= 10 -> Proximity.HOT
        diff <= 20 -> Proximity.WARM
        else -> Proximity.COLD
    }
}

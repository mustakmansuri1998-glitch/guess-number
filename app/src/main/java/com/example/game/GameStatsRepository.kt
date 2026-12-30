package com.example.game

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "number_guess_prefs")

data class PersistedPreferences(
    val stats: GameStats = GameStats(),
    val soundEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.HINGLISH,
)

class GameStatsRepository(private val context: Context) {

    private object Keys {
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val GAMES_WON = intPreferencesKey("games_won")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val BEST_ATTEMPTS = intPreferencesKey("best_attempts")
        val BEST_TIME_SECONDS = intPreferencesKey("best_time_seconds")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val preferencesFlow: Flow<PersistedPreferences> = context.gameDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            PersistedPreferences(
                stats = GameStats(
                    gamesPlayed = prefs[Keys.GAMES_PLAYED] ?: 0,
                    gamesWon = prefs[Keys.GAMES_WON] ?: 0,
                    currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
                    bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
                    bestAttempts = prefs[Keys.BEST_ATTEMPTS] ?: 0,
                    bestTimeSeconds = prefs[Keys.BEST_TIME_SECONDS] ?: 0,
                ),
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            )
        }

    suspend fun recordWin(attempts: Int, timeUsedSeconds: Int): Boolean {
        var isNewBest = false
        context.gameDataStore.edit { prefs ->
            val played = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
            val won = (prefs[Keys.GAMES_WON] ?: 0) + 1
            val streak = (prefs[Keys.CURRENT_STREAK] ?: 0) + 1
            val bestStreak = maxOf(prefs[Keys.BEST_STREAK] ?: 0, streak)

            val prevBestAttempts = prefs[Keys.BEST_ATTEMPTS] ?: 0
            val prevBestTime = prefs[Keys.BEST_TIME_SECONDS] ?: 0

            val beatsBest = prevBestAttempts == 0 ||
                attempts < prevBestAttempts ||
                (attempts == prevBestAttempts && timeUsedSeconds < prevBestTime)

            if (beatsBest) {
                prefs[Keys.BEST_ATTEMPTS] = attempts
                prefs[Keys.BEST_TIME_SECONDS] = timeUsedSeconds
                isNewBest = true
            }

            prefs[Keys.GAMES_PLAYED] = played
            prefs[Keys.GAMES_WON] = won
            prefs[Keys.CURRENT_STREAK] = streak
            prefs[Keys.BEST_STREAK] = bestStreak
        }
        return isNewBest
    }

    suspend fun recordLoss() {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.GAMES_PLAYED] = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
            prefs[Keys.CURRENT_STREAK] = 0
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun resetStats() {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.GAMES_PLAYED] = 0
            prefs[Keys.GAMES_WON] = 0
            prefs[Keys.CURRENT_STREAK] = 0
            prefs[Keys.BEST_STREAK] = 0
            prefs[Keys.BEST_ATTEMPTS] = 0
            prefs[Keys.BEST_TIME_SECONDS] = 0
        }
    }
}

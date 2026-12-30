package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameStatsRepository
import com.example.game.GameViewModel
import com.example.ui.GameScreen
import com.example.ui.theme.NumberGuessTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = GameStatsRepository(applicationContext)

        setContent {
            NumberGuessTheme {
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModel.Factory(repository),
                )
                val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()

                GameScreen(
                    state = uiState,
                    onDigit = gameViewModel::onDigitPressed,
                    onBackspace = gameViewModel::onBackspace,
                    onClear = gameViewModel::onClearInput,
                    onSubmit = gameViewModel::onSubmitGuess,
                    onNewGame = gameViewModel::onNewGame,
                    onToggleSound = gameViewModel::onToggleSound,
                    onToggleLanguage = gameViewModel::onToggleLanguage,
                    onShowRules = gameViewModel::onSetRulesSheetVisible,
                    onResetStats = gameViewModel::onResetStats,
                )
            }
        }
    }
}

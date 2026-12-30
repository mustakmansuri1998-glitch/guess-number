package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.AppLanguage
import com.example.game.GameUiState
import com.example.ui.components.ArcadeKeypad
import com.example.ui.components.GuessDisplayCard
import com.example.ui.components.GuessHistoryStrip
import com.example.ui.components.LiveRangeBarCard
import com.example.ui.components.RoundResultOverlay
import com.example.ui.components.RulesAndStatsSheet
import com.example.ui.components.TimerAndAttemptsCard
import com.example.ui.components.rememberGameCopy

@Composable
fun GameScreen(
    state: GameUiState,
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    onNewGame: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleLanguage: () -> Unit,
    onShowRules: (Boolean) -> Unit,
    onResetStats: () -> Unit,
) {
    val copy = rememberGameCopy(state.language)
    val colorScheme = MaterialTheme.colorScheme
    val glowColor = colorScheme.primary.copy(alpha = 0.14f)
    val mintGlowColor = colorScheme.secondary.copy(alpha = 0.08f)
    val gridDotColor = colorScheme.onSurface.copy(alpha = 0.045f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(color = colorScheme.background)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.12f),
                        radius = size.width * 0.9f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(mintGlowColor, Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.88f),
                        radius = size.width * 0.7f,
                    ),
                )
                // Subtle architectural dot grid
                val step = 28.dp.toPx()
                var y = step / 2f
                while (y < size.height) {
                    var x = step / 2f
                    while (x < size.width) {
                        drawCircle(
                            color = gridDotColor,
                            radius = 1.2.dp.toPx(),
                            center = Offset(x, y),
                        )
                        x += step
                    }
                    y += step
                }
            },
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            val isExpanded = maxWidth >= 680.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GameTopBar(
                    state = state,
                    onToggleLanguage = onToggleLanguage,
                    onToggleSound = onToggleSound,
                    onOpenRules = { onShowRules(true) },
                    onRestart = onNewGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = if (isExpanded) 980.dp else 520.dp),
                )

                if (isExpanded) {
                    // Canonical two-pane layout for tablets / foldables / landscape
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 980.dp)
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                        ) {
                            TimerAndAttemptsCard(state = state, copy = copy)
                            LiveRangeBarCard(state = state, copy = copy)
                            GuessDisplayCard(state = state, copy = copy)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
                        ) {
                            GuessHistoryStrip(guesses = state.guesses, copy = copy)
                            ArcadeKeypad(
                                enabled = state.phase.isActive,
                                canSubmit = state.canSubmit,
                                hasInput = state.currentInput.isNotEmpty(),
                                submitLabel = copy.submit,
                                onDigit = onDigit,
                                onBackspace = onBackspace,
                                onClear = onClear,
                                onSubmit = onSubmit,
                            )
                        }
                    }
                } else {
                    // Compact phone vertical layout — balanced to fit on one crisp screen
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 480.dp),
                    ) {
                        val minContentHeight = maxHeight
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .heightIn(min = minContentHeight)
                                .padding(top = 6.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                TimerAndAttemptsCard(state = state, copy = copy)
                                LiveRangeBarCard(state = state, copy = copy)
                            }

                            Column(
                                modifier = Modifier.padding(vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                GuessDisplayCard(state = state, copy = copy)
                                GuessHistoryStrip(guesses = state.guesses, copy = copy)
                            }

                            ArcadeKeypad(
                                enabled = state.phase.isActive,
                                canSubmit = state.canSubmit,
                                hasInput = state.currentInput.isNotEmpty(),
                                submitLabel = copy.submit,
                                onDigit = onDigit,
                                onBackspace = onBackspace,
                                onClear = onClear,
                                onSubmit = onSubmit,
                            )
                        }
                    }
                }
            }
        }

        // Win / Loss Celebration Overlay
        RoundResultOverlay(
            state = state,
            copy = copy,
            onPlayAgain = onNewGame,
        )

        // How to Play & Stats Bottom Sheet
        if (state.showRulesSheet) {
            RulesAndStatsSheet(
                state = state,
                copy = copy,
                onDismiss = { onShowRules(false) },
                onToggleSound = onToggleSound,
                onResetStats = onResetStats,
            )
        }
    }
}

@Composable
private fun GameTopBar(
    state: GameUiState,
    onToggleLanguage: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.padding(top = 6.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                ),
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colorScheme.primaryContainer,
            ) {
                Text(
                    text = stringResource(R.string.range_subtitle),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            // Language pill toggle (HI / EN) with >= 48.dp touch target
            Surface(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(12.dp),
                color = colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, colorScheme.outlineVariant),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("language_toggle_button"),
            ) {
                Text(
                    text = stringResource(
                        if (state.language == AppLanguage.HINGLISH) R.string.toggle_lang_hi else R.string.toggle_lang_en,
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                )
            }

            Spacer(modifier = Modifier.width(2.dp))

            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("sound_toggle_button"),
            ) {
                Icon(
                    imageVector = if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = stringResource(R.string.cd_toggle_sound),
                    tint = if (state.soundEnabled) colorScheme.onSurface else colorScheme.outline,
                    modifier = Modifier.size(22.dp),
                )
            }

            IconButton(
                onClick = onOpenRules,
                modifier = Modifier.testTag("rules_stats_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = stringResource(R.string.cd_rules_and_stats),
                    tint = colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }

            IconButton(
                onClick = onRestart,
                modifier = Modifier.testTag("restart_game_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.cd_restart_game),
                    tint = colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

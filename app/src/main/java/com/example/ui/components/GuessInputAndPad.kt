package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.FeedbackEvent
import com.example.game.GamePhase
import com.example.game.GameUiState
import com.example.game.GuessDirection
import com.example.game.GuessEntry
import com.example.game.Proximity
import com.example.ui.theme.SignalOrange
import kotlin.math.roundToInt

@Composable
fun GuessDisplayCard(
    state: GameUiState,
    copy: GameCopy,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(state.shakeTrigger) {
        if (state.shakeTrigger > 0) {
            val offsets = listOf(18f, -18f, 12f, -12f, 6f, -6f, 0f)
            offsets.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(42, easing = FastOutSlowInEasing))
            }
        }
    }

    val feedbackColor by animateColorAsState(
        targetValue = when (val fb = state.feedback) {
            FeedbackEvent.Idle -> colorScheme.outlineVariant
            FeedbackEvent.InvalidRange -> colorScheme.error
            is FeedbackEvent.DuplicateGuess -> SignalOrange
            is FeedbackEvent.Hint -> when (fb.direction) {
                GuessDirection.EXACT -> colorScheme.secondary
                GuessDirection.TOO_HIGH -> colorScheme.error
                GuessDirection.TOO_LOW -> colorScheme.tertiary
            }
        },
        animationSpec = tween(220),
        label = "display_border",
    )

    val containerBg by animateColorAsState(
        targetValue = when (val fb = state.feedback) {
            FeedbackEvent.Idle -> colorScheme.surfaceContainerLow
            FeedbackEvent.InvalidRange -> colorScheme.errorContainer.copy(alpha = 0.55f)
            is FeedbackEvent.DuplicateGuess -> colorScheme.primaryContainer.copy(alpha = 0.55f)
            is FeedbackEvent.Hint -> when (fb.direction) {
                GuessDirection.EXACT -> colorScheme.secondaryContainer.copy(alpha = 0.65f)
                GuessDirection.TOO_HIGH -> colorScheme.errorContainer.copy(alpha = 0.45f)
                GuessDirection.TOO_LOW -> colorScheme.tertiaryContainer.copy(alpha = 0.45f)
            }
        },
        animationSpec = tween(220),
        label = "display_bg",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
        shape = RoundedCornerShape(26.dp),
        color = containerBg,
        border = BorderStroke(
            width = if (state.currentInput.isNotEmpty() || state.feedback !is FeedbackEvent.Idle) 1.5.dp else 1.dp,
            color = if (state.currentInput.isNotEmpty() && state.feedback is FeedbackEvent.Idle) {
                colorScheme.primary
            } else {
                feedbackColor
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Big numeric readout
            Box(
                modifier = Modifier.height(66.dp),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = state.currentInput,
                    transitionSpec = {
                        (fadeIn(tween(110)) + scaleIn(initialScale = 0.92f, animationSpec = tween(110))) togetherWith
                            fadeOut(tween(80))
                    },
                    label = "input_number_anim",
                ) { input ->
                    Text(
                        text = input.ifEmpty { "—" },
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 58.sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = if (input.isEmpty()) {
                            colorScheme.outline
                        } else {
                            colorScheme.onSurface
                        },
                        modifier = Modifier.testTag("guess_input_display"),
                    )
                }
            }

            // Dynamic Feedback Banner Pill
            FeedbackBanner(
                feedback = state.feedback,
                hasInput = state.currentInput.isNotEmpty(),
                phase = state.phase,
                copy = copy,
            )
        }
    }
}

@Composable
private fun FeedbackBanner(
    feedback: FeedbackEvent,
    hasInput: Boolean,
    phase: GamePhase,
    copy: GameCopy,
) {
    val colorScheme = MaterialTheme.colorScheme
    val (bg, fg, mainText, subText, icon) = when (feedback) {
        FeedbackEvent.Idle -> {
            val text = if (hasInput && phase.isActive) copy.promptTyping else copy.promptStart
            FeedbackStyle(
                bg = colorScheme.surfaceContainerHigh,
                fg = colorScheme.onSurfaceVariant,
                text = text,
                subText = null,
                icon = null,
            )
        }

        FeedbackEvent.InvalidRange -> FeedbackStyle(
            bg = colorScheme.errorContainer,
            fg = colorScheme.error,
            text = copy.invalidRange,
            subText = null,
            icon = Icons.Rounded.ErrorOutline,
        )

        is FeedbackEvent.DuplicateGuess -> FeedbackStyle(
            bg = colorScheme.primaryContainer,
            fg = colorScheme.onPrimaryContainer,
            text = copy.duplicateFormat(feedback.value),
            subText = null,
            icon = Icons.Rounded.ErrorOutline,
        )

        is FeedbackEvent.Hint -> when (feedback.direction) {
            GuessDirection.TOO_LOW -> FeedbackStyle(
                bg = colorScheme.tertiaryContainer,
                fg = colorScheme.tertiary,
                text = copy.hintHigher,
                subText = copy.proximityLabel(feedback.proximity),
                icon = if (feedback.proximity == Proximity.BURNING) Icons.Rounded.LocalFireDepartment else Icons.Rounded.ArrowUpward,
            )

            GuessDirection.TOO_HIGH -> FeedbackStyle(
                bg = colorScheme.errorContainer,
                fg = colorScheme.error,
                text = copy.hintLower,
                subText = copy.proximityLabel(feedback.proximity),
                icon = if (feedback.proximity == Proximity.BURNING) Icons.Rounded.LocalFireDepartment else Icons.Rounded.ArrowDownward,
            )

            GuessDirection.EXACT -> FeedbackStyle(
                bg = colorScheme.secondaryContainer,
                fg = colorScheme.secondary,
                text = copy.winTitle,
                subText = null,
                icon = Icons.Rounded.Check,
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .testTag("feedback_banner"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = mainText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    letterSpacing = 0.2.sp,
                ),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subText != null) {
                Text(
                    text = "·",
                    style = MaterialTheme.typography.labelMedium,
                    color = fg.copy(alpha = 0.6f),
                )
                Text(
                    text = subText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                )
            }
        }
    }
}

private data class FeedbackStyle(
    val bg: Color,
    val fg: Color,
    val text: String,
    val subText: String?,
    val icon: androidx.compose.ui.graphics.vector.ImageVector?,
)

@Composable
fun GuessHistoryStrip(
    guesses: List<GuessEntry>,
    copy: GameCopy,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val listState = rememberLazyListState()

    LaunchedEffect(guesses.size) {
        if (guesses.isNotEmpty()) {
            listState.animateScrollToItem(guesses.lastIndex)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (guesses.isEmpty()) {
            Text(
                text = copy.historyEmpty,
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.outline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            LazyRow(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("guess_history_row"),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 4.dp),
            ) {
                items(items = guesses, key = { it.attemptNumber }) { entry ->
                    HistoryChip(entry = entry)
                }
            }
        }
    }
}

@Composable
private fun HistoryChip(entry: GuessEntry) {
    val colorScheme = MaterialTheme.colorScheme
    val (bg, fg, symbol) = when (entry.direction) {
        GuessDirection.TOO_LOW -> Triple(colorScheme.tertiaryContainer, colorScheme.tertiary, "↑")
        GuessDirection.TOO_HIGH -> Triple(colorScheme.errorContainer, colorScheme.error, "↓")
        GuessDirection.EXACT -> Triple(colorScheme.secondaryContainer, colorScheme.secondary, "✓")
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "${entry.value}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = colorScheme.onSurface,
            )
            Text(
                text = symbol,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ArcadeKeypad(
    enabled: Boolean,
    canSubmit: Boolean,
    hasInput: Boolean,
    submitLabel: String,
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val rows = listOf(
        listOf(1, 2, 3),
        listOf(4, 5, 6),
        listOf(7, 8, 9),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("arcade_keypad"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { digit ->
                    DigitKeyButton(
                        digit = digit,
                        enabled = enabled,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDigit(digit)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Bottom row: Backspace (long press clear) | 0 | Submit
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ActionKeySurface(
                enabled = enabled && hasInput,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBackspace()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClear()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .testTag("key_backspace"),
                content = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.cd_backspace),
                        tint = if (enabled && hasInput) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        modifier = Modifier.size(22.dp),
                    )
                },
            )

            DigitKeyButton(
                digit = 0,
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDigit(0)
                },
                modifier = Modifier.weight(1f),
            )

            SubmitKeyButton(
                label = submitLabel,
                enabled = canSubmit,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSubmit()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp),
            )
        }
    }
}

@Composable
private fun DigitKeyButton(
    digit: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "key_scale",
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = if (pressed) colorScheme.surfaceContainerHighest else colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = 1.dp,
            color = if (pressed) colorScheme.primary.copy(alpha = 0.7f) else colorScheme.outlineVariant,
        ),
        modifier = modifier
            .height(58.dp)
            .scale(scale)
            .testTag("key_$digit"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "$digit",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = if (enabled) colorScheme.onSurface else colorScheme.outline,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ActionKeySurface(
    enabled: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "action_key_scale",
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = colorScheme.primary),
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun SubmitKeyButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "submit_key_scale",
    )
    val bgColor by animateColorAsState(
        targetValue = if (enabled) colorScheme.primary else colorScheme.surfaceContainerHighest,
        animationSpec = tween(180),
        label = "submit_bg",
    )
    val fgColor by animateColorAsState(
        targetValue = if (enabled) colorScheme.onPrimary else colorScheme.outline,
        animationSpec = tween(180),
        label = "submit_fg",
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        modifier = modifier
            .scale(scale)
            .testTag("submit_guess_button"),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = stringResource(R.string.cd_submit_guess),
                tint = fgColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    letterSpacing = 0.8.sp,
                ),
                color = fgColor,
                maxLines = 1,
            )
        }
    }
}

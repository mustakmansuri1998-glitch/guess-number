package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameConstants
import com.example.game.GamePhase
import com.example.game.GameUiState
import com.example.game.GuessDirection
import com.example.game.GuessEntry
import com.example.ui.theme.SignalOrange

@Composable
fun TimerAndAttemptsCard(
    state: GameUiState,
    copy: GameCopy,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val urgentTransition = rememberInfiniteTransition(label = "urgent_pulse")
    val pulseScale by urgentTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "timer_pulse",
    )

    val timerColor by animateColorAsState(
        targetValue = when {
            state.phase == GamePhase.WON -> colorScheme.secondary
            state.secondsRemaining <= GameConstants.URGENT_THRESHOLD_SECONDS -> colorScheme.error
            state.secondsRemaining <= 20 -> SignalOrange
            else -> colorScheme.primary
        },
        animationSpec = tween(250),
        label = "timer_color",
    )

    val statusText = when {
        state.phase == GamePhase.READY -> copy.timerReady
        state.isUrgent -> copy.timerUrgent
        else -> copy.timerRunning
    }

    val borderColor = if (state.isUrgent) {
        colorScheme.error.copy(alpha = 0.65f)
    } else {
        colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Circular Countdown Timer
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .scale(if (state.isUrgent) pulseScale else 1f)
                    .testTag("timer_ring"),
                contentAlignment = Alignment.Center,
            ) {
                val trackColor = colorScheme.surfaceContainerHighest
                val progress = state.timerProgress
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 7.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = timerColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${state.secondsRemaining}",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = if (state.isUrgent) colorScheme.error else colorScheme.onSurface,
                        modifier = Modifier.testTag("timer_seconds"),
                    )
                    Text(
                        text = "SEC",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                        ),
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Right Side: Status + 7 Attempt Pips
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = copy.attemptsLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (state.attemptsRemaining <= 2 && state.phase.isActive) {
                            colorScheme.errorContainer
                        } else {
                            colorScheme.surfaceContainerHighest
                        },
                    ) {
                        Text(
                            text = copy.attemptsLeftFormat(state.attemptsRemaining),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (state.attemptsRemaining <= 2 && state.phase.isActive) {
                                colorScheme.error
                            } else {
                                colorScheme.onSurface
                            },
                            modifier = Modifier
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                                .testTag("attempts_remaining_text"),
                            maxLines = 1,
                        )
                    }
                }

                // 7 glowing attempt pips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attempt_pips_row"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (index in 0 until GameConstants.MAX_ATTEMPTS) {
                        val guess = state.guesses.getOrNull(index)
                        val isNext = index == state.attemptsUsed && state.phase.isActive
                        AttemptPip(
                            guess = guess,
                            isNext = isNext,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(timerColor),
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.isUrgent) colorScheme.error else colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun AttemptPip(
    guess: GuessEntry?,
    isNext: Boolean,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val fillColor by animateColorAsState(
        targetValue = when (guess?.direction) {
            GuessDirection.EXACT -> colorScheme.secondary
            GuessDirection.TOO_HIGH -> colorScheme.error
            GuessDirection.TOO_LOW -> colorScheme.tertiary
            null -> if (isNext) colorScheme.primaryContainer else colorScheme.surfaceContainerHighest
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pip_fill",
    )
    val borderColor = when {
        guess != null -> fillColor
        isNext -> colorScheme.primary
        else -> colorScheme.outlineVariant
    }

    Box(
        modifier = modifier
            .height(14.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(fillColor)
            .border(
                width = if (isNext) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(999.dp),
            ),
    )
}

@Composable
fun LiveRangeBarCard(
    state: GameUiState,
    copy: GameCopy,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val minFraction by animateFloatAsState(
        targetValue = (state.minBound - GameConstants.MIN_NUMBER).toFloat() /
            (GameConstants.MAX_NUMBER - GameConstants.MIN_NUMBER).toFloat(),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "range_min",
    )
    val maxFraction by animateFloatAsState(
        targetValue = (state.maxBound - GameConstants.MIN_NUMBER).toFloat() /
            (GameConstants.MAX_NUMBER - GameConstants.MIN_NUMBER).toFloat(),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "range_max",
    )

    val trackBase = colorScheme.surfaceContainerHighest
    val activeStartColor = if (state.phase == GamePhase.WON) colorScheme.secondary else colorScheme.primary
    val activeEndColor = if (state.phase == GamePhase.WON) colorScheme.secondary else SignalOrange
    val markerLowColor = colorScheme.tertiary
    val markerHighColor = colorScheme.error
    val markerExactColor = colorScheme.secondary
    val midpointColor = colorScheme.onSurface.copy(alpha = 0.35f)
    val surfaceBorder = colorScheme.outlineVariant

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, surfaceBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = copy.rangeLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${state.minBound} – ${state.maxBound}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = if (state.phase == GamePhase.WON) colorScheme.secondary else colorScheme.primary,
                        modifier = Modifier.testTag("active_range_text"),
                    )
                }

                if (state.phase.isActive && state.minBound < state.maxBound) {
                    Text(
                        text = copy.midpointFormat(state.midpointSuggestion),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Custom Canvas Range Bar with previous guess pins
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp),
            ) {
                val trackHeight = 10.dp.toPx()
                val trackTop = (size.height - trackHeight) / 2f + 2.dp.toPx()
                val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

                // Full track (eliminated zone)
                drawRoundRect(
                    color = trackBase,
                    topLeft = Offset(0f, trackTop),
                    size = Size(size.width, trackHeight),
                    cornerRadius = corner,
                )

                // Active narrowed range window
                val startX = (minFraction * size.width).coerceIn(0f, size.width)
                val endX = (maxFraction * size.width).coerceIn(startX, size.width)
                val activeWidth = (endX - startX).coerceAtLeast(trackHeight)
                val clampedStart = if (startX + activeWidth > size.width) size.width - activeWidth else startX

                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(activeStartColor, activeEndColor),
                        startX = clampedStart,
                        endX = clampedStart + activeWidth,
                    ),
                    topLeft = Offset(clampedStart, trackTop),
                    size = Size(activeWidth, trackHeight),
                    cornerRadius = corner,
                )

                // Subtle midpoint guide tick when playing
                if (state.phase.isActive && state.minBound < state.maxBound) {
                    val midFrac = (state.midpointSuggestion - GameConstants.MIN_NUMBER).toFloat() /
                        (GameConstants.MAX_NUMBER - GameConstants.MIN_NUMBER).toFloat()
                    val midX = midFrac * size.width
                    drawLine(
                        color = midpointColor,
                        start = Offset(midX, trackTop - 3.dp.toPx()),
                        end = Offset(midX, trackTop + trackHeight + 3.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                // Previous guess markers
                state.guesses.forEach { entry ->
                    val frac = (entry.value - GameConstants.MIN_NUMBER).toFloat() /
                        (GameConstants.MAX_NUMBER - GameConstants.MIN_NUMBER).toFloat()
                    val x = (frac * size.width).coerceIn(4.dp.toPx(), size.width - 4.dp.toPx())
                    val dotColor = when (entry.direction) {
                        GuessDirection.TOO_LOW -> markerLowColor
                        GuessDirection.TOO_HIGH -> markerHighColor
                        GuessDirection.EXACT -> markerExactColor
                    }
                    drawCircle(
                        color = dotColor,
                        radius = 4.dp.toPx(),
                        center = Offset(x, trackTop - 5.dp.toPx()),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${GameConstants.MIN_NUMBER}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colorScheme.outline,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${GameConstants.MAX_NUMBER}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colorScheme.outline,
                )
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.GameConstants
import com.example.game.GamePhase
import com.example.game.GameUiState
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AmberGold
import com.example.ui.theme.SignalCoral
import com.example.ui.theme.SignalMint
import com.example.ui.theme.SignalSky
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun RoundResultOverlay(
    state: GameUiState,
    copy: GameCopy,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = state.phase.isFinished,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(150)),
        modifier = modifier.fillMaxSize(),
    ) {
        val colorScheme = MaterialTheme.colorScheme
        val isWin = state.phase == GamePhase.WON
        val isTimeout = state.phase == GamePhase.LOST_TIME

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.background.copy(alpha = 0.78f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (isWin) {
                ConfettiBurstOverlay(modifier = Modifier.fillMaxSize())
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .animateEnterExit(
                        enter = scaleIn(
                            initialScale = 0.86f,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                        ),
                    )
                    .testTag("result_dialog"),
                shape = RoundedCornerShape(30.dp),
                color = colorScheme.surfaceContainer,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (isWin) colorScheme.secondary.copy(alpha = 0.7f) else colorScheme.error.copy(alpha = 0.55f),
                ),
                tonalElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (isWin) {
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_vault_trophy_1798644390368)
                        } else {
                            null
                        }
                        Box(
                            modifier = Modifier
                                .size(104.dp)
                                .clip(CircleShape)
                                .background(colorScheme.surfaceContainerLow),
                            contentAlignment = Alignment.Center,
                        ) {
                            AsyncImage(
                                model = R.drawable.img_vault_trophy_1798644390368,
                                contentDescription = stringResource(R.string.cd_trophy_badge),
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    } else {
                        Surface(
                            modifier = Modifier.size(72.dp),
                            shape = CircleShape,
                            color = colorScheme.errorContainer,
                            border = BorderStroke(1.5.dp, colorScheme.error.copy(alpha = 0.5f)),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isTimeout) Icons.Rounded.TimerOff else Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = colorScheme.error,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                    }

                    if (isWin && state.isNewBest) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.6f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = copy.newBest,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.primary,
                                )
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = when (state.phase) {
                                GamePhase.WON -> copy.winTitle
                                GamePhase.LOST_TIME -> copy.lossTimeTitle
                                else -> copy.lossAttemptsTitle
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (isWin) colorScheme.secondary else colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (isWin) copy.winSubtitle else copy.lossSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }

                    // Revealed Secret Number
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colorScheme.surfaceContainerHigh,
                        border = BorderStroke(
                            1.dp,
                            if (isWin) colorScheme.secondary.copy(alpha = 0.5f) else colorScheme.outline,
                        ),
                    ) {
                        Text(
                            text = "${state.secretNumber}",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 48.sp,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (isWin) colorScheme.secondary else colorScheme.onSurface,
                            modifier = Modifier
                                .padding(horizontal = 32.dp, vertical = 10.dp)
                                .testTag("revealed_secret_number"),
                        )
                    }

                    // Round Stats Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ResultStatTile(
                            label = copy.statTries,
                            value = stringResource(R.string.stat_attempts_fmt, state.attemptsUsed, GameConstants.MAX_ATTEMPTS),
                            modifier = Modifier.weight(1f),
                        )
                        ResultStatTile(
                            label = if (isWin) copy.statLeft else copy.statTime,
                            value = stringResource(
                                R.string.stat_seconds_fmt,
                                if (isWin) state.secondsRemaining else state.secondsElapsed,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        ResultStatTile(
                            label = copy.statStreak,
                            value = "${state.stats.currentStreak}",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("play_again_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = copy.playAgain,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val rotationSpeed: Float,
    val color: Color,
    val widthDp: Float,
    val heightDp: Float,
    val drift: Float,
)

@Composable
private fun ConfettiBurstOverlay(modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    val particles = remember {
        val palette = listOf(AmberGold, AmberGlow, SignalMint, SignalSky, SignalCoral, Color.White)
        val rng = Random(42)
        List(54) { idx ->
            ConfettiParticle(
                angleRad = (rng.nextFloat() * 140f + 200f) * (Math.PI / 180.0).toFloat(),
                speed = 260f + rng.nextFloat() * 540f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 720f,
                color = palette[idx % palette.size],
                widthDp = 6f + rng.nextFloat() * 6f,
                heightDp = 10f + rng.nextFloat() * 8f,
                drift = (rng.nextFloat() - 0.5f) * 140f,
            )
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 2200, easing = LinearEasing))
    }

    Canvas(modifier = modifier) {
        val t = progress.value
        if (t >= 1f) return@Canvas
        val originX = size.width / 2f
        val originY = size.height * 0.34f
        val gravity = 980f
        val alpha = (1f - t * t).coerceIn(0f, 1f)

        particles.forEach { p ->
            val x = originX + cos(p.angleRad) * p.speed * t + p.drift * t
            val y = originY + sin(p.angleRad) * p.speed * t + 0.5f * gravity * t * t
            rotate(degrees = p.rotationSpeed * t, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color.copy(alpha = alpha),
                    topLeft = Offset(x - p.widthDp.dp.toPx() / 2f, y - p.heightDp.dp.toPx() / 2f),
                    size = Size(p.widthDp.dp.toPx(), p.heightDp.dp.toPx()),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesAndStatsSheet(
    state: GameUiState,
    copy: GameCopy,
    onDismiss: () -> Unit,
    onToggleSound: () -> Unit,
    onResetStats: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.surfaceContainer,
        contentColor = colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                    Text(
                        text = copy.rulesTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colorScheme.onSurface,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = copy.close,
                        tint = colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Stats Summary Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ResultStatTile(
                    label = copy.statPlayed,
                    value = "${state.stats.gamesPlayed}",
                    modifier = Modifier.weight(1f),
                )
                ResultStatTile(
                    label = copy.statWins,
                    value = "${state.stats.gamesWon}",
                    modifier = Modifier.weight(1f),
                )
                ResultStatTile(
                    label = copy.statStreak,
                    value = "${state.stats.bestStreak}",
                    modifier = Modifier.weight(1f),
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = copy.statBest,
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (state.stats.hasBestRecord) {
                            stringResource(
                                R.string.stat_best_fmt,
                                state.stats.bestAttempts,
                                state.stats.bestTimeSeconds,
                            )
                        } else {
                            stringResource(R.string.stat_none)
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = colorScheme.primary,
                    )
                }
            }

            HorizontalDivider(color = colorScheme.outlineVariant)

            RuleRow(
                icon = Icons.Rounded.Numbers,
                title = copy.rule1Title,
                description = copy.rule1Desc,
            )
            RuleRow(
                icon = Icons.Rounded.TouchApp,
                title = copy.rule2Title,
                description = copy.rule2Desc,
            )
            RuleRow(
                icon = Icons.Rounded.Timer,
                title = copy.rule3Title,
                description = copy.rule3Desc,
            )

            // Pro tip callout
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, colorScheme.tertiary.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = colorScheme.tertiary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = copy.proTip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurface,
                    )
                }
            }

            HorizontalDivider(color = colorScheme.outlineVariant)

            // Sound Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = copy.soundLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                }
                Switch(
                    checked = state.soundEnabled,
                    onCheckedChange = { onToggleSound() },
                    modifier = Modifier.testTag("sound_switch"),
                )
            }

            if (state.stats.gamesPlayed > 0) {
                TextButton(
                    onClick = onResetStats,
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("reset_stats_button"),
                ) {
                    Text(
                        text = copy.resetStats,
                        color = colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleRow(
    icon: ImageVector,
    title: String,
    description: String,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(12.dp),
            color = colorScheme.surfaceContainerHigh,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
        }
    }
}

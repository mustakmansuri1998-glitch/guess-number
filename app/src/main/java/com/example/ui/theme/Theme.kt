package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val VaultDarkColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = OnAmber,
    primaryContainer = AmberContainer,
    onPrimaryContainer = AmberGlow,
    secondary = SignalMint,
    onSecondary = VaultDeep,
    secondaryContainer = SignalMintContainer,
    onSecondaryContainer = SignalMint,
    tertiary = SignalSky,
    onTertiary = VaultDeep,
    tertiaryContainer = SignalSkyContainer,
    onTertiaryContainer = SignalSky,
    error = SignalCoral,
    onError = VaultDeep,
    errorContainer = SignalCoralContainer,
    onErrorContainer = SignalCoral,
    background = VaultDeep,
    onBackground = InkPrimary,
    surface = VaultSurface,
    onSurface = InkPrimary,
    surfaceVariant = VaultSurfaceHigh,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = VaultDeep,
    surfaceContainerLow = VaultNight,
    surfaceContainer = VaultSurface,
    surfaceContainerHigh = VaultSurfaceHigh,
    surfaceContainerHighest = VaultSurfaceHighest,
    outline = VaultOutline,
    outlineVariant = VaultOutlineSubtle,
)

private val VaultShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun NumberGuessTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = VaultDarkColorScheme,
        typography = AppTypography,
        shapes = VaultShapes,
        content = content,
    )
}

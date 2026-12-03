package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val RollCalcColorScheme = darkColorScheme(
    primary = StakeBluePrimary,
    onPrimary = StakeTextWhite,
    primaryContainer = StakeElevatedSurface,
    onPrimaryContainer = StakeTextWhite,
    secondary = StakeWinGreen,
    onSecondary = StakeBgDeep,
    secondaryContainer = StakeActivePill,
    onSecondaryContainer = StakeTextWhite,
    tertiary = StakeLossRed,
    onTertiary = StakeTextWhite,
    background = StakeBgDark,
    onBackground = StakeTextWhite,
    surface = StakeCardSurface,
    onSurface = StakeTextWhite,
    surfaceVariant = StakeElevatedSurface,
    onSurfaceVariant = StakeTextSecondary,
    outline = StakeBorder,
    outlineVariant = StakeActivePill,
    error = StakeLossRed,
    onError = StakeTextWhite
)

private val RollCalcShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun RollCalcTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RollCalcColorScheme,
        typography = Typography,
        shapes = RollCalcShapes,
        content = content
    )
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.DiceCalculatorEngine
import com.example.domain.RollDirection
import com.example.ui.DiceCalculatorUiState
import com.example.ui.components.StakeDiceRangeSlider
import com.example.ui.components.StakeNumericField
import com.example.ui.components.StakePresetChip
import com.example.ui.theme.StakeBgDark
import com.example.ui.theme.StakeBorder
import com.example.ui.theme.StakeCardSurface
import com.example.ui.theme.StakeLossRed
import com.example.ui.theme.StakeTextMuted
import com.example.ui.theme.StakeTextSecondary
import com.example.ui.theme.StakeTextWhite
import com.example.ui.theme.StakeWarningAmber
import com.example.ui.theme.StakeWinGreen
import com.example.ui.theme.TabularNumericStyle
import kotlin.math.abs

private val MaxBetPresets = listOf(0.5, 1.0, 2.0, 3.0, 4.0, 5.0)
private val MinBetPresets = listOf(0.1, 0.15, 0.2, 0.25, 0.3, 0.35, 0.4, 0.5)
private val IncreasePresets = listOf(0.0, 10.0, 25.0, 50.0, 100.0)

@Composable
fun CalculatorScreen(
    uiState: DiceCalculatorUiState,
    onBankrollChange: (String) -> Unit,
    onMaxBetPctChange: (String) -> Unit,
    onSelectMaxBetPreset: (Double) -> Unit,
    onMinBetPctChange: (String) -> Unit,
    onSelectMinBetPreset: (Double) -> Unit,
    onMultiplierChange: (String) -> Unit,
    onRollTargetChange: (String) -> Unit,
    onWinChanceChange: (String) -> Unit,
    onSliderTargetChange: (Float) -> Unit,
    onToggleRollDirection: () -> Unit,
    onIncreaseOnLossChange: (String) -> Unit,
    onSelectIncreasePreset: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val decimals = uiState.decimalPrecision

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StakeBgDark),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Single Bankroll Balance Input
            item {
                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.bankroll_balance_title),
                            color = StakeTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        StakeNumericField(
                            value = uiState.bankrollInput,
                            onValueChange = onBankrollChange,
                            placeholder = "0.00000000",
                            testTag = "bankroll_balance_input"
                        )
                    }
                }
            }

            // 2. Max Bet % & Min Bet % Sizing Card
            item {
                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.max_bet_amt_label),
                            color = StakeTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StakeNumericField(
                                value = uiState.maxBetPctInput,
                                onValueChange = onMaxBetPctChange,
                                placeholder = "0.5",
                                trailingContent = {
                                    Text(
                                        text = "%",
                                        color = StakeTextSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(end = 6.dp)
                                    )
                                },
                                testTag = "max_bet_pct_input",
                                modifier = Modifier.weight(0.42f)
                            )
                            CalculatedAmountBox(
                                label = stringResource(R.string.amt_of_bankroll),
                                amount = DiceCalculatorEngine.formatAmount(uiState.maxBetAmount, decimals),
                                modifier = Modifier.weight(0.58f)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MaxBetPresets.forEach { pct ->
                                StakePresetChip(
                                    label = DiceCalculatorEngine.formatPercent(pct),
                                    selected = abs(uiState.maxBetPct - pct) < 0.0001,
                                    onClick = { onSelectMaxBetPreset(pct) },
                                    testTag = "max_bet_chip_$pct"
                                )
                            }
                        }

                        HorizontalDivider(color = StakeBorder.copy(alpha = 0.45f))

                        Text(
                            text = stringResource(R.string.min_bet_amt_label),
                            color = StakeTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StakeNumericField(
                                value = uiState.minBetPctInput,
                                onValueChange = onMinBetPctChange,
                                placeholder = "0.15",
                                trailingContent = {
                                    Text(
                                        text = "%",
                                        color = StakeTextSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(end = 6.dp)
                                    )
                                },
                                testTag = "min_bet_pct_input",
                                modifier = Modifier.weight(0.42f)
                            )
                            CalculatedAmountBox(
                                label = "Base Bet (Loss #1)",
                                amount = DiceCalculatorEngine.formatAmount(uiState.minBetAmount, decimals),
                                modifier = Modifier.weight(0.58f)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MinBetPresets.forEach { pct ->
                                StakePresetChip(
                                    label = DiceCalculatorEngine.formatPercent(pct),
                                    selected = abs(uiState.minBetPct - pct) < 0.0001,
                                    onClick = { onSelectMinBetPreset(pct) },
                                    testTag = "min_bet_chip_$pct"
                                )
                            }
                        }
                    }
                }
            }

            // 3. Dice Controls (Slider + Multiplier / Roll Over / Win Chance + Increase on Loss %)
            item {
                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StakeDiceRangeSlider(
                            rollTarget = uiState.rollTarget,
                            rollDirection = uiState.rollDirection,
                            onTargetChanged = onSliderTargetChange
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.multiplier_label),
                                    color = StakeTextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                StakeNumericField(
                                    value = uiState.multiplierInput,
                                    onValueChange = onMultiplierChange,
                                    placeholder = "2.0000",
                                    testTag = "multiplier_input"
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (uiState.rollDirection == RollDirection.OVER) {
                                        stringResource(R.string.roll_over_label)
                                    } else {
                                        stringResource(R.string.roll_under_label)
                                    },
                                    color = StakeTextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                StakeNumericField(
                                    value = uiState.rollTargetInput,
                                    onValueChange = onRollTargetChange,
                                    placeholder = "50.50",
                                    showClearButton = false,
                                    trailingContent = {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .clickable(onClick = onToggleRollDirection)
                                                .testTag("swap_roll_direction_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Loop,
                                                contentDescription = stringResource(R.string.swap_roll_direction),
                                                tint = StakeTextWhite,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                    },
                                    testTag = "roll_target_input"
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.win_chance_label),
                                    color = StakeTextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                StakeNumericField(
                                    value = uiState.winChanceInput,
                                    onValueChange = onWinChanceChange,
                                    placeholder = "49.5000",
                                    showClearButton = false,
                                    trailingContent = {
                                        Text(
                                            text = "%",
                                            color = StakeTextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(end = 6.dp)
                                        )
                                    },
                                    testTag = "win_chance_input"
                                )
                            }
                        }

                        HorizontalDivider(color = StakeBorder.copy(alpha = 0.45f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.increase_on_loss_label),
                                color = StakeTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Profit on Win: ${
                                    DiceCalculatorEngine.formatAmount(uiState.profitOnWin, decimals)
                                }",
                                style = TabularNumericStyle.copy(
                                    color = StakeWinGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }

                        StakeNumericField(
                            value = uiState.increaseOnLossPctInput,
                            onValueChange = onIncreaseOnLossChange,
                            placeholder = "0",
                            trailingContent = {
                                Text(
                                    text = "%",
                                    color = StakeTextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(end = 6.dp)
                                )
                            },
                            testTag = "increase_on_loss_input"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IncreasePresets.forEach { pct ->
                                StakePresetChip(
                                    label = if (pct == 0.0) "0% Flat" else DiceCalculatorEngine.formatPercent(pct),
                                    selected = abs(uiState.increaseOnLossPct - pct) < 0.0001,
                                    onClick = { onSelectIncreasePreset(pct) },
                                    testTag = "increase_chip_$pct"
                                )
                            }
                            val breakEven = uiState.breakEvenIncreasePct
                            if (IncreasePresets.none { abs(it - breakEven) < 0.1 }) {
                                StakePresetChip(
                                    label = "Break-even ${DiceCalculatorEngine.formatPercent(breakEven, 1)}",
                                    selected = abs(uiState.increaseOnLossPct - breakEven) < 0.1,
                                    onClick = { onSelectIncreasePreset(breakEven) },
                                    testTag = "increase_chip_breakeven"
                                )
                            }
                        }
                    }
                }
            }

            // 4. Four-Metric Summary (Busts At, Safe Losses, > Max Bet, Cumulative Loss)
            item {
                val bust = uiState.bustSummary
                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompactStatBox(
                                label = "Busts At",
                                value = if (uiState.activeBankroll <= 0.0) {
                                    "—"
                                } else {
                                    bust.bustLossNumber?.let { "Loss #$it" } ?: ">10,000"
                                },
                                color = StakeLossRed,
                                modifier = Modifier.weight(1f)
                            )
                            CompactStatBox(
                                label = "Safe Losses",
                                value = if (uiState.activeBankroll <= 0.0) "—" else "${bust.maxSafeLosses}",
                                color = StakeWinGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompactStatBox(
                                label = "> Max Bet",
                                value = if (uiState.activeBankroll <= 0.0) {
                                    "—"
                                } else {
                                    bust.maxBetExceededAtLoss?.let { "Loss #$it" } ?: "Never"
                                },
                                color = if (bust.maxBetExceededAtLoss != null) StakeWarningAmber else StakeTextWhite,
                                modifier = Modifier.weight(1f)
                            )
                            CompactStatBox(
                                label = "Cumulative Loss",
                                value = if (uiState.activeBankroll <= 0.0) {
                                    "—"
                                } else {
                                    DiceCalculatorEngine.formatAmount(
                                        bust.cumulativeLossBeforeBust,
                                        decimals
                                    )
                                },
                                color = StakeTextWhite,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatedAmountBox(
    label: String,
    amount: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(StakeBgDark)
            .border(1.dp, StakeBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            color = StakeTextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            text = amount,
            style = TabularNumericStyle.copy(
                color = StakeTextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CompactStatBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(StakeBgDark)
            .border(1.dp, StakeBorder.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            color = StakeTextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            text = value,
            style = TabularNumericStyle.copy(
                color = color,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

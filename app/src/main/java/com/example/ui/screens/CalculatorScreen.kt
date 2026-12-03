package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.BalanceMode
import com.example.domain.DiceCalculatorEngine
import com.example.domain.RollDirection
import com.example.ui.DiceCalculatorUiState
import com.example.ui.components.FieldSectionLabel
import com.example.ui.components.StakeDiceRangeSlider
import com.example.ui.components.StakeNumericField
import com.example.ui.components.StakePresetChip
import com.example.ui.components.StakeSegmentedControl
import com.example.ui.components.StatusBadge
import com.example.ui.theme.StakeActivePill
import com.example.ui.theme.StakeBgDark
import com.example.ui.theme.StakeBluePrimary
import com.example.ui.theme.StakeBorder
import com.example.ui.theme.StakeCardSurface
import com.example.ui.theme.StakeElevatedSurface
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
private val IncreasePresets = listOf(0.0, 5.0, 10.0, 25.0, 50.0, 100.0)

@Composable
fun CalculatorScreen(
    uiState: DiceCalculatorUiState,
    onBalanceChange: (Int, String) -> Unit,
    onAddBalance: () -> Unit,
    onRemoveBalance: (Int) -> Unit,
    onBalanceModeChange: (BalanceMode) -> Unit,
    onSelectBalanceSlot: (Int) -> Unit,
    onMaxBetPctChange: (String) -> Unit,
    onSelectMaxBetPreset: (Double) -> Unit,
    onMinBetPctChange: (String) -> Unit,
    onSelectMinBetPreset: (Double) -> Unit,
    onHalveMinBet: () -> Unit,
    onDoubleMinBet: () -> Unit,
    onMultiplierChange: (String) -> Unit,
    onRollTargetChange: (String) -> Unit,
    onWinChanceChange: (String) -> Unit,
    onSliderTargetChange: (Float) -> Unit,
    onToggleRollDirection: () -> Unit,
    onAdvanceModeChange: (Boolean) -> Unit,
    onIncreaseOnLossChange: (String) -> Unit,
    onSelectIncreasePreset: (Double) -> Unit,
    onOpenFullTable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val decimals = uiState.decimalPrecision
    val prefix = uiState.currencyPrefix
    val milestonePreview = uiState.lossRows.take(12)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StakeBgDark),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Multi-Balance Inputer Card (No Quick Balance buttons)
            item {
                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.bankroll_balance_title),
                                    color = StakeTextWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.multi_balance_subtitle),
                                    color = StakeTextMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(StakeElevatedSurface)
                                    .border(1.dp, StakeBorder, RoundedCornerShape(8.dp))
                                    .clickable(onClick = onAddBalance)
                                    .testTag("add_balance_slot_button")
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.add_balance),
                                    tint = StakeBluePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Add",
                                    color = StakeTextWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        StakeSegmentedControl(
                            leftLabel = stringResource(R.string.mode_combined),
                            rightLabel = stringResource(R.string.mode_individual),
                            isRightSelected = uiState.balanceMode == BalanceMode.INDIVIDUAL,
                            onSelectLeft = { onBalanceModeChange(BalanceMode.COMBINED) },
                            onSelectRight = { onBalanceModeChange(BalanceMode.INDIVIDUAL) },
                            leftTag = "balance_mode_combined",
                            rightTag = "balance_mode_individual"
                        )

                        uiState.balances.forEachIndexed { index, slot ->
                            val isSelectedSlot = uiState.balanceMode == BalanceMode.INDIVIDUAL &&
                                uiState.selectedBalanceId == slot.id
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Slot number badge (tap to activate slot)
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelectedSlot) StakeBluePrimary else StakeElevatedSurface
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelectedSlot) StakeBluePrimary else StakeBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onSelectBalanceSlot(slot.id) }
                                        .testTag("balance_slot_badge_${slot.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        color = StakeTextWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                StakeNumericField(
                                    value = slot.amountInput,
                                    onValueChange = { onBalanceChange(slot.id, it) },
                                    placeholder = "0.00000000 (${slot.label})",
                                    testTag = "balance_input_${slot.id}",
                                    modifier = Modifier.weight(1f)
                                )

                                if (uiState.balances.size > 1) {
                                    IconButton(
                                        onClick = { onRemoveBalance(slot.id) },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("remove_balance_${slot.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = stringResource(R.string.remove_balance),
                                            tint = StakeTextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Active Bankroll readout bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(StakeBgDark)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (uiState.balanceMode == BalanceMode.COMBINED) {
                                    "Active Bankroll (Total)"
                                } else {
                                    val activeLabel = uiState.balances
                                        .find { it.id == uiState.selectedBalanceId }?.label
                                        ?: "Selected"
                                    "Active Bankroll ($activeLabel)"
                                },
                                color = StakeTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = DiceCalculatorEngine.formatAmount(
                                    uiState.activeBankroll,
                                    decimals,
                                    prefix
                                ),
                                style = TabularNumericStyle.copy(
                                    color = StakeWinGreen,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // 2. Max Bet Amt % & Min Bet Amt % Card (Handwritten Note Specification)
            item {
                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Max Bet Amt % Set
                        FieldSectionLabel(
                            text = stringResource(R.string.max_bet_amt_label),
                            rightText = "Default 0.5%"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StakeNumericField(
                                value = uiState.maxBetPctInput,
                                onValueChange = onMaxBetPctChange,
                                placeholder = "0.5",
                                trailingContent = {
                                    Text(
                                        text = "%",
                                        color = StakeTextSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                },
                                testTag = "max_bet_pct_input",
                                modifier = Modifier.weight(0.44f)
                            )

                            // Amt of Bankroll calculated readout
                            Column(
                                modifier = Modifier
                                    .weight(0.56f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(StakeBgDark)
                                    .border(1.dp, StakeBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.amt_of_bankroll),
                                    color = StakeTextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                Text(
                                    text = DiceCalculatorEngine.formatAmount(
                                        uiState.maxBetAmount,
                                        decimals,
                                        prefix
                                    ),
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

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MaxBetPresets.forEach { pct ->
                                val isSelected = abs(uiState.maxBetPct - pct) < 0.0001
                                StakePresetChip(
                                    label = DiceCalculatorEngine.formatPercent(pct),
                                    selected = isSelected,
                                    onClick = { onSelectMaxBetPreset(pct) },
                                    testTag = "max_bet_chip_$pct"
                                )
                            }
                        }

                        HorizontalDivider(color = StakeBorder.copy(alpha = 0.5f))

                        // Min Bet Amt % Set (Base Bet)
                        FieldSectionLabel(
                            text = stringResource(R.string.min_bet_amt_label),
                            rightText = "Default 0.15%"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StakeNumericField(
                                value = uiState.minBetPctInput,
                                onValueChange = onMinBetPctChange,
                                placeholder = "0.15",
                                trailingContent = {
                                    Text(
                                        text = "%",
                                        color = StakeTextSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                },
                                testTag = "min_bet_pct_input",
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            // Screenshot-matched 1/2 | 2x bar
                            Row(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(StakeElevatedSurface)
                                    .border(1.dp, StakeBorder, RoundedCornerShape(8.dp)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clickable(onClick = onHalveMinBet)
                                        .testTag("halve_bet_button")
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "½",
                                        color = StakeTextWhite,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(22.dp)
                                        .background(StakeBorder)
                                )
                                Box(
                                    modifier = Modifier
                                        .clickable(onClick = onDoubleMinBet)
                                        .testTag("double_bet_button")
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "2×",
                                        color = StakeTextWhite,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Calculated Base Bet Amount bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(StakeBgDark)
                                .border(1.dp, StakeBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Base Bet Amount (Loss #1)",
                                color = StakeTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = DiceCalculatorEngine.formatAmount(
                                    uiState.minBetAmount,
                                    decimals,
                                    prefix
                                ),
                                style = TabularNumericStyle.copy(
                                    color = StakeTextWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MinBetPresets.forEach { pct ->
                                val isSelected = abs(uiState.minBetPct - pct) < 0.0001
                                StakePresetChip(
                                    label = DiceCalculatorEngine.formatPercent(pct),
                                    selected = isSelected,
                                    onClick = { onSelectMinBetPreset(pct) },
                                    testTag = "min_bet_chip_$pct"
                                )
                            }
                        }
                    }
                }
            }

            // 3. Screenshot-Matched Dice Slider, Multiplier/Roll/WinChance, Profit on Win & Advance Mode
            item {
                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        StakeDiceRangeSlider(
                            rollTarget = uiState.rollTarget,
                            rollDirection = uiState.rollDirection,
                            onTargetChanged = onSliderTargetChange
                        )

                        // 3-column inputs: Multiplier | Roll Over | Win Chance
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .clickable(onClick = onToggleRollDirection)
                                                .testTag("swap_roll_direction_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Loop,
                                                contentDescription = stringResource(R.string.swap_roll_direction),
                                                tint = StakeTextWhite,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    testTag = "roll_target_input"
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(end = 6.dp)
                                        )
                                    },
                                    testTag = "win_chance_input"
                                )
                            }
                        }

                        // Profit on Win
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FieldSectionLabel(
                                text = stringResource(R.string.profit_on_win_label),
                                rightText = "${DiceCalculatorEngine.formatPercent(uiState.multiplier * 100 - 100, 1)} ROI"
                            )
                            StakeNumericField(
                                value = DiceCalculatorEngine.formatAmount(
                                    uiState.profitOnWin,
                                    decimals,
                                    prefix
                                ),
                                onValueChange = {},
                                readOnly = true,
                                showClearButton = false,
                                testTag = "profit_on_win_display"
                            )
                        }

                        // Standard / Advance segmented control (styled like Manual / Auto)
                        StakeSegmentedControl(
                            leftLabel = stringResource(R.string.tab_standard),
                            rightLabel = stringResource(R.string.tab_advance),
                            isRightSelected = uiState.isAdvanceMode,
                            onSelectLeft = { onAdvanceModeChange(false) },
                            onSelectRight = { onAdvanceModeChange(true) },
                            leftTag = "mode_standard_tab",
                            rightTag = "mode_advance_tab"
                        )

                        AnimatedVisibility(visible = uiState.isAdvanceMode) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                FieldSectionLabel(
                                    text = stringResource(R.string.increase_on_loss_label),
                                    rightText = "Break-even: ${
                                        DiceCalculatorEngine.formatPercent(
                                            uiState.breakEvenIncreasePct,
                                            1
                                        )
                                    }"
                                )

                                StakeNumericField(
                                    value = uiState.increaseOnLossPctInput,
                                    onValueChange = onIncreaseOnLossChange,
                                    placeholder = "0",
                                    trailingContent = {
                                        Text(
                                            text = "%",
                                            color = StakeTextSecondary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp)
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
                                        val isSelected = abs(uiState.increaseOnLossPct - pct) < 0.0001
                                        StakePresetChip(
                                            label = if (pct == 0.0) "0% Flat" else DiceCalculatorEngine.formatPercent(pct),
                                            selected = isSelected,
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
                }
            }

            // 4. Bust Threshold Analysis Card
            item {
                val bust = uiState.bustSummary
                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (bust.bustLossNumber != null && bust.bustLossNumber <= 20) {
                                StakeLossRed.copy(alpha = 0.6f)
                            } else {
                                StakeBorder.copy(alpha = 0.6f)
                            },
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = if (bust.bustLossNumber != null) StakeWarningAmber else StakeWinGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.bust_analysis_title),
                                color = StakeTextWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (uiState.activeBankroll <= 0.0 || uiState.minBetAmount <= 0.0) {
                            Text(
                                text = "Enter a Bankroll Balance above to see the exact loss step where your bankroll busts.",
                                color = StakeTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatMiniCard(
                                    label = stringResource(R.string.busts_at_loss),
                                    value = bust.bustLossNumber?.let { "Loss #$it" } ?: "> 10,000",
                                    accentColor = StakeLossRed,
                                    modifier = Modifier.weight(1f)
                                )
                                StatMiniCard(
                                    label = stringResource(R.string.max_safe_losses),
                                    value = "${bust.maxSafeLosses} losses",
                                    accentColor = StakeWinGreen,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatMiniCard(
                                    label = "Total at Bust Step",
                                    value = if (bust.bustLossNumber != null) {
                                        DiceCalculatorEngine.formatAmount(
                                            bust.cumulativeLossAtBust,
                                            decimals,
                                            prefix
                                        )
                                    } else {
                                        "—"
                                    },
                                    accentColor = StakeTextWhite,
                                    modifier = Modifier.weight(1f)
                                )
                                StatMiniCard(
                                    label = stringResource(R.string.max_bet_exceeded_at),
                                    value = bust.maxBetExceededAtLoss?.let { "Loss #$it" }
                                        ?: "Within Max",
                                    accentColor = if (bust.maxBetExceededAtLoss != null) {
                                        StakeWarningAmber
                                    } else {
                                        StakeWinGreen
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (bust.oneInOdds != null && bust.bustLossNumber != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(StakeBgDark)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${stringResource(R.string.streak_odds)} (${bust.bustLossNumber} losses)",
                                        color = StakeTextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "1 in ${DiceCalculatorEngine.formatCompactNumber(bust.oneInOdds)}",
                                        style = TabularNumericStyle.copy(
                                            color = StakeBluePrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Cumulative Loss Milestones Preview Card + Blue CTA
            item {
                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.loss_table_title),
                                color = StakeTextWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "1, 5..100, 110..200",
                                color = StakeTextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(StakeBgDark)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.col_loss),
                                color = StakeTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(0.18f)
                            )
                            Text(
                                text = stringResource(R.string.col_bet_amt),
                                color = StakeTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(0.32f)
                            )
                            Text(
                                text = stringResource(R.string.col_total_loss),
                                color = StakeTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(0.32f)
                            )
                            Text(
                                text = stringResource(R.string.col_status),
                                color = StakeTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(0.18f)
                            )
                        }

                        milestonePreview.forEach { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${row.lossNumber}",
                                    style = TabularNumericStyle.copy(
                                        color = StakeTextWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.weight(0.18f)
                                )
                                Text(
                                    text = DiceCalculatorEngine.formatAmount(
                                        row.betAmount,
                                        decimals.coerceAtMost(6),
                                        prefix
                                    ),
                                    style = TabularNumericStyle.copy(
                                        color = StakeTextWhite,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(0.32f)
                                )
                                Text(
                                    text = DiceCalculatorEngine.formatAmount(
                                        row.cumulativeLoss,
                                        decimals.coerceAtMost(6),
                                        prefix
                                    ),
                                    style = TabularNumericStyle.copy(
                                        color = if (row.isBust) StakeLossRed else StakeTextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(0.32f)
                                )
                                Box(modifier = Modifier.weight(0.18f)) {
                                    StatusBadge(
                                        isBust = row.isBust,
                                        exceedsMaxBet = row.exceedsMaxBet
                                    )
                                }
                            }
                            HorizontalDivider(color = StakeBorder.copy(alpha = 0.25f))
                        }

                        Button(
                            onClick = onOpenFullTable,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StakeBluePrimary,
                                contentColor = StakeTextWhite
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_full_table_button")
                        ) {
                            Text(
                                text = "View Full Loss Table (Up to 200)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    label: String,
    value: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(StakeBgDark)
            .border(1.dp, StakeBorder.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            color = StakeTextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = TabularNumericStyle.copy(
                color = accentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.DiceCalculatorEngine
import com.example.domain.TableFilterMode
import com.example.ui.DiceCalculatorUiState
import com.example.ui.components.StakeNumericField
import com.example.ui.components.StakePresetChip
import com.example.ui.theme.StakeBgDark
import com.example.ui.theme.StakeBluePrimary
import com.example.ui.theme.StakeBorder
import com.example.ui.theme.StakeCardSurface
import com.example.ui.theme.StakeLossRed
import com.example.ui.theme.StakeTextMuted
import com.example.ui.theme.StakeTextSecondary
import com.example.ui.theme.StakeTextWhite
import com.example.ui.theme.StakeWinGreen
import com.example.ui.theme.TabularNumericStyle

@Composable
fun MultipleTableScreen(
    uiState: DiceCalculatorUiState,
    onMultiBalanceChange: (Int, String) -> Unit,
    onSelectSlotTab: (Int) -> Unit,
    onFilterModeChange: (TableFilterMode) -> Unit,
    onDecimalPrecisionChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val decimals = uiState.decimalPrecision
    val selectedSlotTab = uiState.selectedMultiSlot.coerceIn(0, 3)
    var expandedRowKey by remember { mutableStateOf<String?>(null) }

    val activeFilter = uiState.tableFilterMode
    val selectedSlot = uiState.multiTableBalances.firstOrNull { it.id == selectedSlotTab }

    val visibleComparisons = if (selectedSlotTab == 0) {
        uiState.balanceComparisons.filter { it.slot.numericValue > 0.0 }
    } else {
        uiState.balanceComparisons.filter { it.slot.id == selectedSlotTab && it.slot.numericValue > 0.0 }
    }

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
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // 1. Segmented Tab Bar for every opening balance: Bal 1 | Bal 2 | Bal 3 | All
            item {
                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        uiState.multiTableBalances.forEachIndexed { idx, slot ->
                            OpeningTabItem(
                                label = "Bal ${idx + 1}",
                                hasValue = slot.numericValue > 0.0,
                                selected = selectedSlotTab == slot.id,
                                onClick = { onSelectSlotTab(slot.id) },
                                testTag = "multi_tab_${slot.id}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OpeningTabItem(
                            label = stringResource(R.string.tab_all),
                            hasValue = uiState.multiTableBalances.any { it.numericValue > 0.0 },
                            selected = selectedSlotTab == 0,
                            onClick = { onSelectSlotTab(0) },
                            testTag = "multi_tab_all",
                            modifier = Modifier.weight(0.85f)
                        )
                    }
                }
            }

            // 2. Opening balance input for the active tab (full-width for single tab, 3-column for All)
            item {
                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    if (selectedSlot != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.opening_balance_n, selectedSlot.id),
                                color = StakeTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            StakeNumericField(
                                value = selectedSlot.amountInput,
                                onValueChange = { onMultiBalanceChange(selectedSlot.id, it) },
                                placeholder = "0.00000000",
                                testTag = "multi_balance_input_${selectedSlot.id}"
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            uiState.multiTableBalances.forEachIndexed { idx, slot ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "Bal ${idx + 1}",
                                        color = StakeTextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StakeNumericField(
                                        value = slot.amountInput,
                                        onValueChange = { onMultiBalanceChange(slot.id, it) },
                                        placeholder = "${idx + 1}",
                                        showClearButton = false,
                                        testTag = "multi_balance_input_${slot.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Compact Filters + Precision Toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StakePresetChip(
                        label = stringResource(R.string.filter_milestones),
                        selected = activeFilter == TableFilterMode.MILESTONES,
                        onClick = { onFilterModeChange(TableFilterMode.MILESTONES) },
                        testTag = "multi_filter_milestones"
                    )
                    StakePresetChip(
                        label = "1–200",
                        selected = activeFilter == TableFilterMode.ALL_STEPS,
                        onClick = { onFilterModeChange(TableFilterMode.ALL_STEPS) },
                        testTag = "multi_filter_all"
                    )
                    StakePresetChip(
                        label = stringResource(R.string.filter_until_bust),
                        selected = activeFilter == TableFilterMode.UNTIL_BUST,
                        onClick = { onFilterModeChange(TableFilterMode.UNTIL_BUST) },
                        testTag = "multi_filter_bust"
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    StakePresetChip(
                        label = "${decimals}d",
                        selected = false,
                        onClick = { onDecimalPrecisionChange(if (decimals == 8) 4 else 8) },
                        testTag = "multi_toggle_decimals"
                    )
                }
            }

            // 4. Empty state or Separate Table(s)
            if (visibleComparisons.isEmpty()) {
                item {
                    Surface(
                        color = StakeCardSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.GridOn,
                                contentDescription = null,
                                tint = StakeTextMuted,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = if (selectedSlot != null) {
                                    stringResource(R.string.empty_multi_slot_tip, selectedSlot.id)
                                } else {
                                    stringResource(R.string.empty_multi_all_tip)
                                },
                                color = StakeTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                visibleComparisons.forEachIndexed { idx, comparison ->
                    val slot = comparison.slot
                    val rows = DiceCalculatorEngine.generateLossRows(
                        bankroll = slot.numericValue,
                        minBetPct = uiState.minBetPct,
                        maxBetPct = uiState.maxBetPct,
                        multiplier = uiState.multiplier,
                        increaseOnLossPct = uiState.increaseOnLossPct,
                        filterMode = activeFilter
                    )

                    item(key = "header_slot_${slot.id}") {
                        Surface(
                            color = StakeCardSurface,
                            shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = if (idx > 0) 10.dp else 0.dp)
                                .border(
                                    1.dp,
                                    StakeBorder.copy(alpha = 0.6f),
                                    RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Table ${slot.id} (${
                                        DiceCalculatorEngine.formatAmount(slot.numericValue, decimals)
                                    })",
                                    style = TabularNumericStyle.copy(
                                        color = StakeTextWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Base: ${
                                            DiceCalculatorEngine.formatAmount(
                                                comparison.minBetAmount,
                                                decimals.coerceAtMost(6)
                                            )
                                        }",
                                        style = TabularNumericStyle.copy(
                                            color = StakeTextMuted,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Text(
                                        text = "Max: ${
                                            DiceCalculatorEngine.formatAmount(
                                                comparison.maxBetAmount,
                                                decimals.coerceAtMost(6)
                                            )
                                        }",
                                        style = TabularNumericStyle.copy(
                                            color = StakeTextMuted,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Text(
                                        text = "Bust: ${
                                            comparison.bustLossNumber?.let { "#$it" } ?: ">10k"
                                        }",
                                        style = TabularNumericStyle.copy(
                                            color = if (comparison.bustLossNumber != null) {
                                                StakeLossRed
                                            } else {
                                                StakeWinGreen
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }

                    item(key = "col_header_${slot.id}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(StakeBluePrimary)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.col_loss),
                                color = StakeTextWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(0.14f)
                            )
                            Text(
                                text = stringResource(R.string.col_bet_amt),
                                color = StakeTextWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.28f)
                            )
                            Text(
                                text = "Cumulative",
                                color = StakeTextWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.30f)
                            )
                            Text(
                                text = "Left",
                                color = StakeTextWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.28f)
                            )
                        }
                    }

                    itemsIndexed(
                        items = rows,
                        key = { _, row -> "slot_${slot.id}_row_${row.lossNumber}" }
                    ) { rowIdx, row ->
                        val rowKey = "${slot.id}_${row.lossNumber}"
                        LossStepSpreadsheetRow(
                            row = row,
                            isEven = rowIdx % 2 == 0,
                            decimals = decimals,
                            expanded = expandedRowKey == rowKey,
                            onClick = {
                                expandedRowKey = if (expandedRowKey == rowKey) null else rowKey
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OpeningTabItem(
    label: String,
    hasValue: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) StakeBluePrimary else Color.Transparent,
        label = "openingTabBg"
    )
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = if (selected) StakeTextWhite else StakeTextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1
        )
        if (hasValue && !selected) {
            Box(
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(StakeWinGreen)
            )
        }
    }
}

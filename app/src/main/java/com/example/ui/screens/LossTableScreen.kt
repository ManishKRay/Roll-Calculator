package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.domain.DiceCalculatorEngine
import com.example.domain.LossStepRow
import com.example.domain.TableFilterMode
import com.example.ui.DiceCalculatorUiState
import com.example.ui.components.StakePresetChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.StakeBgDark
import com.example.ui.theme.StakeBluePrimary
import com.example.ui.theme.StakeBorder
import com.example.ui.theme.StakeCardSurface
import com.example.ui.theme.StakeElevatedSurface
import com.example.ui.theme.StakeLossRed
import com.example.ui.theme.StakeTextMuted
import com.example.ui.theme.StakeTextSecondary
import com.example.ui.theme.StakeTextWhite
import com.example.ui.theme.StakeWinGreen
import com.example.ui.theme.TabularNumericStyle

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LossTableScreen(
    uiState: DiceCalculatorUiState,
    onFilterModeChange: (TableFilterMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val decimals = uiState.decimalPrecision
    val prefix = uiState.currencyPrefix
    var expandedLossNumber by remember { mutableStateOf<Int?>(null) }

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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Summary strip & Filter Chips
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
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${DiceCalculatorEngine.formatFixedLabel(uiState.multiplier)}× • +${
                                    DiceCalculatorEngine.formatPercent(uiState.increaseOnLossPct)
                                }",
                                color = StakeBluePrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SummaryPill(
                                label = "Base (${DiceCalculatorEngine.formatPercent(uiState.minBetPct)})",
                                value = DiceCalculatorEngine.formatAmount(
                                    uiState.minBetAmount,
                                    decimals.coerceAtMost(6),
                                    prefix
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            SummaryPill(
                                label = "Max (${DiceCalculatorEngine.formatPercent(uiState.maxBetPct)})",
                                value = DiceCalculatorEngine.formatAmount(
                                    uiState.maxBetAmount,
                                    decimals.coerceAtMost(6),
                                    prefix
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            SummaryPill(
                                label = "Bust Step",
                                value = uiState.bustSummary.bustLossNumber?.let { "#$it" } ?: ">10k",
                                modifier = Modifier.weight(0.75f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StakePresetChip(
                                label = stringResource(R.string.filter_milestones),
                                selected = uiState.tableFilterMode == TableFilterMode.MILESTONES,
                                onClick = { onFilterModeChange(TableFilterMode.MILESTONES) },
                                testTag = "filter_milestones",
                                modifier = Modifier.weight(1f)
                            )
                            StakePresetChip(
                                label = stringResource(R.string.filter_all_steps),
                                selected = uiState.tableFilterMode == TableFilterMode.ALL_STEPS,
                                onClick = { onFilterModeChange(TableFilterMode.ALL_STEPS) },
                                testTag = "filter_all_steps",
                                modifier = Modifier.weight(1f)
                            )
                            StakePresetChip(
                                label = stringResource(R.string.filter_until_bust),
                                selected = uiState.tableFilterMode == TableFilterMode.UNTIL_BUST,
                                onClick = { onFilterModeChange(TableFilterMode.UNTIL_BUST) },
                                testTag = "filter_until_bust",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Sticky table column header
            stickyHeader {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StakeElevatedSurface)
                        .border(1.dp, StakeBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.col_loss),
                        color = StakeTextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.17f)
                    )
                    Text(
                        text = stringResource(R.string.col_bet_amt),
                        color = StakeTextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.32f)
                    )
                    Text(
                        text = stringResource(R.string.col_total_loss),
                        color = StakeTextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.33f)
                    )
                    Text(
                        text = stringResource(R.string.col_status),
                        color = StakeTextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.18f)
                    )
                }
            }

            items(
                items = uiState.lossRows,
                key = { it.lossNumber }
            ) { row ->
                val isExpanded = expandedLossNumber == row.lossNumber
                LossStepCardRow(
                    row = row,
                    decimals = decimals,
                    prefix = prefix,
                    expanded = isExpanded,
                    onClick = {
                        expandedLossNumber = if (isExpanded) null else row.lossNumber
                    }
                )
            }
        }
    }
}

@Composable
private fun LossStepCardRow(
    row: LossStepRow,
    decimals: Int,
    prefix: String,
    expanded: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (row.isBust) StakeLossRed.copy(alpha = 0.08f) else StakeCardSurface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (row.isBust) StakeLossRed.copy(alpha = 0.45f) else StakeBorder.copy(alpha = 0.45f),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .testTag("loss_row_${row.lossNumber}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${row.lossNumber}",
                    style = TabularNumericStyle.copy(
                        color = StakeTextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.weight(0.17f)
                )
                Text(
                    text = DiceCalculatorEngine.formatAmount(row.betAmount, decimals, prefix),
                    style = TabularNumericStyle.copy(
                        color = StakeTextWhite,
                        fontSize = 12.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(0.32f)
                )
                Text(
                    text = DiceCalculatorEngine.formatAmount(row.cumulativeLoss, decimals, prefix),
                    style = TabularNumericStyle.copy(
                        color = if (row.isBust) StakeLossRed else StakeTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(0.33f)
                )
                Box(modifier = Modifier.weight(0.18f)) {
                    StatusBadge(
                        isBust = row.isBust,
                        exceedsMaxBet = row.exceedsMaxBet
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HorizontalDivider(color = StakeBorder.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(2.dp))
                    DetailLine(
                        label = "Remaining Bankroll",
                        value = DiceCalculatorEngine.formatAmount(row.remainingBankroll, decimals, prefix),
                        valueColor = if (row.remainingBankroll < 0.0) StakeLossRed else StakeWinGreen
                    )
                    DetailLine(
                        label = "Net Profit if Step #${row.lossNumber} Wins",
                        value = DiceCalculatorEngine.formatAmount(row.netProfitIfWin, decimals, prefix),
                        valueColor = if (row.netProfitIfWin >= 0.0) StakeWinGreen else StakeLossRed
                    )
                    DetailLine(
                        label = "Bankroll Consumed",
                        value = DiceCalculatorEngine.formatPercent(row.bankrollUsedPercent, 2),
                        valueColor = StakeTextWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(StakeBgDark)
            .padding(horizontal = 8.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = StakeTextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = TabularNumericStyle.copy(
                color = StakeTextWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DetailLine(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = StakeTextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            style = TabularNumericStyle.copy(
                color = valueColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

private fun DiceCalculatorEngine.formatFixedLabel(value: Double): String {
    return String.format(java.util.Locale.US, "%.2f", value)
}

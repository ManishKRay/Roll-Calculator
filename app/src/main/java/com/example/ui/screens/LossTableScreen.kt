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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.DiceCalculatorEngine
import com.example.domain.LossStepRow
import com.example.domain.TableFilterMode
import com.example.ui.DiceCalculatorUiState
import com.example.ui.components.StakePresetChip
import com.example.ui.theme.StakeBgDark
import com.example.ui.theme.StakeBluePrimary
import com.example.ui.theme.StakeBorder
import com.example.ui.theme.StakeCardSurface
import com.example.ui.theme.StakeLossRed
import com.example.ui.theme.StakeTextMuted
import com.example.ui.theme.StakeTextSecondary
import com.example.ui.theme.StakeTextWhite
import com.example.ui.theme.StakeWarningAmber
import com.example.ui.theme.StakeWinGreen
import com.example.ui.theme.TabularNumericStyle

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LossTableScreen(
    uiState: DiceCalculatorUiState,
    onFilterModeChange: (TableFilterMode) -> Unit,
    onDecimalPrecisionChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val decimals = uiState.decimalPrecision
    var expandedLossNumber by remember { mutableStateOf<Int?>(null) }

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
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StakePresetChip(
                        label = stringResource(R.string.filter_milestones),
                        selected = uiState.tableFilterMode == TableFilterMode.MILESTONES,
                        onClick = { onFilterModeChange(TableFilterMode.MILESTONES) },
                        testTag = "filter_milestones"
                    )
                    StakePresetChip(
                        label = "1–200",
                        selected = uiState.tableFilterMode == TableFilterMode.ALL_STEPS,
                        onClick = { onFilterModeChange(TableFilterMode.ALL_STEPS) },
                        testTag = "filter_all_steps"
                    )
                    StakePresetChip(
                        label = stringResource(R.string.filter_until_bust),
                        selected = uiState.tableFilterMode == TableFilterMode.UNTIL_BUST,
                        onClick = { onFilterModeChange(TableFilterMode.UNTIL_BUST) },
                        testTag = "filter_until_bust"
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    StakePresetChip(
                        label = "${decimals}d",
                        selected = false,
                        onClick = { onDecimalPrecisionChange(if (decimals == 8) 4 else 8) },
                        testTag = "toggle_decimals_chip"
                    )
                }
            }

            if (uiState.activeBankroll <= 0.0) {
                item {
                    Surface(
                        color = StakeCardSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .border(1.dp, StakeBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TableChart,
                                contentDescription = null,
                                tint = StakeTextMuted,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = stringResource(R.string.empty_loss_table_tip),
                                color = StakeTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                stickyHeader {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(StakeBluePrimary)
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.col_loss),
                            color = StakeTextWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(0.14f)
                        )
                        Text(
                            text = stringResource(R.string.col_bet_amt),
                            color = StakeTextWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.28f)
                        )
                        Text(
                            text = "Cumulative",
                            color = StakeTextWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.30f)
                        )
                        Text(
                            text = "Left",
                            color = StakeTextWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.28f)
                        )
                    }
                }

                itemsIndexed(
                    items = uiState.lossRows,
                    key = { _, row -> row.lossNumber }
                ) { index, row ->
                    LossStepSpreadsheetRow(
                        row = row,
                        isEven = index % 2 == 0,
                        decimals = decimals,
                        expanded = expandedLossNumber == row.lossNumber,
                        onClick = {
                            expandedLossNumber = if (expandedLossNumber == row.lossNumber) null else row.lossNumber
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LossStepSpreadsheetRow(
    row: LossStepRow,
    isEven: Boolean,
    decimals: Int,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val rowBg = when {
        row.isBust -> StakeLossRed.copy(alpha = 0.14f)
        isEven -> StakeCardSurface
        else -> StakeBgDark
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .border(0.5.dp, StakeBorder.copy(alpha = 0.45f))
            .clickable(onClick = onClick)
            .testTag("loss_row_${row.lossNumber}")
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${row.lossNumber}",
                style = TabularNumericStyle.copy(
                    color = if (row.isBust) StakeLossRed else StakeTextWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.weight(0.14f)
            )
            Text(
                text = DiceCalculatorEngine.formatAmount(row.betAmount, decimals),
                style = TabularNumericStyle.copy(
                    color = if (row.exceedsMaxBet) StakeWarningAmber else StakeTextWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(0.28f)
            )
            Text(
                text = DiceCalculatorEngine.formatAmount(row.cumulativeLoss, decimals),
                style = TabularNumericStyle.copy(
                    color = if (row.isBust) StakeLossRed else StakeTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(0.30f)
            )
            Text(
                text = if (row.isBust) {
                    "BUST"
                } else {
                    DiceCalculatorEngine.formatAmount(row.remainingBankroll, decimals)
                },
                style = TabularNumericStyle.copy(
                    color = if (row.isBust) StakeLossRed else StakeWinGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(0.28f)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 6.dp)) {
                HorizontalDivider(color = StakeBorder.copy(alpha = 0.4f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Net if Win: ${DiceCalculatorEngine.formatAmount(row.netProfitIfWin, decimals)}",
                        style = TabularNumericStyle.copy(
                            color = if (row.netProfitIfWin >= 0.0) StakeWinGreen else StakeLossRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "Used: ${DiceCalculatorEngine.formatPercent(row.bankrollUsedPercent, 2)}",
                        style = TabularNumericStyle.copy(
                            color = StakeTextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

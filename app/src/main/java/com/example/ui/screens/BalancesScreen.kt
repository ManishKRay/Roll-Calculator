package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.BalanceMode
import com.example.domain.DiceCalculatorEngine
import com.example.ui.DiceCalculatorUiState
import com.example.ui.components.StakeNumericField
import com.example.ui.components.StakeSegmentedControl
import com.example.ui.theme.InterFontFamily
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

@Composable
fun BalancesScreen(
    uiState: DiceCalculatorUiState,
    onBalanceChange: (Int, String) -> Unit,
    onBalanceLabelChange: (Int, String) -> Unit,
    onAddBalance: () -> Unit,
    onRemoveBalance: (Int) -> Unit,
    onBalanceModeChange: (BalanceMode) -> Unit,
    onSelectBalanceSlot: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val decimals = uiState.decimalPrecision
    val prefix = uiState.currencyPrefix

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
            // Combined Overview Card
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
                        Text(
                            text = stringResource(R.string.multi_balance_subtitle),
                            color = StakeTextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Add and compare multiple bankroll balances (1, 2, 3...) side-by-side, or combine them into a single active bankroll.",
                            color = StakeTextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(StakeBgDark)
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Combined Total (${uiState.balances.size} slots)",
                                color = StakeTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = DiceCalculatorEngine.formatAmount(
                                    uiState.combinedBalance,
                                    decimals,
                                    prefix
                                ),
                                style = TabularNumericStyle.copy(
                                    color = StakeWinGreen,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        StakeSegmentedControl(
                            leftLabel = stringResource(R.string.mode_combined),
                            rightLabel = stringResource(R.string.mode_individual),
                            isRightSelected = uiState.balanceMode == BalanceMode.INDIVIDUAL,
                            onSelectLeft = { onBalanceModeChange(BalanceMode.COMBINED) },
                            onSelectRight = { onBalanceModeChange(BalanceMode.INDIVIDUAL) }
                        )
                    }
                }
            }

            // Individual Balance Cards
            itemsIndexed(
                items = uiState.balanceComparisons,
                key = { _, item -> item.slot.id }
            ) { index, item ->
                val slot = item.slot
                val isSelected = uiState.balanceMode == BalanceMode.INDIVIDUAL &&
                    uiState.selectedBalanceId == slot.id

                Surface(
                    color = StakeCardSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.5.dp,
                            if (isSelected) StakeBluePrimary else StakeBorder.copy(alpha = 0.6f),
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) StakeBluePrimary else StakeElevatedSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        color = StakeTextWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                BasicTextField(
                                    value = slot.label,
                                    onValueChange = { onBalanceLabelChange(slot.id, it) },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontFamily = InterFontFamily,
                                        color = StakeTextWhite,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    cursorBrush = SolidColor(StakeBluePrimary),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) StakeBluePrimary.copy(alpha = 0.2f)
                                            else StakeElevatedSurface
                                        )
                                        .clickable { onSelectBalanceSlot(slot.id) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = StakeBluePrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = if (isSelected) "Active" else "Use Solo",
                                            color = if (isSelected) StakeBluePrimary else StakeTextSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                if (uiState.balances.size > 1) {
                                    IconButton(
                                        onClick = { onRemoveBalance(slot.id) },
                                        modifier = Modifier.size(38.dp)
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

                        StakeNumericField(
                            value = slot.amountInput,
                            onValueChange = { onBalanceChange(slot.id, it) },
                            placeholder = "0.00000000",
                            testTag = "balances_screen_input_${slot.id}"
                        )

                        // Per-balance live comparison metrics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ComparisonMetricBox(
                                label = "Base (${DiceCalculatorEngine.formatPercent(uiState.minBetPct)})",
                                value = DiceCalculatorEngine.formatAmount(
                                    item.minBetAmount,
                                    decimals.coerceAtMost(6),
                                    prefix
                                ),
                                valueColor = StakeTextWhite,
                                modifier = Modifier.weight(1f)
                            )
                            ComparisonMetricBox(
                                label = "Max (${DiceCalculatorEngine.formatPercent(uiState.maxBetPct)})",
                                value = DiceCalculatorEngine.formatAmount(
                                    item.maxBetAmount,
                                    decimals.coerceAtMost(6),
                                    prefix
                                ),
                                valueColor = StakeTextWhite,
                                modifier = Modifier.weight(1f)
                            )
                            ComparisonMetricBox(
                                label = "Bust Step",
                                value = if (slot.numericValue <= 0.0) {
                                    "—"
                                } else {
                                    item.bustLossNumber?.let { "#$it" } ?: ">10k"
                                },
                                valueColor = if (item.bustLossNumber != null && slot.numericValue > 0.0) {
                                    StakeLossRed
                                } else {
                                    StakeWinGreen
                                },
                                modifier = Modifier.weight(0.75f)
                            )
                        }
                    }
                }
            }

            // Add Balance Slot Button
            if (uiState.balances.size < 10) {
                item {
                    Button(
                        onClick = onAddBalance,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StakeBluePrimary,
                            contentColor = StakeTextWhite
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("balances_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Add Balance Slot (${uiState.balances.size}/10)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonMetricBox(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(StakeBgDark)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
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
                color = valueColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

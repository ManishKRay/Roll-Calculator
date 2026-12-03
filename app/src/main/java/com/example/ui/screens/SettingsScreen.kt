package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.DiceCalculatorUiState
import com.example.ui.components.StakePresetChip
import com.example.ui.theme.StakeBgDark
import com.example.ui.theme.StakeBluePrimary
import com.example.ui.theme.StakeBorder
import com.example.ui.theme.StakeCardSurface
import com.example.ui.theme.StakeElevatedSurface
import com.example.ui.theme.StakeTextMuted
import com.example.ui.theme.StakeTextSecondary
import com.example.ui.theme.StakeTextWhite

private val PrecisionOptions = listOf(2, 4, 6, 8)
private val PrefixOptions = listOf(
    "" to "None",
    "$" to "$",
    "₿" to "₿",
    "Ξ" to "Ξ",
    "USDT " to "USDT"
)

@Composable
fun SettingsScreen(
    uiState: DiceCalculatorUiState,
    onDecimalPrecisionChange: (Int) -> Unit,
    onCurrencyPrefixChange: (String) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                        Text(
                            text = "Display & Formatting",
                            color = StakeTextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = stringResource(R.string.precision_label),
                            color = StakeTextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PrecisionOptions.forEach { precision ->
                                StakePresetChip(
                                    label = "$precision dec",
                                    selected = uiState.decimalPrecision == precision,
                                    onClick = { onDecimalPrecisionChange(precision) },
                                    testTag = "precision_chip_$precision",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        HorizontalDivider(color = StakeBorder.copy(alpha = 0.5f))

                        Text(
                            text = stringResource(R.string.currency_label),
                            color = StakeTextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PrefixOptions.forEach { (prefixVal, label) ->
                                StakePresetChip(
                                    label = label,
                                    selected = uiState.currencyPrefix == prefixVal,
                                    onClick = { onCurrencyPrefixChange(prefixVal) },
                                    testTag = "prefix_chip_$label",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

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
                            text = "Formula & Strategy Guide",
                            color = StakeTextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        GuideRow(
                            title = "2× Dice Odds (1% House Edge)",
                            body = "Win Chance = 99 ÷ Multiplier. At 2.0000×, Win Chance is 49.5000% (Roll Over 50.50)."
                        )
                        HorizontalDivider(color = StakeBorder.copy(alpha = 0.4f))
                        GuideRow(
                            title = "Bankroll Bet Sizing",
                            body = "Max Bet = Bankroll × Max Bet % (default 0.5%). Base Bet = Bankroll × Min Bet % (default 0.15%)."
                        )
                        HorizontalDivider(color = StakeBorder.copy(alpha = 0.4f))
                        GuideRow(
                            title = "Increase on Loss & Bust Point",
                            body = "Each consecutive loss scales bet by (1 + Increase%). Cumulative Loss sums all bets up to step N; Bust occurs the first step where Cumulative Loss exceeds Bankroll."
                        )
                        HorizontalDivider(color = StakeBorder.copy(alpha = 0.4f))
                        GuideRow(
                            title = "Automatic Input Retention",
                            body = "All balance slots, percentages, multiplier, increase %, and display preferences are saved locally on-device automatically."
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = onResetDefaults,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StakeElevatedSurface,
                        contentColor = StakeTextWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, StakeBluePrimary, RoundedCornerShape(10.dp))
                        .testTag("settings_reset_defaults_button")
                ) {
                    Text(
                        text = stringResource(R.string.reset_defaults) + " (2×, 0.5%, 0.15%)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideRow(
    title: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            color = StakeTextWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = body,
            color = StakeTextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 17.sp
        )
    }
}

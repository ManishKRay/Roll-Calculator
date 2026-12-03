package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.BalanceMode
import com.example.domain.DiceCalculatorEngine
import com.example.domain.RollDirection
import com.example.ui.theme.StakeActivePill
import com.example.ui.theme.StakeBgDark
import com.example.ui.theme.StakeBgDeep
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
import kotlin.math.roundToInt

enum class AppDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    CALCULATOR(
        labelRes = R.string.nav_calculator,
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        tag = "nav_calculator"
    ),
    LOSS_TABLE(
        labelRes = R.string.nav_loss_table,
        selectedIcon = Icons.Filled.TableChart,
        unselectedIcon = Icons.Outlined.TableChart,
        tag = "nav_loss_table"
    ),
    BALANCES(
        labelRes = R.string.nav_balances,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        tag = "nav_balances"
    ),
    SETTINGS(
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        tag = "nav_settings"
    )
}

@Composable
fun StakeTopHeaderBar(
    activeBankroll: Double,
    balanceMode: BalanceMode,
    decimals: Int,
    prefix: String,
    onWalletClick: () -> Unit,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = StakeCardSurface,
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(StakeBluePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "2×",
                        color = StakeTextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
                    color = StakeTextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            // Center Balance Pill (Stake header style)
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(StakeBgDark)
                    .border(1.dp, StakeBorder, RoundedCornerShape(24.dp))
                    .clickable(onClick = onWalletClick)
                    .testTag("top_balance_pill")
                    .padding(start = 6.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(StakeElevatedSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (balanceMode == BalanceMode.COMBINED) "Σ" else "1",
                        color = StakeTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = DiceCalculatorEngine.formatAmount(activeBankroll, decimals, prefix),
                    style = TabularNumericStyle.copy(
                        color = StakeTextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(StakeBluePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = stringResource(R.string.nav_balances),
                        tint = StakeTextWhite,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Right Reset button
            IconButton(
                onClick = onResetClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("reset_defaults_icon_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.RestartAlt,
                    contentDescription = stringResource(R.string.reset_defaults),
                    tint = StakeTextSecondary
                )
            }
        }
    }
}

@Composable
fun StakeDiceRangeSlider(
    rollTarget: Double,
    rollDirection: RollDirection,
    onTargetChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = rollTarget.toFloat().coerceIn(2f, 98f)
    val fraction = (clamped / 100f).coerceIn(0.02f, 0.98f)

    Column(modifier = modifier.fillMaxWidth()) {
        // Tick marks: 0, 25, 50, 75, 100
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("0", "25", "50", "75", "100").forEach { tick ->
                Text(
                    text = tick,
                    color = StakeTextWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(StakeElevatedSurface)
                .border(1.5.dp, StakeBorder, RoundedCornerShape(24.dp))
                .padding(horizontal = 14.dp)
                .testTag("dice_range_slider"),
            contentAlignment = Alignment.CenterStart
        ) {
            val density = LocalDensity.current
            val trackWidthPx = with(density) { maxWidth.toPx() }
            val thumbSize = 36.dp
            val thumbWidthPx = with(density) { thumbSize.toPx() }
            val usablePx = (trackWidthPx - thumbWidthPx).coerceAtLeast(1f)
            val thumbOffsetPx = (fraction * usablePx).roundToInt()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .pointerInput(rollDirection) {
                        detectTapGestures { offset ->
                            val newFraction = ((offset.x - thumbWidthPx / 2f) / usablePx)
                                .coerceIn(0.02f, 0.98f)
                            onTargetChanged(newFraction * 100f)
                        }
                    }
                    .pointerInput(rollDirection) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val newFraction = ((change.position.x - thumbWidthPx / 2f) / usablePx)
                                .coerceIn(0.02f, 0.98f)
                            onTargetChanged(newFraction * 100f)
                        }
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                // Inner dark pill well
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(StakeBgDark)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    ) {
                        val splitX = size.width * fraction
                        val leftColor = if (rollDirection == RollDirection.OVER) StakeLossRed else StakeWinGreen
                        val rightColor = if (rollDirection == RollDirection.OVER) StakeWinGreen else StakeLossRed
                        val radius = CornerRadius(size.height / 2f, size.height / 2f)

                        drawRoundRect(
                            color = leftColor,
                            topLeft = Offset.Zero,
                            size = Size(splitX.coerceAtLeast(0f), size.height),
                            cornerRadius = radius
                        )
                        drawRoundRect(
                            color = rightColor,
                            topLeft = Offset(splitX, 0f),
                            size = Size((size.width - splitX).coerceAtLeast(0f), size.height),
                            cornerRadius = radius
                        )
                    }
                }

                // Blue Stake thumb with ||| lines
                Box(
                    modifier = Modifier
                        .offset { IntOffset(thumbOffsetPx, 0) }
                        .size(width = thumbSize, height = 36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(StakeBluePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(StakeTextWhite.copy(alpha = 0.85f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StakeNumericField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "0.00000000",
    readOnly: Boolean = false,
    showClearButton: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null,
    testTag: String = "",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(StakeBgDark)
            .border(1.5.dp, StakeBorder, RoundedCornerShape(8.dp))
            .padding(start = 12.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = TabularNumericStyle.copy(
                        color = StakeTextMuted,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                readOnly = readOnly,
                singleLine = true,
                textStyle = TabularNumericStyle.copy(
                    color = StakeTextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                cursorBrush = SolidColor(StakeBluePrimary),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            )
        }

        if (showClearButton && !readOnly && value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable { onValueChange("") }
                    .testTag("${testTag}_clear"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(StakeActivePill),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.clear_input),
                        tint = StakeTextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        if (trailingContent != null) {
            trailingContent()
        }
    }
}

@Composable
fun StakePresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String = "",
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) StakeBluePrimary else StakeElevatedSurface,
        label = "chipBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) StakeBluePrimary else StakeBorder,
        label = "chipBorder"
    )

    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) StakeTextWhite else StakeTextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun StakeSegmentedControl(
    leftLabel: String,
    rightLabel: String,
    isRightSelected: Boolean,
    onSelectLeft: () -> Unit,
    onSelectRight: () -> Unit,
    leftTag: String = "segment_left",
    rightTag: String = "segment_right",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(StakeBgDark)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(if (!isRightSelected) StakeActivePill else Color.Transparent)
                .clickable(onClick = onSelectLeft)
                .testTag(leftTag),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = leftLabel,
                color = if (!isRightSelected) StakeTextWhite else StakeTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(if (isRightSelected) StakeActivePill else Color.Transparent)
                .clickable(onClick = onSelectRight)
                .testTag(rightTag),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = rightLabel,
                color = if (isRightSelected) StakeTextWhite else StakeTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun StakeFloatingBottomNav(
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(StakeBgDeep.copy(alpha = 0.92f))
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = StakeCardSurface,
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, StakeBorder, RoundedCornerShape(28.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppDestination.entries.forEach { dest ->
                    val selected = dest == currentDestination
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) StakeActivePill else Color.Transparent,
                        label = "navPill"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(pillColor)
                            .clickable { onNavigate(dest) }
                            .minimumInteractiveComponentSize()
                            .testTag(dest.tag)
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = stringResource(dest.labelRes),
                            tint = if (selected) StakeTextWhite else StakeTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(dest.labelRes),
                            color = if (selected) StakeTextWhite else StakeTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(
    isBust: Boolean,
    exceedsMaxBet: Boolean
) {
    val (label, bgColor, textColor) = when {
        isBust -> Triple("BUST", StakeLossRed.copy(alpha = 0.2f), StakeLossRed)
        exceedsMaxBet -> Triple(">MAX", StakeWarningAmber.copy(alpha = 0.2f), StakeWarningAmber)
        else -> Triple("SAFE", StakeWinGreen.copy(alpha = 0.16f), StakeWinGreen)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FieldSectionLabel(
    text: String,
    rightText: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            color = StakeTextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (rightText != null) {
            Text(
                text = rightText,
                style = TabularNumericStyle.copy(
                    color = StakeTextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

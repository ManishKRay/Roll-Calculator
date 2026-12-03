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
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
    MULTIPLE(
        labelRes = R.string.nav_multiple,
        selectedIcon = Icons.Filled.GridOn,
        unselectedIcon = Icons.Outlined.GridOn,
        tag = "nav_multiple"
    )
}

@Composable
fun StakeTopHeaderBar(
    activeBankroll: Double,
    decimals: Int,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(StakeBluePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "2×",
                        color = StakeTextWhite,
                        fontSize = 12.sp,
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

            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(StakeBgDark)
                    .border(1.dp, StakeBorder, RoundedCornerShape(24.dp))
                    .testTag("top_balance_pill")
                    .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = DiceCalculatorEngine.formatAmount(activeBankroll, decimals),
                    style = TabularNumericStyle.copy(
                        color = StakeTextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(StakeBluePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = StakeTextWhite,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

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

        Spacer(modifier = Modifier.height(6.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(StakeElevatedSurface)
                .border(1.5.dp, StakeBorder, RoundedCornerShape(22.dp))
                .padding(horizontal = 12.dp)
                .testTag("dice_range_slider"),
            contentAlignment = Alignment.CenterStart
        ) {
            val density = LocalDensity.current
            val trackWidthPx = with(density) { maxWidth.toPx() }
            val thumbSize = 34.dp
            val thumbWidthPx = with(density) { thumbSize.toPx() }
            val usablePx = (trackWidthPx - thumbWidthPx).coerceAtLeast(1f)
            val thumbOffsetPx = (fraction * usablePx).roundToInt()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(StakeBgDark)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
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

                Box(
                    modifier = Modifier
                        .offset { IntOffset(thumbOffsetPx, 0) }
                        .size(width = thumbSize, height = 34.dp)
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
                                    .height(13.dp)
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
            .height(46.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(StakeBgDark)
            .border(1.5.dp, StakeBorder, RoundedCornerShape(8.dp))
            .padding(start = 10.dp, end = 6.dp),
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
                        fontSize = 14.sp,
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
                    fontSize = 14.sp,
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
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable { onValueChange("") }
                    .testTag("${testTag}_clear"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(StakeActivePill),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.clear_input),
                        tint = StakeTextSecondary,
                        modifier = Modifier.size(11.dp)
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
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .height(26.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(bgColor)
                .border(1.dp, borderColor, RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (selected) StakeTextWhite else StakeTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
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
            .background(StakeBgDeep.copy(alpha = 0.94f))
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = StakeCardSurface,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, StakeBorder, RoundedCornerShape(24.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppDestination.entries.forEach { dest ->
                    val selected = dest == currentDestination
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) StakeActivePill else Color.Transparent,
                        label = "navPill"
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(pillColor)
                            .clickable { onNavigate(dest) }
                            .minimumInteractiveComponentSize()
                            .testTag(dest.tag)
                            .padding(vertical = 6.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = stringResource(dest.labelRes),
                            tint = if (selected) StakeTextWhite else StakeTextSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(dest.labelRes),
                            color = if (selected) StakeTextWhite else StakeTextSecondary,
                            fontSize = 12.sp,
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

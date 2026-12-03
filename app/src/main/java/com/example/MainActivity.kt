package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DiceCalculatorViewModel
import com.example.ui.components.AppDestination
import com.example.ui.components.StakeFloatingBottomNav
import com.example.ui.components.StakeTopHeaderBar
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.LossTableScreen
import com.example.ui.screens.MultipleTableScreen
import com.example.ui.theme.RollCalcTheme
import com.example.ui.theme.StakeBgDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            RollCalcTheme {
                RollCalcApp()
            }
        }
    }
}

@Composable
fun RollCalcApp(
    viewModel: DiceCalculatorViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentDestination = AppDestination.entries.firstOrNull {
        it.name == uiState.activeTab
    } ?: AppDestination.CALCULATOR

    BackHandler(enabled = currentDestination != AppDestination.CALCULATOR) {
        viewModel.setActiveTab(AppDestination.CALCULATOR.name)
    }

    Scaffold(
        containerColor = StakeBgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            val headerBalance = if (currentDestination == AppDestination.MULTIPLE && uiState.selectedMultiSlot in 1..3) {
                uiState.multiTableBalances.firstOrNull { it.id == uiState.selectedMultiSlot }?.numericValue
                    ?: uiState.activeBankroll
            } else {
                uiState.activeBankroll
            }
            StakeTopHeaderBar(
                activeBankroll = headerBalance,
                decimals = uiState.decimalPrecision,
                onResetClick = viewModel::resetParametersToDefaults
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = currentDestination,
                label = "screenCrossfade"
            ) { destination ->
                when (destination) {
                    AppDestination.CALCULATOR -> CalculatorScreen(
                        uiState = uiState,
                        onBankrollChange = viewModel::updateBankrollInput,
                        onMaxBetPctChange = viewModel::updateMaxBetPctInput,
                        onSelectMaxBetPreset = viewModel::selectMaxBetPreset,
                        onMinBetPctChange = viewModel::updateMinBetPctInput,
                        onSelectMinBetPreset = viewModel::selectMinBetPreset,
                        onMultiplierChange = viewModel::updateMultiplierInput,
                        onRollTargetChange = viewModel::updateRollTargetInput,
                        onWinChanceChange = viewModel::updateWinChanceInput,
                        onSliderTargetChange = viewModel::updateSliderTarget,
                        onToggleRollDirection = viewModel::toggleRollDirection,
                        onIncreaseOnLossChange = viewModel::updateIncreaseOnLossInput,
                        onSelectIncreasePreset = viewModel::selectIncreaseOnLossPreset
                    )

                    AppDestination.LOSS_TABLE -> LossTableScreen(
                        uiState = uiState,
                        onFilterModeChange = viewModel::setTableFilterMode,
                        onDecimalPrecisionChange = viewModel::setDecimalPrecision
                    )

                    AppDestination.MULTIPLE -> MultipleTableScreen(
                        uiState = uiState,
                        onMultiBalanceChange = viewModel::updateMultiTableBalance,
                        onSelectSlotTab = viewModel::selectMultiSlot,
                        onFilterModeChange = viewModel::setTableFilterMode,
                        onDecimalPrecisionChange = viewModel::setDecimalPrecision
                    )
                }
            }

            StakeFloatingBottomNav(
                currentDestination = currentDestination,
                onNavigate = { viewModel.setActiveTab(it.name) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DiceCalculatorViewModel
import com.example.ui.components.AppDestination
import com.example.ui.components.StakeFloatingBottomNav
import com.example.ui.components.StakeTopHeaderBar
import com.example.ui.screens.BalancesScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.LossTableScreen
import com.example.ui.screens.SettingsScreen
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
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.CALCULATOR) }

    BackHandler(enabled = currentDestination != AppDestination.CALCULATOR) {
        currentDestination = AppDestination.CALCULATOR
    }

    Scaffold(
        containerColor = StakeBgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            StakeTopHeaderBar(
                activeBankroll = uiState.activeBankroll,
                balanceMode = uiState.balanceMode,
                decimals = uiState.decimalPrecision,
                prefix = uiState.currencyPrefix,
                onWalletClick = { currentDestination = AppDestination.BALANCES },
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
                        onBalanceChange = viewModel::updateBalanceAmount,
                        onAddBalance = viewModel::addBalanceSlot,
                        onRemoveBalance = viewModel::removeBalanceSlot,
                        onBalanceModeChange = viewModel::setBalanceMode,
                        onSelectBalanceSlot = viewModel::selectBalanceSlot,
                        onMaxBetPctChange = viewModel::updateMaxBetPctInput,
                        onSelectMaxBetPreset = viewModel::selectMaxBetPreset,
                        onMinBetPctChange = viewModel::updateMinBetPctInput,
                        onSelectMinBetPreset = viewModel::selectMinBetPreset,
                        onHalveMinBet = viewModel::halveMinBetPct,
                        onDoubleMinBet = viewModel::doubleMinBetPct,
                        onMultiplierChange = viewModel::updateMultiplierInput,
                        onRollTargetChange = viewModel::updateRollTargetInput,
                        onWinChanceChange = viewModel::updateWinChanceInput,
                        onSliderTargetChange = viewModel::updateSliderTarget,
                        onToggleRollDirection = viewModel::toggleRollDirection,
                        onAdvanceModeChange = viewModel::setAdvanceMode,
                        onIncreaseOnLossChange = viewModel::updateIncreaseOnLossInput,
                        onSelectIncreasePreset = viewModel::selectIncreaseOnLossPreset,
                        onOpenFullTable = { currentDestination = AppDestination.LOSS_TABLE }
                    )

                    AppDestination.LOSS_TABLE -> LossTableScreen(
                        uiState = uiState,
                        onFilterModeChange = viewModel::setTableFilterMode
                    )

                    AppDestination.BALANCES -> BalancesScreen(
                        uiState = uiState,
                        onBalanceChange = viewModel::updateBalanceAmount,
                        onBalanceLabelChange = viewModel::updateBalanceLabel,
                        onAddBalance = viewModel::addBalanceSlot,
                        onRemoveBalance = viewModel::removeBalanceSlot,
                        onBalanceModeChange = viewModel::setBalanceMode,
                        onSelectBalanceSlot = viewModel::selectBalanceSlot
                    )

                    AppDestination.SETTINGS -> SettingsScreen(
                        uiState = uiState,
                        onDecimalPrecisionChange = viewModel::setDecimalPrecision,
                        onCurrencyPrefixChange = viewModel::setCurrencyPrefix,
                        onResetDefaults = viewModel::resetParametersToDefaults
                    )
                }
            }

            StakeFloatingBottomNav(
                currentDestination = currentDestination,
                onNavigate = { currentDestination = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

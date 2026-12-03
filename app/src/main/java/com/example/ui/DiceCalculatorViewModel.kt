package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculatorPreferencesRepository
import com.example.data.PersistedCalculatorState
import com.example.domain.BalanceComparisonItem
import com.example.domain.BalanceSlot
import com.example.domain.BustSummary
import com.example.domain.DiceCalculatorEngine
import com.example.domain.LossStepRow
import com.example.domain.MultiBalanceLossRow
import com.example.domain.RollDirection
import com.example.domain.TableFilterMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale

data class DiceCalculatorUiState(
    val isLoaded: Boolean = false,
    val bankrollInput: String = "",
    val multiTableBalances: List<BalanceSlot> = PersistedCalculatorState.defaultMultiTableBalances(),
    val isMultiTableMode: Boolean = false,
    val maxBetPctInput: String = "0.5",
    val minBetPctInput: String = "0.15",
    val multiplierInput: String = "2.0000",
    val rollTargetInput: String = "50.50",
    val winChanceInput: String = "49.5000",
    val rollDirection: RollDirection = RollDirection.OVER,
    val increaseOnLossPctInput: String = "0",
    val tableFilterMode: TableFilterMode = TableFilterMode.MILESTONES,
    val decimalPrecision: Int = 8,
    val activeTab: String = "CALCULATOR",
    val selectedMultiSlot: Int = 1,
    // Derived values
    val activeBankroll: Double = 0.0,
    val maxBetPct: Double = 0.5,
    val minBetPct: Double = 0.15,
    val maxBetAmount: Double = 0.0,
    val minBetAmount: Double = 0.0,
    val multiplier: Double = 2.0,
    val winChance: Double = 49.5,
    val rollTarget: Double = 50.5,
    val profitOnWin: Double = 0.0,
    val increaseOnLossPct: Double = 0.0,
    val breakEvenIncreasePct: Double = 100.0,
    val lossRows: List<LossStepRow> = emptyList(),
    val multiTableRows: List<MultiBalanceLossRow> = emptyList(),
    val bustSummary: BustSummary = DiceCalculatorEngine.calculateBustSummary(0.0, 0.15, 0.5, 49.5, 0.0),
    val balanceComparisons: List<BalanceComparisonItem> = emptyList()
)

class DiceCalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CalculatorPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(DiceCalculatorUiState())
    val uiState: StateFlow<DiceCalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = repository.stateFlow.first()
            val multiplier = saved.multiplierInput.toDoubleOrNull()?.coerceAtLeast(1.0102) ?: 2.0
            val winChance = DiceCalculatorEngine.winChanceFromMultiplier(multiplier)
            val rollTarget = DiceCalculatorEngine.rollTargetFromWinChance(winChance, saved.rollDirection)
            val initial = _uiState.value.copy(
                isLoaded = true,
                bankrollInput = saved.bankrollInput,
                multiTableBalances = saved.multiTableBalances,
                isMultiTableMode = saved.isMultiTableMode,
                maxBetPctInput = saved.maxBetPctInput,
                minBetPctInput = saved.minBetPctInput,
                multiplierInput = saved.multiplierInput,
                winChanceInput = formatFixed(winChance, 4),
                rollTargetInput = formatFixed(rollTarget, 2),
                rollDirection = saved.rollDirection,
                increaseOnLossPctInput = saved.increaseOnLossPctInput,
                tableFilterMode = saved.tableFilterMode,
                decimalPrecision = saved.decimalPrecision,
                activeTab = saved.activeTab,
                selectedMultiSlot = saved.selectedMultiSlot
            )
            _uiState.value = recalculate(initial)
        }
    }

    fun updateBankrollInput(rawInput: String) {
        val sanitized = sanitizeDecimalInput(rawInput, maxDecimals = 8)
        commitState { it.copy(bankrollInput = sanitized) }
    }

    fun updateMultiTableBalance(slotId: Int, rawInput: String) {
        val sanitized = sanitizeDecimalInput(rawInput, maxDecimals = 8)
        val updated = _uiState.value.multiTableBalances.map { slot ->
            if (slot.id == slotId) slot.copy(amountInput = sanitized) else slot
        }
        commitState { it.copy(multiTableBalances = updated) }
    }

    fun setMultiTableMode(enabled: Boolean) {
        commitState { it.copy(isMultiTableMode = enabled) }
    }

    fun updateMaxBetPctInput(rawInput: String) {
        val sanitized = sanitizeDecimalInput(rawInput, maxDecimals = 4)
        commitState { it.copy(maxBetPctInput = sanitized) }
    }

    fun selectMaxBetPreset(pct: Double) {
        commitState { it.copy(maxBetPctInput = formatPresetPct(pct)) }
    }

    fun updateMinBetPctInput(rawInput: String) {
        val sanitized = sanitizeDecimalInput(rawInput, maxDecimals = 4)
        commitState { it.copy(minBetPctInput = sanitized) }
    }

    fun selectMinBetPreset(pct: Double) {
        commitState { it.copy(minBetPctInput = formatPresetPct(pct)) }
    }

    fun updateMultiplierInput(rawInput: String) {
        val sanitized = sanitizeDecimalInput(rawInput, maxDecimals = 4)
        val parsed = sanitized.toDoubleOrNull()
        if (parsed != null && parsed > 1.01) {
            val wc = DiceCalculatorEngine.winChanceFromMultiplier(parsed)
            val rt = DiceCalculatorEngine.rollTargetFromWinChance(wc, _uiState.value.rollDirection)
            commitState {
                it.copy(
                    multiplierInput = sanitized,
                    winChanceInput = formatFixed(wc, 4),
                    rollTargetInput = formatFixed(rt, 2)
                )
            }
        } else {
            commitState { it.copy(multiplierInput = sanitized) }
        }
    }

    fun updateWinChanceInput(rawInput: String) {
        val sanitized = sanitizeDecimalInput(rawInput, maxDecimals = 4)
        val parsed = sanitized.toDoubleOrNull()
        if (parsed != null && parsed >= 0.01 && parsed <= 98.0) {
            val mult = DiceCalculatorEngine.multiplierFromWinChance(parsed)
            val rt = DiceCalculatorEngine.rollTargetFromWinChance(parsed, _uiState.value.rollDirection)
            commitState {
                it.copy(
                    winChanceInput = sanitized,
                    multiplierInput = formatFixed(mult, 4),
                    rollTargetInput = formatFixed(rt, 2)
                )
            }
        } else {
            commitState { it.copy(winChanceInput = sanitized) }
        }
    }

    fun updateRollTargetInput(rawInput: String) {
        val sanitized = sanitizeDecimalInput(rawInput, maxDecimals = 2)
        val parsed = sanitized.toDoubleOrNull()
        if (parsed != null && parsed in 0.01..99.99) {
            val wc = DiceCalculatorEngine.winChanceFromRollTarget(parsed, _uiState.value.rollDirection)
            val mult = DiceCalculatorEngine.multiplierFromWinChance(wc)
            commitState {
                it.copy(
                    rollTargetInput = sanitized,
                    winChanceInput = formatFixed(wc, 4),
                    multiplierInput = formatFixed(mult, 4)
                )
            }
        } else {
            commitState { it.copy(rollTargetInput = sanitized) }
        }
    }

    fun updateSliderTarget(sliderValue: Float) {
        val clampedTarget = sliderValue.toDouble().coerceIn(2.0, 98.0)
        val wc = DiceCalculatorEngine.winChanceFromRollTarget(clampedTarget, _uiState.value.rollDirection)
        val mult = DiceCalculatorEngine.multiplierFromWinChance(wc)
        commitState {
            it.copy(
                rollTargetInput = formatFixed(clampedTarget, 2),
                winChanceInput = formatFixed(wc, 4),
                multiplierInput = formatFixed(mult, 4)
            )
        }
    }

    fun toggleRollDirection() {
        val nextDirection = when (_uiState.value.rollDirection) {
            RollDirection.OVER -> RollDirection.UNDER
            RollDirection.UNDER -> RollDirection.OVER
        }
        val wc = _uiState.value.winChance
        val rt = DiceCalculatorEngine.rollTargetFromWinChance(wc, nextDirection)
        commitState {
            it.copy(
                rollDirection = nextDirection,
                rollTargetInput = formatFixed(rt, 2)
            )
        }
    }

    fun updateIncreaseOnLossInput(rawInput: String) {
        val sanitized = sanitizeDecimalInput(rawInput, maxDecimals = 4)
        commitState { it.copy(increaseOnLossPctInput = sanitized) }
    }

    fun selectIncreaseOnLossPreset(pct: Double) {
        commitState { it.copy(increaseOnLossPctInput = formatPresetPct(pct)) }
    }

    fun setTableFilterMode(mode: TableFilterMode) {
        commitState { it.copy(tableFilterMode = mode) }
    }

    fun setDecimalPrecision(precision: Int) {
        commitState { it.copy(decimalPrecision = precision.coerceIn(2, 8)) }
    }

    fun setActiveTab(tabName: String) {
        commitState { it.copy(activeTab = tabName) }
    }

    fun selectMultiSlot(slotId: Int) {
        commitState { it.copy(selectedMultiSlot = slotId.coerceIn(0, 3)) }
    }

    fun resetParametersToDefaults() {
        val defaultWc = 49.5
        val defaultRt = DiceCalculatorEngine.rollTargetFromWinChance(defaultWc, RollDirection.OVER)
        commitState {
            it.copy(
                maxBetPctInput = "0.5",
                minBetPctInput = "0.15",
                multiplierInput = "2.0000",
                winChanceInput = formatFixed(defaultWc, 4),
                rollTargetInput = formatFixed(defaultRt, 2),
                rollDirection = RollDirection.OVER,
                increaseOnLossPctInput = "0"
            )
        }
    }

    private fun commitState(transform: (DiceCalculatorUiState) -> DiceCalculatorUiState) {
        val next = recalculate(transform(_uiState.value))
        _uiState.value = next
        viewModelScope.launch {
            repository.saveState(
                PersistedCalculatorState(
                    bankrollInput = next.bankrollInput,
                    multiTableBalances = next.multiTableBalances,
                    isMultiTableMode = next.isMultiTableMode,
                    maxBetPctInput = next.maxBetPctInput,
                    minBetPctInput = next.minBetPctInput,
                    multiplierInput = next.multiplierInput,
                    rollDirection = next.rollDirection,
                    increaseOnLossPctInput = next.increaseOnLossPctInput,
                    tableFilterMode = next.tableFilterMode,
                    decimalPrecision = next.decimalPrecision,
                    activeTab = next.activeTab,
                    selectedMultiSlot = next.selectedMultiSlot
                )
            )
        }
    }

    private fun recalculate(state: DiceCalculatorUiState): DiceCalculatorUiState {
        val activeBankroll = state.bankrollInput.toDoubleOrNull()
            ?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0

        val maxBetPct = (state.maxBetPctInput.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
        val minBetPct = (state.minBetPctInput.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
        val maxBetAmt = activeBankroll * (maxBetPct / 100.0)
        val minBetAmt = activeBankroll * (minBetPct / 100.0)

        val multiplier = (state.multiplierInput.toDoubleOrNull() ?: 2.0).coerceAtLeast(1.0102)
        val winChance = DiceCalculatorEngine.winChanceFromMultiplier(multiplier)
        val rollTarget = DiceCalculatorEngine.rollTargetFromWinChance(winChance, state.rollDirection)
        val profitOnWin = minBetAmt * (multiplier - 1.0)
        val increasePct = (state.increaseOnLossPctInput.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
        val breakEvenPct = DiceCalculatorEngine.breakEvenIncreasePercent(multiplier)

        val rows = DiceCalculatorEngine.generateLossRows(
            bankroll = activeBankroll,
            minBetPct = minBetPct,
            maxBetPct = maxBetPct,
            multiplier = multiplier,
            increaseOnLossPct = increasePct,
            filterMode = state.tableFilterMode
        )

        val bust = DiceCalculatorEngine.calculateBustSummary(
            bankroll = activeBankroll,
            minBetPct = minBetPct,
            maxBetPct = maxBetPct,
            winChance = winChance,
            increaseOnLossPct = increasePct
        )

        val multiFilter = if (state.tableFilterMode == TableFilterMode.ALL_STEPS) {
            TableFilterMode.ALL_STEPS
        } else {
            TableFilterMode.MILESTONES
        }
        val perSlotRows = state.multiTableBalances.map { slot ->
            DiceCalculatorEngine.generateLossRows(
                bankroll = slot.numericValue,
                minBetPct = minBetPct,
                maxBetPct = maxBetPct,
                multiplier = multiplier,
                increaseOnLossPct = increasePct,
                filterMode = multiFilter
            )
        }
        val rowCount = perSlotRows.firstOrNull()?.size ?: 0
        val multiTableRows = (0 until rowCount).map { idx ->
            MultiBalanceLossRow(
                lossNumber = perSlotRows[0][idx].lossNumber,
                slots = perSlotRows.map { it[idx] }
            )
        }

        val comparisons = state.multiTableBalances.map { slot ->
            val slotBalance = slot.numericValue
            val slotBust = DiceCalculatorEngine.calculateBustSummary(
                bankroll = slotBalance,
                minBetPct = minBetPct,
                maxBetPct = maxBetPct,
                winChance = winChance,
                increaseOnLossPct = increasePct
            )
            BalanceComparisonItem(
                slot = slot,
                maxBetAmount = slotBalance * (maxBetPct / 100.0),
                minBetAmount = slotBalance * (minBetPct / 100.0),
                bustLossNumber = slotBust.bustLossNumber,
                maxSafeLosses = slotBust.maxSafeLosses
            )
        }

        return state.copy(
            activeBankroll = activeBankroll,
            maxBetPct = maxBetPct,
            minBetPct = minBetPct,
            maxBetAmount = maxBetAmt,
            minBetAmount = minBetAmt,
            multiplier = multiplier,
            winChance = winChance,
            rollTarget = rollTarget,
            profitOnWin = profitOnWin,
            increaseOnLossPct = increasePct,
            breakEvenIncreasePct = breakEvenPct,
            lossRows = rows,
            multiTableRows = multiTableRows,
            bustSummary = bust,
            balanceComparisons = comparisons
        )
    }

    private fun sanitizeDecimalInput(input: String, maxDecimals: Int): String {
        val filtered = input.filter { it.isDigit() || it == '.' }
        val dotIndex = filtered.indexOf('.')
        return if (dotIndex == -1) {
            filtered.take(12)
        } else {
            val intPart = filtered.substring(0, dotIndex).take(12)
            val decPart = filtered.substring(dotIndex + 1).replace(".", "").take(maxDecimals)
            "$intPart.$decPart"
        }
    }

    private fun formatFixed(value: Double, decimals: Int): String {
        return String.format(Locale.US, "%.${decimals}f", value)
    }

    private fun formatPresetPct(value: Double): String {
        return String.format(Locale.US, "%.4f", value)
            .trimEnd('0')
            .trimEnd('.')
    }
}

package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.BalanceSlot
import com.example.domain.RollDirection
import com.example.domain.TableFilterMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.calculatorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "rollcalc_preferences"
)

data class PersistedCalculatorState(
    val bankrollInput: String = "",
    val multiTableBalances: List<BalanceSlot> = defaultMultiTableBalances(),
    val isMultiTableMode: Boolean = false,
    val maxBetPctInput: String = "0.5",
    val minBetPctInput: String = "0.15",
    val multiplierInput: String = "2.0000",
    val rollDirection: RollDirection = RollDirection.OVER,
    val increaseOnLossPctInput: String = "0",
    val tableFilterMode: TableFilterMode = TableFilterMode.MILESTONES,
    val decimalPrecision: Int = 8,
    val activeTab: String = "CALCULATOR",
    val selectedMultiSlot: Int = 1
) {
    companion object {
        fun defaultMultiTableBalances(): List<BalanceSlot> = listOf(
            BalanceSlot(id = 1, label = "Bal 1", amountInput = ""),
            BalanceSlot(id = 2, label = "Bal 2", amountInput = ""),
            BalanceSlot(id = 3, label = "Bal 3", amountInput = "")
        )
    }
}

class CalculatorPreferencesRepository(private val context: Context) {

    private object Keys {
        val BANKROLL_INPUT = stringPreferencesKey("bankroll_input")
        val MULTI_BALANCES_JSON = stringPreferencesKey("balances_json")
        val IS_MULTI_TABLE_MODE = booleanPreferencesKey("is_multi_table_mode")
        val MAX_BET_PCT = stringPreferencesKey("max_bet_pct")
        val MIN_BET_PCT = stringPreferencesKey("min_bet_pct")
        val MULTIPLIER = stringPreferencesKey("multiplier")
        val ROLL_DIRECTION = stringPreferencesKey("roll_direction")
        val INCREASE_ON_LOSS_PCT = stringPreferencesKey("increase_on_loss_pct")
        val TABLE_FILTER_MODE = stringPreferencesKey("table_filter_mode")
        val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
        val ACTIVE_TAB = stringPreferencesKey("active_tab")
        val SELECTED_MULTI_SLOT = intPreferencesKey("selected_multi_slot")
    }

    val stateFlow: Flow<PersistedCalculatorState> = context.calculatorDataStore.data.map { prefs ->
        val multiBalances = parseBalances(prefs[Keys.MULTI_BALANCES_JSON])
        val direction = prefs[Keys.ROLL_DIRECTION]?.let {
            runCatching { RollDirection.valueOf(it) }.getOrNull()
        } ?: RollDirection.OVER
        val filter = prefs[Keys.TABLE_FILTER_MODE]?.let {
            runCatching { TableFilterMode.valueOf(it) }.getOrNull()
        } ?: TableFilterMode.MILESTONES

        PersistedCalculatorState(
            bankrollInput = prefs[Keys.BANKROLL_INPUT] ?: "",
            multiTableBalances = multiBalances,
            isMultiTableMode = prefs[Keys.IS_MULTI_TABLE_MODE] ?: false,
            maxBetPctInput = prefs[Keys.MAX_BET_PCT] ?: "0.5",
            minBetPctInput = prefs[Keys.MIN_BET_PCT] ?: "0.15",
            multiplierInput = prefs[Keys.MULTIPLIER] ?: "2.0000",
            rollDirection = direction,
            increaseOnLossPctInput = prefs[Keys.INCREASE_ON_LOSS_PCT] ?: "0",
            tableFilterMode = filter,
            decimalPrecision = (prefs[Keys.DECIMAL_PRECISION] ?: 8).coerceIn(2, 8),
            activeTab = prefs[Keys.ACTIVE_TAB] ?: "CALCULATOR",
            selectedMultiSlot = (prefs[Keys.SELECTED_MULTI_SLOT] ?: 1).coerceIn(0, 3)
        )
    }

    suspend fun saveState(state: PersistedCalculatorState) {
        context.calculatorDataStore.edit { prefs ->
            prefs[Keys.BANKROLL_INPUT] = state.bankrollInput
            prefs[Keys.MULTI_BALANCES_JSON] = encodeBalances(state.multiTableBalances)
            prefs[Keys.IS_MULTI_TABLE_MODE] = state.isMultiTableMode
            prefs[Keys.MAX_BET_PCT] = state.maxBetPctInput
            prefs[Keys.MIN_BET_PCT] = state.minBetPctInput
            prefs[Keys.MULTIPLIER] = state.multiplierInput
            prefs[Keys.ROLL_DIRECTION] = state.rollDirection.name
            prefs[Keys.INCREASE_ON_LOSS_PCT] = state.increaseOnLossPctInput
            prefs[Keys.TABLE_FILTER_MODE] = state.tableFilterMode.name
            prefs[Keys.DECIMAL_PRECISION] = state.decimalPrecision
            prefs[Keys.ACTIVE_TAB] = state.activeTab
            prefs[Keys.SELECTED_MULTI_SLOT] = state.selectedMultiSlot
        }
    }

    private fun parseBalances(rawJson: String?): List<BalanceSlot> {
        if (rawJson.isNullOrBlank()) return PersistedCalculatorState.defaultMultiTableBalances()
        return runCatching {
            val array = JSONArray(rawJson)
            val list = buildList {
                for (i in 0 until minOf(array.length(), 3)) {
                    val obj = array.getJSONObject(i)
                    add(
                        BalanceSlot(
                            id = obj.optInt("id", i + 1),
                            label = "Bal ${i + 1}",
                            amountInput = obj.optString("amount", "")
                        )
                    )
                }
            }
            if (list.size == 3) list else PersistedCalculatorState.defaultMultiTableBalances()
        }.getOrElse { PersistedCalculatorState.defaultMultiTableBalances() }
    }

    private fun encodeBalances(balances: List<BalanceSlot>): String {
        val array = JSONArray()
        balances.forEach { slot ->
            val obj = JSONObject()
            obj.put("id", slot.id)
            obj.put("label", slot.label)
            obj.put("amount", slot.amountInput)
            array.put(obj)
        }
        return array.toString()
    }
}

package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.BalanceMode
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
    val balances: List<BalanceSlot> = defaultBalances(),
    val balanceMode: BalanceMode = BalanceMode.COMBINED,
    val selectedBalanceId: Int = 1,
    val maxBetPctInput: String = "0.5",
    val minBetPctInput: String = "0.15",
    val multiplierInput: String = "2.0000",
    val rollDirection: RollDirection = RollDirection.OVER,
    val increaseOnLossPctInput: String = "0",
    val isAdvanceMode: Boolean = false,
    val tableFilterMode: TableFilterMode = TableFilterMode.MILESTONES,
    val decimalPrecision: Int = 8,
    val currencyPrefix: String = ""
) {
    companion object {
        fun defaultBalances(): List<BalanceSlot> = listOf(
            BalanceSlot(id = 1, label = "Balance 1", amountInput = ""),
            BalanceSlot(id = 2, label = "Balance 2", amountInput = ""),
            BalanceSlot(id = 3, label = "Balance 3", amountInput = "")
        )
    }
}

class CalculatorPreferencesRepository(private val context: Context) {

    private object Keys {
        val BALANCES_JSON = stringPreferencesKey("balances_json")
        val BALANCE_MODE = stringPreferencesKey("balance_mode")
        val SELECTED_BALANCE_ID = intPreferencesKey("selected_balance_id")
        val MAX_BET_PCT = stringPreferencesKey("max_bet_pct")
        val MIN_BET_PCT = stringPreferencesKey("min_bet_pct")
        val MULTIPLIER = stringPreferencesKey("multiplier")
        val ROLL_DIRECTION = stringPreferencesKey("roll_direction")
        val INCREASE_ON_LOSS_PCT = stringPreferencesKey("increase_on_loss_pct")
        val IS_ADVANCE_MODE = booleanPreferencesKey("is_advance_mode")
        val TABLE_FILTER_MODE = stringPreferencesKey("table_filter_mode")
        val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
        val CURRENCY_PREFIX = stringPreferencesKey("currency_prefix")
    }

    val stateFlow: Flow<PersistedCalculatorState> = context.calculatorDataStore.data.map { prefs ->
        val balances = parseBalances(prefs[Keys.BALANCES_JSON])
        val mode = prefs[Keys.BALANCE_MODE]?.let {
            runCatching { BalanceMode.valueOf(it) }.getOrNull()
        } ?: BalanceMode.COMBINED
        val selectedId = prefs[Keys.SELECTED_BALANCE_ID] ?: balances.firstOrNull()?.id ?: 1
        val direction = prefs[Keys.ROLL_DIRECTION]?.let {
            runCatching { RollDirection.valueOf(it) }.getOrNull()
        } ?: RollDirection.OVER
        val filter = prefs[Keys.TABLE_FILTER_MODE]?.let {
            runCatching { TableFilterMode.valueOf(it) }.getOrNull()
        } ?: TableFilterMode.MILESTONES

        PersistedCalculatorState(
            balances = balances,
            balanceMode = mode,
            selectedBalanceId = selectedId,
            maxBetPctInput = prefs[Keys.MAX_BET_PCT] ?: "0.5",
            minBetPctInput = prefs[Keys.MIN_BET_PCT] ?: "0.15",
            multiplierInput = prefs[Keys.MULTIPLIER] ?: "2.0000",
            rollDirection = direction,
            increaseOnLossPctInput = prefs[Keys.INCREASE_ON_LOSS_PCT] ?: "0",
            isAdvanceMode = prefs[Keys.IS_ADVANCE_MODE] ?: false,
            tableFilterMode = filter,
            decimalPrecision = (prefs[Keys.DECIMAL_PRECISION] ?: 8).coerceIn(2, 8),
            currencyPrefix = prefs[Keys.CURRENCY_PREFIX] ?: ""
        )
    }

    suspend fun saveState(state: PersistedCalculatorState) {
        context.calculatorDataStore.edit { prefs ->
            prefs[Keys.BALANCES_JSON] = encodeBalances(state.balances)
            prefs[Keys.BALANCE_MODE] = state.balanceMode.name
            prefs[Keys.SELECTED_BALANCE_ID] = state.selectedBalanceId
            prefs[Keys.MAX_BET_PCT] = state.maxBetPctInput
            prefs[Keys.MIN_BET_PCT] = state.minBetPctInput
            prefs[Keys.MULTIPLIER] = state.multiplierInput
            prefs[Keys.ROLL_DIRECTION] = state.rollDirection.name
            prefs[Keys.INCREASE_ON_LOSS_PCT] = state.increaseOnLossPctInput
            prefs[Keys.IS_ADVANCE_MODE] = state.isAdvanceMode
            prefs[Keys.TABLE_FILTER_MODE] = state.tableFilterMode.name
            prefs[Keys.DECIMAL_PRECISION] = state.decimalPrecision
            prefs[Keys.CURRENCY_PREFIX] = state.currencyPrefix
        }
    }

    private fun parseBalances(rawJson: String?): List<BalanceSlot> {
        if (rawJson.isNullOrBlank()) return PersistedCalculatorState.defaultBalances()
        return runCatching {
            val array = JSONArray(rawJson)
            val list = buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        BalanceSlot(
                            id = obj.optInt("id", i + 1),
                            label = obj.optString("label", "Balance ${i + 1}"),
                            amountInput = obj.optString("amount", "")
                        )
                    )
                }
            }
            list.ifEmpty { PersistedCalculatorState.defaultBalances() }
        }.getOrElse { PersistedCalculatorState.defaultBalances() }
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

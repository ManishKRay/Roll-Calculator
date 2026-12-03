package com.example.domain

import kotlin.math.pow
import kotlin.math.roundToLong

data class BalanceSlot(
    val id: Int,
    val label: String,
    val amountInput: String
) {
    val numericValue: Double
        get() = amountInput.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
}

enum class BalanceMode {
    COMBINED,
    INDIVIDUAL
}

enum class TableFilterMode {
    MILESTONES,
    ALL_STEPS,
    UNTIL_BUST
}

enum class RollDirection {
    OVER,
    UNDER
}

data class LossStepRow(
    val lossNumber: Int,
    val betAmount: Double,
    val cumulativeLoss: Double,
    val remainingBankroll: Double,
    val netProfitIfWin: Double,
    val exceedsMaxBet: Boolean,
    val isBust: Boolean,
    val bankrollUsedPercent: Double
)

data class MultiBalanceLossRow(
    val lossNumber: Int,
    val slots: List<LossStepRow>
)

data class BustSummary(
    val bustLossNumber: Int?,
    val cumulativeLossBeforeBust: Double,
    val cumulativeLossAtBust: Double,
    val bustBetAmount: Double,
    val maxBetExceededAtLoss: Int?,
    val maxSafeLosses: Int,
    val streakProbabilityPercent: Double,
    val oneInOdds: Double?
)

data class BalanceComparisonItem(
    val slot: BalanceSlot,
    val maxBetAmount: Double,
    val minBetAmount: Double,
    val bustLossNumber: Int?,
    val maxSafeLosses: Int
)

object DiceCalculatorEngine {

    const val HOUSE_EDGE_RTP = 99.0
    const val MIN_WIN_CHANCE = 0.01
    const val MAX_WIN_CHANCE = 98.0
    const val MAX_TRACKED_STEPS = 200
    const val MAX_BUST_SEARCH_STEPS = 10000

    val milestoneNumbers: List<Int> = buildList {
        add(1)
        for (n in 5..100 step 5) add(n)
        for (n in 110..200 step 10) add(n)
    }

    fun winChanceFromMultiplier(multiplier: Double): Double {
        if (!multiplier.isFinite() || multiplier <= 1.0) return 49.5
        return (HOUSE_EDGE_RTP / multiplier).coerceIn(MIN_WIN_CHANCE, MAX_WIN_CHANCE)
    }

    fun multiplierFromWinChance(winChance: Double): Double {
        if (!winChance.isFinite() || winChance <= 0.0) return 2.0
        val clamped = winChance.coerceIn(MIN_WIN_CHANCE, MAX_WIN_CHANCE)
        return HOUSE_EDGE_RTP / clamped
    }

    fun rollTargetFromWinChance(winChance: Double, direction: RollDirection): Double {
        val clamped = winChance.coerceIn(MIN_WIN_CHANCE, MAX_WIN_CHANCE)
        return when (direction) {
            RollDirection.OVER -> (100.0 - clamped).coerceIn(0.01, 99.99)
            RollDirection.UNDER -> clamped.coerceIn(0.01, 99.99)
        }
    }

    fun winChanceFromRollTarget(rollTarget: Double, direction: RollDirection): Double {
        val clampedTarget = rollTarget.coerceIn(0.01, 99.99)
        return when (direction) {
            RollDirection.OVER -> (100.0 - clampedTarget).coerceIn(MIN_WIN_CHANCE, MAX_WIN_CHANCE)
            RollDirection.UNDER -> clampedTarget.coerceIn(MIN_WIN_CHANCE, MAX_WIN_CHANCE)
        }
    }

    fun breakEvenIncreasePercent(multiplier: Double): Double {
        if (!multiplier.isFinite() || multiplier <= 1.0) return 100.0
        return 100.0 / (multiplier - 1.0)
    }

    fun calculateStepBet(baseBet: Double, increaseOnLossPct: Double, lossNumber: Int): Double {
        if (baseBet <= 0.0 || lossNumber < 1) return 0.0
        val factor = 1.0 + (increaseOnLossPct.coerceAtLeast(0.0) / 100.0)
        val bet = if (factor == 1.0) baseBet else baseBet * factor.pow(lossNumber - 1)
        return if (bet.isFinite()) bet else Double.MAX_VALUE
    }

    fun calculateCumulativeLoss(baseBet: Double, increaseOnLossPct: Double, lossCount: Int): Double {
        if (baseBet <= 0.0 || lossCount <= 0) return 0.0
        val pct = increaseOnLossPct.coerceAtLeast(0.0)
        if (pct == 0.0) {
            return baseBet * lossCount
        }
        val r = 1.0 + pct / 100.0
        val result = baseBet * ((r.pow(lossCount) - 1.0) / (r - 1.0))
        return if (result.isFinite()) result else Double.MAX_VALUE
    }

    fun generateLossRows(
        bankroll: Double,
        minBetPct: Double,
        maxBetPct: Double,
        multiplier: Double,
        increaseOnLossPct: Double,
        filterMode: TableFilterMode
    ): List<LossStepRow> {
        val safeBankroll = bankroll.coerceAtLeast(0.0)
        val baseBet = safeBankroll * (minBetPct.coerceAtLeast(0.0) / 100.0)
        val maxBetCap = safeBankroll * (maxBetPct.coerceAtLeast(0.0) / 100.0)
        val safeMultiplier = multiplier.coerceAtLeast(1.0001)
        val pct = increaseOnLossPct.coerceAtLeast(0.0)
        val r = 1.0 + pct / 100.0

        val allSteps = ArrayList<LossStepRow>(MAX_TRACKED_STEPS)
        var currentBet = baseBet
        var cumulative = 0.0
        var bustStepFound: Int? = null

        for (step in 1..MAX_TRACKED_STEPS) {
            val prevCumulative = cumulative
            cumulative = if (pct == 0.0) {
                baseBet * step
            } else {
                val nextTotal = cumulative + currentBet
                if (nextTotal.isFinite()) nextTotal else Double.MAX_VALUE
            }

            val isBust = safeBankroll > 0.0 && cumulative > safeBankroll + 1e-12
            if (isBust && bustStepFound == null) {
                bustStepFound = step
            }

            val exceedsMax = maxBetCap > 0.0 && currentBet > maxBetCap + 1e-12
            val remaining = safeBankroll - cumulative
            val netProfitIfWin = (currentBet * (safeMultiplier - 1.0)) - prevCumulative
            val usedPct = if (safeBankroll > 0.0) (cumulative / safeBankroll) * 100.0 else 0.0

            allSteps.add(
                LossStepRow(
                    lossNumber = step,
                    betAmount = currentBet,
                    cumulativeLoss = cumulative,
                    remainingBankroll = remaining,
                    netProfitIfWin = netProfitIfWin,
                    exceedsMaxBet = exceedsMax,
                    isBust = isBust,
                    bankrollUsedPercent = usedPct
                )
            )

            currentBet = if (pct == 0.0) {
                baseBet
            } else {
                val next = currentBet * r
                if (next.isFinite()) next else Double.MAX_VALUE
            }
        }

        return when (filterMode) {
            TableFilterMode.MILESTONES -> allSteps.filter { it.lossNumber in milestoneNumbers }
            TableFilterMode.ALL_STEPS -> allSteps
            TableFilterMode.UNTIL_BUST -> {
                val cutoff = bustStepFound ?: MAX_TRACKED_STEPS
                allSteps.take(cutoff.coerceAtLeast(1))
            }
        }
    }

    fun calculateBustSummary(
        bankroll: Double,
        minBetPct: Double,
        maxBetPct: Double,
        winChance: Double,
        increaseOnLossPct: Double
    ): BustSummary {
        val safeBankroll = bankroll.coerceAtLeast(0.0)
        val baseBet = safeBankroll * (minBetPct.coerceAtLeast(0.0) / 100.0)
        val maxBetCap = safeBankroll * (maxBetPct.coerceAtLeast(0.0) / 100.0)

        if (safeBankroll <= 0.0 || baseBet <= 0.0) {
            return BustSummary(
                bustLossNumber = null,
                cumulativeLossBeforeBust = 0.0,
                cumulativeLossAtBust = 0.0,
                bustBetAmount = 0.0,
                maxBetExceededAtLoss = null,
                maxSafeLosses = 0,
                streakProbabilityPercent = 0.0,
                oneInOdds = null
            )
        }

        val pct = increaseOnLossPct.coerceAtLeast(0.0)
        val r = 1.0 + pct / 100.0

        var currentBet = baseBet
        var cumulative = 0.0
        var prevCumulative = 0.0
        var bustStep: Int? = null
        var bustBet = 0.0
        var cumulativeAtBust = 0.0
        var maxBetExceededAt: Int? = null

        for (step in 1..MAX_BUST_SEARCH_STEPS) {
            if (maxBetExceededAt == null && maxBetCap > 0.0 && currentBet > maxBetCap + 1e-12) {
                maxBetExceededAt = step
            }
            prevCumulative = cumulative
            cumulative = if (pct == 0.0) baseBet * step else cumulative + currentBet
            if (!cumulative.isFinite()) {
                bustStep = step
                bustBet = currentBet
                cumulativeAtBust = Double.MAX_VALUE
                break
            }
            if (cumulative > safeBankroll + 1e-12) {
                bustStep = step
                bustBet = currentBet
                cumulativeAtBust = cumulative
                break
            }
            currentBet = if (pct == 0.0) baseBet else currentBet * r
            if (!currentBet.isFinite()) {
                currentBet = Double.MAX_VALUE
            }
        }

        val maxSafe = if (bustStep != null) (bustStep - 1).coerceAtLeast(0) else MAX_BUST_SEARCH_STEPS
        val lossProb = (1.0 - (winChance.coerceIn(MIN_WIN_CHANCE, MAX_WIN_CHANCE) / 100.0))
        val streakProb = if (bustStep != null && bustStep > 0) {
            lossProb.pow(bustStep)
        } else {
            0.0
        }
        val streakPct = streakProb * 100.0
        val oneIn = if (streakProb > 0.0 && (1.0 / streakProb).isFinite()) 1.0 / streakProb else null

        return BustSummary(
            bustLossNumber = bustStep,
            cumulativeLossBeforeBust = if (bustStep != null) prevCumulative else cumulative,
            cumulativeLossAtBust = cumulativeAtBust,
            bustBetAmount = bustBet,
            maxBetExceededAtLoss = maxBetExceededAt,
            maxSafeLosses = maxSafe,
            streakProbabilityPercent = streakPct,
            oneInOdds = oneIn
        )
    }

    fun formatAmount(value: Double, decimals: Int = 8, prefix: String = ""): String {
        if (!value.isFinite() || value > 1e15) return "${prefix}∞"
        if (value < -1e15) return "-${prefix}∞"
        val safeDecimals = decimals.coerceIn(0, 8)
        val pattern = "%.${safeDecimals}f"
        val formatted = if (value < 0.0) {
            "-${prefix}${String.format(java.util.Locale.US, pattern, -value)}"
        } else {
            "${prefix}${String.format(java.util.Locale.US, pattern, value)}"
        }
        return formatted
    }

    fun formatCompactNumber(value: Double): String {
        if (!value.isFinite()) return "∞"
        val rounded = value.roundToLong()
        return when {
            value >= 1_000_000_000_000.0 -> String.format(java.util.Locale.US, "%.2e", value)
            value >= 1_000_000_000.0 -> String.format(java.util.Locale.US, "%.2fB", value / 1_000_000_000.0)
            value >= 1_000_000.0 -> String.format(java.util.Locale.US, "%.2fM", value / 1_000_000.0)
            value >= 10_000.0 -> String.format(java.util.Locale.US, "%,d", rounded)
            else -> String.format(java.util.Locale.US, "%,.1f", value)
        }
    }

    fun formatPercent(value: Double, decimals: Int = 2): String {
        if (!value.isFinite()) return "0%"
        val trimmed = String.format(java.util.Locale.US, "%.${decimals}f", value)
            .trimEnd('0')
            .trimEnd('.')
        return "$trimmed%"
    }
}

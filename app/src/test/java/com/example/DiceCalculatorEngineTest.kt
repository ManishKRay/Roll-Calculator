package com.example

import com.example.domain.DiceCalculatorEngine
import com.example.domain.RollDirection
import com.example.domain.TableFilterMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DiceCalculatorEngineTest {

    @Test
    fun `2x multiplier yields 49_5 win chance and 50_50 roll over`() {
        val winChance = DiceCalculatorEngine.winChanceFromMultiplier(2.0)
        val rollOver = DiceCalculatorEngine.rollTargetFromWinChance(winChance, RollDirection.OVER)
        assertEquals(49.5, winChance, 0.0001)
        assertEquals(50.5, rollOver, 0.01)
    }

    @Test
    fun `milestones include 1 then multiples of 5 to 100 then multiples of 10 to 200`() {
        val expected = listOf(
            1, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50,
            55, 60, 65, 70, 75, 80, 85, 90, 95, 100,
            110, 120, 130, 140, 150, 160, 170, 180, 190, 200
        )
        assertEquals(expected, DiceCalculatorEngine.milestoneNumbers)
    }

    @Test
    fun `flat 0_15 percent bet busts at step 667 and never exceeds 0_5 percent max bet`() {
        val summary = DiceCalculatorEngine.calculateBustSummary(
            bankroll = 100.0,
            minBetPct = 0.15,
            maxBetPct = 0.5,
            winChance = 49.5,
            increaseOnLossPct = 0.0
        )
        assertEquals(667, summary.bustLossNumber)
        assertEquals(666, summary.maxSafeLosses)
        assertEquals(null, summary.maxBetExceededAtLoss)
    }

    @Test
    fun `100 percent martingale from 0_15 percent base busts at loss 10 and exceeds 0_5 percent max bet at loss 3`() {
        val summary = DiceCalculatorEngine.calculateBustSummary(
            bankroll = 1000.0,
            minBetPct = 0.15,
            maxBetPct = 0.5,
            winChance = 49.5,
            increaseOnLossPct = 100.0
        )
        // Base bet = 1.5, Max bet = 5.0
        // Loss 1: 1.5, Loss 2: 3.0, Loss 3: 6.0 (> 5.0 max bet!)
        // Cumulative at 9: 1.5 * 511 = 766.5; at 10: 1.5 * 1023 = 1534.5 (> 1000)
        assertEquals(3, summary.maxBetExceededAtLoss)
        assertEquals(10, summary.bustLossNumber)
        assertEquals(9, summary.maxSafeLosses)
        assertEquals(1534.5, summary.cumulativeLossAtBust, 0.001)
    }

    @Test
    fun `generateLossRows respects milestone filter and flags bust rows`() {
        val rows = DiceCalculatorEngine.generateLossRows(
            bankroll = 100.0,
            minBetPct = 0.15,
            maxBetPct = 0.5,
            multiplier = 2.0,
            increaseOnLossPct = 5.0,
            filterMode = TableFilterMode.MILESTONES
        )
        assertEquals(DiceCalculatorEngine.milestoneNumbers.size, rows.size)
        assertFalse(rows.first().isBust)
        val bustRows = rows.filter { it.isBust }
        assertNotNull(bustRows.firstOrNull())
        assertTrue(rows.last().isBust)
    }
}

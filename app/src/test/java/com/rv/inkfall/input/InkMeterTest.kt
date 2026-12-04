package com.rv.inkfall.input

import com.rv.inkfall.GameConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InkMeterTest {

    @Test
    fun spendReducesInkByLengthTimesCost() {
        val meter = InkMeter()

        val spent = meter.spend(10f)

        assertEquals(10f, spent, 0.001f)
        assertEquals(100f - 10f * GameConfig.INK_PER_UNIT, meter.value, 0.001f)
    }

    @Test
    fun spendingMoreThanAvailableStopsAtEmpty() {
        val meter = InkMeter()

        val spent = meter.spend(1000f)

        assertEquals(GameConfig.INK_MAX / GameConfig.INK_PER_UNIT, spent, 0.01f)
        assertEquals(0f, meter.value, 0f)
        assertTrue(meter.isEmpty)
    }

    @Test
    fun regenRefillsAndClampsToMax() {
        val meter = InkMeter(initial = 0f)

        meter.regen(1f)
        assertEquals(GameConfig.INK_REGEN_PER_SEC, meter.value, 0.001f)

        meter.regen(100f)
        assertEquals(GameConfig.INK_MAX, meter.value, 0f)
    }

    @Test
    fun addStaysInsideRange() {
        val meter = InkMeter(initial = 50f)

        meter.add(500f)
        assertEquals(GameConfig.INK_MAX, meter.value, 0f)

        meter.add(-500f)
        assertEquals(0f, meter.value, 0f)
    }

    @Test
    fun canAffordUsesInkPerUnitCost() {
        val meter = InkMeter(initial = 10f)

        assertTrue(meter.canAfford(8f))
        assertFalse(meter.canAfford(9f))
        assertTrue(meter.canAfford(0f))
    }

    @Test
    fun zeroSpendChangesNothing() {
        val meter = InkMeter()

        assertEquals(0f, meter.spend(0f), 0f)
        assertEquals(GameConfig.INK_MAX, meter.value, 0f)
    }
}

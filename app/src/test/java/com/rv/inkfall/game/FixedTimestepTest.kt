package com.rv.inkfall.game

import org.junit.Assert.assertEquals
import org.junit.Test

class FixedTimestepTest {

    @Test
    fun normalFrameRunsTwoSteps() {
        val timestep = FixedTimestep(stepSeconds = 1.0 / 120.0)
        assertEquals(2, timestep.advance(1.0 / 60.0))
    }

    @Test
    fun hugeFrameIsClamped() {
        val timestep = FixedTimestep(stepSeconds = 1.0 / 120.0, maxFrameSeconds = 0.1)
        assertEquals(12, timestep.advance(5.0))
    }

    @Test
    fun zeroTimeRunsNoSteps() {
        val timestep = FixedTimestep(stepSeconds = 1.0 / 120.0)
        assertEquals(0, timestep.advance(0.0))
    }

    @Test
    fun negativeTimeRunsNoSteps() {
        val timestep = FixedTimestep(stepSeconds = 1.0 / 120.0)
        assertEquals(0, timestep.advance(-0.5))
    }

    @Test
    fun shortFramesAccumulateIntoOneStep() {
        val timestep = FixedTimestep(stepSeconds = 1.0 / 120.0)
        assertEquals(0, timestep.advance(0.004))
        assertEquals(1, timestep.advance(0.006))
    }
}

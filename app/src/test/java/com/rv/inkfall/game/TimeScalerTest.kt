package com.rv.inkfall.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeScalerTest {

    @Test
    fun scaleOneIsNoOp() {
        val scaler = TimeScaler(normal = 1f, slowed = 1f, easeSeconds = 0.1f)
        scaler.update(targetSlow = true, dt = 0.016f)
        assertEquals(1f, scaler.scale, 0.0001f)
        scaler.update(targetSlow = false, dt = 0.016f)
        assertEquals(1f, scaler.scale, 0.0001f)
    }

    @Test
    fun easesInAndOut() {
        val scaler = TimeScaler(normal = 1f, slowed = 0.5f, easeSeconds = 0.1f)
        scaler.update(true, 0.05f)
        assertTrue(scaler.scale < 1f)
        assertTrue(scaler.scale > 0.5f)
        scaler.update(true, 0.1f)
        assertEquals(0.5f, scaler.scale, 0.001f)
        scaler.update(false, 0.1f)
        assertEquals(1f, scaler.scale, 0.001f)
    }
}

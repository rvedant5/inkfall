package com.rv.inkfall.world

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgeRulesTest {

    @Test
    fun flatLedgeIsRejected() {
        assertFalse(LedgeRules.isAngleAllowed(Ledge(10f, 30f, 60f, 30f)))
    }

    @Test
    fun nearFlatLedgeIsRejected() {
        assertFalse(LedgeRules.isAngleAllowed(Ledge(10f, 30f, 60f, 33f))) // ~5.7 deg
    }

    @Test
    fun tiltedLedgeIsAllowed() {
        assertTrue(LedgeRules.isAngleAllowed(Ledge(10f, 20f, 40f, 30f))) // ~18.4 deg
    }

    @Test
    fun steepButNotVerticalIsAllowed() {
        assertTrue(LedgeRules.isAngleAllowed(Ledge(10f, 10f, 20f, 28f))) // ~29 deg
    }

    @Test
    fun pocketNearWallIsRejected() {
        // slopes down into left wall
        val bad = listOf(Ledge(2f, 20f, 20f, 30f))
        assertTrue(LedgeRules.hasBadPocket(bad))
    }

    @Test
    fun vPocketIsRejected() {
        val a = Ledge(20f, 20f, 40f, 35f)
        val b = Ledge(60f, 20f, 40f, 35f) // meets at bottom point -> trap
        assertTrue(LedgeRules.hasBadPocket(listOf(a, b)))
    }

    @Test
    fun separatedSlopesAreAllowed() {
        val a = Ledge(10f, 16f, 40f, 26f)
        val b = Ledge(70f, 28f, 40f, 38f)
        assertFalse(LedgeRules.hasBadPocket(listOf(a, b)))
    }
}

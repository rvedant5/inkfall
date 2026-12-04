package com.rv.inkfall.game

import com.rv.inkfall.GameConfig

/**
 * Converts variable frame times into a whole number of fixed simulation steps.
 * Pure Kotlin, so it is unit-testable on the JVM.
 */
class FixedTimestep(
    val stepSeconds: Double = 1.0 / GameConfig.PHYSICS_HZ,
    private val maxFrameSeconds: Double = GameConfig.MAX_FRAME_SECONDS.toDouble()
) {
    private var accumulator = 0.0

    /**
     * Adds one frame of elapsed time and returns how many fixed steps to run.
     * Negative or huge frame times are clamped, so a stalled frame never causes
     * a spiral of death.
     */
    fun advance(frameSeconds: Double): Int {
        val safeFrame = frameSeconds.coerceIn(0.0, maxFrameSeconds)
        accumulator += safeFrame
        var steps = 0
        while (accumulator + EPSILON >= stepSeconds) {
            accumulator -= stepSeconds
            steps++
        }
        if (accumulator < 0.0) accumulator = 0.0
        return steps
    }

    private companion object {
        const val EPSILON = 1e-9
    }
}

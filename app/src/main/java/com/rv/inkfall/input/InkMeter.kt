package com.rv.inkfall.input

import com.rv.inkfall.GameConfig

/**
 * Ink budget from 0 to [GameConfig.INK_MAX].
 * Spending works in world units of stroke length, converted with [GameConfig.INK_PER_UNIT].
 */
class InkMeter(
    initial: Float = GameConfig.INK_MAX,
    private val maxValue: Float = GameConfig.INK_MAX,
    private val regenPerSecond: Float = GameConfig.INK_REGEN_PER_SEC
) {
    var value: Float = initial.coerceIn(0f, maxValue)
        private set

    val ratio: Float get() = if (maxValue > 0f) value / maxValue else 0f

    val isEmpty: Boolean get() = value <= 0f

    fun canAfford(length: Float): Boolean =
        length <= 0f || value + EPSILON >= length * GameConfig.INK_PER_UNIT

    /** Spends up to [length] units of ink and returns how many units were affordable. */
    fun spend(length: Float): Float {
        if (length <= 0f) return 0f
        val affordable = minOf(length, value / GameConfig.INK_PER_UNIT)
        value = (value - affordable * GameConfig.INK_PER_UNIT).coerceAtLeast(0f)
        return affordable
    }

    fun regen(dt: Float) {
        if (dt <= 0f) return
        value = (value + regenPerSecond * dt).coerceAtMost(maxValue)
    }

    fun add(amount: Float) {
        value = (value + amount).coerceIn(0f, maxValue)
    }

    fun reset() {
        value = maxValue
    }

    private companion object {
        const val EPSILON = 1e-4f
    }
}

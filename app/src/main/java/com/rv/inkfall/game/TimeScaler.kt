package com.rv.inkfall.game

/**
 * Smoothly eases the simulation time scale, used for bullet-time while drawing.
 */
class TimeScaler(
    private val normal: Float = 1f,
    private val slowed: Float = 0.5f,
    private val easeSeconds: Float = 0.1f
) {
    var scale: Float = normal
        private set

    fun update(targetSlow: Boolean, dt: Float) {
        val target = if (targetSlow) slowed else normal
        if (easeSeconds <= 0f || dt <= 0f) {
            scale = target
            return
        }
        val step = (normal - slowed) * (dt / easeSeconds)
        scale = when {
            scale < target -> minOf(target, scale + step)
            scale > target -> maxOf(target, scale - step)
            else -> target
        }
    }
}

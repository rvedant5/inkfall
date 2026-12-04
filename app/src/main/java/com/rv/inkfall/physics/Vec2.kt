package com.rv.inkfall.physics

import kotlin.math.sqrt

/** Small immutable 2D vector with Float fields. */
data class Vec2(val x: Float, val y: Float) {

    operator fun plus(other: Vec2): Vec2 = Vec2(x + other.x, y + other.y)

    operator fun minus(other: Vec2): Vec2 = Vec2(x - other.x, y - other.y)

    operator fun times(scalar: Float): Vec2 = Vec2(x * scalar, y * scalar)

    fun dot(other: Vec2): Float = x * other.x + y * other.y

    fun length(): Float = sqrt(x * x + y * y)

    fun normalized(): Vec2 {
        val len = length()
        return if (len > EPSILON) Vec2(x / len, y / len) else ZERO
    }

    /** Rotated 90 degrees counter-clockwise in screen space: (-y, x). */
    fun perpendicular(): Vec2 = Vec2(-y, x)

    companion object {
        val ZERO = Vec2(0f, 0f)
        private const val EPSILON = 1e-6f
    }
}

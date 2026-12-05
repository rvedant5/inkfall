package com.rv.inkfall.physics

import com.rv.inkfall.GameConfig

/** A solid triangle hazard in world coordinates. */
class Triangle(
    val ax: Float,
    val ay: Float,
    val bx: Float,
    val by: Float,
    val cx: Float,
    val cy: Float
) {
    fun translated(dx: Float, dy: Float): Triangle =
        Triangle(ax + dx, ay + dy, bx + dx, by + dy, cx + dx, cy + dy)
}

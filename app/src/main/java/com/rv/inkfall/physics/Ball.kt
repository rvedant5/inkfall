package com.rv.inkfall.physics

import com.rv.inkfall.GameConfig

/**
 * Ball state in world units. Fields are mutable so the simulation can update
 * them without allocating inside the fixed-step loop.
 */
class Ball(
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var radius: Float = GameConfig.BALL_RADIUS
) {
    val position: Vec2 get() = Vec2(x, y)

    val velocity: Vec2 get() = Vec2(vx, vy)
}

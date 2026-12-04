package com.rv.inkfall.physics

import com.rv.inkfall.GameConfig

/**
 * A drawn/inked line, treated as a capsule: the collision shape is the segment
 * inflated by half the thickness, so both endpoints collide as round caps.
 */
class Segment(
    val ax: Float,
    val ay: Float,
    val bx: Float,
    val by: Float,
    val thickness: Float = GameConfig.SEGMENT_THICKNESS
) {
    constructor(
        a: Vec2,
        b: Vec2,
        thickness: Float = GameConfig.SEGMENT_THICKNESS
    ) : this(a.x, a.y, b.x, b.y, thickness)

    val a: Vec2 get() = Vec2(ax, ay)

    val b: Vec2 get() = Vec2(bx, by)

    val collisionRadius: Float get() = thickness * 0.5f
}

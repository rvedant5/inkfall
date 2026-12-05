package com.rv.inkfall.world

import com.rv.inkfall.GameConfig
import com.rv.inkfall.physics.Segment
import com.rv.inkfall.physics.Triangle

/** Solid static ledge in local chunk coordinates. */
data class Ledge(
    val ax: Float,
    val ay: Float,
    val bx: Float,
    val by: Float,
    val thickness: Float = GameConfig.LEDGE_THICKNESS
) {
    fun toSegment(yOffset: Float): Segment =
        Segment(ax, ay + yOffset, bx, by + yOffset, thickness)

    fun toSegment(yOffset: Float, mirrorX: Boolean): Segment {
        val startX = if (mirrorX) GameConfig.WORLD_WIDTH - ax else ax
        val endX = if (mirrorX) GameConfig.WORLD_WIDTH - bx else bx
        return Segment(startX, ay + yOffset, endX, by + yOffset, thickness)
    }

    fun mirrored(): Ledge =
        Ledge(
            GameConfig.WORLD_WIDTH - ax,
            ay,
            GameConfig.WORLD_WIDTH - bx,
            by,
            thickness
        )
}

/** Deadly triangle in local chunk coordinates. */
data class Spike(
    val ax: Float,
    val ay: Float,
    val bx: Float,
    val by: Float,
    val cx: Float,
    val cy: Float
) {
    fun toTriangle(yOffset: Float): Triangle =
        Triangle(ax, ay + yOffset, bx, by + yOffset, cx, cy + yOffset)

    fun toTriangle(yOffset: Float, mirrorX: Boolean): Triangle {
        val a = if (mirrorX) GameConfig.WORLD_WIDTH - ax else ax
        val b = if (mirrorX) GameConfig.WORLD_WIDTH - bx else bx
        val c = if (mirrorX) GameConfig.WORLD_WIDTH - cx else cx
        return Triangle(a, ay + yOffset, b, by + yOffset, c, cy + yOffset)
    }

    fun mirrored(): Spike =
        Spike(
            GameConfig.WORLD_WIDTH - ax,
            ay,
            GameConfig.WORLD_WIDTH - bx,
            by,
            GameConfig.WORLD_WIDTH - cx,
            cy
        )
}

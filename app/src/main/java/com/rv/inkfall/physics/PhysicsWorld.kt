package com.rv.inkfall.physics

import com.rv.inkfall.GameConfig
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Owns the ball and collidable segments and advances the simulation with fixed
 * substeps. Deterministic: no randomness and no wall-clock reads.
 */
class PhysicsWorld(
    val ball: Ball,
    val segments: MutableList<Segment> = mutableListOf(),
    private val gravity: Float = GameConfig.GRAVITY,
    private val maxFallSpeed: Float = GameConfig.MAX_FALL_SPEED
) {

    fun step(dt: Float) {
        if (dt <= 0f) return

        ball.vy += gravity * dt
        if (ball.vy > maxFallSpeed) ball.vy = maxFallSpeed

        val speed = sqrt(ball.vx * ball.vx + ball.vy * ball.vy)
        val maxTravel = ball.radius * GameConfig.SUBSTEP_DISTANCE_FACTOR
        val rawSteps = if (maxTravel <= 0f) 1 else ceil(speed * dt / maxTravel).toInt()
        val steps = rawSteps.coerceIn(1, GameConfig.MAX_SUBSTEPS)
        val subDt = dt / steps

        repeat(steps) {
            ball.x += ball.vx * subDt
            ball.y += ball.vy * subDt
            resolveContacts()
        }
    }

    private fun resolveContacts() {
        repeat(GameConfig.MAX_CONTACT_ITERATIONS) {
            var touched = false

            for (segment in segments) {
                val contact = Collision.circleVsSegment(ball, segment)
                if (contact != null) {
                    Collision.resolve(ball, contact)
                    touched = true
                }
            }

            val wall = Collision.circleVsWalls(ball)
            if (wall != null) {
                Collision.resolve(ball, wall)
                touched = true
            }

            if (!touched) return
        }
    }
}

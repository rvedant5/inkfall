package com.rv.inkfall.physics

import com.rv.inkfall.GameConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BroadPhaseTest {

    @Test
    fun broadPhaseMatchesBruteForce() {
        val rng = Random(123)
        val segments = MutableList(40) {
            val x = rng.nextFloat() * 100f
            val y = rng.nextFloat() * 200f
            Segment(x, y, x + rng.nextFloat() * 20f - 10f, y + rng.nextFloat() * 10f - 5f)
        }
        val ballA = Ball(50f, 20f, vx = 15f, vy = 10f)
        val ballB = Ball(50f, 20f, vx = 15f, vy = 10f)
        val a = PhysicsWorld(ballA, mutableListOf(), segments.toMutableList())
        val b = BruteWorld(ballB, segments)
        val dt = 1f / GameConfig.PHYSICS_HZ
        repeat(300) {
            a.step(dt)
            b.step(dt)
        }
        assertEquals(b.ball.x, a.ball.x, 0.001f)
        assertEquals(b.ball.y, a.ball.y, 0.001f)
        assertEquals(b.ball.vx, a.ball.vx, 0.001f)
        assertEquals(b.ball.vy, a.ball.vy, 0.001f)
    }

    @Test
    fun longRunStaysFinite() {
        val ball = Ball(50f, 10f)
        val world = PhysicsWorld(ball)
        val dt = 1f / GameConfig.PHYSICS_HZ
        repeat(5000) { world.step(dt) }
        assertTrue(ball.x.isFinite() && ball.y.isFinite())
        assertTrue(ball.vx.isFinite() && ball.vy.isFinite())
        assertTrue(ball.x >= 0f && ball.x <= GameConfig.WORLD_WIDTH)
    }

    private class BruteWorld(val ball: Ball, val staticSegs: List<Segment>) {
        fun step(dt: Float) {
            if (dt <= 0f) return
            ball.vy += GameConfig.GRAVITY * dt
            if (ball.vy > GameConfig.MAX_FALL_SPEED) ball.vy = GameConfig.MAX_FALL_SPEED
            val speed = kotlin.math.sqrt(ball.vx * ball.vx + ball.vy * ball.vy)
            val maxTravel = ball.radius * GameConfig.SUBSTEP_DISTANCE_FACTOR
            val steps = (kotlin.math.ceil(speed * dt / maxTravel).toInt()).coerceIn(1, GameConfig.MAX_SUBSTEPS)
            val subDt = dt / steps
            repeat(steps) {
                ball.x += ball.vx * subDt
                ball.y += ball.vy * subDt
                repeat(GameConfig.MAX_CONTACT_ITERATIONS) {
                    var touched = false
                    for (s in staticSegs) {
                        val c = Collision.circleVsSegment(ball, s)
                        if (c != null) { Collision.resolve(ball, c); touched = true }
                    }
                    val w = Collision.circleVsWalls(ball)
                    if (w != null) { Collision.resolve(ball, w); touched = true }
                    if (!touched) return@repeat
                }
            }
        }
    }
}

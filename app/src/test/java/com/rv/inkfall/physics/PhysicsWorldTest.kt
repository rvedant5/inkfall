package com.rv.inkfall.physics

import com.rv.inkfall.GameConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

class PhysicsWorldTest {

    private val dt = 1f / GameConfig.PHYSICS_HZ

    @Test
    fun freeFallMatchesGravity() {
        val ball = Ball(50f, 10f)
        val world = PhysicsWorld(ball, maxFallSpeed = Float.MAX_VALUE)

        repeat(GameConfig.PHYSICS_HZ) { world.step(dt) }

        assertEquals(GameConfig.GRAVITY, ball.vy, 0.05f)
    }

    @Test
    fun bounceOffHorizontalSegmentUsesRestitution() {
        val world = PhysicsWorld(Ball(50f, 46f, vy = 30f))
        world.segments += Segment(10f, 50f, 90f, 50f)

        world.step(dt)

        val impactSpeed = 30f + GameConfig.GRAVITY * dt
        assertEquals(-GameConfig.RESTITUTION * impactSpeed, world.ball.vy, 0.05f)
    }

    @Test
    fun ballComesToRestOnFlatSegment() {
        val ball = Ball(50f, 30f)
        val world = PhysicsWorld(ball)
        world.segments += Segment(10f, 50f, 90f, 50f)

        repeat(360) { world.step(dt) }

        val restingY = ball.y
        assertTrue("should settle, vx=${ball.vx} vy=${ball.vy}", abs(ball.vx) < 0.01f)
        assertTrue("should settle, vx=${ball.vx} vy=${ball.vy}", abs(ball.vy) < 0.01f)
        assertTrue("should rest just above the segment, y=$restingY", abs(restingY - 46f) < 0.1f)

        repeat(120) { world.step(dt) }

        assertEquals(restingY, ball.y, 0.01f)
    }

    @Test
    fun ballSlidesDownhillWithoutPassingThrough() {
        val a = Vec2(20f, 30f)
        val b = Vec2(80f, 50f)
        val segment = Segment(a, b)
        val dx = b.x - a.x
        val dy = b.y - a.y
        val len = sqrt(dx * dx + dy * dy)
        val nx = dy / len
        val ny = -dx / len
        val startX = 50f + nx * 4f
        val startY = 40f + ny * 4f
        val ball = Ball(startX, startY)
        val world = PhysicsWorld(ball)
        world.segments += segment

        repeat(120) {
            world.step(dt)
            val closest = Collision.closestPointOnSegment(ball.position, segment)
            val ox = ball.x - closest.x
            val oy = ball.y - closest.y
            val distance = sqrt(ox * ox + oy * oy)
            assertTrue("ball penetrated the slope, distance=$distance", distance > 3.5f)
        }

        assertTrue("ball should slide downhill (+x), x=${ball.x}", ball.x > startX + 2f)
    }

    @Test
    fun maxSpeedBallNeverTunnelsThroughThinSegment() {
        for (startX in listOf(20f, 35f, 50f, 65f, 80f)) {
            val ball = Ball(startX, 20f, vy = GameConfig.MAX_FALL_SPEED)
            val world = PhysicsWorld(ball)
            world.segments += Segment(0f, 50f, 100f, 50f)

            repeat(300) {
                world.step(dt)
                assertTrue("tunnelled at x=$startX, y=${ball.y}", ball.y < 52f)
            }
        }
    }

    @Test
    fun endpointHitDeflectsBallSensibly() {
        val ball = Ball(60.5f, 44f, vy = 30f)
        val world = PhysicsWorld(ball)
        world.segments += Segment(40f, 50f, 60f, 50f)

        repeat(240) { world.step(dt) }

        assertTrue("no NaN/infinite values", ball.x.isFinite() && ball.y.isFinite())
        assertTrue("no NaN/infinite values", ball.vx.isFinite() && ball.vy.isFinite())
        assertTrue("ball should deflect to the right, x=${ball.x}", ball.x > 60.5f)
    }

    @Test
    fun wallBounceReversesXVelocityWithRestitution() {
        val ball = Ball(4f, 50f, vx = -20f)
        val world = PhysicsWorld(ball)

        repeat(120) { world.step(dt) }

        assertEquals(GameConfig.RESTITUTION * 20f, ball.vx, 0.05f)
        assertTrue("ball must stay inside the walls, x=${ball.x}", ball.x >= ball.radius)
    }

    @Test
    fun identicalWorldsStayIdentical() {
        val first = buildMessyWorld()
        val second = buildMessyWorld()

        repeat(600) {
            first.step(dt)
            second.step(dt)
        }

        assertEquals(first.ball.x, second.ball.x, 0f)
        assertEquals(first.ball.y, second.ball.y, 0f)
        assertEquals(first.ball.vx, second.ball.vx, 0f)
        assertEquals(first.ball.vy, second.ball.vy, 0f)
    }

    @Test
    fun messySceneStaysFinite() {
        val world = buildMessyWorld()

        repeat(10_000) { world.step(dt) }

        assertTrue("x is not finite", world.ball.x.isFinite())
        assertTrue("y is not finite", world.ball.y.isFinite())
        assertTrue("vx is not finite", world.ball.vx.isFinite())
        assertTrue("vy is not finite", world.ball.vy.isFinite())
        assertTrue("x escaped the shaft: ${world.ball.x}", world.ball.x in 0f..GameConfig.WORLD_WIDTH)
    }

    private fun buildMessyWorld(): PhysicsWorld {
        val world = PhysicsWorld(Ball(50f, 20f, vx = 12f))
        world.segments += Segment(10f, 40f, 90f, 60f)
        world.segments += Segment(90f, 40f, 10f, 60f)
        world.segments += Segment(30f, 70f, 70f, 70f)
        world.segments += Segment(45f, 30f, 55f, 90f)
        return world
    }
}

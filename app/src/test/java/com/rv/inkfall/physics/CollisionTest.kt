package com.rv.inkfall.physics

import com.rv.inkfall.GameConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CollisionTest {

    @Test
    fun closestPointClampsInsideSegment() {
        val segment = Segment(0f, 10f, 100f, 10f)
        assertEquals(Vec2(50f, 10f), Collision.closestPointOnSegment(Vec2(50f, 0f), segment))
        assertEquals(Vec2(0f, 10f), Collision.closestPointOnSegment(Vec2(-20f, 0f), segment))
        assertEquals(Vec2(100f, 10f), Collision.closestPointOnSegment(Vec2(120f, 0f), segment))
    }

    @Test
    fun capsuleEndpointCollidesWithRoundNormal() {
        val ball = Ball(0f, 46.5f)
        val segment = Segment(0f, 50f, 100f, 50f)

        val contact = Collision.circleVsSegment(ball, segment)

        assertNotNull(contact)
        assertEquals(0f, contact!!.nx, 0.001f)
        assertEquals(-1f, contact.ny, 0.001f)
        assertEquals(0.5f, contact.penetration, 0.001f)
    }

    @Test
    fun slowContactRemovesIntoSurfaceVelocityWithoutBounce() {
        val ball = Ball(50f, 47f, vy = 5f)

        Collision.resolve(ball, Contact(0f, -1f, 1f))

        assertEquals(46f, ball.y, 0.001f)
        assertEquals(0f, ball.vy, 0.001f)
    }

    @Test
    fun fastContactReflectsWithRestitution() {
        val ball = Ball(50f, 46f, vy = 50f)

        Collision.resolve(ball, Contact(0f, -1f, 0f))

        assertTrue("ball should bounce upward, vy=${ball.vy}", ball.vy < 0f)
        assertEquals(-50f * GameConfig.RESTITUTION, ball.vy, 0.01f)
    }

    @Test
    fun sideWallPushesBallInside() {
        val ball = Ball(-2f, 40f)

        val contact = Collision.circleVsWalls(ball)

        assertNotNull(contact)
        assertEquals(1f, contact!!.nx, 0.001f)
        assertEquals(5f, contact.penetration, 0.001f)
    }
}

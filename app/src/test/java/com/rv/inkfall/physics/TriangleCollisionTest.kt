package com.rv.inkfall.physics

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TriangleCollisionTest {

    private val triangle = Triangle(50f, 40f, 40f, 60f, 60f, 60f)

    @Test
    fun ballInsideTriangleHits() {
        val ball = Ball(50f, 52f, radius = 2f)
        assertTrue(Collision.circleHitsTriangle(ball, triangle))
    }

    @Test
    fun ballOnEdgeHits() {
        val ball = Ball(50f, 60f + 2.5f, radius = 3f)
        assertTrue(Collision.circleHitsTriangle(ball, triangle))
    }

    @Test
    fun ballNearMissDoesNotHit() {
        val ball = Ball(50f, 70f, radius = 2f)
        assertFalse(Collision.circleHitsTriangle(ball, triangle))
    }

    @Test
    fun ballAtVertexHits() {
        val ball = Ball(50f, 37.5f, radius = 3f)
        assertTrue(Collision.circleHitsTriangle(ball, triangle))
    }
}

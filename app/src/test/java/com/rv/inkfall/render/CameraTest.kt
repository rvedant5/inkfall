package com.rv.inkfall.render

import com.rv.inkfall.physics.Vec2
import org.junit.Assert.assertEquals
import org.junit.Test

class CameraTest {

    @Test
    fun fixedViewMapsWidthAndDerivesHeight() {
        val camera = Camera(1080f, 2160f)

        assertEquals(10.8f, camera.scale, 0.001f)
        assertEquals(200f, camera.worldHeight, 0.01f)
        assertEquals(1080f, camera.worldToScreen(100f, 0f).x, 0.01f)
    }

    @Test
    fun screenAndWorldRoundTrip() {
        val camera = Camera(1080f, 1920f)
        val screen = camera.worldToScreen(37f, 84.5f)

        val back = camera.screenToWorld(screen.x, screen.y)

        assertEquals(37f, back.x, 0.01f)
        assertEquals(84.5f, back.y, 0.01f)
    }

    @Test
    fun zeroSizedScreenIsSafe() {
        val camera = Camera(0f, 0f)

        assertEquals(0f, camera.scale, 0f)
        assertEquals(0f, camera.worldHeight, 0f)
        assertEquals(Vec2.ZERO, camera.screenToWorld(10f, 10f))
        assertEquals(Vec2.ZERO, camera.worldToScreen(10f, 10f))
    }
}

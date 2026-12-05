package com.rv.inkfall.render

import com.rv.inkfall.GameConfig
import com.rv.inkfall.physics.Vec2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraFollowTest {

    @Test
    fun followKeepsBallAtTargetFraction() {
        val camera = Camera(1080f, 1920f)
        camera.snapTo(100f)
        assertEquals(100f - camera.worldHeight * GameConfig.CAMERA_BALL_SCREEN_FRACTION, camera.cameraY, 0.01f)
    }

    @Test
    fun cameraNeverScrollsUp() {
        val camera = Camera(1080f, 1920f)
        camera.snapTo(200f)
        val before = camera.cameraY
        camera.follow(100f, 1f)
        assertEquals(before, camera.cameraY, 0.001f)
    }

    @Test
    fun roundTripWithCameraY() {
        val camera = Camera(1080f, 1920f)
        camera.snapTo(120f)
        val screen = camera.worldToScreen(37f, 150.5f)
        val back = camera.screenToWorld(screen.x, screen.y)
        assertEquals(37f, back.x, 0.01f)
        assertEquals(150.5f, back.y, 0.01f)
    }

    @Test
    fun smoothingMovesTowardTarget() {
        val camera = Camera(1000f, 2000f)
        camera.snapTo(100f)
        val start = camera.cameraY
        camera.follow(300f, 0.016f)
        assertTrue(camera.cameraY > start)
        assertTrue(camera.cameraY < camera.targetY(300f))
    }

    @Test
    fun zeroSizedScreenIsSafe() {
        val camera = Camera(0f, 0f)
        camera.snapTo(100f)
        assertEquals(Vec2.ZERO, camera.screenToWorld(10f, 10f))
    }
}

package com.rv.inkfall.render

import com.rv.inkfall.GameConfig
import com.rv.inkfall.physics.Vec2
import kotlin.math.max

/**
 * Fixed-width camera that follows the ball downward only. Pure math.
 */
class Camera(
    val screenWidth: Float,
    val screenHeight: Float,
    val worldWidth: Float = GameConfig.WORLD_WIDTH
) {
    val scale: Float =
        if (screenWidth > 0f && worldWidth > 0f) screenWidth / worldWidth else 0f

    val worldHeight: Float = if (scale > 0f) screenHeight / scale else 0f

    var cameraY: Float = 0f
        private set

    /** Snaps the camera so [focusY] sits at the target screen fraction. */
    fun snapTo(focusY: Float) {
        cameraY = targetY(focusY).coerceAtLeast(0f)
    }

    /**
     * Moves the camera toward the target for [focusY]. It never scrolls up.
     */
    fun follow(focusY: Float, dt: Float, smoothing: Float = GameConfig.CAMERA_SMOOTHING) {
        val target = targetY(focusY).coerceAtLeast(0f)
        val desired = max(cameraY, target)
        if (smoothing <= 0f || dt <= 0f) {
            cameraY = desired
            return
        }
        val alpha = (smoothing * dt).coerceIn(0f, 1f)
        cameraY = max(cameraY, cameraY + (desired - cameraY) * alpha)
    }

    fun targetY(focusY: Float): Float =
        focusY - worldHeight * GameConfig.CAMERA_BALL_SCREEN_FRACTION

    fun screenToWorld(screenX: Float, screenY: Float): Vec2 =
        if (scale > 0f) Vec2(screenX / scale, cameraY + screenY / scale) else Vec2.ZERO

    fun worldToScreen(worldX: Float, worldY: Float): Vec2 =
        if (scale > 0f) Vec2(worldX * scale, (worldY - cameraY) * scale) else Vec2.ZERO
}

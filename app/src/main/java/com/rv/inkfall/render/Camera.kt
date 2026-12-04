package com.rv.inkfall.render

import com.rv.inkfall.GameConfig
import com.rv.inkfall.physics.Vec2

/**
 * Fixed sandbox camera: world x 0..WORLD_WIDTH maps to the screen width and
 * world y grows downward. Pure math, so it is unit-testable.
 */
class Camera(
    val screenWidth: Float,
    val screenHeight: Float,
    val worldWidth: Float = GameConfig.WORLD_WIDTH
) {
    val scale: Float =
        if (screenWidth > 0f && worldWidth > 0f) screenWidth / worldWidth else 0f

    val worldHeight: Float = if (scale > 0f) screenHeight / scale else 0f

    fun screenToWorld(screenX: Float, screenY: Float): Vec2 =
        if (scale > 0f) Vec2(screenX / scale, screenY / scale) else Vec2.ZERO

    fun worldToScreen(worldX: Float, worldY: Float): Vec2 =
        if (scale > 0f) Vec2(worldX * scale, worldY * scale) else Vec2.ZERO
}

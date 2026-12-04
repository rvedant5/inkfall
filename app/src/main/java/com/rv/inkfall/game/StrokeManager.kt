package com.rv.inkfall.game

import com.rv.inkfall.GameConfig
import com.rv.inkfall.physics.Ball
import com.rv.inkfall.physics.Collision
import com.rv.inkfall.physics.Segment

/** One committed ink stroke and how long it has existed. */
class LiveStroke(
    val segments: List<Segment>,
    var age: Float = 0f
) {
    val alpha: Float
        get() {
            val fadeStart = GameConfig.STROKE_LIFETIME - GameConfig.STROKE_FADE_SECONDS
            return when {
                age >= GameConfig.STROKE_LIFETIME -> 0f
                age <= fadeStart -> 1f
                else -> (GameConfig.STROKE_LIFETIME - age) / GameConfig.STROKE_FADE_SECONDS
            }.coerceIn(0f, 1f)
        }

    val isExpired: Boolean get() = age >= GameConfig.STROKE_LIFETIME
}

/**
 * Keeps committed ink strokes alive, ages them out and provides the collision
 * segments for the physics world. Rejects segments that overlap the ball.
 */
class StrokeManager {

    private val strokes = mutableListOf<LiveStroke>()

    val liveStrokes: List<LiveStroke> get() = strokes

    val strokeCount: Int get() = strokes.size

    /** Adds a stroke, dropping the oldest one when the limit is reached. */
    fun addStroke(segments: List<Segment>, ball: Ball): Boolean {
        val accepted = segments.filter { isOutsideBall(it, ball) }
        if (accepted.isEmpty()) return false

        if (strokes.size >= GameConfig.MAX_LIVE_STROKES) {
            strokes.removeAt(0)
        }
        strokes += LiveStroke(accepted)
        return true
    }

    fun update(dt: Float) {
        if (dt <= 0f) return
        for (stroke in strokes) {
            stroke.age += dt
        }
        strokes.removeAll { it.isExpired }
    }

    /** Flattened list for PhysicsWorld (rebuilt each simulation step). */
    fun currentSegments(): List<Segment> {
        if (strokes.isEmpty()) return emptyList()
        val result = ArrayList<Segment>(strokes.size * 2)
        for (stroke in strokes) {
            result += stroke.segments
        }
        return result
    }

    fun clear() {
        strokes.clear()
    }

    private fun isOutsideBall(segment: Segment, ball: Ball): Boolean {
        val closest = Collision.closestPointOnSegment(ball.position, segment)
        val dx = ball.x - closest.x
        val dy = ball.y - closest.y
        val limit = ball.radius + segment.thickness * 0.5f
        return dx * dx + dy * dy >= limit * limit
    }
}

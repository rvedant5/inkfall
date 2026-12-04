package com.rv.inkfall.input

import com.rv.inkfall.GameConfig
import com.rv.inkfall.physics.Segment
import com.rv.inkfall.physics.Vec2
import kotlin.math.sqrt

/**
 * Collects finger points in world units and simplifies them with
 * Ramer-Douglas-Peucker. Usable incrementally while the finger is still down:
 * [segments] reflects every accepted point so far.
 */
class StrokeBuilder(
    private val minPointSpacing: Float = GameConfig.MIN_POINT_SPACING,
    private val simplifyTolerance: Float = GameConfig.STROKE_SIMPLIFY_TOLERANCE
) {
    private val points = mutableListOf<Vec2>()

    val pointCount: Int get() = points.size

    fun begin(x: Float, y: Float) {
        points.clear()
        points += Vec2(x, y)
    }

    /** Distance from the last accepted point, or 0 when there is no point yet. */
    fun distanceToLast(x: Float, y: Float): Float {
        val last = points.lastOrNull() ?: return 0f
        val dx = x - last.x
        val dy = y - last.y
        return sqrt(dx * dx + dy * dy)
    }

    /**
     * Adds a point if it is at least [minPointSpacing] away from the previous
     * one. Returns the distance added, or 0 when the point was dropped.
     */
    fun addPoint(x: Float, y: Float): Float {
        if (points.isEmpty()) {
            points += Vec2(x, y)
            return 0f
        }
        val distance = distanceToLast(x, y)
        if (distance < minPointSpacing) return 0f
        points += Vec2(x, y)
        return distance
    }

    fun segments(): List<Segment> {
        if (points.size < 2) return emptyList()
        val simplified = simplify(points, simplifyTolerance)
        val result = ArrayList<Segment>(simplified.size - 1)
        for (i in 0 until simplified.size - 1) {
            val a = simplified[i]
            val b = simplified[i + 1]
            result += Segment(a.x, a.y, b.x, b.y, GameConfig.STROKE_VISUAL_WIDTH)
        }
        return result
    }

    fun clear() {
        points.clear()
    }

    private fun simplify(input: List<Vec2>, tolerance: Float): List<Vec2> {
        if (input.size < 3) return input

        val keep = BooleanArray(input.size)
        keep[0] = true
        keep[input.size - 1] = true

        val stack = ArrayDeque<IntArray>()
        stack.addLast(intArrayOf(0, input.size - 1))

        while (stack.isNotEmpty()) {
            val range = stack.removeLast()
            val start = range[0]
            val end = range[1]
            var maxDistance = 0f
            var maxIndex = -1

            for (i in start + 1 until end) {
                val distance = perpendicularDistance(input[i], input[start], input[end])
                if (distance > maxDistance) {
                    maxDistance = distance
                    maxIndex = i
                }
            }

            if (maxIndex >= 0 && maxDistance > tolerance) {
                keep[maxIndex] = true
                stack.addLast(intArrayOf(start, maxIndex))
                stack.addLast(intArrayOf(maxIndex, end))
            }
        }

        val result = ArrayList<Vec2>(input.size)
        for (i in input.indices) {
            if (keep[i]) result += input[i]
        }
        return result
    }

    private fun perpendicularDistance(point: Vec2, start: Vec2, end: Vec2): Float {
        val abx = end.x - start.x
        val aby = end.y - start.y
        val lengthSq = abx * abx + aby * aby
        if (lengthSq <= EPSILON) {
            val dx = point.x - start.x
            val dy = point.y - start.y
            return sqrt(dx * dx + dy * dy)
        }
        val t = ((point.x - start.x) * abx + (point.y - start.y) * aby) / lengthSq
        val projX = start.x + abx * t
        val projY = start.y + aby * t
        val dx = point.x - projX
        val dy = point.y - projY
        return sqrt(dx * dx + dy * dy)
    }

    private companion object {
        const val EPSILON = 1e-6f
    }
}

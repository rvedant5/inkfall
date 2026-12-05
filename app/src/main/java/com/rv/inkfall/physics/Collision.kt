package com.rv.inkfall.physics

import com.rv.inkfall.GameConfig
import kotlin.math.sqrt

/** Contact normal points from the surface toward the ball. */
data class Contact(
    val nx: Float,
    val ny: Float,
    val penetration: Float
)

/** Circle-vs-capsule collision, pushing out and bouncing. */
object Collision {

    fun closestPointOnSegment(point: Vec2, segment: Segment): Vec2 {
        val t = closestT(point.x, point.y, segment)
        return Vec2(
            segment.ax + (segment.bx - segment.ax) * t,
            segment.ay + (segment.by - segment.ay) * t
        )
    }

    fun circleHitsTriangle(ball: Ball, triangle: Triangle): Boolean {
        val cx = ball.x
        val cy = ball.y
        val r = ball.radius

        // Inside the triangle.
        if (pointInTriangle(cx, cy, triangle)) return true

        // Touching an edge or vertex counts as a hit.
        val rSq = r * r
        return distanceSqPointToSegment(cx, cy, triangle.ax, triangle.ay, triangle.bx, triangle.by) <= rSq ||
            distanceSqPointToSegment(cx, cy, triangle.bx, triangle.by, triangle.cx, triangle.cy) <= rSq ||
            distanceSqPointToSegment(cx, cy, triangle.cx, triangle.cy, triangle.ax, triangle.ay) <= rSq
    }

    fun circleVsSegment(ball: Ball, segment: Segment): Contact? {
        val t = closestT(ball.x, ball.y, segment)
        val cx = segment.ax + (segment.bx - segment.ax) * t
        val cy = segment.ay + (segment.by - segment.ay) * t
        val dx = ball.x - cx
        val dy = ball.y - cy
        val radiusSum = ball.radius + segment.collisionRadius
        val distSq = dx * dx + dy * dy
        if (distSq >= radiusSum * radiusSum) return null

        val dist = sqrt(distSq)
        if (dist > EPSILON) {
            return Contact(dx / dist, dy / dist, radiusSum - dist)
        }

        // Ball centre exactly on the capsule surface: pick a deterministic normal.
        val abx = segment.bx - segment.ax
        val aby = segment.by - segment.ay
        val abLen = sqrt(abx * abx + aby * aby)
        val nx = if (abLen > EPSILON) aby / abLen else 0f
        val ny = if (abLen > EPSILON) -abx / abLen else -1f
        return Contact(nx, ny, radiusSum)
    }

    /** Side walls at x = 0 and x = WORLD_WIDTH, as infinite vertical lines. */
    fun circleVsWalls(ball: Ball): Contact? {
        if (ball.x < ball.radius) {
            return Contact(1f, 0f, ball.radius - ball.x)
        }
        val rightLimit = GameConfig.WORLD_WIDTH - ball.radius
        if (ball.x > rightLimit) {
            return Contact(-1f, 0f, ball.x - rightLimit)
        }
        return null
    }

    /**
     * Pushes the ball out of the surface, removes the into-surface velocity and
     * reflects it with restitution. Slow impacts use restitution 0 so the ball
     * rests and rolls instead of jittering; a small tangential friction slows roll.
     */
    fun resolve(ball: Ball, contact: Contact) {
        ball.x += contact.nx * contact.penetration
        ball.y += contact.ny * contact.penetration

        val vn = ball.vx * contact.nx + ball.vy * contact.ny
        if (vn >= 0f) return

        val intoSpeed = -vn
        val restitution =
            if (intoSpeed >= GameConfig.REST_SPEED_THRESHOLD) GameConfig.RESTITUTION else 0f
        ball.vx -= (1f + restitution) * vn * contact.nx
        ball.vy -= (1f + restitution) * vn * contact.ny

        val normalSpeed = ball.vx * contact.nx + ball.vy * contact.ny
        val tx = ball.vx - normalSpeed * contact.nx
        val ty = ball.vy - normalSpeed * contact.ny
        ball.vx -= tx * GameConfig.FRICTION
        ball.vy -= ty * GameConfig.FRICTION
    }

    private fun closestT(px: Float, py: Float, segment: Segment): Float {
        val abx = segment.bx - segment.ax
        val aby = segment.by - segment.ay
        val lengthSq = abx * abx + aby * aby
        if (lengthSq <= EPSILON) return 0f
        val t = ((px - segment.ax) * abx + (py - segment.ay) * aby) / lengthSq
        return t.coerceIn(0f, 1f)
    }

    private fun pointInTriangle(px: Float, py: Float, t: Triangle): Boolean {
        val d1 = cross(t.ax, t.ay, t.bx, t.by, px, py)
        val d2 = cross(t.bx, t.by, t.cx, t.cy, px, py)
        val d3 = cross(t.cx, t.cy, t.ax, t.ay, px, py)
        val hasNeg = d1 < -EPSILON || d2 < -EPSILON || d3 < -EPSILON
        val hasPos = d1 > EPSILON || d2 > EPSILON || d3 > EPSILON
        return !(hasNeg && hasPos)
    }

    private fun cross(ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float): Float =
        (bx - ax) * (cy - ay) - (by - ay) * (cx - ax)

    private fun distanceSqPointToSegment(
        px: Float,
        py: Float,
        ax: Float,
        ay: Float,
        bx: Float,
        by: Float
    ): Float {
        val abx = bx - ax
        val aby = by - ay
        val lengthSq = abx * abx + aby * aby
        val t = if (lengthSq <= EPSILON) 0f else
            (((px - ax) * abx + (py - ay) * aby) / lengthSq).coerceIn(0f, 1f)
        val qx = ax + abx * t
        val qy = ay + aby * t
        val dx = px - qx
        val dy = py - qy
        return dx * dx + dy * dy
    }

    private const val EPSILON = 1e-6f
}

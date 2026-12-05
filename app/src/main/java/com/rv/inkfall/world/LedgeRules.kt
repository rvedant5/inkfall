package com.rv.inkfall.world

import com.rv.inkfall.GameConfig
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

object LedgeRules {

    fun isAngleAllowed(ledge: Ledge): Boolean {
        val dx = ledge.bx - ledge.ax
        val dy = ledge.by - ledge.ay
        val angle = abs(atan2(dy.toDouble(), dx.toDouble()).toFloat()) * RAD_TO_DEG
        val slope = minOf(angle, 180f - angle)
        return slope >= GameConfig.MIN_LEDGE_SLOPE_DEG && slope <= GameConfig.MAX_LEDGE_SLOPE_DEG
    }

    fun hasBadPocket(ledges: List<Ledge>): Boolean {
        val limit = GameConfig.LEDGE_POCKET_DISTANCE
        for (ledge in ledges) {
            for (point in listOf(ledge.ax to ledge.ay, ledge.bx to ledge.by)) {
                val x = point.first
                val y = point.second
                if (x < limit || x > GameConfig.WORLD_WIDTH - limit) {
                    // Near a wall: disallow if the ledge slopes into that wall.
                    val slopesIntoLeft = x < limit && slopesTowardWall(ledge, leftWall = true)
                    val slopesIntoRight = x > GameConfig.WORLD_WIDTH - limit && slopesTowardWall(ledge, leftWall = false)
                    if (slopesIntoLeft || slopesIntoRight) return true
                }
            }
        }
        for (i in ledges.indices) {
            for (j in i + 1 until ledges.size) {
                if (formsPocket(ledges[i], ledges[j], limit)) return true
            }
        }
        return false
    }

    fun isTemplateSafe(template: ChunkTemplate): Boolean =
        template.ledges.all { isAngleAllowed(it) } && !hasBadPocket(template.ledges)

    private fun slopesTowardWall(ledge: Ledge, leftWall: Boolean): Boolean {
        // Lower endpoint closer to that wall than the higher endpoint means it slopes into wall.
        val a = ledge.ax to ledge.ay
        val b = ledge.bx to ledge.by
        val low = if (a.second >= b.second) a else b
        val high = if (a.second >= b.second) b else a
        return if (leftWall) low.first < high.first else low.first > high.first
    }

    private fun formsPocket(a: Ledge, b: Ledge, limit: Float): Boolean {
        val pointsA = listOf(a.ax to a.ay, a.bx to a.by)
        val pointsB = listOf(b.ax to b.ay, b.bx to b.by)
        for (pa in pointsA) {
            for (pb in pointsB) {
                val dx = pa.first - pb.first
                val dy = pa.second - pb.second
                if (sqrt(dx * dx + dy * dy) > limit) continue
                // Near endpoints: pocket if they create a V that opens upward (traps ball).
                val aLowToJoin = pa.second > otherY(a, pa)
                val bLowToJoin = pb.second > otherY(b, pb)
                if (aLowToJoin && bLowToJoin) return true
            }
        }
        return false
    }

    private fun otherY(ledge: Ledge, point: Pair<Float, Float>): Float =
        if (point.first == ledge.ax && point.second == ledge.ay) ledge.by else ledge.ay

    private const val RAD_TO_DEG = 57.29578f
}

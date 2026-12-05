package com.rv.inkfall.world

import com.rv.inkfall.GameConfig
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Validates that a ball-sized path exists from the top row to the bottom row.
 * Obstacles are inflated by the minimum safe gap radius.
 */
object ChunkValidator {

    fun isPassable(template: ChunkTemplate, mirrored: Boolean = false): Boolean {
        val cell = GameConfig.VALIDATOR_CELL_SIZE
        val cols = ceil(GameConfig.WORLD_WIDTH / cell).toInt()
        val rows = ceil(GameConfig.CHUNK_HEIGHT / cell).toInt()
        val blocked = Array(rows) { BooleanArray(cols) }

        val inflation = GameConfig.MIN_GAP_DIAMETERS * GameConfig.BALL_RADIUS
        val ledges = template.ledges.map { l -> if (mirrored) l.mirrored() else l }
        val spikes = template.spikes.map { if (mirrored) it.mirrored() else it }

        for (ledge in ledges) {
            markCapsule(blocked, ledge.ax, ledge.ay, ledge.bx, ledge.by, ledge.thickness * 0.5f + inflation, cell)
        }
        for (spike in spikes) {
            markTriangle(blocked, spike, inflation, cell)
        }

        // Safe connection margins: templates guarantee top/bottom 6 units are clear.
        clearSafeMargin(blocked, cell, top = true)
        clearSafeMargin(blocked, cell, top = false)

        return hasPath(blocked)
    }

    private fun clearSafeMargin(blocked: Array<BooleanArray>, cell: Float, top: Boolean) {
        val marginRows = (SAFE_MARGIN_UNITS / cell).toInt().coerceAtLeast(1)
        val rows = blocked.indices
        val range = if (top) 0 until min(marginRows, blocked.size) else
            max(blocked.size - marginRows, 0) until blocked.size
        for (y in range) {
            for (x in blocked[y].indices) {
                blocked[y][x] = false
            }
        }
    }

    private fun hasPath(blocked: Array<BooleanArray>): Boolean {
        val rows = blocked.size
        val cols = blocked[0].size
        val seen = Array(rows) { BooleanArray(cols) }
        val queueX = IntArray(rows * cols)
        val queueY = IntArray(rows * cols)
        var head = 0
        var tail = 0

        for (x in 0 until cols) {
            if (!blocked[0][x]) {
                seen[0][x] = true
                queueX[tail] = x
                queueY[tail] = 0
                tail++
            }
        }

        while (head < tail) {
            val x = queueX[head]
            val y = queueY[head]
            head++
            if (y == rows - 1) return true

            tail = visit(x, y + 1, blocked, seen, queueX, queueY, tail)
            tail = visit(x - 1, y, blocked, seen, queueX, queueY, tail)
            tail = visit(x + 1, y, blocked, seen, queueX, queueY, tail)
        }
        return false
    }

    private fun visit(
        x: Int,
        y: Int,
        blocked: Array<BooleanArray>,
        seen: Array<BooleanArray>,
        queueX: IntArray,
        queueY: IntArray,
        tail: Int
    ): Int {
        if (x !in 0 until blocked[0].size || y !in blocked.indices) return tail
        if (blocked[y][x] || seen[y][x]) return tail
        seen[y][x] = true
        queueX[tail] = x
        queueY[tail] = y
        return tail + 1
    }

    private fun markCapsule(
        blocked: Array<BooleanArray>,
        ax: Float,
        ay: Float,
        bx: Float,
        by: Float,
        radius: Float,
        cell: Float
    ) {
        val minX = ((min(ax, bx) - radius) / cell).toInt().coerceAtLeast(0)
        val maxX = ((max(ax, bx) + radius) / cell).toInt().coerceAtMost(blocked[0].size - 1)
        val minY = ((min(ay, by) - radius) / cell).toInt().coerceAtLeast(0)
        val maxY = ((max(ay, by) + radius) / cell).toInt().coerceAtMost(blocked.size - 1)
        for (y in minY..maxY) {
            val py = y * cell + cell * 0.5f
            for (x in minX..maxX) {
                val px = x * cell + cell * 0.5f
                if (distanceToSegment(px, py, ax, ay, bx, by) <= radius) {
                    blocked[y][x] = true
                }
            }
        }
    }

    private fun markTriangle(
        blocked: Array<BooleanArray>,
        spike: Spike,
        inflation: Float,
        cell: Float
    ) {
        val minX = ((minOf(spike.ax, spike.bx, spike.cx) - inflation) / cell).toInt().coerceAtLeast(0)
        val maxX = ((maxOf(spike.ax, spike.bx, spike.cx) + inflation) / cell).toInt().coerceAtMost(blocked[0].size - 1)
        val minY = ((minOf(spike.ay, spike.by, spike.cy) - inflation) / cell).toInt().coerceAtLeast(0)
        val maxY = ((maxOf(spike.ay, spike.by, spike.cy) + inflation) / cell).toInt().coerceAtMost(blocked.size - 1)
        for (y in minY..maxY) {
            val py = y * cell + cell * 0.5f
            for (x in minX..maxX) {
                val px = x * cell + cell * 0.5f
                if (pointInsideExpandedTriangle(px, py, spike, inflation)) blocked[y][x] = true
            }
        }
    }

    private fun pointInsideExpandedTriangle(px: Float, py: Float, s: Spike, inflation: Float): Boolean {
        if (distanceToSegment(px, py, s.ax, s.ay, s.bx, s.by) <= inflation) return true
        if (distanceToSegment(px, py, s.bx, s.by, s.cx, s.cy) <= inflation) return true
        if (distanceToSegment(px, py, s.cx, s.cy, s.ax, s.ay) <= inflation) return true
        return pointInTriangle(px, py, s.ax, s.ay, s.bx, s.by, s.cx, s.cy)
    }

    private fun pointInTriangle(
        px: Float,
        py: Float,
        ax: Float,
        ay: Float,
        bx: Float,
        by: Float,
        cx: Float,
        cy: Float
    ): Boolean {
        val d1 = cross(ax, ay, bx, by, px, py)
        val d2 = cross(bx, by, cx, cy, px, py)
        val d3 = cross(cx, cy, ax, ay, px, py)
        val hasNeg = d1 < -EPS || d2 < -EPS || d3 < -EPS
        val hasPos = d1 > EPS || d2 > EPS || d3 > EPS
        return !(hasNeg && hasPos)
    }

    private fun cross(ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float): Float =
        (bx - ax) * (cy - ay) - (by - ay) * (cx - ax)

    private fun distanceToSegment(
        px: Float,
        py: Float,
        ax: Float,
        ay: Float,
        bx: Float,
        by: Float
    ): Float {
        val abx = bx - ax
        val aby = by - ay
        val lenSq = abx * abx + aby * aby
        val t = if (lenSq <= EPS) 0f else (((px - ax) * abx + (py - ay) * aby) / lenSq).coerceIn(0f, 1f)
        val dx = px - (ax + abx * t)
        val dy = py - (ay + aby * t)
        return sqrt(dx * dx + dy * dy)
    }

    private const val EPS = 1e-6f
    private const val SAFE_MARGIN_UNITS = 6f
}

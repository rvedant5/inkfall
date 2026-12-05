package com.rv.inkfall.world

import com.rv.inkfall.GameConfig
import com.rv.inkfall.physics.Segment
import com.rv.inkfall.physics.Triangle
import kotlin.math.max

/** Deterministic endless generator: same seed => same course. */
class WorldGenerator(seed: Long) {

    private val rng = XorShift32(seed.toInt().let { if (it == 0) 1 else it })
    private val chunks = mutableListOf<Chunk>()
    private var nextTop = 0f
    private var lastTemplateId = -1

    fun reset() {
        chunks.clear()
        nextTop = 0f
        lastTemplateId = -1
    }

    fun ensureAhead(cameraY: Float, viewHeight: Float) {
        if (chunks.isEmpty()) {
            append(ChunkTemplates.start, mirrored = false)
        }
        val targetBottom = cameraY + viewHeight * (1f + GameConfig.GENERATE_AHEAD_FACTOR)
        while (nextTop < targetBottom) {
            val tier = tierForDepth(nextTop)
            val pool = ChunkTemplates.forTier(tier).filter { it.id != lastTemplateId }
            val candidates = if (pool.isEmpty()) ChunkTemplates.forTier(tier) else pool
            val template = candidates[rng.nextInt(candidates.size)]
            val mirrored = rng.nextBoolean()
            append(template, mirrored)
            lastTemplateId = template.id
        }
    }

    fun cullAbove(cameraY: Float) {
        val limit = cameraY - GameConfig.CULL_MARGIN
        chunks.removeAll { it.bottom < limit }
    }

    fun activeChunks(): List<Chunk> = chunks

    fun ledgeSegments(): List<Segment> {
        val out = ArrayList<Segment>(chunks.size * 2)
        for (chunk in chunks) out += chunk.ledgeSegments()
        return out
    }

    fun spikes(): List<Triangle> {
        val out = ArrayList<Triangle>(chunks.size * 3)
        for (chunk in chunks) out += chunk.spikes()
        return out
    }

    private fun append(template: ChunkTemplate, mirrored: Boolean) {
        chunks += Chunk(template, nextTop, mirrored)
        nextTop += GameConfig.CHUNK_HEIGHT
    }

    private fun tierForDepth(depth: Float): Int = when {
        depth >= GameConfig.TIER3_DEPTH -> 3
        depth >= GameConfig.TIER2_DEPTH -> 2
        else -> 1
    }
}

/** Small local RNG so generation is identical on every device/JVM. */
private class XorShift32(private var state: Int) {
    fun nextInt(): Int {
        var x = state
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        state = x
        return x
    }

    fun nextInt(bound: Int): Int {
        val value = nextInt() and Int.MAX_VALUE
        return value % max(1, bound)
    }

    fun nextBoolean(): Boolean = (nextInt() and 1) == 0
}

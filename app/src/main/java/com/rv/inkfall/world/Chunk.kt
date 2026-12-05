package com.rv.inkfall.world

import com.rv.inkfall.GameConfig
import com.rv.inkfall.physics.Segment

/** A spawned chunk instance in world coordinates. */
class Chunk(
    val template: ChunkTemplate,
    val y: Float,
    val mirrored: Boolean
) {
    val top: Float get() = y
    val bottom: Float get() = y + GameConfig.CHUNK_HEIGHT

    fun ledgeSegments(): List<Segment> = template.segmentWorldObjects(y, mirrored)

    fun spikes() = template.spikeWorldObjects(y, mirrored)
}

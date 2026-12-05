package com.rv.inkfall.world

import com.rv.inkfall.GameConfig

/** One hand-designed chunk template in local coordinates (y 0..CHUNK_HEIGHT). */
data class ChunkTemplate(
    val id: Int,
    val tier: Int,
    val ledges: List<Ledge> = emptyList(),
    val spikes: List<Spike> = emptyList()
) {
    fun mirrored(): ChunkTemplate =
        ChunkTemplate(
            id = id,
            tier = tier,
            ledges = ledges.map { it.mirrored() },
            spikes = spikes.map { it.mirrored() }
        )

    fun segmentWorldObjects(yOffset: Float, mirrorX: Boolean) =
        ledges.map { it.toSegment(yOffset, mirrorX) }

    fun spikeWorldObjects(yOffset: Float, mirrorX: Boolean) =
        spikes.map { it.toTriangle(yOffset, mirrorX) }
}

object ChunkTemplates {

    private val all: List<ChunkTemplate> = listOf(
        // Tier 1: easy, wide open.
        ChunkTemplate(
            id = 1,
            tier = 1,
            ledges = listOf(Ledge(20f, 30f, 80f, 30f))
        ),
        ChunkTemplate(
            id = 2,
            tier = 1,
            ledges = listOf(Ledge(0f, 32f, 45f, 32f)),
            spikes = listOf(spikeUp(90f, 52f))
        ),
        ChunkTemplate(
            id = 3,
            tier = 1,
            ledges = listOf(Ledge(55f, 34f, 100f, 34f)),
            spikes = listOf(spikeDown(10f, 12f))
        ),
        // Tier 2: medium, clear side gaps.
        ChunkTemplate(
            id = 4,
            tier = 2,
            ledges = listOf(Ledge(0f, 30f, 35f, 30f), Ledge(65f, 42f, 100f, 42f)),
            spikes = listOf(spikeDown(10f, 12f), spikeDown(22f, 12f))
        ),
        ChunkTemplate(
            id = 5,
            tier = 2,
            ledges = listOf(Ledge(30f, 34f, 70f, 34f)),
            spikes = listOf(spikeUp(15f, 52f), spikeDown(85f, 12f))
        ),
        ChunkTemplate(
            id = 6,
            tier = 2,
            ledges = listOf(Ledge(10f, 40f, 55f, 36f)),
            spikes = listOf(spikeUp(85f, 52f))
        ),
        // Tier 3: harder but still passable (wide gaps).
        ChunkTemplate(
            id = 7,
            tier = 3,
            ledges = listOf(Ledge(0f, 28f, 40f, 32f), Ledge(60f, 32f, 100f, 28f)),
            spikes = listOf(spikeUp(50f, 52f))
        ),
        ChunkTemplate(
            id = 8,
            tier = 3,
            ledges = listOf(Ledge(20f, 24f, 60f, 24f), Ledge(40f, 44f, 80f, 44f)),
            spikes = listOf(spikeDown(90f, 12f))
        )
    )

    val start: ChunkTemplate = ChunkTemplate(id = 0, tier = 0)

    fun all(): List<ChunkTemplate> = all

    fun forTier(maxTier: Int): List<ChunkTemplate> = all.filter { it.tier <= maxTier }

    private fun spikeUp(centerX: Float, tipY: Float): Spike {
        val half = GameConfig.SPIKE_HALF_WIDTH
        val height = GameConfig.SPIKE_HEIGHT
        return Spike(
            centerX - half,
            tipY,
            centerX + half,
            tipY,
            centerX,
            tipY - height
        )
    }

    private fun spikeDown(centerX: Float, tipY: Float): Spike {
        val half = GameConfig.SPIKE_HALF_WIDTH
        val height = GameConfig.SPIKE_HEIGHT
        return Spike(
            centerX - half,
            tipY,
            centerX + half,
            tipY,
            centerX,
            tipY + height
        )
    }
}

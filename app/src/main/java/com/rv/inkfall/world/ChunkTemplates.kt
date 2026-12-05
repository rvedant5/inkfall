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
        // Tier 1 (gentle): 2-3 tilted ledges, 1 spike. Wide gaps for 3-diameter clearance.
        ChunkTemplate(
            id = 1, tier = 1,
            ledges = listOf(
                Ledge(10f, 18f, 55f, 34f),
                Ledge(90f, 42f, 45f, 54f)
            ),
            spikes = listOf(spikeUp(15f, 52f))
        ),
        ChunkTemplate(
            id = 2, tier = 1,
            ledges = listOf(
                Ledge(90f, 16f, 45f, 32f),
                Ledge(10f, 40f, 55f, 54f)
            ),
            spikes = listOf(spikeDown(85f, 12f))
        ),
        ChunkTemplate(
            id = 3, tier = 1,
            ledges = listOf(
                Ledge(10f, 16f, 50f, 30f),
                Ledge(90f, 34f, 50f, 48f)
            ),
            spikes = listOf(spikeUp(85f, 52f))
        ),
        ChunkTemplate(
            id = 4, tier = 1,
            ledges = listOf(
                Ledge(90f, 16f, 50f, 30f),
                Ledge(10f, 36f, 50f, 50f)
            ),
            spikes = listOf(spikeDown(15f, 12f))
        ),
        // Tier 2: 3 ledges, 2 spikes.
        ChunkTemplate(
            id = 5, tier = 2,
            ledges = listOf(
                Ledge(10f, 14f, 45f, 26f),
                Ledge(90f, 28f, 55f, 40f),
                Ledge(10f, 42f, 45f, 54f)
            ),
            spikes = listOf(spikeDown(85f, 12f), spikeUp(85f, 52f))
        ),
        ChunkTemplate(
            id = 6, tier = 2,
            ledges = listOf(
                Ledge(90f, 14f, 55f, 26f),
                Ledge(10f, 28f, 45f, 40f),
                Ledge(90f, 42f, 55f, 54f)
            ),
            spikes = listOf(spikeUp(15f, 52f), spikeDown(15f, 12f))
        ),
        ChunkTemplate(
            id = 7, tier = 2,
            ledges = listOf(
                Ledge(10f, 14f, 45f, 26f),
                Ledge(90f, 28f, 55f, 40f),
                Ledge(10f, 42f, 45f, 54f)
            ),
            spikes = listOf(spikeDown(15f, 12f), spikeUp(85f, 52f))
        ),
        ChunkTemplate(
            id = 8, tier = 2,
            ledges = listOf(
                Ledge(90f, 14f, 55f, 26f),
                Ledge(10f, 30f, 45f, 42f),
                Ledge(90f, 42f, 55f, 54f)
            ),
            spikes = listOf(spikeUp(15f, 52f), spikeDown(85f, 12f))
        ),
        // Tier 3: 3 ledges, 2-3 spikes.
        ChunkTemplate(
            id = 9, tier = 3,
            ledges = listOf(
                Ledge(10f, 12f, 45f, 24f),
                Ledge(90f, 28f, 55f, 40f),
                Ledge(10f, 42f, 45f, 54f)
            ),
            spikes = listOf(spikeDown(85f, 12f), spikeUp(85f, 52f), spikeDown(50f, 12f))
        ),
        ChunkTemplate(
            id = 10, tier = 3,
            ledges = listOf(
                Ledge(90f, 12f, 55f, 24f),
                Ledge(10f, 28f, 45f, 40f),
                Ledge(90f, 42f, 55f, 54f)
            ),
            spikes = listOf(spikeDown(15f, 12f), spikeUp(15f, 52f), spikeUp(85f, 52f))
        ),
        ChunkTemplate(
            id = 11, tier = 3,
            ledges = listOf(
                Ledge(10f, 12f, 45f, 24f),
                Ledge(90f, 26f, 55f, 38f),
                Ledge(10f, 42f, 45f, 54f)
            ),
            spikes = listOf(spikeUp(85f, 52f), spikeDown(15f, 12f), spikeDown(85f, 12f))
        ),
        ChunkTemplate(
            id = 12, tier = 3,
            ledges = listOf(
                Ledge(90f, 12f, 55f, 24f),
                Ledge(10f, 28f, 45f, 40f),
                Ledge(90f, 42f, 55f, 54f)
            ),
            spikes = listOf(spikeDown(85f, 12f), spikeUp(15f, 52f), spikeDown(50f, 12f))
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

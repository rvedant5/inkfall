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
        // Tier 1 (gentle): 3-4 ledges, 1-2 spikes.
        ChunkTemplate(
            id = 1, tier = 1,
            ledges = listOf(
                Ledge(10f, 16f, 40f, 26f),   // down-right
                Ledge(70f, 28f, 40f, 38f),   // down-left
                Ledge(15f, 42f, 45f, 52f)    // down-right
            ),
            spikes = listOf(spikeUp(85f, 52f))
        ),
        ChunkTemplate(
            id = 2, tier = 1,
            ledges = listOf(
                Ledge(60f, 14f, 30f, 24f),
                Ledge(20f, 30f, 50f, 40f),
                Ledge(75f, 40f, 45f, 50f)
            ),
            spikes = listOf(spikeDown(15f, 12f), spikeUp(80f, 52f))
        ),
        ChunkTemplate(
            id = 3, tier = 1,
            ledges = listOf(
                Ledge(15f, 14f, 45f, 24f),
                Ledge(85f, 26f, 55f, 36f),
                Ledge(10f, 38f, 40f, 48f),
                Ledge(70f, 44f, 45f, 52f)
            ),
            spikes = listOf(spikeUp(90f, 52f))
        ),
        ChunkTemplate(
            id = 4, tier = 1,
            ledges = listOf(
                Ledge(75f, 14f, 45f, 24f),
                Ledge(10f, 28f, 40f, 38f),
                Ledge(60f, 40f, 35f, 50f)
            ),
            spikes = listOf(spikeDown(85f, 12f))
        ),
        // Tier 2: 3-4 ledges, 2-3 spikes.
        ChunkTemplate(
            id = 5, tier = 2,
            ledges = listOf(
                Ledge(10f, 14f, 38f, 24f),
                Ledge(72f, 24f, 44f, 34f),
                Ledge(18f, 36f, 46f, 46f),
                Ledge(80f, 44f, 52f, 52f)
            ),
            spikes = listOf(spikeDown(90f, 12f), spikeUp(10f, 52f), spikeUp(50f, 52f))
        ),
        ChunkTemplate(
            id = 6, tier = 2,
            ledges = listOf(
                Ledge(65f, 14f, 35f, 24f),
                Ledge(15f, 28f, 45f, 38f),
                Ledge(85f, 36f, 55f, 46f),
                Ledge(20f, 44f, 50f, 52f)
            ),
            spikes = listOf(spikeUp(90f, 52f), spikeDown(10f, 12f))
        ),
        ChunkTemplate(
            id = 7, tier = 2,
            ledges = listOf(
                Ledge(20f, 16f, 50f, 26f),
                Ledge(80f, 28f, 50f, 38f),
                Ledge(15f, 42f, 45f, 52f)
            ),
            spikes = listOf(spikeDown(15f, 12f), spikeDown(22f, 12f), spikeUp(82f, 52f))
        ),
        ChunkTemplate(
            id = 8, tier = 2,
            ledges = listOf(
                Ledge(70f, 16f, 40f, 26f),
                Ledge(15f, 30f, 45f, 40f),
                Ledge(85f, 40f, 55f, 50f)
            ),
            spikes = listOf(spikeUp(12f, 52f), spikeDown(88f, 12f), spikeUp(50f, 52f))
        ),
        // Tier 3: 4-5 ledges, 3-4 spikes.
        ChunkTemplate(
            id = 9, tier = 3,
            ledges = listOf(
                Ledge(10f, 12f, 36f, 22f),
                Ledge(62f, 20f, 38f, 30f),
                Ledge(12f, 30f, 38f, 40f),
                Ledge(78f, 38f, 52f, 48f),
                Ledge(20f, 46f, 46f, 54f)
            ),
            spikes = listOf(spikeDown(85f, 12f), spikeUp(90f, 52f), spikeDown(50f, 12f))
        ),
        ChunkTemplate(
            id = 10, tier = 3,
            ledges = listOf(
                Ledge(75f, 12f, 48f, 22f),
                Ledge(20f, 22f, 46f, 32f),
                Ledge(82f, 30f, 56f, 40f),
                Ledge(14f, 40f, 40f, 50f)
            ),
            spikes = listOf(spikeDown(12f, 12f), spikeUp(88f, 52f), spikeUp(55f, 52f), spikeDown(60f, 12f))
        ),
        ChunkTemplate(
            id = 11, tier = 3,
            ledges = listOf(
                Ledge(15f, 14f, 42f, 24f),
                Ledge(70f, 22f, 44f, 32f),
                Ledge(18f, 34f, 46f, 44f),
                Ledge(78f, 42f, 52f, 52f)
            ),
            spikes = listOf(spikeUp(10f, 52f), spikeDown(90f, 12f), spikeUp(50f, 52f))
        ),
        ChunkTemplate(
            id = 12, tier = 3,
            ledges = listOf(
                Ledge(65f, 14f, 38f, 24f),
                Ledge(12f, 24f, 40f, 34f),
                Ledge(80f, 34f, 54f, 44f),
                Ledge(25f, 44f, 52f, 54f)
            ),
            spikes = listOf(spikeDown(88f, 12f), spikeUp(12f, 52f), spikeDown(50f, 12f), spikeUp(90f, 52f))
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

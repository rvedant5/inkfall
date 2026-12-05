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
        ChunkTemplate(
            id = 1,
            tier = 1,
            ledges = listOf(
                Ledge(18f, 24f, 58f, 24f),
                Ledge(48f, 44f, 84f, 44f)
            )
        ),
        ChunkTemplate(
            id = 2,
            tier = 1,
            ledges = listOf(Ledge(28f, 34f, 72f, 38f)),
            spikes = listOf(spikeUp(90f, 52f))
        ),
        ChunkTemplate(
            id = 3,
            tier = 1,
            ledges = listOf(Ledge(10f, 42f, 72f, 42f)),
            spikes = listOf(spikeDown(86f, 18f))
        ),
        ChunkTemplate(
            id = 4,
            tier = 2,
            ledges = listOf(
                Ledge(8f, 24f, 36f, 24f),
                Ledge(64f, 44f, 92f, 44f)
            ),
            spikes = listOf(
                spikeDown(8f, 18f),
                spikeDown(22f, 18f),
                spikeUp(78f, 52f),
                spikeUp(92f, 52f)
            )
        ),
        ChunkTemplate(
            id = 5,
            tier = 2,
            ledges = listOf(Ledge(30f, 44f, 70f, 44f)),
            spikes = listOf(
                spikeDown(50f, 18f),
                spikeUp(36f, 52f),
                spikeUp(64f, 52f)
            )
        ),
        ChunkTemplate(
            id = 6,
            tier = 2,
            ledges = listOf(
                Ledge(10f, 24f, 42f, 30f),
                Ledge(58f, 36f, 90f, 42f)
            ),
            spikes = listOf(spikeUp(50f, 52f))
        ),
        ChunkTemplate(
            id = 7,
            tier = 3,
            ledges = listOf(
                Ledge(14f, 22f, 62f, 28f),
                Ledge(46f, 42f, 86f, 36f)
            ),
            spikes = listOf(spikeDown(86f, 18f))
        ),
        ChunkTemplate(
            id = 8,
            tier = 3,
            ledges = listOf(
                Ledge(8f, 38f, 42f, 38f),
                Ledge(58f, 38f, 92f, 38f)
            ),
            spikes = listOf(spikeDown(50f, 18f), spikeUp(50f, 52f))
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

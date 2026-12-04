package com.rv.inkfall.game

import com.rv.inkfall.GameConfig
import com.rv.inkfall.physics.Ball
import com.rv.inkfall.physics.Segment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StrokeManagerTest {

    private fun segmentAt(y: Float) = Segment(10f, y, 90f, y)

    @Test
    fun oldestStrokeIsDroppedWhenLimitIsReached() {
        val manager = StrokeManager()
        val ball = Ball(50f, 500f)

        for (i in 0 until GameConfig.MAX_LIVE_STROKES + 1) {
            assertTrue(manager.addStroke(listOf(segmentAt(i * 10f)), ball))
        }

        assertEquals(GameConfig.MAX_LIVE_STROKES, manager.strokeCount)
        assertEquals(10f, manager.liveStrokes.first().segments.first().ay, 0f)
        assertEquals(GameConfig.MAX_LIVE_STROKES, manager.currentSegments().size)
    }

    @Test
    fun strokesExpireAfterLifetime() {
        val manager = StrokeManager()
        manager.addStroke(listOf(segmentAt(20f)), Ball(50f, 500f))

        manager.update(GameConfig.STROKE_LIFETIME * 0.8f)
        assertEquals(1, manager.strokeCount)

        manager.update(GameConfig.STROKE_LIFETIME * 0.5f)
        assertEquals(0, manager.strokeCount)
    }

    @Test
    fun alphaOnlyFadesInTheLastFadeSeconds() {
        val stroke = LiveStroke(listOf(segmentAt(20f)))

        assertEquals(1f, stroke.alpha, 0.001f)

        stroke.age = GameConfig.STROKE_LIFETIME - GameConfig.STROKE_FADE_SECONDS
        assertEquals(1f, stroke.alpha, 0.001f)

        stroke.age = GameConfig.STROKE_LIFETIME - GameConfig.STROKE_FADE_SECONDS / 2f
        assertEquals(0.5f, stroke.alpha, 0.001f)

        stroke.age = GameConfig.STROKE_LIFETIME
        assertEquals(0f, stroke.alpha, 0.001f)
    }

    @Test
    fun strokeOverlappingBallIsRejected() {
        val manager = StrokeManager()
        val ball = Ball(50f, 50f)

        assertFalse(manager.addStroke(listOf(Segment(40f, 50f, 60f, 50f)), ball))
        assertTrue(manager.addStroke(listOf(Segment(10f, 10f, 20f, 10f)), ball))
    }

    @Test
    fun overlappingSegmentsAreClippedFromMixedStroke() {
        val manager = StrokeManager()
        val ball = Ball(50f, 50f)

        val accepted = manager.addStroke(
            listOf(
                Segment(40f, 50f, 60f, 50f),
                Segment(10f, 10f, 20f, 10f)
            ),
            ball
        )

        assertTrue(accepted)
        assertEquals(1, manager.currentSegments().size)
        assertEquals(10f, manager.currentSegments().first().ay, 0f)
    }

    @Test
    fun clearRemovesEverything() {
        val manager = StrokeManager()
        manager.addStroke(listOf(segmentAt(20f)), Ball(50f, 500f))

        manager.clear()

        assertEquals(0, manager.strokeCount)
        assertTrue(manager.currentSegments().isEmpty())
    }
}

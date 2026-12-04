package com.rv.inkfall.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StrokeBuilderTest {

    @Test
    fun straightLineCollapsesToSingleSegment() {
        val builder = StrokeBuilder()
        builder.begin(0f, 0f)
        for (x in 1..10) {
            builder.addPoint(x.toFloat(), 0f)
        }

        val segments = builder.segments()

        assertEquals(1, segments.size)
        assertEquals(0f, segments[0].ax, 0f)
        assertEquals(10f, segments[0].bx, 0f)
    }

    @Test
    fun nearCollinearPointsAreRemovedButEndpointsStay() {
        val builder = StrokeBuilder()
        builder.begin(0f, 0f)
        builder.addPoint(1f, 0.2f)
        builder.addPoint(2f, -0.1f)
        builder.addPoint(3f, 0f)

        val segments = builder.segments()

        assertEquals(1, segments.size)
        assertEquals(0f, segments[0].ax, 0f)
        assertEquals(0f, segments[0].ay, 0f)
        assertEquals(3f, segments[0].bx, 0f)
        assertEquals(0f, segments[0].by, 0f)
    }

    @Test
    fun incrementalUpdatesExposeLiveSegments() {
        val builder = StrokeBuilder()
        builder.begin(0f, 0f)
        assertEquals(0, builder.segments().size)

        val first = builder.addPoint(2f, 0f)
        assertEquals(2f, first, 0.001f)
        assertEquals(1, builder.segments().size)

        builder.addPoint(2f, 2f)
        assertEquals(2, builder.segments().size)
        assertEquals(2f, builder.segments().last().bx, 0.001f)
        assertEquals(2f, builder.segments().last().by, 0.001f)

        builder.addPoint(4f, 2f)
        assertEquals(4f, builder.segments().last().bx, 0.001f)
        assertEquals(2f, builder.segments().last().by, 0.001f)
    }

    @Test
    fun pointsCloserThanMinimumSpacingAreDropped() {
        val builder = StrokeBuilder()
        builder.begin(0f, 0f)

        val dropped = builder.addPoint(0.3f, 0f)
        assertEquals(0f, dropped, 0f)
        assertEquals(1, builder.pointCount)

        val accepted = builder.addPoint(1f, 0f)
        assertTrue(accepted > 0f)
        assertEquals(2, builder.pointCount)
    }

    @Test
    fun distanceToLastIsZeroBeforeFirstPoint() {
        val builder = StrokeBuilder()
        assertEquals(0f, builder.distanceToLast(5f, 5f), 0f)
    }
}

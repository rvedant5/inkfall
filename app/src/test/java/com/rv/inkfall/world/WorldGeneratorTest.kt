package com.rv.inkfall.world

import com.rv.inkfall.GameConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldGeneratorTest {

    @Test
    fun deterministicPerSeed() {
        val a = WorldGenerator(1234L)
        val b = WorldGenerator(1234L)
        a.ensureAhead(0f, 180f)
        b.ensureAhead(0f, 180f)
        assertEquals(a.activeChunks().map { it.template.id to it.mirrored }, b.activeChunks().map { it.template.id to it.mirrored })
        assertEquals(a.activeChunks().map { it.y }, b.activeChunks().map { it.y })
    }

    @Test
    fun differentSeedsDiffer() {
        val a = WorldGenerator(1L)
        val b = WorldGenerator(2L)
        a.ensureAhead(0f, 600f)
        b.ensureAhead(0f, 600f)
        assertNotEquals(a.activeChunks().map { it.template.id to it.mirrored }, b.activeChunks().map { it.template.id to it.mirrored })
    }

    @Test
    fun noBackToBackTemplateRepeatAndContiguous() {
        val gen = WorldGenerator(77L)
        gen.ensureAhead(0f, 1000f)
        val chunks = gen.activeChunks()
        assertTrue(chunks.isNotEmpty())
        for (i in 0 until chunks.size - 1) {
            assertEquals(chunks[i].bottom, chunks[i + 1].top, 0.001f)
            if (chunks[i].template.id != 0 && chunks[i + 1].template.id != 0) {
                assertTrue("repeat at $i", chunks[i].template.id != chunks[i + 1].template.id)
            }
        }
    }

    @Test
    fun cullRemovesOnlyAboveView() {
        val gen = WorldGenerator(9L)
        gen.ensureAhead(0f, 240f)
        val before = gen.activeChunks().size
        gen.cullAbove(500f)
        val after = gen.activeChunks()
        assertTrue(after.size < before)
        assertTrue(after.all { it.bottom >= 500f - GameConfig.CULL_MARGIN })
    }

    @Test
    fun firstChunkIsEmptyStart() {
        val gen = WorldGenerator(5L)
        gen.ensureAhead(0f, 200f)
        val first = gen.activeChunks().first()
        assertEquals(0, first.template.id)
        assertTrue(first.template.spikes.isEmpty())
        assertTrue(first.template.ledges.isEmpty())
    }

    @Test
    fun ballDroppedInStartZoneStaysFiniteOverLongRun() {
        val gen = WorldGenerator(42L)
        val ball = com.rv.inkfall.physics.Ball(GameConfig.BALL_START_X, GameConfig.BALL_START_Y)
        val world = com.rv.inkfall.physics.PhysicsWorld(ball)
        val dt = 1f / GameConfig.PHYSICS_HZ
        var cameraY = 0f
        val viewHeight = 180f
        gen.ensureAhead(cameraY, viewHeight)
        repeat(6000) {
            gen.ensureAhead(cameraY, viewHeight)
            gen.cullAbove(cameraY)
            world.staticSegments.clear()
            world.staticSegments.addAll(gen.ledgeSegments())
            world.segments.clear()
            world.step(dt)
            cameraY = maxOf(cameraY, ball.y - viewHeight * GameConfig.CAMERA_BALL_SCREEN_FRACTION)
            assertTrue(ball.x.isFinite() && ball.y.isFinite())
            assertTrue(ball.vx.isFinite() && ball.vy.isFinite())
            assertTrue(ball.x >= 0f && ball.x <= GameConfig.WORLD_WIDTH)
        }
    }
}

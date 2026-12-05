package com.rv.inkfall.game

import com.rv.inkfall.GameConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

class AntiStallTest {

    @Test
    fun antiStallPopsRestingBall() {
        val engine = GameEngine(1L)
        engine.start(180f, 1L)
        engine.world.ball.x = 50f
        engine.world.ball.y = 30f
        engine.world.ball.vx = 0f
        engine.world.ball.vy = 0f

        val dt = 1f / GameConfig.PHYSICS_HZ
        // simulate just under threshold: no pop
        repeat((GameConfig.STALL_SECONDS * GameConfig.PHYSICS_HZ).toInt() - 2) {
            engine.applyAntiStall(dt, drawing = false)
        }
        assertEquals(0f, engine.world.ball.vy, 0.001f)

        // cross threshold
        repeat(4) { engine.applyAntiStall(dt, drawing = false) }
        assertTrue(engine.world.ball.vy > 0f) // nudged downward to unstick
        assertTrue(abs(engine.world.ball.vx) > 0f)
        assertEquals(0f, engine.stallSeconds, 0.001f)
    }

    @Test
    fun drawingSuppressesAntiStall() {
        val engine = GameEngine(1L)
        engine.start(180f, 1L)
        engine.world.ball.vx = 0f
        engine.world.ball.vy = 0f
        val dt = 1f / GameConfig.PHYSICS_HZ
        repeat((2f * GameConfig.PHYSICS_HZ).toInt()) {
            engine.applyAntiStall(dt, drawing = true)
        }
        assertEquals(0f, engine.world.ball.vy, 0.001f)
        assertEquals(0f, engine.stallSeconds, 0.001f)
    }

    @Test
    fun movingBallDoesNotAccumulateStall() {
        val engine = GameEngine(1L)
        engine.start(180f, 1L)
        engine.world.ball.vx = 0f
        engine.world.ball.vy = 30f
        val dt = 1f / GameConfig.PHYSICS_HZ
        repeat((2f * GameConfig.PHYSICS_HZ).toInt()) {
            engine.applyAntiStall(dt, drawing = false)
        }
        assertEquals(0f, engine.stallSeconds, 0.001f)
        assertEquals(30f, engine.world.ball.vy, 0.001f)
    }

    @Test
    fun normalRunNeverStaysStalledMoreThanTwoSeconds() {
        val engine = GameEngine(99L)
        engine.start(180f, 99L)

        val dt = 1f / GameConfig.PHYSICS_HZ
        var stalledFor = 0f
        var maxStalledFor = 0f
        var minY = engine.world.ball.y
        var maxY = engine.world.ball.y
        repeat((10f * GameConfig.PHYSICS_HZ).toInt()) {
            if (engine.phase != GamePhase.PLAYING) {
                // death is fine; restart to keep measuring stall behavior
                engine.restart(180f, 99L)
            }
            engine.step(dt, 180f, 0f, drawing = false)
            val speed = sqrt(engine.world.ball.vx * engine.world.ball.vx + engine.world.ball.vy * engine.world.ball.vy)
            if (speed < GameConfig.STALL_SPEED) stalledFor += dt else stalledFor = 0f
            if (stalledFor > maxStalledFor) maxStalledFor = stalledFor
            if (engine.world.ball.y < minY) minY = engine.world.ball.y
            if (engine.world.ball.y > maxY) maxY = engine.world.ball.y
        }
        assertTrue("max stalled window was $maxStalledFor", maxStalledFor < 2.0f)
        assertTrue("ball did not move: minY=$minY maxY=$maxY", maxY > minY + 5f)
    }
}

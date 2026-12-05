package com.rv.inkfall.game

import com.rv.inkfall.GameConfig
import com.rv.inkfall.input.InkMeter
import com.rv.inkfall.input.StrokeBuilder
import com.rv.inkfall.physics.Ball
import com.rv.inkfall.physics.Collision
import com.rv.inkfall.physics.PhysicsWorld
import com.rv.inkfall.world.WorldGenerator
import kotlin.math.sqrt
import kotlin.random.Random

enum class GamePhase { PLAYING, DEAD }

class GameEngine(initialSeed: Long = Random.nextLong()) {

    val world = PhysicsWorld(Ball(GameConfig.BALL_START_X, GameConfig.BALL_START_Y))
    val ink = InkMeter()
    val strokes = StrokeManager()
    val builder = StrokeBuilder()
    var generator: WorldGenerator = WorldGenerator(initialSeed)
        private set

    var phase: GamePhase = GamePhase.PLAYING
        private set

    var depthMeters: Int = 0
        private set

    internal var stallSeconds: Float = 0f

    fun start(viewHeight: Float, seed: Long = Random.nextLong()) {
        generator = WorldGenerator(seed)
        phase = GamePhase.PLAYING
        resetBall()
        ink.reset()
        strokes.clear()
        builder.clear()
        stallSeconds = 0f
        generator.ensureAhead(0f, viewHeight)
        syncStaticWorld()
        updateDepth()
    }

    fun step(dt: Float, viewHeight: Float, cameraY: Float = 0f, drawing: Boolean = false) {
        if (phase != GamePhase.PLAYING) return

        ink.regen(dt)
        strokes.update(dt)
        generator.ensureAhead(cameraY, viewHeight)
        generator.cullAbove(cameraY)
        syncStaticWorld()

        world.step(dt)
        updateDepth()
        applyAntiStall(dt, drawing)

        for (spike in generator.spikes()) {
            if (Collision.circleHitsTriangle(world.ball, spike)) {
                phase = GamePhase.DEAD
                world.ball.vx = 0f
                world.ball.vy = 0f
                return
            }
        }
    }

    internal fun applyAntiStall(dt: Float, drawing: Boolean) {
        if (drawing) {
            stallSeconds = 0f
            return
        }
        val speed = sqrt(world.ball.vx * world.ball.vx + world.ball.vy * world.ball.vy)
        if (speed < GameConfig.STALL_SPEED) {
            stallSeconds += dt
            if (stallSeconds >= GameConfig.STALL_SECONDS) {
                val pushRight = world.ball.x < GameConfig.WORLD_WIDTH * 0.5f
                val side = if (pushRight) 1f else -1f
                world.ball.vy = -GameConfig.STALL_POP_UP_SPEED
                world.ball.vx += side * GameConfig.STALL_POP_SIDE_SPEED
                stallSeconds = 0f
            }
        } else {
            stallSeconds = 0f
        }
    }

    fun restart(viewHeight: Float, seed: Long = Random.nextLong()) {
        start(viewHeight, seed)
    }

    private fun syncStaticWorld() {
        world.staticSegments.clear()
        world.staticSegments.addAll(generator.ledgeSegments())
        world.segments.clear()
        world.segments.addAll(strokes.currentSegments())
    }

    private fun resetBall() {
        world.ball.x = GameConfig.BALL_START_X
        world.ball.y = GameConfig.BALL_START_Y
        world.ball.vx = 0f
        world.ball.vy = 0f
    }

    private fun updateDepth() {
        depthMeters = (world.ball.y / GameConfig.DEPTH_UNITS_PER_METER).toInt().coerceAtLeast(0)
    }
}

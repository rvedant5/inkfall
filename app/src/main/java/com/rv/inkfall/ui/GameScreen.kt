package com.rv.inkfall.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rv.inkfall.GameConfig
import com.rv.inkfall.game.FixedTimestep
import com.rv.inkfall.physics.Ball
import com.rv.inkfall.physics.PhysicsWorld
import com.rv.inkfall.physics.Segment

/**
 * M1 placeholder screen: the real PhysicsWorld with two fixed segments.
 * The ball is drawn in world units (scaled to screen width, y down) and is
 * reset to the top once it falls below the screen.
 */
@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    var running by remember { mutableStateOf(true) }
    val world = remember { demoWorld() }
    var ballX by remember { mutableFloatStateOf(world.ball.x) }
    var ballY by remember { mutableFloatStateOf(world.ball.y) }

    val lifecycleOwner = LocalLifecycleOwner.current
    val background = MaterialTheme.colorScheme.background
    val ballColor = MaterialTheme.colorScheme.primary
    val strokeColor = MaterialTheme.colorScheme.secondary

    val timestep = remember {
        FixedTimestep(
            stepSeconds = 1.0 / GameConfig.PHYSICS_HZ,
            maxFrameSeconds = GameConfig.MAX_FRAME_SECONDS.toDouble()
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> running = true
                Lifecycle.Event.ON_PAUSE -> running = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val boundsWidth = constraints.maxWidth.toFloat()
        val boundsHeight = constraints.maxHeight.toFloat()
        val viewHeightUnits =
            if (boundsWidth > 0f) boundsHeight / (boundsWidth / GameConfig.WORLD_WIDTH) else 0f

        LaunchedEffect(running, viewHeightUnits) {
            if (!running) return@LaunchedEffect
            var lastNanos = 0L
            while (true) {
                withFrameNanos { now ->
                    if (lastNanos == 0L) {
                        lastNanos = now
                    } else {
                        val elapsed = (now - lastNanos) / NANOS_PER_SECOND
                        lastNanos = now
                        var steps = timestep.advance(elapsed)
                        while (steps > 0) {
                            world.step(timestep.stepSeconds.toFloat())
                            if (viewHeightUnits > 0f &&
                                world.ball.y - world.ball.radius > viewHeightUnits
                            ) {
                                resetDemoBall(world.ball)
                            }
                            steps--
                        }
                        ballX = world.ball.x
                        ballY = world.ball.y
                    }
                }
            }
        }

        Canvas(Modifier.fillMaxSize()) {
            drawRect(color = background)

            val scale = size.width / GameConfig.WORLD_WIDTH
            for (segment in world.segments) {
                drawLine(
                    color = strokeColor,
                    start = Offset(segment.ax * scale, segment.ay * scale),
                    end = Offset(segment.bx * scale, segment.by * scale),
                    strokeWidth = segment.thickness * scale,
                    cap = StrokeCap.Round
                )
            }

            drawCircle(
                color = ballColor,
                radius = GameConfig.BALL_RADIUS * scale,
                center = Offset(ballX * scale, ballY * scale)
            )
        }
    }
}

private fun demoWorld(): PhysicsWorld {
    val world = PhysicsWorld(
        ball = Ball(
            x = GameConfig.M1_BALL_START_X,
            y = GameConfig.M1_BALL_START_Y,
            radius = GameConfig.BALL_RADIUS
        )
    )
    world.segments += Segment(
        GameConfig.M1_DIAGONAL_AX,
        GameConfig.M1_DIAGONAL_AY,
        GameConfig.M1_DIAGONAL_BX,
        GameConfig.M1_DIAGONAL_BY
    )
    world.segments += Segment(
        GameConfig.M1_HORIZONTAL_AX,
        GameConfig.M1_HORIZONTAL_AY,
        GameConfig.M1_HORIZONTAL_BX,
        GameConfig.M1_HORIZONTAL_BY
    )
    return world
}

private fun resetDemoBall(ball: Ball) {
    ball.x = GameConfig.M1_BALL_START_X
    ball.y = GameConfig.M1_BALL_START_Y
    ball.vx = 0f
    ball.vy = 0f
}

private const val NANOS_PER_SECOND = 1_000_000_000.0

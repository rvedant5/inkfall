package com.rv.inkfall.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rv.inkfall.GameConfig
import com.rv.inkfall.R
import com.rv.inkfall.game.FixedTimestep
import com.rv.inkfall.game.LiveStroke
import com.rv.inkfall.game.StrokeManager
import com.rv.inkfall.input.InkMeter
import com.rv.inkfall.input.StrokeBuilder
import com.rv.inkfall.physics.Ball
import com.rv.inkfall.physics.PhysicsWorld
import com.rv.inkfall.physics.Segment
import com.rv.inkfall.render.Camera

/**
 * M2 sandbox: draw ink lines with one finger, watch the ball bounce off them.
 * No walls, hazards or scrolling camera yet.
 */
@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    var running by remember { mutableStateOf(true) }
    var frameTick by remember { mutableIntStateOf(0) }

    val world = remember {
        PhysicsWorld(
            Ball(GameConfig.SANDBOX_BALL_START_X, GameConfig.SANDBOX_BALL_START_Y)
        )
    }
    val ink = remember { InkMeter() }
    val strokes = remember { StrokeManager() }
    val builder = remember { StrokeBuilder() }
    val timestep = remember {
        FixedTimestep(
            stepSeconds = 1.0 / GameConfig.PHYSICS_HZ,
            maxFrameSeconds = GameConfig.MAX_FRAME_SECONDS.toDouble()
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val background = MaterialTheme.colorScheme.background
    val ballColor = MaterialTheme.colorScheme.primary
    val strokeColor = MaterialTheme.colorScheme.secondary
    val hudTrack = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
    val resetLabel = stringResource(R.string.reset)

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

    BoxWithConstraints(modifier.fillMaxSize().safeDrawingPadding()) {
        val screenWidth = constraints.maxWidth.toFloat()
        val screenHeight = constraints.maxHeight.toFloat()
        val camera = remember(screenWidth, screenHeight) {
            Camera(screenWidth, screenHeight)
        }

        LaunchedEffect(running, camera) {
            if (!running) return@LaunchedEffect
            val dt = timestep.stepSeconds.toFloat()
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
                            ink.regen(dt)
                            strokes.update(dt)
                            world.segments.clear()
                            world.segments.addAll(strokes.currentSegments())
                            world.step(dt)
                            if (camera.worldHeight > 0f &&
                                world.ball.y - world.ball.radius > camera.worldHeight
                            ) {
                                resetBall(world.ball)
                            }
                            steps--
                        }
                        frameTick++
                    }
                }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(camera) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val point = camera.screenToWorld(offset.x, offset.y)
                            builder.begin(point.x, point.y)
                            frameTick++
                        },
                        onDragEnd = {
                            commitStroke(builder, strokes, world.ball)
                            frameTick++
                        },
                        onDragCancel = {
                            builder.clear()
                            frameTick++
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val point = camera.screenToWorld(
                                change.position.x,
                                change.position.y
                            )
                            val distance = builder.distanceToLast(point.x, point.y)
                            if (distance > 0f && ink.canAfford(distance)) {
                                val added = builder.addPoint(point.x, point.y)
                                if (added > 0f) ink.spend(added)
                            }
                            frameTick++
                        }
                    )
                }
        ) {
            // Reading this state invalidates the canvas each simulated frame.
            frameTick

            drawRect(color = background)

            val scale = camera.scale
            for (stroke in strokes.liveStrokes) {
                drawStrokeSegments(
                    segments = stroke.segments,
                    color = strokeColor.copy(alpha = stroke.alpha),
                    scale = scale
                )
            }
            drawStrokeSegments(
                segments = builder.segments(),
                color = strokeColor,
                scale = scale
            )

            val radius = GameConfig.BALL_RADIUS * scale
            val center = Offset(world.ball.x * scale, world.ball.y * scale)
            drawCircle(
                color = ballColor.copy(alpha = 0.22f),
                radius = radius * GameConfig.BALL_GLOW_SCALE,
                center = center
            )
            drawCircle(color = ballColor, radius = radius, center = center)

            val margin = GameConfig.HUD_MARGIN_DP.dp.toPx()
            val barHeight = GameConfig.HUD_BAR_HEIGHT_DP.dp.toPx()
            val barWidth = size.width * GameConfig.HUD_BAR_WIDTH_FRACTION
            val corner = CornerRadius(barHeight / 2f)
            drawRoundRect(
                color = hudTrack,
                topLeft = Offset(margin, margin),
                size = Size(barWidth, barHeight),
                cornerRadius = corner
            )
            drawRoundRect(
                color = ballColor,
                topLeft = Offset(margin, margin),
                size = Size(barWidth * ink.ratio, barHeight),
                cornerRadius = corner
            )
        }

        Button(
            onClick = {
                resetSandbox(world.ball, strokes, builder)
                frameTick++
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(GameConfig.HUD_MARGIN_DP.dp)
        ) {
            Text(text = resetLabel)
        }
    }
}

private fun DrawScope.drawStrokeSegments(
    segments: List<Segment>,
    color: Color,
    scale: Float
) {
    val width = GameConfig.STROKE_VISUAL_WIDTH * scale
    for (segment in segments) {
        drawLine(
            color = color,
            start = Offset(segment.ax * scale, segment.ay * scale),
            end = Offset(segment.bx * scale, segment.by * scale),
            strokeWidth = width,
            cap = StrokeCap.Round
        )
    }
}

private fun commitStroke(
    builder: StrokeBuilder,
    strokes: StrokeManager,
    ball: Ball
) {
    val segments = builder.segments()
    if (segments.isNotEmpty()) {
        strokes.addStroke(segments, ball)
    }
    builder.clear()
}

private fun resetBall(ball: Ball) {
    ball.x = GameConfig.SANDBOX_BALL_START_X
    ball.y = GameConfig.SANDBOX_BALL_START_Y
    ball.vx = 0f
    ball.vy = 0f
}

private fun resetSandbox(ball: Ball, strokes: StrokeManager, builder: StrokeBuilder) {
    resetBall(ball)
    strokes.clear()
    builder.clear()
}

private const val NANOS_PER_SECOND = 1_000_000_000.0

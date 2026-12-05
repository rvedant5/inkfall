package com.rv.inkfall.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rv.inkfall.GameConfig
import com.rv.inkfall.R
import com.rv.inkfall.game.FixedTimestep
import com.rv.inkfall.game.GameEngine
import com.rv.inkfall.game.GamePhase
import com.rv.inkfall.game.TimeScaler
import com.rv.inkfall.physics.Segment
import com.rv.inkfall.physics.Triangle
import com.rv.inkfall.render.Camera
import kotlin.random.Random

@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    var running by remember { mutableStateOf(true) }
    var frameTick by remember { mutableIntStateOf(0) }
    var drawing by remember { mutableStateOf(false) }

    val engine = remember { GameEngine() }
    val scaler = remember {
        TimeScaler(1f, GameConfig.TIME_SCALE_WHILE_DRAWING, GameConfig.TIME_SCALE_EASE_SECONDS)
    }
    val timestep = remember {
        FixedTimestep(1.0 / GameConfig.PHYSICS_HZ, GameConfig.MAX_FRAME_SECONDS.toDouble())
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val background = MaterialTheme.colorScheme.background
    val ballColor = MaterialTheme.colorScheme.primary
    val strokeColor = MaterialTheme.colorScheme.secondary
    val ledgeColor = Color(GameConfig.LEDGE_COLOR_ARGB)
    val spikeColor = Color(GameConfig.SPIKE_COLOR_ARGB)
    val wallColor = Color(GameConfig.WALL_COLOR_ARGB)
    val hudTrack = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)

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
        val cam = remember(screenWidth, screenHeight) { Camera(screenWidth, screenHeight) }

        LaunchedEffect(cam) {
            engine.start(cam.worldHeight, Random.nextLong())
            cam.snapTo(engine.world.ball.y)
            frameTick++
        }

        LaunchedEffect(running, cam) {
            if (!running) return@LaunchedEffect
            val fixedDt = timestep.stepSeconds.toFloat()
            var lastNanos = 0L
            while (true) {
                withFrameNanos { now ->
                    if (lastNanos == 0L) {
                        lastNanos = now
                    } else {
                        val elapsed = ((now - lastNanos) / NANOS_PER_SECOND).toFloat()
                        lastNanos = now
                        scaler.update(drawing && engine.phase == GamePhase.PLAYING, elapsed)
                        var steps = timestep.advance((elapsed * scaler.scale).toDouble())
                        while (steps > 0) {
                            engine.step(fixedDt, cam.worldHeight, cam.cameraY, drawing)
                            cam.follow(engine.world.ball.y, fixedDt)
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
                .pointerInput(cam, engine.phase) {
                    if (engine.phase == GamePhase.DEAD) {
                        detectTapGestures {
                            drawing = false
                            engine.restart(cam.worldHeight, Random.nextLong())
                            cam.snapTo(engine.world.ball.y)
                            frameTick++
                        }
                    } else {
                        detectDragGestures(
                            onDragStart = { offset ->
                                drawing = true
                                val p = cam.screenToWorld(offset.x, offset.y)
                                engine.builder.begin(p.x, p.y)
                                frameTick++
                            },
                            onDragEnd = {
                                drawing = false
                                val segments = engine.builder.segments()
                                if (segments.isNotEmpty()) {
                                    engine.strokes.addStroke(segments, engine.world.ball)
                                }
                                engine.builder.clear()
                                frameTick++
                            },
                            onDragCancel = {
                                drawing = false
                                engine.builder.clear()
                                frameTick++
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val p = cam.screenToWorld(change.position.x, change.position.y)
                                val distance = engine.builder.distanceToLast(p.x, p.y)
                                if (distance > 0f && engine.ink.canAfford(distance)) {
                                    val added = engine.builder.addPoint(p.x, p.y)
                                    if (added > 0f) engine.ink.spend(added)
                                }
                                frameTick++
                            }
                        )
                    }
                }
        ) {
            frameTick
            drawRect(color = background)

            val scale = cam.scale
            val top = cam.cameraY
            val bottom = cam.cameraY + cam.worldHeight

            drawLine(wallColor, Offset(0f, 0f), Offset(0f, size.height), GameConfig.WALL_STROKE_WIDTH * scale)
            drawLine(wallColor, Offset(size.width, 0f), Offset(size.width, size.height), GameConfig.WALL_STROKE_WIDTH * scale)

            for (chunk in engine.generator.activeChunks()) {
                if (chunk.bottom < top || chunk.top > bottom) continue
                for (spike in chunk.spikes()) drawTriangle(spike, spikeColor, cam)
                for (ledge in chunk.ledgeSegments()) drawWorldSegment(ledge, ledgeColor, cam, ledge.thickness)
            }

            for (stroke in engine.strokes.liveStrokes) {
                drawSegments(stroke.segments, strokeColor.copy(alpha = stroke.alpha), cam, GameConfig.STROKE_VISUAL_WIDTH)
            }
            drawSegments(engine.builder.segments(), strokeColor, cam, GameConfig.STROKE_VISUAL_WIDTH)

            val ballPos = cam.worldToScreen(engine.world.ball.x, engine.world.ball.y)
            val radius = GameConfig.BALL_RADIUS * scale
            val center = Offset(ballPos.x, ballPos.y)
            drawCircle(ballColor.copy(alpha = 0.22f), radius * GameConfig.BALL_GLOW_SCALE, center)
            drawCircle(ballColor, radius, center)

            if (drawing && scaler.scale < 1f) {
                drawRect(Color.Black.copy(alpha = GameConfig.BULLET_TIME_OVERLAY_ALPHA))
            }
            if (engine.phase == GamePhase.DEAD) {
                drawRect(Color.Black.copy(alpha = GameConfig.DEAD_OVERLAY_ALPHA))
            }

            val margin = GameConfig.HUD_MARGIN_DP.dp.toPx()
            val barHeight = GameConfig.HUD_BAR_HEIGHT_DP.dp.toPx()
            val barWidth = size.width * GameConfig.HUD_BAR_WIDTH_FRACTION
            drawRoundRect(hudTrack, Offset(margin, margin), Size(barWidth, barHeight), CornerRadius(barHeight / 2f))
            drawRoundRect(ballColor, Offset(margin, margin), Size(barWidth * engine.ink.ratio, barHeight), CornerRadius(barHeight / 2f))
        }

        Text(
            text = stringResource(R.string.depth_m, engine.depthMeters),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.align(Alignment.TopStart).padding(start = 16.dp, top = 34.dp)
        )

        Button(
            onClick = {
                drawing = false
                engine.restart(cam.worldHeight, Random.nextLong())
                cam.snapTo(engine.world.ball.y)
                frameTick++
            },
            modifier = Modifier.align(Alignment.TopEnd).padding(GameConfig.HUD_MARGIN_DP.dp)
        ) { Text(stringResource(R.string.reset)) }

        if (engine.phase == GamePhase.DEAD) {
            Text(
                text = stringResource(R.string.tap_to_retry),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(24.dp)
            )
        }
    }
}

private fun DrawScope.drawSegments(segments: List<Segment>, color: Color, camera: Camera, widthUnits: Float) {
    for (segment in segments) drawWorldSegment(segment, color, camera, widthUnits)
}

private fun DrawScope.drawWorldSegment(segment: Segment, color: Color, camera: Camera, widthUnits: Float) {
    val start = camera.worldToScreen(segment.ax, segment.ay)
    val end = camera.worldToScreen(segment.bx, segment.by)
    drawLine(color, Offset(start.x, start.y), Offset(end.x, end.y), widthUnits * camera.scale, StrokeCap.Round)
}

private fun DrawScope.drawTriangle(triangle: Triangle, color: Color, camera: Camera) {
    val a = camera.worldToScreen(triangle.ax, triangle.ay)
    val b = camera.worldToScreen(triangle.bx, triangle.by)
    val c = camera.worldToScreen(triangle.cx, triangle.cy)
    val path = Path().apply {
        moveTo(a.x, a.y)
        lineTo(b.x, b.y)
        lineTo(c.x, c.y)
        close()
    }
    drawPath(path, color)
}

private const val NANOS_PER_SECOND = 1_000_000_000.0

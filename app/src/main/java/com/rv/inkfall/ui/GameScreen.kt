package com.rv.inkfall.ui

import androidx.compose.foundation.Canvas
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rv.inkfall.GameConfig
import com.rv.inkfall.game.FixedTimestep
import kotlin.math.min

/**
 * M0 placeholder screen: a dark background plus one neon circle falling and
 * wrapping to the top, driven by the fixed-timestep game loop.
 */
@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    var ballY by remember { mutableFloatStateOf(0f) }
    var running by remember { mutableStateOf(true) }

    val lifecycleOwner = LocalLifecycleOwner.current
    val background = MaterialTheme.colorScheme.background
    val ballColor = MaterialTheme.colorScheme.primary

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

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos == 0L) {
                    lastNanos = now
                } else {
                    val elapsed = (now - lastNanos) / NANOS_PER_SECOND
                    lastNanos = now
                    val steps = timestep.advance(elapsed)
                    if (steps > 0) {
                        val delta = GameConfig.M0_BALL_FALL_SPEED *
                            (steps * timestep.stepSeconds).toFloat()
                        ballY = (ballY + delta) % WRAP_UNITS
                    }
                }
            }
        }
    }

    Canvas(modifier.fillMaxSize()) {
        drawRect(color = background)

        val scale = size.width / GameConfig.WORLD_WIDTH
        val viewHeightUnits = size.height / scale
        val wrapHeight = min(viewHeightUnits, WRAP_UNITS)
        val yUnits = ballY % wrapHeight

        drawCircle(
            color = ballColor,
            radius = GameConfig.BALL_RADIUS * scale,
            center = Offset(size.width / 2f, yUnits * scale)
        )
    }
}

private const val NANOS_PER_SECOND = 1_000_000_000.0
private const val WRAP_UNITS = 10_000f

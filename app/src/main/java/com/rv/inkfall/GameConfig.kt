package com.rv.inkfall

/**
 * Every tunable number in the game lives here.
 * World units: shaft width = 100 units, depth in metres = world y / 10.
 */
object GameConfig {
    // Timing
    const val PHYSICS_HZ = 120
    const val RENDER_HZ = 60
    const val MAX_FRAME_SECONDS = 0.1f

    // World
    const val WORLD_WIDTH = 100f
    const val BALL_RADIUS = 3f
    const val DEPTH_UNITS_PER_METER = 10f

    // Physics (tuned in the M6 tuning pass)
    const val GRAVITY = 180f
    const val MAX_FALL_SPEED = 70f
    const val RESTITUTION = 0.55f
    const val FRICTION = 0.02f
    const val REST_SPEED_THRESHOLD = 20f
    const val SUBSTEP_DISTANCE_FACTOR = 0.5f
    const val MAX_SUBSTEPS = 16
    const val MAX_CONTACT_ITERATIONS = 3
    const val SEGMENT_THICKNESS = 2f

    // Drawing and ink (M2 values)
    const val INK_MAX = 100f
    const val INK_PER_UNIT = 1.2f
    const val INK_REGEN_PER_SEC = 8f
    const val ORB_INK_REFILL = 25f
    const val STROKE_VISUAL_WIDTH = 2f
    const val STROKE_LIFETIME = 3f
    const val STROKE_FADE_SECONDS = 0.5f
    const val MAX_LIVE_STROKES = 6
    const val MIN_POINT_SPACING = 1f
    const val STROKE_SIMPLIFY_TOLERANCE = 1f

    // Course generation
    const val CHUNK_HEIGHT = 60f
    const val GENERATE_AHEAD_FACTOR = 1.5f
    const val CULL_MARGIN = 60f
    const val MIN_GAP_DIAMETERS = 3f
    const val VALIDATOR_CELL_SIZE = 2f
    const val TIER2_DEPTH = 150f
    const val TIER3_DEPTH = 450f
    const val LEDGE_THICKNESS = 2.5f
    const val SPIKE_HALF_WIDTH = 3.5f
    const val SPIKE_HEIGHT = 8f
    const val MIN_LEDGE_SLOPE_DEG = 15f
    const val MAX_LEDGE_SLOPE_DEG = 35f
    const val LEDGE_POCKET_DISTANCE = 9f

    // Anti-stall
    const val STALL_SPEED = 8f
    const val STALL_SECONDS = 1.0f
    const val STALL_POP_UP_SPEED = 30f
    const val STALL_POP_SIDE_SPEED = 18f

    // Camera
    const val CAMERA_BALL_SCREEN_FRACTION = 0.35f
    const val CAMERA_SMOOTHING = 0.12f

    // Scoring
    const val SCORE_PER_ORB = 5

    // Run start
    const val BALL_START_X = 50f
    const val BALL_START_Y = 8f

    // Bullet time
    const val TIME_SCALE_WHILE_DRAWING = 0.5f
    const val TIME_SCALE_EASE_SECONDS = 0.1f

    // HUD and rendering
    const val HUD_MARGIN_DP = 16f
    const val HUD_BAR_WIDTH_FRACTION = 0.62f
    const val HUD_BAR_HEIGHT_DP = 8f
    const val BALL_GLOW_SCALE = 2.2f
    const val WALL_STROKE_WIDTH = 1.2f
    const val DEAD_OVERLAY_ALPHA = 0.45f
    const val BULLET_TIME_OVERLAY_ALPHA = 0.18f
    const val SPIKE_COLOR_ARGB: Long = 0xFFFF6A5AL
    const val LEDGE_COLOR_ARGB: Long = 0xFF8BE7FFL
    const val WALL_COLOR_ARGB: Long = 0xFF2CE8D0L
}

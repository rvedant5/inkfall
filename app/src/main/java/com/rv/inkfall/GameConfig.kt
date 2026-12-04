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

    // Course generation (chunk height from SPEC)
    const val CHUNK_HEIGHT = 60f
    const val CHUNK_SPAWN_AHEAD = 120f
    const val CHUNK_DELETE_ABOVE = 60f

    // Camera
    const val CAMERA_BALL_SCREEN_FRACTION = 0.35f

    // Scoring
    const val SCORE_PER_ORB = 5

    // M2 sandbox
    const val SANDBOX_BALL_START_X = 50f
    const val SANDBOX_BALL_START_Y = 8f

    // HUD and rendering
    const val HUD_MARGIN_DP = 16f
    const val HUD_BAR_WIDTH_FRACTION = 0.62f
    const val HUD_BAR_HEIGHT_DP = 8f
    const val BALL_GLOW_SCALE = 2.2f
}

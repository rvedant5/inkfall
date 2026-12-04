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

    // Drawing and ink (from SPEC)
    const val INK_MAX = 100f
    const val INK_COST_PER_UNIT = 1f
    const val INK_REGEN_PER_SECOND = 2f
    const val ORB_INK_REFILL = 25f
    const val STROKE_VISUAL_WIDTH = 2f
    const val STROKE_LIFETIME_SECONDS = 3f
    const val STROKE_FADE_SECONDS = 0.5f
    const val MAX_LIVE_STROKES = 6
    const val RDP_TOLERANCE = 1f

    // Course generation (chunk height from SPEC)
    const val CHUNK_HEIGHT = 60f
    const val CHUNK_SPAWN_AHEAD = 120f
    const val CHUNK_DELETE_ABOVE = 60f

    // Camera
    const val CAMERA_BALL_SCREEN_FRACTION = 0.35f

    // Scoring
    const val SCORE_PER_ORB = 5

    // M1 temporary demo scene (replaced in M2)
    const val M1_BALL_START_X = 40f
    const val M1_BALL_START_Y = 8f
    const val M1_DIAGONAL_AX = 10f
    const val M1_DIAGONAL_AY = 60f
    const val M1_DIAGONAL_BX = 60f
    const val M1_DIAGONAL_BY = 90f
    const val M1_HORIZONTAL_AX = 5f
    const val M1_HORIZONTAL_AY = 125f
    const val M1_HORIZONTAL_BX = 50f
    const val M1_HORIZONTAL_BY = 125f
}

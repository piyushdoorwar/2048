package com.piyushdoorwar.twofold.game

import kotlin.math.abs

/** IN-01: the dominant axis of a drag decides the move; short drags are ignored. */
object Swipe {
    /** Minimum drag, in dp. */
    const val THRESHOLD_DP = 24f

    fun classify(dx: Float, dy: Float, threshold: Float): Direction? {
        val adx = abs(dx)
        val ady = abs(dy)
        if (adx < threshold && ady < threshold) return null
        return if (adx > ady) {
            if (dx > 0) Direction.RIGHT else Direction.LEFT
        } else {
            if (dy > 0) Direction.DOWN else Direction.UP
        }
    }
}

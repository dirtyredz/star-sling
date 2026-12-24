package com.dirtyredz.starsling.game

import kotlin.math.abs
import kotlin.math.sin

object Difficulty {
    const val count = 30
    const val limit = 32.0
    const val distance = 320f

    /** Degrees per second, steady for a whole level. Levels start at 1. */
    fun speed(level: Int) = 40 + 12 * (level - 1)

    /** Balloons are numbered 0 (lowest) to count - 1 (highest) within a level. */
    fun halfWindow(balloon: Int) = 9.0 - 4.0 * balloon / (count - 1)

    /** The drawn size, so what is visible is what can be hit. */
    fun radius(balloon: Int) = distance * sin(Math.toRadians(halfWindow(balloon))).toFloat()

    fun hits(angle: Double, balloon: Int) = abs(angle) <= halfWindow(balloon)
}

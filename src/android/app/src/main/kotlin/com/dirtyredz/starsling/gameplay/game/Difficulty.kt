package com.dirtyredz.starsling.gameplay.game

import kotlin.math.*

object Difficulty {
    const val count = 30
    const val limit = 32.0
    fun speed(level: Int) = 60.0 + 10.0 * (level - 1)

    // The level reached: a best of 30 x N cleared level N, so level N + 1 can be started.
    fun highestStart(best: Int) = best / count + 1

    // Sum adjacent radii plus half the old edge-to-edge gaps.
    fun distance(index: Int) = 320f + 106f * index - 10f * index * index / (count - 1)
    fun radius(index: Int) = 50f - 20f * index / (count - 1)

    /** Distance along the launch ray to the near edge of the circle. */
    fun entry(angle: Double, index: Int): Double {
        val radians = Math.toRadians(angle)
        val center = distance(index).toDouble()
        val radius = radius(index).toDouble()
        val offset = center * sin(radians)
        if (abs(offset) > radius) return Double.POSITIVE_INFINITY
        return center * cos(radians) - sqrt(radius * radius - offset * offset)
    }
}

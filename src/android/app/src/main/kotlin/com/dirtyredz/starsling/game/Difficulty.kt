package com.dirtyredz.starsling.game

import kotlin.math.*

object Difficulty {
    const val count = 30
    const val limit = 32.0
    const val speed = 40.0

    fun distance(index: Int) = 320f + 112f * index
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

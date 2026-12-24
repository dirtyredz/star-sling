package com.dirtyredz.starsling.game

import kotlin.math.abs
import kotlin.math.sin

object Difficulty {
    const val count = 30
    const val limit = 32.0
    const val halfWindow = 9.0
    const val distance = 320f
    val radius = distance * sin(Math.toRadians(halfWindow)).toFloat()
    private val bands = listOf(36, 45, 56, 68, 84, 100)

    fun speed(score: Int) = bands[score / 5]
    fun hits(angle: Double) = abs(angle) <= halfWindow
}

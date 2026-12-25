package com.dirtyredz.starsling.game

import kotlin.math.abs

enum class Stage { Aim, Flight, Finished }

class RunEngine {
    var score = 0
        private set
    var stage = Stage.Aim
        private set
    private var activeNanos = 0L
    val durationMs get() = activeNanos / 1_000_000
    private var previous: Long? = null
    private var launchNanos = 0L
    private var target = 0
    private val entries = DoubleArray(Difficulty.count) { Double.POSITIVE_INFINITY }

    var angle = -Difficulty.limit
        private set
    var tip = 145f
        private set

    fun pause() { previous = null }

    fun fire(displayedAngle: Double) {
        if (stage != Stage.Aim) return
        angle = displayedAngle
        launchNanos = activeNanos
        for (i in entries.indices) entries[i] = Difficulty.entry(angle, i)
        target = entries.count { it.isFinite() }
        stage = Stage.Flight
    }

    fun travelSinceHit(index: Int) = (tip - entries[index]).toFloat()

    fun frame(nanos: Long) {
        if (stage == Stage.Finished) return
        activeNanos += nanos - (previous ?: nanos)
        previous = nanos
        if (stage == Stage.Aim) {
            val phase = (activeNanos / 1e9 * Difficulty.speed) % (4 * Difficulty.limit)
            angle = Difficulty.limit - abs(phase - 2 * Difficulty.limit)
            return
        }
        val elapsed = activeNanos - launchNanos
        tip = 145f + 4200f * (elapsed.toDouble() / flightNanos).coerceAtMost(1.0).toFloat()
        score = entries.count { it <= tip }
        if (score == target && (target > 0 || elapsed >= 250_000_000L)) stage = Stage.Finished
    }

    private companion object {
        const val flightNanos = 3_600_000_000L
    }
}

package com.dirtyredz.starsling.game

import kotlin.math.abs

enum class Stage { Aim, Flight, Advance, Miss }

class RunEngine {
    var score = 0
        private set
    val level get() = score / Difficulty.count + 1
    /** Balloons popped in this level, which is also the index of the next one. */
    val balloon get() = score % Difficulty.count
    var stage = Stage.Aim
        private set
    private var phase = 0.0
    private var activeNanos = 0L
    val durationMs get() = activeNanos / 1_000_000
    private var previous: Long? = null
    private var elapsed = 0.0
    var shot = 0.0
        private set

    val angle get() = Difficulty.limit - abs(phase - 2 * Difficulty.limit)
    val flight get() = (elapsed / flightSeconds).toFloat()
    val advance get() = if (stage == Stage.Advance) (elapsed / shiftSeconds).toFloat() else 1f

    fun pause() { previous = null }

    fun fire(displayedAngle: Double) {
        if (stage != Stage.Aim) return
        shot = displayedAngle
        stage = Stage.Flight
        elapsed = 0.0
    }

    fun frame(nanos: Long) {
        val delta = nanos - (previous ?: nanos)
        activeNanos += delta
        var remaining = delta / 1e9
        previous = nanos
        while (remaining > 0 && stage != Stage.Miss) {
            val duration = when (stage) {
                Stage.Flight -> flightSeconds
                Stage.Advance -> shiftSeconds
                else -> Double.POSITIVE_INFINITY
            }
            val step = minOf(remaining, duration - elapsed)
            phase = (phase + Difficulty.speed(level) * step) % (4 * Difficulty.limit)
            elapsed += step
            remaining -= step
            if (elapsed < duration) break
            elapsed = 0.0
            stage = when {
                stage == Stage.Advance -> Stage.Aim
                !Difficulty.hits(shot, balloon) -> Stage.Miss
                else -> {
                    score++
                    Stage.Advance
                }
            }
        }
    }

    private companion object {
        const val flightSeconds = 0.18
        const val shiftSeconds = 0.16
    }
}

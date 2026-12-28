package com.dirtyredz.starsling.gameplay.game

import kotlin.math.abs
import kotlin.math.max

enum class Stage { Aim, Flight, Finished }

class RunEngine(val startLevel: Int = 1, private val reached: (Int) -> Unit = {}) {
    var level = startLevel
        private set
    val score get() = (level - 1) * Difficulty.count + popped
    var popped = 0
        private set
    var stage = Stage.Aim
        private set
    private var activeNanos = 0L
    val durationMs get() = activeNanos / 1_000_000
    private var previous: Long? = null
    private var aimNanos = 0L
    private var launchNanos = 0L
    val aimElapsedNanos get() = (if (stage == Stage.Aim) activeNanos else launchNanos) - aimNanos
    val flightElapsedNanos get() = if (stage == Stage.Aim) 0L else activeNanos - launchNanos
    private val entries = DoubleArray(Difficulty.count) { Double.POSITIVE_INFINITY }

    var angle = -Difficulty.limit
        private set
    var tip = start
        private set
    // The last balloon this launch will hit; the camera never travels past it.
    private var hold = start
    val cameraTip get() = tip.coerceAtMost(hold)
    // True once the arrow has passed its last hit without clearing the stack.
    val missed get() = stage != Stage.Aim && popped < Difficulty.count && tip > hold
    // The design size until the canvas first draws.
    var view = PlayfieldGeometry.View(380f, 800f, 0f, 0f)

    fun pause() { previous = null }

    fun fire(displayedAngle: Double, displayedLevel: Int) {
        if (stage != Stage.Aim || displayedLevel != level) return
        angle = displayedAngle
        launchNanos = activeNanos
        for (i in entries.indices) entries[i] = Difficulty.entry(angle, i)
        hold = entries.filter { it.isFinite() }.fold(start) { last, entry -> max(last, entry.toFloat()) }
        stage = Stage.Flight
    }

    fun travelSinceHit(index: Int) = (tip - entries[index]).toFloat()

    fun frame(nanos: Long) {
        if (stage == Stage.Finished) return
        activeNanos += nanos - (previous ?: nanos)
        previous = nanos
        if (stage == Stage.Aim) {
            val phase = ((activeNanos - aimNanos) / 1e9 * Difficulty.speed(level)) % (4 * Difficulty.limit)
            angle = Difficulty.limit - abs(phase - 2 * Difficulty.limit)
            return
        }
        val seconds = (activeNanos - launchNanos) / 1e9
        // Cruise to the last hit, then accelerate away while the camera holds there.
        val exit = seconds - (hold - start) / cruise
        tip = if (exit <= 0) (start + cruise * seconds).toFloat()
            else (hold + cruise * exit + thrust * exit * exit / 2).toFloat()
        popped = entries.count { it <= tip }
        if (exit > 0 && PlayfieldGeometry(view, this).cleared(tip, angle)) {
            if (popped == Difficulty.count) nextLevel() else stage = Stage.Finished
        }
    }

    private fun nextLevel() {
        level++
        popped = 0
        entries.fill(Double.POSITIVE_INFINITY)
        tip = start
        hold = start
        aimNanos = activeNanos
        angle = -Difficulty.limit
        stage = Stage.Aim
        reached(level)
    }

    companion object {
        internal const val start = 145f
        private const val cruise = 4200 / 3.6
        private const val thrust = 4000.0
    }
}

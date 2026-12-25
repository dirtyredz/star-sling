package com.dirtyredz.starsling.game

import kotlin.math.*

class PlayfieldGeometry(private val view: View, run: RunEngine) {
    class View(val width: Float, val height: Float, val marginX: Float = 0f, val marginY: Float = 0f)

    val scale = min(view.width / 380f, view.height / 800f)
    val pivotX = view.width / 2
    val pivotY = view.height / 2 + max(310f, run.cameraTip * cos(Math.toRadians(run.angle)).toFloat()) * scale

    /** True once the whole arrow is past the top or a side of the screen. */
    fun cleared(tip: Float, angle: Double): Boolean {
        val radians = Math.toRadians(angle)
        val tail = (tip - arrowLength) * scale
        val x = pivotX + tail * sin(radians).toFloat()
        val y = pivotY - tail * cos(radians).toFloat()
        return y < -view.marginY || x < -view.marginX || x > view.width + view.marginX
    }

    companion object {
        const val arrowLength = 103f
    }
}

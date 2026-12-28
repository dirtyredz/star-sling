package com.dirtyredz.starsling.gameplay.play.audio

import com.dirtyredz.starsling.gameplay.game.Difficulty
import kotlin.math.roundToInt

/** One writer owns the voices and renders silence between hits to keep the track running. */
internal class PopMixer(source: ShortArray, hz: Int) {
    private val pitches = (1..Difficulty.count).map(::popRate).associateWith { rate ->
        val step = 48000.0 * rate / hz
        ShortArray((source.size / step).roundToInt()) { frame ->
            val pos = frame * step
            val index = pos.toInt()
            val a = source[index].toInt()
            val b = source.getOrNull(index + 1)?.toInt() ?: 0
            (a + (b - a) * (pos - index)).roundToInt().toShort()
        }
    }
    private class Voice(val samples: ShortArray, var offset: Int = 0)
    private val voices = ArrayList<Voice>(Difficulty.count)

    fun start(rate: Float) {
        voices.add(Voice(pitches.getValue(rate)))
    }

    fun render(block: ShortArray) {
        if (voices.isEmpty()) {
            block.fill(0)
            return
        }
        for (frame in block.indices) {
            var sum = 0
            for (i in voices.lastIndex downTo 0) {
                val voice = voices[i]
                sum += voice.samples[voice.offset++]
                if (voice.offset == voice.samples.size) voices.removeAt(i)
            }
            block[frame] = sum.coerceIn(-32768, 32767).toShort()
        }
    }
}

internal fun popLatencyNs(hz: Int, first: Long, position: Long, stamp: Long, trigger: Long) =
    stamp - trigger + (first - position) * 1_000_000_000L / hz

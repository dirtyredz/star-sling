package com.dirtyredz.starsling.gameplay.play.audio

import com.dirtyredz.starsling.gameplay.game.Difficulty
import org.junit.Assert.*
import org.junit.Test

class PopMixerTest {
    @Test fun firstBlockStartsImmediatelyEvenAfterIdleAndOverlapsAcrossBlocks() {
        val mixer = PopMixer(shortArrayOf(20000, -20000, 700, 50), 48000)
        val block = ShortArray(2)
        mixer.render(block)
        assertArrayEquals(shortArrayOf(0, 0), block)
        mixer.start(popRate(1))
        mixer.render(block)
        assertArrayEquals(shortArrayOf(20000, -20000), block)
        mixer.start(popRate(1))
        mixer.render(block)
        assertArrayEquals(shortArrayOf(20700, -19950), block)
        mixer.render(block)
        assertArrayEquals(shortArrayOf(700, 50), block)
        mixer.render(block)
        assertArrayEquals(shortArrayOf(0, 0), block)
    }

    @Test fun simultaneousPopsSaturateInsteadOfWrapping() {
        val mixer = PopMixer(shortArrayOf(20000, -20000), 48000)
        repeat(2) { mixer.start(popRate(1)) }
        val block = ShortArray(2)
        mixer.render(block)
        assertArrayEquals(shortArrayOf(32767, -32768), block)
    }

    @Test fun everyPitchIsReadyAtNativeRateAndEachStepIsShorter() {
        val mixer = PopMixer(ShortArray(4320) { 100 }, 44100)
        val block = ShortArray(4320)
        var previous = 3970
        for (i in 1..Difficulty.count) {
            mixer.start(popRate(i))
            mixer.render(block)
            val length = block.indexOfFirst { it == 0.toShort() }
            if (i == 1) assertEquals(3969, length)
            assertTrue(length in 1 until previous)
            previous = length
        }
    }

    @Test fun timestampProjectsTheFirstFrameOfTheWrite() {
        assertEquals(15_000_000L, popLatencyNs(48000, 960, 480, 105_000_000, 100_000_000))
    }
}

package com.dirtyredz.starsling.gameplay.play.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTimestamp
import android.media.AudioTrack
import android.os.Process
import android.util.Log
import com.dirtyredz.starsling.R
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.concurrent.thread

internal const val timingTag = "SlingTiming"

internal class PopTrack(context: Context, attributes: AudioAttributes) {
    private class Hit(val rate: Float, val frame: Long, val trigger: Long)

    private val pending = ConcurrentLinkedQueue<Hit>()
    private val batch = ArrayList<Hit>()
    @Volatile private var closed = false
    private var active: AudioTrack? = null

    init {
        thread(name = "SlingPops") {
            try {
                stream(context, attributes)
            } catch (error: RuntimeException) {
                Log.w(timingTag, "path=SoundPool reason=${error.javaClass.simpleName}")
            } finally {
                close()
                while (true) batch.add(pending.poll() ?: break)
                for (hit in batch) {
                    Log.i(timingTag, "frame=${hit.frame} trigger=${hit.trigger} write=cancelled")
                }
            }
        }
    }

    @Synchronized
    fun submit(rate: Float, frame: Long, trigger: Long): Boolean {
        if (closed) return false
        pending.add(Hit(rate, frame, trigger))
        return true
    }

    @Synchronized
    fun close() {
        closed = true
        active?.let {
            active = null
            // Interrupt a blocking write and discard queued audio before the writer releases it.
            it.pause()
            it.flush()
        }
    }

    private fun stream(context: Context, attributes: AudioAttributes) {
        val manager = context.getSystemService(AudioManager::class.java)
        val hz = manager?.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)
            ?.toIntOrNull()?.takeIf { it > 0 } ?: AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC)
        val burst = manager?.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER)
            ?.toIntOrNull()?.takeIf { it > 0 } ?: (hz / 200)
        val mixer = PopMixer(readPop(context), hz)
        if (closed) return
        val format = AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(hz).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
        val track = AudioTrack.Builder().setAudioAttributes(attributes).setAudioFormat(format)
            .setTransferMode(AudioTrack.MODE_STREAM).setBufferSizeInBytes(2 * burst * Short.SIZE_BYTES)
            .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY).build()
        try {
            track.setBufferSizeInFrames(2 * burst)
            Log.i(timingTag, "path=AudioTrack hz=${track.sampleRate} buffer=${track.bufferSizeInFrames} " +
                "burst=$burst mode=${track.performanceMode} low=${track.performanceMode == AudioTrack.PERFORMANCE_MODE_LOW_LATENCY}")
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            synchronized(this) {
                if (closed) return
                track.play()
                active = track
            }
            writeBlocks(track, mixer, ShortArray(burst))
        } finally {
            synchronized(this) { active = null }
            track.release()
        }
    }

    private fun writeBlocks(track: AudioTrack, mixer: PopMixer, block: ShortArray) {
        val stamp = AudioTimestamp()
        var written = 0L
        while (!closed) {
            while (true) {
                val hit = pending.poll() ?: break
                batch.add(hit)
                mixer.start(hit.rate)
            }
            mixer.render(block)
            var offset = 0
            while (!closed && offset < block.size) {
                val call = System.nanoTime()
                val count = track.write(block, offset, block.size - offset, AudioTrack.WRITE_BLOCKING)
                val returned = System.nanoTime()
                if (batch.isNotEmpty()) {
                    val valid = count > 0 && track.getTimestamp(stamp)
                    for (hit in batch) {
                        val output = if (valid) {
                            val delay = popLatencyNs(track.sampleRate, written, stamp.framePosition, stamp.nanoTime, hit.trigger)
                            "ts=${stamp.framePosition}@${stamp.nanoTime} latencyNs=$delay"
                        } else "ts=na"
                        Log.i(timingTag, "frame=${hit.frame} trigger=${hit.trigger} pitch=${hit.rate} " +
                            "write=$call return=$returned n=$count first=$written $output")
                    }
                    batch.clear()
                }
                if (closed) return
                check(count > 0)
                offset += count
                written += count
            }
        }
    }

    private fun readPop(context: Context): ShortArray {
        val bytes = context.resources.openRawResource(R.raw.pop).use { it.readBytes() }
        val wav = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        // generate-sounds.mjs writes a canonical 44-byte header, checked by sounds.test.mjs.
        check(wav.getShort(20).toInt() == 1 && wav.getShort(22).toInt() == 1 &&
            wav.getInt(24) == 48000 && wav.getShort(34).toInt() == 16 && wav.getInt(40) == bytes.size - 44)
        wav.position(44)
        val pcm = ShortArray(wav.remaining() / Short.SIZE_BYTES)
        wav.asShortBuffer().get(pcm)
        return pcm
    }
}

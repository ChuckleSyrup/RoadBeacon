package com.roadbeacon.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Process
import com.roadbeacon.app.engine.WhistleSynthesizer
import com.roadbeacon.app.model.WhistleProfile
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/**
 * Low-latency AudioTrack driver for [WhistleSynthesizer] with opt-in Auto Max Volume
 * override that safely records and restores the user's prior media volume.
 */
class WhistleAudioController(context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val synthesizer = WhistleSynthesizer()

    private val blowingFlag = AtomicBoolean(false)
    private val threadRunning = AtomicBoolean(false)
    private val currentProfile = AtomicReference(WhistleProfile.PEA_WHISTLE)

    private val lock = Any()
    private var workerThread: Thread? = null
    private var savedMediaVolume: Int? = null

    fun updateState(
        isBlowing: Boolean,
        profile: WhistleProfile,
        autoMaxVolume: Boolean
    ) {
        currentProfile.set(profile)

        synchronized(lock) {
            if (isBlowing && autoMaxVolume) {
                boostVolumeIfNeeded()
            } else {
                restoreVolumeIfNeeded()
            }

            blowingFlag.set(isBlowing)

            if (isBlowing && !threadRunning.get()) {
                startAudioThreadLocked()
            }
        }
    }

    fun stopImmediately() {
        synchronized(lock) {
            blowingFlag.set(false)
            restoreVolumeIfNeeded()
            val thread = workerThread
            workerThread = null
            threadRunning.set(false)
            thread?.interrupt()
        }
    }

    private fun boostVolumeIfNeeded() {
        if (savedMediaVolume == null) {
            savedMediaVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        }
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) != maxVol) {
            runCatching {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVol, 0)
            }
        }
    }

    private fun restoreVolumeIfNeeded() {
        val previous = savedMediaVolume ?: return
        savedMediaVolume = null
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, previous, 0)
        }
    }

    private fun startAudioThreadLocked() {
        threadRunning.set(true)
        synthesizer.reset()

        val thread = Thread({
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
            runPlaybackLoop()
        }, "RoadBeacon-WhistleAudio")
        thread.isDaemon = true
        workerThread = thread
        thread.start()
    }

    private fun runPlaybackLoop() {
        val sampleRate = WhistleSynthesizer.DEFAULT_SAMPLE_RATE
        val minBufBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(CHUNK_SAMPLES * 4)

        val audioTrack = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBufBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build()
        } catch (_: Throwable) {
            threadRunning.set(false)
            return
        }

        val buffer = ShortArray(CHUNK_SAMPLES)
        try {
            audioTrack.play()
            while (threadRunning.get()) {
                val active = blowingFlag.get()
                synthesizer.render(buffer, currentProfile.get(), active)
                val written = audioTrack.write(buffer, 0, buffer.size, AudioTrack.WRITE_BLOCKING)
                if (written < 0) break

                if (!active && synthesizer.isSilent) {
                    // Clean release fade-out finished; wind down thread until next blast
                    synchronized(lock) {
                        if (!blowingFlag.get()) {
                            threadRunning.set(false)
                            workerThread = null
                        }
                    }
                }
            }
        } catch (_: InterruptedException) {
            // Stopped immediately (e.g. backgrounded or destroyed)
        } finally {
            runCatching {
                audioTrack.pause()
                audioTrack.flush()
                audioTrack.stop()
                audioTrack.release()
            }
            threadRunning.set(false)
        }
    }

    companion object {
        // ~10ms chunks at 44.1 kHz for crisp press-and-hold responsiveness
        private const val CHUNK_SAMPLES = 441
    }
}

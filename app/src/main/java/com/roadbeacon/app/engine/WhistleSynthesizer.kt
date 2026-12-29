package com.roadbeacon.app.engine

import com.roadbeacon.app.model.WhistleProfile
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Real-time pure-Kotlin PCM synthesizer for road safety whistles.
 * Produces click-free, zero-asset audio for both a trilled traffic pea-whistle
 * and a piercing pea-less dual-tone emergency whistle.
 */
class WhistleSynthesizer(
    val sampleRate: Int = DEFAULT_SAMPLE_RATE
) {
    private var phasePrimary = 0.0
    private var phaseSecondary = 0.0
    private var phaseHarmonic = 0.0
    private var phaseTrill = 0.0
    private var envelope = 0.0f
    private var noiseState = 0x5EED1234

    private val attackStep = 1.0f / (sampleRate * ATTACK_SECONDS)
    private val releaseStep = 1.0f / (sampleRate * RELEASE_SECONDS)

    val isSilent: Boolean
        get() = envelope <= SILENCE_THRESHOLD

    fun reset() {
        phasePrimary = 0.0
        phaseSecondary = 0.0
        phaseHarmonic = 0.0
        phaseTrill = 0.0
        envelope = 0.0f
    }

    /**
     * Renders [buffer.size] mono 16-bit PCM samples into [buffer].
     * When [blowing] transitions false, smoothly ramps down to prevent audio clicks.
     */
    fun render(buffer: ShortArray, profile: WhistleProfile, blowing: Boolean) {
        val twoPiOverRate = (2.0 * PI) / sampleRate

        for (i in buffer.indices) {
            envelope = if (blowing) {
                (envelope + attackStep).coerceAtMost(1.0f)
            } else {
                (envelope - releaseStep).coerceAtLeast(0.0f)
            }

            if (envelope <= SILENCE_THRESHOLD) {
                buffer[i] = 0
                continue
            }

            val sample = when (profile) {
                WhistleProfile.PEA_WHISTLE -> synthesizePeaWhistle(twoPiOverRate)
                WhistleProfile.EMERGENCY_HIGH -> synthesizeEmergencyWhistle(twoPiOverRate)
            }

            // Soft-clip for loud speaker projection without harsh digital distortion
            val shaped = tanh(sample * 1.35 * envelope).toFloat()
            buffer[i] = (shaped * OUTPUT_GAIN * Short.MAX_VALUE)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    private fun synthesizePeaWhistle(twoPiOverRate: Double): Double {
        // Pea ball modulation (~38 Hz acoustic trill)
        phaseTrill = wrapPhase(phaseTrill + 38.0 * twoPiOverRate)
        val trillWave = sin(phaseTrill)
        val trillAmp = 0.72 + 0.28 * trillWave
        val freqShift = 85.0 * trillWave

        val f1 = 2780.0 + freqShift
        val f2 = 3045.0 + freqShift * 0.65
        val fHarm = f1 * 2.0

        phasePrimary = wrapPhase(phasePrimary + f1 * twoPiOverRate)
        phaseSecondary = wrapPhase(phaseSecondary + f2 * twoPiOverRate)
        phaseHarmonic = wrapPhase(phaseHarmonic + fHarm * twoPiOverRate)

        val breathNoise = nextNoise() * 0.045
        val core = 0.64 * sin(phasePrimary) +
            0.24 * sin(phaseSecondary) +
            0.10 * sin(phaseHarmonic) +
            breathNoise

        return core * trillAmp
    }

    private fun synthesizeEmergencyWhistle(twoPiOverRate: Double): Double {
        // Pea-less dual-chamber rescue whistle (~3150 Hz + ~3470 Hz cutting beat)
        val f1 = 3150.0
        val f2 = 3470.0
        val fHarm = 6300.0

        phasePrimary = wrapPhase(phasePrimary + f1 * twoPiOverRate)
        phaseSecondary = wrapPhase(phaseSecondary + f2 * twoPiOverRate)
        phaseHarmonic = wrapPhase(phaseHarmonic + fHarm * twoPiOverRate)

        val airNoise = nextNoise() * 0.03
        return 0.56 * sin(phasePrimary) +
            0.38 * sin(phaseSecondary) +
            0.09 * sin(phaseHarmonic) +
            airNoise
    }

    private fun wrapPhase(phase: Double): Double {
        val twoPi = 2.0 * PI
        return if (phase >= twoPi) phase - twoPi else phase
    }

    private fun nextNoise(): Double {
        // Fast deterministic xorshift32 white noise in [-1.0, 1.0]
        var x = noiseState
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        noiseState = x
        return (x.toDouble() / Int.MAX_VALUE.toDouble())
    }

    companion object {
        const val DEFAULT_SAMPLE_RATE = 44_100
        private const val ATTACK_SECONDS = 0.014f
        private const val RELEASE_SECONDS = 0.022f
        private const val SILENCE_THRESHOLD = 0.0005f
        private const val OUTPUT_GAIN = 0.94f
    }
}

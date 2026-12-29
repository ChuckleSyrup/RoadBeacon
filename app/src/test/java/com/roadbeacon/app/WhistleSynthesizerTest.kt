package com.roadbeacon.app

import com.roadbeacon.app.engine.WhistleSynthesizer
import com.roadbeacon.app.model.WhistleProfile
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class WhistleSynthesizerTest {

    @Test
    fun peaWhistleProducesAudibleSignalAndDecaysCleanlyToSilence() {
        val synth = WhistleSynthesizer()
        assertTrue("Synthesizer should begin silent", synth.isSilent)

        val activeBuffer = ShortArray(2048)
        synth.render(activeBuffer, WhistleProfile.PEA_WHISTLE, blowing = true)

        assertFalse("Synthesizer must not be silent while blowing", synth.isSilent)
        val peak = activeBuffer.maxOf { abs(it.toInt()) }
        assertTrue("Pea whistle should have strong audible peak, got $peak", peak > 10_000)

        // Render release chunks (~50ms total) and confirm smooth fade back to silence
        val releaseBuffer = ShortArray(2205)
        synth.render(releaseBuffer, WhistleProfile.PEA_WHISTLE, blowing = false)
        assertTrue("Synthesizer should decay to silence after release", synth.isSilent)
        assertTrue("Tail sample should be zero", releaseBuffer.last().toInt() == 0)
    }

    @Test
    fun emergencyHighPitchProfileGeneratesDistinctHighEnergyWaveform() {
        val peaSynth = WhistleSynthesizer()
        val emergencySynth = WhistleSynthesizer()

        val peaBuf = ShortArray(4096)
        val emergencyBuf = ShortArray(4096)
        peaSynth.render(peaBuf, WhistleProfile.PEA_WHISTLE, blowing = true)
        emergencySynth.render(emergencyBuf, WhistleProfile.EMERGENCY_HIGH, blowing = true)

        val emergencyPeak = emergencyBuf.maxOf { abs(it.toInt()) }
        assertTrue("Emergency whistle peak should be strong, got $emergencyPeak", emergencyPeak > 12_000)
        assertFalse(
            "Pea whistle and emergency high-pitch waveforms should differ",
            peaBuf.contentEquals(emergencyBuf)
        )
    }
}

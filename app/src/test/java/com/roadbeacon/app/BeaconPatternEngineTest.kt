package com.roadbeacon.app

import com.roadbeacon.app.engine.BeaconPatternEngine
import com.roadbeacon.app.model.BeaconColors
import com.roadbeacon.app.model.BeaconMode
import com.roadbeacon.app.model.SpeedScale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BeaconPatternEngineTest {

    @Test
    fun allModesScaleContinuouslyFromVerySlowToVeryFast() {
        for (mode in BeaconMode.entries) {
            val verySlow = BeaconPatternEngine.totalCycleDurationMs(mode, 0.0f)
            val medium = BeaconPatternEngine.totalCycleDurationMs(mode, 0.5f)
            val veryFast = BeaconPatternEngine.totalCycleDurationMs(mode, 1.0f)

            assertTrue("$mode very slow should be slower than medium", verySlow > medium)
            assertTrue("$mode medium should be slower than very fast", medium > veryFast)

            val steps = BeaconPatternEngine.patternFor(mode, 0.5f)
            assertTrue("$mode must have at least 2 steps", steps.size >= 2)
            assertTrue("$mode must have lit steps", steps.any { it.isLit })
            assertTrue("$mode must have off steps", steps.any { !it.isLit })
            assertTrue("$mode durations must stay >= 35ms", steps.all { it.durationMs >= 35L })
        }
    }

    @Test
    fun speedScaleLabelsAndScrollVelocityAreMonotonic() {
        assertEquals("Very Slow", SpeedScale.labelFor(0.0f))
        assertEquals("Medium", SpeedScale.labelFor(0.5f))
        assertEquals("Very Fast", SpeedScale.labelFor(1.0f))

        val vSlow = SpeedScale.scrollDpPerSecond(0.0f)
        val vMid = SpeedScale.scrollDpPerSecond(0.5f)
        val vFast = SpeedScale.scrollDpPerSecond(1.0f)
        assertTrue(vSlow < vMid && vMid < vFast)
    }

    @Test
    fun blueAndPoliceStrobesUsePoliceBlueAndRedZones() {
        val blueLit = BeaconPatternEngine.patternFor(BeaconMode.BLUE_STROBE, 0.5f)
            .filter { it.isLit }
        assertEquals(3, blueLit.size)
        assertTrue(blueLit.all {
            it.topColorArgb == BeaconColors.POLICE_BLUE && it.bottomColorArgb == BeaconColors.POLICE_BLUE
        })

        val policeLit = BeaconPatternEngine.patternFor(BeaconMode.POLICE_RED_BLUE, 0.5f)
            .filter { it.isLit }
        assertEquals(4, policeLit.size)
        assertEquals(BeaconColors.SAFETY_RED, policeLit[0].topColorArgb)
        assertEquals(BeaconColors.POLICE_BLUE, policeLit[0].bottomColorArgb)
        assertEquals(BeaconColors.POLICE_BLUE, policeLit[2].topColorArgb)
        assertEquals(BeaconColors.SAFETY_RED, policeLit[2].bottomColorArgb)
    }

    @Test
    fun redOrangeAlternatingSwapsTopAndBottomZones() {
        val litSteps = BeaconPatternEngine.patternFor(BeaconMode.RED_ORANGE_ALT, 0.5f)
            .filter { it.isLit }

        assertEquals(2, litSteps.size)
        assertEquals(BeaconColors.SAFETY_RED, litSteps[0].topColorArgb)
        assertEquals(BeaconColors.TRAFFIC_AMBER, litSteps[0].bottomColorArgb)
        assertEquals(BeaconColors.TRAFFIC_AMBER, litSteps[1].topColorArgb)
        assertEquals(BeaconColors.SAFETY_RED, litSteps[1].bottomColorArgb)
    }

    @Test
    fun sosPatternMatchesInternationalMorseCode() {
        val steps = BeaconPatternEngine.patternFor(BeaconMode.SOS, 0.5f)
        val litSteps = steps.filter { it.isLit }
        assertEquals("SOS must have 9 lit pulses (... --- ...)", 9, litSteps.size)

        val dotDuration = litSteps[0].durationMs
        val dashDuration = litSteps[3].durationMs
        assertEquals("Dash must be 3x dot duration", dotDuration * 3, dashDuration)

        assertTrue(litSteps.subList(0, 3).all { it.durationMs == dotDuration })
        assertTrue(litSteps.subList(3, 6).all { it.durationMs == dashDuration })
        assertTrue(litSteps.subList(6, 9).all { it.durationMs == dotDuration })
        assertEquals(dotDuration * 7, steps.last().durationMs)
    }

    @Test
    fun frameAtWrapsCyclically() {
        val cycle = BeaconPatternEngine.totalCycleDurationMs(BeaconMode.ORANGE_HAZARD, 0.5f)
        val frameStart = BeaconPatternEngine.frameAt(BeaconMode.ORANGE_HAZARD, 0.5f, 10L)
        val frameNextCycle = BeaconPatternEngine.frameAt(BeaconMode.ORANGE_HAZARD, 0.5f, cycle + 10L)
        assertEquals(frameStart, frameNextCycle)
    }
}

package com.roadbeacon.app

import com.roadbeacon.app.engine.BeaconPatternEngine
import com.roadbeacon.app.model.BeaconColors
import com.roadbeacon.app.model.BeaconMode
import com.roadbeacon.app.model.FlashSpeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BeaconPatternEngineTest {

    @Test
    fun allModesProduceValidPatternsAcrossAllSpeeds() {
        for (mode in BeaconMode.entries) {
            val slowDuration = BeaconPatternEngine.totalCycleDurationMs(mode, FlashSpeed.SLOW)
            val mediumDuration = BeaconPatternEngine.totalCycleDurationMs(mode, FlashSpeed.MEDIUM)
            val fastDuration = BeaconPatternEngine.totalCycleDurationMs(mode, FlashSpeed.FAST)

            assertTrue("$mode slow should be slower than medium", slowDuration > mediumDuration)
            assertTrue("$mode medium should be slower than fast", mediumDuration > fastDuration)

            val steps = BeaconPatternEngine.patternFor(mode, FlashSpeed.MEDIUM)
            assertTrue("$mode must have at least 2 steps", steps.size >= 2)
            assertTrue("$mode must have lit steps", steps.any { it.isLit })
            assertTrue("$mode must have off steps", steps.any { !it.isLit })
            assertTrue("$mode durations must stay >= 45ms", steps.all { it.durationMs >= 45L })
        }
    }

    @Test
    fun redOrangeAlternatingSwapsTopAndBottomZones() {
        val litSteps = BeaconPatternEngine.patternFor(BeaconMode.RED_ORANGE_ALT, FlashSpeed.MEDIUM)
            .filter { it.isLit }

        assertEquals(2, litSteps.size)
        assertEquals(BeaconColors.SAFETY_RED, litSteps[0].topColorArgb)
        assertEquals(BeaconColors.TRAFFIC_AMBER, litSteps[0].bottomColorArgb)
        assertEquals(BeaconColors.TRAFFIC_AMBER, litSteps[1].topColorArgb)
        assertEquals(BeaconColors.SAFETY_RED, litSteps[1].bottomColorArgb)
    }

    @Test
    fun sosPatternMatchesInternationalMorseCode() {
        val steps = BeaconPatternEngine.patternFor(BeaconMode.SOS, FlashSpeed.MEDIUM)
        val litSteps = steps.filter { it.isLit }
        assertEquals("SOS must have 9 lit pulses (... --- ...)", 9, litSteps.size)

        val dotDuration = litSteps[0].durationMs
        val dashDuration = litSteps[3].durationMs
        assertEquals("Dash must be 3x dot duration", dotDuration * 3, dashDuration)

        // First 3 = dots, middle 3 = dashes, last 3 = dots
        assertTrue(litSteps.subList(0, 3).all { it.durationMs == dotDuration })
        assertTrue(litSteps.subList(3, 6).all { it.durationMs == dashDuration })
        assertTrue(litSteps.subList(6, 9).all { it.durationMs == dotDuration })

        // Final word gap = 7 units
        assertEquals(dotDuration * 7, steps.last().durationMs)
    }

    @Test
    fun frameAtWrapsCyclically() {
        val cycle = BeaconPatternEngine.totalCycleDurationMs(BeaconMode.ORANGE_HAZARD, FlashSpeed.MEDIUM)
        val frameStart = BeaconPatternEngine.frameAt(BeaconMode.ORANGE_HAZARD, FlashSpeed.MEDIUM, 10L)
        val frameNextCycle = BeaconPatternEngine.frameAt(BeaconMode.ORANGE_HAZARD, FlashSpeed.MEDIUM, cycle + 10L)
        assertEquals(frameStart, frameNextCycle)
    }
}

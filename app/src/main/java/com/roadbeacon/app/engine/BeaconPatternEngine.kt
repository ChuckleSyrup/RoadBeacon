package com.roadbeacon.app.engine

import com.roadbeacon.app.model.BeaconColors
import com.roadbeacon.app.model.BeaconMode
import com.roadbeacon.app.model.FlashSpeed
import kotlin.math.roundToLong

data class BeaconStep(
    val topColorArgb: Long,
    val bottomColorArgb: Long,
    val durationMs: Long
) {
    val isLit: Boolean
        get() = topColorArgb != BeaconColors.BLACK || bottomColorArgb != BeaconColors.BLACK
}

/**
 * Pure deterministic flashing-pattern generator for all RoadBeacon light modes.
 * Supports independent top/bottom zone colors so alternating patterns look like
 * real emergency lightbars in both full-screen and framed running-text layouts.
 */
object BeaconPatternEngine {
    private const val MIN_STEP_MS = 45L

    fun patternFor(mode: BeaconMode, speed: FlashSpeed): List<BeaconStep> {
        val m = speed.durationMultiplier
        fun scaled(baseMs: Long): Long = (baseMs * m).roundToLong().coerceAtLeast(MIN_STEP_MS)

        return when (mode) {
            BeaconMode.RED_FLASH -> listOf(
                BeaconStep(BeaconColors.SAFETY_RED, BeaconColors.SAFETY_RED, scaled(280)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(220))
            )

            BeaconMode.ORANGE_HAZARD -> listOf(
                // Authentic roadside double-pulse amber hazard beacon
                BeaconStep(BeaconColors.TRAFFIC_AMBER, BeaconColors.TRAFFIC_AMBER, scaled(135)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(90)),
                BeaconStep(BeaconColors.TRAFFIC_AMBER, BeaconColors.TRAFFIC_AMBER, scaled(135)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(420))
            )

            BeaconMode.WHITE_STROBE -> listOf(
                BeaconStep(BeaconColors.STROBE_WHITE, BeaconColors.STROBE_WHITE, scaled(75)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(115))
            )

            BeaconMode.RED_ORANGE_ALT -> listOf(
                BeaconStep(BeaconColors.SAFETY_RED, BeaconColors.TRAFFIC_AMBER, scaled(220)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(55)),
                BeaconStep(BeaconColors.TRAFFIC_AMBER, BeaconColors.SAFETY_RED, scaled(220)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(55))
            )

            BeaconMode.SOS -> buildSosPattern(scaled(150))
        }
    }

    fun totalCycleDurationMs(mode: BeaconMode, speed: FlashSpeed): Long =
        patternFor(mode, speed).sumOf { it.durationMs }

    fun frameAt(mode: BeaconMode, speed: FlashSpeed, elapsedMs: Long): BeaconStep {
        val steps = patternFor(mode, speed)
        val total = steps.sumOf { it.durationMs }.coerceAtLeast(1L)
        val offset = ((elapsedMs % total) + total) % total
        var cursor = 0L
        for (step in steps) {
            cursor += step.durationMs
            if (offset < cursor) {
                return step
            }
        }
        return steps.last()
    }

    private fun buildSosPattern(unitMs: Long): List<BeaconStep> {
        val on = BeaconColors.SAFETY_RED
        val off = BeaconColors.BLACK
        val steps = mutableListOf<BeaconStep>()

        // S: 3 short dots (...)
        repeat(3) { index ->
            steps += BeaconStep(on, on, unitMs)
            val gap = if (index < 2) unitMs else unitMs * 3
            steps += BeaconStep(off, off, gap)
        }

        // O: 3 long dashes (---)
        repeat(3) { index ->
            steps += BeaconStep(on, on, unitMs * 3)
            val gap = if (index < 2) unitMs else unitMs * 3
            steps += BeaconStep(off, off, gap)
        }

        // S: 3 short dots (...) followed by word pause (7 units)
        repeat(3) { index ->
            steps += BeaconStep(on, on, unitMs)
            val gap = if (index < 2) unitMs else unitMs * 7
            steps += BeaconStep(off, off, gap)
        }

        return steps
    }
}

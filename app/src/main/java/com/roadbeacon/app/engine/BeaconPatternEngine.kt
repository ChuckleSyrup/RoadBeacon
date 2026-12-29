package com.roadbeacon.app.engine

import com.roadbeacon.app.model.BeaconColors
import com.roadbeacon.app.model.BeaconMode
import com.roadbeacon.app.model.SpeedScale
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
 * Supports independent top/bottom zone colors and continuous slider speed scaling
 * from Very Slow (0.0f) to Very Fast (1.0f).
 */
object BeaconPatternEngine {
    private const val MIN_STEP_MS = 35L

    fun patternFor(mode: BeaconMode, speedLevel: Float): List<BeaconStep> {
        val m = SpeedScale.flashDurationMultiplier(speedLevel)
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

            BeaconMode.BLUE_STROBE -> listOf(
                // Crisp police-style rapid triple-pulse blue strobe
                BeaconStep(BeaconColors.POLICE_BLUE, BeaconColors.POLICE_BLUE, scaled(65)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(55)),
                BeaconStep(BeaconColors.POLICE_BLUE, BeaconColors.POLICE_BLUE, scaled(65)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(55)),
                BeaconStep(BeaconColors.POLICE_BLUE, BeaconColors.POLICE_BLUE, scaled(75)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(260))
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

            BeaconMode.POLICE_RED_BLUE -> listOf(
                // Classic patrol lightbar: rapid double-flash Red/Blue alternating zones
                BeaconStep(BeaconColors.SAFETY_RED, BeaconColors.POLICE_BLUE, scaled(75)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(50)),
                BeaconStep(BeaconColors.SAFETY_RED, BeaconColors.POLICE_BLUE, scaled(75)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(70)),
                BeaconStep(BeaconColors.POLICE_BLUE, BeaconColors.SAFETY_RED, scaled(75)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(50)),
                BeaconStep(BeaconColors.POLICE_BLUE, BeaconColors.SAFETY_RED, scaled(75)),
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, scaled(70))
            )

            BeaconMode.SOS -> buildSosPattern(scaled(150))
        }
    }

    fun totalCycleDurationMs(mode: BeaconMode, speedLevel: Float): Long =
        patternFor(mode, speedLevel).sumOf { it.durationMs }

    fun frameAt(mode: BeaconMode, speedLevel: Float, elapsedMs: Long): BeaconStep {
        val steps = patternFor(mode, speedLevel)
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

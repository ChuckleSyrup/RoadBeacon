package com.roadbeacon.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.roadbeacon.app.engine.BeaconPatternEngine
import com.roadbeacon.app.engine.BeaconStep
import com.roadbeacon.app.model.BeaconColors
import com.roadbeacon.app.model.BeaconMode
import kotlinx.coroutines.delay

@Composable
fun rememberActiveBeaconStep(
    mode: BeaconMode,
    speedLevel: Float,
    active: Boolean
): BeaconStep {
    var currentStep by remember(mode, speedLevel, active) {
        mutableStateOf(
            if (active) {
                BeaconPatternEngine.patternFor(mode, speedLevel).first()
            } else {
                BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, 100L)
            }
        )
    }

    LaunchedEffect(mode, speedLevel, active) {
        if (!active) {
            currentStep = BeaconStep(BeaconColors.BLACK, BeaconColors.BLACK, 100L)
            return@LaunchedEffect
        }
        val pattern = BeaconPatternEngine.patternFor(mode, speedLevel)
        var index = 0
        while (true) {
            val step = pattern[index]
            currentStep = step
            delay(step.durationMs)
            index = (index + 1) % pattern.size
        }
    }

    return currentStep
}

/**
 * Full-screen flashing beacon light. Splits top/bottom seamlessly so dual-color
 * alternating patterns (Red/Orange, Police Red/Blue) resemble an emergency lightbar.
 */
@Composable
fun BeaconFullScreenDisplay(
    step: BeaconStep,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(step.topColorArgb))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(step.bottomColorArgb))
        )
    }
}

/**
 * Combined Lights + Running Text layout: top and bottom flashing beacon bars
 * framing a dark, high-contrast scrolling text band in the center.
 */
@Composable
fun BeaconFramedContainer(
    step: BeaconStep,
    modifier: Modifier = Modifier,
    centerContent: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.22f)
                .background(Color(step.topColorArgb))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.56f)
                .background(Color.Black)
        ) {
            centerContent()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.22f)
                .background(Color(step.bottomColorArgb))
        )
    }
}

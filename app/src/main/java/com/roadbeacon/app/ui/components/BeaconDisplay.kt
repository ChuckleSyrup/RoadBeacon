package com.roadbeacon.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
 * Full-screen flashing beacon light.
 * In landscape mode, dual-color modes (Police Red/Blue, Red/Orange Alt) split
 * vertically Left | Right like a patrol car lightbar. In portrait mode, they
 * split Top / Bottom.
 */
@Composable
fun BeaconFullScreenDisplay(
    step: BeaconStep,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f)
                        .background(Color(step.topColorArgb))
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f)
                        .background(Color(step.bottomColorArgb))
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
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
    }
}

/**
 * Combined Lights + Running Text layout: top and bottom flashing beacon bars
 * framing a dark, high-contrast scrolling text band in the center.
 * In landscape mode, both beacon bars split vertically Left | Right so
 * Police Red/Blue and Red/Orange strobes sweep left-right like a roof lightbar
 * while keeping the center running text full-width.
 */
@Composable
fun BeaconFramedContainer(
    step: BeaconStep,
    modifier: Modifier = Modifier,
    centerContent: @Composable () -> Unit
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val isLandscape = maxWidth > maxHeight
        Column(modifier = Modifier.fillMaxSize()) {
            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.22f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(Color(step.topColorArgb))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(Color(step.bottomColorArgb))
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.22f)
                        .background(Color(step.topColorArgb))
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.56f)
                    .background(Color.Black)
            ) {
                centerContent()
            }

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.22f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(Color(step.topColorArgb))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(Color(step.bottomColorArgb))
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.22f)
                        .background(Color(step.bottomColorArgb))
                )
            }
        }
    }
}

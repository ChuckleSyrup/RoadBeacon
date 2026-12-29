package com.roadbeacon.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp
import com.roadbeacon.app.model.SpeedScale
import com.roadbeacon.app.model.TextSizeOption
import kotlin.math.roundToInt

/**
 * High-contrast scrolling running-text display supporting both ultra-bold sans-serif
 * typography and an LED dot-matrix billboard toggle with continuous speed slider control.
 */
@Composable
fun RunningTextMarquee(
    text: String,
    color: Color,
    scrollSpeedLevel: Float,
    textSize: TextSizeOption,
    ledDotMatrixStyle: Boolean,
    modifier: Modifier = Modifier
) {
    val displayText = text.trim().ifEmpty { "STOP" }

    if (ledDotMatrixStyle) {
        LedDotMatrixCanvas(
            text = displayText,
            color = color,
            scrollSpeedLevel = scrollSpeedLevel,
            textSize = textSize,
            modifier = modifier
        )
    } else {
        BoldSansMarquee(
            text = displayText,
            color = color,
            scrollSpeedLevel = scrollSpeedLevel,
            textSize = textSize,
            modifier = modifier
        )
    }
}

@Composable
private fun BoldSansMarquee(
    text: String,
    color: Color,
    scrollSpeedLevel: Float,
    textSize: TextSizeOption,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val speedPxPerSec = with(density) { SpeedScale.scrollDpPerSecond(scrollSpeedLevel) * density.density }
    val gapPx = with(density) { 88f * density.density }

    var scrollOffsetPx by remember(text) { mutableFloatStateOf(0f) }

    LaunchedEffect(text, speedPxPerSec) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dtSec = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.08f)
            lastNanos = now
            scrollOffsetPx += speedPxPerSec * dtSec
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clipToBounds(),
        contentAlignment = Alignment.CenterStart
    ) {
        SubcomposeLayout(modifier = Modifier.fillMaxSize()) { constraints ->
            val unbounded = Constraints(
                minWidth = 0,
                maxWidth = Constraints.Infinity,
                minHeight = 0,
                maxHeight = constraints.maxHeight
            )

            val firstMeasure = subcompose("measure") {
                MarqueeTextLabel(text = text, color = color, sizeSp = textSize.fontSizeSp)
            }.first().measure(unbounded)

            val itemSpan = (firstMeasure.width + gapPx).coerceAtLeast(1f)
            val copiesNeeded = ((constraints.maxWidth / itemSpan).toInt() + 2).coerceAtLeast(2)

            val placeables = subcompose("copies") {
                repeat(copiesNeeded) {
                    MarqueeTextLabel(text = text, color = color, sizeSp = textSize.fontSizeSp)
                }
            }.map { it.measure(unbounded) }

            layout(constraints.maxWidth, constraints.maxHeight) {
                val offset = scrollOffsetPx % itemSpan
                val y = ((constraints.maxHeight - firstMeasure.height) / 2f).roundToInt()
                placeables.forEachIndexed { index, placeable ->
                    val x = (index * itemSpan - offset).roundToInt()
                    placeable.placeRelative(x = x, y = y)
                }
            }
        }
    }
}

@Composable
private fun MarqueeTextLabel(
    text: String,
    color: Color,
    sizeSp: Float
) {
    Text(
        text = text,
        color = color,
        fontSize = sizeSp.sp,
        fontWeight = FontWeight.Black,
        maxLines = 1,
        softWrap = false,
        letterSpacing = 2.sp
    )
}

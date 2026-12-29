package com.roadbeacon.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import com.roadbeacon.app.model.SpeedScale
import com.roadbeacon.app.model.TextSizeOption
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min

/**
 * 5x7 dot-matrix bitmap font covering A-Z, 0-9, and common road-safety punctuation.
 * Each row is a 5-bit mask (MSB = leftmost column).
 */
private object DotMatrixFont5x7 {
    const val GLYPH_WIDTH = 5
    const val GLYPH_HEIGHT = 7
    const val CHAR_SPACING = 2

    private val glyphs: Map<Char, IntArray> = mapOf(
        ' ' to intArrayOf(0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00),
        'A' to intArrayOf(0x0E, 0x11, 0x11, 0x1F, 0x11, 0x11, 0x11),
        'B' to intArrayOf(0x1E, 0x11, 0x11, 0x1E, 0x11, 0x11, 0x1E),
        'C' to intArrayOf(0x0E, 0x11, 0x10, 0x10, 0x10, 0x11, 0x0E),
        'D' to intArrayOf(0x1C, 0x12, 0x11, 0x11, 0x11, 0x12, 0x1C),
        'E' to intArrayOf(0x1F, 0x10, 0x10, 0x1E, 0x10, 0x10, 0x1F),
        'F' to intArrayOf(0x1F, 0x10, 0x10, 0x1E, 0x10, 0x10, 0x10),
        'G' to intArrayOf(0x0E, 0x11, 0x10, 0x17, 0x11, 0x11, 0x0F),
        'H' to intArrayOf(0x11, 0x11, 0x11, 0x1F, 0x11, 0x11, 0x11),
        'I' to intArrayOf(0x0E, 0x04, 0x04, 0x04, 0x04, 0x04, 0x0E),
        'J' to intArrayOf(0x07, 0x02, 0x02, 0x02, 0x12, 0x12, 0x0C),
        'K' to intArrayOf(0x11, 0x12, 0x14, 0x18, 0x14, 0x12, 0x11),
        'L' to intArrayOf(0x10, 0x10, 0x10, 0x10, 0x10, 0x10, 0x1F),
        'M' to intArrayOf(0x11, 0x1B, 0x15, 0x15, 0x11, 0x11, 0x11),
        'N' to intArrayOf(0x11, 0x19, 0x15, 0x13, 0x11, 0x11, 0x11),
        'O' to intArrayOf(0x0E, 0x11, 0x11, 0x11, 0x11, 0x11, 0x0E),
        'P' to intArrayOf(0x1E, 0x11, 0x11, 0x1E, 0x10, 0x10, 0x10),
        'Q' to intArrayOf(0x0E, 0x11, 0x11, 0x11, 0x15, 0x12, 0x0D),
        'R' to intArrayOf(0x1E, 0x11, 0x11, 0x1E, 0x14, 0x12, 0x11),
        'S' to intArrayOf(0x0F, 0x10, 0x10, 0x0E, 0x01, 0x01, 0x1E),
        'T' to intArrayOf(0x1F, 0x04, 0x04, 0x04, 0x04, 0x04, 0x04),
        'U' to intArrayOf(0x11, 0x11, 0x11, 0x11, 0x11, 0x11, 0x0E),
        'V' to intArrayOf(0x11, 0x11, 0x11, 0x11, 0x11, 0x0A, 0x04),
        'W' to intArrayOf(0x11, 0x11, 0x11, 0x15, 0x15, 0x1B, 0x11),
        'X' to intArrayOf(0x11, 0x11, 0x0A, 0x04, 0x0A, 0x11, 0x11),
        'Y' to intArrayOf(0x11, 0x11, 0x0A, 0x04, 0x04, 0x04, 0x04),
        'Z' to intArrayOf(0x1F, 0x01, 0x02, 0x04, 0x08, 0x10, 0x1F),
        '0' to intArrayOf(0x0E, 0x11, 0x13, 0x15, 0x19, 0x11, 0x0E),
        '1' to intArrayOf(0x04, 0x0C, 0x04, 0x04, 0x04, 0x04, 0x0E),
        '2' to intArrayOf(0x0E, 0x11, 0x01, 0x06, 0x08, 0x10, 0x1F),
        '3' to intArrayOf(0x1E, 0x01, 0x01, 0x0E, 0x01, 0x01, 0x1E),
        '4' to intArrayOf(0x02, 0x06, 0x0A, 0x12, 0x1F, 0x02, 0x02),
        '5' to intArrayOf(0x1F, 0x10, 0x1E, 0x01, 0x01, 0x11, 0x0E),
        '6' to intArrayOf(0x0E, 0x10, 0x1E, 0x11, 0x11, 0x11, 0x0E),
        '7' to intArrayOf(0x1F, 0x01, 0x02, 0x04, 0x08, 0x08, 0x08),
        '8' to intArrayOf(0x0E, 0x11, 0x11, 0x0E, 0x11, 0x11, 0x0E),
        '9' to intArrayOf(0x0E, 0x11, 0x11, 0x0F, 0x01, 0x02, 0x0C),
        '-' to intArrayOf(0x00, 0x00, 0x00, 0x1F, 0x00, 0x00, 0x00),
        '!' to intArrayOf(0x04, 0x04, 0x04, 0x04, 0x04, 0x00, 0x04),
        '?' to intArrayOf(0x0E, 0x11, 0x01, 0x06, 0x04, 0x00, 0x04),
        '.' to intArrayOf(0x00, 0x00, 0x00, 0x00, 0x00, 0x0C, 0x0C),
        ',' to intArrayOf(0x00, 0x00, 0x00, 0x00, 0x04, 0x04, 0x08),
        ':' to intArrayOf(0x00, 0x0C, 0x0C, 0x00, 0x0C, 0x0C, 0x00),
        '/' to intArrayOf(0x01, 0x02, 0x02, 0x04, 0x08, 0x08, 0x10),
        '+' to intArrayOf(0x00, 0x04, 0x04, 0x1F, 0x04, 0x04, 0x00),
        '&' to intArrayOf(0x0C, 0x12, 0x14, 0x08, 0x15, 0x12, 0x0D),
        '<' to intArrayOf(0x02, 0x04, 0x08, 0x10, 0x08, 0x04, 0x02),
        '>' to intArrayOf(0x08, 0x04, 0x02, 0x01, 0x02, 0x04, 0x08)
    )

    private val fallbackGlyph = intArrayOf(0x1F, 0x11, 0x15, 0x15, 0x15, 0x11, 0x1F)

    fun buildColumns(text: String): List<Int> {
        val clean = text.uppercase().ifBlank { "STOP" }
        val columns = ArrayList<Int>(clean.length * (GLYPH_WIDTH + CHAR_SPACING) + 8)
        for (ch in clean) {
            val rows = glyphs[ch] ?: fallbackGlyph
            for (bit in (GLYPH_WIDTH - 1) downTo 0) {
                var colMask = 0
                for (r in 0 until GLYPH_HEIGHT) {
                    if ((rows[r] and (1 shl bit)) != 0) {
                        colMask = colMask or (1 shl r)
                    }
                }
                columns.add(colMask)
            }
            repeat(CHAR_SPACING) { columns.add(0) }
        }
        // Extra blank columns between repeating marquee loops
        repeat(8) { columns.add(0) }
        return columns
    }
}

/**
 * Hardware-style LED dot-matrix marquee canvas with unlit diode grid, glowing halos,
 * and smooth continuous horizontal scrolling.
 */
@Composable
fun LedDotMatrixCanvas(
    text: String,
    color: Color,
    scrollSpeedLevel: Float,
    textSize: TextSizeOption,
    modifier: Modifier = Modifier
) {
    val columns = remember(text) { DotMatrixFont5x7.buildColumns(text) }
    val density = LocalDensity.current
    val speedPxPerSec = with(density) { SpeedScale.scrollDpPerSecond(scrollSpeedLevel) * density.density }

    var scrollOffsetPx by remember(text) { mutableFloatStateOf(0f) }

    LaunchedEffect(text, speedPxPerSec) {
        var lastFrameNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dtSeconds = ((now - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.08f)
            lastFrameNanos = now
            scrollOffsetPx += speedPxPerSec * dtSeconds
        }
    }

    val glowColor = remember(color) { color.copy(alpha = 0.28f) }
    val hotCoreColor = remember(color) { Color.White.copy(alpha = 0.55f) }
    val unlitDotColor = remember { Color(0xFF1A1E24) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (size.width <= 0f || size.height <= 0f || columns.isEmpty()) return@Canvas

        // Fit 7 LED rows vertically inside the available area, scaled by TextSizeOption
        val basePitch = (size.height * 0.72f) / DotMatrixFont5x7.GLYPH_HEIGHT
        val pitch = min(basePitch * textSize.ledDotScale, (size.height * 0.90f) / DotMatrixFont5x7.GLYPH_HEIGHT)
            .coerceAtLeast(6f)
        val dotRadius = pitch * 0.37f
        val glowRadius = pitch * 0.56f

        val totalMessageWidth = (columns.size * pitch).coerceAtLeast(pitch)
        val wrappedScroll = scrollOffsetPx % totalMessageWidth

        val gridHeight = DotMatrixFont5x7.GLYPH_HEIGHT * pitch
        val topOffset = (size.height - gridHeight) / 2f + pitch * 0.5f

        val visibleCols = ceil(size.width / pitch).toInt() + 2
        val firstColIndex = floor(wrappedScroll / pitch).toInt()
        val pixelShift = wrappedScroll - (firstColIndex * pitch)

        for (screenCol in 0..visibleCols) {
            val cx = screenCol * pitch - pixelShift + pitch * 0.5f
            if (cx < -pitch || cx > size.width + pitch) continue

            val msgCol = ((firstColIndex + screenCol) % columns.size + columns.size) % columns.size
            val mask = columns[msgCol]

            for (row in 0 until DotMatrixFont5x7.GLYPH_HEIGHT) {
                val cy = topOffset + row * pitch
                val center = Offset(cx, cy)
                val isLit = (mask and (1 shl row)) != 0

                if (isLit) {
                    drawCircle(color = glowColor, radius = glowRadius, center = center)
                    drawCircle(color = color, radius = dotRadius, center = center)
                    drawCircle(color = hotCoreColor, radius = dotRadius * 0.42f, center = center)
                } else {
                    drawCircle(color = unlitDotColor, radius = dotRadius * 0.78f, center = center)
                }
            }
        }
    }
}

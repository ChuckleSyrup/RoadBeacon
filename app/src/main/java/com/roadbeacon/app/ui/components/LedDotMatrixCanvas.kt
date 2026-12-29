package com.roadbeacon.app.ui.components

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Color as AndroidColor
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import com.roadbeacon.app.engine.LedDotMatrixEngine
import com.roadbeacon.app.model.SpeedScale
import com.roadbeacon.app.model.TextSizeOption
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Dynamic on-device rasterizer that converts any Android keyboard emoji or Unicode symbol
 * not in the curated sprite table into a vibrant 9x9 RGB LED dot-matrix glyph.
 */
private object AndroidEmojiDotRasterizer {
    private const val GRID_SIZE = LedDotMatrixEngine.MATRIX_ROWS
    private const val CELL_PX = 4
    private const val BITMAP_SIZE = GRID_SIZE * CELL_PX // 36x36 supersampled grid

    fun rasterize(grapheme: String): List<IntArray>? {
        if (grapheme.isBlank()) return null

        val bitmap = Bitmap.createBitmap(BITMAP_SIZE, BITMAP_SIZE, Bitmap.Config.ARGB_8888)
        try {
            val canvas = android.graphics.Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = BITMAP_SIZE * 0.76f
                textAlign = Paint.Align.CENTER
            }
            val metrics = paint.fontMetrics
            val baseline = BITMAP_SIZE / 2f - (metrics.ascent + metrics.descent) / 2f
            canvas.drawText(grapheme, BITMAP_SIZE / 2f, baseline, paint)

            val rawCols = Array(GRID_SIZE) { IntArray(GRID_SIZE) }
            var firstNonEmpty = GRID_SIZE
            var lastNonEmpty = -1

            for (gx in 0 until GRID_SIZE) {
                var colHasLit = false
                for (gy in 0 until GRID_SIZE) {
                    var sumR = 0L
                    var sumG = 0L
                    var sumB = 0L
                    var sumA = 0L
                    var litCount = 0

                    val startX = gx * CELL_PX
                    val startY = gy * CELL_PX
                    for (py in startY until startY + CELL_PX) {
                        for (px in startX until startX + CELL_PX) {
                            val pixel = bitmap.getPixel(px, py)
                            val a = AndroidColor.alpha(pixel)
                            if (a >= 56) {
                                sumR += AndroidColor.red(pixel) * a
                                sumG += AndroidColor.green(pixel) * a
                                sumB += AndroidColor.blue(pixel) * a
                                sumA += a
                                litCount++
                            }
                        }
                    }

                    // Light LED diode if at least ~25% of the supersampled cell is covered
                    if (litCount >= 4 && sumA > 0L) {
                        var r = (sumR / sumA).toInt()
                        var g = (sumG / sumA).toInt()
                        var b = (sumB / sumA).toInt()

                        // Gently lift very dark outlines so emojis remain readable on black LED backing
                        val peak = max(r, max(g, b))
                        if (peak < 75) {
                            val lift = 75 - peak
                            r = (r + lift).coerceAtMost(255)
                            g = (g + lift).coerceAtMost(255)
                            b = (b + lift).coerceAtMost(255)
                        }

                        rawCols[gx][gy] = AndroidColor.rgb(r, g, b)
                        colHasLit = true
                    }
                }
                if (colHasLit) {
                    if (gx < firstNonEmpty) firstNonEmpty = gx
                    if (gx > lastNonEmpty) lastNonEmpty = gx
                }
            }

            if (lastNonEmpty < firstNonEmpty) return null
            val trimmed = ArrayList<IntArray>(lastNonEmpty - firstNonEmpty + 1)
            for (c in firstNonEmpty..lastNonEmpty) {
                trimmed.add(rawCols[c])
            }
            return trimmed
        } catch (_: Throwable) {
            return null
        } finally {
            bitmap.recycle()
        }
    }
}

/**
 * Hardware-style RGB LED dot-matrix marquee canvas supporting full ASCII text and
 * vibrant multi-color emojis over an unlit diode matrix with smooth continuous scrolling.
 */
@Composable
fun LedDotMatrixCanvas(
    text: String,
    color: Color,
    scrollSpeedLevel: Float,
    textSize: TextSizeOption,
    modifier: Modifier = Modifier
) {
    val textColorArgb = color.toArgb()
    val columns = remember(text, textColorArgb) {
        LedDotMatrixEngine.buildMatrixColumns(
            text = text,
            textColorArgb = textColorArgb,
            fallbackRasterizer = AndroidEmojiDotRasterizer::rasterize
        )
    }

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

    val unlitDotColor = remember { Color(0xFF1A1E24) }
    val hotCoreColor = remember { Color.White.copy(alpha = 0.48f) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (size.width <= 0f || size.height <= 0f || columns.isEmpty()) return@Canvas

        val rows = LedDotMatrixEngine.MATRIX_ROWS
        val basePitch = (size.height * 0.78f) / rows
        val pitch = min(basePitch * textSize.ledDotScale, (size.height * 0.94f) / rows)
            .coerceAtLeast(6f)
        val dotRadius = pitch * 0.37f
        val glowRadius = pitch * 0.56f

        val totalMessageWidth = (columns.size * pitch).coerceAtLeast(pitch)
        val wrappedScroll = scrollOffsetPx % totalMessageWidth

        val gridHeight = rows * pitch
        val topOffset = (size.height - gridHeight) / 2f + pitch * 0.5f

        val visibleCols = ceil(size.width / pitch).toInt() + 2
        val firstColIndex = floor(wrappedScroll / pitch).toInt()
        val pixelShift = wrappedScroll - (firstColIndex * pitch)

        for (screenCol in 0..visibleCols) {
            val cx = screenCol * pitch - pixelShift + pitch * 0.5f
            if (cx < -pitch || cx > size.width + pitch) continue

            val msgCol = ((firstColIndex + screenCol) % columns.size + columns.size) % columns.size
            val colColors = columns[msgCol]

            for (row in 0 until rows) {
                val cy = topOffset + row * pitch
                val center = Offset(cx, cy)
                val dotArgb = colColors[row]

                if (dotArgb != 0) {
                    val dotColor = Color(dotArgb)
                    drawCircle(color = dotColor.copy(alpha = 0.28f), radius = glowRadius, center = center)
                    drawCircle(color = dotColor, radius = dotRadius, center = center)
                    drawCircle(color = hotCoreColor, radius = dotRadius * 0.38f, center = center)
                } else {
                    drawCircle(color = unlitDotColor, radius = dotRadius * 0.76f, center = center)
                }
            }
        }
    }
}

package com.roadbeacon.app

import com.roadbeacon.app.engine.LedDotMatrixEngine
import com.roadbeacon.app.model.PresetManager
import com.roadbeacon.app.model.SpeedScale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LedDotMatrixEngineTest {

    @Test
    fun splitGraphemesKeepsMultiCodepointEmojisIntact() {
        val text = "\uD83D\uDEA8 STOP \u26A0\uFE0F"
        val graphemes = LedDotMatrixEngine.splitGraphemes(text)
        assertEquals(listOf("\uD83D\uDEA8", " ", "S", "T", "O", "P", " ", "\u26A0\uFE0F"), graphemes)
    }

    @Test
    fun curatedRoadSafetyEmojisRenderMultiColorLedColumns() {
        val amber = 0xFFFF8C00.toInt()
        val columns = LedDotMatrixEngine.buildMatrixColumns("\uD83D\uDEA8 STOP \u26A0\uFE0F", amber)

        assertTrue(LedDotMatrixEngine.hasCuratedEmoji("\uD83D\uDEA8"))
        assertTrue(LedDotMatrixEngine.hasCuratedEmoji("\u26A0\uFE0F"))
        assertTrue(columns.all { it.size == LedDotMatrixEngine.MATRIX_ROWS })

        // Verify distinct RGB colors beyond just the base amber text color
        val uniqueLitColors = columns.flatMap { it.toList() }.filter { it != 0 }.toSet()
        assertTrue("Expected RGB emoji colors plus text color, got $uniqueLitColors", uniqueLitColors.size >= 3)
    }

    @Test
    fun unknownKeyboardEmojiInvokesDynamicFallbackRasterizer() {
        val ambulance = "\uD83D\uDE91"
        assertFalse(LedDotMatrixEngine.hasCuratedEmoji(ambulance))

        var rasterizedInput: String? = null
        val customSprite = listOf(IntArray(LedDotMatrixEngine.MATRIX_ROWS) { 0xFFFFFFFF.toInt() })

        val cols = LedDotMatrixEngine.buildMatrixColumns(
            text = ambulance,
            textColorArgb = 0xFFFF8C00.toInt(),
            fallbackRasterizer = { grapheme ->
                rasterizedInput = grapheme
                customSprite
            }
        )

        assertEquals(ambulance, rasterizedInput)
        assertTrue(cols.any { col -> col.all { it == 0xFFFFFFFF.toInt() } })
    }

    @Test
    fun veryFastScrollSpeedReachesHighBillboardVelocity() {
        val fast = SpeedScale.scrollDpPerSecond(1.0f)
        assertTrue("Expected Very Fast scroll speed >= 1000 dp/s, got $fast", fast >= 1000f)
    }

    @Test
    fun presetSanitizeDoesNotSplitTrailingEmojiSurrogatePair() {
        // 79 ASCII chars + 2-char surrogate pair emoji -> truncating at 80 must drop orphan high surrogate
        val raw = "A".repeat(79) + "\uD83D\uDEA8"
        val sanitized = PresetManager.sanitize(raw)
        assertEquals(79, sanitized.length)
        assertFalse(Character.isHighSurrogate(sanitized.last()))
    }
}

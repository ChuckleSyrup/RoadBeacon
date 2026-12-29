package com.roadbeacon.app.engine

import java.text.BreakIterator

/**
 * Pure-Kotlin 9-row RGB LED dot-matrix layout engine.
 * - Uses BreakIterator grapheme segmentation so multi-codepoint emojis (surrogate pairs,
 *   variation selectors, ZWJ sequences, flags) are never split.
 * - Renders crisp 5x7 ASCII characters centered vertically in the user's chosen text color.
 * - Includes hand-crafted 9x9 RGB pixel-art sprites for popular road-safety emojis and
 *   delegates any other keyboard emoji to an optional platform bitmap rasterizer.
 */
object LedDotMatrixEngine {
    const val MATRIX_ROWS = 9
    private const val ASCII_WIDTH = 5
    private const val ASCII_HEIGHT = 7
    private const val ASCII_TOP_OFFSET = 1
    private const val CHAR_SPACING_COLS = 2
    private const val LOOP_GAP_COLS = 8

    private val asciiGlyphs5x7: Map<Char, IntArray> = mapOf(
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
        '>' to intArrayOf(0x08, 0x04, 0x02, 0x01, 0x02, 0x04, 0x08),
        '(' to intArrayOf(0x02, 0x04, 0x08, 0x08, 0x08, 0x04, 0x02),
        ')' to intArrayOf(0x08, 0x04, 0x02, 0x02, 0x02, 0x04, 0x08)
    )

    private val fallbackAsciiGlyph = intArrayOf(0x1F, 0x11, 0x15, 0x15, 0x15, 0x11, 0x1F)

    // Color palette for curated 9x9 RGB LED emoji sprites
    private fun paletteColor(code: Char): Int = when (code) {
        'R' -> 0xFFFF1E1E.toInt() // Vivid Red
        'B' -> 0xFF1578FF.toInt() // Police Blue
        'Y' -> 0xFFFFEA00.toInt() // Neon Yellow
        'O' -> 0xFFFF8C00.toInt() // Safety Amber / Orange
        'W' -> 0xFFFFFFFF.toInt() // Pure White
        'G' -> 0xFF00E676.toInt() // Neon Green
        'C' -> 0xFF00E5FF.toInt() // Cyan
        'K' -> 0xFF475569.toInt() // Slate / Tire
        else -> 0
    }

    private fun parseSprite(rows: List<String>): List<IntArray> {
        val width = rows.maxOfOrNull { it.length } ?: 0
        val cols = ArrayList<IntArray>(width)
        for (c in 0 until width) {
            val col = IntArray(MATRIX_ROWS)
            for (r in 0 until MATRIX_ROWS) {
                val ch = rows.getOrNull(r)?.getOrNull(c) ?: '.'
                col[r] = paletteColor(ch)
            }
            cols.add(col)
        }
        return cols
    }

    private val curatedEmojiSprites: Map<String, List<IntArray>> = mapOf(
        // 🚨 Police / Emergency Siren
        "\uD83D\uDEA8" to parseSprite(
            listOf(
                ".Y..Y..Y.",
                "..Y.Y.Y..",
                "...RRR...",
                "..RRRRR..",
                ".RRRWWRR.",
                ".RRRRRRR.",
                ".RRRRRRR.",
                "KKKKKKKKK",
                "KKKKKKKKK"
            )
        ),
        // ⚠️ Warning Triangle
        "\u26A0" to parseSprite(
            listOf(
                "....Y....",
                "...YYY...",
                "...YRY...",
                "..YYRYY..",
                "..YYRYY..",
                ".YYYRYYY.",
                ".YYYYYYY.",
                "YYYYRYYYY",
                "YYYYYYYYY"
            )
        ),
        // 🛑 Stop Octagon
        "\uD83D\uDED1" to parseSprite(
            listOf(
                "..RRRRR..",
                ".RRRRRRR.",
                "RRRRRRRRR",
                "RRWWWWWWR",
                "RRRRRRRRR",
                "RRRRRRRRR",
                "RRRRRRRRR",
                ".RRRRRRR.",
                "..RRRRR.."
            )
        ),
        // 🚧 Roadwork / Construction Barrier
        "\uD83D\uDEA7" to parseSprite(
            listOf(
                ".O.....O.",
                "OOWWOOWWO",
                "OWWOOWWOO",
                "WWOOWWOOW",
                "OOWWOOWWO",
                ".K.....K.",
                ".K.....K.",
                ".K.....K.",
                "KKK...KKK"
            )
        ),
        // 🚔 / 🚓 Police Car
        "\uD83D\uDE94" to parseSprite(
            listOf(
                "...R.B...",
                "..WWWWW..",
                ".WCCCCCW.",
                "WWWWWWWWW",
                "BBBBBBBBB",
                "YWWWWWWWY",
                "WWWWWWWWW",
                ".KK...KK.",
                ".KK...KK."
            )
        ),
        "\uD83D\uDE93" to parseSprite(
            listOf(
                "...R.B...",
                "..WWWWW..",
                ".WCCCCCW.",
                "WWWWWWWWW",
                "BBBBBBBBB",
                "YWWWWWWWY",
                "WWWWWWWWW",
                ".KK...KK.",
                ".KK...KK."
            )
        ),
        // 🚗 Car
        "\uD83D\uDE97" to parseSprite(
            listOf(
                ".........",
                "..RRRRR..",
                ".RCCCCCR.",
                "RRRRRRRRR",
                "YRRRRRRRY",
                "RRRRRRRRR",
                ".KK...KK.",
                ".KK...KK.",
                "........."
            )
        ),
        // ❤️ Red Heart
        "\u2764" to parseSprite(
            listOf(
                ".........",
                ".RR...RR.",
                "RRRR.RRRR",
                "RRRRRRRRR",
                "RRRRRRRRR",
                ".RRRRRRR.",
                "..RRRRR..",
                "...RRR...",
                "....R...."
            )
        ),
        // 🔥 Fire
        "\uD83D\uDD25" to parseSprite(
            listOf(
                "....R....",
                "...RRO...",
                "..RROO...",
                ".RROOOR..",
                ".ROYYOR..",
                "ROYYYYOR.",
                "ROYYYYOR.",
                ".ROYYOR..",
                "..OOOO..."
            )
        ),
        // ⚡ High Voltage / Lightning
        "\u26A1" to parseSprite(
            listOf(
                "....YY...",
                "...YYY...",
                "..YYY....",
                ".YYYYYY..",
                "..YYYYY..",
                "....YYY..",
                "...YYY...",
                "..YY.....",
                ".Y......."
            )
        ),
        // ➡️ Right Arrow
        "\u27A1" to parseSprite(
            listOf(
                "....G....",
                ".....GG..",
                "......GG.",
                "GGGGGGGGG",
                "GGGGGGGGG",
                "GGGGGGGGG",
                "......GG.",
                ".....GG..",
                "....G...."
            )
        ),
        // ⬅️ Left Arrow
        "\u2B05" to parseSprite(
            listOf(
                "....G....",
                "..GG.....",
                ".GG......",
                "GGGGGGGGG",
                "GGGGGGGGG",
                "GGGGGGGGG",
                ".GG......",
                "..GG.....",
                "....G...."
            )
        ),
        // ⬆️ Up Arrow
        "\u2B06" to parseSprite(
            listOf(
                "....G....",
                "...GGG...",
                "..GGGGG..",
                ".GGGGGGG.",
                "...GGG...",
                "...GGG...",
                "...GGG...",
                "...GGG...",
                "...GGG..."
            )
        ),
        // ⬇️ Down Arrow
        "\u2B07" to parseSprite(
            listOf(
                "...GGG...",
                "...GGG...",
                "...GGG...",
                "...GGG...",
                "...GGG...",
                ".GGGGGGG.",
                "..GGGGG..",
                "...GGG...",
                "....G...."
            )
        ),
        // 👍 Thumbs Up
        "\uD83D\uDC4D" to parseSprite(
            listOf(
                "....YY...",
                "....YY...",
                "...YYY...",
                "BB.YYYYY.",
                "BB.YYYYYY",
                "BB.YYYYYY",
                "BB.YYYYY.",
                "BB.YYYYY.",
                "........."
            )
        ),
        // 🙏 Folded Hands
        "\uD83D\uDE4F" to parseSprite(
            listOf(
                "....Y....",
                "...YYY...",
                "...YYY...",
                "..YYOYY..",
                "..YYOYY..",
                ".YYYOYYY.",
                ".YYYOYYY.",
                "BBB.O.BBB",
                "BBB...BBB"
            )
        ),
        // 😀 / 😊 / 🙂 Smiley
        "\uD83D\uDE00" to parseSprite(
            listOf(
                "..YYYYY..",
                ".YYYYYYY.",
                "YYKYYYKYY",
                "YYYYYYYYY",
                "YYYYYYYYY",
                "YYKYYYKYY",
                "YYYKKKYYY",
                ".YYYYYYY.",
                "..YYYYY.."
            )
        ),
        "\uD83D\uDE0A" to parseSprite(
            listOf(
                "..YYYYY..",
                ".YYYYYYY.",
                "YYKYYYKYY",
                "YYYYYYYYY",
                "YORRRRROY",
                "YYKYYYKYY",
                "YYYKKKYYY",
                ".YYYYYYY.",
                "..YYYYY.."
            )
        ),
        // 🆘 SOS Button
        "\uD83C\uDD98" to parseSprite(
            listOf(
                ".RRRRRRR.",
                "RRRRRRRRR",
                "RRWWWWWWR",
                "RRWRRRWWR",
                "RRWWWWWWR",
                "RRWRRRWWR",
                "RRWWWWWWR",
                "RRRRRRRRR",
                ".RRRRRRR."
            )
        )
    )

    fun splitGraphemes(text: String): List<String> {
        if (text.isEmpty()) return emptyList()
        val iterator = BreakIterator.getCharacterInstance()
        iterator.setText(text)
        val result = ArrayList<String>(text.length)
        var start = iterator.first()
        var end = iterator.next()
        while (end != BreakIterator.DONE) {
            result.add(text.substring(start, end))
            start = end
            end = iterator.next()
        }
        return result
    }

    fun normalizeEmojiKey(grapheme: String): String =
        grapheme.replace("\uFE0F", "").replace("\uFE0E", "")

    fun hasCuratedEmoji(grapheme: String): Boolean =
        curatedEmojiSprites.containsKey(normalizeEmojiKey(grapheme))

    /**
     * Converts any text (including ASCII and emojis) into a sequence of vertical
     * 9-row ARGB dot-color columns for smooth infinite LED marquee rendering.
     */
    fun buildMatrixColumns(
        text: String,
        textColorArgb: Int,
        fallbackRasterizer: ((String) -> List<IntArray>?)? = null
    ): List<IntArray> {
        val clean = text.trim().ifEmpty { "STOP" }
        val graphemes = splitGraphemes(clean)
        val columns = ArrayList<IntArray>(graphemes.size * 8 + LOOP_GAP_COLS)

        for (grapheme in graphemes) {
            val emojiKey = normalizeEmojiKey(grapheme)
            val curated = curatedEmojiSprites[emojiKey]
            when {
                curated != null -> {
                    columns.addAll(curated)
                    appendBlankColumns(columns, CHAR_SPACING_COLS)
                }

                grapheme.length == 1 && asciiGlyphs5x7.containsKey(grapheme[0].uppercaseChar()) -> {
                    appendAsciiGlyph(columns, asciiGlyphs5x7.getValue(grapheme[0].uppercaseChar()), textColorArgb)
                    appendBlankColumns(columns, CHAR_SPACING_COLS)
                }

                else -> {
                    val rasterized = fallbackRasterizer?.invoke(grapheme)
                    if (rasterized != null && rasterized.isNotEmpty()) {
                        columns.addAll(rasterized)
                    } else {
                        appendAsciiGlyph(columns, fallbackAsciiGlyph, textColorArgb)
                    }
                    appendBlankColumns(columns, CHAR_SPACING_COLS)
                }
            }
        }

        appendBlankColumns(columns, LOOP_GAP_COLS)
        return columns
    }

    private fun appendAsciiGlyph(
        target: MutableList<IntArray>,
        rows5x7: IntArray,
        colorArgb: Int
    ) {
        for (bit in (ASCII_WIDTH - 1) downTo 0) {
            val col = IntArray(MATRIX_ROWS)
            for (r in 0 until ASCII_HEIGHT) {
                if ((rows5x7[r] and (1 shl bit)) != 0) {
                    col[r + ASCII_TOP_OFFSET] = colorArgb
                }
            }
            target.add(col)
        }
    }

    private fun appendBlankColumns(target: MutableList<IntArray>, count: Int) {
        repeat(count) { target.add(IntArray(MATRIX_ROWS)) }
    }
}

package com.roadbeacon.app.model

object BeaconColors {
    const val BLACK: Long = 0xFF000000
    const val SAFETY_RED: Long = 0xFFFF1717
    const val TRAFFIC_AMBER: Long = 0xFFFF8C00
    const val STROBE_WHITE: Long = 0xFFFFFFFF
    const val NEON_YELLOW: Long = 0xFFFFEA00
    const val NEON_GREEN: Long = 0xFF00E676
}

enum class BeaconMode(
    val label: String,
    val shortLabel: String,
    val accentColorArgb: Long,
    val isStrobe: Boolean = false
) {
    RED_FLASH(
        label = "Red Flash",
        shortLabel = "RED",
        accentColorArgb = BeaconColors.SAFETY_RED
    ),
    ORANGE_HAZARD(
        label = "Orange Hazard",
        shortLabel = "ORANGE",
        accentColorArgb = BeaconColors.TRAFFIC_AMBER
    ),
    WHITE_STROBE(
        label = "White Strobe",
        shortLabel = "STROBE",
        accentColorArgb = BeaconColors.STROBE_WHITE,
        isStrobe = true
    ),
    RED_ORANGE_ALT(
        label = "Red / Orange Alt",
        shortLabel = "RED+ORG",
        accentColorArgb = BeaconColors.TRAFFIC_AMBER
    ),
    SOS(
        label = "SOS Signal",
        shortLabel = "SOS",
        accentColorArgb = BeaconColors.SAFETY_RED
    );

    companion object {
        fun fromNameOrDefault(name: String?): BeaconMode =
            entries.firstOrNull { it.name == name } ?: RED_FLASH
    }
}

enum class FlashSpeed(
    val label: String,
    val durationMultiplier: Float
) {
    SLOW("Slow", 1.6f),
    MEDIUM("Medium", 1.0f),
    FAST("Fast", 0.55f);

    companion object {
        fun fromNameOrDefault(name: String?): FlashSpeed =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}

enum class ScrollSpeed(
    val label: String,
    val dpPerSecond: Float
) {
    SLOW("Slow", 90f),
    MEDIUM("Medium", 165f),
    FAST("Fast", 265f);

    companion object {
        fun fromNameOrDefault(name: String?): ScrollSpeed =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}

enum class TextColorOption(
    val label: String,
    val argb: Long
) {
    WHITE("White", BeaconColors.STROBE_WHITE),
    AMBER("Amber", BeaconColors.TRAFFIC_AMBER),
    RED("Red", BeaconColors.SAFETY_RED),
    NEON_YELLOW("Yellow", BeaconColors.NEON_YELLOW),
    NEON_GREEN("Green", BeaconColors.NEON_GREEN);

    companion object {
        fun fromNameOrDefault(name: String?): TextColorOption =
            entries.firstOrNull { it.name == name } ?: AMBER
    }
}

enum class TextSizeOption(
    val label: String,
    val fontSizeSp: Float,
    val ledDotScale: Float
) {
    SMALL("S", 64f, 0.70f),
    MEDIUM("M", 96f, 0.92f),
    LARGE("L", 132f, 1.15f),
    XL("XL", 168f, 1.38f);

    companion object {
        fun fromNameOrDefault(name: String?): TextSizeOption =
            entries.firstOrNull { it.name == name } ?: LARGE
    }
}

enum class WhistleProfile(
    val label: String,
    val subtitle: String
) {
    PEA_WHISTLE(
        label = "Traffic Pea-Whistle",
        subtitle = "Classic trilled referee / marshal tone"
    ),
    EMERGENCY_HIGH(
        label = "Emergency High-Pitch",
        subtitle = "Piercing dual-tone outdoor rescue signal"
    );

    companion object {
        fun fromNameOrDefault(name: String?): WhistleProfile =
            entries.firstOrNull { it.name == name } ?: PEA_WHISTLE
    }
}

object DefaultPresets {
    val INITIAL: List<String> = listOf(
        "STOP",
        "SLOW DOWN",
        "CAUTION",
        "NEED HELP",
        "AWAS",
        "PELAN-PELAN",
        "HATI-HATI",
        "BUTUH BANTUAN"
    )
}

object PresetManager {
    private const val DELIMITER = "\u001F"
    private const val MAX_LENGTH = 80

    fun encode(presets: List<String>): String =
        presets
            .map { sanitize(it) }
            .filter { it.isNotEmpty() }
            .joinToString(DELIMITER)

    fun decode(raw: String?): List<String> {
        if (raw == null) return DefaultPresets.INITIAL
        if (raw.isEmpty()) return emptyList()
        return raw.split(DELIMITER)
            .map { sanitize(it) }
            .filter { it.isNotEmpty() }
    }

    fun sanitize(text: String): String =
        text.replace(DELIMITER, " ")
            .replace("\n", " ")
            .replace("\r", " ")
            .trim()
            .take(MAX_LENGTH)

    fun addPreset(current: List<String>, rawText: String): List<String> {
        val clean = sanitize(rawText)
        if (clean.isEmpty()) return current
        if (current.any { it.equals(clean, ignoreCase = true) }) return current
        return current + clean
    }

    fun updatePreset(current: List<String>, index: Int, rawText: String): List<String> {
        if (index !in current.indices) return current
        val clean = sanitize(rawText)
        if (clean.isEmpty()) return current
        return current.toMutableList().apply { this[index] = clean }
    }

    fun removePreset(current: List<String>, index: Int): List<String> {
        if (index !in current.indices) return current
        return current.toMutableList().apply { removeAt(index) }
    }
}

data class PersistedSettings(
    val beaconMode: BeaconMode = BeaconMode.RED_FLASH,
    val flashSpeed: FlashSpeed = FlashSpeed.MEDIUM,
    val runningText: String = DefaultPresets.INITIAL.first(),
    val presets: List<String> = DefaultPresets.INITIAL,
    val scrollSpeed: ScrollSpeed = ScrollSpeed.MEDIUM,
    val textColor: TextColorOption = TextColorOption.AMBER,
    val textSize: TextSizeOption = TextSizeOption.LARGE,
    val ledDotMatrixStyle: Boolean = false,
    val whistleProfile: WhistleProfile = WhistleProfile.PEA_WHISTLE,
    val autoMaxVolume: Boolean = false,
    val volumeButtonTrigger: Boolean = true,
    val autoMaxBrightness: Boolean = true,
    val strobeWarningAcknowledged: Boolean = false
)

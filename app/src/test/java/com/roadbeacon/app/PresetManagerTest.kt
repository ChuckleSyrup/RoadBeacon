package com.roadbeacon.app

import com.roadbeacon.app.model.DefaultPresets
import com.roadbeacon.app.model.PresetManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PresetManagerTest {

    @Test
    fun defaultsIncludeEnglishAndIndonesianRoadSafetyMessages() {
        assertTrue(DefaultPresets.INITIAL.contains("STOP"))
        assertTrue(DefaultPresets.INITIAL.contains("SLOW DOWN"))
        assertTrue(DefaultPresets.INITIAL.contains("CAUTION"))
        assertTrue(DefaultPresets.INITIAL.contains("NEED HELP"))
        assertTrue(DefaultPresets.INITIAL.contains("AWAS"))
        assertTrue(DefaultPresets.INITIAL.contains("PELAN-PELAN"))
        assertTrue(DefaultPresets.INITIAL.contains("HATI-HATI"))
        assertTrue(DefaultPresets.INITIAL.contains("BUTUH BANTUAN"))
    }

    @Test
    fun encodeDecodeRoundTripPreservesOrderAndSanitizesControlChars() {
        val input = listOf("STOP", "PULL OVER\nNOW", "HATI-HATI")
        val encoded = PresetManager.encode(input)
        val decoded = PresetManager.decode(encoded)
        assertEquals(listOf("STOP", "PULL OVER NOW", "HATI-HATI"), decoded)
    }

    @Test
    fun addUpdateRemovePresetsMaintainIntegrity() {
        val initial = listOf("STOP", "AWAS")
        val deduped = PresetManager.addPreset(initial, "stop")
        assertEquals(2, deduped.size)

        val added = PresetManager.addPreset(initial, "FLAT TIRE")
        assertEquals(listOf("STOP", "AWAS", "FLAT TIRE"), added)

        val edited = PresetManager.updatePreset(added, 2, "BAN BOCOR")
        assertEquals(listOf("STOP", "AWAS", "BAN BOCOR"), edited)

        val removed = PresetManager.removePreset(edited, 1)
        assertEquals(listOf("STOP", "BAN BOCOR"), removed)
    }
}

package com.roadbeacon.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.roadbeacon.app.model.BeaconMode
import com.roadbeacon.app.model.DefaultPresets
import com.roadbeacon.app.model.PersistedSettings
import com.roadbeacon.app.model.PresetManager
import com.roadbeacon.app.model.SpeedScale
import com.roadbeacon.app.model.TextColorOption
import com.roadbeacon.app.model.TextSizeOption
import com.roadbeacon.app.model.WhistleProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.roadBeaconDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "road_beacon_settings"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val BEACON_MODE = stringPreferencesKey("beacon_mode")
        val FLASH_SPEED_LEVEL = floatPreferencesKey("flash_speed_level")
        val RUNNING_TEXT = stringPreferencesKey("running_text")
        val PRESETS = stringPreferencesKey("presets")
        val SCROLL_SPEED_LEVEL = floatPreferencesKey("scroll_speed_level")
        val TEXT_COLOR = stringPreferencesKey("text_color")
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val LED_DOT_MATRIX = booleanPreferencesKey("led_dot_matrix")
        val WHISTLE_PROFILE = stringPreferencesKey("whistle_profile")
        val AUTO_MAX_VOLUME = booleanPreferencesKey("auto_max_volume")
        val VOLUME_BUTTON_TRIGGER = booleanPreferencesKey("volume_button_trigger")
        val AUTO_MAX_BRIGHTNESS = booleanPreferencesKey("auto_max_brightness")
        val STROBE_WARNING_ACK = booleanPreferencesKey("strobe_warning_ack")
    }

    val settingsFlow: Flow<PersistedSettings> = context.roadBeaconDataStore.data.map { prefs ->
        PersistedSettings(
            beaconMode = BeaconMode.fromNameOrDefault(prefs[Keys.BEACON_MODE]),
            flashSpeedLevel = SpeedScale.clamp(prefs[Keys.FLASH_SPEED_LEVEL] ?: SpeedScale.DEFAULT_LEVEL),
            runningText = prefs[Keys.RUNNING_TEXT]?.takeIf { it.isNotBlank() }
                ?: DefaultPresets.INITIAL.first(),
            presets = PresetManager.decode(prefs[Keys.PRESETS]),
            scrollSpeedLevel = SpeedScale.clamp(prefs[Keys.SCROLL_SPEED_LEVEL] ?: SpeedScale.DEFAULT_LEVEL),
            textColor = TextColorOption.fromNameOrDefault(prefs[Keys.TEXT_COLOR]),
            textSize = TextSizeOption.fromNameOrDefault(prefs[Keys.TEXT_SIZE]),
            ledDotMatrixStyle = prefs[Keys.LED_DOT_MATRIX] ?: false,
            whistleProfile = WhistleProfile.fromNameOrDefault(prefs[Keys.WHISTLE_PROFILE]),
            autoMaxVolume = prefs[Keys.AUTO_MAX_VOLUME] ?: false,
            volumeButtonTrigger = prefs[Keys.VOLUME_BUTTON_TRIGGER] ?: true,
            autoMaxBrightness = prefs[Keys.AUTO_MAX_BRIGHTNESS] ?: true,
            strobeWarningAcknowledged = prefs[Keys.STROBE_WARNING_ACK] ?: false
        )
    }

    suspend fun setBeaconMode(mode: BeaconMode) {
        context.roadBeaconDataStore.edit { it[Keys.BEACON_MODE] = mode.name }
    }

    suspend fun setFlashSpeedLevel(level: Float) {
        context.roadBeaconDataStore.edit { it[Keys.FLASH_SPEED_LEVEL] = SpeedScale.clamp(level) }
    }

    suspend fun setRunningText(text: String) {
        val clean = PresetManager.sanitize(text)
        context.roadBeaconDataStore.edit {
            it[Keys.RUNNING_TEXT] = clean.ifEmpty { DefaultPresets.INITIAL.first() }
        }
    }

    suspend fun savePresets(presets: List<String>) {
        context.roadBeaconDataStore.edit {
            it[Keys.PRESETS] = PresetManager.encode(presets)
        }
    }

    suspend fun setScrollSpeedLevel(level: Float) {
        context.roadBeaconDataStore.edit { it[Keys.SCROLL_SPEED_LEVEL] = SpeedScale.clamp(level) }
    }

    suspend fun setTextColor(color: TextColorOption) {
        context.roadBeaconDataStore.edit { it[Keys.TEXT_COLOR] = color.name }
    }

    suspend fun setTextSize(size: TextSizeOption) {
        context.roadBeaconDataStore.edit { it[Keys.TEXT_SIZE] = size.name }
    }

    suspend fun setLedDotMatrixStyle(enabled: Boolean) {
        context.roadBeaconDataStore.edit { it[Keys.LED_DOT_MATRIX] = enabled }
    }

    suspend fun setWhistleProfile(profile: WhistleProfile) {
        context.roadBeaconDataStore.edit { it[Keys.WHISTLE_PROFILE] = profile.name }
    }

    suspend fun setAutoMaxVolume(enabled: Boolean) {
        context.roadBeaconDataStore.edit { it[Keys.AUTO_MAX_VOLUME] = enabled }
    }

    suspend fun setVolumeButtonTrigger(enabled: Boolean) {
        context.roadBeaconDataStore.edit { it[Keys.VOLUME_BUTTON_TRIGGER] = enabled }
    }

    suspend fun setAutoMaxBrightness(enabled: Boolean) {
        context.roadBeaconDataStore.edit { it[Keys.AUTO_MAX_BRIGHTNESS] = enabled }
    }

    suspend fun setStrobeWarningAcknowledged(acknowledged: Boolean) {
        context.roadBeaconDataStore.edit { it[Keys.STROBE_WARNING_ACK] = acknowledged }
    }
}

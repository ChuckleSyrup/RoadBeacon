package com.roadbeacon.app.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.roadbeacon.app.data.PreferencesRepository
import com.roadbeacon.app.model.BeaconMode
import com.roadbeacon.app.model.DefaultPresets
import com.roadbeacon.app.model.FlashSpeed
import com.roadbeacon.app.model.PersistedSettings
import com.roadbeacon.app.model.PresetManager
import com.roadbeacon.app.model.ScrollSpeed
import com.roadbeacon.app.model.TextColorOption
import com.roadbeacon.app.model.TextSizeOption
import com.roadbeacon.app.model.WhistleProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ControlSheetTab(val label: String) {
    LIGHTS("Lights"),
    TEXT("Text"),
    WHISTLE("Whistle"),
    SAFETY("Safety")
}

private data class SessionState(
    val isBeaconActive: Boolean = false,
    val isRunningTextActive: Boolean = false,
    val hudVisible: Boolean = true,
    val isScreenLocked: Boolean = false,
    val isLandscapeLocked: Boolean = false,
    val isHoldWhistleActive: Boolean = false,
    val isContinuousWhistleActive: Boolean = false,
    val isVolumeKeyWhistleActive: Boolean = false,
    val activeSheetTab: ControlSheetTab? = null,
    val showStrobeWarningDialog: Boolean = false,
    val pendingStartComboWithStrobe: Boolean = false
)

data class RoadBeaconUiState(
    val settings: PersistedSettings = PersistedSettings(),
    val isBeaconActive: Boolean = false,
    val isRunningTextActive: Boolean = false,
    val hudVisible: Boolean = true,
    val isScreenLocked: Boolean = false,
    val isLandscapeLocked: Boolean = false,
    val isHoldWhistleActive: Boolean = false,
    val isContinuousWhistleActive: Boolean = false,
    val isVolumeKeyWhistleActive: Boolean = false,
    val activeSheetTab: ControlSheetTab? = null,
    val showStrobeWarningDialog: Boolean = false
) {
    val isAnyVisualActive: Boolean
        get() = isBeaconActive || isRunningTextActive

    val isStandby: Boolean
        get() = !isBeaconActive && !isRunningTextActive

    val isWhistleBlowing: Boolean
        get() = isHoldWhistleActive || isContinuousWhistleActive || isVolumeKeyWhistleActive

    val shouldKeepScreenOn: Boolean
        get() = isAnyVisualActive || isWhistleBlowing

    val shouldBoostBrightness: Boolean
        get() = isAnyVisualActive && settings.autoMaxBrightness
}

class RoadBeaconViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PreferencesRepository(application.applicationContext)
    private val sessionState = MutableStateFlow(SessionState())

    val uiState: StateFlow<RoadBeaconUiState> = combine(
        repository.settingsFlow,
        sessionState
    ) { settings, session ->
        RoadBeaconUiState(
            settings = settings,
            isBeaconActive = session.isBeaconActive,
            isRunningTextActive = session.isRunningTextActive,
            hudVisible = session.hudVisible,
            isScreenLocked = session.isScreenLocked,
            isLandscapeLocked = session.isLandscapeLocked,
            isHoldWhistleActive = session.isHoldWhistleActive,
            isContinuousWhistleActive = session.isContinuousWhistleActive,
            isVolumeKeyWhistleActive = session.isVolumeKeyWhistleActive,
            activeSheetTab = session.activeSheetTab,
            showStrobeWarningDialog = session.showStrobeWarningDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RoadBeaconUiState()
    )

    // --- Beacon controls ---

    fun startBeacon(mode: BeaconMode) {
        if (mode.isStrobe && !uiState.value.settings.strobeWarningAcknowledged) {
            sessionState.update {
                it.copy(
                    showStrobeWarningDialog = true,
                    pendingStartComboWithStrobe = false
                )
            }
            return
        }
        viewModelScope.launch { repository.setBeaconMode(mode) }
        sessionState.update {
            it.copy(
                isBeaconActive = true,
                hudVisible = true,
                activeSheetTab = null
            )
        }
    }

    fun selectBeaconMode(mode: BeaconMode) {
        val current = uiState.value
        if (mode.isStrobe && current.isBeaconActive && !current.settings.strobeWarningAcknowledged) {
            sessionState.update {
                it.copy(
                    showStrobeWarningDialog = true,
                    pendingStartComboWithStrobe = current.isRunningTextActive
                )
            }
            return
        }
        viewModelScope.launch { repository.setBeaconMode(mode) }
    }

    fun toggleBeacon() {
        val current = uiState.value
        if (current.isBeaconActive) {
            sessionState.update {
                val stillActive = it.isRunningTextActive
                it.copy(
                    isBeaconActive = false,
                    isScreenLocked = if (stillActive) it.isScreenLocked else false,
                    hudVisible = true
                )
            }
        } else {
            startBeacon(current.settings.beaconMode)
        }
    }

    fun startCombo(mode: BeaconMode = uiState.value.settings.beaconMode) {
        if (mode.isStrobe && !uiState.value.settings.strobeWarningAcknowledged) {
            sessionState.update {
                it.copy(
                    showStrobeWarningDialog = true,
                    pendingStartComboWithStrobe = true
                )
            }
            return
        }
        viewModelScope.launch { repository.setBeaconMode(mode) }
        sessionState.update {
            it.copy(
                isBeaconActive = true,
                isRunningTextActive = true,
                hudVisible = true,
                activeSheetTab = null
            )
        }
    }

    fun confirmStrobeWarning() {
        val startCombo = sessionState.value.pendingStartComboWithStrobe
        viewModelScope.launch {
            repository.setStrobeWarningAcknowledged(true)
            repository.setBeaconMode(BeaconMode.WHITE_STROBE)
        }
        sessionState.update {
            it.copy(
                isBeaconActive = true,
                isRunningTextActive = it.isRunningTextActive || startCombo,
                showStrobeWarningDialog = false,
                pendingStartComboWithStrobe = false,
                hudVisible = true,
                activeSheetTab = null
            )
        }
    }

    fun dismissStrobeWarning() {
        sessionState.update {
            it.copy(
                showStrobeWarningDialog = false,
                pendingStartComboWithStrobe = false
            )
        }
    }

    fun setFlashSpeed(speed: FlashSpeed) {
        viewModelScope.launch { repository.setFlashSpeed(speed) }
    }

    // --- Running Text controls ---

    fun startRunningText(customMessage: String? = null) {
        if (customMessage != null) {
            viewModelScope.launch { repository.setRunningText(customMessage) }
        }
        sessionState.update {
            it.copy(
                isRunningTextActive = true,
                hudVisible = true,
                activeSheetTab = null
            )
        }
    }

    fun toggleRunningText() {
        sessionState.update {
            val next = !it.isRunningTextActive
            val stillActive = next || it.isBeaconActive
            it.copy(
                isRunningTextActive = next,
                isScreenLocked = if (stillActive) it.isScreenLocked else false,
                hudVisible = true
            )
        }
    }

    fun setRunningText(text: String) {
        viewModelScope.launch { repository.setRunningText(text) }
    }

    fun setScrollSpeed(speed: ScrollSpeed) {
        viewModelScope.launch { repository.setScrollSpeed(speed) }
    }

    fun setTextColor(color: TextColorOption) {
        viewModelScope.launch { repository.setTextColor(color) }
    }

    fun setTextSize(size: TextSizeOption) {
        viewModelScope.launch { repository.setTextSize(size) }
    }

    fun setLedDotMatrixStyle(enabled: Boolean) {
        viewModelScope.launch { repository.setLedDotMatrixStyle(enabled) }
    }

    fun addPreset(text: String) {
        val updated = PresetManager.addPreset(uiState.value.settings.presets, text)
        viewModelScope.launch { repository.savePresets(updated) }
    }

    fun updatePreset(index: Int, newText: String) {
        val updated = PresetManager.updatePreset(uiState.value.settings.presets, index, newText)
        viewModelScope.launch { repository.savePresets(updated) }
    }

    fun removePreset(index: Int) {
        val updated = PresetManager.removePreset(uiState.value.settings.presets, index)
        viewModelScope.launch { repository.savePresets(updated) }
    }

    fun resetPresetsToDefault() {
        viewModelScope.launch { repository.savePresets(DefaultPresets.INITIAL) }
    }

    // --- Whistle controls ---

    fun setHoldWhistle(active: Boolean) {
        sessionState.update { it.copy(isHoldWhistleActive = active) }
    }

    fun toggleContinuousWhistle() {
        sessionState.update { it.copy(isContinuousWhistleActive = !it.isContinuousWhistleActive) }
    }

    fun setVolumeKeyWhistle(active: Boolean) {
        sessionState.update { it.copy(isVolumeKeyWhistleActive = active) }
    }

    fun setWhistleProfile(profile: WhistleProfile) {
        viewModelScope.launch { repository.setWhistleProfile(profile) }
    }

    fun setAutoMaxVolume(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoMaxVolume(enabled) }
    }

    fun setVolumeButtonTrigger(enabled: Boolean) {
        viewModelScope.launch { repository.setVolumeButtonTrigger(enabled) }
        if (!enabled) {
            sessionState.update { it.copy(isVolumeKeyWhistleActive = false) }
        }
    }

    // --- Field ergonomics & HUD controls ---

    fun setAutoMaxBrightness(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoMaxBrightness(enabled) }
    }

    fun toggleLandscapeLock() {
        sessionState.update { it.copy(isLandscapeLocked = !it.isLandscapeLocked) }
    }

    fun toggleHudVisibility() {
        sessionState.update {
            if (it.isScreenLocked || (!it.isBeaconActive && !it.isRunningTextActive)) {
                it
            } else {
                it.copy(hudVisible = !it.hudVisible)
            }
        }
    }

    fun engageScreenLock() {
        sessionState.update {
            if (!it.isBeaconActive && !it.isRunningTextActive) {
                it
            } else {
                it.copy(
                    isScreenLocked = true,
                    hudVisible = false,
                    activeSheetTab = null
                )
            }
        }
    }

    fun unlockScreen() {
        sessionState.update {
            it.copy(
                isScreenLocked = false,
                hudVisible = true
            )
        }
    }

    fun openControlSheet(tab: ControlSheetTab) {
        sessionState.update { it.copy(activeSheetTab = tab, hudVisible = true) }
    }

    fun closeControlSheet() {
        sessionState.update { it.copy(activeSheetTab = null) }
    }

    fun stopAllVisuals() {
        sessionState.update {
            it.copy(
                isBeaconActive = false,
                isRunningTextActive = false,
                isScreenLocked = false,
                hudVisible = true,
                activeSheetTab = null
            )
        }
    }

    /**
     * Background safety handler: immediately stops flashing lights, active whistle
     * triggers, and screen lock so the phone never blasts or strobes unattended.
     */
    fun onAppBackgrounded() {
        sessionState.update {
            it.copy(
                isBeaconActive = false,
                isRunningTextActive = false,
                isScreenLocked = false,
                hudVisible = true,
                isHoldWhistleActive = false,
                isContinuousWhistleActive = false,
                isVolumeKeyWhistleActive = false,
                activeSheetTab = null
            )
        }
    }
}

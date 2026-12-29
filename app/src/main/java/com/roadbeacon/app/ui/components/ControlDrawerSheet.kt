package com.roadbeacon.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roadbeacon.app.model.BeaconMode
import com.roadbeacon.app.model.SpeedScale
import com.roadbeacon.app.model.TextColorOption
import com.roadbeacon.app.model.TextSizeOption
import com.roadbeacon.app.model.WhistleProfile
import com.roadbeacon.app.state.ControlSheetTab
import com.roadbeacon.app.state.RoadBeaconUiState
import com.roadbeacon.app.ui.theme.RoadBeaconPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlDrawerSheet(
    uiState: RoadBeaconUiState,
    selectedTab: ControlSheetTab,
    onSelectTab: (ControlSheetTab) -> Unit,
    onDismiss: () -> Unit,
    onToggleBeacon: () -> Unit,
    onSelectBeaconMode: (BeaconMode) -> Unit,
    onSetFlashSpeedLevel: (Float) -> Unit,
    onToggleRunningText: () -> Unit,
    onSetRunningText: (String) -> Unit,
    onAddPreset: (String) -> Unit,
    onUpdatePreset: (Int, String) -> Unit,
    onRemovePreset: (Int) -> Unit,
    onResetPresets: () -> Unit,
    onSetScrollSpeedLevel: (Float) -> Unit,
    onSetTextColor: (TextColorOption) -> Unit,
    onSetTextSize: (TextSizeOption) -> Unit,
    onSetLedDotMatrix: (Boolean) -> Unit,
    onSetWhistleProfile: (WhistleProfile) -> Unit,
    onSetAutoMaxVolume: (Boolean) -> Unit,
    onSetVolumeButtonTrigger: (Boolean) -> Unit,
    onSetAutoMaxBrightness: (Boolean) -> Unit,
    onToggleFullscreenOrientation: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RoadBeaconPalette.Surface,
        contentColor = RoadBeaconPalette.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "RoadBeacon Controls",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close controls")
                }
            }

            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = RoadBeaconPalette.Surface,
                contentColor = RoadBeaconPalette.TrafficAmber
            ) {
                ControlSheetTab.entries.forEach { tab ->
                    Tab(
                        selected = tab == selectedTab,
                        onClick = { onSelectTab(tab) },
                        text = {
                            Text(
                                text = tab.label,
                                fontWeight = if (tab == selectedTab) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedTab) {
                    ControlSheetTab.LIGHTS -> LightsControlTab(
                        uiState = uiState,
                        onToggleBeacon = onToggleBeacon,
                        onSelectMode = onSelectBeaconMode,
                        onSetFlashSpeedLevel = onSetFlashSpeedLevel
                    )

                    ControlSheetTab.TEXT -> TextControlTab(
                        uiState = uiState,
                        onToggleRunningText = onToggleRunningText,
                        onSetRunningText = onSetRunningText,
                        onAddPreset = onAddPreset,
                        onUpdatePreset = onUpdatePreset,
                        onRemovePreset = onRemovePreset,
                        onResetPresets = onResetPresets,
                        onSetScrollSpeedLevel = onSetScrollSpeedLevel,
                        onSetTextColor = onSetTextColor,
                        onSetTextSize = onSetTextSize,
                        onSetLedDotMatrix = onSetLedDotMatrix
                    )

                    ControlSheetTab.WHISTLE -> WhistleControlTab(
                        uiState = uiState,
                        onSetWhistleProfile = onSetWhistleProfile,
                        onSetAutoMaxVolume = onSetAutoMaxVolume,
                        onSetVolumeButtonTrigger = onSetVolumeButtonTrigger
                    )

                    ControlSheetTab.SAFETY -> SafetyControlTab(
                        uiState = uiState,
                        onSetAutoMaxBrightness = onSetAutoMaxBrightness,
                        onToggleFullscreenOrientation = onToggleFullscreenOrientation
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LightsControlTab(
    uiState: RoadBeaconUiState,
    onToggleBeacon: () -> Unit,
    onSelectMode: (BeaconMode) -> Unit,
    onSetFlashSpeedLevel: (Float) -> Unit
) {
    SettingToggleRow(
        title = "Flashing Beacon Active",
        subtitle = if (uiState.isRunningTextActive) {
            "Framed top & bottom beacon bars around text"
        } else {
            "Full-screen high-visibility warning light"
        },
        checked = uiState.isBeaconActive,
        onCheckedChange = { onToggleBeacon() }
    )

    SectionLabel("Light Pattern")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BeaconMode.entries.forEach { mode ->
            val selected = uiState.settings.beaconMode == mode
            FilterChip(
                selected = selected,
                onClick = { onSelectMode(mode) },
                label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(mode.accentColorArgb))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(mode.label, fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoadBeaconPalette.TrafficAmber.copy(alpha = 0.22f),
                    selectedLabelColor = Color.White
                )
            )
        }
    }

    SpeedSliderControl(
        title = "Flash Speed",
        speedLevel = uiState.settings.flashSpeedLevel,
        onSpeedChange = onSetFlashSpeedLevel
    )
}

@Composable
private fun TextControlTab(
    uiState: RoadBeaconUiState,
    onToggleRunningText: () -> Unit,
    onSetRunningText: (String) -> Unit,
    onAddPreset: (String) -> Unit,
    onUpdatePreset: (Int, String) -> Unit,
    onRemovePreset: (Int) -> Unit,
    onResetPresets: () -> Unit,
    onSetScrollSpeedLevel: (Float) -> Unit,
    onSetTextColor: (TextColorOption) -> Unit,
    onSetTextSize: (TextSizeOption) -> Unit,
    onSetLedDotMatrix: (Boolean) -> Unit
) {
    var draftText by remember(uiState.settings.runningText) {
        mutableStateOf(uiState.settings.runningText)
    }
    var editingPresetIndex by remember { mutableStateOf<Int?>(null) }
    var editingPresetText by remember { mutableStateOf("") }

    SettingToggleRow(
        title = "Running Text Active",
        subtitle = "Scrolls continuously (defaults to landscape fullscreen)",
        checked = uiState.isRunningTextActive,
        onCheckedChange = { onToggleRunningText() }
    )

    SectionLabel("Custom Message")
    OutlinedTextField(
        value = draftText,
        onValueChange = {
            draftText = it.take(80)
            onSetRunningText(draftText)
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text("Type road safety message...") },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RoadBeaconPalette.TrafficAmber,
            unfocusedBorderColor = RoadBeaconPalette.BorderSubtle
        )
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = { onAddPreset(draftText) },
            border = BorderStroke(1.dp, RoadBeaconPalette.TrafficAmber)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save as Preset")
        }
        TextButton(onClick = onResetPresets) {
            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Reset Defaults", color = RoadBeaconPalette.TextSecondary)
        }
    }

    SectionLabel("Quick Presets (English & Indonesian)")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        uiState.settings.presets.forEachIndexed { index, preset ->
            val isCurrent = uiState.settings.runningText.equals(preset, ignoreCase = true)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isCurrent) RoadBeaconPalette.TrafficAmber.copy(alpha = 0.16f)
                        else RoadBeaconPalette.SurfaceElevated
                    )
                    .border(
                        width = 1.dp,
                        color = if (isCurrent) RoadBeaconPalette.TrafficAmber else RoadBeaconPalette.BorderSubtle,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        draftText = preset
                        onSetRunningText(preset)
                    }
                    .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = preset,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrent) RoadBeaconPalette.TrafficAmber else RoadBeaconPalette.TextPrimary
                )
                IconButton(
                    onClick = {
                        editingPresetIndex = index
                        editingPresetText = preset
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit preset",
                        tint = RoadBeaconPalette.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = { onRemovePreset(index) }) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Delete preset",
                        tint = RoadBeaconPalette.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    HorizontalDivider(color = RoadBeaconPalette.BorderSubtle)

    SettingToggleRow(
        title = "LED Dot-Matrix Sign Style",
        subtitle = "Switch between bold sans-serif and glowing LED dots",
        checked = uiState.settings.ledDotMatrixStyle,
        onCheckedChange = onSetLedDotMatrix
    )

    SectionLabel("Text Color")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextColorOption.entries.forEach { option ->
            val selected = uiState.settings.textColor == option
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(option.argb))
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) Color.White else RoadBeaconPalette.BorderSubtle,
                        shape = CircleShape
                    )
                    .clickable { onSetTextColor(option) }
            )
        }
    }

    SectionLabel("Font Size")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextSizeOption.entries.forEach { size ->
            SelectablePill(
                label = size.label,
                selected = uiState.settings.textSize == size,
                onClick = { onSetTextSize(size) },
                modifier = Modifier.weight(1f)
            )
        }
    }

    SpeedSliderControl(
        title = "Scroll Speed",
        speedLevel = uiState.settings.scrollSpeedLevel,
        onSpeedChange = onSetScrollSpeedLevel
    )

    if (editingPresetIndex != null) {
        AlertDialog(
            onDismissRequest = { editingPresetIndex = null },
            containerColor = RoadBeaconPalette.Surface,
            title = { Text("Edit Preset", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editingPresetText,
                    onValueChange = { editingPresetText = it.take(80) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        editingPresetIndex?.let { idx ->
                            onUpdatePreset(idx, editingPresetText)
                        }
                        editingPresetIndex = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoadBeaconPalette.TrafficAmber,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPresetIndex = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun WhistleControlTab(
    uiState: RoadBeaconUiState,
    onSetWhistleProfile: (WhistleProfile) -> Unit,
    onSetAutoMaxVolume: (Boolean) -> Unit,
    onSetVolumeButtonTrigger: (Boolean) -> Unit
) {
    SectionLabel("Whistle Sound Profile")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WhistleProfile.entries.forEach { profile ->
            val selected = uiState.settings.whistleProfile == profile
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (selected) RoadBeaconPalette.TrafficAmber.copy(alpha = 0.16f)
                        else RoadBeaconPalette.SurfaceElevated
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (selected) RoadBeaconPalette.TrafficAmber else RoadBeaconPalette.BorderSubtle,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onSetWhistleProfile(profile) }
                    .padding(14.dp)
            ) {
                Text(
                    text = profile.label,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) RoadBeaconPalette.TrafficAmber else RoadBeaconPalette.TextPrimary
                )
                Text(
                    text = profile.subtitle,
                    fontSize = 12.sp,
                    color = RoadBeaconPalette.TextSecondary
                )
            }
        }
    }

    HorizontalDivider(color = RoadBeaconPalette.BorderSubtle)

    SettingToggleRow(
        title = "Auto Max Volume (Opt-In)",
        subtitle = "Temporarily boosts media volume to 100% while blowing and restores your previous volume immediately after.",
        checked = uiState.settings.autoMaxVolume,
        onCheckedChange = onSetAutoMaxVolume
    )

    SettingToggleRow(
        title = "Physical Volume-Button Trigger",
        subtitle = "Press and hold Volume Up or Volume Down to blow the whistle eyes-free — stays active even while Screen Lock is on.",
        checked = uiState.settings.volumeButtonTrigger,
        onCheckedChange = onSetVolumeButtonTrigger
    )
}

@Composable
private fun SafetyControlTab(
    uiState: RoadBeaconUiState,
    onSetAutoMaxBrightness: (Boolean) -> Unit,
    onToggleFullscreenOrientation: () -> Unit
) {
    SettingToggleRow(
        title = "Auto-Max Screen Brightness",
        subtitle = "Raises screen brightness to maximum while lights or running text are active, then restores normal brightness.",
        checked = uiState.settings.autoMaxBrightness,
        onCheckedChange = onSetAutoMaxBrightness
    )

    if (uiState.isAnyVisualActive) {
        SettingToggleRow(
            title = "Fullscreen Landscape Mode",
            subtitle = "Defaults to landscape in fullscreen and automatically returns to portrait on the main menu.",
            checked = uiState.isFullscreenLandscape,
            onCheckedChange = { onToggleFullscreenOrientation() }
        )
    }

    HorizontalDivider(color = RoadBeaconPalette.BorderSubtle)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(RoadBeaconPalette.SurfaceElevated)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Automatic Field Protections",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Text(
            text = "• Fullscreen automatically opens in Landscape and returns to Portrait when exiting to the Main Menu.\n" +
                "• Keep Screen Awake stays on automatically while lights, text, or whistle are running.\n" +
                "• Background Safety stops flashing lights, whistle audio, and restores volume/brightness whenever you leave the app.\n" +
                "• Zero camera or microphone permissions required.",
            fontSize = 12.sp,
            color = RoadBeaconPalette.TextSecondary,
            lineHeight = 18.sp
        )
    }
}

@Composable
fun SpeedSliderControl(
    title: String,
    speedLevel: Float,
    onSpeedChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(title)
            Text(
                text = SpeedScale.labelFor(speedLevel).uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoadBeaconPalette.TrafficAmber
            )
        }
        Slider(
            value = speedLevel,
            onValueChange = onSpeedChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = RoadBeaconPalette.TrafficAmber,
                activeTrackColor = RoadBeaconPalette.TrafficAmber,
                inactiveTrackColor = RoadBeaconPalette.BorderSubtle
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Very Slow",
                fontSize = 11.sp,
                color = RoadBeaconPalette.TextSecondary
            )
            Text(
                text = "Very Fast",
                fontSize = 11.sp,
                color = RoadBeaconPalette.TextSecondary
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = RoadBeaconPalette.TextSecondary
    )
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = RoadBeaconPalette.TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = RoadBeaconPalette.TrafficAmber
            )
        )
    }
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) RoadBeaconPalette.TrafficAmber else RoadBeaconPalette.SurfaceElevated
            )
            .border(
                width = 1.dp,
                color = if (selected) RoadBeaconPalette.TrafficAmber else RoadBeaconPalette.BorderSubtle,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else RoadBeaconPalette.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

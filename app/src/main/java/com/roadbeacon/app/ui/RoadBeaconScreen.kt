package com.roadbeacon.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roadbeacon.app.model.BeaconColors
import com.roadbeacon.app.model.BeaconMode
import com.roadbeacon.app.state.ControlSheetTab
import com.roadbeacon.app.state.RoadBeaconUiState
import com.roadbeacon.app.state.RoadBeaconViewModel
import com.roadbeacon.app.ui.components.BeaconFramedContainer
import com.roadbeacon.app.ui.components.BeaconFullScreenDisplay
import com.roadbeacon.app.ui.components.ControlDrawerSheet
import com.roadbeacon.app.ui.components.RunningTextMarquee
import com.roadbeacon.app.ui.components.ScreenLockOverlay
import com.roadbeacon.app.ui.components.SpeedSliderControl
import com.roadbeacon.app.ui.components.StrobeWarningDialog
import com.roadbeacon.app.ui.components.WhistleButtonBar
import com.roadbeacon.app.ui.components.rememberActiveBeaconStep
import com.roadbeacon.app.ui.theme.RoadBeaconPalette

@Composable
fun RoadBeaconScreen(
    uiState: RoadBeaconUiState,
    viewModel: RoadBeaconViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoadBeaconPalette.Background)
    ) {
        if (uiState.isStandby) {
            StandbyReadyScreen(
                uiState = uiState,
                viewModel = viewModel
            )
        } else {
            ActiveBeaconStage(
                uiState = uiState,
                viewModel = viewModel
            )
        }

        // Modal customization drawer (accessible from both standby and active modes)
        val openTab = uiState.activeSheetTab
        if (openTab != null) {
            ControlDrawerSheet(
                uiState = uiState,
                selectedTab = openTab,
                onSelectTab = viewModel::openControlSheet,
                onDismiss = viewModel::closeControlSheet,
                onToggleBeacon = viewModel::toggleBeacon,
                onSelectBeaconMode = viewModel::selectBeaconMode,
                onSetFlashSpeedLevel = viewModel::setFlashSpeedLevel,
                onToggleRunningText = viewModel::toggleRunningText,
                onSetRunningText = viewModel::setRunningText,
                onAddPreset = viewModel::addPreset,
                onUpdatePreset = viewModel::updatePreset,
                onRemovePreset = viewModel::removePreset,
                onResetPresets = viewModel::resetPresetsToDefault,
                onSetScrollSpeedLevel = viewModel::setScrollSpeedLevel,
                onSetTextColor = viewModel::setTextColor,
                onSetTextSize = viewModel::setTextSize,
                onSetLedDotMatrix = viewModel::setLedDotMatrixStyle,
                onSetWhistleProfile = viewModel::setWhistleProfile,
                onSetAutoMaxVolume = viewModel::setAutoMaxVolume,
                onSetVolumeButtonTrigger = viewModel::setVolumeButtonTrigger,
                onSetAutoMaxBrightness = viewModel::setAutoMaxBrightness,
                onToggleFullscreenOrientation = viewModel::toggleFullscreenOrientation
            )
        }

        // One-time photosensitive strobe warning
        if (uiState.showStrobeWarningDialog) {
            StrobeWarningDialog(
                onConfirm = viewModel::confirmStrobeWarning,
                onDismiss = viewModel::dismissStrobeWarning
            )
        }
    }
}

@Composable
private fun StandbyReadyScreen(
    uiState: RoadBeaconUiState,
    viewModel: RoadBeaconViewModel
) {
    val settings = uiState.settings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Header bar (Main menu stays cleanly in Portrait)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(RoadBeaconPalette.NeonGreen)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ROADBEACON",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        letterSpacing = 1.6.sp,
                        color = RoadBeaconPalette.TextPrimary
                    )
                }
                Text(
                    text = "READY • FULLSCREEN OPENS IN LANDSCAPE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = RoadBeaconPalette.TextSecondary
                )
            }

            HeaderActionButton(
                icon = Icons.Rounded.Tune,
                contentDescription = "Open Settings",
                highlighted = false,
                onClick = { viewModel.openControlSheet(ControlSheetTab.SAFETY) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Main scrollable controls area
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section 1: 1-Tap Flashing Lights Card
            Surface(
                color = RoadBeaconPalette.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, RoadBeaconPalette.BorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.FlashOn,
                            contentDescription = null,
                            tint = RoadBeaconPalette.TrafficAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "FLASHING BEACON",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp
                        )
                    }

                    // Row 1: RED, ORANGE, BLUE STROBE
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BeaconLaunchTile(
                            mode = BeaconMode.RED_FLASH,
                            onClick = { viewModel.startBeacon(BeaconMode.RED_FLASH) },
                            modifier = Modifier.weight(1f)
                        )
                        BeaconLaunchTile(
                            mode = BeaconMode.ORANGE_HAZARD,
                            onClick = { viewModel.startBeacon(BeaconMode.ORANGE_HAZARD) },
                            modifier = Modifier.weight(1f)
                        )
                        BeaconLaunchTile(
                            mode = BeaconMode.BLUE_STROBE,
                            onClick = { viewModel.startBeacon(BeaconMode.BLUE_STROBE) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 2: WHITE STROBE, RED+ORANGE, POLICE RED/BLUE
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BeaconLaunchTile(
                            mode = BeaconMode.WHITE_STROBE,
                            onClick = { viewModel.startBeacon(BeaconMode.WHITE_STROBE) },
                            modifier = Modifier.weight(1f)
                        )
                        BeaconLaunchTile(
                            mode = BeaconMode.RED_ORANGE_ALT,
                            secondaryAccent = Color(BeaconColors.SAFETY_RED),
                            onClick = { viewModel.startBeacon(BeaconMode.RED_ORANGE_ALT) },
                            modifier = Modifier.weight(1f)
                        )
                        BeaconLaunchTile(
                            mode = BeaconMode.POLICE_RED_BLUE,
                            secondaryAccent = Color(BeaconColors.SAFETY_RED),
                            onClick = { viewModel.startBeacon(BeaconMode.POLICE_RED_BLUE) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 3: Wide SOS Emergency Beacon button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(RoadBeaconPalette.SafetyRed.copy(alpha = 0.16f))
                            .border(1.5.dp, RoadBeaconPalette.SafetyRed.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                            .clickable { viewModel.startBeacon(BeaconMode.SOS) }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(RoadBeaconPalette.SafetyRed)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SOS MORSE SIGNAL",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp,
                            color = Color.White
                        )
                    }

                    // Smooth Very Slow -> Very Fast flash speed slider
                    SpeedSliderControl(
                        title = "Flash Speed",
                        speedLevel = settings.flashSpeedLevel,
                        onSpeedChange = viewModel::setFlashSpeedLevel
                    )
                }
            }

            // Section 2: Running Text & Composable Combo Card
            Surface(
                color = RoadBeaconPalette.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, RoadBeaconPalette.BorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.TextFields,
                                contentDescription = null,
                                tint = RoadBeaconPalette.TrafficAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RUNNING TEXT SIGN",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                letterSpacing = 1.sp
                            )
                        }
                        Text(
                            text = if (settings.ledDotMatrixStyle) "LED DOT-MATRIX • EDIT" else "BOLD SANS • EDIT",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoadBeaconPalette.TrafficAmber,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { viewModel.openControlSheet(ControlSheetTab.TEXT) }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }

                    // Active message preview box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                            .border(1.dp, RoadBeaconPalette.BorderSubtle, RoundedCornerShape(12.dp))
                            .clickable { viewModel.openControlSheet(ControlSheetTab.TEXT) }
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = settings.runningText,
                            color = Color(settings.textColor.argb),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            letterSpacing = 1.5.sp
                        )
                    }

                    // Quick bilingual preset chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        settings.presets.forEach { preset ->
                            val selected = settings.runningText.equals(preset, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) RoadBeaconPalette.TrafficAmber.copy(alpha = 0.22f)
                                        else RoadBeaconPalette.SurfaceElevated
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) RoadBeaconPalette.TrafficAmber else RoadBeaconPalette.BorderSubtle,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { viewModel.setRunningText(preset) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = preset,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) RoadBeaconPalette.TrafficAmber else RoadBeaconPalette.TextPrimary
                                )
                            }
                        }
                    }

                    // Smooth Very Slow -> Very Fast text scroll speed slider
                    SpeedSliderControl(
                        title = "Text Scroll Speed",
                        speedLevel = settings.scrollSpeedLevel,
                        onSpeedChange = viewModel::setScrollSpeedLevel
                    )

                    // 1-Tap Launch buttons: Text Only vs Composable Lights + Text
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.startRunningText() },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, RoadBeaconPalette.TrafficAmber)
                        ) {
                            Text(
                                text = "TEXT ONLY",
                                fontWeight = FontWeight.ExtraBold,
                                color = RoadBeaconPalette.TrafficAmber,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = { viewModel.startCombo() },
                            modifier = Modifier
                                .weight(1.25f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoadBeaconPalette.TrafficAmber,
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ViewAgenda,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LIGHTS + TEXT",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Always-reachable bottom Whistle Bar even from Standby
        WhistleButtonBar(
            isBlowing = uiState.isWhistleBlowing,
            isContinuousLocked = uiState.isContinuousWhistleActive,
            profile = settings.whistleProfile,
            volumeButtonEnabled = settings.volumeButtonTrigger,
            onHoldChanged = viewModel::setHoldWhistle,
            onToggleContinuous = viewModel::toggleContinuousWhistle
        )
    }
}

@Composable
private fun ActiveBeaconStage(
    uiState: RoadBeaconUiState,
    viewModel: RoadBeaconViewModel
) {
    val settings = uiState.settings
    val beaconStep = rememberActiveBeaconStep(
        mode = settings.beaconMode,
        speedLevel = settings.flashSpeedLevel,
        active = uiState.isBeaconActive
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(uiState.isScreenLocked) {
                if (!uiState.isScreenLocked) {
                    detectTapGestures(onTap = { viewModel.toggleHudVisibility() })
                }
            }
    ) {
        // Composable Signal Layer: Lights Only, Text Only, or Framed Lights + Text
        when {
            uiState.isBeaconActive && uiState.isRunningTextActive -> {
                BeaconFramedContainer(step = beaconStep) {
                    RunningTextMarquee(
                        text = settings.runningText,
                        color = Color(settings.textColor.argb),
                        scrollSpeedLevel = settings.scrollSpeedLevel,
                        textSize = settings.textSize,
                        ledDotMatrixStyle = settings.ledDotMatrixStyle
                    )
                }
            }

            uiState.isBeaconActive -> {
                BeaconFullScreenDisplay(step = beaconStep)
            }

            uiState.isRunningTextActive -> {
                RunningTextMarquee(
                    text = settings.runningText,
                    color = Color(settings.textColor.argb),
                    scrollSpeedLevel = settings.scrollSpeedLevel,
                    textSize = settings.textSize,
                    ledDotMatrixStyle = settings.ledDotMatrixStyle
                )
            }
        }

        // Top & Bottom Floating HUD Controls (tap screen to hide/show)
        AnimatedVisibility(
            visible = uiState.hudVisible && !uiState.isScreenLocked,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Control Strip
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(alpha = 0.76f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HudToggleChip(
                            label = settings.beaconMode.shortLabel,
                            active = uiState.isBeaconActive,
                            accent = Color(settings.beaconMode.accentColorArgb),
                            onClick = viewModel::toggleBeacon
                        )
                        HudToggleChip(
                            label = "TEXT",
                            active = uiState.isRunningTextActive,
                            accent = RoadBeaconPalette.TrafficAmber,
                            onClick = viewModel::toggleRunningText
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = viewModel::toggleFullscreenOrientation) {
                            Icon(
                                imageVector = Icons.Rounded.ScreenRotation,
                                contentDescription = "Toggle Landscape / Portrait",
                                tint = if (uiState.isFullscreenLandscape) RoadBeaconPalette.TrafficAmber else Color.White
                            )
                        }
                        IconButton(onClick = viewModel::engageScreenLock) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Lock Screen Touches",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = viewModel::stopAllVisuals) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Return to Main Menu",
                                tint = RoadBeaconPalette.SafetyRed
                            )
                        }
                    }
                }

                // Bottom Floating Action + Whistle Strip
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.80f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.openControlSheet(ControlSheetTab.LIGHTS) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                        ) {
                            Icon(Icons.Rounded.FlashOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Lights", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { viewModel.openControlSheet(ControlSheetTab.TEXT) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                        ) {
                            Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Text", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { viewModel.openControlSheet(ControlSheetTab.WHISTLE) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Setup", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    WhistleButtonBar(
                        isBlowing = uiState.isWhistleBlowing,
                        isContinuousLocked = uiState.isContinuousWhistleActive,
                        profile = settings.whistleProfile,
                        volumeButtonEnabled = settings.volumeButtonTrigger,
                        onHoldChanged = viewModel::setHoldWhistle,
                        onToggleContinuous = viewModel::toggleContinuousWhistle
                    )

                    Text(
                        text = "Tap beacon screen to hide controls",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        // Minimal non-obstructing top-right Screen Lock overlay
        if (uiState.isScreenLocked) {
            ScreenLockOverlay(
                volumeButtonWhistleEnabled = settings.volumeButtonTrigger,
                isWhistleBlowing = uiState.isWhistleBlowing,
                onUnlock = viewModel::unlockScreen
            )
        }
    }
}

@Composable
private fun BeaconLaunchTile(
    mode: BeaconMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryAccent: Color? = null
) {
    val accent = Color(mode.accentColorArgb)
    Column(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.16f))
            .border(1.5.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (secondaryAccent != null) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(secondaryAccent, accent)))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = mode.shortLabel,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun HeaderActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (highlighted) RoadBeaconPalette.TrafficAmber.copy(alpha = 0.22f)
                else RoadBeaconPalette.SurfaceElevated
            )
            .border(
                width = 1.dp,
                color = if (highlighted) RoadBeaconPalette.TrafficAmber else RoadBeaconPalette.BorderSubtle,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (highlighted) RoadBeaconPalette.TrafficAmber else RoadBeaconPalette.TextPrimary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun HudToggleChip(
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) accent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f))
            .border(
                width = 1.2.dp,
                color = if (active) accent else Color.White.copy(alpha = 0.25f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (active) accent else Color.Gray)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

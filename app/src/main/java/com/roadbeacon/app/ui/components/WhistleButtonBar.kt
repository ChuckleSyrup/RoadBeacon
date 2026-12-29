package com.roadbeacon.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roadbeacon.app.model.WhistleProfile
import com.roadbeacon.app.ui.theme.RoadBeaconPalette

/**
 * Always-reachable whistle control bar with instant press-and-hold blasts and
 * a dedicated continuous/lock alert toggle.
 */
@Composable
fun WhistleButtonBar(
    isBlowing: Boolean,
    isContinuousLocked: Boolean,
    profile: WhistleProfile,
    volumeButtonEnabled: Boolean,
    onHoldChanged: (Boolean) -> Unit,
    onToggleContinuous: () -> Unit,
    modifier: Modifier = Modifier
) {
    val holdBgColor by animateColorAsState(
        targetValue = if (isBlowing) RoadBeaconPalette.TrafficAmber else RoadBeaconPalette.SurfaceElevated,
        label = "whistleHoldBg"
    )
    val holdContentColor by animateColorAsState(
        targetValue = if (isBlowing) Color.Black else RoadBeaconPalette.TextPrimary,
        label = "whistleHoldContent"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Primary Press-and-Hold Whistle Pad
        Box(
            modifier = Modifier
                .weight(1f)
                .height(60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(holdBgColor)
                .border(
                    width = 1.5.dp,
                    color = if (isBlowing) RoadBeaconPalette.NeonYellow else RoadBeaconPalette.TrafficAmber,
                    shape = RoundedCornerShape(16.dp)
                )
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            onHoldChanged(true)
                            try {
                                tryAwaitRelease()
                            } finally {
                                onHoldChanged(false)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Icon(
                    imageVector = if (isBlowing) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Whistle",
                    tint = holdContentColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isBlowing) "WHISTLE ACTIVE" else "HOLD WHISTLE",
                        color = holdContentColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        letterSpacing = 0.8.sp
                    )
                    val subtitle = buildString {
                        append(if (profile == WhistleProfile.PEA_WHISTLE) "Pea-Whistle" else "High-Pitch")
                        if (volumeButtonEnabled) append(" • Vol Btn Ready")
                    }
                    Text(
                        text = subtitle,
                        color = holdContentColor.copy(alpha = 0.78f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Hands-free Continuous / Lock Toggle
        OutlinedButton(
            onClick = onToggleContinuous,
            modifier = Modifier.height(60.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.5.dp,
                color = if (isContinuousLocked) RoadBeaconPalette.SafetyRed else RoadBeaconPalette.BorderSubtle
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isContinuousLocked) RoadBeaconPalette.SafetyRed else RoadBeaconPalette.Surface,
                contentColor = Color.White
            )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = if (isContinuousLocked) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                    contentDescription = if (isContinuousLocked) "Stop Continuous Whistle" else "Lock Continuous Whistle",
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isContinuousLocked) "STOP" else "LOCK",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

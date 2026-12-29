package com.roadbeacon.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roadbeacon.app.ui.theme.RoadBeaconPalette
import kotlinx.coroutines.delay

/**
 * Full-screen accidental-touch guard for wet/gloved/propped roadside use.
 * Consumes all screen taps and unlocks only when the lock pill is held for 1.5 seconds.
 * Physical Volume-button whistle triggers remain active through MainActivity.dispatchKeyEvent.
 */
@Composable
fun ScreenLockOverlay(
    volumeButtonWhistleEnabled: Boolean,
    isWhistleBlowing: Boolean,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isHoldingUnlock by remember { mutableStateOf(false) }
    var unlockProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isHoldingUnlock) {
        if (!isHoldingUnlock) {
            unlockProgress = 0f
            return@LaunchedEffect
        }
        val durationMs = 1_500L
        val tickMs = 25L
        var elapsed = 0L
        while (elapsed < durationMs) {
            delay(tickMs)
            elapsed += tickMs
            unlockProgress = (elapsed.toFloat() / durationMs).coerceIn(0f, 1f)
        }
        onUnlock()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            // Consume all taps across the screen so accidental touches never stop the beacon
            .pointerInput(Unit) {
                detectTapGestures(onTap = {})
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black.copy(alpha = 0.78f))
                .border(
                    width = 1.dp,
                    color = if (isWhistleBlowing) RoadBeaconPalette.TrafficAmber else Color.White.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(20.dp)
                )
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isHoldingUnlock = true
                            try {
                                tryAwaitRelease()
                            } finally {
                                isHoldingUnlock = false
                            }
                        }
                    )
                }
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Screen Locked",
                    tint = RoadBeaconPalette.TrafficAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHoldingUnlock) "KEEP HOLDING TO UNLOCK..." else "SCREEN LOCKED • HOLD 1.5s",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            }

            if (volumeButtonWhistleEnabled) {
                Text(
                    text = if (isWhistleBlowing) "WHISTLE ACTIVE (VOLUME KEY)" else "Volume buttons still trigger whistle",
                    color = if (isWhistleBlowing) RoadBeaconPalette.TrafficAmber else Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (unlockProgress > 0f) {
                Spacer(modifier = Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { unlockProgress },
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = RoadBeaconPalette.TrafficAmber,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }
        }
    }
}

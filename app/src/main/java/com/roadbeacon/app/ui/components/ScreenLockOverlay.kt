package com.roadbeacon.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roadbeacon.app.ui.theme.RoadBeaconPalette
import kotlinx.coroutines.delay

/**
 * Non-obstructing accidental-touch guard for fullscreen lights and running text.
 * Keeps a minimal translucent lock icon tucked in the top-right corner so center
 * fullscreen text stays 100% unobstructed; tapping anywhere briefly reveals a
 * compact corner hint, and holding the corner lock for 1.5s unlocks.
 * Physical Volume-button whistle triggers remain active via MainActivity.dispatchKeyEvent.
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
    var hintPulseCounter by remember { mutableIntStateOf(0) }
    var showCornerHint by remember { mutableStateOf(false) }

    // Brief non-obstructing corner hint when user taps elsewhere on the locked screen
    LaunchedEffect(hintPulseCounter) {
        if (hintPulseCounter > 0) {
            showCornerHint = true
            delay(1_800L)
            showCornerHint = false
        }
    }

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

    val badgeAlpha by animateFloatAsState(
        targetValue = when {
            isHoldingUnlock -> 0.95f
            showCornerHint || isWhistleBlowing -> 0.85f
            else -> 0.34f
        },
        label = "lockBadgeAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            // Consume all taps across the screen so accidental touches never stop the display
            .pointerInput(Unit) {
                detectTapGestures(onTap = { hintPulseCounter++ })
            }
    ) {
        // Minimal top-right corner lock badge that never blocks center running text
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 12.dp)
                .alpha(badgeAlpha)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.Black.copy(alpha = 0.72f))
                .border(
                    width = 1.dp,
                    color = when {
                        isHoldingUnlock || isWhistleBlowing -> RoadBeaconPalette.TrafficAmber
                        else -> Color.White.copy(alpha = 0.28f)
                    },
                    shape = RoundedCornerShape(999.dp)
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
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(
                visible = isHoldingUnlock || showCornerHint || isWhistleBlowing,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = when {
                            isHoldingUnlock -> "HOLD..."
                            isWhistleBlowing -> "WHISTLE"
                            volumeButtonWhistleEnabled -> "HOLD LOCK 1.5s • VOL=WHISTLE"
                            else -> "HOLD LOCK 1.5s"
                        },
                        color = if (isHoldingUnlock || isWhistleBlowing) RoadBeaconPalette.TrafficAmber else Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
            }

            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (unlockProgress > 0f) {
                    CircularProgressIndicator(
                        progress = { unlockProgress },
                        modifier = Modifier.size(26.dp),
                        strokeWidth = 2.5.dp,
                        color = RoadBeaconPalette.TrafficAmber,
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Hold 1.5 seconds to unlock screen",
                    tint = if (isHoldingUnlock || isWhistleBlowing) RoadBeaconPalette.TrafficAmber else Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

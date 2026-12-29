package com.roadbeacon.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.roadbeacon.app.ui.theme.RoadBeaconPalette

/**
 * One-time dismissible photosensitivity warning shown before the user's first White Strobe activation.
 */
@Composable
fun StrobeWarningDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoadBeaconPalette.Surface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = "Strobe Warning",
                tint = RoadBeaconPalette.TrafficAmber
            )
        },
        title = {
            Text(
                text = "High-Intensity Strobe Warning",
                fontWeight = FontWeight.Bold,
                color = RoadBeaconPalette.TextPrimary
            )
        },
        text = {
            Text(
                text = "Strobe modes (White, Blue, and Police Red/Blue) flash rapidly at high brightness. Rapidly flashing lights can trigger seizures in people with photosensitive epilepsy and cause temporary glare at close range.\n\nThis notice is only shown once.",
                color = RoadBeaconPalette.TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoadBeaconPalette.TrafficAmber,
                    contentColor = Color.Black
                )
            ) {
                Text("I Understand, Start Strobe", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = RoadBeaconPalette.TextSecondary)
            }
        }
    )
}

package com.roadbeacon.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object RoadBeaconPalette {
    val PitchBlack = Color(0xFF000000)
    val Background = Color(0xFF090B0E)
    val Surface = Color(0xFF13171F)
    val SurfaceElevated = Color(0xFF1C222D)
    val BorderSubtle = Color(0xFF2B3445)
    val SafetyRed = Color(0xFFFF1717)
    val TrafficAmber = Color(0xFFFF8C00)
    val NeonYellow = Color(0xFFFFEA00)
    val NeonGreen = Color(0xFF00E676)
    val TextPrimary = Color(0xFFF6F8FA)
    val TextSecondary = Color(0xFF9AA5B4)
}

private val RoadBeaconColorScheme = darkColorScheme(
    primary = RoadBeaconPalette.TrafficAmber,
    onPrimary = Color(0xFF120A00),
    secondary = RoadBeaconPalette.SafetyRed,
    onSecondary = Color.White,
    tertiary = RoadBeaconPalette.NeonGreen,
    background = RoadBeaconPalette.Background,
    onBackground = RoadBeaconPalette.TextPrimary,
    surface = RoadBeaconPalette.Surface,
    onSurface = RoadBeaconPalette.TextPrimary,
    surfaceVariant = RoadBeaconPalette.SurfaceElevated,
    onSurfaceVariant = RoadBeaconPalette.TextSecondary,
    outline = RoadBeaconPalette.BorderSubtle,
    error = RoadBeaconPalette.SafetyRed,
    onError = Color.White
)

@Composable
fun RoadBeaconTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RoadBeaconColorScheme,
        content = content
    )
}

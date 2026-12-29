# RoadBeacon

Native Android (Kotlin + Jetpack Compose + Material 3) road safety app for roadside emergencies and handheld traffic marshaling.

## Features
- **Screen-Only Flashing Lights** (zero runtime permissions):
  - Red Flash, Orange/Amber Hazard (double-pulse), White Strobe, Red-Orange Alternating lightbar, and true Morse-code SOS.
  - Slow / Medium / Fast flash speed control and one-time dismissible photosensitive strobe warning.
- **Composable Running Text Sign**:
  - Runs solo full-screen or framed between top and bottom flashing beacon bars (`LIGHTS + TEXT`).
  - Ultra-bold sans-serif marquee + optional glowing **5×7 LED dot-matrix** canvas renderer.
  - Customizable text color, font size, scroll speed, one-tap landscape lock, and editable English & Indonesian presets (`STOP`, `SLOW DOWN`, `CAUTION`, `NEED HELP`, `AWAS`, `PELAN-PELAN`, `HATI-HATI`, `BUTUH BANTUAN`).
- **Real-Time Synthesized Whistle**:
  - Two DSP profiles (`Traffic Pea-Whistle` with ~38 Hz acoustic trill and `Emergency High-Pitch` dual-tone).
  - Press-and-hold blasts, hands-free Lock/Continuous mode, physical Volume-button trigger (stays active even during Screen Lock), and opt-in Auto Max Volume with automatic restore.
- **Field Ergonomics & Safety**:
  - Opens in a dark "Ready" standby screen (never flashes unexpectedly on launch).
  - Automatic keep-screen-awake, auto-max brightness toggle with restore, tap-to-hide HUD, 1.5s long-press Screen Lock, and automatic stop/restore when backgrounded.

## Building
Requires Android Studio (Ladybug / AGP 8.7.2+) or Gradle 8.9+ with Android SDK 35 (`minSdk 26`).

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

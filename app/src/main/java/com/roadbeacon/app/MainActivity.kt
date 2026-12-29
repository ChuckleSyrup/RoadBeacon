package com.roadbeacon.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.roadbeacon.app.audio.WhistleAudioController
import com.roadbeacon.app.state.RoadBeaconViewModel
import com.roadbeacon.app.ui.RoadBeaconScreen
import com.roadbeacon.app.ui.theme.RoadBeaconTheme

class MainActivity : ComponentActivity() {

    private val viewModel: RoadBeaconViewModel by viewModels()
    private lateinit var whistleController: WhistleAudioController

    private var backCallback: OnBackPressedCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        whistleController = WhistleAudioController(applicationContext)

        // Block accidental Back navigation while Screen Lock is engaged
        val callback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                // Intentionally ignored while Screen Lock is active
            }
        }
        onBackPressedDispatcher.addCallback(this, callback)
        backCallback = callback

        setContent {
            RoadBeaconTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                // Keep Screen Awake
                LaunchedEffect(uiState.shouldKeepScreenOn) {
                    applyKeepScreenOn(uiState.shouldKeepScreenOn)
                }

                // Auto-Max Brightness (restores system default when inactive)
                LaunchedEffect(uiState.shouldBoostBrightness) {
                    applyBrightnessBoost(uiState.shouldBoostBrightness)
                }

                // Automatic orientation: landscape by default in fullscreen, portrait in main menu
                LaunchedEffect(uiState.shouldUseLandscape) {
                    applyOrientation(useLandscape = uiState.shouldUseLandscape)
                }

                // Immersive system bars when active & HUD hidden (or screen locked)
                LaunchedEffect(uiState.isAnyVisualActive, uiState.hudVisible, uiState.isScreenLocked) {
                    val immersive = uiState.isAnyVisualActive && (!uiState.hudVisible || uiState.isScreenLocked)
                    applyImmersiveMode(immersive)
                }

                // Back-press guard during Screen Lock
                LaunchedEffect(uiState.isScreenLocked) {
                    backCallback?.isEnabled = uiState.isScreenLocked
                }

                // Real-time whistle synthesizer + opt-in Auto Max Volume
                LaunchedEffect(
                    uiState.isWhistleBlowing,
                    uiState.settings.whistleProfile,
                    uiState.settings.autoMaxVolume
                ) {
                    whistleController.updateState(
                        isBlowing = uiState.isWhistleBlowing,
                        profile = uiState.settings.whistleProfile,
                        autoMaxVolume = uiState.settings.autoMaxVolume
                    )
                }

                RoadBeaconScreen(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }

    /**
     * Intercepts physical Volume Up / Volume Down keys for eyes-free whistle blasts.
     * Remains active even while Screen Lock is engaged.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val state = viewModel.uiState.value
        val isVolumeKey = event.keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
            event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN

        if (isVolumeKey && state.settings.volumeButtonTrigger) {
            when (event.action) {
                KeyEvent.ACTION_DOWN -> {
                    if (event.repeatCount == 0) {
                        viewModel.setVolumeKeyWhistle(true)
                    }
                    return true
                }

                KeyEvent.ACTION_UP -> {
                    viewModel.setVolumeKeyWhistle(false)
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onPause() {
        super.onPause()
        // Background safety: immediately silence whistle, stop flashing, restore overrides
        whistleController.stopImmediately()
        viewModel.onAppBackgrounded()
        applyBrightnessBoost(false)
        applyKeepScreenOn(false)
    }

    override fun onDestroy() {
        whistleController.stopImmediately()
        super.onDestroy()
    }

    private fun applyKeepScreenOn(keepOn: Boolean) {
        if (keepOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private fun applyBrightnessBoost(maxBrightness: Boolean) {
        val params = window.attributes
        val target = if (maxBrightness) {
            WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
        } else {
            WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        }
        if (params.screenBrightness != target) {
            params.screenBrightness = target
            window.attributes = params
        }
    }

    private fun applyOrientation(useLandscape: Boolean) {
        val target = if (useLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        if (requestedOrientation != target) {
            requestedOrientation = target
        }
    }

    private fun applyImmersiveMode(immersive: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (immersive) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

package com.user.taskquest.ui.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.user.taskquest.ui.main.MainAppEvent
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages haptic feedback for game events
 */
@Singleton
class HapticFeedbackManager @Inject constructor() {

    fun triggerHaptic(context: Context, event: MainAppEvent) {
        val vibrator = getVibrator(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = when (event) {
                is MainAppEvent.LevelUp -> {
                    // Triple pulse for level up
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 100, 50, 100, 50, 100),
                        intArrayOf(0, 255, 0, 255, 0, 255),
                        -1
                    )
                }
                is MainAppEvent.AchievementUnlocked -> {
                    // Double pulse for achievement
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 80, 40, 80),
                        intArrayOf(0, 200, 0, 200),
                        -1
                    )
                }
                is MainAppEvent.LootUnlocked -> {
                    // Single strong pulse for loot
                    VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE)
                }
                is MainAppEvent.ShowBurnoutWarning -> {
                    // Warning pattern (long-short-long)
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 200, 50, 50, 50, 200),
                        intArrayOf(0, 150, 0, 150, 0, 150),
                        -1
                    )
                }
            }
            vibrator.vibrate(effect)
        } else {
            // Fallback for older devices
            @Suppress("DEPRECATION")
            when (event) {
                is MainAppEvent.LevelUp -> vibrator.vibrate(300)
                is MainAppEvent.AchievementUnlocked -> vibrator.vibrate(200)
                is MainAppEvent.LootUnlocked -> vibrator.vibrate(150)
                is MainAppEvent.ShowBurnoutWarning -> vibrator.vibrate(400)
            }
        }
    }

    private fun getVibrator(context: Context): Vibrator {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }
}

/**
 * Composable that observes MainAppViewModel events and triggers haptic feedback
 */
@Composable
fun ObserveHapticFeedback(
    events: SharedFlow<MainAppEvent>,
    hapticManager: HapticFeedbackManager
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        events.collect { event ->
            hapticManager.triggerHaptic(context, event)
        }
    }
}

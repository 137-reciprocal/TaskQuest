package com.user.taskquest.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.user.taskquest.data.repository.TaskRepository
import com.user.taskquest.data.repository.SettingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * Worker that runs daily to detect burnout.
 * If user completes >15 tasks per day for 3+ consecutive days, sends a warning notification
 * and suggests enabling a rest day.
 */
@HiltWorker
class BurnoutDetectionWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val taskRepository: TaskRepository,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(context, params) {

    companion object {
        private const val BURNOUT_THRESHOLD = 15
        private const val CONSECUTIVE_DAYS_THRESHOLD = 3
        private const val PREFS_KEY_BURNOUT_COUNTER = "burnout_counter"
    }

    override suspend fun doWork(): Result {
        return try {
            // Only check if gamification is enabled
            val isGamificationEnabled = settingsRepository.isGamificationEnabled().first()
            if (!isGamificationEnabled) {
                return Result.success()
            }

            val todayCount = taskRepository.getTodayCompletedCount()

            // Get burnout counter from shared preferences
            val sharedPrefs = applicationContext.getSharedPreferences(
                "burnout_detection",
                Context.MODE_PRIVATE
            )
            val currentCounter = sharedPrefs.getInt(PREFS_KEY_BURNOUT_COUNTER, 0)

            if (todayCount > BURNOUT_THRESHOLD) {
                val newCounter = currentCounter + 1
                sharedPrefs.edit().putInt(PREFS_KEY_BURNOUT_COUNTER, newCounter).apply()

                // Send notification if threshold reached
                if (newCounter >= CONSECUTIVE_DAYS_THRESHOLD) {
                    sendBurnoutNotification()
                    // Reset counter
                    sharedPrefs.edit().putInt(PREFS_KEY_BURNOUT_COUNTER, 0).apply()
                }
            } else {
                // Reset counter if not over threshold
                sharedPrefs.edit().putInt(PREFS_KEY_BURNOUT_COUNTER, 0).apply()
            }

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun sendBurnoutNotification() {
        // TODO: Implement notification using NotificationManager
        // For now, this is a placeholder
        // The notification should suggest taking a rest day
    }
}

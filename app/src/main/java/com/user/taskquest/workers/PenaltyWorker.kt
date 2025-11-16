package com.user.taskquest.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.user.taskquest.data.repository.TaskRepository
import com.user.taskquest.data.repository.UserStatsRepository
import com.user.taskquest.data.repository.SettingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * Worker that runs daily to apply XP penalties for overdue tasks.
 * Only runs if Challenge Mode is enabled.
 * Penalty is applied once per day per overdue task.
 */
@HiltWorker
class PenaltyWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val taskRepository: TaskRepository,
    private val userStatsRepository: UserStatsRepository,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(context, params) {

    companion object {
        private const val PREFS_KEY_LAST_PENALTY_DATE = "last_penalty_date"
    }

    override suspend fun doWork(): Result {
        return try {
            // Only apply penalties if Challenge Mode is enabled
            val isChallengeModeEnabled = settingsRepository.isChallengeModeEnabled().first()
            if (!isChallengeModeEnabled) {
                return Result.success()
            }

            // Check if penalties were already applied today
            val sharedPrefs = applicationContext.getSharedPreferences(
                "penalty_worker",
                Context.MODE_PRIVATE
            )
            val today = java.time.LocalDate.now().toEpochDay()
            val lastPenaltyDate = sharedPrefs.getLong(PREFS_KEY_LAST_PENALTY_DATE, 0)

            if (today == lastPenaltyDate) {
                // Already applied penalties today
                return Result.success()
            }

            // Get all incomplete overdue tasks
            val allIncompleteTasks = taskRepository.getAllIncompleteTasks().first()
            val now = System.currentTimeMillis()

            val overdueTasks = allIncompleteTasks.filter { task ->
                task.dueDate != null && task.dueDate < now && !task.isComplete
            }

            // Apply penalty for each overdue task
            overdueTasks.forEach { task ->
                userStatsRepository.loseXp(task)
            }

            // Update last penalty date
            sharedPrefs.edit().putLong(PREFS_KEY_LAST_PENALTY_DATE, today).apply()

            if (overdueTasks.isNotEmpty()) {
                sendPenaltyNotification(overdueTasks.size)
            }

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun sendPenaltyNotification(count: Int) {
        // TODO: Implement notification using NotificationManager
        // For now, this is a placeholder
        // The notification should inform the user they lost XP
    }
}

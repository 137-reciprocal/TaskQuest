package com.user.taskquest.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.user.taskquest.data.repository.UserStatsRepository
import com.user.taskquest.data.repository.SettingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import kotlin.math.abs

/**
 * Worker that runs weekly to check stat balance.
 * If all stats are within 20% of each other, grants 500 bonus XP.
 */
@HiltWorker
class BalanceBonusWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val userStatsRepository: UserStatsRepository,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(context, params) {

    companion object {
        private const val BALANCE_THRESHOLD = 0.20 // 20%
        private const val BALANCE_BONUS_XP = 500
    }

    override suspend fun doWork(): Result {
        return try {
            // Only check if gamification is enabled
            val isGamificationEnabled = settingsRepository.isGamificationEnabled().first()
            if (!isGamificationEnabled) {
                return Result.success()
            }

            val statValues = userStatsRepository.userStatValues.first()

            if (statValues.isEmpty()) {
                return Result.success()
            }

            // Get all stat values
            val values = statValues.map { it.value }
            val avgValue = values.average()

            // Check if all stats are within 20% of the average
            val isBalanced = values.all { value ->
                val deviation = abs(value - avgValue) / avgValue
                deviation <= BALANCE_THRESHOLD
            }

            if (isBalanced) {
                // Grant bonus XP
                userStatsRepository.grantBonusXp(BALANCE_BONUS_XP, "Weekly Balance Bonus")
                sendBalanceBonusNotification()
            }

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun sendBalanceBonusNotification() {
        // TODO: Implement notification using NotificationManager
        // For now, this is a placeholder
        // The notification should inform the user they received the balance bonus
    }
}

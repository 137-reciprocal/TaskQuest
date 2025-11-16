package com.user.taskquest.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.user.taskquest.data.repository.QuestRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Worker that generates 3 new weekly quests every Monday at midnight.
 * Deactivates old quests and randomly selects new ones from the quest pool.
 */
@HiltWorker
class WeeklyQuestsWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val questRepository: QuestRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            questRepository.generateWeeklyQuests()
            Result.success()
        } catch (e: Exception) {
            // Retry on failure
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}

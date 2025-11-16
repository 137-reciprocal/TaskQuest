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
 * Worker that runs daily to check for overdue tasks.
 * Sends a reminder notification if there are incomplete tasks past their due date.
 */
@HiltWorker
class CheckOverdueTasksWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val taskRepository: TaskRepository,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val allIncompleteTasks = taskRepository.getAllIncompleteTasks().first()
            val now = System.currentTimeMillis()

            // Filter overdue tasks
            val overdueTasks = allIncompleteTasks.filter { task ->
                task.dueDate != null && task.dueDate < now && !task.isComplete
            }

            if (overdueTasks.isNotEmpty()) {
                sendOverdueNotification(overdueTasks.size)
            }

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun sendOverdueNotification(count: Int) {
        // TODO: Implement notification using NotificationManager
        // For now, this is a placeholder
        // The notification should show the number of overdue tasks
    }
}

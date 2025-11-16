package com.user.taskquest.data.repository

import com.user.taskquest.data.db.TaskDao
import com.user.taskquest.data.models.Task
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao
) {
    fun getTasksForToday(): Flow<List<Task>> {
        val today = LocalDate.now().toEpochDay()
        return taskDao.getTasksForToday(today)
    }

    suspend fun getTodayCompletedCount(): Int {
        return taskDao.getTodayCompletedCount(LocalDate.now().toEpochDay())
    }

    fun getAllIncompleteTasks(): Flow<List<Task>> {
        return taskDao.getAllIncompleteTasks()
    }

    fun getTasksByProject(projectId: Long): Flow<List<Task>> {
        return taskDao.getTasksByProject(projectId)
    }

    suspend fun getLastCompletedTasks(limit: Int = 50): List<Task> {
        return taskDao.getLastCompletedTasks(limit)
    }

    suspend fun getTaskById(taskId: Long): Task? {
        return taskDao.getTaskById(taskId)
    }

    suspend fun insertTask(task: Task): Long {
        return taskDao.insert(task)
    }

    suspend fun updateTask(task: Task) {
        taskDao.update(task)
    }

    suspend fun deleteTask(task: Task) {
        taskDao.delete(task)
    }

    suspend fun isTaskLinkedToGoal(taskId: Long): Boolean {
        return taskDao.isTaskLinkedToGoal(taskId)
    }

    fun getInboxTasks(): Flow<List<Task>> {
        return taskDao.getInboxTasks()
    }
}

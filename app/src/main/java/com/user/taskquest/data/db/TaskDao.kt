package com.user.taskquest.data.db

import androidx.room.*
import com.user.taskquest.data.models.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE dueDate = :todayEpochDay AND isComplete = false")
    fun getTasksForToday(todayEpochDay: Long): Flow<List<Task>>

    @Query("SELECT COUNT(id) FROM tasks WHERE completionDate = :todayEpochDay")
    suspend fun getTodayCompletedCount(todayEpochDay: Long): Int

    @Query("SELECT * FROM tasks WHERE isComplete = false ORDER BY createdDate DESC")
    fun getAllIncompleteTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE projectId = :projectId ORDER BY createdDate DESC")
    fun getTasksByProject(projectId: Long): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE isComplete = true ORDER BY completionDate DESC LIMIT 50")
    suspend fun getLastCompletedTasks(limit: Int = 50): List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Long): Task?

    @Query("SELECT COUNT(DISTINCT primaryStatId) FROM tasks WHERE completionDate >= :startDate AND completionDate <= :endDate AND primaryStatId IS NOT NULL")
    suspend fun getUniqueStatsUsed(startDate: Long, endDate: Long): Int

    @Query("SELECT COUNT(id) FROM tasks WHERE completionDate >= :startDate AND completionDate <= :endDate")
    suspend fun getCompletedTaskCount(startDate: Long, endDate: Long): Int

    @Query("SELECT EXISTS(SELECT 1 FROM tasks WHERE id = :taskId AND projectId IN (SELECT projectId FROM projects WHERE goalId IS NOT NULL))")
    suspend fun isTaskLinkedToGoal(taskId: Long): Boolean

    @Query("SELECT * FROM tasks WHERE dueDate < :today AND isComplete = false")
    suspend fun getOverdueTasks(today: Long): List<Task>

    @Query("SELECT * FROM tasks WHERE isOverdueWarning = true AND isComplete = false")
    suspend fun getOverdueWarningTasks(): List<Task>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<Task>)

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("DELETE FROM tasks")
    suspend fun deleteAll()

    @Query("SELECT * FROM tasks WHERE isComplete = false AND dueDate IS NULL ORDER BY createdDate DESC")
    fun getInboxTasks(): Flow<List<Task>>
}

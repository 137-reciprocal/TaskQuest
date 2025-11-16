package com.user.taskquest.data.repository

import com.user.taskquest.data.db.GoalDao
import com.user.taskquest.data.models.Goal
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoalRepository @Inject constructor(
    private val goalDao: GoalDao
) {
    fun getAllActiveGoals(): Flow<List<Goal>> {
        return goalDao.getAllActiveGoals()
    }

    suspend fun getGoalById(goalId: Long): Goal? {
        return goalDao.getGoalById(goalId)
    }

    suspend fun insertGoal(goal: Goal): Long {
        return goalDao.insert(goal)
    }

    suspend fun updateGoal(goal: Goal) {
        goalDao.update(goal)
    }

    suspend fun deleteGoal(goal: Goal) {
        goalDao.delete(goal)
    }
}

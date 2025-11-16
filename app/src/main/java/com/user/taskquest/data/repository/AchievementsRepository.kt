package com.user.taskquest.data.repository

import com.user.taskquest.data.db.AchievementDao
import com.user.taskquest.data.db.UserUnlockedAchievementDao
import com.user.taskquest.data.models.Achievement
import com.user.taskquest.data.models.UserUnlockedAchievement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class AchievementWithStatus(
    val achievement: Achievement,
    val isUnlocked: Boolean,
    val unlockedDate: Long? = null
)

@Singleton
class AchievementsRepository @Inject constructor(
    private val achievementDao: AchievementDao,
    private val userUnlockedAchievementDao: UserUnlockedAchievementDao
) {

    fun getAllAchievementsWithStatus(): Flow<List<AchievementWithStatus>> {
        return combine(
            achievementDao.getAllAchievements(),
            userUnlockedAchievementDao.getAllUnlockedAchievements()
        ) { achievements, unlockedAchievements ->
            val unlockedMap = unlockedAchievements.associateBy { it.achievementId }

            achievements.map { achievement ->
                val unlocked = unlockedMap[achievement.id]
                AchievementWithStatus(
                    achievement = achievement,
                    isUnlocked = unlocked != null,
                    unlockedDate = unlocked?.unlockedDate
                )
            }
        }
    }

    suspend fun isAchievementUnlocked(achievementId: String): Boolean = withContext(Dispatchers.IO) {
        userUnlockedAchievementDao.isAchievementUnlocked(achievementId)
    }

    suspend fun unlockAchievement(achievementId: String) = withContext(Dispatchers.IO) {
        if (!isAchievementUnlocked(achievementId)) {
            userUnlockedAchievementDao.insert(
                UserUnlockedAchievement(achievementId = achievementId)
            )
        }
    }
}

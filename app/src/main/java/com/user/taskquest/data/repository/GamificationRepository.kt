package com.user.taskquest.data.repository

import com.user.taskquest.data.db.*
import com.user.taskquest.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GamificationRepository @Inject constructor(
    private val rewardDao: RewardDao,
    private val achievementDao: AchievementDao,
    private val userUnlockedAchievementDao: UserUnlockedAchievementDao,
    private val userProfileStatsDao: UserProfileStatsDao
) {

    /**
     * Rolls for a random reward based on the effort tier.
     * Returns null if no suitable reward is found.
     */
    suspend fun rollForLoot(effortTier: RewardWeight): Reward? = withContext(Dispatchers.IO) {
        // Get all rewards of this tier
        val availableRewards = rewardDao.getRewardsByWeight(effortTier).first()

        if (availableRewards.isEmpty()) {
            return@withContext null
        }

        // Randomly select one
        return@withContext availableRewards.random()
    }

    /**
     * Rolls for loot based on completed project/goal.
     * Determines tier based on total XP earned.
     */
    suspend fun rollForProjectLoot(totalXp: Int, userLevel: Int): Reward? = withContext(Dispatchers.IO) {
        val tier = when {
            totalXp >= (userLevel * 200) -> RewardWeight.LARGE
            totalXp >= (userLevel * 100) -> RewardWeight.MEDIUM
            totalXp >= (userLevel * 50) -> RewardWeight.SMALL
            else -> return@withContext null
        }

        rollForLoot(tier)
    }

    /**
     * Checks and unlocks achievements based on trigger events.
     */
    suspend fun checkAchievements(
        trigger: AchievementTrigger,
        context: Map<String, Any>
    ) = withContext(Dispatchers.IO) {
        when (trigger) {
            AchievementTrigger.ON_TASK_COMPLETE -> checkTaskAchievements(context)
            AchievementTrigger.ON_STREAK_UPDATE -> checkStreakAchievements(context)
            AchievementTrigger.ON_LEVEL_UP -> checkLevelAchievements(context)
            AchievementTrigger.ON_STAT_BALANCE -> checkBalanceAchievements(context)
            AchievementTrigger.ON_REST_DAY -> checkRestDayAchievements(context)
            AchievementTrigger.ON_QUEST_COMPLETE -> checkQuestAchievements(context)
        }
    }

    private suspend fun checkTaskAchievements(context: Map<String, Any>) {
        val taskCount = context["totalTaskCount"] as? Int ?: return

        // Check for first task
        if (taskCount == 1) {
            unlockAchievement("FIRST_QUEST")
        }

        // Check for task milestones
        when (taskCount) {
            10 -> unlockAchievement("TASK_10")
            50 -> unlockAchievement("TASK_50")
            100 -> unlockAchievement("TASK_100")
            500 -> unlockAchievement("TASK_500")
            1000 -> unlockAchievement("TASK_1000")
        }
    }

    private suspend fun checkStreakAchievements(context: Map<String, Any>) {
        val streak = context["streak"] as? Int ?: return

        when (streak) {
            7 -> unlockAchievement("STREAK_7")
            30 -> unlockAchievement("STREAK_30")
            100 -> unlockAchievement("STREAK_100")
            365 -> unlockAchievement("STREAK_365")
        }
    }

    private suspend fun checkLevelAchievements(context: Map<String, Any>) {
        val level = context["level"] as? Int ?: return

        when (level) {
            5 -> unlockAchievement("LEVEL_5")
            10 -> unlockAchievement("LEVEL_10")
            25 -> unlockAchievement("LEVEL_25")
            50 -> unlockAchievement("LEVEL_50")
            100 -> unlockAchievement("LEVEL_100")
        }
    }

    private suspend fun checkBalanceAchievements(context: Map<String, Any>) {
        val isBalanced = context["isBalanced"] as? Boolean ?: return
        if (isBalanced) {
            unlockAchievement("BALANCED_DIET")
        }
    }

    private suspend fun checkRestDayAchievements(context: Map<String, Any>) {
        val consecutiveRestDays = context["consecutiveRestDays"] as? Int ?: return
        if (consecutiveRestDays >= 7) {
            unlockAchievement("TAKE_A_BREAK")
        }
    }

    private suspend fun checkQuestAchievements(context: Map<String, Any>) {
        val questCount = context["totalQuestsCompleted"] as? Int ?: return

        when (questCount) {
            1 -> unlockAchievement("FIRST_QUEST_COMPLETE")
            10 -> unlockAchievement("QUEST_10")
            50 -> unlockAchievement("QUEST_50")
        }
    }

    /**
     * Unlocks an achievement by its ID if not already unlocked.
     */
    private suspend fun unlockAchievement(achievementId: String) {
        // Check if already unlocked
        val existing = userUnlockedAchievementDao.getByAchievementId(achievementId)
        if (existing != null) {
            return // Already unlocked
        }

        // Get the achievement definition
        val achievement = achievementDao.getAchievementById(achievementId) ?: return

        // Create unlock record
        val unlocked = UserUnlockedAchievement(
            achievementId = achievement.id,
            unlockedDate = System.currentTimeMillis()
        )
        userUnlockedAchievementDao.insert(unlocked)

        // Grant XP reward if specified
        if (achievement.xpReward > 0) {
            val profile = userProfileStatsDao.getProfileStatsSync() ?: return
            userProfileStatsDao.update(
                profile.copy(currentXp = profile.currentXp + achievement.xpReward)
            )
        }
    }

    /**
     * Grants a streak shield to the user.
     */
    suspend fun grantStreakShield() = withContext(Dispatchers.IO) {
        val profile = userProfileStatsDao.getProfileStatsSync() ?: return@withContext
        userProfileStatsDao.update(
            profile.copy(streakShields = profile.streakShields + 1)
        )
    }
}

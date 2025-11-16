package com.user.taskquest.data.repository

import com.user.taskquest.data.db.*
import com.user.taskquest.data.gamification.GamificationConstants
import com.user.taskquest.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class UserStatsRepository @Inject constructor(
    private val userProfileStatsDao: UserProfileStatsDao,
    private val userStatValueDao: UserStatValueDao,
    private val statDefinitionDao: StatDefinitionDao,
    private val taskDao: TaskDao,
    private val settingsRepository: SettingsRepository,
    private val dailyStreakRepository: DailyStreakRepository
) {
    val userProfileStats: Flow<UserProfileStats> = userProfileStatsDao.getProfileStats()

    val userStatValues: Flow<List<UserStatValue>> = userStatValueDao.getStatValues()

    // The core "God Function" for task completion
    @androidx.room.Transaction
    suspend fun completeTask(task: Task) = withContext(Dispatchers.IO) {
        // Guard clause: Check if gamification is enabled
        val isGamificationEnabled = settingsRepository.isGamificationEnabled().first()

        if (!isGamificationEnabled) {
            // Just mark as complete
            taskDao.update(task.copy(isComplete = true, completionDate = System.currentTimeMillis()))
            return@withContext
        }

        // Get necessary data
        val dailyTaskCount = taskDao.getTodayCompletedCount(java.time.LocalDate.now().toEpochDay())
        val profileStats = userProfileStatsDao.getProfileStatsSync() ?: return@withContext
        val userStats = userStatValueDao.getStatValues().first()

        // Calculate XP
        val isLinkedToGoal = taskDao.isTaskLinkedToGoal(task.id)
        val xpGained = GamificationConstants.calculateXpGained(
            task, userStats, profileStats, dailyTaskCount, isLinkedToGoal
        )

        // Update streak
        if (!task.isRestDay) {
            dailyStreakRepository.updateStreak()
        } else {
            dailyStreakRepository.logRestDay()
        }

        // Update profile stats (level, XP)
        updateUserProfileStats(xpGained)

        // Loot roll for Large tasks (10% chance)
        if (task.difficulty == TaskDifficulty.LARGE && Random.nextFloat() < 0.1f) {
            // Trigger loot event (will be handled by GamificationRepository)
        }

        // Finalize task
        taskDao.update(task.copy(isComplete = true, completionDate = System.currentTimeMillis()))
    }

    // Update user profile stats with XP and handle level-ups
    private suspend fun updateUserProfileStats(xpGained: Int) {
        val stats = userProfileStatsDao.getProfileStatsSync() ?: return

        var newXp = stats.currentXp + xpGained
        var newLevel = stats.level
        var newXpToNextLevel = stats.xpToNextLevel
        var newStatPoints = stats.unspentStatPoints
        var levelUps = 0

        // CRITICAL: Use a while loop to handle multiple level-ups
        while (newXp >= newXpToNextLevel) {
            levelUps++
            newXp -= newXpToNextLevel
            newLevel++
            newStatPoints += GamificationConstants.STAT_POINTS_PER_LEVEL
            newXpToNextLevel = GamificationConstants.calculateXpForNextLevel(newLevel)

            // Milestone bonus: 25% of next level's XP at every 5th level
            if (newLevel % 5 == 0) {
                newXp += (newXpToNextLevel * 0.25).toInt()
            }
        }

        // If level-up occurred, emit haptic feedback event (handled by ViewModel)
        // For now, just update the database

        userProfileStatsDao.update(
            stats.copy(
                level = newLevel,
                currentXp = newXp,
                xpToNextLevel = newXpToNextLevel,
                unspentStatPoints = newStatPoints
            )
        )
    }

    // Lose XP for overdue tasks (Challenge Mode)
    suspend fun loseXp(task: Task) = withContext(Dispatchers.IO) {
        val profileStats = userProfileStatsDao.getProfileStatsSync() ?: return@withContext
        val userStats = userStatValueDao.getStatValues().first()

        val xpPenalty = GamificationConstants.calculateXpPenalty(task, userStats, profileStats)

        val newXp = (profileStats.currentXp - xpPenalty).coerceAtLeast(0)
        userProfileStatsDao.update(profileStats.copy(currentXp = newXp))
    }

    // Get stat recommendation based on last 50 tasks
    suspend fun getStatRecommendation(): Flow<StatRecommendation?> = flow {
        val last50Tasks = taskDao.getLastCompletedTasks(50)
        val statCounts = last50Tasks.mapNotNull { it.primaryStatId }.groupingBy { it }.eachCount()

        if (statCounts.isEmpty()) {
            emit(null)
            return@flow
        }

        val dominantStatId = statCounts.maxByOrNull { it.value }?.key
        val percentages = statCounts.mapValues { it.value / 50f }

        emit(StatRecommendation(dominantStatId, percentages))
    }

    // Apply a stat point
    suspend fun applyStatPoint(statDefinitionId: Long) = withContext(Dispatchers.IO) {
        // Input validation
        require(statDefinitionId > 0) { "Invalid stat ID: $statDefinitionId" }

        val profileStats = userProfileStatsDao.getProfileStatsSync() ?: return@withContext

        if (profileStats.unspentStatPoints <= 0) return@withContext

        val statValue = userStatValueDao.getStatValueByStatId(statDefinitionId)
        if (statValue != null) {
            userStatValueDao.update(statValue.copy(value = statValue.value + 1))
        } else {
            throw IllegalArgumentException("Stat definition not found: $statDefinitionId")
        }

        userProfileStatsDao.update(
            profileStats.copy(unspentStatPoints = profileStats.unspentStatPoints - 1)
        )
    }

    // Grant bonus XP
    suspend fun grantBonusXp(xp: Int, reason: String) = withContext(Dispatchers.IO) {
        updateUserProfileStats(xp)
    }

    // Get all enabled stat definitions
    fun getAllEnabledStatDefinitions(): Flow<List<StatDefinition>> {
        return statDefinitionDao.getAllEnabledStatDefinitions()
    }

    // Create a new custom stat
    suspend fun createNewStat(name: String, description: String, iconName: String) = withContext(Dispatchers.IO) {
        val statDef = StatDefinition(
            name = name,
            description = description,
            iconName = iconName,
            isCustom = true,
            isEnabled = true
        )
        val newId = statDefinitionDao.insert(statDef)

        // Create a corresponding user stat value
        userStatValueDao.insert(UserStatValue(statDefinitionId = newId, value = 10))
    }
}

data class StatRecommendation(
    val dominantStatId: Long?,
    val percentageBreakdown: Map<Long, Float>
)

package com.user.taskquest.data.gamification

import com.user.taskquest.data.models.Task
import com.user.taskquest.data.models.TaskDifficulty
import com.user.taskquest.data.models.UserProfileStats
import com.user.taskquest.data.models.UserStatValue
import kotlin.math.pow

object GamificationConstants {
    // Base XP Values
    const val XP_NONE = 5
    const val XP_SMALL = 10
    const val XP_MEDIUM = 25
    const val XP_LARGE = 50

    // Stat Points
    const val STAT_POINTS_PER_LEVEL = 2

    // Leveling Requirement Curve
    fun calculateXpForNextLevel(level: Int): Int {
        val result = (100.0 * level.toDouble().pow(1.3))
        // Prevent integer overflow at high levels
        return result.toInt().coerceAtMost(Int.MAX_VALUE).coerceAtLeast(100)
    }

    // Get base XP for difficulty
    fun getXpForDifficulty(difficulty: TaskDifficulty): Int {
        return when (difficulty) {
            TaskDifficulty.NONE -> XP_NONE
            TaskDifficulty.SMALL -> XP_SMALL
            TaskDifficulty.MEDIUM -> XP_MEDIUM
            TaskDifficulty.LARGE -> XP_LARGE
        }
    }

    // Diminishing returns modifier
    fun getDiminishingReturnsModifier(dailyTaskCount: Int): Float {
        return when {
            dailyTaskCount > 20 -> 0.25f  // 75% reduction after 20 tasks
            dailyTaskCount > 10 -> 0.5f   // 50% reduction after 10 tasks
            else -> 1.0f                   // No reduction
        }
    }

    // Main XP calculation with all bonuses and modifiers
    fun calculateXpGained(
        task: Task,
        userStats: List<UserStatValue>,
        profileStats: UserProfileStats,
        dailyTaskCount: Int,
        isTaskLinkedToGoal: Boolean = false
    ): Int {
        val baseXP = getXpForDifficulty(task.difficulty)

        // 1. Apply Level Bonus: +5% base XP per level
        val levelBonus = 0.05 * profileStats.level
        var scaledXP = (baseXP * (1.0 + levelBonus))

        // 2. Apply Stat Bonus (if any)
        if (task.primaryStatId != null) {
            val statValue = userStats.find { it.statDefinitionId == task.primaryStatId }?.value ?: 10
            val modifier = (statValue - 10) / 2  // D&D style modifier
            scaledXP *= (1.0 + (modifier * 0.05))  // 5% total XP bonus per modifier point
        }

        // 3. Apply Goal Bonus (Impact Factor)
        if (isTaskLinkedToGoal) {
            scaledXP *= 1.25  // 25% Impact Bonus
        }

        // 4. Apply Diminishing Returns
        scaledXP *= getDiminishingReturnsModifier(dailyTaskCount)

        return scaledXP.toInt().coerceAtLeast(1)  // Minimum 1 XP
    }

    // Calculate XP penalty (for overdue tasks in Challenge Mode)
    fun calculateXpPenalty(task: Task, userStats: List<UserStatValue>, profileStats: UserProfileStats): Int {
        // 50% of what the task would have rewarded
        val fullXp = calculateXpGained(task, userStats, profileStats, 0)
        return (fullXp * 0.5).toInt()
    }
}

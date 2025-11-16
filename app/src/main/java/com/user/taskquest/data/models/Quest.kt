package com.user.taskquest.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quests")
data class Quest(
    @PrimaryKey
    val id: String, // e.g., "strength_training", "weekly_earner"
    val name: String,
    val description: String,
    val criteriaType: QuestCriteriaType,
    val targetValue: Int = 0, // e.g., "Complete 5 tasks" -> 5
    val statDefinitionId: Long? = null // For COMPLETE_X_STAT_TASKS
)

enum class QuestCriteriaType {
    COMPLETE_X_STAT_TASKS, // Complete X tasks tagged with a specific stat
    EARN_X_XP, // Earn X XP this week
    COMPLETE_X_TASKS // Complete X tasks (any)
}

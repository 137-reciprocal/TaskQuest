package com.user.taskquest.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey
    val id: String, // e.g., "FIRST_QUEST", "STREAK_7"
    val name: String,
    val description: String,
    val iconName: String = "emoji_events",
    val trigger: AchievementTrigger = AchievementTrigger.MANUAL
)

enum class AchievementTrigger {
    ON_TASK_COMPLETE,
    ON_STREAK_UPDATE,
    ON_LEVEL_UP,
    ON_REST_DAY,
    ON_BALANCE_BONUS,
    MANUAL
}

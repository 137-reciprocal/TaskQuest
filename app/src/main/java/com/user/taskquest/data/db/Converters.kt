package com.user.taskquest.data.db

import androidx.room.TypeConverter
import com.user.taskquest.data.models.*

class Converters {
    // TaskDifficulty converters
    @TypeConverter
    fun fromTaskDifficulty(value: TaskDifficulty): String = value.name

    @TypeConverter
    fun toTaskDifficulty(value: String): TaskDifficulty =
        enumValueOf<TaskDifficulty>(value)

    // RewardWeight converters
    @TypeConverter
    fun fromRewardWeight(value: RewardWeight): String = value.name

    @TypeConverter
    fun toRewardWeight(value: String): RewardWeight =
        enumValueOf<RewardWeight>(value)

    // AchievementTrigger converters
    @TypeConverter
    fun fromAchievementTrigger(value: AchievementTrigger): String = value.name

    @TypeConverter
    fun toAchievementTrigger(value: String): AchievementTrigger =
        enumValueOf<AchievementTrigger>(value)

    // QuestCriteriaType converters
    @TypeConverter
    fun fromQuestCriteriaType(value: QuestCriteriaType): String = value.name

    @TypeConverter
    fun toQuestCriteriaType(value: String): QuestCriteriaType =
        enumValueOf<QuestCriteriaType>(value)

    // ProductivityMode converters
    @TypeConverter
    fun fromProductivityMode(value: ProductivityMode): String = value.name

    @TypeConverter
    fun toProductivityMode(value: String): ProductivityMode =
        enumValueOf<ProductivityMode>(value)
}

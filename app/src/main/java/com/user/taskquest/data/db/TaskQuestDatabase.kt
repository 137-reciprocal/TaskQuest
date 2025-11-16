package com.user.taskquest.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.user.taskquest.data.models.*

@Database(
    entities = [
        Task::class,
        Project::class,
        Goal::class,
        StatDefinition::class,
        UserStatValue::class,
        UserProfileStats::class,
        Reward::class,
        Achievement::class,
        UserUnlockedAchievement::class,
        Quest::class,
        UserQuest::class,
        Theme::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TaskQuestDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun projectDao(): ProjectDao
    abstract fun goalDao(): GoalDao
    abstract fun statDefinitionDao(): StatDefinitionDao
    abstract fun userStatValueDao(): UserStatValueDao
    abstract fun userProfileStatsDao(): UserProfileStatsDao
    abstract fun rewardDao(): RewardDao
    abstract fun achievementDao(): AchievementDao
    abstract fun userUnlockedAchievementDao(): UserUnlockedAchievementDao
    abstract fun questDao(): QuestDao
    abstract fun userQuestDao(): UserQuestDao
    abstract fun themeDao(): ThemeDao
}

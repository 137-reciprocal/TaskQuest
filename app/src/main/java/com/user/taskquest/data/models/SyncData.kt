package com.user.taskquest.data.models

data class SyncData(
    val version: Int = 1,
    val tasks: List<Task>,
    val projects: List<Project>,
    val goals: List<Goal>,
    val userProfileStats: UserProfileStats,
    val statDefinitions: List<StatDefinition>,
    val userStatValues: List<UserStatValue>,
    val rewards: List<Reward>,
    val unlockedAchievements: List<UserUnlockedAchievement>
)

package com.user.taskquest.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile_stats")
data class UserProfileStats(
    @PrimaryKey
    val id: Long = 1, // Single row table
    val level: Int = 1,
    val currentXp: Int = 0,
    val xpToNextLevel: Int = 100,
    val unspentStatPoints: Int = 0,
    val streakShields: Int = 1 // Start with 1 shield
)

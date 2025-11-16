package com.user.taskquest.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_unlocked_achievements",
    foreignKeys = [
        ForeignKey(
            entity = Achievement::class,
            parentColumns = ["id"],
            childColumns = ["achievementId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["achievementId"], unique = true)]
)
data class UserUnlockedAchievement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val achievementId: String,
    val unlockedDate: Long = System.currentTimeMillis()
)

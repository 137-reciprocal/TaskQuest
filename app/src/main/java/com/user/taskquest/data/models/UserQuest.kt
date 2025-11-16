package com.user.taskquest.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_quests",
    foreignKeys = [
        ForeignKey(
            entity = Quest::class,
            parentColumns = ["id"],
            childColumns = ["questId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["questId"])]
)
data class UserQuest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val questId: String,
    val startDate: Long = System.currentTimeMillis(),
    val currentProgress: Int = 0,
    val isActive: Boolean = true,
    val isCompleted: Boolean = false,
    val completionDate: Long? = null
)

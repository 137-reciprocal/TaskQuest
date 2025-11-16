package com.user.taskquest.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val targetDate: Long? = null,
    val createdDate: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val progressPercentage: Float = 0f
)

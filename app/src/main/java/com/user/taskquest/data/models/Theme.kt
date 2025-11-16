package com.user.taskquest.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "themes")
data class Theme(
    @PrimaryKey
    val id: String,
    val name: String,
    val isUnlocked: Boolean = false,
    val unlockLevel: Int = 0
)

package com.user.taskquest.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stat_definitions")
data class StatDefinition(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val iconName: String, // Material icon name
    val isEnabled: Boolean = true,
    val isCustom: Boolean = false
)

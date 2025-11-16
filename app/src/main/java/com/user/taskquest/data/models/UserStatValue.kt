package com.user.taskquest.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_stat_values",
    foreignKeys = [
        ForeignKey(
            entity = StatDefinition::class,
            parentColumns = ["id"],
            childColumns = ["statDefinitionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["statDefinitionId"], unique = true)]
)
data class UserStatValue(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val statDefinitionId: Long,
    val value: Int = 10 // Default stat value (D&D style)
)

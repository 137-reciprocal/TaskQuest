package com.user.taskquest.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rewards")
data class Reward(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val weight: RewardWeight = RewardWeight.SMALL,
    val isCustom: Boolean = false
)

enum class RewardWeight {
    SMALL, MEDIUM, LARGE, SPECIAL
}

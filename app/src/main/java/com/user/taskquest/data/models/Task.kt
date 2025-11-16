package com.user.taskquest.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = Project::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = StatDefinition::class,
            parentColumns = ["id"],
            childColumns = ["primaryStatId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["projectId"]),
        Index(value = ["primaryStatId"]),
        Index(value = ["dueDate"]),
        Index(value = ["completionDate"]),
        Index(value = ["isComplete"])
    ]
)
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val isComplete: Boolean = false,
    val createdDate: Long = System.currentTimeMillis(),
    val dueDate: Long? = null,
    val completionDate: Long? = null,
    val projectId: Long? = null,
    val difficulty: TaskDifficulty = TaskDifficulty.MEDIUM,
    val primaryStatId: Long? = null,
    val goalId: Long? = null,
    val scheduledDate: Long? = null, // For GTD/ZTD scheduling
    val isUrgent: Boolean = false,
    val isImportant: Boolean = false,
    val isFrog: Boolean = false,
    val isRestDay: Boolean = false,
    val isOverdueWarning: Boolean = false,
    val tags: String = "", // Comma-separated tags
    val energyLevel: Int = 0, // 1-5 scale for energy required
    val estimatedMinutes: Int = 0, // Time estimation
    val lootRolled: Boolean = false // Tracks if loot has been rolled for this task
)

enum class TaskDifficulty {
    NONE,   // Trivial/minimal effort
    SMALL,  // 15-30 min
    MEDIUM, // 30-60 min
    LARGE,  // 1-2 hours
    EPIC    // 2+ hours (major undertaking)
}

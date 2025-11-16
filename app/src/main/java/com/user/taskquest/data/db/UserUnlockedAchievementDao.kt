package com.user.taskquest.data.db

import androidx.room.*
import com.user.taskquest.data.models.UserUnlockedAchievement
import kotlinx.coroutines.flow.Flow

@Dao
interface UserUnlockedAchievementDao {
    @Query("SELECT * FROM user_unlocked_achievements")
    fun getAllUnlockedAchievements(): Flow<List<UserUnlockedAchievement>>

    @Query("SELECT EXISTS(SELECT 1 FROM user_unlocked_achievements WHERE achievementId = :achievementId)")
    suspend fun isAchievementUnlocked(achievementId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(achievement: UserUnlockedAchievement)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(achievements: List<UserUnlockedAchievement>)

    @Delete
    suspend fun delete(achievement: UserUnlockedAchievement)

    @Query("DELETE FROM user_unlocked_achievements")
    suspend fun deleteAll()
}

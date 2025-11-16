package com.user.taskquest.data.db

import androidx.room.*
import com.user.taskquest.data.models.UserQuest
import kotlinx.coroutines.flow.Flow

@Dao
interface UserQuestDao {
    @Query("SELECT * FROM user_quests WHERE isActive = true AND isCompleted = false")
    fun getActiveQuests(): Flow<List<UserQuest>>

    @Query("SELECT * FROM user_quests WHERE id = :questId")
    suspend fun getUserQuestById(questId: Long): UserQuest?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(userQuest: UserQuest): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(userQuests: List<UserQuest>)

    @Update
    suspend fun update(userQuest: UserQuest)

    @Delete
    suspend fun delete(userQuest: UserQuest)

    @Query("UPDATE user_quests SET isActive = false WHERE isActive = true")
    suspend fun deactivateAllQuests()

    @Query("DELETE FROM user_quests")
    suspend fun deleteAll()
}

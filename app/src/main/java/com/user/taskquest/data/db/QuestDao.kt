package com.user.taskquest.data.db

import androidx.room.*
import com.user.taskquest.data.models.Quest
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests")
    fun getAllQuests(): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE id = :questId")
    suspend fun getQuestById(questId: String): Quest?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quest: Quest)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quests: List<Quest>)

    @Update
    suspend fun update(quest: Quest)

    @Delete
    suspend fun delete(quest: Quest)

    @Query("DELETE FROM quests")
    suspend fun deleteAll()
}

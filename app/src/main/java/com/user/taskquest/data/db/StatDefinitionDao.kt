package com.user.taskquest.data.db

import androidx.room.*
import com.user.taskquest.data.models.StatDefinition
import kotlinx.coroutines.flow.Flow

@Dao
interface StatDefinitionDao {
    @Query("SELECT * FROM stat_definitions WHERE isEnabled = true ORDER BY isCustom ASC, id ASC")
    fun getAllEnabledStatDefinitions(): Flow<List<StatDefinition>>

    @Query("SELECT * FROM stat_definitions ORDER BY isCustom ASC, id ASC")
    fun getAllStatDefinitions(): Flow<List<StatDefinition>>

    @Query("SELECT * FROM stat_definitions WHERE id = :statId")
    suspend fun getStatDefinitionById(statId: Long): StatDefinition?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(statDefinition: StatDefinition): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(statDefinitions: List<StatDefinition>)

    @Update
    suspend fun update(statDefinition: StatDefinition)

    @Delete
    suspend fun delete(statDefinition: StatDefinition)

    @Query("DELETE FROM stat_definitions")
    suspend fun deleteAll()
}
